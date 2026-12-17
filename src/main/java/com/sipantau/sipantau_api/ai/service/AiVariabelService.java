package com.sipantau.sipantau_api.ai.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.sipantau.sipantau_api.ai.dto.AiDataMentahDto;
import com.sipantau.sipantau_api.ai.dto.AiVariabelDto;
import com.sipantau.sipantau_api.entity.Absensi;
import com.sipantau.sipantau_api.entity.Nilai;
import com.sipantau.sipantau_api.entity.Perilaku;
import com.sipantau.sipantau_api.enums.JenisPerilaku;
import com.sipantau.sipantau_api.enums.StatusAbsen;

@Service
public class AiVariabelService {

    public AiVariabelDto hitungVariabel(AiDataMentahDto data) {

        double akademik = hitungAkademik(data.dataNilai());
        double kehadiran = hitungKehadiran(data.dataAbsensi());

        Double perilaku = null;

        if (data.memilikiDataPerilaku()) {
            perilaku = hitungPerilaku(data.dataPerilaku());
        }

        return new AiVariabelDto(
                data.nis(),
                data.namaSiswa(),
                data.tanggalMulai(),
                data.tanggalAkhir(),
                data.hariAktif(),
                akademik,
                kehadiran,
                perilaku,
                data.menggunakanNilaiTerakhir(),
                data.memilikiDataPerilaku()
        );
    }

    // Akademik:
    // Rata-rata nilai per mata pelajaran,
    // kemudian rata-rata seluruh mata pelajaran.
    private double hitungAkademik(List<Nilai> dataNilai) {

        Map<Integer, List<Integer>> nilaiPerMapel = new HashMap<>();

        for (Nilai data : dataNilai) {

            if (data.getNilai() == null
                    || data.getTugas() == null
                    || data.getTugas().getMapel() == null) {
                continue;
            }

            Integer idMapel = data.getTugas()
                    .getMapel()
                    .getIdMapel();

            nilaiPerMapel
                    .computeIfAbsent(idMapel, key -> new ArrayList<>())
                    .add(data.getNilai());
        }

        if (nilaiPerMapel.isEmpty()) {
            throw new IllegalStateException(
                    "Nilai akademik belum tersedia untuk siswa ini."
            );
        }

        double totalRataRataMapel = 0;

        for (List<Integer> daftarNilai : nilaiPerMapel.values()) {

            double totalNilai = daftarNilai.stream()
                    .mapToInt(Integer::intValue)
                    .sum();

            double rataRataMapel =
                    totalNilai / daftarNilai.size();

            totalRataRataMapel += rataRataMapel;
        }

        return totalRataRataMapel / nilaiPerMapel.size();
    }

    // Kehadiran:
    // Hadir = 100, Izin = 75, Sakit = 75, Alpa = 0.
    private double hitungKehadiran(List<Absensi> dataAbsensi) {

        if (dataAbsensi.isEmpty()) {
            throw new IllegalStateException(
                    "Data kehadiran belum tersedia."
            );
        }

        double totalSkor = 0;
        int jumlahData = 0;

        for (Absensi absensi : dataAbsensi) {

            if (absensi.getStatus() == null) {
                continue;
            }

            totalSkor += switch (absensi.getStatus()) {
                case Hadir -> 100;
                case Izin -> 75;
                case Sakit -> 75;
                case Alpa -> 0;
            };

            jumlahData++;
        }

        if (jumlahData == 0) {
            throw new IllegalStateException(
                    "Tidak ditemukan status kehadiran yang valid."
            );
        }

        return totalSkor / jumlahData;
    }

    // Perilaku:
    // 100 - (10 x Pelanggaran) + (5 x Prestasi).
    private double hitungPerilaku(List<Perilaku> dataPerilaku) {

        int jumlahPelanggaran = 0;
        int jumlahPrestasi = 0;

        for (Perilaku perilaku : dataPerilaku) {

            if (perilaku.getJenis() == null) {
                continue;
            }

            if (perilaku.getJenis() == JenisPerilaku.Pelanggaran) {
                jumlahPelanggaran++;
            } else if (perilaku.getJenis() == JenisPerilaku.Prestasi) {
                jumlahPrestasi++;
            }
        }

        double skor = 100
                - (10.0 * jumlahPelanggaran)
                + (5.0 * jumlahPrestasi);

        return Math.max(0, Math.min(100, skor));
    }
}
