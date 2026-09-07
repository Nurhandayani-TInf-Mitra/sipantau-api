package com.sipantau.sipantau_api.entity;

import java.time.LocalDate;
import com.sipantau.sipantau_api.enums.StatusAbsen;
import jakarta.persistence.*;

@Entity
@Table(name = "absensi")
public class Absensi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_absen")
    private Integer idAbsen;

    @ManyToOne
    @JoinColumn(name = "nis")
    private Siswa siswa;

    @ManyToOne
    @JoinColumn(name = "id_jadwal")
    private Jadwal jadwal;

    @Column(name = "tanggal")
    private LocalDate tanggal;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private StatusAbsen status;

    @Column(name = "keterangan")
    private String keterangan;

    public Integer getIdAbsen() {
        return idAbsen;
    }

    public void setIdAbsen(Integer idAbsen) {
        this.idAbsen = idAbsen;
    }

    public Siswa getSiswa() {
        return siswa;
    }

    public void setSiswa(Siswa siswa) {
        this.siswa = siswa;
    }

    public Jadwal getJadwal() {
        return jadwal;
    }

    public void setJadwal(Jadwal jadwal) {
        this.jadwal = jadwal;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public StatusAbsen getStatus() {
        return status;
    }

    public void setStatus(StatusAbsen status) {
        this.status = status;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}