package com.sipantau.sipantau_api.ai.fuzzy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MamdaniFuzzyEngineTest {

    private final MamdaniFuzzyEngine engine =
            new MamdaniFuzzyEngine();

    @Test
    void testFungsiKeanggotaan() {

        assertEquals(1.0,
                FuzzyMembership.rendah(0), 0.0001);

        assertEquals(1.0,
                FuzzyMembership.sedang(60), 0.0001);

        assertEquals(1.0,
                FuzzyMembership.tinggi(100), 0.0001);

        assertEquals(1.0,
                FuzzyMembership.cukup(0), 0.0001);

        assertEquals(1.0,
                FuzzyMembership.pengawasanSedang(50), 0.0001);

        assertEquals(1.0,
                FuzzyMembership.lebihKetat(100), 0.0001);
    }

    @Test
    void testAnalisisDenganTigaVariabel() {

        FuzzyResult result = engine.evaluate(
                60,
                60,
                60.0
        );

        assertNotNull(result);
        assertTrue(result.menggunakanPerilaku());
        assertEquals("Sedang", result.kategoriPengawasan());

        assertTrue(result.nilaiAkhir() >= 0);
        assertTrue(result.nilaiAkhir() <= 100);
    }

    @Test
    void testAnalisisTanpaPerilaku() {

        FuzzyResult result = engine.evaluate(
                60,
                60,
                null
        );

        assertNotNull(result);
        assertFalse(result.menggunakanPerilaku());
        assertEquals("Sedang", result.kategoriPengawasan());

        assertTrue(result.nilaiAkhir() >= 0);
        assertTrue(result.nilaiAkhir() <= 100);
    }

    @Test
    void testKondisiSemuaVariabelRendah() {

        FuzzyResult result = engine.evaluate(
                0,
                0,
                0.0
        );

        assertEquals(
                "Lebih Ketat",
                result.kategoriPengawasan()
        );
    }

    @Test
    void testKondisiSemuaVariabelTinggi() {

        FuzzyResult result = engine.evaluate(
                100,
                100,
                100.0
        );

        assertEquals(
                "Cukup",
                result.kategoriPengawasan()
        );
    }

    @Test
    void testNilaiInputDiLuarRentang() {

        assertThrows(
                IllegalArgumentException.class,
                () -> engine.evaluate(110, 80, 70.0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> engine.evaluate(80, -5, 70.0)
        );
    }
}
