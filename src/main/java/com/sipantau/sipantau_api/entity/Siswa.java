package com.sipantau.sipantau_api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "siswa")
public class Siswa {

    @Id
    @Column(name = "nis")
    private String nis;

    @Column(name = "nama_siswa")
    private String namaSiswa;

    @Column(name = "nisn")
    private String nisn;

    @ManyToOne
    @JoinColumn(name = "id_kelas")
    private Kelas kelas;

    @ManyToOne
    @JoinColumn(name = "id_ortu")
    private OrangTua orangTua;

    public String getNis() {
        return nis;
    }

    public void setNis(String nis) {
        this.nis = nis;
    }

    public String getNamaSiswa() {
        return namaSiswa;
    }

    public void setNamaSiswa(String namaSiswa) {
        this.namaSiswa = namaSiswa;
    }

    public String getNisn() {
        return nisn;
    }

    public void setNisn(String nisn) {
        this.nisn = nisn;
    }

    public Kelas getKelas() {
        return kelas;
    }

    public void setKelas(Kelas kelas) {
        this.kelas = kelas;
    }

    public OrangTua getOrangTua() {
        return orangTua;
    }

    public void setOrangTua(OrangTua orangTua) {
        this.orangTua = orangTua;
    }
}