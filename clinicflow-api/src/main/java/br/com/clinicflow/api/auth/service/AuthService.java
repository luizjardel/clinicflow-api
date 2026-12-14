
package br.com.clinicflow.api.auth.service;

import br.com.clinicflow.api.auth.dto.AuthRequestDTO;
import br.com.clinicflow.api.auth.dto.AuthResponseDTO;
import br.com.clinicflow.api.auth.security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponseDTO login(AuthRequestDTO request) {

        if (request == null
                || request.email() == null
                || request.email().isBlank()
                || request.password() == null
                || request.password().isBlank()) {

            throw new IllegalArgumentException(
                    "E-mail e senha são obrigatórios."
            );
        }

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.email().trim(),
                                request.password()
                        )
                );

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof UserDetails userDetails)) {
            throw new IllegalStateException(
                    "Não foi possível obter os dados do usuário autenticado."
            );
        }

        String token = jwtService.gerarToken(userDetails);

        return new AuthResponseDTO(
                token,
                "Bearer",
                jwtService.getExpirationSeconds()
        );
    }
}
