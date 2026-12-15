package com.sipantau.sipantau_api.service;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

import com.sipantau.sipantau_api.entity.Siswa;
import com.sipantau.sipantau_api.entity.Tugas;
import com.sipantau.sipantau_api.entity.Guru;
import com.sipantau.sipantau_api.entity.Jadwal;

import com.sipantau.sipantau_api.exception.ResourceNotFoundException;
import com.sipantau.sipantau_api.exception.BadRequestException;

import com.sipantau.sipantau_api.repository.SiswaRepository;
import com.sipantau.sipantau_api.repository.TugasRepository;
import com.sipantau.sipantau_api.repository.GuruRepository;
import com.sipantau.sipantau_api.repository.JadwalRepository;

@Service
public class TugasService {

    private final TugasRepository tugasRepository;
    private final SiswaRepository siswaRepository;
    private final GuruRepository guruRepository;
    private final JadwalRepository jadwalRepository;

    public TugasService(
            TugasRepository tugasRepository,
            SiswaRepository siswaRepository,
            GuruRepository guruRepository,
            JadwalRepository jadwalRepository) {

        this.tugasRepository = tugasRepository;
        this.siswaRepository = siswaRepository;
        this.guruRepository = guruRepository;
        this.jadwalRepository = jadwalRepository;
    }

    // ==========================================
    // MENAMPILKAN DATA TUGAS
    // ==========================================

    // Untuk Admin
    public List<Tugas> getAllTugas() {
        return tugasRepository.findAll();
    }

    // Untuk Guru
    public List<Tugas> getTugasByGuru(String username) {
        return tugasRepository.findByGuru_User_Username(username);
    }

    // Untuk Orang Tua
    public List<Tugas> getTugasByOrangTua(String username) {

        List<Siswa> siswaList =
                siswaRepository.findByOrangTua_User_Username(username);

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

    // ==========================================
    // PEMERIKSAAN KEPEMILIKAN TUGAS
    // ==========================================

    public boolean isTugasMilikGuru(Integer id, String username) {

        Tugas tugas = tugasRepository.findById(id).orElse(null);

        return tugas != null
                && tugas.getGuru() != null
                && tugas.getGuru().getUser() != null
                && username.equals(
                        tugas.getGuru().getUser().getUsername());
    }

    // ==========================================
    // PEMERIKSAAN AKSES ORANG TUA
    // ==========================================

    public boolean isTugasUntukAnak(Integer id, String username) {

        Tugas tugas = tugasRepository.findById(id).orElse(null);

        if (tugas == null || tugas.getKelas() == null) {
            return false;
        }

        List<Siswa> siswaList =
                siswaRepository.findByOrangTua_User_Username(username);

        return siswaList.stream()
                .filter(s -> s.getKelas() != null)
                .anyMatch(s -> Objects.equals(
                        s.getKelas().getIdKelas(),
                        tugas.getKelas().getIdKelas()));
    }

    // ==========================================
    // MENAMBAHKAN TUGAS
    // ==========================================

    // Untuk Admin
    @Transactional
    public Tugas saveTugas(Tugas tugas) {
        return tugasRepository.save(tugas);
    }

    // Untuk Guru
    @Transactional
    public Tugas saveTugasByGuru(
            Tugas tugas,
            String username) {

        // Ambil identitas Guru berdasarkan akun yang login.
        Guru guru = guruRepository.findByUser_Username(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Guru tidak ditemukan"));

        // Pastikan kelas dan mata pelajaran sesuai jadwal Guru.
        validasiKombinasiKelasMapel(
                tugas.getKelas() != null
                        ? tugas.getKelas().getIdKelas()
                        : null,
                tugas.getMapel() != null
                        ? tugas.getMapel().getIdMapel()
                        : null,
                username);

        // Pemilik tugas ditentukan oleh akun yang login.
        // Identitas Guru dari request tidak digunakan.
        tugas.setGuru(guru);

        return tugasRepository.save(tugas);
    }

    // ==========================================
    // MELIHAT DETAIL TUGAS
    // ==========================================

    public Tugas getTugasById(Integer id) {

        return tugasRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Tugas dengan ID "
                                + id
                                + " tidak ditemukan"));
    }

    // ==========================================
    // MENGHAPUS TUGAS
    // ==========================================

    // Untuk Admin
    @Transactional
    public void deleteTugas(Integer id) {

        Tugas tugas = getTugasById(id);

        tugasRepository.delete(tugas);
    }

    // Untuk Guru
    @Transactional
    public void deleteTugasByGuru(
            Integer id,
            String username) {

        // Ambil tugas dari database.
        Tugas tugas = getTugasById(id);

        // Pastikan tugas memang milik Guru yang login.
        if (tugas.getGuru() == null
                || tugas.getGuru().getUser() == null
                || !username.equals(
                        tugas.getGuru().getUser().getUsername())) {

            throw new AccessDeniedException(
                    "Anda tidak berhak menghapus tugas milik Guru lain");
        }

        tugasRepository.delete(tugas);
    }

    // ==========================================
    // MENGUBAH TUGAS
    // ==========================================

    // Untuk Admin
    @Transactional
    public Tugas updateTugas(
            Integer id,
            Tugas tugasBaru) {

        Tugas tugas = getTugasById(id);

        tugas.setMapel(tugasBaru.getMapel());
        tugas.setKelas(tugasBaru.getKelas());
        tugas.setGuru(tugasBaru.getGuru());
        tugas.setJudulTugas(tugasBaru.getJudulTugas());
        tugas.setDeskripsi(tugasBaru.getDeskripsi());
        tugas.setDeadline(tugasBaru.getDeadline());

        return tugasRepository.save(tugas);
    }

    // Untuk Guru
    @Transactional
    public Tugas updateTugasByGuru(
            Integer id,
            Tugas tugasBaru,
            String username) {

        // Ambil data tugas yang tersimpan di database.
        Tugas tugas = getTugasById(id);

        // Pastikan tugas memang milik Guru yang login.
        if (tugas.getGuru() == null
                || tugas.getGuru().getUser() == null
                || !username.equals(
                        tugas.getGuru().getUser().getUsername())) {

            throw new AccessDeniedException(
                    "Anda tidak berhak mengubah tugas milik Guru lain");
        }

        // Pastikan kelas dan mata pelajaran sesuai jadwal Guru.
        validasiKombinasiKelasMapel(
                tugasBaru.getKelas() != null
                        ? tugasBaru.getKelas().getIdKelas()
                        : null,
                tugasBaru.getMapel() != null
                        ? tugasBaru.getMapel().getIdMapel()
                        : null,
                username);

        // Perbarui informasi tugas.
        tugas.setMapel(tugasBaru.getMapel());
        tugas.setKelas(tugasBaru.getKelas());
        tugas.setJudulTugas(tugasBaru.getJudulTugas());
        tugas.setDeskripsi(tugasBaru.getDeskripsi());
        tugas.setDeadline(tugasBaru.getDeadline());

        // Identitas Guru tidak diperbarui dari request.
        // Pemilik tugas tetap Guru yang tersimpan di database.

        return tugasRepository.save(tugas);
    }

    // ==========================================
    // VALIDASI JADWAL GURU
    // ==========================================

    private void validasiKombinasiKelasMapel(
        Integer idKelas,
        Integer idMapel,
        String username) {

    if (idKelas == null || idMapel == null) {
        throw new BadRequestException(
            "Kelas dan mata pelajaran wajib dipilih");
    }

    List<Jadwal> jadwalGuru =
        jadwalRepository.findByGuru_User_Username(username);

    boolean kombinasiValid = jadwalGuru.stream()
        .anyMatch(jadwal ->
            jadwal.getKelas() != null
            && jadwal.getMapel() != null
            && Objects.equals(
                jadwal.getKelas().getIdKelas(), idKelas)
            && Objects.equals(
                jadwal.getMapel().getIdMapel(), idMapel));

    if (!kombinasiValid) {
        throw new BadRequestException(
            "Kelas dan mata pelajaran tidak sesuai "
            + "dengan jadwal mengajar Anda");
    }
}
}
