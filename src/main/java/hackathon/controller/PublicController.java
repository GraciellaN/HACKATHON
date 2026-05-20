package hackathon.controller;

import static hackathon.util.Alert.Color.INFO;
import static hackathon.util.Alert.Color.SUCCESS;
import static hackathon.util.Alert.Color.WARNING;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import hackathon.repository.UtilisateurRepository;
import hackathon.util.Alert;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class PublicController {

	private final UtilisateurRepository	utilisateurRepository;
	private final PasswordEncoder		passwordEncoder;

	// -------
	// Endpoints
	// -------

	// -------
	// home()

	@GetMapping( "/" )
	public String home() {
		return "public/accueil.html";
	}

	// -------
	// mentionsLegales()

	@GetMapping( "/mentions-legales" )
	public String mentionsLegales() {
		return "public/mentions-legales.html";
	}

	// -------
	// quiSommesNous()

	@GetMapping( "/qui-sommes-nous" )
	public String quiSommesNous() {
		return "public/qui-sommes-nous.html";
	}

	// -------
	// contact()

	@GetMapping( "/contact" )
	public String contact() {
		return "public/contact.html";
	}

	// -------
	// programme()

	@GetMapping( "/programme" )
	public String programme() {
		return "public/programme.html";
	}

	// -------
	// inscription()

	@GetMapping( "/inscription" )
	public String inscription() {
		return "public/inscription.html";
	}

	// -------
	// inscriptionSubmit()

	@PostMapping( "/inscription" )
	public String inscriptionSubmit(
			@RequestParam String nom,
			@RequestParam String prenom,
			@RequestParam String email,
			@RequestParam String password,
			@RequestParam String passwordConfirm,
			RedirectAttributes ra ) {

		if ( !password.equals( passwordConfirm ) ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Les mots de passe ne correspondent pas." ) );
			return "redirect:/inscription";
		}

		email = email.trim().toLowerCase();
		if ( !email.matches( "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$" ) ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Adresse e-mail invalide." ) );
			return "redirect:/inscription";
		}

		if ( utilisateurRepository.existsByEmail( email ) ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Cette adresse e-mail est deja utilisee." ) );
			return "redirect:/inscription";
		}

		utilisateurRepository.create(
				nom.trim(),
				prenom.trim(),
				email,
				passwordEncoder.encode( password ) );

		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Compte cree. Vous pouvez maintenant vous connecter." ) );
		return "redirect:/connexion";
	}

}
