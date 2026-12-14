
package br.com.clinicflow.api.specialty.repository;

import br.com.clinicflow.api.specialty.domain.Specialty;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpecialtyRepository extends JpaRepository<Specialty, UUID> {

    List<Specialty> findByActiveTrue();

    boolean existsByName(String name);

    boolean existsByNameIgnoreCase(String name);

    Optional<Specialty> findByIdAndActiveTrue(UUID id);
}