
package br.com.clinicflow.api.appointment.service;

import br.com.clinicflow.api.appointment.domain.Appointment;
import br.com.clinicflow.api.appointment.domain.AppointmentStatus;
import br.com.clinicflow.api.appointment.repository.AppointmentRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentExpirationServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private Appointment appointment;

    @InjectMocks
    private AppointmentExpirationService expirationService;

    @Test
    void deveExpirarReservasComPrazoVencido() {

        UUID appointmentId = UUID.randomUUID();

        when(appointment.getId()).thenReturn(appointmentId);

        when(appointmentRepository
                .findAllByStatusAndReservationExpiresAtLessThanEqual(
                        eq(AppointmentStatus.PENDING),
                        any(LocalDateTime.class)
                )).thenReturn(List.of(appointment));

        when(appointmentRepository.findByIdWithLock(appointmentId))
                .thenReturn(Optional.of(appointment));

        when(appointment.getStatus())
                .thenReturn(AppointmentStatus.PENDING);

        when(appointment.estaExpirada(any(LocalDateTime.class)))
                .thenReturn(true);

        expirationService.expirarReservas();

        verify(appointment).expirar();
    }

    @Test
    void naoDeveExpirarAgendamentoJaConfirmado() {

        UUID appointmentId = UUID.randomUUID();

        when(appointment.getId()).thenReturn(appointmentId);

        when(appointmentRepository
                .findAllByStatusAndReservationExpiresAtLessThanEqual(
                        eq(AppointmentStatus.PENDING),
                        any(LocalDateTime.class)
                )).thenReturn(List.of(appointment));

        when(appointmentRepository.findByIdWithLock(appointmentId))
                .thenReturn(Optional.of(appointment));

        when(appointment.getStatus())
                .thenReturn(AppointmentStatus.CONFIRMED);

        expirationService.expirarReservas();

        verify(appointment, never()).expirar();
        verify(appointment, never()).estaExpirada(any(LocalDateTime.class));
    }

    @Test
    void naoDeveExpirarReservaQueAindaEstaDentroDoPrazo() {

        UUID appointmentId = UUID.randomUUID();

        when(appointment.getId()).thenReturn(appointmentId);

        when(appointmentRepository
                .findAllByStatusAndReservationExpiresAtLessThanEqual(
                        eq(AppointmentStatus.PENDING),
                        any(LocalDateTime.class)
                )).thenReturn(List.of(appointment));

        when(appointmentRepository.findByIdWithLock(appointmentId))
                .thenReturn(Optional.of(appointment));

        when(appointment.getStatus())
                .thenReturn(AppointmentStatus.PENDING);

        when(appointment.estaExpirada(any(LocalDateTime.class)))
                .thenReturn(false);

        expirationService.expirarReservas();

        verify(appointment, never()).expirar();
    }

    @Test
    void naoDeveFazerNadaQuandoNaoExistiremReservasExpiradas() {

        when(appointmentRepository
                .findAllByStatusAndReservationExpiresAtLessThanEqual(
                        eq(AppointmentStatus.PENDING),
                        any(LocalDateTime.class)
                )).thenReturn(List.of());

        expirationService.expirarReservas();

        verify(appointmentRepository, never()).findByIdWithLock(any(UUID.class));
        verify(appointment, never()).expirar();
    }

    @Test
    void deveIgnorarReservaQueNaoForEncontradaAoBuscarComLock() {

        UUID appointmentId = UUID.randomUUID();

        when(appointment.getId()).thenReturn(appointmentId);

        when(appointmentRepository
                .findAllByStatusAndReservationExpiresAtLessThanEqual(
                        eq(AppointmentStatus.PENDING),
                        any(LocalDateTime.class)
                )).thenReturn(List.of(appointment));

        when(appointmentRepository.findByIdWithLock(appointmentId))
                .thenReturn(Optional.empty());

        expirationService.expirarReservas();

        verify(appointment, never()).expirar();
    }
}
