"""Gate S4 (before a release): an app patched with the last released ViolaTV takes this one as an update and keeps
the viewer's settings.

A viewer updates by patching the new bundle over the app they have (same key, so Android keeps the data). The new
version then reads the settings file the old one keeps. This checks:
  * offline, from the two versions' generated Features.java: no settings key changed its type (a switch's key now a
    choice's, say): SharedPreferences throws on a read of the wrong type, and the read at the start would stop there;
  * on the emulator: the old app starts with a settings file in the old version's keys, every switch, choice, check
    and list at a value other than its default, and paused. The new app installs over it and starts once, cleanly
    (no crash, no ANR, no second start, still running), and ViolaTV's own settings screen, read in English page by
    page, shows what the new app read: "Paused" at the top, every switch as the old file has it, and under each
    switch that is on its choices, checks and lists. A key the new version added shows its registry default. The
    switches the old file has off hide what is under them, so a second file, the same values with every switch on,
    is read too. Nothing here asks the app what it holds: a version that reads no setting, or falls back to the
    defaults, shows other values on its screen and fails.

usage: python -I gates/upgrade.py <serial> <twitch.apkm> <out-dir> [--tag <tag> | --old <old.mpp> <old Features.java>]
The old version is built from [tag] (the newest release tag when neither is given) in a worktree under BUILD_TEMP, which
is removed afterwards; the new is the newest bundle in patches/build/libs (VIOLATV_MPP for another) and this
worktree's generated Features.java. Writes <out-dir>/upgrade.json, and each page's views under <out-dir>/screens.
"""
import argparse
import json
import os
import pathlib
import re
import shutil
import subprocess
import sys
import time
import xml.etree.ElementTree as ElementTree

GATES = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(GATES))
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)
import run  # noqa: E402
import slot  # noqa: E402
import smoke  # noqa: E402
import tour  # noqa: E402
import tour_check  # noqa: E402

ROOT = GATES.parent
FEATURES = pathlib.Path("registry/build/generated/extension/io/github/sabopura/violatv/core/Features.java")
PREFERENCES = "violatv_settings"
PAUSED = "core.paused"
ARRAY = re.compile(r"public static final (?:String|boolean|int)(\[\])+ (\w+) = \{(.*?)\n    \};", re.S)
SETTINGS_ENTRY = "io.github.sabopura.violatv.ui.SettingsEntry"
GROUP_EXTRA = "io.github.sabopura.violatv.group"
PAUSED_TEXT = "Paused. Every feature is stopped; the switches keep their values."
HIDE_PREVIEW = "\u25b4 Hide preview"
ADVANCED_CLOSED = "\u25be Appearance & advanced"
HOLD_CLOSED = "Edit hold menu  ⌄"
HOLD = "playback.gestures.launcher"
HIDDEN = "interface.clear_stage.hidden"
TOOLS = {"Quality": "quality", "Audio": "audio_only", "Captions": "captions", "Reload": "reload",
         "Sleep": "sleep_timer", "Danmaku": "danmaku", "Speed": "speed", "Mute": "mute", "Lock": "lock",
         "Chapters": "chapters", "Catch up": "catch_up"}
MOST_PARTS = 30
# One item of a String[]: a quoted text, or null (a list shown whatever its choice holds has no value it waits for).
STRING_ITEM = re.compile(r'"(?:[^"\\]|\\.)*"|\bnull\b')


def arrays(source):
    """The arrays of a generated Features.java by name: a String[] (a null as None), boolean[] or int[] as a list, a
    String[][] as lists."""
    found = {}
    for dims, name, body in ARRAY.findall(source):
        if body.strip().startswith("{") or "{" in body.split("\n", 2)[1]:
            found[name] = [re.findall(r'"((?:[^"\\]|\\.)*)"', row) for row in re.findall(r"\{([^{}]*)\}", body)]
        elif '"' in body:
            found[name] = [None if item == "null" else item[1:-1] for item in STRING_ITEM.findall(body)]
        elif re.search(r"\b(true|false)\b", body):
            found[name] = [word == "true" for word in re.findall(r"\b(true|false)\b", body)]
        else:
            found[name] = [int(number) for number in re.findall(r"-?\d+", body)]
    return found


def schema(source):
    """{key: (type, default, offered values)} of every stored setting: "bool" for a switch or a check, "choice" or
    "list" for a string."""
    a = arrays(source)
    keys = {k: ("bool", d, None) for k, d in zip(a["KEYS"], a["DEFAULT_ON"])}
    keys.update({k: ("choice", d, v) for k, d, v in zip(a["CHOICE_KEYS"], a["CHOICE_DEFAULT"], a["CHOICE_VALUES"])})
    keys.update({k: ("list", "", None) for k in a["LIST_KEYS"]})
    keys.update({k: ("bool", d, None) for k, d in zip(a["CHECK_KEYS"], a["CHECK_DEFAULT"])})
    keys[PAUSED] = ("bool", False, None)
    return keys


def kind(entry):
    """How SharedPreferences stores a setting: a boolean or a string."""
    return "boolean" if entry[0] == "bool" else "string"


def retyped(old, new):
    """Keys both versions store with different types: the new one's read of them throws."""
    return sorted(k for k in set(old) & set(new) if kind(old[k]) != kind(new[k]))


def other_values(old):
    """A value other than its default for every setting of [old], paused too."""
    values = {}
    for i, (key, (type_, default, offered)) in enumerate(sorted(old.items())):
        if type_ == "bool":
            values[key] = not default
        elif type_ == "choice":
            values[key] = next(v for v in offered if v != default)
        elif key == HOLD:
            values[key] = "chapters\n-speed\nmute\n-reload\nquality\n-sleep_timer\n-lock\ndanmaku\n-captions\n-audio_only\n-catch_up"
        elif key == HIDDEN:
            values[key] = "audio_only\nsleep_timer\nchapters"
        else:
            values[key] = f"word{i}\nother{i}"
    values[PAUSED] = True
    return values


def every_switch_on(values, a, new):
    """[values] with every switch of the [new] version on and ViolaTV carrying on, so the screen shows what is under
    each switch; a key the old file lacks (new in this version) takes a value other than its default too, so what is
    under the new switches is read as well. A choice that decides whether a list shows takes a value (other than its
    default) that shows one, where it has such."""
    shown = dict(other_values(new), **values)
    for key, switch in zip(a["KEYS"], a["SWITCH"]):
        if switch:
            shown[key] = True
    shown[PAUSED] = False
    for by_key, when_key in (("LIST_SHOWN_BY", "LIST_SHOWN_WHEN"), ("CHOICE_SHOWN_BY", "CHOICE_SHOWN_WHEN")):
        for by, when in zip(a.get(by_key, ()), a.get(when_key, ())):
            key = a["CHOICE_KEYS"][by] if by >= 0 else None
            if key in shown and when != a["CHOICE_DEFAULT"][by]:
                shown[key] = when
    return shown


def preferences_xml(values):
    lines = []
    for key, value in sorted(values.items()):
        if isinstance(value, bool):
            lines.append(f'    <boolean name="{key}" value="{str(value).lower()}" />')
        else:
            lines.append(f'    <string name="{key}">{value}</string>')
    return "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n" + "\n".join(lines) + "\n</map>\n"


def expected(old_values, new):
    """What the new app reads for each of its settings after the update: the old value of a key it still has (a choice
    only while still offered), the registry default of a key it added."""
    reads = {}
    for key, (type_, default, offered) in new.items():
        value = old_values.get(key, default)
        if type_ == "choice" and value not in offered:
            value = default
        reads[key] = value
    return reads


# region What the settings screen shows


def row_title(nodes, index):
    """The title of the row [nodes][index]: its own text or description, else the first text drawn inside it."""
    node = nodes[index]
    inner = [n["text"] for n in nodes[index + 1:] if n["text"] and tour_check.inside(n["bounds"], node["bounds"], 0)]
    for label in [node["text"], node["desc"]] + inner:
        if label:
            return label.split("\n")[0].strip()
    return ""


def pick(candidates, owner, current, on):
    """The one of [candidates] (indexes) under a switch that is on ([on]: features whose switch row shows on; nothing
    shows under the others), whose feature ([owner]) is the row [current] above it, else the only one left."""
    candidates = [c for c in candidates if owner[c] in on]
    mine = [c for c in candidates if owner[c] == current]
    if len(mine) == 1:
        return mine[0]
    return candidates[0] if len(candidates) == 1 else None


def offsets(parts):
    """How far down the page each scrolled part starts ([0] for the first): the move most of the texts both it and the
    part before show once each (same width) agree on, two at least, a move over a still one (the title bar stays put); None
    for a part that shares no such text with the one before (or follows one that is None). A row cut by the screen's
    edge is shorter: it is compared by its other edge (its top where the part before cuts its bottom, its bottom where
    this part cuts its top)."""
    def placed(nodes):
        keys = [(n["text"], n["class"], n["bounds"][0], n["bounds"][2]) for n in nodes if n["text"]]
        edges = [(n["bounds"][1], n["bounds"][3]) for n in nodes if n["text"]]
        return {k: e for k, e in zip(keys, edges) if keys.count(k) == 1}

    def move(was, now):
        (top, bottom), (now_top, now_bottom) = was, now
        if now_bottom - now_top < bottom - top:
            return bottom - now_bottom
        return top - now_top

    found = [0] if parts else []
    for before, now in zip(parts, parts[1:]):
        was, place = placed(before), placed(now)
        moved = [m for m in (move(was[k], place[k]) for k in was.keys() & place.keys()) if m]
        most = max(set(moved), key=moved.count) if moved else None
        # Two texts at least must agree: one text alike in both may be another row that only looks the same.
        found.append(found[-1] + most if most is not None and moved.count(most) >= 2 and found[-1] is not None else None)
    return found


def tool_values(parts, key):
    """The two list editors use named switches. Overlapping scrolls must agree and show every tool."""
    observed = {}
    for nodes in parts:
        for n in nodes:
            if not n["checkable"] or not n["class"].endswith(".Switch"):
                continue
            tool = TOOLS.get(n["text"].split("\n")[0])
            if tool and observed.setdefault(tool, n["checked"]) != n["checked"]:
                return {}
    if len(observed) != len(TOOLS):
        return {}
    if key == HOLD:
        return {key: "\n".join(name if on else "-" + name for name, on in observed.items())}
    return {key: "\n".join(name for name, on in observed.items() if not on)}


def page_values(parts, a, group, titles=None):
    """What the settings page of [group] shows, from the uiautomator nodes of each scrolled part ([parts], top
    first): {key: value} of its switches and checks (True or False), choices (their value) and lists (their text). A
    title or hint that names two rows of the page is read among the rows under switches on, under the switch row above
    it in the same part, else left out."""
    features = [f for f, g in enumerate(a["GROUP"]) if g == group and a["SWITCH"][f]]
    switch_of = {a["TITLE_EN"][f]: f for f in features}
    by_key = {a["KEYS"][f]: f for f in features}
    switch_of.update({label: by_key[key] for label, key in (titles or {}).items() if key in by_key})
    checks = [c for c, f in enumerate(a["CHECK_FEATURE"]) if f in features]
    choices = [c for c, f in enumerate(a["CHOICE_FEATURE"]) if f in features]
    lists = [c for c, f in enumerate(a["LIST_FEATURE"]) if f in features]
    on = {switch_of[row_title(nodes, i)] for nodes in parts for i, n in enumerate(nodes)
          if n["checkable"] and n["checked"] and row_title(nodes, i) in switch_of}
    # Where each part sits on the page, so a row whose switch scrolled away above is still read under it.
    tops = offsets(parts)
    heads = sorted({(n["bounds"][1] + tops[p], switch_of[row_title(nodes, i)]) for p, nodes in enumerate(parts) if tops[p] is not None
                    for i, n in enumerate(nodes) if n["checkable"] and row_title(nodes, i) in switch_of})
    found = {}
    for part, nodes in enumerate(parts):
        current, last_text, texts = None, "", []
        for index, node in enumerate(nodes):
            cls = node["class"]
            if tops[part] is not None:
                above = [f for y, f in heads if y <= node["bounds"][1] + tops[part]]
                current = above[-1] if above else None
            if node["checkable"]:
                title = row_title(nodes, index)
                if title in switch_of:
                    current = switch_of[title]
                    found[a["KEYS"][current]] = node["checked"]
                else:
                    c = pick([c for c in checks if a["CHECK_TITLE_EN"][c] == title], a["CHECK_FEATURE"], current, on)
                    if c is not None:
                        found[a["CHECK_KEYS"][c]] = node["checked"]
            elif cls.endswith("Spinner"):
                named = [c for c in choices if node["desc"].startswith(a["CHOICE_TITLE_EN"][c] + ", ")]
                c = pick(named, a["CHOICE_FEATURE"], current, on)
                if c is not None:
                    label = node["desc"][len(a["CHOICE_TITLE_EN"][c]) + 2:]
                    labels = a["CHOICE_LABELS_EN"][c]
                    found[a["CHOICE_KEYS"][c]] = a["CHOICE_VALUES"][c][labels.index(label)] if label in labels else label
            elif cls.endswith("SeekBar"):
                c = pick([c for c in choices if a["CHOICE_SLIDER"][c] and a["CHOICE_TITLE_EN"][c] == node["desc"]], a["CHOICE_FEATURE"], current, on)
                # Its value is the text after its title, right above it: a slider whose title scrolled off above this part
                # is read in the part that shows its row whole, not with whatever text came last (the title bar, Q6-W6).
                if c is not None and texts[-2:-1] == [a["CHOICE_TITLE_EN"][c]]:
                    labels = a["CHOICE_LABELS_EN"][c]
                    found[a["CHOICE_KEYS"][c]] = a["CHOICE_VALUES"][c][labels.index(last_text)] if last_text in labels else last_text
            elif cls.endswith("EditText"):
                # A list's field is told by its hint (its title may be cut off above the part); an empty field gives
                # uiautomator its hint as its text.
                hint = node.get("hint", "")
                named = [c for c in lists if hint and a["LIST_HINT_EN"][c] == hint] or lists
                titled = [c for c in named if a["LIST_TITLE_EN"][c] == last_text]
                named = titled or (named if hint else [])
                c = pick(named, a["LIST_FEATURE"], current, on)
                if c is not None:
                    found[a["LIST_KEYS"][c]] = "" if hint and node["text"] == hint else node["text"]
            if node["text"] and not cls.endswith("EditText"):
                last_text = node["text"]
                texts.append(last_text)
    for c in lists:
        if a["LIST_KEYS"][c] in (HOLD, HIDDEN) and a["LIST_FEATURE"][c] in on:
            found.update(tool_values(parts, a["LIST_KEYS"][c]))
    return found


def ledger_problems(ledger, a):
    """What the new app's ledger leaves the screen check without: no feature with a switch applied (nothing would be
    read, and the check would pass on the pause alone), or a feature with a switch named neither as applied nor as left
    out (Q6-W6)."""
    applied, skipped = set(ledger.get("applied") or {}), set(ledger.get("skipped") or {})
    switches = [key for f, key in enumerate(a["KEYS"]) if a["SWITCH"][f]]
    problems = []
    if not applied & set(switches):
        problems.append("the new app applies no feature with a switch: its settings screen would check nothing")
    missing = [key for key in switches if key not in applied | skipped]
    if missing:
        problems.append(f"the new app's ledger names these neither as applied nor as left out: {missing}")
    return problems


def must_show(reads, a, applied):
    """{key: value} of what the settings screen must show when the app read [reads]: the switch of each feature that
    is patched in, and under each of those that is on its choices, checks, and the lists its choice shows."""
    show = {}
    for f, key in enumerate(a["KEYS"]):
        if not a["SWITCH"][f] or key not in applied:
            continue
        show[key] = reads[key]
        if not reads[key]:
            continue
        choice_by = a.get("CHOICE_SHOWN_BY")
        choice_when = a.get("CHOICE_SHOWN_WHEN")
        for c, owner in enumerate(a["CHOICE_FEATURE"]):
            by = choice_by[c] if choice_by is not None else -1
            if owner == f and (by < 0 or reads[a["CHOICE_KEYS"][by]] == choice_when[c]):
                show[a["CHOICE_KEYS"][c]] = reads[a["CHOICE_KEYS"][c]]
        for c, owner in enumerate(a["CHECK_FEATURE"]):
            if owner == f:
                show[a["CHECK_KEYS"][c]] = reads[a["CHECK_KEYS"][c]]
        for c, owner in enumerate(a["LIST_FEATURE"]):
            by = a["LIST_SHOWN_BY"][c]
            if owner == f and (by < 0 or reads[a["CHOICE_KEYS"][by]] == a["LIST_SHOWN_WHEN"][c]):
                show[a["LIST_KEYS"][c]] = reads[a["LIST_KEYS"][c]]
    # 1.6.1 predates the editor. With both controls enabled in the old fixture, empty storage shows this order.
    if show.get(HOLD) == "" and reads.get("playback.mute_lock") and reads.get("playback.speed"):
        show[HOLD] = "mute\ndanmaku\nspeed\nquality\nsleep_timer\n-audio_only\n-captions\n-reload\n-lock\n-chapters\n-catch_up"
    return show


def screen_problems(label, shown, show, paused):
    """What the screen shows wrong in the read [label]: the pause, and each of [show] missing or another value."""
    problems = []
    if shown["paused"] != paused:
        problems.append(f"{label}: the settings screen {'does not say' if paused else 'says'} ViolaTV is paused")
    for key, value in sorted(show.items()):
        if key not in shown["values"]:
            problems.append(f"{label}: {key} is not on its settings page")
        elif shown["values"][key] != value:
            problems.append(f"{label}: {key} shows {shown['values'][key]!r}, the file holds {value!r}")
    return problems


def nodes_now(serial):
    raw = ""
    for _ in range(3):
        smoke.adb(serial, "shell", "rm", "-f", "/sdcard/violatv-upgrade.xml")
        if "dumped" in smoke.adb(serial, "shell", "uiautomator", "dump", "/sdcard/violatv-upgrade.xml", timeout=60):
            raw = subprocess.run([smoke.ADB, "-s", serial, "exec-out", "cat", "/sdcard/violatv-upgrade.xml"],
                                 capture_output=True, timeout=60).stdout.decode("utf-8", "replace")
            break
        time.sleep(2)
    return raw, with_hints(raw, tour_check.ui_nodes(raw))


def with_hints(raw, nodes):
    """[nodes] (tour_check.ui_nodes of [raw]) with each one's hint, which uiautomator writes for a text field."""
    start = raw.find("<hierarchy")
    try:
        root = ElementTree.fromstring(raw[start:raw.rindex(">") + 1]) if start >= 0 else None
    except ElementTree.ParseError:
        root = None
    hints = [n.get("hint") or "" for n in root.iter("node")] if root is not None else []
    if len(hints) == len(nodes):
        for node, hint in zip(nodes, hints):
            node["hint"] = hint
    return nodes


def reveal_target(nodes):
    """A button on this part that collapses the pinned preview, opens folded sub-options, or reveals a secret list's
    stored text: ((x, y), shifts_layout), or None when nothing hidden is ready to tap."""
    for n in nodes:
        x1, y1, x2, y2 = n["bounds"]
        if x2 - x1 < 48 or y2 - y1 < 48:
            continue
        center = ((x1 + x2) // 2, (y1 + y2) // 2)
        if n["text"] == HIDE_PREVIEW:
            return center, False
        if n["text"] in (ADVANCED_CLOSED, HOLD_CLOSED):
            return center, True
        if n["text"] == "Show" and n["desc"].startswith("Show "):
            return center, False
    return None


def reveal_visible(serial, nodes):
    """Taps every visible preview-collapse, advanced-options, or secret-Show toggle on the current viewport and returns
    (raw, nodes, shifted_layout)."""
    shifted = False
    raw = ""
    for _ in range(12):
        target = reveal_target(nodes)
        if target is None:
            break
        (x, y), shifts = target
        shifted = shifted or shifts
        smoke.adb(serial, "shell", "input", "tap", x, y)
        time.sleep(0.4)
        raw, nodes = nodes_now(serial)
    return raw, nodes, shifted


def scroll_to_top(serial, width, height):
    seen = None
    for _ in range(10):
        smoke.adb(serial, "shell", "input", "swipe", width // 2, height * 3 // 10, width // 2, height * 8 // 10, 150)
        time.sleep(0.8)
        _, nodes = nodes_now(serial)
        key = tuple((n["text"], n["desc"], n["bounds"]) for n in nodes)
        if key == seen:
            return
        seen = key


def scan_group_page(serial, width, height, out, group, opened):
    parts, seen, shifted_mid_scroll = [], None, False
    for part in range(MOST_PARTS):
        raw, nodes = nodes_now(serial)
        revealed_raw, nodes, shifted = reveal_visible(serial, nodes)
        if revealed_raw:
            raw = revealed_raw
        if shifted and parts:
            shifted_mid_scroll = True
        (out / f"group{group}-{part}.xml").write_text(raw, encoding="utf-8")
        key = tuple((n["text"], n["desc"], n["bounds"]) for n in nodes)
        if key == seen:
            break
        seen = key
        parts.append(nodes)
        # Opening a section collapses its predecessor. Finish reading this layout before changing it.
        header = tour.next_panel([n for n in nodes if n["bounds"][3] - n["bounds"][1] >= 48], opened.copy())
        if header:
            return parts, shifted_mid_scroll, header
        smoke.adb(serial, "shell", "input", "swipe", width // 2, height * 7 // 10, width // 2, height * 3 // 10, 500)
        time.sleep(1)
    return parts, shifted_mid_scroll, None


def read_screen(serial, package, a, out):
    """What ViolaTV's settings screen shows, in English: {"paused": the top says so, "values": every page's values}."""
    smoke.adb(serial, "shell", "cmd", "locale", "set-app-locales", package, "--locales", "en-US")
    size = re.search(r"(\d+)x(\d+)", smoke.adb(serial, "shell", "wm", "size"))
    width, height = (int(size.group(1)), int(size.group(2))) if size else (1080, 2400)
    out.mkdir(parents=True, exist_ok=True)
    smoke.adb(serial, "shell", "am", "start", "--activity-clear-task", "-n", f"{package}/{SETTINGS_ENTRY}")
    time.sleep(2)
    raw, nodes = nodes_now(serial)
    (out / "top.xml").write_text(raw, encoding="utf-8")
    shown = {"paused": any(PAUSED_TEXT in n["text"] for n in nodes), "values": {}}
    titles, _ = tour.titles()
    for group in sorted({g for g, switch in zip(a["GROUP"], a["SWITCH"]) if switch}):
        smoke.adb(serial, "shell", "am", "start", "--activity-clear-task", "-n", f"{package}/{SETTINGS_ENTRY}", "--ei", GROUP_EXTRA, group)
        time.sleep(1.5)
        opened = set()
        for section in range(MOST_PARTS):
            label = f"{group}-section{section}" if section else str(group)
            parts, shifted, header = scan_group_page(serial, width, height, out, label, opened)
            if shifted:
                # Re-read after revealing inline options so offsets() sees one consistent layout.
                scroll_to_top(serial, width, height)
                parts, _, header = scan_group_page(serial, width, height, out, label, opened)
            shown["values"].update(page_values(parts, a, group, titles))
            if not header:
                break
            opened.add(header["desc"])
            smoke.adb(serial, "shell", "input", "tap", *tour.center(header))
            time.sleep(0.8)
    return shown


# endregion


def su(serial, command):
    return smoke.adb(serial, "shell", "su", "0", "sh", "-c", f"'{command}'")


def write_settings(serial, package, values, out, name):
    local = out / f"{name}.xml"
    local.write_text(preferences_xml(values), encoding="utf-8")
    smoke.adb(serial, "push", str(local), "/data/local/tmp/violatv_upgrade.xml")
    data = f"/data/data/{package}"
    uid = su(serial, f"stat -c %u {data}").strip()
    target = f"{data}/shared_prefs/{PREFERENCES}.xml"
    su(serial, f"mkdir -p {data}/shared_prefs && cp /data/local/tmp/violatv_upgrade.xml {target} && "
               f"chown {uid}:{uid} {data}/shared_prefs {target} && chmod 660 {target} && restorecon -R {data}/shared_prefs")


def start(serial, package, seconds=15):
    """Starts [package] from the launcher with a clean log; its log after [seconds]."""
    smoke.adb(serial, "logcat", "-c")
    launcher = smoke.adb(serial, "shell", "cmd", "package", "resolve-activity", "--brief", "-a", "android.intent.action.MAIN",
                         "-c", "android.intent.category.LAUNCHER", package).strip().splitlines()[-1]
    smoke.adb(serial, "shell", "am", "start", "--activity-clear-task", "-n", launcher)
    time.sleep(seconds)
    return smoke.adb(serial, "logcat", "-d")


def log_problems(log, package, label, running=True):
    """What went wrong in the start of [label]: a crash, a verify error, an ANR, ViolaTV's start hook not run exactly
    once (a crash and a start again shows twice), a feature that failed, and the app no longer [running]."""
    lines = log.splitlines()
    problems = [f"{label}: {line[:300]}" for line in lines if "FATAL EXCEPTION" in line or "VerifyError" in line
                or f"ANR in {package}" in line][:5]
    started = sum(1 for line in lines if f"I ViolaTV : started in {package};" in line)
    if started != 1:
        problems.append(f"{label}: ViolaTV's start hook ran {started} times")
    problems += [f"{label}: {line[:300]}" for line in lines if re.search(r"ViolaTV\s*: [a-z_]+\.[a-z_]+ failed", line)][:5]
    if not running:
        problems.append(f"{label}: the app is not running after its start")
    return problems


def patch(apkm, mpp, build):
    env = dict(os.environ, VIOLATV_MPP=str(mpp)) if mpp else dict(os.environ)
    code = subprocess.run([sys.executable, "-I", str(GATES / "patch.py"), str(apkm), str(build)], env=env).returncode
    return build / "patched.apk" if code == 0 else None


def newest_tag():
    tags = subprocess.run(["git", "tag", "--list", "v*", "--sort=-v:refname"], cwd=ROOT, capture_output=True,
                          text=True, check=True).stdout.split()
    if not tags:
        sys.exit("no release tag to update from")
    return tags[0]


def old_release(tag, out):
    """Builds the bundle of [tag] in a worktree of its own (this one's branch stays); its .mpp and Features.java,
    copied into [out]."""
    env = run.build_env()
    env.pop("MORPHE_SIGNING_KEY", None)  # a bundle for this check only: Morphe's CLI does not ask for a signature
    folder = pathlib.Path(env["BUILD_TEMP"]) / f"violatv-release-{tag}"
    subprocess.run(["git", "worktree", "remove", "--force", str(folder)], cwd=ROOT, capture_output=True)
    subprocess.run(["git", "worktree", "add", "--detach", str(folder), tag], cwd=ROOT, check=True, capture_output=True)
    try:
        shutil.copy(GATES / "local.env", folder / "gates" / "local.env")
        gradlew = str(folder / ("gradlew.bat" if os.name == "nt" else "gradlew"))
        subprocess.run([gradlew, "--no-daemon", f"-Djava.io.tmpdir={env['BUILD_TEMP']}", "buildAndroid"], cwd=folder,
                       env=env, check=True)
        mpp = next((folder / "patches" / "build" / "libs").glob("patches-*.mpp"))
        out.mkdir(parents=True, exist_ok=True)
        shutil.copy(mpp, out / mpp.name)
        shutil.copy(folder / FEATURES, out / "Features.java")
        return out / mpp.name, out / "Features.java"
    finally:
        subprocess.run(["git", "worktree", "remove", "--force", str(folder)], cwd=ROOT, capture_output=True)


def main(argv):
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(errors="replace")
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    parser.add_argument("apkm")
    parser.add_argument("out")
    parser.add_argument("--tag")
    parser.add_argument("--old", nargs=2, metavar=("MPP", "FEATURES"))
    a = parser.parse_args(argv[1:])
    out = pathlib.Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    old_mpp, old_features = a.old or old_release(a.tag or newest_tag(), out / "release")
    old = schema(pathlib.Path(old_features).read_text(encoding="utf-8"))
    new_source = (ROOT / FEATURES).read_text(encoding="utf-8")
    new = schema(new_source)
    problems = [f"{key} is stored as a {kind(old[key])} by the old version and read as a {kind(new[key])}"
                for key in retyped(old, new)]
    report = {"old keys": len(old), "new keys": len(new), "added": sorted(set(new) - set(old)),
              "dropped": sorted(set(old) - set(new)), "retyped": retyped(old, new)}
    old_apk, new_apk = patch(a.apkm, old_mpp, out / "old"), patch(a.apkm, os.environ.get("VIOLATV_MPP"), out / "new")
    if not old_apk or not new_apk:
        problems.append("patching failed")
    else:
        package = smoke.package_of(new_apk)
        if smoke.package_of(old_apk) != package:
            problems.append(f"the old app is {smoke.package_of(old_apk)}, the new {package}: no update")
        ledger = smoke.ledger(new_apk)
        applied = set(ledger.get("applied") or {})
        problems += ledger_problems(ledger, arrays(new_source))
        with slot.held(a.serial, f"upgrade check from {ROOT}"):
            problems += on_device(a.serial, package, old_apk, new_apk, old, new, arrays(new_source), applied, out, report)
        if not report.get("shown"):
            problems.append("no setting was seen on the new app's settings screen as stored")
    report["problems"] = problems
    (out / "upgrade.json").write_text(json.dumps(report, indent=1) + "\n", encoding="utf-8")
    print(f"settings: {len(old)} in the old version, {len(new)} in the new; added {len(report['added'])}, "
          f"dropped {len(report['dropped'])}; shown as stored on the new app's screen: {report.get('shown', 0)}")
    for p in problems:
        print(f"  {p}")
    print("UPGRADE", "FAIL" if problems else "PASS")
    return 1 if problems else 0


def started_problems(serial, package, label, out, name):
    """Starts [package] and reads its log: the problems of that start (see log_problems)."""
    log = start(serial, package)
    (out / f"{name}.log").write_text(log, encoding="utf-8")
    return log_problems(log, package, label, bool(smoke.adb(serial, "shell", "pidof", package).strip()))


def on_device(serial, package, old_apk, new_apk, old, new, a, applied, out, report):
    problems = []
    smoke.adb(serial, "uninstall", package)
    smoke.adb(serial, "shell", "input", "keyevent", "KEYCODE_WAKEUP")
    try:
        if "Success" not in smoke.adb(serial, "install", str(old_apk), timeout=600):
            return ["the old app did not install"]
        start(serial, package)
        smoke.adb(serial, "shell", "am", "force-stop", package)
        values = other_values(old)
        write_settings(serial, package, values, out, "old-settings")
        problems += started_problems(serial, package, "the old app", out, "old")
        smoke.adb(serial, "shell", "am", "force-stop", package)
        if "Success" not in smoke.adb(serial, "install", "-r", str(new_apk), timeout=600):
            return problems + ["the new app did not install over the old one"]
        problems += started_problems(serial, package, "the new app", out, "new")
        # What the new app read of the old file, as its settings screen shows it.
        show = must_show(expected(values, new), a, applied)
        shown = read_screen(serial, package, a, out / "screens" / "old")
        problems += screen_problems("the old file", shown, show, paused=True)
        # The same values with every switch on (the new ones too): what is under the switches the old file has off.
        smoke.adb(serial, "shell", "am", "force-stop", package)
        every_on = every_switch_on(values, a, new)
        write_settings(serial, package, every_on, out, "every-switch-on")
        show_on = must_show(expected(every_on, new), a, applied)
        shown_on = read_screen(serial, package, a, out / "screens" / "every-switch-on")
        problems += screen_problems("every switch on", shown_on, show_on, paused=False)
        report["shown"] = len({k for k, v in show.items() if shown["values"].get(k) == v}
                              | {k for k, v in show_on.items() if shown_on["values"].get(k) == v})
        report["no row on the screen"] = sorted(set(new) - set(show) - set(show_on) - {PAUSED})
    finally:
        smoke.adb(serial, "uninstall", package)
    return problems


if __name__ == "__main__":
    sys.exit(main(sys.argv))
