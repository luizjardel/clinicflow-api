
package br.com.clinicflow.api.specialty.controller;

import br.com.clinicflow.api.specialty.dto.SpecialtyRequestDTO;
import br.com.clinicflow.api.specialty.dto.SpecialtyResponseDTO;
import br.com.clinicflow.api.specialty.service.SpecialtyService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/especialidades")
public class SpecialtyController {

    private final SpecialtyService specialtyService;

    public SpecialtyController(SpecialtyService specialtyService) {
        this.specialtyService = specialtyService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void cadastrarEspecialidade(
            @RequestBody @Valid SpecialtyRequestDTO dto
    ) {
        specialtyService.cadastrarEspecialidade(
                dto.name(),
                dto.description()
        );
    }

    @GetMapping
    public List<SpecialtyResponseDTO> listarEspecialidades() {
        return specialtyService.listarEspecialidades();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativarEspecialidade(@PathVariable UUID id) {
        specialtyService.desativarEspecialidade(id);
    }

    @PatchMapping("/{id}/reativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reativarEspecialidade(@PathVariable UUID id) {
        specialtyService.reativarEspecialidade(id);
    }
}
