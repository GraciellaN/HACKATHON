package hackathon.controller;

import static hackathon.util.Alert.Color.INFO;
import static org.springframework.security.web.context.HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.RememberMeServices;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import hackathon.util.Alert;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class PublicController {

	// -------
	// Champs
	// -------

	private final UserDetailsService	userDetailsService;
	private final RememberMeServices	rememberMeServices;

	private boolean autoConnect = true; // true -> active l'autoconnexion

	// -------
	// Endpoints
	// -------

	// -------
	// home()

	@GetMapping( "/" )
	public String home( HttpServletRequest request, HttpServletResponse response ) {

		// Connexion automatique avec le compe admin
		var	session	= request.getSession( true );
		var	sc		= (SecurityContext) session.getAttribute( SPRING_SECURITY_CONTEXT_KEY );
		if ( sc == null && autoConnect ) {
			var	userDetails	= userDetailsService.loadUserByUsername( "admin" );
			var	authReq		= new UsernamePasswordAuthenticationToken( userDetails, null,
					userDetails.getAuthorities() );
			rememberMeServices.loginSuccess( request, response, authReq );
			sc = SecurityContextHolder.getContext();
			sc.setAuthentication( authReq );
			session.setAttribute( SPRING_SECURITY_CONTEXT_KEY, sc );
		}

		autoConnect = false;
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
	public String inscriptionSubmit( RedirectAttributes ra ) {
		ra.addFlashAttribute( "alert",
				new Alert( INFO, "L'inscription sera enregistree quand la base de donnees sera branchee." ) );
		return "redirect:/inscription";
	}

}
