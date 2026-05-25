package hackathon.repository.jdbc;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hackathon.dto.AnnonceView;
import hackathon.repository.AnnonceRepository;
import hackathon.repository.HackathonRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JdbcAnnonceRepository implements AnnonceRepository {

	private final JdbcTemplate			jdbcTemplate;
	private final HackathonRepository	hackathonRepository;

	@PostConstruct
	public void initSchema() {
		jdbcTemplate.execute( """
				CREATE TABLE IF NOT EXISTS annonce (
				  id_annonce INTEGER PRIMARY KEY,
				  titre VARCHAR(100) NOT NULL,
				  message VARCHAR(1000) NOT NULL,
				  date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
				  id_hackathon INTEGER REFERENCES hackathon(id_hackathon)
				)""" );
	}

	@Override
	public List<AnnonceView> findAllAnnonces() {
		return jdbcTemplate.query(
				"""
				SELECT id_annonce, titre, message, CAST(date_creation AS VARCHAR) AS date_creation
				FROM annonce
				ORDER BY date_creation DESC, id_annonce DESC
				""",
				(rs, i) -> new AnnonceView(
						rs.getInt( "id_annonce" ),
						rs.getString( "titre" ),
						rs.getString( "message" ),
						rs.getString( "date_creation" ) ) );
	}

	@Override
	public void publierAnnonce( String titre, String message ) {
		jdbcTemplate.update(
				"INSERT INTO annonce (id_annonce, titre, message, id_hackathon) VALUES (?, ?, ?, ?)",
				nextId(), titre, message, hackathonRepository.ensureHackathon() );
	}

	@Override
	public void deleteAnnonce( int idAnnonce ) {
		jdbcTemplate.update( "DELETE FROM annonce WHERE id_annonce = ?", idAnnonce );
	}

	private int nextId() {
		Integer id = jdbcTemplate.queryForObject(
				"SELECT COALESCE(MAX(id_annonce), 0) + 1 FROM annonce",
				Integer.class );
		return id == null ? 1 : id;
	}
}
