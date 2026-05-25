package hackathon.repository;

import java.util.List;

import hackathon.dto.ConferenceView;

public interface ConferenceRepository {

	List<ConferenceView> findAllConferences();

	void saveConference( String id, String titre, String description, String lieu, String horaires, int idPartenaire );

	void deleteConference( String id );
}
