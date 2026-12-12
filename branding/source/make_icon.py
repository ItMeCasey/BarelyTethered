"""Draws the Barely Tethered icon as 32x32 pixel art (glowing cyan tether frame + linked nodes)
in the same stepped-rounded frame and palette style as BEI/BarelyStorage/Control+F.

Run from the repository root: python branding/source/make_icon.py
Writes branding/icon/icon_<size>.png and branding/icon/icon.svg.
"""
import math
from pathlib import Path

from PIL import Image

N = 32
HERE = Path(__file__).resolve().parent
OUT = HERE.parent / "icon"
MOD_ICON = HERE.parent.parent / "shared" / "common" / "src" / "main" / "resources" / "assets" / "barelytethered" / "icon.png"

BG = (24, 22, 38)
BG_EDGE = (46, 42, 70)
BG_TOP = (58, 54, 88)

CYAN = (46, 196, 214)
CYAN_HI = (180, 246, 255)
CYAN_LO = (27, 127, 149)
SLATE = (58, 54, 88)
SLATE_DARK = (32, 29, 52)
VIOLET = (167, 139, 250)
VIOLET_HI = (221, 214, 254)
AMBER = (251, 191, 36)

px = [[None] * N for _ in range(N)]


def put(x, y, c):
    if 0 <= x < N and 0 <= y < N:
        px[y][x] = c


# Background tile with stepped rounded corners.
R = 4
for y in range(N):
    for x in range(N):
        cx = min(max(x, R - 0.5), N - R - 0.5)
        cy = min(max(y, R - 0.5), N - R - 0.5)
        if math.hypot(x - cx, y - cy) <= R:
            px[y][x] = BG
for y in range(N):
    for x in range(N):
        if px[y][x] is None:
            continue
        edge = any(
            not (0 <= x + dx < N and 0 <= y + dy < N) or px[y + dy][x + dx] is None
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))
        )
        if edge:
            px[y][x] = BG_TOP if y < N // 2 else BG_EDGE

# Glowing cyan Tether Frame corner brackets
for (cx, cy, dx, dy) in [(5, 5, 1, 1), (26, 5, -1, 1), (5, 26, 1, -1), (26, 26, -1, -1)]:
    for i in range(6):
        put(cx + dx * i, cy, CYAN)
        put(cx, cy + dy * i, CYAN)
    put(cx, cy, CYAN_HI)
    put(cx + dx, cy, CYAN_HI)
    put(cx, cy + dy, CYAN_HI)

# Diagonal tether energy beams
for i in range(8, 24):
    put(i, i, CYAN_LO if i % 2 == 0 else CYAN)
    put(31 - i, i, VIOLET)

# Two tethered block nodes (left cyan, right amber)
for y in range(13, 19):
    for x in range(7, 12):
        border = x in (7, 11) or y in (13, 18)
        put(x, y, CYAN if border else SLATE_DARK)
    for x in range(20, 25):
        border = x in (20, 24) or y in (13, 18)
        put(x, y, AMBER if border else SLATE_DARK)

# Center dimensional tether core
for y in range(13, 19):
    for x in range(13, 19):
        border = x in (13, 18) or y in (13, 18)
        put(x, y, CYAN_HI if border else VIOLET)
for y in range(15, 17):
    for x in range(15, 17):
        put(x, y, VIOLET_HI)

OUT.mkdir(parents=True, exist_ok=True)
img = Image.new("RGBA", (N, N), (0, 0, 0, 0))
for y in range(N):
    for x in range(N):
        if px[y][x] is not None:
            img.putpixel((x, y), (*px[y][x], 255))

for size in (32, 128, 256, 512, 1024):
    img.resize((size, size), Image.NEAREST).save(OUT / f"icon_{size}.png")
img.resize((128, 128), Image.NEAREST).save(MOD_ICON)

rects = []
for y in range(N):
    for x in range(N):
        if px[y][x] is not None:
            r, g, b = px[y][x]
            rects.append(f'<rect x="{x}" y="{y}" width="1" height="1" fill="#{r:02x}{g:02x}{b:02x}"/>')
svg = f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {N} {N}" shape-rendering="crispEdges">\n' + "\n".join(rects) + "\n</svg>\n"
(OUT / "icon.svg").write_text(svg, encoding="utf-8")
print("Generated stepped-rounded icons (32..1024, icon.svg, and mod icon.png).")
