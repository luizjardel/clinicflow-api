
package br.com.clinicflow.api.doctoravailability.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

public record DoctorAvailabilityResponseDTO(

        UUID id,
        UUID doctorId,
        String doctorName,
        DayOfWeek dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        Integer consultationDurationMinutes

) {}
