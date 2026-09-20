package com.sipantau.sipantau_api.config;

import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.sipantau.sipantau_api.security.JwtAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http

            // Menonaktifkan CSRF karena API menggunakan JWT
            .csrf(csrf -> csrf.disable())

            // Konfigurasi hak akses berdasarkan role
            .authorizeHttpRequests(auth -> auth

                // Endpoint yang tidak membutuhkan login
                .requestMatchers(
                    "/api/auth/**",
                    "/swagger-ui/**",
                    "/v3/api-docs/**"
                ).permitAll()

                // Endpoint pengujian role
                .requestMatchers("/api/test/admin")
                .hasRole("Admin")

                .requestMatchers("/api/test/guru")
                .hasRole("Guru")

                .requestMatchers("/api/test/ortu")
                .hasRole("OrangTua")

                // Ganti password sendiri
                .requestMatchers("/api/user/change-password")
                .authenticated()

                // User hanya untuk Admin
                .requestMatchers("/api/user/**")
                .hasRole("Admin")

                // Guru
                .requestMatchers("/api/guru/**")
                .hasAnyRole("Admin", "Guru")

                // OrangTua
                .requestMatchers("/api/ortu/**")
                .hasAnyRole("Admin", "OrangTua")

                // Siswa
                .requestMatchers("/api/siswa/**")
                .hasAnyRole("Admin", "Guru", "OrangTua")

                // Kelas
                .requestMatchers("/api/kelas/**")
                .hasAnyRole("Admin", "Guru")

                // Mata Pelajaran
                .requestMatchers("/api/mapel/**")
                .hasAnyRole("Admin", "Guru")

                // Guru Mata Pelajaran
                .requestMatchers("/api/gurumapel/**")
                .hasAnyRole("Admin", "Guru")

                // Jadwal
                .requestMatchers("/api/jadwal/**")
                .hasAnyRole("Admin", "Guru", "OrangTua")

                // Tugas, Nilai, Absensi, Perilaku
                .requestMatchers(
                    "/api/tugas/**",
                    "/api/nilai/**",
                    "/api/absensi/**",
                    "/api/perilaku/**"
                )
                .hasAnyRole("Admin", "Guru", "OrangTua")

                // Endpoint lainnya harus terautentikasi
                .anyRequest()
                .authenticated()
            )

            // JWT Filter dijalankan sebelum UsernamePasswordAuthenticationFilter
            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            )

            // Penanganan error autentikasi dan authorization
            .exceptionHandling(ex -> ex

                // 401 - Tidak terautentikasi / token bermasalah
                .authenticationEntryPoint(
                    (request, response, authException) -> {

                        response.setStatus(
                            HttpServletResponse.SC_UNAUTHORIZED
                        );

                        response.setContentType("application/json");

                        new ObjectMapper().writeValue(
                            response.getOutputStream(),
                            Map.of(
                                "status", 401,
                                "error", "Unauthorized",
                                "message",
                                "Token tidak valid atau sudah kadaluarsa"
                            )
                        );
                    }
                )

                // 403 - Sudah login tetapi tidak memiliki hak akses
                .accessDeniedHandler(
                    (request, response, accessDeniedException) -> {

                        response.setStatus(
                            HttpServletResponse.SC_FORBIDDEN
                        );

                        response.setContentType("application/json");

                        new ObjectMapper().writeValue(
                            response.getOutputStream(),
                            Map.of(
                                "status", 403,
                                "error", "Forbidden",
                                "message",
                                "Anda tidak berhak mengakses data ini"));
                    }
                )
            )

            // Menonaktifkan form login bawaan Spring Security
            .formLogin(form -> form.disable())

            // Menonaktifkan HTTP Basic Authentication
            .httpBasic(httpBasic -> httpBasic.disable());

        return http.build();
    }
}