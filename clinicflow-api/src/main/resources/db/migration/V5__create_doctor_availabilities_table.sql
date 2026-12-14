
CREATE TABLE doctor_availabilities (
                                       id UUID PRIMARY KEY,
                                       doctor_id UUID NOT NULL,
                                       day_of_week VARCHAR(20) NOT NULL,
                                       start_time TIME NOT NULL,
                                       end_time TIME NOT NULL,
                                       consultation_duration_minutes INTEGER NOT NULL,
                                       active BOOLEAN NOT NULL DEFAULT TRUE,

                                       CONSTRAINT fk_doctor_availabilities_doctor
                                           FOREIGN KEY (doctor_id) REFERENCES doctors(id),

                                       CONSTRAINT chk_availability_time
                                           CHECK (end_time > start_time),

                                       CONSTRAINT chk_consultation_duration
                                           CHECK (consultation_duration_minutes > 0),

                                       CONSTRAINT uk_doctor_day_start
                                           UNIQUE (doctor_id, day_of_week, start_time)
);

CREATE INDEX idx_doctor_availabilities_doctor_id
    ON doctor_availabilities(doctor_id);
