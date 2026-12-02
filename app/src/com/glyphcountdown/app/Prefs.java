package com.glyphcountdown.app;

import android.content.Context;
import android.content.SharedPreferences;

/** On/off settings from the Settings screen. */
final class Prefs {
    static final String TRANSLUCENT = "widget_translucent", GRAPHITE = "widget_graphite",
            VIBRATE = "alarm_vibrate", SCREEN_OFF_ONLY = "matrix_screen_off_only", SYNC = "anim_sync",
            DIM = "anim_dim", PICKUP_DISMISS = "pickup_dismiss";
    private static final String ANIM = "times_up_animation";

    private Prefs() {}

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences("timer", Context.MODE_PRIVATE);
    }

    static boolean get(Context c, String key) {
        return p(c).getBoolean(key, !TRANSLUCENT.equals(key) && !GRAPHITE.equals(key)); // all on but translucency and 2.4.2's graphite
    }

    static void set(Context c, String key, boolean on) {
        p(c).edit().putBoolean(key, on).apply();
    }

    /** The time's-up animation chosen in Settings (one of MorphEngine.NAMES). */
    static String anim(Context c) {
        String a = p(c).getString(ANIM, MorphEngine.DEFAULT);
        for (String n : MorphEngine.NAMES) if (n.equals(a)) return a;
        return MorphEngine.DEFAULT;
    }

    static void setAnim(Context c, String name) {
        p(c).edit().putString(ANIM, name).apply();
    }

    /** What the matrix shows while counting down (one of CountdownStyles.NAMES). */
    static String style(Context c) {
        String s = p(c).getString("countdown_style", CountdownStyles.RING);
        return CountdownStyles.known(s) ? s : CountdownStyles.RING;
    }

    static void setStyle(Context c, String name) {
        p(c).edit().putString("countdown_style", name).apply();
    }

    /** Colour for the widgets' pills and ring, picked from the wallpaper; 0 = white (default). */
    static int widgetColour(Context c) {
        return p(c).getInt("widget_colour", 0);
    }

    static void setWidgetColour(Context c, int colour) {
        p(c).edit().putInt("widget_colour", colour).remove("widget_wallpaper_colours").apply();
    }

    /** The Z dimension's colour on the widgets (one of WidgetColours.Z_NAMES), or "" for Plain's red. */
    static String widgetZ(Context c) {
        return p(c).getString("widget_z", "");
    }

    static void setWidgetZ(Context c, String name) {
        p(c).edit().putString("widget_z", name).apply();
    }

    /** Classic Z (Widget colour › Z): the 2.4.6 dimension, drawn on the line with end ticks. Off by default. */
    static boolean classicZ(Context c) {
        return p(c).getBoolean("z_classic", false);
    }

    static void setClassicZ(Context c, boolean on) {
        p(c).edit().putBoolean("z_classic", on).apply();
    }

    /** Widget background (Settings › Widget colour › Background): one of the BG_ sentinels, or a
     *  wallpaper colour as an opaque ARGB int. */
    static final int BG_PAD = 0, BG_GRAPHITE = 1, BG_CARBON = 2, BG_WHITE = 3, BG_BLUR = 4;

    /** A wallpaper colour rather than one of the BG_ choices (those are 0..4; colours are opaque ARGB). */
    static boolean isWallpaperBackground(int bg) { return bg < BG_PAD || bg > BG_BLUR; }

    static int widgetBackground(Context c) {
        SharedPreferences s = p(c);
        if (!s.contains("widget_bg")) return s.getBoolean(GRAPHITE, false) ? BG_GRAPHITE : BG_PAD; // 2.4.2's switch
        return s.getInt("widget_bg", BG_PAD);
    }

    static void setWidgetBackground(Context c, int bg) {
        p(c).edit().putInt("widget_bg", bg).apply();
    }

    /** The isometric grid on the widget card; 2.4.2's Graphite switch meant no grid. */
    static boolean widgetGrid(Context c) {
        SharedPreferences s = p(c);
        if (!s.contains("widget_grid")) return !s.getBoolean(GRAPHITE, false);
        return s.getBoolean("widget_grid", true);
    }

    static void setWidgetGrid(Context c, boolean on) {
        p(c).edit().putBoolean("widget_grid", on).apply();
    }

    /** Where a widget sits on screen (from its last tap), for Background › Blur. Null if not known yet. */
    static android.graphics.Rect widgetBounds(Context c, int id) {
        String s = p(c).getString("wb_" + id, null);
        return s == null ? null : android.graphics.Rect.unflattenFromString(s);
    }

    static void setWidgetBounds(Context c, int id, android.graphics.Rect r) {
        p(c).edit().putString("wb_" + id, r.flattenToString()).apply();
    }

    /** How far "Dim with notes" dims, 0..100 (default 80). */
    static int dimDepth(Context c) {
        return Math.max(0, Math.min(100, p(c).getInt("anim_dim_depth", 80)));
    }

    static void setDimDepth(Context c, int pct) {
        p(c).edit().putInt("anim_dim_depth", Math.max(0, Math.min(100, pct))).apply();
    }
}
