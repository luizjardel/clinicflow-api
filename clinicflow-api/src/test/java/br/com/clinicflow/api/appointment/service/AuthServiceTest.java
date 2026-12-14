
package br.com.clinicflow.api.auth.service;

import br.com.clinicflow.api.auth.dto.AuthRequestDTO;
import br.com.clinicflow.api.auth.dto.AuthResponseDTO;
import br.com.clinicflow.api.auth.security.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        userDetails = User.builder()
                .username("paciente@email.com")
                .password("senhaCriptografada")
                .authorities(List.of(
                        new SimpleGrantedAuthority("ROLE_PATIENT")
                ))
                .build();
    }

    @Test
    void deveRealizarLoginComSucesso() {

        AuthRequestDTO request = new AuthRequestDTO(
                "paciente@email.com",
                "Senha123"
        );

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenReturn(authentication);

        when(authentication.getPrincipal()).thenReturn(userDetails);

        when(jwtService.gerarToken(userDetails))
                .thenReturn("token-jwt-teste");

        when(jwtService.getExpirationSeconds())
                .thenReturn(3600L);

        AuthResponseDTO response = authService.login(request);

        assertNotNull(response);
        assertEquals("token-jwt-teste", response.accessToken());
        assertEquals("Bearer", response.tokenType());
        assertEquals(3600L, response.expiresIn());

        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ));

        verify(jwtService).gerarToken(userDetails);
    }

    @Test
    void deveRejeitarRequisicaoNula() {

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(null)
        );

        verifyNoInteractions(authenticationManager, jwtService);
    }

    @Test
    void deveRejeitarEmailVazio() {

        AuthRequestDTO request = new AuthRequestDTO(
                " ",
                "Senha123"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(request)
        );

        verifyNoInteractions(authenticationManager, jwtService);
    }

    @Test
    void deveRejeitarSenhaVazia() {

        AuthRequestDTO request = new AuthRequestDTO(
                "paciente@email.com",
                " "
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(request)
        );

        verifyNoInteractions(authenticationManager, jwtService);
    }

    @Test
    void deveRejeitarPrincipalInvalido() {

        AuthRequestDTO request = new AuthRequestDTO(
                "paciente@email.com",
                "Senha123"
        );

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenReturn(authentication);

        when(authentication.getPrincipal()).thenReturn("principal-invalido");

        assertThrows(
                IllegalStateException.class,
                () -> authService.login(request)
        );

        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ));

        verifyNoInteractions(jwtService);
    }
}
