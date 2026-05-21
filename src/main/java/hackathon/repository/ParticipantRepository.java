package hackathon.repository;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class ParticipantRepository {

	private final JdbcTemplate jdbcTemplate;

	public Long findEquipeUtilisateur( Long idUtilisateur ) {
		var equipes = jdbcTemplate.queryForList(
				"SELECT id_equipe FROM appartenir WHERE id_utilisateur = ? ORDER BY id_equipe LIMIT 1",
				Long.class, idUtilisateur );
		return equipes.isEmpty() ? null : equipes.get( 0 );
	}

	public EquipeInfo findEquipeInfo( Long idEquipe ) {
		var list = jdbcTemplate.query(
				"SELECT id_equipe, nom_equipe, COALESCE(id_chef, 0) AS id_chef FROM equipe WHERE id_equipe = ?",
				(rs, i) -> new EquipeInfo( rs.getLong( "id_equipe" ), rs.getString( "nom_equipe" ), rs.getLong( "id_chef" ) ),
				idEquipe );
		return list.isEmpty() ? null : list.get( 0 );
	}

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

	public List<InvitationRecueView> findInvitationsRecues( Long idUtilisateur ) {
		return jdbcTemplate.query(
				"""
				SELECT i.id_invitation, e.nom_equipe,
				       COALESCE(u.prenom, '') AS prenom_chef,
				       COALESCE(u.nom, '') AS nom_chef
				FROM invitation i
				INNER JOIN equipe e ON e.id_equipe = i.id_equipe
				LEFT JOIN utilisateur u ON u.id_utilisateur = e.id_chef
				WHERE i.id_utilisateur = ? AND i.statut = 'en_attente'
				ORDER BY i.id_invitation
				""",
				(rs, i) -> new InvitationRecueView(
						rs.getInt( "id_invitation" ),
						rs.getString( "nom_equipe" ),
						rs.getString( "prenom_chef" ),
						rs.getString( "nom_chef" ) ),
				idUtilisateur );
	}

	public List<InvitationEnvoyeeView> findInvitationsEnvoyees( Long idEquipe ) {
		return jdbcTemplate.query(
				"""
				SELECT i.id_invitation, u.nom, u.prenom, u.email
				FROM invitation i
				INNER JOIN utilisateur u ON u.id_utilisateur = i.id_utilisateur
				WHERE i.id_equipe = ? AND i.statut = 'en_attente'
				ORDER BY u.nom
				""",
				(rs, i) -> new InvitationEnvoyeeView(
						rs.getInt( "id_invitation" ),
						rs.getString( "nom" ),
						rs.getString( "prenom" ),
						rs.getString( "email" ) ),
				idEquipe );
	}

	public List<ParticipantInvitable> findParticipantsSansEquipe( Long idEquipe ) {
		return jdbcTemplate.query(
				"""
				SELECT u.id_utilisateur, u.nom, u.prenom, u.email
				FROM utilisateur u
				INNER JOIN participer p ON p.id_utilisateur = u.id_utilisateur
				INNER JOIN role r ON r.id_role = p.id_role
				WHERE LOWER(r.nom) = 'participant'
				  AND u.id_utilisateur NOT IN (SELECT id_utilisateur FROM appartenir)
				  AND u.id_utilisateur NOT IN (
				      SELECT id_utilisateur FROM invitation
				      WHERE id_equipe = ? AND statut = 'en_attente'
				  )
				ORDER BY u.nom, u.prenom
				""",
				(rs, i) -> new ParticipantInvitable(
						rs.getLong( "id_utilisateur" ),
						rs.getString( "nom" ),
						rs.getString( "prenom" ),
						rs.getString( "email" ) ),
				idEquipe );
	}

	public void inviter( Long idEquipe, Long idUtilisateur ) {
		if ( findEquipeUtilisateur( idUtilisateur ) != null ) {
			throw new IllegalStateException( "Ce participant est deja dans une equipe." );
		}
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM invitation WHERE id_equipe = ? AND id_utilisateur = ? AND statut = 'en_attente'",
				Integer.class, idEquipe, idUtilisateur );
		if ( count != null && count > 0 ) {
			throw new IllegalStateException( "Une invitation est deja en attente pour ce participant." );
		}
		jdbcTemplate.update(
				"INSERT INTO invitation (id_equipe, id_utilisateur, statut) VALUES (?, ?, 'en_attente')",
				idEquipe, idUtilisateur );
	}

	@Transactional
	public void accepterInvitation( int idInvitation, Long idUtilisateur ) {
		var equipes = jdbcTemplate.queryForList(
				"SELECT id_equipe FROM invitation WHERE id_invitation = ? AND id_utilisateur = ? AND statut = 'en_attente'",
				Long.class, idInvitation, idUtilisateur );
		if ( equipes.isEmpty() ) {
			throw new IllegalStateException( "Invitation introuvable." );
		}
		if ( findEquipeUtilisateur( idUtilisateur ) != null ) {
			throw new IllegalStateException( "Vous etes deja dans une equipe." );
		}
		long idEquipe = equipes.get( 0 );
		jdbcTemplate.update( "INSERT INTO appartenir (id_utilisateur, id_equipe) VALUES (?, ?)", idUtilisateur, idEquipe );
		jdbcTemplate.update( "UPDATE invitation SET statut = 'acceptee' WHERE id_invitation = ?", idInvitation );
		jdbcTemplate.update(
				"UPDATE invitation SET statut = 'annulee' WHERE id_utilisateur = ? AND statut = 'en_attente' AND id_invitation <> ?",
				idUtilisateur, idInvitation );
	}

	public void refuserInvitation( int idInvitation, Long idUtilisateur ) {
		jdbcTemplate.update(
				"UPDATE invitation SET statut = 'refusee' WHERE id_invitation = ? AND id_utilisateur = ?",
				idInvitation, idUtilisateur );
	}

	public void annulerInvitation( int idInvitation, Long idChef ) {
		jdbcTemplate.update(
				"""
				UPDATE invitation SET statut = 'annulee'
				WHERE id_invitation = ?
				  AND id_equipe IN (SELECT id_equipe FROM equipe WHERE id_chef = ?)
				  AND statut = 'en_attente'
				""",
				idInvitation, idChef );
	}

	public void retirerMembre( Long idEquipe, Long idUtilisateurARetirer, Long idChef ) {
		if ( idUtilisateurARetirer.equals( idChef ) ) {
			throw new IllegalStateException( "Le chef ne peut pas se retirer de son equipe." );
		}
		jdbcTemplate.update(
				"DELETE FROM appartenir WHERE id_utilisateur = ? AND id_equipe = ?",
				idUtilisateurARetirer, idEquipe );
	}

	@Transactional
	public void creerEquipe( Long idUtilisateur, String nomEquipe, String titre, String description ) {
		if ( findEquipeUtilisateur( idUtilisateur ) != null ) {
			throw new IllegalStateException( "Vous appartenez deja a une equipe." );
		}

		int	idHackathon		= ensureHackathon();
		int	idMentor		= ensureMentor();
		int	idEquipe		= nextId( "equipe", "id_equipe" );
		var	idProjet		= "EQUIPE-" + idEquipe;
		var	equipeMentorColumn	= getExistingColumn( "equipe", "id_mentor", "id_menthor", "id_menthoi" );

		jdbcTemplate.update(
				"INSERT INTO projet (id_projet, titre, description, date_soumission, score) VALUES (?, ?, ?, CURRENT_TIMESTAMP, 0)",
				idProjet, titre, description );

		var sql = "INSERT INTO equipe (id_equipe, nom_equipe, date_creation, id_hackathon, " + equipeMentorColumn
				+ ", id_projet, id_hackathon_1) VALUES (?, ?, CURRENT_DATE, ?, ?, ?, ?)";
		jdbcTemplate.update( sql, idEquipe, nomEquipe, idHackathon, idMentor, idProjet, idHackathon );

		jdbcTemplate.update( "INSERT INTO appartenir (id_utilisateur, id_equipe) VALUES (?, ?)", idUtilisateur, idEquipe );
		jdbcTemplate.update( "UPDATE equipe SET id_chef = ?, statut_validation = 'en_attente' WHERE id_equipe = ?", idUtilisateur, idEquipe );
	}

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

	public void demanderAdhesion( Long idEquipe, Long idUtilisateur ) {
		if ( findEquipeUtilisateur( idUtilisateur ) != null ) {
			throw new IllegalStateException( "Vous etes deja dans une equipe." );
		}
		Integer count = jdbcTemplate.queryForObject(
				"SELECT COUNT(*) FROM demande_adhesion WHERE id_equipe = ? AND id_utilisateur = ? AND statut = 'en_attente'",
				Integer.class, idEquipe, idUtilisateur );
		if ( count != null && count > 0 ) {
			throw new IllegalStateException( "Vous avez deja une demande en attente pour cette equipe." );
		}
		jdbcTemplate.update(
				"INSERT INTO demande_adhesion (id_equipe, id_utilisateur, statut) VALUES (?, ?, 'en_attente')",
				idEquipe, idUtilisateur );
	}

	public List<DemandeView> findDemandesRecues( Long idEquipe ) {
		return jdbcTemplate.query(
				"""
				SELECT d.id_demande, u.nom, u.prenom, u.email
				FROM demande_adhesion d
				INNER JOIN utilisateur u ON u.id_utilisateur = d.id_utilisateur
				WHERE d.id_equipe = ? AND d.statut = 'en_attente'
				ORDER BY u.nom
				""",
				(rs, i) -> new DemandeView(
						rs.getInt( "id_demande" ),
						rs.getString( "nom" ),
						rs.getString( "prenom" ),
						rs.getString( "email" ) ),
				idEquipe );
	}

	@Transactional
	public void accepterDemande( int idDemande, Long idChef ) {
		var rows = jdbcTemplate.query(
				"SELECT id_equipe, id_utilisateur FROM demande_adhesion WHERE id_demande = ? AND statut = 'en_attente'",
				(rs, i) -> new long[]{ rs.getLong( "id_equipe" ), rs.getLong( "id_utilisateur" ) },
				idDemande );
		if ( rows.isEmpty() ) throw new IllegalStateException( "Demande introuvable." );
		long idEquipe = rows.get( 0 )[0];
		long idUtilisateur = rows.get( 0 )[1];
		if ( !isChefEquipe( idChef, idEquipe ) ) throw new IllegalStateException( "Vous n'etes pas chef de cette equipe." );
		jdbcTemplate.update( "INSERT INTO appartenir (id_utilisateur, id_equipe) VALUES (?, ?)", idUtilisateur, idEquipe );
		jdbcTemplate.update( "UPDATE demande_adhesion SET statut = 'acceptee' WHERE id_demande = ?", idDemande );
	}

	public void refuserDemande( int idDemande, Long idChef ) {
		jdbcTemplate.update(
				"""
				UPDATE demande_adhesion SET statut = 'refusee'
				WHERE id_demande = ?
				  AND id_equipe IN (SELECT id_equipe FROM equipe WHERE id_chef = ?)
				""",
				idDemande, idChef );
	}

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

	public boolean isEquipeQualifiee( Long idEquipe ) {
		var list = jdbcTemplate.queryForList(
				"SELECT COALESCE(qualifiee, FALSE) FROM equipe WHERE id_equipe = ?",
				Boolean.class, idEquipe );
		return !list.isEmpty() && Boolean.TRUE.equals( list.get( 0 ) );
	}

	public boolean soumissionsOuvertes() {
		var list = jdbcTemplate.queryForList(
				"SELECT COALESCE(soumissions_ouvertes, TRUE) FROM hackathon ORDER BY id_hackathon LIMIT 1",
				Boolean.class );
		return list.isEmpty() || Boolean.TRUE.equals( list.get( 0 ) );
	}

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

	public void soumettreProjet( Long idUtilisateur, String titre, String description ) {
		var projet = findProjetEquipeUtilisateur( idUtilisateur );
		if ( projet == null ) {
			throw new IllegalStateException( "Vous devez creer ou rejoindre une equipe avant de soumettre un projet." );
		}
		jdbcTemplate.update(
				"UPDATE projet SET titre = ?, description = ?, date_soumission = CURRENT_TIMESTAMP WHERE id_projet = ?",
				titre, description, projet.idProjet() );
	}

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

	private int ensureHackathon() {
		Integer count = jdbcTemplate.queryForObject( "SELECT COUNT(*) FROM hackathon", Integer.class );
		if ( count != null && count > 0 ) {
			return jdbcTemplate.queryForObject(
					"SELECT id_hackathon FROM hackathon ORDER BY id_hackathon LIMIT 1", Integer.class );
		}
		jdbcTemplate.update(
				"INSERT INTO hackathon (id_hackathon, nom, date_debut, date_fin, statut, lieu) VALUES (1, 'Hackat''School', CURRENT_DATE, CURRENT_DATE + 2, 'En cours', 'Campus')" );
		return 1;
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

	public record EquipeInfo(Long idEquipe, String nomEquipe, Long idChef) {}

	public record MembreView(Long idUtilisateur, String nom, String prenom, boolean estChef) {}

	public record InvitationRecueView(int idInvitation, String nomEquipe, String prenomChef, String nomChef) {}

	public record InvitationEnvoyeeView(int idInvitation, String nom, String prenom, String email) {}

	public record ParticipantInvitable(Long idUtilisateur, String nom, String prenom, String email) {}

	public record ProjetEquipe(Long idEquipe, String idProjet, String titre, String description) {}

	public record ResultatProjet(String titre, String description, int score) {}

	public record EquipeAccepteeView(int idEquipe, String nomEquipe, String titre, String description, int nbMembres) {}

	public record DemandeView(int idDemande, String nom, String prenom, String email) {}
}
