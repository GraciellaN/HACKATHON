package hackathon.controller;

import static hackathon.util.Alert.Color.SUCCESS;
import static hackathon.util.Alert.Color.WARNING;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import hackathon.repository.AdminRepository;
import hackathon.repository.ParticipantRepository;
import hackathon.repository.UtilisateurRepository;
import hackathon.util.Alert;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class PublicController {

	private final UtilisateurRepository	utilisateurRepository;
	private final PasswordEncoder		passwordEncoder;
	private final AdminRepository		adminRepository;
	private final ParticipantRepository	participantRepository;
	private final UserDetailsService	userDetailsService;

	@GetMapping( "/" )
	public String home() {
		return "public/accueil.html";
	}

	@GetMapping( "/mentions-legales" )
	public String mentionsLegales() {
		return "public/mentions-legales.html";
	}

	@GetMapping( "/qui-sommes-nous" )
	public String quiSommesNous() {
		return "public/qui-sommes-nous.html";
	}

	@GetMapping( "/contact" )
	public String contact() {
		return "public/contact.html";
	}

	@GetMapping( "/programme" )
	public String programme( Model model ) {
		model.addAttribute( "hackathon", adminRepository.findHackathon() );
		model.addAttribute( "conferences", adminRepository.findAllConferences() );
		model.addAttribute( "equipes", participantRepository.findEquipesAcceptees() );
		return "public/programme.html";
	}

	@PostMapping( "/programme/inscrire" )
	public String inscrireAuHackathon( Authentication authentication, RedirectAttributes ra ) {
		var utilisateur = utilisateurRepository.findByEmail( authentication.getName() );
		utilisateurRepository.assignRole( utilisateur.idUtilisateur(), "Participant" );

		var userDetails = userDetailsService.loadUserByUsername( authentication.getName() );
		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken( userDetails, null, userDetails.getAuthorities() ) );

		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Vous etes maintenant inscrit au hackathon !" ) );
		return "redirect:/programme";
	}

	@GetMapping( "/inscription" )
	public String inscription() {
		return "public/inscription.html";
	}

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

		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Compte cree. Connectez-vous puis inscrivez-vous au hackathon depuis le programme." ) );
		return "redirect:/connexion";
	}

}
