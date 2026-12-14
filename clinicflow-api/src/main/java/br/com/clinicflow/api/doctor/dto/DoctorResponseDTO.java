
package br.com.clinicflow.api.doctor.dto;

import java.util.UUID;

public record DoctorResponseDTO(
        UUID id,
        String crm,
        String fullName,
        String email,
        String specialtyName
) {}
