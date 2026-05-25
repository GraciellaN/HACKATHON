package hackathon.repository;

import java.util.List;

import hackathon.dto.BenevoleView;
import hackathon.dto.MissionView;

public interface MissionRepository {

	List<MissionView> findAllMissions();

	List<MissionView> findMissionsBenevole( Long idBenevole );

	List<BenevoleView> findAllBenevoles();

	void saveMission( int idMission, String titre, String description, String lieu, String horaires, Long idBenevole );

	void updateStatut( int idMission, Long idBenevole, String statut );

	void deleteMission( int idMission );
}
