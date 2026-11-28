package com.glyphcountdown.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

import com.nothing.ketchum.Common;

/**
 * The glyph face is the dial (2.4: drawn on the Isometric Pad). A live preview of the Glyph Matrix,
 * in the countdown style picked in Settings, is a wireframe disc whose thickness is the time left,
 * inside a ring of 30 ticks. While setting, drag round the ring to set the picked unit: the ticks
 * light in ink clockwise from 12 and a red handle rides on them. While the timer runs the ticks,
 * the face and the disc's depth drain back toward 12, the same way the matrix on the back does.
 */
public class DialView extends View {
    public interface Listener {
        void onValueChanged(int unit, int value);
        void onUnitPicked(int unit);
    }

    private final Palette pal;

    private final TimerState st = TimerState.get();
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int matrixSize;

    private Listener listener;
    private int unit = TimerState.UNIT_M;
    private boolean dragging;
    private boolean typing;
    private long previewSeconds = -1;   // while typing: the typed time, shown on the face

    public DialView(Context c) {
        super(c);
        pal = Palette.of(c);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.SQUARE);
        int n = MatrixRenderer.SIZE;
        try { if (Common.is25111p()) n = MatrixRenderer.SIZE_SMALL; } catch (Throwable ignored) {}
        matrixSize = n;
        setFocusable(true);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }

    public void setListener(Listener l) { listener = l; }

    public void setUnit(int u) { unit = u; invalidate(); }

    public int getUnit() { return unit; }

    /** While typing, the face shows the typed time and the ring stays full; the dial ignores drags. */
    public void setTyping(boolean on, long seconds) {
        typing = on;
        previewSeconds = on ? seconds : -1;
        invalidate();
    }

    @Override
    protected void onMeasure(int wSpec, int hSpec) {
        int w = MeasureSpec.getSize(wSpec);
        setMeasuredDimension(w, w); // always square
    }

    @Override
    protected void onDraw(Canvas c) {
        float size = getWidth(), k = size / 300f, cx = size / 2f, cy = size / 2f;
        int mode = st.mode;
        boolean setting = mode == TimerState.SET;
        boolean done = mode == TimerState.DONE;
        boolean paused = mode == TimerState.PAUSE;
        int alpha = done && !st.blink ? 0x48 : 0xFF;   // pulses with the alarm

        // ---- ring of 30 ticks, like a drafting protractor: lit ticks in ink, the rest in grid blue
        double frac;
        int lit;
        int litColor = pal.ink;
        if (typing) {
            frac = 1; lit = 30;
        } else if (setting) {
            frac = (double) st.get(unit) / TimerState.maxFor(unit);
            lit = (int) Math.round(frac * 30);
        } else if (done) {
            frac = 1; lit = 30; litColor = pal.alarm;
        } else {
            frac = st.totalMs > 0 ? (double) st.remainingNow() / st.totalMs : 0;
            lit = (int) Math.ceil(frac * 30);
            if (paused) litColor = pal.sub;
        }
        float r1 = 120 * k, r2 = 137 * k;
        for (int i = 0; i < 30; i++) {
            double a = Math.toRadians(i * 12);
            float sx = (float) Math.sin(a), sy = (float) -Math.cos(a);
            boolean on = i < lit;
            boolean major = i % 5 == 0;
            float in = major ? r1 - 4 * k : r1;
            line.setColor(on ? withAlpha(litColor, alpha) : pal.back);   // unlit in back-edge blue, clear of the ruling
            line.setStrokeWidth((on ? 2.6f : 1.4f) * k);
            c.drawLine(cx + sx * in, cy + sy * in, cx + sx * r2, cy + sy * r2, line);
        }

        // ---- the face: a wireframe disc, as thick as the time left, carrying the live Glyph Matrix preview
        float mr = 108 * k;
        double depthFrac = typing || setting ? 1 : IsoPad.frac(st);
        float d = (float) (12 * k * depthFrac), dx = d * .866f, dy = -d * .5f;
        if (d > .5f) {
            line.setColor(withAlpha(pal.back, alpha));
            line.setStrokeWidth(Math.max(1f, 1.1f * k));
            c.drawCircle(cx + dx, cy + dy, mr, line);
            // the two tangents joining front and back circles
            double ta = Math.atan2(dy, dx) + Math.PI / 2;
            float tx = (float) Math.cos(ta) * mr, ty = (float) Math.sin(ta) * mr;
            line.setStrokeWidth(Math.max(1f, .8f * k));
            c.drawLine(cx + tx, cy + ty, cx + tx + dx, cy + ty + dy, line);
            c.drawLine(cx - tx, cy - ty, cx - tx + dx, cy - ty + dy, line);
        }
        int inkOverride = done ? (st.blink ? pal.alarm : Palette.mix(pal.alarm, pal.pad, .6f)) : paused ? pal.sub : 0;
        Pad.matrix(c, fill, pal, face(matrixSize), matrixSize, cx, cy, mr, 1.6f * k, inkOverride);

        // ---- the handle, while setting: a red ring that rides the ticks (filled while you drag)
        if (setting && !typing) {
            double a = frac * 2 * Math.PI;
            float hr = (r1 + r2) / 2;
            float hx = cx + (float) Math.sin(a) * hr, hy = cy - (float) Math.cos(a) * hr;
            float rad = (dragging ? 13 : 11) * k;
            int col = st.setSeconds() <= 0 && !dragging ? pal.sub : pal.acc;
            fill.setStyle(Paint.Style.FILL);
            fill.setColor(dragging ? col : pal.pad);
            c.drawCircle(hx, hy, rad, fill);
            line.setColor(col);
            line.setStrokeWidth(2.4f * k);
            c.drawCircle(hx, hy, rad, line);
        }

        setContentDescription(describe());
    }

    private static int withAlpha(int color, int alpha) {
        if (alpha >= 0xFF) return color;
        return (((color >>> 24) * alpha / 0xFF) << 24) | (color & 0xFFFFFF);
    }

    /** One frame of the chosen countdown style, as perceived brightness 0..1 per LED. */
    private double[] face(int n) {
        String style = Prefs.style(getContext());
        long totalMs, remMs;
        boolean paused = st.mode == TimerState.PAUSE;
        if (st.mode == TimerState.DONE) {
            int[] px = MatrixRenderer.doneFrame(n, st.blink);
            return toBrightness(px);
        } else if (typing || st.mode == TimerState.SET) {
            long secs = typing ? Math.max(0, previewSeconds) : st.setSeconds();
            remMs = secs * 1000; totalMs = Math.max(1, remMs);
        } else {
            remMs = st.remainingNow(); totalMs = Math.max(1, st.totalMs);
        }
        if (CountdownStyles.RING.equals(style)) {
            return toBrightness(MatrixRenderer.runFrame(n, remMs, totalMs, paused));
        }
        CountdownStyles.Moment m = new CountdownStyles.Moment();
        m.remExact = remMs / 1000.0;
        m.frac = Math.min(1, (double) remMs / totalMs);
        m.wallSec = SystemClock.elapsedRealtime() / 1000.0;
        m.paused = paused;
        return CountdownStyles.draw(style, n, m);
    }

    private static double[] toBrightness(int[] px) {
        double[] v = new double[px.length];
        for (int i = 0; i < px.length; i++) v[i] = px[i] / 4095.0;
        return v;
    }

    // ---- touch: drag round the ring to set the picked unit -----------------------------

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        if (st.mode != TimerState.SET || typing) return false;
        float x = e.getX(), y = e.getY();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                float dx = x - getWidth() / 2f, dy = y - getHeight() / 2f;
                if (Math.hypot(dx, dy) < getWidth() * 0.15) return false;
                dragging = true;
                getParent().requestDisallowInterceptTouchEvent(true);
                applyTouch(x, y);
                invalidate();
                return true;
            case MotionEvent.ACTION_MOVE:
                if (dragging) applyTouch(x, y);
                return true;
            case MotionEvent.ACTION_UP:
                performClick();
                // fall through
            case MotionEvent.ACTION_CANCEL:
                dragging = false;
                invalidate();
                return true;
        }
        return super.onTouchEvent(e);
    }

    @Override public boolean performClick() { return super.performClick(); }

    private void applyTouch(float x, float y) {
        float dx = x - getWidth() / 2f, dy = y - getHeight() / 2f;
        if (Math.hypot(dx, dy) < getWidth() * 0.08) return;
        double a = Math.toDegrees(Math.atan2(dx, -dy));
        if (a < 0) a += 360;
        int max = TimerState.maxFor(unit);
        int v = (int) Math.round(a / 360 * max) % max;
        if (v != st.get(unit)) {
            performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            if (listener != null) listener.onValueChanged(unit, v);
        }
        invalidate();
    }

    // ---- accessibility: swipe up/down with TalkBack to change the picked unit ----------

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        info.setClassName("android.widget.SeekBar");
        if (st.mode == TimerState.SET && !typing) {
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
            info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
        }
    }

    @Override
    public boolean performAccessibilityAction(int action, Bundle args) {
        if (st.mode == TimerState.SET && !typing && listener != null
                && (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD
                || action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD)) {
            int max = TimerState.maxFor(unit);
            int step = action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD ? 1 : max - 1;
            listener.onValueChanged(unit, (st.get(unit) + step) % max);
            return true;
        }
        return super.performAccessibilityAction(action, args);
    }

    private String describe() {
        long secs = st.displaySeconds();
        String t = (secs / 3600) + " hours " + ((secs % 3600) / 60) + " minutes " + (secs % 60) + " seconds";
        if (st.mode == TimerState.SET) {
            return "Timer face, " + t + ". Drag round it to set the "
                    + (unit == 0 ? "hours" : unit == 1 ? "minutes" : "seconds");
        }
        return t + " remaining";
    }
}
