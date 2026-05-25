package hackathon.service;

import java.util.List;

import org.springframework.stereotype.Service;

import hackathon.dto.MissionView;
import hackathon.repository.MissionRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BenevoleService {

	private final MissionRepository missionRepository;

	public List<MissionView> findMissionsBenevole( Long idBenevole ) {
		return missionRepository.findMissionsBenevole( idBenevole );
	}

	public void updateStatut( int idMission, Long idBenevole, String statut ) {
		if ( !List.of( "a_faire", "en_cours", "terminee" ).contains( statut ) ) {
			throw new IllegalArgumentException( "Statut de mission invalide." );
		}
		missionRepository.updateStatut( idMission, idBenevole, statut );
	}
}
