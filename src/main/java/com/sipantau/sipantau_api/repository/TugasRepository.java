package com.sipantau.sipantau_api.repository;

import java.util.List;

import com.sipantau.sipantau_api.entity.Tugas;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TugasRepository extends JpaRepository<Tugas, Integer> {

    List<Tugas> findByGuru_User_Username(String username);
    List<Tugas> findByKelas_IdKelasIn(List<Integer> idKelas);
    List<Tugas> findByKelas_IdKelasAndMapel_IdMapel(
        Integer idKelas,
        Integer idMapel
    );

}