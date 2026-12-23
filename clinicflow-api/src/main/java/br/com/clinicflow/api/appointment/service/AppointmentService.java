
package br.com.clinicflow.api.appointment.service;

import br.com.clinicflow.api.appointment.domain.Appointment;
import br.com.clinicflow.api.appointment.dto.AppointmentResponseDTO;
import br.com.clinicflow.api.appointment.repository.AppointmentRepository;
import br.com.clinicflow.api.doctor.domain.Doctor;
import br.com.clinicflow.api.doctor.repository.DoctorRepository;
import br.com.clinicflow.api.doctoravailability.domain.DoctorAvailability;
import br.com.clinicflow.api.doctoravailability.repository.DoctorAvailabilityRepository;
import br.com.clinicflow.api.patient.domain.Patient;
import br.com.clinicflow.api.patient.repository.PatientRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final DoctorAvailabilityRepository availabilityRepository;

    public AppointmentService(
            AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            DoctorAvailabilityRepository availabilityRepository
    ) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.availabilityRepository = availabilityRepository;
    }

    @Transactional
    public AppointmentResponseDTO criarReserva(
            UUID patientId,
            UUID doctorId,
            LocalDate appointmentDate,
            LocalTime startTime,
            Authentication authentication
    ) {
        validarPermissaoCriarReserva(patientId, doctorId, authentication);

        if (appointmentDate == null || startTime == null) {
            throw new IllegalArgumentException(
                    "A data e o horário do agendamento são obrigatórios!"
            );
        }

        if (startTime.getSecond() != 0 || startTime.getNano() != 0) {
            throw new IllegalArgumentException(
                    "O horário deve ser informado apenas com horas e minutos!"
            );
        }

        LocalDateTime agora = LocalDateTime.now();
        LocalDate hoje = agora.toLocalDate();

        if (appointmentDate.isBefore(hoje)) {
            throw new IllegalArgumentException(
                    "Não é possível agendar uma consulta em uma data passada!"
            );
        }

        if (appointmentDate.isEqual(hoje)
                && !startTime.isAfter(agora.toLocalTime())) {
            throw new IllegalArgumentException(
                    "Não é possível agendar um horário que já passou!"
            );
        }

        Patient patient = patientRepository.findByIdWithLock(patientId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Paciente não encontrado!"
                ));

        if (!patient.isActive()) {
            throw new IllegalArgumentException(
                    "Paciente não encontrado ou inativo!"
            );
        }

        Doctor doctor = doctorRepository.findByIdWithLock(doctorId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Médico não encontrado!"
                ));

        if (!doctor.isActive()) {
            throw new IllegalArgumentException(
                    "Médico não encontrado ou inativo!"
            );
        }

        DayOfWeek dayOfWeek = appointmentDate.getDayOfWeek();

        List<DoctorAvailability> disponibilidades =
                availabilityRepository.findAllByDoctorIdAndDayOfWeekAndActiveTrue(
                        doctorId,
                        dayOfWeek
                );

        LocalTime endTime = null;

        for (DoctorAvailability disponibilidade : disponibilidades) {

            int duracao = disponibilidade.getConsultationDurationMinutes();

            if (duracao <= 0) {
                throw new IllegalStateException(
                        "A duração da consulta deve ser maior que zero!"
                );
            }

            long minutosDesdeInicio = Duration.between(
                    disponibilidade.getStartTime(),
                    startTime
            ).toMinutes();

            long intervaloDisponivel = Duration.between(
                    disponibilidade.getStartTime(),
                    disponibilidade.getEndTime()
            ).toMinutes();

            boolean dentroDoExpediente =
                    minutosDesdeInicio >= 0
                            && minutosDesdeInicio + duracao <= intervaloDisponivel;

            boolean horarioAlinhado =
                    dentroDoExpediente
                            && minutosDesdeInicio % duracao == 0;

            if (horarioAlinhado) {
                endTime = startTime.plusMinutes(duracao);
                break;
            }
        }

        if (endTime == null) {
            throw new IllegalArgumentException(
                    "O médico não possui disponibilidade para esse horário!"
            );
        }

        List<Appointment> agendamentosMedico =
                appointmentRepository.findBlockingAppointments(
                        doctorId,
                        appointmentDate,
                        agora
                );

        for (Appointment agendamento : agendamentosMedico) {

            boolean horariosSobrepostos =
                    startTime.isBefore(agendamento.getEndTime())
                            && endTime.isAfter(agendamento.getStartTime());

            if (horariosSobrepostos) {
                throw new IllegalArgumentException(
                        "Esse horário já está reservado para o médico!"
                );
            }
        }

        List<Appointment> agendamentosPaciente =
                appointmentRepository.findBlockingAppointmentsByPatient(
                        patientId,
                        appointmentDate,
                        agora
                );

        for (Appointment agendamento : agendamentosPaciente) {

            boolean horariosSobrepostos =
                    startTime.isBefore(agendamento.getEndTime())
                            && endTime.isAfter(agendamento.getStartTime());

            if (horariosSobrepostos) {
                throw new IllegalArgumentException(
                        "O paciente já possui um agendamento nesse horário!"
                );
            }
        }

        Appointment appointment = new Appointment(
                patient,
                doctor,
                appointmentDate,
                startTime,
                endTime
        );

        Appointment salvo = appointmentRepository.save(appointment);

        return toResponseDTO(salvo);
    }

    @Transactional
    public AppointmentResponseDTO confirmarAgendamento(
            UUID id,
            Authentication authentication
    ) {
        Appointment appointment = buscarAgendamentoComLock(id);

        validarAcessoAgendamento(appointment, authentication, true);

        try {
            appointment.confirmar();
        } catch (IllegalStateException exception) {
            throw new IllegalArgumentException(exception.getMessage());
        }

        return toResponseDTO(appointment);
    }

    @Transactional
    public AppointmentResponseDTO cancelarAgendamento(
            UUID id,
            Authentication authentication
    ) {
        Appointment appointment = buscarAgendamentoComLock(id);

        validarAcessoAgendamento(appointment, authentication, true);

        try {
            appointment.cancelar();
        } catch (IllegalStateException exception) {
            throw new IllegalArgumentException(exception.getMessage());
        }

        return toResponseDTO(appointment);
    }

    @Transactional
    public AppointmentResponseDTO concluirAgendamento(
            UUID id,
            Authentication authentication
    ) {
        Appointment appointment = buscarAgendamentoComLock(id);

        validarAcessoAgendamento(appointment, authentication, false);

        try {
            appointment.concluir();
        } catch (IllegalStateException exception) {
            throw new IllegalArgumentException(exception.getMessage());
        }

        return toResponseDTO(appointment);
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> listarAgendamentosPorPaciente(
            UUID patientId,
            Authentication authentication
    ) {
        validarAutenticacao(authentication);

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Paciente não encontrado!"
                ));

        if (temPerfil(authentication, "PATIENT")
                && !patient.getUser().getEmail().equals(authentication.getName())) {
            throw acessoNegado();
        }

        if (!temPerfil(authentication, "ADMIN", "RECEPTIONIST", "PATIENT")) {
            throw acessoNegado();
        }

        return appointmentRepository
                .findAllByPatientIdOrderByAppointmentDateAscStartTimeAsc(patientId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> listarAgendamentosPorMedico(
            UUID doctorId,
            Authentication authentication
    ) {
        validarAutenticacao(authentication);

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Médico não encontrado!"
                ));

        if (temPerfil(authentication, "DOCTOR")
                && !doctor.getUser().getEmail().equals(authentication.getName())) {
            throw acessoNegado();
        }

        if (!temPerfil(authentication, "ADMIN", "RECEPTIONIST", "DOCTOR")) {
            throw acessoNegado();
        }

        return appointmentRepository
                .findAllByDoctorIdOrderByAppointmentDateAscStartTimeAsc(doctorId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> listarAgendamentosDeHoje(
            Authentication authentication
    ) {
        validarAutenticacao(authentication);

        if (!temPerfil(authentication, "ADMIN", "RECEPTIONIST")) {
            throw acessoNegado();
        }

        LocalDateTime agora = LocalDateTime.now();

        return appointmentRepository.findAppointmentsForToday(
                        agora.toLocalDate(),
                        agora
                )
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> listarProximosAgendamentos(
            Authentication authentication
    ) {
        validarAutenticacao(authentication);

        if (!temPerfil(authentication, "ADMIN", "RECEPTIONIST")) {
            throw acessoNegado();
        }

        LocalDateTime agora = LocalDateTime.now();

        return appointmentRepository.findUpcomingAppointments(
                        agora.toLocalDate(),
                        agora
                )
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    // NOVO MÉTODO: histórico completo de agendamentos.
    @Transactional(readOnly = true)
    public List<AppointmentResponseDTO> listarTodosAgendamentos(
            Authentication authentication
    ) {
        validarAutenticacao(authentication);

        if (!temPerfil(authentication, "ADMIN", "RECEPTIONIST")) {
            throw acessoNegado();
        }

        return appointmentRepository
                .findAllByOrderByAppointmentDateAscStartTimeAsc()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    private void validarPermissaoCriarReserva(
            UUID patientId,
            UUID doctorId,
            Authentication authentication
    ) {
        validarAutenticacao(authentication);

        if (temPerfil(authentication, "ADMIN", "RECEPTIONIST")) {
            return;
        }

        if (temPerfil(authentication, "PATIENT")) {
            Patient patient = patientRepository.findByUserEmail(authentication.getName())
                    .orElseThrow(this::acessoNegado);

            if (!patient.getId().equals(patientId)) {
                throw acessoNegado();
            }

            return;
        }

        if (temPerfil(authentication, "DOCTOR")) {
            Doctor doctor = doctorRepository.findByUserEmail(authentication.getName())
                    .orElseThrow(this::acessoNegado);

            if (!doctor.getId().equals(doctorId)) {
                throw acessoNegado();
            }

            return;
        }

        throw acessoNegado();
    }

    private void validarAcessoAgendamento(
            Appointment appointment,
            Authentication authentication,
            boolean pacientePodeAcessar
    ) {
        validarAutenticacao(authentication);

        if (temPerfil(authentication, "ADMIN", "RECEPTIONIST")) {
            return;
        }

        String email = authentication.getName();

        if (pacientePodeAcessar
                && temPerfil(authentication, "PATIENT")
                && appointment.getPatient().getUser().getEmail().equals(email)) {
            return;
        }

        if (temPerfil(authentication, "DOCTOR")
                && appointment.getDoctor().getUser().getEmail().equals(email)) {
            return;
        }

        throw acessoNegado();
    }

    private void validarAutenticacao(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw acessoNegado();
        }
    }

    private boolean temPerfil(
            Authentication authentication,
            String... perfis
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities().stream()
                .anyMatch(authority -> {
                    for (String perfil : perfis) {
                        if (authority.getAuthority().equals("ROLE_" + perfil)) {
                            return true;
                        }
                    }
                    return false;
                });
    }

    private ResponseStatusException acessoNegado() {
        return new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Você não tem permissão para acessar este recurso."
        );
    }

    private Appointment buscarAgendamentoComLock(UUID id) {
        return appointmentRepository.findByIdWithLock(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Agendamento não encontrado!"
                ));
    }

    private AppointmentResponseDTO toResponseDTO(Appointment appointment) {
        return new AppointmentResponseDTO(
                appointment.getId(),
                appointment.getPatient().getId(),
                appointment.getPatient().getFullName(),
                appointment.getDoctor().getId(),
                appointment.getDoctor().getFullName(),
                appointment.getAppointmentDate(),
                appointment.getStartTime(),
                appointment.getEndTime(),
                appointment.getStatus(),
                appointment.getCreatedAt(),
                appointment.getReservationExpiresAt(),
                appointment.getConfirmedAt()
        );
    }
}
