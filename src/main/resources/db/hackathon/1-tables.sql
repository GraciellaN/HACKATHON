DROP SCHEMA IF EXISTS public CASCADE;
CREATE SCHEMA public;

CREATE TABLE Utilisateur(
   id_utilisateur INTEGER,
   Nom VARCHAR(50)  NOT NULL,
   prenom VARCHAR(50)  NOT NULL,
   email VARCHAR(50)  NOT NULL CHECK (email LIKE '%_@_%._%'),
   competence VARCHAR(50) ,
   mot_de_passe VARCHAR(255)  NOT NULL,
   PRIMARY KEY(id_utilisateur),
   UNIQUE(email)
);

CREATE TABLE Projet(
   id_projet VARCHAR(50) ,
   titre VARCHAR(50)  NOT NULL,
   description VARCHAR(50)  NOT NULL,
   date_soumission TIMESTAMP NOT NULL,
   score INTEGER NOT NULL CHECK (score BETWEEN 0 AND 20),
   PRIMARY KEY(id_projet)
);

CREATE TABLE Hackathon(
   id_hackathon INTEGER,
   nom VARCHAR(50) ,
   date_debut DATE NOT NULL,
   date_fin DATE NOT NULL CHECK (date_fin > date_debut),
   Statut VARCHAR(50)  CHECK (statut IN ('Pr�vu', 'En cours', 'Termin�')),
   lieu VARCHAR(50)  NOT NULL,
   PRIMARY KEY(id_hackathon)
);

CREATE TABLE Role(
   id_role INTEGER,
   nom VARCHAR(50)  NOT NULL CHECK (nom IN ('Participant', 'Jury', 'Mentor', 'Admin', 'Chef de projet')),
   PRIMARY KEY(id_role),
   UNIQUE(nom)
);

CREATE TABLE Evaluation(
   id_evaluation INTEGER,
   note INTEGER CHECK (note BETWEEN 0 AND 20),
   commentaires VARCHAR(50) ,
   id_utilisateur_jury INTEGER NOT NULL,
   id_projet VARCHAR(50)  NOT NULL,
   PRIMARY KEY(id_evaluation),
   FOREIGN KEY(id_utilisateur_jury) REFERENCES Utilisateur(id_utilisateur),
   FOREIGN KEY(id_projet) REFERENCES Projet(id_projet)
);

CREATE TABLE Partenaire(
   id_partenaire INTEGER,
   nom VARCHAR(50)  NOT NULL,
   type_partenaires VARCHAR(50) ,
   PRIMARY KEY(id_partenaire)
);

CREATE TABLE Mentor(
   id_menthor INTEGER,
   nom VARCHAR(50)  NOT NULL,
   prenom VARCHAR(50)  NOT NULL,
   PRIMARY KEY(id_menthor)
);

CREATE TABLE Compte(
   id_compte INTEGER,
   pseudo VARCHAR(50)  NOT NULL,
   empreinte_mdp VARCHAR(255)  NOT NULL CHECK (LENGTH(empreinte_mdp) >= 8),
   email VARCHAR(50)  NOT NULL CHECK (email LIKE '%_@_%._%'),
   role_admin BOOLEAN NOT NULL DEFAULT FALSE,
   id_utilisateur INTEGER NOT NULL,
   PRIMARY KEY(id_compte),
   UNIQUE(id_utilisateur),
   UNIQUE(pseudo),
   UNIQUE(email),
   FOREIGN KEY(id_utilisateur) REFERENCES Utilisateur(id_utilisateur)
);

CREATE TABLE Equipe(
   id_equipe INTEGER,
   nom_equipe VARCHAR(50)  NOT NULL,
   date_creation DATE NOT NULL,
   id_hackathon INTEGER,
   id_menthor INTEGER,
   id_projet VARCHAR(50)  NOT NULL,
   id_hackathon_1 INTEGER NOT NULL,
   PRIMARY KEY(id_equipe),
   FOREIGN KEY(id_menthor) REFERENCES Mentor(id_menthor),
   FOREIGN KEY(id_projet) REFERENCES Projet(id_projet),
   FOREIGN KEY(id_hackathon_1) REFERENCES Hackathon(id_hackathon)
);

CREATE TABLE Conference(
   id_conference VARCHAR(50) ,
   titre VARCHAR(50)  NOT NULL,
   horaires TIME,
   id_partenaire INTEGER NOT NULL,
   id_hackathon INTEGER NOT NULL,
   PRIMARY KEY(id_conference),
   FOREIGN KEY(id_partenaire) REFERENCES Partenaire(id_partenaire),
   FOREIGN KEY(id_hackathon) REFERENCES Hackathon(id_hackathon)
);

CREATE TABLE Appartenir(
   id_utilisateur INTEGER,
   id_equipe INTEGER,
   PRIMARY KEY(id_utilisateur, id_equipe),
   FOREIGN KEY(id_utilisateur) REFERENCES Utilisateur(id_utilisateur),
   FOREIGN KEY(id_equipe) REFERENCES Equipe(id_equipe)
);

CREATE TABLE Accueillir(
   id_hackathon INTEGER,
   id_partenaire INTEGER,
   PRIMARY KEY(id_hackathon, id_partenaire),
   FOREIGN KEY(id_hackathon) REFERENCES Hackathon(id_hackathon),
   FOREIGN KEY(id_partenaire) REFERENCES Partenaire(id_partenaire)
);

CREATE TABLE Participer(
   id_utilisateur INTEGER,
   id_hackathon INTEGER,
   id_role INTEGER,
   PRIMARY KEY(id_utilisateur, id_hackathon, id_role),
   FOREIGN KEY(id_utilisateur) REFERENCES Utilisateur(id_utilisateur),
   FOREIGN KEY(id_hackathon) REFERENCES Hackathon(id_hackathon),
   FOREIGN KEY(id_role) REFERENCES Role(id_role)
);
