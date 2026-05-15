DELETE FROM compte;
DELETE FROM utilisateur;

CREATE SCHEMA IF NOT EXISTS ext;
CREATE EXTENSION IF NOT EXISTS pgcrypto WITH SCHEMA ext;

INSERT INTO utilisateur (id_utilisateur, nom, prenom, email, competence, mot_de_passe) VALUES
(1, 'Admin', 'Admin', 'admin@mail.com', 'Gestion', 'admin1234'),
(2, 'Max',   'Max',   'max@mail.com',   'Dev',     'max1234'),
(3, 'Mika',  'Mika',  'mika@mail.com',  'Design',  'mika1234'),
(4, 'Tom',   'Tom',   'tom@mail.com',   'Backend', 'tom1234'),
(5, 'Eva',   'Eva',   'eva@mail.com',   'Frontend','eva1234');

INSERT INTO compte (id_compte, pseudo, empreinte_mdp, email, role_admin, id_utilisateur) VALUES
(1, 'admin', ext.crypt('admin', ext.gen_salt('bf')), 'admin@mail.com', TRUE,  1),
(2, 'max',   ext.crypt('max',   ext.gen_salt('bf')), 'max@mail.com',   FALSE, 2),
(3, 'mika',  ext.crypt('mika',  ext.gen_salt('bf')), 'mika@mail.com',  FALSE, 3),
(4, 'tom',   ext.crypt('tom',   ext.gen_salt('bf')), 'tom@mail.com',   FALSE, 4),
(5, 'eva',   ext.crypt('eva',   ext.gen_salt('bf')), 'eva@mail.com',   FALSE, 5);

