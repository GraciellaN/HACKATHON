package hackathon.controller;

import static hackathon.util.Alert.Color.DANGER;
import static hackathon.util.Alert.Color.SUCCESS;
import static hackathon.util.Alert.Color.WARNING;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import hackathon.repository.AdminRepository;
import hackathon.repository.UtilisateurRepository;
import hackathon.util.Alert;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RolesAllowed( "ADMIN" )
@RequestMapping( "/admin" )
public class AdminController {

	private final UtilisateurRepository	utilisateurRepository;
	private final AdminRepository		adminRepository;

	@GetMapping
	public String accueilAdmin() {
		return "redirect:/admin/dashboard";
	}

	// ===== DASHBOARD =====

	@GetMapping( "/dashboard" )
	public String dashboard( Model model ) {
		model.addAttribute( "stats", adminRepository.findStats() );
		model.addAttribute( "hackathon", adminRepository.findHackathon() );
		return "admin/index.html";
	}

	// ===== UTILISATEURS =====

	@GetMapping( "/utilisateurs" )
	public String utilisateurs( Model model ) {
		model.addAttribute( "utilisateurs", utilisateurRepository.findAllForAdmin() );
		return "admin/utilisateurs.html";
	}

	@PostMapping( "/utilisateurs/jury/ajouter" )
	public String ajouterJury( @RequestParam Long idUtilisateur, RedirectAttributes ra ) {
		utilisateurRepository.assignRole( idUtilisateur, "Jury" );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Role jury ajoute." ) );
		return "redirect:/admin/utilisateurs";
	}

	@PostMapping( "/utilisateurs/jury/retirer" )
	public String retirerJury( @RequestParam Long idUtilisateur, RedirectAttributes ra ) {
		utilisateurRepository.removeRole( idUtilisateur, "Jury" );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Role jury retire." ) );
		return "redirect:/admin/utilisateurs";
	}

	// ===== HACKATHON =====

	@GetMapping( "/hackathon" )
	public String hackathon( Model model ) {
		model.addAttribute( "hackathon", adminRepository.findHackathon() );
		return "admin/hackathon.html";
	}

	@PostMapping( "/hackathon" )
	public String saveHackathon(
			@RequestParam String nom,
			@RequestParam String dateDebut,
			@RequestParam String dateFin,
			@RequestParam String statut,
			@RequestParam String lieu,
			RedirectAttributes ra ) {
		try {
			adminRepository.saveHackathon( nom.trim(), dateDebut, dateFin, statut, lieu.trim() );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Hackathon sauvegarde." ) );
		} catch ( Exception e ) {
			ra.addFlashAttribute( "alert", new Alert( DANGER, "Erreur : " + e.getMessage() ) );
		}
		return "redirect:/admin/hackathon";
	}

	@PostMapping( "/hackathon/soumissions" )
	public String toggleSoumissions( @RequestParam int idHackathon, RedirectAttributes ra ) {
		adminRepository.toggleSoumissions( idHackathon );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Soumissions mises a jour." ) );
		return "redirect:/admin/hackathon";
	}

	// ===== EQUIPES =====

	@GetMapping( "/equipes" )
	public String equipes( Model model ) {
		model.addAttribute( "equipes", adminRepository.findAllEquipes() );
		model.addAttribute( "enAttente", adminRepository.findEquipesEnAttente() );
		return "admin/equipes.html";
	}

	@PostMapping( "/equipes/valider" )
	public String validerEquipe( @RequestParam int idEquipe, RedirectAttributes ra ) {
		adminRepository.validerInscriptionEquipe( idEquipe );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Equipe validee. Elle est maintenant visible sur le programme." ) );
		return "redirect:/admin/equipes";
	}

	@PostMapping( "/equipes/refuser" )
	public String refuserEquipe( @RequestParam int idEquipe, RedirectAttributes ra ) {
		adminRepository.refuserInscriptionEquipe( idEquipe );
		ra.addFlashAttribute( "alert", new Alert( WARNING, "Inscription de l'equipe refusee." ) );
		return "redirect:/admin/equipes";
	}

	@GetMapping( "/equipes/membres" )
	public String membresEquipe( @RequestParam int idEquipe, Model model ) {
		model.addAttribute( "membres", adminRepository.findMembresEquipe( idEquipe ) );
		model.addAttribute( "idEquipe", idEquipe );
		model.addAttribute( "equipes", adminRepository.findAllEquipes() );
		return "admin/equipes.html";
	}

	@PostMapping( "/equipes/qualifier" )
	public String qualifierEquipe(
			@RequestParam int idEquipe,
			@RequestParam( defaultValue = "false" ) boolean qualifiee,
			RedirectAttributes ra ) {
		adminRepository.qualifierEquipe( idEquipe, qualifiee );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Statut de qualification mis a jour." ) );
		return "redirect:/admin/equipes";
	}

	@PostMapping( "/equipes/dissoudre" )
	public String dissoudreEquipe( @RequestParam int idEquipe, RedirectAttributes ra ) {
		try {
			adminRepository.dissoudreEquipe( idEquipe );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Equipe dissoute." ) );
		} catch ( Exception e ) {
			ra.addFlashAttribute( "alert", new Alert( DANGER, "Erreur : " + e.getMessage() ) );
		}
		return "redirect:/admin/equipes";
	}

	// ===== PROJETS =====

	@GetMapping( "/projets" )
	public String projets( Model model ) {
		model.addAttribute( "projets", adminRepository.findAllProjets() );
		model.addAttribute( "jurys", adminRepository.findAllJurys() );
		return "admin/projets.html";
	}

	@PostMapping( "/projets/score" )
	public String setScore(
			@RequestParam String idProjet,
			@RequestParam int score,
			RedirectAttributes ra ) {
		if ( score < 0 || score > 20 ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Le score doit etre entre 0 et 20." ) );
			return "redirect:/admin/projets";
		}
		adminRepository.setScore( idProjet, score );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Score mis a jour." ) );
		return "redirect:/admin/projets";
	}

	@PostMapping( "/projets/jury" )
	public String assignerJury(
			@RequestParam String idProjet,
			@RequestParam Long idJury,
			RedirectAttributes ra ) {
		adminRepository.assignerJury( idProjet, idJury );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Jury assigne." ) );
		return "redirect:/admin/projets";
	}

	// ===== PARTENAIRES =====

	@GetMapping( "/partenaires" )
	public String partenaires( Model model ) {
		model.addAttribute( "partenaires", adminRepository.findAllPartenaires() );
		return "admin/partenaires.html";
	}

	@PostMapping( "/partenaires/sauvegarder" )
	public String savePartenaire(
			@RequestParam( defaultValue = "0" ) int id,
			@RequestParam String nom,
			@RequestParam( required = false, defaultValue = "" ) String type,
			RedirectAttributes ra ) {
		adminRepository.savePartenaire( id, nom.trim(), type.trim() );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Partenaire sauvegarde." ) );
		return "redirect:/admin/partenaires";
	}

	@PostMapping( "/partenaires/supprimer" )
	public String deletePartenaire( @RequestParam int id, RedirectAttributes ra ) {
		try {
			adminRepository.deletePartenaire( id );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Partenaire supprime." ) );
		} catch ( Exception e ) {
			ra.addFlashAttribute( "alert", new Alert( DANGER, "Erreur : " + e.getMessage() ) );
		}
		return "redirect:/admin/partenaires";
	}

	// ===== CONFERENCES =====

	@GetMapping( "/conferences" )
	public String conferences( Model model ) {
		model.addAttribute( "conferences", adminRepository.findAllConferences() );
		model.addAttribute( "partenaires", adminRepository.findAllPartenaires() );
		return "admin/conferences.html";
	}

	@PostMapping( "/conferences/sauvegarder" )
	public String saveConference(
			@RequestParam( required = false, defaultValue = "" ) String id,
			@RequestParam String titre,
			@RequestParam( required = false, defaultValue = "" ) String horaires,
			@RequestParam int idPartenaire,
			RedirectAttributes ra ) {
		try {
			adminRepository.saveConference( id, titre.trim(), horaires, idPartenaire );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Conference sauvegardee." ) );
		} catch ( Exception e ) {
			ra.addFlashAttribute( "alert", new Alert( DANGER, "Erreur : " + e.getMessage() ) );
		}
		return "redirect:/admin/conferences";
	}

	@PostMapping( "/conferences/supprimer" )
	public String deleteConference( @RequestParam String id, RedirectAttributes ra ) {
		adminRepository.deleteConference( id );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Conference supprimee." ) );
		return "redirect:/admin/conferences";
	}
}
