package hackathon.repository;

import java.util.List;

import hackathon.dto.ProjetAssigne;

public interface EvaluationRepository {

	List<ProjetAssigne> findProjetsAssignes( Long idJury );

	ProjetAssigne findProjetAssigne( String idProjet, Long idJury );

	void sauvegarderEvaluation( int idEvaluation, int note, String commentaires );

	void validerEvaluation( int idEvaluation );

	void assignerJury( String idProjet, Long idJury );
}
