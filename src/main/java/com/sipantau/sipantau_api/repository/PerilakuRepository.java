package com.sipantau.sipantau_api.repository;

import java.util.List;
import java.time.LocalDate;

import com.sipantau.sipantau_api.entity.Perilaku;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerilakuRepository extends JpaRepository<Perilaku, Integer> {

    List<Perilaku> findByGuru_User_Username(String username);

    List<Perilaku> findBySiswa_OrangTua_User_Username(String username);

    // Mengambil Perilaku siswa berdasarkan daftar kelas
    List<Perilaku> findBySiswa_Kelas_IdKelasIn(List<Integer> idKelas);

    List<Perilaku> findBySiswa_NisAndTanggalBetween(
        String nis,
        LocalDate tanggalMulai,
        LocalDate tanggalSelesai
    );
}
