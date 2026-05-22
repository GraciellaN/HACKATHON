-- Comptes de test
-- admin@mail.com  / admin1234  -> role ADMIN (hardcode dans SecurityService)
-- max@mail.com    / max1234    -> Participant
-- mika@mail.com   / mika1234   -> Participant
-- jury@mail.com   / jury1234   -> Jury

INSERT INTO utilisateur (id_utilisateur, nom, prenom, email, competence, mot_de_passe) VALUES
(1, 'Admin', 'Admin', 'admin@mail.com', 'Gestion',    'admin1234'),
(2, 'Max',   'Max',   'max@mail.com',   'Dev',        'max1234'),
(3, 'Mika',  'Mika',  'mika@mail.com',  'Design',     'mika1234'),
(4, 'Jury',  'Jury',  'jury@mail.com',  'Evaluation', 'jury1234');

INSERT INTO role (id_role, nom) VALUES
(1, 'Participant'),
(2, 'Jury'),
(3, 'Administrateur'),
(4, 'Mentor');

INSERT INTO hackathon (id_hackathon, nom, date_debut, date_fin, statut, lieu) VALUES
(1, 'Hackat''School', CURRENT_DATE, CURRENT_DATE + 2, 'En cours', 'Campus');

INSERT INTO mentor (id_mentor, nom, prenom) VALUES
(1, 'Mentor', 'Principal');

-- max et mika sont participants, jury a le role jury
INSERT INTO participer (id_utilisateur, id_hackathon, id_role) VALUES
(2, 1, 1),
(3, 1, 1),
(4, 1, 2);
