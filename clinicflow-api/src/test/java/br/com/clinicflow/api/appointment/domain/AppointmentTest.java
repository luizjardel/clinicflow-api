
package br.com.clinicflow.api.appointment.domain;

import br.com.clinicflow.api.doctor.domain.Doctor;
import br.com.clinicflow.api.patient.domain.Patient;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class AppointmentTest {

    private Appointment criarAgendamento() {
        Patient patient = mock(Patient.class);
        Doctor doctor = mock(Doctor.class);

        return new Appointment(
                patient,
                doctor,
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0),
                LocalTime.of(9, 30)
        );
    }

    @Test
    void deveCriarAgendamentoComStatusPendente() {
        Appointment appointment = criarAgendamento();

        assertEquals(AppointmentStatus.PENDING, appointment.getStatus());
    }

    @Test
    void deveCriarReservaComPrazoDe30Minutos() {
        Appointment appointment = criarAgendamento();

        assertEquals(
                appointment.getCreatedAt().plusMinutes(30),
                appointment.getReservationExpiresAt()
        );
    }

    @Test
    void deveConfirmarAgendamentoPendente() {
        Appointment appointment = criarAgendamento();

        appointment.confirmar();

        assertEquals(AppointmentStatus.CONFIRMED, appointment.getStatus());
        assertNotNull(appointment.getConfirmedAt());
    }

    @Test
    void deveCancelarAgendamentoPendente() {
        Appointment appointment = criarAgendamento();

        appointment.cancelar();

        assertEquals(AppointmentStatus.CANCELLED, appointment.getStatus());
    }

    @Test
    void deveConcluirAgendamentoConfirmado() {
        Appointment appointment = criarAgendamento();

        appointment.confirmar();
        appointment.concluir();

        assertEquals(AppointmentStatus.COMPLETED, appointment.getStatus());
    }

    @Test
    void naoDeveConfirmarAgendamentoCancelado() {
        Appointment appointment = criarAgendamento();

        appointment.cancelar();

        assertThrows(
                IllegalStateException.class,
                appointment::confirmar
        );
    }

    @Test
    void deveIdentificarReservaExpirada() {
        Appointment appointment = criarAgendamento();

        LocalDateTime depoisDoPrazo =
                appointment.getReservationExpiresAt().plusSeconds(1);

        assertTrue(appointment.estaExpirada(depoisDoPrazo));
    }
}
