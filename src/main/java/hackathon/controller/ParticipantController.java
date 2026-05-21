package hackathon.controller;

import static hackathon.util.Alert.Color.SUCCESS;
import static hackathon.util.Alert.Color.WARNING;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import hackathon.repository.ParticipantRepository;
import hackathon.repository.UtilisateurRepository;
import hackathon.util.Alert;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RolesAllowed( "PARTICIPANT" )
@RequestMapping( "/participant" )
public class ParticipantController {

	private final UtilisateurRepository	utilisateurRepository;
	private final ParticipantRepository	participantRepository;

	@GetMapping
	public String accueil( Authentication authentication, Model model ) {
		var utilisateur = utilisateurRepository.findByEmail( authentication.getName() );
		var equipeId = participantRepository.findEquipeUtilisateur( utilisateur.idUtilisateur() );
		model.addAttribute( "utilisateur", utilisateur );
		model.addAttribute( "equipeId", equipeId );
		model.addAttribute( "projet", participantRepository.findProjetEquipeUtilisateur( utilisateur.idUtilisateur() ) );
		model.addAttribute( "qualifiee", equipeId != null && participantRepository.isEquipeQualifiee( equipeId ) );
		model.addAttribute( "nbInvitations", equipeId == null
				? participantRepository.findInvitationsRecues( utilisateur.idUtilisateur() ).size()
				: 0 );
		return "participant/index.html";
	}

	@GetMapping( "/equipes" )
	public String equipeRedirect() {
		return "redirect:/participant/equipe";
	}

	@GetMapping( "/equipe" )
	public String equipe( Authentication authentication, Model model ) {
		var utilisateur = utilisateurRepository.findByEmail( authentication.getName() );
		var equipeId = participantRepository.findEquipeUtilisateur( utilisateur.idUtilisateur() );

		model.addAttribute( "utilisateur", utilisateur );

		if ( equipeId == null ) {
			model.addAttribute( "invitationsRecues", participantRepository.findInvitationsRecues( utilisateur.idUtilisateur() ) );
		} else {
			var equipeInfo = participantRepository.findEquipeInfo( equipeId );
			var estChef = participantRepository.isChefEquipe( utilisateur.idUtilisateur(), equipeId );
			model.addAttribute( "equipe", equipeInfo );
			model.addAttribute( "estChef", estChef );
			model.addAttribute( "membres", participantRepository.findMembres( equipeId ) );
			if ( estChef ) {
				model.addAttribute( "invitationsEnvoyees", participantRepository.findInvitationsEnvoyees( equipeId ) );
				model.addAttribute( "invitables", participantRepository.findParticipantsSansEquipe( equipeId ) );
				model.addAttribute( "demandesRecues", participantRepository.findDemandesRecues( equipeId ) );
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
		var utilisateur = utilisateurRepository.findByEmail( authentication.getName() );
		try {
			participantRepository.creerEquipe( utilisateur.idUtilisateur(), nomEquipe.trim(), titre.trim(), description.trim() );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Equipe creee et projet soumis ! En attente de validation par l'admin." ) );
		} catch ( IllegalStateException e ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, e.getMessage() ) );
		}
		return "redirect:/participant/equipe";
	}

	@PostMapping( "/equipe/inviter" )
	public String inviter(
			Authentication authentication,
			@RequestParam Long idUtilisateur,
			RedirectAttributes ra ) {
		var chef = utilisateurRepository.findByEmail( authentication.getName() );
		var equipeId = participantRepository.findEquipeUtilisateur( chef.idUtilisateur() );
		if ( equipeId == null || !participantRepository.isChefEquipe( chef.idUtilisateur(), equipeId ) ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Vous n'etes pas chef d'equipe." ) );
			return "redirect:/participant/equipe";
		}
		try {
			participantRepository.inviter( equipeId, idUtilisateur );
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
		var utilisateur = utilisateurRepository.findByEmail( authentication.getName() );
		try {
			participantRepository.accepterInvitation( idInvitation, utilisateur.idUtilisateur() );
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
		var utilisateur = utilisateurRepository.findByEmail( authentication.getName() );
		participantRepository.refuserInvitation( idInvitation, utilisateur.idUtilisateur() );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Invitation refusee." ) );
		return "redirect:/participant/equipe";
	}

	@PostMapping( "/equipe/invitation/annuler" )
	public String annulerInvitation(
			Authentication authentication,
			@RequestParam int idInvitation,
			RedirectAttributes ra ) {
		var chef = utilisateurRepository.findByEmail( authentication.getName() );
		participantRepository.annulerInvitation( idInvitation, chef.idUtilisateur() );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Invitation annulee." ) );
		return "redirect:/participant/equipe";
	}

	@PostMapping( "/equipe/retirer" )
	public String retirerMembre(
			Authentication authentication,
			@RequestParam Long idUtilisateur,
			RedirectAttributes ra ) {
		var chef = utilisateurRepository.findByEmail( authentication.getName() );
		var equipeId = participantRepository.findEquipeUtilisateur( chef.idUtilisateur() );
		if ( equipeId == null || !participantRepository.isChefEquipe( chef.idUtilisateur(), equipeId ) ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Vous n'etes pas chef d'equipe." ) );
			return "redirect:/participant/equipe";
		}
		try {
			participantRepository.retirerMembre( equipeId, idUtilisateur, chef.idUtilisateur() );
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
		var chef = utilisateurRepository.findByEmail( authentication.getName() );
		try {
			participantRepository.accepterDemande( idDemande, chef.idUtilisateur() );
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
		var chef = utilisateurRepository.findByEmail( authentication.getName() );
		participantRepository.refuserDemande( idDemande, chef.idUtilisateur() );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Demande refusee." ) );
		return "redirect:/participant/equipe";
	}

	@PostMapping( "/equipe/rejoindre" )
	public String demanderAdhesion(
			Authentication authentication,
			@RequestParam Long idEquipe,
			RedirectAttributes ra ) {
		var utilisateur = utilisateurRepository.findByEmail( authentication.getName() );
		try {
			participantRepository.demanderAdhesion( idEquipe, utilisateur.idUtilisateur() );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Demande envoyee au chef d'equipe." ) );
		} catch ( IllegalStateException e ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, e.getMessage() ) );
		}
		return "redirect:/programme";
	}

	@GetMapping( "/projet" )
	public String projet( Authentication authentication, Model model ) {
		var utilisateur = utilisateurRepository.findByEmail( authentication.getName() );
		var equipeId = participantRepository.findEquipeUtilisateur( utilisateur.idUtilisateur() );
		model.addAttribute( "projet", participantRepository.findProjetEquipeUtilisateur( utilisateur.idUtilisateur() ) );
		model.addAttribute( "estChef", equipeId != null && participantRepository.isChefEquipe( utilisateur.idUtilisateur(), equipeId ) );
		model.addAttribute( "soumissionsOuvertes", participantRepository.soumissionsOuvertes() );
		return "participant/projet.html";
	}

	@PostMapping( "/projet" )
	public String soumettreProjet(
			Authentication authentication,
			@RequestParam String titre,
			@RequestParam String description,
			RedirectAttributes ra ) {
		var utilisateur = utilisateurRepository.findByEmail( authentication.getName() );
		var equipeId = participantRepository.findEquipeUtilisateur( utilisateur.idUtilisateur() );
		if ( equipeId == null || !participantRepository.isChefEquipe( utilisateur.idUtilisateur(), equipeId ) ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Seul le chef d'equipe peut modifier le projet." ) );
			return "redirect:/participant/projet";
		}
		if ( !participantRepository.soumissionsOuvertes() ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Les soumissions sont fermees." ) );
			return "redirect:/participant/projet";
		}
		try {
			participantRepository.soumettreProjet( utilisateur.idUtilisateur(), titre.trim(), description.trim() );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Projet soumis." ) );
		} catch ( IllegalStateException e ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, e.getMessage() ) );
		}
		return "redirect:/participant/projet";
	}
}
