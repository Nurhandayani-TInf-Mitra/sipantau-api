package com.sipantau.sipantau_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.sipantau.sipantau_api.entity.Jadwal;
import com.sipantau.sipantau_api.service.JadwalService;

@RestController
@RequestMapping("/api/jadwal")
public class JadwalController {
    
    private final JadwalService jadwalService;

    public JadwalController(JadwalService jadwalService) {
        this.jadwalService = jadwalService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public List<Jadwal> getAllJadwal(Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return jadwalService.getAllJadwal();
        }
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {
            return jadwalService.getJadwalByGuru(authentication.getName());
        }
        return jadwalService.getJadwalByOrangTua(authentication.getName());
    }

    @PostMapping
    @PreAuthorize("hasRole('Admin')")
    public Jadwal createJadwal(@RequestBody Jadwal jadwal) {
        return jadwalService.saveJadwal(jadwal);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public Jadwal getJadwalById(@PathVariable Integer id,
                                Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return jadwalService.getJadwalById(id);
        }
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {
            if (jadwalService.isJadwalMilikGuru(id, authentication.getName())) {
                return jadwalService.getJadwalById(id);
            }
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Anda tidak berhak mengakses data ini");
        }
        if (jadwalService.isJadwalUntukAnak(id, authentication.getName())) {
            return jadwalService.getJadwalById(id);
        }
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Anda tidak berhak mengakses data ini");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public void deleteJadwal(@PathVariable Integer id) {
        jadwalService.deleteJadwal(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public Jadwal updateJadwal(
            @PathVariable Integer id,
            @RequestBody Jadwal jadwal) {

        return jadwalService.updateJadwal(id, jadwal);
    }
}