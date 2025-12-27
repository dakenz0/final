package com.example.demo.config;

import com.example.demo.entity.Role;
import com.example.demo.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/departments/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/doctors/**").permitAll()

                        .requestMatchers("/api/admin/**").hasRole(Role.ADMIN.name())
                        .requestMatchers(HttpMethod.POST, "/api/departments").hasRole(Role.ADMIN.name())
                        .requestMatchers(HttpMethod.PUT, "/api/departments/**").hasRole(Role.ADMIN.name())
                        .requestMatchers(HttpMethod.DELETE, "/api/departments/**").hasRole(Role.ADMIN.name())
                        .requestMatchers("/api/users/**").hasRole(Role.ADMIN.name())

                        .requestMatchers("/api/doctor/**").hasRole(Role.DOCTOR.name())
                        .requestMatchers(HttpMethod.POST, "/api/schedule-slots").hasRole(Role.DOCTOR.name())
                        .requestMatchers(HttpMethod.PUT, "/api/schedule-slots/**").hasRole(Role.DOCTOR.name())
                        .requestMatchers(HttpMethod.DELETE, "/api/schedule-slots/**").hasRole(Role.DOCTOR.name())
                        .requestMatchers("/api/medical-records/**").hasRole(Role.DOCTOR.name())
                        .requestMatchers(HttpMethod.POST, "/api/appointments/complete/**").hasRole(Role.DOCTOR.name())

                        .requestMatchers("/api/patient/**").hasRole(Role.PATIENT.name())
                        .requestMatchers(HttpMethod.POST, "/api/appointments/book").hasRole(Role.PATIENT.name())
                        .requestMatchers(HttpMethod.POST, "/api/appointments/cancel/**").hasRole(Role.PATIENT.name())

                        .requestMatchers(HttpMethod.GET, "/api/schedule-slots/free/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/appointments/my").authenticated()

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}