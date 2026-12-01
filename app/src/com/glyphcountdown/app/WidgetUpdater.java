package com.glyphcountdown.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Bundle;
import android.widget.RemoteViews;

/** Redraws every placed widget from the current timer state. */
final class WidgetUpdater {
    private WidgetUpdater() {}

    static final String EXTRA_KIND = "widget_kind", EXTRA_ZONE = "widget_zone";

    /**
     * Remembers where a tapped widget sits, from the launcher's source bounds (Background › Blur
     * needs it). The bounds are the tapped zone's: the 2×2 is the time over the table (110 : 60
     * of its height), the 2×1 the time beside the SET column (110 : 60 of its width).
     */
    static void recordTap(Context c, Intent in) {
        if (in == null) return;
        Rect b = in.getSourceBounds();
        int id = in.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1);
        if (b == null || b.isEmpty() || id < 0) return;
        int kind = in.getIntExtra(EXTRA_KIND, WidgetRenderer.K1);
        boolean open = "open".equals(in.getStringExtra(EXTRA_ZONE));
        Rect w = new Rect(b);
        if (kind == WidgetRenderer.K4) {
            if (open) w.top = b.bottom - Math.round(b.height() * 170f / 60f);
            else w.bottom = b.top + Math.round(b.height() * 170f / 110f);
        } else if (kind == WidgetRenderer.K2) {
            if (open) w.left = b.right - Math.round(b.width() * 170f / 60f);
            else w.right = b.left + Math.round(b.width() * 170f / 110f);
        }
        if (w.equals(Prefs.widgetBounds(c, id))) return;
        Prefs.setWidgetBounds(c, id, w);
        if (Prefs.widgetBackground(c) == Prefs.BG_BLUR) updateAll(c);
    }

    static void updateAll(Context c) {
        try {
            TimerState.get().load(c);
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            update(c, m, Widget1x1.class, WidgetRenderer.K1);
            update(c, m, Widget2x1.class, WidgetRenderer.K2);
            update(c, m, Widget2x2.class, WidgetRenderer.K4);
        } catch (Throwable ignored) {
            // a widget failing to draw must never stop the timer
        }
    }

    private static void update(Context c, AppWidgetManager m, Class<?> cls, int kind) {
        int[] ids = m.getAppWidgetIds(new ComponentName(c, cls));
        for (int id : ids) {
            Bundle o = m.getAppWidgetOptions(id);
            int wDp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH);
            int hDp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
            if (wDp <= 0 || hDp <= 0) {
                wDp = kind == WidgetRenderer.K1 ? 80 : 170;
                hDp = kind == WidgetRenderer.K4 ? 170 : 80;
            }
            float d = c.getResources().getDisplayMetrics().density;
            float scale = Math.min(1f, 520f / Math.max(wDp * d, hDp * d)); // two bitmaps per update: keep them small
            int w = Math.round(wDp * d * scale), h = Math.round(hDp * d * scale);

            TimerState st = TimerState.get();
            boolean translucent = Prefs.get(c, Prefs.TRANSLUCENT);
            int bg = Prefs.widgetBackground(c);
            boolean grid = Prefs.widgetGrid(c);
            Bitmap frost = bg == Prefs.BG_BLUR ? Frost.frosted(c, Prefs.widgetBounds(c, id), w, h) : null;
            int colour = Prefs.widgetColour(c);
            // Both appearances are sent; the layout and layout-night variants each show one, so the
            // widget follows Settings › Display › Appearance even when this app isn't running.
            // Theme chosen in Settings: Light or Dark fills both slots with that theme, so the
            // phone's appearance no longer switches it; Phone keeps one of each.
            String theme = Palette.choice(c);
            Bitmap light, dark;
            if (Palette.PHONE.equals(theme)) {
                light = WidgetRenderer.render(c, kind, w, h, st, false, translucent, bg, grid, colour, frost);
                dark = WidgetRenderer.render(c, kind, w, h, st, true, translucent, bg, grid, colour, frost);
            } else {
                light = dark = WidgetRenderer.render(c, kind, w, h, st, Palette.DARK.equals(theme), translucent, bg, grid, colour, frost);
            }
            String pkg = c.getPackageName();
            int layout = res(c, "layout", kind == WidgetRenderer.K1 ? "widget_1x1"
                    : kind == WidgetRenderer.K2 ? "widget_2x1" : "widget_2x2");
            RemoteViews rv = new RemoteViews(pkg, layout);
            for (String n : new String[]{"w_image_light", "w_image_dark"}) {
                int image = res(c, "id", n);
                rv.setImageViewBitmap(image, n.endsWith("dark") ? dark : light);
                rv.setContentDescription(image, describe(st));
            }

            // Mutable so the launcher can add the tapped zone's source bounds (Background › Blur);
            // one pair per widget, so each tap says which widget it came from.
            PendingIntent toggle = PendingIntent.getForegroundService(c, 1000 + id * 4,
                    new Intent(c, TimerService.class).setAction(TimerService.ACTION_TOGGLE)
                            .putExtra(TimerService.EXTRA_FG, true)
                            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                            .putExtra(EXTRA_KIND, kind).putExtra(EXTRA_ZONE, "toggle"),
                    PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            PendingIntent open = PendingIntent.getActivity(c, 1001 + id * 4,
                    new Intent(c, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                            .putExtra(EXTRA_KIND, kind).putExtra(EXTRA_ZONE, "open"),
                    PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            rv.setOnClickPendingIntent(res(c, "id", "w_toggle"), toggle);
            rv.setContentDescription(res(c, "id", "w_toggle"), toggleLabel(st));
            if (kind == WidgetRenderer.K2) {
                rv.setOnClickPendingIntent(res(c, "id", "w_open"), open);
            } else if (kind == WidgetRenderer.K4) {
                // no Reset on the 2×2: reset from the app or the notification
                rv.setOnClickPendingIntent(res(c, "id", "w_open"), open);
            }
            m.updateAppWidget(id, rv);
        }
    }

    private static String toggleLabel(TimerState st) {
        switch (st.mode) {
            case TimerState.SET: return "Start timer";
            case TimerState.RUN: return "Pause timer";
            case TimerState.PAUSE: return "Resume timer";
            default: return "Dismiss alarm";
        }
    }

    private static String describe(TimerState st) {
        long s = st.displaySeconds();
        String t = (s / 3600) + " hours " + ((s % 3600) / 60) + " minutes " + (s % 60) + " seconds";
        switch (st.mode) {
            case TimerState.SET: return "Timer set to " + t;
            case TimerState.RUN: return t + " remaining";
            case TimerState.PAUSE: return "Paused, " + t + " remaining";
            default: return "Time's up";
        }
    }

    private static int res(Context c, String type, String name) {
        return c.getResources().getIdentifier(name, type, c.getPackageName());
    }
}
