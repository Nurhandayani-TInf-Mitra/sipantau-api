package com.sipantau.sipantau_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sipantau.sipantau_api.entity.MataPelajaran;
import com.sipantau.sipantau_api.repository.MataPelajaranRepository;
import com.sipantau.sipantau_api.exception.ResourceNotFoundException;

@Service
public class MataPelajaranService {

    private final MataPelajaranRepository mataPelajaranRepository;

    public MataPelajaranService(
            MataPelajaranRepository mataPelajaranRepository) {

        this.mataPelajaranRepository = mataPelajaranRepository;
    }

    public List<MataPelajaran> getAllMapel() {
        return mataPelajaranRepository.findAll();
    }

    public MataPelajaran saveMapel(MataPelajaran mapel) {
        return mataPelajaranRepository.save(mapel);
    }

    public MataPelajaran getMapelById(Integer id) {

        return mataPelajaranRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Mata Pelajaran dengan ID "
                        + id
                        + " tidak ditemukan"));
    }

    public void deleteMapel(Integer id) {

        if (!mataPelajaranRepository.existsById(id)) {

            throw new ResourceNotFoundException(
                    "Data Mata Pelajaran dengan ID "
                    + id
                    + " tidak ditemukan");
        }

        mataPelajaranRepository.deleteById(id);
    }

    public MataPelajaran updateMapel(
            Integer id,
            MataPelajaran mapelBaru) {

        MataPelajaran mapel =
                mataPelajaranRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Mata Pelajaran dengan ID "
                        + id
                        + " tidak ditemukan"));

        mapel.setNamaMapel(mapelBaru.getNamaMapel());

        return mataPelajaranRepository.save(mapel);
    }
}