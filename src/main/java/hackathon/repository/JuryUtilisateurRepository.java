package hackathon.repository;

import java.util.List;

import hackathon.dto.UtilisateurJury;

public interface JuryUtilisateurRepository {

	List<UtilisateurJury> findAllJurys();
}
