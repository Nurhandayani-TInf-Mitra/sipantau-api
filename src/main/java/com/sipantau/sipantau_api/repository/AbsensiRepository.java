package com.sipantau.sipantau_api.repository;

import java.util.List;
import java.time.LocalDate;

import com.sipantau.sipantau_api.entity.Absensi;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AbsensiRepository extends JpaRepository<Absensi, Integer> {
    List<Absensi> findByJadwal_Guru_User_Username(String username);
    List<Absensi> findBySiswa_OrangTua_User_Username(String username);
    List<Absensi> findBySiswa_NisAndTanggalBetween(
        String nis,
        LocalDate tanggalMulai,
        LocalDate tanggalSelesai
    );
    List<Absensi> findBySiswa_NisOrderByTanggalDesc(String nis);

}