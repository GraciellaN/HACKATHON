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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import hackathon.repository.UtilisateurRepository;
import hackathon.util.Alert;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping( "/profil" )
public class ProfilController {

	private final UtilisateurRepository	utilisateurRepository;
	private final PasswordEncoder		passwordEncoder;
	private final UserDetailsService		userDetailsService;

	@GetMapping
	public String profil( Authentication authentication, Model model ) {
		var utilisateur = utilisateurRepository.findByEmail( authentication.getName() );
		model.addAttribute( "utilisateur", utilisateur );
		model.addAttribute( "roles", utilisateurRepository.findRoleNames( utilisateur.idUtilisateur() ) );
		return "utilisateur/profil.html";
	}

	@PostMapping
	public String modifierProfil(
			Authentication authentication,
			@RequestParam Long idUtilisateur,
			@RequestParam String nom,
			@RequestParam String prenom,
			@RequestParam String email,
			@RequestParam String password,
			@RequestParam String passwordConfirm,
			RedirectAttributes ra ) {

		var utilisateurActuel = utilisateurRepository.findByEmail( authentication.getName() );
		if ( utilisateurActuel == null || !utilisateurActuel.idUtilisateur().equals( idUtilisateur ) ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Profil introuvable." ) );
			return "redirect:/profil";
		}

		email = email.trim().toLowerCase();
		if ( !email.matches( "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$" ) ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Adresse e-mail invalide." ) );
			return "redirect:/profil";
		}

		if ( utilisateurRepository.existsByEmailExceptId( email, idUtilisateur ) ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Cette adresse e-mail est deja utilisee." ) );
			return "redirect:/profil";
		}

		if ( !password.isBlank() && !password.equals( passwordConfirm ) ) {
			ra.addFlashAttribute( "alert", new Alert( WARNING, "Les mots de passe ne correspondent pas." ) );
			return "redirect:/profil";
		}

		utilisateurRepository.updateProfile(
				idUtilisateur,
				nom.trim(),
				prenom.trim(),
				email,
				password.isBlank() ? null : passwordEncoder.encode( password ) );

		var userDetails = userDetailsService.loadUserByUsername( email );
		var authReq = new UsernamePasswordAuthenticationToken( userDetails, null, userDetails.getAuthorities() );
		SecurityContextHolder.getContext().setAuthentication( authReq );

		ra.addFlashAttribute( "alert", new Alert( SUCCESS, "Profil mis a jour." ) );
		return "redirect:/profil";
	}
}
