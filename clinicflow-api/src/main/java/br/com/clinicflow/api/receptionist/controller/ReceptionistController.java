
package br.com.clinicflow.api.receptionist.controller;

import br.com.clinicflow.api.receptionist.dto.ReceptionistRequestDTO;
import br.com.clinicflow.api.receptionist.dto.ReceptionistResponseDTO;
import br.com.clinicflow.api.receptionist.service.ReceptionistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/recepcionistas")
public class ReceptionistController {

    private final ReceptionistService receptionistService;

    public ReceptionistController(ReceptionistService receptionistService) {
        this.receptionistService = receptionistService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void cadastrarRecepcionista(
            @RequestBody @Valid ReceptionistRequestDTO dto
    ) {
        receptionistService.cadastrarRecepcionista(dto);
    }

    @GetMapping
    public List<ReceptionistResponseDTO> listarRecepcionistas() {
        return receptionistService.listarRecepcionistas();
    }

    @GetMapping("/{id}")
    public ReceptionistResponseDTO buscarRecepcionistaPorId(
            @PathVariable UUID id
    ) {
        return receptionistService.buscarRecepcionistaPorId(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desativarRecepcionista(@PathVariable UUID id) {
        receptionistService.desativarRecepcionista(id);
    }

    @PatchMapping("/{id}/reativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reativarRecepcionista(@PathVariable UUID id) {
        receptionistService.reativarRecepcionista(id);
    }
}
