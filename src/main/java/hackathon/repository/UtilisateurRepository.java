package hackathon.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class UtilisateurRepository {

	private final JdbcTemplate jdbcTemplate;

	public UtilisateurAuth findByEmail( String email ) {
		var passwordColumn = getPasswordColumn();
		var sql = "SELECT id_utilisateur, nom, prenom, email, " + passwordColumn
				+ " FROM utilisateur WHERE email = ?";
		var utilisateurs = jdbcTemplate.query( sql, this::mapUtilisateurAuth, email );
		return utilisateurs.isEmpty() ? null : utilisateurs.get( 0 );
	}

	public boolean existsByEmail( String email ) {
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM utilisateur WHERE email = ?",
				Integer.class,
				email );
		return count != null && count > 0;
	}

	public void create( String nom, String prenom, String email, String encodedPassword ) {
		var passwordColumn = getPasswordColumn();
		var nextId = nextId();
		var sql = "INSERT INTO utilisateur (id_utilisateur, nom, prenom, email, competence, " + passwordColumn
				+ ") VALUES (?, ?, ?, ?, ?, ?)";
		jdbcTemplate.update( sql, nextId, nom, prenom, email, null, encodedPassword );
	}

	private int nextId() {
		Integer nextId = jdbcTemplate.queryForObject(
				"SELECT COALESCE(MAX(id_utilisateur), 0) + 1 FROM utilisateur",
				Integer.class );
		return nextId == null ? 1 : nextId;
	}

	private String getPasswordColumn() {
		List<String> columns = jdbcTemplate.queryForList(
				"""
				SELECT column_name
				FROM information_schema.columns
				WHERE table_schema = current_schema()
				  AND table_name = 'utilisateur'
				  AND column_name IN ('mot_de_passe', 'mot_de_pass')
				ORDER BY CASE column_name WHEN 'mot_de_passe' THEN 1 ELSE 2 END
				""",
				String.class );

		if ( columns.isEmpty() ) {
			throw new IllegalStateException( "Colonne mot de passe introuvable dans la table utilisateur" );
		}
		return columns.get( 0 );
	}

	private UtilisateurAuth mapUtilisateurAuth( ResultSet rs, int rowNum ) throws SQLException {
		String password = readFirstAvailable( rs, "mot_de_passe", "mot_de_pass" );
		return new UtilisateurAuth(
				rs.getLong( "id_utilisateur" ),
				rs.getString( "nom" ),
				rs.getString( "prenom" ),
				rs.getString( "email" ),
				password );
	}

	private String readFirstAvailable( ResultSet rs, String... columns ) throws SQLException {
		for ( var column : columns ) {
			try {
				return rs.getString( column );
			} catch ( SQLException e ) {
				// La base peut contenir mot_de_passe ou mot_de_pass selon la version du MLD.
			}
		}
		throw new SQLException( "Colonne mot de passe introuvable" );
	}

	public record UtilisateurAuth(
			Long idUtilisateur,
			String nom,
			String prenom,
			String email,
			String motDePasse ) {
	}
}
