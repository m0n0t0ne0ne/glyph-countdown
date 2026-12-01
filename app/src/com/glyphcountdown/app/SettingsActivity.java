package com.glyphcountdown.app;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Time's up (opens its own page), Glyph Matrix behaviour, theme and widget translucency. Drawn on the pad (2.4). */
public class SettingsActivity extends Activity {
    // set from Palette in onCreate: BLACK is the background role, WHITE the foreground role
    private static int BLACK, WHITE, GREY, LIGHT, CARD, LINE, OFF, BORDER;
    private Palette pal;

    private float dp;
    private TextView themeSub, timesUpValue, styleValue, colourValue;
    private View colourDot, colourRow;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        pal = Palette.of(this);
        BLACK = pal.bg; WHITE = pal.fg; GREY = pal.grey; LIGHT = pal.light; CARD = pal.card;
        LINE = pal.line; OFF = pal.switchOff; BORDER = pal.border;
        Palette.applyBars(this, pal);
        dp = getResources().getDisplayMetrics().density;
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);

        FrameLayout root = new FrameLayout(this);
        root.setBackground(Pad.ground(pal, dp));
        ScrollView scroll = new ScrollView(this);
        final LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(col, new FrameLayout.LayoutParams(-1, -2));
        root.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets in) {
                android.graphics.Insets b = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                col.setPadding(px(24) + b.left, px(20) + b.top, px(24) + b.right, px(24) + b.bottom);
                return WindowInsets.CONSUMED;
            }
        });

        LinearLayout header = Pad.header(this, pal, "Settings", "Back to timer", dp);
        col.addView(header);

        gap(col);
        LinearLayout theme = card();
        theme.setOrientation(LinearLayout.VERTICAL);
        theme.addView(text("Theme", 15, WHITE, Fonts.monoBold(this)));
        themeSub = text("", 12, GREY, Fonts.mono(this));
        themeSub.setLineSpacing(0, 1.3f);
        LinearLayout.LayoutParams tsl = new LinearLayout.LayoutParams(-1, -2);
        tsl.topMargin = px(4);
        theme.addView(themeSub, tsl);
        LinearLayout seg = new LinearLayout(this);
        seg.setPadding(px(4), px(4), px(4), px(4));
        seg.setBackground(Pad.outlined(pal, dp, true));
        String current = Palette.choice(this);
        String[][] opts = {{Palette.PHONE, "PHONE", "Follow phone"}, {Palette.LIGHT, "LIGHT", "Light"}, {Palette.DARK, "DARK", "Dark"}};
        for (int i = 0; i < opts.length; i++) {
            final String value = opts[i][0];
            boolean sel = value.equals(current);
            TextView b = text(opts[i][1], 13, sel ? pal.pad : pal.ink, Fonts.monoBold(this));
            b.setLetterSpacing(0.15f);
            b.setGravity(Gravity.CENTER);
            b.setContentDescription("Theme: " + opts[i][2] + (sel ? ", selected" : ""));
            b.setBackground(sel ? Pad.filled(pal, dp, pal.ink) : Pad.ripple(pal, null));
            b.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (value.equals(Palette.choice(SettingsActivity.this))) return;
                    Palette.setChoice(SettingsActivity.this, value);
                    WidgetUpdater.updateAll(SettingsActivity.this);
                    recreate(); // redraw this screen in the new theme
                }
            });
            LinearLayout.LayoutParams ol = new LinearLayout.LayoutParams(0, px(44), 1);
            if (i > 0) ol.leftMargin = px(6);
            seg.addView(b, ol);
        }
        LinearLayout.LayoutParams sgl = new LinearLayout.LayoutParams(-1, -2);
        sgl.topMargin = px(12);
        theme.addView(seg, sgl);
        col.addView(theme, rowLp());

        gap(col);
        LinearLayout tu = card();
        tu.setGravity(Gravity.CENTER_VERTICAL);
        tu.setClickable(true);
        tu.setFocusable(true);
        tu.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, TimesUpActivity.class));
            }
        });
        LinearLayout tt = new LinearLayout(this);
        tt.setOrientation(LinearLayout.VERTICAL);
        tt.addView(text("Time's up", 15, WHITE, Fonts.monoBold(this)));
        timesUpValue = text("", 12, GREY, Fonts.mono(this));
        timesUpValue.setLineSpacing(0, 1.3f);
        LinearLayout.LayoutParams tvl = new LinearLayout.LayoutParams(-1, -2);
        tvl.topMargin = px(4);
        tt.addView(timesUpValue, tvl);
        tu.addView(tt, new LinearLayout.LayoutParams(0, -2, 1));
        tu.addView(new Pad.Icon(this, pal, Pad.Icon.CHEVRON), new LinearLayout.LayoutParams(px(24), px(24)));
        col.addView(tu, rowLp());

        gap(col);
        LinearLayout cs = card();
        cs.setGravity(Gravity.CENTER_VERTICAL);
        cs.setClickable(true);
        cs.setFocusable(true);
        cs.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, CountdownStyleActivity.class));
            }
        });
        LinearLayout ct = new LinearLayout(this);
        ct.setOrientation(LinearLayout.VERTICAL);
        ct.addView(text("Countdown style", 15, WHITE, Fonts.monoBold(this)));
        styleValue = text("", 12, GREY, Fonts.mono(this));
        LinearLayout.LayoutParams cvl = new LinearLayout.LayoutParams(-1, -2);
        cvl.topMargin = px(4);
        ct.addView(styleValue, cvl);
        cs.addView(ct, new LinearLayout.LayoutParams(0, -2, 1));
        cs.addView(new Pad.Icon(this, pal, Pad.Icon.CHEVRON), new LinearLayout.LayoutParams(px(24), px(24)));
        col.addView(cs, rowLp());
        col.addView(toggle(Prefs.SCREEN_OFF_ONLY, "Only when screen is off",
                "Dark while the screen is on. In a pocket, a bag or face-up on a table it's always dark, by itself."), rowLp());

        gap(col);
        LinearLayout wc = card();
        wc.setGravity(Gravity.CENTER_VERTICAL);
        wc.setClickable(true);
        wc.setFocusable(true);
        wc.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, WidgetColourActivity.class));
            }
        });
        LinearLayout wt = new LinearLayout(this);
        wt.setOrientation(LinearLayout.VERTICAL);
        wt.addView(text("Widget colour", 15, WHITE, Fonts.monoBold(this)));
        TextView wsub = text("Drawing colour, picked from your wallpaper", 12, GREY, Fonts.mono(this));
        wsub.setLineSpacing(0, 1.3f);
        LinearLayout.LayoutParams wsl = new LinearLayout.LayoutParams(-1, -2);
        wsl.topMargin = px(4);
        wt.addView(wsub, wsl);
        wc.addView(wt, new LinearLayout.LayoutParams(0, -2, 1));
        colourDot = new View(this);
        LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(px(16), px(16));
        dl.leftMargin = px(12);
        wc.addView(colourDot, dl);
        colourValue = text("", 12, WHITE, Fonts.monoBold(this));
        colourValue.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams cvl2 = new LinearLayout.LayoutParams(-2, -2);
        cvl2.leftMargin = px(8);
        cvl2.rightMargin = px(10);
        wc.addView(colourValue, cvl2);
        wc.addView(new Pad.Icon(this, pal, Pad.Icon.CHEVRON), new LinearLayout.LayoutParams(px(24), px(24)));
        colourRow = wc;
        col.addView(wc, rowLp());
        col.addView(toggle(Prefs.TRANSLUCENT, "Translucent background",
                "See-through widgets, like Nothing OS 5.0’s translucent style."), rowLp());
        col.addView(toggle(Prefs.GRAPHITE, "Graphite background",
                "A plain grey card without the grid, to match Nothing’s own widgets."), rowLp());


        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (pal.stale(this)) { recreate(); return; } // a new widget colour retints the app too
        String ch = Palette.choice(this);
        themeSub.setText(Palette.PHONE.equals(ch)
                ? "For the app and widgets. Following your phone (Display › Appearance): "
                  + (Palette.phoneIsDark(this) ? "dark" : "light") + " right now."
                : "For the app and widgets. Always " + (Palette.DARK.equals(ch) ? "dark" : "light")
                  + ", whatever your phone is set to.");
        timesUpValue.setText(TimesUpActivity.summary(this));
        int wcol = Prefs.widgetColour(this);
        String wname = WidgetColours.name(wcol);
        colourValue.setText(wname.toUpperCase());
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(wcol == 0 ? pal.back : WidgetColours.lit(wcol, Palette.isDark(this)));
        dot.setStroke(Math.max(1, px(1)), LINE);
        colourDot.setBackground(dot);
        colourRow.setContentDescription("Widget colour: " + wname + ". Change");
        styleValue.setText(Prefs.style(this));
        ((View) styleValue.getParent().getParent()).setContentDescription("Countdown style: " + Prefs.style(this));
    }

    /** Space between groups where a section label would only repeat the row's own title. */
    private void gap(LinearLayout col) {
        col.addView(new View(this), new LinearLayout.LayoutParams(1, px(16)));
    }

    private LinearLayout.LayoutParams rowLp() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        return lp;
    }

    /** A ruled row of the drawing: no box, a hairline underneath. */
    private LinearLayout card() {
        LinearLayout l = new LinearLayout(this);
        l.setMinimumHeight(px(64));
        l.setPadding(0, px(16), 0, px(16));
        l.setBackground(Pad.ruled(pal, dp));
        return l;
    }

    private View toggle(final String key, String title, String sub) {
        final LinearLayout row = card();
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(px(72));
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
        final Pad.Switch sw = new Pad.Switch(this, pal, Prefs.get(this, key));
        LinearLayout.LayoutParams swl = new LinearLayout.LayoutParams(px(52), px(30));
        swl.leftMargin = px(16);
        row.addView(sw, swl);
        final String label = title;
        row.setContentDescription(label + ", " + (sw.on ? "on" : "off"));
        row.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                sw.on = !sw.on;
                sw.invalidate();
                Prefs.set(SettingsActivity.this, key, sw.on);
                row.setContentDescription(label + ", " + (sw.on ? "on" : "off"));
                if (Prefs.TRANSLUCENT.equals(key) || Prefs.GRAPHITE.equals(key)) WidgetUpdater.updateAll(SettingsActivity.this);
            }
        });
        return row;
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

}
