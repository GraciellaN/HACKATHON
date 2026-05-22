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
		var	passwordColumn	= getPasswordColumn();
		var	sql				= "SELECT id_utilisateur, nom, prenom, email, " + passwordColumn
				+ " FROM utilisateur WHERE email = ?";
		var	utilisateurs	= jdbcTemplate.query( sql, this::mapUtilisateurAuth, email );
		return utilisateurs.isEmpty() ? null : utilisateurs.get( 0 );
	}

	public UtilisateurAuth findById( Long idUtilisateur ) {
		var	passwordColumn	= getPasswordColumn();
		var	sql				= "SELECT id_utilisateur, nom, prenom, email, " + passwordColumn
				+ " FROM utilisateur WHERE id_utilisateur = ?";
		var	utilisateurs	= jdbcTemplate.query( sql, this::mapUtilisateurAuth, idUtilisateur );
		return utilisateurs.isEmpty() ? null : utilisateurs.get( 0 );
	}

	public boolean existsByEmail( String email ) {
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM utilisateur WHERE email = ?",
				Integer.class,
				email );
		return count != null && count > 0;
	}

	public boolean existsByEmailExceptId( String email, Long idUtilisateur ) {
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM utilisateur WHERE email = ? AND id_utilisateur <> ?",
				Integer.class,
				email,
				idUtilisateur );
		return count != null && count > 0;
	}

	public Long create( String nom, String prenom, String email, String encodedPassword ) {
		var	passwordColumn	= getPasswordColumn();
		var	nextId			= nextId();
		var	sql				= "INSERT INTO utilisateur (id_utilisateur, nom, prenom, email, competence, "
				+ passwordColumn
				+ ") VALUES (?, ?, ?, ?, ?, ?)";
		jdbcTemplate.update( sql, nextId, nom, prenom, email, null, encodedPassword );
		return (long) nextId;
	}

	public void updateProfile( Long idUtilisateur, String nom, String prenom, String email, String encodedPassword ) {
		var passwordColumn = getPasswordColumn();
		if ( encodedPassword == null || encodedPassword.isBlank() ) {
			jdbcTemplate.update(
					"UPDATE utilisateur SET nom = ?, prenom = ?, email = ? WHERE id_utilisateur = ?",
					nom,
					prenom,
					email,
					idUtilisateur );
		} else {
			jdbcTemplate.update(
					"UPDATE utilisateur SET nom = ?, prenom = ?, email = ?, " + passwordColumn
							+ " = ? WHERE id_utilisateur = ?",
					nom,
					prenom,
					email,
					encodedPassword,
					idUtilisateur );
		}
	}

	private int nextId() {
		Integer nextId = jdbcTemplate.queryForObject(
				"SELECT COALESCE(MAX(id_utilisateur), 0) + 1 FROM utilisateur",
				Integer.class );
		return nextId == null ? 1 : nextId;
	}

	public List<UtilisateurAdminView> findAllForAdmin() {
		return jdbcTemplate.query(
				"""
						SELECT u.id_utilisateur, u.nom, u.prenom, u.email,
						       COALESCE(string_agg(DISTINCT r.nom, ', ' ORDER BY r.nom), '') AS roles
						FROM utilisateur u
						LEFT JOIN participer p ON p.id_utilisateur = u.id_utilisateur
						LEFT JOIN role r ON r.id_role = p.id_role
						GROUP BY u.id_utilisateur, u.nom, u.prenom, u.email
						ORDER BY u.nom, u.prenom, u.email
						""",
				( rs, rowNum ) -> new UtilisateurAdminView(
						rs.getLong( "id_utilisateur" ),
						rs.getString( "nom" ),
						rs.getString( "prenom" ),
						rs.getString( "email" ),
						rs.getString( "roles" ) ) );
	}

	public List<String> findRoleNames( Long idUtilisateur ) {
		return jdbcTemplate.queryForList(
				"""
						SELECT DISTINCT r.nom
						FROM participer p
						INNER JOIN role r ON r.id_role = p.id_role
						WHERE p.id_utilisateur = ?
						""",
				String.class,
				idUtilisateur );
	}

	public void assignRole( Long idUtilisateur, String roleName ) {
		var		idHackathon	= ensureHackathon();
		var		idRole		= ensureRole( roleName );
		Integer	count		= jdbcTemplate.queryForObject(
				"""
						SELECT COUNT(*)
						FROM participer
						WHERE id_utilisateur = ? AND id_hackathon = ? AND id_role = ?
						""",
				Integer.class,
				idUtilisateur,
				idHackathon,
				idRole );
		if ( count == null || count == 0 ) {
			jdbcTemplate.update(
					"INSERT INTO participer (id_utilisateur, id_hackathon, id_role) VALUES (?, ?, ?)",
					idUtilisateur,
					idHackathon,
					idRole );
		}
	}

	public void removeRole( Long idUtilisateur, String roleName ) {
		var idRole = findRoleId( roleName );
		if ( idRole != null ) {
			jdbcTemplate.update(
					"DELETE FROM participer WHERE id_utilisateur = ? AND id_role = ?",
					idUtilisateur,
					idRole );
		}
	}

	private int ensureHackathon() {
		Integer count = jdbcTemplate.queryForObject( "SELECT COUNT(*) FROM hackathon", Integer.class );
		if ( count != null && count > 0 ) {
			return jdbcTemplate.queryForObject(
					"SELECT id_hackathon FROM hackathon ORDER BY id_hackathon LIMIT 1",
					Integer.class );
		}

		jdbcTemplate.update(
				"""
						INSERT INTO hackathon (id_hackathon, nom, date_debut, date_fin, statut, lieu)
						VALUES (1, 'Hackat''School', CURRENT_DATE, CURRENT_DATE + 2, 'En cours', 'Campus')
						""" );
		return 1;
	}

	private int ensureRole( String roleName ) {
		var idRole = findRoleId( roleName );
		if ( idRole != null ) {
			return idRole;
		}

		int nextId = nextId( "role", "id_role" );
		jdbcTemplate.update( "INSERT INTO role (id_role, nom) VALUES (?, ?)", nextId, roleName );
		return nextId;
	}

	private Integer findRoleId( String roleName ) {
		var roles = jdbcTemplate.queryForList(
				"SELECT id_role FROM role WHERE nom = ?",
				Integer.class,
				roleName );
		return roles.isEmpty() ? null : roles.get( 0 );
	}

	private int nextId( String table, String idColumn ) {
		Integer nextId = jdbcTemplate.queryForObject(
				"SELECT COALESCE(MAX(" + idColumn + "), 0) + 1 FROM " + table,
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

	public record UtilisateurAdminView(
			Long idUtilisateur,
			String nom,
			String prenom,
			String email,
			String roles ) {
	}
}
