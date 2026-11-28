package com.glyphcountdown.app;

/**
 * Time's-up animations from the 2.4 drafting redesign, picked from the matrix designs explored for
 * each timer-screen layout: Explode (from Exploded Units) and Ruler (from Drafting Scale). Same
 * contract as MorphEngine, which lists them: 1 where an LED is lit at loop phase p (0..1),
 * seamless loops, on the 25 × 25 and 13 × 13 matrices. Plain Java.
 *
 * Coordinates: x, y in units where the matrix edge is 12 (y grows downward); lw is half a line's width.
 */
public final class DraftAnims {
    public static final String[] NAMES = {"Explode", "Ruler"};
    public static final String[] NOTES = {
            "Three parts fly apart along the assembly line and back",
            "A ruler races past a flashing index"};

    private DraftAnims() {}

    public static boolean known(String name) {
        for (String s : NAMES) if (s.equals(name)) return true;
        return false;
    }

    public static int[] frame(String name, int n, double p) {
        double kk = 12 / ((n - 1) / 2.0), lw = n == 13 ? 1.05 : 0.55, c0 = (n - 1) / 2.0;
        int[] px = new int[n * n];
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                if (!MorphEngine.onMatrix(n, r, c)) continue;
                double x = (c - c0) * kk, y = (r - c0) * kk;
                if (eval(name, x, y, p, lw, n == 13)) px[r * n + c] = 1;
            }
        }
        return px;
    }

    private static double mod(double a, double b) { return ((a % b) + b) % b; }

    private static boolean eval(String name, double x, double y, double p, double lw, boolean small) {
        switch (name) {
            case "Explode": {
                // three outlined parts fly apart along the diagonal assembly line, then back together
                double o = (small ? 6 : 7) * Math.pow(Math.sin(Math.PI * p), 2), half = small ? 2.8 : 3;
                if (Math.abs(x - y) / 1.414 < lw * 0.7 && mod(x + y + 40, small ? 4 : 3) < 1.2) return true;
                for (int b = -1; b <= 1; b++) {
                    double cx = b * o, e = Math.max(Math.abs(x - cx), Math.abs(y - cx));
                    if (Math.abs(e - half) < lw * 1.05) return true;
                }
                return false;
            }
            case "Ruler": {
                // ticks scroll past one major division per loop; the index flashes four times
                double sp = small ? 4 : 2;
                if (Math.abs(x) < lw * 0.8 && mod(p * 4, 1) < 0.5) return true;
                if (y < -1 || y > 9) return false;
                double pos = (x + p * sp * 5) / sp, fp = pos - Math.floor(pos);
                if (Math.min(fp, 1 - fp) * sp > lw * 0.9) return false;
                double len = mod(Math.round(pos), 5) == 0 ? 10 : 5;
                return y >= 9 - len;
            }
            default:
                return false;
        }
    }
}
