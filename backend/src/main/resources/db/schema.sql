-- CS348 project - sports injury tracker
-- Run this first, then data.sql.

-- drop children before parents or the FKs complain
DROP TABLE IF EXISTS injury_treatments;
DROP TABLE IF EXISTS injuries;
DROP TABLE IF EXISTS athletes;
DROP TABLE IF EXISTS teams;
DROP TABLE IF EXISTS treatments;
DROP TABLE IF EXISTS injury_types;
DROP TABLE IF EXISTS body_parts;
DROP TABLE IF EXISTS sports;


CREATE TABLE sports (
    sport_id INT NOT NULL AUTO_INCREMENT,
    name     VARCHAR(60) NOT NULL,
    season   VARCHAR(20) NOT NULL,
    PRIMARY KEY (sport_id),
    UNIQUE (name)
) ENGINE = InnoDB;


CREATE TABLE teams (
    team_id  INT NOT NULL AUTO_INCREMENT,
    name     VARCHAR(80) NOT NULL,
    sport_id INT NOT NULL,
    division VARCHAR(40) NOT NULL,
    PRIMARY KEY (team_id),
    UNIQUE (name, sport_id),
    CONSTRAINT fk_teams_sport FOREIGN KEY (sport_id) REFERENCES sports (sport_id)
) ENGINE = InnoDB;


CREATE TABLE athletes (
    athlete_id    INT NOT NULL AUTO_INCREMENT,
    first_name    VARCHAR(50) NOT NULL,
    last_name     VARCHAR(50) NOT NULL,
    date_of_birth DATE NOT NULL,
    position      VARCHAR(40) NOT NULL,
    team_id       INT NOT NULL,
    PRIMARY KEY (athlete_id),
    CONSTRAINT fk_athletes_team FOREIGN KEY (team_id) REFERENCES teams (team_id)
) ENGINE = InnoDB;


CREATE TABLE body_parts (
    body_part_id INT NOT NULL AUTO_INCREMENT,
    name         VARCHAR(50) NOT NULL,
    region       VARCHAR(30) NOT NULL,
    PRIMARY KEY (body_part_id),
    UNIQUE (name)
) ENGINE = InnoDB;


CREATE TABLE injury_types (
    injury_type_id INT NOT NULL AUTO_INCREMENT,
    name           VARCHAR(60) NOT NULL,
    category       VARCHAR(40) NOT NULL,
    PRIMARY KEY (injury_type_id),
    UNIQUE (name)
) ENGINE = InnoDB;


CREATE TABLE treatments (
    treatment_id INT NOT NULL AUTO_INCREMENT,
    name         VARCHAR(60) NOT NULL,
    modality     VARCHAR(40) NOT NULL,
    PRIMARY KEY (treatment_id),
    UNIQUE (name)
) ENGINE = InnoDB;


-- main table. date_cleared stays NULL until the athlete is back.
CREATE TABLE injuries (
    injury_id      INT NOT NULL AUTO_INCREMENT,
    athlete_id     INT NOT NULL,
    body_part_id   INT NOT NULL,
    injury_type_id INT NOT NULL,
    date_occurred  DATE NOT NULL,
    date_cleared   DATE NULL,
    severity       TINYINT NOT NULL,
    mechanism      VARCHAR(20) NOT NULL,
    status         VARCHAR(20) NOT NULL,
    games_missed   INT NOT NULL DEFAULT 0,
    notes          VARCHAR(500) NULL,
    PRIMARY KEY (injury_id),
    CONSTRAINT fk_injuries_athlete FOREIGN KEY (athlete_id) REFERENCES athletes (athlete_id),
    CONSTRAINT fk_injuries_body_part FOREIGN KEY (body_part_id) REFERENCES body_parts (body_part_id),
    CONSTRAINT fk_injuries_type FOREIGN KEY (injury_type_id) REFERENCES injury_types (injury_type_id),
    CONSTRAINT ck_injuries_severity CHECK (severity BETWEEN 1 AND 5),
    CONSTRAINT ck_injuries_mechanism CHECK (mechanism IN ('Contact', 'Non-contact', 'Overuse')),
    CONSTRAINT ck_injuries_status CHECK (status IN ('Active', 'Recovering', 'Cleared')),
    CONSTRAINT ck_injuries_dates CHECK (date_cleared IS NULL OR date_cleared >= date_occurred)
) ENGINE = InnoDB;

CREATE INDEX idx_injuries_date_occurred ON injuries (date_occurred);
CREATE INDEX idx_injuries_athlete ON injuries (athlete_id);
-- report filtered by status (e.g. Active) and a date range: equality on status, then
-- a range on date_occurred, and the rows come back already in date order
CREATE INDEX idx_injuries_status_date ON injuries (status, date_occurred);


-- which treatments an injury got, and how many sessions of each
CREATE TABLE injury_treatments (
    injury_id    INT NOT NULL,
    treatment_id INT NOT NULL,
    sessions     INT NOT NULL DEFAULT 1,
    PRIMARY KEY (injury_id, treatment_id),
    CONSTRAINT fk_it_injury FOREIGN KEY (injury_id)
        REFERENCES injuries (injury_id) ON DELETE CASCADE,
    CONSTRAINT fk_it_treatment FOREIGN KEY (treatment_id)
        REFERENCES treatments (treatment_id)
) ENGINE = InnoDB;
