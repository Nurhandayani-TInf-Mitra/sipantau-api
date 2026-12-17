package com.sipantau.sipantau_api.ai.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sipantau.sipantau_api.ai.dto.AiHasilAnalisisDto;
import com.sipantau.sipantau_api.ai.service.AiAnalisisService;
import com.sipantau.sipantau_api.service.SiswaService;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiAnalisisService aiAnalisisService;
    private final SiswaService siswaService;

    public AiController(
            AiAnalisisService aiAnalisisService,
            SiswaService siswaService) {

        this.aiAnalisisService = aiAnalisisService;
        this.siswaService = siswaService;
    }

    @GetMapping("/analisis/{nis}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public AiHasilAnalisisDto analisisSiswa(
            @PathVariable String nis,
            Authentication authentication) {

        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"));

        boolean orangTua = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_OrangTua"));

        boolean guru = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"));

        // Admin dapat menganalisis semua siswa.
        if (admin) {
            return aiAnalisisService.analisisSiswa(nis);
        }

        // OrangTua hanya dapat menganalisis anaknya sendiri.
        if (orangTua && siswaService.isAnakOrangTua(
                nis, authentication.getName())) {

            return aiAnalisisService.analisisSiswa(nis);
        }

        // Guru hanya dapat menganalisis siswa yang diajarnya.
        if (guru && siswaService.isSiswaDiajarGuru(
                nis, authentication.getName())) {

            return aiAnalisisService.analisisSiswa(nis);
        }

        throw new AccessDeniedException(
                "Anda tidak berhak mengakses analisis siswa ini");
    }
}
