package hackathon.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JuryRepository {

	private final JdbcTemplate jdbcTemplate;

	@PostConstruct
	public void initSchema() {
		jdbcTemplate.execute( "ALTER TABLE evaluation ADD COLUMN IF NOT EXISTS validee BOOLEAN DEFAULT FALSE" );
	}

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

	public void sauvegarderEvaluation( int idEvaluation, int note, String commentaires ) {
		jdbcTemplate.update(
				"UPDATE evaluation SET note = ?, commentaires = ? WHERE id_evaluation = ? AND COALESCE(validee, FALSE) = FALSE",
				note, commentaires, idEvaluation );
	}

	public void validerEvaluation( int idEvaluation ) {
		jdbcTemplate.update(
				"UPDATE evaluation SET validee = TRUE WHERE id_evaluation = ?",
				idEvaluation );
	}

	public List<ClassementView> findClassementProvisoire() {
		return jdbcTemplate.query(
				"""
				SELECT p.titre, COALESCE(e.nom_equipe, 'Aucune') AS nom_equipe, p.score
				FROM projet p
				LEFT JOIN equipe e ON e.id_projet = p.id_projet
				WHERE p.titre <> 'Projet a definir'
				ORDER BY p.score DESC, p.titre
				""",
				(rs, i) -> new ClassementView(
						rs.getString( "titre" ),
						rs.getString( "nom_equipe" ),
						rs.getInt( "score" ) ) );
	}

	public record ProjetAssigne(
			int idEvaluation,
			String idProjet,
			String titre,
			String description,
			String nomEquipe,
			int note,
			String commentaires,
			boolean validee) {
	}

	public record ClassementView(String titre, String nomEquipe, int score) {}
}
