package com.sipantau.sipantau_api.entity;

import com.sipantau.sipantau_api.enums.Hari;
import java.time.LocalTime;

import jakarta.persistence.*;

@Entity
@Table(name = "jadwal")
public class Jadwal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_jadwal")
    private Integer idJadwal;

    @ManyToOne
    @JoinColumn(name = "id_mapel")
    private MataPelajaran mapel;

    @ManyToOne
    @JoinColumn(name = "id_guru")
    private Guru guru;

    @ManyToOne
    @JoinColumn(name = "id_kelas")
    private Kelas kelas;

    @Enumerated(EnumType.STRING)
    @Column(name = "hari")
    private Hari hari;

    @Column(name = "jam")
    private LocalTime jam;

    public Integer getIdJadwal() {
        return idJadwal;
    }

    public void setIdJadwal(Integer idJadwal) {
        this.idJadwal = idJadwal;
    }

    public MataPelajaran getMapel() {
        return mapel;
    }

    public void setMapel(MataPelajaran mapel) {
        this.mapel = mapel;
    }

    public Guru getGuru() {
        return guru;
    }

    public void setGuru(Guru guru) {
        this.guru = guru;
    }

    public Kelas getKelas() {
        return kelas;
    }

    public void setKelas(Kelas kelas) {
        this.kelas = kelas;
    }

    public Hari getHari() {
        return hari;
    }

    public void setHari(Hari hari) {
        this.hari = hari;
    }

    public LocalTime getJam() {
        return jam;
    }

    public void setJam(LocalTime jam) {
        this.jam = jam;
    }
}