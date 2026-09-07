package com.sipantau.sipantau_api.controller;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.sipantau.sipantau_api.entity.Siswa;
import com.sipantau.sipantau_api.service.SiswaService;

@RestController
@RequestMapping("/api/siswa")
public class SiswaController {

    private final SiswaService siswaService;

    public SiswaController(SiswaService siswaService) {
        this.siswaService = siswaService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public List<Siswa> getAllSiswa(
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            return siswaService.getAllSiswa();
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_OrangTua"))) {

            return siswaService.getSiswaByUsernameOrtu(
                    authentication.getName());
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {

            return siswaService.getSiswaByGuru(
                    authentication.getName());
        }

        throw new AccessDeniedException(
                "Anda tidak berhak mengakses data siswa");
    }

    @PostMapping
    @PreAuthorize("hasRole('Admin')")
    public Siswa createSiswa(
            @RequestBody Siswa siswa) {

        return siswaService.saveSiswa(siswa);
    }

    @GetMapping("/{nis}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public Siswa getSiswaByNis(
            @PathVariable String nis,
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            return siswaService.getSiswaByNis(nis);
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_OrangTua"))) {

            if (siswaService.isAnakOrangTua(
                    nis,
                    authentication.getName())) {

                return siswaService.getSiswaByNis(nis);
            }

            throw new AccessDeniedException(
                    "Anda tidak berhak mengakses data siswa ini");
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {

            if (siswaService.isSiswaDiajarGuru(
                    nis,
                    authentication.getName())) {

                return siswaService.getSiswaByNis(nis);
            }

            throw new AccessDeniedException(
                    "Anda tidak berhak mengakses data siswa ini");
        }

        throw new AccessDeniedException(
                "Anda tidak berhak mengakses data siswa ini");
    }

    @DeleteMapping("/{nis}")
    @PreAuthorize("hasRole('Admin')")
    public void deleteSiswa(
            @PathVariable String nis) {

        siswaService.deleteSiswa(nis);
    }

    @PutMapping("/{nis}")
    @PreAuthorize("hasRole('Admin')")
    public Siswa updateSiswa(
            @PathVariable String nis,
            @RequestBody Siswa siswa) {

        return siswaService.updateSiswa(nis, siswa);
    }
}