package com.glyphcountdown.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The drafting kit the app's screens are drawn with (2.4), so they match the Isometric Pad widgets:
 * the ruled isometric ground, outlined and filled buttons, ruled rows, switches,
 * radios, drawn icons and the Glyph Matrix drawn as dots of ink on the pad.
 * Direction contract: .impeccable/surfaces/app-src-com-glyphcountdown-app-mainactivity-java.md
 */
final class Pad {
    private Pad() {}

    static final float RADIUS_DP = 12;

    // ---- the ground: pad colour ruled with a ±30° isometric grid ---------------------------

    static Drawable ground(Palette p, float dp) { return new Ground(p, dp); }

    private static final class Ground extends Drawable {
        private final Paint fill = new Paint(), line = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float step;

        Ground(Palette p, float dp) {
            fill.setColor(p.pad);
            line.setColor(p.grid);
            line.setAlpha(p.dark ? 170 : 140);
            line.setStrokeWidth(Math.max(1f, .6f * dp));
            step = 16 * dp;
        }

        @Override public void draw(Canvas c) {
            Rect b = getBounds();
            c.drawRect(b, fill);
            float w = b.width(), h = b.height(), tan = 1.732f, run = h * tan;
            // lines anchored to the top-left so the ruling doesn't shift between screens
            for (float x = (float) Math.floor((b.left - run) / step) * step; x < b.right + run; x += step) {
                c.drawLine(x, b.top, x + run, b.top + h, line);
                c.drawLine(x, b.top, x - run, b.top + h, line);
            }
        }

        @Override public void setAlpha(int a) {}
        @Override public void setColorFilter(ColorFilter f) {}
        @Override public int getOpacity() { return PixelFormat.OPAQUE; }
    }

    // ---- buttons and rows -------------------------------------------------------------------

    /** Outlined button: pad fill, ink hairline, 12 dp corners. Faint outline while disabled. */
    static Drawable outlined(Palette p, float dp, boolean enabled) {
        GradientDrawable d = shape(p.pad, RADIUS_DP * dp);
        d.setStroke(Math.max(1, Math.round(1.2f * dp)), enabled ? p.ink : p.faint);
        return ripple(p, d);
    }

    /** Filled button in the given colour, 12 dp corners. */
    static Drawable filled(Palette p, float dp, int colour) {
        return ripple(p, shape(colour, RADIUS_DP * dp));
    }

    /** A ruled row: transparent, with an ink hairline along the bottom. */
    static Drawable ruled(Palette p, float dp) {
        return ripple(p, new Rule(p.rule, Math.max(1f, .8f * dp)));
    }

    static Drawable ripple(Palette p, Drawable content) {
        return new RippleDrawable(ColorStateList.valueOf(p.press), content, null);
    }

    private static GradientDrawable shape(int fill, float r) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(r);
        d.setColor(fill);
        return d;
    }

    private static final class Rule extends Drawable {
        private final Paint p = new Paint();
        private final float w;
        Rule(int colour, float w) { p.setColor(colour); this.w = w; }
        @Override public void draw(Canvas c) {
            Rect b = getBounds();
            c.drawRect(b.left, b.bottom - w, b.right, b.bottom, p);
        }
        @Override public void setAlpha(int a) {}
        @Override public void setColorFilter(ColorFilter f) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    // ---- text ------------------------------------------------------------------------------

    static TextView text(Context c, String s, float sp, int colour, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(colour);
        t.setTypeface(bold ? Fonts.monoBold(c) : Fonts.mono(c));
        t.setIncludeFontPadding(false);
        return t;
    }

    /** Page title in the header row. */
    static TextView title(Context c, Palette p, String s) {
        TextView t = text(c, s, 24, p.ink, true);
        t.setSingleLine(true);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        return t;
    }

    /** Header: a drawn back arrow (48 dp target) and the page title. */
    static LinearLayout header(final android.app.Activity a, Palette p, String title, String backLabel, float dp) {
        LinearLayout h = new LinearLayout(a);
        h.setGravity(Gravity.CENTER_VERTICAL);
        Icon back = new Icon(a, p, Icon.BACK);
        back.setContentDescription(backLabel);
        back.setBackground(ripple(p, null));
        back.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { a.finish(); }
        });
        LinearLayout.LayoutParams bl = new LinearLayout.LayoutParams(Math.round(48 * dp), Math.round(48 * dp));
        bl.leftMargin = -Math.round(14 * dp);
        h.addView(back, bl);
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(0, -2, 1);
        tl.leftMargin = Math.round(2 * dp);
        h.addView(title(a, p, title), tl);
        return h;
    }

    // ---- drawn controls --------------------------------------------------------------------

    /** Hairline icons: back arrow, chevron, gear, reset, delete, play, stop. */
    static final class Icon extends View {
        static final int BACK = 0, CHEVRON = 1, GEAR = 2, RESET = 3, DELETE = 4, PLAY = 5, STOP = 6;
        final int kind;
        int colour;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final RectF oval = new RectF();
        private final float dp;

        Icon(Context c, Palette pal, int kind) {
            super(c);
            this.kind = kind;
            dp = c.getResources().getDisplayMetrics().density;
            colour = kind == CHEVRON ? pal.sub : pal.ink;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.SQUARE);
            p.setStrokeJoin(Paint.Join.MITER);
            if (kind != CHEVRON) { setClickable(true); setFocusable(true); }
            else setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void setColour(int c) { colour = c; invalidate(); }

        @Override protected void onDraw(Canvas c) {
            float s = 24 * dp, x0 = (getWidth() - s) / 2, y0 = (getHeight() - s) / 2, u = s / 24f;
            p.setColor(colour);
            p.setStrokeWidth(1.8f * dp);
            p.setStyle(Paint.Style.STROKE);
            path.reset();
            switch (kind) {
                case BACK:
                    path.moveTo(x0 + 15 * u, y0 + 5 * u); path.lineTo(x0 + 8 * u, y0 + 12 * u); path.lineTo(x0 + 15 * u, y0 + 19 * u);
                    c.drawPath(path, p);
                    break;
                case CHEVRON:
                    path.moveTo(x0 + 9 * u, y0 + 6 * u); path.lineTo(x0 + 15 * u, y0 + 12 * u); path.lineTo(x0 + 9 * u, y0 + 18 * u);
                    c.drawPath(path, p);
                    break;
                case GEAR: {
                    float cx = x0 + 12 * u, cy = y0 + 12 * u;
                    c.drawCircle(cx, cy, 3 * u, p);
                    c.drawCircle(cx, cy, 6.6f * u, p);
                    p.setStrokeWidth(2.4f * dp);
                    p.setStrokeCap(Paint.Cap.BUTT);
                    for (int i = 0; i < 8; i++) {
                        double a = i * Math.PI / 4;
                        float sx = (float) Math.sin(a), sy = (float) Math.cos(a);
                        c.drawLine(cx + sx * 6.6f * u, cy + sy * 6.6f * u, cx + sx * 9.8f * u, cy + sy * 9.8f * u, p);
                    }
                    p.setStrokeCap(Paint.Cap.SQUARE);
                    break;
                }
                case RESET: {
                    float cx = x0 + 12 * u, cy = y0 + 12 * u, r = 7.5f * u;
                    oval.set(cx - r, cy - r, cx + r, cy + r);
                    c.drawArc(oval, 200, 290, false, p);
                    double a = Math.toRadians(200);
                    float ax = cx + (float) Math.cos(a) * r, ay = cy + (float) Math.sin(a) * r;
                    path.moveTo(ax - .4f * u, ay - 5.5f * u); path.lineTo(ax, ay); path.lineTo(ax + 5.2f * u, ay - 1.2f * u);
                    c.drawPath(path, p);
                    break;
                }
                case DELETE:
                    path.moveTo(x0 + 21 * u, y0 + 5 * u); path.lineTo(x0 + 9 * u, y0 + 5 * u); path.lineTo(x0 + 3 * u, y0 + 12 * u);
                    path.lineTo(x0 + 9 * u, y0 + 19 * u); path.lineTo(x0 + 21 * u, y0 + 19 * u); path.close();
                    c.drawPath(path, p);
                    c.drawLine(x0 + 12 * u, y0 + 9 * u, x0 + 18 * u, y0 + 15 * u, p);
                    c.drawLine(x0 + 18 * u, y0 + 9 * u, x0 + 12 * u, y0 + 15 * u, p);
                    break;
                case PLAY:
                    p.setStyle(Paint.Style.FILL);
                    path.moveTo(x0 + 8 * u, y0 + 6 * u); path.lineTo(x0 + 18 * u, y0 + 12 * u); path.lineTo(x0 + 8 * u, y0 + 18 * u); path.close();
                    c.drawPath(path, p);
                    break;
                case STOP:
                    p.setStyle(Paint.Style.FILL);
                    c.drawRect(x0 + 7 * u, y0 + 7 * u, x0 + 17 * u, y0 + 17 * u, p);
                    break;
            }
        }
    }

    /** Switch: an outlined track; on, it fills with ink and the knob turns pad-coloured. */
    static final class Switch extends View {
        boolean on, enabled = true;
        private final Palette pal;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final float dp;

        Switch(Context c, Palette pal, boolean on) {
            super(c);
            this.pal = pal;
            this.on = on;
            dp = c.getResources().getDisplayMetrics().density;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO); // the row speaks for it
        }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), sw = 1.2f * dp;
            int ink = enabled ? pal.ink : pal.faint;
            r.set(sw / 2, sw / 2, w - sw / 2, h - sw / 2);
            p.setStyle(Paint.Style.FILL);
            p.setColor(on ? ink : pal.pad);
            c.drawRoundRect(r, h / 2, h / 2, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(sw);
            p.setColor(ink);
            c.drawRoundRect(r, h / 2, h / 2, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(on ? pal.pad : pal.sub);
            float kr = h / 2 - 5 * dp;
            c.drawCircle(on ? w - h / 2 : h / 2, h / 2, on ? kr : kr - dp, p);
        }
    }

    /** Radio: an ink ring; picked, a red ring with a red centre, like the drafting red elsewhere. */
    static final class Radio extends View {
        boolean on;
        private final Palette pal;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float dp;

        Radio(Context c, Palette pal, boolean on) {
            super(c);
            this.pal = pal;
            this.on = on;
            dp = c.getResources().getDisplayMetrics().density;
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        @Override protected void onDraw(Canvas c) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.4f * dp);
            p.setColor(on ? pal.acc : pal.sub);
            c.drawCircle(cx, cy, Math.min(cx, cy) - dp, p);
            if (on) {
                p.setStyle(Paint.Style.FILL);
                c.drawCircle(cx, cy, 4.5f * dp, p);
            }
        }
    }

    // ---- the Glyph Matrix, drawn as ink dots on the pad ------------------------------------

    /**
     * Draws a round matrix of n × n LEDs inside a circle of radius r: the disc in pad colour with an
     * ink hairline, each LED a dot from grid colour (off) to ink (full) by its brightness 0..1.
     */
    static void matrix(Canvas c, Paint p, Palette pal, double[] v, int n, float cx, float cy, float r, float outline, int inkOverride) {
        int ink = inkOverride != 0 ? inkOverride : pal.ink;
        p.setStyle(Paint.Style.FILL);
        p.setColor(pal.pad);
        c.drawCircle(cx, cy, r, p);
        if (outline > 0) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(outline);
            p.setColor(pal.ink);
            c.drawCircle(cx, cy, r, p);
            p.setStyle(Paint.Style.FILL);
        }
        float inner = r * 0.9f, pitch = 2 * inner / n, x0 = cx - inner, y0 = cy - inner, rad = pitch * 0.36f;
        for (int row = 0; row < n; row++) {
            for (int col = 0; col < n; col++) {
                if (!MorphEngine.onMatrix(n, row, col)) continue;
                double b = Math.max(0, Math.min(1, v[row * n + col]));
                // perceived: even a dim LED reads clearly against an unlit one
                float t = b <= 0.02 ? 0f : (float) (0.35 + 0.65 * b);
                p.setColor(Palette.mix(pal.grid, ink, t));
                c.drawCircle(x0 + (col + 0.5f) * pitch, y0 + (row + 0.5f) * pitch, rad, p);
            }
        }
    }
}
