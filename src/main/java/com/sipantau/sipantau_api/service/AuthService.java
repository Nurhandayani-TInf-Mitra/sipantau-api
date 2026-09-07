package com.sipantau.sipantau_api.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sipantau.sipantau_api.dto.LoginRequest;
import com.sipantau.sipantau_api.dto.LoginResponse;
import com.sipantau.sipantau_api.entity.User;
import com.sipantau.sipantau_api.repository.UserRepository;
import com.sipantau.sipantau_api.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService) {

            this.userRepository = userRepository;
            this.passwordEncoder = passwordEncoder;
            this.jwtService = jwtService;
        }

    public LoginResponse login(LoginRequest request) {

        Optional<User> optionalUser = userRepository.findByUsername(
            request.getUsername());

        if (optionalUser.isEmpty()) {
            return null;            
        }

        User user = optionalUser.get();

        boolean cocok = passwordEncoder.matches(
            request.getPassword(),
            user.getPassword());

        if (!cocok) {
            return null;
        }

        String token = jwtService.generateToken(
                            user.getUsername(),
                            user.getRole().name());

        LoginResponse response = new LoginResponse();

        response.setIdUser(user.getIdUser());
        response.setUsername(user.getUsername());
        response.setRole(user.getRole().name());
        response.setMessage("Login berhasil");
        response.setToken(token);

        return response;
    }
}