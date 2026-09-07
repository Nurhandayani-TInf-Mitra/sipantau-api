package com.sipantau.sipantau_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import com.sipantau.sipantau_api.entity.Kelas;
import com.sipantau.sipantau_api.service.KelasService;

@RestController
@RequestMapping("/api/kelas")
public class KelasController {
    
    private final KelasService kelasService;

    public KelasController(KelasService kelasService) {
        this.kelasService = kelasService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Admin','Guru')")
    public List<Kelas> getAllKelas() {
        return kelasService.getAllKelas();
    }

    @PostMapping
    @PreAuthorize("hasRole('Admin')")
    public Kelas createKelas(@RequestBody Kelas kelas) {
        return kelasService.saveKelas(kelas);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin','Guru')")
    public Kelas getKelasById(@PathVariable Integer id) {
        return kelasService.getKelasById(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public void deleteKelas(@PathVariable Integer id) {
        kelasService.deleteKelas(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public Kelas updateKelas(
            @PathVariable Integer id,
            @RequestBody Kelas kelas) {

        return kelasService.updateKelas(id, kelas);
    }
}