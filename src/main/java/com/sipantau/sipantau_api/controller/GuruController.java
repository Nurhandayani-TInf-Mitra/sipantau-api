package com.sipantau.sipantau_api.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.AccessDeniedException;

import com.sipantau.sipantau_api.entity.Guru;
import com.sipantau.sipantau_api.service.GuruService;

@RestController
@RequestMapping("/api/guru")
public class GuruController {
    
    private final GuruService guruService;

    public GuruController(GuruService guruService) {
        this.guruService = guruService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public List<Guru> getAllGuru(Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            return guruService.getAllGuru();
            }

        Guru guru = guruService.getGuruByUsername(authentication.getName());

        if (guru == null) {
            return List.of();
        }

        return List.of(guru);
    }

    @PostMapping
    @PreAuthorize("hasRole('Admin')")
    public Guru createGuru(@RequestBody Guru guru) {
        return guruService.saveGuru(guru);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public Guru getGuruById(@PathVariable Integer id,
                            Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            
            return guruService.getGuruById(id);
        }

        Guru guru = guruService.getGuruByUsername(authentication.getName());

        if (guru != null && guru.getIdGuru().equals(id)) {
            return guru;
        }

        throw new AccessDeniedException(
                    "Anda tidak berhak mengakses data ini");        
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public void deleteGuru(@PathVariable Integer id) {
        guruService.deleteGuru(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public Guru updateGuru(
            @PathVariable Integer id,
            @RequestBody Guru guru) {

        return guruService.updateGuru(id, guru);
    }
}