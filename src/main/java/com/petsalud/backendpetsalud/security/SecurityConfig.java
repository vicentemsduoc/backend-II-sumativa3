package com.petsalud.backendpetsalud.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter, AuthenticationProvider authenticationProvider) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.authenticationProvider = authenticationProvider;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/auth/**",
                                "/api/usuarios/registro",
                                "/h2-console/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/swagger-resources/**",
                                "/webjars/**")
                        .permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/citas/**").hasAnyRole("CLIENTE", "ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/citas/**/estado").hasAnyRole("VETERINARIO", "ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/citas/**")
                        .hasAnyRole("CLIENTE", "VETERINARIO", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/citas/**").hasAnyRole("CLIENTE", "VETERINARIO", "ADMIN")

                        .requestMatchers("/api/expedientes/**").hasAnyRole("VETERINARIO", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/expedientes/**")
                        .hasAnyRole("CLIENTE", "VETERINARIO", "ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/productos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/productos/**")
                        .hasAnyRole("CLIENTE", "VETERINARIO", "ADMIN")

                        .requestMatchers("/api/ventas/**").hasAnyRole("CLIENTE", "ADMIN")
                        .requestMatchers("/api/mascotas/**").hasAnyRole("CLIENTE", "VETERINARIO", "ADMIN")
                        .requestMatchers("/api/recompensas/**").hasAnyRole("CLIENTE", "ADMIN")
                        .requestMatchers("/api/notificaciones/**").hasAnyRole("CLIENTE", "VETERINARIO", "ADMIN")

                        .anyRequest().authenticated())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}