# /// script
# requires-python = ">=3.11"
# ///
"""Applies settings to a patched copy on a device, drives its main screens, and checks each for
crashes and freezes, keeping a screenshot of every screen it opens.

Usage:
  uv run test/device/settings_combos.py <package> <out dir> one [start] [count]
  uv run test/device/settings_combos.py <package> <out dir> random <count> <seed>

`one` sets each value of each setting on its own (from the settings as they are); `random` sets a
random mix of all of them, with light or dark mode, per run. The settings are written straight
into the signed-in account's own settings file through `run-as`, so the copy must be built with
"Enable Android debugging". That file is found on the device, by holding Sync's `ui_mode_new`,
so no account name is written here. The settings are put back as they were when the run ends.

Each run opens the feed, a thread with a video (r/interesting 1yjskok, a hippo), the video in the
viewer, and Settings, then reads the log for crashes, freezes, and any line of ours saying it
could not do something. A view type whose thread header is laid out differently does not open
the viewer from the same spot; the report says which screen was in front, so that is visible.

Add a setting to DOMAIN with its kind and the values worth trying. See docs/styles.md.
"""
import json
import os
import random
import re
import subprocess
import sys
import tempfile
import time
import xml.etree.ElementTree as ET

ADB = os.path.expanduser("~/Android/Sdk/platform-tools/adb")
B, STR, INT = "boolean", "string", "int"

DOMAIN = {
    "sync_up_style": (STR, ["stock", "glass", "expressive"]),
    **{f"sync_up_look_{k}": (B, [True, False]) for k in [
        "feed", "comments", "header", "settings", "media", "sheets", "dialogs", "writing",
        "edge", "frosted", "motion", "arrive", "press", "morphs", "waves", "tilt"]},
    "sync_up_look_comment_panes": (STR, ["thread", "comment"]),
    "sync_up_look_sheet_position": (STR, ["float", "bottom"]),
    "sync_up_menus_dropdowns": (B, [False, True]),
    "sync_up_look_media_panes": (STR, ["solid", "glass", "clear", "none"]),
    "sync_up_look_corners": (STR, ["square", "small", "medium", "large", "extra_large"]),
    "sync_up_look_opacity": (STR, ["light", "medium", "strong"]),
    "sync_up_look_dark_opacity": (STR, ["dimmest", "dim", "balanced", "bright"]),
    "sync_up_look_spacing": (STR, ["tight", "normal", "roomy"]),
    "sync_up_look_arrival": (STR, ["rise_scale", "rise", "scale", "fade"]),
    "sync_up_look_speed": (STR, ["slow", "normal", "fast"]),
    "sync_up_look_depth": (STR, ["subtle", "normal", "deep"]),
    "sync_up_look_wash_amount": (INT, [0, 15, 30, 55, 85, 100]),
    **{f"sync_up_expressive_{k}": (B, [True, False]) for k in [
        "locks", "colors", "app_bars", "bar", "fab", "fab_menu", "fab_menu_on_tap", "press", "votes", "sheets",
        "actions_editor", "dialogs", "settings", "view_list", "view_compact",
        "view_smaller_cards", "view_small_cards", "view_cards", "view_slides", "thread_post", "comments", "inbox", "writing",
        "loading", "type", "panes", "wide_items", "split_sort", "wavy", "viewer", "shapes", "stepped_replies", "joined_replies"]},
    "sync_up_expressive_toolbar": (STR, ["standard", "vibrant"]),
    "sync_up_expressive_fab_color": (STR, ["primary", "secondary", "tertiary"]),
    "sync_up_expressive_fab_size": (STR, ["standard", "medium"]),
    "sync_up_expressive_matching": (STR, ["all", "icons", "off"]),
    "sync_up_pill_colors": (STR, ["auto", "button", "theme"]),
    "sync_up_comment_bar_shape": (STR, ["pieces", "pill"]),
    "sync_up_comment_bar_direction": (STR, ["horizontal", "vertical"]),
    "sync_up_comment_bar_size": (STR, ["smaller", "regular", "larger"]),
    "sync_up_comment_bar_separators": (B, [False, True]),
    "sync_up_comment_bar_entrance": (STR, ["rise", "button"]),
    "sync_up_comment_bar_colors": (STR, ["auto", "button", "theme"]),
    "sync_up_bar_floating": (B, [True, False]),
    "sync_up_bar_glass": (STR, ["off", "clear", "frosted"]),
    "sync_up_bar_shape": (STR, ["pill", "rounded"]),
    "sync_up_bar_beside": (B, [True, False]),
    "sync_up_bar_button": (STR, ["beside", "joined", "above"]),
    "sync_up_bar_button_rail": (B, [True, False]),
    "sync_up_bar_button_rail_order": (STR, ["same", "reversed"]),
    "sync_up_panes_resize": (B, [True, False]),
    "sync_up_panes_rail_resize": (B, [True, False]),
    "sync_up_panes_handles_shown": (B, [True, False]),
    "sync_up_panes_locked": (B, [False, True]),
    "sync_up_panes_rail_locked": (B, [False, True]),
    "sync_up_icon_set": (STR, ["stock", "tabler", "lucide", "phosphor", "material", "mdi",
                               "heroicons", "fluent", "bootstrap", "iconoir"]),
    "sync_up_font": (STR, ["sync", "system", "roboto", "google_sans", "inter", "geist",
                           "figtree", "manrope", "plusjakartasans"]),
    "sync_up_font_everywhere": (B, [True, False]),
    "card_font_title": (STR, ["2", "11", "1", "253", "212", "231", "284", "302", "101"]),
    "card_font_description": (STR, ["9", "241", "201", "2"]),
    "ui_mode_new": (INT, [0, 1, 2, 3, 4, 5]),
    "image_colorful_background": (B, [True, False]),
    "comments_colored_preference": (B, [True, False]),
    "tablet_mode": (B, [False, False, True]),
    "sync_up_theme_glass_light_cards": (STR, ["", "#FFE0EC", "#B3E5FC"]),
    "sync_up_theme_glass_dark_highlight": (STR, ["", "#FF8A65", "#80CBC4"]),
}

VIDEO = "https://www.reddit.com/r/interesting/comments/1yjskok/"


def adb(*args):
    return subprocess.run([ADB, *args], capture_output=True, text=True)


def settings_file(package):
    """The signed-in account's settings: the file holding Sync's view type."""
    names = adb("shell", "run-as", package, "ls", "shared_prefs").stdout.split()
    for name in names:
        if not name.endswith(".xml") or name.endswith("_preferences.xml"):
            continue
        text = adb("exec-out", "run-as", package, "cat", f"shared_prefs/{name}").stdout
        if 'name="ui_mode_new"' in text:
            return f"shared_prefs/{name}"
    raise SystemExit("no account settings found: is a copy signed in, with Android debugging?")


def write(package, path, xml):
    with tempfile.NamedTemporaryFile("w", suffix=".xml", delete=False) as out:
        out.write(xml)
    adb("push", out.name, "/data/local/tmp/combo_prefs.xml")
    adb("shell", "chmod", "644", "/data/local/tmp/combo_prefs.xml")
    adb("shell", "run-as", package, "cp", "/data/local/tmp/combo_prefs.xml", path)
    adb("shell", "rm", "/data/local/tmp/combo_prefs.xml")
    os.unlink(out.name)


def apply(base, chosen):
    """The settings file with each chosen value written over it, as the kind Sync reads."""
    root = ET.fromstring(base)
    for key, value in chosen.items():
        kind = DOMAIN[key][0]
        for el in list(root):
            if el.get("name") == key:
                root.remove(el)
        if kind == STR and value == "":
            continue
        el = ET.SubElement(root, kind)
        el.set("name", key)
        if kind == STR:
            el.text = value
        else:
            el.set("value", str(value).lower())
    return ("<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n"
            + ET.tostring(root, encoding="unicode"))


def front():
    out = adb("shell", "dumpsys", "activity", "activities").stdout
    m = re.search(r"topResumedActivity=.*?/(\S+)", out)
    return m.group(1).split(".")[-1] if m else "?"


def shot(path):
    data = subprocess.run([ADB, "exec-out", "screencap", "-p"], capture_output=True).stdout
    open(path, "wb").write(data)


def problems(package):
    log = adb("logcat", "-d").stdout
    found = []
    for m in re.finditer(r"FATAL EXCEPTION.*?(?=\n\S{2}-\S{2} \S+\s+\d+\s+\d+ [VDIWEF] (?!AndroidRuntime))",
                         log, re.S):
        found.append(m.group(0)[:1500])
    for line in log.splitlines():
        if "ANR in " + package in line:
            found.append(line)
        # Arctic Shift answering 422 is the archive being busy, which says nothing about a build.
        if "morphe" in line and re.search(r"could not|Exception", line) and "422" not in line:
            found.append(line.strip()[:300])
    return found


def visit(package, name, out):
    seen = {}
    adb("shell", "am", "force-stop", package)
    time.sleep(1)
    adb("shell", "monkey", "-p", package, "-c", "android.intent.category.LAUNCHER", "1")
    time.sleep(9)
    seen["feed"] = front(); shot(f"{out}/{name}-feed.png")
    adb("shell", "input", "swipe", "600", "1500", "600", "700", "400"); time.sleep(2)
    adb("shell", "am", "start", "-a", "android.intent.action.VIEW", "-d", VIDEO, "-n",
        f"{package}/com.laurencedawson.reddit_sync.ui.activities.IntentActivity")
    time.sleep(11)
    seen["thread"] = front(); shot(f"{out}/{name}-thread.png")
    adb("shell", "input", "swipe", "600", "1600", "600", "800", "400"); time.sleep(2)
    shot(f"{out}/{name}-comments.png")
    adb("shell", "input", "swipe", "600", "800", "600", "1700", "300"); time.sleep(1)
    adb("shell", "input", "swipe", "600", "800", "600", "1700", "300"); time.sleep(2)
    adb("shell", "input", "tap", "624", "350"); time.sleep(7)
    seen["viewer"] = front(); shot(f"{out}/{name}-viewer.png")
    adb("shell", "input", "keyevent", "BACK"); time.sleep(2)
    adb("shell", "am", "start", "-n",
        f"{package}/com.laurencedawson.reddit_sync.ui.activities.PreferencesActivity")
    time.sleep(5)
    seen["settings"] = front(); shot(f"{out}/{name}-settings.png")
    return seen


def main():
    package, out, mode = sys.argv[1], sys.argv[2], sys.argv[3]
    os.makedirs(out, exist_ok=True)
    path = settings_file(package)
    base = adb("exec-out", "run-as", package, "cat", path).stdout
    runs = []
    if mode == "one":
        start = int(sys.argv[4]) if len(sys.argv) > 4 else 0
        count = int(sys.argv[5]) if len(sys.argv) > 5 else 0
        for key, (_, values) in DOMAIN.items():
            for value in values:
                style = "expressive" if key.startswith("sync_up_expressive_") else "glass"
                runs.append(({"sync_up_style": style, key: value}, False))
        runs = runs[start:]
        runs = runs[:count] if count else runs
    else:
        count, seed = int(sys.argv[4]), int(sys.argv[5])
        rnd = random.Random(seed)
        for _ in range(count):
            runs.append(({k: rnd.choice(v) for k, (_, v) in DOMAIN.items()}, rnd.choice([False, True])))
        start = 0
    adb("shell", "svc", "power", "stayon", "true")
    results = []
    try:
        for i, (chosen, dark) in enumerate(runs):
            name = f"r{start + i:03d}"
            adb("shell", "cmd", "uimode", "night", "yes" if dark else "no")
            write(package, path, apply(base, chosen))
            adb("logcat", "-c")
            seen = visit(package, name, out)
            found = problems(package)
            results.append({"run": name, "dark": dark, "settings": chosen, "screens": seen,
                            "problems": found})
            flag = "PROBLEM" if found or "?" in seen.values() else "ok"
            print(name, flag, json.dumps(seen), flush=True)
            for f in found[:3]:
                print("   ", f.splitlines()[0][:200], flush=True)
            json.dump(results, open(f"{out}/results.json", "w"), indent=1)
    finally:
        adb("shell", "am", "force-stop", package)
        write(package, path, base)
        adb("shell", "cmd", "uimode", "night", "no")


if __name__ == "__main__":
    main()
