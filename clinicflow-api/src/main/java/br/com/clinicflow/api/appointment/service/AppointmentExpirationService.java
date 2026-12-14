
package br.com.clinicflow.api.appointment.service;

import br.com.clinicflow.api.appointment.domain.Appointment;
import br.com.clinicflow.api.appointment.domain.AppointmentStatus;
import br.com.clinicflow.api.appointment.repository.AppointmentRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AppointmentExpirationService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentExpirationService(
            AppointmentRepository appointmentRepository
    ) {
        this.appointmentRepository = appointmentRepository;
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void expirarReservas() {

        LocalDateTime agora = LocalDateTime.now();

        List<Appointment> reservasExpiradas =
                appointmentRepository
                        .findAllByStatusAndReservationExpiresAtLessThanEqual(
                                AppointmentStatus.PENDING,
                                agora
                        );

        for (Appointment reserva : reservasExpiradas) {

            Appointment appointment = appointmentRepository
                    .findByIdWithLock(reserva.getId())
                    .orElse(null);

            if (appointment == null) {
                continue;
            }

            if (appointment.getStatus() == AppointmentStatus.PENDING
                    && appointment.estaExpirada(agora)) {

                appointment.expirar();
            }
        }
    }
}
