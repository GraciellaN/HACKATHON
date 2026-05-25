package hackathon.repository.jdbc;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import hackathon.dto.EquipeAccepteeView;
import hackathon.dto.EquipeAdminView;
import hackathon.dto.EquipeInfo;
import hackathon.dto.EquipeValidationView;
import hackathon.dto.MembreEquipe;
import hackathon.dto.MembreView;
import hackathon.repository.EquipeRepository;
import hackathon.repository.HackathonRepository;
import hackathon.repository.RoleRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class JdbcEquipeRepository implements EquipeRepository {

	private final JdbcTemplate			jdbcTemplate;
	private final HackathonRepository	hackathonRepository;
	private final RoleRepository		roleRepository;

	@PostConstruct
	public void initSchema() {
		jdbcTemplate.execute( "ALTER TABLE equipe ADD COLUMN IF NOT EXISTS id_chef INTEGER" );
		jdbcTemplate.execute( "ALTER TABLE equipe ADD COLUMN IF NOT EXISTS qualifiee BOOLEAN DEFAULT FALSE" );
		jdbcTemplate.execute( "ALTER TABLE equipe ADD COLUMN IF NOT EXISTS statut_validation VARCHAR(20) DEFAULT 'accepte'" );
	}

	@Override
	public Long findEquipeUtilisateur( Long idUtilisateur ) {
		var equipes = jdbcTemplate.queryForList(
				"SELECT id_equipe FROM appartenir WHERE id_utilisateur = ? ORDER BY id_equipe LIMIT 1",
				Long.class, idUtilisateur );
		return equipes.isEmpty() ? null : equipes.get( 0 );
	}

	@Override
	public EquipeInfo findEquipeInfo( Long idEquipe ) {
		var list = jdbcTemplate.query(
				"SELECT id_equipe, nom_equipe, COALESCE(id_chef, 0) AS id_chef FROM equipe WHERE id_equipe = ?",
				(rs, i) -> new EquipeInfo( rs.getLong( "id_equipe" ), rs.getString( "nom_equipe" ), rs.getLong( "id_chef" ) ),
				idEquipe );
		return list.isEmpty() ? null : list.get( 0 );
	}

	@Override
	public List<MembreView> findMembres( Long idEquipe ) {
		return jdbcTemplate.query(
				"""
				SELECT u.id_utilisateur, u.nom, u.prenom,
				       COALESCE(e.id_chef, 0) = u.id_utilisateur AS est_chef
				FROM appartenir a
				INNER JOIN utilisateur u ON u.id_utilisateur = a.id_utilisateur
				INNER JOIN equipe e ON e.id_equipe = a.id_equipe
				WHERE a.id_equipe = ?
				ORDER BY u.nom
				""",
				(rs, i) -> new MembreView(
						rs.getLong( "id_utilisateur" ),
						rs.getString( "nom" ),
						rs.getString( "prenom" ),
						rs.getBoolean( "est_chef" ) ),
				idEquipe );
	}

	@Override
	public List<EquipeAccepteeView> findEquipesAcceptees() {
		return jdbcTemplate.query(
				"""
				SELECT e.id_equipe, e.nom_equipe,
				       COALESCE(p.titre, '') AS titre,
				       COALESCE(p.description, '') AS description,
				       COUNT(a.id_utilisateur) AS nb_membres
				FROM equipe e
				LEFT JOIN projet p ON p.id_projet = e.id_projet
				LEFT JOIN appartenir a ON a.id_equipe = e.id_equipe
				WHERE COALESCE(e.statut_validation, 'accepte') = 'accepte'
				  AND COALESCE(p.titre, '') <> 'Projet a definir'
				  AND COALESCE(p.titre, '') <> ''
				GROUP BY e.id_equipe, e.nom_equipe, p.titre, p.description
				ORDER BY e.nom_equipe
				""",
				(rs, i) -> new EquipeAccepteeView(
						rs.getInt( "id_equipe" ),
						rs.getString( "nom_equipe" ),
						rs.getString( "titre" ),
						rs.getString( "description" ),
						rs.getInt( "nb_membres" ) ) );
	}

	@Override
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

	@Override
	public void validerInscriptionEquipe( int idEquipe ) {
		jdbcTemplate.update( "UPDATE equipe SET statut_validation = 'accepte' WHERE id_equipe = ?", idEquipe );
	}

	@Override
	public void refuserInscriptionEquipe( int idEquipe ) {
		jdbcTemplate.update( "UPDATE equipe SET statut_validation = 'refuse' WHERE id_equipe = ?", idEquipe );
	}

	@Override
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

	@Override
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

	@Override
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

	@Override
	public void qualifierEquipe( int idEquipe, boolean qualifiee ) {
		jdbcTemplate.update( "UPDATE equipe SET qualifiee = ? WHERE id_equipe = ?", qualifiee, idEquipe );
	}

	@Override
	public boolean isChefEquipe( Long idUtilisateur, Long idEquipe ) {
		var chefs = jdbcTemplate.queryForList(
				"SELECT id_chef FROM equipe WHERE id_equipe = ? AND id_chef IS NOT NULL",
				Long.class, idEquipe );
		if ( !chefs.isEmpty() ) {
			return chefs.get( 0 ).equals( idUtilisateur );
		}
		var premiers = jdbcTemplate.queryForList(
				"SELECT id_utilisateur FROM appartenir WHERE id_equipe = ? ORDER BY id_utilisateur LIMIT 1",
				Long.class, idEquipe );
		return !premiers.isEmpty() && premiers.get( 0 ).equals( idUtilisateur );
	}

	@Override
	public boolean isEquipeQualifiee( Long idEquipe ) {
		var list = jdbcTemplate.queryForList(
				"SELECT COALESCE(qualifiee, FALSE) FROM equipe WHERE id_equipe = ?",
				Boolean.class, idEquipe );
		return !list.isEmpty() && Boolean.TRUE.equals( list.get( 0 ) );
	}

	@Override
	public void retirerMembre( Long idEquipe, Long idUtilisateurARetirer, Long idChef ) {
		if ( idUtilisateurARetirer.equals( idChef ) ) {
			throw new IllegalStateException( "Le chef ne peut pas se retirer de son equipe." );
		}
		jdbcTemplate.update(
				"DELETE FROM appartenir WHERE id_utilisateur = ? AND id_equipe = ?",
				idUtilisateurARetirer, idEquipe );
	}

	@Override
	@Transactional
	public void creerEquipe( Long idUtilisateur, String nomEquipe, String titre, String description ) {
		if ( findEquipeUtilisateur( idUtilisateur ) != null ) {
			throw new IllegalStateException( "Vous appartenez deja a une equipe." );
		}

		int	idHackathon			= hackathonRepository.ensureHackathon();
		int	idMentor			= ensureMentor();
		int	idEquipe			= nextId( "equipe", "id_equipe" );
		var	idProjet			= "EQUIPE-" + idEquipe;
		var	equipeMentorColumn	= getExistingColumn( "equipe", "id_mentor", "id_menthor", "id_menthoi" );

		jdbcTemplate.update(
				"INSERT INTO projet (id_projet, titre, description, date_soumission, score) VALUES (?, ?, ?, CURRENT_TIMESTAMP, 0)",
				idProjet, titre, description );

		var sql = "INSERT INTO equipe (id_equipe, nom_equipe, date_creation, id_hackathon, " + equipeMentorColumn
				+ ", id_projet, id_hackathon_1) VALUES (?, ?, CURRENT_DATE, ?, ?, ?, ?)";
		jdbcTemplate.update( sql, idEquipe, nomEquipe, idHackathon, idMentor, idProjet, idHackathon );

		jdbcTemplate.update( "INSERT INTO appartenir (id_utilisateur, id_equipe) VALUES (?, ?)", idUtilisateur, idEquipe );
		assignerRoleParticipantSiBesoin( idUtilisateur );
		jdbcTemplate.update( "UPDATE equipe SET id_chef = ?, statut_validation = 'en_attente' WHERE id_equipe = ?", idUtilisateur, idEquipe );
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

	private int ensureMentor() {
		var mentorIdColumn = getExistingColumn( "mentor", "id_mentor", "id_menthor", "id_menthoi" );
		Integer count = jdbcTemplate.queryForObject( "SELECT COUNT(*) FROM mentor", Integer.class );
		if ( count != null && count > 0 ) {
			return jdbcTemplate.queryForObject(
					"SELECT " + mentorIdColumn + " FROM mentor ORDER BY " + mentorIdColumn + " LIMIT 1", Integer.class );
		}
		jdbcTemplate.update( "INSERT INTO mentor (" + mentorIdColumn + ", nom, prenom) VALUES (1, 'Mentor', 'Principal')" );
		return 1;
	}

	private String getExistingColumn( String table, String... candidates ) {
		for ( var candidate : candidates ) {
			Integer count = jdbcTemplate.queryForObject(
					"SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = current_schema() AND table_name = ? AND column_name = ?",
					Integer.class, table, candidate );
			if ( count != null && count > 0 ) return candidate;
		}
		throw new IllegalStateException( "Colonne introuvable dans la table " + table );
	}

	private int nextId( String table, String idColumn ) {
		Integer nextId = jdbcTemplate.queryForObject(
				"SELECT COALESCE(MAX(" + idColumn + "), 0) + 1 FROM " + table, Integer.class );
		return nextId == null ? 1 : nextId;
	}
}
