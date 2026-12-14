
package br.com.clinicflow.api.doctor.controller;

import br.com.clinicflow.api.doctor.dto.DoctorRequestDTO;
import br.com.clinicflow.api.doctor.dto.DoctorResponseDTO;
import br.com.clinicflow.api.doctor.service.DoctorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/medicos")
public class DoctorController {

    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void cadastrarMedico(@RequestBody @Valid DoctorRequestDTO dto) {
        doctorService.cadastrarMedico(dto);
    }

    @GetMapping
    public List<DoctorResponseDTO> listarMedicos() {
        return doctorService.listarMedicos();
    }

    @GetMapping("/{id}")
    public DoctorResponseDTO buscarMedicoPorId(@PathVariable UUID id) {
        return doctorService.buscarMedicoPorId(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativarMedico(@PathVariable UUID id) {
        doctorService.desativarMedico(id);
    }

    @PatchMapping("/{id}/reativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reativarMedico(@PathVariable UUID id) {
        doctorService.reativarMedico(id);
    }
}
