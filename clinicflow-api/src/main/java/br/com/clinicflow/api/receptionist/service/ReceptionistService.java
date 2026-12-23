
package br.com.clinicflow.api.receptionist.service;

import br.com.clinicflow.api.receptionist.domain.Receptionist;
import br.com.clinicflow.api.receptionist.dto.ReceptionistRequestDTO;
import br.com.clinicflow.api.receptionist.dto.ReceptionistResponseDTO;
import br.com.clinicflow.api.receptionist.repository.ReceptionistRepository;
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
public class ReceptionistService {

    private final ReceptionistRepository receptionistRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ReceptionistService(
            ReceptionistRepository receptionistRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.receptionistRepository = receptionistRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public ReceptionistResponseDTO cadastrarRecepcionista(
            ReceptionistRequestDTO request
    ) {
        String fullName = request.fullName().trim();
        String phone = request.phone().trim();
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe um usuário cadastrado com este e-mail."
            );
        }

        if (receptionistRepository.existsByPhone(phone)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe uma recepcionista cadastrada com este telefone."
            );
        }

        User user = new User(
                email,
                passwordEncoder.encode(request.password()),
                Role.RECEPTIONIST
        );

        User savedUser = userRepository.save(user);

        Receptionist receptionist = new Receptionist(
                fullName,
                phone,
                savedUser
        );

        Receptionist savedReceptionist =
                receptionistRepository.save(receptionist);

        return toResponseDTO(savedReceptionist);
    }

    @Transactional(readOnly = true)
    public List<ReceptionistResponseDTO> listarRecepcionistas() {
        return receptionistRepository.findAllByActiveTrue()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReceptionistResponseDTO buscarRecepcionistaPorId(UUID id) {
        Receptionist receptionist = receptionistRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Recepcionista não encontrada."
                ));

        return toResponseDTO(receptionist);
    }

    @Transactional
    public void desativarRecepcionista(UUID id) {
        Receptionist receptionist = receptionistRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Recepcionista não encontrada ou já desativada."
                ));

        receptionist.desativar();
        receptionist.getUser().desativar();
    }

    @Transactional
    public void reativarRecepcionista(UUID id) {
        Receptionist receptionist = receptionistRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Recepcionista não encontrada."
                ));

        if (receptionist.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A recepcionista já está ativa."
            );
        }

        receptionist.reativar();
        receptionist.getUser().reativar();
    }

    private ReceptionistResponseDTO toResponseDTO(
            Receptionist receptionist
    ) {
        return new ReceptionistResponseDTO(
                receptionist.getId(),
                receptionist.getFullName(),
                receptionist.getPhone(),
                receptionist.getUser().getEmail()
        );
    }
}
