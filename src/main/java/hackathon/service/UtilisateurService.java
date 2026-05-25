package hackathon.service;

import java.util.List;

import org.springframework.stereotype.Service;

import hackathon.dto.UtilisateurAdminView;
import hackathon.dto.UtilisateurAuth;
import hackathon.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UtilisateurService {

	private final UtilisateurRepository utilisateurRepository;

	public UtilisateurAuth findByEmail( String email ) {
		return utilisateurRepository.findByEmail( email );
	}

	public UtilisateurAuth findById( Long idUtilisateur ) {
		return utilisateurRepository.findById( idUtilisateur );
	}

	public boolean existsByEmail( String email ) {
		return utilisateurRepository.existsByEmail( email );
	}

	public boolean existsByEmailExceptId( String email, Long idUtilisateur ) {
		return utilisateurRepository.existsByEmailExceptId( email, idUtilisateur );
	}

	public Long create( String nom, String prenom, String email, String encodedPassword ) {
		return utilisateurRepository.create( nom, prenom, email, encodedPassword );
	}

	public void updateProfile( Long idUtilisateur, String nom, String prenom, String email, String encodedPassword ) {
		utilisateurRepository.updateProfile( idUtilisateur, nom, prenom, email, encodedPassword );
	}

	public List<UtilisateurAdminView> findAllForAdmin() {
		return utilisateurRepository.findAllForAdmin();
	}

	public List<String> findRoleNames( Long idUtilisateur ) {
		return utilisateurRepository.findRoleNames( idUtilisateur );
	}

	public void assignRole( Long idUtilisateur, String roleName ) {
		utilisateurRepository.assignRole( idUtilisateur, roleName );
	}

	public void removeRole( Long idUtilisateur, String roleName ) {
		utilisateurRepository.removeRole( idUtilisateur, roleName );
	}
}
