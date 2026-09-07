package com.sipantau.sipantau_api.repository;

import java.util.List;

import com.sipantau.sipantau_api.entity.Siswa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiswaRepository extends JpaRepository<Siswa, String> {

    List<Siswa> findByOrangTua_User_Username(String username);

    List<Siswa> findByKelas_IdKelasIn(List<Integer> idKelas);

}