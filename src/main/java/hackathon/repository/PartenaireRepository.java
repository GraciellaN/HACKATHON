package hackathon.repository;

import java.util.List;

import hackathon.dto.PartenaireView;

public interface PartenaireRepository {

	List<PartenaireView> findAllPartenaires();

	void savePartenaire( int id, String nom, String type );

	void deletePartenaire( int id );
}
