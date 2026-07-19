CREATE TABLE IF NOT EXISTS names (
    nconst        VARCHAR(15) PRIMARY KEY,
    primary_name  VARCHAR(255),
    birth_year    INT,
    death_year    INT
);
CREATE INDEX IF NOT EXISTS idx_names_name ON names(primary_name);

CREATE TABLE IF NOT EXISTS titles (
    tconst           VARCHAR(15) PRIMARY KEY,
    title_type       VARCHAR(30),
    primary_title    VARCHAR(500),
    original_title   VARCHAR(500),
    is_adult         BOOLEAN,
    start_year       INT,
    end_year         INT,
    runtime_minutes  INT
);
CREATE INDEX IF NOT EXISTS idx_titles_start_year ON titles(start_year);

CREATE TABLE IF NOT EXISTS title_genres (
    tconst VARCHAR(15),
    genre  VARCHAR(50)
);
CREATE INDEX IF NOT EXISTS idx_title_genres_tconst ON title_genres(tconst);
CREATE INDEX IF NOT EXISTS idx_title_genres_genre ON title_genres(genre);

CREATE TABLE IF NOT EXISTS title_directors (
    tconst VARCHAR(15),
    nconst VARCHAR(15)
);
CREATE INDEX IF NOT EXISTS idx_directors_tconst ON title_directors(tconst);
CREATE INDEX IF NOT EXISTS idx_directors_nconst ON title_directors(nconst);

CREATE TABLE IF NOT EXISTS title_writers (
    tconst VARCHAR(15),
    nconst VARCHAR(15)
);
CREATE INDEX IF NOT EXISTS idx_writers_tconst ON title_writers(tconst);
CREATE INDEX IF NOT EXISTS idx_writers_nconst ON title_writers(nconst);

CREATE TABLE IF NOT EXISTS title_principals (
    tconst      VARCHAR(15),
    ordering    INT,
    nconst      VARCHAR(15),
    category    VARCHAR(50),
    job         VARCHAR(255),
    characters  VARCHAR(500)
);
CREATE INDEX IF NOT EXISTS idx_principals_tconst ON title_principals(tconst);
CREATE INDEX IF NOT EXISTS idx_principals_nconst ON title_principals(nconst);
CREATE INDEX IF NOT EXISTS idx_principals_category ON title_principals(category);
CREATE INDEX IF NOT EXISTS idx_principals_nconst_category ON title_principals(nconst, category);

CREATE TABLE IF NOT EXISTS title_ratings (
    tconst          VARCHAR(15) PRIMARY KEY,
    average_rating  DECIMAL(3,1),
    num_votes       INT
);
CREATE INDEX IF NOT EXISTS idx_ratings_votes ON title_ratings(num_votes);

CREATE TABLE IF NOT EXISTS import_log (
    id            IDENTITY PRIMARY KEY,
    started_at    TIMESTAMP,
    finished_at   TIMESTAMP,
    status        VARCHAR(20),
    detail        VARCHAR(2000)
);
