#!/usr/bin/env python3
"""Rambler Bangla Orb Mode 2.0 & UI end-to-end check (Android 15 emulator).

Verifies the real signed production APK live on a KVM-accelerated API 35 AVD:
  1. Registers, enables, and selects the Rambler Bangla IME.
  2. Launches RamblerEnhancementsActivity (`section=voice_orb`) to verify v40.10.0
     AI Brand Studio (1-Tap Gemini/Claude/Perplexity themes) & Orb Mode 3.1 controls
     (`Orb quick chips` defaulting to `Auto-hide`, `1-tap Enter wing`,
     `Swipe to dock on screen edge`, `Auto-dim`, `Idle Orb dim level` slider,
     `Magnetic edge snap`, and `Reset toolbar button order`).
  3. Attempts to add Bangla (Bangladesh) keyboards (`abc → বাংলা` MIX + `বাংলা`)
     via Gboard's Languages settings so multi-language switching is tested live.
  4. Opens a text field (Contacts "Create contact"), verifies stock QWERTY keys
     inflate normally, then opens the 4-square quick menu -> "Voice Toolbar".
  5. Asserts Full Floating Voice Toolbar appears and hides the full QWERTY keyboard.
  6. Tests Vertical <-> Horizontal orientation flip while keeping QWERTY hidden.
  7. Types live text, verifies Toolbar Backspace deletes 1 character.
  8. Cycles language via Toolbar language button and asserts zero-flash full
     keyboard suppression (immediate + delayed checks) and captures mode pills.
  9. Shrinks to Circular Orb Mode 3.1, verifies compact square bounds, twin quick
     chips (`Delete character` + `Enter`), live chip deletion, same-cursor tap wake
     after 7s Auto-Hide, and free 2D drag to screen center.
 10. Holds Circular Orb (> 185 ms) for GTA 5 Radial Wheel: tests wheel language
     switch (zero-flash), 12 o'clock Expand Toolbar, and 6 o'clock Full Keyboard
     restoration.
 11. Fails on any FATAL EXCEPTION, ANR, or ART VerifyError/LinkageError in logcat.

Every major step saves a screenshot + UI hierarchy dump to orb-artifacts/.
Exit code 0 = all checks passed; 1 = assertion failed; 2 = could not drive UI.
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

# Exact fractional button centers from RamblerFloatingVoiceToolbarView.java (v40.8.0 — 8 buttons):
# Vertical total height = 7 + 6 + (14+42+34+34+34+32+32+32+34) + 6 + 7 = 314 dp
VERTICAL_SLOT_FRACS = {
    "drag": 20.0 / 314.0,
    "mic": 48.0 / 314.0,
    "backspace": 86.0 / 314.0,
    "enter": 120.0 / 314.0,
    "language": 154.0 / 314.0,
    "settings": 187.0 / 314.0,
    "flip": 219.0 / 314.0,
    "shrink": 251.0 / 314.0,
    "keyboard": 284.0 / 314.0,
}

# Horizontal total width = 7 + 6 + (14+42+34+34+40+32+32+32+34) + 6 + 7 = 320 dp
HORIZONTAL_SLOT_FRACS = {
    "drag": 20.0 / 320.0,
    "mic": 48.0 / 320.0,
    "backspace": 86.0 / 320.0,
    "enter": 120.0 / 320.0,
    "language": 157.0 / 320.0,
    "settings": 193.0 / 320.0,
    "flip": 225.0 / 320.0,
    "shrink": 257.0 / 320.0,
    "keyboard": 290.0 / 320.0,
}

TOOLBAR_DESC_RE = r"Rambler Floating Voice Toolbar"
ORB_DESC_RE = r"Rambler Voice Orb"
EDGE_HANDLE_DESC_RE = r"Rambler docked handle"
BACKSPACE_CHIP_DESC_RE = r"^Delete character$"
SEND_CHIP_DESC_RE = r"^Enter$"
MODE_PILL_RE = re.compile(
    r"(MIX\s*·\s*Bangla\s*\+\s*English|বাংলা\s*·\s*Pure\s*Bangla|EN\s*·\s*English)",
    re.I,
)
QWERTY_LETTERS = set("qwertyuiopasdfghjklzxcvbnm")
BANGLA_KEY_RE = re.compile(r"^[\u0980-\u09FF]{1,2}$")
ART_ERROR_RE = re.compile(
    r"(VerifyError|Verifier rejected class|Rejecting class|Verification error|"
    r"Hard fail|LinkageError|IllegalAccessError|AbstractMethodError|"
    r"NoSuchMethodError|NoSuchFieldError|ClassNotFoundException)"
)
ART_SCOPE_RE = re.compile(
    r"(rambler|gboardpatches|pixelboard|inputmethod|dex2oat|"
    r"Verifier rejected class|Rejecting class)"
)


def log(*args):
    os.makedirs(OUT, exist_ok=True)
    msg = " ".join(str(x) for x in args)
    print(msg, flush=True)
    with open(os.path.join(OUT, "driver.log"), "a", encoding="utf-8") as fh:
        fh.write(msg + "\n")


def sh(cmd, check=False, timeout=60):
    proc = subprocess.run(cmd, shell=True, capture_output=True, text=True, timeout=timeout)
    if check and proc.returncode != 0:
        log("CMD FAIL", cmd, proc.stdout, proc.stderr)
    return proc.stdout


def adb(args, timeout=60):
    return sh("adb " + args, timeout=timeout)


def screencap_only(name):
    os.makedirs(OUT, exist_ok=True)
    STEP[0] += 1
    base = os.path.join(OUT, "%02d-%s" % (STEP[0], name))
    sh("adb exec-out screencap -p > '%s.png'" % base)
    return base + ".png"


def snap(name):
    os.makedirs(OUT, exist_ok=True)
    STEP[0] += 1
    base = os.path.join(OUT, "%02d-%s" % (STEP[0], name))
    sh("adb exec-out screencap -p > '%s.png'" % base)
    xml = ""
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
    out = []
    if not xml or "<hierarchy" not in xml:
        return out
    xml = xml[xml.index("<"):]
    end = xml.rfind(">")
    if end < 0:
        return out
    try:
        root = ET.fromstring(xml[: end + 1])
    except ET.ParseError as err:
        log("xml parse error", err)
        return out
    for n in root.iter("node"):
        b = re.findall(r"-?\d+", n.get("bounds", ""))
        if len(b) != 4:
            continue
        x1, y1, x2, y2 = map(int, b)
        out.append(
            {
                "text": n.get("text", ""),
                "desc": n.get("content-desc", ""),
                "cls": n.get("class", ""),
                "pkg": n.get("package", ""),
                "res": n.get("resource-id", ""),
                "focused": n.get("focused") == "true",
                "checked": n.get("checked") == "true",
                "selected": n.get("selected") == "true",
                "clickable": n.get("clickable") == "true",
                "enabled": n.get("enabled", "true") == "true",
                "b": (x1, y1, x2, y2),
                "w": max(0, x2 - x1),
                "h": max(0, y2 - y1),
                "cx": (x1 + x2) // 2,
                "cy": (y1 + y2) // 2,
            }
        )
    return out


def find_node(ns, pat, fields=("text", "desc"), pkg=None):
    rx = re.compile(pat, re.I)
    for n in ns:
        if pkg and n["pkg"] != pkg:
            continue
        if any(rx.search(n[f] or "") for f in fields):
            return n
    return None


def toolbar_button_center(bounds, vertical, button_name):
    x1, y1, x2, y2 = bounds
    if vertical:
        frac = VERTICAL_SLOT_FRACS[button_name]
        return (x1 + x2) // 2, int(round(y1 + (y2 - y1) * frac))
    frac = HORIZONTAL_SLOT_FRACS[button_name]
    return int(round(x1 + (x2 - x1) * frac)), (y1 + y2) // 2


def count_qwerty_keys(ns, pkg=PKG):
    """Count distinct visible full-keyboard character keys (Latin a-z or Bengali \u0980-\u09FF)."""
    seen = set()
    for n in ns:
        if n["pkg"] != pkg:
            continue
        if n["w"] <= 0 or n["h"] <= 0:
            continue
        for val in (n["text"], n["desc"]):
            cand = (val or "").strip().lower()
            if (len(cand) == 1 and cand in QWERTY_LETTERS) or BANGLA_KEY_RE.match(cand):
                seen.add(cand)
    return len(seen)


def extract_mode_pills(ns, pkg=PKG):
    pills = []
    for n in ns:
        if n["pkg"] != pkg:
            continue
        for val in (n["text"], n["desc"]):
            m = MODE_PILL_RE.search(val or "")
            if m and m.group(1) not in pills:
                pills.append(m.group(1))
    return pills


def scan_logcat_errors(logcat_text, pkg=PKG):
    lines = logcat_text.splitlines()
    fatal = bool(
        re.search(r"FATAL EXCEPTION[^\n]*\n(?:[^\n]*\n){0,5}[^\n]*Process:\s*" + re.escape(pkg), logcat_text)
    )
    anr = ("ANR in " + pkg) in logcat_text
    art_hits = []
    for idx, line in enumerate(lines):
        if not ART_ERROR_RE.search(line):
            continue
        window = "\n".join(lines[max(0, idx - 1) : min(len(lines), idx + 6)])
        if pkg in window or ART_SCOPE_RE.search(window):
            art_hits.append(line.strip())
    return {"fatal": fatal, "anr": anr, "art_errors": art_hits[:10]}


def get_screen_size():
    out = adb("shell wm size")
    m = re.search(r"(\d+)x(\d+)", out)
    if m:
        return int(m.group(1)), int(m.group(2))
    return 1080, 2340


def tap(x, y, wait=0.9):
    adb("shell input tap %d %d" % (x, y))
    time.sleep(wait)


def fast_drag(x1, y1, x2, y2, duration_ms=240, wait=1.0):
    adb("shell input swipe %d %d %d %d %d" % (x1, y1, x2, y2, duration_ms))
    time.sleep(wait)


def radial_wheel_gesture(cx, cy, tx, ty, hold_secs=0.45, capture_name=None, steps=6):
    adb("shell input motionevent DOWN %d %d" % (cx, cy))
    time.sleep(hold_secs)
    if capture_name:
        screencap_only(capture_name)
    for i in range(1, steps + 1):
        mx = cx + (tx - cx) * i // steps
        my = cy + (ty - cy) * i // steps
        adb("shell input motionevent MOVE %d %d" % (mx, my))
        time.sleep(0.05)
    time.sleep(0.15)
    adb("shell input motionevent UP %d %d" % (tx, ty))


def fail(code, why):
    log("RESULT FAIL:", why)
    RESULTS["failure"] = why
    finish(code)


def finish(code):
    os.makedirs(OUT, exist_ok=True)
    logcat_path = os.path.join(OUT, "logcat.txt")
    lc = ""
    try:
        sh("adb logcat -d -v threadtime > '%s'" % logcat_path, timeout=20)
        if os.path.exists(logcat_path):
            with open(logcat_path, encoding="utf-8", errors="replace") as fh:
                lc = fh.read()
    except Exception as exc:
        log("logcat capture skipped:", repr(exc))
    health = scan_logcat_errors(lc, PKG)
    RESULTS.update(health)
    if (health["fatal"] or health["anr"] or health["art_errors"]) and code == 0:
        code = 1
        RESULTS["failure"] = "fatal/anr/art error in logcat"
    RESULTS["exit"] = code
    with open(os.path.join(OUT, "results.json"), "w", encoding="utf-8") as fh:
        json.dump(RESULTS, fh, indent=2, ensure_ascii=False)
    log("RESULTS", json.dumps(RESULTS, ensure_ascii=False))
    print(
        "::notice title=orb-e2e results::"
        + json.dumps(RESULTS, ensure_ascii=False).replace("%", "%25"),
        flush=True,
    )
    orb_lines = [l[31:].strip() for l in lc.splitlines() if " RamblerVoiceOrb" in l][-8:]
    for line in orb_lines:
        print("::notice title=RamblerVoiceOrb::" + line[:400].replace("%", "%25"), flush=True)
    sys.exit(code)


def find_system_anr_action(ns):
    if not find_node(ns, r"(isn't responding|keeps stopping)"):
        return None
    return (
        find_node(ns, r"^Close app$", fields=("text",))
        or find_node(ns, r"^Wait$", fields=("text",))
        or find_node(ns, r"^OK$", fields=("text",))
    )


def dismiss_system_dialogs(ns, prefix="dismiss-dialog", max_attempts=4):
    for attempt in range(max_attempts):
        btn = find_system_anr_action(ns)
        if not btn:
            return ns
        log("dismissing system dialog via:", btn["text"])
        tap(btn["cx"], btn["cy"], wait=1.5)
        ns = parse_nodes(snap("%s-%d" % (prefix, attempt)))
    return ns


def configure_orb_settings():
    """Verify v40.8.0 Orb Mode 3.0 settings (Auto-hide default + Dim slider + Reorder reset + Side-Dock)."""
    adb("root")
    time.sleep(2)
    adb("wait-for-device")
    adb("shell settings put secure anr_show_background 0")
    adb("shell wm dismiss-keyguard")
    # Clear any cold-boot system ANR dialog (e.g. Pixel Launcher) before launching settings
    boot_ns = parse_nodes(snap("pre-launch"))
    dismiss_system_dialogs(boot_ns, prefix="pre-launch-anr")

    launch_cmd = (
        "shell am start -W -n %s/dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity "
        "--es section voice_orb" % PKG
    )
    out = adb(launch_cmd)
    log("orb_settings_launch:", out.strip().replace("\n", " | "))
    if re.search(r"(Error type|SecurityException|Exception occurred|unable to resolve intent)", out):
        fail(1, "Failed to launch RamblerEnhancementsActivity voice_orb section")
    time.sleep(2.5)
    ns = dismiss_system_dialogs(parse_nodes(snap("orb-settings")), prefix="orb-settings-anr")
    if not any(n["pkg"] == PKG for n in ns):
        adb(launch_cmd)
        time.sleep(2.5)
        ns = dismiss_system_dialogs(parse_nodes(snap("orb-settings-relaunch")), prefix="orb-settings-anr2")

    ai_brand_studio = (
        bool(find_node(ns, r"1-Tap AI Brand Themes", pkg=PKG))
        and bool(find_node(ns, r"Perplexity", pkg=PKG))
        and bool(find_node(ns, r"Gemini", pkg=PKG))
        and bool(find_node(ns, r"Claude", pkg=PKG))
        and bool(find_node(ns, r"Siri Aura", pkg=PKG))
        and bool(find_node(ns, r"Liquid Glass", pkg=PKG))
    )
    RESULTS["ai_brand_studio_visible"] = ai_brand_studio
    if not ai_brand_studio:
        fail(1, "v40.10.0 '1-Tap AI Brand Themes' (Perplexity/Gemini/Claude/Siri Aura/Liquid Glass) not visible in voice_orb settings")

    full_bar_glow_visible = bool(find_node(ns, r"Full-bar toolbar glow", pkg=PKG))
    settings_target_visible = bool(find_node(ns, r"Settings button opens", pkg=PKG))
    settings_target_gboard_default = bool(find_node(ns, r"^Gboard Settings$", pkg=PKG))
    chips_row = find_node(ns, r"Orb quick chips", pkg=PKG)
    w, h = get_screen_size()
    for scroll_idx in range(8):
        if chips_row and full_bar_glow_visible and settings_target_visible and settings_target_gboard_default:
            break
        # Gentle non-fling scroll so we never overshoot 'Settings button opens' on compact viewports
        adb("shell input swipe %d %d %d %d 650" % (w // 2, int(h * 0.72), w // 2, int(h * 0.42)))
        time.sleep(0.85)
        ns = dismiss_system_dialogs(
            parse_nodes(snap("orb-settings-scrolled-%d" % scroll_idx)),
            prefix="orb-scroll-anr",
        )
        full_bar_glow_visible = full_bar_glow_visible or bool(find_node(ns, r"Full-bar toolbar glow", pkg=PKG))
        settings_target_visible = settings_target_visible or bool(find_node(ns, r"Settings button opens", pkg=PKG))
        settings_target_gboard_default = settings_target_gboard_default or bool(find_node(ns, r"^Gboard Settings$", pkg=PKG))
        if not chips_row:
            chips_row = find_node(ns, r"Orb quick chips", pkg=PKG)
    RESULTS["full_bar_glow_toggle_visible"] = full_bar_glow_visible
    RESULTS["orb_settings_target_visible"] = settings_target_visible
    RESULTS["orb_settings_target_default_gboard"] = settings_target_gboard_default
    if not full_bar_glow_visible:
        fail(1, "v40.10.0 'Full-bar toolbar glow' toggle not found in voice_orb settings")
    if not settings_target_visible or not settings_target_gboard_default:
        fail(1, "v40.10.0 'Settings button opens' (default Gboard Settings) not found in voice_orb settings")
    RESULTS["orb_settings_controls_visible"] = bool(chips_row)
    if not chips_row:
        fail(1, "v40.9.0 'Orb quick chips' control not found in voice_orb settings")
    # v40.8.0+ defaults directly to 'Auto-hide' (Smart + auto-hide when idle) — verify out of the box!
    auto_default = bool(find_node(ns, r"^Auto-hide$", pkg=PKG))
    RESULTS["orb_chips_default_auto"] = auto_default
    if not auto_default:
        fail(1, "v40.9.0 'Orb quick chips' should default to 'Auto-hide'")
    RESULTS["orb_send_chip_toggle_visible"] = bool(find_node(ns, r"1-tap Enter wing", pkg=PKG))
    side_dock_visible = bool(find_node(ns, r"Swipe to dock on screen edge", pkg=PKG))
    idle_dim_visible = bool(find_node(ns, r"Auto-dim idle Orb", pkg=PKG))
    dim_slider_visible = bool(find_node(ns, r"Idle Orb dim level", pkg=PKG))
    edge_visible = bool(find_node(ns, r"Magnetic edge snap", pkg=PKG))
    reset_order_visible = bool(find_node(ns, r"Reset toolbar button order", pkg=PKG))
    for _scroll in range(6):
        if side_dock_visible and idle_dim_visible and dim_slider_visible and edge_visible and reset_order_visible:
            break
        adb("shell input swipe %d %d %d %d 300" % (w // 2, int(h * 0.76), w // 2, int(h * 0.24)))
        time.sleep(0.9)
        scroll_ns = dismiss_system_dialogs(
            parse_nodes(snap("orb-settings-edge-snap-%d" % _scroll)), prefix="orb-edge-anr"
        )
        side_dock_visible = side_dock_visible or bool(find_node(scroll_ns, r"Swipe to dock on screen edge", pkg=PKG))
        idle_dim_visible = idle_dim_visible or bool(find_node(scroll_ns, r"Auto-dim idle Orb", pkg=PKG))
        dim_slider_visible = dim_slider_visible or bool(find_node(scroll_ns, r"Idle Orb dim level", pkg=PKG))
        edge_visible = edge_visible or bool(find_node(scroll_ns, r"Magnetic edge snap", pkg=PKG))
        reset_order_visible = reset_order_visible or bool(find_node(scroll_ns, r"Reset toolbar button order", pkg=PKG))
    RESULTS["orb_side_dock_toggle_visible"] = side_dock_visible
    RESULTS["orb_idle_dim_toggle_visible"] = idle_dim_visible
    RESULTS["orb_dim_slider_visible"] = dim_slider_visible
    RESULTS["orb_edge_snap_toggle_visible"] = edge_visible
    RESULTS["toolbar_reset_order_visible"] = reset_order_visible
    if not side_dock_visible:
        fail(1, "v40.9.0 'Swipe to dock on screen edge' toggle not found in voice_orb settings")
    if not dim_slider_visible:
        fail(1, "v40.9.0 'Idle Orb dim level' slider not found in voice_orb settings")
    if not reset_order_visible:
        fail(1, "v40.9.0 'Reset toolbar button order' row not found in voice_orb settings")


def try_enable_bangla_keyboards():
    """Best-effort add Bangla (Bangladesh) MIX + Pure Bangla via Gboard Settings UI."""
    try:
        # Clear RamblerEnhancementsActivity from the task so LauncherActivity opens Gboard Settings.
        adb(
            "shell am start -W --activity-clear-task -n "
            "%s/com.google.android.libraries.inputmethod.launcher.LauncherActivity" % PKG
        )
        time.sleep(3.0)
        ns = dismiss_system_dialogs(parse_nodes(snap("gboard-settings-home")), prefix="gboard-home-anr")
        # Dismiss onboarding Done/Skip/Allow if shown
        for _ in range(4):
            if find_node(ns, r"^Languages$"):
                break
            btn = find_node(ns, r"^(Done|Skip|Get started|Continue|Allow|Next)$")
            if btn:
                tap(btn["cx"], btn["cy"], wait=2.0)
                ns = dismiss_system_dialogs(
                    parse_nodes(snap("gboard-settings-post-onboard")), prefix="gboard-onboard-anr"
                )
            else:
                break
        langs_row = find_node(ns, r"^Languages$")
        if not langs_row:
            RESULTS["bangla_setup"] = "skipped: Languages row not visible"
            return False
        tap(langs_row["cx"], langs_row["cy"], wait=1.5)
        ns = dismiss_system_dialogs(parse_nodes(snap("gboard-languages")), prefix="gboard-langs-anr")
        add_btn = find_node(ns, r"Add keyboard")
        if not add_btn:
            RESULTS["bangla_setup"] = "skipped: Add keyboard button not visible"
            return False
        tap(add_btn["cx"], add_btn["cy"], wait=1.5)
        ns = dismiss_system_dialogs(parse_nodes(snap("gboard-add-keyboard")), prefix="gboard-add-anr")
        search = (
            find_node(ns, r"search\s+language|^search$", fields=("text", "desc"), pkg=PKG)
            or find_node(ns, r"search", fields=("text", "desc", "res"), pkg=PKG)
        )
        if not search:
            RESULTS["bangla_setup"] = "skipped: search box not visible"
            return False
        tap(search["cx"], search["cy"], wait=1.0)
        adb("shell input text Bangla")
        time.sleep(1.5)
        ns = dismiss_system_dialogs(parse_nodes(snap("gboard-search-bangla")), prefix="gboard-search-anr")
        bn_bd = find_node(
            ns, r"বাংলা\s*\(বাংলাদেশ\)|Bangla\s*\(Bangladesh\)|Bengali\s*\(Bangladesh\)", pkg=PKG
        )
        if not bn_bd:
            # Hide IME if it covered search results, then retry
            adb("shell input keyevent 4")
            time.sleep(1.0)
            ns = dismiss_system_dialogs(parse_nodes(snap("gboard-search-bangla-back")), prefix="gboard-search-anr2")
            bn_bd = find_node(
                ns, r"বাংলা\s*\(বাংলাদেশ\)|Bangla\s*\(Bangladesh\)|Bengali\s*\(Bangladesh\)", pkg=PKG
            )
        if not bn_bd:
            RESULTS["bangla_setup"] = "skipped: Bangla (Bangladesh) not in search results"
            return False
        tap(bn_bd["cx"], bn_bd["cy"], wait=2.0)
        ns = dismiss_system_dialogs(parse_nodes(snap("gboard-bangla-layouts")), prefix="gboard-layouts-anr")
        # Ensure BOTH abc -> বাংলা (MIX) and বাংলা (Pure Bangla) are enabled
        mix_bn = find_node(ns, r"abc\s*[→\-]\s*বাংলা|Bangla\s*\(abc", fields=("text", "desc"))
        if mix_bn and not mix_bn["selected"] and not mix_bn["checked"]:
            tap(mix_bn["cx"], mix_bn["cy"], wait=0.8)
            ns = parse_nodes(snap("gboard-bangla-mix-selected"))
        pure_bn = find_node(ns, r"^বাংলা$|^Bangla$", fields=("text", "desc"))
        if pure_bn and not pure_bn["selected"] and not pure_bn["checked"]:
            tap(pure_bn["cx"], pure_bn["cy"], wait=0.8)
            ns = parse_nodes(snap("gboard-bangla-layouts-selected"))
        done_btn = find_node(ns, r"^Done$", fields=("text", "desc"))
        if not done_btn:
            RESULTS["bangla_setup"] = "skipped: Done button not visible on layout picker"
            return False
        tap(done_btn["cx"], done_btn["cy"], wait=1.5)
        after_ns = dismiss_system_dialogs(parse_nodes(snap("gboard-languages-after")), prefix="gboard-after-anr")
        has_bn = bool(find_node(after_ns, r"Bangla|Bengali|বাংলা"))
        RESULTS["bangla_setup"] = "enabled" if has_bn else "unconfirmed"
        return has_bn
    except Exception as err:
        log("try_enable_bangla_keyboards warning:", repr(err))
        RESULTS["bangla_setup"] = "skipped: %r" % err
        return False


def open_text_field():
    adb("shell am start -W -a android.intent.action.INSERT -t vnd.android.cursor.dir/contact")
    for attempt in range(12):
        time.sleep(3)
        ns = parse_nodes(snap("field-%d" % attempt))
        anr = find_node(ns, r"isn't responding")
        if anr:
            wait_btn = find_node(ns, r"^wait$", fields=("text",))
            log("system ANR dialog:", anr["text"])
            if wait_btn:
                tap(wait_btn["cx"], wait_btn["cy"], wait=1.0)
            adb("shell am start -W -a android.intent.action.INSERT -t vnd.android.cursor.dir/contact")
            continue
        edits = [n for n in ns if n["cls"].endswith("EditText") and n["pkg"] != PKG]
        log("field attempt", attempt, "edits", len(edits))
        if edits:
            field = find_node(edits, r"^first name$", fields=("text",)) or edits[0]
            tap(field["cx"], field["cy"], wait=1.5)
            return field
    return None


def read_first_edit_text(ns, target_res=None):
    edits = [n for n in ns if n["cls"].endswith("EditText") and n["pkg"] != PKG]
    if target_res:
        for e in edits:
            if e["res"] == target_res:
                return e["text"]
    for e in edits:
        if e["focused"]:
            return e["text"]
    return edits[0]["text"] if edits else ""


STRIP_EXCLUDED_RE = re.compile(
    r"^(open|close)\s+features\s+menu$|^voice\s+(typing|input|toolbar)$|"
    r"dictat|use\s+voice|back\s+to\s+keyboard|close\s+menu|hide\s+keyboard|"
    r"^(back|done|edit|dismiss|close|search)$",
    re.I,
)
PANEL_EXCLUDED_RE = re.compile(r"^(back|close|done|edit|dismiss)$", re.I)


def _prefer_tile_node(candidate, existing):
    if existing is None:
        return True
    cand_rank = (candidate["clickable"], bool(candidate["desc"]), candidate["w"] * candidate["h"])
    prev_rank = (existing["clickable"], bool(existing["desc"]), existing["w"] * existing["h"])
    return cand_rank > prev_rank


def find_toolbar_strip_icons(ns, more_btn, screen_w, pkg=PKG):
    """Return deduplicated draggable access-point icons currently sitting on Gboard's top strip."""
    if not more_btn:
        return []
    strip_cy = more_btn["cy"]
    y_tol = max(45, more_btn["h"] // 2 + 12)
    min_x = more_btn["b"][2] - 8
    max_x = max(min_x + 80, screen_w - 110)
    max_icon_w = max(280, int(screen_w * 0.42))
    by_label = {}
    for n in ns:
        if n["pkg"] != pkg:
            continue
        if n["w"] < 36 or n["h"] < 36 or n["w"] > max_icon_w:
            continue
        if abs(n["cy"] - strip_cy) > y_tol:
            continue
        if n["b"][0] < min_x or n["b"][2] > max_x:
            continue
        label = (n["desc"] or n["text"] or "").strip()
        if not label or STRIP_EXCLUDED_RE.search(label):
            continue
        key = label.lower()
        if _prefer_tile_node(n, by_label.get(key)):
            item = dict(n)
            item["label"] = label
            by_label[key] = item
    return sorted(by_label.values(), key=lambda item: item["cx"])


def find_menu_panel_icons(ns, more_btn, screen_w=1080, pkg=PKG):
    """Return deduplicated access-point tiles visible inside Gboard's 4-square menu panel."""
    if not more_btn:
        return []
    panel_top = more_btn["b"][3] + 8
    max_tile_w = max(380, int(screen_w * 0.48))
    by_label = {}
    for n in ns:
        if n["pkg"] != pkg:
            continue
        if n["w"] < 36 or n["h"] < 36 or n["w"] > max_tile_w:
            continue
        if n["b"][1] < panel_top:
            continue
        label = (n["desc"] or n["text"] or "").strip()
        if not label or PANEL_EXCLUDED_RE.search(label):
            continue
        key = label.lower()
        if _prefer_tile_node(n, by_label.get(key)):
            item = dict(n)
            item["label"] = label
            by_label[key] = item
    return sorted(by_label.values(), key=lambda item: (item["cy"], item["cx"]))


def verify_toolbar_strip_drag_remove(ns, more_btn):
    """Verify dragging an icon OFF Gboard's top toolbar strip into the 4-square menu AND back onto the strip."""
    sw, sh = get_screen_size()
    strip_anchor = find_node(ns, r"^(open|close)\s+features\s+menu$", pkg=PKG) or more_btn
    strip_before = find_toolbar_strip_icons(ns, strip_anchor, sw)
    panel_before = find_menu_panel_icons(ns, strip_anchor, screen_w=sw)
    RESULTS["toolbar_strip_icons_before"] = [i["label"] for i in strip_before]
    log("toolbar_strip_icons_before:", RESULTS["toolbar_strip_icons_before"])
    if not strip_before:
        fail(1, "No draggable icons found on Gboard top toolbar strip to test drag-to-remove")
    if not panel_before:
        fail(1, "No tiles found inside Gboard 4-square features menu panel")

    target = strip_before[0]
    target_label = target["label"]
    RESULTS["toolbar_strip_drag_target"] = target_label
    panel_min_y = min(i["b"][1] for i in panel_before)
    panel_max_y = max(i["b"][3] for i in panel_before)
    drop_x = sw // 2
    drop_y = max(strip_anchor["b"][3] + 180, min(sh - 120, (panel_min_y + panel_max_y) // 2))

    log("Dragging strip icon %r from (%d,%d) down to panel (%d,%d)" % (
        target_label, target["cx"], target["cy"], drop_x, drop_y
    ))
    radial_wheel_gesture(
        target["cx"],
        target["cy"],
        drop_x,
        drop_y,
        hold_secs=0.75,
        capture_name="strip-drag-removing",
        steps=10,
    )
    time.sleep(1.0)
    ns_after = parse_nodes(snap("strip-after-drag-remove"))
    strip_after = find_toolbar_strip_icons(ns_after, strip_anchor, sw)
    panel_after = find_menu_panel_icons(ns_after, strip_anchor, screen_w=sw)
    strip_after_labels = [i["label"] for i in strip_after]
    RESULTS["toolbar_strip_icons_after_remove"] = strip_after_labels
    log("toolbar_strip_icons_after_remove:", strip_after_labels)
    removed_from_strip = target_label.lower() not in {lbl.lower() for lbl in strip_after_labels}
    RESULTS["toolbar_strip_icon_removed"] = removed_from_strip
    if not removed_from_strip:
        fail(
            1,
            "Dragging %r off Gboard's top toolbar strip into the 4-square menu failed — icon stayed on top strip (%r)"
            % (target_label, strip_after_labels),
        )

    scrolled_panel = False
    moved_tile = next((i for i in panel_after if i["label"].lower() == target_label.lower()), None)
    if not moved_tile:
        # Scroll panel gently in case the dropped tile landed below the fold
        scrolled_panel = True
        adb("shell input swipe %d %d %d %d 300" % (sw // 2, int(sh * 0.85), sw // 2, int(sh * 0.62)))
        time.sleep(0.9)
        ns_after = parse_nodes(snap("strip-after-drag-remove-scrolled"))
        panel_after = find_menu_panel_icons(ns_after, strip_anchor, screen_w=sw)
        moved_tile = next((i for i in panel_after if i["label"].lower() == target_label.lower()), None)
    if not moved_tile:
        fail(1, "Removed strip icon %r not found inside 4-square menu panel" % target_label)

    # Press in the upper icon-holder zone of the panel tile so AccessPointDragPopupView's icon
    # anchor tracks the finger cleanly into AccessPointsBar without vertical overshoot above bar.top.
    readd_start_y = moved_tile["b"][1] + max(24, moved_tile["h"] // 3)
    readd_target_y = strip_anchor["cy"] + 6
    log("Dragging %r back from panel (%d,%d) onto top strip (%d,%d)" % (
        target_label, moved_tile["cx"], readd_start_y, target["cx"], readd_target_y
    ))
    radial_wheel_gesture(
        moved_tile["cx"],
        readd_start_y,
        target["cx"],
        readd_target_y,
        hold_secs=0.75,
        capture_name="strip-drag-readding",
        steps=10,
    )
    time.sleep(1.0)
    ns_readded = parse_nodes(snap("strip-after-drag-readd"))
    strip_readded = find_toolbar_strip_icons(ns_readded, strip_anchor, sw)
    strip_readded_labels = [i["label"] for i in strip_readded]
    RESULTS["toolbar_strip_icons_after_readd"] = strip_readded_labels
    readded = target_label.lower() in {lbl.lower() for lbl in strip_readded_labels}
    RESULTS["toolbar_strip_icon_readded"] = readded
    if not readded:
        fail(
            1,
            "Dragging %r back from 4-square menu onto Gboard's top toolbar strip failed (%r)"
            % (target_label, strip_readded_labels),
        )
    if scrolled_panel:
        # Scroll panel back to top so subsequent searches for Voice Toolbar start from row 1
        adb("shell input swipe %d %d %d %d 300" % (sw // 2, int(sh * 0.62), sw // 2, int(sh * 0.88)))
        time.sleep(0.8)
        ns_readded = parse_nodes(snap("strip-after-drag-readd-scroll-top"))
    return ns_readded


def open_floating_voice_toolbar(field):
    tap(field["cx"], field["cy"], wait=1.2)
    ns = parse_nodes(snap("baseline-qwerty"))
    baseline_keys = count_qwerty_keys(ns)
    RESULTS["baseline_qwerty_keys"] = baseline_keys
    if baseline_keys < 10:
        fail(2, "Baseline stock QWERTY keyboard did not appear (keys=%d)" % baseline_keys)

    more = find_node(ns, r"open features menu", pkg=PKG)
    if more:
        tap(more["cx"], more["cy"], wait=1.2)
        ns = parse_nodes(snap("features-menu"))
        ns = verify_toolbar_strip_drag_remove(ns, more)
    else:
        fail(2, "Could not find 'open features menu' button on Gboard toolbar")

    vt = find_node(ns, r"^Voice Toolbar$", pkg=PKG)
    if not vt:
        # Scroll the features grid down, then back up if needed, in case Voice Toolbar sits off-fold
        w, h = get_screen_size()
        adb("shell input swipe %d %d %d %d 300" % (w // 2, int(h * 0.85), w // 2, int(h * 0.62)))
        time.sleep(1.0)
        ns = parse_nodes(snap("features-menu-scrolled"))
        vt = find_node(ns, r"^Voice Toolbar$", pkg=PKG)
        if not vt:
            adb("shell input swipe %d %d %d %d 300" % (w // 2, int(h * 0.62), w // 2, int(h * 0.88)))
            time.sleep(1.0)
            ns = parse_nodes(snap("features-menu-scrolled-up"))
            vt = find_node(ns, r"^Voice Toolbar$", pkg=PKG)
    if not vt:
        fail(1, "'Voice Toolbar' access point not found in Gboard quick menu")

    tap(vt["cx"], vt["cy"], wait=1.5)
    ns = parse_nodes(snap("floating-toolbar-vertical"))
    toolbar = find_node(ns, TOOLBAR_DESC_RE, fields=("desc",), pkg=PKG)
    if not toolbar:
        fail(1, "Rambler Floating Voice Toolbar did not appear after tapping Voice Toolbar")
    qwerty_after = count_qwerty_keys(ns)
    RESULTS["toolbar_initial_bounds"] = list(toolbar["b"])
    RESULTS["toolbar_initial_qwerty_keys"] = qwerty_after
    if qwerty_after != 0:
        fail(1, "Full QWERTY keyboard remained visible in Floating Toolbar mode (keys=%d)" % qwerty_after)
    return toolbar


def main():
    os.makedirs(OUT, exist_ok=True)
    ime = ""
    for _ in range(20):
        ime = sh("adb shell ime list -a -s | tr -d '\\r' | grep -m1 '^%s/'" % PKG).strip()
        if ime:
            break
        time.sleep(3)
    if not ime:
        fail(2, "IME not registered")
    adb("shell ime enable " + ime)
    adb("shell ime set " + ime)
    adb("logcat -c")

    # 1. Verify v40.5.0 Orb settings & enable Always-visible twin quick chips
    configure_orb_settings()

    # 2. Best-effort enable Bangla (Bangladesh) MIX + Pure Bangla for multi-lang checks
    bangla_enabled = try_enable_bangla_keyboards()
    RESULTS["bangla_enabled"] = bangla_enabled

    # 3. Open text field and enter Floating Voice Toolbar
    field = open_text_field()
    if not field:
        fail(2, "No EditText field found")
    field_res = field["res"]
    toolbar = open_floating_voice_toolbar(field)

    # 4. Verify Vertical <-> Horizontal orientation flip (zero QWERTY leakage)
    is_vert = toolbar["h"] > toolbar["w"]
    if not is_vert:
        fail(1, "Expected default vertical toolbar (h > w), got %dx%d" % (toolbar["w"], toolbar["h"]))
    fx, fy = toolbar_button_center(toolbar["b"], True, "flip")
    tap(fx, fy, wait=1.0)
    ns = parse_nodes(snap("floating-toolbar-horizontal"))
    toolbar = find_node(ns, TOOLBAR_DESC_RE, fields=("desc",), pkg=PKG)
    if not toolbar or toolbar["w"] <= toolbar["h"]:
        fail(1, "Toolbar did not flip to horizontal orientation")
    if count_qwerty_keys(ns) != 0:
        fail(1, "Full QWERTY keyboard flashed after flipping to horizontal")
    RESULTS["orientation_flip_horizontal"] = True

    fx, fy = toolbar_button_center(toolbar["b"], False, "flip")
    tap(fx, fy, wait=1.0)
    ns = parse_nodes(snap("floating-toolbar-vertical-restored"))
    toolbar = find_node(ns, TOOLBAR_DESC_RE, fields=("desc",), pkg=PKG)
    if not toolbar or toolbar["h"] <= toolbar["w"]:
        fail(1, "Toolbar did not flip back to vertical orientation")
    RESULTS["orientation_flip_vertical"] = True

    # 5. Type live text and verify Toolbar Backspace deletes 1 character
    adb("shell input text rambler")
    time.sleep(0.6)
    bx, by = toolbar_button_center(toolbar["b"], True, "backspace")
    tap(bx, by, wait=0.9)
    ns = parse_nodes(snap("after-toolbar-backspace"))
    txt = read_first_edit_text(ns, field_res)
    RESULTS["text_after_toolbar_backspace"] = txt
    if txt != "ramble":
        fail(1, "Expected 'ramble' after Toolbar backspace, got %r" % txt)
    if count_qwerty_keys(ns) != 0:
        fail(1, "Full QWERTY keyboard appeared during Toolbar backspace")

    # 6. Language cycle + zero-flash full keyboard suppression (immediate + delayed)
    cycles = 3 if bangla_enabled else 1
    pills_seen = []
    for idx in range(cycles):
        toolbar = find_node(ns, TOOLBAR_DESC_RE, fields=("desc",), pkg=PKG)
        if not toolbar:
            fail(1, "Floating toolbar vanished before language cycle %d" % idx)
        lx, ly = toolbar_button_center(toolbar["b"], True, "language")
        adb("shell input tap %d %d" % (lx, ly))
        time.sleep(0.35)
        ns_fast = parse_nodes(snap("toolbar-lang-fast-%d" % idx))
        pills_seen.extend(p for p in extract_mode_pills(ns_fast) if p not in pills_seen)
        if count_qwerty_keys(ns_fast) != 0:
            fail(1, "Full QWERTY keyboard popped up immediately after language cycle %d!" % idx)
        time.sleep(1.0)
        ns = parse_nodes(snap("toolbar-lang-settled-%d" % idx))
        if count_qwerty_keys(ns) != 0:
            fail(1, "Full QWERTY keyboard popped up after delayed language switch pass %d!" % idx)
        if not find_node(ns, TOOLBAR_DESC_RE, fields=("desc",), pkg=PKG):
            fail(1, "Floating toolbar lost after language cycle %d" % idx)
    RESULTS["toolbar_lang_cycles_zero_flash"] = cycles
    RESULTS["mode_pills_seen"] = pills_seen

    # 6b. Toolbar Language button hold -> 6 o'clock "+ Langs" launches Gboard Languages tab directly!
    sw_tb, _sh_tb = get_screen_size()
    toolbar = find_node(ns, TOOLBAR_DESC_RE, fields=("desc",), pkg=PKG)
    lx, ly = toolbar_button_center(toolbar["b"], True, "language")
    # Compute clamped wheel center X (126dp ~ 360px inset) so 6 o'clock drag lands dead-center on "+ Langs"
    wheel_cx_est = max(360, min(sw_tb - 360, lx))
    radial_wheel_gesture(lx, ly, wheel_cx_est, ly + 210, hold_secs=0.45, capture_name="toolbar-lang-wheel-open")
    time.sleep(2.0)
    ns_add_langs = dismiss_system_dialogs(parse_nodes(snap("toolbar-add-languages-opened")), prefix="add-langs-anr")
    add_kbd_btn = find_node(ns_add_langs, r"Add keyboard", pkg=PKG)
    RESULTS["lang_wheel_add_languages_opened"] = bool(add_kbd_btn)
    if not add_kbd_btn:
        fail(1, "Holding Toolbar Language button -> 6 o'clock '+ Langs' did not open Gboard Languages tab (Add keyboard not found)")
    toolbar = None
    for back_try in range(3):
        adb("shell input keyevent 4")
        time.sleep(1.1)
        ns = parse_nodes(snap("after-add-languages-back-%d" % back_try))
        toolbar = find_node(ns, TOOLBAR_DESC_RE, fields=("desc",), pkg=PKG)
        if toolbar:
            break
        field_back = find_node(ns, r"EditText", fields=("cls",))
        if field_back:
            tap(field_back["cx"], field_back["cy"], wait=1.0)
            ns = parse_nodes(snap("after-add-languages-refocus-%d" % back_try))
            toolbar = find_node(ns, TOOLBAR_DESC_RE, fields=("desc",), pkg=PKG)
            if toolbar:
                break
    if not toolbar:
        fail(1, "Floating toolbar did not return after closing Gboard Languages screen")

    # 6c. v40.10.0: Toolbar Settings gear button defaults to normal Gboard Settings home!
    gx, gy = toolbar_button_center(toolbar["b"], True, "settings")
    tap(gx, gy, wait=1.8)
    ns_tb_set = dismiss_system_dialogs(parse_nodes(snap("toolbar-settings-opened")), prefix="tb-set-anr")
    tb_set_ok = bool(find_node(
        ns_tb_set,
        r"Preferences|Theme|Text correction|Glide typing|Voice typing|Patches",
        pkg=PKG,
    )) and not bool(find_node(ns_tb_set, r"Live border preview", pkg=PKG))
    RESULTS["toolbar_settings_button_opened"] = tb_set_ok
    if not tb_set_ok:
        fail(1, "Tapping Toolbar Settings gear did not open normal Gboard Settings home")
    toolbar = None
    for back_try in range(3):
        adb("shell input keyevent 4")
        time.sleep(1.1)
        ns = parse_nodes(snap("after-toolbar-settings-back-%d" % back_try))
        toolbar = find_node(ns, TOOLBAR_DESC_RE, fields=("desc",), pkg=PKG)
        if toolbar:
            break
        field_back = find_node(ns, r"EditText", fields=("cls",))
        if field_back:
            tap(field_back["cx"], field_back["cy"], wait=1.0)
            ns = parse_nodes(snap("after-toolbar-settings-refocus-%d" % back_try))
            toolbar = find_node(ns, TOOLBAR_DESC_RE, fields=("desc",), pkg=PKG)
            if toolbar:
                break
    if not toolbar:
        fail(1, "Floating toolbar did not return after closing Gboard Settings")

    # 7. Shrink to Circular Orb Mode 3.0 + verify default Auto-hide blooms Split Wings ([ ⌫ ] ( 🎙️ ) [ ➤ ])
    toolbar = find_node(ns, TOOLBAR_DESC_RE, fields=("desc",), pkg=PKG)
    sx, sy = toolbar_button_center(toolbar["b"], True, "shrink")
    tap(sx, sy, wait=0.55)
    ns = parse_nodes(snap("shrunk-orb-with-split-wings"))
    orb = find_node(ns, ORB_DESC_RE, fields=("desc",), pkg=PKG)
    if not orb:
        fail(1, "Circular Rambler Voice Orb did not appear after tapping Shrink")
    if abs(orb["w"] - orb["h"]) > 16 or orb["w"] > 320:
        fail(1, "Circular Orb has unexpected bounds: %dx%d" % (orb["w"], orb["h"]))
    if count_qwerty_keys(ns) != 0:
        fail(1, "Full QWERTY keyboard appeared when shrinking to Circular Orb")
    del_chip = find_node(ns, BACKSPACE_CHIP_DESC_RE, fields=("desc",), pkg=PKG)
    send_chip = find_node(ns, SEND_CHIP_DESC_RE, fields=("desc",), pkg=PKG)
    RESULTS["orb_bounds"] = list(orb["b"])
    RESULTS["orb_backspace_chip_visible"] = bool(del_chip)
    RESULTS["orb_send_chip_visible"] = bool(send_chip)
    if not del_chip:
        fail(1, "Orb 'Delete character' left wing not immediately visible out of the box")
    if not send_chip:
        fail(1, "Orb 'Enter' right wing not immediately visible out of the box")
    RESULTS["orb_split_wings_left_right"] = bool(del_chip["cx"] < send_chip["cx"])
    if not RESULTS["orb_split_wings_left_right"]:
        fail(
            1,
            "Expected ⌫ on LEFT and ↵ on RIGHT, got del_cx=%d enter_cx=%d"
            % (del_chip["cx"], send_chip["cx"]),
        )

    # Tap ⌫ left wing -> deletes one more char ('ramble' -> 'rambl')
    tap(del_chip["cx"], del_chip["cy"], wait=0.9)
    ns = parse_nodes(snap("after-orb-chip-backspace"))
    txt = read_first_edit_text(ns, field_res)
    RESULTS["text_after_orb_chip_backspace"] = txt
    if txt != "rambl":
        fail(1, "Expected 'rambl' after Orb ⌫ chip tap, got %r" % txt)
    if count_qwerty_keys(ns) != 0:
        fail(1, "Full QWERTY keyboard appeared after Orb ⌫ chip tap")

    # 7b. Smart Dynamic Wings auto-hide on empty box & auto-appear on new text!
    # Delete first 4 chars of 'rambl' via KEYCODE_DEL (never risks tapping through to Contacts UI),
    # then tap the live ⌫ wing once for the final character 'r' -> box becomes empty -> wings auto-fold!
    adb("shell input keyevent 67 67 67 67")
    time.sleep(0.45)
    tap(del_chip["cx"], del_chip["cy"], wait=0.85)
    ns = parse_nodes(snap("orb-smart-wings-empty-auto-hidden"))
    empty_txt = read_first_edit_text(ns, field_res)
    del_after_empty = find_node(ns, BACKSPACE_CHIP_DESC_RE, fields=("desc",), pkg=PKG)
    send_after_empty = find_node(ns, SEND_CHIP_DESC_RE, fields=("desc",), pkg=PKG)
    RESULTS["text_after_empty_delete"] = empty_txt
    RESULTS["orb_smart_wings_auto_hide_empty"] = (del_after_empty is None and send_after_empty is None)
    if not RESULTS["orb_smart_wings_auto_hide_empty"]:
        fail(
            1,
            "Smart wings did not auto-hide when box became empty (txt=%r, del=%s, send=%s)"
            % (empty_txt, bool(del_after_empty), bool(send_after_empty)),
        )
    if count_qwerty_keys(ns) != 0:
        fail(1, "Full QWERTY keyboard appeared when Smart wings folded on empty box")

    # Re-enter text via Android IME -> Smart wings MUST automatically bloom right back out!
    adb("shell input text hi")
    time.sleep(0.55)
    ns = parse_nodes(snap("orb-smart-wings-reappeared-on-text"))
    del_reappeared = find_node(ns, BACKSPACE_CHIP_DESC_RE, fields=("desc",), pkg=PKG)
    send_reappeared = find_node(ns, SEND_CHIP_DESC_RE, fields=("desc",), pkg=PKG)
    RESULTS["orb_smart_wings_auto_appear_on_text"] = bool(del_reappeared and send_reappeared)
    if not RESULTS["orb_smart_wings_auto_appear_on_text"]:
        fail(
            1,
            "Smart wings did not auto-appear after text entered field (del=%s, send=%s)"
            % (bool(del_reappeared), bool(send_reappeared)),
        )

    # 7c. v40.9.0 Auto-Hide after 7s idle -> tapping EXACT SAME cursor spot wakes both wings back up!
    time.sleep(7.8)
    ns_idle = parse_nodes(snap("orb-auto-hide-idle-folded"))
    del_idle = find_node(ns_idle, BACKSPACE_CHIP_DESC_RE, fields=("desc",), pkg=PKG)
    enter_idle = find_node(ns_idle, SEND_CHIP_DESC_RE, fields=("desc",), pkg=PKG)
    RESULTS["orb_auto_hide_idle_folded"] = (del_idle is None and enter_idle is None)
    if not RESULTS["orb_auto_hide_idle_folded"]:
        fail(
            1,
            "Auto-hide did not fold split wings after 7.8s idle (del=%s, enter=%s)"
            % (bool(del_idle), bool(enter_idle)),
        )
    # Re-resolve live EditText bounds from ns_idle and tap center of the "hi" field so cursor
    # stays at exact offset (2, 2) without risking right-edge clear icons or an edge-parked Orb!
    if field_res:
        matched_field = [n for n in ns_idle if n["res"] == field_res and n["cls"].endswith("EditText")]
        live_field = matched_field[0] if matched_field else None
    else:
        matched_field = [n for n in ns_idle if n["cls"].endswith("EditText") and n["focused"]]
        live_field = matched_field[0] if matched_field else None
    tap_target = live_field if live_field else field
    tap(tap_target["cx"], tap_target["cy"], wait=0.75)
    ns = parse_nodes(snap("orb-same-cursor-tap-woke-wings"))
    del_woke = find_node(ns, BACKSPACE_CHIP_DESC_RE, fields=("desc",), pkg=PKG)
    enter_woke = find_node(ns, SEND_CHIP_DESC_RE, fields=("desc",), pkg=PKG)
    RESULTS["orb_same_cursor_tap_wakes_wings"] = bool(del_woke and enter_woke)
    if not RESULTS["orb_same_cursor_tap_wakes_wings"]:
        fail(
            1,
            "Tapping exact same cursor spot after Auto-Hide did not wake split wings (del=%s, enter=%s)"
            % (bool(del_woke), bool(enter_woke)),
        )

    # 8. Free 2D drag of Circular Orb to center of screen & verify symmetrical [ ⌫ ] ( 🎙️ ) [ ↵ ]
    orb = find_node(ns, ORB_DESC_RE, fields=("desc",), pkg=PKG)
    sw, sh_px = get_screen_size()
    target_x = sw // 2
    target_y = int(sh_px * 0.50)
    if math.hypot(target_x - orb["cx"], target_y - orb["cy"]) < 140:
        target_x = int(sw * 0.65)
        target_y = int(sh_px * 0.45)
    fast_drag(orb["cx"], orb["cy"], target_x, target_y, duration_ms=260, wait=0.55)
    ns = parse_nodes(snap("orb-after-drag"))
    orb_moved = find_node(ns, ORB_DESC_RE, fields=("desc",), pkg=PKG)
    if not orb_moved:
        fail(1, "Circular Orb disappeared after drag")
    moved_dist = math.hypot(orb_moved["cx"] - orb["cx"], orb_moved["cy"] - orb["cy"])
    RESULTS["orb_drag_distance_px"] = round(moved_dist, 1)
    if moved_dist < 60:
        fail(1, "Circular Orb did not move enough during drag (dist=%.1fpx)" % moved_dist)
    if count_qwerty_keys(ns) != 0:
        fail(1, "Full QWERTY keyboard appeared after dragging Orb")
    del_mid = find_node(ns, BACKSPACE_CHIP_DESC_RE, fields=("desc",), pkg=PKG)
    send_mid = find_node(ns, SEND_CHIP_DESC_RE, fields=("desc",), pkg=PKG)
    if not del_mid or not send_mid or not (del_mid["cx"] < orb_moved["cx"] < send_mid["cx"]):
        fail(1, "Centered Orb split wings did not flank Orb (left ⌫ < orb < right ↵)")
    RESULTS["orb_centered_split_wings"] = True

    # 8b. Swipe-to-Edge Side-Dock Handle (Orb -> Right edge -> vertical slide -> Tap to reopen!)
    fast_drag(orb_moved["cx"], orb_moved["cy"], sw - 1, orb_moved["cy"], duration_ms=220, wait=1.0)
    ns = parse_nodes(snap("orb-edge-docked-right"))
    handle = find_node(ns, EDGE_HANDLE_DESC_RE, fields=("desc",), pkg=PKG)
    if not handle:
        fail(1, "Swiping Circular Orb into right screen edge did not dock Side Handle")
    if handle["b"][2] < sw - 16:
        fail(1, "Right-docked handle not flush against right bezel: bounds=%r" % (handle["b"],))
    if find_node(ns, ORB_DESC_RE, fields=("desc",), pkg=PKG):
        fail(1, "Circular Orb remained visible while edge-docked")
    if count_qwerty_keys(ns) != 0:
        fail(1, "Full QWERTY keyboard appeared when edge-docking Orb")
    RESULTS["orb_edge_dock_right"] = True

    # Vertical slide along right edge
    old_h_cy = handle["cy"]
    fast_drag(handle["cx"], old_h_cy, handle["cx"], max(260, old_h_cy - 220), duration_ms=260, wait=0.9)
    ns = parse_nodes(snap("orb-edge-docked-slid-up"))
    handle_slid = find_node(ns, EDGE_HANDLE_DESC_RE, fields=("desc",), pkg=PKG)
    if not handle_slid or abs(handle_slid["cy"] - old_h_cy) < 50:
        fail(1, "Vertical slide along screen edge did not move docked handle")
    RESULTS["edge_handle_vertical_slide"] = True

    # Tap docked handle -> reopens Circular Orb + Split Wings cleanly!
    tap(handle_slid["cx"], handle_slid["cy"], wait=0.55)
    ns = parse_nodes(snap("orb-undocked-from-right"))
    orb_moved = find_node(ns, ORB_DESC_RE, fields=("desc",), pkg=PKG)
    if not orb_moved:
        fail(1, "Tapping docked Side Handle did not reopen Circular Orb")
    if not find_node(ns, BACKSPACE_CHIP_DESC_RE, fields=("desc",), pkg=PKG) or not find_node(
        ns, SEND_CHIP_DESC_RE, fields=("desc",), pkg=PKG
    ):
        fail(1, "Split wings did not reappear after undocking Circular Orb")
    if count_qwerty_keys(ns) != 0:
        fail(1, "Full QWERTY keyboard appeared after undocking Circular Orb")
    RESULTS["orb_edge_undock_tap"] = True

    # Re-center Orb for Radial Wheel checks
    fast_drag(orb_moved["cx"], orb_moved["cy"], sw // 2, int(sh_px * 0.50), duration_ms=260, wait=0.9)
    ns = parse_nodes(snap("orb-recentered-for-wheel"))
    orb_moved = find_node(ns, ORB_DESC_RE, fields=("desc",), pkg=PKG)
    if not orb_moved:
        fail(1, "Circular Orb lost while recentering for Radial Wheel")

    # 9. GTA 5 Radial Wheel: zero-flash language switch (left 9 o'clock wedge when Bangla enabled)
    wheel_radius = max(160, int(round(orb_moved["w"] * 1.15)))
    captured_wheel = False
    if bangla_enabled:
        radial_wheel_gesture(
            orb_moved["cx"],
            orb_moved["cy"],
            orb_moved["cx"] - wheel_radius,
            orb_moved["cy"],
            hold_secs=0.45,
            capture_name="radial-wheel-open",
        )
        captured_wheel = True
        time.sleep(0.35)
        ns_fast = parse_nodes(snap("orb-wheel-lang-fast"))
        for p in extract_mode_pills(ns_fast):
            if p not in pills_seen:
                pills_seen.append(p)
        if count_qwerty_keys(ns_fast) != 0:
            fail(1, "Full QWERTY keyboard popped up immediately after Radial Wheel language switch!")
        time.sleep(1.0)
        ns = parse_nodes(snap("orb-wheel-lang-settled"))
        if count_qwerty_keys(ns) != 0:
            fail(1, "Full QWERTY keyboard popped up after delayed Radial Wheel language switch!")
        orb_moved = find_node(ns, ORB_DESC_RE, fields=("desc",), pkg=PKG)
        if not orb_moved:
            fail(1, "Circular Orb disappeared after Radial Wheel language switch")
        RESULTS["radial_wheel_lang_switch_zero_flash"] = True
        RESULTS["mode_pills_seen"] = pills_seen

    # 10. GTA 5 Radial Wheel: 11 o'clock (top-left) Expand Toolbar (top area split: Toolbar | Settings)
    radial_wheel_gesture(
        orb_moved["cx"],
        orb_moved["cy"],
        orb_moved["cx"] - int(round(wheel_radius * 0.45)),
        orb_moved["cy"] - int(round(wheel_radius * 0.89)),
        hold_secs=0.45,
        capture_name=None if captured_wheel else "radial-wheel-open",
    )
    time.sleep(1.1)
    ns = parse_nodes(snap("after-wheel-expand"))
    toolbar = find_node(ns, TOOLBAR_DESC_RE, fields=("desc",), pkg=PKG)
    if not toolbar:
        fail(1, "Radial Wheel 11 o'clock did not expand Circular Orb back to Floating Toolbar")
    if count_qwerty_keys(ns) != 0:
        fail(1, "Full QWERTY keyboard appeared after Radial Wheel Expand Toolbar")
    RESULTS["radial_wheel_expand_toolbar"] = True

    # 10b. Push Full Floating Voice Toolbar into LEFT screen edge -> docks flush left -> swipe in reopens Toolbar!
    fast_drag(toolbar["cx"], toolbar["cy"], 1, toolbar["cy"], duration_ms=220, wait=1.0)
    ns = parse_nodes(snap("toolbar-edge-docked-left"))
    tb_handle = find_node(ns, EDGE_HANDLE_DESC_RE, fields=("desc",), pkg=PKG)
    if not tb_handle or tb_handle["b"][0] > 16:
        fail(1, "Pushing Full Floating Toolbar into left edge did not dock left Side Handle")
    if count_qwerty_keys(ns) != 0:
        fail(1, "Full QWERTY keyboard appeared when edge-docking Floating Toolbar")
    RESULTS["toolbar_edge_dock_left"] = True

    fast_drag(tb_handle["cx"], tb_handle["cy"], tb_handle["cx"] + 160, tb_handle["cy"], duration_ms=180, wait=1.0)
    ns = parse_nodes(snap("toolbar-undocked-swipe-in"))
    toolbar = find_node(ns, TOOLBAR_DESC_RE, fields=("desc",), pkg=PKG)
    if not toolbar:
        fail(1, "Swiping inward from left-docked handle did not reopen Full Floating Toolbar")
    if count_qwerty_keys(ns) != 0:
        fail(1, "Full QWERTY keyboard appeared after undocking Floating Toolbar")
    RESULTS["toolbar_edge_undock_swipe"] = True

    # 11. Shrink back -> Radial Wheel 1 o'clock (top-right) opens Settings, then 6 o'clock restores Full Keyboard
    sx, sy = toolbar_button_center(toolbar["b"], toolbar["h"] > toolbar["w"], "shrink")
    tap(sx, sy, wait=1.0)
    ns = parse_nodes(snap("orb-before-wheel-settings"))
    orb_end = find_node(ns, ORB_DESC_RE, fields=("desc",), pkg=PKG)
    if not orb_end:
        fail(1, "Could not re-shrink to Circular Orb before Radial Wheel Settings / Full Keyboard tests")
    # Center orb safely inside 380px margin so edge-clamping never shifts 1 o'clock wheel center
    if orb_end["cx"] > sw - 380 or orb_end["cx"] < 380 or orb_end["cy"] < 380 or orb_end["cy"] > sh_px - 380:
        fast_drag(orb_end["cx"], orb_end["cy"], sw // 2, int(sh_px * 0.50), duration_ms=240, wait=0.8)
        ns = parse_nodes(snap("orb-recentered-for-settings"))
        orb_end = find_node(ns, ORB_DESC_RE, fields=("desc",), pkg=PKG)
    radial_wheel_gesture(
        orb_end["cx"],
        orb_end["cy"],
        orb_end["cx"] + int(round(wheel_radius * 0.45)),
        orb_end["cy"] - int(round(wheel_radius * 0.89)),
        hold_secs=0.45,
    )
    time.sleep(1.8)
    ns_orb_set = dismiss_system_dialogs(parse_nodes(snap("orb-wheel-settings-opened")), prefix="orb-set-anr")
    # v40.10.0: Settings (⚙) defaults to normal Gboard Settings home (home-only items, never stuck on Languages)
    gboard_set_ok = bool(find_node(
        ns_orb_set,
        r"Preferences|Theme|Text correction|Glide typing|Voice typing|Patches",
        pkg=PKG,
    )) and not bool(find_node(ns_orb_set, r"Live border preview", pkg=PKG))
    RESULTS["radial_wheel_open_settings"] = gboard_set_ok
    if not gboard_set_ok:
        fail(1, "Radial Wheel 1 o'clock did not open normal Gboard Settings home")
    orb_end = None
    for back_try in range(3):
        adb("shell input keyevent 4")
        time.sleep(1.1)
        ns = parse_nodes(snap("after-orb-wheel-settings-back-%d" % back_try))
        orb_end = find_node(ns, ORB_DESC_RE, fields=("desc",), pkg=PKG)
        if orb_end:
            break
        field_back = find_node(ns, r"EditText", fields=("cls",))
        if field_back:
            tap(field_back["cx"], field_back["cy"], wait=1.0)
            ns = parse_nodes(snap("orb-before-full-kb-%d" % back_try))
            orb_end = find_node(ns, ORB_DESC_RE, fields=("desc",), pkg=PKG)
            if orb_end:
                break
    if not orb_end:
        fail(1, "Circular Orb did not return after closing Voice Orb Settings")
    radial_wheel_gesture(
        orb_end["cx"],
        orb_end["cy"],
        orb_end["cx"],
        orb_end["cy"] + wheel_radius,
        hold_secs=0.45,
    )
    time.sleep(1.5)
    ns = parse_nodes(snap("after-wheel-full-keyboard"))
    restored_keys = count_qwerty_keys(ns)
    RESULTS["restored_qwerty_keys"] = restored_keys
    if restored_keys < 10:
        fail(1, "Radial Wheel 6 o'clock did not restore Full QWERTY keyboard (keys=%d)" % restored_keys)
    if find_node(ns, ORB_DESC_RE, fields=("desc",), pkg=PKG) or find_node(
        ns, TOOLBAR_DESC_RE, fields=("desc",), pkg=PKG
    ):
        fail(1, "Floating Voice overlay remained visible after restoring Full Keyboard")
    RESULTS["radial_wheel_restore_full_keyboard"] = True

    # 12. v40.11.0: Snippets & Scripts — Top-Row Swipe (#138) + Choice Pop-up APIs (#139) live E2E!
    verify_v4011_top_row_swipe_and_choice_apis(field_res)

    log("RESULT PASS")
    finish(0)


def verify_v4011_top_row_swipe_and_choice_apis(field_res):
    """Live Android 15 verification of restored Top-Row Swipe (#138) and Choice APIs (#139)."""
    w, h = get_screen_size()
    # Open Gboard Settings -> Patches -> Keyboard -> Typing Tools & Gestures -> Snippets & Scripts
    adb(
        "shell am start -W --activity-clear-task -n "
        "%s/com.google.android.libraries.inputmethod.launcher.LauncherActivity" % PKG
    )
    time.sleep(2.4)
    ns = dismiss_system_dialogs(parse_nodes(snap("v4011-gboard-home")), prefix="v4011-home-anr")

    def tap_row_with_scroll(pattern, label, max_scrolls=6):
        cur_ns = dismiss_system_dialogs(parse_nodes(snap("v4011-find-%s-0" % label)), prefix="v4011-anr")
        for s_idx in range(max_scrolls + 1):
            node = find_node(cur_ns, pattern, pkg=PKG)
            if node:
                tap(node["cx"], node["cy"], wait=1.5)
                return True
            if s_idx < max_scrolls:
                adb("shell input swipe %d %d %d %d 450" % (w // 2, int(h * 0.74), w // 2, int(h * 0.34)))
                time.sleep(0.8)
                cur_ns = dismiss_system_dialogs(
                    parse_nodes(snap("v4011-find-%s-%d" % (label, s_idx + 1))),
                    prefix="v4011-anr",
                )
        return False

    if not tap_row_with_scroll(r"^Patches$", "patches"):
        fail(1, "v40.11.0 E2E: Could not open Patches row from Gboard Settings")
    if not tap_row_with_scroll(r"Typing Tools", "typing-tools"):
        # Older group layout nests Typing Tools under Keyboard
        if not tap_row_with_scroll(r"^Keyboard$", "keyboard") or not tap_row_with_scroll(
            r"Typing Tools", "typing-tools-nested"
        ):
            fail(1, "v40.11.0 E2E: Could not navigate to Typing Tools & Gestures")
    if not tap_row_with_scroll(r"Snippets\s*&\s*Scripts", "snippets-scripts"):
        fail(1, "v40.11.0 E2E: Could not open Snippets & Scripts settings screen")

    # Verify Top-row horizontal swipe toggle is visible (match summary to skip non-clickable section header!)
    swipe_node = None
    ns_ss = dismiss_system_dialogs(parse_nodes(snap("v4011-snippets-top")), prefix="v4011-ss-anr")
    for s_idx in range(5):
        swipe_node = find_node(ns_ss, r"Swipe horizontally across the top row", pkg=PKG)
        if swipe_node:
            break
        adb("shell input swipe %d %d %d %d 450" % (w // 2, int(h * 0.74), w // 2, int(h * 0.36)))
        time.sleep(0.8)
        ns_ss = dismiss_system_dialogs(
            parse_nodes(snap("v4011-snippets-scroll-%d" % s_idx)), prefix="v4011-ss-anr"
        )
    RESULTS["top_row_swipe_toggle_visible"] = bool(swipe_node)
    if not swipe_node:
        fail(1, "v40.11.0 E2E: 'Top-row horizontal swipe' toggle not found in Snippets & Scripts")
    tap(swipe_node["cx"], swipe_node["cy"], wait=1.0)
    ns_ss_on = dismiss_system_dialogs(parse_nodes(snap("v4011-snippets-swipe-on")), prefix="v4011-on-anr")
    swipe_group_node = find_node(ns_ss_on, r"Top-row swipe group", pkg=PKG)
    if not swipe_group_node:
        adb("shell input swipe %d %d %d %d 400" % (w // 2, int(h * 0.72), w // 2, int(h * 0.45)))
        time.sleep(0.7)
        ns_ss_on = dismiss_system_dialogs(parse_nodes(snap("v4011-snippets-swipe-on-scroll")), prefix="v4011-on-anr")
        swipe_group_node = find_node(ns_ss_on, r"Top-row swipe group", pkg=PKG)
    swipe_group_enabled = bool(swipe_group_node and swipe_group_node.get("enabled", True))
    RESULTS["top_row_swipe_group_selector_visible"] = swipe_group_enabled
    if not swipe_group_enabled:
        fail(1, "v40.12.0 E2E: 'Top-row swipe group' selector missing or still disabled after toggling swipe ON")
    tap(swipe_group_node["cx"], swipe_group_node["cy"], wait=1.0)
    ns_group_sheet = dismiss_system_dialogs(parse_nodes(snap("v4012-swipe-group-sheet")), prefix="v4012-sheet-anr")
    default_opt = find_node(ns_group_sheet, r"Default\s*\(", pkg=PKG)
    all_opt = find_node(ns_group_sheet, r"All groups \(first 10\)", pkg=PKG)
    RESULTS["top_row_swipe_group_sheet_verified"] = bool(default_opt and all_opt)
    if not (default_opt and all_opt):
        fail(1, "v40.12.0 E2E: 'Top-row swipe group' selector sheet missing Default/All groups options")
    tap(default_opt["cx"], default_opt["cy"], wait=0.9)
    ns_ss_on = dismiss_system_dialogs(parse_nodes(snap("v4012-swipe-group-selected")), prefix="v4012-sel-anr")
    qwerty_node = find_node(ns_ss_on, r"English QWERTY", pkg=PKG)
    if not qwerty_node:
        adb("shell input swipe %d %d %d %d 400" % (w // 2, int(h * 0.72), w // 2, int(h * 0.45)))
        time.sleep(0.7)
        ns_ss_on = dismiss_system_dialogs(parse_nodes(snap("v4012-swipe-qwerty-scroll")), prefix="v4012-qwerty-anr")
        qwerty_node = find_node(ns_ss_on, r"English QWERTY", pkg=PKG)
    qwerty_enabled = bool(qwerty_node and qwerty_node.get("enabled", True))
    RESULTS["top_row_swipe_layout_toggles_visible"] = qwerty_enabled
    if not qwerty_enabled:
        fail(1, "v40.11.0 E2E: 'English QWERTY' layout toggle missing or still disabled after toggling swipe ON")

    # Verify #139 Choice Pop-up APIs in Host API Reference & Examples
    if not tap_row_with_scroll(r"Host API|JavaScript API", "host-apis"):
        fail(1, "v40.11.0 E2E: Could not open JavaScript Host API Reference screen")
    ns_api = dismiss_system_dialogs(parse_nodes(snap("v4011-host-apis")), prefix="v4011-api-anr")
    found_single = bool(find_node(ns_api, r"showSingleChoice", pkg=PKG))
    found_multi = bool(find_node(ns_api, r"showMultiChoice", pkg=PKG))
    for s_idx in range(6):
        if found_single and found_multi:
            break
        adb("shell input swipe %d %d %d %d 420" % (w // 2, int(h * 0.76), w // 2, int(h * 0.28)))
        time.sleep(0.75)
        ns_api = dismiss_system_dialogs(
            parse_nodes(snap("v4011-host-apis-scroll-%d" % s_idx)), prefix="v4011-api-anr"
        )
        found_single = found_single or bool(find_node(ns_api, r"showSingleChoice", pkg=PKG))
        found_multi = found_multi or bool(find_node(ns_api, r"showMultiChoice", pkg=PKG))
    RESULTS["choice_popup_apis_in_docs"] = bool(found_single and found_multi)
    if not (found_single and found_multi):
        fail(1, "v40.11.0 E2E: showSingleChoice/showMultiChoice missing from Host API Reference")
    adb("shell input keyevent 4")
    time.sleep(1.0)

    if not tap_row_with_scroll(r"JavaScript Examples|Examples", "examples"):
        fail(1, "v40.11.0 E2E: Could not open JavaScript Examples screen")
    ns_ex = dismiss_system_dialogs(parse_nodes(snap("v4011-examples")), prefix="v4011-ex-anr")
    found_prompt_ex = bool(find_node(ns_ex, r"Interactive Study / AI Prompt", pkg=PKG))
    for s_idx in range(8):
        if found_prompt_ex:
            break
        adb("shell input swipe %d %d %d %d 420" % (w // 2, int(h * 0.76), w // 2, int(h * 0.28)))
        time.sleep(0.75)
        ns_ex = dismiss_system_dialogs(
            parse_nodes(snap("v4011-examples-scroll-%d" % s_idx)), prefix="v4011-ex-anr"
        )
        found_prompt_ex = found_prompt_ex or bool(
            find_node(ns_ex, r"Interactive Study / AI Prompt", pkg=PKG)
        )
    RESULTS["choice_popup_example_visible"] = found_prompt_ex
    if not found_prompt_ex:
        fail(1, "v40.11.0 E2E: 'Interactive Study / AI Prompt' starter example missing")

    # Return to Contacts text field and test LIVE Top-Row Horizontal Swipe (Q..P <-> 😀..😊)!
    field_live = open_text_field()
    if not field_live:
        fail(1, "v40.11.0 E2E: Could not reopen text field for live Top-Row Swipe test")
    live_field_res = field_live.get("res") or field_res
    ns_kb = parse_nodes(snap("v4011-kb-before-top-swipe"))
    q_key = find_node(ns_kb, r"^q$", fields=("desc", "text"), pkg=PKG)
    t_key = find_node(ns_kb, r"^t$", fields=("desc", "text"), pkg=PKG)
    for lang_try in range(4):
        if q_key and t_key:
            break
        globe = find_node(
            ns_kb,
            r"switch\s+to\s+next\s+language|next\s+language|language|globe",
            fields=("desc", "text"),
            pkg=PKG,
        )
        if not globe:
            break
        tap(globe["cx"], globe["cy"], wait=0.9)
        ns_kb = parse_nodes(snap("v4011-kb-lang-cycle-%d" % lang_try))
        q_key = find_node(ns_kb, r"^q$", fields=("desc", "text"), pkg=PKG)
        t_key = find_node(ns_kb, r"^t$", fields=("desc", "text"), pkg=PKG)
    if not q_key or not t_key:
        fail(1, "v40.11.0 E2E: Stock QWERTY top-row keys 'q'/'t' not found before swipe")
    # Horizontal swipe along top row from 'q' to 't' -> flips top row to custom emojis!
    adb(
        "shell input swipe %d %d %d %d 220"
        % (q_key["cx"], q_key["cy"], t_key["cx"], q_key["cy"])
    )
    time.sleep(0.85)
    ns_custom = parse_nodes(snap("v4011-kb-after-top-swipe-custom"))
    emoji_key = find_node(ns_custom, r"😀|😁|😂", fields=("text", "desc"), pkg=PKG)
    RESULTS["top_row_swipe_flipped_to_custom"] = bool(emoji_key)
    if not emoji_key:
        fail(1, "v40.11.0 E2E: Swiping top row (q->t) did not flip top row to custom emojis")
    # Tap the custom emoji key -> commits emoji into text box!
    tap(emoji_key["cx"], emoji_key["cy"], wait=0.75)
    ns_after_emoji = parse_nodes(snap("v4011-kb-after-emoji-tap"))
    txt_after_emoji = read_first_edit_text(ns_after_emoji, live_field_res)
    RESULTS["top_row_swipe_emoji_committed"] = any(e in txt_after_emoji for e in ("😀", "😁", "😂"))
    if not RESULTS["top_row_swipe_emoji_committed"]:
        fail(
            1,
            "v40.11.0 E2E: Tapping custom top-row emoji did not commit emoji (text=%r)"
            % txt_after_emoji,
        )
    # Swipe top row back (t -> q) -> restores stock QWERTY top row!
    adb(
        "shell input swipe %d %d %d %d 220"
        % (t_key["cx"], q_key["cy"], q_key["cx"], q_key["cy"])
    )
    time.sleep(0.85)
    ns_stock_again = parse_nodes(snap("v4011-kb-after-top-swipe-back"))
    q_restored = find_node(ns_stock_again, r"^q$", fields=("desc", "text"), pkg=PKG)
    RESULTS["top_row_swipe_flipped_back_to_stock"] = bool(q_restored)
    if not q_restored:
        fail(1, "v40.11.0 E2E: Swiping top row back did not restore stock QWERTY keys")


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
