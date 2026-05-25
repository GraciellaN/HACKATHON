package hackathon.repository.jdbc;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import hackathon.dto.InvitationEnvoyeeView;
import hackathon.dto.InvitationRecueView;
import hackathon.repository.EquipeRepository;
import hackathon.repository.HackathonRepository;
import hackathon.repository.InvitationRepository;
import hackathon.repository.RoleRepository;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JdbcInvitationRepository implements InvitationRepository {

	private final JdbcTemplate		jdbcTemplate;
	private final EquipeRepository	equipeRepository;
	private final HackathonRepository	hackathonRepository;
	private final RoleRepository		roleRepository;

	@Override
	public List<InvitationRecueView> findInvitationsRecues( Long idUtilisateur ) {
		return jdbcTemplate.query(
				"""
				SELECT i.id_invitation, e.nom_equipe,
				       COALESCE(u.prenom, '') AS prenom_chef,
				       COALESCE(u.nom, '') AS nom_chef
				FROM invitation i
				INNER JOIN equipe e ON e.id_equipe = i.id_equipe
				LEFT JOIN utilisateur u ON u.id_utilisateur = e.id_chef
				WHERE i.id_utilisateur = ? AND i.statut = 'en_attente'
				ORDER BY i.id_invitation
				""",
				(rs, i) -> new InvitationRecueView(
						rs.getInt( "id_invitation" ),
						rs.getString( "nom_equipe" ),
						rs.getString( "prenom_chef" ),
						rs.getString( "nom_chef" ) ),
				idUtilisateur );
	}

	@Override
	public List<InvitationEnvoyeeView> findInvitationsEnvoyees( Long idEquipe ) {
		return jdbcTemplate.query(
				"""
				SELECT i.id_invitation, u.nom, u.prenom, u.email
				FROM invitation i
				INNER JOIN utilisateur u ON u.id_utilisateur = i.id_utilisateur
				WHERE i.id_equipe = ? AND i.statut = 'en_attente'
				ORDER BY u.nom
				""",
				(rs, i) -> new InvitationEnvoyeeView(
						rs.getInt( "id_invitation" ),
						rs.getString( "nom" ),
						rs.getString( "prenom" ),
						rs.getString( "email" ) ),
				idEquipe );
	}

	@Override
	public void inviter( Long idEquipe, Long idUtilisateur ) {
		if ( equipeRepository.findEquipeUtilisateur( idUtilisateur ) != null ) {
			throw new IllegalStateException( "Ce participant est deja dans une equipe." );
		}
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM invitation WHERE id_equipe = ? AND id_utilisateur = ? AND statut = 'en_attente'",
				Integer.class, idEquipe, idUtilisateur );
		if ( count != null && count > 0 ) {
			throw new IllegalStateException( "Une invitation est deja en attente pour ce participant." );
		}
		jdbcTemplate.update(
				"INSERT INTO invitation (id_equipe, id_utilisateur, statut) VALUES (?, ?, 'en_attente')",
				idEquipe, idUtilisateur );
	}

	@Override
	public void inviterParEmail( Long idEquipe, String email ) {
		var utilisateurs = jdbcTemplate.query(
				"""
				SELECT DISTINCT u.id_utilisateur
				FROM utilisateur u
				WHERE LOWER(u.email) = LOWER(?)
				LIMIT 1
				""",
				(rs, i) -> rs.getLong( "id_utilisateur" ),
				email );
		if ( utilisateurs.isEmpty() ) {
			throw new IllegalStateException( "Aucun utilisateur n'est inscrit avec cet email." );
		}
		var idUtilisateur = utilisateurs.get( 0 );
		inviter( idEquipe, idUtilisateur );
	}

	@Override
	@Transactional
	public void accepterInvitation( int idInvitation, Long idUtilisateur ) {
		var equipes = jdbcTemplate.queryForList(
				"SELECT id_equipe FROM invitation WHERE id_invitation = ? AND id_utilisateur = ? AND statut = 'en_attente'",
				Long.class, idInvitation, idUtilisateur );
		if ( equipes.isEmpty() ) {
			throw new IllegalStateException( "Invitation introuvable." );
		}
		if ( equipeRepository.findEquipeUtilisateur( idUtilisateur ) != null ) {
			throw new IllegalStateException( "Vous etes deja dans une equipe." );
		}
		long idEquipe = equipes.get( 0 );
		jdbcTemplate.update( "INSERT INTO appartenir (id_utilisateur, id_equipe) VALUES (?, ?)", idUtilisateur, idEquipe );
		assignerRoleParticipantSiBesoin( idUtilisateur );
		jdbcTemplate.update( "UPDATE invitation SET statut = 'acceptee' WHERE id_invitation = ?", idInvitation );
		jdbcTemplate.update(
				"UPDATE invitation SET statut = 'annulee' WHERE id_utilisateur = ? AND statut = 'en_attente' AND id_invitation <> ?",
				idUtilisateur, idInvitation );
	}

	@Override
	public void refuserInvitation( int idInvitation, Long idUtilisateur ) {
		jdbcTemplate.update(
				"UPDATE invitation SET statut = 'refusee' WHERE id_invitation = ? AND id_utilisateur = ?",
				idInvitation, idUtilisateur );
	}

	@Override
	public void annulerInvitation( int idInvitation, Long idChef ) {
		jdbcTemplate.update(
				"""
				UPDATE invitation SET statut = 'annulee'
				WHERE id_invitation = ?
				  AND id_equipe IN (SELECT id_equipe FROM equipe WHERE id_chef = ?)
				  AND statut = 'en_attente'
				""",
				idInvitation, idChef );
	}

	private void assignerRoleParticipantSiBesoin( Long idUtilisateur ) {
		var		idHackathon	= hackathonRepository.ensureHackathon();
		var		idRole		= roleRepository.ensureRole( "Participant" );
		Integer	count		= jdbcTemplate.queryForObject(
				"""
				SELECT COUNT(*)
				FROM participer
				WHERE id_utilisateur = ? AND id_hackathon = ? AND id_role = ?
				""",
				Integer.class,
				idUtilisateur,
				idHackathon,
				idRole );
		if ( count == null || count == 0 ) {
			jdbcTemplate.update(
					"INSERT INTO participer (id_utilisateur, id_hackathon, id_role) VALUES (?, ?, ?)",
					idUtilisateur,
					idHackathon,
					idRole );
		}
	}
}
