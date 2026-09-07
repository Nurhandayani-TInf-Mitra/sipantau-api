package com.sipantau.sipantau_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sipantau.sipantau_api.entity.Jadwal;
import com.sipantau.sipantau_api.entity.Siswa;
import com.sipantau.sipantau_api.repository.JadwalRepository;
import com.sipantau.sipantau_api.repository.SiswaRepository;
import com.sipantau.sipantau_api.exception.ResourceNotFoundException;

@Service
public class JadwalService {
    private final JadwalRepository jadwalRepository;
    private final SiswaRepository siswaRepository;

    public JadwalService(JadwalRepository jadwalRepository,
                            SiswaRepository siswaRepository) {
        this.jadwalRepository = jadwalRepository;
        this.siswaRepository = siswaRepository;
    }

    public List<Jadwal> getAllJadwal() {
        return jadwalRepository.findAll();
    }

    public List<Jadwal> getJadwalByGuru(String username) {
        return jadwalRepository.findByGuru_User_Username(username);
    }

    public List<Jadwal> getJadwalByOrangTua(String username) {
        List<Siswa> siswaList = siswaRepository
                                .findByOrangTua_User_Username(username);
        List<Integer> idKelas = siswaList.stream()
                                        .filter(s -> s.getKelas() != null)
                                        .map(s -> s.getKelas().getIdKelas())
                                        .distinct()
                                        .toList();
        if (idKelas.isEmpty()) {
            return List.of();
        }

        return jadwalRepository.findByKelas_IdKelasIn(idKelas);
    }

    public boolean isJadwalMilikGuru(Integer id, String username) {
        Jadwal jadwal = jadwalRepository.findById(id).orElse(null);
        if (jadwal == null || jadwal.getGuru() == null
                || jadwal.getGuru().getUser() == null) {
            return false;
        }
        return username.equals(jadwal.getGuru().getUser().getUsername());
    }

    public boolean isJadwalUntukAnak(Integer id, String username) {
        Jadwal jadwal = jadwalRepository.findById(id).orElse(null);
        if (jadwal == null || jadwal.getKelas() == null) {
            return false;
        }
        List<Siswa> siswaList = siswaRepository
                                .findByOrangTua_User_Username(username);
        return siswaList.stream()
                .filter(s -> s.getKelas() != null)
                .anyMatch(s -> s.getKelas()
                            .getIdKelas()
                            .equals(jadwal.getKelas().getIdKelas()));
    }

    public Jadwal saveJadwal(Jadwal jadwal) {
        return jadwalRepository.save(jadwal);
    }

    public Jadwal getJadwalById(Integer id) {
        return jadwalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Data Jadwal dengan ID "
                    + id
                    + " tidak ditemukan"));
    }

    public void deleteJadwal(Integer id) {
        if (!jadwalRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                "Data Jadwal dengan ID "
                + id
                + " tidak ditemukan");
        }
        jadwalRepository.deleteById(id);
    }

    public Jadwal updateJadwal(Integer id, Jadwal jadwalBaru) {
        Jadwal jadwal = jadwalRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(
                            "Data Jadwal dengan ID "
                            + id
                            + " tidak ditemukan"));

        jadwal.setMapel(jadwalBaru.getMapel());
        jadwal.setGuru(jadwalBaru.getGuru());
        jadwal.setKelas(jadwalBaru.getKelas());
        jadwal.setHari(jadwalBaru.getHari());
        jadwal.setJam(jadwalBaru.getJam());

        return jadwalRepository.save(jadwal);
    }
}