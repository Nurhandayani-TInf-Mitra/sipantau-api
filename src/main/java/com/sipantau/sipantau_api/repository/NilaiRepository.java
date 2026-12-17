package com.sipantau.sipantau_api.repository;

import java.util.List;
import java.time.LocalDate;

import com.sipantau.sipantau_api.entity.Nilai;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NilaiRepository extends JpaRepository<Nilai, Integer> {
    List<Nilai> findBySiswa_OrangTua_User_Username(String username);
    List<Nilai> findByTugas_Guru_User_Username(String username);
    List<Nilai> findBySiswa_Nis(String nis);
    List<Nilai> findBySiswa_NisAndTugas_DeadlineLessThanEqualOrderByTugas_DeadlineDesc(
        String nis,
        LocalDate tanggalAcuan
    );

}