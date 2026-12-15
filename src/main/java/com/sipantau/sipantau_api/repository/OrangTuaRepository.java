package com.sipantau.sipantau_api.repository;

import java.util.Optional;

import com.sipantau.sipantau_api.entity.OrangTua;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrangTuaRepository extends JpaRepository<OrangTua, Integer> {

    Optional<OrangTua> findByUser_Username(String username);
    Optional<OrangTua> findByUser_IdUser(Integer idUser);

}