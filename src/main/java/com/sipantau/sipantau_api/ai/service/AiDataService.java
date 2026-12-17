package com.sipantau.sipantau_api.ai.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sipantau.sipantau_api.ai.dto.AiDataMentahDto;
import com.sipantau.sipantau_api.entity.Absensi;
import com.sipantau.sipantau_api.entity.Jadwal;
import com.sipantau.sipantau_api.entity.Nilai;
import com.sipantau.sipantau_api.entity.Perilaku;
import com.sipantau.sipantau_api.entity.Siswa;
import com.sipantau.sipantau_api.enums.Hari;
import com.sipantau.sipantau_api.repository.AbsensiRepository;
import com.sipantau.sipantau_api.repository.JadwalRepository;
import com.sipantau.sipantau_api.repository.NilaiRepository;
import com.sipantau.sipantau_api.repository.PerilakuRepository;
import com.sipantau.sipantau_api.repository.SiswaRepository;

import jakarta.persistence.EntityNotFoundException;

@Service
public class AiDataService {

    private static final int JUMLAH_HARI_AKTIF = 3;

    private final SiswaRepository siswaRepository;
    private final JadwalRepository jadwalRepository;
    private final AbsensiRepository absensiRepository;
    private final NilaiRepository nilaiRepository;
    private final PerilakuRepository perilakuRepository;

    public AiDataService(
            SiswaRepository siswaRepository,
            JadwalRepository jadwalRepository,
            AbsensiRepository absensiRepository,
            NilaiRepository nilaiRepository,
            PerilakuRepository perilakuRepository) {

        this.siswaRepository = siswaRepository;
        this.jadwalRepository = jadwalRepository;
        this.absensiRepository = absensiRepository;
        this.nilaiRepository = nilaiRepository;
        this.perilakuRepository = perilakuRepository;
    }

    @Transactional(readOnly = true)
    public AiDataMentahDto ambilData(String nis) {
        return ambilData(nis, LocalDate.now());
    }

    @Transactional(readOnly = true)
    public AiDataMentahDto ambilData(String nis, LocalDate tanggalAcuan) {

        // 1. Mengambil data siswa.
        Siswa siswa = siswaRepository.findById(nis)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Siswa dengan NIS " + nis + " tidak ditemukan."
                        )
                );

        if (siswa.getKelas() == null) {
            throw new IllegalStateException(
                    "Data kelas siswa belum tersedia."
            );
        }

        Integer idKelas = siswa.getKelas().getIdKelas();

        // 2. Mengambil jadwal kelas siswa.
        List<Jadwal> jadwalKelas =
                jadwalRepository.findByKelas_IdKelas(idKelas);

        if (jadwalKelas.isEmpty()) {
            throw new IllegalStateException(
                    "Jadwal kelas siswa belum tersedia."
            );
        }

        Set<Hari> hariTerjadwal = jadwalKelas.stream()
                .map(Jadwal::getHari)
                .collect(Collectors.toSet());

        // 3. Mengambil riwayat absensi siswa.
        List<Absensi> seluruhAbsensi =
                absensiRepository.findBySiswa_NisOrderByTanggalDesc(nis);

        // Mengidentifikasi tanggal yang memiliki jadwal kelas
        // dan setidaknya satu catatan absensi siswa.
        Set<LocalDate> tanggalDenganAbsensi = new TreeSet<>(
                Comparator.reverseOrder()
        );

        for (Absensi absensi : seluruhAbsensi) {

            LocalDate tanggal = absensi.getTanggal();

            if (tanggal == null || tanggal.isAfter(tanggalAcuan)) {
                continue;
            }

            if (absensi.getJadwal() == null
                    || absensi.getJadwal().getKelas() == null) {
                continue;
            }

            if (!idKelas.equals(
                    absensi.getJadwal().getKelas().getIdKelas())) {
                continue;
            }

            Hari hari = ubahHari(tanggal.getDayOfWeek());

            if (hari != null && hariTerjadwal.contains(hari)) {
                tanggalDenganAbsensi.add(tanggal);
            }
        }

        // Mengambil maksimal tiga hari aktif terakhir.
        List<LocalDate> hariAktif = tanggalDenganAbsensi.stream()
                .limit(JUMLAH_HARI_AKTIF)
                .toList();

        if (hariAktif.isEmpty()) {
            throw new IllegalStateException(
                    "Belum ditemukan hari aktif dengan data absensi siswa."
            );
        }

        LocalDate tanggalAkhir = hariAktif.get(0);
        LocalDate tanggalMulai =
                hariAktif.get(hariAktif.size() - 1);

        // 4. Mengambil absensi hanya pada hari aktif terpilih.
        List<Absensi> dataAbsensi = seluruhAbsensi.stream()
                .filter(absensi ->
                        hariAktif.contains(absensi.getTanggal()))
                .sorted(Comparator.comparing(Absensi::getTanggal))
                .toList();

        // 5. Mengambil nilai dengan deadline yang sudah lewat
        // atau tepat pada tanggal akhir analisis.
        List<Nilai> seluruhNilai =
                nilaiRepository
                        .findBySiswa_NisAndTugas_DeadlineLessThanEqualOrderByTugas_DeadlineDesc(
                                nis,
                                tanggalAkhir
                        );

        // Memilih nilai yang deadline-nya berada dalam rentang analisis.
        List<Nilai> nilaiPeriode = seluruhNilai.stream()
                .filter(nilai ->
                        !nilai.getTugas().getDeadline()
                                .isBefore(tanggalMulai))
                .toList();

        boolean menggunakanNilaiTerakhir = nilaiPeriode.isEmpty();

        List<Nilai> dataNilai;

        if (!menggunakanNilaiTerakhir) {
            // Gunakan nilai dalam rentang analisis.
            dataNilai = nilaiPeriode;
        } else {
            // Jika tidak ada nilai baru, gunakan nilai terakhir
            // yang tersedia untuk setiap mata pelajaran.
            dataNilai = pilihNilaiTerakhirPerMapel(seluruhNilai);
        }

        // 6. Mengambil catatan perilaku dalam rentang analisis.
        List<Perilaku> dataPerilaku =
                perilakuRepository
                        .findBySiswa_NisAndTanggalBetween(
                                nis,
                                tanggalMulai,
                                tanggalAkhir
                        );

        boolean memilikiDataPerilaku = !dataPerilaku.isEmpty();

        // 7. Menyiapkan DTO data mentah.
        return new AiDataMentahDto(
                siswa.getNis(),
                siswa.getNamaSiswa(),
                tanggalMulai,
                tanggalAkhir,
                hariAktif,
                dataAbsensi,
                dataNilai,
                dataPerilaku,
                menggunakanNilaiTerakhir,
                memilikiDataPerilaku
        );
    }

    private List<Nilai> pilihNilaiTerakhirPerMapel(
            List<Nilai> seluruhNilai) {

        Map<Integer, Nilai> nilaiTerakhir = new LinkedHashMap<>();

        for (Nilai nilai : seluruhNilai) {

            if (nilai.getTugas() == null
                    || nilai.getTugas().getMapel() == null) {
                continue;
            }

            Integer idMapel =
                    nilai.getTugas().getMapel().getIdMapel();

            // Data sudah diurutkan dari deadline terbaru.
            // putIfAbsent mempertahankan nilai pertama
            // untuk setiap mata pelajaran.
            nilaiTerakhir.putIfAbsent(idMapel, nilai);
        }

        return new ArrayList<>(nilaiTerakhir.values());
    }

    private Hari ubahHari(DayOfWeek hari) {

        return switch (hari) {
            case MONDAY -> Hari.Senin;
            case TUESDAY -> Hari.Selasa;
            case WEDNESDAY -> Hari.Rabu;
            case THURSDAY -> Hari.Kamis;
            case FRIDAY -> Hari.Jumat;
            default -> null;
        };
    }
}
