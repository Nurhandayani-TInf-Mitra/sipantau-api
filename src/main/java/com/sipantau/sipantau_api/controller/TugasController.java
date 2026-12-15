package com.sipantau.sipantau_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;

import com.sipantau.sipantau_api.entity.Tugas;
import com.sipantau.sipantau_api.service.TugasService;

@RestController
@RequestMapping("/api/tugas")
public class TugasController {

    private final TugasService tugasService;

    public TugasController(TugasService tugasService) {
        this.tugasService = tugasService;
    }

    // ==========================================
    // MENAMPILKAN SELURUH TUGAS
    // ==========================================

    @GetMapping
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public List<Tugas> getAllTugas(Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            return tugasService.getAllTugas();
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {

            return tugasService.getTugasByGuru(authentication.getName());
        }

        return tugasService.getTugasByOrangTua(authentication.getName());
    }

    // ==========================================
    // MENAMBAHKAN TUGAS
    // ==========================================

    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public Tugas createTugas(
            @RequestBody Tugas tugas,
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            return tugasService.saveTugas(tugas);
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {

            return tugasService.saveTugasByGuru(
                    tugas,
                    authentication.getName());
        }

        throw new AccessDeniedException(
                "Anda tidak berhak menambahkan data tugas");
    }

    // ==========================================
    // MELIHAT DETAIL TUGAS
    // ==========================================

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public Tugas getTugasById(
            @PathVariable Integer id,
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            return tugasService.getTugasById(id);
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {

            if (tugasService.isTugasMilikGuru(
                    id,
                    authentication.getName())) {

                return tugasService.getTugasById(id);
            }

            throw new AccessDeniedException(
                    "Anda tidak berhak mengakses data ini");
        }

        if (tugasService.isTugasUntukAnak(
                id,
                authentication.getName())) {

            return tugasService.getTugasById(id);
        }

        throw new AccessDeniedException(
                "Anda tidak berhak mengakses data ini");
    }

    // ==========================================
    // MENGUBAH TUGAS
    // ==========================================

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public Tugas updateTugas(
            @PathVariable Integer id,
            @RequestBody Tugas tugas,
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            return tugasService.updateTugas(id, tugas);
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {

            return tugasService.updateTugasByGuru(
                    id,
                    tugas,
                    authentication.getName());
        }

        throw new AccessDeniedException(
                "Anda tidak berhak mengubah data ini");
    }

    // ==========================================
    // MENGHAPUS TUGAS
    // ==========================================

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public void deleteTugas(
            @PathVariable Integer id,
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            tugasService.deleteTugas(id);
            return;
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {

            tugasService.deleteTugasByGuru(
                    id,
                    authentication.getName());

            return;
        }

        throw new AccessDeniedException(
                "Anda tidak berhak menghapus data ini");
    }
}