"""Generates the 6 16x16 pixel-art item textures for Barely Tethered."""
from pathlib import Path
from PIL import Image, ImageDraw

HERE = Path(__file__).resolve().parent
OUT = HERE.parent.parent / "shared" / "common" / "src" / "main" / "resources" / "assets" / "barelytethered" / "textures" / "item"
OUT.mkdir(parents=True, exist_ok=True)

cyan = (46, 196, 214, 255)
bright = (180, 246, 255, 255)
slate = (46, 42, 70, 255)
dark = (24, 22, 38, 255)

# 1. tether_frame
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(img)
d.rectangle([2, 2, 13, 13], outline=slate)
d.rectangle([3, 3, 12, 12], outline=cyan)
for cx, cy in [(2, 2), (12, 2), (2, 12), (12, 12)]:
    d.rectangle([cx, cy, cx + 1, cy + 1], fill=bright)
img.save(OUT / "tether_frame.png")

# 2. tether_card
img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
d = ImageDraw.Draw(img)
d.rectangle([3, 1, 12, 14], fill=dark, outline=(71, 85, 105, 255))
d.rectangle([5, 3, 10, 6], fill=cyan)
d.rectangle([6, 4, 9, 5], fill=bright)
for x in (5, 7, 9):
    d.rectangle([x, 11, x, 13], fill=(251, 191, 36, 255))
img.save(OUT / "tether_card.png")

# 3-6. upgrades
upgrades = {
    "dimensional_upgrade": ((167, 139, 250, 255), (221, 214, 254, 255)),
    "speed_upgrade": ((251, 191, 36, 255), (254, 243, 199, 255)),
    "filter_upgrade": ((52, 211, 153, 255), (167, 243, 208, 255)),
    "chunk_loader_upgrade": (cyan, bright),
}
for name, (c1, c2) in upgrades.items():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.rectangle([3, 3, 12, 12], fill=dark, outline=(100, 116, 139, 255))
    d.rectangle([5, 5, 10, 10], fill=c1)
    d.rectangle([6, 6, 9, 9], fill=c2)
    for p in (4, 7, 11):
        d.point((p, 2), fill=(251, 191, 36, 255))
        d.point((p, 13), fill=(251, 191, 36, 255))
    img.save(OUT / f"{name}.png")

print("Generated 6 item textures in", OUT)
