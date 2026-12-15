package com.sipantau.sipantau_api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.context.SecurityContextHolder;

import com.sipantau.sipantau_api.entity.User;
import com.sipantau.sipantau_api.entity.Guru;
import com.sipantau.sipantau_api.entity.OrangTua;

import com.sipantau.sipantau_api.enums.Role;

import com.sipantau.sipantau_api.repository.UserRepository;
import com.sipantau.sipantau_api.repository.GuruRepository;
import com.sipantau.sipantau_api.repository.OrangTuaRepository;

import com.sipantau.sipantau_api.exception.ResourceNotFoundException;
import com.sipantau.sipantau_api.exception.BadRequestException;

import com.sipantau.sipantau_api.dto.CreateUserRequest;
import com.sipantau.sipantau_api.dto.UpdateUserRequest;
import com.sipantau.sipantau_api.dto.ChangePasswordRequest;
import com.sipantau.sipantau_api.dto.ResetPasswordRequest;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final GuruRepository guruRepository;
    private final OrangTuaRepository orangTuaRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            GuruRepository guruRepository,
            OrangTuaRepository orangTuaRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.guruRepository = guruRepository;
        this.orangTuaRepository = orangTuaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<User> getAllUser() {
        return userRepository.findAll();
    }

    public User getUserById(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data User dengan ID " + id
                                + " tidak ditemukan"));
    }

    // TAMBAH PENGGUNA
    @Transactional
    public User saveUser(CreateUserRequest request) {

        if (request.getUsername() == null
                || request.getUsername().isBlank()) {
            throw new BadRequestException("Username wajib diisi");
        }

        if (request.getPassword() == null
                || request.getPassword().isBlank()) {
            throw new BadRequestException("Password wajib diisi");
        }

        if (request.getPassword().length() < 6) {
            throw new BadRequestException(
                    "Password minimal 6 karakter");
        }

        if (request.getRole() == null) {
            throw new BadRequestException("Role wajib dipilih");
        }

        String username = request.getUsername().trim();

        if (userRepository.findByUsername(username).isPresent()) {
            throw new BadRequestException(
                    "Username sudah digunakan");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());

        // Simpan User terlebih dahulu agar idUser terbentuk
        user = userRepository.saveAndFlush(user);

        // Membuat profil Guru
        if (request.getRole() == Role.Guru) {

            if (request.getNamaGuru() == null
                    || request.getNamaGuru().isBlank()) {
                throw new BadRequestException(
                        "Nama Guru wajib diisi");
            }

            Guru guru = new Guru();
            guru.setUser(user);
            guru.setNamaGuru(request.getNamaGuru());
            guru.setNip(request.getNip());
            guru.setAlamat(request.getAlamat());
            guru.setNoHp(request.getNoHp());

            guruRepository.saveAndFlush(guru);
        }

        // Membuat profil Orang Tua
        else if (request.getRole() == Role.OrangTua) {

            if (request.getNamaOrtu() == null
                    || request.getNamaOrtu().isBlank()) {
                throw new BadRequestException(
                        "Nama Orang Tua wajib diisi");
            }

            OrangTua orangTua = new OrangTua();
            orangTua.setUser(user);
            orangTua.setNamaOrtu(request.getNamaOrtu());
            orangTua.setAlamat(request.getAlamat());
            orangTua.setNoHp(request.getNoHp());

            orangTuaRepository.saveAndFlush(orangTua);
        }

        return user;
    }

    // EDIT PENGGUNA
    @Transactional
    public User updateUser(
            Integer id,
            UpdateUserRequest request) {

        User user = getUserById(id);

        if (request.getUsername() == null
                || request.getUsername().isBlank()) {
            throw new BadRequestException("Username wajib diisi");
        }

        String username = request.getUsername().trim();

        if (!username.equals(user.getUsername())
                && userRepository.findByUsername(username).isPresent()) {
            throw new BadRequestException(
                    "Username sudah digunakan");
        }

        // Role tidak boleh diganti melalui edit biasa.
        if (request.getRole() != null
                && request.getRole() != user.getRole()) {
            throw new BadRequestException(
                    "Role pengguna tidak dapat diubah");
        }

        user.setUsername(username);

        // Memperbarui atau membuat profil Guru.
        if (user.getRole() == Role.Guru) {

            if (request.getNamaGuru() == null
                    || request.getNamaGuru().isBlank()) {
                throw new BadRequestException(
                        "Nama Guru wajib diisi");
            }

            Guru guru = guruRepository
                    .findByUser_IdUser(id)
                    .orElseGet(() -> {
                        Guru guruBaru = new Guru();
                        guruBaru.setUser(user);
                        return guruBaru;
                    });

            guru.setUser(user);
            guru.setNamaGuru(request.getNamaGuru());
            guru.setNip(request.getNip());
            guru.setAlamat(request.getAlamat());
            guru.setNoHp(request.getNoHp());

            guruRepository.save(guru);
        }

        // Memperbarui atau membuat profil Orang Tua.
        else if (user.getRole() == Role.OrangTua) {

            if (request.getNamaOrtu() == null
                    || request.getNamaOrtu().isBlank()) {
                throw new BadRequestException(
                        "Nama Orang Tua wajib diisi");
            }

            OrangTua orangTua = orangTuaRepository
                    .findByUser_IdUser(id)
                    .orElseGet(() -> {
                        OrangTua orangTuaBaru = new OrangTua();
                        orangTuaBaru.setUser(user);
                        return orangTuaBaru;
                    });

            orangTua.setUser(user);
            orangTua.setNamaOrtu(request.getNamaOrtu());
            orangTua.setAlamat(request.getAlamat());
            orangTua.setNoHp(request.getNoHp());

            orangTuaRepository.save(orangTua);
        }

        return userRepository.save(user);
    }

    // HAPUS PENGGUNA
    @Transactional
    public void deleteUser(Integer id) {

        User user = getUserById(id);

        // Menghapus profil Guru terlebih dahulu
        if (user.getRole() == Role.Guru) {

            Guru guru = guruRepository
                    .findByUser_IdUser(id)
                    .orElse(null);

            if (guru != null) {
                guruRepository.delete(guru);
                guruRepository.flush();
            }
        }

        // Menghapus profil Orang Tua terlebih dahulu
        else if (user.getRole() == Role.OrangTua) {

            OrangTua orangTua = orangTuaRepository
                    .findByUser_IdUser(id)
                    .orElse(null);

            if (orangTua != null) {
                orangTuaRepository.delete(orangTua);
                orangTuaRepository.flush();
            }
        }

        // Menghapus akun User
        userRepository.delete(user);
        userRepository.flush();
    }

    // GANTI PASSWORD SENDIRI
    @Transactional
    public void changePassword(ChangePasswordRequest request) {

        String username = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data User dengan username "
                                + username + " tidak ditemukan"));

        if (request.getPasswordLama() == null
                || request.getPasswordLama().isBlank()) {
            throw new BadRequestException(
                    "Password lama wajib diisi");
        }

        if (request.getPasswordBaru() == null
                || request.getPasswordBaru().isBlank()) {
            throw new BadRequestException(
                    "Password baru wajib diisi");
        }

        if (request.getPasswordBaru().length() < 6) {
            throw new BadRequestException(
                    "Password baru minimal 6 karakter");
        }

        if (!passwordEncoder.matches(
                request.getPasswordLama(),
                user.getPassword())) {
            throw new BadRequestException(
                    "Password lama tidak sesuai");
        }

        if (request.getPasswordLama()
                .equals(request.getPasswordBaru())) {
            throw new BadRequestException(
                    "Password baru tidak boleh sama dengan password lama");
        }

        user.setPassword(
                passwordEncoder.encode(request.getPasswordBaru()));

        userRepository.save(user);
    }

    // RESET PASSWORD OLEH ADMIN
    @Transactional
    public void resetPassword(
            Integer id,
            ResetPasswordRequest request) {

        User user = getUserById(id);

        if (request.getPasswordBaru() == null
                || request.getPasswordBaru().isBlank()) {
            throw new BadRequestException(
                    "Password baru wajib diisi");
        }

        if (request.getPasswordBaru().length() < 6) {
            throw new BadRequestException(
                    "Password baru minimal 6 karakter");
        }

        user.setPassword(
                passwordEncoder.encode(request.getPasswordBaru()));

        userRepository.save(user);
    }
}
