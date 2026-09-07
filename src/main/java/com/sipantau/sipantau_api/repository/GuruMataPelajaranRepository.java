package com.sipantau.sipantau_api.repository;

import java.util.List;

import com.sipantau.sipantau_api.entity.GuruMataPelajaran;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuruMataPelajaranRepository
        extends JpaRepository<GuruMataPelajaran, Integer> {
    
    List<GuruMataPelajaran> findByGuru_User_Username(String username);

}