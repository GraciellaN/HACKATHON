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

import hackathon.service.AdminService;
import hackathon.service.UtilisateurService;
import hackathon.util.Alert;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RolesAllowed( "ADMIN" )
@RequestMapping( "/admin" )
public class AdminController {

	private final UtilisateurService	utilisateurService;
	private final AdminService		adminService;

	@GetMapping
	public String accueilAdmin() {
		return "redirect:/admin/dashboard";
	}

	// ===== DASHBOARD =====

	@GetMapping( "/dashboard" )
	public String dashboard( Model model ) {
		model.addAttribute( "stats", adminService.findStats() );
		model.addAttribute( "hackathon", adminService.findHackathon() );
		return "admin/index.html";
	}

	// ===== UTILISATEURS =====

	@GetMapping( "/utilisateurs" )
	public String utilisateurs( Model model ) {
		model.addAttribute( "utilisateurs", utilisateurService.findAllForAdmin() );
		return "admin/utilisateurs.html";
	}

	@PostMapping( "/utilisateurs/jury/ajouter" )
	public String ajouterJury( @RequestParam Long idUtilisateur, RedirectAttributes ra ) {
		utilisateurService.assignRole( idUtilisateur, "Jury" );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Role jury ajoute." ) );
		return "redirect:/admin/utilisateurs";
	}

	@PostMapping( "/utilisateurs/jury/retirer" )
	public String retirerJury( @RequestParam Long idUtilisateur, RedirectAttributes ra ) {
		utilisateurService.removeRole( idUtilisateur, "Jury" );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Role jury retire." ) );
		return "redirect:/admin/utilisateurs";
	}

	@PostMapping( "/utilisateurs/benevole/ajouter" )
	public String ajouterBenevole( @RequestParam Long idUtilisateur, RedirectAttributes ra ) {
		utilisateurService.assignRole( idUtilisateur, "Benevole" );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Role benevole ajoute." ) );
		return "redirect:/admin/utilisateurs";
	}

	@PostMapping( "/utilisateurs/benevole/retirer" )
	public String retirerBenevole( @RequestParam Long idUtilisateur, RedirectAttributes ra ) {
		utilisateurService.removeRole( idUtilisateur, "Benevole" );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Role benevole retire." ) );
		return "redirect:/admin/utilisateurs";
	}

	// ===== HACKATHON =====

	@GetMapping( "/hackathon" )
	public String hackathon( Model model ) {
		model.addAttribute( "hackathon", adminService.findHackathon() );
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
			adminService.saveHackathon( nom.trim(), dateDebut, dateFin, statut, lieu.trim() );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Hackathon sauvegarde." ) );
		} catch ( Exception e ) {
			ra.addFlashAttribute( "alert", new Alert( DANGER, "Erreur : " + e.getMessage() ) );
		}
		return "redirect:/admin/hackathon";
	}

	@PostMapping( "/hackathon/soumissions" )
	public String toggleSoumissions( @RequestParam int idHackathon, RedirectAttributes ra ) {
		adminService.toggleSoumissions( idHackathon );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Soumissions mises a jour." ) );
		return "redirect:/admin/hackathon";
	}

	@PostMapping( "/resultats/publication" )
	public String togglePublicationResultats( @RequestParam int idHackathon, RedirectAttributes ra ) {
		adminService.togglePublicationResultats( idHackathon );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Publication des resultats mise a jour." ) );
		return "redirect:/admin/resultats";
	}

	// ===== EQUIPES =====

	@GetMapping( "/equipes" )
	public String equipes( Model model ) {
		model.addAttribute( "equipes", adminService.findAllEquipes() );
		model.addAttribute( "enAttente", adminService.findEquipesEnAttente() );
		return "admin/equipes.html";
	}

	@PostMapping( "/equipes/valider" )
	public String validerEquipe( @RequestParam int idEquipe, RedirectAttributes ra ) {
		adminService.validerInscriptionEquipe( idEquipe );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Equipe validee. Elle est maintenant visible sur le programme." ) );
		return "redirect:/admin/equipes";
	}

	@PostMapping( "/equipes/refuser" )
	public String refuserEquipe( @RequestParam int idEquipe, RedirectAttributes ra ) {
		adminService.refuserInscriptionEquipe( idEquipe );
		ra.addFlashAttribute( "alert", new Alert( WARNING, "Inscription de l'equipe refusee." ) );
		return "redirect:/admin/equipes";
	}

	@GetMapping( "/equipes/membres" )
	public String membresEquipe( @RequestParam int idEquipe, Model model ) {
		model.addAttribute( "membres", adminService.findMembresEquipe( idEquipe ) );
		model.addAttribute( "idEquipe", idEquipe );
		model.addAttribute( "equipes", adminService.findAllEquipes() );
		return "admin/equipes.html";
	}

	@PostMapping( "/equipes/qualifier" )
	public String qualifierEquipe(
			@RequestParam int idEquipe,
			@RequestParam( defaultValue = "false" ) boolean qualifiee,
			RedirectAttributes ra ) {
		adminService.qualifierEquipe( idEquipe, qualifiee );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Statut de qualification mis a jour." ) );
		return "redirect:/admin/equipes";
	}

	@PostMapping( "/equipes/dissoudre" )
	public String dissoudreEquipe( @RequestParam int idEquipe, RedirectAttributes ra ) {
		try {
			adminService.dissoudreEquipe( idEquipe );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Equipe dissoute." ) );
		} catch ( Exception e ) {
			ra.addFlashAttribute( "alert", new Alert( DANGER, "Erreur : " + e.getMessage() ) );
		}
		return "redirect:/admin/equipes";
	}

	// ===== PROJETS =====

	@GetMapping( "/projets" )
	public String projets( Model model ) {
		model.addAttribute( "projets", adminService.findAllProjets() );
		model.addAttribute( "jurys", adminService.findAllJurys() );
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
		adminService.setScore( idProjet, score );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Score mis a jour." ) );
		return "redirect:/admin/projets";
	}

	@PostMapping( "/projets/jury" )
	public String assignerJury(
			@RequestParam String idProjet,
			@RequestParam Long idJury,
			RedirectAttributes ra ) {
		adminService.assignerJury( idProjet, idJury );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Jury assigne." ) );
		return "redirect:/admin/projets";
	}

	@GetMapping( "/classement" )
	public String classement( Model model ) {
		model.addAttribute( "classement", adminService.findClassementProvisoire() );
		return "admin/classement.html";
	}

	@GetMapping( "/resultats" )
	public String resultats( Model model ) {
		model.addAttribute( "hackathon", adminService.findHackathon() );
		model.addAttribute( "resultats", adminService.findResultats() );
		return "admin/resultats.html";
	}

	// ===== PARTENAIRES =====

	@GetMapping( "/partenaires" )
	public String partenaires( Model model ) {
		model.addAttribute( "partenaires", adminService.findAllPartenaires() );
		return "admin/partenaires.html";
	}

	@PostMapping( "/partenaires/sauvegarder" )
	public String savePartenaire(
			@RequestParam( defaultValue = "0" ) int id,
			@RequestParam String nom,
			@RequestParam( required = false, defaultValue = "" ) String type,
			RedirectAttributes ra ) {
		adminService.savePartenaire( id, nom.trim(), type.trim() );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Partenaire sauvegarde." ) );
		return "redirect:/admin/partenaires";
	}

	@PostMapping( "/partenaires/supprimer" )
	public String deletePartenaire( @RequestParam int id, RedirectAttributes ra ) {
		try {
			adminService.deletePartenaire( id );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Partenaire supprime." ) );
		} catch ( Exception e ) {
			ra.addFlashAttribute( "alert", new Alert( DANGER, "Erreur : " + e.getMessage() ) );
		}
		return "redirect:/admin/partenaires";
	}

	// ===== CONFERENCES =====

	@GetMapping( "/conferences" )
	public String conferences( Model model ) {
		model.addAttribute( "conferences", adminService.findAllConferences() );
		model.addAttribute( "partenaires", adminService.findAllPartenaires() );
		return "admin/conferences.html";
	}

	@PostMapping( "/conferences/sauvegarder" )
	public String saveConference(
			@RequestParam( required = false, defaultValue = "" ) String id,
			@RequestParam String titre,
			@RequestParam( required = false, defaultValue = "" ) String description,
			@RequestParam( required = false, defaultValue = "" ) String lieu,
			@RequestParam( required = false, defaultValue = "" ) String horaires,
			@RequestParam int idPartenaire,
			RedirectAttributes ra ) {
		try {
			adminService.saveConference( id, titre.trim(), description.trim(), lieu.trim(), horaires, idPartenaire );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Conference sauvegardee." ) );
		} catch ( Exception e ) {
			ra.addFlashAttribute( "alert", new Alert( DANGER, "Erreur : " + e.getMessage() ) );
		}
		return "redirect:/admin/conferences";
	}

	@PostMapping( "/conferences/supprimer" )
	public String deleteConference( @RequestParam String id, RedirectAttributes ra ) {
		adminService.deleteConference( id );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Conference supprimee." ) );
		return "redirect:/admin/conferences";
	}

	// ===== MISSIONS BENEVOLES =====

	@GetMapping( "/missions" )
	public String missions( Model model ) {
		model.addAttribute( "missions", adminService.findAllMissions() );
		model.addAttribute( "benevoles", adminService.findAllBenevoles() );
		return "admin/missions.html";
	}

	@PostMapping( "/missions/sauvegarder" )
	public String saveMission(
			@RequestParam( defaultValue = "0" ) int idMission,
			@RequestParam String titre,
			@RequestParam( required = false, defaultValue = "" ) String description,
			@RequestParam( required = false, defaultValue = "" ) String lieu,
			@RequestParam( required = false, defaultValue = "" ) String horaires,
			@RequestParam( required = false ) Long idBenevole,
			RedirectAttributes ra ) {
		adminService.saveMission( idMission, titre.trim(), description.trim(), lieu.trim(), horaires, idBenevole );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Mission sauvegardee." ) );
		return "redirect:/admin/missions";
	}

	@PostMapping( "/missions/supprimer" )
	public String deleteMission( @RequestParam int idMission, RedirectAttributes ra ) {
		adminService.deleteMission( idMission );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Mission supprimee." ) );
		return "redirect:/admin/missions";
	}

	// ===== ANNONCES =====

	@GetMapping( "/annonces" )
	public String annonces( Model model ) {
		model.addAttribute( "annonces", adminService.findAllAnnonces() );
		return "admin/annonces.html";
	}

	@PostMapping( "/annonces/publier" )
	public String publierAnnonce(
			@RequestParam String titre,
			@RequestParam String message,
			RedirectAttributes ra ) {
		adminService.publierAnnonce( titre.trim(), message.trim() );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Annonce publiee." ) );
		return "redirect:/admin/annonces";
	}

	@PostMapping( "/annonces/supprimer" )
	public String deleteAnnonce( @RequestParam int idAnnonce, RedirectAttributes ra ) {
		adminService.deleteAnnonce( idAnnonce );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Annonce supprimee." ) );
		return "redirect:/admin/annonces";
	}
}
