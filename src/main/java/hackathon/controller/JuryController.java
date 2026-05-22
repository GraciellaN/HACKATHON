package hackathon.controller;

import static hackathon.util.Alert.Color.DANGER;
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

import hackathon.repository.JuryRepository;
import hackathon.repository.UtilisateurRepository;
import hackathon.util.Alert;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RolesAllowed( { "JURY", "ADMIN" } )
@RequestMapping( "/jury" )
public class JuryController {

	private final UtilisateurRepository	utilisateurRepository;
	private final JuryRepository		juryRepository;

	@GetMapping
	public String accueilJury() {
		return "redirect:/jury/projets";
	}

	@GetMapping( "/projets" )
	public String projets( Authentication authentication, Model model ) {
		var utilisateur = utilisateurRepository.findByEmail( authentication.getName() );
		model.addAttribute( "projets", juryRepository.findProjetsAssignes( utilisateur.idUtilisateur() ) );
		return "jury/projets.html";
	}

	@GetMapping( "/evaluer" )
	public String evaluer(
			Authentication authentication,
			@RequestParam String idProjet,
			Model model ) {
		var utilisateur = utilisateurRepository.findByEmail( authentication.getName() );
		var projet = juryRepository.findProjetAssigne( idProjet, utilisateur.idUtilisateur() );
		if ( projet == null ) {
			return "redirect:/jury/projets";
		}
		model.addAttribute( "projet", projet );
		return "jury/evaluer.html";
	}

	@PostMapping( "/evaluer" )
	public String sauvegarderEvaluation(
			Authentication authentication,
			@RequestParam int idEvaluation,
			@RequestParam int note,
			@RequestParam( required = false, defaultValue = "" ) String commentaires,
			RedirectAttributes ra ) {
		if ( note < 0 || note > 20 ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "La note doit etre entre 0 et 20." ) );
			return "redirect:/jury/projets";
		}
		try {
			juryRepository.sauvegarderEvaluation( idEvaluation, note, commentaires.trim() );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Evaluation sauvegardee." ) );
		} catch ( Exception e ) {
			ra.addFlashAttribute( "alert", new Alert( DANGER, "Erreur : " + e.getMessage() ) );
		}
		return "redirect:/jury/projets";
	}

	@PostMapping( "/valider" )
	public String validerEvaluation(
			@RequestParam int idEvaluation,
			RedirectAttributes ra ) {
		juryRepository.validerEvaluation( idEvaluation );
		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Evaluation validee. Elle ne peut plus etre modifiee." ) );
		return "redirect:/jury/projets";
	}

	@GetMapping( "/classement" )
	public String classement( Model model ) {
		model.addAttribute( "classement", juryRepository.findClassementProvisoire() );
		return "jury/classement.html";
	}
}
