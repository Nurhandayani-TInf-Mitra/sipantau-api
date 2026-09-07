package com.sipantau.sipantau_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sipantau.sipantau_api.entity.Kelas;
import com.sipantau.sipantau_api.repository.KelasRepository;
import com.sipantau.sipantau_api.exception.ResourceNotFoundException;

@Service
public class KelasService {

    private final KelasRepository kelasRepository;

    public KelasService(KelasRepository kelasRepository) {
        this.kelasRepository = kelasRepository;
    }

    public List<Kelas> getAllKelas() {
        return kelasRepository.findAll();
    }

    public Kelas saveKelas(Kelas kelas) {
        return kelasRepository.save(kelas);
    }

    public Kelas getKelasById(Integer id) {
        return kelasRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Kelas dengan ID "
                        + id
                        + " tidak ditemukan"));
    }

    public void deleteKelas(Integer id) {

        if (!kelasRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Data Kelas dengan ID "
                    + id
                    + " tidak ditemukan");
        }

        kelasRepository.deleteById(id);
    }

    public Kelas updateKelas(Integer id, Kelas kelasBaru) {

        Kelas kelas = kelasRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Kelas dengan ID "
                        + id
                        + " tidak ditemukan"));

        kelas.setNamaKelas(kelasBaru.getNamaKelas());

        return kelasRepository.save(kelas);
    }
}