# /// script
# requires-python = ">=3.10"
# ///
"""Reads every settings row these patches add out of a patched APK into docs/settings-list.json.

The rows are written into Sync's settings XML as the patches run, so a patched APK is the one
place they all exist, with the words, choices and defaults the reader actually sees. The site
draws each patch's settings from this file, so nothing about a row is typed twice.

    uv run docs/site/settings_from_apk.py <a patched APK, with every patch applied> <stock Sync>

Sync's own rows are included where the patches add them or show them where stock Sync hides
them, and are marked `"sync": true`.

Run it after changing a row and commit the result, as the release does with patches-list.json.
"""

from __future__ import annotations

import json
import re
import shutil
import subprocess
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "docs" / "settings-list.json"

#: The settings screens' own titles, by file, as the root of Sync's settings words them. A screen
#: of ours names itself in its XML.
SCREENS = {
    "cat_general": "General", "cat_experimental": "Experimental", "cat_animations": "Animations",
    "cat_tablet": "Tablet", "cat_monet_advanced": "Theme management", "cat_posts": "Post options",
    "cat_comments": "Comment options", "cat_comment_view_customization": "Comments",
    "cat_messaging": "Messaging", "cat_images": "Media", "cat_links": "Link handling",
    "cat_history": "History", "cat_data": "Data options", "cat_filters": "Filters",
    "cat_backup": "Backup", "cat_security": "Security", "cat_dark": "Dark mode",
    "cat_other": "Everything else", "cat_root": "Settings", "cat_analytics": "Privacy",
    "cat_post_card_view": "View type",
}

#: Stock screens no reader reaches: Sync Ultra's needs a subscription that cannot be bought.
UNREACHABLE = {"cat_ultra"}

KINDS = {
    "SyncCheckBoxPreference": "switch", "SwitchPreferenceCompat": "switch",
    "CheckBoxPreference": "switch", "SyncListPreference": "list", "ListPreference": "list",
    "SyncPreference": "row", "Preference": "row", "SeekBarPreference": "slider",
}


def aapt2() -> str:
    found = shutil.which("aapt2")
    if found:
        return found
    tools = sorted((Path.home() / "Android" / "Sdk" / "build-tools").glob("*/aapt2"))
    if not tools:
        raise SystemExit("aapt2 not found: install the Android build tools")
    return str(tools[-1])


#: A settings XML file's screen number is the integer resource of the same name, but for these.
NUMBER_NAMES = {
    "cat_images": "IMAGES", "cat_links": "LINKS", "cat_data": "DATA", "cat_other": "OTHER",
    "cat_analytics": "ANALYTICS", "cat_dark": "DARK_MODE", "cat_experimental": "EXPERIMENTS",
    "cat_comment_view_customization": "COMMENT_VIEW_OPTIONS", "cat_translation": "SYNC_UP_TRANSLATION",
}


def numbers(apk: str) -> dict[str, int]:
    """Each settings screen's number, by its XML file: what `sync-settings://<number>-<key>`,
    Sync's own link into its settings, opens."""
    dump = subprocess.run([aapt2(), "dump", "resources", apk], capture_output=True,
                          text=True).stdout
    ints = {m.group(1): int(m.group(2)) for m in re.finditer(
        r"integer/([A-Z_0-9]+)\s+\(\) (\d+)", dump)}
    with zipfile.ZipFile(apk) as zipped:
        files = [Path(n).stem for n in zipped.namelist()
                 if n.startswith("res/xml/cat_") and n.endswith(".xml")]
    found = {}
    for file in files:
        name = NUMBER_NAMES.get(file) or file.removeprefix("cat_").upper()
        # Each view's own customize screen is opened by the one number, for whichever view.
        if re.fullmatch(r"cat_post_\w+_view", file):
            name = "POST_VIEW_OPTIONS"
        if name in ints:
            found[file] = ints[name]
    return found


def arrays(apk: str) -> dict[str, list[str]]:
    """Every string array in the APK, by resource id."""
    dump = subprocess.run([aapt2(), "dump", "resources", apk], capture_output=True,
                          text=True).stdout
    found: dict[str, list[str]] = {}
    current = None
    for line in dump.splitlines():
        resource = re.match(r"\s*resource (0x[0-9a-f]+) array/", line)
        if resource:
            current = resource.group(1)
            continue
        if current and line.strip().startswith("["):
            found[current] = re.findall(r'"((?:[^"\\]|\\.)*)"', line)
            current = None
    return found


def rows(apk: str, every_array: dict[str, list[str]], ours_only: bool = True) -> list[dict]:
    """Every keyed row in the APK's settings screens, with whether it is hidden, by its own
    `isPreferenceVisible` or a group's around it. Only the bundle's own rows unless asked."""
    with zipfile.ZipFile(apk) as zipped:
        files = sorted(n for n in zipped.namelist()
                       if n.startswith("res/xml") and n.endswith(".xml"))
    found = []
    for file in files:
        tree = subprocess.run([aapt2(), "dump", "xmltree", "--file", file, apk],
                              capture_output=True, text=True).stdout
        if ours_only and "sync_up_" not in tree:
            continue
        name = Path(file).stem
        screen = SCREENS.get(name)
        category = None
        element = None

        def finish(element: dict | None) -> None:
            if not element:
                return
            key = element.get("key", "")
            if not key or not element.get("title") or element.get("key_ref"):
                return
            if ours_only and not key.startswith("sync_up_"):
                return
            row = {"key": key, "title": element["title"],
                   "kind": KINDS.get(element["class"], "row"),
                   "screen": screen or name, "file": name, "category": category,
                   "hidden": element["hidden"] or any(h for d, h in groups if d < element["depth"])}
            # A list's summary opens with "%s", which Android fills in with the choice.
            summary = re.sub(r"^%s\.?\s*", "", element.get("summary") or "")
            if summary:
                row["summary"] = summary
            if "default" in element:
                row["default"] = element["default"]
            if element.get("entries") in every_array:
                row["choices"] = every_array[element["entries"]]
                values = every_array.get(element.get("entryValues", ""), [])
                row["values"] = values
                if "default" in row and row["default"] in values:
                    row["default"] = row["choices"][values.index(row["default"])]
            if row["kind"] == "switch" and "default" in row:
                row["default"] = "On" if row["default"] in ("true", "-1") else "Off"
            found.append(row)

        groups: list[tuple[int, bool]] = []   # (depth, hidden) of each group still open

        for line in tree.splitlines():
            start = re.match(r"(\s*)E: ([\w.$]+)", line)
            if start:
                finish(element)
                depth = len(start.group(1))
                groups = [(d, h) for d, h in groups if d < depth]
                element = {"class": start.group(2).rsplit(".", 1)[-1], "depth": depth,
                           "hidden": False}
                if element["class"].endswith(("Category", "PreferenceScreen")):
                    groups.append((depth, False))
                continue
            attribute = re.match(r'\s*A: (?:.*[:/])?(\w+)(?:\(0x[0-9a-f]+\))?=(.*)$', line)
            if not attribute or element is None:
                continue
            what, value = attribute.group(1), attribute.group(2)
            text = re.match(r'"((?:[^"\\]|\\.)*)"', value)
            plain = text.group(1) if text else value.split(" ")[0].lstrip("@")
            if what in ("categoryTitle",) and element["class"].endswith("HeaderPreference"):
                category = plain
            # A screen of ours names itself with a header at its top.
            if what == "title" and element["class"] == "HeaderPreference" and screen is None:
                screen = plain
            if what == "isPreferenceVisible" and plain in ("false", "0x0"):
                element["hidden"] = True
                if groups and groups[-1][0] == element["depth"]:
                    groups[-1] = (element["depth"], True)
            # A key given as a resource (a RootPreference's screen number) is no setting.
            if what == "key" and not text:
                element["key_ref"] = True
            if what in ("title", "key", "summary", "entries", "entryValues"):
                element[what] = plain
            elif what == "defaultValue":
                element["default"] = plain
        finish(element)
    return found


def main() -> int:
    if len(sys.argv) != 3:
        print(__doc__)
        return 2
    patched, stock = sys.argv[1], sys.argv[2]
    # The bundle's own rows, hidden or not: some are written hidden and shown by the extension
    # as the settings open, such as a mirror's.
    found = rows(patched, arrays(patched))
    # Sync's own rows these patches let a reader reach: ones stock Sync hides, or keeps only on
    # its Sync Ultra screen, which nobody reaches. A row a gathered page of ours copies from a
    # screen where stock Sync already shows it is Sync's as it always was, and is left out.
    reachable = {r["key"] for r in rows(stock, arrays(stock), ours_only=False)
                 if not r["hidden"] and r["screen"] not in UNREACHABLE}
    for row in rows(patched, arrays(patched), ours_only=False):
        if (row["key"].startswith("sync_up_") or row["hidden"] or row["key"] in reachable
                or row["screen"] in UNREACHABLE):
            continue
        found.append({**row, "sync": True})

    # One entry per key: a row shown on two screens is one setting, described where it was put.
    unique: dict[str, dict] = {}
    screen_numbers = numbers(patched)
    for row in found:
        row.pop("hidden", None)
        number = screen_numbers.get(row.pop("file", ""))
        if number is not None:
            row["link"] = f"sync-settings://{number}-{row['key']}"
        unique.setdefault(row["key"], row)
    # In the order the app shows them: screen by screen, top to bottom.
    OUT.write_text(json.dumps(list(unique.values()), indent=1, ensure_ascii=False) + "\n",
                   encoding="utf-8")
    sync = sum(1 for r in unique.values() if r.get("sync"))
    print(f"wrote {len(unique)} settings to {OUT.relative_to(ROOT)}, {sync} of them Sync's own")
    return 0


if __name__ == "__main__":
    sys.exit(main())
