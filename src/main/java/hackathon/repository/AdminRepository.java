package hackathon.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AdminRepository {

	private final JdbcTemplate jdbcTemplate;

	@PostConstruct
	public void initSchema() {
		jdbcTemplate.execute( "ALTER TABLE hackathon ADD COLUMN IF NOT EXISTS soumissions_ouvertes BOOLEAN DEFAULT TRUE" );
		jdbcTemplate.execute( "ALTER TABLE equipe ADD COLUMN IF NOT EXISTS id_chef INTEGER" );
		jdbcTemplate.execute( "ALTER TABLE equipe ADD COLUMN IF NOT EXISTS qualifiee BOOLEAN DEFAULT FALSE" );
		jdbcTemplate.execute( "ALTER TABLE equipe ADD COLUMN IF NOT EXISTS statut_validation VARCHAR(20) DEFAULT 'accepte'" );
		jdbcTemplate.execute( """
				CREATE TABLE IF NOT EXISTS demande_adhesion (
				  id_demande SERIAL PRIMARY KEY,
				  id_equipe INTEGER REFERENCES equipe(id_equipe),
				  id_utilisateur INTEGER REFERENCES utilisateur(id_utilisateur),
				  statut VARCHAR(20) DEFAULT 'en_attente'
				)""" );
	}

	// ===== HACKATHON =====

	public HackathonView findHackathon() {
		var list = jdbcTemplate.query(
				"""
				SELECT id_hackathon, nom, date_debut, date_fin, statut, lieu,
				       COALESCE(soumissions_ouvertes, TRUE) AS soumissions_ouvertes
				FROM hackathon ORDER BY id_hackathon LIMIT 1
				""",
				(rs, i) -> new HackathonView(
						rs.getInt( "id_hackathon" ),
						rs.getString( "nom" ),
						rs.getString( "date_debut" ),
						rs.getString( "date_fin" ),
						rs.getString( "statut" ),
						rs.getString( "lieu" ),
						rs.getBoolean( "soumissions_ouvertes" ) ) );
		return list.isEmpty() ? null : list.get( 0 );
	}

	public void saveHackathon( String nom, String dateDebut, String dateFin, String statut, String lieu ) {
		var h = findHackathon();
		if ( h == null ) {
			int id = nextId( "hackathon", "id_hackathon" );
			jdbcTemplate.update(
					"INSERT INTO hackathon (id_hackathon, nom, date_debut, date_fin, statut, lieu, soumissions_ouvertes) VALUES (?, ?, ?::date, ?::date, ?, ?, TRUE)",
					id, nom, dateDebut, dateFin, statut, lieu );
		} else {
			jdbcTemplate.update(
					"UPDATE hackathon SET nom = ?, date_debut = ?::date, date_fin = ?::date, statut = ?, lieu = ? WHERE id_hackathon = ?",
					nom, dateDebut, dateFin, statut, lieu, h.id() );
		}
	}

	public void toggleSoumissions( int idHackathon ) {
		jdbcTemplate.update(
				"UPDATE hackathon SET soumissions_ouvertes = NOT COALESCE(soumissions_ouvertes, TRUE) WHERE id_hackathon = ?",
				idHackathon );
	}

	// ===== EQUIPES =====

	public List<EquipeValidationView> findEquipesEnAttente() {
		return jdbcTemplate.query(
				"""
				SELECT e.id_equipe, e.nom_equipe,
				       COALESCE(p.titre, '') AS titre,
				       COALESCE(p.description, '') AS description,
				       COALESCE(u.prenom, '') AS prenom_chef,
				       COALESCE(u.nom, '') AS nom_chef
				FROM equipe e
				LEFT JOIN projet p ON p.id_projet = e.id_projet
				LEFT JOIN utilisateur u ON u.id_utilisateur = e.id_chef
				WHERE COALESCE(e.statut_validation, 'en_attente') = 'en_attente'
				  AND COALESCE(p.titre, '') <> 'Projet a definir'
				ORDER BY e.id_equipe
				""",
				(rs, i) -> new EquipeValidationView(
						rs.getInt( "id_equipe" ),
						rs.getString( "nom_equipe" ),
						rs.getString( "titre" ),
						rs.getString( "description" ),
						rs.getString( "prenom_chef" ),
						rs.getString( "nom_chef" ) ) );
	}

	public void validerInscriptionEquipe( int idEquipe ) {
		jdbcTemplate.update( "UPDATE equipe SET statut_validation = 'accepte' WHERE id_equipe = ?", idEquipe );
	}

	public void refuserInscriptionEquipe( int idEquipe ) {
		jdbcTemplate.update( "UPDATE equipe SET statut_validation = 'refuse' WHERE id_equipe = ?", idEquipe );
	}

	public List<EquipeAdminView> findAllEquipes() {
		return jdbcTemplate.query(
				"""
				SELECT e.id_equipe, e.nom_equipe,
				       COALESCE(p.titre, 'Projet a definir') AS projet,
				       COUNT(a.id_utilisateur) AS membres,
				       COALESCE(e.qualifiee, FALSE) AS qualifiee
				FROM equipe e
				LEFT JOIN projet p ON p.id_projet = e.id_projet
				LEFT JOIN appartenir a ON a.id_equipe = e.id_equipe
				GROUP BY e.id_equipe, e.nom_equipe, p.titre, e.qualifiee
				ORDER BY e.nom_equipe
				""",
				(rs, i) -> new EquipeAdminView(
						rs.getInt( "id_equipe" ),
						rs.getString( "nom_equipe" ),
						rs.getString( "projet" ),
						rs.getInt( "membres" ),
						rs.getBoolean( "qualifiee" ) ) );
	}

	public List<MembreEquipe> findMembresEquipe( int idEquipe ) {
		return jdbcTemplate.query(
				"""
				SELECT u.id_utilisateur, u.nom, u.prenom, COALESCE(e.id_chef, 0) AS id_chef
				FROM appartenir a
				INNER JOIN utilisateur u ON u.id_utilisateur = a.id_utilisateur
				INNER JOIN equipe e ON e.id_equipe = a.id_equipe
				WHERE a.id_equipe = ?
				ORDER BY u.nom
				""",
				(rs, i) -> new MembreEquipe(
						rs.getLong( "id_utilisateur" ),
						rs.getString( "nom" ),
						rs.getString( "prenom" ),
						rs.getLong( "id_chef" ) ),
				idEquipe );
	}

	@Transactional
	public void dissoudreEquipe( int idEquipe ) {
		var projetIds = jdbcTemplate.queryForList(
				"SELECT id_projet FROM equipe WHERE id_equipe = ?", String.class, idEquipe );
		jdbcTemplate.update( "DELETE FROM appartenir WHERE id_equipe = ?", idEquipe );
		jdbcTemplate.update( "DELETE FROM equipe WHERE id_equipe = ?", idEquipe );
		if ( !projetIds.isEmpty() ) {
			jdbcTemplate.update( "DELETE FROM evaluation WHERE id_projet = ?", projetIds.get( 0 ) );
			jdbcTemplate.update( "DELETE FROM projet WHERE id_projet = ?", projetIds.get( 0 ) );
		}
	}

	public void qualifierEquipe( int idEquipe, boolean qualifiee ) {
		jdbcTemplate.update( "UPDATE equipe SET qualifiee = ? WHERE id_equipe = ?", qualifiee, idEquipe );
	}

	// ===== PROJETS =====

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

	public void setScore( String idProjet, int score ) {
		jdbcTemplate.update( "UPDATE projet SET score = ? WHERE id_projet = ?", score, idProjet );
	}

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

	public List<UtilisateurJury> findAllJurys() {
		return jdbcTemplate.query(
				"""
				SELECT DISTINCT u.id_utilisateur, u.nom, u.prenom
				FROM utilisateur u
				INNER JOIN participer p ON p.id_utilisateur = u.id_utilisateur
				INNER JOIN role r ON r.id_role = p.id_role
				WHERE LOWER(r.nom) = 'jury'
				ORDER BY u.nom
				""",
				(rs, i) -> new UtilisateurJury(
						rs.getLong( "id_utilisateur" ),
						rs.getString( "nom" ),
						rs.getString( "prenom" ) ) );
	}

	// ===== PARTENAIRES =====

	public List<PartenaireView> findAllPartenaires() {
		return jdbcTemplate.query(
				"SELECT id_partenaire, nom, COALESCE(type_partenaires, '') AS type_partenaires FROM partenaire ORDER BY nom",
				(rs, i) -> new PartenaireView(
						rs.getInt( "id_partenaire" ),
						rs.getString( "nom" ),
						rs.getString( "type_partenaires" ) ) );
	}

	public void savePartenaire( int id, String nom, String type ) {
		if ( id == 0 ) {
			int newId = nextId( "partenaire", "id_partenaire" );
			jdbcTemplate.update(
					"INSERT INTO partenaire (id_partenaire, nom, type_partenaires) VALUES (?, ?, ?)",
					newId, nom, type );
			var h = findHackathon();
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

	@Transactional
	public void deletePartenaire( int id ) {
		jdbcTemplate.update( "DELETE FROM accueillir WHERE id_partenaire = ?", id );
		jdbcTemplate.update( "DELETE FROM conference WHERE id_partenaire = ?", id );
		jdbcTemplate.update( "DELETE FROM partenaire WHERE id_partenaire = ?", id );
	}

	// ===== CONFERENCES =====

	public List<ConferenceView> findAllConferences() {
		return jdbcTemplate.query(
				"""
				SELECT c.id_conference, c.titre,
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
						rs.getString( "horaires" ),
						rs.getInt( "id_partenaire" ),
						rs.getString( "nom_partenaire" ) ) );
	}

	public void saveConference( String id, String titre, String horaires, int idPartenaire ) {
		var h = findHackathon();
		int idHackathon = h != null ? h.id() : 1;
		String heures = horaires == null || horaires.isBlank() ? null : horaires;
		if ( id == null || id.isBlank() ) {
			String newId = "CONF-" + System.currentTimeMillis();
			jdbcTemplate.update(
					"INSERT INTO conference (id_conference, titre, horaires, id_partenaire, id_hackathon) VALUES (?, ?, NULLIF(?, '')::TIME, ?, ?)",
					newId, titre, heures, idPartenaire, idHackathon );
		} else {
			jdbcTemplate.update(
					"UPDATE conference SET titre = ?, horaires = NULLIF(?, '')::TIME, id_partenaire = ? WHERE id_conference = ?",
					titre, heures, idPartenaire, id );
		}
	}

	public void deleteConference( String id ) {
		jdbcTemplate.update( "DELETE FROM conference WHERE id_conference = ?", id );
	}

	// ===== STATS =====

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

	public record HackathonView(int id, String nom, String dateDebut, String dateFin, String statut, String lieu, boolean soumissionsOuvertes) {}

	public record EquipeAdminView(int idEquipe, String nomEquipe, String projet, int membres, boolean qualifiee) {}

	public record EquipeValidationView(int idEquipe, String nomEquipe, String titre, String description, String prenomChef, String nomChef) {}

	public record MembreEquipe(Long idUtilisateur, String nom, String prenom, Long idChef) {}

	public record ProjetAdminView(String idProjet, String titre, String description, int score, String nomEquipe, String juryNom, boolean aJury) {}

	public record ConferenceView(String id, String titre, String horaires, int idPartenaire, String nomPartenaire) {}

	public record PartenaireView(int id, String nom, String type) {}

	public record UtilisateurJury(Long id, String nom, String prenom) {}

	public record StatsView(int nbInscrits, int nbProjets, int nbPartenaires, int nbEquipes) {}
}
