package com.sipantau.sipantau_api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.sipantau.sipantau_api.entity.User;
import com.sipantau.sipantau_api.repository.UserRepository;
import com.sipantau.sipantau_api.exception.ResourceNotFoundException;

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
}