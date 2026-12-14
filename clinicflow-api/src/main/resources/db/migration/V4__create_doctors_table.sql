
CREATE TABLE doctors (
                         id UUID PRIMARY KEY,
                         crm VARCHAR(30) NOT NULL UNIQUE,
                         full_name VARCHAR(150) NOT NULL,
                         active BOOLEAN NOT NULL DEFAULT TRUE,

                         user_id UUID NOT NULL UNIQUE,
                         specialty_id UUID NOT NULL,

                         CONSTRAINT fk_doctors_user
                             FOREIGN KEY (user_id)
                                 REFERENCES users(id),

                         CONSTRAINT fk_doctors_specialty
                             FOREIGN KEY (specialty_id)
                                 REFERENCES specialties(id)
);

CREATE INDEX idx_doctors_specialty_id
    ON doctors(specialty_id);
