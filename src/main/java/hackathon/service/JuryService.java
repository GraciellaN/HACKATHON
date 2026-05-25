package hackathon.service;

import java.util.List;

import org.springframework.stereotype.Service;

import hackathon.dto.ClassementView;
import hackathon.dto.ProjetAssigne;
import hackathon.repository.EvaluationRepository;
import hackathon.repository.ProjetRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JuryService {

	private final EvaluationRepository	evaluationRepository;
	private final ProjetRepository		projetRepository;

	public List<ProjetAssigne> findProjetsAssignes( Long idJury ) {
		return evaluationRepository.findProjetsAssignes( idJury );
	}

	public ProjetAssigne findProjetAssigne( String idProjet, Long idJury ) {
		return evaluationRepository.findProjetAssigne( idProjet, idJury );
	}

	public void sauvegarderEvaluation( int idEvaluation, int note, String commentaires ) {
		evaluationRepository.sauvegarderEvaluation( idEvaluation, note, commentaires );
	}

	public void validerEvaluation( int idEvaluation ) {
		evaluationRepository.validerEvaluation( idEvaluation );
	}

	public List<ClassementView> findClassementProvisoire() {
		return projetRepository.findClassementProvisoire();
	}
}
