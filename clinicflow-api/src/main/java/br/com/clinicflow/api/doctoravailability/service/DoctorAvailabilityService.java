
package br.com.clinicflow.api.doctoravailability.service;

import br.com.clinicflow.api.doctor.domain.Doctor;
import br.com.clinicflow.api.doctor.repository.DoctorRepository;
import br.com.clinicflow.api.doctoravailability.domain.DoctorAvailability;
import br.com.clinicflow.api.doctoravailability.dto.DoctorAvailabilityRequestDTO;
import br.com.clinicflow.api.doctoravailability.dto.DoctorAvailabilityResponseDTO;
import br.com.clinicflow.api.doctoravailability.repository.DoctorAvailabilityRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static org.springframework.http.HttpStatus.*;

@Service
public class DoctorAvailabilityService {

    private final DoctorAvailabilityRepository availabilityRepository;
    private final DoctorRepository doctorRepository;

    public DoctorAvailabilityService(
            DoctorAvailabilityRepository availabilityRepository,
            DoctorRepository doctorRepository
    ) {
        this.availabilityRepository = availabilityRepository;
        this.doctorRepository = doctorRepository;
    }

    @Transactional
    public DoctorAvailabilityResponseDTO cadastrarDisponibilidade(
            DoctorAvailabilityRequestDTO dto,
            Authentication authentication
    ) {
        Doctor doctor = doctorRepository.findByIdWithLock(dto.doctorId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                NOT_FOUND,
                                "Médico não encontrado."
                        )
                );

        if (!doctor.isActive()) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Não é possível cadastrar disponibilidade para um médico inativo."
            );
        }

        validarPermissao(authentication, doctor);
        validarHorarios(dto);
        validarSobreposicao(doctor, dto);

        DoctorAvailability availability = new DoctorAvailability(
                doctor,
                dto.dayOfWeek(),
                dto.startTime(),
                dto.endTime(),
                dto.consultationDurationMinutes()
        );

        return toResponseDTO(
                availabilityRepository.save(availability)
        );
    }

    @Transactional(readOnly = true)
    public List<DoctorAvailabilityResponseDTO> listarDisponibilidades() {
        return availabilityRepository.findAllByActiveTrue()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DoctorAvailabilityResponseDTO> listarDisponibilidadesPorMedico(
            UUID doctorId
    ) {
        return availabilityRepository
                .findAllByDoctorIdAndActiveTrue(doctorId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional
    public void desativarDisponibilidade(
            UUID id,
            Authentication authentication
    ) {
        DoctorAvailability availability =
                availabilityRepository.findByIdAndActiveTrue(id)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        NOT_FOUND,
                                        "Disponibilidade não encontrada."
                                )
                        );

        validarPermissao(authentication, availability.getDoctor());

        availability.desativar();
    }

    private void validarHorarios(DoctorAvailabilityRequestDTO dto) {

        if (!dto.endTime().isAfter(dto.startTime())) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "O horário de término deve ser posterior ao horário de início."
            );
        }

        long intervaloMinutos = Duration.between(
                dto.startTime(),
                dto.endTime()
        ).toMinutes();

        int duracao = dto.consultationDurationMinutes();

        if (duracao <= 0 || duracao > intervaloMinutos) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "A duração da consulta deve ser positiva e não pode ultrapassar o intervalo disponível."
            );
        }

        if (intervaloMinutos % duracao != 0) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "O intervalo disponível deve ser divisível pela duração da consulta."
            );
        }
    }

    private void validarSobreposicao(
            Doctor doctor,
            DoctorAvailabilityRequestDTO dto
    ) {
        List<DoctorAvailability> disponibilidades =
                availabilityRepository
                        .findAllByDoctorIdAndDayOfWeekAndActiveTrue(
                                doctor.getId(),
                                dto.dayOfWeek()
                        );

        boolean existeConflito = disponibilidades.stream()
                .anyMatch(availability ->
                        dto.startTime().isBefore(availability.getEndTime())
                                && dto.endTime().isAfter(availability.getStartTime())
                );

        if (existeConflito) {
            throw new ResponseStatusException(
                    CONFLICT,
                    "Já existe uma disponibilidade nesse intervalo para este médico."
            );
        }
    }

    private void validarPermissao(
            Authentication authentication,
            Doctor doctor
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(
                    UNAUTHORIZED,
                    "Autenticação necessária."
            );
        }

        boolean isAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );

        if (isAdmin) {
            return;
        }

        boolean isDoctor = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_DOCTOR")
                );

        if (!isDoctor) {
            throw new ResponseStatusException(
                    FORBIDDEN,
                    "Você não tem permissão para realizar esta operação."
            );
        }

        String authenticatedEmail = authentication.getName();
        String doctorEmail = doctor.getUser().getEmail();

        if (!authenticatedEmail.equalsIgnoreCase(doctorEmail)) {
            throw new ResponseStatusException(
                    FORBIDDEN,
                    "Você só pode gerenciar suas próprias disponibilidades."
            );
        }
    }

    private DoctorAvailabilityResponseDTO toResponseDTO(
            DoctorAvailability availability
    ) {
        return new DoctorAvailabilityResponseDTO(
                availability.getId(),
                availability.getDoctor().getId(),
                availability.getDoctor().getFullName(),
                availability.getDayOfWeek(),
                availability.getStartTime(),
                availability.getEndTime(),
                availability.getConsultationDurationMinutes()
        );
    }
}
