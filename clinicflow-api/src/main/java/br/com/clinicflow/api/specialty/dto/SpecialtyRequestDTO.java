
package br.com.clinicflow.api.specialty.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SpecialtyRequestDTO(

        @NotBlank(message = "O nome da especialidade é obrigatório.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String name,

        @Size(max = 255, message = "A descrição deve ter no máximo 255 caracteres.")
        String description

) {}
