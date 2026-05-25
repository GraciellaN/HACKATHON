package hackathon.service;

import java.util.List;

import org.springframework.stereotype.Service;

import hackathon.dto.AnnonceView;
import hackathon.dto.BenevoleView;
import hackathon.dto.ConferenceView;
import hackathon.dto.EquipeAdminView;
import hackathon.dto.EquipeValidationView;
import hackathon.dto.HackathonView;
import hackathon.dto.MembreEquipe;
import hackathon.dto.MissionView;
import hackathon.dto.PartenaireView;
import hackathon.dto.ProjetAdminView;
import hackathon.dto.StatsView;
import hackathon.dto.UtilisateurJury;
import hackathon.dto.ClassementView;
import hackathon.dto.ResultatProjet;
import hackathon.repository.AnnonceRepository;
import hackathon.repository.ConferenceRepository;
import hackathon.repository.EquipeRepository;
import hackathon.repository.EvaluationRepository;
import hackathon.repository.HackathonRepository;
import hackathon.repository.JuryUtilisateurRepository;
import hackathon.repository.MissionRepository;
import hackathon.repository.PartenaireRepository;
import hackathon.repository.ProjetRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {

	private final HackathonRepository			hackathonRepository;
	private final EquipeRepository				equipeRepository;
	private final ProjetRepository				projetRepository;
	private final EvaluationRepository			evaluationRepository;
	private final PartenaireRepository			partenaireRepository;
	private final ConferenceRepository			conferenceRepository;
	private final JuryUtilisateurRepository	juryUtilisateurRepository;
	private final MissionRepository			missionRepository;
	private final AnnonceRepository			annonceRepository;

	public StatsView findStats() {
		return hackathonRepository.findStats();
	}

	public HackathonView findHackathon() {
		return hackathonRepository.findHackathon();
	}

	public void saveHackathon( String nom, String dateDebut, String dateFin, String statut, String lieu ) {
		hackathonRepository.saveHackathon( nom, dateDebut, dateFin, statut, lieu );
	}

	public void toggleSoumissions( int idHackathon ) {
		hackathonRepository.toggleSoumissions( idHackathon );
	}

	public void togglePublicationResultats( int idHackathon ) {
		hackathonRepository.togglePublicationResultats( idHackathon );
	}

	public List<EquipeValidationView> findEquipesEnAttente() {
		return equipeRepository.findEquipesEnAttente();
	}

	public void validerInscriptionEquipe( int idEquipe ) {
		equipeRepository.validerInscriptionEquipe( idEquipe );
	}

	public void refuserInscriptionEquipe( int idEquipe ) {
		equipeRepository.refuserInscriptionEquipe( idEquipe );
	}

	public List<EquipeAdminView> findAllEquipes() {
		return equipeRepository.findAllEquipes();
	}

	public List<MembreEquipe> findMembresEquipe( int idEquipe ) {
		return equipeRepository.findMembresEquipe( idEquipe );
	}

	public void dissoudreEquipe( int idEquipe ) {
		equipeRepository.dissoudreEquipe( idEquipe );
	}

	public void qualifierEquipe( int idEquipe, boolean qualifiee ) {
		equipeRepository.qualifierEquipe( idEquipe, qualifiee );
	}

	public List<ProjetAdminView> findAllProjets() {
		return projetRepository.findAllProjets();
	}

	public void setScore( String idProjet, int score ) {
		projetRepository.setScore( idProjet, score );
	}

	public List<ResultatProjet> findResultats() {
		return projetRepository.findResultats();
	}

	public List<ClassementView> findClassementProvisoire() {
		return projetRepository.findClassementProvisoire();
	}

	public void assignerJury( String idProjet, Long idJury ) {
		evaluationRepository.assignerJury( idProjet, idJury );
	}

	public List<UtilisateurJury> findAllJurys() {
		return juryUtilisateurRepository.findAllJurys();
	}

	public List<PartenaireView> findAllPartenaires() {
		return partenaireRepository.findAllPartenaires();
	}

	public void savePartenaire( int id, String nom, String type ) {
		partenaireRepository.savePartenaire( id, nom, type );
	}

	public void deletePartenaire( int id ) {
		partenaireRepository.deletePartenaire( id );
	}

	public List<ConferenceView> findAllConferences() {
		return conferenceRepository.findAllConferences();
	}

	public void saveConference( String id, String titre, String description, String lieu, String horaires, int idPartenaire ) {
		conferenceRepository.saveConference( id, titre, description, lieu, horaires, idPartenaire );
	}

	public void deleteConference( String id ) {
		conferenceRepository.deleteConference( id );
	}

	public List<MissionView> findAllMissions() {
		return missionRepository.findAllMissions();
	}

	public List<BenevoleView> findAllBenevoles() {
		return missionRepository.findAllBenevoles();
	}

	public void saveMission( int idMission, String titre, String description, String lieu, String horaires, Long idBenevole ) {
		missionRepository.saveMission( idMission, titre, description, lieu, horaires, idBenevole );
	}

	public void deleteMission( int idMission ) {
		missionRepository.deleteMission( idMission );
	}

	public List<AnnonceView> findAllAnnonces() {
		return annonceRepository.findAllAnnonces();
	}

	public void publierAnnonce( String titre, String message ) {
		annonceRepository.publierAnnonce( titre, message );
	}

	public void deleteAnnonce( int idAnnonce ) {
		annonceRepository.deleteAnnonce( idAnnonce );
	}
}
