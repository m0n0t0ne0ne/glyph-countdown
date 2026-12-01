package com.glyphcountdown.app;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Renders Glyph Matrix clips from the app's own drawing code (MatrixRenderer, CountdownStyles,
 * MorphEngine) into PNG frame folders, for ffmpeg to encode.
 * Usage: Render <outDir> <kind> <name> <size> <px> <seconds> [args]
 *   kind = face    : countdown style, total countdown time-lapsed over the clip
 *   kind = anim    : time's-up animation
 *   kind = hero    : real-time ring countdown from N s, then the default time's-up blink
 */
public class Render {
    static final int FPS = 30;

    public static void main(String[] a) throws Exception {
        File out = new File(a[0]); out.mkdirs();
        String kind = a[1], name = a[2];
        int n = Integer.parseInt(a[3]), px = Integer.parseInt(a[4]);
        double secs = Double.parseDouble(a[5]);
        int frames = (int) Math.round(secs * FPS);
        for (int f = 0; f < frames; f++) {
            double t = f / (double) FPS;
            double[] v;
            if (kind.equals("face")) {
                // a 25 min countdown, time-lapsed: full to empty over the clip, holding the last 0.4 s
                double total = Double.parseDouble(a[6]);
                double p = Math.min(1, t / (secs - 0.4));
                v = face(name, n, total * (1 - p), total, t);
            } else if (kind.equals("anim")) {
                double loop = MorphEngine.naturalSeconds(name);
                if (name.equals("Default")) {
                    v = lv(MatrixRenderer.doneFrame(n, ((int) (t / 0.5)) % 2 == 0), 4095);
                } else {
                    v = lv(MorphEngine.frame(name, n, (t % loop) / loop), 1);
                }
            } else { // hero
                double from = Double.parseDouble(a[6]);
                double rem = from - t;
                if (rem > 0) v = face(name, n, rem, from, t);
                else v = lv(MatrixRenderer.doneFrame(n, ((int) ((t - from) / 0.5)) % 2 == 0), 4095);
            }
            ImageIO.write(draw(v, n, px), "png", new File(out, String.format("f%04d.png", f)));
        }
    }

    static double[] face(String style, int n, double rem, double total, double wall) {
        if (style.equals("Ring")) {
            return lv(MatrixRenderer.runFrame(n, (long) Math.ceil(rem * 1000), (long) (total * 1000), false), 4095);
        }
        CountdownStyles.Moment m = new CountdownStyles.Moment();
        m.remExact = rem; m.frac = Math.min(1, rem / total); m.wallSec = wall; m.paused = false;
        return CountdownStyles.draw(style, n, m);
    }

    static double[] lv(int[] p, double full) {
        double[] v = new double[p.length];
        for (int i = 0; i < p.length; i++) v[i] = p[i] / full;
        return v;
    }

    static boolean onMatrix(int n, int r, int c) { return MorphEngine.onMatrix(n, r, c); }

    /** The matrix as it looks on the phone: round LEDs behind dark glass. */
    static BufferedImage draw(double[] v, int n, int px) {
        BufferedImage im = new BufferedImage(px, px, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = im.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0x0A0C0D)); g.fillRect(0, 0, px, px);
        double pitch = px / (n + 1.6), off = (px - pitch * n) / 2, r = pitch * 0.36;
        // soft glow pass, then the LED cores
        for (int pass = 0; pass < 2; pass++) {
            for (int row = 0; row < n; row++) for (int col = 0; col < n; col++) {
                if (!onMatrix(n, row, col)) continue;
                double b = Math.max(0, Math.min(1, v[row * n + col]));
                double cx = off + (col + .5) * pitch, cy = off + (row + .5) * pitch;
                if (pass == 0) {
                    if (b < 0.05) continue;
                    double gr = r * 2.1;
                    g.setColor(new Color(255, 255, 255, (int) (38 * b)));
                    g.fill(new Ellipse2D.Double(cx - gr, cy - gr, gr * 2, gr * 2));
                } else {
                    int base = 0x1A;
                    int c = (int) (base + (250 - base) * Math.pow(b, 0.8));
                    g.setColor(new Color(c, c, Math.min(255, c + (b > 0.05 ? 0 : 2))));
                    g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
                }
            }
        }
        g.dispose();
        return im;
    }
}
