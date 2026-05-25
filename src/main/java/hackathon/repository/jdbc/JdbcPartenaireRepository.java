package hackathon.repository.jdbc;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import hackathon.dto.PartenaireView;
import hackathon.repository.HackathonRepository;
import hackathon.repository.PartenaireRepository;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JdbcPartenaireRepository implements PartenaireRepository {

	private final JdbcTemplate			jdbcTemplate;
	private final HackathonRepository	hackathonRepository;

	@Override
	public List<PartenaireView> findAllPartenaires() {
		return jdbcTemplate.query(
				"SELECT id_partenaire, nom, COALESCE(type_partenaires, '') AS type_partenaires FROM partenaire ORDER BY nom",
				(rs, i) -> new PartenaireView(
						rs.getInt( "id_partenaire" ),
						rs.getString( "nom" ),
						rs.getString( "type_partenaires" ) ) );
	}

	@Override
	public void savePartenaire( int id, String nom, String type ) {
		if ( id == 0 ) {
			int newId = nextId( "partenaire", "id_partenaire" );
			jdbcTemplate.update(
					"INSERT INTO partenaire (id_partenaire, nom, type_partenaires) VALUES (?, ?, ?)",
					newId, nom, type );
			var h = hackathonRepository.findHackathon();
			if ( h != null ) {
				jdbcTemplate.update(
						"INSERT INTO accueillir (id_hackathon, id_partenaire) VALUES (?, ?) ON CONFLICT DO NOTHING",
						h.id(), newId );
			}
		} else {
			jdbcTemplate.update(
					"UPDATE partenaire SET nom = ?, type_partenaires = ? WHERE id_partenaire = ?",
					nom, type, id );
		}
	}

	@Override
	@Transactional
	public void deletePartenaire( int id ) {
		jdbcTemplate.update( "DELETE FROM accueillir WHERE id_partenaire = ?", id );
		jdbcTemplate.update( "DELETE FROM conference WHERE id_partenaire = ?", id );
		jdbcTemplate.update( "DELETE FROM partenaire WHERE id_partenaire = ?", id );
	}

	private int nextId( String table, String col ) {
		Integer n = jdbcTemplate.queryForObject(
				"SELECT COALESCE(MAX(" + col + "), 0) + 1 FROM " + table, Integer.class );
		return n != null ? n : 1;
	}
}
