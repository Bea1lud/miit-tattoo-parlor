-- ============================================================
-- Tattoo Studio Database
-- PostgreSQL
-- ============================================================

DROP TABLE IF EXISTS tattoo_status CASCADE;
DROP TABLE IF EXISTS consumables CASCADE;
DROP TABLE IF EXISTS sketch CASCADE;
DROP TABLE IF EXISTS work_style CASCADE;
DROP TABLE IF EXISTS portfolio CASCADE;
DROP TABLE IF EXISTS "session" CASCADE;
DROP TABLE IF EXISTS master CASCADE;
DROP TABLE IF EXISTS client CASCADE;
DROP TABLE IF EXISTS list_of_diseases CASCADE;

-- ============================================================
-- CLIENT
-- ============================================================

CREATE TABLE client (
                        client_id SERIAL PRIMARY KEY,
                        first_name VARCHAR(255) NOT NULL,
                        last_name VARCHAR(255) NOT NULL,
                        phone_number VARCHAR(20) NOT NULL
);

-- ============================================================
-- LIST OF DISEASES
-- ============================================================

CREATE TABLE list_of_diseases (
                                  disease_id SERIAL PRIMARY KEY,
                                  name_of_disease VARCHAR(255) NOT NULL
);

-- ============================================================
-- MASTER
-- ============================================================

CREATE TABLE master (
                        master_id SERIAL PRIMARY KEY,
                        first_name VARCHAR(255) NOT NULL,
                        last_name VARCHAR(255) NOT NULL,
                        master_photo TEXT
);

-- ============================================================
-- PORTFOLIO
-- ============================================================

CREATE TABLE portfolio (
                           portfolio_id SERIAL PRIMARY KEY,
                           number_of_works SMALLINT NOT NULL,
                           work_experience SMALLINT NOT NULL,
                           master_id INTEGER REFERENCES master(master_id)
);

-- ============================================================
-- SESSION
-- ============================================================

CREATE TABLE "session" (
                           session_id SERIAL PRIMARY KEY,
                           session_date TIMESTAMPTZ NOT NULL,
                           start_time TIMESTAMPTZ NOT NULL,
                           end_time TIMESTAMPTZ,
                           session_status BOOLEAN,

                           client_id INTEGER,
                           master_id INTEGER,

                           CONSTRAINT fk_session_client
                               FOREIGN KEY (client_id)
                                   REFERENCES client(client_id),

                           CONSTRAINT fk_session_master
                               FOREIGN KEY (master_id)
                                   REFERENCES master(master_id)
);

-- ============================================================
-- WORK STYLE
-- ============================================================

CREATE TABLE work_style (
                            workstyle_id SERIAL PRIMARY KEY,
                            workstyle_name VARCHAR(255) NOT NULL,
                            master_id INTEGER REFERENCES master(master_id)
);

-- ============================================================
-- SKETCH
-- ============================================================

CREATE TABLE sketch (
                        sketch_id SERIAL PRIMARY KEY,
                        sketch_difficult INTEGER NOT NULL,
                        approximate_cost NUMERIC(10,2),
                        sketch_photo TEXT NOT NULL,
                        sketch_name VARCHAR(255) NOT NULL,

                        workstyle_id INTEGER,

                        CONSTRAINT fk_sketch_workstyle
                            FOREIGN KEY (workstyle_id)
                                REFERENCES work_style(workstyle_id)
);

-- ============================================================
-- CONSUMABLES
-- ============================================================

CREATE TABLE consumables (
                             consumables_id SERIAL PRIMARY KEY,
                             consumable_item VARCHAR(255) NOT NULL,
                             remaining_volume DOUBLE PRECISION NOT NULL,

                             session_id INTEGER NOT NULL,

                             CONSTRAINT fk_consumables_session
                                 FOREIGN KEY (session_id)
                                     REFERENCES "session"(session_id)
);

-- ============================================================
-- TATTOO STATUS
-- ============================================================

CREATE TABLE tattoo_status (
                               tattoo_id SERIAL PRIMARY KEY,

                               sketch_id INTEGER,
                               session_id INTEGER,

                               percent_work DOUBLE PRECISION,
                               master_comment TEXT,
                               result_photo TEXT,

                               CONSTRAINT fk_tattoo_sketch
                                   FOREIGN KEY (sketch_id)
                                       REFERENCES sketch(sketch_id),

                               CONSTRAINT fk_tattoo_session
                                   FOREIGN KEY (session_id)
                                       REFERENCES "session"(session_id)
);

-- ============================================================
-- INDEXES
-- ============================================================

CREATE INDEX idx_session_client
    ON "session"(client_id);

CREATE INDEX idx_session_master
    ON "session"(master_id);

CREATE INDEX idx_workstyle_master
    ON work_style(master_id);

CREATE INDEX idx_sketch_workstyle
    ON sketch(workstyle_id);

CREATE INDEX idx_consumables_session
    ON consumables(session_id);

CREATE INDEX idx_tattoo_session
    ON tattoo_status(session_id);

CREATE INDEX idx_tattoo_sketch
    ON tattoo_status(sketch_id);