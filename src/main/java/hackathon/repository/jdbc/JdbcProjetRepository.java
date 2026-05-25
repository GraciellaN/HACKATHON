package hackathon.repository.jdbc;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import hackathon.dto.ClassementView;
import hackathon.dto.ProjetAdminView;
import hackathon.dto.ProjetEquipe;
import hackathon.dto.ResultatProjet;
import hackathon.repository.ProjetRepository;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JdbcProjetRepository implements ProjetRepository {

	private final JdbcTemplate jdbcTemplate;

	@Override
	public List<ProjetAdminView> findAllProjets() {
		return jdbcTemplate.query(
				"""
				SELECT DISTINCT ON (p.id_projet)
				       p.id_projet, p.titre, p.description, p.score,
				       COALESCE(e.nom_equipe, 'Aucune') AS nom_equipe,
				       COALESCE(u.nom || ' ' || u.prenom, 'Non assigne') AS jury_nom,
				       (ev.id_evaluation IS NOT NULL) AS a_jury
				FROM projet p
				LEFT JOIN equipe e ON e.id_projet = p.id_projet
				LEFT JOIN evaluation ev ON ev.id_projet = p.id_projet
				LEFT JOIN utilisateur u ON u.id_utilisateur = ev.id_utilisateur_jury
				WHERE p.titre <> 'Projet a definir'
				ORDER BY p.id_projet
				""",
				(rs, i) -> new ProjetAdminView(
						rs.getString( "id_projet" ),
						rs.getString( "titre" ),
						rs.getString( "description" ),
						rs.getInt( "score" ),
						rs.getString( "nom_equipe" ),
						rs.getString( "jury_nom" ),
						rs.getBoolean( "a_jury" ) ) );
	}

	@Override
	public void setScore( String idProjet, int score ) {
		jdbcTemplate.update( "UPDATE projet SET score = ? WHERE id_projet = ?", score, idProjet );
	}

	@Override
	public ProjetEquipe findProjetEquipeUtilisateur( Long idUtilisateur ) {
		var projets = jdbcTemplate.query(
				"""
				SELECT e.id_equipe, e.id_projet, p.titre, p.description
				FROM appartenir a
				INNER JOIN equipe e ON e.id_equipe = a.id_equipe
				INNER JOIN projet p ON p.id_projet = e.id_projet
				WHERE a.id_utilisateur = ?
				ORDER BY e.id_equipe
				LIMIT 1
				""",
				(rs, rowNum) -> new ProjetEquipe(
						rs.getLong( "id_equipe" ),
						rs.getString( "id_projet" ),
						rs.getString( "titre" ),
						rs.getString( "description" ) ),
				idUtilisateur );
		return projets.isEmpty() ? null : projets.get( 0 );
	}

	@Override
	public void soumettreProjet( Long idUtilisateur, String titre, String description ) {
		var projet = findProjetEquipeUtilisateur( idUtilisateur );
		if ( projet == null ) {
			throw new IllegalStateException( "Vous devez creer ou rejoindre une equipe avant de soumettre un projet." );
		}
		jdbcTemplate.update(
				"UPDATE projet SET titre = ?, description = ?, date_soumission = CURRENT_TIMESTAMP WHERE id_projet = ?",
				titre, description, projet.idProjet() );
	}

	@Override
	public List<ResultatProjet> findResultats() {
		return jdbcTemplate.query(
				"""
				SELECT titre, description, score
				FROM projet
				WHERE titre <> 'Projet a definir'
				ORDER BY score DESC, titre
				""",
				(rs, rowNum) -> new ResultatProjet(
						rs.getString( "titre" ),
						rs.getString( "description" ),
						rs.getInt( "score" ) ) );
	}

	@Override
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
}
