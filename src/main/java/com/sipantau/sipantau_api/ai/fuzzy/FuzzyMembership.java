package com.sipantau.sipantau_api.ai.fuzzy;

public final class FuzzyMembership {

    private FuzzyMembership() {
    }

    public static double triangular(
            double x,
            double a,
            double b,
            double c
    ) {
        if (x < a || x > c) {
            return 0.0;
        }

        if (x == b) {
            return 1.0;
        }

        if (x < b) {
            return (x - a) / (b - a);
        }

        return (c - x) / (c - b);
    }

    public static double trapezoidal(
            double x,
            double a,
            double b,
            double c,
            double d
    ) {
        if (x < a || x > d) {
            return 0.0;
        }

        if (x >= b && x <= c) {
            return 1.0;
        }

        if (x < b) {
            return (x - a) / (b - a);
        }

        return (d - x) / (d - c);
    }

    public static void validateInput(double value) {
        if (!Double.isFinite(value) || value < 0 || value > 100) {
            throw new IllegalArgumentException(
                    "Nilai input harus berada pada rentang 0 sampai 100."
            );
        }
    }

    public static double rendah(double x) {
        return trapezoidal(x, 0, 0, 40, 60);
    }

    public static double sedang(double x) {
        return triangular(x, 40, 60, 80);
    }

    public static double tinggi(double x) {
        return trapezoidal(x, 60, 80, 100, 100);
    }

    public static double cukup(double x) {
        return trapezoidal(x, 0, 0, 25, 50);
    }

    public static double pengawasanSedang(double x) {
        return triangular(x, 25, 50, 75);
    }

    public static double lebihKetat(double x) {
        return trapezoidal(x, 50, 75, 100, 100);
    }
}
