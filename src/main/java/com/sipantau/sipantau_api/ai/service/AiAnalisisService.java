package com.sipantau.sipantau_api.ai.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sipantau.sipantau_api.ai.dto.AiDataMentahDto;
import com.sipantau.sipantau_api.ai.dto.AiHasilAnalisisDto;
import com.sipantau.sipantau_api.ai.dto.AiVariabelDto;
import com.sipantau.sipantau_api.ai.fuzzy.FuzzyResult;
import com.sipantau.sipantau_api.ai.fuzzy.MamdaniFuzzyEngine;

@Service
public class AiAnalisisService {

    private final AiDataService aiDataService;
    private final AiVariabelService aiVariabelService;
    private final MamdaniFuzzyEngine fuzzyEngine;

    public AiAnalisisService(
            AiDataService aiDataService,
            AiVariabelService aiVariabelService) {

        this.aiDataService = aiDataService;
        this.aiVariabelService = aiVariabelService;
        this.fuzzyEngine = new MamdaniFuzzyEngine();
    }

    @Transactional(readOnly = true)
    public AiHasilAnalisisDto analisisSiswa(String nis) {
        return analisisSiswa(nis, LocalDate.now());
    }

    @Transactional(readOnly = true)
    public AiHasilAnalisisDto analisisSiswa(
            String nis,
            LocalDate tanggalAcuan) {

        // 1. Mengambil data mentah dari database.
        AiDataMentahDto dataMentah =
                aiDataService.ambilData(nis, tanggalAcuan);

        // 2. Menghitung variabel input.
        AiVariabelDto variabel =
                aiVariabelService.hitungVariabel(dataMentah);

        // 3. Menjalankan Fuzzy Mamdani.
        FuzzyResult hasilFuzzy = fuzzyEngine.evaluate(
                variabel.nilaiAkademik(),
                variabel.nilaiKehadiran(),
                variabel.nilaiPerilaku()
        );

        // 4. Menyiapkan keterangan hasil analisis.
        String keteranganAkademik =
                variabel.menggunakanNilaiTerakhir()
                        ? "Akademik menggunakan nilai terakhir yang tersedia."
                        : "Akademik menggunakan nilai dalam periode analisis.";

        String keteranganPerilaku =
                hasilFuzzy.menggunakanPerilaku()
                        ? "Analisis mencakup data Perilaku."
                        : "Analisis tidak mencakup Perilaku karena tidak ada catatan dalam periode analisis.";

        // 5. Mengembalikan hasil analisis.
        return new AiHasilAnalisisDto(
                variabel.nis(),
                variabel.namaSiswa(),
                variabel.tanggalMulai(),
                variabel.tanggalAkhir(),
                variabel.hariAktif(),

                variabel.nilaiAkademik(),
                variabel.nilaiKehadiran(),
                variabel.nilaiPerilaku(),

                hasilFuzzy.nilaiAkhir(),
                hasilFuzzy.kategoriPengawasan(),

                hasilFuzzy.derajatCukup(),
                hasilFuzzy.derajatSedang(),
                hasilFuzzy.derajatLebihKetat(),

                variabel.menggunakanNilaiTerakhir(),
                hasilFuzzy.menggunakanPerilaku(),

                keteranganAkademik,
                keteranganPerilaku
        );
    }
}
