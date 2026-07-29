USE movie_db;

ALTER TABLE rating ADD COLUMN comment TEXT AFTER score;
