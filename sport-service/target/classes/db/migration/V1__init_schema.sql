-- =====================================================
-- V1 : Initial schema for Sport Service
-- Schema: sport_schema
-- =====================================================

CREATE SCHEMA IF NOT EXISTS sport_schema;

SET search_path TO sport_schema;

-- ─── COACH ──────────────────────────────────────────
CREATE TABLE coach (
    id              BIGSERIAL       PRIMARY KEY,
    first_name      VARCHAR(100)    NOT NULL,
    last_name       VARCHAR(100)    NOT NULL,
    email           VARCHAR(255)    NOT NULL UNIQUE,
    phone           VARCHAR(20),
    specialization  VARCHAR(100),
    keycloak_id     VARCHAR(255)    UNIQUE,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- ─── SWIMMER ────────────────────────────────────────
CREATE TABLE swimmer (
    id              BIGSERIAL       PRIMARY KEY,
    first_name      VARCHAR(100)    NOT NULL,
    last_name       VARCHAR(100)    NOT NULL,
    date_of_birth   DATE            NOT NULL,
    gender          VARCHAR(10)     NOT NULL CHECK (gender IN ('MALE', 'FEMALE')),
    email           VARCHAR(255)    NOT NULL UNIQUE,
    phone           VARCHAR(20),
    level           VARCHAR(20)     NOT NULL DEFAULT 'BEGINNER'
                                    CHECK (level IN ('BEGINNER','INTERMEDIATE','ADVANCED','ELITE')),
    coach_id        BIGINT          REFERENCES coach(id) ON DELETE SET NULL,
    keycloak_id     VARCHAR(255)    UNIQUE,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_swimmer_coach ON swimmer(coach_id);

-- ─── TRAINING SESSION ───────────────────────────────
CREATE TABLE training_session (
    id              BIGSERIAL       PRIMARY KEY,
    session_date    DATE            NOT NULL,
    start_time      TIME            NOT NULL,
    duration_minutes INTEGER        NOT NULL CHECK (duration_minutes > 0),
    location        VARCHAR(200)    NOT NULL,
    objective       TEXT,
    coach_id        BIGINT          NOT NULL REFERENCES coach(id) ON DELETE CASCADE,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_session_coach ON training_session(coach_id);
CREATE INDEX idx_session_date  ON training_session(session_date);

-- ─── TRAINING SESSION ↔ SWIMMERS (M:N) ─────────────
CREATE TABLE training_session_swimmer (
    session_id      BIGINT          NOT NULL REFERENCES training_session(id) ON DELETE CASCADE,
    swimmer_id      BIGINT          NOT NULL REFERENCES swimmer(id) ON DELETE CASCADE,
    PRIMARY KEY (session_id, swimmer_id)
);

-- ─── COMPETITION ────────────────────────────────────
CREATE TABLE competition (
    id              BIGSERIAL       PRIMARY KEY,
    name            VARCHAR(200)    NOT NULL,
    competition_date DATE           NOT NULL,
    location        VARCHAR(200)    NOT NULL,
    status          VARCHAR(20)     NOT NULL DEFAULT 'UPCOMING'
                                    CHECK (status IN ('UPCOMING', 'IN_PROGRESS', 'COMPLETED')),
    description     TEXT,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_competition_date   ON competition(competition_date);
CREATE INDEX idx_competition_status ON competition(status);

-- ─── EVENT (épreuve) ────────────────────────────────
CREATE TABLE event (
    id              BIGSERIAL       PRIMARY KEY,
    distance        INTEGER         NOT NULL CHECK (distance > 0),
    style           VARCHAR(30)     NOT NULL
                                    CHECK (style IN ('FREESTYLE','BACKSTROKE','BREASTSTROKE','BUTTERFLY','INDIVIDUAL_MEDLEY')),
    age_category    VARCHAR(50)     NOT NULL,
    competition_id  BIGINT          NOT NULL REFERENCES competition(id) ON DELETE CASCADE,
    created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_event_competition ON event(competition_id);

-- ─── REGISTRATION (inscription) ─────────────────────
CREATE TABLE registration (
    id                  BIGSERIAL   PRIMARY KEY,
    swimmer_id          BIGINT      NOT NULL REFERENCES swimmer(id) ON DELETE CASCADE,
    event_id            BIGINT      NOT NULL REFERENCES event(id) ON DELETE CASCADE,
    registration_date   TIMESTAMP   NOT NULL DEFAULT NOW(),
    UNIQUE (swimmer_id, event_id)
);

CREATE INDEX idx_registration_swimmer ON registration(swimmer_id);
CREATE INDEX idx_registration_event   ON registration(event_id);

-- ─── RESULT ─────────────────────────────────────────
CREATE TABLE result (
    id                  BIGSERIAL       PRIMARY KEY,
    registration_id     BIGINT          NOT NULL UNIQUE REFERENCES registration(id) ON DELETE CASCADE,
    time_in_millis      BIGINT          NOT NULL CHECK (time_in_millis > 0),
    rank                INTEGER,
    points              DOUBLE PRECISION,
    created_at          TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_result_registration ON result(registration_id);
