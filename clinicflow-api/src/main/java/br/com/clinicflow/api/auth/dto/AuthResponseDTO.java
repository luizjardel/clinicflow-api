
package br.com.clinicflow.api.auth.dto;

public record AuthResponseDTO(
        String accessToken,
        String tokenType,
        long expiresIn
) {}
