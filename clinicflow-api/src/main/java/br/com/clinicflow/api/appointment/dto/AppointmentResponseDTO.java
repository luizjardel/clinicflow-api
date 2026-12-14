package br.com.clinicflow.api.appointment.dto;

import br.com.clinicflow.api.appointment.domain.AppointmentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public record AppointmentResponseDTO(

        UUID id,
        UUID patientId,
        String patientName,
        UUID doctorId,
        String doctorName,
        LocalDate appointmentDate,
        LocalTime startTime,
        LocalTime endTime,
        AppointmentStatus status,
        LocalDateTime createdAt,
        LocalDateTime reservationExpiresAt,
        LocalDateTime confirmedAt

) {}