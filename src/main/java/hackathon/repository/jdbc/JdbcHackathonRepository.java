package hackathon.repository.jdbc;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hackathon.dto.HackathonView;
import hackathon.dto.StatsView;
import hackathon.repository.HackathonRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JdbcHackathonRepository implements HackathonRepository {

	private final JdbcTemplate jdbcTemplate;

	@PostConstruct
	public void initSchema() {
		ensureColumns();
	}

	@Override
	public HackathonView findHackathon() {
		ensureColumns();
		var list = jdbcTemplate.query(
				"""
				SELECT id_hackathon, nom, date_debut, date_fin, statut, lieu,
				       COALESCE(soumissions_ouvertes, TRUE) AS soumissions_ouvertes,
				       COALESCE(resultats_publies, FALSE) AS resultats_publies
				FROM hackathon ORDER BY id_hackathon LIMIT 1
				""",
				(rs, i) -> new HackathonView(
						rs.getInt( "id_hackathon" ),
						rs.getString( "nom" ),
						rs.getString( "date_debut" ),
						rs.getString( "date_fin" ),
						rs.getString( "statut" ),
						rs.getString( "lieu" ),
						rs.getBoolean( "soumissions_ouvertes" ),
						rs.getBoolean( "resultats_publies" ) ) );
		return list.isEmpty() ? null : list.get( 0 );
	}

	@Override
	public void saveHackathon( String nom, String dateDebut, String dateFin, String statut, String lieu ) {
		ensureColumns();
		var h = findHackathon();
		if ( h == null ) {
			int id = nextId( "hackathon", "id_hackathon" );
			jdbcTemplate.update(
					"INSERT INTO hackathon (id_hackathon, nom, date_debut, date_fin, statut, lieu, soumissions_ouvertes, resultats_publies) VALUES (?, ?, ?::date, ?::date, ?, ?, TRUE, FALSE)",
					id, nom, dateDebut, dateFin, statut, lieu );
		} else {
			jdbcTemplate.update(
					"UPDATE hackathon SET nom = ?, date_debut = ?::date, date_fin = ?::date, statut = ?, lieu = ? WHERE id_hackathon = ?",
					nom, dateDebut, dateFin, statut, lieu, h.id() );
		}
	}

	@Override
	public void toggleSoumissions( int idHackathon ) {
		ensureColumns();
		jdbcTemplate.update(
				"UPDATE hackathon SET soumissions_ouvertes = NOT COALESCE(soumissions_ouvertes, TRUE) WHERE id_hackathon = ?",
				idHackathon );
	}

	@Override
	public boolean soumissionsOuvertes() {
		ensureColumns();
		var list = jdbcTemplate.queryForList(
				"SELECT COALESCE(soumissions_ouvertes, TRUE) FROM hackathon ORDER BY id_hackathon LIMIT 1",
				Boolean.class );
		return list.isEmpty() || Boolean.TRUE.equals( list.get( 0 ) );
	}

	@Override
	public void togglePublicationResultats( int idHackathon ) {
		ensureColumns();
		jdbcTemplate.update(
				"UPDATE hackathon SET resultats_publies = NOT COALESCE(resultats_publies, FALSE) WHERE id_hackathon = ?",
				idHackathon );
	}

	@Override
	public boolean resultatsPublies() {
		ensureColumns();
		var list = jdbcTemplate.queryForList(
				"SELECT COALESCE(resultats_publies, FALSE) FROM hackathon ORDER BY id_hackathon LIMIT 1",
				Boolean.class );
		return !list.isEmpty() && Boolean.TRUE.equals( list.get( 0 ) );
	}

	@Override
	public int ensureHackathon() {
		Integer count = jdbcTemplate.queryForObject( "SELECT COUNT(*) FROM hackathon", Integer.class );
		if ( count != null && count > 0 ) {
			return jdbcTemplate.queryForObject(
					"SELECT id_hackathon FROM hackathon ORDER BY id_hackathon LIMIT 1", Integer.class );
		}
		jdbcTemplate.update(
				"INSERT INTO hackathon (id_hackathon, nom, date_debut, date_fin, statut, lieu) VALUES (1, 'Hackat''School', CURRENT_DATE, CURRENT_DATE + 2, 'En cours', 'Campus')" );
		return 1;
	}

	@Override
	public StatsView findStats() {
		int inscrits = count( "utilisateur" );
		Integer projetsRaw = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM projet WHERE titre <> 'Projet a definir'", Integer.class );
		int projets = projetsRaw != null ? projetsRaw : 0;
		int partenaires = count( "partenaire" );
		int equipes = count( "equipe" );
		return new StatsView( inscrits, projets, partenaires, equipes );
	}

	private int count( String table ) {
		Integer n = jdbcTemplate.queryForObject( "SELECT COUNT(*) FROM " + table, Integer.class );
		return n != null ? n : 0;
	}

	private int nextId( String table, String col ) {
		Integer n = jdbcTemplate.queryForObject(
				"SELECT COALESCE(MAX(" + col + "), 0) + 1 FROM " + table, Integer.class );
		return n != null ? n : 1;
	}

	private void ensureColumns() {
		jdbcTemplate.execute( "ALTER TABLE hackathon ADD COLUMN IF NOT EXISTS soumissions_ouvertes BOOLEAN DEFAULT TRUE" );
		jdbcTemplate.execute( "ALTER TABLE hackathon ADD COLUMN IF NOT EXISTS resultats_publies BOOLEAN DEFAULT FALSE" );
	}
}
