package com.sipantau.sipantau_api.dto;

import java.time.LocalDate;

public class NilaiTugasResponse {

    private Integer idTugas;
    private String judulTugas;
    private String deskripsi;
    private LocalDate deadline;
    private Integer nilai;

    public NilaiTugasResponse(
            Integer idTugas,
            String judulTugas,
            String deskripsi,
            LocalDate deadline,
            Integer nilai) {

        this.idTugas = idTugas;
        this.judulTugas = judulTugas;
        this.deskripsi = deskripsi;
        this.deadline = deadline;
        this.nilai = nilai;
    }

    public Integer getIdTugas() {
        return idTugas;
    }

    public String getJudulTugas() {
        return judulTugas;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public Integer getNilai() {
        return nilai;
    }
}
