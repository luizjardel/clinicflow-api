
package br.com.clinicflow.api.doctor.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record DoctorRequestDTO(

        @NotBlank(message = "O CRM é obrigatório.")
        @Size(max = 30, message = "O CRM deve ter no máximo 30 caracteres.")
        String crm,

        @NotBlank(message = "O nome completo é obrigatório.")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
        String fullName,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "Informe um e-mail válido.")
        @Size(max = 254, message = "O e-mail deve ter no máximo 254 caracteres.")
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        @Size(min = 8, message = "A senha deve ter pelo menos 8 caracteres.")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*\\d).+$",
                message = "A senha deve conter pelo menos uma letra minúscula e um número."
        )
        String password,

        @NotNull(message = "A especialidade é obrigatória.")
        UUID specialtyId

) {}
