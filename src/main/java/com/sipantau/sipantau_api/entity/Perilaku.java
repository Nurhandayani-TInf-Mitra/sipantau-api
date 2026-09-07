package com.sipantau.sipantau_api.entity;

import java.time.LocalDate;
import com.sipantau.sipantau_api.enums.JenisPerilaku;
import jakarta.persistence.*;

@Entity
@Table(name = "perilaku")
public class Perilaku {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_perilaku")
    private Integer idPerilaku;

    @ManyToOne
    @JoinColumn(name = "id_guru")
    private Guru guru;

    @ManyToOne
    @JoinColumn(name = "nis")
    private Siswa siswa;

    @Enumerated(EnumType.STRING)
    @Column(name = "jenis")
    private JenisPerilaku jenis;

    @Column(name = "tanggal")
    private LocalDate tanggal;

    @Column(name = "keterangan")
    private String keterangan;

    public Integer getIdPerilaku() {
        return idPerilaku;
    }

    public void setIdPerilaku(Integer idPerilaku) {
        this.idPerilaku = idPerilaku;
    }

    public Guru getGuru() {
        return guru;
    }

    public void setGuru(Guru guru) {
        this.guru = guru;
    }

    public Siswa getSiswa() {
        return siswa;
    }

    public void setSiswa(Siswa siswa) {
        this.siswa = siswa;
    }

    public JenisPerilaku getJenis() {
        return jenis;
    }

    public void setJenis(JenisPerilaku jenis) {
        this.jenis = jenis;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}