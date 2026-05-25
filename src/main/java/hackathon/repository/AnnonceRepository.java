package hackathon.repository;

import java.util.List;

import hackathon.dto.AnnonceView;

public interface AnnonceRepository {

	List<AnnonceView> findAllAnnonces();

	void publierAnnonce( String titre, String message );

	void deleteAnnonce( int idAnnonce );
}
