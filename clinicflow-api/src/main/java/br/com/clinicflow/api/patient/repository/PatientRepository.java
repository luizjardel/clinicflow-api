
package br.com.clinicflow.api.patient.repository;

import br.com.clinicflow.api.patient.domain.Patient;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PatientRepository extends JpaRepository<Patient, UUID> {

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, UUID id);

    List<Patient> findAllByActiveTrue();

    Optional<Patient> findByIdAndActiveTrue(UUID id);

    Optional<Patient> findByUserEmail(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Patient p WHERE p.id = :patientId")
    Optional<Patient> findByIdWithLock(@Param("patientId") UUID patientId);
}
