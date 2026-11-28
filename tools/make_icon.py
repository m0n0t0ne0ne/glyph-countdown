"""Draws the Parallax app icon (2.4): an isometric wireframe cube, front edges heavy and the hidden
edges dashed, as on the drafting pad the app and widgets are drawn on. Monochrome, in Nothing's style.
Writes the adaptive-icon layers (light and dark foreground, monochrome for themed icons) and the
legacy launcher PNG. Run from the repository root: python3 tools/make_icon.py"""
import math
from PIL import Image, ImageDraw

SS = 4          # supersampling
FG = 432        # adaptive layer, 108 dp at xxxhdpi
LEGACY = 192    # mipmap-xxxhdpi launcher icon

# design grid: the 72 dp visible area of the adaptive icon (the 108 dp layer adds 18 dp all round)
C = 36.0        # centre
S = 13.0        # half the cube's edge, in grid units
FRONT = 2.6     # stroke of the visible edges
HIDDEN = 1.1    # stroke of the three hidden edges, drawn dashed
DASH = 2.0      # dash and gap length of the hidden edges


def iso(x, y, z):
    return C + (x - z) * 0.866 * S, C + (x + z) * 0.5 * S - y * S


def shapes():
    """The cube's twelve edges as (start, end, hidden). The corner furthest back is (-1, -1, -1)."""
    corners = [(a, b, c) for a in (-1, 1) for b in (-1, 1) for c in (-1, 1)]
    edges = []
    for p in corners:
        for q in corners:
            if p < q and sum(u != v for u, v in zip(p, q)) == 1:
                edges.append((iso(*p), iso(*q), (-1, -1, -1) in (p, q)))
    return edges


def draw(size, grid_offset, grid_scale, ink, bg=None, circle_mask=False):
    big = size * SS
    img = Image.new("RGBA", (big, big), (0, 0, 0, 0) if bg is None else bg)
    d = ImageDraw.Draw(img)
    k = SS * grid_scale
    o = grid_offset
    def seg(x1, y1, x2, y2, w):
        # a line with round ends, in grid units
        p1, p2, r = ((x1 + o) * k, (y1 + o) * k), ((x2 + o) * k, (y2 + o) * k), w * k / 2
        d.line([p1, p2], fill=ink, width=max(1, round(w * k)))
        for cx, cy in (p1, p2):
            d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=ink)

    for (x1, y1), (x2, y2), hidden in shapes():
        if not hidden:
            seg(x1, y1, x2, y2, FRONT)
            continue
        length = math.hypot(x2 - x1, y2 - y1)
        t = 0.0
        while t < length:
            e = min(length, t + DASH)
            seg(x1 + (x2 - x1) * t / length, y1 + (y2 - y1) * t / length,
                x1 + (x2 - x1) * e / length, y1 + (y2 - y1) * e / length, HIDDEN)
            t += 2 * DASH
    if circle_mask:
        mask = Image.new("L", (big, big), 0)
        ImageDraw.Draw(mask).ellipse([0, 0, big - 1, big - 1], fill=255)
        out = Image.new("RGBA", (big, big), (0, 0, 0, 0))
        out.paste(img, (0, 0), mask)
        img = out
    return img.resize((size, size), Image.LANCZOS)


def main():
    s108 = FG / 108.0
    # adaptive foreground layers: 72 grid sits 18 dp in from the edge of the 108 dp layer
    draw(FG, 18, s108, (0x18, 0x1C, 0x1E, 255)).save("app/res/drawable-nodpi/ic_launcher_fg.png")
    draw(FG, 18, s108, (0xFF, 0xFF, 0xFF, 255)).save("app/res/drawable-night-nodpi/ic_launcher_fg.png")
    draw(FG, 18, s108, (0xFF, 0xFF, 0xFF, 255)).save("app/res/drawable-nodpi/ic_launcher_mono.png")
    # legacy icon: the 72 grid fills the circle
    draw(LEGACY, 0, LEGACY / 72.0, (0xFF, 0xFF, 0xFF, 255), bg=(0, 0, 0, 255), circle_mask=True) \
        .save("app/res/mipmap-xxxhdpi/ic_launcher.png")
    # a large copy for the website and README
    draw(512, 0, 512 / 72.0, (0xFF, 0xFF, 0xFF, 255), bg=(0, 0, 0, 255), circle_mask=True) \
        .save("docs/icon.png")
    draw(512, 0, 512 / 72.0, (0x18, 0x1C, 0x1E, 255), bg=(0xF2, 0xF3, 0xF4, 255), circle_mask=True)         .save("docs/icon-light.png")
    print("icon written")


if __name__ == "__main__":
    main()
