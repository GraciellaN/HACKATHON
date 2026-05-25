package hackathon.repository;

import java.util.List;

import hackathon.dto.DemandeView;

public interface DemandeAdhesionRepository {

	void demanderAdhesion( Long idEquipe, Long idUtilisateur );

	List<DemandeView> findDemandesRecues( Long idEquipe );

	void accepterDemande( int idDemande, Long idChef );

	void refuserDemande( int idDemande, Long idChef );
}
