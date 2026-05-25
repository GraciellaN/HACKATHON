package hackathon.service;

import java.util.List;

import org.springframework.stereotype.Service;

import hackathon.dto.AnnonceView;
import hackathon.dto.DemandeView;
import hackathon.dto.EquipeAccepteeView;
import hackathon.dto.EquipeInfo;
import hackathon.dto.InvitationEnvoyeeView;
import hackathon.dto.InvitationRecueView;
import hackathon.dto.MembreView;
import hackathon.dto.ProjetEquipe;
import hackathon.dto.ResultatProjet;
import hackathon.repository.DemandeAdhesionRepository;
import hackathon.repository.AnnonceRepository;
import hackathon.repository.EquipeRepository;
import hackathon.repository.HackathonRepository;
import hackathon.repository.InvitationRepository;
import hackathon.repository.ProjetRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ParticipantService {

	private final EquipeRepository				equipeRepository;
	private final InvitationRepository			invitationRepository;
	private final DemandeAdhesionRepository	demandeAdhesionRepository;
	private final ProjetRepository				projetRepository;
	private final HackathonRepository			hackathonRepository;
	private final AnnonceRepository			annonceRepository;

	public Long findEquipeUtilisateur( Long idUtilisateur ) {
		return equipeRepository.findEquipeUtilisateur( idUtilisateur );
	}

	public EquipeInfo findEquipeInfo( Long idEquipe ) {
		return equipeRepository.findEquipeInfo( idEquipe );
	}

	public List<MembreView> findMembres( Long idEquipe ) {
		return equipeRepository.findMembres( idEquipe );
	}

	public List<InvitationRecueView> findInvitationsRecues( Long idUtilisateur ) {
		return invitationRepository.findInvitationsRecues( idUtilisateur );
	}

	public List<InvitationEnvoyeeView> findInvitationsEnvoyees( Long idEquipe ) {
		return invitationRepository.findInvitationsEnvoyees( idEquipe );
	}

	public void inviter( Long idEquipe, Long idUtilisateur ) {
		invitationRepository.inviter( idEquipe, idUtilisateur );
	}

	public void inviterParEmail( Long idEquipe, String email ) {
		invitationRepository.inviterParEmail( idEquipe, email );
	}

	public void accepterInvitation( int idInvitation, Long idUtilisateur ) {
		invitationRepository.accepterInvitation( idInvitation, idUtilisateur );
	}

	public void refuserInvitation( int idInvitation, Long idUtilisateur ) {
		invitationRepository.refuserInvitation( idInvitation, idUtilisateur );
	}

	public void annulerInvitation( int idInvitation, Long idChef ) {
		invitationRepository.annulerInvitation( idInvitation, idChef );
	}

	public void retirerMembre( Long idEquipe, Long idUtilisateurARetirer, Long idChef ) {
		equipeRepository.retirerMembre( idEquipe, idUtilisateurARetirer, idChef );
	}

	public void creerEquipe( Long idUtilisateur, String nomEquipe, String titre, String description ) {
		equipeRepository.creerEquipe( idUtilisateur, nomEquipe, titre, description );
	}

	public List<EquipeAccepteeView> findEquipesAcceptees() {
		return equipeRepository.findEquipesAcceptees();
	}

	public void demanderAdhesion( Long idEquipe, Long idUtilisateur ) {
		demandeAdhesionRepository.demanderAdhesion( idEquipe, idUtilisateur );
	}

	public List<DemandeView> findDemandesRecues( Long idEquipe ) {
		return demandeAdhesionRepository.findDemandesRecues( idEquipe );
	}

	public void accepterDemande( int idDemande, Long idChef ) {
		demandeAdhesionRepository.accepterDemande( idDemande, idChef );
	}

	public void refuserDemande( int idDemande, Long idChef ) {
		demandeAdhesionRepository.refuserDemande( idDemande, idChef );
	}

	public boolean isChefEquipe( Long idUtilisateur, Long idEquipe ) {
		return equipeRepository.isChefEquipe( idUtilisateur, idEquipe );
	}

	public boolean isEquipeQualifiee( Long idEquipe ) {
		return equipeRepository.isEquipeQualifiee( idEquipe );
	}

	public boolean soumissionsOuvertes() {
		return hackathonRepository.soumissionsOuvertes();
	}

	public boolean resultatsPublies() {
		return hackathonRepository.resultatsPublies();
	}

	public ProjetEquipe findProjetEquipeUtilisateur( Long idUtilisateur ) {
		return projetRepository.findProjetEquipeUtilisateur( idUtilisateur );
	}

	public void soumettreProjet( Long idUtilisateur, String titre, String description ) {
		projetRepository.soumettreProjet( idUtilisateur, titre, description );
	}

	public List<ResultatProjet> findResultats() {
		return projetRepository.findResultats();
	}

	public List<AnnonceView> findAnnonces() {
		return annonceRepository.findAllAnnonces();
	}
}
