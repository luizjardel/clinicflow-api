package br.com.clinicflow.api.specialty.dto;

import java.util.UUID;

public record SpecialtyResponseDTO(
        UUID id,
        String name,
        String description
) {}

