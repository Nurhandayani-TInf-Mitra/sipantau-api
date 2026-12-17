package com.sipantau.sipantau_api.ai.controller;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.sipantau.sipantau_api.ai.controller.AiController;
import com.sipantau.sipantau_api.ai.service.AiAnalisisService;
import com.sipantau.sipantau_api.service.SiswaService;

class AiControllerTest {

    @Test
    void guruTidakDapatMengaksesSiswaYangTidakDiajar() {

        // Mock service dan authentication.
        AiAnalisisService aiAnalisisService =
                mock(AiAnalisisService.class);

        SiswaService siswaService =
                mock(SiswaService.class);

        Authentication authentication =
                mock(Authentication.class);

        AiController controller = new AiController(
                aiAnalisisService,
                siswaService
        );

        String nis = "2026001";
        String username = "guru_test";

        // Simulasikan akun dengan role Guru.
        GrantedAuthority authority =
                () -> "ROLE_Guru";

        doReturn(List.of(
                new SimpleGrantedAuthority("ROLE_Guru")
        )).when(authentication).getAuthorities();

        when(authentication.getName())
                .thenReturn(username);

        // Guru tidak mengajar siswa tersebut.
        when(siswaService.isSiswaDiajarGuru(nis, username))
                .thenReturn(false);

        // Akses harus ditolak.
        assertThrows(
                AccessDeniedException.class,
                () -> controller.analisisSiswa(nis, authentication)
        );

        // Pastikan analisis tidak dijalankan.
        verify(aiAnalisisService, never())
                .analisisSiswa(nis);
    }
}
