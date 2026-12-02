package com.glyphcountdown.app;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The timer screen (2.4: Matrix Dial, drawn on the widgets' Isometric Pad). The glyph face (a live
 * preview of the Glyph Matrix, as a wireframe disc) is the dial. Under it the time is the widgets'
 * extruded seven-segment lettering, its depth the time left, with HR / MIN / SEC under the digits:
 * tap a unit to pick it for the dial, tap it again to type a time. Typing works like Google Clock:
 * digits fill in from the right (23 → 23 s, 2315 → 23 min 15 s, 7800 → 78 min, rolled over to
 * 1 h 18 min). A ruled table opens the face picker and the time's-up alert; the settings button sits
 * in the header. Reset, Start and 00 sit at the bottom, where the thumb is.
 */
public class MainActivity extends Activity implements TimerState.Listener, DialView.Listener, SensorEventListener {
    private Palette pal;

    private final TimerState st = TimerState.get();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private float dp;
    private int screenW;

    private DialView dial;
    private TimeView time;
    private TextView interp, primary, zero, hint, faceLabel, alertLabel, setKey, key0, key00;
    private LinearLayout table, controls, keypad;
    private Pad.Icon resetIcon;
    private View reset;
    private int bottomInset;

    // typing: digits fill in from the right into HH MM SS, at most six
    private boolean typing;
    private String typed = "";

    private SensorManager sensors;
    private Sensor gravity;
    private long faceDownSince;
    private static final long FLIP_HOLD_MS = 500;   // face-down this long starts the timer

    private final Runnable frame = new Runnable() {
        @Override public void run() {
            showTime();
            dial.invalidate(); // keeps the ring and the face draining smoothly
            if (st.mode == TimerState.RUN || st.mode == TimerState.DONE) handler.postDelayed(this, 100);
        }
    };

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        pal = Palette.of(this);
        Palette.applyBars(this, pal);
        dp = getResources().getDisplayMetrics().density;
        screenW = getResources().getDisplayMetrics().widthPixels;
        st.load(this);
        WidgetUpdater.recordTap(this, getIntent());   // opened from a widget: where it sits, for Blur
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        setContentView(buildUi());
        sensors = getSystemService(SensorManager.class);
        gravity = sensors.getDefaultSensor(Sensor.TYPE_GRAVITY);
        if (gravity == null) gravity = sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        WidgetUpdater.recordTap(this, intent);
    }

    private View buildUi() {
        FrameLayout root = new FrameLayout(this);
        root.setBackground(Pad.ground(pal, dp));

        final LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        root.addView(col, new FrameLayout.LayoutParams(-1, -1));

        // header: title, and the settings button on the right
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(Pad.title(this, pal, "Timer"), new LinearLayout.LayoutParams(0, -2, 1));
        Pad.Icon gear = new Pad.Icon(this, pal, Pad.Icon.GEAR);
        gear.setContentDescription("Settings");
        gear.setBackground(Pad.outlined(pal, dp, true));
        gear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MainActivity.this, SettingsActivity.class)); }
        });
        header.addView(gear, new LinearLayout.LayoutParams(px(48), px(48)));
        col.addView(header, new LinearLayout.LayoutParams(-1, -2));

        // the face is the dial
        dial = new DialView(this);
        dial.setListener(this);
        int size = dialSize(false);
        LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(size, size);
        dl.topMargin = px(8);
        col.addView(dial, dl);

        // the time: extruded like the widgets, with HR / MIN / SEC under the digits
        time = new TimeView(this);
        col.addView(time, new LinearLayout.LayoutParams(-1, -2));

        // while typing: how the digits were read
        interp = Pad.text(this, "", 12, pal.ink, false);
        interp.setLetterSpacing(0.08f);
        interp.setGravity(Gravity.CENTER);
        interp.setSingleLine(true);
        interp.setEllipsize(TextUtils.TruncateAt.END);
        interp.setVisibility(View.GONE);
        col.addView(interp, new LinearLayout.LayoutParams(-1, px(28)));

        // ruled table: the countdown face and the time's-up alert
        table = new LinearLayout(this);
        table.setOrientation(LinearLayout.VERTICAL);
        View top = new View(this);
        top.setBackgroundColor(pal.rule);
        table.addView(top, new LinearLayout.LayoutParams(-1, Math.max(1, px(0.8f))));
        faceLabel = tableRow(table, "FACE", new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MainActivity.this, CountdownStyleActivity.class)); }
        });
        alertLabel = tableRow(table, "ALERT", new View.OnClickListener() {
            @Override public void onClick(View v) { startActivity(new Intent(MainActivity.this, TimesUpActivity.class)); }
        });
        LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(-1, -2);
        tl.topMargin = px(16);
        col.addView(table, tl);

        col.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1)); // spacer

        // reset + start + zero
        controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);
        resetIcon = new Pad.Icon(this, pal, Pad.Icon.RESET);
        reset = resetIcon;
        reset.setContentDescription("Reset timer");
        reset.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (st.mode != TimerState.SET) TimerService.send(MainActivity.this, TimerService.ACTION_RESET);
            }
        });
        controls.addView(reset, new LinearLayout.LayoutParams(px(64), px(56)));
        primary = Pad.text(this, "START", 15, pal.pad, true);
        primary.setLetterSpacing(0.25f);
        primary.setGravity(Gravity.CENTER);
        primary.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onPrimary(); }
        });
        int primaryW = Math.min(px(190), screenW - px(48) - px(64 + 12 + 12 + 64));
        LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(primaryW, px(56));
        pl.leftMargin = px(12);
        controls.addView(primary, pl);
        zero = Pad.text(this, "00", 15, pal.ink, true);
        zero.setGravity(Gravity.CENTER);
        zero.setContentDescription("Zero out timer");
        zero.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onZero(); }
        });
        LinearLayout.LayoutParams zl = new LinearLayout.LayoutParams(px(64), px(56));
        zl.leftMargin = px(12);
        controls.addView(zero, zl);
        col.addView(controls, new LinearLayout.LayoutParams(-1, -2));

        hint = Pad.text(this, "", 12, pal.sub, false);
        hint.setGravity(Gravity.CENTER);
        hint.setSingleLine(true); // a wrapped hint would push the buttons up
        hint.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams hl = new LinearLayout.LayoutParams(-1, -2);
        hl.topMargin = px(16);
        col.addView(hint, hl);

        // the keypad: slides up while typing; the extruded time above is the readout
        keypad = new LinearLayout(this);
        keypad.setOrientation(LinearLayout.VERTICAL);
        keypad.setBackground(Pad.ground(pal, dp));
        keypad.setClickable(true); // taps between keys don't fall through
        View edge = new View(this);
        edge.setBackgroundColor(pal.ink);
        keypad.addView(edge, new LinearLayout.LayoutParams(-1, Math.max(1, px(1))));
        String[][] keys = {{"1", "2", "3"}, {"4", "5", "6"}, {"7", "8", "9"}, {"00", "0", "DEL"}};
        for (int row = 0; row < 4; row++) {
            LinearLayout line = new LinearLayout(this);
            for (int cI = 0; cI < 3; cI++) {
                final String k = keys[row][cI];
                View key;
                if ("DEL".equals(k)) {
                    Pad.Icon del = new Pad.Icon(this, pal, Pad.Icon.DELETE);
                    del.setContentDescription("Delete");
                    key = del;
                } else {
                    TextView t = Pad.text(this, k, 28, pal.ink, true);
                    t.setGravity(Gravity.CENTER);
                    if ("0".equals(k)) key0 = t;
                    if ("00".equals(k)) key00 = t;
                    key = t;
                }
                RippleDrawable press = new RippleDrawable(ColorStateList.valueOf(pal.press), null, null);
                press.setRadius(px(32));
                key.setBackground(press);
                key.setClickable(true);
                key.setFocusable(true);
                key.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { onKey(k); }
                });
                line.addView(key, new LinearLayout.LayoutParams(0, px(60), 1));
            }
            LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(-1, -2);
            if (row == 0) ll.topMargin = px(8);
            keypad.addView(line, ll);
        }
        setKey = Pad.text(this, "CANCEL", 15, pal.pad, true);
        setKey.setLetterSpacing(0.2f);
        setKey.setGravity(Gravity.CENTER);
        setKey.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { onSet(); }
        });
        LinearLayout.LayoutParams skl = new LinearLayout.LayoutParams(-1, px(56));
        skl.topMargin = px(12);
        keypad.addView(setKey, skl);
        keypad.setVisibility(View.GONE);
        root.addView(keypad, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));

        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets in) {
                android.graphics.Insets b = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                col.setPadding(px(24) + b.left, px(16) + b.top, px(24) + b.right, px(24) + b.bottom);
                bottomInset = b.bottom;
                keypad.setPadding(px(24) + b.left, 0, px(24) + b.right, px(16) + b.bottom);
                return WindowInsets.CONSUMED;
            }
        });
        return root;
    }

    private int dialSize(boolean small) {
        int screenH = getResources().getDisplayMetrics().heightPixels;
        int s = Math.max(px(200), Math.min(Math.min(screenW - px(48), px(340)), screenH - px(600)));
        return small ? Math.round(s * 0.62f) : s;
    }

    /** One ruled row of the table: label left, value right, a chevron; returns the value. */
    private TextView tableRow(LinearLayout table, String label, View.OnClickListener click) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(px(52));
        r.setBackground(Pad.ruled(pal, dp));
        r.setClickable(true);
        r.setFocusable(true);
        r.setOnClickListener(click);
        TextView l = Pad.text(this, label, 12, pal.sub, true);
        l.setLetterSpacing(0.15f);
        r.addView(l);
        TextView value = Pad.text(this, "", 14, pal.ink, false);
        value.setGravity(Gravity.END);
        value.setSingleLine(true);
        value.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams vl = new LinearLayout.LayoutParams(0, -2, 1);
        vl.leftMargin = px(16);
        r.addView(value, vl);
        r.addView(new Pad.Icon(this, pal, Pad.Icon.CHEVRON), new LinearLayout.LayoutParams(px(24), px(24)));
        table.addView(r, new LinearLayout.LayoutParams(-1, -2));
        return value;
    }

    // ---- actions ---------------------------------------------------------------------

    private void onPrimary() {
        switch (st.mode) {
            case TimerState.SET: startTimer(false); break;
            case TimerState.RUN: TimerService.send(this, TimerService.ACTION_PAUSE); break;
            case TimerState.PAUSE: TimerService.send(this, TimerService.ACTION_RESUME); break;
            default: TimerService.send(this, TimerService.ACTION_RESET); break;
        }
    }

    /** Sets the time to 00:00:00. Only while setting; a running timer has Reset and Pause. */
    private void onZero() {
        if (st.mode != TimerState.SET || st.setSeconds() <= 0) return;
        st.set(TimerState.UNIT_H, 0);
        st.set(TimerState.UNIT_M, 0);
        st.set(TimerState.UNIT_S, 0);
        st.save(this);
        zero.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
        refresh();
    }

    private void startTimer(boolean flipped) {
        if (st.setSeconds() <= 0) {
            dial.performHapticFeedback(HapticFeedbackConstants.REJECT);
            return;
        }
        st.save(this);
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        TimerService.start(this, flipped);
    }

    /** Tap a unit to pick it for the dial; tap the picked one again to type. While typing, a tap cancels. */
    private void onSegment(int u) {
        if (typing) { closeTyping(); return; }
        if (st.mode != TimerState.SET) return;
        if (dial.getUnit() == u) openTyping();
        else { dial.setUnit(u); refresh(); }
    }

    private void openTyping() {
        typing = true;
        typed = "";
        refresh();
    }

    private void closeTyping() {
        typing = false;
        typed = "";
        refresh();
    }

    private void onKey(String k) {
        if ("DEL".equals(k)) {
            if (!typed.isEmpty()) typed = typed.substring(0, typed.length() - 1);
        } else {
            if (typed.isEmpty() && k.startsWith("0")) return; // leading zeros do nothing, as in Google Clock
            typed = (typed + k);
            if (typed.length() > 6) typed = typed.substring(0, 6);
        }
        refresh();
    }

    private void onSet() {
        if (typed.isEmpty()) { closeTyping(); return; }
        long total = typedSeconds();
        if (total > 86399) { setKey.performHapticFeedback(HapticFeedbackConstants.REJECT); return; }
        st.set(TimerState.UNIT_H, (int) (total / 3600));
        st.set(TimerState.UNIT_M, (int) (total % 3600 / 60));
        st.set(TimerState.UNIT_S, (int) (total % 60));
        st.save(this);
        setKey.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
        closeTyping();
    }

    private String raw() { return ("000000" + typed).substring(typed.length()); }

    /** The typed digits as HH MM SS, overflow rolled up (78 min = 1 h 18 min). */
    private long typedSeconds() {
        String r = raw();
        return Integer.parseInt(r.substring(0, 2)) * 3600L + Integer.parseInt(r.substring(2, 4)) * 60L
                + Integer.parseInt(r.substring(4, 6));
    }

    @Override
    public void onBackPressed() {
        if (typing) { closeTyping(); return; }
        super.onBackPressed();
    }

    @Override
    public void onValueChanged(int unit, int value) {
        if (st.mode != TimerState.SET) return;
        st.set(unit, value);
        refresh();
    }

    @Override
    public void onUnitPicked(int unit) {
        if (st.mode != TimerState.SET) return;
        dial.setUnit(unit);
        refresh();
    }

    @Override
    public void onTimerChanged() {
        if (typing && st.mode != TimerState.SET) typing = false; // started from a widget or a flip
        refresh();
    }

    private void refresh() {
        int mode = st.mode;
        boolean setting = mode == TimerState.SET;
        boolean running = !setting;
        boolean done = mode == TimerState.DONE;
        hint.setTextColor(done ? pal.alarm : pal.sub);
        boolean empty = setting && st.setSeconds() <= 0;

        // typing layout: smaller face, keypad up, table and controls out of the way
        int size = dialSize(typing);
        LinearLayout.LayoutParams dl = (LinearLayout.LayoutParams) dial.getLayoutParams();
        if (dl.width != size) { dl.width = size; dl.height = size; dl.topMargin = px(typing ? 0 : 8); dial.setLayoutParams(dl); }
        keypad.setVisibility(typing ? View.VISIBLE : View.GONE);
        interp.setVisibility(typing ? View.VISIBLE : View.GONE);
        table.setVisibility(typing ? View.GONE : View.VISIBLE);
        controls.setVisibility(typing ? View.INVISIBLE : View.VISIBLE);
        hint.setVisibility(typing ? View.INVISIBLE : View.VISIBLE);
        dial.setTyping(typing, typing && !typed.isEmpty() && typedSeconds() <= 86399 ? typedSeconds() : st.setSeconds());

        showTime();

        // typing readout
        if (typing) {
            long total = typedSeconds();
            boolean tooBig = total > 86399;
            String r = raw();
            int mIn = Integer.parseInt(r.substring(2, 4)), sIn = Integer.parseInt(r.substring(4, 6));
            long h = total / 3600, m = total % 3600 / 60, s = total % 60;
            String line;
            if (typed.isEmpty()) line = "Digits fill in from the right";
            else if (tooBig) line = "MAX IS 23:59:59";
            else if (mIn > 59 || sIn > 59) line = (mIn > 59 ? mIn + " MIN" : sIn + " SEC") + " ROLLS OVER → " + h + " HR " + m + " MIN " + s + " SEC";
            else line = "= " + h + " HR " + m + " MIN " + s + " SEC";
            interp.setText(line);
            interp.setTextColor(tooBig ? pal.alarm : typed.isEmpty() ? pal.sub : pal.ink);
            boolean canSet = !tooBig;
            int zeroKeys = typed.isEmpty() ? pal.faint : pal.ink; // a leading zero does nothing
            key0.setTextColor(zeroKeys);
            key00.setTextColor(zeroKeys);
            setKey.setText(typed.isEmpty() ? "CANCEL" : "SET " + h + ":" + two(m) + ":" + two(s));
            setKey.setBackground(canSet ? Pad.filled(pal, dp, pal.ink) : Pad.outlined(pal, dp, false));
            setKey.setTextColor(canSet ? pal.pad : pal.faint);
        }

        // table
        faceLabel.setText(Prefs.style(this));
        alertLabel.setText(Prefs.anim(this) + " · " + Sounds.selectedName(this));
        ((View) alertLabel.getParent()).setContentDescription("Time's up alert: " + Prefs.anim(this) + ", " + Sounds.selectedName(this) + ". Change");
        ((View) faceLabel.getParent()).setContentDescription("Countdown face: " + Prefs.style(this) + ". Change");

        // controls
        String label = setting ? "START" : mode == TimerState.RUN ? "PAUSE" : mode == TimerState.PAUSE ? "RESUME" : "DISMISS";
        primary.setText(label);
        primary.setBackground(empty ? Pad.outlined(pal, dp, false) : Pad.filled(pal, dp, done ? pal.alarm : pal.ink));
        primary.setTextColor(empty ? pal.faint : pal.pad);
        boolean zeroOn = setting && !empty;
        zero.setEnabled(zeroOn);
        zero.setTextColor(zeroOn ? pal.ink : pal.faint);
        zero.setBackground(Pad.outlined(pal, dp, zeroOn));
        reset.setEnabled(running);
        reset.setBackground(Pad.outlined(pal, dp, running));
        resetIcon.setColour(running ? pal.ink : pal.faint);
        if (setting) hint.setText(empty ? "Drag round the face, or tap a number to type"
                : "Tap " + new String[]{"HR", "MIN", "SEC"}[dial.getUnit()] + " again to type, or flip to start");
        else if (done) hint.setText("Time's up: pick the phone up, or tap Dismiss");
        else if (mode == TimerState.PAUSE) hint.setText("Paused: resume, or reset to the set time");
        else hint.setText("Flip face-down to show it on the back");

        dial.invalidate();
        handler.removeCallbacks(frame);
        if (mode == TimerState.RUN || mode == TimerState.DONE) handler.post(frame);
    }

    /** The extruded time: the set time, the time left, or the digits being typed. */
    private void showTime() {
        int mode = st.mode;
        boolean setting = mode == TimerState.SET, done = mode == TimerState.DONE;
        TimeView t = time;
        t.depth = typing ? 1f : IsoPad.frac(st);
        t.picked = setting && !typing ? dial.getUnit() : -1;
        t.alpha = done && !st.blink ? 0x48 : 0xFF;
        t.backCol = mode == TimerState.PAUSE ? pal.faint : done ? Palette.mix(pal.alarm, pal.pad, .55f) : pal.back;
        if (typing) {
            String r = raw();
            int n = typed.length();
            boolean tooBig = typedSeconds() > 86399;
            t.setText(r.substring(0, 2) + ":" + r.substring(2, 4) + ":" + r.substring(4, 6));
            t.inks = new int[8];
            for (int i = 0, d = 0; i < 8; i++) {
                if (i == 2 || i == 5) { t.inks[i] = pal.faint; continue; }
                boolean on = d >= 6 - n;
                t.inks[i] = tooBig ? pal.alarm : on ? pal.ink : pal.faint;
                d++;
            }
            t.unitInks = new int[]{n >= 5 ? pal.sub : pal.faint, n >= 3 ? pal.sub : pal.faint, n >= 1 ? pal.sub : pal.faint};
        } else {
            long secs = st.displaySeconds();
            long hh = secs / 3600, mm = secs % 3600 / 60, ss = secs % 60;
            t.setText(two(hh) + ":" + two(mm) + ":" + two(ss));
            int ink = done ? pal.alarm : mode == TimerState.PAUSE ? pal.sub : pal.ink;
            t.inks = new int[8];
            java.util.Arrays.fill(t.inks, ink);
            // an hour part of 00 fades back unless you're setting it
            if (hh == 0 && !(setting && dial.getUnit() == TimerState.UNIT_H)) { t.inks[0] = pal.faint; t.inks[1] = pal.faint; t.inks[2] = pal.faint; }
            int u = done ? pal.alarm : pal.sub;
            t.unitInks = new int[]{u, u, u};
        }
        t.setClickable(setting);
        t.invalidate();
    }

    // ---- lifecycle -------------------------------------------------------------------

    @Override
    protected void onResume() {
        super.onResume();
        if (pal.stale(this)) { recreate(); return; } // theme changed in Settings
        st.addListener(this);
        if (gravity != null) sensors.registerListener(this, gravity, SensorManager.SENSOR_DELAY_UI);
        refresh();
        WidgetUpdater.updateAll(this); // picks up a new wallpaper colour for the widgets
    }

    @Override
    protected void onPause() {
        st.removeListener(this);
        sensors.unregisterListener(this);
        handler.removeCallbacks(frame);
        faceDownSince = 0;
        if (st.mode == TimerState.SET) {
            st.save(this);
            WidgetUpdater.updateAll(this); // widgets show the duration you just set
        }
        super.onPause();
    }

    // ---- flip face-down to start -----------------------------------------------------

    @Override
    public void onSensorChanged(SensorEvent e) {
        float x = e.values[0], y = e.values[1], z = e.values[2];
        boolean faceDown = z < -8.5f && Math.abs(x) < 2.5f && Math.abs(y) < 2.5f;
        if (!faceDown || typing || st.mode != TimerState.SET || st.setSeconds() <= 0) {
            faceDownSince = 0;
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (faceDownSince == 0) {
            faceDownSince = now;
        } else if (now - faceDownSince > FLIP_HOLD_MS) {
            faceDownSince = 0;
            dial.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
            startTimer(true);
        }
    }

    @Override public void onAccuracyChanged(Sensor s, int a) {}

    // ---- helpers ---------------------------------------------------------------------

    private int px(float v) { return Math.round(v * dp); }

    private static String two(long n) { return n < 10 ? "0" + n : String.valueOf(n); }

    /**
     * The time as the widgets draw it: seven-segment lettering extruded on the isometric grid, depth =
     * time left, with a red Z dimension on the depth and HR / MIN / SEC under the digit pairs. Three
     * transparent children cover the pairs, so each unit is its own tap target for TalkBack too.
     */
    final class TimeView extends FrameLayout {
        String text = "00:00:00";
        int[] inks = new int[8], unitInks = new int[3];
        int picked = TimerState.UNIT_M, alpha = 0xFF, backCol;
        float depth = 1f;
        private final View[] hit = new View[3];
        private final float[] centres = new float[3], bounds = new float[4];
        private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float s, x0, top;
        private boolean classicZ;

        TimeView(Context c) {
            super(c);
            setWillNotDraw(false);
            label.setTypeface(Fonts.monoBold(c));
            label.setTextAlign(Paint.Align.CENTER);
            label.setLetterSpacing(0.15f);
            line.setStyle(Paint.Style.STROKE);
            backCol = pal.back;
            String[] spoken = {"Hours", "Minutes", "Seconds"};
            for (int i = 0; i < 3; i++) {
                final int u = i;
                View v = new View(c);
                v.setContentDescription(spoken[i]);
                v.setFocusable(true);
                v.setBackground(Pad.ripple(pal, null));
                v.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View view) { onSegment(u); }
                });
                hit[i] = v;
                addView(v);
            }
        }

        @Override public void setClickable(boolean on) {
            if (hit == null) return; // called by the View constructor, before the fields exist
            for (View v : hit) if (v != null) { v.setClickable(on || typing); v.setEnabled(on || typing); }
        }

        /** The size fits the widest time (88:88:88); the spacing and centring follow the digits shown. */
        private void geometry(int w) {
            classicZ = Prefs.classicZ(getContext());
            // the 2.4.7 Z sits past the back corner and above it: more room right and on top
            // (the Z reaches about 24 dp past the back corner: 12-unit lines, then the Z, at 1.1 dp a unit;
            // x0 below keeps 3/4 of zRoom on the right)
            float zRoom = (classicZ ? 18 : 38) * dp;
            s = Math.min(40 * dp, (w - zRoom) / (IsoPad.width("88:88:88", 1) + .6f * .866f));
            float tw = IsoPad.width(text, s);
            x0 = (w - tw - .6f * s * .866f - zRoom) / 2 + zRoom * .25f;
            top = .6f * s * .5f + (classicZ ? 6 : 12) * dp;
            for (int i = 0; i < 3; i++) centres[i] = x0 + (IsoPad.left(text, 3 * i, s) + IsoPad.right(text, 3 * i + 1, s)) / 2;
            bounds[0] = 0;
            bounds[1] = x0 + IsoPad.left(text, 2, s);
            bounds[2] = x0 + IsoPad.left(text, 5, s);
            bounds[3] = w;
        }

        void setText(String t) {
            if (t.equals(text)) return;
            text = t;
            requestLayout();   // the tap areas follow the digits
        }

        @Override protected void onMeasure(int ws, int hs) {
            int w = MeasureSpec.getSize(ws);
            geometry(w);
            int h = Math.round(top + 2 * s + 38 * dp);
            setMeasuredDimension(w, h);
            for (View v : hit) v.measure(MeasureSpec.makeMeasureSpec(w / 3, MeasureSpec.EXACTLY), MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
        }

        @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
            geometry(r - l);
            for (int i = 0; i < 3; i++) hit[i].layout(Math.round(bounds[i]), 0, Math.round(bounds[i + 1]), b - t);
        }

        @Override protected void onDraw(Canvas c) {
            float d = .6f * s * depth, fw = Math.max(2f, .1f * s);
            IsoPad.wire(c, text, x0, top, s, d, fw, inks, backCol, alpha);
            if (Prefs.classicZ(getContext()) != classicZ) requestLayout();   // switched on the Widget colour page
            // the Z dimension: how deep the time still is (2.4.7, as on the widgets)
            if (d > 1.5f * dp && !classicZ) {
                float fx = x0 + IsoPad.width(text, s);
                label.setTextSize(10 * dp);
                label.setLetterSpacing(0);
                int lineCol = (pal.acc & 0x00FFFFFF) | (alpha << 24), textCol = (pal.accText & 0x00FFFFFF) | (alpha << 24);
                IsoPad.zDimension(c, fx, top, fx + d * .866f, top - d * .5f, 1.1f * dp, lineCol, textCol, label, false);
                label.setTextAlign(Paint.Align.CENTER);
                label.setLetterSpacing(0.15f);
            } else if (d > 1.5f * dp) {
                float zx = x0 + IsoPad.width(text, s) + 7 * dp, zy = top;
                float ex = zx + d * .866f, ey = zy - d * .5f;
                line.setColor(pal.acc);
                line.setAlpha(alpha);
                line.setStrokeWidth(Math.max(1f, 1.2f * dp));
                c.drawLine(zx, zy, ex, ey, line);
                float nx = .5f * 4 * dp, ny = .866f * 4 * dp; // ticks across the dimension line
                c.drawLine(zx - nx, zy - ny, zx + nx, zy + ny, line);
                c.drawLine(ex - nx, ey - ny, ex + nx, ey + ny, line);
                label.setTextSize(10 * dp);
                label.setColor(pal.accText);
                label.setAlpha(alpha);
                c.drawText("Z", (zx + ex) / 2 + 8 * dp, (zy + ey) / 2 - 2 * dp, label);
            }
            // HR / MIN / SEC, the picked one red and underlined
            String[] units = {"HR", "MIN", "SEC"};
            float base = top + 2 * s + 22 * dp;
            label.setTextSize(12 * getResources().getDisplayMetrics().scaledDensity);
            for (int i = 0; i < 3; i++) {
                boolean on = i == picked;
                label.setColor(on ? pal.accText : unitInks[i]);
                label.setAlpha(255);
                c.drawText(units[i], centres[i], base, label);
                if (on) {
                    line.setColor(pal.acc);
                    line.setAlpha(255);
                    line.setStrokeWidth(2 * dp);
                    c.drawLine(centres[i] - 22 * dp, base + 9 * dp, centres[i] + 22 * dp, base + 9 * dp, line);
                }
            }
            long secs = st.displaySeconds();
            setContentDescription(null);
            hit[0].setContentDescription("Hours, " + (typing ? text.substring(0, 2) : secs / 3600));
            hit[1].setContentDescription("Minutes, " + (typing ? text.substring(3, 5) : secs % 3600 / 60));
            hit[2].setContentDescription("Seconds, " + (typing ? text.substring(6, 8) : secs % 60));
        }
    }
}
