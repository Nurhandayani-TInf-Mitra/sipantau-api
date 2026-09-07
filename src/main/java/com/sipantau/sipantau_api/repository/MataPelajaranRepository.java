package com.sipantau.sipantau_api.repository;

import com.sipantau.sipantau_api.entity.MataPelajaran;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MataPelajaranRepository
        extends JpaRepository<MataPelajaran, Integer> {
            
        }