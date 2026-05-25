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

import hackathon.service.BenevoleService;
import hackathon.service.UtilisateurService;
import hackathon.util.Alert;
import jakarta.annotation.security.RolesAllowed;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RolesAllowed( "BENEVOLE" )
@RequestMapping( "/benevole" )
public class BenevoleController {

	private final BenevoleService	benevoleService;
	private final UtilisateurService	utilisateurService;

	@GetMapping
	public String index( Authentication authentication, Model model ) {
		var utilisateur = utilisateurService.findByEmail( authentication.getName() );
		model.addAttribute( "missions", benevoleService.findMissionsBenevole( utilisateur.idUtilisateur() ) );
		return "benevole/index.html";
	}

	@PostMapping( "/missions/statut" )
	public String updateStatut(
			Authentication authentication,
			@RequestParam int idMission,
			@RequestParam String statut,
			RedirectAttributes ra ) {
		var utilisateur = utilisateurService.findByEmail( authentication.getName() );
		try {
			benevoleService.updateStatut( idMission, utilisateur.idUtilisateur(), statut );
			ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Statut mis a jour." ) );
		} catch ( IllegalArgumentException e ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, e.getMessage() ) );
		}
		return "redirect:/benevole";
	}
}
