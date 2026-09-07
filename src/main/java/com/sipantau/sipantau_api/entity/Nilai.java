package com.sipantau.sipantau_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "nilai")
public class Nilai {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_nilai")
    private Integer idNilai;

    @ManyToOne
    @JoinColumn(name = "id_tugas")
    private Tugas tugas;

    @ManyToOne
    @JoinColumn(name = "nis")
    private Siswa siswa;

    @Column(name = "nilai")
    private Integer nilai;

    public Integer getIdNilai() {
        return idNilai;
    }

    public void setIdNilai(Integer idNilai) {
        this.idNilai = idNilai;
    }

    public Tugas getTugas() {
        return tugas;
    }

    public void setTugas(Tugas tugas) {
        this.tugas = tugas;
    }

    public Siswa getSiswa() {
        return siswa;
    }

    public void setSiswa(Siswa siswa) {
        this.siswa = siswa;
    }

    public Integer getNilai() {
        return nilai;
    }

    public void setNilai(Integer nilai) {
        this.nilai = nilai;
    }
}