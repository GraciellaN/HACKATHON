package hackathon.repository;

import hackathon.dto.HackathonView;
import hackathon.dto.StatsView;

public interface HackathonRepository {

	HackathonView findHackathon();

	void saveHackathon( String nom, String dateDebut, String dateFin, String statut, String lieu );

	void toggleSoumissions( int idHackathon );

	boolean soumissionsOuvertes();

	void togglePublicationResultats( int idHackathon );

	boolean resultatsPublies();

	int ensureHackathon();

	StatsView findStats();
}
