#!/usr/bin/env python3
"""Generate the end-of-limit and wrong-speed report icons."""

import argparse
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw, ImageFont

VALUES = tuple(range(10, 101, 10))
NAME_PREFIX = "mod_report_end_speed_"
SIZE = 240
SCALE = 4


def report_sign(value: int | str, font_path: Path, *, end_of_limit: bool) -> Image.Image:
    side = SIZE * SCALE
    image = Image.new("RGBA", (side, side))
    draw = ImageDraw.Draw(image)
    draw.ellipse((0, 0, side - 1, side - 1), fill="#06469f" if end_of_limit else "#e2231a")
    inset = round(side * (0.072 if end_of_limit else 0.105))
    face = (inset, inset, side - 1 - inset, side - 1 - inset)
    draw.ellipse(face, fill="white")

    if end_of_limit:
        face_mask = Image.new("L", image.size)
        ImageDraw.Draw(face_mask).ellipse(face, fill=255)
        stripes = Image.new("L", image.size)
        stroke = ImageDraw.Draw(stripes)
        for stripe in range(6):
            offset = round((stripe - 2.5) * side * 0.038)
            stroke.line((0, side + offset, side, offset), fill=255, width=round(side * 0.015))
        image.paste("black", mask=ImageChops.multiply(face_mask, stripes))

    font = ImageFont.truetype(str(font_path), round(side * 0.69))
    text = str(value)
    stroke_width = round(side * 0.011)
    left, top, right, bottom = font.getbbox(text, stroke_width=stroke_width)
    digits = Image.new("L", (right - left, bottom - top))
    ImageDraw.Draw(digits).text((-left, -top), text, font=font, fill=255, stroke_width=stroke_width)
    digits = digits.crop(digits.getbbox())
    width = round(side * {1: 0.25, 2: 0.50, 3: 0.66}[len(text)])
    height = round(side * 0.50)
    digits = digits.resize((width, height), Image.Resampling.LANCZOS)
    image.paste("black", ((side - width) // 2, (side - height) // 2,
                          (side + width) // 2, (side + height) // 2), digits)
    return image.resize((SIZE, SIZE), Image.Resampling.LANCZOS)


def main() -> None:
    repo = Path(__file__).resolve().parents[1]
    default = repo / "gw_src/assets/report_icons"
    if not default.is_dir():
        default = repo / "patches/src/main/resources/waze/res/drawable-nodpi"
    font = repo / "ae_clean/root/assets/gw_fonts/TGL_0-1451Eng.ttf"
    if not font.is_file():
        font = repo / "patches/src/main/resources/waze/assets/gw_fonts/TGL_0-1451Eng.ttf"
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--font", type=Path, default=font)
    parser.add_argument("--output-dir", type=Path, default=default)
    args = parser.parse_args()
    if not args.font.is_file():
        parser.error(f"Engschrift font not found: {args.font}. Pass its path with --font.")
    args.output_dir.mkdir(parents=True, exist_ok=True)
    for value in VALUES:
        report_sign(value, args.font, end_of_limit=True).save(args.output_dir / f"{NAME_PREFIX}{value}.png")
    report_sign("?", args.font, end_of_limit=True).save(args.output_dir / f"{NAME_PREFIX}unknown.png")
    report_sign("?", args.font, end_of_limit=False).save(args.output_dir / "mod_report_icon_wrong_speed.png")
    print(f"Generated {len(VALUES) + 2} report icons in {args.output_dir}")


if __name__ == "__main__":
    main()
