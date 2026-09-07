package com.sipantau.sipantau_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "guru_matapelajaran")
public class GuruMataPelajaran {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_guru_mapel")
    private Integer idGuruMapel;

    @ManyToOne
    @JoinColumn(name = "id_guru")
    private Guru guru;

    @ManyToOne
    @JoinColumn(name = "id_mapel")
    private MataPelajaran mapel;

    public Integer getIdGuruMapel() {
        return idGuruMapel;
    }

    public void setIdGuruMapel(Integer idGuruMapel) {
        this.idGuruMapel = idGuruMapel;
    }

    public Guru getGuru() {
        return guru;
    }

    public void setGuru(Guru guru) {
        this.guru = guru;
    }

    public MataPelajaran getMapel() {
        return mapel;
    }

    public void setMapel(MataPelajaran mapel) {
        this.mapel = mapel;
    }
}