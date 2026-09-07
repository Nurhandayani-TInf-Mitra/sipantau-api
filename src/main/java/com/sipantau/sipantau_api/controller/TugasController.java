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

    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public Tugas createTugas(@RequestBody Tugas tugas) {
        return tugasService.saveTugas(tugas);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public Tugas getTugasById(@PathVariable Integer id,
                                Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return tugasService.getTugasById(id);
        }
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {
            if (tugasService.isTugasMilikGuru(id, authentication.getName())) {
                return tugasService.getTugasById(id);
            }
            throw new AccessDeniedException(
                "Anda tidak berhak mengakses data ini");
        }
        if (tugasService.isTugasUntukAnak(id, authentication.getName())) {
            return tugasService.getTugasById(id);
        }
        throw new AccessDeniedException(
                "Anda tidak berhak mengakses data ini");
    }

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

        if (tugasService.isTugasMilikGuru(id, authentication.getName())) {

            tugasService.deleteTugas(id);
            return;
        }

        throw new AccessDeniedException(
            "Anda tidak berhak menghapus data ini");
    }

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

        if (tugasService.isTugasMilikGuru(id, authentication.getName())) {
            return tugasService.updateTugas(id, tugas);
        }

        throw new AccessDeniedException(
                "Anda tidak berhak mengubah data ini");
    }
}