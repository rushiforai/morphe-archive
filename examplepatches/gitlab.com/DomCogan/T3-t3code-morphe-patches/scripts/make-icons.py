#!/usr/bin/env python3
"""Makes icons/: the rainbow launcher icon for each screen density.

The colours are those of the desktop icon (assets/prod/black-universal-1024.png in the fork): one
turn of the colour wheel from the top left to the bottom right of the visible icon. The letters are
the official app's own foreground. Android draws the foreground above the background, so a full
picture there needs no change to the app's icon XML.

  uv run --with pillow --with numpy scripts/make-icons.py <official.apk>
"""
import io, pathlib, sys, zipfile
import numpy as np
from PIL import Image

out = pathlib.Path(__file__).resolve().parent.parent / "icons"
# An adaptive icon is 108 units wide, and launchers show the 72 in the middle.
FULL, VISIBLE = 108, 72


def rainbow(size, visible):
    margin = (size - visible) / 2
    axis = np.arange(size) + 0.5 - margin
    hue = ((axis[None, :] + axis[:, None]) / (2 * visible)) % 1.0
    sector = hue * 6
    part = 1 - np.abs(sector % 2 - 1)
    high, low = 0.80, 0.80 * 0.15
    order = [(1, "p", 0), ("p", 1, 0), (0, 1, "p"), (0, "p", 1), ("p", 0, 1), (1, 0, "p")]
    channels = []
    for c in range(3):
        value = np.choose(
            np.minimum(sector.astype(int), 5),
            [part if o[c] == "p" else np.full_like(part, o[c]) for o in order],
        )
        channels.append(low + (high - low) * value)
    rgb = (np.stack(channels, axis=-1) * 255).round().astype("uint8")
    return Image.fromarray(rgb, "RGB").convert("RGBA")


def save(image, folder, name):
    (out / folder).mkdir(parents=True, exist_ok=True)
    image.save(out / folder / f"{name}.png", optimize=True)


with zipfile.ZipFile(sys.argv[1]) as apk:
    read = lambda path: Image.open(io.BytesIO(apk.read(path))).convert("RGBA")
    for density in ("mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi"):
        folder = f"res/mipmap-{density}-v4"
        letters = read(f"{folder}/ic_launcher_foreground.webp")
        size = letters.width
        visible = size * VISIBLE // FULL
        icon = Image.alpha_composite(rainbow(size, visible), letters)
        save(icon.convert("RGB"), density, "ic_launcher_foreground")
        # Android 7 has no adaptive icons and uses these, in the official icon's own shape.
        edge = (size - visible) // 2
        flat = icon.crop((edge, edge, edge + visible, edge + visible))
        for name in ("ic_launcher", "ic_launcher_round"):
            old = read(f"{folder}/{name}.webp")
            new = flat.resize(old.size, Image.LANCZOS)
            new.putalpha(old.getchannel("A"))
            save(new, density, name)
