package com.sipantau.sipantau_api.util;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.sipantau.sipantau_api.entity.User;
import com.sipantau.sipantau_api.repository.UserRepository;

@Component
public class PasswordMigrationRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordMigrationRunner(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder) {
            this.userRepository = userRepository;
            this.passwordEncoder = passwordEncoder;
        }
    
    @Override
    public void run(String... args) throws Exception {

        System.out.println("=== PASSWORD MIGRATION START ===");

        for (User user : userRepository.findAll()) {
            String password = user.getPassword();
            if (!password.startsWith("$2")) {
                user.setPassword(passwordEncoder.encode(password));
                userRepository.save(user);

                System.out.println(
                    "Migrated user: "
                    + user.getUsername());
            }
        }

        System.out.println("=== PASSWORD MIGRATION FINISHED ===");
    }
}