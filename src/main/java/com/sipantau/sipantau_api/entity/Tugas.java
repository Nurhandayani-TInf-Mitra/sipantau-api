package com.sipantau.sipantau_api.entity;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name = "tugas")
public class Tugas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tugas")
    private Integer idTugas;

    @ManyToOne
    @JoinColumn(name = "id_mapel")
    private MataPelajaran mapel;

    @ManyToOne
    @JoinColumn(name = "id_kelas")
    private Kelas kelas;

    @ManyToOne
    @JoinColumn(name = "id_guru")
    private Guru guru;

    @Column(name = "judul")
    private String judulTugas;

    @Column(name = "deskripsi")
    private String deskripsi;

    @Column(name = "deadline")
    private LocalDate deadline;

    public Integer getIdTugas() {
        return idTugas;
    }

    public void setIdTugas(Integer idTugas) {
        this.idTugas = idTugas;
    }

    public MataPelajaran getMapel() {
        return mapel;
    }

    public void setMapel(MataPelajaran mapel) {
        this.mapel = mapel;
    }

    public Kelas getKelas() {
        return kelas;
    }

    public void setKelas(Kelas kelas) {
        this.kelas = kelas;
    }

    public Guru getGuru() {
        return guru;
    }

    public void setGuru(Guru guru) {
        this.guru = guru;
    }

    public String getJudulTugas() {
        return judulTugas;
    }

    public void setJudulTugas(String judulTugas) {
        this.judulTugas = judulTugas;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }
}