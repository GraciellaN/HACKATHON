package hackathon.repository;

import java.util.List;

import hackathon.dto.ClassementView;
import hackathon.dto.ProjetAdminView;
import hackathon.dto.ProjetEquipe;
import hackathon.dto.ResultatProjet;

public interface ProjetRepository {

	List<ProjetAdminView> findAllProjets();

	void setScore( String idProjet, int score );

	ProjetEquipe findProjetEquipeUtilisateur( Long idUtilisateur );

	void soumettreProjet( Long idUtilisateur, String titre, String description );

	List<ResultatProjet> findResultats();

	List<ClassementView> findClassementProvisoire();
}
