package com.sipantau.sipantau_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sipantau.sipantau_api.entity.OrangTua;
import com.sipantau.sipantau_api.repository.OrangTuaRepository;
import com.sipantau.sipantau_api.exception.ResourceNotFoundException;

@Service
public class OrangTuaService {
    private final OrangTuaRepository orangTuaRepository;

    public OrangTuaService(OrangTuaRepository orangTuaRepository) {
        this.orangTuaRepository = orangTuaRepository;
    }

    public List<OrangTua> getAllOrangTua() {
        return orangTuaRepository.findAll();
    }

    public OrangTua getOrangTuaByUsername(String username) {
        return orangTuaRepository.findByUser_Username(username).orElse(null);
    }

    public OrangTua saveOrangTua(OrangTua orangTua) {
        return orangTuaRepository.save(orangTua);
    }

    public OrangTua getOrangTuaById(Integer id) {
        return orangTuaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Orang Tua dengan ID " + id
                        + " tidak ditemukan"));
    }

    public void deleteOrangTua(Integer id) {
        if (!orangTuaRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Data Orang Tua dengan ID " + id
                    + " tidak ditemukan");
        }
        orangTuaRepository.deleteById(id);
    }

    public OrangTua updateOrangTua(Integer id, OrangTua ortuBaru) {
        OrangTua orangTua = orangTuaRepository.findById(id)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                "Data Orang Tua dengan ID " + id
                                + " tidak ditemukan"));

        orangTua.setUser(ortuBaru.getUser());
        orangTua.setNamaOrtu(ortuBaru.getNamaOrtu());
        orangTua.setAlamat(ortuBaru.getAlamat());
        orangTua.setNoHp(ortuBaru.getNoHp());

        return orangTuaRepository.save(orangTua);

    }
}