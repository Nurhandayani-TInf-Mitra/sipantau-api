package com.sipantau.sipantau_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;

import com.sipantau.sipantau_api.entity.OrangTua;
import com.sipantau.sipantau_api.service.OrangTuaService;

@RestController
@RequestMapping("/api/ortu")
public class OrangTuaController {
    
    private final OrangTuaService orangTuaService;

    public OrangTuaController(OrangTuaService orangTuaService) {
        this.orangTuaService = orangTuaService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Admin', 'OrangTua')")
    public List<OrangTua> getAllOrangTua(Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            
            return orangTuaService.getAllOrangTua();
        }

        OrangTua orangTua = orangTuaService.getOrangTuaByUsername(authentication.getName());

        if (orangTua == null) {
            return List.of();
        }

        return List.of(orangTua);
    }

    @PostMapping
    @PreAuthorize("hasRole('Admin')")
    public OrangTua createOrangTua(@RequestBody OrangTua orangTua) {
        return orangTuaService.saveOrangTua(orangTua);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'OrangTua')")
    public OrangTua getOrangTuaById(@PathVariable Integer id,
                                    Authentication authentication) {
        
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {
            
            return orangTuaService.getOrangTuaById(id);
        }

        OrangTua orangTua = orangTuaService.getOrangTuaByUsername(authentication.getName());

        if (orangTua != null && orangTua.getIdOrtu().equals(id)) {
            return orangTua;
        }

        throw new AccessDeniedException(
                    "Anda tidak berhak mengakses data ini");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public void deleteOrangTua(@PathVariable Integer id) {
        orangTuaService.deleteOrangTua(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public OrangTua updateOrangTua(
            @PathVariable Integer id,
            @RequestBody OrangTua orangTua) {

        return orangTuaService.updateOrangTua(id, orangTua);
    }
}