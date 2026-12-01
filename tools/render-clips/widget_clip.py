"""Widget 2x2 clip: tools/make_previews.py geometry (mirrors IsoPad.java), 25:00 time-lapsed, then time's up."""
import sys, os
src = open("tools/make_previews.py", encoding="utf-8").read()
src = src.split('\nmake("dark"')[0]
exec(compile(src, "make_previews", "exec"))
from PIL import Image, ImageDraw
out, theme = sys.argv[1], sys.argv[2]
os.makedirs(out, exist_ok=True)
FPS, RUN, DONE = 30, 6.0, 2.0
TOTAL = 25 * 60
def frame(t):
    T = dict(THEMES[theme])
    if t < RUN:
        rem = TOTAL * (1 - min(1, t / (RUN - .3))); f = rem / TOTAL; done = False
    else:
        rem, f, done = 0, 0, True
        red = (0xFF, 0x5A, 0x5A) if theme == "dark" else (0xD6, 0x2E, 0x2E)
        on = int((t - RUN) / .5) % 2 == 0
        T["ink"] = red if on else T["sub"]; T["acc"] = T["ink"]
        T["back"] = (0x7A, 0x2A, 0x2A) if theme == "dark" else (0xF0, 0xA3, 0xA3)
    secs = int(-(-rem // 1))
    time = f"{secs // 60}:{secs % 60:02d}"
    W = 510 * S // 2; k = W / 170
    bg = (0x0E, 0x12, 0x14) if theme == "dark" else (0xDD, 0xE3, 0xE5)
    im = Image.new("RGBA", (W, W), bg + (255,)); d = ImageDraw.Draw(im)
    pad(im, d, W, W, 22 * k, T, k); d = ImageDraw.Draw(im)
    s0 = 24; s = min(s0, s0 * 104.4 / width(time, s0)); dep = 18 * f
    wire(d, time, 20 * k, 46 * k, s * k, max(.01, dep) * k, 2.6 * k, T)
    tw = width(time, s); x1 = (20 + tw + 5) * k
    if dep > .3: d.line([(x1, 46 * k), (x1 + dep * .866 * k, (46 - dep * .5) * k)], fill=T["acc"], width=max(1, round(.8 * k)))
    fn = mono(8 * k)
    d.text((20 * k, 124 * k), "LEFT", font=fn, fill=T["ink"], anchor="ls"); d.text((150 * k, 124 * k), time, font=fn, fill=T["ink"], anchor="rs")
    d.line([(20 * k, 128 * k), (150 * k, 128 * k)], fill=T["ink"], width=max(1, round(.5 * k)))
    d.text((20 * k, 140 * k), "SET", font=fn, fill=T["sub"], anchor="ls"); d.text((150 * k, 140 * k), "25:00", font=fn, fill=T["sub"], anchor="rs")
    d.line([(20 * k, 144 * k), (150 * k, 144 * k)], fill=T["ink"], width=max(1, round(.5 * k)))
    d.text((20 * k, 160 * k), "TIME'S UP" if done else "Z = TIME LEFT", font=mono(7 * k), fill=T["sub"], anchor="ls")
    return im.convert("RGB").resize((510, 510), Image.LANCZOS)
for i in range(int((RUN + DONE) * FPS)):
    frame(i / FPS).save(f"{out}/f{i:04d}.png")
