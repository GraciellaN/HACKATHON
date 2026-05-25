package hackathon.repository;

public interface RoleRepository {

	Integer findRoleId( String roleName );

	int ensureRole( String roleName );
}
