-- Albrimon · Esquema de base de datos (PostgreSQL 14 o superior)
-- Es idempotente: se puede ejecutar varias veces sin borrar datos (npm run migrate).
-- Medidas de tela y piezas en milímetros enteros (igual que la app); medidas corporales en centímetros.

CREATE TABLE IF NOT EXISTS users (
    id            UUID         PRIMARY KEY,
    name          VARCHAR(120) NOT NULL,
    email         VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(10)  NOT NULL CHECK (role IN ('DISENADOR', 'CLIENTE')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX IF NOT EXISTS ux_users_email ON users (lower(email));

CREATE TABLE IF NOT EXISTS clients (
    id          SERIAL       PRIMARY KEY,
    designer_id UUID         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    user_id     UUID         UNIQUE REFERENCES users (id) ON DELETE SET NULL,
    name        VARCHAR(120) NOT NULL,
    phone       VARCHAR(30),
    age         SMALLINT     CHECK (age BETWEEN 1 AND 120),
    size        VARCHAR(10),
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    bust_cm     SMALLINT     CHECK (bust_cm   BETWEEN 0 AND 400),
    waist_cm    SMALLINT     CHECK (waist_cm  BETWEEN 0 AND 400),
    hip_cm      SMALLINT     CHECK (hip_cm    BETWEEN 0 AND 400),
    length_cm   SMALLINT     CHECK (length_cm BETWEEN 0 AND 400),
    -- Código de 6 caracteres para vincular la cuenta de la clienta (QR). NULL = ya vinculada.
    link_code   VARCHAR(8)   UNIQUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS ix_clients_designer ON clients (designer_id);

CREATE TABLE IF NOT EXISTS projects (
    id          SERIAL       PRIMARY KEY,
    designer_id UUID         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    client_id   INTEGER      NOT NULL REFERENCES clients (id) ON DELETE CASCADE,
    name        VARCHAR(150) NOT NULL,
    status      VARCHAR(12)  NOT NULL DEFAULT 'PENDIENTE'
                CHECK (status IN ('PENDIENTE', 'EN_PROCESO', 'ENTREGADO', 'TERMINADO', 'CANCELADO')),
    due_date    DATE,
    notes       TEXT,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS ix_projects_designer ON projects (designer_id);
CREATE INDEX IF NOT EXISTS ix_projects_client   ON projects (client_id);

CREATE TABLE IF NOT EXISTS pattern_pieces (
    id         SERIAL      PRIMARY KEY,
    project_id INTEGER     NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    name       VARCHAR(80) NOT NULL,
    width_mm   INTEGER     NOT NULL CHECK (width_mm  > 0),
    height_mm  INTEGER     NOT NULL CHECK (height_mm > 0),
    can_rotate BOOLEAN     NOT NULL DEFAULT FALSE
);
CREATE INDEX IF NOT EXISTS ix_pieces_project ON pattern_pieces (project_id);

CREATE TABLE IF NOT EXISTS scraps (
    id          SERIAL      PRIMARY KEY,
    designer_id UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name        VARCHAR(80) NOT NULL,
    fabric_type VARCHAR(40) NOT NULL,
    color_hex   CHAR(7)     NOT NULL CHECK (color_hex ~ '^#[0-9A-F]{6}$'),
    width_mm    INTEGER     NOT NULL CHECK (width_mm  > 0),
    height_mm   INTEGER     NOT NULL CHECK (height_mm > 0),
    has_grain   BOOLEAN     NOT NULL DEFAULT FALSE,
    -- Ruta relativa de la foto en el teléfono (la imagen no se sube al servidor).
    photo_path  VARCHAR(255),
    available   BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS ix_scraps_designer ON scraps (designer_id);

-- Historial de retazos usados por proyecto. scrap_id no lleva clave foránea a propósito:
-- el historial se conserva aunque se elimine el retazo (por eso se guarda scrap_name).
CREATE TABLE IF NOT EXISTS scrap_usage (
    id            SERIAL      PRIMARY KEY,
    project_id    INTEGER     NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    scrap_id      INTEGER     NOT NULL,
    scrap_name    VARCHAR(80) NOT NULL,
    used_area_mm2 BIGINT      NOT NULL CHECK (used_area_mm2 > 0),
    leftover_w_mm INTEGER     NOT NULL DEFAULT 0 CHECK (leftover_w_mm >= 0),
    leftover_h_mm INTEGER     NOT NULL DEFAULT 0 CHECK (leftover_h_mm >= 0),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS ix_usage_project ON scrap_usage (project_id);
