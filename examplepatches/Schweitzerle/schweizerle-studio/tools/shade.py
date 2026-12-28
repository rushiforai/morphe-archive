#!/usr/bin/env python3
"""Compile the patches' AGSL on this computer and render single scenes, without a phone.

Reads the shader sources out of the Java files, so there is only one copy of each.
Needs skia-python, numpy and pillow (a throwaway venv is enough).

    shade.py --check                      compile every shader
    shade.py out.png Scenes.NORD night    render one scene (uniforms: --set uPhase=1.2)
"""
from __future__ import annotations

import argparse
import math
import random
import re
import sys
import textwrap
from pathlib import Path

import skia

JAVA = Path(__file__).resolve().parent.parent / (
    "extensions/extension/src/main/java/app/schweizerle/extension/beeper"
)
FIELD = re.compile(r"static final String (\w+)\s*=\s*", re.S)
TOKEN = re.compile(r'\s*(?:"""\n(.*?)"""|"((?:[^"\\]|\\.)*)"|([A-Z]\w*(?:\.\w+)?)|(\+)|(//[^\n]*))', re.S)
WINDOW = (360, 780)
DECORS = tuple("DecorShaders." + name for name in ("SNOW", "EMBER", "MEADOW", "REEF", "ASTRAL", "NEON", "PAPER", "FELT"))
SCENES = ("Scenes.NORD", "Scenes.INK", "Scenes.RAIN", "Opal.SOURCE", "Landscape.SOURCE", "AvatarBackdrop.PHOTO")


def constants() -> dict[str, list[tuple[str, str]]]:
    """Every string constant as a list of (kind, value) pieces, keyed by Class.NAME."""
    found: dict[str, list[tuple[str, str]]] = {}
    for path in JAVA.glob("*.java"):
        code = path.read_text(encoding="utf-8")
        for field in FIELD.finditer(code):
            pieces, at = [], field.end()
            while match := TOKEN.match(code, at):
                block, text, name, _, _ = match.groups()
                if block is not None:
                    pieces.append(("text", textwrap.dedent(block)))
                elif text is not None:
                    pieces.append(("text", text.encode().decode("unicode_escape")))
                elif name is not None:
                    pieces.append(("name", name if "." in name else f"{path.stem}.{name}"))
                at = match.end()
            found[f"{path.stem}.{field[1]}"] = pieces
    return found


def source(name: str, table: dict[str, list[tuple[str, str]]]) -> str:
    return "".join(value if kind == "text" else source(value, table) for kind, value in table[name])


def chat(name: str, table: dict[str, list[tuple[str, str]]]) -> str:
    """The same combination as ChatMotion.wrap."""
    return source(name, table).replace(" main(", " wallpaper(") + "\n" + source("ChatMotion.PASS", table) + source("ChatMotion.MAIN", table)


def program(name: str, table: dict[str, list[tuple[str, str]]]) -> str:
    """Decors are drawn as they are, scenes with the motion around them."""
    return source(name, table) if name in DECORS else chat(name, table)


def rgb(value: int) -> list[float]:
    return [(value >> shift & 255) / 255 for shift in (16, 8, 0)]


def portrait(size: int = 96) -> skia.Shader:
    """A drawn stand-in for a profile picture, soft like the one in the app."""
    surface = skia.Surface(size, size)
    canvas = surface.getCanvas()
    canvas.clear(0xFF2B4A6B)
    for x, y, r, color in ((30, 34, 34, 0xFFE98A54), (70, 26, 26, 0xFF6FB7C9), (58, 78, 36, 0xFF7A3E63), (14, 82, 20, 0xFFF3C98B)):
        canvas.drawCircle(x, y, r, skia.Paint(Color=color, AntiAlias=True, MaskFilter=skia.MaskFilter.MakeBlur(skia.kNormal_BlurStyle, 7)))
    return surface.makeImageSnapshot().makeShader(skia.TileMode.kClamp, skia.TileMode.kClamp, skia.SamplingOptions(skia.FilterMode.kLinear))


def fibres(size: int = 192) -> skia.Shader:
    """A height map of tangled fibres, like InboxFinish.fibres."""
    draw = random.Random(912)
    surface = skia.Surface(size, size)
    canvas = surface.getCanvas()
    canvas.clear(0xFF808080)
    for _ in range(7000):
        x, y, turn, length = draw.random() * size, draw.random() * size, draw.random() * math.tau, 1 + 5 * draw.random()
        color = (int(draw.random() * 69) << 24) | (0xFFFFFF if draw.random() < 0.5 else 0)
        brush = skia.Paint(Color=color, AntiAlias=True, StrokeWidth=0.5 + draw.random(), Style=skia.Paint.kStroke_Style)
        for dx in (-size, 0, size):
            for dy in (-size, 0, size):
                canvas.drawLine(x + dx, y + dy, x + dx + length * math.cos(turn), y + dy + length * math.sin(turn), brush)
    half = skia.Matrix().setScale(0.5, 0.5)
    return surface.makeImageSnapshot().makeShader(skia.TileMode.kRepeat, skia.TileMode.kRepeat, skia.SamplingOptions(skia.FilterMode.kLinear), half)


def defaults(dark: bool, size: tuple[int, int]) -> dict[str, object]:
    width, height = size
    return {
        "uSize": [width, height], "uPlace": [88.0, height - 64.0, 0.9, 0.0 if dark else 1.0], "uMode": [0.65, 0.65],
        "uTone": rgb(0xA6D9FC if dark else 0x36688C), "uEcho": rgb(0xC3A6FC if dark else 0x6A4C96), "uTile": fibres(),
        "iResolution": [width, height], "uWindow": [width, height], "iTime": 0.0, "uPhase": 0.9, "uClock": 0.9,
        "uLight": 0.85, "uStrength": 0.85, "uDay": 0.0 if dark else 1.0, "uBase": rgb(0x17131A if dark else 0xFBF4F7),
        "uWarm": rgb(0x62E6C0), "uCool": rgb(0x9B7BFF), "uAvatarSize": [96.0, 96.0], "uFade": 1.0, "uSaturation": 1.3,
        "uBrightness": 0.62, "uDrift": 1.0, "uBlur": 1.0, "uGrain": 0.5, "uNorth": 1.0, 
        "uIris": [75.0, 60.0, 1.0, 1.0], "uRingA": [0.0] * 4, "uRingB": [0.0] * 4, "uDensity": 1.0, "uSky": rgb(0x6FCBFF), "uGlow": rgb(0xFFD873), "uOrb": [0.7, 0.33],
    }


def shader(code: str, values: dict[str, object]) -> skia.Shader:
    effect = skia.RuntimeEffect.MakeForShader(code)
    builder = skia.RuntimeShaderBuilder(effect)
    for uniform in effect.uniforms():
        value = values.get(uniform.name, 0.0)
        length = {"kFloat": 1, "kFloat2": 2, "kFloat3": 3, "kFloat4": 4}[uniform.type.name]
        numbers = [float(v) for v in value] if isinstance(value, (list, tuple)) else [float(value)] * length
        builder.setUniform(uniform.name, numbers if length > 1 else numbers[0])
    for child in effect.children():
        builder.setChild(child.name, values.get(child.name) or portrait())
    return builder.makeShader()


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("out", nargs="?")
    parser.add_argument("scene", nargs="?")
    parser.add_argument("light", nargs="?", choices=("night", "day"), default="night")
    parser.add_argument("--set", action="append", default=[], metavar="NAME=NUMBERS")
    parser.add_argument("--check", action="store_true")
    options = parser.parse_args()
    table = constants()
    if options.check:
        for name in SCENES + DECORS:
            skia.RuntimeEffect.MakeForShader(program(name, table))
            print("compiled", name)
        return 0
    values = defaults(options.light == "night", WINDOW)
    for item in options.set:
        key, numbers = item.split("=", 1)
        parsed = [float(n) for n in numbers.split(",")]
        values[key] = parsed if len(parsed) > 1 else parsed[0]
    surface = skia.Surface(*WINDOW)
    if options.scene in DECORS:
        surface.getCanvas().clear(skia.Color4f(*values["uBase"], 1.0))
    surface.getCanvas().drawPaint(skia.Paint(Shader=shader(program(options.scene, table), values)))
    surface.makeImageSnapshot().save(options.out, skia.kPNG)
    return 0


if __name__ == "__main__":
    sys.exit(main())
