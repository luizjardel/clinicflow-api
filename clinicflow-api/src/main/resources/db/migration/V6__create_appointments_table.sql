
CREATE TABLE appointments (
                              id UUID PRIMARY KEY,

                              patient_id UUID NOT NULL,
                              doctor_id UUID NOT NULL,

                              appointment_date DATE NOT NULL,
                              start_time TIME NOT NULL,
                              end_time TIME NOT NULL,

                              status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              reservation_expires_at TIMESTAMP NOT NULL,
                              confirmed_at TIMESTAMP,

                              CONSTRAINT fk_appointments_patient
                                  FOREIGN KEY (patient_id) REFERENCES patients(id),

                              CONSTRAINT fk_appointments_doctor
                                  FOREIGN KEY (doctor_id) REFERENCES doctors(id),

                              CONSTRAINT chk_appointment_time
                                  CHECK (end_time > start_time),

                              CONSTRAINT chk_appointment_status
                                  CHECK (status IN (
                                                    'PENDING',
                                                    'CONFIRMED',
                                                    'CANCELLED',
                                                    'COMPLETED',
                                                    'EXPIRED'
                                      ))
);

CREATE INDEX idx_appointments_doctor_date
    ON appointments(doctor_id, appointment_date);

CREATE INDEX idx_appointments_patient_date
    ON appointments(patient_id, appointment_date);

CREATE INDEX idx_appointments_status_expiration
    ON appointments(status, reservation_expires_at);
