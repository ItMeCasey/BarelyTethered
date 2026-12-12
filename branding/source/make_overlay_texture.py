"""Generates the 32x32 subtle Tether Frame block overlay texture."""
from pathlib import Path
from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
OUT = HERE.parent.parent / "shared" / "common" / "src" / "main" / "resources" / "assets" / "barelytethered" / "textures" / "block"
OUT.mkdir(parents=True, exist_ok=True)

img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
d = ImageDraw.Draw(img)

# Muted metallic/energy frame so it is clearly visible without being overly bright
edge_dark = (75, 95, 115, 195)
edge_mid = (145, 175, 200, 210)
edge_hi = (205, 225, 240, 225)
tint_inner = (255, 255, 255, 14)

d.rectangle([2, 2, 29, 29], fill=tint_inner)
d.rectangle([0, 0, 31, 31], outline=edge_dark)
d.rectangle([1, 1, 30, 30], outline=edge_mid)

for (cx, cy, dx, dy) in [(0, 0, 1, 1), (31, 0, -1, 1), (0, 31, 1, -1), (31, 31, -1, -1)]:
    for i in range(9):
        for w in range(3):
            d.point((cx + dx * i, cy + dy * w), fill=edge_hi if w == 1 else edge_mid)
            d.point((cx + dx * w, cy + dy * i), fill=edge_hi if w == 1 else edge_mid)
    d.rectangle([min(cx, cx + dx * 2), min(cy, cy + dy * 2), max(cx, cx + dx * 2), max(cy, cy + dy * 2)], fill=edge_hi)

img.save(OUT / "tether_frame_overlay.png")
print("Generated subtle", OUT / "tether_frame_overlay.png")
