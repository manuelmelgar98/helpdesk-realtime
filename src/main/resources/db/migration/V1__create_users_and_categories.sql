CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    role VARCHAR(20) CHECK(role IN ('USER', 'TECHNICIAN', 'SUPERVISOR')) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE categories (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    icon VARCHAR(20) NOT NULL
);

INSERT INTO categories (name, icon) VALUES
    ('Hardware y Equipos', 'computer'),
    ('Redes e Internet', 'wifi'),
    ('Software y Aplicaciones', 'apps'),
    ('Accesos y Permisos', 'key'),
    ('Otro', 'help');