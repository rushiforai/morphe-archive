"""Puts the drawn Car info pictures (shots/*.png) on Maps' screen (*-base.png) for the README: .github/assets/*.webp."""
import sys
from PIL import Image, ImageDraw, ImageFilter

here, shots, assets = sys.argv[1:4]


def rounded(size, radius, scale=4):
    w, h = size
    m = Image.new("L", (w * scale, h * scale), 0)
    ImageDraw.Draw(m).rounded_rectangle((0, 0, w * scale - 1, h * scale - 1), radius * scale, fill=255)
    return m.resize(size, Image.LANCZOS)


def place_with_card_bg(base, card, x, y, radius=35):
    bg = base.getpixel((1250, 540))
    draw = ImageDraw.Draw(base)
    # Clear the old card and pull bar without clipping the "Google" watermark (which ends around x=1370, y=1000).
    draw.rectangle((1375, 45, 1915, 1015), fill=bg)
    draw.rectangle((1345, 430, 1376, 585), fill=bg)
    w, h = card.size
    shadow = Image.new("RGBA", base.size, (0, 0, 0, 0))
    ImageDraw.Draw(shadow).rounded_rectangle((x, y + 6, x + w, y + h + 6), radius, fill=(0, 0, 0, 48))
    shadow = shadow.filter(ImageFilter.GaussianBlur(14))
    out = Image.alpha_composite(base.convert("RGBA"), shadow)
    out.paste(card, (x, y), rounded(card.size, radius))
    return out.convert("RGB")


for name, shot, x, y, clear in [
    ("car-info", "card", 1390, 60, False),
    ("car-info-two-thirds", "medium", 1390, 255, True),
    ("car-info-third", "third", 1390, 402, True),
]:
    base = Image.open(f"{here}/car-info-base.png").convert("RGB")
    card = Image.open(f"{shots}/{shot}.png").convert("RGB")
    if clear:
        base = place_with_card_bg(base, card, x, y, 35)
    else:
        base.paste(card, (x, y), rounded(card.size, 35))
    base.save(f"{assets}/{name}.webp", quality=90, method=6)

# Save the settings dialog directly so height changes never expose an old dialog baked into a base screenshot.
settings = Image.open(f"{shots}/settings.png").convert("RGB")
pad = 24
canvas = Image.new("RGB", (settings.width + pad * 2, settings.height + pad * 2), (242, 240, 247))
shadow = Image.new("RGBA", canvas.size, (0, 0, 0, 0))
ImageDraw.Draw(shadow).rounded_rectangle((pad, pad + 6, pad + settings.width, pad + settings.height + 6), 35, fill=(0, 0, 0, 40))
shadow = shadow.filter(ImageFilter.GaussianBlur(12))
out = Image.alpha_composite(canvas.convert("RGBA"), shadow)
out.paste(settings, (pad, pad), rounded(settings.size, 35))
out.convert("RGB").save(f"{assets}/car-info-settings.webp", quality=90, method=6)
