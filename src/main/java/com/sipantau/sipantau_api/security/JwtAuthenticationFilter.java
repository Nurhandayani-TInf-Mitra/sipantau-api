package com.sipantau.sipantau_api.security;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger =
            LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            CustomUserDetailsService userDetailsService) {

        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // Jika tidak ada Authorization header atau bukan Bearer Token,
        // lanjutkan request tanpa autentikasi.
        if (authHeader == null
                || !authHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {

            // Mengambil username dari JWT
            String username = jwtService.extractUsername(token);

            // Mengambil data user dari database
            UserDetails userDetails =
                    userDetailsService.loadUserByUsername(username);

            // Memastikan token valid dan belum kadaluarsa
            if (jwtService.isTokenValid(
                    token,
                    userDetails.getUsername())) {

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities());

                // Menyimpan user yang sudah terautentikasi
                // ke dalam SecurityContext
                SecurityContextHolder.getContext()
                        .setAuthentication(authToken);
            }

        } catch (Exception e) {

            logger.error(
                "Gagal memvalidasi JWT pada endpoint {}: {}",
                request.getRequestURI(),
                e.getMessage(),
                e
            );

            SecurityContextHolder.clearContext();
        }

        // Lanjutkan request ke proses Spring Security berikutnya.
        filterChain.doFilter(request, response);
    }
}