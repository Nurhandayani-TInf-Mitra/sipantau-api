package com.sipantau.sipantau_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "orang_tua")
public class OrangTua {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ortu")
    private Integer idOrtu;

    @OneToOne
    @JoinColumn(name = "id_user")
    private User user;

    @Column(name = "nama_ortu")
    private String namaOrtu;

    @Column(name = "alamat")
    private String alamat;

    @Column(name = "no_hp")
    private String noHp;

    public Integer getIdOrtu() {
        return idOrtu;
    }

    public void setIdOrtu(Integer idOrtu) {
        this.idOrtu = idOrtu;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getNamaOrtu() {
        return namaOrtu;
    }

    public void setNamaOrtu(String namaOrtu) {
        this.namaOrtu = namaOrtu;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }
}