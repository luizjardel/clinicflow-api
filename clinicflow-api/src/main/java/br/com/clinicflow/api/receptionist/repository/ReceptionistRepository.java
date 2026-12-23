
package br.com.clinicflow.api.receptionist.repository;

import br.com.clinicflow.api.receptionist.domain.Receptionist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReceptionistRepository
        extends JpaRepository<Receptionist, UUID> {

    List<Receptionist> findAllByActiveTrue();

    Optional<Receptionist> findByIdAndActiveTrue(UUID id);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, UUID id);
}
