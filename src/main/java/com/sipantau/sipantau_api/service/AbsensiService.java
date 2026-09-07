package com.sipantau.sipantau_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sipantau.sipantau_api.entity.Absensi;
import com.sipantau.sipantau_api.exception.ResourceNotFoundException;
import com.sipantau.sipantau_api.repository.AbsensiRepository;

@Service
public class AbsensiService {
    private final AbsensiRepository absensiRepository;

    public AbsensiService(AbsensiRepository absensiRepository) {
        this.absensiRepository = absensiRepository;
    }

    public List<Absensi> getAllAbsensi() {
        return absensiRepository.findAll();
    }

    public List<Absensi> getAbsensiByGuru(String username) {
        return absensiRepository.findByJadwal_Guru_User_Username(username);
    }

    public List<Absensi> getAbsensiByOrangTua(String username) {
        return absensiRepository.findBySiswa_OrangTua_User_Username(username);
    }

    public boolean isAbsensiMilikGuru(Integer id, String username) {
        Absensi absensi = absensiRepository.findById(id).orElse(null);
        if (absensi == null
                || absensi.getJadwal() == null
                || absensi.getJadwal().getGuru() == null
                || absensi.getJadwal().getGuru().getUser() == null) {
            return false;
        }
        return username.equals(absensi.getJadwal()
                                        .getGuru()
                                        .getUser()
                                        .getUsername());
    }

    public boolean isAbsensiAnak(Integer id, String username) {
        Absensi absensi = absensiRepository.findById(id).orElse(null);
        if (absensi == null
                || absensi.getSiswa() == null
                || absensi.getSiswa().getOrangTua() == null
                || absensi.getSiswa().getOrangTua().getUser() == null) {
            return false;
        }
        return username.equals(absensi.getSiswa()
                                        .getOrangTua()
                                        .getUser()
                                        .getUsername());
    }

    public Absensi saveAbsensi(Absensi absensi) {
        return absensiRepository.save(absensi);
    }

    public Absensi getAbsensiById(Integer id) {
        return absensiRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Data Absensi dengan ID "
                    + id
                    + " tidak ditemukan"));
    }

    public void deleteAbsensi(Integer id) {
        if (!absensiRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                "Data Absensi dengan ID "
                + id
                + " tidak ditemukan");
        }
        absensiRepository.deleteById(id);
    }

    public Absensi updateAbsensi(Integer id, Absensi absensiBaru) {
        Absensi absensi = absensiRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException(
                    "Data Absensi dengan ID "
                    + id
                    + " tidak ditemukan"));

        absensi.setSiswa(absensiBaru.getSiswa());
        absensi.setJadwal(absensiBaru.getJadwal());
        absensi.setTanggal(absensiBaru.getTanggal());
        absensi.setStatus(absensiBaru.getStatus());
        absensi.setKeterangan(absensiBaru.getKeterangan());

        return absensiRepository.save(absensi);
    }
}