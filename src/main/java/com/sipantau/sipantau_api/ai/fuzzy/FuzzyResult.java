package com.sipantau.sipantau_api.ai.fuzzy;

public record FuzzyResult(
        double nilaiAkhir,
        String kategoriPengawasan,
        boolean menggunakanPerilaku,
        double derajatCukup,
        double derajatSedang,
        double derajatLebihKetat
) {
}
