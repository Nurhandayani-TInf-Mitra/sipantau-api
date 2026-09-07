package com.sipantau.sipantau_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sipantau.sipantau_api.entity.Guru;
import com.sipantau.sipantau_api.repository.GuruRepository;
import com.sipantau.sipantau_api.exception.ResourceNotFoundException;

@Service
public class GuruService {
    private final GuruRepository guruRepository;

    public GuruService(GuruRepository guruRepository) {
        this.guruRepository = guruRepository;
    }

    public List<Guru> getAllGuru() {
        return guruRepository.findAll();
    }

    public Guru getGuruByUsername(String username) {
        return guruRepository.findByUser_Username(username).orElse(null);
    }

    public Guru saveGuru(Guru guru) {
        return guruRepository.save(guru);
    }

    public Guru getGuruById(Integer id) {
        return guruRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Data Guru dengan ID "  + id +  " tidak ditemukan"
                ));
    }

    public void deleteGuru(Integer id) {
        if (!guruRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                "Data Guru dengan ID " + id + " tidak ditemukan" );
        }

        guruRepository.deleteById(id);
    }

    public Guru updateGuru(Integer id, Guru guruBaru) {
        Guru guru = guruRepository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Guru dengan ID " + id + " tidak ditemukan" ));

        guru.setUser(guruBaru.getUser());
        guru.setNamaGuru(guruBaru.getNamaGuru());
        guru.setNip(guruBaru.getNip());
        guru.setAlamat(guruBaru.getAlamat());
        guru.setNoHp(guruBaru.getNoHp());
        
        return guruRepository.save(guru);
    }
}