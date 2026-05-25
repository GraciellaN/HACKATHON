package hackathon.repository.jdbc;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hackathon.dto.ProjetAssigne;
import hackathon.repository.EvaluationRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JdbcEvaluationRepository implements EvaluationRepository {

	private final JdbcTemplate jdbcTemplate;

	@PostConstruct
	public void initSchema() {
		jdbcTemplate.execute( "ALTER TABLE evaluation ADD COLUMN IF NOT EXISTS validee BOOLEAN DEFAULT FALSE" );
	}

	@Override
	public List<ProjetAssigne> findProjetsAssignes( Long idJury ) {
		return jdbcTemplate.query(
				"""
				SELECT ev.id_evaluation, p.id_projet, p.titre, p.description,
				       COALESCE(e.nom_equipe, 'Aucune') AS nom_equipe,
				       ev.note, COALESCE(ev.commentaires, '') AS commentaires,
				       COALESCE(ev.validee, FALSE) AS validee
				FROM evaluation ev
				INNER JOIN projet p ON p.id_projet = ev.id_projet
				LEFT JOIN equipe e ON e.id_projet = p.id_projet
				WHERE ev.id_utilisateur_jury = ?
				ORDER BY p.titre
				""",
				(rs, i) -> new ProjetAssigne(
						rs.getInt( "id_evaluation" ),
						rs.getString( "id_projet" ),
						rs.getString( "titre" ),
						rs.getString( "description" ),
						rs.getString( "nom_equipe" ),
						rs.getInt( "note" ),
						rs.getString( "commentaires" ),
						rs.getBoolean( "validee" ) ),
				idJury );
	}

	@Override
	public ProjetAssigne findProjetAssigne( String idProjet, Long idJury ) {
		var list = jdbcTemplate.query(
				"""
				SELECT ev.id_evaluation, p.id_projet, p.titre, p.description,
				       COALESCE(e.nom_equipe, 'Aucune') AS nom_equipe,
				       ev.note, COALESCE(ev.commentaires, '') AS commentaires,
				       COALESCE(ev.validee, FALSE) AS validee
				FROM evaluation ev
				INNER JOIN projet p ON p.id_projet = ev.id_projet
				LEFT JOIN equipe e ON e.id_projet = p.id_projet
				WHERE ev.id_utilisateur_jury = ? AND p.id_projet = ?
				""",
				(rs, i) -> new ProjetAssigne(
						rs.getInt( "id_evaluation" ),
						rs.getString( "id_projet" ),
						rs.getString( "titre" ),
						rs.getString( "description" ),
						rs.getString( "nom_equipe" ),
						rs.getInt( "note" ),
						rs.getString( "commentaires" ),
						rs.getBoolean( "validee" ) ),
				idJury, idProjet );
		return list.isEmpty() ? null : list.get( 0 );
	}

	@Override
	public void sauvegarderEvaluation( int idEvaluation, int note, String commentaires ) {
		jdbcTemplate.update(
				"UPDATE evaluation SET note = ?, commentaires = ? WHERE id_evaluation = ? AND COALESCE(validee, FALSE) = FALSE",
				note, commentaires, idEvaluation );
		updateProjetScoreDepuisEvaluation( idEvaluation );
	}

	@Override
	public void validerEvaluation( int idEvaluation ) {
		jdbcTemplate.update(
				"UPDATE evaluation SET validee = TRUE WHERE id_evaluation = ?",
				idEvaluation );
		updateProjetScoreDepuisEvaluation( idEvaluation );
	}

	@Override
	public void assignerJury( String idProjet, Long idJury ) {
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM evaluation WHERE id_projet = ?", Integer.class, idProjet );
		if ( count != null && count > 0 ) {
			jdbcTemplate.update(
					"UPDATE evaluation SET id_utilisateur_jury = ? WHERE id_projet = ?", idJury, idProjet );
		} else {
			int id = nextId( "evaluation", "id_evaluation" );
			jdbcTemplate.update(
					"INSERT INTO evaluation (id_evaluation, note, commentaires, id_utilisateur_jury, id_projet) VALUES (?, 0, '', ?, ?)",
					id, idJury, idProjet );
		}
	}

	private int nextId( String table, String col ) {
		Integer n = jdbcTemplate.queryForObject(
				"SELECT COALESCE(MAX(" + col + "), 0) + 1 FROM " + table, Integer.class );
		return n != null ? n : 1;
	}

	private void updateProjetScoreDepuisEvaluation( int idEvaluation ) {
		var rows = jdbcTemplate.query(
				"""
				SELECT e.id_projet, COALESCE(ROUND(AVG(e2.note)), 0) AS score
				FROM evaluation e
				LEFT JOIN evaluation e2 ON e2.id_projet = e.id_projet AND e2.note IS NOT NULL
				WHERE e.id_evaluation = ?
				GROUP BY e.id_projet
				""",
				(rs, i) -> new Object[]{ rs.getString( "id_projet" ), rs.getInt( "score" ) },
				idEvaluation );
		if ( rows.isEmpty() ) {
			return;
		}
		jdbcTemplate.update( "UPDATE projet SET score = ? WHERE id_projet = ?", rows.get( 0 )[1], rows.get( 0 )[0] );
	}
}
