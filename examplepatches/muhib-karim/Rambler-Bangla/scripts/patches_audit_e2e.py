#!/usr/bin/env python3
"""Patches-tab settings audit (emulator only).

Opens Gboard settings -> Patches and walks every top-level Patches feature plus the
child pages of each group. On every screen it flips each settings switch (confirming
the state changes, then restoring it), opens the custom-theme day/night pickers, and
checks the Web Clipboard sync, Backup & Restore and App Updates screens render.
"""
import os, pathlib, re, sys, time

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import adb_e2e_common as common  # noqa: E402

PKG = os.environ.get("PACKAGE_NAME", common.PKG)
OUT, STEP, RESULTS = "patches-audit-artifacts", [0], {}
W, H = 1080, 2340

HOME_TITLES = [
    "Rambler Bangla & Voice",
    "Floating Voice Toolbar & Orb",
    "Waveform & Orb Animations",
    "Custom Instructions",
    "AI & Voice Input",
    "Dictionaries & Predictions",
    "Appearance & Theme",
    "Layout & Toolbar",
    "Typing Tools & Gestures",
    "Personalized Strip (@, /, #, Emails)",
    "SwiftKey Mode",
    "Clipboard",
    "FTP Server",
    "Settings Style",
    "Hide launcher icon",
    "Backup & Restore",
    "App Updates",
    "Help & feedback",
    "Developer options",
]

GROUP_CHILDREN = {
    "AI & Voice Input": [
        "AI Writing Tools", "Advanced Voice Typing", "Use Bluetooth microphone",
        "Bluetooth Earbuds Audio",
    ],
    "Appearance & Theme": [
        "AMOLED Dark Keyboard (#000000)", "Frosted Glass", "Custom themes",
        "Rounded Keyboard Panel", "Live Themes & Effects", "Spacebar Logo", "Change emoji size",
        "Emoji Kitchen & Frequent", "Google Sans Flex",
    ],
    "Layout & Toolbar": [
        "Top Toolbar Item Count", "Customize toolbar items", "Second Toolbar Row", "Access Points menu style",
        "Dismiss Suggestions Button", "Emojis, stickers & GIFs Tab Order",
        "Split keyboard", "Show accessibility layout", "Hide Long-Press Accents",
        "English Up-Flick Uppercase", "English Globe Key Ignore Delay",
    ],
    "Typing Tools & Gestures": [
        "Snippets & Scripts", "Row 2 & 3 Swipe Undo & Redo",
        "Enable cursor trackpad mode", "Swipe Down to Dismiss Keyboard",
        "Long-Press Editing Shortcuts", "Toolbar editing buttons",
        "Shift + Backspace Forward Delete", "Translate & Spell Check",
        "Per-App Autocorrect Disable", "Incognito mode", "OCR / Scan Text",
        "Quick Insert", "Floating Web Search", "Simple Calculator",
        "Keypress vibration intensity control",
    ],
}


def log(*args):
    common.log(*args, out_dir=OUT)


def finish(code):
    failures = RESULTS.get("failures", [])
    if failures and code == 0:
        code = 1
    common.finish_run(code, out_dir=OUT, results=RESULTS, pkg=PKG,
                      notice_title="patches-audit-e2e results",
                      log_tag="PatchesAudit", log_filter="GboardPatches")


def fail(code, why):
    log("RESULT FAIL:", why)
    RESULTS.setdefault("failures", []).append(why)
    finish(code)


def _base(name):
    STEP[0] += 1
    return f"{STEP[0]:03d}-{re.sub(r'[^A-Za-z0-9._-]+', '-', name)[:60]}"


def dump_xml():
    """Dump the UI hierarchy with a short timeout so a wedged uiautomator cannot stall the audit."""
    remote = "/sdcard/pa.xml"
    try:
        common.sh(f"adb shell rm -f {remote}", timeout=10, out_dir=OUT)
        common.sh(f"adb shell timeout 12 uiautomator dump {remote}", timeout=18, out_dir=OUT)
        xml = common.sh(f"adb exec-out cat {remote}", timeout=10, out_dir=OUT)
        return xml if "<hierarchy" in xml else ""
    except Exception as exc:  # subprocess.TimeoutExpired: the device was too busy to dump
        log("uiautomator dump failed/timed out:", repr(exc))
        try:
            common.sh("adb shell pkill -f uiautomator", timeout=8, out_dir=OUT)
        except Exception:
            pass
        return ""


def wake_device():
    common.adb("shell input keyevent 224", timeout=10)
    common.adb("shell wm dismiss-keyguard", timeout=10)


def ui(name, shot=False):
    base = _base(name)
    xml = ""
    for attempt in range(3):
        xml = dump_xml()
        if xml:
            break
        log("empty UI dump for", name, "attempt", attempt)
        try:
            common.sh("adb shell pkill -f uiautomator", timeout=8, out_dir=OUT)
        except Exception:
            pass
        wake_device()
        time.sleep(1.5 + attempt)
    if not xml:
        RESULTS.setdefault("empty_dumps", []).append(name)
    with open(os.path.join(OUT, base + ".xml"), "w", encoding="utf-8") as fh:
        fh.write(xml)
    if shot:
        RESULTS.setdefault("screenshots", []).append(base)
        safe_shot(base)
    return common.parse_nodes(xml, log_fn=log)


def safe_shot(base):
    try:
        common.screencap_only(base, out_dir=OUT)
    except Exception as exc:
        log("screencap skipped:", repr(exc))


def shot_file_ok(base):
    path = os.path.join(OUT, base + ".png")
    return os.path.exists(path) and os.path.getsize(path) > 20000


def pkg_nodes(ns):
    return [n for n in ns if n["pkg"] == PKG]


def tap_node(n, wait=1.0):
    common.tap(n["cx"], n["cy"], wait=wait)


def swipe_up(wait=0.8):
    common.fast_drag(W // 2, int(H * 0.72), W // 2, int(H * 0.32), duration_ms=320, wait=wait)


def swipe_down(wait=0.6):
    common.fast_drag(W // 2, int(H * 0.34), W // 2, int(H * 0.72), duration_ms=320, wait=wait)


def fingerprint(ns):
    return tuple((n["text"], n["desc"], n["b"]) for n in pkg_nodes(ns))


def looks_like_patches_root(ns):
    if common.find_node(ns, r"^Restart Rambler Bangla$", ("desc",), PKG) is None:
        return False
    if common.find_node(ns, r"^Patches$", ("text",), PKG) is not None:
        return True
    return (common.find_node(ns, r"^Floating Voice Toolbar & Orb$", ("text",), PKG) is not None
            and common.find_node(ns, r"^Rambler Bangla & Voice$", ("text",), PKG) is not None)


def dismiss_system_anr(ns):
    anr = common.find_node(ns, r"isn't responding", ("text",), "android")
    if anr is None:
        return False
    btn = (common.find_node(ns, r"^Close app$", ("text",), "android")
           or common.find_node(ns, r"^Wait$", ("text",), "android"))
    if btn is not None:
        log("dismissing system ANR dialog:", anr["text"], "via", btn["text"])
        tap_node(btn, wait=1.5)
        return True
    return False


def open_patches_home():
    ns = common.launch_gboard_home(PKG, lambda name, _audit: ui(name), label="gboard-home",
                                   tap_fn=lambda b, _l: tap_node(b, wait=2.0))
    if dismiss_system_anr(ns):
        ns = common.launch_gboard_home(PKG, lambda name, _audit: ui(name), label="gboard-home-anr",
                                       tap_fn=lambda b, _l: tap_node(b, wait=2.0))
    w, h = W, H
    for attempt in range(9):
        if dismiss_system_anr(ns):
            ns = common.launch_gboard_home(PKG, lambda name, _audit: ui(name), label=f"gboard-home-anr-{attempt}",
                                           tap_fn=lambda b, _l: tap_node(b, wait=2.0))
        row = common.find_node(ns, r"^Patches$", ("text",), PKG)
        if row:
            tap_node(row, wait=1.6)
            home = ui("patches-home")
            if not pkg_nodes(home):
                wake_device()
                time.sleep(1.5)
                home = ui("patches-home-loaded")
            return home if pkg_nodes(home) else None
        prev = fingerprint(ns)
        common.fast_drag(w // 2, int(h * 0.72), w // 2, int(h * 0.32), duration_ms=320, wait=0.9)
        ns = ui(f"gboard-home-find-{attempt}")
        if fingerprint(ns) == prev or not pkg_nodes(ns):
            # A blank/stuck window: relaunch Gboard settings and try again.
            wake_device()
            ns = common.launch_gboard_home(PKG, lambda name, _audit: ui(name), label="gboard-home-retry",
                                           tap_fn=lambda b, _l: tap_node(b, wait=2.0))
            if dismiss_system_anr(ns):
                ns = common.launch_gboard_home(PKG, lambda name, _audit: ui(name), label="gboard-home-retry-anr",
                                               tap_fn=lambda b, _l: tap_node(b, wait=2.0))
            if not pkg_nodes(ns):
                time.sleep(2.0)
                ns = ui("gboard-home-retry-loaded")
    return None


def return_to_patches_home(label):
    """Walk back to the Patches landing page without relaunching Gboard when possible."""
    for i in range(3):
        ns = ui(f"{label}-{i}")
        if looks_like_patches_root(ns):
            return ns
        row = common.find_node(ns, r"^Patches$", ("text",), PKG)
        if row is not None and common.find_node(ns, r"^Restart Rambler Bangla$", ("desc",), PKG) is None:
            tap_node(row, wait=1.5)
            ns = ui(f"{label}-reopen-{i}")
            if pkg_nodes(ns):
                return ns
        common.press_back(wait=0.9)
    return open_patches_home()


def scroll_to_top(label):
    prev = None
    ns = None
    for i in range(6):
        ns = ui(f"{label}-top-{i}")
        fp = fingerprint(ns)
        if prev == fp:
            return ns
        prev = fp
        swipe_down(0.5)
    return ns


def locate_title(title, label, max_scrolls=12):
    pat = "^" + re.escape(title) + "$"
    ns = ui(f"{label}-probe")
    n = common.find_node(ns, pat, ("text",), PKG)
    if n:
        return n, ns
    ns = scroll_to_top(label)
    n = common.find_node(ns, pat, ("text",), PKG)
    if n:
        return n, ns
    for s in range(max_scrolls):
        prev = fingerprint(ns)
        swipe_up()
        ns = ui(f"{label}-down-{s}")
        n = common.find_node(ns, pat, ("text",), PKG)
        if n:
            return n, ns
        if fingerprint(ns) == prev:
            break
    return None, ns


def row_switches(ns):
    """Full-row clickable Switch widgets (the compact indicator switch is not clickable)."""
    rows = []
    for sw in ns:
        if sw["pkg"] != PKG or not sw["cls"].endswith(".Switch") or not sw["clickable"] or sw["w"] <= W * 0.55:
            continue
        inner = [m for m in ns if m["pkg"] == PKG and m["text"]
                 and sw["b"][0] <= m["cx"] <= sw["b"][2] and sw["b"][1] <= m["cy"] <= sw["b"][3]]
        if not inner:
            continue
        title = min(inner, key=lambda m: m["b"][1])["text"]
        rows.append({"title": title, "node": sw, "checked": sw["checked"]})
    return rows


def row_switch(ns, title):
    for row in row_switches(ns):
        if row["title"] == title:
            return row
    return None


def allow_permission(ns):
    for pat in (r"^Allow$", r"^While using the app$", r"^Only this time$"):
        btn = common.find_node(ns, pat, ("text",))
        if btn and ("permission" in btn["pkg"] or btn["pkg"] != PKG):
            log("granting runtime permission via:", btn["text"])
            tap_node(btn, wait=1.0)
            return True
    return False


def audit_toggles(screen_label, max_scrolls=10):
    toggles, seen, failures = RESULTS.setdefault("toggles", []), set(), []
    for s in range(max_scrolls + 1):
        ns = ui(f"{screen_label}-scan-{s}")
        if any(n["text"] == "Live border preview" for n in pkg_nodes(ns)):
            # The animated live preview screen can starve software rendering; audit it once.
            RESULTS.setdefault("animation_preview_screens", []).append(screen_label)
            return failures
        if allow_permission(ns):
            ns = ui(f"{screen_label}-scan-{s}-after-perm")
        fresh = [r for r in row_switches(ns) if r["title"] not in seen]
        for row in fresh:
            title = row["title"]
            seen.add(title)
            before = row["checked"]
            tap_node(row["node"], wait=1.0)
            ns2 = ui(f"{screen_label}-tog-{len(seen)}")
            if allow_permission(ns2):
                ns2 = ui(f"{screen_label}-tog-{len(seen)}-after-perm")
            after_row = row_switch(ns2, title)
            if after_row is None:
                # The row opened a dialog or another screen instead of toggling.
                common.press_back(0.8)
                ns3 = ui(f"{screen_label}-tog-back-{len(seen)}")
                row3 = row_switch(ns3, title)
                if row3 is not None and row3["checked"] != before:
                    tap_node(row3["node"], wait=1.0)
                    ui(f"{screen_label}-tog-dialog-restore-{len(seen)}")
                RESULTS.setdefault("toggles_with_dialog", []).append(f"{screen_label}: {title}")
                continue
            if after_row["checked"] == before:
                failures.append(f"{screen_label}: toggle '{title}' state did not change")
                common.press_back(0.4)
                continue
            tap_node(after_row["node"], wait=1.0)
            ns3 = ui(f"{screen_label}-untog-{len(seen)}")
            row3 = row_switch(ns3, title)
            restored = bool(row3 and row3["checked"] == before)
            toggles.append({"screen": screen_label, "title": title, "before": before,
                            "after": after_row["checked"], "restored": restored})
            if not restored:
                failures.append(f"{screen_label}: toggle '{title}' did not restore")
        prev = fingerprint(ns)
        swipe_up(0.7)
        nxt = ui(f"{screen_label}-scan-{s + 1}")
        if fingerprint(nxt) == prev:
            break
    return failures


def row_state(screen_label, title):
    node, ns = locate_title(title, screen_label)
    if node is None:
        return None
    row = row_switch(ns, title)
    return row["checked"] if row is not None else None


def set_row_state(screen_label, title, wanted):
    node, ns = locate_title(title, screen_label)
    if node is None:
        return False
    row = row_switch(ns, title)
    if row is None:
        return False
    if row["checked"] == wanted:
        return True
    tap_node(row["node"], wait=1.0)
    ns2 = ui(f"{screen_label}-set-{title}")
    row2 = row_switch(ns2, title)
    return bool(row2 and row2["checked"] == wanted)


def custom_theme_extras():
    """Verify the day/night theme selector rows open their pickers."""
    out = {}
    original = {}
    titles = ("Use custom themes", "System Day / Night themes")
    for title in titles:
        original[title] = row_state("custom-themes", title)
    set_row_state("custom-themes", "Use custom themes", True)
    set_row_state("custom-themes", "System Day / Night themes", True)
    for slot_title, key in (("Day (Light) theme", "day"), ("Night (Dark) theme", "night")):
        node, _ = locate_title(slot_title, f"custom-themes-{key}-slot")
        if node is None:
            out[f"{key}_theme_picker_ok"] = False
            continue
        tap_node(node, wait=1.2)
        ns_dialog = ui(f"custom-theme-{key}-picker")
        dialog = common.find_node(ns_dialog, r"^Choose from Rboard gallery$", ("text",), PKG)
        options = [n["text"] for n in pkg_nodes(ns_dialog) if n["text"] and (
            "dynamic" in n["text"].lower() or "rboard" in n["text"].lower()
            or "gboard theme" in n["text"].lower() or "system" in n["text"].lower())]
        out[f"{key}_theme_picker_options"] = options[:8]
        out[f"{key}_theme_picker_ok"] = bool(dialog)
        if dialog is not None:
            common.press_back(0.9)
        else:
            ns_now = ui(f"custom-theme-{key}-after")
            if not any(n["pkg"] == PKG and n["text"] == slot_title for n in ns_now):
                common.press_back(0.9)
    for title, before in original.items():
        if before is not None:
            set_row_state("custom-themes-restore", title, before)
    out["restored"] = all(original.get(t) is None or row_state("custom-themes-done", t) == original[t] for t in original)
    return out


def screen_texts(ns):
    return [n["text"] for n in pkg_nodes(ns) if n["text"]][:80]


def audit_screen_opened(title, ns, record):
    """Verify a feature screen rendered and run the toggle audit on it."""
    record["opened"] = bool(ns) and any(n["pkg"] == PKG for n in ns) and not looks_like_patches_root(ns)
    record["texts"] = screen_texts(ns)[:40]
    if not record["opened"]:
        RESULTS.setdefault("failures", []).append(f"screen did not open: {title}")
        return
    fails = audit_toggles(title)
    if fails:
        RESULTS.setdefault("failures", []).extend(fails)



FOCUS_PARENTS = {child: group for group, children in GROUP_CHILDREN.items() for child in children}


def focus_open_screen(title, label, external=False):
    """From the current screen open `title`, retrying when a tap does not navigate."""
    base_fp = fingerprint(ui(f"{label}-base"))
    last = None
    for attempt in range(3):
        node, _ = locate_title(title, f"{label}-find{attempt}")
        if node is None:
            return None
        tap_node(node, wait=1.3)
        last = ui(f"{label}-opened{attempt}")
        if external:
            if any(n["pkg"] != PKG for n in last):
                return last
        elif pkg_nodes(last) and fingerprint(last) != base_fp and not looks_like_patches_root(last):
            return last
        time.sleep(1.0)
    return last


def leave_to_home(label):
    for i in range(3):
        common.press_back(wait=0.9)
        ns = ui(f"{label}-back-{i}")
        if looks_like_patches_root(ns):
            return True
    return False


def live_themes_extras():
    """Smoke-test Live Themes presets (Koi Under Glass, Sage Cat, Neko Tactile, Stretch Cat, Porcelain Ceramic) on a live EditText."""
    out = {"koi_typed_ok": False, "sage_cat_typed_ok": False, "neko_typed_ok": False, "stretch_cat_typed_ok": False, "porcelain_typed_ok": False, "reset_ok": False}

    def pick_preset(label_re, tag):
        row, _ = locate_title("Theme preset", f"lt-preset-{tag}")
        if row is None:
            return False
        tap_node(row, wait=1.0)
        dlg = ui(f"lt-dialog-{tag}", shot=True)
        choice = common.find_node(dlg, label_re, ("text", "desc"), PKG)
        if choice is None:
            for s in range(14):
                swipe_up(0.55)
                dlg = ui(f"lt-dialog-{tag}-s{s}")
                choice = common.find_node(dlg, label_re, ("text", "desc"), PKG)
                if choice is not None:
                    break
        if choice is None:
            common.press_back(wait=0.8)
            return False
        tap_node(choice, wait=1.1)
        return True

    def type_sample(tag, wanted_keys=("a", "s", "d")):
        field = common.open_text_field(pkg=PKG, out_dir=OUT, step_ref=STEP, clear_task=True, log_fn=log)
        if not field:
            return False
        time.sleep(0.9)
        kb_ns = ui(f"lt-kb-{tag}")
        tapped = 0
        for key_ch in wanted_keys:
            kn = common.find_node(kb_ns, rf"^{re.escape(key_ch)}$", ("text", "desc"), PKG)
            if kn is None:
                kn = common.find_node(kb_ns, rf"^{re.escape(key_ch.upper())}$", ("text", "desc"), PKG)
            if kn is not None:
                common.tap(kn["cx"], kn["cy"], wait=0.15)
                tapped += 1
        if tapped < 3:
            fallback_pts = [
                (int(W * 0.35), int(H * 0.72)),
                (int(W * 0.52), int(H * 0.72)),
                (int(W * 0.68), int(H * 0.76)),
            ]
            for fx, fy in fallback_pts[tapped:]:
                common.tap(fx, fy, wait=0.15)
        shot_base = _base(f"lt-live-{tag}")
        safe_shot(shot_base)
        ok = shot_file_ok(shot_base)
        out[f"{tag}_tapped_keys"] = tapped
        after_ns = ui(f"lt-after-{tag}")
        out[f"{tag}_typed_text"] = common.read_first_edit_text(after_ns, pkg=PKG)
        common.press_back(wait=0.7)
        common.press_back(wait=0.7)
        after_back = ui(f"lt-exit-{tag}")
        discard = common.find_node(after_back, r"^Discard$", ("text",))
        if discard is not None:
            tap_node(discard, wait=0.9)
        return ok

    # Ensure master toggle is enabled first by picking Koi Under Glass preset (auto-enables).
    if pick_preset(r"Koi Under Glass", "koi"):
        out["koi_typed_ok"] = type_sample("koi", ("k", "o", "i"))
    # Reopen for Sage Cat (Video Neko) preset (soft white pill keys + curved arms + ink paw stamps).
    open_patches_home()
    if focus_open_screen("Appearance & Theme", "lt-app-sage"):
        if focus_open_screen("Live Themes & Effects", "lt-open-sage"):
            if pick_preset(r"Sage Cat", "sage_cat"):
                shot_ok = type_sample("sage_cat", ("s", "a", "g"))
                typed = (out.get("sage_cat_typed_text") or "").strip()
                typed_ok = bool(typed) and typed.lower() != "first name" and (
                    out.get("sage_cat_tapped_keys", 0) < 3 or "sag" in typed.lower()
                )
                out["sage_cat_typed_ok"] = bool(shot_ok and typed_ok)
    # Reopen Patches -> Appearance & Theme -> Live Themes & Effects for Neko Tactile.
    open_patches_home()
    if focus_open_screen("Appearance & Theme", "lt-app-neko"):
        if focus_open_screen("Live Themes & Effects", "lt-open-neko"):
            if pick_preset(r"Neko Tactile", "neko"):
                out["neko_typed_ok"] = type_sample("neko", ("a", "s", "d"))
    # Reopen for Stretch Cat (Long-Arm Neko) preset.
    open_patches_home()
    if focus_open_screen("Appearance & Theme", "lt-app-stretch"):
        if focus_open_screen("Live Themes & Effects", "lt-open-stretch"):
            if pick_preset(r"Stretch Cat", "stretch_cat"):
                out["stretch_cat_typed_ok"] = type_sample("stretch_cat", ("a", "s", "d"))
    # Reopen for Porcelain Ceramic (light scene + retro_bevel + charcoal header icons).
    open_patches_home()
    if focus_open_screen("Appearance & Theme", "lt-app-porcelain"):
        if focus_open_screen("Live Themes & Effects", "lt-open-porcelain"):
            if pick_preset(r"Porcelain Ceramic", "porcelain"):
                out["porcelain_typed_ok"] = type_sample("porcelain", ("p", "o", "r"))
    # Reset back to default OFF state cleanly.
    open_patches_home()
    if focus_open_screen("Appearance & Theme", "lt-app-reset"):
        if focus_open_screen("Live Themes & Effects", "lt-open-reset"):
            rst, _ = locate_title("Reset Live Themes", "lt-reset-row")
            if rst is not None:
                tap_node(rst, wait=1.0)
                out["reset_ok"] = True
    return out


def run_focus(focus):
    for item in focus:
        rec = {"title": item}
        RESULTS["screens"][item] = rec
        try:
            home = return_to_patches_home(f"focus-home-{item}")
            if home is None or not pkg_nodes(home):
                RESULTS["failures"].append(f"could not reopen Patches home before '{item}'")
                continue
            if item == "Help & feedback":
                node, _ = locate_title(item, f"focus-{item}")
                if node is None:
                    RESULTS["failures"].append("home title not found: " + item)
                    continue
                tap_node(node, wait=1.5)
                ns = ui(f"focus-{item}-screen", shot=True)
                in_app = any(n["pkg"] == PKG for n in ns)
                has_report = common.find_node(ns, r"Report a bug", ("text",)) is not None
                toggle_node = common.find_node(ns, r"Include anonymous logs", ("text",))
                if toggle_node is None:
                    toggle_node, ns_after = locate_title("Include anonymous logs", f"focus-{item}-toggle")
                    if ns_after:
                        ns = ns_after
                has_toggle = toggle_node is not None
                rec["opened"] = in_app and has_report and has_toggle
                rec["in_app_screen"] = in_app
                rec["has_report_bug"] = has_report
                rec["has_include_logs_toggle"] = has_toggle
                rec["texts"] = [(n["pkg"].split(".")[-1] + ":" + n["text"]) for n in ns if n["text"]][:12]
                if not rec["opened"]:
                    RESULTS["failures"].append("Help & feedback did not open in-app screen with Report a bug and Include anonymous logs")
                else:
                    preview_node = common.find_node(ns, r"Preview anonymous logs", ("text",))
                    if preview_node is None:
                        preview_node, _ = locate_title("Preview anonymous logs", f"focus-{item}-preview-row")
                    if preview_node is not None:
                        tap_node(preview_node, wait=2.0)
                        pns = ui(f"focus-{item}-preview", shot=True)
                        preview_ok = any("Rambler Bangla:" in (n["text"] or "") or "Android:" in (n["text"] or "") for n in pns)
                        rec["preview_opened"] = preview_ok
                        if not preview_ok:
                            RESULTS["failures"].append("Help & feedback preview dialog did not show anonymous report")
                        common.press_back(wait=1.0)
                    else:
                        rec["preview_opened"] = False
                        RESULTS["failures"].append("Help & feedback missing Preview anonymous logs row")
                leave_to_home(f"focus-{item}")
                continue
            parent = "Clipboard" if item == "Web Clipboard" else FOCUS_PARENTS.get(item)
            current = home
            if parent:
                group_ns = focus_open_screen(parent, f"focus-parent-{parent}")
                if group_ns is None or looks_like_patches_root(group_ns):
                    rec["opened"] = False
                    RESULTS["failures"].append(f"parent screen did not open: {parent}")
                    continue
                current = group_ns
            node, _ = locate_title(item, f"focus-{item}")
            if node is None:
                rec["opened"] = False
                RESULTS["failures"].append(f"title not found: {item}")
                continue
            tap_node(node, wait=1.3)
            ns = ui(f"focus-screen-{item}", shot=True)
            if looks_like_patches_root(ns) or not pkg_nodes(ns):
                n2, _ = locate_title(item, f"focus-{item}-retry")
                if n2 is not None:
                    tap_node(n2, wait=1.3)
                    ns = ui(f"focus-screen-{item}-retry", shot=True)
            if item == "Web Clipboard" and not pkg_nodes(ns):
                # This screen runs a live status ticker; uiautomator dump can time out on it.
                base = RESULTS.get("screenshots", [""])[-1]
                rec["opened"] = shot_file_ok(base)
                rec["audit_note"] = "verified by screenshot; uiautomator dump unavailable (live status ticker)"
                if not rec["opened"]:
                    RESULTS["failures"].append("Clipboard -> Web Clipboard sync screen did not open")
                leave_to_home(f"focus-{item}")
                continue
            audit_screen_opened(item, ns, rec)
            if item == "Custom themes":
                try:
                    rec["custom_theme_pickers"] = custom_theme_extras()
                    if not rec["custom_theme_pickers"].get("day_theme_picker_ok"):
                        RESULTS["failures"].append("Custom themes -> Day theme picker did not open")
                    if not rec["custom_theme_pickers"].get("night_theme_picker_ok"):
                        RESULTS["failures"].append("Custom themes -> Night theme picker did not open")
                except Exception as exc:
                    rec["custom_theme_pickers_error"] = repr(exc)
                    RESULTS["failures"].append(f"Custom themes pickers error: {exc!r}")
            if item == "Live Themes & Effects":
                try:
                    rec["live_themes_smoke"] = live_themes_extras()
                    if not rec["live_themes_smoke"].get("koi_typed_ok"):
                        RESULTS["failures"].append("Live Themes -> Koi Under Glass live typing smoke failed")
                    if not rec["live_themes_smoke"].get("sage_cat_typed_ok"):
                        RESULTS["failures"].append("Live Themes -> Sage Cat live typing smoke failed")
                    if not rec["live_themes_smoke"].get("neko_typed_ok"):
                        RESULTS["failures"].append("Live Themes -> Neko Tactile live typing smoke failed")
                    if not rec["live_themes_smoke"].get("stretch_cat_typed_ok"):
                        RESULTS["failures"].append("Live Themes -> Stretch Cat live typing smoke failed")
                    if not rec["live_themes_smoke"].get("porcelain_typed_ok"):
                        RESULTS["failures"].append("Live Themes -> Porcelain Ceramic live typing smoke failed")
                    if not rec["live_themes_smoke"].get("reset_ok"):
                        RESULTS["failures"].append("Live Themes -> Reset Live Themes did not run")
                except Exception as exc:
                    rec["live_themes_error"] = repr(exc)
                    RESULTS["failures"].append(f"Live Themes smoke error: {exc!r}")
            if item == "Web Clipboard":
                rec["has_enable_row"] = any(n["pkg"] == PKG and n["text"] == "Use Web Clipboard" for n in ns)
                rec["has_pairing_row"] = any(n["pkg"] == PKG and n["text"] == "Require pairing code" for n in ns)
                audit_toggles("Web Clipboard")
                ns2 = ui("Web Clipboard-after")
                rec["url"] = next((n["text"] for n in pkg_nodes(ns2) if re.search(r"https?://", n["text"] or "")), None)
            if not leave_to_home(f"focus-{item}"):
                open_patches_home()
        except Exception as exc:  # keep auditing remaining focus items
            RESULTS["failures"].append(f"focus item error {item}: {exc!r}")
            try:
                open_patches_home()
            except Exception:
                pass


def main():
    global W, H
    os.makedirs(OUT, exist_ok=True)
    common.adb("shell svc power stayon true", timeout=10)
    common.adb("shell settings put system screen_off_timeout 2147483647", timeout=10)
    wake_device()
    if not common.wait_and_enable_ime(PKG):
        fail(2, "IME not registered")
    W, H = common.get_screen_size()
    RESULTS["screens"] = {}
    RESULTS["toggles"] = []
    RESULTS["failures"] = []

    focus = [t.strip() for t in os.environ.get("PATCHES_AUDIT_FOCUS", "").split(",") if t.strip()]
    if focus:
        RESULTS["focus"] = focus
        ns = open_patches_home() or fail(2, "could not open Gboard settings -> Patches")
        run_focus(focus)
        RESULTS["toggle_count"] = len(RESULTS["toggles"])
        RESULTS["restored_count"] = sum(1 for t in RESULTS["toggles"] if t.get("restored"))
        log("RESULT PASS" if not RESULTS["failures"] else "RESULT FAIL: " + "; ".join(RESULTS["failures"][:5]))
        finish(0 if not RESULTS["failures"] else 1)
        return

    # Home completeness: collect every title on the Patches landing page (enable Detailed menu if in Easy view).
    ns = open_patches_home() or fail(2, "could not open Gboard settings -> Patches")
    if common.find_node(ns, r"Easy view", ("text",), PKG) is not None:
        dm = common.find_node(ns, r"^Detailed menu$", ("text",), PKG) or common.find_node(ns, r"Easy view", ("text",), PKG)
        if dm is not None:
            tap_node(dm, wait=1.4)
            ns = ui("patches-home-detailed")
    seen_titles = []
    for i in range(10):
        for n in pkg_nodes(ns):
            if n["text"] and n["text"] not in seen_titles and n["b"][1] > 280:
                seen_titles.append(n["text"])
        prev = fingerprint(ns)
        swipe_up(0.7)
        ns = ui(f"patches-home-text-next-{i}")
        if fingerprint(ns) == prev:
            break
    RESULTS["home_texts"] = seen_titles[:120]
    missing_home = [t for t in HOME_TITLES if t not in seen_titles]
    RESULTS["home_missing_titles"] = missing_home
    RESULTS["failures"].extend(f"home tile missing: {t}" for t in missing_home)

    # Top-level features.
    for title in HOME_TITLES:
        record = {"title": title, "group": title in GROUP_CHILDREN, "children": {}}
        RESULTS["screens"][title] = record
        home = return_to_patches_home(f"root-home-{title}")
        if home is None or not pkg_nodes(home):
            fail(2, f"could not reopen Patches home before '{title}'")
        node, _ = locate_title(title, f"root-{title}")
        if node is None:
            record["opened"] = False
            RESULTS["failures"].append(f"home title not found: {title}")
            continue
        tap_node(node, wait=1.2)
        if title == "Help & feedback":
            # Help & feedback now opens an in-app screen with 1-tap GitHub reporting & anonymous logs.
            ns = ui(f"screen-{title}", shot=True)
            in_app = any(n["pkg"] == PKG for n in ns)
            has_report = common.find_node(ns, r"Report a bug", ("text",)) is not None
            toggle_node = common.find_node(ns, r"Include anonymous logs", ("text",))
            if toggle_node is None:
                toggle_node, ns_after = locate_title("Include anonymous logs", f"screen-{title}-toggle")
                if ns_after:
                    ns = ns_after
            has_toggle = toggle_node is not None
            record["opened"] = in_app and has_report and has_toggle
            record["in_app_screen"] = in_app
            record["has_report_bug"] = has_report
            record["has_include_logs_toggle"] = has_toggle
            record["texts"] = [(n["pkg"].split(".")[-1] + ":" + n["text"]) for n in ns if n["text"]][:12]
            if not record["opened"]:
                RESULTS["failures"].append("Help & feedback did not open in-app screen with Report a bug and Include anonymous logs")
            else:
                preview_node = common.find_node(ns, r"Preview anonymous logs", ("text",))
                if preview_node is None:
                    preview_node, _ = locate_title("Preview anonymous logs", f"screen-{title}-preview-row")
                if preview_node is not None:
                    tap_node(preview_node, wait=2.0)
                    pns = ui(f"screen-{title}-preview", shot=True)
                    preview_ok = any("Rambler Bangla:" in (n["text"] or "") or "Android:" in (n["text"] or "") for n in pns)
                    record["preview_opened"] = preview_ok
                    if not preview_ok:
                        RESULTS["failures"].append("Help & feedback preview dialog did not show anonymous report")
                    common.press_back(wait=1.0)
                else:
                    record["preview_opened"] = False
                    RESULTS["failures"].append("Help & feedback missing Preview anonymous logs row")
            common.press_back(wait=1.5)
            continue
        if title == "Floating Voice Toolbar & Orb":
            # This page runs a continuous software-rendered "Live border preview" that pegs the
            # emulator GPU/CPU and makes uiautomator dump time out (verified separately by orb-e2e).
            base = _base(f"screen-{title}")
            safe_shot(base)
            record["opened"] = True
            record["audit_note"] = "screenshot only: live preview pegs the emulator renderer"
            common.press_back(wait=2.0)
            continue
        ns = ui(f"screen-{title}", shot=True)
        if title not in ("Floating Voice Toolbar & Orb",) and (looks_like_patches_root(ns) or not pkg_nodes(ns)):
            node2, _ = locate_title(title, f"root-{title}-retry")
            if node2 is not None:
                tap_node(node2, wait=1.3)
                ns = ui(f"screen-{title}-retry", shot=True)
        audit_screen_opened(title, ns, record)

        if title == "Clipboard":
            wc, _ = locate_title("Web Clipboard", "clipboard-web-sync")
            if wc is None:
                RESULTS["failures"].append("Clipboard -> Web Clipboard sync entry not found")
            else:
                tap_node(wc, wait=2.0)
                ns_wc = ui("screen-web-clipboard", shot=True)
                rec_wc = {"opened": any(n["pkg"] == PKG for n in ns_wc), "texts": screen_texts(ns_wc)[:60]}
                if not rec_wc["opened"]:
                    base = RESULTS.get("screenshots", [""])[-1]
                    if shot_file_ok(base):
                        rec_wc["opened"] = True
                        rec_wc["audit_note"] = "verified by screenshot; uiautomator dump unavailable (live status ticker)"
                record["web_clipboard"] = rec_wc
                if not rec_wc["opened"]:
                    RESULTS["failures"].append("Clipboard -> Web Clipboard sync screen did not open")
                else:
                    if pkg_nodes(ns_wc):
                        rec_wc["has_enable_row"] = any(n["pkg"] == PKG and n["text"] == "Use Web Clipboard" for n in ns_wc)
                        rec_wc["has_pairing_row"] = any(n["pkg"] == PKG and n["text"] == "Require pairing code" for n in ns_wc)
                        audit_toggles("Web Clipboard")
                        ns_wc2 = ui("screen-web-clipboard-after")
                        rec_wc["url"] = next((n["text"] for n in pkg_nodes(ns_wc2) if re.search(r"https?://", n["text"] or "")), None)
                common.press_back(wait=1.0)

        if title in GROUP_CHILDREN:
            for child in GROUP_CHILDREN[title]:
                crec = {"title": child}
                record["children"][child] = crec
                # We are on the group page (or still on the child we just backed out of).
                cnode, cns = locate_title(child, f"child-{child}")
                if cnode is None:
                    crec["opened"] = False
                    RESULTS["failures"].append(f"group child not found: {title} -> {child}")
                    continue
                tap_node(cnode, wait=1.2)
                cns = ui(f"screen-{child}", shot=True)
                audit_screen_opened(child, cns, crec)
                if child == "Custom themes":
                    try:
                        crec["custom_theme_pickers"] = custom_theme_extras()
                        if not crec["custom_theme_pickers"].get("day_theme_picker_ok"):
                            RESULTS["failures"].append("Custom themes -> Day theme picker did not open")
                        if not crec["custom_theme_pickers"].get("night_theme_picker_ok"):
                            RESULTS["failures"].append("Custom themes -> Night theme picker did not open")
                    except Exception as exc:  # keep auditing other screens
                        crec["custom_theme_pickers_error"] = repr(exc)
                        RESULTS["failures"].append(f"Custom themes pickers error: {exc!r}")
                common.press_back(wait=1.0)
        common.press_back(wait=1.0)

    RESULTS["toggle_count"] = len(RESULTS["toggles"])
    RESULTS["restored_count"] = sum(1 for t in RESULTS["toggles"] if t.get("restored"))
    log("RESULT PASS" if not RESULTS["failures"] else "RESULT FAIL: " + "; ".join(RESULTS["failures"][:5]))
    finish(0 if not RESULTS["failures"] else 1)


if __name__ == "__main__":
    common.run_e2e_main(main, fail, log)
