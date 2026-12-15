package com.sipantau.sipantau_api.service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.sipantau.sipantau_api.dto.MapelResponse;
import com.sipantau.sipantau_api.dto.NilaiTugasResponse;
import com.sipantau.sipantau_api.entity.Jadwal;
import com.sipantau.sipantau_api.entity.Nilai;
import com.sipantau.sipantau_api.entity.Siswa;
import com.sipantau.sipantau_api.entity.Tugas;
import com.sipantau.sipantau_api.repository.JadwalRepository;
import com.sipantau.sipantau_api.repository.NilaiRepository;
import com.sipantau.sipantau_api.repository.SiswaRepository;
import com.sipantau.sipantau_api.repository.TugasRepository;
import com.sipantau.sipantau_api.exception.ResourceNotFoundException;

@Service
public class NilaiService {

    private final NilaiRepository nilaiRepository;
    private final SiswaRepository siswaRepository;
    private final JadwalRepository jadwalRepository;
    private final TugasRepository tugasRepository;

    public NilaiService(
            NilaiRepository nilaiRepository,
            SiswaRepository siswaRepository,
            JadwalRepository jadwalRepository,
            TugasRepository tugasRepository) {

        this.nilaiRepository = nilaiRepository;
        this.siswaRepository = siswaRepository;
        this.jadwalRepository = jadwalRepository;
        this.tugasRepository = tugasRepository;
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

    private Siswa getSiswaMilikOrangTua(String nis, String username) {
        Siswa siswa = siswaRepository.findById(nis)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Siswa dengan NIS " + nis + " tidak ditemukan"));

        if (siswa.getOrangTua() == null
                || siswa.getOrangTua().getUser() == null
                || !username.equals(
                        siswa.getOrangTua().getUser().getUsername())) {
            throw new AccessDeniedException(
                    "Anda tidak berhak mengakses data siswa ini");
        }

        return siswa;
    }

    private Siswa getSiswaByNis(String nis) {
        return siswaRepository.findById(nis)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Siswa dengan NIS " + nis + " tidak ditemukan"));
    }

    public List<MapelResponse> getMapelSiswa(
        String nis,
        String username,
        String role) {

    Siswa siswa;

    if ("OrangTua".equals(role)) {
        siswa = getSiswaMilikOrangTua(nis, username);
    } else {
        siswa = getSiswaByNis(nis);
    }

    if (siswa.getKelas() == null) {
        return List.of();
    }

    Integer idKelas = siswa.getKelas().getIdKelas();

    List<Jadwal> jadwalList;

    if ("Guru".equals(role)) {
        // Guru hanya melihat mapel yang diampunya di kelas siswa.
        jadwalList = jadwalRepository
                .findByGuru_User_Username(username)
                .stream()
                .filter(jadwal -> jadwal.getKelas() != null
                        && jadwal.getKelas().getIdKelas().equals(idKelas))
                .toList();

    } else {
        // Admin dan OrangTua melihat seluruh mapel pada kelas siswa.
        jadwalList = jadwalRepository
                .findByKelas_IdKelas(idKelas);
    }

    Map<Integer, MapelResponse> mapelUnik = new LinkedHashMap<>();

    for (Jadwal jadwal : jadwalList) {
        if (jadwal.getMapel() != null) {
            Integer idMapel = jadwal.getMapel().getIdMapel();

            mapelUnik.putIfAbsent(
                    idMapel,
                    new MapelResponse(
                            idMapel,
                            jadwal.getMapel().getNamaMapel()));
        }
    }

    return mapelUnik.values().stream()
            .sorted(Comparator.comparing(
                    MapelResponse::getNamaMapel,
                    Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
            .toList();
}

    public List<NilaiTugasResponse> getTugasNilaiSiswa(
        Integer idMapel,
        String nis,
        String username,
        String role) {

    Siswa siswa;

    if ("OrangTua".equals(role)) {
        siswa = getSiswaMilikOrangTua(nis, username);
    } else {
        siswa = getSiswaByNis(nis);
    }

    if (siswa.getKelas() == null) {
        return List.of();
    }

    Integer idKelas = siswa.getKelas().getIdKelas();

    List<Jadwal> jadwalList;

    if ("Guru".equals(role)) {
        // Ambil jadwal guru yang sedang login.
        jadwalList = jadwalRepository
                .findByGuru_User_Username(username)
                .stream()
                .filter(jadwal -> jadwal.getKelas() != null
                        && jadwal.getKelas().getIdKelas().equals(idKelas)
                        && jadwal.getMapel() != null
                        && jadwal.getMapel().getIdMapel().equals(idMapel))
                .toList();

    } else {
        // Admin dan OrangTua menggunakan jadwal seluruh kelas.
        jadwalList = jadwalRepository
                .findByKelas_IdKelas(idKelas)
                .stream()
                .filter(jadwal -> jadwal.getMapel() != null
                        && jadwal.getMapel().getIdMapel().equals(idMapel))
                .toList();
    }

    if (jadwalList.isEmpty()) {
        throw new ResourceNotFoundException(
                "Mata pelajaran tidak ditemukan pada kelas siswa");
    }

    List<Tugas> tugasList = tugasRepository
            .findByKelas_IdKelasAndMapel_IdMapel(
                    idKelas,
                    idMapel);

    // Guru hanya melihat tugas yang dibuat oleh dirinya sendiri.
    if ("Guru".equals(role)) {
        tugasList = tugasList.stream()
                .filter(tugas -> tugas.getGuru() != null
                        && tugas.getGuru().getUser() != null
                        && username.equals(
                                tugas.getGuru().getUser().getUsername()))
                .toList();
    }

    // Ambil nilai milik siswa yang sedang dipilih.
    List<Nilai> nilaiList = nilaiRepository.findBySiswa_Nis(nis);

    Map<Integer, Integer> nilaiPerTugas = new LinkedHashMap<>();

    for (Nilai nilai : nilaiList) {
        if (nilai.getTugas() != null
                && nilai.getNilai() != null) {
            nilaiPerTugas.put(
                    nilai.getTugas().getIdTugas(),
                    nilai.getNilai());
        }
    }

    return tugasList.stream()
            .sorted(Comparator.comparing(
                    Tugas::getDeadline,
                    Comparator.nullsLast(Comparator.naturalOrder())))
            .map(tugas -> new NilaiTugasResponse(
                    tugas.getIdTugas(),
                    tugas.getJudulTugas(),
                    tugas.getDeskripsi(),
                    tugas.getDeadline(),
                    nilaiPerTugas.get(tugas.getIdTugas())))
            .toList();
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
                nilai.getTugas().getGuru().getUser().getUsername());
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
                nilai.getSiswa().getOrangTua().getUser().getUsername());
    }

    public Nilai saveNilai(Nilai nilai) {
        return nilaiRepository.save(nilai);
    }

    public Nilai getNilaiById(Integer id) {
        return nilaiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Nilai dengan ID " + id + " tidak ditemukan"));
    }

    public void deleteNilai(Integer id) {
        if (!nilaiRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Data Nilai dengan ID " + id + " tidak ditemukan");
        }

        nilaiRepository.deleteById(id);
    }

    public Nilai updateNilai(Integer id, Nilai nilaiBaru) {
        Nilai nilai = nilaiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Nilai dengan ID " + id + " tidak ditemukan"));

        nilai.setTugas(nilaiBaru.getTugas());
        nilai.setSiswa(nilaiBaru.getSiswa());
        nilai.setNilai(nilaiBaru.getNilai());

        return nilaiRepository.save(nilai);
    }
}
