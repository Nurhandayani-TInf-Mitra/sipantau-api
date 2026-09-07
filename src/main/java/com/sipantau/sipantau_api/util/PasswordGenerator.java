package com.sipantau.sipantau_api.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        System.out.println(encoder.encode("admin123"));
        System.out.println(encoder.encode("guru123"));
        System.out.println(encoder.encode("ortu123"));
    }
}