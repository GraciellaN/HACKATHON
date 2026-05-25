package hackathon.repository.jdbc;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import hackathon.dto.DemandeView;
import hackathon.repository.DemandeAdhesionRepository;
import hackathon.repository.EquipeRepository;
import hackathon.repository.HackathonRepository;
import hackathon.repository.RoleRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JdbcDemandeAdhesionRepository implements DemandeAdhesionRepository {

	private final JdbcTemplate		jdbcTemplate;
	private final EquipeRepository	equipeRepository;
	private final HackathonRepository	hackathonRepository;
	private final RoleRepository		roleRepository;

	@PostConstruct
	public void initSchema() {
		jdbcTemplate.execute( """
				CREATE TABLE IF NOT EXISTS demande_adhesion (
				  id_demande SERIAL PRIMARY KEY,
				  id_equipe INTEGER REFERENCES equipe(id_equipe),
				  id_utilisateur INTEGER REFERENCES utilisateur(id_utilisateur),
				  statut VARCHAR(20) DEFAULT 'en_attente'
				)""" );
	}

	@Override
	public void demanderAdhesion( Long idEquipe, Long idUtilisateur ) {
		if ( equipeRepository.findEquipeUtilisateur( idUtilisateur ) != null ) {
			throw new IllegalStateException( "Vous etes deja dans une equipe." );
		}
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM demande_adhesion WHERE id_equipe = ? AND id_utilisateur = ? AND statut = 'en_attente'",
				Integer.class, idEquipe, idUtilisateur );
		if ( count != null && count > 0 ) {
			throw new IllegalStateException( "Vous avez deja une demande en attente pour cette equipe." );
		}
		jdbcTemplate.update(
				"INSERT INTO demande_adhesion (id_equipe, id_utilisateur, statut) VALUES (?, ?, 'en_attente')",
				idEquipe, idUtilisateur );
	}

	@Override
	public List<DemandeView> findDemandesRecues( Long idEquipe ) {
		return jdbcTemplate.query(
				"""
				SELECT d.id_demande, u.nom, u.prenom, u.email
				FROM demande_adhesion d
				INNER JOIN utilisateur u ON u.id_utilisateur = d.id_utilisateur
				WHERE d.id_equipe = ? AND d.statut = 'en_attente'
				ORDER BY u.nom
				""",
				(rs, i) -> new DemandeView(
						rs.getInt( "id_demande" ),
						rs.getString( "nom" ),
						rs.getString( "prenom" ),
						rs.getString( "email" ) ),
				idEquipe );
	}

	@Override
	@Transactional
	public void accepterDemande( int idDemande, Long idChef ) {
		var rows = jdbcTemplate.query(
				"SELECT id_equipe, id_utilisateur FROM demande_adhesion WHERE id_demande = ? AND statut = 'en_attente'",
				(rs, i) -> new long[]{ rs.getLong( "id_equipe" ), rs.getLong( "id_utilisateur" ) },
				idDemande );
		if ( rows.isEmpty() ) throw new IllegalStateException( "Demande introuvable." );
		long idEquipe = rows.get( 0 )[0];
		long idUtilisateur = rows.get( 0 )[1];
		if ( !equipeRepository.isChefEquipe( idChef, idEquipe ) ) throw new IllegalStateException( "Vous n'etes pas chef de cette equipe." );
		jdbcTemplate.update( "INSERT INTO appartenir (id_utilisateur, id_equipe) VALUES (?, ?)", idUtilisateur, idEquipe );
		assignerRoleParticipantSiBesoin( idUtilisateur );
		jdbcTemplate.update( "UPDATE demande_adhesion SET statut = 'acceptee' WHERE id_demande = ?", idDemande );
	}

	@Override
	public void refuserDemande( int idDemande, Long idChef ) {
		jdbcTemplate.update(
				"""
				UPDATE demande_adhesion SET statut = 'refusee'
				WHERE id_demande = ?
				  AND id_equipe IN (SELECT id_equipe FROM equipe WHERE id_chef = ?)
				""",
				idDemande, idChef );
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
