package hackathon.controller;

import static hackathon.util.Alert.Color.SUCCESS;
import static hackathon.util.Alert.Color.WARNING;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import hackathon.service.ParticipantService;
import hackathon.service.UtilisateurService;
import hackathon.util.Alert;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping( "/participant" )
public class ParticipantController {

	private final UtilisateurService	utilisateurService;
	private final ParticipantService	participantService;
	private final UserDetailsService	userDetailsService;

	@GetMapping
	public String accueil( Authentication authentication, Model model ) {
		var utilisateur = utilisateurService.findByEmail( authentication.getName() );
		var equipeId = participantService.findEquipeUtilisateur( utilisateur.idUtilisateur() );
		model.addAttribute( "utilisateur", utilisateur );
		model.addAttribute( "equipeId", equipeId );
		model.addAttribute( "annonces", participantService.findAnnonces() );
		model.addAttribute( "projet", participantService.findProjetEquipeUtilisateur( utilisateur.idUtilisateur() ) );
		model.addAttribute( "qualifiee", equipeId != null && participantService.isEquipeQualifiee( equipeId ) );
		model.addAttribute( "nbInvitations", equipeId == null
				? participantService.findInvitationsRecues( utilisateur.idUtilisateur() ).size()
				: 0 );
		return "participant/index.html";
	}

	@GetMapping( "/equipes" )
	public String equipeRedirect() {
		return "redirect:/participant/equipe";
	}

	@GetMapping( "/equipe" )
	public String equipe( Authentication authentication, Model model ) {
		var utilisateur = utilisateurService.findByEmail( authentication.getName() );
		var equipeId = participantService.findEquipeUtilisateur( utilisateur.idUtilisateur() );

		model.addAttribute( "utilisateur", utilisateur );

		if ( equipeId == null ) {
			model.addAttribute( "invitationsRecues", participantService.findInvitationsRecues( utilisateur.idUtilisateur() ) );
		} else {
			var equipeInfo = participantService.findEquipeInfo( equipeId );
			var estChef = participantService.isChefEquipe( utilisateur.idUtilisateur(), equipeId );
			model.addAttribute( "equipe", equipeInfo );
			model.addAttribute( "estChef", estChef );
			model.addAttribute( "membres", participantService.findMembres( equipeId ) );
			if ( estChef ) {
				model.addAttribute( "invitationsEnvoyees", participantService.findInvitationsEnvoyees( equipeId ) );
				model.addAttribute( "demandesRecues", participantService.findDemandesRecues( equipeId ) );
			}
		}
		return "participant/equipe.html";
	}

	@PostMapping( "/equipe/creer" )
	public String creerEquipe(
			Authentication authentication,
			@RequestParam String nomEquipe,
			@RequestParam String titre,
			@RequestParam String description,
			RedirectAttributes ra ) {
		var utilisateur = utilisateurService.findByEmail( authentication.getName() );
		try {
			participantService.creerEquipe( utilisateur.idUtilisateur(), nomEquipe.trim(), titre.trim(), description.trim() );
			refreshAuthentication( authentication.getName() );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Equipe creee et projet soumis ! En attente de validation par l'admin." ) );
		} catch ( IllegalStateException e ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, e.getMessage() ) );
		}
		return "redirect:/participant/equipe";
	}

	@PostMapping( "/equipe/inviter" )
	public String inviter(
			Authentication authentication,
			@RequestParam String email,
			RedirectAttributes ra ) {
		var chef = utilisateurService.findByEmail( authentication.getName() );
		var equipeId = participantService.findEquipeUtilisateur( chef.idUtilisateur() );
		if ( equipeId == null || !participantService.isChefEquipe( chef.idUtilisateur(), equipeId ) ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Vous n'etes pas chef d'equipe." ) );
			return "redirect:/participant/equipe";
		}
		try {
			participantService.inviterParEmail( equipeId, email.trim().toLowerCase() );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Invitation envoyee." ) );
		} catch ( IllegalStateException e ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, e.getMessage() ) );
		}
		return "redirect:/participant/equipe";
	}

	@PostMapping( "/equipe/invitation/accepter" )
	public String accepterInvitation(
			Authentication authentication,
			@RequestParam int idInvitation,
			RedirectAttributes ra ) {
		var utilisateur = utilisateurService.findByEmail( authentication.getName() );
		try {
			participantService.accepterInvitation( idInvitation, utilisateur.idUtilisateur() );
			refreshAuthentication( authentication.getName() );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Vous avez rejoint l'equipe !" ) );
		} catch ( IllegalStateException e ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, e.getMessage() ) );
		}
		return "redirect:/participant/equipe";
	}

	@PostMapping( "/equipe/invitation/refuser" )
	public String refuserInvitation(
			Authentication authentication,
			@RequestParam int idInvitation,
			RedirectAttributes ra ) {
		var utilisateur = utilisateurService.findByEmail( authentication.getName() );
		participantService.refuserInvitation( idInvitation, utilisateur.idUtilisateur() );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Invitation refusee." ) );
		return "redirect:/participant/equipe";
	}

	@PostMapping( "/equipe/invitation/annuler" )
	public String annulerInvitation(
			Authentication authentication,
			@RequestParam int idInvitation,
			RedirectAttributes ra ) {
		var chef = utilisateurService.findByEmail( authentication.getName() );
		participantService.annulerInvitation( idInvitation, chef.idUtilisateur() );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Invitation annulee." ) );
		return "redirect:/participant/equipe";
	}

	@PostMapping( "/equipe/retirer" )
	public String retirerMembre(
			Authentication authentication,
			@RequestParam Long idUtilisateur,
			RedirectAttributes ra ) {
		var chef = utilisateurService.findByEmail( authentication.getName() );
		var equipeId = participantService.findEquipeUtilisateur( chef.idUtilisateur() );
		if ( equipeId == null || !participantService.isChefEquipe( chef.idUtilisateur(), equipeId ) ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Vous n'etes pas chef d'equipe." ) );
			return "redirect:/participant/equipe";
		}
		try {
			participantService.retirerMembre( equipeId, idUtilisateur, chef.idUtilisateur() );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Membre retire." ) );
		} catch ( IllegalStateException e ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, e.getMessage() ) );
		}
		return "redirect:/participant/equipe";
	}

	@PostMapping( "/equipe/demande/accepter" )
	public String accepterDemande(
			Authentication authentication,
			@RequestParam int idDemande,
			RedirectAttributes ra ) {
		var chef = utilisateurService.findByEmail( authentication.getName() );
		try {
			participantService.accepterDemande( idDemande, chef.idUtilisateur() );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Membre ajoute a l'equipe." ) );
		} catch ( IllegalStateException e ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, e.getMessage() ) );
		}
		return "redirect:/participant/equipe";
	}

	@PostMapping( "/equipe/demande/refuser" )
	public String refuserDemande(
			Authentication authentication,
			@RequestParam int idDemande,
			RedirectAttributes ra ) {
		var chef = utilisateurService.findByEmail( authentication.getName() );
		participantService.refuserDemande( idDemande, chef.idUtilisateur() );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Demande refusee." ) );
		return "redirect:/participant/equipe";
	}

	@PostMapping( "/equipe/rejoindre" )
	public String demanderAdhesion(
			Authentication authentication,
			@RequestParam Long idEquipe,
			RedirectAttributes ra ) {
		var utilisateur = utilisateurService.findByEmail( authentication.getName() );
		try {
			participantService.demanderAdhesion( idEquipe, utilisateur.idUtilisateur() );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Demande envoyee au chef d'equipe." ) );
		} catch ( IllegalStateException e ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, e.getMessage() ) );
		}
		return "redirect:/programme";
	}

	@GetMapping( "/projet" )
	public String projet( Authentication authentication, Model model ) {
		var utilisateur = utilisateurService.findByEmail( authentication.getName() );
		var equipeId = participantService.findEquipeUtilisateur( utilisateur.idUtilisateur() );
		model.addAttribute( "projet", participantService.findProjetEquipeUtilisateur( utilisateur.idUtilisateur() ) );
		model.addAttribute( "estChef", equipeId != null && participantService.isChefEquipe( utilisateur.idUtilisateur(), equipeId ) );
		model.addAttribute( "soumissionsOuvertes", participantService.soumissionsOuvertes() );
		return "participant/projet.html";
	}

	@PostMapping( "/projet" )
	public String soumettreProjet(
			Authentication authentication,
			@RequestParam String titre,
			@RequestParam String description,
			RedirectAttributes ra ) {
		var utilisateur = utilisateurService.findByEmail( authentication.getName() );
		var equipeId = participantService.findEquipeUtilisateur( utilisateur.idUtilisateur() );
		if ( equipeId == null || !participantService.isChefEquipe( utilisateur.idUtilisateur(), equipeId ) ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Seul le chef d'equipe peut modifier le projet." ) );
			return "redirect:/participant/projet";
		}
		if ( !participantService.soumissionsOuvertes() ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Les soumissions sont fermees." ) );
			return "redirect:/participant/projet";
		}
		try {
			participantService.soumettreProjet( utilisateur.idUtilisateur(), titre.trim(), description.trim() );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Projet soumis." ) );
		} catch ( IllegalStateException e ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, e.getMessage() ) );
		}
		return "redirect:/participant/projet";
	}

	private void refreshAuthentication( String email ) {
		var userDetails = userDetailsService.loadUserByUsername( email );
		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken( userDetails, null, userDetails.getAuthorities() ) );
	}
}
