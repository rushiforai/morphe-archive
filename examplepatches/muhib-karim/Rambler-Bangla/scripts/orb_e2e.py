#!/usr/bin/env python3
"""Rambler Bangla Orb Mode & UI end-to-end check (Android 15 emulator).

Drives the signed APK on a KVM API 35 AVD across Orb settings, Bangla keyboard setup,
toolbar strip drag/re-add, Floating Voice Toolbar orientation/backspace/language/settings,
Circular Orb split wings/auto-hide/drag/edge-dock, GTA 5 Radial Wheel, and v40.11+ Top-Row
Swipe & Choice Pop-up APIs. Saves screenshots + UI dumps to orb-artifacts/.
Exit codes: 0 pass, 1 assertion failed, 2 could not drive UI.
"""
import json
import math
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PKG = os.environ.get("PACKAGE_NAME", "com.aidev2024.ramblerbangla")
OUT = os.environ.get("ORB_ARTIFACTS_DIR", "orb-artifacts")
STEP = [0]
RESULTS = {}

VERTICAL_SLOT_FRACS = {
    "drag": 20.0 / 314.0, "mic": 48.0 / 314.0, "backspace": 86.0 / 314.0,
    "enter": 120.0 / 314.0, "language": 154.0 / 314.0, "settings": 187.0 / 314.0,
    "flip": 219.0 / 314.0, "shrink": 251.0 / 314.0, "keyboard": 284.0 / 314.0,
}
HORIZONTAL_SLOT_FRACS = {
    "drag": 20.0 / 320.0, "mic": 48.0 / 320.0, "backspace": 86.0 / 320.0,
    "enter": 120.0 / 320.0, "language": 157.0 / 320.0, "settings": 193.0 / 320.0,
    "flip": 225.0 / 320.0, "shrink": 257.0 / 320.0, "keyboard": 290.0 / 320.0,
}

TOOLBAR_DESC_RE, ORB_DESC_RE = r"Rambler Floating Voice Toolbar", r"Rambler Voice Orb"
EDGE_HANDLE_DESC_RE, BACKSPACE_CHIP_DESC_RE, SEND_CHIP_DESC_RE = r"Rambler docked handle", r"^Delete character$", r"^Enter$"
MODE_PILL_RE = re.compile(r"(MIX\s*·\s*Bangla\s*\+\s*English|বাংলা\s*·\s*Pure\s*Bangla|EN\s*·\s*English)", re.I)
QWERTY_LETTERS = set("qwertyuiopasdfghjklzxcvbnm")
BANGLA_KEY_RE = re.compile(r"^[\u0980-\u09FF]{1,2}$")
ART_ERROR_RE = re.compile(
    r"(VerifyError|Verifier rejected class|Rejecting class|Verification error|Hard fail|"
    r"LinkageError|IllegalAccessError|AbstractMethodError|NoSuchMethodError|NoSuchFieldError|ClassNotFoundException)"
)
LOGCAT_PID_RE = re.compile(r"^\d{2}-\d{2}\s+\d{2}:\d{2}:\d{2}\.\d+\s+(\d+)\s+\d+\s+[VDIWEFA]\s+")
ART_SCOPE_RE = re.compile(
    r"(rambler|gboardpatches|pixelboard|abotmaker|"
    r"com\.google\.android\.(?:inputmethod|libraries\.inputmethod)|dex2oat)"
)
STRIP_EXCLUDED_RE = re.compile(
    r"^(open|close)\s+features\s+menu$|^voice\s+(typing|input|toolbar)$|dictat|use\s+voice|"
    r"back\s+to\s+keyboard|close\s+menu|hide\s+keyboard|^(back|done|edit|dismiss|close|search)$", re.I,
)
PANEL_EXCLUDED_RE = re.compile(r"^(back|close|done|edit|dismiss)$", re.I)
GBOARD_HOME_RE = r"Preferences|Theme|Text correction|Glide typing|Voice typing|Patches"


def log(*args, out_dir=None):
    target = out_dir or OUT
    os.makedirs(target, exist_ok=True)
    msg = " ".join(str(x) for x in args)
    print(msg, flush=True)
    with open(os.path.join(target, "driver.log"), "a", encoding="utf-8") as fh:
        fh.write(msg + "\n")


def sh(cmd, check=False, timeout=60, out_dir=None):
    proc = subprocess.run(cmd, shell=True, capture_output=True, text=True, timeout=timeout)
    if check and proc.returncode != 0:
        log("CMD FAIL", cmd, proc.stdout, proc.stderr, out_dir=out_dir)
    return proc.stdout


def adb(args, timeout=60):
    return sh("adb " + args, timeout=timeout)


def screencap_only(name, out_dir=None, step_ref=None):
    target, counter = out_dir or OUT, step_ref if step_ref is not None else STEP
    os.makedirs(target, exist_ok=True)
    counter[0] += 1
    base = os.path.join(target, "%02d-%s" % (counter[0], name))
    sh("adb exec-out screencap -p > '%s.png'" % base)
    return base + ".png"


def snap(name, out_dir=None, step_ref=None):
    base, xml = screencap_only(name, out_dir=out_dir, step_ref=step_ref)[:-4], ""
    for flag in ("--windows ", ""):
        adb("shell rm -f /sdcard/d.xml")
        adb("shell uiautomator dump %s/sdcard/d.xml" % flag)
        xml = adb("exec-out cat /sdcard/d.xml")
        if "<hierarchy" in xml:
            break
    with open(base + ".xml", "w", encoding="utf-8") as fh:
        fh.write(xml)
    return xml


def parse_nodes(xml):
    if not xml or "<hierarchy" not in xml:
        return []
    xml = xml[xml.index("<"):]
    if (end := xml.rfind(">")) < 0:
        return []
    try:
        root = ET.fromstring(xml[: end + 1])
    except ET.ParseError as err:
        log("xml parse error", err)
        return []
    out = []
    for n in root.iter("node"):
        if len(b := re.findall(r"-?\d+", n.get("bounds", ""))) != 4:
            continue
        x1, y1, x2, y2 = map(int, b)
        out.append({
            "text": n.get("text", ""), "desc": n.get("content-desc", ""), "cls": n.get("class", ""),
            "pkg": n.get("package", ""), "res": n.get("resource-id", ""),
            "focused": n.get("focused") == "true", "checked": n.get("checked") == "true",
            "selected": n.get("selected") == "true", "clickable": n.get("clickable") == "true",
            "enabled": n.get("enabled", "true") == "true",
            "b": (x1, y1, x2, y2), "w": max(0, x2 - x1), "h": max(0, y2 - y1),
            "cx": (x1 + x2) // 2, "cy": (y1 + y2) // 2,
        })
    return out


def find_node(ns, pat, fields=("text", "desc"), pkg=None):
    rx = re.compile(pat, re.I)
    return next((n for n in ns if (not pkg or n["pkg"] == pkg) and any(rx.search(n[f] or "") for f in fields)), None)


def toolbar_button_center(bounds, vertical, button_name):
    x1, y1, x2, y2 = bounds
    if vertical:
        return (x1 + x2) // 2, int(round(y1 + (y2 - y1) * VERTICAL_SLOT_FRACS[button_name]))
    return int(round(x1 + (x2 - x1) * HORIZONTAL_SLOT_FRACS[button_name])), (y1 + y2) // 2


def count_qwerty_keys(ns, pkg=PKG):
    return len({
        cand for n in ns if n["pkg"] == pkg and n["w"] > 0 and n["h"] > 0
        for val in (n["text"], n["desc"])
        if (cand := (val or "").strip().lower()) and ((len(cand) == 1 and cand in QWERTY_LETTERS) or BANGLA_KEY_RE.match(cand))
    })


def extract_mode_pills(ns, pkg=PKG):
    return list(dict.fromkeys(
        m.group(1) for n in ns if n["pkg"] == pkg
        for val in (n["text"], n["desc"]) if (m := MODE_PILL_RE.search(val or ""))
    ))


def scan_logcat_errors(logcat_text, pkg=PKG):
    lines = logcat_text.splitlines()
    fatal = bool(re.search(r"FATAL EXCEPTION[^\n]*\n(?:[^\n]*\n){0,5}[^\n]*Process:\s*" + re.escape(pkg), logcat_text))
    pkg_pids = set(re.findall(r"Start proc (\d+):" + re.escape(pkg) + r"\b", logcat_text))
    pkg_pids.update(re.findall(r"Process:\s*" + re.escape(pkg) + r",\s*PID:\s*(\d+)", logcat_text))
    art_hits = []
    for idx, line in enumerate(lines):
        if not ART_ERROR_RE.search(line):
            continue
        m = LOGCAT_PID_RE.match(line)
        pid = m.group(1) if m else None
        if pid is not None:
            raw_window = lines[max(0, idx - 2) : min(len(lines), idx + 8)]
            w = "\n".join(
                wl for wl in raw_window
                if (m2 := LOGCAT_PID_RE.match(wl)) is None or m2.group(1) == pid
            )
        else:
            w = "\n".join(lines[max(0, idx - 1) : min(len(lines), idx + 6)])
        if (pid is not None and pid in pkg_pids) or pkg in w or ART_SCOPE_RE.search(w):
            art_hits.append(line.strip())
    return {"fatal": fatal, "anr": ("ANR in " + pkg) in logcat_text, "art_errors": art_hits[:10]}


def get_screen_size():
    m = re.search(r"(\d+)x(\d+)", adb("shell wm size"))
    return (int(m.group(1)), int(m.group(2))) if m else (1080, 2340)


def tap(x, y, wait=0.9):
    adb("shell input tap %d %d" % (x, y))
    time.sleep(wait)


def fast_drag(x1, y1, x2, y2, duration_ms=240, wait=1.0):
    adb("shell input swipe %d %d %d %d %d" % (x1, y1, x2, y2, duration_ms))
    time.sleep(wait)


def radial_wheel_gesture(cx, cy, tx, ty, hold_secs=0.45, capture_name=None, steps=6, step_sleep=0.05, end_sleep=0.15):
    adb("shell input motionevent DOWN %d %d" % (cx, cy))
    time.sleep(hold_secs)
    if capture_name:
        screencap_only(capture_name)
    if tx != cx or ty != cy:
        for i in range(1, steps + 1):
            adb("shell input motionevent MOVE %d %d" % (cx + (tx - cx) * i // steps, cy + (ty - cy) * i // steps))
            time.sleep(step_sleep)
        time.sleep(end_sleep)
    adb("shell input motionevent UP %d %d" % (tx, ty))


def wait_and_enable_ime(pkg=PKG):
    for _ in range(20):
        if (ime := sh("adb shell ime list -a -s | tr -d '\\r' | grep -m1 '^%s/'" % pkg).strip()):
            adb("shell ime enable " + ime)
            adb("shell ime set " + ime)
            adb("logcat -c")
            return ime
        time.sleep(3)
    return ""


def finish_run(code, *, out_dir, results, pkg, notice_title, log_tag, log_filter):
    os.makedirs(out_dir, exist_ok=True)
    logcat_path, lc = os.path.join(out_dir, "logcat.txt"), ""
    try:
        sh("adb logcat -d -v threadtime > '%s'" % logcat_path, timeout=20, out_dir=out_dir)
        if os.path.exists(logcat_path):
            with open(logcat_path, encoding="utf-8", errors="replace") as fh:
                lc = fh.read()
    except Exception as exc:
        log("logcat capture skipped:", repr(exc), out_dir=out_dir)
    health = scan_logcat_errors(lc, pkg)
    results.update(health)
    if (health["fatal"] or health["anr"] or health["art_errors"]) and code == 0:
        code, results["failure"] = 1, "fatal/anr/art error in logcat"
    results["exit"] = code
    with open(os.path.join(out_dir, "results.json"), "w", encoding="utf-8") as fh:
        json.dump(results, fh, indent=2, ensure_ascii=False)
    log("RESULTS", json.dumps(results, ensure_ascii=False), out_dir=out_dir)
    print(f"::notice title={notice_title}::" + json.dumps(results, ensure_ascii=False).replace("%", "%25"), flush=True)
    for line in [l[31:].strip() for l in lc.splitlines() if log_filter in l][-8:]:
        print(f"::notice title={log_tag}::" + line[:400].replace("%", "%25"), flush=True)
    sys.exit(code)


def fail(code, why):
    log("RESULT FAIL:", why)
    RESULTS["failure"] = why
    finish(code)


def finish(code):
    finish_run(code, out_dir=OUT, results=RESULTS, pkg=PKG,
               notice_title="orb-e2e results", log_tag="RamblerVoiceOrb", log_filter=" RamblerVoiceOrb")


def _check(key, cond, msg, code=1):
    RESULTS[key] = bool(cond)
    if not cond:
        fail(code, msg)


def find_system_anr_action(ns):
    if not find_node(ns, r"(isn't responding|keeps stopping)"):
        return None
    return next((btn for pat in (r"^Close app$", r"^Wait$", r"^OK$") if (btn := find_node(ns, pat, fields=("text",)))), None)


def dismiss_system_dialogs(ns, prefix="dismiss-dialog", max_attempts=4):
    for attempt in range(max_attempts):
        if not (btn := find_system_anr_action(ns)):
            return ns
        log("dismissing system dialog via:", btn["text"])
        tap(btn["cx"], btn["cy"], wait=1.5)
        ns = parse_nodes(snap("%s-%d" % (prefix, attempt)))
    return ns


def _snap_ns(name, anr_prefix=None):
    ns = parse_nodes(snap(name))
    return dismiss_system_dialogs(ns, prefix=anr_prefix) if anr_prefix else ns


def _assert_no_qwerty(ns, msg):
    if count_qwerty_keys(ns) != 0:
        fail(1, msg)


def _scroll_collect(ns, patterns, *, label, max_scrolls, y1_frac, y2_frac, dur_ms, wait):
    found = {k: find_node(ns, pat, pkg=PKG) for k, pat in patterns.items()}
    w, h = get_screen_size()
    for s_idx in range(max_scrolls):
        if all(found.values()):
            break
        fast_drag(w // 2, int(h * y1_frac), w // 2, int(h * y2_frac), duration_ms=dur_ms, wait=wait)
        ns = _snap_ns(f"{label}-{s_idx}", anr_prefix=f"{label}-anr")
        for k, pat in patterns.items():
            if not found[k]:
                found[k] = find_node(ns, pat, pkg=PKG)
    return ns, found


def _back_until_overlay(desc_re, label, missing_msg, max_tries=3):
    for i in range(max_tries):
        adb("shell input keyevent 4")
        time.sleep(1.1)
        ns = _snap_ns(f"{label}-back-{i}")
        if (node := find_node(ns, desc_re, fields=("desc",), pkg=PKG)):
            return ns, node
        if (fb := find_node(ns, r"EditText", fields=("cls",))):
            tap(fb["cx"], fb["cy"], wait=1.0)
            ns = _snap_ns(f"{label}-refocus-{i}")
            if (node := find_node(ns, desc_re, fields=("desc",), pkg=PKG)):
                return ns, node
    fail(1, missing_msg)


def _both_wings(ns):
    return find_node(ns, BACKSPACE_CHIP_DESC_RE, ("desc",), PKG), find_node(ns, SEND_CHIP_DESC_RE, ("desc",), PKG)


def _assert_gboard_home(ns, key, msg):
    _check(key, find_node(ns, GBOARD_HOME_RE, pkg=PKG) and not find_node(ns, r"Live border preview", pkg=PKG), msg)


def configure_orb_settings():
    """Verify v40.10.0 AI Brand Studio & Orb Mode 3.1 settings."""
    adb("root"); time.sleep(2); adb("wait-for-device")
    adb("shell settings put secure anr_show_background 0")
    adb("shell wm dismiss-keyguard")
    _snap_ns("pre-launch", "pre-launch-anr")

    launch = f"shell am start -W -n {PKG}/dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity --es section voice_orb"
    out = adb(launch)
    log("orb_settings_launch:", out.strip().replace("\n", " | "))
    if re.search(r"(Error type|SecurityException|Exception occurred|unable to resolve intent)", out):
        fail(1, "Failed to launch RamblerEnhancementsActivity voice_orb section")
    time.sleep(2.5)
    ns = _snap_ns("orb-settings", "orb-settings-anr")
    if not any(n["pkg"] == PKG for n in ns):
        adb(launch); time.sleep(2.5)
        ns = _snap_ns("orb-settings-relaunch", "orb-settings-anr2")

    grid_node = find_node(ns, r"Full-Area Studio animation style grid", ("desc",), PKG)
    _check(
        "full_area_studio_grid_visible",
        bool(grid_node and grid_node["w"] > 0 and grid_node["h"] > 0 and find_node(ns, r"Full-Area Studio \(15 live animations\)", pkg=PKG)),
        "v40.19.0 'Full-Area Studio' 3x5 live grid not visible in voice_orb settings",
    )
    _check("ai_brand_studio_visible",
           all(find_node(ns, p, pkg=PKG) for p in (r"1-Tap AI Brand Themes", r"Perplexity", r"Gemini", r"Claude", r"Siri Aura", r"Liquid Glass")),
           "v40.10.0 '1-Tap AI Brand Themes' not visible in voice_orb settings")

    ns, mid = _scroll_collect(
        ns, {"glow": r"Full-(?:bar toolbar|area animation & toolbar) glow", "target": r"Settings button opens", "gboard": r"^Gboard Settings$", "chips": r"Orb quick chips"},
        label="orb-settings-scrolled", max_scrolls=8, y1_frac=0.72, y2_frac=0.42, dur_ms=650, wait=0.85,
    )
    _check("full_bar_glow_toggle_visible", mid["glow"], "v40.19.0 'Full-area animation & toolbar glow' toggle not found")
    _check("orb_settings_target_visible", mid["target"], "v40.10.0 'Settings button opens' not found")
    _check("orb_settings_target_default_gboard", mid["gboard"], "v40.10.0 'Settings button opens' default Gboard Settings not found")
    _check("orb_settings_controls_visible", mid["chips"], "v40.9.0 'Orb quick chips' control not found")
    _check("orb_chips_default_auto", find_node(ns, r"^Auto-hide$", pkg=PKG), "v40.9.0 'Orb quick chips' should default to 'Auto-hide'")
    RESULTS["orb_send_chip_toggle_visible"] = bool(find_node(ns, r"1-tap Enter wing", pkg=PKG))

    _, low = _scroll_collect(
        ns, {"side": r"Swipe to dock on screen edge", "idle": r"Auto-dim idle Orb",
             "dim": r"Idle Orb dim level", "edge": r"Magnetic edge snap", "reset": r"Reset toolbar button order"},
        label="orb-settings-edge-snap", max_scrolls=6, y1_frac=0.76, y2_frac=0.24, dur_ms=300, wait=0.9,
    )
    RESULTS["orb_idle_dim_toggle_visible"], RESULTS["orb_edge_snap_toggle_visible"] = bool(low["idle"]), bool(low["edge"])
    _check("orb_side_dock_toggle_visible", low["side"], "v40.9.0 'Swipe to dock on screen edge' toggle not found")
    _check("orb_dim_slider_visible", low["dim"], "v40.9.0 'Idle Orb dim level' slider not found")
    _check("toolbar_reset_order_visible", low["reset"], "v40.9.0 'Reset toolbar button order' row not found")


def try_enable_bangla_keyboards():
    """Best-effort add Bangla (Bangladesh) MIX + Pure Bangla via Gboard Settings UI."""
    try:
        adb(f"shell am start -W --activity-clear-task -n {PKG}/com.google.android.libraries.inputmethod.launcher.LauncherActivity")
        time.sleep(3.0)
        ns = _snap_ns("gboard-settings-home", "gboard-home-anr")
        for _ in range(4):
            if find_node(ns, r"^Languages$") or not (btn := find_node(ns, r"^(Done|Skip|Get started|Continue|Allow|Next)$")):
                break
            tap(btn["cx"], btn["cy"], wait=2.0)
            ns = _snap_ns("gboard-settings-post-onboard", "gboard-onboard-anr")
        for pat, sname, skip_msg in ((r"^Languages$", "gboard-languages", "Languages row"),
                                     (r"Add keyboard", "gboard-add-keyboard", "Add keyboard button")):
            if not (row := find_node(ns, pat)):
                RESULTS["bangla_setup"] = f"skipped: {skip_msg} not visible"
                return False
            tap(row["cx"], row["cy"], wait=1.5)
            ns = _snap_ns(sname, sname + "-anr")

        search = find_node(ns, r"search\s+language|^search$", ("text", "desc"), PKG) or find_node(ns, r"search", ("text", "desc", "res"), PKG)
        if not search:
            RESULTS["bangla_setup"] = "skipped: search box not visible"
            return False
        tap(search["cx"], search["cy"], wait=1.0)
        adb("shell input text Bangla"); time.sleep(1.5)
        ns = _snap_ns("gboard-search-bangla", "gboard-search-anr")
        bn_re = r"বাংলা\s*\(বাংলাদেশ\)|Bangla\s*\(Bangladesh\)|Bengali\s*\(Bangladesh\)"
        if not (bn_bd := find_node(ns, bn_re, pkg=PKG)):
            adb("shell input keyevent 4"); time.sleep(1.0)
            bn_bd = find_node(_snap_ns("gboard-search-bangla-back", "gboard-search-anr2"), bn_re, pkg=PKG)
        if not bn_bd:
            RESULTS["bangla_setup"] = "skipped: Bangla (Bangladesh) not in search results"
            return False
        tap(bn_bd["cx"], bn_bd["cy"], wait=2.0)
        ns = _snap_ns("gboard-bangla-layouts", "gboard-layouts-anr")
        for pat, sname in ((r"abc\s*[→\-]\s*বাংলা|Bangla\s*\(abc", "gboard-bangla-mix-selected"),
                           (r"^বাংলা$|^Bangla$", "gboard-bangla-layouts-selected")):
            if (lay := find_node(ns, pat, ("text", "desc"))) and not lay["selected"] and not lay["checked"]:
                tap(lay["cx"], lay["cy"], wait=0.8)
                ns = _snap_ns(sname)
        if not (done_btn := find_node(ns, r"^Done$", ("text", "desc"))):
            RESULTS["bangla_setup"] = "skipped: Done button not visible on layout picker"
            return False
        tap(done_btn["cx"], done_btn["cy"], wait=1.5)
        has_bn = bool(find_node(_snap_ns("gboard-languages-after", "gboard-after-anr"), r"Bangla|Bengali|বাংলা"))
        RESULTS["bangla_setup"] = "enabled" if has_bn else "unconfirmed"
        return has_bn
    except Exception as err:
        log("try_enable_bangla_keyboards warning:", repr(err))
        RESULTS["bangla_setup"] = "skipped: %r" % err
        return False


def open_text_field(pkg=PKG, out_dir=None, step_ref=None):
    adb("shell am start -W -a android.intent.action.INSERT -t vnd.android.cursor.dir/contact")
    for attempt in range(12):
        time.sleep(3)
        ns = parse_nodes(snap("field-%d" % attempt, out_dir=out_dir, step_ref=step_ref))
        if (anr := find_node(ns, r"isn't responding")):
            log("system ANR dialog:", anr["text"], out_dir=out_dir)
            if (w := find_node(ns, r"^wait$", fields=("text",))):
                tap(w["cx"], w["cy"], wait=1.0)
            adb("shell am start -W -a android.intent.action.INSERT -t vnd.android.cursor.dir/contact")
            continue
        edits = [n for n in ns if n["cls"].endswith("EditText") and n["pkg"] != pkg]
        log("field attempt", attempt, "edits", len(edits), out_dir=out_dir)
        if edits:
            field = find_node(edits, r"^first name$", fields=("text",)) or edits[0]
            tap(field["cx"], field["cy"], wait=1.5)
            return field
    return None


def read_first_edit_text(ns, target_res=None):
    edits = [n for n in ns if n["cls"].endswith("EditText") and n["pkg"] != PKG]
    if target_res and (m := next((e["text"] for e in edits if e["res"] == target_res), None)) is not None:
        return m
    return next((e["text"] for e in edits if e["focused"]), edits[0]["text"] if edits else "")


def _collect_tiles(ns, *, pkg, max_w, excluded_re, geom_ok, sort_key):
    by_label = {}
    for n in ns:
        if n["pkg"] != pkg or n["w"] < 36 or n["h"] < 36 or n["w"] > max_w or not geom_ok(n):
            continue
        label = (n["desc"] or n["text"] or "").strip()
        if not label or excluded_re.search(label):
            continue
        prev = by_label.get(key := label.lower())
        if prev is None or (n["clickable"], bool(n["desc"]), n["w"] * n["h"]) > (prev["clickable"], bool(prev["desc"]), prev["w"] * prev["h"]):
            by_label[key] = {**n, "label": label}
    return sorted(by_label.values(), key=sort_key)


def find_toolbar_strip_icons(ns, more_btn, screen_w, pkg=PKG):
    if not more_btn:
        return []
    strip_cy, y_tol = more_btn["cy"], max(45, more_btn["h"] // 2 + 12)
    min_x, max_x = more_btn["b"][2] - 8, max(more_btn["b"][2] + 72, screen_w - 110)
    return _collect_tiles(
        ns, pkg=pkg, max_w=max(280, int(screen_w * 0.42)), excluded_re=STRIP_EXCLUDED_RE,
        geom_ok=lambda n: abs(n["cy"] - strip_cy) <= y_tol and n["b"][0] >= min_x and n["b"][2] <= max_x,
        sort_key=lambda it: it["cx"],
    )


def find_menu_panel_icons(ns, more_btn, screen_w=1080, pkg=PKG):
    if not more_btn:
        return []
    panel_top = more_btn["b"][3] + 8
    return _collect_tiles(
        ns, pkg=pkg, max_w=max(380, int(screen_w * 0.48)), excluded_re=PANEL_EXCLUDED_RE,
        geom_ok=lambda n: n["b"][1] >= panel_top, sort_key=lambda it: (it["cy"], it["cx"]),
    )


def verify_toolbar_strip_drag_remove(ns, more_btn):
    """Verify dragging an icon OFF Gboard's top toolbar strip into the 4-square menu AND back."""
    sw, sh_px = get_screen_size()
    anchor = find_node(ns, r"^(open|close)\s+features\s+menu$", pkg=PKG) or more_btn
    strip_before, panel_before = find_toolbar_strip_icons(ns, anchor, sw), find_menu_panel_icons(ns, anchor, screen_w=sw)
    RESULTS["toolbar_strip_icons_before"] = [i["label"] for i in strip_before]
    if not strip_before or not panel_before:
        fail(1, "Missing draggable toolbar strip icons or 4-square menu panel tiles")

    target = strip_before[0]
    label = RESULTS["toolbar_strip_drag_target"] = target["label"]
    drop_y = max(anchor["b"][3] + 180, min(sh_px - 120, (min(i["b"][1] for i in panel_before) + max(i["b"][3] for i in panel_before)) // 2))
    radial_wheel_gesture(target["cx"], target["cy"], sw // 2, drop_y, hold_secs=0.75, capture_name="strip-drag-removing", steps=10)
    time.sleep(1.0)
    ns_after = _snap_ns("strip-after-drag-remove")
    RESULTS["toolbar_strip_icons_after_remove"] = after_lbl = [i["label"] for i in find_toolbar_strip_icons(ns_after, anchor, sw)]
    _check("toolbar_strip_icon_removed", label.lower() not in {x.lower() for x in after_lbl}, f"Dragging {label!r} off strip failed")

    moved = next((i for i in find_menu_panel_icons(ns_after, anchor, screen_w=sw) if i["label"].lower() == label.lower()), None)
    scrolled = False
    if not moved:
        scrolled = True
        fast_drag(sw // 2, int(sh_px * 0.85), sw // 2, int(sh_px * 0.62), duration_ms=300, wait=0.9)
        moved = next((i for i in find_menu_panel_icons(_snap_ns("strip-after-drag-remove-scrolled"), anchor, screen_w=sw) if i["label"].lower() == label.lower()), None)
    if not moved:
        fail(1, f"Removed strip icon {label!r} not found in 4-square menu panel")

    radial_wheel_gesture(moved["cx"], moved["b"][1] + max(24, moved["h"] // 3), target["cx"], anchor["cy"] + 6,
                         hold_secs=0.75, capture_name="strip-drag-readding", steps=10)
    time.sleep(1.0)
    ns_re = _snap_ns("strip-after-drag-readd")
    RESULTS["toolbar_strip_icons_after_readd"] = re_lbl = [i["label"] for i in find_toolbar_strip_icons(ns_re, anchor, sw)]
    _check("toolbar_strip_icon_readded", label.lower() in {x.lower() for x in re_lbl}, f"Dragging {label!r} back onto strip failed")
    if scrolled:
        fast_drag(sw // 2, int(sh_px * 0.62), sw // 2, int(sh_px * 0.88), duration_ms=300, wait=0.8)
        ns_re = _snap_ns("strip-after-drag-readd-scroll-top")
    return ns_re


def open_floating_voice_toolbar(field):
    tap(field["cx"], field["cy"], wait=1.2)
    ns = _snap_ns("baseline-qwerty")
    RESULTS["baseline_qwerty_keys"] = count_qwerty_keys(ns)
    if RESULTS["baseline_qwerty_keys"] < 10:
        fail(2, "Baseline stock QWERTY keyboard did not appear (keys=%d)" % RESULTS["baseline_qwerty_keys"])
    more = find_node(ns, r"open features menu", pkg=PKG) or fail(2, "Could not find 'open features menu' button")
    tap(more["cx"], more["cy"], wait=1.2)
    ns = verify_toolbar_strip_drag_remove(_snap_ns("features-menu"), more)

    vt, (w, h) = find_node(ns, r"^Voice Toolbar$", pkg=PKG), get_screen_size()
    for y1f, y2f, sname in ((0.85, 0.62, "features-menu-scrolled"), (0.62, 0.88, "features-menu-scrolled-up")):
        if vt:
            break
        fast_drag(w // 2, int(h * y1f), w // 2, int(h * y2f), duration_ms=300, wait=1.0)
        vt = find_node(_snap_ns(sname), r"^Voice Toolbar$", pkg=PKG)
    if not vt:
        fail(1, "'Voice Toolbar' access point not found in Gboard quick menu")

    tap(vt["cx"], vt["cy"], wait=1.5)
    ns = _snap_ns("floating-toolbar-vertical")
    toolbar = find_node(ns, TOOLBAR_DESC_RE, ("desc",), PKG) or fail(1, "Rambler Floating Voice Toolbar did not appear")
    RESULTS["toolbar_initial_bounds"], RESULTS["toolbar_initial_qwerty_keys"] = list(toolbar["b"]), count_qwerty_keys(ns)
    _assert_no_qwerty(ns, "Full QWERTY keyboard remained visible in Floating Toolbar mode")
    return toolbar


def verify_v4011_top_row_swipe_and_choice_apis(field_res):
    """Live Android 15 verification of Top-Row Swipe (#138) and Choice APIs (#139)."""
    adb(f"shell am start -W --activity-clear-task -n {PKG}/com.google.android.libraries.inputmethod.launcher.LauncherActivity")
    time.sleep(2.4)
    _snap_ns("v4011-gboard-home", "v4011-home-anr")

    def tap_row(pattern, label, max_scrolls=6):
        _, res = _scroll_collect(_snap_ns(f"v4011-find-{label}-0", "v4011-anr"), {"t": pattern},
                                 label=f"v4011-find-{label}", max_scrolls=max_scrolls, y1_frac=0.74, y2_frac=0.34, dur_ms=450, wait=0.8)
        if res["t"]:
            tap(res["t"]["cx"], res["t"]["cy"], wait=1.5)
            return True
        return False

    if not tap_row(r"^Patches$", "patches"):
        fail(1, "v40.11.0 E2E: Could not open Patches row")
    if not tap_row(r"Typing Tools", "typing-tools") and not (tap_row(r"^Keyboard$", "keyboard") and tap_row(r"Typing Tools", "typing-tools-nested")):
        fail(1, "v40.11.0 E2E: Could not navigate to Typing Tools & Gestures")
    if not tap_row(r"Snippets\s*&\s*Scripts", "snippets-scripts"):
        fail(1, "v40.11.0 E2E: Could not open Snippets & Scripts settings screen")

    _, res = _scroll_collect(_snap_ns("v4011-snippets-top", "v4011-ss-anr"), {"s": r"Swipe horizontally across the top row"},
                             label="v4011-snippets-scroll", max_scrolls=5, y1_frac=0.74, y2_frac=0.36, dur_ms=450, wait=0.8)
    _check("top_row_swipe_toggle_visible", res["s"], "v40.11.0 E2E: 'Top-row horizontal swipe' toggle not found")
    tap(res["s"]["cx"], res["s"]["cy"], wait=1.0)

    _, grp = _scroll_collect(_snap_ns("v4011-snippets-swipe-on", "v4011-on-anr"), {"g": r"Top-row swipe group"},
                             label="v4011-snippets-swipe-on-scroll", max_scrolls=1, y1_frac=0.72, y2_frac=0.45, dur_ms=400, wait=0.7)
    _check("top_row_swipe_group_selector_visible", grp["g"] and grp["g"].get("enabled", True), "v40.16.0 E2E: 'Top-row swipe group' selector missing/disabled")
    tap(grp["g"]["cx"], grp["g"]["cy"], wait=1.0)
    sheet = _snap_ns("v4012-swipe-group-sheet", "v4012-sheet-anr")
    default_opt, all_opt = find_node(sheet, r"Default\s*\(", pkg=PKG), find_node(sheet, r"All groups \(first 10\)", pkg=PKG)
    _check("top_row_swipe_group_sheet_verified", default_opt and all_opt, "v40.16.0 E2E: swipe group sheet missing options")
    tap(default_opt["cx"], default_opt["cy"], wait=0.9)

    _, qw = _scroll_collect(_snap_ns("v4012-swipe-group-selected", "v4012-sel-anr"), {"q": r"English QWERTY"},
                            label="v4012-swipe-qwerty-scroll", max_scrolls=1, y1_frac=0.72, y2_frac=0.45, dur_ms=400, wait=0.7)
    _check("top_row_swipe_layout_toggles_visible", qw["q"] and qw["q"].get("enabled", True), "v40.11.0 E2E: 'English QWERTY' toggle missing/disabled")

    if not tap_row(r"Host API|JavaScript API", "host-apis"):
        fail(1, "v40.11.0 E2E: Could not open JavaScript Host API Reference screen")
    _, apis = _scroll_collect(_snap_ns("v4011-host-apis", "v4011-api-anr"), {"s": r"showSingleChoice", "m": r"showMultiChoice"},
                              label="v4011-host-apis-scroll", max_scrolls=6, y1_frac=0.76, y2_frac=0.28, dur_ms=420, wait=0.75)
    _check("choice_popup_apis_in_docs", apis["s"] and apis["m"], "v40.11.0 E2E: showSingleChoice/showMultiChoice missing")
    adb("shell input keyevent 4"); time.sleep(1.0)

    if not tap_row(r"JavaScript Examples|Examples", "examples"):
        fail(1, "v40.11.0 E2E: Could not open JavaScript Examples screen")
    _, ex = _scroll_collect(_snap_ns("v4011-examples", "v4011-ex-anr"), {"e": r"Interactive Study / AI Prompt"},
                            label="v4011-examples-scroll", max_scrolls=16, y1_frac=0.78, y2_frac=0.22, dur_ms=360, wait=0.75)
    _check("choice_popup_example_visible", ex["e"], "v40.11.0 E2E: 'Interactive Study / AI Prompt' starter example missing")

    field_live = open_text_field() or fail(1, "v40.11.0 E2E: Could not reopen text field")
    live_res, ns_kb = field_live.get("res") or field_res, _snap_ns("v4011-kb-before-top-swipe")
    q_key, t_key = find_node(ns_kb, r"^q$", ("desc", "text"), PKG), find_node(ns_kb, r"^t$", ("desc", "text"), PKG)
    for i in range(4):
        if q_key and t_key:
            break
        if not (globe := find_node(ns_kb, r"switch\s+to\s+next\s+language|next\s+language|language|globe", ("desc", "text"), PKG)):
            break
        tap(globe["cx"], globe["cy"], wait=0.9)
        ns_kb = _snap_ns(f"v4011-kb-lang-cycle-{i}")
        q_key, t_key = find_node(ns_kb, r"^q$", ("desc", "text"), PKG), find_node(ns_kb, r"^t$", ("desc", "text"), PKG)
    if not q_key or not t_key:
        fail(1, "v40.11.0 E2E: Stock QWERTY top-row keys 'q'/'t' not found")

    fast_drag(q_key["cx"], q_key["cy"], t_key["cx"], q_key["cy"], duration_ms=220, wait=0.85)
    emoji_key = find_node(_snap_ns("v4011-kb-after-top-swipe-custom"), r"😀|😁|😂", ("text", "desc"), PKG)
    _check("top_row_swipe_flipped_to_custom", emoji_key, "v40.11.0 E2E: Swiping top row (q->t) did not flip to custom emojis")
    tap(emoji_key["cx"], emoji_key["cy"], wait=0.75)
    txt = read_first_edit_text(_snap_ns("v4011-kb-after-emoji-tap"), live_res)
    _check("top_row_swipe_emoji_committed", any(e in txt for e in ("😀", "😁", "😂")), f"v40.11.0 E2E: Emoji not committed (text={txt!r})")
    fast_drag(t_key["cx"], q_key["cy"], q_key["cx"], q_key["cy"], duration_ms=220, wait=0.85)
    _check("top_row_swipe_flipped_back_to_stock", find_node(_snap_ns("v4011-kb-after-top-swipe-back"), r"^q$", ("desc", "text"), PKG),
           "v40.11.0 E2E: Swiping top row back did not restore stock QWERTY keys")


def main():
    os.makedirs(OUT, exist_ok=True)
    if not wait_and_enable_ime(PKG):
        fail(2, "IME not registered")

    configure_orb_settings()
    RESULTS["bangla_enabled"] = bangla_enabled = try_enable_bangla_keyboards()
    field = open_text_field() or fail(2, "No EditText field found")
    field_res, toolbar = field["res"], open_floating_voice_toolbar(field)

    if toolbar["h"] <= toolbar["w"]:
        fail(1, "Expected default vertical toolbar (h > w), got %dx%d" % (toolbar["w"], toolbar["h"]))
    for is_vert, sname, expect_vert, rkey in (
        (True, "floating-toolbar-horizontal", False, "orientation_flip_horizontal"),
        (False, "floating-toolbar-vertical-restored", True, "orientation_flip_vertical"),
    ):
        tap(*toolbar_button_center(toolbar["b"], is_vert, "flip"), wait=1.0)
        ns = _snap_ns(sname)
        toolbar = find_node(ns, TOOLBAR_DESC_RE, ("desc",), PKG)
        if not toolbar or ((toolbar["h"] > toolbar["w"]) != expect_vert):
            fail(1, f"Toolbar orientation check failed for {sname}")
        _assert_no_qwerty(ns, f"Full QWERTY flashed during {sname}")
        RESULTS[rkey] = True

    adb("shell input text rambler"); time.sleep(0.6)
    tap(*toolbar_button_center(toolbar["b"], True, "backspace"), wait=0.9)
    ns = _snap_ns("after-toolbar-backspace")
    RESULTS["text_after_toolbar_backspace"] = txt = read_first_edit_text(ns, field_res)
    if txt != "ramble":
        fail(1, f"Expected 'ramble' after Toolbar backspace, got {txt!r}")
    _assert_no_qwerty(ns, "Full QWERTY appeared during Toolbar backspace")

    cycles, pills_seen = (3 if bangla_enabled else 1), []
    for idx in range(cycles):
        toolbar = find_node(ns, TOOLBAR_DESC_RE, ("desc",), PKG) or fail(1, f"Toolbar vanished before lang cycle {idx}")
        tap(*toolbar_button_center(toolbar["b"], True, "language"), wait=0.35)
        ns_fast = _snap_ns(f"toolbar-lang-fast-{idx}")
        pills_seen.extend(p for p in extract_mode_pills(ns_fast) if p not in pills_seen)
        _assert_no_qwerty(ns_fast, f"Full QWERTY popped immediately after language cycle {idx}")
        time.sleep(1.0)
        ns = _snap_ns(f"toolbar-lang-settled-{idx}")
        _assert_no_qwerty(ns, f"Full QWERTY popped after delayed language cycle {idx}")
        if not find_node(ns, TOOLBAR_DESC_RE, ("desc",), PKG):
            fail(1, f"Floating toolbar lost after language cycle {idx}")
    RESULTS["toolbar_lang_cycles_zero_flash"], RESULTS["mode_pills_seen"] = cycles, pills_seen

    sw, sh_px = get_screen_size()
    toolbar = find_node(ns, TOOLBAR_DESC_RE, ("desc",), PKG) or fail(1, "Toolbar missing before language wheel")
    lx, ly = toolbar_button_center(toolbar["b"], True, "language")
    radial_wheel_gesture(lx, ly, max(360, min(sw - 360, lx)), ly + 210, hold_secs=0.45, capture_name="toolbar-lang-wheel-open")
    time.sleep(2.0)
    _check("lang_wheel_add_languages_opened", find_node(_snap_ns("toolbar-add-languages-opened", "add-langs-anr"), r"Add keyboard", pkg=PKG),
           "Holding Toolbar Language button -> '+ Langs' did not open Gboard Languages tab")
    ns, toolbar = _back_until_overlay(TOOLBAR_DESC_RE, "after-add-languages", "Floating toolbar did not return after Languages screen")

    tap(*toolbar_button_center(toolbar["b"], True, "settings"), wait=1.8)
    _assert_gboard_home(_snap_ns("toolbar-settings-opened", "tb-set-anr"), "toolbar_settings_button_opened",
                        "Tapping Toolbar Settings gear did not open normal Gboard Settings home")
    ns, toolbar = _back_until_overlay(TOOLBAR_DESC_RE, "after-toolbar-settings", "Floating toolbar did not return after Settings")

    # Shrink to Circular Orb + Split Wings
    tap(*toolbar_button_center(toolbar["b"], True, "shrink"), wait=0.55)
    ns = _snap_ns("shrunk-orb-with-split-wings")
    orb = find_node(ns, ORB_DESC_RE, ("desc",), PKG)
    if not orb or abs(orb["w"] - orb["h"]) > 16 or orb["w"] > 320:
        fail(1, "Circular Orb missing or bad bounds: %r" % (orb["b"] if orb else None,))
    _assert_no_qwerty(ns, "Full QWERTY appeared when shrinking to Circular Orb")
    del_chip, send_chip = _both_wings(ns)
    RESULTS.update({"orb_bounds": list(orb["b"]), "orb_backspace_chip_visible": bool(del_chip), "orb_send_chip_visible": bool(send_chip)})
    _check("orb_split_wings_left_right", del_chip and send_chip and del_chip["cx"] < send_chip["cx"], "Expected ⌫ left wing and ↵ right wing out of the box")

    tap(del_chip["cx"], del_chip["cy"], wait=0.9)
    ns = _snap_ns("after-orb-chip-backspace")
    RESULTS["text_after_orb_chip_backspace"] = txt = read_first_edit_text(ns, field_res)
    if txt != "rambl":
        fail(1, f"Expected 'rambl' after Orb ⌫ chip tap, got {txt!r}")
    _assert_no_qwerty(ns, "Full QWERTY appeared after Orb ⌫ chip tap")

    adb("shell input keyevent 67 67 67 67"); time.sleep(0.45)
    tap(del_chip["cx"], del_chip["cy"], wait=0.85)
    ns = _snap_ns("orb-smart-wings-empty-auto-hidden")
    RESULTS["text_after_empty_delete"] = read_first_edit_text(ns, field_res)
    _check("orb_smart_wings_auto_hide_empty", _both_wings(ns) == (None, None), "Smart wings did not auto-hide on empty box")
    _assert_no_qwerty(ns, "Full QWERTY appeared when Smart wings folded")

    adb("shell input text hi"); time.sleep(0.55)
    _check("orb_smart_wings_auto_appear_on_text", all(_both_wings(_snap_ns("orb-smart-wings-reappeared-on-text"))), "Smart wings did not auto-appear on text")

    time.sleep(7.8)
    ns_idle = _snap_ns("orb-auto-hide-idle-folded")
    _check("orb_auto_hide_idle_folded", _both_wings(ns_idle) == (None, None), "Auto-hide did not fold split wings after 7.8s idle")
    matched = [n for n in ns_idle if n["cls"].endswith("EditText") and (n["res"] == field_res if field_res else n["focused"])]
    tap((matched[0] if matched else field)["cx"], (matched[0] if matched else field)["cy"], wait=0.75)
    ns = _snap_ns("orb-same-cursor-tap-woke-wings")
    _check("orb_same_cursor_tap_wakes_wings", all(_both_wings(ns)), "Same-cursor tap after Auto-Hide did not wake split wings")

    # Free 2D drag -> Right edge-dock -> vertical slide -> undock -> recenter
    orb = find_node(ns, ORB_DESC_RE, ("desc",), PKG) or fail(1, "Orb missing before 2D drag")
    tx, ty = (int(sw * 0.65), int(sh_px * 0.45)) if math.hypot(sw // 2 - orb["cx"], int(sh_px * 0.50) - orb["cy"]) < 140 else (sw // 2, int(sh_px * 0.50))
    fast_drag(orb["cx"], orb["cy"], tx, ty, duration_ms=260, wait=0.55)
    ns = _snap_ns("orb-after-drag")
    orb_moved = find_node(ns, ORB_DESC_RE, ("desc",), PKG) or fail(1, "Circular Orb disappeared after drag")
    dist = math.hypot(orb_moved["cx"] - orb["cx"], orb_moved["cy"] - orb["cy"])
    RESULTS["orb_drag_distance_px"] = round(dist, 1)
    if dist < 60:
        fail(1, f"Circular Orb did not move enough during drag (dist={dist:.1f}px)")
    _assert_no_qwerty(ns, "Full QWERTY appeared after dragging Orb")
    dm, sm = _both_wings(ns)
    _check("orb_centered_split_wings", dm and sm and dm["cx"] < orb_moved["cx"] < sm["cx"], "Centered Orb split wings did not flank Orb")

    fast_drag(orb_moved["cx"], orb_moved["cy"], sw - 1, orb_moved["cy"], duration_ms=220, wait=1.0)
    ns = _snap_ns("orb-edge-docked-right")
    handle = find_node(ns, EDGE_HANDLE_DESC_RE, ("desc",), PKG)
    _check("orb_edge_dock_right", handle and handle["b"][2] >= sw - 16 and not find_node(ns, ORB_DESC_RE, ("desc",), PKG), "Right edge-dock check failed")
    _assert_no_qwerty(ns, "Full QWERTY appeared when edge-docking Orb")

    fast_drag(handle["cx"], handle["cy"], handle["cx"], max(260, handle["cy"] - 220), duration_ms=260, wait=0.9)
    handle_slid = find_node(_snap_ns("orb-edge-docked-slid-up"), EDGE_HANDLE_DESC_RE, ("desc",), PKG)
    _check("edge_handle_vertical_slide", handle_slid and abs(handle_slid["cy"] - handle["cy"]) >= 50, "Vertical slide did not move docked handle")

    tap(handle_slid["cx"], handle_slid["cy"], wait=0.55)
    ns = _snap_ns("orb-undocked-from-right")
    orb_moved = find_node(ns, ORB_DESC_RE, ("desc",), PKG)
    _check("orb_edge_undock_tap", orb_moved and all(_both_wings(ns)), "Tapping docked Side Handle did not reopen Circular Orb + Split Wings")
    _assert_no_qwerty(ns, "Full QWERTY appeared after undocking Circular Orb")

    fast_drag(orb_moved["cx"], orb_moved["cy"], sw // 2, int(sh_px * 0.50), duration_ms=260, wait=0.9)
    orb_moved = find_node(_snap_ns("orb-recentered-for-wheel"), ORB_DESC_RE, ("desc",), PKG) or fail(1, "Orb lost while recentering")

    # GTA 5 Radial Wheel: 9 o'clock lang, 11 o'clock expand, left edge-dock, 1 o'clock settings, 6 o'clock full keyboard
    wheel_r, captured_wheel = max(160, int(round(orb_moved["w"] * 1.15))), False
    if bangla_enabled:
        radial_wheel_gesture(orb_moved["cx"], orb_moved["cy"], orb_moved["cx"] - wheel_r, orb_moved["cy"], hold_secs=0.45, capture_name="radial-wheel-open")
        captured_wheel = True; time.sleep(0.35)
        ns_fast = _snap_ns("orb-wheel-lang-fast")
        pills_seen.extend(p for p in extract_mode_pills(ns_fast) if p not in pills_seen)
        _assert_no_qwerty(ns_fast, "Full QWERTY popped immediately after Radial Wheel language switch")
        time.sleep(1.0)
        ns = _snap_ns("orb-wheel-lang-settled")
        _assert_no_qwerty(ns, "Full QWERTY popped after delayed Radial Wheel language switch")
        orb_moved = find_node(ns, ORB_DESC_RE, ("desc",), PKG) or fail(1, "Orb disappeared after wheel language switch")
        RESULTS["radial_wheel_lang_switch_zero_flash"], RESULTS["mode_pills_seen"] = True, pills_seen

    radial_wheel_gesture(orb_moved["cx"], orb_moved["cy"], orb_moved["cx"] - int(round(wheel_r * 0.45)), orb_moved["cy"] - int(round(wheel_r * 0.89)),
                         hold_secs=0.45, capture_name=None if captured_wheel else "radial-wheel-open")
    time.sleep(1.1)
    ns = _snap_ns("after-wheel-expand")
    toolbar = find_node(ns, TOOLBAR_DESC_RE, ("desc",), PKG) or fail(1, "Radial Wheel 11 o'clock did not expand to Toolbar")
    _assert_no_qwerty(ns, "Full QWERTY appeared after Radial Wheel Expand Toolbar")
    RESULTS["radial_wheel_expand_toolbar"] = True

    fast_drag(toolbar["cx"], toolbar["cy"], 1, toolbar["cy"], duration_ms=220, wait=1.0)
    ns = _snap_ns("toolbar-edge-docked-left")
    tb_handle = find_node(ns, EDGE_HANDLE_DESC_RE, ("desc",), PKG)
    _check("toolbar_edge_dock_left", tb_handle and tb_handle["b"][0] <= 16, "Pushing Toolbar into left edge did not dock left Side Handle")
    _assert_no_qwerty(ns, "Full QWERTY appeared when edge-docking Toolbar")

    fast_drag(tb_handle["cx"], tb_handle["cy"], tb_handle["cx"] + 160, tb_handle["cy"], duration_ms=180, wait=1.0)
    ns = _snap_ns("toolbar-undocked-swipe-in")
    toolbar = find_node(ns, TOOLBAR_DESC_RE, ("desc",), PKG) or fail(1, "Swiping inward from left handle did not reopen Toolbar")
    _assert_no_qwerty(ns, "Full QWERTY appeared after undocking Toolbar")
    RESULTS["toolbar_edge_undock_swipe"] = True

    tap(*toolbar_button_center(toolbar["b"], toolbar["h"] > toolbar["w"], "shrink"), wait=1.0)
    orb_end = find_node(_snap_ns("orb-before-wheel-settings"), ORB_DESC_RE, ("desc",), PKG) or fail(1, "Could not re-shrink to Orb")
    if not (380 <= orb_end["cx"] <= sw - 380 and 380 <= orb_end["cy"] <= sh_px - 380):
        fast_drag(orb_end["cx"], orb_end["cy"], sw // 2, int(sh_px * 0.50), duration_ms=240, wait=0.8)
        orb_end = find_node(_snap_ns("orb-recentered-for-settings"), ORB_DESC_RE, ("desc",), PKG) or fail(1, "Orb lost while recentering")

    radial_wheel_gesture(orb_end["cx"], orb_end["cy"], orb_end["cx"] + int(round(wheel_r * 0.45)), orb_end["cy"] - int(round(wheel_r * 0.89)), hold_secs=0.45)
    time.sleep(1.8)
    _assert_gboard_home(_snap_ns("orb-wheel-settings-opened", "orb-set-anr"), "radial_wheel_open_settings",
                        "Radial Wheel 1 o'clock did not open normal Gboard Settings home")
    _, orb_end = _back_until_overlay(ORB_DESC_RE, "after-orb-wheel-settings", "Circular Orb did not return after Settings")

    radial_wheel_gesture(orb_end["cx"], orb_end["cy"], orb_end["cx"], orb_end["cy"] + wheel_r, hold_secs=0.45)
    time.sleep(1.5)
    ns = _snap_ns("after-wheel-full-keyboard")
    RESULTS["restored_qwerty_keys"] = count_qwerty_keys(ns)
    _check("radial_wheel_restore_full_keyboard",
           RESULTS["restored_qwerty_keys"] >= 10 and not find_node(ns, ORB_DESC_RE, ("desc",), PKG) and not find_node(ns, TOOLBAR_DESC_RE, ("desc",), PKG),
           "Radial Wheel 6 o'clock did not cleanly restore Full QWERTY keyboard")

    verify_v4011_top_row_swipe_and_choice_apis(field_res)
    log("RESULT PASS")
    finish(0)


if __name__ == "__main__":
    try:
        main()
    except SystemExit:
        raise
    except Exception as exc:
        import traceback
        log("DRIVER EXCEPTION", traceback.format_exc())
        RESULTS["failure"] = "driver exception: %r" % exc
        finish(2)
