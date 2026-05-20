package hackathon.security;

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
				.roles( "USER" ).build();

		return userDetails;
	}

	private String normalizePassword( String password ) {
		if ( password.startsWith( "{" ) || password.startsWith( "$2a$" ) || password.startsWith( "$2b$" )
				|| password.startsWith( "$2y$" ) ) {
			return password;
		}
		return "{noop}" + password;
	}
}
