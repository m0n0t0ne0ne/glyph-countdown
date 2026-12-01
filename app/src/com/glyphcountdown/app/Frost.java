package com.glyphcountdown.app;

import android.app.WallpaperManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Environment;
import android.provider.Settings;
import android.view.WindowManager;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Background › Blur (2.4.5): the wallpaper behind a widget, blurred and darkened like Nothing's
 * own translucent widgets. A widget can't blur what's behind it, so this reads the wallpaper
 * (which needs All files access on Android 13+) and crops the patch at the widget's position,
 * learnt from the launcher's source bounds when the widget is tapped. The blur and tone (Gaussian
 * sigma 4 dp as three box passes, then x0.60 - 2) were fitted against Nothing Launcher's own
 * widgets in the owner's Clear icons app.
 */
final class Frost {
    private Frost() {}

    static final float SIGMA_DP = 4f, GAIN = 0.60f, OFFSET = -2f;

    private static Bitmap screen;
    private static int screenWallpaperId = Integer.MIN_VALUE;
    /** Last few patches: widgets redraw every second while the timer runs. */
    private static final Map<String, Bitmap> cache = new LinkedHashMap<String, Bitmap>(8, .75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Bitmap> e) { return size() > 8; }
    };

    static boolean hasAccess() {
        return Environment.isExternalStorageManager();
    }

    /** The system page where the owner turns on All files access for this app. */
    static Intent accessSettings(Context c) {
        return new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.parse("package:" + c.getPackageName())).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
    }

    /** The wallpaper as it appears on the home screen, at screen resolution. Null without access. */
    static synchronized Bitmap screen(Context ctx) {
        if (!hasAccess()) return null;
        WallpaperManager wm = WallpaperManager.getInstance(ctx);
        int id = wm.getWallpaperId(WallpaperManager.FLAG_SYSTEM);
        if (screen != null && id == screenWallpaperId) return screen;
        Drawable d;
        try {
            d = wm.getDrawable();
        } catch (RuntimeException e) {
            return null;
        }
        if (d == null) return null;
        Rect scr = ctx.getSystemService(WindowManager.class).getMaximumWindowMetrics().getBounds();
        int sw = scr.width(), sh = scr.height();
        int iw = Math.max(1, d.getIntrinsicWidth()), ih = Math.max(1, d.getIntrinsicHeight());
        // like the system ImageWallpaper: fill the screen, centre-crop, never scale down
        float k = Math.max(1f, Math.max(sw / (float) iw, sh / (float) ih));
        float dw = iw * k, dh = ih * k;
        Bitmap out = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888);
        int left = Math.round((sw - dw) / 2f), top = Math.round((sh - dh) / 2f);
        d.setBounds(left, top, left + Math.round(dw), top + Math.round(dh));
        d.draw(new Canvas(out));
        screen = out;
        screenWallpaperId = id;
        cache.clear();
        return out;
    }

    /** The frosted patch of the given screen rect, scaled to w×h. Null if unavailable. */
    static synchronized Bitmap frosted(Context ctx, Rect area, int w, int h) {
        Bitmap scr = screen(ctx);
        if (scr == null || area == null || area.isEmpty() || w <= 0 || h <= 0) return null;
        String key = area.flattenToString() + "/" + w + "x" + h;
        Bitmap hit = cache.get(key);
        if (hit != null) return hit;

        float sigma = SIGMA_DP * ctx.getResources().getDisplayMetrics().density;
        int m = (int) Math.ceil(sigma * 3);
        // crop with a margin; anything off-screen repeats the nearest edge pixel
        int cw = area.width() + 2 * m, ch = area.height() + 2 * m;
        int[] px = new int[cw * ch];
        int W = scr.getWidth(), H = scr.getHeight();
        int[] row = new int[W];
        for (int y = 0; y < ch; y++) {
            int sy = clamp(area.top - m + y, 0, H - 1);
            scr.getPixels(row, 0, W, 0, sy, W, 1);
            for (int x = 0; x < cw; x++) px[y * cw + x] = row[clamp(area.left - m + x, 0, W - 1)];
        }
        // three box passes approximate a Gaussian
        int r = Math.max(1, Math.round((float) (Math.sqrt(12 * sigma * sigma / 3 + 1) - 1) / 2));
        int[] tmp = new int[px.length];
        for (int i = 0; i < 3; i++) {
            boxH(px, tmp, cw, ch, r);
            boxV(tmp, px, cw, ch, r);
        }
        for (int i = 0; i < px.length; i++) {
            int p = px[i];
            px[i] = 0xFF000000 | (tone((p >> 16) & 255) << 16) | (tone((p >> 8) & 255) << 8) | tone(p & 255);
        }
        Bitmap blurred = Bitmap.createBitmap(px, cw, ch, Bitmap.Config.ARGB_8888);
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        new Canvas(out).drawBitmap(blurred, new Rect(m, m, m + area.width(), m + area.height()),
                new Rect(0, 0, w, h), new Paint(Paint.FILTER_BITMAP_FLAG));
        blurred.recycle();
        cache.put(key, out);
        return out;
    }

    private static int tone(int c) {
        return clamp(Math.round(c * GAIN + OFFSET), 0, 255);
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private static void boxH(int[] in, int[] out, int w, int h, int r) {
        float div = 2 * r + 1;
        for (int y = 0; y < h; y++) {
            int base = y * w, sr = 0, sg = 0, sb = 0;
            for (int i = -r; i <= r; i++) {
                int p = in[base + clamp(i, 0, w - 1)];
                sr += (p >> 16) & 255; sg += (p >> 8) & 255; sb += p & 255;
            }
            for (int x = 0; x < w; x++) {
                out[base + x] = 0xFF000000 | (Math.round(sr / div) << 16) | (Math.round(sg / div) << 8) | Math.round(sb / div);
                int pa = in[base + clamp(x + r + 1, 0, w - 1)], pr = in[base + clamp(x - r, 0, w - 1)];
                sr += ((pa >> 16) & 255) - ((pr >> 16) & 255);
                sg += ((pa >> 8) & 255) - ((pr >> 8) & 255);
                sb += (pa & 255) - (pr & 255);
            }
        }
    }

    private static void boxV(int[] in, int[] out, int w, int h, int r) {
        float div = 2 * r + 1;
        for (int x = 0; x < w; x++) {
            int sr = 0, sg = 0, sb = 0;
            for (int i = -r; i <= r; i++) {
                int p = in[clamp(i, 0, h - 1) * w + x];
                sr += (p >> 16) & 255; sg += (p >> 8) & 255; sb += p & 255;
            }
            for (int y = 0; y < h; y++) {
                out[y * w + x] = 0xFF000000 | (Math.round(sr / div) << 16) | (Math.round(sg / div) << 8) | Math.round(sb / div);
                int pa = in[clamp(y + r + 1, 0, h - 1) * w + x], pr = in[clamp(y - r, 0, h - 1) * w + x];
                sr += ((pa >> 16) & 255) - ((pr >> 16) & 255);
                sg += ((pa >> 8) & 255) - ((pr >> 8) & 255);
                sb += (pa & 255) - (pr & 255);
            }
        }
    }
}
