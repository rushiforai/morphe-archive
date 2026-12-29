"""Puts the drawn Car info settings (shots/settings.png) in the README: .github/assets/car-info-settings.webp.

The cards' other pictures are real screenshots of Maps on an emulator (Now playing's 2026-12-27, 1.5.1-dev.4; those with Car info 2026-12-28, 1.5.1): not drawn here, so a release doesn't replace them.
1920 x 1080 and 1080 x 1920 at 200 dpi, the song and sample lyrics from a stand-in player that fills the session extras of
SessionExtras.java. No real lyrics in them: they are copyrighted. New pictures get a new file name, or GitHub keeps showing the old ones."""
import sys
from PIL import Image, ImageDraw, ImageFilter

here, shots, assets = sys.argv[1:4]


def rounded(size, radius, scale=4):
    w, h = size
    m = Image.new("L", (w * scale, h * scale), 0)
    ImageDraw.Draw(m).rounded_rectangle((0, 0, w * scale - 1, h * scale - 1), radius * scale, fill=255)
    return m.resize(size, Image.LANCZOS)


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
