
package br.com.clinicflow.api.receptionist.dto;

import java.util.UUID;

public record ReceptionistResponseDTO(
        UUID id,
        String fullName,
        String phone,
        String email
) {}
