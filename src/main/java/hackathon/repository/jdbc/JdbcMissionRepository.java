package hackathon.repository.jdbc;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hackathon.dto.BenevoleView;
import hackathon.dto.MissionView;
import hackathon.repository.HackathonRepository;
import hackathon.repository.MissionRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JdbcMissionRepository implements MissionRepository {

	private final JdbcTemplate			jdbcTemplate;
	private final HackathonRepository	hackathonRepository;

	@PostConstruct
	public void initSchema() {
		jdbcTemplate.execute( """
				CREATE TABLE IF NOT EXISTS mission (
				  id_mission INTEGER PRIMARY KEY,
				  titre VARCHAR(100) NOT NULL,
				  description VARCHAR(500),
				  lieu VARCHAR(100),
				  horaires VARCHAR(50),
				  statut VARCHAR(20) DEFAULT 'a_faire',
				  id_utilisateur_benevole INTEGER REFERENCES utilisateur(id_utilisateur),
				  id_hackathon INTEGER REFERENCES hackathon(id_hackathon)
				)""" );
	}

	@Override
	public List<MissionView> findAllMissions() {
		return jdbcTemplate.query(
				"""
				SELECT m.id_mission, m.titre, COALESCE(m.description, '') AS description,
				       COALESCE(m.lieu, '') AS lieu, COALESCE(m.horaires, '') AS horaires,
				       COALESCE(m.statut, 'a_faire') AS statut,
				       m.id_utilisateur_benevole,
				       COALESCE(u.nom, '') AS nom_benevole,
				       COALESCE(u.prenom, '') AS prenom_benevole
				FROM mission m
				LEFT JOIN utilisateur u ON u.id_utilisateur = m.id_utilisateur_benevole
				ORDER BY m.id_mission DESC
				""",
				(rs, i) -> new MissionView(
						rs.getInt( "id_mission" ),
						rs.getString( "titre" ),
						rs.getString( "description" ),
						rs.getString( "lieu" ),
						rs.getString( "horaires" ),
						rs.getString( "statut" ),
						rs.getObject( "id_utilisateur_benevole", Long.class ),
						rs.getString( "nom_benevole" ),
						rs.getString( "prenom_benevole" ) ) );
	}

	@Override
	public List<MissionView> findMissionsBenevole( Long idBenevole ) {
		return jdbcTemplate.query(
				"""
				SELECT m.id_mission, m.titre, COALESCE(m.description, '') AS description,
				       COALESCE(m.lieu, '') AS lieu, COALESCE(m.horaires, '') AS horaires,
				       COALESCE(m.statut, 'a_faire') AS statut,
				       m.id_utilisateur_benevole,
				       COALESCE(u.nom, '') AS nom_benevole,
				       COALESCE(u.prenom, '') AS prenom_benevole
				FROM mission m
				LEFT JOIN utilisateur u ON u.id_utilisateur = m.id_utilisateur_benevole
				WHERE m.id_utilisateur_benevole = ?
				ORDER BY m.id_mission DESC
				""",
				(rs, i) -> new MissionView(
						rs.getInt( "id_mission" ),
						rs.getString( "titre" ),
						rs.getString( "description" ),
						rs.getString( "lieu" ),
						rs.getString( "horaires" ),
						rs.getString( "statut" ),
						rs.getObject( "id_utilisateur_benevole", Long.class ),
						rs.getString( "nom_benevole" ),
						rs.getString( "prenom_benevole" ) ),
				idBenevole );
	}

	@Override
	public List<BenevoleView> findAllBenevoles() {
		return jdbcTemplate.query(
				"""
				SELECT DISTINCT u.id_utilisateur, u.nom, u.prenom, u.email
				FROM utilisateur u
				INNER JOIN participer p ON p.id_utilisateur = u.id_utilisateur
				INNER JOIN role r ON r.id_role = p.id_role
				WHERE LOWER(r.nom) = 'benevole'
				ORDER BY u.nom, u.prenom
				""",
				(rs, i) -> new BenevoleView(
						rs.getLong( "id_utilisateur" ),
						rs.getString( "nom" ),
						rs.getString( "prenom" ),
						rs.getString( "email" ) ) );
	}

	@Override
	public void saveMission( int idMission, String titre, String description, String lieu, String horaires, Long idBenevole ) {
		var idHackathon = hackathonRepository.ensureHackathon();
		if ( idMission == 0 ) {
			jdbcTemplate.update(
					"INSERT INTO mission (id_mission, titre, description, lieu, horaires, statut, id_utilisateur_benevole, id_hackathon) VALUES (?, ?, ?, ?, ?, 'a_faire', ?, ?)",
					nextId(), titre, description, lieu, horaires, idBenevole, idHackathon );
		} else {
			jdbcTemplate.update(
					"UPDATE mission SET titre = ?, description = ?, lieu = ?, horaires = ?, id_utilisateur_benevole = ? WHERE id_mission = ?",
					titre, description, lieu, horaires, idBenevole, idMission );
		}
	}

	@Override
	public void updateStatut( int idMission, Long idBenevole, String statut ) {
		jdbcTemplate.update(
				"UPDATE mission SET statut = ? WHERE id_mission = ? AND id_utilisateur_benevole = ?",
				statut, idMission, idBenevole );
	}

	@Override
	public void deleteMission( int idMission ) {
		jdbcTemplate.update( "DELETE FROM mission WHERE id_mission = ?", idMission );
	}

	private int nextId() {
		Integer id = jdbcTemplate.queryForObject(
				"SELECT COALESCE(MAX(id_mission), 0) + 1 FROM mission",
				Integer.class );
		return id == null ? 1 : id;
	}
}
