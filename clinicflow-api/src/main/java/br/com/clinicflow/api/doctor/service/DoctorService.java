
package br.com.clinicflow.api.doctor.service;

import br.com.clinicflow.api.doctor.domain.Doctor;
import br.com.clinicflow.api.doctor.dto.DoctorRequestDTO;
import br.com.clinicflow.api.doctor.dto.DoctorResponseDTO;
import br.com.clinicflow.api.doctor.repository.DoctorRepository;
import br.com.clinicflow.api.specialty.domain.Specialty;
import br.com.clinicflow.api.specialty.repository.SpecialtyRepository;
import br.com.clinicflow.api.user.domain.Role;
import br.com.clinicflow.api.user.domain.User;
import br.com.clinicflow.api.user.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final SpecialtyRepository specialtyRepository;
    private final PasswordEncoder passwordEncoder;

    public DoctorService(
            DoctorRepository doctorRepository,
            UserRepository userRepository,
            SpecialtyRepository specialtyRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.doctorRepository = doctorRepository;
        this.userRepository = userRepository;
        this.specialtyRepository = specialtyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void cadastrarMedico(DoctorRequestDTO dto) {

        String crm = normalizarCrm(dto.crm());
        String email = normalizarEmail(dto.email());

        if (doctorRepository.existsByCrm(crm)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "CRM já cadastrado."
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "E-mail já cadastrado."
            );
        }

        Specialty specialty = specialtyRepository
                .findByIdAndActiveTrue(dto.specialtyId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Especialidade não encontrada ou inativa."
                        )
                );

        User user = new User(
                email,
                passwordEncoder.encode(dto.password()),
                Role.DOCTOR
        );

        User savedUser = userRepository.save(user);

        Doctor doctor = new Doctor(
                crm,
                dto.fullName().trim(),
                savedUser,
                specialty
        );

        doctorRepository.save(doctor);
    }

    @Transactional(readOnly = true)
    public List<DoctorResponseDTO> listarMedicos() {

        return doctorRepository.findAllByActiveTrue()
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public DoctorResponseDTO buscarMedicoPorId(UUID id) {

        Doctor doctor = doctorRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Médico não encontrado."
                        )
                );

        return converterParaDTO(doctor);
    }

    @Transactional
    public void desativarMedico(UUID id) {

        Doctor doctor = doctorRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Médico não encontrado."
                        )
                );

        doctor.desativar();
        doctor.getUser().desativar();
    }

    @Transactional
    public void reativarMedico(UUID id) {

        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Médico não encontrado."
                        )
                );

        if (doctor.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O médico já está ativo."
            );
        }

        if (!doctor.getSpecialty().isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Não é possível reativar um médico com especialidade inativa."
            );
        }

        doctor.reativar();
        doctor.getUser().reativar();
    }

    private String normalizarCrm(String crm) {
        return crm.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private DoctorResponseDTO converterParaDTO(Doctor doctor) {

        return new DoctorResponseDTO(
                doctor.getId(),
                doctor.getCrm(),
                doctor.getFullName(),
                doctor.getUser().getEmail(),
                doctor.getSpecialty().getName()
        );
    }
}
