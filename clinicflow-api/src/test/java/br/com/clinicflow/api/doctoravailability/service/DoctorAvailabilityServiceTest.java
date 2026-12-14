
package br.com.clinicflow.api.doctoravailability.service;

import br.com.clinicflow.api.doctor.domain.Doctor;
import br.com.clinicflow.api.doctor.repository.DoctorRepository;
import br.com.clinicflow.api.doctoravailability.domain.DoctorAvailability;
import br.com.clinicflow.api.doctoravailability.dto.DoctorAvailabilityRequestDTO;
import br.com.clinicflow.api.doctoravailability.dto.DoctorAvailabilityResponseDTO;
import br.com.clinicflow.api.doctoravailability.repository.DoctorAvailabilityRepository;
import br.com.clinicflow.api.user.domain.User;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DoctorAvailabilityServiceTest {

    @Mock
    private DoctorAvailabilityRepository availabilityRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private DoctorAvailabilityService availabilityService;

    // ==============================
    // MÉTODOS AUXILIARES
    // ==============================

    private void autenticarComoAdmin() {
        when(authentication.isAuthenticated()).thenReturn(true);

        doReturn(List.of(
                new SimpleGrantedAuthority("ROLE_ADMIN")
        )).when(authentication).getAuthorities();
    }

    private void autenticarComoMedico(String email) {
        when(authentication.isAuthenticated()).thenReturn(true);

        doReturn(List.of(
                new SimpleGrantedAuthority("ROLE_DOCTOR")
        )).when(authentication).getAuthorities();

        when(authentication.getName()).thenReturn(email);
    }

    private Doctor criarMedico(String email) {
        Doctor doctor = mock(Doctor.class);
        User user = mock(User.class);

        when(doctor.getId()).thenReturn(UUID.randomUUID());
        when(doctor.getUser()).thenReturn(user);
        when(doctor.getFullName()).thenReturn("Carlos Almeida");
        when(doctor.isActive()).thenReturn(true);

        when(user.getEmail()).thenReturn(email);

        return doctor;
    }

    private DoctorAvailability criarDisponibilidade(Doctor doctor) {
        DoctorAvailability availability =
                mock(DoctorAvailability.class);

        when(availability.getId()).thenReturn(UUID.randomUUID());
        when(availability.getDoctor()).thenReturn(doctor);
        when(availability.getDayOfWeek())
                .thenReturn(DayOfWeek.MONDAY);
        when(availability.getStartTime())
                .thenReturn(LocalTime.of(8, 0));
        when(availability.getEndTime())
                .thenReturn(LocalTime.of(12, 0));
        when(availability.getConsultationDurationMinutes())
                .thenReturn(30);
        when(availability.isActive()).thenReturn(true);

        return availability;
    }

    private DoctorAvailabilityRequestDTO criarDTO(UUID doctorId) {
        return new DoctorAvailabilityRequestDTO(
                doctorId,
                DayOfWeek.MONDAY,
                LocalTime.of(8, 0),
                LocalTime.of(12, 0),
                30
        );
    }

    // ==============================
    // CADASTRO
    // ==============================

    @Test
    void deveCadastrarDisponibilidadeComoAdmin() {

        UUID doctorId = UUID.randomUUID();

        Doctor doctor = criarMedico("medico@clinicflow.com");
        when(doctor.getId()).thenReturn(doctorId);

        autenticarComoAdmin();

        when(doctorRepository.findByIdWithLock(doctorId))
                .thenReturn(Optional.of(doctor));

        when(availabilityRepository.save(any(DoctorAvailability.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DoctorAvailabilityResponseDTO resultado =
                availabilityService.cadastrarDisponibilidade(
                        criarDTO(doctorId),
                        authentication
                );

        assertNotNull(resultado);
        assertEquals(doctorId, resultado.doctorId());
        assertEquals(DayOfWeek.MONDAY, resultado.dayOfWeek());

        verify(doctorRepository).findByIdWithLock(doctorId);
        verify(availabilityRepository)
                .save(any(DoctorAvailability.class));
    }

    @Test
    void deveCadastrarDisponibilidadeComoMedicoDaPropriaConta() {

        UUID doctorId = UUID.randomUUID();

        String email = "medico@clinicflow.com";

        Doctor doctor = criarMedico(email);
        when(doctor.getId()).thenReturn(doctorId);

        autenticarComoMedico(email);

        when(doctorRepository.findByIdWithLock(doctorId))
                .thenReturn(Optional.of(doctor));

        when(availabilityRepository.save(any(DoctorAvailability.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DoctorAvailabilityResponseDTO resultado =
                availabilityService.cadastrarDisponibilidade(
                        criarDTO(doctorId),
                        authentication
                );

        assertNotNull(resultado);
        assertEquals(doctorId, resultado.doctorId());

        verify(doctorRepository).findByIdWithLock(doctorId);
        verify(availabilityRepository)
                .save(any(DoctorAvailability.class));
    }

    @Test
    void naoDeveCadastrarDisponibilidadeParaOutroMedico() {

        UUID doctorId = UUID.randomUUID();

        Doctor doctor = criarMedico("outro@clinicflow.com");

        autenticarComoMedico("medico@clinicflow.com");

        when(doctorRepository.findByIdWithLock(doctorId))
                .thenReturn(Optional.of(doctor));

        assertThrows(
                ResponseStatusException.class,
                () -> availabilityService.cadastrarDisponibilidade(
                        criarDTO(doctorId),
                        authentication
                )
        );

        verify(availabilityRepository, never())
                .save(any(DoctorAvailability.class));
    }

    @Test
    void naoDeveCadastrarDisponibilidadeParaMedicoInexistente() {

        UUID doctorId = UUID.randomUUID();

        when(doctorRepository.findByIdWithLock(doctorId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> availabilityService.cadastrarDisponibilidade(
                        criarDTO(doctorId),
                        authentication
                )
        );

        verify(availabilityRepository, never())
                .save(any(DoctorAvailability.class));
    }

    @Test
    void naoDeveCadastrarDisponibilidadeParaMedicoInativo() {

        UUID doctorId = UUID.randomUUID();

        Doctor doctor = criarMedico("medico@clinicflow.com");

        when(doctor.isActive()).thenReturn(false);

        autenticarComoAdmin();

        when(doctorRepository.findByIdWithLock(doctorId))
                .thenReturn(Optional.of(doctor));

        assertThrows(
                ResponseStatusException.class,
                () -> availabilityService.cadastrarDisponibilidade(
                        criarDTO(doctorId),
                        authentication
                )
        );

        verify(availabilityRepository, never())
                .save(any(DoctorAvailability.class));
    }

    // ==============================
    // LISTAGEM
    // ==============================

    @Test
    void deveListarDisponibilidadesAtivas() {

        Doctor doctor = criarMedico("medico@clinicflow.com");

        DoctorAvailability availability =
                criarDisponibilidade(doctor);

        when(availabilityRepository.findAllByActiveTrue())
                .thenReturn(List.of(availability));

        List<DoctorAvailabilityResponseDTO> resultado =
                availabilityService.listarDisponibilidades();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(
                DayOfWeek.MONDAY,
                resultado.get(0).dayOfWeek()
        );

        verify(availabilityRepository).findAllByActiveTrue();
    }

    @Test
    void deveListarDisponibilidadesPorMedico() {

        UUID doctorId = UUID.randomUUID();

        Doctor doctor = criarMedico("medico@clinicflow.com");
        when(doctor.getId()).thenReturn(doctorId);

        DoctorAvailability availability =
                criarDisponibilidade(doctor);

        when(availabilityRepository.findAllByDoctorIdAndActiveTrue(doctorId))
                .thenReturn(List.of(availability));

        List<DoctorAvailabilityResponseDTO> resultado =
                availabilityService.listarDisponibilidadesPorMedico(
                        doctorId
                );

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(doctorId, resultado.get(0).doctorId());

        verify(availabilityRepository)
                .findAllByDoctorIdAndActiveTrue(doctorId);
    }

    // ==============================
    // DESATIVAÇÃO
    // ==============================

    @Test
    void deveDesativarDisponibilidadeComoAdmin() {

        UUID availabilityId = UUID.randomUUID();

        Doctor doctor = criarMedico("medico@clinicflow.com");

        DoctorAvailability availability =
                criarDisponibilidade(doctor);

        autenticarComoAdmin();

        when(availabilityRepository.findByIdAndActiveTrue(availabilityId))
                .thenReturn(Optional.of(availability));

        availabilityService.desativarDisponibilidade(
                availabilityId,
                authentication
        );

        verify(availability).desativar();
    }

    @Test
    void deveDesativarPropriaDisponibilidadeComoMedico() {

        UUID availabilityId = UUID.randomUUID();

        String email = "medico@clinicflow.com";

        Doctor doctor = criarMedico(email);

        DoctorAvailability availability =
                criarDisponibilidade(doctor);

        autenticarComoMedico(email);

        when(availabilityRepository.findByIdAndActiveTrue(availabilityId))
                .thenReturn(Optional.of(availability));

        availabilityService.desativarDisponibilidade(
                availabilityId,
                authentication
        );

        verify(availability).desativar();
    }

    @Test
    void naoDeveDesativarDisponibilidadeDeOutroMedico() {

        UUID availabilityId = UUID.randomUUID();

        Doctor doctor = criarMedico("outro@clinicflow.com");

        DoctorAvailability availability =
                criarDisponibilidade(doctor);

        autenticarComoMedico("medico@clinicflow.com");

        when(availabilityRepository.findByIdAndActiveTrue(availabilityId))
                .thenReturn(Optional.of(availability));

        assertThrows(
                ResponseStatusException.class,
                () -> availabilityService.desativarDisponibilidade(
                        availabilityId,
                        authentication
                )
        );

        verify(availability, never()).desativar();
    }

    @Test
    void naoDeveDesativarDisponibilidadeInexistente() {

        UUID availabilityId = UUID.randomUUID();

        when(availabilityRepository.findByIdAndActiveTrue(availabilityId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> availabilityService.desativarDisponibilidade(
                        availabilityId,
                        authentication
                )
        );

        verify(availabilityRepository)
                .findByIdAndActiveTrue(availabilityId);
    }
}
