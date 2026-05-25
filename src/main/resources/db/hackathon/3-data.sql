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

-- Utilisateurs lambda sans role
INSERT INTO utilisateur (id_utilisateur, nom, prenom, email, competence, mot_de_passe) VALUES
(10, 'Martin', 'Alice', 'alice.martin@mail.com', 'Developpement', 'user001'),
(11, 'Bernard', 'Lucas', 'lucas.bernard@mail.com', 'Design', 'user002'),
(12, 'Thomas', 'Emma', 'emma.thomas@mail.com', 'Communication', 'user003'),
(13, 'Petit', 'Hugo', 'hugo.petit@mail.com', 'Developpement', 'user004'),
(14, 'Robert', 'Lea', 'lea.robert@mail.com', 'Gestion', 'user005'),
(15, 'Richard', 'Nathan', 'nathan.richard@mail.com', 'Data', 'user006'),
(16, 'Durand', 'Chloe', 'chloe.durand@mail.com', 'Design', 'user007'),
(17, 'Dubois', 'Louis', 'louis.dubois@mail.com', 'Developpement', 'user008'),
(18, 'Moreau', 'Manon', 'manon.moreau@mail.com', 'Marketing', 'user009'),
(19, 'Laurent', 'Noah', 'noah.laurent@mail.com', 'Data', 'user010'),
(20, 'Simon', 'Ines', 'ines.simon@mail.com', 'Developpement', 'user011'),
(21, 'Michel', 'Tom', 'tom.michel@mail.com', 'Gestion', 'user012'),
(22, 'Lefebvre', 'Sarah', 'sarah.lefebvre@mail.com', 'Communication', 'user013'),
(23, 'Leroy', 'Ethan', 'ethan.leroy@mail.com', 'Design', 'user014'),
(24, 'Roux', 'Camille', 'camille.roux@mail.com', 'Developpement', 'user015'),
(25, 'David', 'Jules', 'jules.david@mail.com', 'Data', 'user016'),
(26, 'Bertrand', 'Lina', 'lina.bertrand@mail.com', 'Marketing', 'user017'),
(27, 'Morel', 'Adam', 'adam.morel@mail.com', 'Developpement', 'user018'),
(28, 'Fournier', 'Eva', 'eva.fournier@mail.com', 'Design', 'user019'),
(29, 'Girard', 'Mael', 'mael.girard@mail.com', 'Gestion', 'user020'),
(30, 'Bonnet', 'Nina', 'nina.bonnet@mail.com', 'Communication', 'user021'),
(31, 'Dupont', 'Leo', 'leo.dupont@mail.com', 'Developpement', 'user022'),
(32, 'Lambert', 'Louise', 'louise.lambert@mail.com', 'Data', 'user023'),
(33, 'Fontaine', 'Enzo', 'enzo.fontaine@mail.com', 'Design', 'user024'),
(34, 'Rousseau', 'Mila', 'mila.rousseau@mail.com', 'Marketing', 'user025'),
(35, 'Vincent', 'Gabriel', 'gabriel.vincent@mail.com', 'Developpement', 'user026'),
(36, 'Muller', 'Jade', 'jade.muller@mail.com', 'Gestion', 'user027'),
(37, 'Lefevre', 'Raphael', 'raphael.lefevre@mail.com', 'Data', 'user028'),
(38, 'Faure', 'Anna', 'anna.faure@mail.com', 'Communication', 'user029'),
(39, 'Andre', 'Timeo', 'timeo.andre@mail.com', 'Developpement', 'user030'),
(40, 'Mercier', 'Lola', 'lola.mercier@mail.com', 'Design', 'user031'),
(41, 'Blanc', 'Sacha', 'sacha.blanc@mail.com', 'Marketing', 'user032'),
(42, 'Guerin', 'Rose', 'rose.guerin@mail.com', 'Developpement', 'user033'),
(43, 'Boyer', 'Mathis', 'mathis.boyer@mail.com', 'Data', 'user034'),
(44, 'Garnier', 'Zoe', 'zoe.garnier@mail.com', 'Gestion', 'user035'),
(45, 'Chevalier', 'Arthur', 'arthur.chevalier@mail.com', 'Communication', 'user036'),
(46, 'Francois', 'Iris', 'iris.francois@mail.com', 'Design', 'user037'),
(47, 'Legrand', 'Victor', 'victor.legrand@mail.com', 'Developpement', 'user038'),
(48, 'Gauthier', 'Ambre', 'ambre.gauthier@mail.com', 'Marketing', 'user039'),
(49, 'Garcia', 'Paul', 'paul.garcia@mail.com', 'Data', 'user040'),
(50, 'Perrin', 'Clara', 'clara.perrin@mail.com', 'Developpement', 'user041'),
(51, 'Robin', 'Samuel', 'samuel.robin@mail.com', 'Gestion', 'user042'),
(52, 'Clement', 'Julia', 'julia.clement@mail.com', 'Design', 'user043'),
(53, 'Morin', 'Eliott', 'eliott.morin@mail.com', 'Communication', 'user044'),
(54, 'Nicolas', 'Alice', 'alice.nicolas@mail.com', 'Developpement', 'user045'),
(55, 'Henry', 'Maxime', 'maxime.henry@mail.com', 'Data', 'user046'),
(56, 'Roussel', 'Maya', 'maya.roussel@mail.com', 'Marketing', 'user047'),
(57, 'Mathieu', 'Nolan', 'nolan.mathieu@mail.com', 'Developpement', 'user048'),
(58, 'Gautier', 'Elise', 'elise.gautier@mail.com', 'Design', 'user049'),
(59, 'Masson', 'Axel', 'axel.masson@mail.com', 'Gestion', 'user050'),
(60, 'Marchand', 'Adele', 'adele.marchand@mail.com', 'Communication', 'user051'),
(61, 'Duval', 'Bastien', 'bastien.duval@mail.com', 'Developpement', 'user052'),
(62, 'Denis', 'Jeanne', 'jeanne.denis@mail.com', 'Data', 'user053'),
(63, 'Dumont', 'Celia', 'celia.dumont@mail.com', 'Design', 'user054'),
(64, 'Marie', 'Oscar', 'oscar.marie@mail.com', 'Marketing', 'user055'),
(65, 'Lemaire', 'Romy', 'romy.lemaire@mail.com', 'Developpement', 'user056'),
(66, 'Noel', 'Yanis', 'yanis.noel@mail.com', 'Gestion', 'user057'),
(67, 'Meyer', 'Maelle', 'maelle.meyer@mail.com', 'Data', 'user058'),
(68, 'Dufour', 'Antoine', 'antoine.dufour@mail.com', 'Communication', 'user059'),
(69, 'Meunier', 'Lucie', 'lucie.meunier@mail.com', 'Developpement', 'user060');

INSERT INTO role (id_role, nom) VALUES
(1, 'Participant'),
(2, 'Jury'),
(3, 'Administrateur'),
(4, 'Mentor'),
(5, 'Benevole');

INSERT INTO hackathon (id_hackathon, nom, date_debut, date_fin, statut, lieu) VALUES
(1, 'Hackat''School', CURRENT_DATE, CURRENT_DATE + 2, 'En cours', 'Campus');

INSERT INTO mentor (id_mentor, nom, prenom) VALUES
(1, 'Mentor', 'Principal');

-- max et mika sont participants, jury a le role jury
INSERT INTO participer (id_utilisateur, id_hackathon, id_role) VALUES
(2, 1, 1),
(3, 1, 1),
(4, 1, 2);
