package com.sipantau.sipantau_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sipantau.sipantau_api.entity.Siswa;
import com.sipantau.sipantau_api.entity.Tugas;
import com.sipantau.sipantau_api.exception.ResourceNotFoundException;
import com.sipantau.sipantau_api.repository.SiswaRepository;
import com.sipantau.sipantau_api.repository.TugasRepository;

@Service
public class TugasService {
    private final TugasRepository tugasRepository;
    private final SiswaRepository siswaRepository;

    public TugasService(TugasRepository tugasRepository,
                        SiswaRepository siswaRepository) {
        this.tugasRepository = tugasRepository;
        this.siswaRepository = siswaRepository;
    }

    public List<Tugas> getAllTugas() {
        return tugasRepository.findAll();
    }

    public List<Tugas> getTugasByGuru(String username) {
        return tugasRepository.findByGuru_User_Username(username);
    }

    public List<Tugas> getTugasByOrangTua(String username) {
        List<Siswa> siswaList = siswaRepository.findByOrangTua_User_Username(username);
        List<Integer> idKelas = siswaList.stream()
                .filter(s -> s.getKelas() != null)
                .map(s -> s.getKelas().getIdKelas())
                .distinct()
                .toList();
        if (idKelas.isEmpty()) {
            return List.of();
        }
        return tugasRepository.findByKelas_IdKelasIn(idKelas);
    }

    public boolean isTugasMilikGuru(Integer id, String username) {
        Tugas tugas = tugasRepository.findById(id).orElse(null);
        if (tugas == null
                || tugas.getGuru() == null
                || tugas.getGuru().getUser() == null) {
            return false;
        }
        return username.equals(tugas.getGuru().getUser().getUsername());
    }

    public boolean isTugasUntukAnak(Integer id, String username) {
        Tugas tugas = tugasRepository.findById(id).orElse(null);
        if (tugas == null || tugas.getKelas() == null) {
            return false;
        }
        List<Siswa> siswaList = siswaRepository.findByOrangTua_User_Username(username);
        return siswaList.stream().filter(s -> s.getKelas() != null)
                .anyMatch(s -> s.getKelas().getIdKelas().equals(tugas.getKelas().getIdKelas()));
    }

    public Tugas saveTugas(Tugas tugas) {
        return tugasRepository.save(tugas);
    }

    public Tugas getTugasById(Integer id) {
        return tugasRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Data Tugas dengan ID "
                    + id
                    + " tidak ditemukan"));
    }

    public void deleteTugas(Integer id) {
        if (!tugasRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                "Data Tugas dengan ID "
                + id
                + " tidak ditemukan");
        }
        tugasRepository.deleteById(id);
    }

    public Tugas updateTugas(Integer id, Tugas tugasBaru) {
        Tugas tugas = tugasRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Data Tugas dengan ID "
                    + id
                    + " tidak ditemukan"));

        tugas.setMapel(tugasBaru.getMapel());
        tugas.setKelas(tugasBaru.getKelas());
        tugas.setGuru(tugasBaru.getGuru());
        tugas.setJudulTugas(tugasBaru.getJudulTugas());
        tugas.setDeskripsi(tugasBaru.getDeskripsi());
        tugas.setDeadline(tugasBaru.getDeadline());

        return tugasRepository.save(tugas);
    }
}