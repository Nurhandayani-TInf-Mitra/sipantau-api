package com.sipantau.sipantau_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import com.sipantau.sipantau_api.entity.MataPelajaran;
import com.sipantau.sipantau_api.service.MataPelajaranService;

@RestController
@RequestMapping("/api/mapel")
public class MataPelajaranController {
    
    private final MataPelajaranService mataPelajaranService;

    public MataPelajaranController(MataPelajaranService mataPelajaranService) {
        this.mataPelajaranService = mataPelajaranService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public List<MataPelajaran> getAllMapel() {
        return mataPelajaranService.getAllMapel();
    }

    @PostMapping
    @PreAuthorize("hasRole('Admin')")
    public MataPelajaran createMapel(@RequestBody MataPelajaran mapel) {
        return mataPelajaranService.saveMapel(mapel);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public MataPelajaran getMapelById(@PathVariable Integer id) {
        return mataPelajaranService.getMapelById(id);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public void deleteMapel(@PathVariable Integer id) {
        mataPelajaranService.deleteMapel(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public MataPelajaran updateMapel(
            @PathVariable Integer id,
            @RequestBody MataPelajaran mapel) {

        return mataPelajaranService.updateMapel(id, mapel);
    }
}