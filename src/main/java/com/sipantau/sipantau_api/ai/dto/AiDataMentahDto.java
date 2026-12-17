package com.sipantau.sipantau_api.ai.dto;

import java.time.LocalDate;
import java.util.List;

import com.sipantau.sipantau_api.entity.Absensi;
import com.sipantau.sipantau_api.entity.Nilai;
import com.sipantau.sipantau_api.entity.Perilaku;

public record AiDataMentahDto(
    String nis,
    String namaSiswa,
    LocalDate tanggalMulai,
    LocalDate tanggalAkhir,
    List<LocalDate> hariAktif,
    List<Absensi> dataAbsensi,
    List<Nilai> dataNilai,
    List<Perilaku> dataPerilaku,
    boolean menggunakanNilaiTerakhir,
    boolean memilikiDataPerilaku
) {
    public AiDataMentahDto {
        hariAktif = List.copyOf(hariAktif);
        dataAbsensi = List.copyOf(dataAbsensi);
        dataNilai = List.copyOf(dataNilai);
        dataPerilaku = List.copyOf(dataPerilaku);
    }
}
