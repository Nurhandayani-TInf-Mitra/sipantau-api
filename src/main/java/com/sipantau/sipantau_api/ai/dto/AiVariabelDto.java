package com.sipantau.sipantau_api.ai.dto;

import java.time.LocalDate;
import java.util.List;

public record AiVariabelDto(
    String nis,
    String namaSiswa,
    LocalDate tanggalMulai,
    LocalDate tanggalAkhir,
    List<LocalDate> hariAktif,
    Double nilaiAkademik,
    Double nilaiKehadiran,
    Double nilaiPerilaku,
    boolean menggunakanNilaiTerakhir,
    boolean memilikiDataPerilaku
) {
    public AiVariabelDto {
        hariAktif = List.copyOf(hariAktif);
    }
}
