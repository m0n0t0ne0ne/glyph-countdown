package com.glyphcountdown.app;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.view.WindowInsetsController;

/**
 * App colours for the chosen theme (2.4): the widgets' Isometric Pad drafting colours. Up to 2.4.7
 * they were retinted from Settings › Widget colour; since 2.4.8 the app keeps the plain colours.
 * Settings › Theme picks Phone (follow the phone's Display › Appearance), Light or Dark.
 *
 * Drafting roles: pad (the page), ink (lettering and front edges), grid (the isometric ruling),
 * back (back edges, section labels), acc (the drafting red: picked unit, handle, dimension),
 * sub (secondary text), alarm (time's up and errors, always red whatever the widget colour).
 * The older role names (bg, fg, grey, ...) map onto these so every screen shares one set.
 */
final class Palette {
    static final String PHONE = "phone", LIGHT = "light", DARK = "dark";
    private static final String KEY = "theme";

    final boolean dark;
    final int colour;
    final int pad, ink, grid, back, acc, accText, sub, faint, rule, press, alarm;
    final int bg, fg, grey, light, dim, border, card, line, divider, unlit, ring, switchOff, redText;

    private Palette(boolean dark, int colour) {
        this.dark = dark;
        this.colour = colour;
        IsoPad.Ink c = IsoPad.base(dark, colour);
        pad = c.pad; ink = c.ink; grid = c.grid; back = c.back; acc = c.acc;
        sub = dark ? 0xFFA3ADB2 : 0xFF4E585C;                 // 4.5:1 or better on the pad
        faint = mix(ink, pad, dark ? .62f : .66f);            // digits not typed yet, disabled labels
        rule = mix(ink, pad, .35f);                           // hairlines between rows
        press = (grid & 0x00FFFFFF) | 0x66000000;
        alarm = dark ? 0xFFFF5A5A : 0xFFD62E2E;
        int t = acc;                                          // the red as small text: step toward ink to 4.5:1
        for (int i = 1; i <= 10 && contrast(t, pad) < 4.5; i++) t = mix(acc, ink, i / 10f);
        accText = t;
        bg = pad; fg = ink; grey = sub; light = sub; dim = faint; border = ink; card = pad;
        line = rule; divider = rule; unlit = grid; ring = back; switchOff = faint; redText = alarm;
    }

    /** WCAG contrast ratio of two opaque colours. */
    static double contrast(int a, int b) {
        double la = lum(a), lb = lum(b);
        return (Math.max(la, lb) + .05) / (Math.min(la, lb) + .05);
    }

    private static double lum(int c) {
        double[] v = {((c >> 16) & 0xFF) / 255.0, ((c >> 8) & 0xFF) / 255.0, (c & 0xFF) / 255.0};
        for (int i = 0; i < 3; i++) v[i] = v[i] <= .03928 ? v[i] / 12.92 : Math.pow((v[i] + .055) / 1.055, 2.4);
        return .2126 * v[0] + .7152 * v[1] + .0722 * v[2];
    }

    /** a toward b by t (0 = a, 1 = b), opaque. */
    static int mix(int a, int b, float t) {
        int r = Math.round(((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = Math.round(((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = Math.round((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /** "phone", "light" or "dark". */
    static String choice(Context c) {
        return c.getSharedPreferences("timer", Context.MODE_PRIVATE).getString(KEY, PHONE);
    }

    static void setChoice(Context c, String value) {
        c.getSharedPreferences("timer", Context.MODE_PRIVATE).edit().putString(KEY, value).apply();
    }

    static boolean phoneIsDark(Context c) {
        return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    static boolean isDark(Context c) {
        String ch = choice(c);
        if (DARK.equals(ch)) return true;
        if (LIGHT.equals(ch)) return false;
        return phoneIsDark(c);
    }

    /**
     * The app's colours: always the plain drafting colours for the theme. Since 2.4.8 the widget
     * colour (Lines) and the Z colour tint only the widgets, never the app's pages.
     */
    static Palette of(Context c) { return new Palette(isDark(c), 0); }

    /** Same as of(): kept for the Widget colour page, which must never take the picked colour. */
    static Palette plain(Context c) { return of(c); }

    /** True when the theme changed since this palette was made: redraw the screen. */
    boolean stale(Context c) { return isDark(c) != dark; }

    /** Dark status and navigation bar icons on the light theme. */
    static void applyBars(Activity a, Palette p) {
        try {
            WindowInsetsController ic = a.getWindow().getInsetsController();
            int flags = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            if (ic != null) ic.setSystemBarsAppearance(p.dark ? 0 : flags, flags);
        } catch (Throwable ignored) {}
    }
}
