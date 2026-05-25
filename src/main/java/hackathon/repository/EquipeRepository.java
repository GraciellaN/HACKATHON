package hackathon.repository;

import java.util.List;

import hackathon.dto.EquipeAccepteeView;
import hackathon.dto.EquipeAdminView;
import hackathon.dto.EquipeInfo;
import hackathon.dto.EquipeValidationView;
import hackathon.dto.MembreEquipe;
import hackathon.dto.MembreView;

public interface EquipeRepository {

	Long findEquipeUtilisateur( Long idUtilisateur );

	EquipeInfo findEquipeInfo( Long idEquipe );

	List<MembreView> findMembres( Long idEquipe );

	List<EquipeAccepteeView> findEquipesAcceptees();

	List<EquipeValidationView> findEquipesEnAttente();

	void validerInscriptionEquipe( int idEquipe );

	void refuserInscriptionEquipe( int idEquipe );

	List<EquipeAdminView> findAllEquipes();

	List<MembreEquipe> findMembresEquipe( int idEquipe );

	void dissoudreEquipe( int idEquipe );

	void qualifierEquipe( int idEquipe, boolean qualifiee );

	boolean isChefEquipe( Long idUtilisateur, Long idEquipe );

	boolean isEquipeQualifiee( Long idEquipe );

	void retirerMembre( Long idEquipe, Long idUtilisateurARetirer, Long idChef );

	void creerEquipe( Long idUtilisateur, String nomEquipe, String titre, String description );
}
