package com.uasz.gestion_encadrement_service.config;

import com.uasz.gestion_encadrement_service.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;

import java.util.List;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                .csrf(AbstractHttpConfigurer::disable)

                .cors(cors -> cors.configurationSource(request -> {

                    CorsConfiguration config =
                            new CorsConfiguration();

                    config.setAllowedOrigins(List.of(
                            "http://localhost:5173",
                            "http://localhost:5174",
                            "http://localhost:5175",
                            "http://127.0.0.1:5173",
                            "http://127.0.0.1:5174",
                            "http://127.0.0.1:5175"
                    ));

                    config.setAllowedMethods(List.of(
                            "GET",
                            "POST",
                            "PUT",
                            "PATCH",
                            "DELETE",
                            "OPTIONS"
                    ));

                    config.setAllowedHeaders(List.of("*"));

                    config.setExposedHeaders(List.of(
                            "Authorization"
                    ));

                    config.setAllowCredentials(true);

                    return config;
                }))

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.OPTIONS,
                                "/**"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/encadrements/auto-principal/**"
                        )
                        .hasRole("ADMINISTRATEUR")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/encadrements/secondaire"
                        )
                        .hasRole("ADMINISTRATEUR")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/encadrements/*/terminer"
                        )
                        .hasRole("ADMINISTRATEUR")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/encadrements/*/suspendre"
                        )
                        .hasRole("ADMINISTRATEUR")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/encadrements/*/reprendre"
                        )
                        .hasRole("ADMINISTRATEUR")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/encadrements/*"
                        )
                        .hasRole("ADMINISTRATEUR")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/encadrements/**"
                        )
                        .hasAnyRole(
                                "ADMINISTRATEUR",
                                "ENSEIGNANT",
                                "ETUDIANT"
                        )

                        .anyRequest().authenticated()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}