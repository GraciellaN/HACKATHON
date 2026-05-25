package hackathon.repository;

import java.util.List;

import hackathon.dto.InvitationEnvoyeeView;
import hackathon.dto.InvitationRecueView;

public interface InvitationRepository {

	List<InvitationRecueView> findInvitationsRecues( Long idUtilisateur );

	List<InvitationEnvoyeeView> findInvitationsEnvoyees( Long idEquipe );

	void inviter( Long idEquipe, Long idUtilisateur );

	void inviterParEmail( Long idEquipe, String email );

	void accepterInvitation( int idInvitation, Long idUtilisateur );

	void refuserInvitation( int idInvitation, Long idUtilisateur );

	void annulerInvitation( int idInvitation, Long idChef );
}
