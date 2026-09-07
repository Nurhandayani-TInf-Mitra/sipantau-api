package com.sipantau.sipantau_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;

import com.sipantau.sipantau_api.entity.Perilaku;
import com.sipantau.sipantau_api.entity.Guru;
import com.sipantau.sipantau_api.service.PerilakuService;
import com.sipantau.sipantau_api.service.GuruService;

@RestController
@RequestMapping("/api/perilaku")
public class PerilakuController {

    private final PerilakuService perilakuService;
    private final GuruService guruService;

    public PerilakuController(
            PerilakuService perilakuService,
            GuruService guruService) {

        this.perilakuService = perilakuService;
        this.guruService = guruService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public List<Perilaku> getAllPerilaku(
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            return perilakuService.getAllPerilaku();
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {

            return perilakuService.getPerilakuByGuru(
                    authentication.getName());
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_OrangTua"))) {

            return perilakuService.getPerilakuByOrangTua(
                    authentication.getName());
        }

        throw new AccessDeniedException(
                "Anda tidak berhak mengakses data ini");
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru', 'OrangTua')")
    public Perilaku getPerilakuById(
            @PathVariable Integer id,
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            return perilakuService.getPerilakuById(id);
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {

            if (perilakuService.isPerilakuMilikGuru(
                    id,
                    authentication.getName())) {

                return perilakuService.getPerilakuById(id);
            }

            throw new AccessDeniedException(
                    "Anda tidak berhak mengakses data ini");
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_OrangTua"))) {

            if (perilakuService.isPerilakuAnak(
                    id,
                    authentication.getName())) {

                return perilakuService.getPerilakuById(id);
            }

            throw new AccessDeniedException(
                    "Anda tidak berhak mengakses data ini");
        }

        throw new AccessDeniedException(
                "Anda tidak berhak mengakses data ini");
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public Perilaku createPerilaku(
            @RequestBody Perilaku perilaku,
            Authentication authentication) {

        // ADMIN → dapat membuat perilaku untuk guru mana saja
        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            return perilakuService.savePerilaku(perilaku);
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {

            Guru guruLogin = guruService.getGuruByUsername(
                    authentication.getName());

            if (guruLogin == null) {
                throw new AccessDeniedException(
                        "Data Guru tidak ditemukan");
            }

            perilaku.setGuru(guruLogin);

            return perilakuService.savePerilaku(perilaku);
        }

        throw new AccessDeniedException(
                "Anda tidak berhak membuat data ini");
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public Perilaku updatePerilaku(
            @PathVariable Integer id,
            @RequestBody Perilaku perilaku,
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            return perilakuService.updatePerilaku(id, perilaku);
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {

            if (perilakuService.isPerilakuMilikGuru(
                    id,
                    authentication.getName())) {

                return perilakuService.updatePerilakuByGuru(
                        id,
                        perilaku);
            }

            throw new AccessDeniedException(
                    "Anda tidak berhak mengubah data ini");
        }

        throw new AccessDeniedException(
                "Anda tidak berhak mengubah data ini");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin', 'Guru')")
    public void deletePerilaku(
            @PathVariable Integer id,
            Authentication authentication) {

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Admin"))) {

            perilakuService.deletePerilaku(id);
            return;
        }

        if (authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_Guru"))) {

            if (perilakuService.isPerilakuMilikGuru(
                    id,
                    authentication.getName())) {

                perilakuService.deletePerilaku(id);
                return;
            }

            throw new AccessDeniedException(
                    "Anda tidak berhak menghapus data ini");
        }

        throw new AccessDeniedException(
                "Anda tidak berhak menghapus data ini");
    }
}