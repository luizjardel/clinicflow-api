CREATE TABLE specialties (
                             id UUID PRIMARY KEY,
                             name VARCHAR(100) NOT NULL UNIQUE,
                             description VARCHAR(255),
                             active BOOLEAN NOT NULL DEFAULT TRUE
);