#!/usr/bin/env python3
"""
Generates dark and light theme SVG banners for README.md from an Osaka PNG asset.

To swap the banner artwork later, replace `.github/assets/osaka-banner.png`
with any transparent PNG and run:
    python3 .github/scripts/generate_banner.py
"""

import base64
import struct
from pathlib import Path

SCRIPT_DIR = Path(__file__).resolve().parent
ASSETS_DIR = SCRIPT_DIR.parent / "assets"
DEFAULT_MASCOT = ASSETS_DIR / "osaka-banner.png"

THEMES = {
    "light": {
        "title": "#1f2328",
        "subtitle": "#59636e",
        "accent_start": "#d97706",
        "accent_end": "#ea580c",
        "glow_opacity": "0.14",
        "pill_bg": "#fff7ed",
        "pill_border": "#fed7aa",
        "pill_text": "#c2410c",
    },
    "dark": {
        "title": "#f0f6fc",
        "subtitle": "#9198a1",
        "accent_start": "#fbbf24",
        "accent_end": "#fb923c",
        "glow_opacity": "0.18",
        "pill_bg": "#2a1f14",
        "pill_border": "#7c2d12",
        "pill_text": "#fdba74",
    },
}


def png_dimensions(path: Path) -> tuple[int, int]:
    header = path.read_bytes()[:24]
    if header[:8] != b"\x89PNG\r\n\x1a\n":
        raise SystemExit(f"{path} is not a valid PNG file")
    return struct.unpack(">II", header[16:24])


def build_banner_svg(mascot_path: Path, mode: str) -> str:
    theme = THEMES[mode]
    width, height = 1120, 260
    pic_w, pic_h = png_dimensions(mascot_path)

    # Fit mascot cleanly on the left side, bottom-aligned
    max_h = 250
    max_w = 240
    scale = min(max_h / pic_h, max_w / pic_w)
    fig_w = round(pic_w * scale)
    fig_h = round(pic_h * scale)
    fig_x = 120 + (max_w - fig_w) // 2
    fig_y = height - fig_h

    encoded = base64.b64encode(mascot_path.read_bytes()).decode("ascii")
    text_x = 390

    return f"""<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {width} {height}" width="{width}" height="{height}" role="img" aria-label="rimixyz&#8217;s patches">
  <defs>
    <linearGradient id="osaka-accent-{mode}" x1="0%" y1="0%" x2="100%" y2="0%">
      <stop offset="0%" stop-color="{theme['accent_start']}"/>
      <stop offset="100%" stop-color="{theme['accent_end']}"/>
    </linearGradient>
    <radialGradient id="osaka-glow-{mode}" cx="50%" cy="55%" r="50%">
      <stop offset="0%" stop-color="{theme['accent_start']}" stop-opacity="{theme['glow_opacity']}"/>
      <stop offset="100%" stop-color="{theme['accent_start']}" stop-opacity="0"/>
    </radialGradient>
  </defs>

  <!-- Soft warm Osaka glow behind mascot -->
  <ellipse cx="{fig_x + fig_w // 2}" cy="{height // 2 + 12}" rx="125" ry="112" fill="url(#osaka-glow-{mode})"/>

  <!-- Mascot portrait -->
  <image href="data:image/png;base64,{encoded}" x="{fig_x}" y="{fig_y}" width="{fig_w}" height="{fig_h}" preserveAspectRatio="xMidYMax meet"/>

  <!-- Wordmark & subtitle -->
  <text x="{text_x}" y="128" font-family="system-ui, -apple-system, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif" font-size="76" font-weight="800" letter-spacing="-1.5" fill="{theme['title']}">rimixyz&#8217;s <tspan fill="url(#osaka-accent-{mode})">patches</tspan></text>
  <text x="{text_x + 3}" y="178" font-family="system-ui, -apple-system, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif" font-size="27" font-weight="500" fill="{theme['subtitle']}">Personal Android app patches for use with Morphe</text>

  <!-- Subtle accent bar -->
  <rect x="{text_x + 3}" y="200" width="96" height="5" rx="2.5" fill="url(#osaka-accent-{mode})"/>
</svg>
"""


def main() -> None:
    if not DEFAULT_MASCOT.exists():
        raise SystemExit(f"Mascot PNG not found at {DEFAULT_MASCOT}")

    for mode in ("dark", "light"):
        out = ASSETS_DIR / f"banner-{mode}.svg"
        svg = build_banner_svg(DEFAULT_MASCOT, mode)
        out.write_text(svg, encoding="utf-8")
        print(f"✅ Generated {out} ({out.stat().st_size // 1024} KB)")


if __name__ == "__main__":
    main()
