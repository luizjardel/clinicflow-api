package br.com.clinicflow.api.appointment.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record AppointmentRequestDTO(

        @NotNull(message = "O paciente é obrigatório.")
        UUID patientId,

        @NotNull(message = "O médico é obrigatório.")
        UUID doctorId,

        @NotNull(message = "A data da consulta é obrigatória.")
        LocalDate appointmentDate,

        @NotNull(message = "O horário da consulta é obrigatório.")
        LocalTime startTime

) {}