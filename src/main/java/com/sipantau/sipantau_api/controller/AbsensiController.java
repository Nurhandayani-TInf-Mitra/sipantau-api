package com.sipantau.sipantau_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;

import com.sipantau.sipantau_api.entity.Absensi;
import com.sipantau.sipantau_api.service.AbsensiService;

@RestController
@RequestMapping("/api/absensi")
public class AbsensiController {
    
    private final AbsensiService absensiService;

    public AbsensiController(AbsensiService absensiService) {
        this.absensiService = absensiService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public List<Absensi> getAllAbsensi(Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return absensiService.getAllAbsensi();
        }
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {
            return absensiService.getAbsensiByGuru(authentication.getName());
        }
        return absensiService.getAbsensiByOrangTua(authentication.getName());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public Absensi createAbsensi(@RequestBody Absensi absensi) {
        return absensiService.saveAbsensi(absensi);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public Absensi getAbsensiById(@PathVariable Integer id,
                                    Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return absensiService.getAbsensiById(id);
        }
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {
            if (absensiService.isAbsensiMilikGuru(id, authentication.getName())) {
                return absensiService.getAbsensiById(id);
            }
            throw new AccessDeniedException(
                "Anda tidak berhak mengakses data ini");
        }
        if (absensiService.isAbsensiAnak(id, authentication.getName())) {
            return absensiService.getAbsensiById(id);
        }
        throw new AccessDeniedException(
            "Anda tidak berhak mengakses data ini");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public void deleteAbsensi(
            @PathVariable Integer id,
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            absensiService.deleteAbsensi(id);
            return;
        }

        if (absensiService.isAbsensiMilikGuru(id,
                authentication.getName())) {

            absensiService.deleteAbsensi(id);
            return;
        }

        throw new AccessDeniedException(
                "Anda tidak berhak menghapus data ini");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public Absensi updateAbsensi(
            @PathVariable Integer id,
            @RequestBody Absensi absensi,
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            return absensiService.updateAbsensi(id, absensi);
        }

        if (absensiService.isAbsensiMilikGuru(id,
                authentication.getName())) {

            return absensiService.updateAbsensi(id, absensi);
        }

        throw new AccessDeniedException(
                "Anda tidak berhak mengubah data ini");
    }
}