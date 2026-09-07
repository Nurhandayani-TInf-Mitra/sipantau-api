package com.sipantau.sipantau_api.repository;

import java.util.List;

import com.sipantau.sipantau_api.entity.Jadwal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JadwalRepository extends JpaRepository<Jadwal, Integer> {

    List<Jadwal> findByGuru_User_Username(String username);
    List<Jadwal> findByKelas_IdKelas(Integer idKelas);
    List<Jadwal> findByKelas_IdKelasIn(List<Integer> idKelas);

}