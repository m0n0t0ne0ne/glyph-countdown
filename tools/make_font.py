#!/usr/bin/env python3
"""Parallax Compass: the app's own typeface, drawn from scratch.

Every glyph is a centreline built from straight lines and elliptical arcs on a
cap height of 700 units (UPM 1000), stroked at the weight's width with flat
ends and round joins, then clipped to the baseline and cap line so diagonal
ends sit flat. Figures are tabular (all 640 wide) so a countdown doesn't jump.

    python3 tools/make_font.py <out_dir>

writes ParallaxCompass-<Weight>.otf for Thin, Light, Regular, Bold and Black.
Needs: pip install fonttools skia-pathops
"""
import math
import os
import sys

import pathops
from fontTools.fontBuilder import FontBuilder
from fontTools.pens.t2CharStringPen import T2CharStringPen

UPM = 1000
CAP = 700
WEIGHTS = [("Thin", 100, 26), ("Light", 300, 44), ("Regular", 400, 62),
           ("Bold", 700, 88), ("Black", 900, 112)]
FIG = 640       # tabular figure advance
FIG_BOX = 600   # figure drawing box (30 inner margin each side), offset 20
SB = 46         # letter side bearing


class Shape:
    """Centreline contours (y down, cap line at 0, baseline at CAP) plus filled dots."""

    def __init__(self):
        self.cmds = []   # ('M', x, y) | ('L', x, y) | ('C', x1, y1, x2, y2, x, y) | ('Z',)
        self.dots = []   # (cx, cy, r) filled circles
        self.cur = (0, 0)

    def M(self, x, y):
        self.cmds.append(("M", x, y)); self.cur = (x, y)

    def L(self, x, y):
        self.cmds.append(("L", x, y)); self.cur = (x, y)

    def Z(self):
        self.cmds.append(("Z",))

    @staticmethod
    def pt(cx, cy, rx, ry, deg):
        t = math.radians(deg)
        return cx + rx * math.cos(t), cy + ry * math.sin(t)

    def arc(self, cx, cy, rx, ry, a0, a1, move=False):
        """Elliptical arc from angle a0 to a1 (degrees, y down: 90 = bottom).
        a1 > a0 runs clockwise on screen."""
        x, y = self.pt(cx, cy, rx, ry, a0)
        (self.M if move else self.L)(x, y)
        n = max(1, math.ceil(abs(a1 - a0) / 90))
        dt = math.radians(a1 - a0) / n
        k = 4 / 3 * math.tan(dt / 4)
        t = math.radians(a0)
        for _ in range(n):
            t1 = t + dt
            c0, s0, c1, s1 = math.cos(t), math.sin(t), math.cos(t1), math.sin(t1)
            self.cmds.append(("C",
                              cx + rx * (c0 - k * s0), cy + ry * (s0 + k * c0),
                              cx + rx * (c1 + k * s1), cy + ry * (s1 - k * c1),
                              cx + rx * c1, cy + ry * s1))
            t = t1
        self.cur = self.pt(cx, cy, rx, ry, a1)

    def dot(self, cx, cy, r):
        self.dots.append((cx, cy, r))


def ext(a, b, d):
    """Point b pushed d further along the line a->b (so clipping makes a flat end)."""
    dx, dy = b[0] - a[0], b[1] - a[1]
    n = math.hypot(dx, dy)
    return b[0] + dx / n * d, b[1] + dy / n * d


def line(s, *pts, ext_start=0, ext_end=0):
    pts = list(pts)
    if ext_start:
        pts[0] = ext(pts[1], pts[0], ext_start)
    if ext_end:
        pts[-1] = ext(pts[-2], pts[-1], ext_end)
    s.M(*pts[0])
    for p in pts[1:]:
        s.L(*p)


# ---------------------------------------------------------------- figures

def figure(ch, w):
    s = Shape()
    i = w / 2
    x0, x1, y0, y1 = 30 + i, FIG_BOX - 30 - i, i, CAP - i
    cx = FIG_BOX / 2
    R = (x1 - x0) / 2
    Hin = y1 - y0
    if ch == "0":
        s.arc(cx, y0 + R, R, R, 180, 360, move=True)
        s.L(x1, y1 - R)
        s.arc(cx, y1 - R, R, R, 0, 180)
        s.Z()
    elif ch == "1":
        sx = cx + 50
        s.M(cx - 120, y0 + 130); s.L(sx, y0); s.L(sx, CAP + w)
    elif ch == "2":
        ry = 0.36 * Hin
        s.arc(cx, y0 + ry, R, ry, 180, 400, move=True)
        s.L(x0, y1); s.L(x1, y1)
    elif ch == "3":
        ryu, ryl = 0.23 * Hin, 0.27 * Hin
        s.arc(cx - 0.06 * R, y0 + ryu, 0.9 * R, ryu, 200, 450, move=True)
        s.arc(cx, y1 - ryl, R, ryl, 270, 520)
    elif ch == "4":
        sx, bar = x1 - 120, y0 + 0.68 * Hin
        s.M(sx, CAP + w); s.L(sx, y0); s.L(x0, bar); s.L(x1, bar)
    elif ch == "5":
        ryl = 0.32 * Hin
        cyl = y1 - ryl
        sx, _ = s.pt(cx, cyl, R, ryl, 222)
        s.M(x1, y0); s.L(sx, y0)
        s.arc(cx, cyl, R, ryl, 222, 520)
    elif ch in "69":
        ryl = 0.36 * Hin
        cyl = y1 - ryl
        s.arc(cx, cyl, R, ryl, 195, 555, move=True)
        s.Z()
        s.M(*s.pt(cx, cyl, R, ryl, 195))
        s.L(cx + 0.45 * R, -w)
    elif ch == "7":
        s.M(x0, y0); s.L(x1, y0)
        a, b = (x1, y0), (cx - 40, y1)
        s.L(*ext(a, b, w))
    elif ch == "8":
        ryu, ryl = 0.23 * Hin, 0.27 * Hin
        s.arc(cx, y0 + ryu, 0.84 * R, ryu, 90, 450, move=True); s.Z()
        s.arc(cx, y1 - ryl, R, ryl, 270, 630, move=True); s.Z()
    return s, ch == "9"


# ---------------------------------------------------------------- capitals
# Each entry: advance-free drawing width (between side bearings).

CAPS_W = {
    "A": 620, "B": 520, "C": 600, "D": 580, "E": 460, "F": 450, "G": 620,
    "H": 540, "I": 0, "J": 440, "K": 540, "L": 430, "M": 680, "N": 560,
    "O": 680, "P": 500, "Q": 680, "R": 520, "S": 520, "T": 540, "U": 560,
    "V": 600, "W": 860, "X": 580, "Y": 580, "Z": 500,
}


def capital(ch, w):
    s = Shape()
    i = w / 2
    Wd = CAPS_W[ch] if ch != "I" else w
    x0, x1, y0, y1 = i, Wd - i, i, CAP - i
    cx = Wd / 2
    R = (x1 - x0) / 2
    Hin = y1 - y0
    ym = y0 + 0.5 * Hin
    top, bot = -w, CAP + w   # beyond the clip lines: ends come out flat
    if ch == "A":
        line(s, (x0, bot), (cx, -0.6 * w), (x1, bot))
        a = 0.68
        s.M(x0 + (cx - x0) * (1 - a) + i, y0 + a * Hin); s.L(x1 - (x1 - cx) * (1 - a) - i, y0 + a * Hin)
    elif ch in "BPR":
        mid = y0 + (0.47 if ch == "B" else 0.56) * Hin
        ru = (mid - y0) / 2
        right = x1 - (40 if ch == "B" else 0)
        s.M(x0, bot); s.L(x0, y0); s.L(right - ru, y0)
        s.arc(right - ru, y0 + ru, ru, ru, 270, 450)
        s.L(x0, mid)
        if ch == "B":
            rl = (y1 - mid) / 2
            s.M(x0, mid); s.L(x1 - rl, mid)
            s.arc(x1 - rl, mid + rl, rl, rl, 270, 450)
            s.L(x0, y1)
        if ch == "R":
            line(s, (right - ru, mid), (x1, y1), ext_end=w)
    elif ch == "C":
        s.arc(cx, CAP / 2, R, Hin / 2, 318, 42, move=True)
    elif ch == "D":
        dx = x0 + 0.3 * (x1 - x0)
        s.M(x0, y0); s.L(dx, y0)
        s.arc(dx, CAP / 2, x1 - dx, Hin / 2, 270, 450)
        s.L(x0, y1); s.Z()
    elif ch in "EF":
        s.M(x1, y0); s.L(x0, y0); s.L(x0, y1 if ch == "E" else bot)
        if ch == "E":
            s.L(x1, y1)
        s.M(x0, ym); s.L(x1 - 50, ym)
    elif ch == "G":
        s.arc(cx, CAP / 2, R, Hin / 2, 318, 0, move=True)
        s.L(cx + 30, CAP / 2)
    elif ch == "H":
        s.M(x0, top); s.L(x0, bot); s.M(x1, top); s.L(x1, bot); s.M(x0, ym); s.L(x1, ym)
    elif ch == "I":
        s.M(cx, top); s.L(cx, bot)
    elif ch == "J":
        r = R
        s.M(x1, top); s.L(x1, y1 - r)
        s.arc(x1 - r, y1 - r, r, r, 0, 160)
    elif ch == "K":
        knee = (x0, y0 + 0.62 * Hin)
        line(s, knee, (x1, y0), ext_end=w * 1.6)
        j = (x0 + 0.42 * (x1 - x0), knee[1] - 0.42 * (knee[1] - y0))
        line(s, j, (x1, y1), ext_end=w * 1.6)
        s.M(x0, top); s.L(x0, bot)
    elif ch == "L":
        s.M(x0, top); s.L(x0, y1); s.L(x1, y1)
    elif ch == "M":
        s.M(x0, bot); s.L(x0, y0); s.L(cx, y0 + 0.72 * Hin); s.L(x1, y0); s.L(x1, bot)
    elif ch == "N":
        s.M(x0, bot); s.L(x0, y0); s.L(x1, y1); s.L(x1, top)
    elif ch in "OQ":
        s.arc(cx, CAP / 2, R, Hin / 2, 0, 360, move=True); s.Z()
        if ch == "Q":
            line(s, (cx + 0.25 * R, CAP * 0.62), (x1 + 0.05 * R, y1), ext_end=w * 1.6)
    elif ch == "S":
        ryu, ryl = 0.24 * Hin, 0.26 * Hin
        s.arc(cx, y0 + ryu, 0.9 * R, ryu, 345, 90, move=True)
        s.arc(cx, y1 - ryl, R, ryl, 270, 525)
    elif ch == "T":
        s.M(x0, y0); s.L(x1, y0); s.M(cx, y0); s.L(cx, bot)
    elif ch == "U":
        s.M(x0, top); s.L(x0, y1 - R)
        s.arc(cx, y1 - R, R, R, 180, 0)
        s.L(x1, top)
    elif ch == "V":
        line(s, (x0, top), (cx, CAP + 0.6 * w), (x1, top))
    elif ch == "W":
        q = (x1 - x0) / 4
        line(s, (x0, top), (x0 + q, CAP + 0.6 * w), (cx, y0 + 0.1 * Hin), (x1 - q, CAP + 0.6 * w), (x1, top))
    elif ch == "X":
        line(s, (x0, y0), (x1, y1), ext_start=w * 1.6, ext_end=w * 1.6)
        line(s, (x1, y0), (x0, y1), ext_start=w * 1.6, ext_end=w * 1.6)
    elif ch == "Y":
        fork = (cx, y0 + 0.5 * Hin)
        line(s, (x0, y0), fork, ext_start=w * 1.6)
        line(s, (x1, y0), fork, ext_start=w * 1.6)
        s.M(*fork); s.L(cx, bot)
    elif ch == "Z":
        s.M(x0, y0); s.L(x1, y0); s.L(x0, y1); s.L(x1, y1)
    return s, Wd


# ---------------------------------------------------------------- outlines

def to_skia(shape):
    p = pathops.Path()
    for c in shape.cmds:
        if c[0] == "M":
            p.moveTo(c[1], c[2])
        elif c[0] == "L":
            p.lineTo(c[1], c[2])
        elif c[0] == "C":
            p.cubicTo(*c[1:])
        else:
            p.close()
    return p


def circle(cx, cy, r):
    s = Shape()
    s.arc(cx, cy, r, r, 0, 360, move=True); s.Z()
    return to_skia(s)


def outline(shape, w, dx, flip_rot=False, box_w=None):
    """Stroke, add dots, clip to [0, CAP], flip to y up, shift by dx. Returns pathops.Path."""
    src = to_skia(shape)
    src.stroke(w, pathops.LineCap.BUTT_CAP, pathops.LineJoin.ROUND_JOIN, 4)
    src.convertConicsToQuads()
    stroked = src
    for (cx, cy, r) in shape.dots:
        stroked = pathops.op(stroked, circle(cx, cy, r), pathops.PathOp.UNION)
    clip = pathops.Path()
    clip.moveTo(-2000, 0); clip.lineTo(4000, 0); clip.lineTo(4000, CAP); clip.lineTo(-2000, CAP); clip.close()
    out = pathops.op(stroked, clip, pathops.PathOp.INTERSECTION)
    if flip_rot:   # 9 = 6 turned half a turn inside the figure box
        out = out.transform(-1, 0, 0, -1, box_w, CAP)
    out = out.transform(1, 0, 0, -1, dx, CAP)   # y up, baseline at 0
    return out


def charstring(path, advance):
    pen = T2CharStringPen(advance, None)
    path.draw(pen)
    return pen.getCharString()


def build(weight_name, wght, w, out_dir):
    glyphs = {".notdef": None, "space": None}
    adv = {".notdef": 500, "space": 260}
    cmap = {0x20: "space"}
    names = {str(d): n for d, n in zip(range(10), ["zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine"])}
    paths = {}
    for d, name in names.items():
        sh, rot = figure(d, w)
        paths[name] = outline(sh, w, 20, flip_rot=rot, box_w=FIG_BOX)
        adv[name] = FIG
        cmap[ord(d)] = name
    for ch in CAPS_W:
        sh, Wd = capital(ch, w)
        paths[ch] = outline(sh, w, SB)
        adv[ch] = round(Wd + 2 * SB)
        cmap[ord(ch)] = ch
        cmap[ord(ch.lower())] = ch   # lower case maps to capitals: a label face
    # punctuation
    r = w * 0.45 + 20   # dots hold up at light weights
    def dots_glyph(name, cps, width, centres):
        s = Shape()
        for (x, y) in centres:
            s.dot(x, y, r)
        paths[name] = outline(s, w, 0)
        adv[name] = width
        for cp in cps:
            cmap[cp] = name
    dots_glyph("colon", [ord(":")], 300, [(150, 0.33 * CAP), (150, 0.78 * CAP)])
    dots_glyph("period", [ord(".")], round(2 * r + 2 * SB), [(r + SB, CAP - r)])
    s = Shape(); s.M(SB, CAP * 0.55); s.L(SB + 300, CAP * 0.55)
    paths["hyphen"] = outline(s, w, 0); adv["hyphen"] = 300 + 2 * SB; cmap[ord("-")] = "hyphen"
    s = Shape(); line(s, (SB, CAP), (SB + 300, 0), ext_start=w * 1.6, ext_end=w * 1.6)
    paths["slash"] = outline(s, w, 0); adv["slash"] = 300 + 2 * SB; cmap[ord("/")] = "slash"
    s = Shape(); s.M(SB + i0(w), -w); s.L(SB + i0(w), CAP * 0.24)
    paths["quotesingle"] = outline(s, w, 0); adv["quotesingle"] = round(w + 2 * SB)
    cmap[ord("'")] = "quotesingle"; cmap[0x2019] = "quotesingle"
    dots_glyph("periodcentered", [0xB7], round(2 * r + 2 * SB), [(r + SB, CAP * 0.55)])
    m, mc = 150, CAP * 0.55   # multiply: a small X on the hyphen's centre line
    s = Shape(); s.M(SB, mc - m); s.L(SB + 2 * m, mc + m); s.M(SB + 2 * m, mc - m); s.L(SB, mc + m)
    paths["multiply"] = outline(s, w, 0); adv["multiply"] = 2 * m + 2 * SB; cmap[0xD7] = "multiply"
    bw = 130   # square brackets, cap height, flat ends
    s = Shape(); s.M(SB + bw, i0(w)); s.L(SB + i0(w), i0(w)); s.L(SB + i0(w), CAP - i0(w)); s.L(SB + bw, CAP - i0(w))
    paths["bracketleft"] = outline(s, w, 0); adv["bracketleft"] = bw + 2 * SB; cmap[ord("[")] = "bracketleft"
    s = Shape(); s.M(SB, i0(w)); s.L(SB + bw - i0(w), i0(w)); s.L(SB + bw - i0(w), CAP - i0(w)); s.L(SB, CAP - i0(w))
    paths["bracketright"] = outline(s, w, 0); adv["bracketright"] = bw + 2 * SB; cmap[ord("]")] = "bracketright"
    aw = 420   # arrow: hyphen line with a 45 degree head
    s = Shape(); s.M(SB, mc); s.L(SB + aw - i0(w), mc)
    s.M(SB + aw - 150, mc - 150); s.L(SB + aw - i0(w), mc); s.L(SB + aw - 150, mc + 150)
    paths["arrowright"] = outline(s, w, 0); adv["arrowright"] = aw + 2 * SB; cmap[0x2192] = "arrowright"

    order = [".notdef", "space"] + list(names.values()) + list(CAPS_W) + ["colon", "period", "hyphen", "slash", "quotesingle",
             "periodcentered", "multiply", "bracketleft", "bracketright", "arrowright"]
    charstrings = {}
    for n in order:
        if n in paths:
            charstrings[n] = charstring(paths[n], adv[n])
        else:
            pen = T2CharStringPen(adv[n], None)
            charstrings[n] = pen.getCharString()

    family = "Parallax Compass"
    fb = FontBuilder(UPM, isTTF=False)
    fb.setupGlyphOrder(order)
    fb.setupCharacterMap(cmap)
    ps = f"ParallaxCompass-{weight_name}"
    fb.setupCFF(ps, {"FullName": f"{family} {weight_name}"}, charstrings, {})
    lsb = {}
    for n in order:
        b = paths[n].bounds if n in paths and paths[n].area else (0, 0, 0, 0)
        lsb[n] = math.floor(b[0])
    fb.setupHorizontalMetrics({n: (adv[n], lsb[n]) for n in order})
    fb.setupHorizontalHeader(ascent=900, descent=-250)
    fb.setupNameTable({"familyName": family, "styleName": weight_name,
                       "uniqueFontIdentifier": f"{ps};1.000", "fullName": f"{family} {weight_name}",
                       "psName": ps, "version": "Version 1.000",
                       "copyright": "Drawn for Parallax"})
    fb.setupOS2(sTypoAscender=900, sTypoDescender=-250, sTypoLineGap=0, usWinAscent=900, usWinDescent=250,
                sxHeight=CAP, sCapHeight=CAP, usWeightClass=wght, achVendID="PLLX",
                fsSelection=0x40 if weight_name == "Regular" else (0x20 if weight_name == "Bold" else 0x00))
    fb.setupPost()
    if weight_name == "Bold":
        fb.updateHead(macStyle=1)
    os.makedirs(out_dir, exist_ok=True)
    path = os.path.join(out_dir, f"{ps}.otf")
    fb.save(path)
    return path


def i0(w):
    return w / 2


if __name__ == "__main__":
    out = sys.argv[1] if len(sys.argv) > 1 else "out/fonts"
    for name, wght, w in WEIGHTS:
        print(build(name, wght, w, out))
