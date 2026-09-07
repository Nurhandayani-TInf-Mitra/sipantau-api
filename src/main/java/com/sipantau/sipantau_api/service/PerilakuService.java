package com.sipantau.sipantau_api.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.sipantau.sipantau_api.entity.Perilaku;
import com.sipantau.sipantau_api.repository.PerilakuRepository;
import com.sipantau.sipantau_api.repository.SiswaRepository;
import com.sipantau.sipantau_api.exception.ResourceNotFoundException;

@Service
public class PerilakuService {
    private final PerilakuRepository perilakuRepository;
    private final SiswaRepository siswaRepository;

    public PerilakuService(PerilakuRepository perilakuRepository,
                            SiswaRepository siswaRepository) {
        this.perilakuRepository = perilakuRepository;
        this.siswaRepository = siswaRepository;
    }

    public List<Perilaku> getAllPerilaku() {
        return perilakuRepository.findAll();
    }

    public List<Perilaku> getPerilakuByGuru(String username) {
        return perilakuRepository.findByGuru_User_Username(username);
    }

    public List<Perilaku> getPerilakuByOrangTua(String username) {
        return perilakuRepository.findBySiswa_OrangTua_User_Username(username);
    }

    public boolean isPerilakuMilikGuru(Integer id, String username) {
        Perilaku perilaku = perilakuRepository.findById(id).orElse(null);
        if (perilaku == null
                || perilaku.getGuru() == null
                || perilaku.getGuru().getUser() == null) {
            return false;
        }
        return username.equals(perilaku.getGuru().getUser().getUsername());
    }

    public boolean isPerilakuAnak(Integer id, String username) {
        Perilaku perilaku = perilakuRepository.findById(id).orElse(null);
        if (perilaku == null
                || perilaku.getSiswa() == null
                || perilaku.getSiswa().getOrangTua() == null
                || perilaku.getSiswa().getOrangTua().getUser() == null) {
            return false;
        }
        return username.equals(perilaku.getSiswa()
                                        .getOrangTua()
                                        .getUser()
                                        .getUsername());
    }

    public Perilaku savePerilaku(Perilaku perilaku) {
        return perilakuRepository.save(perilaku);
    }

    public Perilaku getPerilakuById(Integer id) {
        return perilakuRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Data Perilaku dengan ID "
                        + id
                        + " tidak ditemukan"));
    }

    public void deletePerilaku(Integer id) {
        if (!perilakuRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Data Perilaku dengan ID "
                    + id
                    + " tidak ditemukan");
        }
        perilakuRepository.deleteById(id);
    }

    public Perilaku updatePerilaku(Integer id, Perilaku perilakuBaru) {
        Perilaku perilaku = perilakuRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException(
                            "Data Perilaku dengan ID "
                            + id
                            + " tidak ditemukan"));

        perilaku.setGuru(perilakuBaru.getGuru());
        perilaku.setSiswa(perilakuBaru.getSiswa());
        perilaku.setJenis(perilakuBaru.getJenis());
        perilaku.setTanggal(perilakuBaru.getTanggal());
        perilaku.setKeterangan(perilakuBaru.getKeterangan());
            
        return perilakuRepository.save(perilaku);
    }

    public Perilaku updatePerilakuByGuru(
            Integer id,
            Perilaku perilakuBaru) {

        Perilaku perilaku = perilakuRepository.findById(id)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                "Data Perilaku dengan ID "
                                + id
                                + " tidak ditemukan"));

        perilaku.setJenis(perilakuBaru.getJenis());
        perilaku.setTanggal(perilakuBaru.getTanggal());
        perilaku.setKeterangan(perilakuBaru.getKeterangan());
        
        return perilakuRepository.save(perilaku);
    }
}