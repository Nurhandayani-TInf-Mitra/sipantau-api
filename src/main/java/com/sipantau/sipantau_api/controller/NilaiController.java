package com.sipantau.sipantau_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;

import com.sipantau.sipantau_api.entity.Nilai;
import com.sipantau.sipantau_api.service.NilaiService;
import com.sipantau.sipantau_api.dto.MapelResponse;
import com.sipantau.sipantau_api.dto.NilaiTugasResponse;

@RestController
@RequestMapping("/api/nilai")
public class NilaiController {
    
    private final NilaiService nilaiService;

    public NilaiController(NilaiService nilaiService) {
        this.nilaiService = nilaiService;
    }

    @GetMapping("/mapel/{nis}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public List<MapelResponse> getMapelSiswa(
            @PathVariable String nis,
            Authentication authentication) {

        String role = getRole(authentication);

        return nilaiService.getMapelSiswa(
            nis,
            authentication.getName(),
            role);
    }

    @GetMapping("/mapel/{idMapel}/siswa/{nis}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public List<NilaiTugasResponse> getTugasNilaiSiswa(
            @PathVariable Integer idMapel,
            @PathVariable String nis,
            Authentication authentication) {

        String role = getRole(authentication);

        return nilaiService.getTugasNilaiSiswa(
            idMapel,
            nis,
            authentication.getName(),
            role);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public List<Nilai> getAllNilai(Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return nilaiService.getAllNilai();
        }
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {
            return nilaiService.getNilaiByGuru(authentication.getName());
        }
        return nilaiService.getNilaiByOrangTua(authentication.getName());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public Nilai createNilai(@RequestBody Nilai nilai) {
        return nilaiService.saveNilai(nilai);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public Nilai getNilaiById(@PathVariable Integer id, Authentication authentication) {
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            return nilaiService.getNilaiById(id);
        }
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {
            if (nilaiService.isNilaiMilikGuru(id, authentication.getName())) {
                return nilaiService.getNilaiById(id);
            }
            throw new AccessDeniedException(
            "Anda tidak berhak mengakses data ini");
        }
        if (nilaiService.isNilaiAnak(id, authentication.getName())) {
            return nilaiService.getNilaiById(id);
        }
        throw new AccessDeniedException(
            "Anda tidak berhak mengakses data ini");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public void deleteNilai(
            @PathVariable Integer id,
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            nilaiService.deleteNilai(id);
            return;
        }
    
        if (nilaiService.isNilaiMilikGuru(id, authentication.getName())) {
            nilaiService.deleteNilai(id);
            return;
        }

        throw new AccessDeniedException(
                "Anda tidak berhak menghapus data ini");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public Nilai updateNilai(
            @PathVariable Integer id,
            @RequestBody Nilai nilai,
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            return nilaiService.updateNilai(id, nilai);
        }

        if (nilaiService.isNilaiMilikGuru(id, authentication.getName())) {
            return nilaiService.updateNilai(id, nilai);
        }

        throw new AccessDeniedException(
                "Anda tidak berhak mengubah data ini");
    }

    private String getRole(Authentication authentication) {
        return authentication.getAuthorities()
            .stream()
            .map(authority -> authority.getAuthority())
            .filter(authority -> authority.startsWith("ROLE_"))
            .map(authority -> authority.substring(5))
            .findFirst()
            .orElse("");
    }
}