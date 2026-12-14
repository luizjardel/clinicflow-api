
package br.com.clinicflow.api.doctoravailability.repository;

import br.com.clinicflow.api.doctoravailability.domain.DoctorAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DoctorAvailabilityRepository
        extends JpaRepository<DoctorAvailability, UUID> {

    List<DoctorAvailability> findAllByActiveTrue();

    List<DoctorAvailability> findAllByDoctorIdAndActiveTrue(UUID doctorId);

    Optional<DoctorAvailability> findByIdAndActiveTrue(UUID id);

    List<DoctorAvailability> findAllByDoctorIdAndDayOfWeekAndActiveTrue(
            UUID doctorId,
            DayOfWeek dayOfWeek
    );
}
