# compose.py — lays the before-and-after captures out as labeled comparison sheets.
import os
from PIL import Image, ImageDraw, ImageFont

S = os.environ.get("SHOTS", ".")  # the folder of captures, written into as well
BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
BOOK = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
GAP = 24
PAD = 18
BEFORE_HEAD = (226, 226, 230)
AFTER_HEAD = (214, 232, 250)
INK = (30, 30, 34)
SOFT = (80, 80, 90)


def font(path, size):
    return ImageFont.truetype(path, size)


def wrap(draw, text, f, width):
    words, lines, line = text.split(), [], ""
    for word in words:
        trial = (line + " " + word).strip()
        if draw.textlength(trial, font=f) <= width:
            line = trial
        else:
            lines.append(line)
            line = word
    if line:
        lines.append(line)
    return lines


def header(width, title, lines, before):
    probe = ImageDraw.Draw(Image.new("RGB", (10, 10)))
    tf, lf = font(BOLD, 30), font(BOOK, 22)
    body = []
    for text in lines:
        body += wrap(probe, text, lf, width - 2 * PAD)
    height = PAD + 38 + len(body) * 30 + PAD
    return tf, lf, body, height


def sheet(title, note, columns, out, rows=None, row_labels=None):
    """columns: list of (image, title, [lines], before). rows: list of lists for a grid.

    Returns where each capture was put, row by row, as (x, y, width, height), so a video sheet
    can lay its clips over the same layout (see compose_video.py)."""
    grid = rows or [columns]
    width = max(img.size[0] for col in grid for (img, *_ ) in col)
    heads = [header(width, *c[1:]) for c in grid[0]]
    head_h = max(h[3] for h in heads)
    # As wide as the longest row label, so none is cut off.
    label_f = font(BOLD, 30)
    label_w = (max(ImageDraw.Draw(Image.new("RGB", (10, 10))).textlength(t, font=label_f)
                   for t in row_labels) + GAP) if row_labels else 0
    label_w = int(label_w)
    cols = len(grid[0])
    row_h = max(img.size[1] for row in grid for (img, *_ ) in row)
    title_f, note_f = font(BOLD, 40), font(BOOK, 24)
    probe = ImageDraw.Draw(Image.new("RGB", (10, 10)))
    total_w = label_w + cols * width + (cols + 1) * GAP
    note_lines = wrap(probe, note, note_f, total_w - 2 * GAP)
    top = GAP + 52 + len(note_lines) * 32 + GAP
    total_h = top + head_h + len(grid) * (row_h + GAP) + GAP
    canvas = Image.new("RGB", (total_w, total_h), (255, 255, 255))
    d = ImageDraw.Draw(canvas)
    d.text((GAP, GAP), title, font=title_f, fill=INK)
    y = GAP + 52
    for line in note_lines:
        d.text((GAP, y), line, font=note_f, fill=SOFT)
        y += 32
    for c, (img, t, lines, before) in enumerate(grid[0]):
        x = label_w + GAP + c * (width + GAP)
        tf, lf, body, _ = heads[c]
        d.rounded_rectangle((x, top, x + width, top + head_h - 8), 14,
                            fill=BEFORE_HEAD if before else AFTER_HEAD)
        d.text((x + PAD, top + PAD), t, font=tf, fill=INK)
        yy = top + PAD + 38
        for line in body:
            d.text((x + PAD, yy), line, font=lf, fill=SOFT)
            yy += 30
    places = []
    for r, row in enumerate(grid):
        y = top + head_h + r * (row_h + GAP)
        if row_labels:
            d.text((GAP, y + row_h // 2 - 18), row_labels[r], font=font(BOLD, 30), fill=INK)
        for c, (img, *_rest) in enumerate(row):
            x = label_w + GAP + c * (width + GAP)
            canvas.paste(img, (x, y))
            d.rectangle((x - 1, y - 1, x + img.size[0], y + img.size[1]), outline=(200, 200, 205))
            places.append((x, y, img.size[0], img.size[1]))
    canvas.save(out)
    print(out, canvas.size)
    return places


def load(name, box=None, scale=1.0):
    img = Image.open(f"{S}/{name}.png").convert("RGB")
    if box:
        img = img.crop(box)
    if scale != 1.0:
        img = img.resize((round(img.size[0] * scale), round(img.size[1] * scale)), Image.LANCZOS)
    return img


if __name__ == "__main__":
    # The groups of the last set made, kept as examples: edit them for each new set.
    BAR = "Settings → General → Bar style"
    GLASS = "Settings → Style → Glass"

    # 1-4: the bar and the button.
    crop = (0, 1972 - 620, 1248, 1972)
    LABELS = "Settings → General → Show labels: Off"
    sheet("Floating bar and button: sizes, icons, and opacity",
          "Light mode, Glass style, Bar background: See-through, the button beside the bar with two "
          "extra actions (Random and Downloads). A bar showing labels keeps its own height so the "
          "labels never run into the icons, so the sizes are shown with labels off. The feed behind "
          "differs from shot to shot.",
          [
              (load("b_feed", crop, 0.6), "Before", ["v1.20.0-dev.2"], True),
              (load("a_def", crop, 0.6), "After: defaults",
               ["The extra actions' icons now match the bar's icons, and the glass follows the "
                "Glass opacity"], False),
              (load("a_nl_regular", crop, 0.6), "Labels off: Regular",
               [LABELS, f"{BAR} → Floating bar size: Regular", "Floating button size: Same as the bar"],
               False),
              (load("a_nl_smaller", crop, 0.6), "Bar: Smaller",
               [LABELS, f"{BAR} → Floating bar size: Smaller"], False),
              (load("a_nl_smallest", crop, 0.6), "Bar: Smallest",
               [LABELS, f"{BAR} → Floating bar size: Smallest"], False),
              (load("a_nl_fsmallest", crop, 0.6), "Button: Smallest",
               [LABELS, f"{BAR} → Floating bar size: Regular", "Floating button size: Smallest"],
               False),
              (load("a_oclear", crop, 0.6), "Opacity: Very clear",
               [f"{GLASS} → Glass opacity (light mode): Very clear"], False),
              (load("a_osolid", crop, 0.6), "Opacity: Nearly solid",
               [f"{GLASS} → Glass opacity (light mode): Nearly solid"], False),
          ], f"{S}/1-4_bar_and_button.png")

    # 11-13: the unfolded layout.
    sheet("Unfolded: the side bar, Settings on it, and the floating button",
          "Tablet mode at a Fold's unfolded size, light mode, Glass style, floating bar on.",
          [
              (load("b_tablet", None, 0.42), "Before", ["v1.20.0-dev.2: side bar runs the full "
                                                        "height, Settings always added"], True),
              (load("a_tablet", None, 0.42), "After: defaults",
               [f"{BAR} → Floating button in the side bar: On",
                "Settings → General → Navigation buttons → Settings (side bar only): Show",
                "The side bar is only as tall as its buttons"], False),
              (load("a_tablet_noset", None, 0.42), "Settings hidden",
               ["Settings → General → Navigation buttons → Settings (side bar only): Hide"], False),
              (load("a_tablet_norail", None, 0.42), "Button left in the feed",
               [f"{BAR} → Floating button in the side bar: Off"], False),
          ], f"{S}/11-13_unfolded.png")

    # 10: the band at the foot of a subreddit.
    crop = (0, 1560, 2076, 2152)
    sheet("Unfolded: a subreddit with a post beside it",
          "The foot of the screen. Before, the subreddit's pane stops short of the bottom and leaves "
          "a band under it.",
          [
              (load("b_band", crop, 0.42), "Before", ["v1.20.0-dev.2"], True),
              (load("a_band", crop, 0.42), "After", ["No setting: fixed"], False),
          ], f"{S}/10_band.png")

    # 20, 21, 23: the video controls.
    crop = (0, 1700, 1248, 1972)
    names = [("b_video_light", "b_video_dark", "Before", ["v1.20.0-dev.2"], True),
             ("a_video_none_no", "a_video_none_yes", "Buttons only (default)",
              [f"{GLASS} → What is glass → Viewer panes: Buttons only"], False),
             ("a_video_solid_no", "a_video_solid_yes", "Solid",
              [f"{GLASS} → What is glass → Viewer panes: Solid"], False),
             ("a_video_glass_no", "a_video_glass_yes", "Glass",
              [f"{GLASS} → What is glass → Viewer panes: Glass"], False),
             ("a_video_clear_no", "a_video_clear_yes", "Nearly clear",
              [f"{GLASS} → What is glass → Viewer panes: Nearly clear"], False)]
    light = [(load(a, crop, 0.55), t, l, b) for a, _, t, l, b in names]
    dark = [(load(d, crop, 0.55), t, l, b) for _, d, t, l, b in names]
    sheet("Video controls: rounded all round, even spacing, and light or dark",
          "The video viewer's controls. The top row is light mode and the bottom row dark mode; the "
          "scrubber follows the mode too.",
          light, f"{S}/20-23_video_controls.png", rows=[light, dark], row_labels=["Light", "Dark"])
