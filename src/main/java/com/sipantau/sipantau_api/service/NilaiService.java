package com.sipantau.sipantau_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sipantau.sipantau_api.entity.Nilai;
import com.sipantau.sipantau_api.repository.NilaiRepository;
import com.sipantau.sipantau_api.exception.ResourceNotFoundException;

@Service
public class NilaiService {

    private final NilaiRepository nilaiRepository;

    public NilaiService(NilaiRepository nilaiRepository) {
        this.nilaiRepository = nilaiRepository;
    }

    public List<Nilai> getAllNilai() {
        return nilaiRepository.findAll();
    }

    public List<Nilai> getNilaiByGuru(String username) {
        return nilaiRepository.findByTugas_Guru_User_Username(username);
    }

    public List<Nilai> getNilaiByOrangTua(String username) {
        return nilaiRepository.findBySiswa_OrangTua_User_Username(username);
    }

    public boolean isNilaiMilikGuru(Integer id, String username) {
        Nilai nilai = nilaiRepository.findById(id).orElse(null);

        if (nilai == null
                || nilai.getTugas() == null
                || nilai.getTugas().getGuru() == null
                || nilai.getTugas().getGuru().getUser() == null) {
            return false;
        }

        return username.equals(
                nilai.getTugas()
                        .getGuru()
                        .getUser()
                        .getUsername());
    }

    public boolean isNilaiAnak(Integer id, String username) {
        Nilai nilai = nilaiRepository.findById(id).orElse(null);

        if (nilai == null
                || nilai.getSiswa() == null
                || nilai.getSiswa().getOrangTua() == null
                || nilai.getSiswa().getOrangTua().getUser() == null) {
            return false;
        }

        return username.equals(
                nilai.getSiswa()
                        .getOrangTua()
                        .getUser()
                        .getUsername());
    }

    public Nilai saveNilai(Nilai nilai) {
        return nilaiRepository.save(nilai);
    }

    public Nilai getNilaiById(Integer id) {
        return nilaiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Nilai dengan ID "
                        + id
                        + " tidak ditemukan"));
    }

    public void deleteNilai(Integer id) {
        if (!nilaiRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Data Nilai dengan ID "
                    + id
                    + " tidak ditemukan");
        }

        nilaiRepository.deleteById(id);
    }

    public Nilai updateNilai(Integer id, Nilai nilaiBaru) {
        Nilai nilai = nilaiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Nilai dengan ID "
                        + id
                        + " tidak ditemukan"));

        nilai.setTugas(nilaiBaru.getTugas());
        nilai.setSiswa(nilaiBaru.getSiswa());
        nilai.setNilai(nilaiBaru.getNilai());

        return nilaiRepository.save(nilai);
    }
}