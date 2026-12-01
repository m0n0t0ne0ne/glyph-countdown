package com.glyphcountdown.app;

import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.content.Context;
import android.graphics.Color;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Colours for the widgets' pills and ring, read from the home-screen wallpaper itself, not from
 * Nothing's or Android's theme colours: WallpaperColors (no permission needed) and, when Parallax
 * can read the wallpaper (All files access, for Background › Blur), its own measure of the image.
 * Android's extraction lumps a mostly grey wallpaper into one or two colours; reading the pixels
 * finds its blacks, charcoals, greys and silvers too.
 * A picked colour is stored as-is and tuned per card: lighter on the dark widget, deeper on the
 * light one, so lit thirds always stand out.
 */
final class WidgetColours {
    private WidgetColours() {}

    /**
     * Every colour the wallpaper reports (home screen, then lock screen if it differs), greys
     * included: colourful ones first, then the greys from light to dark. Only colours that would
     * look the same once tuned for the widgets are dropped, so each swatch is a different result.
     */
    static List<Integer> fromWallpaper(Context c) {
        List<Integer> out = new ArrayList<>();
        try {
            WallpaperManager wm = WallpaperManager.getInstance(c);
            List<Integer> all = new ArrayList<>();
            android.graphics.Bitmap screen = Frost.screen(c);   // null without wallpaper access
            if (screen != null) for (int col : measured(wm, screen)) if (!all.contains(col)) all.add(col);
            for (int which : new int[]{WallpaperManager.FLAG_SYSTEM, WallpaperManager.FLAG_LOCK}) {
                WallpaperColors wc = wm.getWallpaperColors(which);
                if (wc == null) continue;
                for (int col : mainColours(wc)) if (!all.contains(col | 0xFF000000)) all.add(col | 0xFF000000);
            }
            Collections.sort(all, new Comparator<Integer>() {
                @Override public int compare(Integer a, Integer b) {
                    boolean na = neutral(a), nb = neutral(b);
                    if (na != nb) return na ? 1 : -1;
                    return na ? Float.compare(hsl(b)[2], hsl(a)[2]) : Float.compare(chroma(b), chroma(a));
                }
            });
            for (int argb : all) {
                boolean same = false;
                for (int k : out) if (close(lit(k, true), lit(argb, true)) && close(lit(k, false), lit(argb, false))) { same = true; break; }
                if (!same) out.add(argb);
                if (out.size() == 8) break;
            }
        } catch (Throwable ignored) {
            // a live wallpaper or a locked-down launcher may not report colours
        }
        return out;
    }

    private static List<Integer> measured;
    private static int measuredId = Integer.MIN_VALUE;

    /**
     * The wallpaper's own main colours: pixels binned 8 levels per channel, bins holding at least
     * 2.5% of the image kept as their average colour, near-identical ones merged, most common first.
     */
    private static synchronized List<Integer> measured(WallpaperManager wm, android.graphics.Bitmap screen) {
        int id = wm.getWallpaperId(WallpaperManager.FLAG_SYSTEM);
        if (measured != null && id == measuredId) return measured;
        android.graphics.Bitmap small = android.graphics.Bitmap.createScaledBitmap(screen, 72,
                Math.max(1, Math.round(72f * screen.getHeight() / screen.getWidth())), true);
        int n = small.getWidth() * small.getHeight();
        int[] px = new int[n];
        small.getPixels(px, 0, small.getWidth(), 0, 0, small.getWidth(), small.getHeight());
        small.recycle();
        long[] cnt = new long[512], sr = new long[512], sg = new long[512], sb = new long[512];
        for (int p : px) {
            int r = (p >> 16) & 255, g = (p >> 8) & 255, b = p & 255;
            int k = (r >> 5) << 6 | (g >> 5) << 3 | (b >> 5);
            cnt[k]++; sr[k] += r; sg[k] += g; sb[k] += b;
        }
        List<long[]> bins = new ArrayList<>();   // {count, r, g, b}
        for (int k = 0; k < 512; k++)
            if (cnt[k] >= n * 0.025) bins.add(new long[]{cnt[k], sr[k] / cnt[k], sg[k] / cnt[k], sb[k] / cnt[k]});
        Collections.sort(bins, new Comparator<long[]>() {
            @Override public int compare(long[] a, long[] b) { return Long.compare(b[0], a[0]); }
        });
        List<long[]> kept = new ArrayList<>();
        for (long[] b : bins) {
            long[] near = null;
            for (long[] k : kept) if (Math.abs(k[1] - b[1]) + Math.abs(k[2] - b[2]) + Math.abs(k[3] - b[3]) < 30) { near = k; break; }
            if (near == null) { kept.add(b.clone()); continue; }
            long t = near[0] + b[0];   // merge into the more common one, weighted
            for (int i = 1; i < 4; i++) near[i] = (near[i] * near[0] + b[i] * b[0]) / t;
            near[0] = t;
        }
        List<Integer> out = new ArrayList<>();
        for (long[] k : kept) out.add(Color.rgb((int) k[1], (int) k[2], (int) k[3]));
        measured = out;
        measuredId = id;
        return out;
    }

    /** Two tuned colours a person couldn't tell apart in a swatch. */
    static boolean close(int a, int b) {
        return Math.abs(Color.red(a) - Color.red(b)) + Math.abs(Color.green(a) - Color.green(b))
                + Math.abs(Color.blue(a) - Color.blue(b)) < 24;
    }

    /** A grey, near-black or near-white: too little colour to tune into a hue. */
    static boolean neutral(int c) { return c != 0 && chroma(c) < 0.08f; }

    /**
     * The hue, saturation and lightness shift the drawing uses for a picked colour. Colours are
     * brought to a lively saturation; greys keep only a hint of their tint, and keep some of their
     * own lightness so a silver and a graphite stay different.
     */
    static float[] tone(int colour) {
        float[] h = hsl(colour);
        if (neutral(colour)) return new float[]{h[0], clamp(chroma(colour) * 2.5f, 0.03f, 0.2f), (h[2] - 0.5f) * 0.24f};
        return new float[]{h[0], clamp(h[1] + 0.15f, 0.45f, 0.75f), 0};
    }

    /**
     * All of the wallpaper's main colours. getMainColors() is blocked for apps (hidden API), and
     * the public getters give only three, but toString() lists every main colour as ARGB hex
     * ("WallpaperColors: ff195362 ff64999e ... h: 6"), so read them from there. If that format
     * ever changes, fall back to the public primary / secondary / tertiary colours.
     */
    private static List<Integer> mainColours(WallpaperColors wc) {
        List<Integer> out = new ArrayList<>();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\b(ff[0-9a-fA-F]{6})\\b").matcher(String.valueOf(wc));
        while (m.find()) {
            int argb = (int) Long.parseLong(m.group(1), 16);
            if (!out.contains(argb)) out.add(argb);
        }
        if (out.isEmpty()) {
            for (Color col : new Color[]{wc.getPrimaryColor(), wc.getSecondaryColor(), wc.getTertiaryColor()}) {
                if (col != null && !out.contains(col.toArgb())) out.add(col.toArgb());
            }
        }
        return out;
    }

    /** Lit thirds on the dark or light card. */
    static int lit(int colour, boolean dark) {
        float[] t = tone(colour);
        return fromHsl(t[0], t[1], (dark ? 0.72f : 0.38f) + t[2]);
    }

    /** Empty thirds: the same hue, faint. */
    static int empty(int colour, boolean dark) {
        float[] t = tone(colour);
        return fromHsl(t[0], Math.min(t[1], 0.35f), dark ? 0.22f : 0.87f);
    }

    /** A plain name for the colour, from its hue. */
    static String name(int colour) {
        if (colour == 0) return "Plain";
        if (neutral(colour)) {
            float[] h = hsl(colour);
            boolean cool = chroma(colour) >= 0.02f && h[0] >= 180 && h[0] <= 300;
            // by lightness, so a wallpaper's several greys get different names ("Graphite" is
            // left to the Nothing background of that name)
            return h[2] > 0.82f ? "Pearl" : h[2] > 0.65f ? "Silver" : h[2] > 0.45f ? "Grey"
                    : h[2] > 0.28f ? (cool ? "Slate" : "Smoke") : h[2] > 0.12f ? "Charcoal" : "Black";
        }
        float hue = hsl(colour)[0];
        int[] at = {0, 20, 40, 60, 95, 150, 180, 205, 230, 265, 290, 320, 345};
        String[] names = {"Red", "Coral", "Amber", "Olive", "Sage", "Green", "Teal", "Steel", "Blue", "Indigo", "Violet", "Plum", "Rose"};
        int best = 0;
        for (int i = 1; i < at.length; i++) if (hueDistance(hue, at[i]) < hueDistance(hue, at[best])) best = i;
        return names[best];
    }

    // ---- colour maths

    static float chroma(int c) {
        float r = Color.red(c) / 255f, g = Color.green(c) / 255f, b = Color.blue(c) / 255f;
        return Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b));
    }

    private static float hueDistance(float a, float b) {
        float d = Math.abs(a - b) % 360;
        return Math.min(d, 360 - d);
    }

    private static float clamp(float v, float lo, float hi) { return Math.max(lo, Math.min(hi, v)); }

    /** {hue 0–360, saturation 0–1, lightness 0–1} */
    static float[] hsl(int c) {
        float r = Color.red(c) / 255f, g = Color.green(c) / 255f, b = Color.blue(c) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min;
        float l = (max + min) / 2, s = 0, h = 0;
        if (d > 0) {
            s = d / (1 - Math.abs(2 * l - 1));
            if (max == r) h = ((g - b) / d) % 6;
            else if (max == g) h = (b - r) / d + 2;
            else h = (r - g) / d + 4;
            h *= 60;
            if (h < 0) h += 360;
        }
        return new float[]{h, s, l};
    }

    static int fromHsl(float h, float s, float l) {
        float c = (1 - Math.abs(2 * l - 1)) * s, x = c * (1 - Math.abs((h / 60) % 2 - 1)), m = l - c / 2;
        float r, g, b;
        if (h < 60) { r = c; g = x; b = 0; }
        else if (h < 120) { r = x; g = c; b = 0; }
        else if (h < 180) { r = 0; g = c; b = x; }
        else if (h < 240) { r = 0; g = x; b = c; }
        else if (h < 300) { r = x; g = 0; b = c; }
        else { r = c; g = 0; b = x; }
        return Color.rgb(Math.round((r + m) * 255), Math.round((g + m) * 255), Math.round((b + m) * 255));
    }
}
