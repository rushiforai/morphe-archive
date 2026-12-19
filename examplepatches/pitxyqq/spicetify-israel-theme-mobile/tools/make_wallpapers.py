"""Renders each palette's wallpaper, color.ini, user.css and preview.

Spicetify for Android ignores a theme's layout CSS and JavaScript. It reads the
colours in color.ini and the first raster image that user.css draws behind
`body`, then darkens that image by half. So the stage the desktop theme builds
in JavaScript is baked into one picture here, lit about twice as bright.

Usage: python tools/make_wallpapers.py      (needs Pillow and numpy)
"""
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parent.parent
W, H = 1440, 3120
SS = 2  # the star is drawn this much larger, then scaled down

# Values come from the desktop theme's user.css and color.ini.
PALETTES = {
    "blue": dict(
        name="Flag Blue", accent="3d7bff", bright="a9ceff", hi="f2f7ff", deep="0e2a6b", s0="01040b",
        ini=dict(text="EDF3FF", subtext="9DB2D8", main="040A18", main_elevated="0E1D3D", highlight="12295A",
                 highlight_elevated="1A3A7E", sidebar="01040B", player="040A18", card="0E1D3D", shadow="000000",
                 selected_row="A9CEFF", button="3D7BFF", button_active="A9CEFF", button_disabled="2B4A86",
                 tab_active="1A3A7E", notification="1A3A7E", notification_error="B3261E", misc="3D7BFF")),
    "gold": dict(
        name="Jerusalem Gold", accent="e8b923", bright="ffd96b", hi="fff6dc", deep="4a3510", s0="070501",
        ini=dict(text="FFF8E6", subtext="DCC58E", main="110C03", main_elevated="2C200A", highlight="3A2A0D",
                 highlight_elevated="4D3912", sidebar="070501", player="110C03", card="2C200A", shadow="000000",
                 selected_row="FFD96B", button="E8B923", button_active="FFD96B", button_disabled="6B5622",
                 tab_active="4D3912", notification="4D3912", notification_error="B3261E", misc="E8B923")),
    "ivory": dict(
        name="Desert Ivory", accent="e6dcc4", bright="fff6df", hi="ffffff", deep="3d382f", s0="070706",
        ini=dict(text="F6F1E4", subtext="CFC7B2", main="100F0D", main_elevated="27251F", highlight="38342D",
                 highlight_elevated="4A453C", sidebar="070706", player="100F0D", card="27251F", shadow="000000",
                 selected_row="E6DCC4", button="E6DCC4", button_active="FFF6DF", button_disabled="6E6858",
                 tab_active="4A453C", notification="4A453C", notification_error="B3261E", misc="E6DCC4")),
}


def rgb(value):
    return np.array([int(value[i:i + 2], 16) for i in (0, 2, 4)], dtype=np.float64)


def radial(cx, cy, rx, ry, stop):
    """CSS radial-gradient falloff: 1 in the middle, 0 from `stop` outwards."""
    y, x = np.mgrid[0:H, 0:W]
    d = np.hypot((x / W - cx) / rx, (y / H - cy) / ry)
    return np.clip(1 - d / stop, 0, 1)[..., None]


def over(base, colour, alpha):
    return base * (1 - alpha) + colour * alpha


def star_masks(size):
    """The desktop star (two triangles on a -100..100 grid, stroke 6) and its 16-wide glow."""
    big = size * SS

    def draw(stroke):
        mask = Image.new("L", (big, big), 0)
        pen = ImageDraw.Draw(mask)
        s = big / 220
        for sign in (1, -1):
            pts = [(0, -80 * sign), (69.3, 40 * sign), (-69.3, 40 * sign)]
            pts = [(big / 2 + x * s, big / 2 + y * s) for x, y in pts]
            width = int(stroke * s)
            pen.line(pts + pts[:2], fill=255, width=width, joint="curve")
        return mask.resize((size, size), Image.LANCZOS)

    def orbit(radius, width, dash):
        mask = Image.new("L", (big, big), 0)
        pen = ImageDraw.Draw(mask)
        s = big / 220
        box = [big / 2 - radius * s, big / 2 - radius * s, big / 2 + radius * s, big / 2 + radius * s]
        if dash:
            for a in range(0, 360, 5):
                pen.arc(box, a, a + 1.4, fill=255, width=int(width * s))
        else:
            pen.ellipse(box, outline=255, width=int(width * s))
        return mask.resize((size, size), Image.LANCZOS)

    return draw(6), draw(16), orbit(93, 1.2, False), orbit(99, .9, True)


def place(mask, cx, cy):
    full = Image.new("L", (W, H), 0)
    full.paste(mask, (int(cx * W - mask.width / 2), int(cy * H - mask.height / 2)))
    return full


def alpha(mask, strength):
    return np.asarray(mask, dtype=np.float64)[..., None] / 255 * strength


def stripe(img, y, colours):
    """A luminous flag stripe, bright in the middle, with a soft bloom."""
    x = np.linspace(0, 1, W)
    core = np.clip(1 - np.abs(x - .5) * 2, 0, 1) ** .6
    rows = np.arange(H)[:, None]
    bloom = np.exp(-((rows - y) / 46.0) ** 2) * core * .42
    line = np.exp(-((rows - y) / 3.4) ** 2) * core * .95
    img = over(img, colours["accent"], bloom[..., None])
    return over(img, colours["bright"], line[..., None])


def wallpaper(p):
    c = {k: rgb(p[k]) for k in ("accent", "bright", "hi", "deep", "s0")}
    img = np.ones((H, W, 3)) * c["s0"]
    img = over(img, c["deep"] * 1.35, radial(.5, 0, 1.2, .8, .62) * .95)
    img = over(img, c["accent"], radial(.5, 1.06, 1.0, .5, .75) * .34)
    img = over(img, c["accent"], radial(.5, .47, .95, .44, .8) * .20)

    # The quiet architectural grid.
    grid = np.zeros((H, W, 1))
    grid[::96] = 1
    grid[:, ::96] = 1
    img = over(img, c["bright"], grid * .07 * radial(.5, .47, 1.1, .7, 1))

    # The star sits where a centre crop keeps all of it, on any phone shape.
    size = int(W * 1.06)
    line, glow, ring, dashes = star_masks(size)
    cx, cy = .5, .47
    soft = place(glow, cx, cy)
    img = over(img, c["accent"], alpha(soft.filter(ImageFilter.GaussianBlur(70)), .85))
    img = over(img, c["accent"], alpha(soft.filter(ImageFilter.GaussianBlur(16)), .40))
    t = np.clip((np.mgrid[0:H, 0:W][1] / W + (np.mgrid[0:H, 0:W][0] - cy * H) / size + .5) / 2, 0, 1)[..., None]
    gradient = np.where(t < .45, c["hi"] + (c["bright"] - c["hi"]) * (t / .45),
                        c["bright"] + (c["accent"] - c["bright"]) * ((t - .45) / .55))
    img = over(img, gradient, alpha(place(line, cx, cy), .78))
    img = over(img, c["bright"], alpha(place(ring, cx, cy), .34))
    img = over(img, c["bright"], alpha(place(dashes, cx, cy), .30))

    img = stripe(img, int(H * .105), c)
    img = stripe(img, int(H * .862), c)
    img = over(img, np.zeros(3), np.clip(1 - radial(.5, .48, .95, .78, 1.0) * 2.2, 0, 1) * .45)
    # A little noise stops the dark gradients from banding.
    noise = np.random.default_rng(1948).normal(0, 1.5, (H, W, 1))
    return Image.fromarray(np.clip(img + noise, 0, 255).astype(np.uint8))


CSS = """/* Israel Mobile: {name}
 * Spicetify for Android uses only the image below; color.ini has the colours. */
body {{
  background-image: url("./background.jpg");
  background-position: center;
  background-repeat: no-repeat;
  background-size: cover;
}}
"""


def main():
    for key, p in PALETTES.items():
        out = ROOT / "themes" / key
        out.mkdir(parents=True, exist_ok=True)
        image = wallpaper(p)
        image.save(out / "background.jpg", quality=92, subsampling=0, optimize=True)
        # The Marketplace's card: a square around the star.
        middle = int(H * .47)
        card = image.crop((0, middle - W // 2, W, middle + W // 2)).resize((900, 900), Image.LANCZOS)
        card.save(out / "preview.jpg", quality=88, optimize=True)
        rows = "\n".join(f"{k.replace('_', '-'):<18} = {v}" for k, v in p["ini"].items())
        (out / "color.ini").write_text(f"[{p['name']}]\n{rows}\n", encoding="utf-8", newline="\n")
        (out / "user.css").write_text(CSS.format(name=p["name"]), encoding="utf-8", newline="\n")
        print(key, (out / "background.jpg").stat().st_size // 1024, "KB")


if __name__ == "__main__":
    main()
