
package br.com.clinicflow.api.appointment.service;

import br.com.clinicflow.api.appointment.domain.Appointment;
import br.com.clinicflow.api.appointment.domain.AppointmentStatus;
import br.com.clinicflow.api.appointment.dto.AppointmentResponseDTO;
import br.com.clinicflow.api.appointment.repository.AppointmentRepository;
import br.com.clinicflow.api.doctor.domain.Doctor;
import br.com.clinicflow.api.doctor.repository.DoctorRepository;
import br.com.clinicflow.api.doctoravailability.domain.DoctorAvailability;
import br.com.clinicflow.api.doctoravailability.repository.DoctorAvailabilityRepository;
import br.com.clinicflow.api.patient.domain.Patient;
import br.com.clinicflow.api.patient.repository.PatientRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private DoctorAvailabilityRepository availabilityRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AppointmentService appointmentService;

    // ==========================================
    // MÉTODOS AUXILIARES
    // ==========================================

    private void autenticarComoAdmin() {
        doReturn(true)
                .when(authentication)
                .isAuthenticated();

        doReturn(List.of(
                new SimpleGrantedAuthority("ROLE_ADMIN")
        )).when(authentication).getAuthorities();
    }

    private void autenticarComoPaciente(String email) {
        doReturn(true)
                .when(authentication)
                .isAuthenticated();

        doReturn(List.of(
                new SimpleGrantedAuthority("ROLE_PATIENT")
        )).when(authentication).getAuthorities();

        doReturn(email)
                .when(authentication)
                .getName();
    }

    private void autenticarComoMedico(String email) {
        doReturn(true)
                .when(authentication)
                .isAuthenticated();

        doReturn(List.of(
                new SimpleGrantedAuthority("ROLE_DOCTOR")
        )).when(authentication).getAuthorities();

        doReturn(email)
                .when(authentication)
                .getName();
    }

    private void configurarPacienteEMedico(
            UUID patientId,
            UUID doctorId,
            Patient patient,
            Doctor doctor
    ) {
        when(patientRepository.findByIdWithLock(patientId))
                .thenReturn(Optional.of(patient));

        when(doctorRepository.findByIdWithLock(doctorId))
                .thenReturn(Optional.of(doctor));

        when(patient.isActive()).thenReturn(true);
        when(doctor.isActive()).thenReturn(true);
    }

    private DoctorAvailability criarDisponibilidade() {
        DoctorAvailability availability = mock(DoctorAvailability.class);

        when(availability.getConsultationDurationMinutes())
                .thenReturn(30);

        when(availability.getStartTime())
                .thenReturn(LocalTime.of(8, 0));

        when(availability.getEndTime())
                .thenReturn(LocalTime.of(12, 0));

        return availability;
    }

    private Appointment criarAgendamento(
            Patient patient,
            Doctor doctor
    ) {
        return new Appointment(
                patient,
                doctor,
                LocalDate.now().plusDays(2),
                LocalTime.of(9, 0),
                LocalTime.of(9, 30)
        );
    }

    private void configurarDadosDoDTO(
            Patient patient,
            Doctor doctor
    ) {
        when(patient.getId()).thenReturn(UUID.randomUUID());
        when(patient.getFullName()).thenReturn("Paciente Teste");

        when(doctor.getId()).thenReturn(UUID.randomUUID());
        when(doctor.getFullName()).thenReturn("Carlos Almeida");
    }

    // ==========================================
    // CRIAÇÃO DE RESERVAS
    // ==========================================

    @Test
    void deveCriarReservaComSucesso() {

        UUID patientId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();

        LocalDate data = LocalDate.now().plusDays(2);
        LocalTime horario = LocalTime.of(9, 0);

        Patient patient = mock(Patient.class);
        Doctor doctor = mock(Doctor.class);

        autenticarComoAdmin();

        configurarPacienteEMedico(
                patientId, doctorId, patient, doctor
        );

        DoctorAvailability availability = criarDisponibilidade();

        when(availabilityRepository
                .findAllByDoctorIdAndDayOfWeekAndActiveTrue(
                        doctorId,
                        data.getDayOfWeek()
                ))
                .thenReturn(List.of(availability));

        when(appointmentRepository.findBlockingAppointments(
                eq(doctorId),
                eq(data),
                any(LocalDateTime.class)
        )).thenReturn(List.of());

        when(appointmentRepository.findBlockingAppointmentsByPatient(
                eq(patientId),
                eq(data),
                any(LocalDateTime.class)
        )).thenReturn(List.of());

        configurarDadosDoDTO(patient, doctor);

        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AppointmentResponseDTO resultado = appointmentService.criarReserva(
                patientId,
                doctorId,
                data,
                horario,
                authentication
        );

        assertNotNull(resultado);

        verify(appointmentRepository).save(
                argThat(appointment ->
                        appointment.getStatus() == AppointmentStatus.PENDING
                )
        );
    }

    @Test
    void naoDeveCriarReservaEmDataPassada() {

        autenticarComoAdmin();

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.criarReserva(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        LocalDate.now().minusDays(1),
                        LocalTime.of(9, 0),
                        authentication
                )
        );

        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void naoDeveCriarReservaEmHorarioPassado() {

        autenticarComoAdmin();

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.criarReserva(
                        UUID.randomUUID(),
                        UUID.randomUUID(),
                        LocalDate.now(),
                        LocalTime.MIN,
                        authentication
                )
        );

        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void naoDeveCriarReservaParaPacienteInativo() {

        UUID patientId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();

        Patient patient = mock(Patient.class);

        autenticarComoAdmin();

        when(patientRepository.findByIdWithLock(patientId))
                .thenReturn(Optional.of(patient));

        when(patient.isActive()).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.criarReserva(
                        patientId,
                        doctorId,
                        LocalDate.now().plusDays(2),
                        LocalTime.of(9, 0),
                        authentication
                )
        );

        verify(doctorRepository, never()).findByIdWithLock(any());
        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void naoDeveCriarReservaParaMedicoInativo() {

        UUID patientId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();

        Patient patient = mock(Patient.class);
        Doctor doctor = mock(Doctor.class);

        autenticarComoAdmin();

        when(patientRepository.findByIdWithLock(patientId))
                .thenReturn(Optional.of(patient));

        when(patient.isActive()).thenReturn(true);

        when(doctorRepository.findByIdWithLock(doctorId))
                .thenReturn(Optional.of(doctor));

        when(doctor.isActive()).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.criarReserva(
                        patientId,
                        doctorId,
                        LocalDate.now().plusDays(2),
                        LocalTime.of(9, 0),
                        authentication
                )
        );

        verify(appointmentRepository, never()).save(any());
    }

    // ==========================================
    // DISPONIBILIDADE DO MÉDICO
    // ==========================================

    @Test
    void naoDeveCriarReservaSemDisponibilidade() {

        UUID patientId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();

        Patient patient = mock(Patient.class);
        Doctor doctor = mock(Doctor.class);

        LocalDate data = LocalDate.now().plusDays(2);

        autenticarComoAdmin();

        configurarPacienteEMedico(
                patientId, doctorId, patient, doctor
        );

        when(availabilityRepository
                .findAllByDoctorIdAndDayOfWeekAndActiveTrue(
                        doctorId,
                        data.getDayOfWeek()
                ))
                .thenReturn(List.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.criarReserva(
                        patientId,
                        doctorId,
                        data,
                        LocalTime.of(9, 0),
                        authentication
                )
        );

        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void naoDeveCriarReservaForaDoExpediente() {

        UUID patientId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();

        Patient patient = mock(Patient.class);
        Doctor doctor = mock(Doctor.class);

        LocalDate data = LocalDate.now().plusDays(2);

        autenticarComoAdmin();

        configurarPacienteEMedico(
                patientId, doctorId, patient, doctor
        );

        DoctorAvailability availability = criarDisponibilidade();

        when(availabilityRepository
                .findAllByDoctorIdAndDayOfWeekAndActiveTrue(
                        doctorId,
                        data.getDayOfWeek()
                ))
                .thenReturn(List.of(availability));

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.criarReserva(
                        patientId,
                        doctorId,
                        data,
                        LocalTime.of(12, 0),
                        authentication
                )
        );

        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void naoDeveCriarReservaComHorarioNaoAlinhado() {

        UUID patientId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();

        Patient patient = mock(Patient.class);
        Doctor doctor = mock(Doctor.class);

        LocalDate data = LocalDate.now().plusDays(2);

        autenticarComoAdmin();

        configurarPacienteEMedico(
                patientId, doctorId, patient, doctor
        );

        DoctorAvailability availability = criarDisponibilidade();

        when(availabilityRepository
                .findAllByDoctorIdAndDayOfWeekAndActiveTrue(
                        doctorId,
                        data.getDayOfWeek()
                ))
                .thenReturn(List.of(availability));

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.criarReserva(
                        patientId,
                        doctorId,
                        data,
                        LocalTime.of(9, 15),
                        authentication
                )
        );

        verify(appointmentRepository, never()).save(any());
    }

    // ==========================================
    // CONFLITOS DE HORÁRIOS
    // ==========================================

    @Test
    void naoDeveCriarReservaQuandoMedicoJaEstiverOcupado() {

        UUID patientId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();

        Patient patient = mock(Patient.class);
        Doctor doctor = mock(Doctor.class);

        LocalDate data = LocalDate.now().plusDays(2);

        autenticarComoAdmin();

        configurarPacienteEMedico(
                patientId, doctorId, patient, doctor
        );

        DoctorAvailability availability = criarDisponibilidade();

        when(availabilityRepository
                .findAllByDoctorIdAndDayOfWeekAndActiveTrue(
                        doctorId,
                        data.getDayOfWeek()
                ))
                .thenReturn(List.of(availability));

        Appointment existente = mock(Appointment.class);

        when(existente.getStartTime())
                .thenReturn(LocalTime.of(9, 0));

        when(existente.getEndTime())
                .thenReturn(LocalTime.of(9, 30));

        when(appointmentRepository.findBlockingAppointments(
                eq(doctorId),
                eq(data),
                any(LocalDateTime.class)
        )).thenReturn(List.of(existente));

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.criarReserva(
                        patientId,
                        doctorId,
                        data,
                        LocalTime.of(9, 0),
                        authentication
                )
        );

        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void naoDeveCriarReservaQuandoPacienteJaEstiverOcupado() {

        UUID patientId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();

        Patient patient = mock(Patient.class);
        Doctor doctor = mock(Doctor.class);

        LocalDate data = LocalDate.now().plusDays(2);

        autenticarComoAdmin();

        configurarPacienteEMedico(
                patientId, doctorId, patient, doctor
        );

        DoctorAvailability availability = criarDisponibilidade();

        when(availabilityRepository
                .findAllByDoctorIdAndDayOfWeekAndActiveTrue(
                        doctorId,
                        data.getDayOfWeek()
                ))
                .thenReturn(List.of(availability));

        when(appointmentRepository.findBlockingAppointments(
                eq(doctorId),
                eq(data),
                any(LocalDateTime.class)
        )).thenReturn(List.of());

        Appointment existente = mock(Appointment.class);

        when(existente.getStartTime())
                .thenReturn(LocalTime.of(9, 0));

        when(existente.getEndTime())
                .thenReturn(LocalTime.of(9, 30));

        when(appointmentRepository.findBlockingAppointmentsByPatient(
                eq(patientId),
                eq(data),
                any(LocalDateTime.class)
        )).thenReturn(List.of(existente));

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.criarReserva(
                        patientId,
                        doctorId,
                        data,
                        LocalTime.of(9, 0),
                        authentication
                )
        );

        verify(appointmentRepository, never()).save(any());
    }

    // ==========================================
    // AUTORIZAÇÃO
    // ==========================================

    @Test
    void pacienteNaoDeveAgendarParaOutraPessoa() {

        UUID patientId = UUID.randomUUID();
        UUID outroPatientId = UUID.randomUUID();

        Patient patient = mock(Patient.class);

        autenticarComoPaciente("paciente@clinicflow.com");

        when(patientRepository.findByUserEmail(
                "paciente@clinicflow.com"
        )).thenReturn(Optional.of(patient));

        when(patient.getId()).thenReturn(outroPatientId);

        assertThrows(
                ResponseStatusException.class,
                () -> appointmentService.criarReserva(
                        patientId,
                        UUID.randomUUID(),
                        LocalDate.now().plusDays(2),
                        LocalTime.of(9, 0),
                        authentication
                )
        );

        verify(appointmentRepository, never()).save(any());
    }

    @Test
    void medicoNaoDeveAgendarParaOutroMedico() {

        UUID doctorId = UUID.randomUUID();

        Doctor doctor = mock(Doctor.class);

        autenticarComoMedico("medico@clinicflow.com");

        when(doctorRepository.findByUserEmail(
                "medico@clinicflow.com"
        )).thenReturn(Optional.of(doctor));

        when(doctor.getId()).thenReturn(UUID.randomUUID());

        assertThrows(
                ResponseStatusException.class,
                () -> appointmentService.criarReserva(
                        UUID.randomUUID(),
                        doctorId,
                        LocalDate.now().plusDays(2),
                        LocalTime.of(9, 0),
                        authentication
                )
        );

        verify(appointmentRepository, never()).save(any());
    }

    // ==========================================
    // CONFIRMAÇÃO, CANCELAMENTO E CONCLUSÃO
    // ==========================================

    @Test
    void deveConfirmarAgendamento() {

        UUID id = UUID.randomUUID();

        Patient patient = mock(Patient.class);
        Doctor doctor = mock(Doctor.class);

        Appointment appointment = criarAgendamento(patient, doctor);

        configurarDadosDoDTO(patient, doctor);
        autenticarComoAdmin();

        when(appointmentRepository.findByIdWithLock(id))
                .thenReturn(Optional.of(appointment));

        AppointmentResponseDTO resultado =
                appointmentService.confirmarAgendamento(
                        id,
                        authentication
                );

        assertNotNull(resultado);
        assertEquals(
                AppointmentStatus.CONFIRMED,
                appointment.getStatus()
        );
    }

    @Test
    void naoDeveConfirmarAgendamentoInexistente() {

        UUID id = UUID.randomUUID();

        when(appointmentRepository.findByIdWithLock(id))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.confirmarAgendamento(
                        id,
                        authentication
                )
        );
    }

    @Test
    void deveCancelarAgendamento() {

        UUID id = UUID.randomUUID();

        Patient patient = mock(Patient.class);
        Doctor doctor = mock(Doctor.class);

        Appointment appointment = criarAgendamento(patient, doctor);

        configurarDadosDoDTO(patient, doctor);
        autenticarComoAdmin();

        when(appointmentRepository.findByIdWithLock(id))
                .thenReturn(Optional.of(appointment));

        AppointmentResponseDTO resultado =
                appointmentService.cancelarAgendamento(
                        id,
                        authentication
                );

        assertNotNull(resultado);
        assertEquals(
                AppointmentStatus.CANCELLED,
                appointment.getStatus()
        );
    }

    @Test
    void deveConcluirAgendamentoConfirmado() {

        UUID id = UUID.randomUUID();

        Patient patient = mock(Patient.class);
        Doctor doctor = mock(Doctor.class);

        Appointment appointment = criarAgendamento(patient, doctor);

        appointment.confirmar();

        configurarDadosDoDTO(patient, doctor);
        autenticarComoAdmin();

        when(appointmentRepository.findByIdWithLock(id))
                .thenReturn(Optional.of(appointment));

        AppointmentResponseDTO resultado =
                appointmentService.concluirAgendamento(
                        id,
                        authentication
                );

        assertNotNull(resultado);
        assertEquals(
                AppointmentStatus.COMPLETED,
                appointment.getStatus()
        );
    }

    // ==========================================
    // LISTAGEM
    // ==========================================

    @Test
    void deveListarAgendamentosDoPaciente() {

        UUID patientId = UUID.randomUUID();

        Patient patient = mock(Patient.class);

        autenticarComoAdmin();

        when(patientRepository.findById(patientId))
                .thenReturn(Optional.of(patient));

        when(appointmentRepository
                .findAllByPatientIdOrderByAppointmentDateAscStartTimeAsc(
                        patientId
                ))
                .thenReturn(List.of());

        List<AppointmentResponseDTO> resultado =
                appointmentService.listarAgendamentosPorPaciente(
                        patientId,
                        authentication
                );

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }
}
