USE movie_db;

ALTER TABLE user ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'user' AFTER nickname;

UPDATE user SET role = 'admin' WHERE username = 'admin';
UPDATE user SET role = 'user' WHERE username != 'admin';
