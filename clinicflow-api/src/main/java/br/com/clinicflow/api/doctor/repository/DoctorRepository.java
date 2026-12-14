
package br.com.clinicflow.api.doctor.repository;

import br.com.clinicflow.api.doctor.domain.Doctor;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DoctorRepository extends JpaRepository<Doctor, UUID> {

    boolean existsByCrm(String crm);

    boolean existsByCrmAndIdNot(String crm, UUID id);

    List<Doctor> findAllByActiveTrue();

    Optional<Doctor> findByIdAndActiveTrue(UUID id);

    Optional<Doctor> findByUserEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM Doctor d WHERE d.id = :doctorId")
    Optional<Doctor> findByIdWithLock(@Param("doctorId") UUID doctorId);
}
