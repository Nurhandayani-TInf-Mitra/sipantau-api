package com.sipantau.sipantau_api.repository;

import java.util.Optional;

import com.sipantau.sipantau_api.entity.Guru;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuruRepository extends JpaRepository<Guru, Integer> {

    Optional<Guru> findByUser_Username(String username);
    Optional<Guru> findByUser_IdUser(Integer idUser);

}