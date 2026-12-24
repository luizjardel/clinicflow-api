
package br.com.clinicflow.api.config;

import br.com.clinicflow.api.auth.security.JwtAuthenticationFilter;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of(
                        "http://localhost:5173",
                        "https://clinicflow-web.devluizjardel.workers.dev"
                )
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        configuration.setAllowCredentials(false);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            CorsConfigurationSource corsConfigurationSource
    ) throws Exception {

        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                (request, response, authException) ->
                                        response.sendError(
                                                HttpServletResponse.SC_UNAUTHORIZED,
                                                "Não autenticado"
                                        )
                        )
                        .accessDeniedHandler(
                                (request, response, accessDeniedException) ->
                                        response.sendError(
                                                HttpServletResponse.SC_FORBIDDEN,
                                                "Acesso negado"
                                        )
                        )
                )
                .authorizeHttpRequests(auth -> auth

                        // TRATAMENTO DE ERROS
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()

                        // REQUISIÇÕES CORS (PREFLIGHT)
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // AUTENTICAÇÃO
                        .requestMatchers("/auth/**").permitAll()

                        // SWAGGER
                        .requestMatchers(
                                "/swagger",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/api-docs/**"
                        ).permitAll()

                        // PACIENTES
                        .requestMatchers(HttpMethod.POST, "/pacientes")
                        .permitAll()

                        .requestMatchers(HttpMethod.GET, "/pacientes/**")
                        .hasAnyRole("ADMIN", "RECEPTIONIST", "DOCTOR")

                        .requestMatchers(HttpMethod.PUT, "/pacientes/**")
                        .hasAnyRole("ADMIN", "RECEPTIONIST")

                        .requestMatchers(HttpMethod.PATCH, "/pacientes/*/reativar")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/pacientes/**")
                        .hasAnyRole("ADMIN", "RECEPTIONIST")

                        .requestMatchers(HttpMethod.DELETE, "/pacientes/**")
                        .hasRole("ADMIN")

                        // ESPECIALIDADES
                        .requestMatchers(HttpMethod.GET, "/especialidades/**")
                        .permitAll()

                        .requestMatchers(HttpMethod.POST, "/especialidades")
                        .hasAnyRole("ADMIN", "RECEPTIONIST")

                        .requestMatchers(HttpMethod.DELETE, "/especialidades/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/especialidades/**")
                        .hasRole("ADMIN")

                        // MÉDICOS
                        .requestMatchers(HttpMethod.GET, "/medicos/**")
                        .permitAll()

                        .requestMatchers(HttpMethod.POST, "/medicos")
                        .hasAnyRole("ADMIN", "RECEPTIONIST")

                        .requestMatchers(HttpMethod.DELETE, "/medicos/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/medicos/**")
                        .hasRole("ADMIN")

                        // RECEPCIONISTAS
                        .requestMatchers(
                                HttpMethod.GET,
                                "/recepcionistas",
                                "/recepcionistas/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/recepcionistas")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.DELETE, "/recepcionistas/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/recepcionistas/**")
                        .hasRole("ADMIN")

                        // DISPONIBILIDADES
                        .requestMatchers(
                                HttpMethod.GET,
                                "/medicos/*/disponibilidades"
                        ).permitAll()

                        .requestMatchers(HttpMethod.POST, "/disponibilidades")
                        .hasAnyRole("ADMIN", "DOCTOR")

                        .requestMatchers(HttpMethod.DELETE, "/disponibilidades/**")
                        .hasAnyRole("ADMIN", "DOCTOR")

                        // AGENDAMENTOS
                        .requestMatchers(HttpMethod.POST, "/agendamentos")
                        .hasAnyRole("ADMIN", "RECEPTIONIST", "DOCTOR", "PATIENT")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/agendamentos/*/confirmar",
                                "/agendamentos/*/cancelar"
                        ).hasAnyRole("ADMIN", "RECEPTIONIST", "DOCTOR", "PATIENT")

                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/agendamentos/*/concluir"
                        ).hasAnyRole("ADMIN", "RECEPTIONIST", "DOCTOR")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/agendamentos/paciente/**"
                        ).hasAnyRole("ADMIN", "RECEPTIONIST", "PATIENT")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/agendamentos/medico/**"
                        ).hasAnyRole("ADMIN", "RECEPTIONIST", "DOCTOR")

                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )
                .build();
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(
            JwtAuthenticationFilter filter
    ) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                new FilterRegistrationBean<>(filter);

        registration.setEnabled(false);

        return registration;
    }
}
