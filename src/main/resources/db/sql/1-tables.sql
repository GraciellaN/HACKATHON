DROP SCHEMA IF EXISTS public CASCADE;
CREATE SCHEMA public;

CREATE TABLE utilisateur (
   id_utilisateur INTEGER,
   nom            VARCHAR(50)  NOT NULL,
   prenom         VARCHAR(50)  NOT NULL,
   email          VARCHAR(100) NOT NULL CHECK (email LIKE '%_@_%._%'),
   competence     VARCHAR(50),
   mot_de_passe   VARCHAR(255) NOT NULL,
   PRIMARY KEY (id_utilisateur),
   UNIQUE (email)
);

CREATE TABLE projet (
   id_projet       VARCHAR(50),
   titre           VARCHAR(100) NOT NULL,
   description     VARCHAR(500) NOT NULL,
   date_soumission TIMESTAMP    NOT NULL,
   score           INTEGER      NOT NULL DEFAULT 0 CHECK (score BETWEEN 0 AND 20),
   PRIMARY KEY (id_projet)
);

CREATE TABLE hackathon (
   id_hackathon         INTEGER,
   nom                  VARCHAR(50),
   date_debut           DATE        NOT NULL,
   date_fin             DATE        NOT NULL CHECK (date_fin > date_debut),
   statut               VARCHAR(50),
   lieu                 VARCHAR(50) NOT NULL,
   soumissions_ouvertes BOOLEAN     DEFAULT TRUE,
   resultats_publies    BOOLEAN     DEFAULT FALSE,
   PRIMARY KEY (id_hackathon)
);

CREATE TABLE role (
   id_role INTEGER,
   nom     VARCHAR(50) NOT NULL,
   PRIMARY KEY (id_role),
   UNIQUE (nom)
);

CREATE TABLE evaluation (
   id_evaluation       INTEGER,
   note                INTEGER     CHECK (note BETWEEN 0 AND 20),
   commentaires        VARCHAR(500),
   id_utilisateur_jury INTEGER     NOT NULL,
   id_projet           VARCHAR(50) NOT NULL,
   PRIMARY KEY (id_evaluation),
   UNIQUE (id_utilisateur_jury, id_projet),
   FOREIGN KEY (id_utilisateur_jury) REFERENCES utilisateur (id_utilisateur),
   FOREIGN KEY (id_projet)           REFERENCES projet (id_projet)
);

CREATE TABLE partenaire (
   id_partenaire    INTEGER,
   nom              VARCHAR(50) NOT NULL,
   type_partenaires VARCHAR(50),
   PRIMARY KEY (id_partenaire)
);

CREATE TABLE mentor (
   id_mentor INTEGER,
   nom       VARCHAR(50) NOT NULL,
   prenom    VARCHAR(50) NOT NULL,
   PRIMARY KEY (id_mentor)
);

CREATE TABLE equipe (
   id_equipe         INTEGER,
   nom_equipe        VARCHAR(50) NOT NULL,
   date_creation     DATE        NOT NULL,
   id_hackathon      INTEGER,
   id_mentor         INTEGER     NOT NULL,
   id_projet         VARCHAR(50) NOT NULL,
   id_hackathon_1    INTEGER     NOT NULL,
   id_chef           INTEGER,
   statut_validation VARCHAR(20) DEFAULT 'accepte',
   qualifiee         BOOLEAN     DEFAULT FALSE,
   PRIMARY KEY (id_equipe),
   FOREIGN KEY (id_mentor)      REFERENCES mentor (id_mentor),
   FOREIGN KEY (id_projet)      REFERENCES projet (id_projet),
   FOREIGN KEY (id_hackathon_1) REFERENCES hackathon (id_hackathon),
   FOREIGN KEY (id_chef)        REFERENCES utilisateur (id_utilisateur)
);

CREATE TABLE conference (
   id_conference VARCHAR(50),
   titre         VARCHAR(100) NOT NULL,
   description   VARCHAR(500),
   lieu          VARCHAR(100),
   horaires      VARCHAR(50),
   id_partenaire INTEGER      NOT NULL,
   id_hackathon  INTEGER      NOT NULL,
   PRIMARY KEY (id_conference),
   FOREIGN KEY (id_partenaire) REFERENCES partenaire (id_partenaire),
   FOREIGN KEY (id_hackathon)  REFERENCES hackathon (id_hackathon)
);

CREATE TABLE appartenir (
   id_utilisateur INTEGER,
   id_equipe      INTEGER,
   PRIMARY KEY (id_utilisateur, id_equipe),
   FOREIGN KEY (id_utilisateur) REFERENCES utilisateur (id_utilisateur),
   FOREIGN KEY (id_equipe)      REFERENCES equipe (id_equipe)
);

CREATE TABLE accueillir (
   id_hackathon  INTEGER,
   id_partenaire INTEGER,
   PRIMARY KEY (id_hackathon, id_partenaire),
   FOREIGN KEY (id_hackathon)  REFERENCES hackathon (id_hackathon),
   FOREIGN KEY (id_partenaire) REFERENCES partenaire (id_partenaire)
);

CREATE TABLE participer (
   id_utilisateur INTEGER,
   id_hackathon   INTEGER,
   id_role        INTEGER,
   PRIMARY KEY (id_utilisateur, id_hackathon, id_role),
   FOREIGN KEY (id_utilisateur) REFERENCES utilisateur (id_utilisateur),
   FOREIGN KEY (id_hackathon)   REFERENCES hackathon (id_hackathon),
   FOREIGN KEY (id_role)        REFERENCES role (id_role)
);

CREATE TABLE invitation (
   id_invitation  SERIAL,
   id_equipe      INTEGER,
   id_utilisateur INTEGER,
   statut         VARCHAR(20) DEFAULT 'en_attente',
   PRIMARY KEY (id_invitation),
   FOREIGN KEY (id_equipe)      REFERENCES equipe (id_equipe),
   FOREIGN KEY (id_utilisateur) REFERENCES utilisateur (id_utilisateur)
);

CREATE TABLE demande_adhesion (
   id_demande     SERIAL,
   id_equipe      INTEGER,
   id_utilisateur INTEGER,
   statut         VARCHAR(20) DEFAULT 'en_attente',
   PRIMARY KEY (id_demande),
   FOREIGN KEY (id_equipe)      REFERENCES equipe (id_equipe),
   FOREIGN KEY (id_utilisateur) REFERENCES utilisateur (id_utilisateur)
);

CREATE TABLE mission (
   id_mission              INTEGER,
   titre                   VARCHAR(100) NOT NULL,
   description             VARCHAR(500),
   lieu                    VARCHAR(100),
   horaires                VARCHAR(50),
   statut                  VARCHAR(20) DEFAULT 'a_faire',
   id_utilisateur_benevole INTEGER,
   id_hackathon            INTEGER,
   PRIMARY KEY (id_mission),
   FOREIGN KEY (id_utilisateur_benevole) REFERENCES utilisateur (id_utilisateur),
   FOREIGN KEY (id_hackathon)            REFERENCES hackathon (id_hackathon)
);

CREATE TABLE annonce (
   id_annonce    INTEGER,
   titre         VARCHAR(100)  NOT NULL,
   message       VARCHAR(1000) NOT NULL,
   date_creation TIMESTAMP     DEFAULT CURRENT_TIMESTAMP,
   id_hackathon  INTEGER,
   PRIMARY KEY (id_annonce),
   FOREIGN KEY (id_hackathon) REFERENCES hackathon (id_hackathon)
);
