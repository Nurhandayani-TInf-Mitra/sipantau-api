package com.sipantau.sipantau_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sipantau.sipantau_api.entity.Siswa;
import com.sipantau.sipantau_api.entity.Jadwal;
import com.sipantau.sipantau_api.repository.SiswaRepository;
import com.sipantau.sipantau_api.repository.JadwalRepository;
import com.sipantau.sipantau_api.exception.ResourceNotFoundException;

@Service
public class SiswaService
 {
    private final SiswaRepository siswaRepository;
    private final JadwalRepository jadwalRepository;

    public SiswaService(SiswaRepository siswaRepository,
                        JadwalRepository jadwalRepository) {

        this.siswaRepository = siswaRepository;
        this.jadwalRepository = jadwalRepository;
    }

    public List<Siswa> getAllSiswa() {
        return siswaRepository.findAll();
    }

    public List<Siswa> getSiswaByUsernameOrtu(String username) {
        return siswaRepository.findByOrangTua_User_Username(username);
    }

    public List<Siswa> getSiswaByGuru(String username) {
        List<Jadwal> jadwalGuru =
                jadwalRepository.findByGuru_User_Username(username);
        List<Integer> idKelas =
                jadwalGuru.stream()
                        .map(j -> j.getKelas().getIdKelas())
                        .distinct()
                        .toList();
        return siswaRepository.findByKelas_IdKelasIn(idKelas);
    }

    public boolean isAnakOrangTua(String nis, String username) {
        Siswa siswa = siswaRepository.findById(nis).orElse(null);
        if (siswa == null) {
            return false;
        }
        return siswa.getOrangTua() != null
                && siswa.getOrangTua().getUser() != null
                && username.equals(siswa.getOrangTua().getUser().getUsername());
    }

    public boolean isSiswaDiajarGuru(String nis, String username) {
        Siswa siswa = siswaRepository.findById(nis).orElse(null);
        if (siswa == null || siswa.getKelas() == null) {
            return false;
        }
        List<Jadwal> jadwalGuru =
                jadwalRepository.findByGuru_User_Username(username);
        return jadwalGuru.stream()
                .anyMatch(j -> j.getKelas() != null
                            && j.getKelas().getIdKelas()
                                .equals(siswa.getKelas().getIdKelas()));
    }

    public Siswa saveSiswa(Siswa siswa) {
        return siswaRepository.save(siswa);
    }

    public Siswa getSiswaByNis(String nis) {
        return siswaRepository.findById(nis)
            .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Siswa dengan NIS "
                        + nis
                        + " tidak ditemukan"));
    }

    public void deleteSiswa(String nis) {
        if (!siswaRepository.existsById(nis)) {
            throw new ResourceNotFoundException(
                    "Data Siswa dengan NIS "
                    + nis
                    + " tidak ditemukan");
        }
        siswaRepository.deleteById(nis);
    }

    public Siswa updateSiswa(String nis, Siswa siswaBaru) {
        Siswa siswa = siswaRepository.findById(nis)
                        .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Siswa dengan NIS "
                        + nis
                        + " tidak ditemukan"));

        siswa.setNamaSiswa(siswaBaru.getNamaSiswa());
        siswa.setNisn(siswaBaru.getNisn());
        siswa.setKelas(siswaBaru.getKelas());
        siswa.setOrangTua(siswaBaru.getOrangTua());
        
        return siswaRepository.save(siswa);
    }
}