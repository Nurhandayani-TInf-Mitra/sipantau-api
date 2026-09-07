package com.sipantau.sipantau_api.repository;

import java.util.Optional;

import com.sipantau.sipantau_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUsername(String username);

}