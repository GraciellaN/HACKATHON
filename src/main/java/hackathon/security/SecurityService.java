package hackathon.security;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import hackathon.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SecurityService implements UserDetailsService {

	private final UtilisateurRepository utilisateurRepository;

	@Override
	public UserDetails loadUserByUsername( String username ) throws UsernameNotFoundException {

		var utilisateur = utilisateurRepository.findByEmail( username );
		if ( utilisateur == null ) {
			throw new UsernameNotFoundException( "Le compte '" + username + "' n'existe pas" );
		}

		UserDetails userDetails = User.withUsername( utilisateur.email() ).password( normalizePassword( utilisateur.motDePasse() ) )
				.roles( rolesFor( utilisateur.idUtilisateur(), utilisateur.email() ) ).build();

		return userDetails;
	}

	private String[] rolesFor( Long idUtilisateur, String email ) {
		List<String> roles = new ArrayList<>();
		roles.add( "USER" );

		for ( var role : utilisateurRepository.findRoleNames( idUtilisateur ) ) {
			var normalized = normalizeRoleName( role );
			if ( !normalized.isBlank() && !roles.contains( normalized ) ) {
				roles.add( normalized );
			}
		}

		if ( email.equalsIgnoreCase( "admin@mail.com" ) && !roles.contains( "ADMIN" ) ) {
			roles.add( "ADMIN" );
		}

		return roles.toArray( new String[] {} );
	}

	private String normalizeRoleName( String role ) {
		return switch ( role.toLowerCase( Locale.ROOT ) ) {
			case "administrateur", "admin" -> "ADMIN";
			case "jury" -> "JURY";
			case "mentor" -> "MENTOR";
			case "benevole", "bénévole" -> "BENEVOLE";
			case "chef d'equipe", "chef d’équipe", "chef de projet" -> "CHEF_EQUIPE";
			case "participant" -> "PARTICIPANT";
			default -> "";
		};
	}

	private String normalizePassword( String password ) {
		if ( password.startsWith( "{" ) || password.startsWith( "$2a$" ) || password.startsWith( "$2b$" )
				|| password.startsWith( "$2y$" ) ) {
			return password;
		}
		return "{noop}" + password;
	}
}
