
package br.com.clinicflow.api.appointment.repository;

import br.com.clinicflow.api.appointment.domain.Appointment;
import br.com.clinicflow.api.appointment.domain.AppointmentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findAllByOrderByAppointmentDateAscStartTimeAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Appointment a WHERE a.id = :id")
    Optional<Appointment> findByIdWithLock(@Param("id") UUID id);

    @Query("""
        SELECT a FROM Appointment a
        WHERE a.doctor.id = :doctorId
        AND a.appointmentDate = :date
        AND (
            a.status = 'CONFIRMED'
            OR (
                a.status = 'PENDING'
                AND a.reservationExpiresAt > :now
            )
        )
    """)
    List<Appointment> findBlockingAppointments(
            @Param("doctorId") UUID doctorId,
            @Param("date") LocalDate date,
            @Param("now") LocalDateTime now
    );

    @Query("""
        SELECT a FROM Appointment a
        WHERE a.patient.id = :patientId
        AND a.appointmentDate = :date
        AND (
            a.status = 'CONFIRMED'
            OR (
                a.status = 'PENDING'
                AND a.reservationExpiresAt > :now
            )
        )
    """)
    List<Appointment> findBlockingAppointmentsByPatient(
            @Param("patientId") UUID patientId,
            @Param("date") LocalDate date,
            @Param("now") LocalDateTime now
    );

    @Query("""
        SELECT a FROM Appointment a
        WHERE a.appointmentDate = :date
        AND (
            a.status = 'CONFIRMED'
            OR (
                a.status = 'PENDING'
                AND a.reservationExpiresAt > :now
            )
        )
        ORDER BY a.startTime ASC
    """)
    List<Appointment> findAppointmentsForToday(
            @Param("date") LocalDate date,
            @Param("now") LocalDateTime now
    );

    @Query("""
        SELECT a FROM Appointment a
        WHERE a.appointmentDate >= :today
        AND (
            a.status = 'CONFIRMED'
            OR (
                a.status = 'PENDING'
                AND a.reservationExpiresAt > :now
            )
        )
        ORDER BY a.appointmentDate ASC, a.startTime ASC
    """)
    List<Appointment> findUpcomingAppointments(
            @Param("today") LocalDate today,
            @Param("now") LocalDateTime now
    );

    List<Appointment> findAllByStatusAndReservationExpiresAtLessThanEqual(
            AppointmentStatus status,
            LocalDateTime now
    );

    List<Appointment> findAllByPatientIdOrderByAppointmentDateAscStartTimeAsc(
            UUID patientId
    );

    List<Appointment> findAllByDoctorIdOrderByAppointmentDateAscStartTimeAsc(
            UUID doctorId
    );
}
