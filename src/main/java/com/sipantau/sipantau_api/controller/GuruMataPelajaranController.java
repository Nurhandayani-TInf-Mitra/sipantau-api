package com.sipantau.sipantau_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;

import com.sipantau.sipantau_api.entity.GuruMataPelajaran;
import com.sipantau.sipantau_api.service.GuruMataPelajaranService;

@RestController
@RequestMapping("/api/gurumapel")
public class GuruMataPelajaranController {
    
    private final GuruMataPelajaranService guruMataPelajaranService;

    public GuruMataPelajaranController(GuruMataPelajaranService guruMataPelajaranService) {
        this.guruMataPelajaranService = guruMataPelajaranService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public List<GuruMataPelajaran> getAllGuruMapel(Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return guruMataPelajaranService.getAllGuruMapel();
        }
        return guruMataPelajaranService.getGuruMapelByUsername(
                                            authentication.getName());
    }

    @PostMapping
    @PreAuthorize("hasRole('Admin')")
    public GuruMataPelajaran createGuruMapel(@RequestBody GuruMataPelajaran guruMapel) {
        return guruMataPelajaranService.saveGuruMapel(guruMapel);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public GuruMataPelajaran getGuruMapelById(@PathVariable Integer id,
                                                Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return guruMataPelajaranService.getGuruMapelById(id);
        }
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {
            if (guruMataPelajaranService.isGuruPemilikData(id, authentication.getName())) {
                return guruMataPelajaranService.getGuruMapelById(id);
            }
            throw new AccessDeniedException(
                    "Anda tidak berhak mengakses data ini");
        }
        throw new AccessDeniedException(
                    "Anda tidak berhak mengakses data ini");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public void deleteGuruMapel(@PathVariable Integer id) {
        guruMataPelajaranService.deleteGuruMapel(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public GuruMataPelajaran updateGuruMapel(
            @PathVariable Integer id,
            @RequestBody GuruMataPelajaran guruMapel) {

        return guruMataPelajaranService.updateGuruMapel(id, guruMapel);
    }
}