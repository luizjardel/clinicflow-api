
CREATE TABLE receptionists (
    id UUID PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NOT NULL UNIQUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,

    user_id UUID NOT NULL UNIQUE,

    CONSTRAINT fk_receptionists_user
        FOREIGN KEY (user_id)
            REFERENCES users(id)
);

CREATE INDEX idx_receptionists_user_id
    ON receptionists(user_id);
