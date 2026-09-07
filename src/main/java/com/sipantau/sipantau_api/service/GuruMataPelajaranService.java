package com.sipantau.sipantau_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sipantau.sipantau_api.entity.GuruMataPelajaran;
import com.sipantau.sipantau_api.repository.GuruMataPelajaranRepository;
import com.sipantau.sipantau_api.exception.ResourceNotFoundException;

@Service
public class GuruMataPelajaranService {

    private final GuruMataPelajaranRepository guruMataPelajaranRepository;

    public GuruMataPelajaranService(
            GuruMataPelajaranRepository guruMataPelajaranRepository) {

        this.guruMataPelajaranRepository = guruMataPelajaranRepository;
    }

    public List<GuruMataPelajaran> getAllGuruMapel() {
        return guruMataPelajaranRepository.findAll();
    }

    public List<GuruMataPelajaran> getGuruMapelByUsername(String username) {
        return guruMataPelajaranRepository.findByGuru_User_Username(username);
    }

    public boolean isGuruPemilikData(Integer id, String username) {

        GuruMataPelajaran data =
                guruMataPelajaranRepository.findById(id)
                .orElse(null);

        if (data == null) {
            return false;
        }

        return data.getGuru() != null
                && data.getGuru().getUser() != null
                && username.equals(
                        data.getGuru()
                            .getUser()
                            .getUsername());
    }

    public GuruMataPelajaran saveGuruMapel(
            GuruMataPelajaran guruMapel) {

        return guruMataPelajaranRepository.save(guruMapel);
    }

    public GuruMataPelajaran getGuruMapelById(Integer id) {

        return guruMataPelajaranRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Guru Mata Pelajaran dengan ID "
                        + id
                        + " tidak ditemukan"));
    }

    public void deleteGuruMapel(Integer id) {

        if (!guruMataPelajaranRepository.existsById(id)) {

            throw new ResourceNotFoundException(
                    "Data Guru Mata Pelajaran dengan ID "
                    + id
                    + " tidak ditemukan");
        }

        guruMataPelajaranRepository.deleteById(id);
    }

    public GuruMataPelajaran updateGuruMapel(
            Integer id,
            GuruMataPelajaran guruMapelBaru) {

        GuruMataPelajaran guruMapel =
                guruMataPelajaranRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Guru Mata Pelajaran dengan ID "
                        + id
                        + " tidak ditemukan"));

        guruMapel.setGuru(guruMapelBaru.getGuru());
        guruMapel.setMapel(guruMapelBaru.getMapel());

        return guruMataPelajaranRepository.save(guruMapel);
    }
}