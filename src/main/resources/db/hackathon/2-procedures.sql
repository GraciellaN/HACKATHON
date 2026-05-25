
-- Supprime tous les triggers du schema

DO
$code$
   DECLARE
      r RECORD;
   BEGIN
      FOR r IN
         SELECT 'DROP TRIGGER ' || trigger_name || ' ON ' || event_object_table AS sql
			FROM information_schema.triggers t
            WHERE trigger_schema = CURRENT_SCHEMA
            GROUP BY event_object_table, trigger_name
            LOOP
               EXECUTE r.sql;
            END LOOP;
   END;
$code$;


-- Supprime toutes les fonctions du schema

DO
$code$
DECLARE
	r RECORD;
BEGIN
	FOR r IN
		SELECT 'DROP FUNCTION ' || ns.nspname || '.' || proname
            || '(' || oidvectortypes(proargtypes) || ')' AS sql
		FROM pg_proc INNER JOIN pg_namespace ns ON (pg_proc.pronamespace = ns.oid)
		WHERE ns.nspname = current_schema
	LOOP
		EXECUTE r.sql;
	END LOOP;
END;
$code$;


-- Fonctions

CREATE OR REPLACE FUNCTION next_integer_id(p_table TEXT, p_column TEXT)
RETURNS INTEGER
LANGUAGE plpgsql
AS
$code$
DECLARE
	v_next INTEGER;
BEGIN
	EXECUTE FORMAT('SELECT COALESCE(MAX(%I), 0) + 1 FROM %I', p_column, p_table) INTO v_next;
	RETURN COALESCE(v_next, 1);
END;
$code$;


CREATE OR REPLACE FUNCTION get_hackathon_courant()
RETURNS INTEGER
LANGUAGE plpgsql
AS
$code$
DECLARE
	v_id_hackathon INTEGER;
BEGIN
	SELECT id_hackathon
	INTO v_id_hackathon
	FROM hackathon
	ORDER BY id_hackathon
	LIMIT 1;

	IF v_id_hackathon IS NULL THEN
		v_id_hackathon := 1;
		INSERT INTO hackathon (id_hackathon, nom, date_debut, date_fin, statut, lieu)
		VALUES (v_id_hackathon, 'Hackat''School', CURRENT_DATE, CURRENT_DATE + 1, 'En preparation', 'Campus');
	END IF;

	RETURN v_id_hackathon;
END;
$code$;


CREATE OR REPLACE FUNCTION attribuer_role_utilisateur(
	p_id_utilisateur INTEGER,
	p_nom_role VARCHAR,
	p_id_hackathon INTEGER DEFAULT NULL
)
RETURNS VOID
LANGUAGE plpgsql
AS
$code$
DECLARE
	v_id_hackathon INTEGER;
	v_id_role INTEGER;
BEGIN
	v_id_hackathon := COALESCE(p_id_hackathon, get_hackathon_courant());

	SELECT id_role
	INTO v_id_role
	FROM role
	WHERE LOWER(nom) = LOWER(p_nom_role)
	LIMIT 1;

	IF v_id_role IS NULL THEN
		v_id_role := next_integer_id('role', 'id_role');
		INSERT INTO role (id_role, nom) VALUES (v_id_role, p_nom_role);
	END IF;

	INSERT INTO participer (id_utilisateur, id_hackathon, id_role)
	SELECT p_id_utilisateur, v_id_hackathon, v_id_role
	WHERE NOT EXISTS (
		SELECT 1
		FROM participer
		WHERE id_utilisateur = p_id_utilisateur
		  AND id_hackathon = v_id_hackathon
		  AND id_role = v_id_role
	);
END;
$code$;


CREATE OR REPLACE FUNCTION inscrire_utilisateur_hackathon(
	p_id_utilisateur INTEGER,
	p_nom_role VARCHAR,
	p_id_hackathon INTEGER DEFAULT NULL
)
RETURNS VOID
LANGUAGE plpgsql
AS
$code$
BEGIN
	PERFORM attribuer_role_utilisateur(p_id_utilisateur, p_nom_role, p_id_hackathon);
END;
$code$;


CREATE OR REPLACE FUNCTION ajouter_membre_equipe(
	p_id_utilisateur INTEGER,
	p_id_equipe INTEGER
)
RETURNS VOID
LANGUAGE plpgsql
AS
$code$
DECLARE
	v_deja_en_equipe INTEGER;
	v_id_hackathon INTEGER;
BEGIN
	SELECT id_equipe
	INTO v_deja_en_equipe
	FROM appartenir
	WHERE id_utilisateur = p_id_utilisateur
	LIMIT 1;

	IF v_deja_en_equipe IS NOT NULL AND v_deja_en_equipe <> p_id_equipe THEN
		RAISE EXCEPTION 'Utilisateur deja membre d''une equipe';
	END IF;

	SELECT COALESCE(id_hackathon_1, id_hackathon)
	INTO v_id_hackathon
	FROM equipe
	WHERE id_equipe = p_id_equipe;

	IF v_id_hackathon IS NULL THEN
		RAISE EXCEPTION 'Equipe introuvable';
	END IF;

	INSERT INTO appartenir (id_utilisateur, id_equipe)
	SELECT p_id_utilisateur, p_id_equipe
	WHERE NOT EXISTS (
		SELECT 1 FROM appartenir
		WHERE id_utilisateur = p_id_utilisateur AND id_equipe = p_id_equipe
	);

	PERFORM attribuer_role_utilisateur(p_id_utilisateur, 'Participant', v_id_hackathon);
END;
$code$;


CREATE OR REPLACE FUNCTION creer_equipe(
	p_id_chef INTEGER,
	p_nom_equipe VARCHAR,
	p_titre_projet VARCHAR,
	p_description_projet VARCHAR
)
RETURNS INTEGER
LANGUAGE plpgsql
AS
$code$
DECLARE
	v_id_hackathon INTEGER;
	v_id_mentor INTEGER;
	v_id_equipe INTEGER;
	v_id_projet VARCHAR;
BEGIN
	IF EXISTS (SELECT 1 FROM appartenir WHERE id_utilisateur = p_id_chef) THEN
		RAISE EXCEPTION 'Le chef appartient deja a une equipe';
	END IF;

	v_id_hackathon := get_hackathon_courant();
	v_id_equipe := next_integer_id('equipe', 'id_equipe');
	v_id_projet := 'EQUIPE-' || v_id_equipe;

	SELECT id_mentor INTO v_id_mentor FROM mentor ORDER BY id_mentor LIMIT 1;
	IF v_id_mentor IS NULL THEN
		v_id_mentor := 1;
		INSERT INTO mentor (id_mentor, nom, prenom) VALUES (v_id_mentor, 'Mentor', 'Principal');
	END IF;

	INSERT INTO projet (id_projet, titre, description, date_soumission, score)
	VALUES (v_id_projet, p_titre_projet, p_description_projet, CURRENT_TIMESTAMP, 0);

	INSERT INTO equipe (
		id_equipe, nom_equipe, date_creation, id_hackathon, id_mentor,
		id_projet, id_hackathon_1, id_chef, statut_validation, qualifiee
	)
	VALUES (
		v_id_equipe, p_nom_equipe, CURRENT_DATE, v_id_hackathon, v_id_mentor,
		v_id_projet, v_id_hackathon, p_id_chef, 'en_attente', FALSE
	);

	PERFORM ajouter_membre_equipe(p_id_chef, v_id_equipe);
	RETURN v_id_equipe;
END;
$code$;


CREATE OR REPLACE FUNCTION calculer_moyenne_projet(p_id_projet VARCHAR)
RETURNS INTEGER
LANGUAGE plpgsql
AS
$code$
DECLARE
	v_score INTEGER;
BEGIN
	SELECT COALESCE(ROUND(AVG(note))::INTEGER, 0)
	INTO v_score
	FROM evaluation
	WHERE id_projet = p_id_projet
	  AND note IS NOT NULL;

	UPDATE projet
	SET score = v_score
	WHERE id_projet = p_id_projet;

	RETURN v_score;
END;
$code$;


CREATE OR REPLACE FUNCTION ajouter_evaluation(
	p_id_utilisateur_jury INTEGER,
	p_id_projet VARCHAR,
	p_note INTEGER DEFAULT 0,
	p_commentaires VARCHAR DEFAULT ''
)
RETURNS INTEGER
LANGUAGE plpgsql
AS
$code$
DECLARE
	v_id_evaluation INTEGER;
BEGIN
	IF NOT EXISTS (
		SELECT 1
		FROM participer p
		INNER JOIN role r ON r.id_role = p.id_role
		WHERE p.id_utilisateur = p_id_utilisateur_jury
		  AND LOWER(r.nom) = 'jury'
	) THEN
		RAISE EXCEPTION 'Seul un jury peut evaluer un projet';
	END IF;

	IF EXISTS (
		SELECT 1 FROM evaluation
		WHERE id_utilisateur_jury = p_id_utilisateur_jury
		  AND id_projet = p_id_projet
	) THEN
		RAISE EXCEPTION 'Ce jury a deja une evaluation pour ce projet';
	END IF;

	v_id_evaluation := next_integer_id('evaluation', 'id_evaluation');

	INSERT INTO evaluation (id_evaluation, note, commentaires, id_utilisateur_jury, id_projet)
	VALUES (v_id_evaluation, p_note, p_commentaires, p_id_utilisateur_jury, p_id_projet);

	RETURN v_id_evaluation;
END;
$code$;


CREATE OR REPLACE FUNCTION verifier_jury_evaluation()
RETURNS TRIGGER
LANGUAGE plpgsql
AS
$code$
BEGIN
	IF NOT EXISTS (
		SELECT 1
		FROM participer p
		INNER JOIN role r ON r.id_role = p.id_role
		WHERE p.id_utilisateur = NEW.id_utilisateur_jury
		  AND LOWER(r.nom) = 'jury'
	) THEN
		RAISE EXCEPTION 'Seul un jury peut evaluer un projet';
	END IF;

	RETURN NEW;
END;
$code$;


CREATE OR REPLACE FUNCTION recalculer_score_projet_evaluation()
RETURNS TRIGGER
LANGUAGE plpgsql
AS
$code$
BEGIN
	IF TG_OP = 'DELETE' THEN
		PERFORM calculer_moyenne_projet(OLD.id_projet);
		RETURN OLD;
	END IF;

	PERFORM calculer_moyenne_projet(NEW.id_projet);

	IF TG_OP = 'UPDATE' AND OLD.id_projet <> NEW.id_projet THEN
		PERFORM calculer_moyenne_projet(OLD.id_projet);
	END IF;

	RETURN NEW;
END;
$code$;


CREATE OR REPLACE FUNCTION attribuer_role_participant_appartenance()
RETURNS TRIGGER
LANGUAGE plpgsql
AS
$code$
DECLARE
	v_id_hackathon INTEGER;
BEGIN
	SELECT COALESCE(id_hackathon_1, id_hackathon)
	INTO v_id_hackathon
	FROM equipe
	WHERE id_equipe = NEW.id_equipe;

	PERFORM attribuer_role_utilisateur(NEW.id_utilisateur, 'Participant', v_id_hackathon);
	RETURN NEW;
END;
$code$;


-- Triggers

CREATE UNIQUE INDEX IF NOT EXISTS uq_evaluation_jury_projet
ON evaluation (id_utilisateur_jury, id_projet);


CREATE TRIGGER trg_verifier_jury_evaluation
BEFORE INSERT OR UPDATE OF id_utilisateur_jury ON evaluation
FOR EACH ROW
EXECUTE FUNCTION verifier_jury_evaluation();


CREATE TRIGGER trg_recalculer_score_projet_evaluation
AFTER INSERT OR UPDATE OR DELETE ON evaluation
FOR EACH ROW
EXECUTE FUNCTION recalculer_score_projet_evaluation();


CREATE TRIGGER trg_attribuer_role_participant_appartenance
AFTER INSERT ON appartenir
FOR EACH ROW
EXECUTE FUNCTION attribuer_role_participant_appartenance();
