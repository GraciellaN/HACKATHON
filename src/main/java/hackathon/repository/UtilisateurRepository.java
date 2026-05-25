package hackathon.repository;

import java.util.List;

import hackathon.dto.UtilisateurAdminView;
import hackathon.dto.UtilisateurAuth;

public interface UtilisateurRepository {

	UtilisateurAuth findByEmail( String email );

	UtilisateurAuth findById( Long idUtilisateur );

	boolean existsByEmail( String email );

	boolean existsByEmailExceptId( String email, Long idUtilisateur );

	Long create( String nom, String prenom, String email, String encodedPassword );

	void updateProfile( Long idUtilisateur, String nom, String prenom, String email, String encodedPassword );

	List<UtilisateurAdminView> findAllForAdmin();

	List<String> findRoleNames( Long idUtilisateur );

	void assignRole( Long idUtilisateur, String roleName );

	void removeRole( Long idUtilisateur, String roleName );
}
