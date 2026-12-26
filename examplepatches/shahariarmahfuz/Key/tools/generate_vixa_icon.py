#!/usr/bin/env python3
"""Generate Vixa Keyboard adaptive vector icons, monochrome icon, and mipmap WebPs."""

from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
ICONS_DIR = ROOT / "pixelboard-patches" / "patches" / "src" / "main" / "resources" / "icons"

# Palette: deep obsidian / charcoal + emerald green (zero yellow, zero text clutter)
BG_TOP = (10, 13, 11, 255)        # #0A0D0B
BG_BOTTOM = (18, 23, 20, 255)     # #121714
KEYCAP_FILL = (20, 28, 24, 255)   # #141C18
KEYCAP_LIP = (8, 12, 10, 255)     # #080C0A
KEYCAP_EDGE = (16, 185, 129, 72)  # subtle #10B981 bevel
EMERALD = (16, 185, 129, 255)     # #10B981
EMERALD_BRIGHT = (52, 211, 153, 255)  # #34D399
EMERALD_DEEP = (5, 150, 105, 255)     # #059669
MINT_WHITE = (236, 253, 245, 255)     # #ECFDF5

DENSITIES = {
    "mdpi": 108,
    "hdpi": 162,
    "xhdpi": 216,
    "xxhdpi": 324,
    "xxxhdpi": 432,
}

# Android 108x108dp adaptive icon vector layers
BG_VECTOR_XML = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path android:pathData="M0,0H108V108H0Z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:startX="18"
                android:startY="10"
                android:endX="90"
                android:endY="98"
                android:type="linear">
                <item android:color="#0A0D0B" android:offset="0.0" />
                <item android:color="#121714" android:offset="1.0" />
            </gradient>
        </aapt:attr>
    </path>
    <!-- Subtle ambient emerald glow centered beneath keycap -->
    <path
        android:pathData="M54,18A36,36 0,1 1,53.99 18Z">
        <aapt:attr name="android:fillColor">
            <gradient
                android:centerX="54"
                android:centerY="62"
                android:gradientRadius="42"
                android:type="radial">
                <item android:color="#2410B981" android:offset="0.0" />
                <item android:color="#0010B981" android:offset="1.0" />
            </gradient>
        </aapt:attr>
    </path>
</vector>
"""

FG_VECTOR_XML = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <!-- Subtle keycap shadow/base lip -->
    <path
        android:fillColor="#070B09"
        android:pathData="M34,27H74A11,11 0,0 1,85 38V74A11,11 0,0 1,74 85H34A11,11 0,0 1,23 74V38A11,11 0,0 1,34 27Z" />
    <!-- Emerald base rim under keycap -->
    <path
        android:fillColor="#059669"
        android:fillAlpha="0.55"
        android:pathData="M24,69V73A10,10 0,0 0,34 83H74A10,10 0,0 0,84 73V69A10,10 0,0 1,74 79H34A10,10 0,0 1,24 69Z" />
    <!-- Main tactile keycap face -->
    <path
        android:fillColor="#141C18"
        android:strokeColor="#6010B981"
        android:strokeWidth="1.25"
        android:pathData="M34,25H74A10,10 0,0 1,84 35V69A10,10 0,0 1,74 79H34A10,10 0,0 1,24 69V35A10,10 0,0 1,34 25Z" />
    <!-- Left faceted stroke of geometric V monogram (crisp mint-white) -->
    <path
        android:fillColor="#ECFDF5"
        android:pathData="M36.5,36.5L45.2,36.5L54.0,59.5L54.0,68.5L49.5,68.5Z" />
    <!-- Right faceted stroke of geometric V monogram (vibrant emerald accent) -->
    <path
        android:fillColor="#10B981"
        android:pathData="M71.5,36.5L62.8,36.5L54.0,59.5L54.0,68.5L58.5,68.5Z" />
    <!-- Subtle inner apex highlight -->
    <path
        android:fillColor="#34D399"
        android:pathData="M54.0,59.5L62.8,36.5L66.8,36.5L54.0,68.5Z"
        android:fillAlpha="0.45" />
    <!-- Minimalist home-row indicator bar -->
    <path
        android:fillColor="#10B981"
        android:fillAlpha="0.92"
        android:pathData="M48.5,72.8H59.5A1.35,1.35 0,0 1,59.5 75.5H48.5A1.35,1.35 0,0 1,48.5 72.8Z" />
</vector>
"""

MONO_VECTOR_XML = """<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <!-- Monochrome keycap outline for Android 13+ themed icons -->
    <path
        android:fillColor="@android:color/transparent"
        android:strokeColor="#FFFFFF"
        android:strokeWidth="3.2"
        android:pathData="M35,26H73A10,10 0,0 1,83 36V70A10,10 0,0 1,73 80H35A10,10 0,0 1,25 70V36A10,10 0,0 1,35 26Z" />
    <!-- Bold geometric V -->
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M36.5,37H45.2L54,59.5L62.8,37H71.5L58.5,68.5H49.5Z" />
    <!-- Minimalist keycap notch -->
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M48.5,72.8H59.5A1.4,1.4 0,0 1,59.5 75.6H48.5A1.4,1.4 0,0 1,48.5 72.8Z" />
</vector>
"""


def make_background(size: int) -> Image.Image:
    # Supersampled 2x radial-glow dark obsidian gradient
    scale = 2 if size < 324 else 1
    w = size * scale
    img = Image.new("RGBA", (w, w), BG_TOP)
    px = img.load()
    cx = w * 0.5
    cy = w * 0.56
    max_r = w * 0.42
    for y in range(w):
        t = y / max(1, w - 1)
        br = BG_TOP[0] + (BG_BOTTOM[0] - BG_TOP[0]) * t
        bg = BG_TOP[1] + (BG_BOTTOM[1] - BG_TOP[1]) * t
        bb = BG_TOP[2] + (BG_BOTTOM[2] - BG_TOP[2]) * t
        for x in range(w):
            dx = x - cx
            dy = y - cy
            d = (dx * dx + dy * dy) ** 0.5
            glow = max(0.0, 1.0 - d / max_r)
            glow = glow * glow * 0.14
            r = int(min(255, br + 16 * glow))
            g = int(min(255, bg + 185 * glow))
            b = int(min(255, bb + 129 * glow))
            px[x, y] = (r, g, b, 255)
    if scale != 1:
        img = img.resize((size, size), Image.Resampling.LANCZOS)
    return img.convert("RGB")


def make_foreground(size: int) -> Image.Image:
    # Render on 4x supersampled canvas in 108-unit coordinate space for razor-sharp edges
    ss = 4
    w = size * ss
    s = w / 108.0
    img = Image.new("RGBA", (w, w), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img, "RGBA")

    # Keycap drop shadow / base lip
    draw.rounded_rectangle(
        [23 * s, 27 * s, 85 * s, 85 * s],
        radius=11 * s,
        fill=(7, 11, 9, 235),
    )
    # Subtle emerald bottom rim
    draw.rounded_rectangle(
        [24 * s, 30 * s, 84 * s, 83 * s],
        radius=10 * s,
        fill=(5, 150, 105, 165),
    )
    # Main tactile keycap face
    draw.rounded_rectangle(
        [24 * s, 25 * s, 84 * s, 79 * s],
        radius=10 * s,
        fill=KEYCAP_FILL,
        outline=(16, 185, 129, 96),
        width=max(1, int(round(1.25 * s))),
    )
    # Left facet of geometric V (symmetric)
    draw.polygon(
        [(36.5 * s, 36.5 * s), (45.2 * s, 36.5 * s), (54.0 * s, 59.5 * s), (54.0 * s, 68.5 * s), (49.5 * s, 68.5 * s)],
        fill=MINT_WHITE,
    )
    # Right facet of geometric V (symmetric vibrant emerald)
    draw.polygon(
        [(71.5 * s, 36.5 * s), (62.8 * s, 36.5 * s), (54.0 * s, 59.5 * s), (54.0 * s, 68.5 * s), (58.5 * s, 68.5 * s)],
        fill=EMERALD,
    )
    # Subtle inner apex highlight ribbon
    draw.polygon(
        [(54.0 * s, 59.5 * s), (62.8 * s, 36.5 * s), (66.8 * s, 36.5 * s), (54.0 * s, 68.5 * s)],
        fill=(52, 211, 153, 115),
    )
    # Home-row notch pill
    draw.rounded_rectangle(
        [48.5 * s, 72.8 * s, 59.5 * s, 75.5 * s],
        radius=1.35 * s,
        fill=(16, 185, 129, 235),
    )

    return img.resize((size, size), Image.Resampling.LANCZOS)


def main() -> None:
    ICONS_DIR.mkdir(parents=True, exist_ok=True)
    (ICONS_DIR / "ic_launcher_background.xml").write_text(BG_VECTOR_XML, encoding="utf-8")
    (ICONS_DIR / "ic_launcher_foreground.xml").write_text(FG_VECTOR_XML, encoding="utf-8")
    (ICONS_DIR / "drawable_0x7f080516.xml").write_text(MONO_VECTOR_XML, encoding="utf-8")

    for density, px in DENSITIES.items():
        out_dir = ICONS_DIR / f"mipmap-{density}"
        out_dir.mkdir(parents=True, exist_ok=True)
        bg = make_background(px)
        fg = make_foreground(px)
        bg.save(out_dir / "mipmap_0x7f110001.webp", "WEBP", lossless=True, quality=100, method=6)
        fg.save(out_dir / "mipmap_0x7f110002.webp", "WEBP", lossless=True, quality=100, method=6)

    print(f"Generated Vixa Keyboard icons in {ICONS_DIR}")


if __name__ == "__main__":
    main()
