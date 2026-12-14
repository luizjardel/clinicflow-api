
package br.com.clinicflow.api.appointment.domain;

import br.com.clinicflow.api.doctor.domain.Doctor;
import br.com.clinicflow.api.patient.domain.Patient;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "appointments")
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Column(name = "appointment_date", nullable = false)
    private LocalDate appointmentDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AppointmentStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "reservation_expires_at", nullable = false)
    private LocalDateTime reservationExpiresAt;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    public Appointment(
            Patient patient,
            Doctor doctor,
            LocalDate appointmentDate,
            LocalTime startTime,
            LocalTime endTime
    ) {
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentDate = appointmentDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = AppointmentStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.reservationExpiresAt = this.createdAt.plusMinutes(30);
    }

    public boolean estaExpirada(LocalDateTime agora) {
        return status == AppointmentStatus.PENDING
                && !agora.isBefore(reservationExpiresAt);
    }

    public void confirmar() {
        if (status != AppointmentStatus.PENDING) {
            throw new IllegalStateException(
                    "Somente reservas pendentes podem ser confirmadas."
            );
        }

        if (estaExpirada(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "O prazo de confirmação da reserva expirou."
            );
        }

        this.status = AppointmentStatus.CONFIRMED;
        this.confirmedAt = LocalDateTime.now();
    }

    public void cancelar() {
        if (status != AppointmentStatus.PENDING
                && status != AppointmentStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Este agendamento não pode ser cancelado."
            );
        }

        this.status = AppointmentStatus.CANCELLED;
    }

    public void concluir() {
        if (status != AppointmentStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Somente consultas confirmadas podem ser concluídas."
            );
        }

        this.status = AppointmentStatus.COMPLETED;
    }

    public void expirar() {
        if (status != AppointmentStatus.PENDING) {
            throw new IllegalStateException(
                    "Somente reservas pendentes podem expirar."
            );
        }

        if (!estaExpirada(LocalDateTime.now())) {
            throw new IllegalStateException(
                    "O prazo de confirmação ainda não expirou."
            );
        }

        this.status = AppointmentStatus.EXPIRED;
    }
}
