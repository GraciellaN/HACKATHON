package hackathon.repository.jdbc;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hackathon.dto.ConferenceView;
import hackathon.repository.ConferenceRepository;
import hackathon.repository.HackathonRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JdbcConferenceRepository implements ConferenceRepository {

	private final JdbcTemplate			jdbcTemplate;
	private final HackathonRepository	hackathonRepository;

	@PostConstruct
	public void initSchema() {
		jdbcTemplate.execute( "ALTER TABLE conference ADD COLUMN IF NOT EXISTS description VARCHAR(500)" );
		jdbcTemplate.execute( "ALTER TABLE conference ADD COLUMN IF NOT EXISTS lieu VARCHAR(100)" );
	}

	@Override
	public List<ConferenceView> findAllConferences() {
		return jdbcTemplate.query(
				"""
				SELECT c.id_conference, c.titre,
				       COALESCE(c.description, '') AS description,
				       COALESCE(c.lieu, '') AS lieu,
				       COALESCE(CAST(c.horaires AS VARCHAR), '') AS horaires,
				       c.id_partenaire,
				       COALESCE(p.nom, 'Aucun') AS nom_partenaire
				FROM conference c
				LEFT JOIN partenaire p ON p.id_partenaire = c.id_partenaire
				ORDER BY c.horaires
				""",
				(rs, i) -> new ConferenceView(
						rs.getString( "id_conference" ),
						rs.getString( "titre" ),
						rs.getString( "description" ),
						rs.getString( "lieu" ),
						rs.getString( "horaires" ),
						rs.getInt( "id_partenaire" ),
						rs.getString( "nom_partenaire" ) ) );
	}

	@Override
	public void saveConference( String id, String titre, String description, String lieu, String horaires, int idPartenaire ) {
		var h = hackathonRepository.findHackathon();
		int idHackathon = h != null ? h.id() : 1;
		String heures = horaires == null || horaires.isBlank() ? null : horaires;
		String descriptionValue = description == null ? "" : description;
		String lieuValue = lieu == null ? "" : lieu;
		if ( id == null || id.isBlank() ) {
			String newId = "CONF-" + System.currentTimeMillis();
			jdbcTemplate.update(
					"INSERT INTO conference (id_conference, titre, description, lieu, horaires, id_partenaire, id_hackathon) VALUES (?, ?, ?, ?, NULLIF(?, '')::TIME, ?, ?)",
					newId, titre, descriptionValue, lieuValue, heures, idPartenaire, idHackathon );
		} else {
			jdbcTemplate.update(
					"UPDATE conference SET titre = ?, description = ?, lieu = ?, horaires = NULLIF(?, '')::TIME, id_partenaire = ? WHERE id_conference = ?",
					titre, descriptionValue, lieuValue, heures, idPartenaire, id );
		}
	}

	@Override
	public void deleteConference( String id ) {
		jdbcTemplate.update( "DELETE FROM conference WHERE id_conference = ?", id );
	}
}
