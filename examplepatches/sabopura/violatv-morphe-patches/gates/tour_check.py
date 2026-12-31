"""The tour's verdicts (gates/tour.py): what is wrong on one screen, found from what the device shows.

Everything here works on text the tour read from the device, so the tests can give it made-up screens:
  * uiautomator's dump (every node the viewer can see: Twitch's views, Compose, React Native),
  * the window's view hierarchy from Android's view server (each View's real class, its place and size,
    its text, text size, padding and ellipsis; emulators only: it needs ro.debuggable),
  * logcat, and frames of a screen recording.

A problem is {"kind", "screen", "target", "detail"}; its signature, "kind screen target", is what the list of
known failures (gates/tour_known.txt) matches. A signature never holds what changes from run to run (the
stream's name, the uptime): those go in the detail.
"""
import fnmatch
import json
import re

VIOLATV_CLASS = "io.github.sabopura.violatv."
VIOLATV_ID = "id/violatv_"
# Views under these scroll or page: being partly off the screen is how they work.
SCROLLERS = ("ScrollView", "RecyclerView", "ListView", "GridView", "ViewPager", "NestedScroll")
# A number cut short is never Twitch's design: an uptime, a count, a price ("2:52:…", 2026-11-30).
NUMBER = re.compile(r"[\d\s:.,KkMm万億+%/\-]*\d[\d\s:.,KkMm万億+%/\-]*")
# A tap target is hard to hit when its area is under a 40 dp square (Material asks for 48; 40 leaves room for a
# row of player tools) or a side is under 28 dp (a long thin strip): a full-width box 39 dp high is easy to hit.
MIN_TAP_DP = 40
MIN_SIDE_DP = 28
# ViolaTV's own screens (its settings, screens named "violatv.*") ask Material's 48 dp of both sides of what is
# tapped: their rows are full width, so what misses it is a short row (the checks under a switch were 43 dp, QA 1.1.0
# DESIGN-3) or a small word to tap. A pixel of room for the rounding of dp to pixels.
OWN_TAP_DP = 48
# Room the width estimate leaves: fonts differ a little in kerning from the device's text layout.
SLACK = 1.03


def problem(kind, screen, target, detail=""):
    return {"kind": kind, "screen": screen, "target": target, "detail": detail}


def signature(p):
    return f"{p['kind']} {p['screen']} {p['target']}"


# region uiautomator


def ui_nodes(xml):
    """The nodes of a uiautomator dump: text, desc, id (the name after "id/"), class, bounds, clickable,
    checkable, checked. Bounds are (left, top, right, bottom)."""
    import xml.etree.ElementTree as ElementTree
    start = xml.find("<?xml")
    if start < 0:
        start = xml.find("<hierarchy")
    if start < 0:
        return []
    try:
        root = ElementTree.fromstring(xml[start:xml.rindex(">") + 1])
    except ElementTree.ParseError:
        return []
    nodes = []
    for n in root.iter("node"):
        numbers = [int(v) for v in re.findall(r"-?\d+", n.get("bounds") or "")]
        rid = n.get("resource-id") or ""
        name = rid.split(":id/")[-1] if ":id/" in rid else ""
        # React Native channel cards have no Android resource prefix. Only map their actual images.
        if n.get("class") == "android.widget.ImageView":
            if re.fullmatch(r"category-video-card-[0-9]+-thumbnail", rid):
                name = "vod_thumbnail"
            elif re.fullmatch(r"category-clip-thumbnail-[A-Za-z0-9_-]+", rid):
                name = "clip_thumbnail"
        nodes.append({
            "text": n.get("text") or "", "desc": n.get("content-desc") or "",
            "id": name, "class": n.get("class") or "", "testId": rid if ":id/" not in rid else "",
            "package": n.get("package") or "",
            "bounds": tuple(numbers) if len(numbers) == 4 else (0, 0, 0, 0),
            "clickable": n.get("clickable") == "true", "checkable": n.get("checkable") == "true",
            "checked": n.get("checked") == "true", "selected": n.get("selected") == "true",
        })
    return nodes


def area(bounds):
    left, top, right, bottom = bounds
    return max(0, right - left) * max(0, bottom - top)


# endregion

# region The view server's dump


def _take(text, start, units):
    """The index after [units] UTF-16 code units of [text] from [start]: the view server counts a value's
    length as Java does, so an emoji counts two."""
    i = start
    while units > 0 and i < len(text):
        units -= 2 if ord(text[i]) > 0xFFFF else 1
        i += 1
    return i


def parse_views(dump):
    """The views of one window as the view server's DUMP gives them: one line per view, indented by its depth,
    "class@hash" and then properties written "name=length,value". Each view: class, depth, parent (index),
    children (indexes), props."""
    views, stack = [], []
    for line in dump.splitlines():
        body = line.lstrip(" ")
        if not body or body == "DONE." or "@" not in body.split(" ", 1)[0]:
            continue
        depth = len(line) - len(body)
        head, _, rest = body.partition(" ")
        props, i = {}, 0
        while i < len(rest):
            eq = rest.find("=", i)
            comma = rest.find(",", eq)
            if eq < 0 or comma < 0 or not rest[eq + 1:comma].isdigit():
                break
            end = _take(rest, comma + 1, int(rest[eq + 1:comma]))
            props[rest[i:eq]] = rest[comma + 1:end]
            i = end + 1
        while stack and views[stack[-1]]["depth"] >= depth:
            stack.pop()
        view = {"class": head.rsplit("@", 1)[0], "depth": depth, "parent": stack[-1] if stack else None,
                "children": [], "props": props}
        if stack:
            views[stack[-1]]["children"].append(len(views))
        stack.append(len(views))
        views.append(view)
    for index, view in enumerate(views):
        view["index"] = index
        _derive(views, view)
    return views


# A view scaled to this or less is not seen.
MIN_SCALE = 0.01


def _number(props, name, default=0.0):
    try:
        return float(props.get(name, default))
    except ValueError:
        return default


def _derive(views, view):
    p = view["props"]
    x, y = int(_number(p, "layout:getLocationOnScreen_x()")), int(_number(p, "layout:getLocationOnScreen_y()"))
    w, h = int(_number(p, "layout:getWidth()")), int(_number(p, "layout:getHeight()"))
    view["bounds"] = (x, y, x + w, y + h)
    view["id"] = p.get("mID", "NO_ID")
    parent = views[view["parent"]] if view["parent"] is not None else None
    # Scaled to almost nothing is hidden too: ViolaTV hides Twitch's player buttons so (scale 0.001), and the views read
    # their unscaled size (Q8-3).
    own_visible = (p.get("getVisibility()", "VISIBLE") == "VISIBLE" and _number(p, "drawing:getAlpha()", 1.0) > 0
                   and abs(_number(p, "drawing:getScaleX()", 1.0)) > MIN_SCALE and abs(_number(p, "drawing:getScaleY()", 1.0)) > MIN_SCALE)
    view["visible"] = own_visible and (parent is None or parent["visible"])
    view["violatv"] = (view["class"].startswith(VIOLATV_CLASS) or view["id"].startswith(VIOLATV_ID)
                       or bool(parent and parent["violatv"]))
    view["scrolled"] = bool(parent and (parent["scrolled"] or any(s in parent["class"] for s in SCROLLERS)))
    view["text"] = p.get("text:mText")
    view["textSize"] = _number(p, "text:getTextSize()")
    view["ellipsize"] = p.get("getEllipsize()") not in (None, "null")
    view["clickable"] = p.get("isClickable()") == "true"


def view_nodes(views):
    """The views shown, in the shape of uiautomator's nodes (text, desc, id, bounds...): what the tour reads when
    uiautomator can't read the screen (it waits for the screen to be still, which a stream with its chat flowing
    never is). React Native exposes some controls only by their testID in the view's tag."""
    nodes = []
    for view in views:
        if not view["visible"] or area(view["bounds"]) == 0:
            continue
        desc = view["props"].get("accessibility:getContentDescription()", "")
        nodes.append({"text": view["text"] or "", "desc": "" if desc == "null" else desc,
                      "id": view["id"].split("/", 1)[-1] if view["id"] != "NO_ID" else "", "class": view["class"],
                      "testId": view["props"].get("getTag()", ""),
                      "package": "", "bounds": view["bounds"], "clickable": view["clickable"], "checkable": False,
                      "checked": False})
    return nodes


def owned_window(views, violatv_window=False):
    """Marks every view as ViolaTV's when the window is one of ViolaTV's own screens (its settings)."""
    if violatv_window:
        for v in views:
            v["violatv"] = True
    return views


def short(cls):
    return cls.rsplit(".", 1)[-1]


def ident(views, view):
    """A name for a view that stays the same from run to run: its resource id, or the nearest ViolaTV class
    above it and its own class."""
    if view["id"] != "NO_ID":
        return view["id"].split("/", 1)[-1]
    owner, at = None, view
    while at is not None:
        if at["class"].startswith(VIOLATV_CLASS):
            owner = short(at["class"])
            break
        at = views[at["parent"]] if at["parent"] is not None else None
    own = short(view["class"])
    return own if owner in (None, own) else f"{owner}/{own}"


# endregion

# region Checks


# ViolaTV's views that show one line of what someone wrote (by ident's name): a long message ends in an ellipsis
# there by design, and a tap opens it whole. Cut down to its ellipsis, it is still a problem.
ONE_LINE_OF_A_MESSAGE = {"StreamerNotes$Bar$Card/TextView"}


def unlabeled_problems(views, screen):
    """ViolaTV's buttons a screen reader can't name (QA 1.1.0, R1b): shown, clickable, and with no text or description
    of their own or in any view they hold (from which Android names a button that has none of its own). Such a button
    is read as just "button". Twitch's own buttons are not looked at, nor a box to type in: an empty one is named by
    its hint, which the view server doesn't give (every box of ViolaTV's has one)."""
    def said(view):
        desc = view["props"].get("accessibility:getContentDescription()", "")
        if (view["text"] or "").strip() or desc.strip() not in ("", "null"):
            return True
        return any(said(views[child]) for child in view["children"] if views[child]["visible"])

    return [problem("unlabeled", screen, ident(views, view), f"{view['class']} {view['bounds']}")
            for view in views
            if view["violatv"] and view["visible"] and view["clickable"] and area(view["bounds"]) > 0
            and not view["class"].endswith("EditText") and not said(view)]


def _behind_player(views, label):
    """The landing page stays VISIBLE behind full-screen playback. Its pixels can be video, even dots."""
    page = label
    while page["parent"] is not None and page["id"] != "id/viewer_landing_layout":
        page = views[page["parent"]]
    if page["id"] != "id/viewer_landing_layout":
        return False
    for layer in views:
        # On React playback the TextureView is translucent, but its fullscreen host is opaque.
        if layer["id"] not in ("id/theatre_root_container", "id/player_wrapper", "id/fullscreen_layout") or layer["props"].get("drawing:isOpaque()") != "true":
            continue
        while layer["parent"] is not None and layer["visible"] and inside(label["bounds"], layer["bounds"], 0):
            # The reported sizes ignore a running scale animation. Be conservative during transitions.
            if any(_number(layer["props"], "drawing:" + prop, 1) != 1
                   for prop in ("getAlpha()", "getTransitionAlpha()", "getScaleX()", "getScaleY()")):
                break
            if layer["parent"] == page["parent"]:
                if (layer["id"] == "id/fullscreen_layout" and layer["index"] > page["index"]
                        and _number(layer["props"], "drawing:getZ()") >= _number(page["props"], "drawing:getZ()")):
                    return True
                break
            layer = views[layer["parent"]]
    return False


def layout_problems(views, screen, density, measure, nodes=(), image=None):
    """What is wrong with ViolaTV's views on [screen]: off the screen, zero sized while shown, text cut short,
    two of them on top of each other, a button too small to hit. Text cut short is looked for on ViolaTV's views
    and on every view for numbers (Twitch never means to cut an uptime or a count). A text that ends in an ellipsis
    is cut when [image] (the screenshot taken with the views, RGB) shows the ellipsis drawn; without an image, and
    for text clipped with no ellipsis, [measure](text, px), the width text needs in pixels, decides. Twitch's own
    texts aren't measured: a chat line's text holds the names of the emotes drawn as pictures (2026-12-01).
    [nodes] (uiautomator's) give the text an empty box shows (its hint)."""
    problems = []
    if not views:
        return problems
    root = views[0]["bounds"]
    hints = {n["bounds"]: n["text"] for n in nodes if n["text"]}
    leaves = []
    for view in views:
        if not view["visible"]:
            continue
        left, top, right, bottom = view["bounds"]
        name = ident(views, view)
        text = view["text"] or (hints.get(view["bounds"]) if view["text"] == "" else None)
        leaf = not view["children"]
        if view["violatv"] and leaf and (right == left or bottom == top) and (text or view["class"].startswith(VIOLATV_CLASS)):
            problems.append(problem("zero", screen, name, f"{view['class']} {view['bounds']}"))
            continue
        if right == left or bottom == top:
            continue
        if view["violatv"] and not view["scrolled"] and not inside(view["bounds"], root):
            problems.append(problem("offscreen", screen, name, f"{view['bounds']} outside {root}"))
        if text and view["textSize"] > 0 and view["ellipsize"] and image is not None and not text.rstrip().endswith(("…", "...")):
            shown = ellipsis_drawn(image, view) if (view["violatv"] or NUMBER.fullmatch(text.strip()) or len(text.strip()) > 5) else None
            if shown is not None and _behind_player(views, view):
                shown = None
            meant = shown is not None and shown > 2 and name in ONE_LINE_OF_A_MESSAGE and not NUMBER.fullmatch(text.strip())
            if shown is not None and not meant and (view["violatv"] or NUMBER.fullmatch(text.strip())):
                problems.append(problem("cut", screen, name, f"{text[:60]!r} is drawn ending in an ellipsis"))
            elif shown is not None and shown <= 2:
                # Any text cut down to its ellipsis says nothing: Twitch shortens its titles, never to nothing.
                problems.append(problem("cut", screen, name, f"{text[:60]!r} is drawn as {shown} mark(s) and an ellipsis"))
        elif text and view["textSize"] > 0 and (view["violatv"] or NUMBER.fullmatch(text.strip())):
            if not (view["ellipsize"] and image is not None):
                cut = cut_short(view, text, measure)
                if cut:
                    problems.append(problem("cut", screen, name, f"{text[:60]!r}: needs {cut[0]}px, has {cut[1]}px"))
        dp = density / 160.0
        side = min(right - left, bottom - top)
        if screen.startswith("violatv."):
            small = side < OWN_TAP_DP * dp - 1
        else:
            small = side < MIN_SIDE_DP * dp or (right - left) * (bottom - top) < (MIN_TAP_DP * dp) ** 2
        if view["violatv"] and view["clickable"] and small:
            problems.append(problem("small", screen, name, f"{right - left}x{bottom - top}px at density {density}"))
        if view["violatv"] and leaf and (text or view["clickable"] or view["class"].startswith(VIOLATV_CLASS)):
            leaves.append((view, name))
    for i, (a, a_name) in enumerate(leaves):
        for b, b_name in leaves[i + 1:]:
            # A list's rows pass under a bar that stays put: that is scrolling, not two views on top of each other.
            if a["scrolled"] != b["scrolled"]:
                continue
            if overlap(a["bounds"], b["bounds"]) > 4:
                problems.append(problem("overlap", screen, "+".join(sorted((a_name, b_name))), f"{a['bounds']} and {b['bounds']}"))
    return dedupe(problems)


def video_problems(views, screen, image):
    """A video drawn smaller than the view it plays in: the view (a TextureView) is laid out right, but the picture
    sits in its top-left corner and the rest stays black (2026-12-01: a stream turned to landscape). Seen in the
    screenshot: the view black all down its right and all along its bottom, while its top-left part shows the picture.
    A stream that shows a dark scene is black in a corner, not along both edges (space with the streamer's camera at
    the right, 2026-12-03)."""
    import numpy
    problems = []
    if image is None:
        return problems
    for view in views:
        if not view["visible"] or not view["class"].endswith(("TextureView", "SurfaceView")):
            continue
        left, top, right, bottom = view["bounds"]
        width, height = right - left, bottom - top
        if width < 200 or height < 120:
            continue
        part = image[max(0, top):bottom, max(0, left):right]
        dark = part.max(axis=2) < 20
        right = dark[:, int(width * 0.65):]
        below = dark[int(height * 0.65):, :]
        start = dark[:int(height * 0.35), :int(width * 0.35)]
        if right.size and below.size and start.size and float(numpy.mean(right)) > 0.95 and float(numpy.mean(below)) > 0.95 \
                and float(numpy.mean(start)) < 0.5:
            problems.append(problem("video", screen, short(view["class"]), f"the picture fills only part of {view['bounds']}"))
    return problems


# Twitch's purple and the shades of it its screens use (twitch_purple_9, 8, 10, 11 and 7): with Nocturne on, none of
# them should fill a part of Twitch's screens.
TWITCH_PURPLES = ((0x91, 0x47, 0xFF), (0x77, 0x2C, 0xE8), (0xA9, 0x70, 0xFF), (0xBF, 0x94, 0xFF), (0x5C, 0x16, 0xC5))
# A pixel is the colour within this much in each channel: Twitch paints its parts flat, so a button, an underline or
# the inside of a letter is the colour itself, while a picture's gradient only passes near it (Twitch's logo on the
# signed-out sheet: 2,300 pixels within 8, 6 within 2, 2026-12-01). Nocturne's accents are far from it.
PURPLE_NEAR = 2
# A purple part is this many pixels of the colour or more, its pixels joined across gaps this wide: a word in a
# label, a tab's underline, a button (an edge's or a picture's stray pixels are not).
PURPLE_PIXELS = 120
PURPLE_JOIN = 9
# A picture (a stream's or a video's thumbnail, an avatar, a category's box art, an illustration such as Twitch's
# logo on an empty page) is a view of an image this big each way or bigger, or a video: what it shows is not
# Twitch's colours but what the picture holds.
PICTURE_DP = 64


def purple_problems(views, screen, image, density):
    """The parts of a Twitch screen drawn in Twitch's purple while Nocturne is on: a colour Nocturne left out
    (2026-12-01: a channel's Follow button, the bottom bar's tab, Browse's tab underline). Read from the
    screenshot, as Twitch paints with resources, drawables, Compose and React Native alike; the pictures and the
    video are left out (see PICTURE_DP). Each part is named by the view drawn under its middle."""
    import cv2
    import numpy
    if image is None:
        return []
    picture = PICTURE_DP * density / 160
    mask = numpy.zeros(image.shape[:2], numpy.uint8)
    pixels = image.astype(int)
    for color in TWITCH_PURPLES:
        mask |= (numpy.abs(pixels - numpy.array(color)).max(axis=2) <= PURPLE_NEAR).astype(numpy.uint8)
    for view in views:
        if not view["visible"]:
            continue
        cls = short(view["class"])
        left, top, right, bottom = view["bounds"]
        video = cls.endswith(("TextureView", "SurfaceView"))
        # Stream cards use a 40 dp profile photo. Its colour belongs to the streamer.
        parent = views[view["parent"]] if view["parent"] is not None else None
        avatar = (cls == "AppCompatImageView" and parent is not None
                  and parent["class"] == "tv.twitch.android.core.ui.kit.primitives.avatar.Avatar"
                  and view["bounds"] == parent["bounds"])
        if video or avatar or ("Image" in cls and right - left >= picture and bottom - top >= picture):
            mask[max(0, top):max(0, bottom), max(0, left):max(0, right)] = 0
    joined = cv2.morphologyEx(mask, cv2.MORPH_CLOSE, numpy.ones((PURPLE_JOIN, PURPLE_JOIN), numpy.uint8))
    count, _, stats, _ = cv2.connectedComponentsWithStats(joined, 8)
    problems = []
    for i in range(1, count):
        x, y, w, h = (int(v) for v in stats[i][:4])
        found = int(mask[y:y + h, x:x + w].sum())
        if found < PURPLE_PIXELS:
            continue
        middle = (x + w // 2, y + h // 2)
        under = [v for v in views if v["visible"] and inside((*middle, *middle), v["bounds"], 0)]
        target = ident(views, max(under, key=lambda v: v["depth"])) if under else "screen"
        problems.append(problem("purple", screen, target, f"{found} pixels of Twitch's purple in {(x, y, x + w, y + h)}"))
    return dedupe(problems)


def sheet_seam_problems(screen, image):
    """A full-width horizontal colour jump across a modal sheet's background margins (2026-12-04, Q19-2: Stream Tint's
    under-video glow cut sharply across Player Options at videoBottom). Looks along both side margins (outside rows'
    text and controls) in the middle 15%-85% of the sheet: a real background seam jumps by >= 16 RGB across 6 px on
    both margins at the same row while the 24 px immediately above is flat."""
    import numpy
    if image is None or image.shape[0] < 200 or image.shape[1] < 80:
        return []
    h, w = image.shape[:2]
    left = image[:, 4:18].mean(axis=1).astype(float)
    right = image[:, w - 18:w - 4].mean(axis=1).astype(float)
    start, end = int(h * 0.15), int(h * 0.85)
    for y in range(max(30, start), min(h - 30, end)):
        l_jump = float(numpy.abs(left[y + 3] - left[y - 3]).max())
        r_jump = float(numpy.abs(right[y + 3] - right[y - 3]).max())
        if l_jump < 16 or r_jump < 16:
            continue
        l_above = float(numpy.ptp(left[y - 26:y - 4], axis=0).max())
        r_above = float(numpy.ptp(right[y - 26:y - 4], axis=0).max())
        if l_above > 6 or r_above > 6:
            continue
        # The shifted colour must persist across a band below the jump (not a thin 1-4 px section divider).
        l_below = float(numpy.abs(left[y + 4:y + 26].mean(axis=0) - left[y - 26:y - 4].mean(axis=0)).max())
        r_below = float(numpy.abs(right[y + 4:y + 26].mean(axis=0) - right[y - 26:y - 4].mean(axis=0)).max())
        if l_below >= 12 and r_below >= 12:
            return [problem("seam", screen, "sheet", f"background jumps at y={y} (left {l_jump:.0f}, right {r_jump:.0f})")]
    return []


CLEAR_STAGE_DESCS = {"More player tools", "ほかのプレイヤーの操作"}


def clear_stage_missing_problem(nodes, views, screen, on):
    """After closing the chat keyboard, Clear Stage's buttons must come back when the feature is on (2026-12-04, Q19-1)."""
    if "interface.clear_stage" not in on:
        return []
    if any(v["visible"] and area(v["bounds"]) > 0 and v["class"].endswith("ClearStage$Stage") for v in views):
        return []
    if any(n.get("desc") in CLEAR_STAGE_DESCS and area(n["bounds"]) > 0 for n in nodes):
        return []
    return [problem("missing", screen, "ClearStage", "Clear Stage buttons did not return after closing the keyboard")]


def inside(bounds, outer, slack=1):
    return (bounds[0] >= outer[0] - slack and bounds[1] >= outer[1] - slack
            and bounds[2] <= outer[2] + slack and bounds[3] <= outer[3] + slack)


def overlap(a, b):
    width = min(a[2], b[2]) - max(a[0], b[0])
    height = min(a[3], b[3]) - max(a[1], b[1])
    return width * height if width > 2 and height > 2 else 0


def text_color(view):
    """The view's text colour as (r, g, b), from the view server's signed ARGB number; None if it has none."""
    try:
        value = int(view["props"]["text:mCurTextColor"]) & 0xFFFFFFFF
    except (KeyError, ValueError):
        return None
    return (value >> 16) & 0xFF, (value >> 8) & 0xFF, value & 0xFF


def ellipsis_drawn(image, view):
    """How many marks of [view]'s text the screenshot [image] (H x W x 3, RGB) shows before an ellipsis at its end,
    or None when there is no ellipsis: the last three marks in the text's colour are three dots of one size, side
    by side on the baseline. Read from the pixels because nothing outside the app says whether Android cut a text:
    the width it needs depends on the font and on pictures beside the text (Twitch's red dot before the uptime),
    which the view server doesn't give."""
    import cv2
    import numpy
    color = text_color(view)
    left, top, right, bottom = view["bounds"]
    if color is None or right <= left or bottom <= top:
        return None
    part = image[max(0, top):bottom, max(0, left):right].astype(int)
    if part.size == 0:
        return None
    close = (numpy.abs(part - numpy.array(color)).max(axis=2) < 70).astype(numpy.uint8)
    count, _, stats, _ = cv2.connectedComponentsWithStats(close, 8)
    marks = sorted((tuple(int(v) for v in stats[i][:4]) for i in range(1, count) if stats[i][4] >= 2), key=lambda m: m[0])
    if len(marks) < 3:
        return None
    size = view["textSize"] or (bottom - top)
    dots, glyphs = marks[-3:], marks[:-3]
    # The baseline: where the other marks stand, or with none (all of the text cut) the dots' own.
    baseline = max(y + h for _, y, _, h in (glyphs or dots))
    for x, y, w, h in dots:
        if w > 0.25 * size or h > 0.25 * size or abs(w - h) > max(2, 0.5 * max(w, h)) or abs(y + h - baseline) > max(3, 0.1 * size):
            return None
    centers = [x + w / 2.0 for x, _, w, _ in dots]
    gaps = [centers[1] - centers[0], centers[2] - centers[1]]
    if 0 < min(gaps) and max(gaps) <= 1.5 * min(gaps) + 1 and max(gaps) < 0.6 * size:
        return len(glyphs)
    return None


def cut_short(view, text, measure):
    """(needed, available) in pixels when [text] can't fit [view] on one line, else None. Only a box with room
    for a single line is judged: wrapped text is not cut."""
    p = view["props"]
    left, top, right, bottom = view["bounds"]
    room = right - left - _number(p, "padding:mPaddingLeft") - _number(p, "padding:mPaddingRight")
    height = bottom - top - _number(p, "padding:mPaddingTop") - _number(p, "padding:mPaddingBottom")
    if height >= 2 * view["textSize"] * 1.15 or "\n" in text:
        return None
    needed = measure(text, view["textSize"])
    return (round(needed), round(room)) if needed > room * SLACK + 2 else None


def dedupe(problems):
    seen, out = set(), []
    for p in problems:
        if signature(p) not in seen:
            seen.add(signature(p))
            out.append(p)
    return out


def hidden_problems(nodes, screen, on, checked, table, strings):
    """What a hiding feature that is on still lets show on [screen]: a node whose id or testID
    matches the rule, or whose whole text or description matches one of its texts. [on] and [checked] are the feature
    ids and check keys that are on; [strings] turns a Twitch string's name into its texts (English and
    Japanese), with %d and %s as wildcards."""
    problems = []
    for feature, entry in table.items():
        if feature not in on:
            continue
        for rule in entry.get("rules", []):
            if rule.get("when") and rule["when"] not in checked:
                continue
            if not any(fnmatch.fnmatch(screen, pattern) for pattern in rule.get("screens", ["*"])):
                continue
            texts = [t for name in rule.get("strings", []) for t in strings.get(name, [])] + rule.get("texts", [])
            matchers = [re.compile(text_pattern(t), re.I) for t in texts]
            for node in nodes:
                if area(node["bounds"]) == 0:
                    continue
                by_id = node["id"] in rule.get("ids", [])
                by_test_id = node.get("testId") in rule.get("testIds", [])
                by_text = any(m.fullmatch(s.strip()) for m in matchers for s in (node["text"], node["desc"]) if s.strip())
                if by_id or by_test_id or by_text:
                    shown = node["testId"] if by_test_id else node["text"] or node["desc"] or node["id"]
                    problems.append(problem("hidden", screen, f"{feature}/{rule['name']}", f"{shown[:60]!r} {node['bounds']}"))
                    break
    return problems


def text_pattern(text):
    """A Twitch string as a pattern: its placeholders (%d, %1$s) match anything."""
    parts = re.split(r"%(?:\d+\$)?[sd]", text)
    return ".+".join(re.escape(p) for p in parts)


def log_problems(log, screen, package):
    """What the log says went wrong while [screen] was open: the app crashed, froze (ANR), or a ViolaTV feature
    failed (self-repair stops it, which counts as a failure here)."""
    problems = []
    for line in log.splitlines():
        if "FATAL EXCEPTION" in line:
            problems.append(problem("log", screen, "crash", line.strip()[:200]))
        elif f"ANR in {package}" in line:
            problems.append(problem("log", screen, "anr", line.strip()[:200]))
        else:
            match = re.search(r" E ViolaTV\s*: ([a-z]+\.[a-z0-9_]+) failed", line)
            if match:
                problems.append(problem("log", screen, f"failed:{match.group(1)}", line.strip()[:200]))
    return dedupe(problems)


def features_on(nodes, titles):
    """The settings ViolaTV's pages show on: {key: on} for each checkable row whose title is a feature's or a
    check's. [titles] maps a title (English or Japanese) to its key."""
    found = {}
    for index, node in enumerate(nodes):
        if not node["checkable"]:
            continue
        # The row's own label, else the texts drawn inside it (ViolaTV's rows: a switch row holding its title).
        inner = [n["text"] for n in nodes[index + 1:] if n["text"] and inside(n["bounds"], node["bounds"], 0)]
        key = next((titles[c] for label in [node["text"], node["desc"]] + inner for c in title_candidates(label)
                    if c in titles), None)
        if key:
            found[key] = node["checked"]
    return found


def title_candidates(label):
    """What a row's label may hold as its title: all of it, its first line, or what comes before a comma (a row's
    description reads "title, on"). The whole first line comes first: some titles have a comma of their own
    ("Emote, badge and GIF size"), and were not read before 2026-12-01."""
    line = (label or "").split("\n")[0].strip()
    return [c for c in dict.fromkeys([(label or "").strip(), line, line.split(",")[0].strip()]) if c]


# endregion

# region Frames


# Each picture's brightness is its brightest channel. A bar is a pixel the bar covers that showed something (at
# least TELLS) and is darker than DARKER of it: the controls' own dim over the picture (2026-12-01: 216 to 122) never
# goes that far, the user's bar (about #121014 at 80%) does. Over a picture already dark, a bar can't be told apart.
TELLS = 60
DARKER = 0.35
# After DARKER of the frame before, a bar is still darker than AFTER of the frame after: the controls have dimmed the
# picture by then, and a picture that changed (a scene, text that scrolled) is no darker than itself.
AFTER = 0.6
# How long before and after a frame the pictures it is compared with are: the user's bar showed for ~80 ms.
AROUND_SECONDS = 0.1


def scroll_explains(ref, now, x, y, w, h):
    """Check whether the strip is part of a scrolling picture. Estimate the motion above and
    below the candidate independently, then check that it predicts the strip itself."""
    import cv2
    import numpy
    pad = max(1, round(now.shape[0] / 10))
    if y < pad or y + h + pad > now.shape[0]:
        return False

    def shift(top):
        start = max(0, top - 2 * pad)
        patch = now[top:top + pad, x:x + w]
        search = ref[start:top + 3 * pad, x:x + w]
        scores = cv2.matchTemplate(search, patch, cv2.TM_CCOEFF_NORMED)[:, 0]
        best = int(scores.argmax())
        # Adjacent rows can share a peak. A stationary match or a rival peak is ambiguous.
        rivals = scores[abs(numpy.arange(len(scores)) - best) > 1]
        runner_up = max(scores[top - start], rivals.max(initial=-1.0))
        if scores[best] < 0.85 or scores[best] - runner_up < 0.2:
            return 0
        return start + best - top

    dy = shift(y - pad)
    if not dy or dy != shift(y + h):
        return False
    # In bars(), even the faintest detected loss averages more than 5 brightness levels
    # (0.2 * 0.7 * TELLS * (1 - DARKER)). Only allow smaller coding differences here.
    predicted = ref[y + dy:y + dy + h, x:x + w]
    return numpy.abs(now[y:y + h, x:x + w] - predicted).mean() <= 5


def bars(before, now, after):
    """The bars in brightness [now] that neither [before] nor [after] shows (each an H x W array, the same part of
    three frames): at least 15% of the width, 0.6% to 6% of the height, darker than before across at least 70% of what
    it covers that showed something (a bar over a dark part of the picture is told by the rest of it). [(left, top,
    right, bottom)] in the part's pixels."""
    import cv2
    import numpy
    height, width = now.shape
    tells = before >= TELLS
    darker = tells & (now < DARKER * before) & (now < AFTER * after)
    # Join what the bar darkened across the dark parts of the picture under it.
    across = max(3, int(0.08 * width)) | 1
    joined = cv2.morphologyEx(darker.astype(numpy.uint8), cv2.MORPH_CLOSE, numpy.ones((5, across), numpy.uint8))
    count, _, stats, _ = cv2.connectedComponentsWithStats(joined, 8)
    found = []
    for i in range(1, count):
        x, y, w, h, _ = stats[i]
        if not (w >= 0.15 * width and 0.006 * height <= h <= 0.06 * height):
            continue
        told = int(tells[y:y + h, x:x + w].sum())
        if told >= 0.2 * w * h and darker[y:y + h, x:x + w].sum() >= 0.7 * told:
            if scroll_explains(before, now, x, y, w, h) or scroll_explains(after, now, x, y, w, h):
                continue
            found.append((int(x), int(y), int(x + w), int(y + h)))
    return found


def transient_bands(frames, region=None, fps=None):
    """Dark bars that show for a moment after a tap (2026-11-30, the user's recording: a bar ran up the player for
    five frames as the controls came): in a frame, darker than the picture both a moment before and a moment after
    (AROUND_SECONDS at [fps]; the next frames without it). A bar that stays (the stream's own, or the controls') and
    the controls' dim over the picture are not. [frames] are H x W x 3 arrays; [region] is (left, top, right, bottom).
    [(frame index, bounds)]."""
    if len(frames) < 3:
        return []
    left, top, right, bottom = region or (0, 0, frames[0].shape[1], frames[0].shape[0])
    light = [frame[top:bottom, left:right].max(axis=2).astype("float32") for frame in frames]
    around = max(1, round(AROUND_SECONDS * fps)) if fps else 1
    found = []
    for index in range(1, len(light) - 1):
        before, after = light[max(0, index - around)], light[min(len(light) - 1, index + around)]
        for x0, y0, x1, y1 in bars(before, light[index], after):
            found.append((index, (x0 + left, y0 + top, x1 + left, y1 + top)))
    return found


# endregion

# region Known failures


def read_known(text):
    """The known failures: one per line, "<finding id> <pattern>", with an optional "(sometimes)" at the end
    for one that needs what a stream happens to show; # starts a comment."""
    known = []
    for raw in text.splitlines():
        line = raw.split("#", 1)[0].strip()
        if not line:
            continue
        sometimes = line.endswith("(sometimes)")
        line = line[:-len("(sometimes)")].strip() if sometimes else line
        finding, _, pattern = line.partition(" ")
        known.append({"finding": finding, "pattern": pattern.strip(), "sometimes": sometimes})
    return known


def judge(problems, known, ran):
    """(new, stale): problems no known line matches, and known lines that matched nothing although the screen
    they name was visited ([ran], screen names), and that don't need a stream's luck."""
    signatures = [signature(p) for p in problems]
    new = [p for p, s in zip(problems, signatures) if not any(fnmatch.fnmatchcase(s, k["pattern"]) for k in known)]
    stale = []
    for k in known:
        if k["sometimes"] or any(fnmatch.fnmatchcase(s, k["pattern"]) for s in signatures):
            continue
        parts = k["pattern"].split(" ")
        screen = parts[1] if len(parts) > 1 else "*"
        if any(fnmatch.fnmatchcase(r, screen) for r in ran):
            stale.append(k)
    return new, stale


# endregion


def hide_kind(titles):
    """The registry's features that hide something, by title: an English title that starts with Hide, Cover or
    Don't show, or a Japanese one that says 隠す. [titles]: {id: (english, japanese)}."""
    return sorted(f for f, (en, ja) in titles.items() if re.match(r"(Hide|Cover|Don't show)\b", en) or "隠す" in ja)


def registry_titles(registry_kt):
    """{id: (english title, japanese title)} of every feature in Registry.kt."""
    found = re.finditer(r'id = "([^"]+)",\s*group = Group\.\w+,\s*title = Text\("((?:[^"\\]|\\.)*)", "((?:[^"\\]|\\.)*)"\)', registry_kt)
    return {m.group(1): (m.group(2), m.group(3)) for m in found}


def load_table(path):
    return json.loads(path.read_text(encoding="utf-8"))["features"]
