package com.glyphcountdown.app;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.nothing.ketchum.Common;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything that happens when time's up, on one page: the Glyph Matrix animation, the alarm
 * sound, sound sync (stutter), dimming and vibration. A preview pinned at the top plays the
 * chosen animation with the chosen sound exactly as the alarm will. Changes save as they're made.
 */
public class TimesUpActivity extends Activity {
    private static final long FRAME_MS = 40;

    private int BLACK, WHITE, GREY, LIGHT, CARD, LINE, BORDER, OFF, DIVIDER, DIM, RED_TEXT, RED;
    private Palette pal;
    private float dp;
    private int size = MatrixRenderer.SIZE;

    private MatrixView preview;
    private TextView previewName, previewSound, previewMode, playButton;
    private LinearLayout animList;
    private final List<MatrixView> thumbs = new java.util.ArrayList<>();
    private final List<Pad.Radio> animRadios = new java.util.ArrayList<>();
    private Fold animFold, soundFold;
    private final TextView[] tabs = new TextView[2];
    private LinearLayout soundList;
    private LinearLayout syncGroup;
    private ToggleRow syncRow, dimRow, vibrateRow, pickupRow;
    private Slider slider;
    private TextView depthValue, syncNote;
    private View sliderCard;

    private boolean alarmTab;
    private MediaPlayer player;
    private int lastPos;
    private long repeats;
    private long clock0 = SystemClock.uptimeMillis();
    private volatile SoundSync.Profile profile;
    private String profileKey;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            preview.invalidate();
            if (animFold != null && animFold.open) for (MatrixView t : thumbs) t.invalidate();
            handler.postDelayed(this, FRAME_MS);
        }
    };

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        pal = Palette.of(this);
        BLACK = pal.bg; WHITE = pal.fg; GREY = pal.grey; LIGHT = pal.light; CARD = pal.card; LINE = pal.line;
        BORDER = pal.border; OFF = pal.switchOff; DIVIDER = pal.divider; DIM = pal.dim; RED_TEXT = pal.redText; RED = pal.acc;
        Palette.applyBars(this, pal);
        dp = getResources().getDisplayMetrics().density;
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        try { if (Common.is25111p()) size = MatrixRenderer.SIZE_SMALL; } catch (Throwable ignored) {}
        alarmTab = !Sounds.SRC_NOTHING.equals(Sounds.selectedSource(this));

        FrameLayout root = new FrameLayout(this);
        root.setBackground(Pad.ground(pal, dp));
        final LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        root.addView(page, new FrameLayout.LayoutParams(-1, -1));

        // header and the pinned preview stay put; everything else scrolls under them
        final LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.VERTICAL);
        page.addView(top);
        LinearLayout header = Pad.header(this, pal, "Time's up", "Back", dp);
        top.addView(header);
        top.addView(previewCard(), lp(-1, -2, 12));

        ScrollView scroll = new ScrollView(this);
        final LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(col, new FrameLayout.LayoutParams(-1, -2));
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets in) {
                android.graphics.Insets b = in.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                top.setPadding(px(24) + b.left, px(20) + b.top, px(24) + b.right, px(4));
                col.setPadding(px(24) + b.left, 0, px(24) + b.right, px(24) + b.bottom);
                return WindowInsets.CONSUMED;
            }
        });

        // animation and sound fold away, so the settings below show on arrival
        animFold = new Fold(col, "Animation");
        animList = new LinearLayout(this);
        animList.setOrientation(LinearLayout.VERTICAL);
        animFold.body.addView(animList, lp(-1, -2, 0));

        soundFold = new Fold(col, "Sound");
        LinearLayout seg = new LinearLayout(this);
        seg.setPadding(px(4), px(4), px(4), px(4));
        seg.setBackground(Pad.outlined(pal, dp, true));
        String[] labels = {"NOTHING", "ALARMS"};
        for (int i = 0; i < 2; i++) {
            final boolean isAlarm = i == 1;
            TextView t = text(labels[i], 13, LIGHT, Fonts.monoBold(this));
            t.setLetterSpacing(0.15f);
            t.setGravity(Gravity.CENTER);
            t.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (alarmTab != isAlarm) { alarmTab = isAlarm; renderSounds(); }
                }
            });
            LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(0, px(44), 1);
            if (i > 0) l.leftMargin = px(6);
            seg.addView(t, l);
            tabs[i] = t;
        }
        soundFold.body.addView(seg, lp(-1, -2, 12));
        soundList = new LinearLayout(this);
        soundList.setOrientation(LinearLayout.VERTICAL);
        soundFold.body.addView(soundList, lp(-1, -2, 6));

        // sync
        syncGroup = new LinearLayout(this);
        syncGroup.setOrientation(LinearLayout.VERTICAL);
        col.addView(syncGroup, lp(-1, -2, 0));
        syncRow = new ToggleRow("Sync with alarm sound", Prefs.SYNC);
        syncGroup.addView(syncRow.view, lp(-1, -2, 10));
        dimRow = new ToggleRow("Dim with notes", Prefs.DIM);
        syncGroup.addView(dimRow.view, lp(-1, -2, 10));
        syncGroup.addView(sliderCard(), lp(-1, -2, 10));
        syncNote = text("", 12, GREY, Fonts.mono(this));
        syncNote.setLineSpacing(0, 1.3f);
        col.addView(syncNote, lp(-1, -2, 10));

        // alarm
        vibrateRow = new ToggleRow("Vibrate", Prefs.VIBRATE);
        col.addView(vibrateRow.view, lp(-1, -2, 10));
        pickupRow = new ToggleRow("Pick up to dismiss", Prefs.PICKUP_DISMISS);
        col.addView(pickupRow.view, lp(-1, -2, 10));

        TextView foot = text("Changes save as you make them. Previews play at alarm volume.", 12, GREY, Fonts.mono(this));
        foot.setGravity(Gravity.CENTER);
        foot.setLineSpacing(0, 1.3f);
        col.addView(foot, lp(-1, -2, 24));

        setContentView(root);
        renderAnims();
        renderSounds();
        refresh();
    }

    // ---- building blocks ---------------------------------------------------------------

    private View previewCard() {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(0, px(8), 0, px(16));
        card.setBackground(Pad.ruled(pal, dp));
        preview = new MatrixView(this);
        preview.setContentDescription("Preview of the Glyph Matrix");
        card.addView(preview, new LinearLayout.LayoutParams(px(140), px(140)));
        LinearLayout side = new LinearLayout(this);
        side.setOrientation(LinearLayout.VERTICAL);
        previewName = text("", 18, WHITE, Fonts.monoBold(this));
        side.addView(previewName);
        previewSound = text("", 12, LIGHT, Fonts.mono(this));
        previewSound.setSingleLine(true);
        previewSound.setEllipsize(android.text.TextUtils.TruncateAt.END);
        side.addView(previewSound, lp(-1, -2, 6));
        previewMode = text("", 11, GREY, Fonts.mono(this));
        side.addView(previewMode, lp(-1, -2, 4));
        playButton = text("", 12, BLACK, Fonts.monoBold(this));
        playButton.setLetterSpacing(0.15f);
        playButton.setGravity(Gravity.CENTER);
        playButton.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { if (player != null) stopSound(); else playSound(); refresh(); }
        });
        side.addView(playButton, lp(-1, px(40), 10));
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(0, -2, 1);
        sl.leftMargin = px(14);
        card.addView(side, sl);
        return card;
    }

    private View sliderCard() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(0, px(16), 0, px(14));
        card.setBackground(Pad.ruled(pal, dp));
        LinearLayout head = new LinearLayout(this);
        head.addView(text("Dim level", 15, WHITE, Fonts.monoBold(this)), new LinearLayout.LayoutParams(0, -2, 1));
        depthValue = text("", 15, LIGHT, Fonts.monoBold(this));
        head.addView(depthValue);
        card.addView(head);
        slider = new Slider(this);
        card.addView(slider, lp(-1, px(36), 6));
        LinearLayout ends = new LinearLayout(this);
        ends.addView(text("Subtle", 11, GREY, Fonts.mono(this)), new LinearLayout.LayoutParams(0, -2, 1));
        ends.addView(text("Deep", 11, GREY, Fonts.mono(this)));
        card.addView(ends);
        sliderCard = card;
        return card;
    }

    /** The animation list, laid out like Countdown style: live preview, name and note, radio. */
    private void renderAnims() {
        animList.removeAllViews();
        thumbs.clear();
        animRadios.clear();
        String sel = Prefs.anim(this);
        for (int i = 0; i < MorphEngine.NAMES.length; i++) {
            final String name = MorphEngine.NAMES[i];
            boolean on = name.equals(sel);
            LinearLayout r = new LinearLayout(this);
            r.setGravity(Gravity.CENTER_VERTICAL);
            r.setMinimumHeight(px(68));
            r.setPadding(0, px(8), 0, px(8));
            r.setBackground(Pad.ruled(pal, dp));
            r.setClickable(true);
            r.setFocusable(true);
            r.setContentDescription("Animation " + name + (on ? ", selected" : ""));
            r.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    Prefs.setAnim(TimesUpActivity.this, name);
                    clock0 = SystemClock.uptimeMillis();
                    String now = Prefs.anim(TimesUpActivity.this);
                    for (int k = 0; k < animRadios.size(); k++) {
                        boolean picked = MorphEngine.NAMES[k].equals(now);
                        animRadios.get(k).on = picked;
                        animRadios.get(k).invalidate();
                        ((View) animRadios.get(k).getParent()).setContentDescription(
                                "Animation " + MorphEngine.NAMES[k] + (picked ? ", selected" : ""));
                    }
                    refresh();
                }
            });
            MatrixView thumb = new MatrixView(this);
            thumb.anim = name;
            thumbs.add(thumb);
            r.addView(thumb, new LinearLayout.LayoutParams(px(48), px(48)));
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(text(name, 15, WHITE, Fonts.monoBold(this)));
            TextView note = text(i < MorphEngine.NOTES.length ? MorphEngine.NOTES[i] : "", 12, GREY, Fonts.mono(this));
            note.setLineSpacing(0, 1.25f);
            texts.addView(note, lp(-1, -2, 4));
            LinearLayout.LayoutParams xl = new LinearLayout.LayoutParams(0, -2, 1);
            xl.leftMargin = px(16);
            xl.rightMargin = px(12);
            r.addView(texts, xl);
            Pad.Radio radio = new Pad.Radio(this, pal, on);
            animRadios.add(radio);
            r.addView(radio, new LinearLayout.LayoutParams(px(20), px(20)));
            animList.addView(r, new LinearLayout.LayoutParams(-1, -2));
        }
    }

    private void renderSounds() {
        for (int i = 0; i < 2; i++) {
            boolean on = (i == 1) == alarmTab;
            tabs[i].setBackground(on ? Pad.filled(pal, dp, pal.ink) : Pad.ripple(pal, null));
            tabs[i].setTextColor(on ? pal.pad : pal.ink);
            tabs[i].setSelected(on);
        }
        soundList.removeAllViews();
        List<Sounds.Item> items = Sounds.list(this, alarmTab ? RingtoneManager.TYPE_ALARM : RingtoneManager.TYPE_NOTIFICATION);
        String selUri = Sounds.selectedUriString(this);
        boolean defaultOnThisTab = alarmTab != Sounds.SRC_NOTHING.equals(Sounds.selectedSource(this));
        for (final Sounds.Item item : items) {
            boolean selected = item.uri == null ? selUri.isEmpty() && defaultOnThisTab : item.uri.toString().equals(selUri);
            soundList.addView(soundRow(item, selected));
        }
    }

    private View soundRow(final Sounds.Item item, boolean selected) {
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setMinimumHeight(px(52));
        r.setPadding(px(4), 0, px(4), 0);
        r.setClickable(true);
        r.setFocusable(true);
        r.setContentDescription(item.title + (selected ? ", selected" : ""));
        r.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { chooseSound(item); }
        });
        r.addView(new Pad.Radio(this, pal, selected), new LinearLayout.LayoutParams(px(20), px(20)));
        TextView name = text(item.title, 15, WHITE, Fonts.mono(this));
        LinearLayout.LayoutParams nl = new LinearLayout.LayoutParams(0, -2, 1);
        nl.leftMargin = px(16);
        r.addView(name, nl);
        if (selected && player != null) {
            TextView p = text("PLAYING", 11, pal.accText, Fonts.monoBold(this));
            p.setLetterSpacing(0.12f);
            r.addView(p);
        }
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(r, new LinearLayout.LayoutParams(-1, -2));
        View line = new View(this);
        line.setBackgroundColor(pal.rule);
        wrap.addView(line, new LinearLayout.LayoutParams(-1, Math.max(1, px(1))));
        return wrap;
    }

    private void chooseSound(Sounds.Item item) {
        Sounds.save(this, item.uri == null
                ? new Sounds.Item("Device default", null, alarmTab ? Sounds.SRC_ALARM : Sounds.SRC_NOTHING) : item);
        stopSound();
        playSound(); // picking a sound plays it, with the animation in step
        refresh();
    }

    /** Update everything that depends on the saved choices. */
    private void refresh() {
        String anim = Prefs.anim(this);
        boolean isDefault = MorphEngine.DEFAULT.equals(anim);
        boolean sync = Prefs.get(this, Prefs.SYNC), dim = Prefs.get(this, Prefs.DIM);
        int depth = Prefs.dimDepth(this);
        previewName.setText(anim);
        animFold.value.setText(anim);
        soundFold.value.setText(Sounds.selectedName(this));
        String src = Sounds.SRC_NOTHING.equals(Sounds.selectedSource(this)) ? "Nothing" : "Alarm";
        previewSound.setText(Sounds.selectedName(this) + " · " + src);
        previewMode.setText(modeLine(this));
        playButton.setText(player != null ? "STOP" : "PLAY");
        playButton.setTextColor(player != null ? pal.ink : pal.pad);
        playButton.setBackground(player != null ? Pad.outlined(pal, dp, true) : Pad.filled(pal, dp, pal.ink));
        playButton.setContentDescription(player != null ? "Stop preview" : "Play preview with sound");

        syncRow.set(sync, sync ? "Stutters on every note; starts with the sound each loop." : "Off: the animation plays at its own pace.");
        dimRow.set(dim, dim ? "Blinks brighter and darker with the notes." : "Off: stutter only, at full brightness.");
        depthValue.setText(depth + "%");
        slider.value = depth;
        slider.invalidate();
        slider.setContentDescription("Dim level, " + depth + " percent");

        syncGroup.setAlpha(isDefault ? 0.35f : 1f);
        syncRow.enabled = !isDefault;
        dimRow.enabled = !isDefault && sync;
        dimRow.view.setAlpha(!isDefault && !sync ? 0.35f : 1f);
        slider.enabled = !isDefault && sync && dim;
        sliderCard.setAlpha(!isDefault && !(sync && dim) ? 0.35f : 1f);
        syncNote.setText(isDefault ? "Default flashes on its own, so sync is off while it's picked."
                : "Sync and dimming apply to every animation.");
        vibrateRow.set(Prefs.get(this, Prefs.VIBRATE), "Vibrate along with the alarm sound.");
        pickupRow.set(Prefs.get(this, Prefs.PICKUP_DISMISS),
                "Picking the phone up off the table, or turning its screen on, stops the alarm.");
        ensureProfile();
    }

    /** "Stutter · dim 80%" and so on, for the preview and the Settings summary. */
    static String modeLine(Context c) {
        if (MorphEngine.DEFAULT.equals(Prefs.anim(c))) return "Flashing ring";
        if (!Prefs.get(c, Prefs.SYNC)) return "Own pace";
        return Prefs.get(c, Prefs.DIM) ? "Stutter · dim " + Prefs.dimDepth(c) + "%" : "Stutter · full brightness";
    }

    /** One-line summary for the Settings row. */
    static String summary(Context c) {
        return Prefs.anim(c) + " · " + Sounds.selectedName(c) + " · " + modeLine(c)
                + (Prefs.get(c, Prefs.VIBRATE) ? " · Vibrate" : "");
    }

    // ---- sound and sync ------------------------------------------------------------------

    private void ensureProfile() {
        final Uri uri = Sounds.alarmUri(this);
        if (uri == null) return;
        final String key = uri.toString();
        if (key.equals(profileKey)) return;
        profileKey = key;
        profile = SoundSync.cached(uri);
        if (profile != null) return;
        final Context app = getApplicationContext();
        Thread t = new Thread(new Runnable() {
            @Override public void run() {
                final SoundSync.Profile p = SoundSync.analyze(app, uri);
                handler.post(new Runnable() {
                    @Override public void run() { if (key.equals(profileKey)) profile = p; }
                });
            }
        }, "sound-sync-preview");
        t.setDaemon(true);
        t.start();
    }

    private void playSound() {
        try {
            MediaPlayer mp = new MediaPlayer();
            try {
                mp.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
                mp.setDataSource(this, Sounds.alarmUri(this));
                mp.setLooping(true);
                mp.prepare();
                mp.start();
                player = mp;
                lastPos = 0;
                repeats = 0;
            } catch (Throwable t) {
                mp.release();
            }
        } catch (Throwable ignored) {}
        renderSounds();
    }

    private void stopSound() {
        try { if (player != null) { player.stop(); player.release(); } } catch (Throwable ignored) {}
        player = null;
        clock0 = SystemClock.uptimeMillis();
        renderSounds();
    }

    /** The preview frame: follows the playing sound, or a silent clock when nothing is playing. */
    private int[] previewFrame() {
        String anim = Prefs.anim(this);
        long now = SystemClock.uptimeMillis(), elapsed = now - clock0;
        SoundSync.Profile prof = profile;
        boolean sync = Prefs.get(this, Prefs.SYNC) && prof != null;
        long pos = 0, rep = 0;
        if (sync) {
            int p = -1;
            if (player != null) try { p = player.getCurrentPosition(); } catch (Throwable ignored) {}
            if (p >= 0) {
                if (p + 300 < lastPos) repeats++;
                lastPos = p;
                pos = p;
                rep = repeats;
            } else {
                rep = elapsed / prof.lengthMs;
                pos = elapsed % prof.lengthMs;
            }
        }
        return SoundSync.frame(anim, size, prof, sync, Prefs.get(this, Prefs.DIM), Prefs.dimDepth(this) / 100.0,
                rep, pos, elapsed);
    }

    @Override protected void onResume() { super.onResume(); handler.post(tick); }

    @Override
    protected void onPause() {
        handler.removeCallbacks(tick);
        if (player != null) { stopSound(); refresh(); }
        super.onPause();
    }

    // ---- helpers -------------------------------------------------------------------------

    private LinearLayout.LayoutParams lp(int w, int h, int topDp) {
        LinearLayout.LayoutParams l = new LinearLayout.LayoutParams(w, h);
        l.topMargin = px(topDp);
        return l;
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

    /** A ruled header row that opens and closes the body under it; the header shows the current pick. */
    private final class Fold {
        final LinearLayout body;
        final TextView value;
        final Pad.Icon arrow;
        final LinearLayout head;
        final String title;
        boolean open;

        Fold(LinearLayout col, String title) {
            this.title = title;
            head = new LinearLayout(TimesUpActivity.this);
            head.setGravity(Gravity.CENTER_VERTICAL);
            head.setMinimumHeight(px(64));
            head.setPadding(0, px(12), 0, px(12));
            head.setBackground(Pad.ruled(pal, dp));
            head.setClickable(true);
            head.setFocusable(true);
            head.addView(text(title, 15, WHITE, Fonts.monoBold(TimesUpActivity.this)));
            value = text("", 14, GREY, Fonts.mono(TimesUpActivity.this));
            value.setGravity(Gravity.END);
            value.setSingleLine(true);
            value.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams vl = new LinearLayout.LayoutParams(0, -2, 1);
            vl.leftMargin = px(16);
            vl.rightMargin = px(4);
            head.addView(value, vl);
            arrow = new Pad.Icon(TimesUpActivity.this, pal, Pad.Icon.CHEVRON);
            head.addView(arrow, new LinearLayout.LayoutParams(px(24), px(24)));
            col.addView(head, lp(-1, -2, col.getChildCount() == 0 ? 8 : 0));
            body = new LinearLayout(TimesUpActivity.this);
            body.setOrientation(LinearLayout.VERTICAL);
            col.addView(body, lp(-1, -2, 0));
            head.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { set(!open); }
            });
            set(false);
        }

        void set(boolean on) {
            open = on;
            body.setVisibility(on ? View.VISIBLE : View.GONE);
            arrow.setRotation(on ? -90 : 90);   // the chevron points down while closed, up while open
            head.setContentDescription(title + ", " + value.getText() + (on ? ", expanded" : ", collapsed"));
        }
    }

    /** A ruled row with a title, a line of explanation and a switch, saved to a pref. */
    private final class ToggleRow {
        final LinearLayout view;
        final TextView sub;
        final Pad.Switch sw;
        final String title;
        boolean enabled = true;

        ToggleRow(String title, final String key) {
            this.title = title;
            view = new LinearLayout(TimesUpActivity.this);
            view.setGravity(Gravity.CENTER_VERTICAL);
            view.setMinimumHeight(px(72));
            view.setPadding(0, px(16), 0, px(16));
            view.setBackground(Pad.ruled(pal, dp));
            view.setClickable(true);
            view.setFocusable(true);
            LinearLayout texts = new LinearLayout(TimesUpActivity.this);
            texts.setOrientation(LinearLayout.VERTICAL);
            texts.addView(text(title, 15, WHITE, Fonts.monoBold(TimesUpActivity.this)));
            sub = text("", 12, GREY, Fonts.mono(TimesUpActivity.this));
            sub.setLineSpacing(0, 1.3f);
            texts.addView(sub, lp(-1, -2, 4));
            view.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
            sw = new Pad.Switch(TimesUpActivity.this, pal, false);
            LinearLayout.LayoutParams swl = new LinearLayout.LayoutParams(px(52), px(30));
            swl.leftMargin = px(16);
            view.addView(sw, swl);
            view.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    if (!enabled) return;
                    Prefs.set(TimesUpActivity.this, key, !Prefs.get(TimesUpActivity.this, key));
                    refresh();
                }
            });
        }

        void set(boolean on, String subText) {
            sw.on = on;
            sw.enabled = enabled;
            sw.invalidate();
            sub.setText(subText);
            view.setContentDescription(title + ", " + (on ? "on" : "off"));
        }
    }

    /** Dim level, 0..100 in steps of 5. Saves as you drag. */
    private final class Slider extends View {
        int value;
        boolean enabled = true;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        Slider(Context c) { super(c); setFocusable(true); }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), knob = 11 * dp, x0 = knob, x1 = w - knob, cy = h / 2;
            float x = x0 + (x1 - x0) * value / 100f;
            // a drafting scale: hairline rule with a tick every 10%, red up to the knob
            p.setStrokeCap(Paint.Cap.BUTT);
            p.setStrokeWidth(Math.max(1, dp));
            p.setColor(pal.ink);
            c.drawLine(x0, cy, x1, cy, p);
            for (int i = 0; i <= 10; i++) {
                float tx = x0 + (x1 - x0) * i / 10f, th = (i % 5 == 0 ? 7 : 4) * dp;
                c.drawLine(tx, cy, tx, cy + th, p);
            }
            p.setStrokeWidth(3 * dp);
            p.setColor(RED);
            c.drawLine(x0, cy, x, cy, p);
            p.setColor(pal.pad);
            c.drawCircle(x, cy, knob - 2 * dp, p);
            p.setColor(RED);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2.2f * dp);
            c.drawCircle(x, cy, knob - 2 * dp, p);
            p.setStyle(Paint.Style.FILL);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (!enabled) return false;
            if (e.getAction() == MotionEvent.ACTION_DOWN) getParent().requestDisallowInterceptTouchEvent(true);
            float knob = 11 * dp, f = (e.getX() - knob) / (getWidth() - 2 * knob);
            int v = Math.round(Math.max(0, Math.min(1, f)) * 20) * 5;
            if (v != value) {
                value = v;
                Prefs.setDimDepth(TimesUpActivity.this, v);
                depthValue.setText(v + "%");
                previewMode.setText(modeLine(TimesUpActivity.this));
                setContentDescription("Dim level, " + v + " percent");
                invalidate();
            }
            if (e.getAction() == MotionEvent.ACTION_UP) refresh();
            return true;
        }
    }

    /** The Glyph Matrix as it looks on the back of the phone, LED brightness included. */
    private final class MatrixView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        MatrixView(Context c) { super(c); }
        String anim;   // set: a thumbnail of that animation at its own pace; null: the main preview

        @Override protected void onDraw(Canvas cv) {
            float w = getWidth(), h = getHeight(), d = Math.min(w, h);
            int n = size;
            int[] px = anim == null ? previewFrame()
                    : SoundSync.frame(anim, n, null, false, false, 0, 0, 0, SystemClock.uptimeMillis() - clock0);
            double[] v = new double[px.length];
            for (int i = 0; i < px.length; i++) v[i] = px[i] == 0 ? 0 : SoundSync.fromLed(px[i]); // perceived brightness
            Pad.matrix(cv, p, pal, v, n, w / 2, h / 2, d / 2 - dp, Math.max(1f, 1.2f * dp), 0);
        }
    }

    /** Lays children out left to right, wrapping onto new rows. */
    private static final class FlowLayout extends ViewGroup {
        private final int gap;
        FlowLayout(Context c, int gap) { super(c); this.gap = gap; }

        @Override protected void onMeasure(int ws, int hs) {
            int width = MeasureSpec.getSize(ws), x = 0, y = 0, rowH = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View v = getChildAt(i);
                v.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST),
                        MeasureSpec.makeMeasureSpec(v.getLayoutParams().height, MeasureSpec.EXACTLY));
                if (x > 0 && x + v.getMeasuredWidth() > width) { x = 0; y += rowH + gap; rowH = 0; }
                x += v.getMeasuredWidth() + gap;
                rowH = Math.max(rowH, v.getMeasuredHeight());
            }
            setMeasuredDimension(width, y + rowH);
        }

        @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
            int width = r - l, x = 0, y = 0, rowH = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View v = getChildAt(i);
                int vw = v.getMeasuredWidth(), vh = v.getMeasuredHeight();
                if (x > 0 && x + vw > width) { x = 0; y += rowH + gap; rowH = 0; }
                v.layout(x, y, x + vw, y + vh);
                x += vw + gap;
                rowH = Math.max(rowH, vh);
            }
        }
    }
}
