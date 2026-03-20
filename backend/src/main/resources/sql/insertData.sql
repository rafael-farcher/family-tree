MERGE INTO owner (id, first_name, last_name, email) KEY (id)
VALUES
  (-1, 'Anna', 'Berger', 'anna.berger@wendy-demo.local'),
  (-2, 'Lukas', 'Gruber', 'lukas.gruber@wendy-demo.local'),
  (-3, 'Sophie', 'Winkler', 'sophie.winkler@wendy-demo.local'),
  (-4, 'Paul', 'Hofer', 'paul.hofer@wendy-demo.local'),
  (-5, 'Eva', 'Moser', 'eva.moser@wendy-demo.local'),
  (-6, 'Jonas', 'Steiner', 'jonas.steiner@wendy-demo.local'),
  (-7, 'Marie', 'Kraus', 'marie.kraus@wendy-demo.local'),
  (-8, 'David', 'Leitner', 'david.leitner@wendy-demo.local'),
  (-9, 'Clara', 'Auer', 'clara.auer@wendy-demo.local'),
  (-10, 'Felix', 'Haas', 'felix.haas@wendy-demo.local');

MERGE INTO horse (id, name, description, date_of_birth, sex, owner_id, parent1_id, parent2_id) KEY (id)
VALUES
  (-15, 'Old Flint', 'A calm and experienced stallion with an excellent temperament.', '1994-03-12', 'MALE', -7, NULL, NULL),
  (-14, 'Silver Dawn', 'A reliable broodmare known for her steady gait and patience.', '1995-05-21', 'FEMALE', -8, NULL, NULL),
  (-13, 'Oakheart', 'A strong bay stallion with a long history in local breeding programs.', '1993-04-08', 'MALE', -9, NULL, NULL),
  (-12, 'Autumn Sky', 'A chestnut mare with a gentle character and good endurance.', '1996-09-17', 'FEMALE', -10, NULL, NULL),
  (-11, 'River King', 'A spirited stallion that performs well in trail competitions.', '1998-02-10', 'MALE', -5, NULL, NULL),
  (-10, 'Meadow Rose', 'A friendly mare popular with younger riders and families.', '1999-07-29', 'FEMALE', -6, NULL, NULL),
  (-9, 'North Star', 'A tall grey stallion with a particularly smooth canter.', '1997-01-14', 'MALE', -3, NULL, NULL),
  (-8, 'Luna Belle', 'An attentive mare with a balanced and patient disposition.', '1998-11-03', 'FEMALE', -4, NULL, NULL),
  (-7, 'Thunderhoof', 'An athletic stallion that combines speed with a calm mind.', '2004-04-26', 'MALE', -1, -15, -14),
  (-6, 'Hazel Grace', 'A versatile mare often used for dressage training sessions.', '2005-06-09', 'FEMALE', -2, -13, -12),
  (-5, 'Cedar', 'A dependable stallion with strong lines and excellent posture.', '2006-03-03', 'MALE', -3, -11, -10),
  (-4, 'Ivy', 'A nimble mare with a curious personality and high stamina.', '2007-08-15', 'FEMALE', -4, -9, -8),
  (-3, 'Stormrunner', 'A fast and focused stallion with proven competition potential.', '2013-05-18', 'MALE', -1, -7, -6),
  (-2, 'Amber', 'A gentle mare with a strong bond to riders and handlers.', '2014-09-24', 'FEMALE', -2, -5, -4),
  (-1, 'Wendy', 'The famous one with a large documented family tree for demos and manual tests.', '2020-12-12', 'FEMALE', -1, -3, -2);
