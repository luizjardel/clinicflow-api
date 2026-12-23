
package br.com.clinicflow.api.appointment.controller;

import br.com.clinicflow.api.appointment.dto.AppointmentRequestDTO;
import br.com.clinicflow.api.appointment.dto.AppointmentResponseDTO;
import br.com.clinicflow.api.appointment.service.AppointmentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/agendamentos")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentResponseDTO criarReserva(
            @Valid @RequestBody AppointmentRequestDTO dto,
            Authentication authentication
    ) {
        return appointmentService.criarReserva(
                dto.patientId(),
                dto.doctorId(),
                dto.appointmentDate(),
                dto.startTime(),
                authentication
        );
    }

    @PatchMapping("/{id}/confirmar")
    public AppointmentResponseDTO confirmarAgendamento(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        return appointmentService.confirmarAgendamento(id, authentication);
    }

    @PatchMapping("/{id}/cancelar")
    public AppointmentResponseDTO cancelarAgendamento(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        return appointmentService.cancelarAgendamento(id, authentication);
    }

    @PatchMapping("/{id}/concluir")
    public AppointmentResponseDTO concluirAgendamento(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        return appointmentService.concluirAgendamento(id, authentication);
    }

    @GetMapping
    public List<AppointmentResponseDTO> listarTodosAgendamentos(
            Authentication authentication
    ) {
        return appointmentService.listarTodosAgendamentos(authentication);
    }

    @GetMapping("/hoje")
    public List<AppointmentResponseDTO> listarAgendamentosDeHoje(
            Authentication authentication
    ) {
        return appointmentService.listarAgendamentosDeHoje(authentication);
    }

    @GetMapping("/proximos")
    public List<AppointmentResponseDTO> listarProximosAgendamentos(
            Authentication authentication
    ) {
        return appointmentService.listarProximosAgendamentos(authentication);
    }

    @GetMapping("/paciente/{patientId}")
    public List<AppointmentResponseDTO> listarPorPaciente(
            @PathVariable UUID patientId,
            Authentication authentication
    ) {
        return appointmentService.listarAgendamentosPorPaciente(
                patientId,
                authentication
        );
    }

    @GetMapping("/medico/{doctorId}")
    public List<AppointmentResponseDTO> listarPorMedico(
            @PathVariable UUID doctorId,
            Authentication authentication
    ) {
        return appointmentService.listarAgendamentosPorMedico(
                doctorId,
                authentication
        );
    }
}
