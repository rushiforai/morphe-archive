"""Puts the drawn Car info pictures (shots/*.png) on Maps' screen (*-base.png) for the README: .github/assets/*.webp."""
import sys
from PIL import Image, ImageDraw

here, shots, assets = sys.argv[1:4]


def rounded(size, radius, scale=4):
    w, h = size
    m = Image.new("L", (w * scale, h * scale), 0)
    ImageDraw.Draw(m).rounded_rectangle((0, 0, w * scale - 1, h * scale - 1), radius * scale, fill=255)
    return m.resize(size, Image.LANCZOS)


for name, shot, x, y in [("car-info", "card", 1390, 60), ("car-info-scrolled", "scrolled", 1390, 60),
                         ("car-info-settings", "settings", 410, 103)]:
    base = Image.open(f"{here}/{name}-base.png").convert("RGB")
    card = Image.open(f"{shots}/{shot}.png").convert("RGB")
    base.paste(card, (x, y), rounded(card.size, 35))
    base.save(f"{assets}/{name}.webp", quality=90, method=6)
