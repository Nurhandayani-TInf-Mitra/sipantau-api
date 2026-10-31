package com.sipantau.sipantau_api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;

import com.sipantau.sipantau_api.entity.User;
import com.sipantau.sipantau_api.repository.UserRepository;
import com.sipantau.sipantau_api.exception.ResourceNotFoundException;
import com.sipantau.sipantau_api.exception.BadRequestException;
import com.sipantau.sipantau_api.dto.ChangePasswordRequest;
import com.sipantau.sipantau_api.dto.ResetPasswordRequest;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllUser() {
        return userRepository.findAll();
    }

    public User saveUser(User user) {

        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        return userRepository.save(user);
    }

    public User getUserById(Integer id) {

        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data User dengan ID "
                        + id
                        + " tidak ditemukan"));
    }

    public void deleteUser(Integer id) {

        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Data User dengan ID "
                    + id
                    + " tidak ditemukan");
        }

        userRepository.deleteById(id);
    }

    public User updateUser(
            Integer id,
            User userBaru) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data User dengan ID "
                        + id
                        + " tidak ditemukan"));

        user.setUsername(userBaru.getUsername());

        if (userBaru.getPassword() != null
                && !userBaru.getPassword().isBlank()) {

            user.setPassword(
                    passwordEncoder.encode(
                            userBaru.getPassword()
                    )
            );
        }

        user.setRole(userBaru.getRole());

        return userRepository.save(user);
    }

    public void changePassword(ChangePasswordRequest request) {

        String username = SecurityContextHolder
                .getContext().getAuthentication().getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data User dengan username"
                        + username
                        + "tidak ditemukan"));

        if (request.getPasswordLama() == null
                || request.getPasswordLama().isBlank()) {

            throw new BadRequestException(
                    "Password lama wajib diisi");
        }
        
        if (request.getPasswordLama() == null
                || request.getPasswordLama().isBlank()) {

            throw new BadRequestException(
                    "Password baru wajib diisi");
        }

        if (request.getPasswordBaru().length() < 6) {

            throw new BadRequestException(
                "Password baru minimal 6 karakter");
        }

        if (!passwordEncoder.matches(
                request.getPasswordLama(),
                user.getPassword())) {

            throw new BadRequestException(
                    "Password lama tidak sesuai");
        }

        if (request.getPasswordLama()
                .equals(request.getPasswordBaru())) {
            
            throw new BadRequestException(
                "Password baru tidak boleh sama dengan password lama");
        }

        user.setPassword(
                passwordEncoder.encode(
                    request.getPasswordBaru()
                )
        );

        userRepository.save(user);
    }

    public void resetPassword(
            Integer id,
            ResetPasswordRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data User dengan ID "
                        + id
                        + " tidak ditemukan"));

        if (request.getPasswordBaru() == null
                || request.getPasswordBaru().isBlank()) {
            throw new BadRequestException(
                    "Password baru wajib diisi");
        }

        if (request.getPasswordBaru().length() < 6) {

            throw new BadRequestException(
                    "Password baru minimal 6 karakter");
        }

        user.setPassword(
                passwordEncoder.encode(
                        request.getPasswordBaru()
                )
        );

        userRepository.save(user);
    }
}