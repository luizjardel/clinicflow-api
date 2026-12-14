
package br.com.clinicflow.api.doctoravailability.controller;

import br.com.clinicflow.api.doctoravailability.dto.DoctorAvailabilityRequestDTO;
import br.com.clinicflow.api.doctoravailability.dto.DoctorAvailabilityResponseDTO;
import br.com.clinicflow.api.doctoravailability.service.DoctorAvailabilityService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
public class DoctorAvailabilityController {

    private final DoctorAvailabilityService availabilityService;

    public DoctorAvailabilityController(
            DoctorAvailabilityService availabilityService
    ) {
        this.availabilityService = availabilityService;
    }

    @PostMapping("/disponibilidades")
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorAvailabilityResponseDTO cadastrar(
            @RequestBody @Valid DoctorAvailabilityRequestDTO dto,
            Authentication authentication
    ) {
        return availabilityService.cadastrarDisponibilidade(
                dto,
                authentication
        );
    }

    @GetMapping("/medicos/{doctorId}/disponibilidades")
    public List<DoctorAvailabilityResponseDTO> listarPorMedico(
            @PathVariable UUID doctorId
    ) {
        return availabilityService.listarDisponibilidadesPorMedico(doctorId);
    }

    @DeleteMapping("/disponibilidades/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativar(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        availabilityService.desativarDisponibilidade(
                id,
                authentication
        );
    }
}
