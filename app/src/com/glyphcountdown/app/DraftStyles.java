package com.glyphcountdown.app;

/**
 * Countdown styles from the 2.4 drafting redesign, picked from the matrix designs explored for each
 * timer-screen layout: Protractor and Depth (from Matrix Dial) and Plan (from Three Views). Same
 * contract as CountdownStyles, which lists them: brightness 0..1 per LED, on the 25 × 25 and
 * 13 × 13 matrices, draining with the time left. Plain Java, so it runs on a desktop JVM.
 *
 * Coordinates: x, y in units where the matrix edge is 12 (y grows downward); one LED is 1 unit on
 * 25 × 25 and 2 units on 13 × 13. ang is 0 at 12 o'clock, growing clockwise to 1.
 */
public final class DraftStyles {
    public static final String[] NAMES = {"Protractor", "Depth", "Plan"};
    public static final String[] NOTES = {
            "Thirty ticks round the rim, longer every five, going out",
            "The disc's rings peel away from the inside",
            "A hatched square shrinking to its centre"};

    private static final double TAU = Math.PI * 2;

    private DraftStyles() {}

    public static boolean known(String name) {
        for (String s : NAMES) if (s.equals(name)) return true;
        return false;
    }

    private static double clamp(double x) { return Math.max(0, Math.min(1, x)); }

    public static double[] draw(String name, int n, CountdownStyles.Moment m) {
        int secs = (int) Math.ceil(m.remExact);
        double frac = m.frac;
        boolean colon = secs < 3600 || secs % 2 == 0;
        double kk = 12 / ((n - 1) / 2.0), lw = n == 13 ? 1.05 : 0.55;
        boolean small = n == 13;

        // the time, centred, with a one-LED halo kept dark around it
        boolean[] tx = new boolean[n * n], halo = new boolean[n * n];
        CountdownStyles.textMask(n, CountdownStyles.label(n, secs, colon), 1, tx);
        for (int i = 0; i < n * n; i++) {
            if (!tx[i]) continue;
            int r0 = i / n, c0 = i % n;
            for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
                int rr = r0 + a, cc = c0 + b;
                if (rr >= 0 && rr < n && cc >= 0 && cc < n) halo[rr * n + cc] = true;
            }
        }

        double[] out = new double[n * n];
        double cc0 = (n - 1) / 2.0;
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                if (!MorphEngine.onMatrix(n, r, c)) continue;
                int i = r * n + c;
                double y = (r - cc0) * kk, x = (c - cc0) * kk, d = Math.hypot(x, y);
                double ang = Math.atan2(x, -y) / TAU;
                if (ang < 0) ang += 1;
                double v = 0;
                if (tx[i]) v = 1;
                else switch (name) {
                    case "Protractor": {
                        int k = (int) Math.floor(ang * 30) % 30;
                        double off = Math.abs(ang - (k + 0.5) / 30) * TAU * d;
                        boolean major = k % 5 == 0;
                        double inner = small ? (major ? 8.5 : 10.5) : (major ? 8.6 : 10.4);
                        if (d < inner || off > lw * 1.15) break;
                        v = k < Math.ceil(frac * 30) ? 1 : (small ? 0 : 0.12);   // spent ticks stay faintly drawn
                        break;
                    }
                    case "Depth": {
                        if (halo[i]) break;
                        double[] radii = small ? new double[]{11.6, 9.4} : new double[]{11.8, 10.0, 8.2, 6.4};
                        int rings = radii.length;
                        for (int j = 0; j < rings; j++) {
                            if (Math.abs(d - radii[j]) > lw) continue;
                            double t = clamp(frac * rings - j);   // the inner ring goes first, the outer last
                            if (ang < t) v = 1;
                        }
                        break;
                    }
                    case "Plan": {
                        if (halo[i]) break;
                        double half = 12 * Math.sqrt(frac), e = Math.max(Math.abs(x), Math.abs(y));
                        if (e > half + lw) break;
                        if (e > half - lw * 1.6) { v = 1; break; }                 // outline
                        v = ((r + c) % (small ? 2 : 3) == 0) ? 0.45 : 0;          // section hatching
                        break;
                    }
                    default:
                        break;
                }
                out[i] = m.paused ? v * 0.6 : v;
            }
        }
        return out;
    }
}
