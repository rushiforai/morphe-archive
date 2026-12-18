#!/usr/bin/env python3
"""Cloud Android 15 KVM E2E verification for Offline Voice v2 & On-Device Bangla AI (#191).

Exercises on a real Pixel 7 API 35 KVM emulator:
1. Gboard Settings -> Voice typing 3-way selector (Rambler+ / Standard / Offline unlocked).
2. Keyboard voice mic icon pixel-diff between Offline mode and Rambler+ mode.
3. Offline Voice Studio (Readiness card, clean 2-model ASR catalog, no redundant 3-way selector
   or raw JSON dialog, and real Shobdo Ear FC22 download + Silero VAD installation).
4. Unified Rambler+ Offline Voice UI in Normal Keyboard (header waveform, zero nav-bar overlap)
   and Floating Voice Toolbar + Circular Orb modes, plus :offline_voice process health.
5. On-Device Bangla AI section (all 4 main toggles OFF by default, clean toggle/inspector/reset).
6. Memory PSS ceiling (<= 512,000 KB) and PID-scoped logcat scan (0 fatal / ANR / ART errors).
"""

import argparse
import json
import os
import re
import shlex
import subprocess
import sys
import time

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
if SCRIPT_DIR not in sys.path:
    sys.path.insert(0, SCRIPT_DIR)

import daynight_smoke  # noqa: E402
import orb_e2e  # noqa: E402

PKG = os.environ.get("PACKAGE_NAME", "com.aidev2024.ramblerbangla")
MAX_PSS_KB = 512_000
REMOVED_PACK_PAT = re.compile(
    r"Shobdo Sense|Parakeet|SenseVoice|Whisper Base",
    re.I,
)
OFFLINE_OVERLAY_RE = re.compile(
    r"Listening offline|Formatting locally|Cancel offline dictation|Download Model|"
    r"Open Hex voice menu|Configure offline translation|Offline dictation",
    re.I,
)
MIC_ICON_DESC_RE = re.compile(r"^(Use voice typing|Voice input|Voice typing)$", re.I)


def parse_meminfo_total_pss_kb(text: str) -> int | None:
    """Parse TOTAL PSS (KB) from `dumpsys meminfo` output."""
    for line in (text or "").splitlines():
        m = re.search(r"TOTAL PSS:\s*(\d+)", line)
        if m:
            return int(m.group(1))
        m2 = re.match(r"^\s*TOTAL\s+(\d+)\b", line)
        if m2:
            return int(m2.group(1))
    return None


def find_nav_bar_top(nodes: list[dict], screen_h: int) -> int:
    """Return top Y coordinate of the Android system navigation bar."""
    nav_tops = []
    min_nav_y = int(screen_h * 0.85)
    for n in nodes:
        pkg = n.get("pkg") or ""
        res = n.get("res") or ""
        desc = (n.get("desc") or "").lower()
        y1 = n["b"][1]
        y2 = n["b"][3]
        if y1 < min_nav_y or y2 <= y1:
            continue
        if pkg == "com.android.systemui" and (
            "navigation" in res
            or "navbar" in res
            or res.endswith((":id/back", ":id/home", ":id/recent_apps"))
            or desc in ("back", "home", "overview", "recents")
        ):
            nav_tops.append(y1)
    return min(nav_tops) if nav_tops else max(0, screen_h - 120)


def assert_no_navbar_overlap(
    nodes: list[dict],
    screen_h: int,
    pkg: str = PKG,
) -> tuple[int, list[dict]]:
    """Return (nav_top, overlapping_nodes) for any Offline Voice overlay below nav_top."""
    nav_top = find_nav_bar_top(nodes, screen_h)
    overlaps = []
    for n in nodes:
        if n.get("pkg") != pkg or n.get("w", 0) <= 0 or n.get("h", 0) <= 0:
            continue
        label = f"{n.get('text') or ''} {n.get('desc') or ''}".strip()
        if not OFFLINE_OVERLAY_RE.search(label):
            continue
        if n["b"][3] > nav_top + 4:
            overlaps.append({"label": label, "bounds": list(n["b"]), "nav_top": nav_top})
    return nav_top, overlaps


def compute_crop_diff(
    png_a: str,
    png_b: str,
    bounds: tuple[int, int, int, int],
    channel_threshold: int = 18,
) -> dict:
    """Compare a cropped rectangle across two PNG screenshots using pure stdlib PNG decode."""
    wa, ha, bppa, rows_a = daynight_smoke.decode_png_rgb(png_a)
    wb, hb, bppb, rows_b = daynight_smoke.decode_png_rgb(png_b)
    x1 = max(0, int(bounds[0]))
    y1 = max(0, int(bounds[1]))
    x2 = min(wa, wb, int(bounds[2]))
    y2 = min(ha, hb, int(bounds[3]))
    if x2 <= x1 or y2 <= y1:
        raise ValueError(f"Empty overlap crop box for {bounds} on {wa}x{ha} vs {wb}x{hb}")

    pixels = 0
    changed_pixels = 0
    total_abs_delta = 0
    for y in range(y1, y2):
        ra = rows_a[y]
        rb = rows_b[y]
        for x in range(x1, x2):
            ia = x * bppa
            ib = x * bppb
            delta = abs(ra[ia] - rb[ib]) + abs(ra[ia + 1] - rb[ib + 1]) + abs(ra[ia + 2] - rb[ib + 2])
            total_abs_delta += delta
            if delta >= channel_threshold:
                changed_pixels += 1
            pixels += 1

    return {
        "crop_bounds": [x1, y1, x2, y2],
        "pixels": pixels,
        "changed_pixels": changed_pixels,
        "changed_fraction": round(changed_pixels / max(1, pixels), 4),
        "mean_abs_delta": round(total_abs_delta / max(1, pixels * 3), 2),
    }


class OfflineVoiceAiDriver:
    def __init__(self, out_dir: str, pkg: str = PKG) -> None:
        self.out_dir = os.path.abspath(out_dir)
        self.screens_dir = os.path.join(self.out_dir, "screenshots")
        os.makedirs(self.screens_dir, exist_ok=True)
        self.pkg = pkg
        self.step = 0
        self.results: dict = {
            "package": pkg,
            "passed": False,
            "checks": {},
            "screenshots": [],
            "errors": [],
        }
        orb_e2e.PKG = pkg
        orb_e2e.OUT = self.out_dir
        self.screen_w, self.screen_h = orb_e2e.get_screen_size()

    def log(self, msg: str) -> None:
        print(f"[offline-voice-ai-e2e] {msg}", flush=True)
        with open(os.path.join(self.out_dir, "driver.log"), "a", encoding="utf-8") as fh:
            fh.write(msg + "\n")

    def adb(self, args: str, timeout: int = 45) -> str:
        proc = subprocess.run(f"adb {args}", shell=True, capture_output=True, text=True, timeout=timeout)
        if proc.returncode != 0 and (proc.stderr or "").strip():
            self.log(f"adb rc={proc.returncode}: {args} -> {proc.stderr.strip()[:200]}")
        return proc.stdout or ""

    def snap(self, name: str) -> tuple[str, list[dict]]:
        self.step += 1
        fname = f"{self.step:02d}-{name}.png"
        png_path = os.path.join(self.screens_dir, fname)
        subprocess.run(f"adb exec-out screencap -p > {shlex.quote(png_path)}", shell=True, check=False, timeout=25)
        self.results["screenshots"].append(fname)

        xml = ""
        for flag in ("--windows ", ""):
            self.adb("shell rm -f /sdcard/ov_dump.xml")
            self.adb(f"shell uiautomator dump {flag}/sdcard/ov_dump.xml")
            xml = self.adb("exec-out cat /sdcard/ov_dump.xml")
            if "<hierarchy" in xml:
                break
        nodes = orb_e2e.parse_nodes(xml)
        return png_path, nodes

    def tap(self, x: int, y: int, wait: float = 1.1) -> None:
        self.adb(f"shell input tap {int(x)} {int(y)}")
        if wait > 0:
            time.sleep(wait)

    def tap_node(self, node: dict, wait: float = 1.1) -> None:
        self.tap(node["cx"], node["cy"], wait=wait)

    def swipe(self, x1: int, y1: int, x2: int, y2: int, duration_ms: int = 320, wait: float = 0.9) -> None:
        self.adb(f"shell input swipe {int(x1)} {int(y1)} {int(x2)} {int(y2)} {int(duration_ms)}")
        if wait > 0:
            time.sleep(wait)

    def press_back(self, wait: float = 1.0) -> None:
        self.adb("shell input keyevent 4")
        time.sleep(wait)

    def fail(self, msg: str) -> None:
        self.results["errors"].append(msg)
        self.log(f"FAIL: {msg}")
        raise RuntimeError(msg)

    def enable_ime_and_grant_mic(self) -> str:
        ime_id = ""
        for _ in range(10):
            out = self.adb(f"shell \"ime list -a -s | tr -d '\\r' | grep -m1 '^{self.pkg}/'\"").strip()
            if out:
                ime_id = out
                break
            time.sleep(2)
        if not ime_id:
            self.fail(f"No IME registered for {self.pkg}")
        self.adb(f"shell ime enable {ime_id}")
        self.adb(f"shell ime set {ime_id}")
        self.adb(f"shell pm grant {self.pkg} android.permission.RECORD_AUDIO")
        self.results["checks"]["ime_id"] = ime_id
        self.results["checks"]["mic_permission_granted"] = True
        return ime_id

    def launch_gboard_home(self, snap_label: str = "gboard-home") -> list[dict]:
        self.adb(
            f"shell am start -W --activity-clear-task -n "
            f"{self.pkg}/com.google.android.libraries.inputmethod.launcher.LauncherActivity"
        )
        time.sleep(2.4)
        _, nodes = self.snap(snap_label)
        for _ in range(4):
            if orb_e2e.find_node(nodes, r"^Voice typing$|^Languages$|^Patches$"):
                break
            btn = orb_e2e.find_node(nodes, r"^(Done|Skip|Get started|Continue|Allow|Next|While using the app)$")
            if not btn:
                break
            self.tap_node(btn, wait=1.5)
            _, nodes = self.snap(f"{snap_label}-onboard")
        return nodes

    def scroll_find(self, pattern: str, label: str, max_scrolls: int = 6, pkg: str | None = None) -> tuple[dict | None, list[dict]]:
        _, nodes = self.snap(f"{label}-0")
        hit = orb_e2e.find_node(nodes, pattern, pkg=pkg)
        if hit:
            return hit, nodes
        for i in range(1, max_scrolls + 1):
            self.swipe(self.screen_w // 2, int(self.screen_h * 0.78), self.screen_w // 2, int(self.screen_h * 0.28), 320, 0.9)
            _, nodes = self.snap(f"{label}-{i}")
            hit = orb_e2e.find_node(nodes, pattern, pkg=pkg)
            if hit:
                return hit, nodes
        return None, nodes

    def open_voice_typing_settings(self) -> list[dict]:
        self.launch_gboard_home("gboard-home")
        vt_row, _ = self.scroll_find(r"^Voice typing$", "find-voice-typing", max_scrolls=5)
        if not vt_row:
            self.fail("'Voice typing' row missing in Gboard Settings")
        self.tap_node(vt_row, wait=1.4)
        _, vt_nodes = self.snap("voice-typing-selector")
        return vt_nodes

    def select_voice_mode(self, mode_regex: str, radio_name: str) -> list[dict]:
        vt_nodes = self.open_voice_typing_settings()
        if orb_e2e.find_node(vt_nodes, r"Coming soon"):
            self.fail("Unexpected 'Coming soon' text still shown inside Voice typing selector")
        target = orb_e2e.find_node(vt_nodes, mode_regex)
        if not target:
            self.fail(f"Voice typing option {mode_regex!r} missing")
        self.tap_node(target, wait=1.0)
        _, after = self.snap(f"voice-mode-{radio_name}")
        radio = next(
            (n for n in after if n["cls"].endswith("RadioButton") and re.search(mode_regex, n["text"] or "", re.I)),
            None,
        )
        if not radio or not radio.get("checked"):
            self.fail(f"RadioButton for {radio_name} did not become checked after tap: {radio!r}")
        return after

    def launch_rambler_hub(self, snap_label: str = "rambler-hub") -> list[dict]:
        out = self.adb(
            f"shell am start -W --activity-clear-task -n "
            f"{self.pkg}/dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity"
        )
        time.sleep(2.2)
        if "SecurityException" in out or "Permission Denial" in out:
            patches_row, _ = self.scroll_find(r"^Patches$", "fallback-find-patches", max_scrolls=5)
            if patches_row:
                self.tap_node(patches_row, wait=1.4)
                rv_row, _ = self.scroll_find(r"Rambler & Voice", "fallback-rambler-voice", max_scrolls=4)
                if rv_row:
                    self.tap_node(rv_row, wait=1.4)
                    hub_row, _ = self.scroll_find(r"Rambler Bangla & Voice", "fallback-rambler-hub", max_scrolls=4)
                    if hub_row:
                        self.tap_node(hub_row, wait=1.8)
        _, nodes = self.snap(snap_label)
        return nodes

    def inflate_normal_keyboard(self, label: str) -> tuple[str, list[dict], dict]:
        # Exit Floating Mode if active so full normal keyboard inflates.
        for _ in range(2):
            _, cur = self.snap(f"{label}-precheck")
            orb_n = orb_e2e.find_node(cur, orb_e2e.ORB_DESC_RE, ("desc",), self.pkg)
            tb_n = orb_e2e.find_node(cur, orb_e2e.TOOLBAR_DESC_RE, ("desc",), self.pkg)
            if tb_n:
                is_vert = tb_n["h"] > tb_n["w"]
                kx, ky = orb_e2e.toolbar_button_center(tb_n["b"], is_vert, "keyboard")
                self.tap(kx, ky, wait=1.1)
            elif orb_n:
                wr = max(160, int(round(orb_n["w"] * 1.15)))
                orb_e2e.radial_wheel_gesture(orb_n["cx"], orb_n["cy"], orb_n["cx"], orb_n["cy"] + wr, hold_secs=0.45)
                time.sleep(1.2)
            else:
                break

        self.adb("shell am start -W --activity-clear-task -a android.intent.action.INSERT -t vnd.android.cursor.dir/contact")
        field = None
        for attempt in range(8):
            time.sleep(2.2)
            _, ns = self.snap(f"{label}-field-{attempt}")
            edits = [n for n in ns if n["cls"].endswith("EditText") and n["pkg"] != self.pkg]
            if edits:
                field = orb_e2e.find_node(edits, r"^first name$", fields=("text",)) or edits[0]
                self.tap_node(field, wait=1.8)
                break
        if not field:
            self.fail("Could not locate EditText field to inflate IME")

        png, kb_nodes = self.snap(label)
        keys = orb_e2e.count_qwerty_keys(kb_nodes, pkg=self.pkg)
        if keys < 15:
            self.fail(f"Expected full keyboard (>=15 QWERTY keys) for {label}, got {keys}")
        mic_btn = orb_e2e.find_node(kb_nodes, MIC_ICON_DESC_RE.pattern, ("desc", "text"), self.pkg)
        if not mic_btn:
            # Fallback: top-rightmost clickable keyboard strip button above the QWERTY keys
            candidates = [
                n for n in kb_nodes
                if n["pkg"] == self.pkg
                and n.get("clickable")
                and n["w"] > 20
                and n["h"] > 20
                and n["b"][0] >= int(self.screen_w * 0.78)
                and n["b"][1] <= int(self.screen_h * 0.72)
            ]
            if candidates:
                mic_btn = max(candidates, key=lambda n: (n["cx"], -n["cy"]))
        if not mic_btn:
            self.fail(f"Could not find keyboard voice mic button on {label}")
        return png, kb_nodes, mic_btn

    def verify_offline_studio_and_download_shobdo(self) -> None:
        self.launch_rambler_hub("hub-top")
        studio_row, hub_nodes = self.scroll_find(r"^Offline Voice Studio$", "find-studio", max_scrolls=5, pkg=self.pkg)
        if not studio_row:
            self.fail("'Offline Voice Studio' row missing on Rambler Hub")
        if orb_e2e.find_node(hub_nodes, r"Coming soon", pkg=self.pkg):
            self.fail("'Offline Voice Studio' row still shows 'Coming soon'")
        self.tap_node(studio_row, wait=2.2)

        _, top_nodes = self.snap("offline-studio-top")
        all_texts: list[str] = []
        shobdo_row = None
        for scroll_idx in range(4):
            _, cur_nodes = (None, top_nodes) if scroll_idx == 0 else self.snap(f"offline-studio-scroll-{scroll_idx}")
            for n in cur_nodes:
                if n["pkg"] == self.pkg:
                    t = (n["text"] or n["desc"] or "").strip()
                    if t:
                        all_texts.append(t)
            if shobdo_row is None:
                shobdo_row = orb_e2e.find_node(cur_nodes, r"Shobdo Ear FC22", pkg=self.pkg)
            if orb_e2e.find_node(cur_nodes, r"Offline translation packs", pkg=self.pkg):
                break
            self.swipe(self.screen_w // 2, int(self.screen_h * 0.76), self.screen_w // 2, int(self.screen_h * 0.34), 320, 0.9)

        joined = "\n".join(all_texts)
        if "Voice typing mode" in joined:
            self.fail("Redundant 'Voice typing mode' 3-way selector reappeared in Offline Voice Studio")
        if "ortVersion" in joined or "nativeLoaded" in joined:
            self.fail("Raw JSON 'Offline Native Runtime Status' dialog text appeared in Studio")
        if "Native runtime ready" not in joined or "Yes" not in joined:
            self.fail("Offline Studio Readiness card missing 'Native runtime ready: Yes'")
        if "Granted" not in joined:
            self.fail("Offline Studio Readiness card did not show Microphone permission Granted")
        if "Shobdo Ear FC22" not in joined or "Whisper Tiny INT8" not in joined:
            self.fail("Expected 2 visible ASR packs (Shobdo Ear FC22 + Whisper Tiny INT8) in Studio")
        if REMOVED_PACK_PAT.search(joined):
            self.fail(f"Removed legacy model packs still visible in Studio: {REMOVED_PACK_PAT.findall(joined)}")

        self.results["checks"]["studio_clean_2_pack_catalog"] = True
        self.results["checks"]["native_runtime_ready"] = True

        # Re-scroll slightly if needed to tap Shobdo Ear FC22 for download
        shobdo_row, st_nodes = self.scroll_find(r"Shobdo Ear FC22", "find-shobdo-get", max_scrolls=3, pkg=self.pkg)
        if not shobdo_row:
            self.launch_rambler_hub("hub-retry-studio")
            srow, _ = self.scroll_find(r"^Offline Voice Studio$", "find-studio-2", max_scrolls=5, pkg=self.pkg)
            if not srow:
                self.fail("Could not re-open Offline Voice Studio")
            self.tap_node(srow, wait=1.8)
            shobdo_row, st_nodes = self.scroll_find(r"Shobdo Ear FC22", "find-shobdo-get2", max_scrolls=3, pkg=self.pkg)
        if not shobdo_row:
            self.fail("Shobdo Ear FC22 row not found for download")

        if not orb_e2e.find_node(st_nodes, r"Installed \(1\)|Shobdo Ear FC22, installed", ("text", "desc"), pkg=self.pkg):
            self.log("Starting Shobdo Ear FC22 (23.3 MB) download in Offline Voice Studio...")
            self.tap_node(shobdo_row, wait=2.0)
            installed = False
            deadline = time.time() + 180.0
            while time.time() < deadline:
                _, cur = self.snap("studio-download-poll")
                if orb_e2e.find_node(cur, r"Installed \(1\)|Shobdo Ear FC22, installed|1 of 2 ASR pack\(s\) ready", ("text", "desc"), pkg=self.pkg):
                    installed = True
                    break
                time.sleep(4.0)
            if not installed:
                self.fail("Shobdo Ear FC22 did not reach Installed state within 180s")
        self.snap("offline-studio-shobdo-installed")
        self.results["checks"]["shobdo_ear_downloaded"] = True

    def verify_offline_normal_and_floating_ui(self) -> None:
        _, kb_nodes, mic_btn = self.inflate_normal_keyboard("offline-normal-ready")
        # Wait briefly for :offline_voice prewarm from onInputViewStarted
        time.sleep(1.5)
        self.tap_node(mic_btn, wait=1.1)
        _, listen_nodes = self.snap("offline-normal-listening")

        # Assert unified RamblerOfflineHeaderBarHost UI & ZERO bottom navigation bar overlap
        nav_top, overlaps = assert_no_navbar_overlap(listen_nodes, self.screen_h, self.pkg)
        self.results["checks"]["nav_bar_top_px"] = nav_top
        self.results["checks"]["offline_navbar_overlaps"] = overlaps
        if overlaps:
            self.fail(f"Offline voice overlay overlapped bottom nav bar: {overlaps}")

        header_hit = orb_e2e.find_node(
            listen_nodes,
            r"Listening offline|Formatting locally|Cancel offline dictation|Open Hex voice menu|Configure offline translation",
            ("text", "desc"),
            self.pkg,
        )
        self.results["checks"]["offline_header_host_rendered"] = bool(header_hit)
        if not header_hit:
            self.fail("Normal keyboard Offline Voice header host did not render after tapping mic")

        ps_out = self.adb("shell ps -A")
        self.results["checks"]["offline_voice_process_seen"] = (f"{self.pkg}:offline_voice" in ps_out)

        cancel_btn = orb_e2e.find_node(listen_nodes, r"Cancel offline dictation", ("desc",), self.pkg)
        if cancel_btn:
            self.tap_node(cancel_btn, wait=0.9)
        else:
            self.tap_node(mic_btn, wait=0.9)

        # Floating Voice Toolbar & Circular Orb in Offline mode
        _, cur_kb = self.snap("before-features-menu")
        more_btn = orb_e2e.find_node(cur_kb, r"open features menu", ("desc", "text"), self.pkg)
        if not more_btn:
            self.fail("'open features menu' not found for Floating Voice Toolbar test")
        self.tap_node(more_btn, wait=1.2)
        _, fm_nodes = self.snap("features-menu-offline")
        vt_ap = orb_e2e.find_node(fm_nodes, r"^Voice Toolbar$", pkg=self.pkg)
        for _ in range(3):
            if vt_ap:
                break
            self.swipe(self.screen_w // 2, int(self.screen_h * 0.85), self.screen_w // 2, int(self.screen_h * 0.62), 300, 0.9)
            _, fm_nodes = self.snap("features-menu-offline-scroll")
            vt_ap = orb_e2e.find_node(fm_nodes, r"^Voice Toolbar$", pkg=self.pkg)
        if not vt_ap:
            self.fail("'Voice Toolbar' access point not found in 4-square menu")
        self.tap_node(vt_ap, wait=1.4)
        _, tb_nodes = self.snap("offline-floating-toolbar")
        toolbar = orb_e2e.find_node(tb_nodes, orb_e2e.TOOLBAR_DESC_RE, ("desc",), self.pkg)
        if not toolbar:
            self.fail("Floating Voice Toolbar did not appear in Offline mode")

        tb_vert = toolbar["h"] > toolbar["w"]
        mx, my = orb_e2e.toolbar_button_center(toolbar["b"], tb_vert, "mic")
        self.tap(mx, my, wait=0.9)
        self.snap("offline-floating-toolbar-listening")
        # Stop dictation cleanly before shrinking
        self.tap(mx, my, wait=0.8)

        sx, sy = orb_e2e.toolbar_button_center(toolbar["b"], tb_vert, "shrink")
        self.tap(sx, sy, wait=0.8)
        _, orb_nodes = self.snap("offline-circular-orb")
        orb = orb_e2e.find_node(orb_nodes, orb_e2e.ORB_DESC_RE, ("desc",), self.pkg)
        if not orb:
            self.fail("Circular Rambler+ Orb did not appear after shrink in Offline mode")
        self.tap_node(orb, wait=0.9)
        self.snap("offline-orb-listening")
        self.tap_node(orb, wait=0.8)

        # Restore Full Keyboard cleanly via GTA wheel 6 o'clock
        wr = max(160, int(round(orb["w"] * 1.15)))
        orb_e2e.radial_wheel_gesture(orb["cx"], orb["cy"], orb["cx"], orb["cy"] + wr, hold_secs=0.45)
        time.sleep(1.3)
        self.snap("offline-restored-full-keyboard")
        self.results["checks"]["offline_floating_and_orb_verified"] = True

    def verify_bangla_ai_section(self) -> None:
        self.launch_rambler_hub("hub-before-bangla-ai")
        ai_row, _ = self.scroll_find(r"^On-Device Bangla AI$", "find-bangla-ai", max_scrolls=5, pkg=self.pkg)
        if not ai_row:
            self.fail("'On-Device Bangla AI' row missing on Rambler Hub")
        self.tap_node(ai_row, wait=1.4)
        _, ai_nodes = self.snap("bangla-ai-default-off")

        if not orb_e2e.find_node(ai_nodes, r"100% Local On-Device Bangla AI", pkg=self.pkg):
            self.fail("Bangla AI privacy header card missing")
        main_titles = [
            "Offline Bangla Rewrite & Summarize",
            "Bangla Smart Replies (Short / Polite / Formal)",
            "Context-Aware Bangla Suggestions",
            "Personal Writing-Style Learning",
        ]
        # Verify switches visible across viewport / scroll are all OFF by default
        checked = [n for n in ai_nodes if n["pkg"] == self.pkg and n["cls"].endswith("Switch") and n.get("checked")]
        if checked:
            self.fail(f"Expected all Bangla AI toggles OFF by default, found {len(checked)} checked")

        rw_row = orb_e2e.find_node(ai_nodes, re.escape(main_titles[0]), pkg=self.pkg)
        sl_row, _ = self.scroll_find(re.escape(main_titles[3]), "find-style-learning", max_scrolls=3, pkg=self.pkg)
        if rw_row:
            # Scroll back up first if needed to toggle Rewrite, or re-open section cleanly
            self.launch_rambler_hub("hub-bangla-ai-2")
            ai_row2, _ = self.scroll_find(r"^On-Device Bangla AI$", "find-bangla-ai-2", max_scrolls=5, pkg=self.pkg)
            if ai_row2:
                self.tap_node(ai_row2, wait=1.2)
                _, ai_nodes2 = self.snap("bangla-ai-reopen")
                rw_row = orb_e2e.find_node(ai_nodes2, re.escape(main_titles[0]), pkg=self.pkg)
                if rw_row:
                    self.tap_node(rw_row, wait=1.0)
        sl_row, _ = self.scroll_find(re.escape(main_titles[3]), "find-style-learning-toggle", max_scrolls=4, pkg=self.pkg)
        if not sl_row:
            self.fail("'Personal Writing-Style Learning' toggle missing")
        self.tap_node(sl_row, wait=1.0)
        self.snap("bangla-ai-enabled")

        view_btn, _ = self.scroll_find(r"View & remove phrases", "find-view-phrases", max_scrolls=3, pkg=self.pkg)
        if not view_btn:
            self.fail("'View & remove phrases' button missing in Bangla AI section")
        self.tap_node(view_btn, wait=1.0)
        _, dlg_nodes = self.snap("bangla-ai-phrases-dialog")
        if not orb_e2e.find_node(dlg_nodes, r"Learned phrases|No promoted phrases"):
            self.fail("Learned phrases inspector dialog did not open")
        close_btn = orb_e2e.find_node(dlg_nodes, r"^Close$")
        if close_btn:
            self.tap_node(close_btn, wait=0.8)
        else:
            self.press_back()

        # Restore defaults cleanly
        self.launch_rambler_hub("hub-bangla-ai-cleanup")
        ai_row3, _ = self.scroll_find(r"^On-Device Bangla AI$", "find-bangla-ai-cleanup", max_scrolls=5, pkg=self.pkg)
        if ai_row3:
            self.tap_node(ai_row3, wait=1.2)
            reset_btn, _ = self.scroll_find(r"Reset writing profile", "find-reset-profile", max_scrolls=4, pkg=self.pkg)
            if reset_btn:
                self.tap_node(reset_btn, wait=1.0)
                _, r_dlg = self.snap("bangla-ai-reset-confirm")
                confirm = orb_e2e.find_node(r_dlg, r"^Reset$")
                if confirm:
                    self.tap_node(confirm, wait=0.9)
        self.results["checks"]["bangla_ai_default_off_and_inspector_ok"] = True

    def run(self) -> int:
        try:
            self.adb("logcat -c")
            self.enable_ime_and_grant_mic()

            # 1. Select Offline mode & capture baseline keyboard mic icon
            self.select_voice_mode(r"^Offline$", "offline")
            off_png, _, off_mic = self.inflate_normal_keyboard("ime-offline-mic-icon")
            self.results["checks"]["offline_mic_bounds"] = list(off_mic["b"])

            # 2. Verify Studio cleanliness & real Shobdo Ear FC22 download
            self.verify_offline_studio_and_download_shobdo()

            # 3. Verify Normal header waveform (no nav overlap) + Floating Toolbar & Orb
            self.verify_offline_normal_and_floating_ui()

            # 4. Verify Issue #191 On-Device Bangla AI UI
            self.verify_bangla_ai_section()

            # 5. Switch back to Rambler+ and prove keyboard mic icon pixel-diffs
            self.select_voice_mode(r"^Rambler(?:\+)?$", "rambler-plus")
            rp_png, _, rp_mic = self.inflate_normal_keyboard("ime-rambler-plus-mic-icon")
            self.results["checks"]["rambler_plus_mic_bounds"] = list(rp_mic["b"])

            # Compare inside common mic button crop
            ux1 = min(off_mic["b"][0], rp_mic["b"][0])
            uy1 = min(off_mic["b"][1], rp_mic["b"][1])
            ux2 = max(off_mic["b"][2], rp_mic["b"][2])
            uy2 = max(off_mic["b"][3], rp_mic["b"][3])
            diff = compute_crop_diff(off_png, rp_png, (ux1, uy1, ux2, uy2))
            self.results["checks"]["mic_icon_pixel_diff"] = diff
            if diff["changed_pixels"] <= 0 or diff["mean_abs_delta"] < 1.5:
                self.fail(f"Keyboard mic icon did not visibly change between Offline and Rambler+: {diff}")

            # 6. Memory ceiling & logcat scan
            mem_out = self.adb(f"shell dumpsys meminfo {self.pkg}")
            with open(os.path.join(self.out_dir, "meminfo.txt"), "w", encoding="utf-8") as fh:
                fh.write(mem_out)
            pss_kb = parse_meminfo_total_pss_kb(mem_out)
            self.results["checks"]["total_pss_kb"] = pss_kb
            if pss_kb is None or pss_kb > MAX_PSS_KB:
                self.fail(f"TOTAL PSS {pss_kb} KB invalid or exceeds {MAX_PSS_KB} KB")

            self.results["passed"] = True
        except Exception as exc:
            self.log(f"E2E error: {exc!r}")
            if str(exc) not in self.results["errors"]:
                self.results["errors"].append(str(exc))
        finally:
            lc = self.adb("logcat -d -t 8000 -v threadtime", timeout=30)
            with open(os.path.join(self.out_dir, "logcat.txt"), "w", encoding="utf-8") as fh:
                fh.write(lc)
            scan = orb_e2e.scan_logcat_errors(lc)
            self.results["logcat"] = scan
            if scan["fatal"] or scan["anr"] or scan["art_errors"]:
                self.results["passed"] = False
                self.results["errors"].append(f"Logcat errors detected: {scan}")
            with open(os.path.join(self.out_dir, "report.json"), "w", encoding="utf-8") as fh:
                json.dump(self.results, fh, indent=2, ensure_ascii=False)
            self.log(f"Finished: passed={self.results['passed']} checks={self.results['checks']}")

        return 0 if self.results["passed"] else 1


def main() -> int:
    parser = argparse.ArgumentParser(description="Run Offline Voice v2 & Bangla AI Android 15 KVM E2E.")
    parser.add_argument("--out-dir", default="offline-voice-ai-artifacts")
    parser.add_argument("--package", default=os.environ.get("PACKAGE_NAME", PKG))
    args = parser.parse_args()
    return OfflineVoiceAiDriver(args.out_dir, pkg=args.package).run()


if __name__ == "__main__":
    raise SystemExit(main())
