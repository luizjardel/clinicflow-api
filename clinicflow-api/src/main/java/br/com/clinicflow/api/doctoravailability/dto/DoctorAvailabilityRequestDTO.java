
package br.com.clinicflow.api.doctoravailability.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

public record DoctorAvailabilityRequestDTO(

        @NotNull(message = "O médico é obrigatório.")
        UUID doctorId,

        @NotNull(message = "O dia da semana é obrigatório.")
        DayOfWeek dayOfWeek,

        @NotNull(message = "O horário de início é obrigatório.")
        LocalTime startTime,

        @NotNull(message = "O horário de término é obrigatório.")
        LocalTime endTime,

        @NotNull(message = "A duração da consulta é obrigatória.")
        @Positive(message = "A duração deve ser maior que zero.")
        @Max(value = 480, message = "A duração não pode ultrapassar 480 minutos.")
        Integer consultationDurationMinutes

) {}
