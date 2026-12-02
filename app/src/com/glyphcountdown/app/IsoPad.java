package com.glyphcountdown.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * "Isometric Pad" widgets (2.3): the time drawn as a hairline wireframe solid on an isometric
 * drafting pad. The extrusion depth is the time left, so the digits flatten into the page as the
 * timer runs; on the 2×2 a red dimension line (Z) measures it and a ruled table gives LEFT / SET.
 *
 * Geometry is in design units: the 2×2 is 170 square, the 2×1 170 × 80, the 1×1 80 round, scaled
 * by k to the real widget. Lettering is seven-segment, drawn as lines, so it stays crisp at any size.
 * Direction contract: .impeccable/surfaces/app-src-com-glyphcountdown-app-widgetrenderer-java.md
 */
final class IsoPad {
    private IsoPad() {}

    /** Drafting colours for one theme, optionally retinted from the picked widget colour. */
    static final class Ink {
        int pad, ink, grid, back, acc, sub, alpha = 0xFF;
        /** Widget colour › Classic Z: the 2.4.6 dimension. */
        boolean classicZ;
        /** Background › Blur: the frosted wallpaper patch drawn as the card, or null. */
        Bitmap frost;
    }

    /** The card colour for a background choice (Prefs.BG_*), or 0 for the drafting pad. */
    static int card(int bg) {
        switch (bg) {
            case Prefs.BG_PAD: return 0;
            case Prefs.BG_GRAPHITE: return 0xFF303031;   // Nothing's widget grey
            case Prefs.BG_BLUR: return 0xFF303031;       // until the wallpaper can be read: Graphite
            case Prefs.BG_CARBON: return 0xFF1B1B1C;     // Nothing's darker card
            case Prefs.BG_WHITE: return 0xFFEDEDEE;
            default: return 0xFF000000 | bg;             // a wallpaper colour
        }
    }

    static boolean lightCard(int card) {
        return (0.299f * Color.red(card) + 0.587f * Color.green(card) + 0.114f * Color.blue(card)) / 255f > .55f;
    }

    /** z: the Z colour picked on the Widget colour page (WidgetColours.Z_NAMES), or "" for Plain's red. */
    static Ink ink(boolean dark, int colour, String z, boolean translucent, int bg, boolean grid, TimerState st) {
        int card = card(bg);
        if (card != 0) dark = !lightCard(card);   // the drawing turns dark on a light card
        Ink c = base(dark, colour);
        int zc = WidgetColours.z(z, dark);
        if (zc != 0) c.acc = zc;
        if (card != 0) {
            c.pad = card;
            c.grid = mix(card, c.ink, .14f);
        }
        if (!grid) c.grid = 0;
        if (st.mode == TimerState.PAUSE) { c.ink = c.sub; c.acc = c.sub; c.back = dark ? 0xFF3A4448 : 0xFFB9C2C6; }
        if (st.mode == TimerState.DONE) {
            int red = dark ? 0xFFFF5A5A : 0xFFD62E2E;
            c.ink = red; c.acc = red; c.back = dark ? 0xFF7A2A2A : 0xFFF0A3A3;
            c.alpha = st.blink ? 0xFF : 0x48;   // pulses with the alarm
        }
        if (translucent) c.pad = (c.pad & 0x00FFFFFF) | 0xA0000000;
        return c;
    }

    /** The drafting colours with no timer state: shared by the widgets and the app's screens (Palette). */
    static Ink base(boolean dark, int colour) {
        Ink c = new Ink();
        if (colour == 0) {
            if (dark) { c.pad = 0xFF14191B; c.ink = 0xFFE9EEF0; c.grid = 0xFF24434D; c.back = 0xFF4F8797; c.acc = 0xFFFF7A52; c.sub = 0xFF8E9AA0; }
            else { c.pad = 0xFFEEF2F3; c.ink = 0xFF1F2427; c.grid = 0xFFA9D3E0; c.back = 0xFF7FB3C4; c.acc = 0xFFD64B2A; c.sub = 0xFF5A6468; }
        } else {
            // the accent (the Z dimension, the picked unit) stays Plain's red-orange whatever the colour;
            // greys stay grey, with their own lightness
            float[] t = WidgetColours.tone(colour);
            float h = t[0], s = t[1], k = t[2];
            if (dark) {
                c.pad = WidgetColours.fromHsl(h, .15f, .09f); c.ink = 0xFFE9EEF0; c.grid = WidgetColours.fromHsl(h, .35f, .24f);
                c.back = WidgetColours.fromHsl(h, s, .48f + k); c.acc = 0xFFFF7A52; c.sub = 0xFF8E9AA0;
            } else {
                c.pad = WidgetColours.fromHsl(h, .18f, .95f); c.ink = 0xFF1F2427; c.grid = WidgetColours.fromHsl(h, .45f, .80f);
                c.back = WidgetColours.fromHsl(h, s, .62f + k); c.acc = 0xFFD64B2A; c.sub = 0xFF5A6468;
            }
        }
        return c;
    }

    private static int mix(int a, int b, float t) {
        return 0xFF000000
                | Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * t) << 16
                | Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * t) << 8
                | Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t);
    }

    /** Fraction of the time left: full while setting, empty at time's up. */
    static float frac(TimerState st) {
        if (st.mode == TimerState.SET) return 1f;
        if (st.mode == TimerState.DONE || st.totalMs <= 0) return 0f;
        return Math.max(0f, Math.min(1f, st.remainingNow() / (float) st.totalMs));
    }

    static void draw(Context ctx, Canvas cv, int kind, int w, int h, TimerState st, Ink c) {
        long secs = st.displaySeconds();
        long hh = secs / 3600, mm = (secs % 3600) / 60, ss = secs % 60;
        String time = hh > 0 ? hh + ":" + two(mm) : mm + ":" + two(ss);
        long set = st.mode == TimerState.SET ? st.setSeconds() : st.totalMs / 1000;
        float f = frac(st);
        Paint mono = new Paint(Paint.ANTI_ALIAS_FLAG);
        mono.setTypeface(Fonts.mono(ctx));

        if (kind == WidgetRenderer.K4) {
            float k = Math.min(w, h) / 170f, ox = (w - 170 * k) / 2, oy = (h - 170 * k) / 2;
            pad(cv, w, h, 22 * Math.min(w, h) / 170f, c, k, false);
            // room on the right for the Z dimension: extension lines, dots and the Z past the back corner
            float maxD = 18, s = fit(time, 24, 150 - 20 - maxD * .866f - (c.classicZ ? 10 : 20));
            float d = maxD * f, x0 = 20, y0 = 46;
            wire(cv, time, ox + x0 * k, oy + y0 * k, s * k, d * k, 2.6f * k, c);
            float fx = ox + (x0 + width(time, s)) * k;   // the last digit's front top-right corner
            if (d > .5f) dimension(cv, fx, oy + y0 * k, fx + d * .866f * k, oy + (y0 - d * .5f) * k, k, c, mono);
            // ruled table: LEFT and SET, right-aligned like a running-time list
            text(cv, mono, "LEFT", ox + 20 * k, oy + 124 * k, 8 * k, c.ink, c.alpha, false);
            text(cv, mono, time, ox + 150 * k, oy + 124 * k, 8 * k, c.ink, c.alpha, true);
            rule(cv, ox + 20 * k, ox + 150 * k, oy + 128 * k, k, c);
            text(cv, mono, "SET", ox + 20 * k, oy + 140 * k, 8 * k, c.sub, c.alpha, false);
            text(cv, mono, fmt(set), ox + 150 * k, oy + 140 * k, 8 * k, c.sub, c.alpha, true);
            rule(cv, ox + 20 * k, ox + 150 * k, oy + 144 * k, k, c);
            text(cv, mono, "Z = TIME LEFT", ox + 20 * k, oy + 160 * k, 7 * k, c.sub, c.alpha, false);
        } else if (kind == WidgetRenderer.K2) {
            float k = Math.min(w / 170f, h / 80f), ox = (w - 170 * k) / 2, oy = (h - 80 * k) / 2;
            pad(cv, w, h, 18 * Math.min(w / 170f, h / 80f), c, k, false);
            float maxD = 12, s = fit(time, 18, 110 - 14 - maxD * .866f);
            wire(cv, time, ox + 14 * k, oy + 20 * k, s * k, maxD * f * k, 2.2f * k, c);
            text(cv, mono, "SET", ox + 156 * k, oy + 34 * k, 7 * k, c.sub, c.alpha, true);
            text(cv, mono, fmt(set), ox + 156 * k, oy + 48 * k, 8 * k, c.sub, c.alpha, true);
        } else {
            float size = Math.min(w, h), k = size / 80f, ox = (w - size) / 2, oy = (h - size) / 2;
            pad(cv, w, h, size / 2, c, k, true);
            // one number: hours, else minutes, else seconds in the last minute
            String one = hh > 0 ? String.valueOf(hh) : mm > 0 ? String.valueOf(mm) : String.valueOf(ss);
            float s = one.length() == 1 ? 18 : 12, d = 12 * f;
            float x = 40 - (width(one, s) + d * .866f) / 2;
            wire(cv, one, ox + x * k, oy + (22 + d * .25f) * k, s * k, d * k, 2.4f * k, c);
            String unit = hh > 0 ? "HR" : mm > 0 ? "MIN" : "SEC";
            mono.setTextSize(6.5f * k);
            mono.setTextAlign(Paint.Align.CENTER);
            mono.setColor(withAlpha(c.sub, c.alpha));
            cv.drawText(unit, ox + 40 * k, oy + 70 * k, mono);
        }
    }

    // ---- the pad: card, isometric grid ----------------------------------------------------

    private static void pad(Canvas cv, int w, int h, float r, Ink c, float k, boolean round) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(c.pad);
        Path clip = new Path();
        if (round) clip.addCircle(w / 2f, h / 2f, Math.min(w, h) / 2f, Path.Direction.CW);
        else clip.addRoundRect(new RectF(0, 0, w, h), r, r, Path.Direction.CW);
        if (c.frost != null) {   // Background › Blur
            cv.save();
            cv.clipPath(clip);
            cv.drawBitmap(c.frost, null, new RectF(0, 0, w, h), new Paint(Paint.FILTER_BITMAP_FLAG));
            cv.restore();
        } else {
            cv.drawPath(clip, p);
        }
        if (c.grid == 0) return;   // Grid off
        cv.save();
        cv.clipPath(clip);
        p.setColor(c.grid);
        p.setAlpha(150);
        p.setStrokeWidth(Math.max(1f, .5f * k));
        float step = 10 * k, tan = 1.732f;
        for (float x = -h * tan; x < w + h * tan; x += step) {
            cv.drawLine(x, 0, x + h * tan, h, p);
            cv.drawLine(x, 0, x - h * tan, h, p);
        }
        cv.restore();
    }

    // ---- seven-segment lettering drawn as an extruded wireframe ----------------------------

    private static final float[][] SEG = {
            {0, 0, 1, 0}, {1, 0, 1, 1}, {1, 1, 1, 2}, {0, 2, 1, 2}, {0, 1, 0, 2}, {0, 0, 0, 1}, {0, 1, 1, 1}}; // a..g
    private static final String[] DIG = {"abcdef", "bc", "abged", "abgcd", "fgbc", "afgcd", "afgedc", "abc", "abcdefg", "abcdfg"};

    /**
     * Spacing follows the characters shown, so there is never a hole: a digit advances its width
     * plus a gap; a 1 is a single stroke, so it takes only the gap; the colon's dots sit at
     * COLON_DOT from where the next digit starts, with the same gap either side.
     */
    static final float DIGIT_ADV = 1.45f, ONE_ADV = .45f, COLON_ADV = .35f, COLON_DOT = -.05f;

    static float adv(char ch) { return ch == ':' ? COLON_ADV : ch == '1' ? ONE_ADV : DIGIT_ADV; }

    /** Where character i starts. */
    static float at(String t, int i, float s) {
        float x = 0;
        for (int k = 0; k < i; k++) x += adv(t.charAt(k)) * s;
        return x;
    }

    /** The left and right of character i's visible strokes. */
    static float left(String t, int i, float s) { return at(t, i, s) + (t.charAt(i) == ':' ? COLON_DOT * s : 0); }
    static float right(String t, int i, float s) {
        char ch = t.charAt(i);
        return at(t, i, s) + (ch == ':' ? COLON_DOT : ch == '1' ? 0 : 1) * s;
    }

    static float width(String t, float s) {
        float w = 0;
        for (char ch : t.toCharArray()) w += adv(ch) * s;
        return w - .45f * s;
    }

    private static float fit(String t, float s, float room) {
        return Math.min(s, s * room / width(t, s));
    }

    /** Front edges heavy in ink, back edges and the connectors between them in pale blue. */
    private static void wire(Canvas cv, String t, float x0, float y0, float s, float d, float fw, Ink c) {
        int[] inks = new int[t.length()];
        java.util.Arrays.fill(inks, c.ink);
        wire(cv, t, x0, y0, s, d, fw, inks, c.back, c.alpha);
    }

    /** As above, with an ink per character (the app's timer screen greys digits not yet typed). */
    static void wire(Canvas cv, String t, float x0, float y0, float s, float d, float fw, int[] inks, int backCol, int alpha) {
        float dx = d * .866f, dy = -d * .5f;
        Paint back = stroke(withAlpha(backCol, alpha), Math.max(1f, fw * .35f));
        Paint conn = stroke(withAlpha(backCol, alpha), Math.max(1f, fw * .23f));
        Paint front = stroke(withAlpha(inks[0], alpha), fw);
        front.setStrokeCap(Paint.Cap.SQUARE);
        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int pass = 0; pass < 3; pass++) {
            float x = x0;
            for (int i = 0; i < t.length(); i++) {
                char ch = t.charAt(i);
                front.setColor(withAlpha(inks[i], alpha));
                dot.setColor(withAlpha(inks[i], alpha));
                if (ch == ':') {
                    if (pass == 2) {
                        cv.drawCircle(x + COLON_DOT * s, y0 + .6f * s, fw * .8f, dot);
                        cv.drawCircle(x + COLON_DOT * s, y0 + 1.4f * s, fw * .8f, dot);
                    }
                    x += COLON_ADV * s;
                    continue;
                }
                float lx = ch == '1' ? x - s : x;   // a 1's strokes sit on the left of its slot
                for (char sg : DIG[ch - '0'].toCharArray()) {
                    float[] q = SEG[sg - 'a'];
                    float ax = lx + q[0] * s, ay = y0 + q[1] * s, bx = lx + q[2] * s, by = y0 + q[3] * s;
                    if (pass == 0 && d > .3f) cv.drawLine(ax + dx, ay + dy, bx + dx, by + dy, back);
                    if (pass == 1 && d > .3f) { cv.drawLine(ax, ay, ax + dx, ay + dy, conn); cv.drawLine(bx, by, bx + dx, by + dy, conn); }
                    if (pass == 2) cv.drawLine(ax, ay, bx, by, front);
                }
                x += adv(ch) * s;
            }
        }
    }

    /**
     * The Z dimension (2.4.7), measuring the depth between the last digit's front top-right corner
     * (fx, fy) and its back one (bx, by): a thin extension line runs straight right from each corner
     * to a dot, a solid line joins the dots along the depth, and the Z sits past the back dot, clear
     * of every stroke.
     */
    private static void dimension(Canvas cv, float fx, float fy, float bx, float by, float k, Ink c, Paint mono) {
        int col = withAlpha(c.acc, c.alpha);
        zDimension(cv, fx, fy, bx, by, k, col, col, mono, c.classicZ);
    }

    /**
     * The Z dimension, shared by the widgets and the app's timer screen. k: pixels per design unit.
     * classic: the 2.4.6 drawing (Widget colour › Classic Z): the line 5 units right of the front
     * corner, parallel to the depth, with end ticks and the Z beside its middle.
     */
    static void zDimension(Canvas cv, float fx, float fy, float bx, float by, float k, int col, int textCol, Paint mono, boolean classic) {
        if (classic) {
            float x1 = fx + 5 * k, y1 = fy, x2 = bx + 5 * k, y2 = by;
            Paint p = stroke(col, Math.max(1f, .8f * k));
            double a = Math.atan2(y2 - y1, x2 - x1);
            float nx = (float) -Math.sin(a) * 3 * k, ny = (float) Math.cos(a) * 3 * k;
            cv.drawLine(x1, y1, x2, y2, p);
            cv.drawLine(x1 - nx, y1 - ny, x1 + nx, y1 + ny, p);
            cv.drawLine(x2 - nx, y2 - ny, x2 + nx, y2 + ny, p);
            mono.setTextSize(6.5f * k);
            mono.setColor(textCol);
            mono.setTextAlign(Paint.Align.LEFT);
            cv.drawText("Z", (x1 + x2) / 2 + 4 * k, (y1 + y2) / 2 - 3 * k, mono);
            return;
        }
        Paint ext = stroke(col, Math.max(1f, .5f * k));
        float gap = 1.5f * k, off = 12 * k;   // 2.4.10: 12 units (was 8)
        cv.drawLine(fx + gap, fy, fx + off, fy, ext);
        cv.drawLine(bx + gap, by, bx + off, by, ext);
        float ax = fx + off, ay = fy, cx = bx + off, cy = by;
        cv.drawLine(ax, ay, cx, cy, stroke(col, Math.max(1f, .8f * k)));
        Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
        dot.setColor(col);
        cv.drawCircle(ax, ay, 1.5f * k, dot);
        cv.drawCircle(cx, cy, 1.5f * k, dot);
        float len = (float) Math.hypot(cx - ax, cy - ay), ux = len > 0 ? (cx - ax) / len : 1, uy = len > 0 ? (cy - ay) / len : 0;
        float zx = cx + ux * 7.5f * k, zy = cy + uy * 7.5f * k, size = 8.5f * k;
        mono.setTextSize(size);
        mono.setColor(textCol);
        mono.setTextAlign(Paint.Align.CENTER);
        cv.drawText("Z", zx, zy + size * .35f, mono);   // centred on the point, past the back dot
    }

    private static void rule(Canvas cv, float x1, float x2, float y, float k, Ink c) {
        cv.drawLine(x1, y, x2, y, stroke(withAlpha(c.ink, c.alpha), Math.max(1f, .5f * k)));
    }

    private static void text(Canvas cv, Paint p, String s, float x, float y, float size, int col, int alpha, boolean right) {
        p.setTextSize(size);
        p.setColor(withAlpha(col, alpha));
        p.setTextAlign(right ? Paint.Align.RIGHT : Paint.Align.LEFT);
        cv.drawText(s, x, y, p);
    }

    private static Paint stroke(int col, float wd) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setColor(col);
        p.setStrokeWidth(wd);
        return p;
    }

    private static int withAlpha(int color, int alpha) {
        if (alpha >= 0xFF) return color;
        return (((color >>> 24) * alpha / 0xFF) << 24) | (color & 0xFFFFFF);
    }

    private static String two(long n) { return n < 10 ? "0" + n : String.valueOf(n); }

    static String fmt(long sec) {
        long h = sec / 3600, m = (sec % 3600) / 60, s = sec % 60;
        return h > 0 ? h + ":" + two(m) + ":" + two(s) : m + ":" + two(s);
    }
}
