package com.sipantau.sipantau_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/")
    public String home() {
        return "API SIPANTAU IS RUNNING";
    }

    @GetMapping("/api/test/admin")
    public String admin() {
        return "Halo Admin";
    }

    @GetMapping("/api/test/guru")
    public String guru() {
        return "Halo Guru";
    }

    @GetMapping("/api/test/ortu")
    public String ortu() {
        return "Halo Orang Tua Siswa";
    }
}