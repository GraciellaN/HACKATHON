package hackathon.repository.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hackathon.repository.RoleRepository;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JdbcRoleRepository implements RoleRepository {

	private final JdbcTemplate jdbcTemplate;

	@Override
	public Integer findRoleId( String roleName ) {
		var roles = jdbcTemplate.queryForList(
				"SELECT id_role FROM role WHERE nom = ?",
				Integer.class,
				roleName );
		return roles.isEmpty() ? null : roles.get( 0 );
	}

	@Override
	public int ensureRole( String roleName ) {
		var idRole = findRoleId( roleName );
		if ( idRole != null ) {
			return idRole;
		}
		int nextId = nextId( "role", "id_role" );
		jdbcTemplate.update( "INSERT INTO role (id_role, nom) VALUES (?, ?)", nextId, roleName );
		return nextId;
	}

	private int nextId( String table, String idColumn ) {
		Integer nextId = jdbcTemplate.queryForObject(
				"SELECT COALESCE(MAX(" + idColumn + "), 0) + 1 FROM " + table,
				Integer.class );
		return nextId == null ? 1 : nextId;
	}
}
