package hackathon.repository.jdbc;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hackathon.dto.UtilisateurJury;
import hackathon.repository.JuryUtilisateurRepository;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JdbcJuryUtilisateurRepository implements JuryUtilisateurRepository {

	private final JdbcTemplate jdbcTemplate;

	@Override
	public List<UtilisateurJury> findAllJurys() {
		return jdbcTemplate.query(
				"""
				SELECT DISTINCT u.id_utilisateur, u.nom, u.prenom
				FROM utilisateur u
				INNER JOIN participer p ON p.id_utilisateur = u.id_utilisateur
				INNER JOIN role r ON r.id_role = p.id_role
				WHERE LOWER(r.nom) = 'jury'
				ORDER BY u.nom
				""",
				(rs, i) -> new UtilisateurJury(
						rs.getLong( "id_utilisateur" ),
						rs.getString( "nom" ),
						rs.getString( "prenom" ) ) );
	}
}
