"""Draws the light in front of the BYD Destroyer 05's headlights (headlights.png): needs Python with Pillow and numpy.

Every point of a lamp's driving light strip shines forward: a bright core that reaches far, and a wide, weak spill. Run
it after changing the car's BODY or DRIVING_LIGHT in Destroyer05.kt. A picture, as Android 10 can't blur a drawing."""
import pathlib, re
import numpy as np
from PIL import Image, ImageDraw

MAIN = pathlib.Path(__file__).parent / "app/src/main"
KT = (MAIN / "java/app/mapsvoice/cards/Destroyer05.kt").read_text(encoding="utf-8")
W, TOP, H, K = 140, 54, 90, 4       # drawing units (the picture starts TOP above the car), pixels per unit


def outline(data):
    """The points of a path made of M, C, L and Z."""
    points, command, cur, t, i = [], None, (0, 0), re.findall(r"[MCLZ]|-?\d*\.?\d+", data), 0
    while i < len(t):
        if t[i].isalpha():
            command = t[i]; i += 1
            continue
        n = 3 if command == "C" else 1
        q = [cur] + [(float(t[i + 2 * m]), float(t[i + 2 * m + 1])) for m in range(n)]
        i += 2 * n
        for u in (np.arange(1, 25) / 24 if n == 3 else [1]):
            b = [(1 - u) ** 3, 3 * (1 - u) ** 2 * u, 3 * (1 - u) * u * u, u ** 3] if n == 3 else [0, 1]
            points.append(tuple(sum(w * p[a] for w, p in zip(b, q)) for a in (0, 1)))
        cur = q[-1]
    return points


def shape(name):
    return outline(re.search(rf'val {name} = path\("(.*?)"', KT).group(1))


y, x = np.mgrid[0:H * K, 0:W * K]
x, y = (x + .5) / K, (y + .5) / K - TOP
core, spill = np.zeros_like(x), np.zeros_like(x)
strip = shape("DRIVING_LIGHT")[2:]   # without the curl at its outer end
for px, py in strip:
    out = np.radians(-3 - 11 * (46 - px) / 18)       # the outer end shines a little outwards
    dx, dy = x - px, py - y
    r = np.hypot(dx, dy) + 1e-6
    a = np.arctan2(dx, dy) - out
    core += np.exp(-(a / .27) ** 2) * np.clip(1 - r / 66, 0, 1) ** 1.1 / (r + 9)
    spill += np.exp(-(a / .62) ** 2) * np.clip(1 - r / 44, 0, 1) ** 2 / (r + 7)
light = 1 - np.exp(-(72 * core + 26 * spill) / len(strip))
light = 1 - (1 - light) * (1 - light[:, ::-1])        # the right lamp
u = np.clip((y + TOP) / 26, 0, 1)
light *= u * u * (3 - 2 * u)                          # gone before the picture's top

# Not on the car itself.
big = Image.new("L", (W * K * 2, H * K * 2), 255)
ImageDraw.Draw(big).polygon([(px * K * 2, (py + TOP) * K * 2) for px, py in shape("BODY")], fill=0)
light *= np.asarray(big.resize((W * K, H * K), Image.LANCZOS)) / 255

near = light[..., None]                               # whiter where it is stronger
rgb = np.array([255, 243, 206]) * (1 - near) + np.array([255, 253, 244]) * near
noise = np.random.default_rng(1).random(light.shape)  # against bands
alpha = np.clip(light * 250 + noise * (light > .004), 0, 255)
Image.fromarray(np.dstack([rgb, alpha]).astype(np.uint8), "RGBA").save(
    MAIN / "res/drawable-nodpi/headlights.png", optimize=True)
