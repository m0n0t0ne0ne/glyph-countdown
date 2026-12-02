package com.glyphcountdown.app;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Settings › Widget colour: Lines (the wallpaper's colours, Plain, then fixed colours), Z (the
 * dimension's own colour, 2.4.7), Background (Nothing's Pad, Graphite, Blur, Carbon and White, plus
 * the wallpaper's colours) and the Grid switch, under a live 2×2 preview pinned at the top. Read from
 * the wallpaper itself, so Nothing's dynamic theme doesn't affect it. The page keeps the plain
 * drafting colours: picks change only the widgets.
 */
public class WidgetColourActivity extends Activity {
    private int BLACK, WHITE, GREY;
    private boolean dark;
    private Palette pal;
    private float dp;
    private ImageView preview;
    private View accessRow;
    private TextView blurHint;
    private final List<Swatch> swatches = new ArrayList<>();
    private final List<Swatch> zSwatches = new ArrayList<>();
    private final List<BgSwatch> backgrounds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        // the page keeps the plain drafting colours: a pick changes the widget preview, not the page
        pal = Palette.plain(this);
        BLACK = pal.bg; WHITE = pal.fg; GREY = pal.grey; dark = pal.dark;
        Palette.applyBars(this, pal);
        dp = getResources().getDisplayMetrics().density;
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);

        FrameLayout root = new FrameLayout(this);
        root.setBackground(Pad.ground(pal, dp));
        // pinned at the top: the header and the live preview; the choices scroll underneath
        final LinearLayout frame = new LinearLayout(this);
        frame.setOrientation(LinearLayout.VERTICAL);
        root.addView(frame, new FrameLayout.LayoutParams(-1, -1));
        final LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.VERTICAL);
        top.setBackground(Pad.ruled(pal, dp));   // a hairline where the choices slide under
        frame.addView(top, new LinearLayout.LayoutParams(-1, -2));
        ScrollView scroll = new ScrollView(this);
        final LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(col, new FrameLayout.LayoutParams(-1, -2));
        frame.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets in) {
                android.graphics.Insets b = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                top.setPadding(px(24) + b.left, px(20) + b.top, px(24) + b.right, px(16));
                col.setPadding(px(24) + b.left, 0, px(24) + b.right, px(24) + b.bottom);
                return WindowInsets.CONSUMED;
            }
        });

        LinearLayout header = Pad.header(this, pal, "Widget colour", "Back to settings", dp);
        top.addView(header);

        // live preview of the 2×2 in the current timer state
        preview = new ImageView(this);
        preview.setContentDescription("Preview of the 2×2 widget");
        LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(px(180), px(180));
        pl.gravity = Gravity.CENTER_HORIZONTAL;
        pl.topMargin = px(16);
        top.addView(preview, pl);

        int picked = Prefs.widgetColour(this);
        List<Integer> wall = WidgetColours.fromWallpaper(this);
        // a colour picked from an earlier wallpaper stays on offer
        if (picked != 0 && !WidgetColours.isFixed(picked) && !wall.contains(picked)) wall.add(0, picked);

        // Lines: the wallpaper's colours, then Plain, then the fixed colours
        section(col, "LINES");
        caption(col, "The back edges and the grid");
        List<Integer> lines = new ArrayList<>(wall);
        lines.add(0);
        grid(col, lines);
        if (!wall.isEmpty() && !Frost.hasAccess()) {
            TextView more = text("Android reports only a few of your wallpaper's colours. Allow wallpaper access (under Background › Blur) and Parallax reads them all.",
                    12, GREY, Fonts.mono(this));
            more.setLineSpacing(0, 1.3f);
            LinearLayout.LayoutParams mm = new LinearLayout.LayoutParams(-1, -2);
            mm.topMargin = px(12);
            col.addView(more, mm);
        }
        if (wall.isEmpty()) {
            TextView none = text("Your wallpaper didn't give any colours. Live wallpapers sometimes don't.", 12, GREY, Fonts.mono(this));
            none.setLineSpacing(0, 1.3f);
            LinearLayout.LayoutParams ml = new LinearLayout.LayoutParams(-1, -2);
            ml.topMargin = px(12);
            col.addView(none, ml);
        }
        subsection(col, "MORE COLOURS", 26);
        List<Integer> fixed = new ArrayList<>();
        for (int f : WidgetColours.LINE_FIXED) fixed.add(f);
        grid(col, fixed);

        // Z: the dimension's own colour, picked apart from the lines
        section(col, "Z");
        caption(col, "The dimension that measures the time left");
        List<String> zs = new ArrayList<>();
        zs.add("");
        for (String n : WidgetColours.Z_NAMES) zs.add(n);
        zGrid(col, zs);
        col.addView(toggle("Classic Z", "The Z as it was up to 2.4.6: on the line, with end ticks. For the widgets and the timer screen.",
                Prefs.classicZ(this), new Toggled() {
                    @Override public void set(boolean on) { Prefs.setClassicZ(WidgetColourActivity.this, on); }
                }), new LinearLayout.LayoutParams(-1, -2));

        // Background: Nothing's cards, then the wallpaper's colours
        section(col, "BACKGROUND");
        caption(col, "The card behind the drawing");
        subsection(col, "NOTHING", 6);
        List<Integer> nothing = new ArrayList<>();
        nothing.add(Prefs.BG_PAD);
        nothing.add(Prefs.BG_GRAPHITE);
        nothing.add(Prefs.BG_BLUR);
        nothing.add(Prefs.BG_CARBON);
        nothing.add(Prefs.BG_WHITE);
        bgGrid(col, nothing);
        List<Integer> wallBg = WidgetColours.fromWallpaper(this);
        int bgPicked = Prefs.widgetBackground(this);
        // a background picked from an earlier wallpaper stays on offer
        if (Prefs.isWallpaperBackground(bgPicked) && !wallBg.contains(bgPicked)) wallBg.add(0, bgPicked);
        if (!wallBg.isEmpty()) {
            subsection(col, "FROM YOUR WALLPAPER", 26);  // clear of the swatch labels above
            bgGrid(col, wallBg);
        }
        blurHint = text("Tap each widget once after placing or moving it, so its blur lines up with the wallpaper behind it.",
                12, GREY, Fonts.mono(this));
        blurHint.setLineSpacing(0, 1.3f);
        LinearLayout.LayoutParams bh = new LinearLayout.LayoutParams(-1, -2);
        bh.topMargin = px(16);
        col.addView(blurHint, bh);
        accessRow = accessRow();
        col.addView(accessRow, new LinearLayout.LayoutParams(-1, -2));
        col.addView(gridToggle(), new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);
        refresh();
    }

    private void grid(LinearLayout col, List<Integer> colours) {
        LinearLayout row = null;
        for (int i = 0; i < colours.size(); i++) {
            if (i % 4 == 0) {
                row = new LinearLayout(this);
                LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, -2);
                rl.topMargin = i == 0 ? 0 : px(14);
                col.addView(row, rl);
            }
            final int colour = colours.get(i);
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setClickable(true);
            cell.setFocusable(true);
            Swatch sw = new Swatch(colour);
            cell.addView(sw, new LinearLayout.LayoutParams(px(64), px(64)));
            TextView label = text(WidgetColours.name(colour).toUpperCase(), 10, GREY, Fonts.monoBold(this));
            label.setLetterSpacing(0.12f);
            LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(-2, -2);
            ll.topMargin = px(8);
            cell.addView(label, ll);
            sw.label = label;
            sw.cell = cell;
            cell.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Prefs.setWidgetColour(WidgetColourActivity.this, colour);
                    WidgetUpdater.updateAll(WidgetColourActivity.this);
                    refresh();   // only the preview changes; the page keeps its plain colours
                }
            });
            row.addView(cell, new LinearLayout.LayoutParams(0, -2, 1));
            swatches.add(sw);
        }
        // keep the last row's cells the same width as full rows
        while (row != null && row.getChildCount() < 4) row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
    }

    /** Z colours: the same round swatches, each half the Z as it shows on the dark and light drawing. */
    private void zGrid(LinearLayout col, List<String> names) {
        LinearLayout row = null;
        for (int i = 0; i < names.size(); i++) {
            if (i % 4 == 0) {
                row = new LinearLayout(this);
                LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, -2);
                rl.topMargin = i == 0 ? 0 : px(14);
                col.addView(row, rl);
            }
            final String z = names.get(i);
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setClickable(true);
            cell.setFocusable(true);
            Swatch sw = new Swatch(z);
            cell.addView(sw, new LinearLayout.LayoutParams(px(64), px(64)));
            TextView label = text(zName(z).toUpperCase(), 10, GREY, Fonts.monoBold(this));
            label.setLetterSpacing(0.12f);
            LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(-2, -2);
            ll.topMargin = px(8);
            cell.addView(label, ll);
            sw.label = label;
            sw.cell = cell;
            cell.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Prefs.setWidgetZ(WidgetColourActivity.this, z);
                    WidgetUpdater.updateAll(WidgetColourActivity.this);
                    refresh();
                }
            });
            row.addView(cell, new LinearLayout.LayoutParams(0, -2, 1));
            zSwatches.add(sw);
        }
        while (row != null && row.getChildCount() < 4) row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
    }

    private static String zName(String z) { return z.isEmpty() ? "Plain" : z; }

    private void bgGrid(LinearLayout col, List<Integer> bgs) {
        LinearLayout row = null;
        for (int i = 0; i < bgs.size(); i++) {
            if (i % 4 == 0) {
                row = new LinearLayout(this);
                LinearLayout.LayoutParams rl = new LinearLayout.LayoutParams(-1, -2);
                rl.topMargin = i == 0 ? 0 : px(14);
                col.addView(row, rl);
            }
            final int bg = bgs.get(i);
            LinearLayout cell = new LinearLayout(this);
            cell.setOrientation(LinearLayout.VERTICAL);
            cell.setGravity(Gravity.CENTER_HORIZONTAL);
            cell.setClickable(true);
            cell.setFocusable(true);
            BgSwatch sw = new BgSwatch(bg);
            cell.addView(sw, new LinearLayout.LayoutParams(px(64), px(64)));
            TextView label = text(bgName(bg).toUpperCase(), 10, GREY, Fonts.monoBold(this));
            label.setLetterSpacing(0.12f);
            LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(-2, -2);
            ll.topMargin = px(8);
            cell.addView(label, ll);
            sw.label = label;
            sw.cell = cell;
            cell.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Prefs.setWidgetBackground(WidgetColourActivity.this, bg);
                    WidgetUpdater.updateAll(WidgetColourActivity.this);
                    refresh();
                }
            });
            row.addView(cell, new LinearLayout.LayoutParams(0, -2, 1));
            backgrounds.add(sw);
        }
        while (row != null && row.getChildCount() < 4) row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
    }

    static String bgName(int bg) {
        switch (bg) {
            case Prefs.BG_PAD: return "Pad";
            case Prefs.BG_GRAPHITE: return "Graphite";
            case Prefs.BG_BLUR: return "Blur";
            case Prefs.BG_CARBON: return "Carbon";
            case Prefs.BG_WHITE: return "White";
            default: return WidgetColours.name(bg);
        }
    }

    /** Shown with Blur until All files access is on: explains it and opens the system page. */
    private View accessRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(px(72));
        row.setPadding(0, px(16), 0, px(16));
        row.setBackground(Pad.ruled(pal, dp));
        row.setClickable(true);
        row.setFocusable(true);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text("Allow wallpaper access", 15, WHITE, Fonts.monoBold(this)));
        TextView s = text("Blur reads your wallpaper, which Android only allows with All files access. "
                + "Parallax uses it for nothing else. Until then, Blur shows Graphite.", 12, GREY, Fonts.mono(this));
        s.setLineSpacing(0, 1.3f);
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, -2);
        sl.topMargin = px(4);
        texts.addView(s, sl);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams il = new LinearLayout.LayoutParams(px(24), px(24));
        il.leftMargin = px(16);
        row.addView(new Pad.Icon(this, pal, Pad.Icon.CHEVRON), il);
        row.setContentDescription("Allow wallpaper access, for Blur. Opens Android settings");
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                try {
                    startActivity(Frost.accessSettings(WidgetColourActivity.this));
                } catch (RuntimeException e) {
                    startActivity(new android.content.Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION));
                }
            }
        });
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams wl = new LinearLayout.LayoutParams(-1, -2);
        wl.topMargin = px(16);
        wrap.addView(row, wl);
        return wrap;
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (preview != null) {
            refresh();   // back from the All files access page
            if (Prefs.widgetBackground(this) == Prefs.BG_BLUR) WidgetUpdater.updateAll(this);
        }
    }

    /** Grid on or off: a ruled row with a switch, like the rows in Settings. */
    private View gridToggle() {
        return toggle("Grid", "The isometric drafting grid on the card.", Prefs.widgetGrid(this), new Toggled() {
            @Override public void set(boolean on) { Prefs.setWidgetGrid(WidgetColourActivity.this, on); }
        });
    }

    interface Toggled { void set(boolean on); }

    /** A ruled row with a title, a line of explanation and a switch. */
    private View toggle(final String title, String sub, boolean initial, final Toggled onChange) {
        final LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(px(72));
        row.setPadding(0, px(16), 0, px(16));
        row.setBackground(Pad.ruled(pal, dp));
        row.setClickable(true);
        row.setFocusable(true);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(title, 15, WHITE, Fonts.monoBold(this)));
        TextView s = text(sub, 12, GREY, Fonts.mono(this));
        s.setLineSpacing(0, 1.3f);
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(-1, -2);
        sl.topMargin = px(4);
        texts.addView(s, sl);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
        final Pad.Switch sw = new Pad.Switch(this, pal, initial);
        LinearLayout.LayoutParams swl = new LinearLayout.LayoutParams(px(52), px(30));
        swl.leftMargin = px(16);
        row.addView(sw, swl);
        row.setContentDescription(title + ", " + (sw.on ? "on" : "off"));
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                sw.on = !sw.on;
                sw.invalidate();
                onChange.set(sw.on);
                row.setContentDescription(title + ", " + (sw.on ? "on" : "off"));
                WidgetUpdater.updateAll(WidgetColourActivity.this);
                refresh();
            }
        });
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams wl = new LinearLayout.LayoutParams(-1, -2);
        wl.topMargin = px(24);
        wrap.addView(row, wl);
        return wrap;
    }

    private void refresh() {
        int bgPicked = Prefs.widgetBackground(this);
        boolean blur = bgPicked == Prefs.BG_BLUR, access = Frost.hasAccess();
        if (accessRow != null) accessRow.setVisibility(blur && !access ? View.VISIBLE : View.GONE);
        if (blurHint != null) blurHint.setVisibility(blur && access ? View.VISIBLE : View.GONE);
        for (BgSwatch b : backgrounds) {
            boolean on = b.bg == bgPicked;
            b.selected = on;
            b.invalidate();
            b.label.setTextColor(on ? pal.ink : pal.sub);
            b.cell.setContentDescription(bgName(b.bg) + " background" + (on ? ", selected" : ""));
        }
        int picked = Prefs.widgetColour(this);
        for (Swatch s : swatches) {
            boolean on = s.colour == picked;
            s.selected = on;
            s.invalidate();
            s.label.setTextColor(on ? pal.ink : pal.sub);
            s.cell.setContentDescription(WidgetColours.name(s.colour) + " lines" + (on ? ", selected" : ""));
        }
        String zPicked = Prefs.widgetZ(this);
        for (Swatch s : zSwatches) {
            boolean on = s.z.equals(zPicked);
            s.selected = on;
            s.invalidate();
            s.label.setTextColor(on ? pal.ink : pal.sub);
            s.cell.setContentDescription(zName(s.z) + " Z" + (on ? ", selected" : ""));
        }
        TimerState st = TimerState.get();
        st.load(this);
        int size = px(180);
        android.graphics.Bitmap frost = null;
        if (blur && access) {   // the preview shows the wallpaper from the middle of the screen
            android.util.DisplayMetrics m = getResources().getDisplayMetrics();
            int half = Math.round(85 * dp);
            frost = Frost.frosted(this, new android.graphics.Rect(m.widthPixels / 2 - half, m.heightPixels / 2 - half,
                    m.widthPixels / 2 + half, m.heightPixels / 2 + half), size, size);
        }
        preview.setImageBitmap(WidgetRenderer.render(this, WidgetRenderer.K4, size, size, st, dark,
                Prefs.get(this, Prefs.TRANSLUCENT), bgPicked, Prefs.widgetGrid(this), picked, frost));
    }

    private void section(LinearLayout col, String label) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = px(28);
        lp.bottomMargin = px(14);
        TextView t = Pad.text(this, label, 11, pal.sub, true); // names the swatch group below it
        t.setLetterSpacing(0.18f);
        col.addView(t, lp);
    }

    private void caption(LinearLayout col, String text) {
        TextView t = text(text, 12, GREY, Fonts.mono(this));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = -px(6);
        lp.bottomMargin = px(16);
        col.addView(t, lp);
    }

    private void subsection(LinearLayout col, String label, int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = px(topDp);
        lp.bottomMargin = px(12);
        TextView t = Pad.text(this, label, 10, pal.sub, true);
        t.setLetterSpacing(0.12f);
        col.addView(t, lp);
    }

    private int px(float v) { return Math.round(v * dp); }

    private TextView text(String s, float sp, int color, android.graphics.Typeface tf) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setTypeface(tf);
        t.setIncludeFontPadding(false);
        return t;
    }

    /** A round swatch: left half as it shows on the dark widget, right half on the light one. */
    class Swatch extends View {
        final int colour;
        /** For a Z swatch: the Z colour's name ("" = Plain); null on a Lines swatch. */
        final String z;
        private final int darkHalf, lightHalf;
        boolean selected;
        TextView label;
        View cell;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();

        Swatch(int colour) {
            super(WidgetColourActivity.this);
            this.colour = colour;
            this.z = null;
            darkHalf = colour == 0 ? 0xFF4F8797 : WidgetColours.lit(colour, true);
            lightHalf = colour == 0 ? 0xFF7FB3C4 : WidgetColours.lit(colour, false);
        }

        Swatch(String z) {
            super(WidgetColourActivity.this);
            this.colour = 0;
            this.z = z;
            int d = WidgetColours.z(z, true), l = WidgetColours.z(z, false);
            darkHalf = d != 0 ? d : 0xFFFF7A52;   // Plain: the drafting red
            lightHalf = l != 0 ? l : 0xFFD64B2A;
        }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), cx = w / 2, cy = h / 2;
            float ring = 2 * dp, gap = 3 * dp, rad = Math.min(w, h) / 2 - ring - gap;
            r.set(cx - rad, cy - rad, cx + rad, cy + rad);
            p.setStyle(Paint.Style.FILL);
            p.setColor(darkHalf);
            c.drawArc(r, 90, 180, true, p);
            p.setColor(lightHalf);
            c.drawArc(r, 270, 180, true, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1, dp));
            p.setColor(0x33FFFFFF & (dark ? 0xFFFFFFFF : 0xFF000000) | 0x33000000);
            c.drawCircle(cx, cy, rad, p);
            if (selected) {
                p.setStrokeWidth(ring);
                p.setColor(pal.acc);
                c.drawCircle(cx, cy, rad + gap + ring / 2, p);
            }
        }
    }

    /** A round background swatch: the card colour; Pad shows its drafting grid. */
    class BgSwatch extends View {
        final int bg;
        boolean selected;
        TextView label;
        View cell;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        BgSwatch(int bg) {
            super(WidgetColourActivity.this);
            this.bg = bg;
        }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), cx = w / 2, cy = h / 2;
            float ring = 2 * dp, gap = 3 * dp, rad = Math.min(w, h) / 2 - ring - gap;
            int card = IsoPad.card(bg);
            p.setStyle(Paint.Style.FILL);
            p.setColor(card != 0 ? card : 0xFF14191B);
            c.drawCircle(cx, cy, rad, p);
            if (bg == Prefs.BG_BLUR) {   // frosted: a soft light falling across graphite
                p.setShader(new android.graphics.RadialGradient(cx - rad * .35f, cy - rad * .45f, rad * 1.3f,
                        0x66D8DCDE, 0x00D8DCDE, android.graphics.Shader.TileMode.CLAMP));
                c.drawCircle(cx, cy, rad, p);
                p.setShader(null);
            }
            if (card == 0) {   // the drafting pad: its isometric grid
                c.save();
                android.graphics.Path clip = new android.graphics.Path();
                clip.addCircle(cx, cy, rad, android.graphics.Path.Direction.CW);
                c.clipPath(clip);
                p.setColor(0xFF4F8797);
                p.setStrokeWidth(Math.max(1, .8f * dp));
                float step = 7 * dp, tan = 1.732f;
                for (float x = -h * tan; x < w + h * tan; x += step) {
                    c.drawLine(x, 0, x + h * tan, h, p);
                    c.drawLine(x, 0, x - h * tan, h, p);
                }
                c.restore();
            }
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1, dp));
            p.setColor(dark ? 0x33FFFFFF : 0x33000000);
            c.drawCircle(cx, cy, rad, p);
            if (selected) {
                p.setStrokeWidth(ring);
                p.setColor(pal.acc);
                c.drawCircle(cx, cy, rad + gap + ring / 2, p);
            }
        }
    }
}
