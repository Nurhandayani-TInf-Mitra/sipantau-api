package com.sipantau.sipantau_api.ai.fuzzy;

public class MamdaniFuzzyEngine {

    private static final int JUMLAH_RULE = 3;
    private static final int MIN_NILAI = 0;
    private static final int MAX_NILAI = 100;

    /*
     * Indeks kategori input:
     * 0 = Rendah
     * 1 = Sedang
     * 2 = Tinggi
     *
     * Indeks output:
     * 0 = Cukup
     * 1 = Sedang
     * 2 = Lebih Ketat
     *
     * Urutan matriks:
     * Baris    = Akademik
     * Kolom    = Kehadiran
     * Lapisan  = Perilaku
     */

    private static final int[][][] RULES_27 = {

            // Perilaku Rendah
            {
                    {2, 2, 1},
                    {2, 1, 1},
                    {1, 1, 0}
            },

            // Perilaku Sedang
            {
                    {2, 1, 1},
                    {1, 1, 0},
                    {1, 0, 0}
            },

            // Perilaku Tinggi
            {
                    {1, 1, 0},
                    {1, 0, 0},
                    {0, 0, 0}
            }
    };

    /*
     * Aturan untuk kondisi tanpa data Perilaku.
     * Baris = Akademik
     * Kolom = Kehadiran
     */
    private static final int[][] RULES_9 = {
            {2, 2, 1},
            {2, 1, 1},
            {1, 1, 0}
    };

    public FuzzyResult evaluate(
            double akademik,
            double kehadiran,
            Double perilaku
    ) {

        FuzzyMembership.validateInput(akademik);
        FuzzyMembership.validateInput(kehadiran);

        boolean menggunakanPerilaku = perilaku != null;

        if (menggunakanPerilaku) {
            FuzzyMembership.validateInput(perilaku);
        }

        double[] muAkademik = fuzzifikasi(akademik);
        double[] muKehadiran = fuzzifikasi(kehadiran);

        double[] muPerilaku = menggunakanPerilaku
                ? fuzzifikasi(perilaku)
                : null;

        // Hasil agregasi untuk setiap kategori output.
        double[] agregasiCukup = new double[101];
        double[] agregasiSedang = new double[101];
        double[] agregasiLebihKetat = new double[101];

        if (menggunakanPerilaku) {

            // Menjalankan 27 aturan.
            for (int a = 0; a < JUMLAH_RULE; a++) {
                for (int k = 0; k < JUMLAH_RULE; k++) {
                    for (int p = 0; p < JUMLAH_RULE; p++) {

                        double alpha = Math.min(
                                muAkademik[a],
                                Math.min(
                                        muKehadiran[k],
                                        muPerilaku[p]
                                )
                        );

                        int output = RULES_27[a][k][p];

                        agregasikan(
                                output,
                                alpha,
                                agregasiCukup,
                                agregasiSedang,
                                agregasiLebihKetat
                        );
                    }
                }
            }

        } else {

            // Menjalankan 9 aturan tanpa variabel Perilaku.
            for (int a = 0; a < JUMLAH_RULE; a++) {
                for (int k = 0; k < JUMLAH_RULE; k++) {

                    double alpha = Math.min(
                            muAkademik[a],
                            muKehadiran[k]
                    );

                    int output = RULES_9[a][k];

                    agregasikan(
                            output,
                            alpha,
                            agregasiCukup,
                            agregasiSedang,
                            agregasiLebihKetat
                    );
                }
            }
        }

        // Agregasi MAX dilakukan di dalam agregasikan().
        // Selanjutnya dilakukan defuzzifikasi Centroid.
        double pembilang = 0.0;
        double penyebut = 0.0;

        for (int x = MIN_NILAI; x <= MAX_NILAI; x++) {

            double muOutput = Math.max(
                    agregasiCukup[x],
                    Math.max(
                            agregasiSedang[x],
                            agregasiLebihKetat[x]
                    )
            );

            pembilang += x * muOutput;
            penyebut += muOutput;
        }

        if (penyebut == 0.0) {
            throw new IllegalStateException(
                    "Tidak ada hasil agregasi fuzzy yang dapat dihitung."
            );
        }

        double nilaiAkhir = pembilang / penyebut;

        // Menentukan derajat keanggotaan nilai akhir.
        double derajatCukup =
                FuzzyMembership.cukup(nilaiAkhir);

        double derajatSedang =
                FuzzyMembership.pengawasanSedang(nilaiAkhir);

        double derajatLebihKetat =
                FuzzyMembership.lebihKetat(nilaiAkhir);

        String kategori = tentukanKategori(
                derajatCukup,
                derajatSedang,
                derajatLebihKetat
        );

        return new FuzzyResult(
                nilaiAkhir,
                kategori,
                menggunakanPerilaku,
                derajatCukup,
                derajatSedang,
                derajatLebihKetat
        );
    }

    private double[] fuzzifikasi(double nilai) {

        return new double[]{
                FuzzyMembership.rendah(nilai),
                FuzzyMembership.sedang(nilai),
                FuzzyMembership.tinggi(nilai)
        };
    }

    private void agregasikan(
            int output,
            double alpha,
            double[] agregasiCukup,
            double[] agregasiSedang,
            double[] agregasiLebihKetat
    ) {

        for (int x = MIN_NILAI; x <= MAX_NILAI; x++) {

            double nilaiImplikasi;

            switch (output) {

                case 0 -> {
                    nilaiImplikasi = Math.min(
                            alpha,
                            FuzzyMembership.cukup(x)
                    );

                    agregasiCukup[x] = Math.max(
                            agregasiCukup[x],
                            nilaiImplikasi
                    );
                }

                case 1 -> {
                    nilaiImplikasi = Math.min(
                            alpha,
                            FuzzyMembership.pengawasanSedang(x)
                    );

                    agregasiSedang[x] = Math.max(
                            agregasiSedang[x],
                            nilaiImplikasi
                    );
                }

                case 2 -> {
                    nilaiImplikasi = Math.min(
                            alpha,
                            FuzzyMembership.lebihKetat(x)
                    );

                    agregasiLebihKetat[x] = Math.max(
                            agregasiLebihKetat[x],
                            nilaiImplikasi
                    );
                }

                default -> throw new IllegalStateException(
                        "Kategori output fuzzy tidak dikenal."
                );
            }
        }
    }

    private String tentukanKategori(
            double cukup,
            double sedang,
            double lebihKetat
    ) {

        /*
         * Jika derajat keanggotaan sama,
         * pilih kategori dengan tingkat pengawasan lebih tinggi.
         */
        if (lebihKetat >= sedang && lebihKetat >= cukup) {
            return "Lebih Ketat";
        }

        if (sedang >= cukup) {
            return "Sedang";
        }

        return "Cukup";
    }
}
