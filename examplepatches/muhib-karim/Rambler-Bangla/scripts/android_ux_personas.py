#!/usr/bin/env python3
"""Cloud Android 15 multi-persona agentic UX, navigation, and accessibility runner.

Drives com.aidev2024.ramblerbangla on a cloud KVM Android 15 emulator using
callstack/agent-device CLI (open, snapshot --json, audit --json, close),
device variation (font scale, high contrast, dark/light theme, forced RTL,
offline Wi-Fi/cellular), layout/overlap/a11y checks, and logcat crash/ART
verification. Designed strictly for CI execution.
"""

import argparse
import json
import os
import re
import shutil
import subprocess
import sys
import time

ART_ERROR_RE = re.compile(
    r"(VerifyError|Verifier rejected class|Rejecting class|Verification error|Hard fail|"
    r"LinkageError|IllegalAccessError|AbstractMethodError|NoSuchMethodError|NoSuchFieldError|ClassNotFoundException)"
)
LOGCAT_PID_RE = re.compile(r"^\d{2}-\d{2}\s+\d{2}:\d{2}:\d{2}\.\d+\s+(\d+)\s+\d+\s+[VDIWEFA]\s+")
ART_SCOPE_RE = re.compile(
    r"(rambler|gboardpatches|pixelboard|abotmaker|com\.google\.android\.(?:inputmethod|libraries\.inputmethod)|dex2oat)"
)
QWERTY_LETTERS = set("qwertyuiopasdfghjklzxcvbnm")
BANGLA_CHAR_RE = re.compile(r"[\u0980-\u09FF]")
ARABIC_CHAR_RE = re.compile(r"[\u0621-\u064A]")
VOICE_TYPING_ROW_RE = r"^[\u200e\u200f]*(Voice typing|الكتابة بالصوت|الكتابة الصوتية|الإملاء الصوتي|ভয়েস টাইপিং|ভয়েস টাইপিং)[\u200e\u200f]*$"
HOME_READY_ROW_RE = r"^[\u200e\u200f]*(Languages|Patches|Voice typing|اللغات|الكتابة بالصوت|الكتابة الصوتية|الإملاء الصوتي|ভয়েস টাইপিং|ভয়েস টাইপিং)[\u200e\u200f]*$"
WIZARD_STEP_RE = (
    r"ENABLE IN SETTINGS|SELECT INPUT METHOD|"
    r"تحديد أسلوب الإدخال|تمكين في الإعدادات|تفعيل في الإعدادات|الانتقال إلى الإعدادات|الخطوة\s*[١٢12]|"
    r"সেটিংসে চালু|ইনপুট পদ্ধতি"
)
ONBOARDING_BTN_RE = (
    r"^[\u200e\u200f]*(Done|Skip|Get started|Continue|Allow|Next|While using the app|Only this time|"
    r"تم|تخطي|البدء|متابعة|السماح|التالي|عند استخدام التطبيق|هذه المرة فقط|"
    r"সম্পন্ন|এড়িয়ে যান|শুরু করুন|চালিয়ে যান|অনুমতি দিন|পরবর্তী)[\u200e\u200f]*$"
)


def sanitize_md_text(text: str) -> str:
    """Neutralize raw @mentions and line breaks in Markdown evidence."""
    return re.sub(r"@([A-Za-z0-9_-]+)", r"ref:\1", str(text or "")).replace("\n", " ")


def is_offline_unlocked_release(release_tag: str) -> bool:
    """Return True when testing v42.0.0+ (Offline Voice unlocked), False for <42.0.0."""
    raw = str(release_tag or "").strip()
    if not raw or raw.lower() == "latest":
        return True
    m = re.search(r"(\d+)\.(\d+)\.(\d+)", raw)
    if not m:
        return True
    ver = (int(m.group(1)), int(m.group(2)), int(m.group(3)))
    return ver >= (42, 0, 0)


class PersonaDriver:
    def __init__(self, persona: dict, pkg: str, out_dir: str, release_tag: str = "") -> None:
        self.persona = persona
        self.pkg = pkg
        self.release_tag = release_tag
        self.expect_offline_unlocked = is_offline_unlocked_release(release_tag)
        self.out_dir = os.path.abspath(out_dir)
        os.makedirs(self.out_dir, exist_ok=True)
        self.step_counter = 0
        self.screenrecord_proc = None
        self.actions: list[dict] = []
        self.blocking_bugs: list[dict] = []
        self.advisory_findings: list[dict] = []
        self.false_positives_filtered: list[dict] = []
        self.telemetry: dict = {
            "persona_id": persona["id"],
            "profile": persona["profile"],
            "locale": persona["locale"],
            "force_rtl": persona["force_rtl"],
            "font_scale": persona["font_scale"],
            "high_contrast": persona["high_contrast"],
            "theme": persona["theme"],
            "network": persona["network"],
            "orientation": persona.get("orientation", "portrait"),
            "release_tag": release_tag,
            "expect_offline_unlocked": self.expect_offline_unlocked,
            "journey": persona["journey"],
            "agent_device_available": bool(shutil.which("agent-device")),
            "agent_device_version": "",
            "agent_device_checks": [],
            "screens_audited": [],
            "recording_bytes": 0,
        }
        self.screen_w, self.screen_h = 1080, 2340

    def log(self, msg: str) -> None:
        line = f"[{self.persona['id']}] {msg}"
        print(line, flush=True)
        with open(os.path.join(self.out_dir, "driver.log"), "a", encoding="utf-8") as fh:
            fh.write(line + "\n")

    def record_action(self, action: str, detail: dict) -> None:
        entry = {"ts": round(time.time(), 3), "action": action, **detail}
        self.actions.append(entry)
        with open(os.path.join(self.out_dir, "actions.jsonl"), "a", encoding="utf-8") as fh:
            fh.write(json.dumps(entry, ensure_ascii=False) + "\n")

    def sh(self, cmd: str, timeout: int = 45) -> tuple[int, str, str]:
        proc = subprocess.run(cmd, shell=True, capture_output=True, text=True, timeout=timeout)
        return proc.returncode, proc.stdout or "", proc.stderr or ""

    def adb(self, args: str, timeout: int = 45) -> str:
        rc, out, err = self.sh(f"adb {args}", timeout=timeout)
        if rc != 0 and err.strip():
            self.log(f"adb non-zero ({rc}): {args} -> {err.strip()[:200]}")
        return out

    def run_agent_device(self, args: list[str], timeout: int = 30) -> dict:
        """Run one agent-device CLI command and return the full un-truncated stdout."""
        if not self.telemetry["agent_device_available"]:
            return {"ok": False, "stdout": "", "stderr": "", "rc": -1, "reason": "agent-device CLI not installed"}
        cmd = ["agent-device", *args]
        try:
            proc = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
            stdout = proc.stdout or ""
            res = {
                "cmd": " ".join(cmd),
                "rc": proc.returncode,
                "stdout": stdout,
                "stderr": (proc.stderr or "")[:2000],
                "ok": proc.returncode == 0,
            }
        except Exception as exc:
            res = {"cmd": " ".join(cmd), "rc": -1, "stdout": "", "stderr": repr(exc), "ok": False}
        self.record_action(
            "agent_device",
            {"cmd": res["cmd"], "rc": res["rc"], "ok": res["ok"], "stdout_len": len(res.get("stdout", ""))},
        )
        return res

    def get_screen_size(self) -> tuple[int, int]:
        out = self.adb("shell wm size")
        m = re.search(r"(\d+)x(\d+)", out)
        if m:
            return int(m.group(1)), int(m.group(2))
        return 1080, 2340

    def parse_agent_device_nodes(self, raw_nodes: list[dict]) -> list[dict]:
        """Normalize callstack/agent-device JSON snapshot nodes into unified bounds/a11y dicts."""
        out: list[dict] = []
        for n in raw_nodes:
            if not isinstance(n, dict):
                continue
            rect = n.get("rect")
            if not isinstance(rect, dict):
                continue
            x = int(rect.get("x", 0))
            y = int(rect.get("y", 0))
            w = max(0, int(rect.get("width", 0)))
            h = max(0, int(rect.get("height", 0)))
            label_val = str(n.get("label") or "")
            raw_val = str(n.get("value") or "")
            placeholder_val = str(n.get("placeholder") or "")
            text = label_val or raw_val
            desc = raw_val if (raw_val and raw_val != label_val) else placeholder_val
            cls = str(n.get("type") or "")
            kind = str(n.get("kind") or "")
            out.append(
                {
                    "text": text,
                    "desc": desc,
                    "cls": cls,
                    "kind": kind,
                    "ref": str(n.get("ref") or ""),
                    "pkg": str(n.get("bundleId") or ""),
                    "res": str(n.get("identifier") or ""),
                    "ime_window": bool(n.get("inputMethodWindow", False)),
                    "visible": bool(n.get("visibleToUser", True)),
                    "focused": bool(n.get("focused", False)),
                    "checked": bool(n.get("checked", False)),
                    "selected": bool(n.get("selected", False)),
                    "clickable": bool(n.get("hittable", False)),
                    "scrollable": (kind == "scroll-area")
                    or cls.endswith(("ScrollView", "RecyclerView", "ListView")),
                    "enabled": bool(n.get("enabled", True)),
                    "b": (x, y, x + w, y + h),
                    "w": w,
                    "h": h,
                    "cx": x + w // 2,
                    "cy": y + h // 2,
                }
            )
        return out

    def capture_agent_device_nodes(self, prefix: str, save_json: bool = True) -> tuple[dict | None, list[dict], bool]:
        """Capture UI hierarchy via agent-device snapshot --json with retry and -i fallback."""
        if not self.telemetry["agent_device_available"]:
            return None, [], False

        def try_snap(snap_args: list[str]) -> tuple[dict | None, list[dict], dict]:
            res = self.run_agent_device(snap_args, timeout=30)
            payload = None
            raw_nodes = None
            if res["ok"] and res["stdout"].strip():
                try:
                    parsed = json.loads(res["stdout"])
                    if isinstance(parsed, dict) and parsed.get("success") is not False:
                        cand = (parsed.get("data") or {}).get("nodes")
                        if isinstance(cand, list):
                            payload = parsed
                            raw_nodes = cand
                except json.JSONDecodeError:
                    payload = None
            return payload, (raw_nodes or []), res

        payload, raw_nodes, last_res = try_snap(["snapshot", "--json"])
        if payload is None:
            time.sleep(1.0)
            payload, raw_nodes, last_res = try_snap(["snapshot", "--json"])
        if payload is None:
            payload, raw_nodes, last_res = try_snap(["snapshot", "-i", "--json"])

        ok = payload is not None
        if save_json:
            snap_path = os.path.join(self.out_dir, f"{prefix}-snapshot.json")
            with open(snap_path, "w", encoding="utf-8") as fh:
                if payload is not None:
                    json.dump(payload, fh, indent=2, ensure_ascii=False)
                else:
                    json.dump(
                        {
                            "ok": False,
                            "rc": last_res.get("rc"),
                            "stdout_head": (last_res.get("stdout") or "")[:4000],
                            "stderr": last_res.get("stderr") or "",
                        },
                        fh,
                        indent=2,
                        ensure_ascii=False,
                    )
        return payload, self.parse_agent_device_nodes(raw_nodes), ok

    def snap(self, name: str, run_ad_audit: bool = False) -> tuple[dict | None, list[dict]]:
        """Capture screenshot, agent-device snapshot JSON, dialog cleanup, and UX audit."""
        self.step_counter += 1
        prefix = f"{self.step_counter:02d}-{name}"
        png_path = os.path.join(self.out_dir, f"{prefix}.png")

        try:
            self.sh(f"adb exec-out screencap -p > '{png_path}'", timeout=25)
        except Exception as exc:
            self.log(f"screencap failed on {name}: {exc!r}")
        snap_payload, nodes, snap_ok = self.capture_agent_device_nodes(prefix, save_json=True)
        nodes, dismissed = self.dismiss_system_dialogs(nodes, name, prefix=prefix)
        if dismissed:
            try:
                self.sh(f"adb exec-out screencap -p > '{png_path}'", timeout=25)
            except Exception as exc:
                self.log(f"post-dismiss screencap failed on {name}: {exc!r}")
            snap_payload, nodes, snap_ok = self.capture_agent_device_nodes(prefix, save_json=True)

        ad_audit_data = None
        if run_ad_audit and self.telemetry["agent_device_available"]:
            audit_res = self.run_agent_device(["audit", "--json"], timeout=30)
            if audit_res["ok"] and audit_res["stdout"].strip():
                try:
                    ad_audit_data = json.loads(audit_res["stdout"])
                except Exception:
                    ad_audit_data = {"raw": audit_res["stdout"][:2000]}
            with open(os.path.join(self.out_dir, f"{prefix}-agent-device.json"), "w", encoding="utf-8") as fh:
                json.dump(
                    {
                        "snapshot_ok": snap_ok,
                        "node_count": len(nodes),
                        "snapshot": snap_payload,
                        "audit": ad_audit_data if ad_audit_data is not None else audit_res,
                    },
                    fh,
                    indent=2,
                    ensure_ascii=False,
                )
            self.telemetry["agent_device_checks"].append(
                {
                    "screen": name,
                    "snapshot_ok": snap_ok,
                    "node_count": len(nodes),
                    "audit_ok": audit_res["ok"],
                    "audit_summary": ad_audit_data if isinstance(ad_audit_data, dict) else None,
                }
            )

        self.audit_screen(name, prefix, nodes, ad_audit_data)
        return snap_payload, nodes

    def find_node(self, nodes: list[dict], pattern: str, fields: tuple[str, ...] = ("text", "desc"), pkg: str | None = None):
        rx = re.compile(pattern, re.I)
        for n in nodes:
            if pkg and n["pkg"] != pkg:
                continue
            if any(rx.search(n[f] or "") for f in fields):
                return n
        return None

    def dismiss_system_dialogs(self, nodes: list[dict], screen_name: str, prefix: str = "") -> tuple[list[dict], bool]:
        """Dismiss emulator ANR/crash system dialogs without touching UiAutomation."""
        dismissed_any = False
        for attempt in range(3):
            if not self.find_node(nodes, r"(isn't responding|keeps stopping)"):
                return nodes, dismissed_any
            btn = (
                self.find_node(nodes, r"^Close app$", fields=("text",))
                or self.find_node(nodes, r"^Wait$", fields=("text",))
                or self.find_node(nodes, r"^OK$", fields=("text",))
            )
            if not btn:
                return nodes, dismissed_any
            self.log(f"Dismissing system dialog ({btn['text']}) on {screen_name}")
            self.adb(f"shell input tap {btn['cx']} {btn['cy']}")
            self.record_action("dismiss_system_dialog", {"screen": screen_name, "button": btn["text"], "x": btn["cx"], "y": btn["cy"]})
            dismissed_any = True
            time.sleep(1.5)
            _, nodes, _ = self.capture_agent_device_nodes(f"{prefix or screen_name}-dismiss-{attempt}", save_json=False)
        return nodes, dismissed_any

    def tap(self, node_or_xy, label: str, wait: float = 1.0) -> None:
        if isinstance(node_or_xy, dict):
            x, y = node_or_xy["cx"], node_or_xy["cy"]
        else:
            x, y = node_or_xy
        self.adb(f"shell input tap {x} {y}")
        self.record_action("tap", {"label": label, "x": x, "y": y})
        time.sleep(wait)

    def swipe_scroll(self, y1_frac: float = 0.76, y2_frac: float = 0.28, dur_ms: int = 380, wait: float = 0.8) -> None:
        x = self.screen_w // 2
        y1 = int(self.screen_h * y1_frac)
        y2 = int(self.screen_h * y2_frac)
        self.adb(f"shell input swipe {x} {y1} {x} {y2} {dur_ms}")
        self.record_action("swipe", {"x": x, "y1": y1, "y2": y2})
        time.sleep(wait)

    def press_back(self, wait: float = 1.1) -> None:
        self.adb("shell input keyevent 4")
        self.record_action("back", {})
        time.sleep(wait)

    def scroll_find(self, pattern: str, label: str, max_scrolls: int = 8, pkg: str | None = None, audit_last: bool = False):
        effective_max = max_scrolls
        if self.persona.get("orientation") == "landscape" or self.screen_h < self.screen_w:
            effective_max = max(max_scrolls * 2, max_scrolls + 6)

        def _fp(items: list[dict]) -> tuple:
            if pkg:
                return tuple((n["text"], n["desc"], n["b"]) for n in items if n["pkg"] == pkg)
            return tuple((n["text"], n["desc"], n["b"]) for n in items if n["pkg"] != "com.android.systemui")

        _, nodes = self.snap(f"{label}-0", run_ad_audit=audit_last)
        found = self.find_node(nodes, pattern, pkg=pkg)
        prev_fp = _fp(nodes)
        for idx in range(1, effective_max + 1):
            if found:
                return found, nodes
            self.swipe_scroll()
            _, nodes = self.snap(f"{label}-{idx}", run_ad_audit=False)
            found = self.find_node(nodes, pattern, pkg=pkg)
            cur_fp = _fp(nodes)
            if cur_fp == prev_fp and not found:
                break
            prev_fp = cur_fp
        return found, nodes

    def _has_descendant_label(self, parent: dict, nodes: list[dict]) -> bool:
        px1, py1, px2, py2 = parent["b"]
        for n in nodes:
            if (n["text"] or "").strip() or (n["desc"] or "").strip():
                nx1, ny1, nx2, ny2 = n["b"]
                if nx1 >= px1 - 4 and ny1 >= py1 - 4 and nx2 <= px2 + 4 and ny2 <= py2 + 4:
                    return True
        return False

    def _is_viewport_edge_scroll_clipped_row(
        self, item: dict, node: dict, scroll_containers: list[dict]
    ) -> bool:
        """Return True when agent-device audit flags a scroll-clipped list row sliver."""
        if item.get("kind") not in ("small-target", "missing-name"):
            return False
        cls = node.get("cls") or ""
        if cls.endswith(("EditText", "Button", "ImageButton", "CheckBox", "RadioButton", "Switch", "SeekBar")):
            return False
        if node.get("w", 0) < int(0.85 * self.screen_w):
            return False
        nx1, ny1, nx2, ny2 = node["b"]
        approx_density = max(1.0, min(self.screen_w, self.screen_h) / 390.0)
        det = item.get("detail")
        if isinstance(det, dict) and isinstance(det.get("height"), (int, float)):
            rec_size = det.get("recommendedSize")
            rec_dp = float(rec_size) if isinstance(rec_size, (int, float)) else 48.0
            if float(det["height"]) >= rec_dp:
                return False
        elif node.get("h", 0) >= int(48 * approx_density):
            return False

        containing_scrolls = [
            sc for sc in scroll_containers
            if sc["b"][0] - 8 <= nx1
            and nx2 <= sc["b"][2] + 8
            and sc["b"][1] - 4 <= ny1
            and ny2 <= sc["b"][3] + 4
        ]
        if containing_scrolls:
            bottom_inset_slop = int(52 * approx_density)
            return any(
                abs(ny1 - sc["b"][1]) <= 6
                or abs(ny2 - sc["b"][3]) <= 6
                or (sc["b"][3] >= self.screen_h - 4 and ny2 >= sc["b"][3] - bottom_inset_slop)
                for sc in containing_scrolls
            )
        if scroll_containers:
            return False
        return ny2 >= self.screen_h - 4

    def audit_screen(self, name: str, prefix: str, nodes: list[dict], ad_audit_data: dict | None) -> None:
        self.telemetry["screens_audited"].append(name)
        pkg_nodes = [n for n in nodes if n["pkg"] == self.pkg]
        is_rambler_screen = any(
            "Rambler" in (n["text"] or "") or "Hex" in (n["text"] or "") or "Offline Voice" in (n["text"] or "")
            for n in pkg_nodes
        )

        container_kinds = {"scroll-area", "group"}
        container_suffixes = ("ScrollView", "RecyclerView", "ViewPager", "ListView")
        clickable_pkg = [
            n for n in pkg_nodes
            if n.get("visible", True)
            and n["clickable"]
            and n["enabled"]
            and n.get("kind") not in container_kinds
            and not n["cls"].endswith(container_suffixes)
        ]
        for n in clickable_pkg:
            x1, y1, x2, y2 = n["b"]
            label = (n["text"] or n["desc"] or "").strip()
            if n["w"] <= 0 or n["h"] <= 0:
                self.blocking_bugs.append(
                    {
                        "type": "zero_size_clickable_control",
                        "screen": name,
                        "screenshot": f"{prefix}.png",
                        "detail": f"Clickable control has zero dimension: {n['b']} res={n['res']!r}",
                    }
                )
            elif x2 <= 2 or x1 >= self.screen_w - 2:
                self.blocking_bugs.append(
                    {
                        "type": "offscreen_horizontal_clip",
                        "screen": name,
                        "screenshot": f"{prefix}.png",
                        "detail": f"Clickable control {label!r} clipped horizontally outside {self.screen_w}px viewport: {n['b']}",
                    }
                )
            elif is_rambler_screen and (x1 < -6 or x2 > self.screen_w + 6):
                self.advisory_findings.append(
                    {
                        "type": "horizontal_bounds_overflow",
                        "screen": name,
                        "screenshot": f"{prefix}.png",
                        "detail": f"Control {label!r} extends beyond viewport width {self.screen_w}px: {n['b']}",
                    }
                )

            if not label and not self._has_descendant_label(n, pkg_nodes):
                if is_rambler_screen and not n["res"].startswith("com.google"):
                    self.advisory_findings.append(
                        {
                            "type": "missing_accessible_label",
                            "screen": name,
                            "screenshot": f"{prefix}.png",
                            "detail": f"Clickable control ({n['cls']}) at {n['b']} has no text, content-desc, or labeled child",
                        }
                    )
                else:
                    self.false_positives_filtered.append(
                        {
                            "type": "stock_or_container_unlabeled_icon",
                            "screen": name,
                            "detail": f"Filtered stock Gboard clickable node {n['res'] or n['cls']} at {n['b']}",
                        }
                    )

        # Check sibling bounding-box overlap on Rambler-owned screens
        if is_rambler_screen:
            leaf_clickables = [
                n for n in clickable_pkg
                if n["w"] > 0 and n["h"] > 0 and not any(
                    other is not n
                    and other["b"][0] >= n["b"][0]
                    and other["b"][1] >= n["b"][1]
                    and other["b"][2] <= n["b"][2]
                    and other["b"][3] <= n["b"][3]
                    and other["w"] * other["h"] < n["w"] * n["h"]
                    for other in pkg_nodes
                )
            ]
            for i in range(len(leaf_clickables)):
                for j in range(i + 1, len(leaf_clickables)):
                    a, b = leaf_clickables[i], leaf_clickables[j]
                    ax1, ay1, ax2, ay2 = a["b"]
                    bx1, by1, bx2, by2 = b["b"]
                    ox = max(0, min(ax2, bx2) - max(ax1, bx1))
                    oy = max(0, min(ay2, by2) - max(ay1, by1))
                    inter = ox * oy
                    min_area = max(1, min(a["w"] * a["h"], b["w"] * b["h"]))
                    if inter / min_area > 0.50:
                        self.advisory_findings.append(
                            {
                                "type": "overlapping_controls",
                                "screen": name,
                                "screenshot": f"{prefix}.png",
                                "detail": f"Controls {(a['text'] or a['desc'])!r} and {(b['text'] or b['desc'])!r} overlap >50% ({a['b']} vs {b['b']})",
                            }
                        )

        if isinstance(ad_audit_data, dict):
            data_obj = ad_audit_data.get("data") if isinstance(ad_audit_data.get("data"), dict) else ad_audit_data
            issues = data_obj.get("findings") or data_obj.get("issues") or []
            if isinstance(issues, list):
                nodes_by_ref: dict[str, dict] = {}
                for node in nodes:
                    ref_key = str(node.get("ref") or "").strip().lstrip("@")
                    if ref_key:
                        nodes_by_ref[ref_key] = node
                scroll_containers = [
                    n for n in nodes
                    if n.get("scrollable") and n.get("w", 0) > 0 and n.get("h", 0) > 0
                ]
                added_audit = 0
                for item in issues:
                    if not isinstance(item, dict):
                        if added_audit < 10:
                            self.advisory_findings.append(
                                {
                                    "type": "agent_device_audit",
                                    "screen": name,
                                    "screenshot": f"{prefix}.png",
                                    "detail": json.dumps(item, ensure_ascii=False),
                                }
                            )
                            added_audit += 1
                        continue
                    ref_key = str(item.get("ref") or "").strip().lstrip("@")
                    matched_node = nodes_by_ref.get(ref_key) if ref_key else None
                    if matched_node is not None:
                        node_pkg = str(matched_node.get("pkg") or "").strip()
                        if node_pkg and node_pkg != self.pkg:
                            self.false_positives_filtered.append(
                                {
                                    "type": "foreign_package_audit_finding",
                                    "screen": name,
                                    "detail": (
                                        f"Filtered {node_pkg} audit {item.get('kind') or 'issue'} "
                                        f"({ref_key}): {json.dumps(item, ensure_ascii=False)}"
                                    ),
                                }
                            )
                            continue
                        if self._is_viewport_edge_scroll_clipped_row(item, matched_node, scroll_containers):
                            self.false_positives_filtered.append(
                                {
                                    "type": "viewport_edge_scroll_clipped_row",
                                    "screen": name,
                                    "detail": (
                                        f"Filtered scroll-clipped row audit {item.get('kind') or 'issue'} "
                                        f"({ref_key} @ {matched_node['b']}): {json.dumps(item, ensure_ascii=False)}"
                                    ),
                                }
                            )
                            continue
                    if added_audit < 10:
                        self.advisory_findings.append(
                            {
                                "type": "agent_device_audit",
                                "screen": name,
                                "screenshot": f"{prefix}.png",
                                "detail": json.dumps(item, ensure_ascii=False),
                            }
                        )
                        added_audit += 1

    def apply_persona_environment(self) -> None:
        self.adb("root")
        time.sleep(1.5)
        self.adb("wait-for-device")
        self.adb("shell settings put secure anr_show_background 0")
        self.adb("shell wm dismiss-keyguard")
        self.screen_w, self.screen_h = self.get_screen_size()
        self.adb("shell settings put system accelerometer_rotation 0")
        if self.persona.get("orientation") == "landscape":
            self.adb("shell settings put system user_rotation 1")
            self.screen_w, self.screen_h = max(self.screen_w, self.screen_h), min(self.screen_w, self.screen_h)
        else:
            self.adb("shell settings put system user_rotation 0")

        night = "yes" if self.persona["theme"] == "dark" else "no"
        self.adb(f"shell cmd uimode night {night}")
        self.adb(f"shell settings put system font_scale {self.persona['font_scale']}")
        self.adb(f"shell settings put secure high_text_contrast_enabled {1 if self.persona['high_contrast'] else 0}")
        rtl_val = "1" if self.persona["force_rtl"] else "0"
        self.adb(f"shell settings put global debug.force_rtl {rtl_val}")
        self.adb(f"shell setprop debug.force_rtl {rtl_val}")
        self.adb("shell service call activity 1599295570")

        if self.persona["network"] == "offline":
            self.adb("shell svc wifi disable")
            self.adb("shell svc data disable")
        else:
            self.adb("shell svc wifi enable")
            self.adb("shell svc data enable")
        self.adb("logcat -c")

        locale_tag = str(self.persona.get("locale") or "").strip()
        if locale_tag:
            rc_set, _, err_set = self.sh(
                f"adb shell cmd locale set-app-locales {self.pkg} --locales {locale_tag}",
                timeout=15,
            )
            rc_get, out_get, _ = self.sh(
                f"adb shell cmd locale get-app-locales {self.pkg}",
                timeout=15,
            )
            applied = out_get.strip()
            self.telemetry["applied_app_locales"] = applied
            m = re.search(r"\[([^\]]*)\]", applied)
            tokens = [t.strip().replace("_", "-").lower() for t in m.group(1).split(",") if t.strip()] if m else []
            norm_req = locale_tag.replace("_", "-").lower()
            base_lang = norm_req.split("-")[0]
            matched = bool(tokens) and any(tok == norm_req or tok.split("-")[0] == base_lang for tok in tokens)
            if rc_set != 0 or rc_get != 0 or not matched:
                self.blocking_bugs.append(
                    {
                        "type": "locale_apply_failed",
                        "screen": "init",
                        "detail": f"Requested locale {locale_tag!r} was not applied (rc_set={rc_set}, get={applied!r}, err={err_set.strip()[:120]!r})",
                    }
                )

        if self.persona["journey"] != "onboarding_and_voice_selector":
            self.enable_and_select_ime()

        if self.telemetry["agent_device_available"]:
            ver = self.run_agent_device(["--version"], timeout=15)
            self.telemetry["agent_device_version"] = ver["stdout"].strip()
            opened = self.run_agent_device(["open", self.pkg, "--platform", "android"], timeout=35)
            self.log(f"agent-device open rc={opened['rc']}")

    def start_screen_recording(self) -> None:
        """Start bounded background MP4 screen recording via adb for cloud artifact evidence."""
        try:
            self.adb("shell rm -f /sdcard/persona-recording.mp4", timeout=10)
            if self.screen_w > self.screen_h:
                rec_w = max(640, (self.screen_w // 2) & ~15)
                rec_h = max(360, (self.screen_h // 2) & ~15)
            else:
                rec_w = max(360, (self.screen_w // 2) & ~15)
                rec_h = max(640, (self.screen_h // 2) & ~15)
            self.screenrecord_proc = subprocess.Popen(
                [
                    "adb",
                    "shell",
                    "screenrecord",
                    "--size",
                    f"{rec_w}x{rec_h}",
                    "--bit-rate",
                    "1500000",
                    "--time-limit",
                    "180",
                    "/sdcard/persona-recording.mp4",
                ],
                stdout=subprocess.DEVNULL,
                stderr=subprocess.DEVNULL,
            )
            self.record_action("screenrecord_start", {"path": "/sdcard/persona-recording.mp4", "size": f"{rec_w}x{rec_h}"})
        except Exception as exc:
            self.log(f"start_screen_recording warning: {exc!r}")
            self.screenrecord_proc = None

    def stop_and_pull_recording(self) -> None:
        """Finalize and pull session-recording.mp4 into out_dir (best-effort on disconnect)."""
        try:
            self.sh("adb shell pkill -2 screenrecord", timeout=10)
        except Exception as exc:
            self.log(f"stop screenrecord signal warning: {exc!r}")
        if self.screenrecord_proc is not None:
            try:
                self.screenrecord_proc.wait(timeout=5)
            except Exception:
                try:
                    self.screenrecord_proc.terminate()
                except Exception:
                    pass
            self.screenrecord_proc = None
        time.sleep(1.2)
        local_mp4 = os.path.join(self.out_dir, "session-recording.mp4")
        try:
            rc, _, err = self.sh(f"adb pull /sdcard/persona-recording.mp4 '{local_mp4}'", timeout=30)
            if rc == 0 and os.path.isfile(local_mp4):
                size = os.path.getsize(local_mp4)
                self.telemetry["recording_bytes"] = size
                self.record_action("screenrecord_pull", {"ok": True, "bytes": size})
            else:
                self.log(f"screenrecord pull incomplete (rc={rc}): {err.strip()[:160]}")
        except Exception as exc:
            self.log(f"screenrecord pull warning: {exc!r}")
        try:
            self.adb("shell rm -f /sdcard/persona-recording.mp4", timeout=10)
        except Exception:
            pass

    def restore_environment(self) -> None:
        """Best-effort emulator state restoration resilient to adbd disconnects."""
        for cmd in (
            f"shell cmd locale set-app-locales {self.pkg} --locales ''",
            "shell svc wifi enable",
            "shell svc data enable",
            "shell settings put system font_scale 1.0",
            "shell settings put secure high_text_contrast_enabled 0",
            "shell settings put system user_rotation 0",
            "shell settings put system accelerometer_rotation 1",
            "shell settings put global debug.force_rtl 0",
            "shell setprop debug.force_rtl 0",
            "shell service call activity 1599295570",
            "shell cmd uimode night no",
        ):
            try:
                self.adb(cmd, timeout=10)
            except Exception as exc:
                self.log(f"restore_environment warning on '{cmd}': {exc!r}")
        if self.telemetry["agent_device_available"]:
            try:
                self.run_agent_device(["close"], timeout=15)
            except Exception as exc:
                self.log(f"restore_environment agent-device close warning: {exc!r}")

    def enable_and_select_ime(self) -> str:
        """Wait for InputMethodManager registration, then enable and select Rambler Bangla IME."""
        ime_id = ""
        for _ in range(10):
            _, out, _ = self.sh(f"adb shell ime list -a -s | tr -d '\\r' | grep -m1 '^{self.pkg}/'")
            ime_id = out.strip()
            if ime_id:
                break
            time.sleep(2)
        if ime_id:
            self.adb(f"shell ime enable {ime_id}")
            self.adb(f"shell ime set {ime_id}")
            time.sleep(0.8)
            self.telemetry["ime_id"] = ime_id
        return ime_id

    def launch_gboard_home(self, label: str = "gboard-home") -> list[dict]:
        self.adb(
            f"shell am start -W --activity-clear-task -n "
            f"{self.pkg}/com.google.android.libraries.inputmethod.launcher.LauncherActivity"
        )
        time.sleep(2.8)
        _, nodes = self.snap(label, run_ad_audit=True)
        for wizard_try in range(2):
            if not self.find_node(nodes, WIZARD_STEP_RE):
                break
            self.enable_and_select_ime()
            self.adb(
                f"shell am start -W --activity-clear-task -n "
                f"{self.pkg}/com.google.android.libraries.inputmethod.launcher.LauncherActivity"
            )
            time.sleep(2.5)
            _, nodes = self.snap(f"{label}-enabled-{wizard_try}", run_ad_audit=True)
        for idx in range(4):
            if self.find_node(nodes, HOME_READY_ROW_RE):
                break
            btn = self.find_node(nodes, ONBOARDING_BTN_RE)
            if not btn:
                break
            self.tap(btn, f"onboarding-{btn['text']}", wait=1.8)
            _, nodes = self.snap(f"{label}-onboard-{idx}", run_ad_audit=False)
        return nodes

    def launch_rambler_hub(self, label: str = "rambler-hub") -> list[dict]:
        self.adb(
            f"shell am start -W --activity-clear-task -n "
            f"{self.pkg}/dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity"
        )
        time.sleep(2.5)
        _, nodes = self.snap(label, run_ad_audit=True)
        return nodes

    def verify_ime_inflates(self, label: str = "ime-live") -> bool:
        ime_id = self.enable_and_select_ime()
        if not ime_id:
            self.blocking_bugs.append(
                {"type": "missing_ime_service", "screen": label, "detail": f"No IME found for {self.pkg}"}
            )
            return False
        self.adb("shell am start -W -a android.intent.action.INSERT -t vnd.android.cursor.dir/contact")
        for attempt in range(8):
            time.sleep(2.5)
            _, nodes = self.snap(f"{label}-field-{attempt}", run_ad_audit=(attempt == 0))
            edits = [
                n for n in nodes
                if (n["cls"].endswith("EditText") or n.get("kind") == "text-field") and n["pkg"] != self.pkg
            ]
            if edits:
                target = self.find_node(edits, r"^first name$", fields=("text",)) or edits[0]
                self.tap(target, "focus-contact-field", wait=1.6)
                _, kb_nodes = self.snap(f"{label}-keyboard", run_ad_audit=True)
                keys = {
                    ch
                    for n in kb_nodes
                    if (n["pkg"] == self.pkg or n.get("ime_window")) and n["w"] > 0 and n["h"] > 0
                    for val in (n["text"], n["desc"])
                    if val and len(val.strip()) == 1
                    for ch in (val.strip().lower(),)
                    if ch in QWERTY_LETTERS or bool(ARABIC_CHAR_RE.match(ch)) or bool(BANGLA_CHAR_RE.match(ch))
                }
                self.telemetry["ime_rendered_keys"] = len(keys)
                self.telemetry["ime_qwerty_keys"] = len(keys)
                if len(keys) >= 15:
                    return True
                self.blocking_bugs.append(
                    {
                        "type": "ime_keyboard_missing_keys",
                        "screen": f"{label}-keyboard",
                        "detail": f"Only {len(keys)} QWERTY keys rendered after tapping text field",
                    }
                )
                return False
        self.blocking_bugs.append(
            {"type": "contact_field_unavailable", "screen": label, "detail": "Could not open EditText field for IME check"}
        )
        return False

    def journey_onboarding_and_voice_selector(self) -> bool:
        self.adb(
            f"shell am start -W --activity-clear-task -n "
            f"{self.pkg}/com.google.android.libraries.inputmethod.launcher.LauncherActivity"
        )
        time.sleep(2.5)
        _, wiz_nodes = self.snap("rafael-first-run-wizard", run_ad_audit=True)
        self.telemetry["first_run_wizard_seen"] = bool(
            self.find_node(wiz_nodes, r"Step 1|ENABLE IN SETTINGS|SELECT INPUT METHOD")
        )
        self.enable_and_select_ime()
        self.launch_gboard_home("rafael-gboard-home")
        vt_row, _ = self.scroll_find(r"^Voice typing$", "rafael-find-voice-typing", max_scrolls=4)
        if not vt_row:
            self.blocking_bugs.append({"type": "missing_nav_row", "screen": "gboard-home", "detail": "'Voice typing' row missing"})
            return False
        self.tap(vt_row, "open-voice-typing", wait=1.5)
        _, vt_nodes = self.snap("rafael-voice-typing", run_ad_audit=True)

        has_rambler = bool(self.find_node(vt_nodes, r"^Rambler(?:\+)?$"))
        has_offline = bool(self.find_node(vt_nodes, r"^Offline$"))
        has_offline_coming_soon = bool(self.find_node(vt_nodes, r"Coming soon"))
        has_standard = bool(self.find_node(vt_nodes, r"^(Standard|Traditional|Google Voice Typing)$"))
        self.telemetry["voice_selector_options"] = {
            "rambler_plus": has_rambler,
            "standard_or_traditional": has_standard,
            "offline": has_offline,
            "offline_coming_soon": has_offline_coming_soon,
        }
        if not (has_rambler and has_standard and has_offline):
            self.blocking_bugs.append(
                {
                    "type": "voice_selector_incomplete",
                    "screen": "voice-typing",
                    "detail": f"Expected Rambler+, Standard, and Offline selector options, got {self.telemetry['voice_selector_options']}",
                }
            )
            return False
        if self.expect_offline_unlocked:
            if has_offline_coming_soon:
                self.blocking_bugs.append(
                    {
                        "type": "offline_unexpected_coming_soon",
                        "screen": "voice-typing",
                        "detail": "Offline option still displays 'Coming soon' in v42.0.0+",
                    }
                )
                return False
            offline_node = self.find_node(vt_nodes, r"^Offline$")
            self.tap(offline_node, "tap-offline-unlocked", wait=1.0)
            _, after_off = self.snap("rafael-voice-offline-selected", run_ad_audit=False)
            off_radio = next(
                (n for n in after_off if n["cls"].endswith("RadioButton") and re.search(r"^Offline$", n["text"] or "", re.I)),
                None,
            )
            checked = bool(off_radio and off_radio.get("checked"))
            self.telemetry["offline_radio_checked_after_tap"] = checked
            if off_radio is None:
                self.blocking_bugs.append(
                    {
                        "type": "offline_selector_state_unobservable",
                        "screen": "voice-typing",
                        "detail": "Offline RadioButton was missing/unobservable after tapping Offline",
                    }
                )
            elif not checked:
                self.blocking_bugs.append(
                    {
                        "type": "offline_selector_tap_no_effect",
                        "screen": "voice-typing",
                        "detail": "Tapping Offline in Voice typing did not check the Offline RadioButton",
                    }
                )
        else:
            if not has_offline_coming_soon:
                self.blocking_bugs.append(
                    {
                        "type": "offline_coming_soon_missing",
                        "screen": "voice-typing",
                        "detail": "Offline option is missing expected 'Coming soon' summary in Voice typing",
                    }
                )
                return False

            offline_node = self.find_node(vt_nodes, r"^Offline$")
            self.tap(offline_node, "tap-offline-coming-soon", wait=1.0)
            after_off = []
            off_radio = None
            _, after_off = self.snap("rafael-voice-offline-coming-soon", run_ad_audit=False)
            off_radio = next(
                (n for n in after_off if n["cls"].endswith("RadioButton") and re.search(r"^Offline$", n["text"] or "", re.I)),
                None,
            )
            offline_nodes_post = [n for n in after_off if re.search(r"^Offline$", (n["text"] or "").strip(), re.I)]
            offline_disabled = (
                (off_radio is not None and not off_radio.get("enabled", True))
                or any(not n.get("enabled", True) for n in offline_nodes_post)
            )
            self.telemetry["offline_disabled_coming_soon"] = offline_disabled
            if off_radio is None:
                self.telemetry["offline_radio_checked_after_tap"] = False
                self.blocking_bugs.append(
                    {
                        "type": "offline_selector_state_unobservable",
                        "screen": "voice-typing",
                        "detail": "Offline RadioButton was missing/unobservable after tapping Offline",
                    }
                )
            elif off_radio.get("checked"):
                self.telemetry["offline_radio_checked_after_tap"] = True
                self.blocking_bugs.append(
                    {
                        "type": "offline_should_not_activate",
                        "screen": "voice-typing",
                        "detail": "Tapping grayed-out Offline (Coming soon) row checked the Offline RadioButton instead of keeping it disabled",
                    }
                )
            else:
                self.telemetry["offline_radio_checked_after_tap"] = False
                if not offline_disabled:
                    self.blocking_bugs.append(
                        {
                            "type": "offline_not_disabled",
                            "screen": "voice-typing",
                            "detail": "Offline option stayed enabled instead of grayed-out disabled",
                        }
                    )
        rambler_node = next(
            (n for n in after_off if n["cls"].endswith("RadioButton") and re.search(r"^Rambler(?:\+)?$", n["text"] or "", re.I)),
            None,
        ) or self.find_node(after_off, r"^Rambler(?:\+)?$")
        if rambler_node:
            self.tap(rambler_node, "ensure-rambler-plus", wait=0.8)
        self.press_back()
        _, after_back = self.snap("rafael-voice-after-back", run_ad_audit=False)
        if self.find_node(after_back, r"^Use voice typing$|^Dictation type$"):
            self.blocking_bugs.append(
                {
                    "type": "back_navigation_stuck",
                    "screen": "voice-typing",
                    "detail": "System Back (KEYCODE_BACK) failed to exit Voice typing back to Gboard settings",
                }
            )
            nav_up = self.find_node(after_back, r"^Navigate up$")
            if nav_up:
                self.tap(nav_up, "voice-typing-navigate-up", wait=1.5)
                _, after_up = self.snap("rafael-voice-after-nav-up", run_ad_audit=False)
                if self.find_node(after_up, r"^Use voice typing$|^Dictation type$"):
                    self.launch_gboard_home("rafael-gboard-recover")
            else:
                self.launch_gboard_home("rafael-gboard-recover")

        # Check Patches -> Keyboard
        patches_row, _ = self.scroll_find(r"^Patches$", "rafael-find-patches", max_scrolls=4)
        if patches_row:
            self.tap(patches_row, "open-patches", wait=1.4)
            self.snap("rafael-patches", run_ad_audit=True)
            self.press_back()

        # Check About -> Patch Version
        about_row, _ = self.scroll_find(r"^About$", "rafael-find-about", max_scrolls=6)
        if not about_row:
            self.blocking_bugs.append({"type": "missing_nav_row", "screen": "gboard-home", "detail": "'About' row missing"})
            return False
        self.tap(about_row, "open-about", wait=1.5)
        _, about_nodes = self.snap("rafael-about", run_ad_audit=True)
        for idx, n in enumerate(about_nodes):
            if "Patch Version" in (n["text"] or ""):
                nearby = [x["text"] for x in about_nodes[idx : min(len(about_nodes), idx + 4)] if x["text"]]
                self.telemetry["about_patch_version_texts"] = nearby
                break
        if not self.find_node(about_nodes, r"Patch Version"):
            self.blocking_bugs.append({"type": "about_missing_patch_version", "screen": "about", "detail": "'Patch Version' missing in About"})
            return False
        self.press_back()

        return self.verify_ime_inflates("rafael-ime")

    def journey_offline_studio_playground_and_updates(self) -> bool:
        self.launch_rambler_hub("nusrat-hub")

        studio_row, hub_nodes = self.scroll_find(r"^Offline Voice Studio$", "nusrat-find-studio", max_scrolls=5, pkg=self.pkg)
        if not studio_row:
            self.blocking_bugs.append({"type": "missing_hub_row", "screen": "rambler-hub", "detail": "'Offline Voice Studio' row missing"})
            return False
        hub_coming_soon = bool(self.find_node(hub_nodes, r"Coming soon", pkg=self.pkg))
        self.telemetry["hub_offline_studio_coming_soon"] = hub_coming_soon
        if self.expect_offline_unlocked:
            if hub_coming_soon:
                self.blocking_bugs.append(
                    {
                        "type": "offline_studio_unexpected_coming_soon",
                        "screen": "rambler-hub",
                        "detail": "'Offline Voice Studio' on Hub still shows 'Coming soon' in v42.0.0+",
                    }
                )
                return False
            self.tap(studio_row, "open-offline-studio", wait=1.5)
            _, studio_nodes = self.snap("nusrat-offline-studio", run_ad_audit=True)
            has_studio_content = bool(
                self.find_node(
                    studio_nodes,
                    r"Offline readiness|Microphone permission|Native runtime ready|Active ASR packs|On-device ASR|Shobdo Ear FC22",
                    pkg=self.pkg,
                )
            )
            has_redundant_selector = bool(self.find_node(studio_nodes, r"^Voice typing mode$", pkg=self.pkg))
            has_raw_json = bool(self.find_node(studio_nodes, r"ortVersion|nativeLoaded", pkg=self.pkg))
            if not has_studio_content:
                self.blocking_bugs.append(
                    {
                        "type": "offline_studio_empty",
                        "screen": "offline-studio",
                        "detail": "Offline Voice Studio did not render Readiness card or 2-model ASR catalog",
                    }
                )
            if has_redundant_selector or has_raw_json:
                self.blocking_bugs.append(
                    {
                        "type": "offline_studio_legacy_clutter",
                        "screen": "offline-studio",
                        "detail": f"Unexpected legacy UI inside Studio: redundant_selector={has_redundant_selector}, raw_json={has_raw_json}",
                    }
                )
            self.press_back()
            _, back_hub = self.snap("nusrat-studio-after-back", run_ad_audit=False)
            if not self.find_node(back_hub, r"Offline Voice Studio|Live Dictation Playground", pkg=self.pkg):
                self.launch_rambler_hub("nusrat-hub-after-studio")

            ai_row, _ = self.scroll_find(r"^On-Device Bangla AI$", "nusrat-find-bangla-ai", max_scrolls=5, pkg=self.pkg)
            if not ai_row:
                self.blocking_bugs.append(
                    {
                        "type": "missing_hub_row",
                        "screen": "rambler-hub",
                        "detail": "'On-Device Bangla AI' row missing on Hub in v42.0.0+",
                    }
                )
                return False
            self.tap(ai_row, "open-bangla-ai", wait=1.4)
            _, ai_nodes = self.snap("nusrat-bangla-ai", run_ad_audit=True)
            ai_header = bool(self.find_node(ai_nodes, r"100% Local On-Device Bangla AI", pkg=self.pkg))
            checked_switches = [n for n in ai_nodes if n["pkg"] == self.pkg and n["cls"].endswith("Switch") and n.get("checked")]
            self.telemetry["bangla_ai_default_checked_switches"] = len(checked_switches)
            if not ai_header:
                self.blocking_bugs.append(
                    {
                        "type": "bangla_ai_missing_header",
                        "screen": "bangla-ai",
                        "detail": "'On-Device Bangla AI' screen missing expected privacy header card",
                    }
                )
            if checked_switches:
                self.blocking_bugs.append(
                    {
                        "type": "bangla_ai_not_default_off",
                        "screen": "bangla-ai",
                        "detail": f"Expected all Bangla AI switches OFF by default, found {len(checked_switches)} checked",
                    }
                )
            self.press_back()
            _, back_hub2 = self.snap("nusrat-bangla-ai-after-back", run_ad_audit=False)
            if not self.find_node(back_hub2, r"Live Dictation Playground", pkg=self.pkg):
                self.launch_rambler_hub("nusrat-hub-after-bangla-ai")
        else:
            if not hub_coming_soon:
                self.blocking_bugs.append(
                    {
                        "type": "offline_studio_coming_soon_missing",
                        "screen": "rambler-hub",
                        "detail": "'Offline Voice Studio' on Hub is missing expected 'Coming soon' indicator",
                    }
                )
                return False
            self.tap(studio_row, "tap-disabled-offline-studio", wait=1.2)
            _, after_tap = self.snap("nusrat-offline-studio-tapped-stay-hub", run_ad_audit=False)
            opened_broken_studio = bool(
                self.find_node(after_tap, r"Hex post-processing|On-device ASR & translation packs", pkg=self.pkg)
            )
            self.telemetry["hub_offline_studio_stays_on_hub_on_tap"] = not opened_broken_studio
            if opened_broken_studio or (studio_row.get("enabled", True) and studio_row.get("clickable", True)):
                self.blocking_bugs.append(
                    {
                        "type": "offline_studio_not_gated",
                        "screen": "rambler-hub",
                        "detail": f"Disabled Offline Voice Studio opened or stayed clickable (opened={opened_broken_studio}, enabled={studio_row.get('enabled')})",
                    }
                )
                self.launch_rambler_hub("nusrat-hub-recover")

        pg_row, _ = self.scroll_find(r"Live Dictation Playground", "nusrat-find-playground", max_scrolls=5, pkg=self.pkg)
        if not pg_row:
            self.blocking_bugs.append({"type": "missing_hub_row", "screen": "rambler-hub", "detail": "'Live Dictation Playground' missing"})
            return False
        self.tap(pg_row, "open-playground", wait=1.4)
        _, pg_nodes = self.snap("nusrat-playground", run_ad_audit=True)
        pure_chip = self.find_node(pg_nodes, r"^Pure Bangla$", pkg=self.pkg)
        if not pure_chip:
            pure_chip, pg_nodes = self.scroll_find(r"^Pure Bangla$", "nusrat-playground-chip", max_scrolls=3, pkg=self.pkg)
        if not pure_chip:
            self.blocking_bugs.append({"type": "playground_missing_sample", "screen": "playground", "detail": "'Pure Bangla' quick-test chip missing"})
            return False
        self.tap(pure_chip, "tap-pure-bangla-sample", wait=1.8)
        non_output_re = re.compile(
            r"^(?:—|\d+(?:\.\d+)?)\s*ms$|^error$|^Copy output$|^Fix & Learn$|"
            r"^Mixed abc→বাংলা$|^Type above or tap a sample chip|^Pipeline stages"
        )
        final_output_text = ""
        has_bangla_output = False
        did_scroll_final = False
        did_scroll_final_body = False
        for attempt in range(3):
            if attempt > 0:
                time.sleep(1.0)
            snap_name = "nusrat-playground-output" if attempt == 0 else f"nusrat-playground-output-{attempt}"
            _, pg_after = self.snap(snap_name, run_ad_audit=False)
            final_hdr = self.find_node(pg_after, r"^Final output$", fields=("text",), pkg=self.pkg)
            if final_hdr is None and not did_scroll_final:
                did_scroll_final = True
                final_hdr, pg_after = self.scroll_find(r"^Final output$", "nusrat-playground-final", max_scrolls=2, pkg=self.pkg)
            cand_text = ""
            if final_hdr is not None:
                min_y = final_hdr["b"][3] - 4
                cands = [
                    n for n in pg_after
                    if n["pkg"] == self.pkg
                    and n["cls"].endswith("TextView")
                    and n["b"][1] >= min_y
                    and (n["text"] or "").strip()
                    and not (n["text"] or "").strip().startswith("Prompt policy:")
                    and not non_output_re.search((n["text"] or "").strip())
                ]
                cands.sort(key=lambda n: n["b"][1])
                if cands:
                    cand_text = (cands[0]["text"] or "").strip()
            if not cand_text and not did_scroll_final_body:
                did_scroll_final_body = True
                self.swipe_scroll()
                _, pg_after = self.snap("nusrat-playground-final-scroll", run_ad_audit=False)
                final_hdr = self.find_node(pg_after, r"^Final output$", fields=("text",), pkg=self.pkg)
                if final_hdr is not None:
                    min_y = final_hdr["b"][3] - 4
                    cands = [
                        n for n in pg_after
                        if n["pkg"] == self.pkg
                        and n["cls"].endswith("TextView")
                        and n["b"][1] >= min_y
                        and (n["text"] or "").strip()
                        and not (n["text"] or "").strip().startswith("Prompt policy:")
                        and not non_output_re.search((n["text"] or "").strip())
                    ]
                    cands.sort(key=lambda n: n["b"][1])
                    if cands:
                        cand_text = (cands[0]["text"] or "").strip()
            if cand_text:
                final_output_text = cand_text
            if cand_text and BANGLA_CHAR_RE.search(cand_text):
                has_bangla_output = True
                break
        self.telemetry["playground_final_output"] = final_output_text
        self.telemetry["playground_bangla_output_rendered"] = has_bangla_output
        if not has_bangla_output:
            self.blocking_bugs.append(
                {
                    "type": "playground_no_bangla_output",
                    "screen": "playground",
                    "detail": f"Tapping Pure Bangla sample did not render Bengali text inside Final output (got {final_output_text!r})",
                }
            )
            return False

        self.press_back()
        upd_row, _ = self.scroll_find(r"^App updates$", "nusrat-find-updates", max_scrolls=6, pkg=self.pkg)
        if not upd_row:
            self.blocking_bugs.append({"type": "missing_hub_row", "screen": "rambler-hub", "detail": "'App updates' missing on Hub"})
            return False
        self.tap(upd_row, "open-updates", wait=1.3)
        _, upd_nodes = self.snap("nusrat-updates-offline", run_ad_audit=True)
        check_btn = self.find_node(upd_nodes, r"Check for updates now", pkg=self.pkg)
        if not check_btn:
            check_btn, upd_nodes = self.scroll_find(r"Check for updates now", "nusrat-updates-btn", max_scrolls=3, pkg=self.pkg)
        if not check_btn:
            self.blocking_bugs.append({"type": "missing_update_button", "screen": "updates", "detail": "'Check for updates now' missing"})
            return False
        self.tap(check_btn, "tap-check-updates-offline", wait=2.5)
        self.snap("nusrat-updates-after-offline-tap", run_ad_audit=False)
        return True

    def journey_low_vision_a11y_and_settings_audit(self) -> bool:
        self.launch_rambler_hub("kamal-hub-200pct")
        studio_row, kamal_hub = self.scroll_find(r"^Offline Voice Studio$", "kamal-find-offline-studio", max_scrolls=5, pkg=self.pkg)
        if self.expect_offline_unlocked:
            if not studio_row:
                self.blocking_bugs.append({"type": "missing_hub_row", "screen": "rambler-hub-200pct", "detail": "'Offline Voice Studio' unreachable at 200% font scale"})
                return False
            self.tap(studio_row, "open-offline-studio-200pct", wait=1.4)
            _, kamal_studio = self.snap("kamal-offline-studio-200pct", run_ad_audit=True)
            if not self.find_node(
                kamal_studio,
                r"Offline readiness|Microphone permission|Native runtime ready|Active ASR packs|On-device ASR|Shobdo Ear FC22",
                pkg=self.pkg,
            ):
                self.blocking_bugs.append({"type": "offline_studio_empty_200pct", "screen": "offline-studio-200pct", "detail": "Offline Voice Studio failed to open at 200% font scale"})
                return False
            self.press_back()
        else:
            if not studio_row or not self.find_node(kamal_hub, r"Coming soon", pkg=self.pkg):
                self.blocking_bugs.append({"type": "missing_hub_row", "screen": "rambler-hub-200pct", "detail": "Grayed-out 'Offline Voice Studio' (Coming soon) unreachable at 200% font scale"})
                return False
            self.tap(studio_row, "tap-disabled-offline-studio-200pct", wait=1.0)
            _, kamal_after = self.snap("kamal-offline-studio-stay-hub", run_ad_audit=False)
            if self.find_node(kamal_after, r"Hex post-processing|On-device ASR & translation packs", pkg=self.pkg):
                self.blocking_bugs.append({"type": "offline_studio_not_gated", "screen": "rambler-hub-200pct", "detail": "Disabled Offline Voice Studio opened at 200% font scale"})
                return False

        self.launch_rambler_hub("kamal-hub-200pct-sections")
        for pat, label in (
            (r"Rambler Bangla \(engine", "kamal-rambler-bangla"),
            (r"Floating Voice Toolbar", "kamal-floating-toolbar"),
            (r"Voice animations", "kamal-voice-animations"),
        ):
            row, _ = self.scroll_find(pat, f"{label}-find", max_scrolls=5, pkg=self.pkg)
            if not row:
                self.blocking_bugs.append({"type": "missing_hub_row", "screen": "rambler-hub-200pct", "detail": f"Row {pat} unreachable at 200% font scale"})
                return False
            self.tap(row, f"open-{label}", wait=1.5)
            self.snap(label, run_ad_audit=True)
            self.press_back()
            self.snap(f"{label}-back", run_ad_audit=False)

        self.launch_gboard_home("kamal-gboard-200pct")
        patches_row, _ = self.scroll_find(r"^Patches$", "kamal-find-patches", max_scrolls=5)
        if not patches_row:
            self.blocking_bugs.append({"type": "missing_nav_row", "screen": "gboard-home-200pct", "detail": "'Patches' unreachable at 200% font scale"})
            return False
        self.tap(patches_row, "open-patches", wait=1.4)
        kbd_row, _ = self.scroll_find(r"^Keyboard$", "kamal-find-keyboard", max_scrolls=4)
        if kbd_row:
            self.tap(kbd_row, "open-keyboard-patches", wait=1.4)
            self.snap("kamal-patches-keyboard", run_ad_audit=True)
            self.press_back()
        return True

    def journey_rtl_navigation_and_ime(self) -> bool:
        self.launch_gboard_home("layla-gboard-rtl")
        vt_row, _ = self.scroll_find(VOICE_TYPING_ROW_RE, "layla-find-voice-typing", max_scrolls=5)
        if not vt_row:
            self.blocking_bugs.append({"type": "missing_nav_row", "screen": "gboard-rtl", "detail": "'Voice typing' unreachable in RTL"})
            return False
        self.tap(vt_row, "open-voice-typing-rtl", wait=1.4)
        _, vt_nodes = self.snap("layla-voice-typing-rtl", run_ad_audit=True)
        has_offline = bool(self.find_node(vt_nodes, r"Offline"))
        has_coming_soon = bool(self.find_node(vt_nodes, r"Coming soon"))
        off_rtl = next(
            (n for n in vt_nodes if n["cls"].endswith("RadioButton") and re.search(r"^Offline$", n["text"] or "", re.I)),
            None,
        )
        has_rambler_or_3_radios = (
            bool(self.find_node(vt_nodes, r"^Rambler(?:\+)?$|رامبلر|র.?্যাম্বলার"))
            or len([n for n in vt_nodes if n["cls"].endswith("RadioButton")]) >= 3
        )
        if self.expect_offline_unlocked:
            if not (has_offline and not has_coming_soon and has_rambler_or_3_radios):
                self.blocking_bugs.append({"type": "voice_selector_rtl_missing", "screen": "voice-typing-rtl", "detail": "Unlocked Offline/Rambler+ selector missing in RTL"})
                return False
            if off_rtl is not None and not off_rtl.get("enabled", True):
                self.blocking_bugs.append({"type": "offline_rtl_still_disabled", "screen": "voice-typing-rtl", "detail": "Offline radio in RTL is still disabled instead of unlocked"})
                return False
        else:
            if not (has_offline and has_coming_soon and has_rambler_or_3_radios):
                self.blocking_bugs.append({"type": "voice_selector_rtl_missing", "screen": "voice-typing-rtl", "detail": "Offline (Coming soon)/Rambler+ missing in RTL"})
                return False
            if (off_rtl is not None and off_rtl.get("checked")) or (off_rtl is not None and off_rtl.get("enabled", True)):
                self.blocking_bugs.append({"type": "offline_rtl_not_gated", "screen": "voice-typing-rtl", "detail": "Offline radio in RTL is checked or enabled instead of grayed out"})
                return False
        self.press_back()

        self.launch_rambler_hub("layla-hub-rtl")
        studio_row, hub_rtl = self.scroll_find(r"^Offline Voice Studio$", "layla-find-studio-rtl", max_scrolls=5, pkg=self.pkg)
        if self.expect_offline_unlocked:
            if not studio_row or self.find_node(hub_rtl, r"Coming soon", pkg=self.pkg):
                self.blocking_bugs.append({"type": "missing_hub_row", "screen": "rambler-hub-rtl", "detail": "Unlocked 'Offline Voice Studio' unreachable or still Coming soon in RTL"})
                return False
            self.tap(studio_row, "open-studio-rtl", wait=1.4)
            self.snap("layla-studio-rtl", run_ad_audit=True)
            self.press_back()
            _, hub_back = self.snap("layla-studio-back-rtl", run_ad_audit=False)
            if not self.find_node(hub_back, r"Offline Voice Studio|Floating Voice Toolbar", pkg=self.pkg):
                self.launch_rambler_hub("layla-hub-rtl-recover")
        else:
            if not studio_row or not self.find_node(hub_rtl, r"Coming soon", pkg=self.pkg):
                self.blocking_bugs.append({"type": "missing_hub_row", "screen": "rambler-hub-rtl", "detail": "Grayed-out 'Offline Voice Studio' (Coming soon) unreachable in RTL"})
                return False
            self.tap(studio_row, "tap-disabled-studio-rtl", wait=1.0)
        toolbar_row, _ = self.scroll_find(r"Floating Voice Toolbar", "layla-find-toolbar-rtl", max_scrolls=5, pkg=self.pkg)
        if not toolbar_row:
            self.blocking_bugs.append({"type": "missing_hub_row", "screen": "rambler-hub-rtl", "detail": "'Floating Voice Toolbar' unreachable in RTL"})
            return False
        self.tap(toolbar_row, "open-toolbar-rtl", wait=1.5)
        self.snap("layla-toolbar-rtl", run_ad_audit=True)
        self.press_back()

        return self.verify_ime_inflates("layla-ime-rtl")

    def scan_logcat(self) -> dict:
        """Capture bounded logcat safely so adb timeouts still preserve report outputs."""
        logcat_path = os.path.join(self.out_dir, "logcat.txt")
        logcat_err = None
        try:
            rc, _, err = self.sh(f"adb logcat -d -t 5000 -v threadtime > '{logcat_path}'", timeout=25)
            if rc != 0 or not os.path.isfile(logcat_path) or os.path.getsize(logcat_path) == 0:
                logcat_err = f"adb logcat failed (rc={rc}): {err.strip()[:200]}"
                self.log(f"scan_logcat failed: {logcat_err}")
                self.blocking_bugs.append(
                    {"type": "logcat_capture_failed", "screen": "logcat", "detail": logcat_err}
                )
        except Exception as exc:
            logcat_err = repr(exc)
            self.log(f"scan_logcat failed: {logcat_err}")
            self.blocking_bugs.append(
                {"type": "emulator_or_adb_disconnect", "screen": "logcat", "detail": logcat_err}
            )
        lc = ""
        if os.path.isfile(logcat_path):
            with open(logcat_path, encoding="utf-8", errors="replace") as fh:
                lc = fh.read()
        lines = lc.splitlines()
        fatal = bool(re.search(r"FATAL EXCEPTION[^\n]*\n(?:[^\n]*\n){0,5}[^\n]*Process:\s*" + re.escape(self.pkg), lc))
        pkg_pids = set(re.findall(r"Start proc (\d+):" + re.escape(self.pkg) + r"\b", lc))
        pkg_pids.update(re.findall(r"Process:\s*" + re.escape(self.pkg) + r",\s*PID:\s*(\d+)", lc))
        art_hits = []
        for idx, line in enumerate(lines):
            if not ART_ERROR_RE.search(line):
                continue
            m = LOGCAT_PID_RE.match(line)
            pid = m.group(1) if m else None
            same_pid_lines = []
            for cand in lines[max(0, idx - 2) : min(len(lines), idx + 8)]:
                cm = LOGCAT_PID_RE.match(cand)
                if pid is None or cm is None or cm.group(1) == pid:
                    same_pid_lines.append(cand)
            window = "\n".join(same_pid_lines)
            if (pid is not None and pid in pkg_pids) or self.pkg in window or ART_SCOPE_RE.search(window):
                art_hits.append(line.strip())
            elif len(self.false_positives_filtered) < 50:
                self.false_positives_filtered.append(
                    {
                        "type": "unrelated_process_art_warning",
                        "screen": "logcat",
                        "detail": line.strip()[:200],
                    }
                )
        anr = (f"ANR in {self.pkg}") in lc
        if fatal:
            self.blocking_bugs.append({"type": "fatal_exception", "screen": "logcat", "detail": f"FATAL EXCEPTION for {self.pkg}"})
        if anr:
            self.blocking_bugs.append({"type": "anr", "screen": "logcat", "detail": f"ANR in {self.pkg}"})
        if art_hits:
            self.blocking_bugs.append({"type": "art_linkage_error", "screen": "logcat", "detail": art_hits[0]})
        return {"fatal": fatal, "anr": anr, "art_errors": art_hits[:10], "logcat_error": logcat_err}

    def run(self) -> int:
        completed = False
        try:
            self.apply_persona_environment()
            self.start_screen_recording()
            journey_name = self.persona["journey"]
            if journey_name == "onboarding_and_voice_selector":
                completed = self.journey_onboarding_and_voice_selector()
            elif journey_name == "offline_studio_playground_and_updates":
                completed = self.journey_offline_studio_playground_and_updates()
            elif journey_name == "low_vision_a11y_and_settings_audit":
                completed = self.journey_low_vision_a11y_and_settings_audit()
            elif journey_name == "rtl_navigation_and_ime":
                completed = self.journey_rtl_navigation_and_ime()
            else:
                self.blocking_bugs.append({"type": "unknown_journey", "screen": "init", "detail": journey_name})
        except Exception as exc:
            self.blocking_bugs.append({"type": "driver_exception", "screen": "runtime", "detail": repr(exc)})
            completed = False
        finally:
            self.stop_and_pull_recording()
            health = self.scan_logcat()
            self.restore_environment()

        passed = completed and len(self.blocking_bugs) == 0
        report = {
            "persona": self.persona,
            "journey_completed": completed,
            "passed": passed,
            "blocking_bugs": self.blocking_bugs,
            "advisory_findings": self.advisory_findings,
            "false_positives_filtered": self.false_positives_filtered,
            "health": health,
            "telemetry": self.telemetry,
            "action_count": len(self.actions),
        }
        with open(os.path.join(self.out_dir, "report.json"), "w", encoding="utf-8") as fh:
            json.dump(report, fh, indent=2, ensure_ascii=False)

        md_lines = [
            f"### Persona: `{self.persona['id']}` ({self.persona['name']})",
            f"- **Device / Variation:** `{self.persona['profile']}`, locale=`{self.persona['locale']}`, font_scale=`{self.persona['font_scale']}`, RTL=`{self.persona['force_rtl']}`, theme=`{self.persona['theme']}`, network=`{self.persona['network']}`",
            f"- **Journey:** `{self.persona['journey']}` -> **{'PASS' if passed else 'FAIL'}** (completed={completed})",
            f"- **Blocking bugs:** {len(self.blocking_bugs)} | **Advisory UX/A11y findings:** {len(self.advisory_findings)} | **Filtered stock noise:** {len(self.false_positives_filtered)}",
            f"- **agent-device CLI:** `{self.telemetry['agent_device_version'] or 'not available'}` ({len(self.telemetry['agent_device_checks'])} audited screens)",
        ]
        if self.blocking_bugs:
            md_lines.append("- **Blocking Details:**")
            for b in self.blocking_bugs:
                md_lines.append(f"  - `{b['type']}` on `{b['screen']}`: {sanitize_md_text(b['detail'])}")
        if self.advisory_findings:
            md_lines.append("- **Top Advisory UX/A11y Findings:**")
            for f in self.advisory_findings[:8]:
                md_lines.append(f"  - `{f['type']}` on `{f['screen']}`: {sanitize_md_text(f['detail'])}")
        with open(os.path.join(self.out_dir, "report.md"), "w", encoding="utf-8") as fh:
            fh.write("\n".join(md_lines) + "\n")

        self.log(f"Finished persona {self.persona['id']}: passed={passed}, blocking={len(self.blocking_bugs)}, advisory={len(self.advisory_findings)}")
        return 0 if passed else 1


def main() -> int:
    parser = argparse.ArgumentParser(description="Run one Android 15 UX persona test in CI.")
    parser.add_argument("--persona", required=True)
    parser.add_argument("--personas-file", default="tests/e2e/android/personas.json")
    parser.add_argument("--out-dir", required=True)
    parser.add_argument("--package", default=os.environ.get("PACKAGE_NAME", "com.aidev2024.ramblerbangla"))
    parser.add_argument("--release-tag", default=os.environ.get("RELEASE_TAG", ""))
    args = parser.parse_args()

    with open(args.personas_file, encoding="utf-8") as fh:
        personas = json.load(fh)
    persona = next((p for p in personas if p["id"] == args.persona), None)
    if persona is None:
        raise SystemExit(f"Unknown persona id: {args.persona}")

    return PersonaDriver(persona, args.package, args.out_dir, release_tag=args.release_tag).run()


if __name__ == "__main__":
    raise SystemExit(main())
