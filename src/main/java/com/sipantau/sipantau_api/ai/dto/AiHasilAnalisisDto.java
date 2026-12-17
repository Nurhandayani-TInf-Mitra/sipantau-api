package com.sipantau.sipantau_api.ai.dto;

import java.time.LocalDate;
import java.util.List;

public record AiHasilAnalisisDto(
    String nis,
    String namaSiswa,
    LocalDate tanggalMulai,
    LocalDate tanggalAkhir,
    List<LocalDate> hariAktif,

    double nilaiAkademik,
    double nilaiKehadiran,
    Double nilaiPerilaku,

    double nilaiAkhir,
    String kategoriPengawasan,

    double derajatCukup,
    double derajatSedang,
    double derajatLebihKetat,

    boolean menggunakanNilaiTerakhir,
    boolean menggunakanPerilaku,

    String keteranganAkademik,
    String keteranganPerilaku
) {
    public AiHasilAnalisisDto {
        hariAktif = List.copyOf(hariAktif);
    }
}
