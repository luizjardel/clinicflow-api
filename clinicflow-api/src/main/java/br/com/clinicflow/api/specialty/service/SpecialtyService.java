
package br.com.clinicflow.api.specialty.service;

import br.com.clinicflow.api.specialty.domain.Specialty;
import br.com.clinicflow.api.specialty.dto.SpecialtyResponseDTO;
import br.com.clinicflow.api.specialty.repository.SpecialtyRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class SpecialtyService {

    private final SpecialtyRepository specialtyRepository;

    public SpecialtyService(SpecialtyRepository specialtyRepository) {
        this.specialtyRepository = specialtyRepository;
    }

    @Transactional
    public void cadastrarEspecialidade(String name, String description) {

        if (name == null || name.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O nome da especialidade é obrigatório."
            );
        }

        String nomeNormalizado = name.trim();

        if (specialtyRepository.existsByNameIgnoreCase(nomeNormalizado)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Especialidade já cadastrada."
            );
        }

        String descricaoNormalizada = description == null
                ? null
                : description.trim();

        Specialty specialty = new Specialty(
                nomeNormalizado,
                descricaoNormalizada
        );

        specialtyRepository.save(specialty);
    }

    @Transactional(readOnly = true)
    public List<SpecialtyResponseDTO> listarEspecialidades() {

        return specialtyRepository.findByActiveTrue()
                .stream()
                .map(specialty -> new SpecialtyResponseDTO(
                        specialty.getId(),
                        specialty.getName(),
                        specialty.getDescription()
                ))
                .toList();
    }

    @Transactional
    public void desativarEspecialidade(UUID id) {

        Specialty specialty = specialtyRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Especialidade não encontrada."
                ));

        specialty.desativar();
    }

    @Transactional
    public void reativarEspecialidade(UUID id) {

        Specialty specialty = specialtyRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Especialidade não encontrada."
                ));

        if (specialty.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A especialidade já está ativa."
            );
        }

        specialty.reativar();
    }
}
