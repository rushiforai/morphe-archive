#!/usr/bin/env python3
"""Cloud Android 15 multi-persona agentic UX, navigation, and accessibility runner."""
import argparse, json, os, pathlib, re, shutil, subprocess, sys, time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import adb_e2e_common as common  # noqa: E402
from adb_e2e_common import QWERTY_LETTERS  # noqa: E402

BANGLA_CHAR_RE, ARABIC_CHAR_RE = re.compile(r"[\u0980-\u09FF]"), re.compile(r"[\u0621-\u064A]")
VOICE_TYPING_ROW_RE = r"^[\u200e\u200f]*(Voice typing|الكتابة بالصوت|الكتابة الصوتية|الإملاء الصوتي|ভয়েস টাইপিং|ভয়েস টাইপিং)[\u200e\u200f]*$"
HOME_READY_ROW_RE = r"^[\u200e\u200f]*(Languages|Patches|Voice typing|اللغات|الكتابة بالصوت|الكتابة الصوتية|الإملاء الصوتي|ভয়েস টাইপিং|ভয়েস টাইপিং)[\u200e\u200f]*$"
WIZARD_STEP_RE = r"ENABLE IN SETTINGS|SELECT INPUT METHOD|تحديد أسلوب الإدخال|تمكين في الإعدادات|تفعيل في الإعدادات|الانتقال إلى الإعدادات|الخطوة\s*[١٢12]|সেটিংসে চালু|ইনপুট পদ্ধতি"
ONBOARDING_BTN_RE = r"^[\u200e\u200f]*(Done|Skip|Get started|Continue|Allow|Next|While using the app|Only this time|تم|تخطي|البدء|متابعة|السماح|التالي|عند استخدام التطبيق|هذه المرة فقط|সম্পন্ন|এড়িয়ে যান|শুরু করুন|চালিয়ে যান|অনুমতি দিন|পরবর্তী)[\u200e\u200f]*$"
STUDIO_CONTENT_RE = r"Offline readiness|Microphone permission|Native runtime ready|Active ASR packs|On-device ASR|Shobdo Ear FC22"

def sanitize_md_text(text: str) -> str: return common.sanitize_md(text, collapse_ws=False)

def is_offline_unlocked_release(release_tag: str) -> bool:
    raw = str(release_tag or "").strip()
    if not raw or raw.lower() == "latest": return True
    return True if not (m := re.search(r"(\d+)\.(\d+)\.(\d+)", raw)) else tuple(map(int, m.groups())) >= (42, 0, 0)

class PersonaDriver:
    def __init__(self, persona: dict, pkg: str, out_dir: str, release_tag: str = "") -> None:
        self.persona, self.pkg, self.release_tag = persona, pkg, release_tag
        self.expect_offline_unlocked = is_offline_unlocked_release(release_tag)
        self.out_dir = os.path.abspath(out_dir); os.makedirs(self.out_dir, exist_ok=True)
        self.step_counter, self.screenrecord_proc, self.actions, self.blocking_bugs, self.advisory_findings, self.false_positives_filtered = 0, None, [], [], [], []
        self.telemetry = {
            **{k: persona[k] for k in ("profile", "locale", "force_rtl", "font_scale", "high_contrast", "theme", "network", "journey")},
            "persona_id": persona["id"], "orientation": persona.get("orientation", "portrait"), "release_tag": release_tag,
            "expect_offline_unlocked": self.expect_offline_unlocked, "agent_device_available": bool(shutil.which("agent-device")),
            "agent_device_version": "", "agent_device_checks": [], "screens_audited": [], "recording_bytes": 0,
        }
        self.screen_w, self.screen_h = 1080, 2340

    def _bug(self, btype: str, screen: str, detail: str) -> bool: self.blocking_bugs.append({"type": btype, "screen": screen, "detail": detail}); return False
    def _adv(self, ftype: str, screen: str, prefix: str, detail: str) -> None: self.advisory_findings.append({"type": ftype, "screen": screen, "screenshot": f"{prefix}.png", "detail": detail})
    def _filt(self, ftype: str, screen: str, detail: str) -> None: self.false_positives_filtered.append({"type": ftype, "screen": screen, "detail": detail})
    def log(self, msg: str) -> None: common.log(msg, out_dir=self.out_dir, console_prefix=f"[{self.persona['id']}] ", file_prefix=f"[{self.persona['id']}] ")
    def sh(self, cmd: str, timeout: int = 45) -> tuple[int, str, str]: return common.sh_raw(cmd, timeout=timeout)
    def find_node(self, nodes: list[dict], pattern: str, fields: tuple[str, ...] = ("text", "desc"), pkg: str | None = None): return common.find_node(nodes, pattern, fields=fields, pkg=pkg)

    def record_action(self, action: str, detail: dict) -> None:
        entry = {"ts": round(time.time(), 3), "action": action, **detail}; self.actions.append(entry)
        with open(os.path.join(self.out_dir, "actions.jsonl"), "a", encoding="utf-8") as fh: fh.write(json.dumps(entry, ensure_ascii=False) + "\n")

    def adb(self, args: str, timeout: int = 45) -> str:
        rc, out, err = self.sh(f"adb {args}", timeout=timeout)
        if rc != 0 and err.strip(): self.log(f"adb non-zero ({rc}): {args} -> {err.strip()[:200]}")
        return out

    def run_agent_device(self, args: list[str], timeout: int = 30) -> dict:
        if not self.telemetry["agent_device_available"]: return {"ok": False, "stdout": "", "stderr": "", "rc": -1, "reason": "agent-device CLI not installed"}
        cmd = ["agent-device", *args]
        try:
            p = subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)
            res = {"cmd": " ".join(cmd), "rc": p.returncode, "stdout": p.stdout or "", "stderr": (p.stderr or "")[:2000], "ok": p.returncode == 0}
        except Exception as exc:
            res = {"cmd": " ".join(cmd), "rc": -1, "stdout": "", "stderr": repr(exc), "ok": False}
        self.record_action("agent_device", {"cmd": res["cmd"], "rc": res["rc"], "ok": res["ok"], "stdout_len": len(res["stdout"])})
        return res

    def parse_agent_device_nodes(self, raw_nodes: list[dict]) -> list[dict]:
        out: list[dict] = []
        for n in raw_nodes:
            if not isinstance(n, dict) or not isinstance(rect := n.get("rect"), dict): continue
            x, y, w, h = int(rect.get("x", 0)), int(rect.get("y", 0)), max(0, int(rect.get("width", 0))), max(0, int(rect.get("height", 0)))
            lbl, val, ph, cls, kind = str(n.get("label") or ""), str(n.get("value") or ""), str(n.get("placeholder") or ""), str(n.get("type") or ""), str(n.get("kind") or "")
            out.append({
                "text": lbl or val, "desc": val if (val and val != lbl) else ph, "cls": cls, "kind": kind, "ref": str(n.get("ref") or ""),
                "pkg": str(n.get("bundleId") or ""), "res": str(n.get("identifier") or ""), "ime_window": bool(n.get("inputMethodWindow", False)),
                "visible": bool(n.get("visibleToUser", True)), "focused": bool(n.get("focused", False)), "checked": bool(n.get("checked", False)),
                "selected": bool(n.get("selected", False)), "clickable": bool(n.get("hittable", False)), "enabled": bool(n.get("enabled", True)),
                "scrollable": (kind == "scroll-area") or cls.endswith(("ScrollView", "RecyclerView", "ListView")),
                "b": (x, y, x + w, y + h), "w": w, "h": h, "cx": x + w // 2, "cy": y + h // 2,
            })
        return out

    def capture_agent_device_nodes(self, prefix: str, save_json: bool = True) -> tuple[dict | None, list[dict], bool]:
        if not self.telemetry["agent_device_available"]: return None, [], False
        def try_snap(sa):
            res = self.run_agent_device(sa, timeout=30)
            if res["ok"] and res["stdout"].strip():
                try:
                    p = json.loads(res["stdout"])
                    if isinstance(p, dict) and p.get("success") is not False and isinstance(cand := (p.get("data") or {}).get("nodes"), list): return p, cand, res
                except json.JSONDecodeError: pass
            return None, [], res
        payload, raw_nodes, last_res = try_snap(["snapshot", "--json"])
        if payload is None: time.sleep(1.0); payload, raw_nodes, last_res = try_snap(["snapshot", "--json"])
        if payload is None: payload, raw_nodes, last_res = try_snap(["snapshot", "-i", "--json"])
        if save_json:
            common.write_json(os.path.join(self.out_dir, f"{prefix}-snapshot.json"),
                              payload if payload is not None else {"ok": False, "rc": last_res.get("rc"), "stdout_head": (last_res.get("stdout") or "")[:4000], "stderr": last_res.get("stderr") or ""})
        return payload, self.parse_agent_device_nodes(raw_nodes), payload is not None

    def snap(self, name: str, run_ad_audit: bool = False) -> tuple[dict | None, list[dict]]:
        self.step_counter += 1; prefix = f"{self.step_counter:02d}-{name}"; png_path = os.path.join(self.out_dir, f"{prefix}.png")
        def cap(tag):
            try: self.sh(f"adb exec-out screencap -p > '{png_path}'", timeout=25)
            except Exception as exc: self.log(f"{tag} screencap failed on {name}: {exc!r}")
        cap("initial"); snap_payload, nodes, snap_ok = self.capture_agent_device_nodes(prefix, save_json=True)
        nodes, dismissed = self.dismiss_system_dialogs(nodes, name, prefix=prefix)
        if dismissed: cap("post-dismiss"); snap_payload, nodes, snap_ok = self.capture_agent_device_nodes(prefix, save_json=True)
        ad_audit_data = None
        if run_ad_audit and self.telemetry["agent_device_available"]:
            audit_res = self.run_agent_device(["audit", "--json"], timeout=30)
            if audit_res["ok"] and audit_res["stdout"].strip():
                try: ad_audit_data = json.loads(audit_res["stdout"])
                except Exception: ad_audit_data = {"raw": audit_res["stdout"][:2000]}
            common.write_json(os.path.join(self.out_dir, f"{prefix}-agent-device.json"), {"snapshot_ok": snap_ok, "node_count": len(nodes), "snapshot": snap_payload, "audit": ad_audit_data if ad_audit_data is not None else audit_res})
            self.telemetry["agent_device_checks"].append({"screen": name, "snapshot_ok": snap_ok, "node_count": len(nodes), "audit_ok": audit_res["ok"], "audit_summary": ad_audit_data if isinstance(ad_audit_data, dict) else None})
        self.audit_screen(name, prefix, nodes, ad_audit_data); return snap_payload, nodes

    def dismiss_system_dialogs(self, nodes: list[dict], screen_name: str, prefix: str = "") -> tuple[list[dict], bool]:
        dismissed_any = False
        for attempt in range(3):
            if not (btn := common.find_system_anr_action(nodes)): return nodes, dismissed_any
            self.log(f"Dismissing system dialog ({btn['text']}) on {screen_name}")
            self.adb(f"shell input tap {btn['cx']} {btn['cy']}")
            self.record_action("dismiss_system_dialog", {"screen": screen_name, "button": btn["text"], "x": btn["cx"], "y": btn["cy"]})
            dismissed_any = True; time.sleep(1.5)
            _, nodes, _ = self.capture_agent_device_nodes(f"{prefix or screen_name}-dismiss-{attempt}", save_json=False)
        return nodes, dismissed_any

    def tap(self, node_or_xy, label: str, wait: float = 1.0) -> None:
        x, y = (node_or_xy["cx"], node_or_xy["cy"]) if isinstance(node_or_xy, dict) else node_or_xy
        self.adb(f"shell input tap {x} {y}"); self.record_action("tap", {"label": label, "x": x, "y": y}); time.sleep(wait)

    def swipe_scroll(self, y1_frac: float = 0.76, y2_frac: float = 0.28, dur_ms: int = 380, wait: float = 0.8) -> None:
        x, y1, y2 = self.screen_w // 2, int(self.screen_h * y1_frac), int(self.screen_h * y2_frac)
        self.adb(f"shell input swipe {x} {y1} {x} {y2} {dur_ms}"); self.record_action("swipe", {"x": x, "y1": y1, "y2": y2}); time.sleep(wait)

    def press_back(self, wait: float = 1.1) -> None: common.press_back(wait=wait, adb_fn=self.adb); self.record_action("back", {})

    def scroll_find(self, pattern: str, label: str, max_scrolls: int = 8, pkg: str | None = None, audit_last: bool = False):
        eff = max(max_scrolls * 2, max_scrolls + 6) if (self.persona.get("orientation") == "landscape" or self.screen_h < self.screen_w) else max_scrolls
        return common.scroll_find(lambda n, aud: self.snap(n, run_ad_audit=aud)[1], self.swipe_scroll, pattern, label, max_scrolls=eff, pkg=pkg, check_stale=True, audit_first=audit_last)

    def _has_descendant_label(self, parent: dict, nodes: list[dict]) -> bool:
        px1, py1, px2, py2 = parent["b"]
        return any(((n["text"] or "").strip() or (n["desc"] or "").strip()) and n["b"][0] >= px1 - 4 and n["b"][1] >= py1 - 4 and n["b"][2] <= px2 + 4 and n["b"][3] <= py2 + 4 for n in nodes)

    def _is_viewport_edge_scroll_clipped_row(self, item: dict, node: dict, scroll_containers: list[dict]) -> bool:
        if item.get("kind") not in ("small-target", "missing-name") or (node.get("cls") or "").endswith(("EditText", "Button", "ImageButton", "CheckBox", "RadioButton", "Switch", "SeekBar")) or node.get("w", 0) < int(0.85 * self.screen_w):
            return False
        nx1, ny1, nx2, ny2 = node["b"]; density = max(1.0, min(self.screen_w, self.screen_h) / 390.0); det = item.get("detail")
        if isinstance(det, dict) and isinstance(det.get("height"), (int, float)):
            if float(det["height"]) >= (float(det["recommendedSize"]) if isinstance(det.get("recommendedSize"), (int, float)) else 48.0): return False
        elif node.get("h", 0) >= int(48 * density): return False
        containing = [sc for sc in scroll_containers if sc["b"][0] - 8 <= nx1 and nx2 <= sc["b"][2] + 8 and sc["b"][1] - 4 <= ny1 and ny2 <= sc["b"][3] + 4]
        if containing:
            slop = int(52 * density)
            return any(abs(ny1 - sc["b"][1]) <= 6 or abs(ny2 - sc["b"][3]) <= 6 or (sc["b"][3] >= self.screen_h - 4 and ny2 >= sc["b"][3] - slop) for sc in containing)
        return False if scroll_containers else ny2 >= self.screen_h - 4

    def audit_screen(self, name: str, prefix: str, nodes: list[dict], ad_audit_data: dict | None) -> None:
        self.telemetry["screens_audited"].append(name); pkg_nodes = [n for n in nodes if n["pkg"] == self.pkg]
        is_rambler = any(tok in (n["text"] or "") for n in pkg_nodes for tok in ("Rambler", "Hex", "Offline Voice"))
        clickable_pkg = [n for n in pkg_nodes if n.get("visible", True) and n["clickable"] and n["enabled"]
                         and n.get("kind") not in {"scroll-area", "group"} and not n["cls"].endswith(("ScrollView", "RecyclerView", "ViewPager", "ListView"))]
        for n in clickable_pkg:
            x1, y1, x2, y2 = n["b"]; lbl = (n["text"] or n["desc"] or "").strip()
            if n["w"] <= 0 or n["h"] <= 0: self._bug("zero_size_clickable_control", name, f"Clickable control has zero dimension: {n['b']} res={n['res']!r}")
            elif x2 <= 2 or x1 >= self.screen_w - 2: self._bug("offscreen_horizontal_clip", name, f"Clickable control {lbl!r} clipped horizontally outside {self.screen_w}px viewport: {n['b']}")
            elif is_rambler and (x1 < -6 or x2 > self.screen_w + 6): self._adv("horizontal_bounds_overflow", name, prefix, f"Control {lbl!r} extends beyond viewport width {self.screen_w}px: {n['b']}")
            if not lbl and not self._has_descendant_label(n, pkg_nodes):
                self._adv("missing_accessible_label", name, prefix, f"Clickable control ({n['cls']}) at {n['b']} has no text, content-desc, or labeled child") if (is_rambler and not n["res"].startswith("com.google")) else self._filt("stock_or_container_unlabeled_icon", name, f"Filtered stock Gboard clickable node {n['res'] or n['cls']} at {n['b']}")
        if is_rambler:
            leaves = [n for n in clickable_pkg if n["w"] > 0 and n["h"] > 0 and not any(o is not n and o["b"][0] >= n["b"][0] and o["b"][1] >= n["b"][1] and o["b"][2] <= n["b"][2] and o["b"][3] <= n["b"][3] and o["w"] * o["h"] < n["w"] * n["h"] for o in pkg_nodes)]
            for i in range(len(leaves)):
                for j in range(i + 1, len(leaves)):
                    a, b = leaves[i], leaves[j]; ox, oy = max(0, min(a["b"][2], b["b"][2]) - max(a["b"][0], b["b"][0])), max(0, min(a["b"][3], b["b"][3]) - max(a["b"][1], b["b"][1]))
                    if (ox * oy) / max(1, min(a["w"] * a["h"], b["w"] * b["h"])) > 0.50:
                        self._adv("overlapping_controls", name, prefix, f"Controls {(a['text'] or a['desc'])!r} and {(b['text'] or b['desc'])!r} overlap >50% ({a['b']} vs {b['b']})")
        if isinstance(ad_audit_data, dict):
            data_obj = ad_audit_data.get("data") if isinstance(ad_audit_data.get("data"), dict) else ad_audit_data
            if isinstance(issues := data_obj.get("findings") or data_obj.get("issues") or [], list):
                nodes_by_ref = {rk: n for n in nodes if (rk := str(n.get("ref") or "").strip().lstrip("@"))}
                scrolls = [n for n in nodes if n.get("scrollable") and n.get("w", 0) > 0 and n.get("h", 0) > 0]; added = 0
                for item in issues:
                    if isinstance(item, dict) and (rk := str(item.get("ref") or "").strip().lstrip("@")) and (mnode := nodes_by_ref.get(rk)) is not None:
                        npkg = str(mnode.get("pkg") or "").strip()
                        if npkg and npkg != self.pkg: self._filt("foreign_package_audit_finding", name, f"Filtered {npkg} audit {item.get('kind') or 'issue'} ({rk}): {json.dumps(item, ensure_ascii=False)}"); continue
                        if self._is_viewport_edge_scroll_clipped_row(item, mnode, scrolls): self._filt("viewport_edge_scroll_clipped_row", name, f"Filtered scroll-clipped row audit {item.get('kind') or 'issue'} ({rk} @ {mnode['b']}): {json.dumps(item, ensure_ascii=False)}"); continue
                    if added < 10: self._adv("agent_device_audit", name, prefix, json.dumps(item, ensure_ascii=False)); added += 1

    def apply_persona_environment(self) -> None:
        common.ensure_adb_root(sleep_s=1.5, adb_fn=self.adb); self.screen_w, self.screen_h = common.get_screen_size(self.adb)
        self.adb("shell settings put system accelerometer_rotation 0")
        if self.persona.get("orientation") == "landscape":
            self.adb("shell settings put system user_rotation 1"); self.screen_w, self.screen_h = max(self.screen_w, self.screen_h), min(self.screen_w, self.screen_h)
        else: self.adb("shell settings put system user_rotation 0")
        rtl, net = ("1" if self.persona["force_rtl"] else "0"), ("disable" if self.persona["network"] == "offline" else "enable")
        for cmd in (f"shell cmd uimode night {'yes' if self.persona['theme'] == 'dark' else 'no'}", f"shell settings put system font_scale {self.persona['font_scale']}",
                    f"shell settings put secure high_text_contrast_enabled {1 if self.persona['high_contrast'] else 0}", f"shell settings put global debug.force_rtl {rtl}",
                    f"shell setprop debug.force_rtl {rtl}", "shell service call activity 1599295570", f"shell svc wifi {net}", f"shell svc data {net}", "logcat -c"):
            self.adb(cmd)
        if (loc := str(self.persona.get("locale") or "").strip()):
            rc_s, _, err_s = self.sh(f"adb shell cmd locale set-app-locales {self.pkg} --locales {loc}", timeout=15)
            rc_g, out_g, _ = self.sh(f"adb shell cmd locale get-app-locales {self.pkg}", timeout=15)
            self.telemetry["applied_app_locales"] = applied = out_g.strip()
            tokens = [t.strip().replace("_", "-").lower() for t in m.group(1).split(",") if t.strip()] if (m := re.search(r"\[([^\]]*)\]", applied)) else []
            norm_req = loc.replace("_", "-").lower()
            if rc_s != 0 or rc_g != 0 or not any(tok == norm_req or tok.split("-")[0] == norm_req.split("-")[0] for tok in tokens):
                self._bug("locale_apply_failed", "init", f"Requested locale {loc!r} was not applied (rc_set={rc_s}, get={applied!r}, err={err_s.strip()[:120]!r})")
        if self.persona["journey"] != "onboarding_and_voice_selector": self.enable_and_select_ime()
        if self.telemetry["agent_device_available"]:
            self.telemetry["agent_device_version"] = self.run_agent_device(["--version"], timeout=15)["stdout"].strip()
            self.log(f"agent-device open rc={self.run_agent_device(['open', self.pkg, '--platform', 'android'], timeout=35)['rc']}")

    def start_screen_recording(self) -> None:
        try:
            self.adb("shell rm -f /sdcard/persona-recording.mp4", timeout=10)
            rw, rh = (max(640, (self.screen_w // 2) & ~15), max(360, (self.screen_h // 2) & ~15)) if self.screen_w > self.screen_h else (max(360, (self.screen_w // 2) & ~15), max(640, (self.screen_h // 2) & ~15))
            self.screenrecord_proc = subprocess.Popen(["adb", "shell", "screenrecord", "--size", f"{rw}x{rh}", "--bit-rate", "1500000", "--time-limit", "180", "/sdcard/persona-recording.mp4"], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
            self.record_action("screenrecord_start", {"path": "/sdcard/persona-recording.mp4", "size": f"{rw}x{rh}"})
        except Exception as exc: self.log(f"start_screen_recording warning: {exc!r}"); self.screenrecord_proc = None

    def stop_and_pull_recording(self) -> None:
        try: self.sh("adb shell pkill -2 screenrecord", timeout=10)
        except Exception: pass
        if self.screenrecord_proc is not None:
            try: self.screenrecord_proc.wait(timeout=5)
            except Exception:
                try: self.screenrecord_proc.terminate()
                except Exception: pass
            self.screenrecord_proc = None
        time.sleep(1.2); local_mp4 = os.path.join(self.out_dir, "session-recording.mp4")
        try:
            rc, _, err = self.sh(f"adb pull /sdcard/persona-recording.mp4 '{local_mp4}'", timeout=30)
            if rc == 0 and os.path.isfile(local_mp4):
                self.telemetry["recording_bytes"] = sz = os.path.getsize(local_mp4); self.record_action("screenrecord_pull", {"ok": True, "bytes": sz})
            else: self.log(f"screenrecord pull incomplete (rc={rc}): {err.strip()[:160]}")
        except Exception as exc: self.log(f"screenrecord pull warning: {exc!r}")
        try: self.adb("shell rm -f /sdcard/persona-recording.mp4", timeout=10)
        except Exception: pass

    def restore_environment(self) -> None:
        for cmd in (f"shell cmd locale set-app-locales {self.pkg} --locales ''", "shell svc wifi enable", "shell svc data enable", "shell settings put system font_scale 1.0",
                    "shell settings put secure high_text_contrast_enabled 0", "shell settings put system user_rotation 0", "shell settings put system accelerometer_rotation 1",
                    "shell settings put global debug.force_rtl 0", "shell setprop debug.force_rtl 0", "shell service call activity 1599295570", "shell cmd uimode night no"):
            try: self.adb(cmd, timeout=10)
            except Exception as exc: self.log(f"restore_environment warning on '{cmd}': {exc!r}")
        if self.telemetry["agent_device_available"]:
            try: self.run_agent_device(["close"], timeout=15)
            except Exception: pass

    def enable_and_select_ime(self) -> str:
        if (ime_id := common.wait_and_enable_ime(self.pkg, retries=10, interval=2.0, clear_logcat=False, post_set_sleep=0.8)): self.telemetry["ime_id"] = ime_id
        return ime_id

    def launch_gboard_home(self, label: str = "gboard-home") -> list[dict]:
        return common.launch_gboard_home(self.pkg, lambda n, aud: self.snap(n, run_ad_audit=aud)[1], label=label, ready_re=HOME_READY_ROW_RE,
                                         onboard_re=ONBOARDING_BTN_RE, wizard_re=WIZARD_STEP_RE, enable_fn=self.enable_and_select_ime, adb_fn=self.adb,
                                         tap_fn=lambda b, l: self.tap(b, l, wait=1.8), sleep_s=2.8)

    def launch_rambler_hub(self, label: str = "rambler-hub") -> list[dict]:
        return common.launch_rambler_hub(self.pkg, lambda n, aud: self.snap(n, run_ad_audit=aud)[1], label=label, adb_fn=self.adb, sleep_s=2.5)[1]

    def verify_ime_inflates(self, label: str = "ime-live") -> bool:
        if not self.enable_and_select_ime(): return self._bug("missing_ime_service", label, f"No IME found for {self.pkg}")
        self.adb("shell am start -W -a android.intent.action.INSERT -t vnd.android.cursor.dir/contact")
        for attempt in range(8):
            time.sleep(2.5); _, nodes = self.snap(f"{label}-field-{attempt}", run_ad_audit=(attempt == 0))
            edits = [n for n in nodes if (n["cls"].endswith("EditText") or n.get("kind") == "text-field") and n["pkg"] != self.pkg]
            if edits:
                self.tap(self.find_node(edits, r"^first name$", ("text",)) or edits[0], "focus-contact-field", wait=1.6)
                _, kb_nodes = self.snap(f"{label}-keyboard", run_ad_audit=True)
                keys = {ch for n in kb_nodes if (n["pkg"] == self.pkg or n.get("ime_window")) and n["w"] > 0 and n["h"] > 0
                        for val in (n["text"], n["desc"]) if val and len(val.strip()) == 1
                        for ch in (val.strip().lower(),) if ch in QWERTY_LETTERS or ARABIC_CHAR_RE.match(ch) or BANGLA_CHAR_RE.match(ch)}
                self.telemetry["ime_rendered_keys"] = self.telemetry["ime_qwerty_keys"] = len(keys)
                return True if len(keys) >= 15 else self._bug("ime_keyboard_missing_keys", f"{label}-keyboard", f"Only {len(keys)} QWERTY keys rendered after tapping text field")
        return self._bug("contact_field_unavailable", label, "Could not open EditText field for IME check")

    def _check_hub_studio(self, row, hub_nodes, screen: str, snap_tag: str, wait: float = 1.4, check_clutter: bool = False) -> bool:
        if not row: return self._bug("missing_hub_row", screen, "'Offline Voice Studio' row missing")
        hub_cs = bool(self.find_node(hub_nodes, r"Coming soon", pkg=self.pkg))
        if screen == "rambler-hub": self.telemetry["hub_offline_studio_coming_soon"] = hub_cs
        if self.expect_offline_unlocked:
            if hub_cs: return self._bug("offline_studio_unexpected_coming_soon" if screen == "rambler-hub" else "missing_hub_row", screen, "'Offline Voice Studio' still shows 'Coming soon' in v42.0.0+")
            self.tap(row, f"open-{snap_tag}", wait=wait); _, st = self.snap(snap_tag, run_ad_audit=True)
            if not self.find_node(st, STUDIO_CONTENT_RE, pkg=self.pkg): self._bug("offline_studio_empty", screen, "Offline Voice Studio missing Readiness card / ASR catalog")
            if check_clutter and ((hs := bool(self.find_node(st, r"^Voice typing mode$", pkg=self.pkg))) or bool(self.find_node(st, r"ortVersion|nativeLoaded", pkg=self.pkg))):
                self._bug("offline_studio_legacy_clutter", "offline-studio", f"Unexpected legacy UI inside Studio: redundant_selector={hs}")
            self.press_back(); return True
        if not hub_cs: return self._bug("offline_studio_coming_soon_missing" if screen == "rambler-hub" else "missing_hub_row", screen, "'Offline Voice Studio' missing expected 'Coming soon'")
        self.tap(row, f"tap-disabled-{snap_tag}", wait=1.1)
        opened = bool(self.find_node(self.snap(f"{snap_tag}-stay-hub", run_ad_audit=False)[1], r"Hex post-processing|On-device ASR & translation packs", pkg=self.pkg))
        if screen == "rambler-hub": self.telemetry["hub_offline_studio_stays_on_hub_on_tap"] = not opened
        if opened or (screen == "rambler-hub" and row.get("enabled", True) and row.get("clickable", True)):
            self._bug("offline_studio_not_gated", screen, f"Disabled Offline Voice Studio opened or stayed clickable (opened={opened})")
            if screen == "rambler-hub": self.launch_rambler_hub("nusrat-hub-recover")
        return True

    def journey_onboarding_and_voice_selector(self) -> bool:
        self.adb(f"shell am start -W --activity-clear-task -n {self.pkg}/com.google.android.libraries.inputmethod.launcher.LauncherActivity"); time.sleep(2.5)
        self.telemetry["first_run_wizard_seen"] = bool(self.find_node(self.snap("rafael-first-run-wizard", run_ad_audit=True)[1], r"Step 1|ENABLE IN SETTINGS|SELECT INPUT METHOD"))
        self.enable_and_select_ime(); self.launch_gboard_home("rafael-gboard-home")
        vt_row, _ = self.scroll_find(r"^Voice typing$", "rafael-find-voice-typing", max_scrolls=4)
        if not vt_row: return self._bug("missing_nav_row", "gboard-home", "'Voice typing' row missing")
        self.tap(vt_row, "open-voice-typing", wait=1.5); _, vt_nodes = self.snap("rafael-voice-typing", run_ad_audit=True)
        has_r, has_o, has_cs, has_s = (bool(self.find_node(vt_nodes, p)) for p in (r"^Rambler(?:\+)?$", r"^Offline(?:\s*\(Beta\))?$", r"Coming soon", r"^(Standard|Traditional|Google Voice Typing)$"))
        self.telemetry["voice_selector_options"] = {"rambler_plus": has_r, "standard_or_traditional": has_s, "offline": has_o, "offline_coming_soon": has_cs}
        if not (has_r and has_s and has_o): return self._bug("voice_selector_incomplete", "voice-typing", f"Expected selector options missing: {self.telemetry['voice_selector_options']}")
        if self.expect_offline_unlocked and has_cs: return self._bug("offline_unexpected_coming_soon", "voice-typing", "Offline option still displays 'Coming soon' in v42.0.0+")
        if not self.expect_offline_unlocked and not has_cs: return self._bug("offline_coming_soon_missing", "voice-typing", "Offline option missing expected 'Coming soon' summary")
        self.tap(self.find_node(vt_nodes, r"^Offline(?:\s*\(Beta\))?$"), "tap-offline", wait=1.0)
        _, after_off = self.snap("rafael-voice-offline-" + ("selected" if self.expect_offline_unlocked else "coming-soon"), run_ad_audit=False)
        off_r = next((n for n in after_off if n["cls"].endswith("RadioButton") and re.search(r"^Offline(?:\s*\(Beta\))?$", n["text"] or "", re.I)), None)
        checked = bool(off_r and off_r.get("checked")); self.telemetry["offline_radio_checked_after_tap"] = checked
        if off_r is None: self._bug("offline_selector_state_unobservable", "voice-typing", "Offline RadioButton missing after tap")
        elif self.expect_offline_unlocked and not checked: self._bug("offline_selector_tap_no_effect", "voice-typing", "Tapping Offline did not check Offline RadioButton")
        elif not self.expect_offline_unlocked:
            off_dis = (not off_r.get("enabled", True)) or any(not n.get("enabled", True) for n in after_off if re.search(r"^Offline(?:\s*\(Beta\))?$", (n["text"] or "").strip(), re.I))
            self.telemetry["offline_disabled_coming_soon"] = off_dis
            if checked: self._bug("offline_should_not_activate", "voice-typing", "Grayed-out Offline row became checked")
            elif not off_dis: self._bug("offline_not_disabled", "voice-typing", "Offline option stayed enabled instead of disabled")
        if (rn := next((n for n in after_off if n["cls"].endswith("RadioButton") and re.search(r"^Rambler(?:\+)?$", n["text"] or "", re.I)), None) or self.find_node(after_off, r"^Rambler(?:\+)?$")):
            self.tap(rn, "ensure-rambler-plus", wait=0.8)
        self.press_back(); _, after_back = self.snap("rafael-voice-after-back", run_ad_audit=False)
        if self.find_node(after_back, r"^Use voice typing$|^Dictation type$"):
            self._bug("back_navigation_stuck", "voice-typing", "System Back failed to exit Voice typing")
            if (nav_up := self.find_node(after_back, r"^Navigate up$")):
                self.tap(nav_up, "voice-typing-navigate-up", wait=1.5)
                if self.find_node(self.snap("rafael-voice-after-nav-up", run_ad_audit=False)[1], r"^Use voice typing$|^Dictation type$"): self.launch_gboard_home("rafael-gboard-recover")
            else: self.launch_gboard_home("rafael-gboard-recover")
        if (pr := self.scroll_find(r"^Patches$", "rafael-find-patches", max_scrolls=4)[0]):
            self.tap(pr, "open-patches", wait=1.4); self.snap("rafael-patches", run_ad_audit=True); self.press_back()
        about_row, _ = self.scroll_find(r"^About$", "rafael-find-about", max_scrolls=6)
        if not about_row: return self._bug("missing_nav_row", "gboard-home", "'About' row missing")
        self.tap(about_row, "open-about", wait=1.5); _, about_nodes = self.snap("rafael-about", run_ad_audit=True)
        for idx, n in enumerate(about_nodes):
            if "Patch Version" in (n["text"] or ""): self.telemetry["about_patch_version_texts"] = [x["text"] for x in about_nodes[idx : idx + 4] if x["text"]]; break
        if not self.find_node(about_nodes, r"Patch Version"): return self._bug("about_missing_patch_version", "about", "'Patch Version' missing in About")
        self.press_back(); return self.verify_ime_inflates("rafael-ime")

    def _extract_playground_output(self, nodes, non_output_re) -> str:
        if (hdr := self.find_node(nodes, r"^Final output$", fields=("text",), pkg=self.pkg)) is None: return ""
        cands = sorted([n for n in nodes if n["pkg"] == self.pkg and n["cls"].endswith("TextView") and n["b"][1] >= hdr["b"][3] - 4
                        and (t := (n["text"] or "").strip()) and not t.startswith("Prompt policy:") and not non_output_re.search(t)], key=lambda n: n["b"][1])
        return (cands[0]["text"] or "").strip() if cands else ""

    def journey_offline_studio_playground_and_updates(self) -> bool:
        self.launch_rambler_hub("nusrat-hub")
        row, hub_nodes = self.scroll_find(r"^Offline Voice Studio$", "nusrat-find-studio", max_scrolls=5, pkg=self.pkg)
        if not self._check_hub_studio(row, hub_nodes, "rambler-hub", "nusrat-offline-studio", wait=1.5, check_clutter=True): return False
        if self.expect_offline_unlocked:
            if not self.find_node(self.snap("nusrat-studio-after-back", run_ad_audit=False)[1], r"Offline Voice Studio|Live Dictation Playground", pkg=self.pkg): self.launch_rambler_hub("nusrat-hub-after-studio")
            ai_row, _ = self.scroll_find(r"^On-Device Bangla AI$", "nusrat-find-bangla-ai", max_scrolls=5, pkg=self.pkg)
            if not ai_row: return self._bug("missing_hub_row", "rambler-hub", "'On-Device Bangla AI' row missing on Hub in v42.0.0+")
            self.tap(ai_row, "open-bangla-ai", wait=1.4); _, ai_nodes = self.snap("nusrat-bangla-ai", run_ad_audit=True)
            checked = [n for n in ai_nodes if n["pkg"] == self.pkg and n["cls"].endswith("Switch") and n.get("checked")]
            self.telemetry["bangla_ai_default_checked_switches"] = len(checked)
            if not self.find_node(ai_nodes, r"100% Local On-Device Bangla AI", pkg=self.pkg): self._bug("bangla_ai_missing_header", "bangla-ai", "'On-Device Bangla AI' missing privacy header card")
            if checked: self._bug("bangla_ai_not_default_off", "bangla-ai", f"Expected all Bangla AI switches OFF by default, found {len(checked)} checked")
            self.press_back()
            if not self.find_node(self.snap("nusrat-bangla-ai-after-back", run_ad_audit=False)[1], r"Live Dictation Playground", pkg=self.pkg): self.launch_rambler_hub("nusrat-hub-after-bangla-ai")
        pg_row, _ = self.scroll_find(r"Live Dictation Playground", "nusrat-find-playground", max_scrolls=5, pkg=self.pkg)
        if not pg_row: return self._bug("missing_hub_row", "rambler-hub", "'Live Dictation Playground' missing")
        self.tap(pg_row, "open-playground", wait=1.4); _, pg_nodes = self.snap("nusrat-playground", run_ad_audit=True)
        chip = self.find_node(pg_nodes, r"^Pure Bangla$", pkg=self.pkg) or self.scroll_find(r"^Pure Bangla$", "nusrat-playground-chip", max_scrolls=3, pkg=self.pkg)[0]
        if not chip: return self._bug("playground_missing_sample", "playground", "'Pure Bangla' quick-test chip missing")
        self.tap(chip, "tap-pure-bangla-sample", wait=1.8)
        non_out = re.compile(r"^(?:—|\d+(?:\.\d+)?)\s*ms$|^error$|^Copy output$|^Fix & Learn$|^Mixed abc→বাংলা$|^Type above or tap a sample chip|^Pipeline stages")
        final_out, has_bn, did_hdr, did_body = "", False, False, False
        for attempt in range(3):
            if attempt > 0: time.sleep(1.0)
            _, pg_after = self.snap("nusrat-playground-output" if attempt == 0 else f"nusrat-playground-output-{attempt}", run_ad_audit=False)
            if self.find_node(pg_after, r"^Final output$", ("text",), self.pkg) is None and not did_hdr:
                did_hdr = True; _, pg_after = self.scroll_find(r"^Final output$", "nusrat-playground-final", max_scrolls=2, pkg=self.pkg)
            cand = self._extract_playground_output(pg_after, non_out)
            if not cand and not did_body:
                did_body = True; self.swipe_scroll(); cand = self._extract_playground_output(self.snap("nusrat-playground-final-scroll", run_ad_audit=False)[1], non_out)
            if cand: final_out = cand
            if cand and BANGLA_CHAR_RE.search(cand): has_bn = True; break
        self.telemetry["playground_final_output"], self.telemetry["playground_bangla_output_rendered"] = final_out, has_bn
        if not has_bn: return self._bug("playground_no_bangla_output", "playground", f"Pure Bangla did not render Bengali output (got {final_out!r})")
        self.press_back(); upd_row, _ = self.scroll_find(r"^App updates$", "nusrat-find-updates", max_scrolls=6, pkg=self.pkg)
        if not upd_row: return self._bug("missing_hub_row", "rambler-hub", "'App updates' missing on Hub")
        self.tap(upd_row, "open-updates", wait=1.3); _, upd_nodes = self.snap("nusrat-updates-offline", run_ad_audit=True)
        chk = self.find_node(upd_nodes, r"Check for updates now", pkg=self.pkg) or self.scroll_find(r"Check for updates now", "nusrat-updates-btn", max_scrolls=3, pkg=self.pkg)[0]
        if not chk: return self._bug("missing_update_button", "updates", "'Check for updates now' missing")
        self.tap(chk, "tap-check-updates-offline", wait=2.5); self.snap("nusrat-updates-after-offline-tap", run_ad_audit=False); return True

    def journey_low_vision_a11y_and_settings_audit(self) -> bool:
        self.launch_rambler_hub("kamal-hub-200pct")
        row, hub_nodes = self.scroll_find(r"^Offline Voice Studio$", "kamal-find-offline-studio", max_scrolls=5, pkg=self.pkg)
        if not self._check_hub_studio(row, hub_nodes, "rambler-hub-200pct", "kamal-offline-studio-200pct", wait=1.4): return False
        self.launch_rambler_hub("kamal-hub-200pct-sections")
        for pat, label in ((r"Rambler Bangla \(engine", "kamal-rambler-bangla"), (r"Floating Voice Toolbar", "kamal-floating-toolbar"), (r"Voice animations", "kamal-voice-animations")):
            row, _ = self.scroll_find(pat, f"{label}-find", max_scrolls=5, pkg=self.pkg)
            if not row: return self._bug("missing_hub_row", "rambler-hub-200pct", f"Row {pat} unreachable at 200% font scale")
            self.tap(row, f"open-{label}", wait=1.5); self.snap(label, run_ad_audit=True); self.press_back(); self.snap(f"{label}-back", run_ad_audit=False)
        self.launch_gboard_home("kamal-gboard-200pct"); patches_row, _ = self.scroll_find(r"^Patches$", "kamal-find-patches", max_scrolls=5)
        if not patches_row: return self._bug("missing_nav_row", "gboard-home-200pct", "'Patches' unreachable at 200% font scale")
        self.tap(patches_row, "open-patches", wait=1.4)
        if (kbd_row := self.scroll_find(r"^Keyboard$", "kamal-find-keyboard", max_scrolls=4)[0]):
            self.tap(kbd_row, "open-keyboard-patches", wait=1.4); self.snap("kamal-patches-keyboard", run_ad_audit=True); self.press_back()
        return True

    def journey_rtl_navigation_and_ime(self) -> bool:
        self.launch_gboard_home("layla-gboard-rtl"); vt_row, _ = self.scroll_find(VOICE_TYPING_ROW_RE, "layla-find-voice-typing", max_scrolls=5)
        if not vt_row: return self._bug("missing_nav_row", "gboard-rtl", "'Voice typing' unreachable in RTL")
        self.tap(vt_row, "open-voice-typing-rtl", wait=1.4); _, vt_nodes = self.snap("layla-voice-typing-rtl", run_ad_audit=True)
        has_off, has_cs = bool(self.find_node(vt_nodes, r"Offline")), bool(self.find_node(vt_nodes, r"Coming soon"))
        off_rtl = next((n for n in vt_nodes if n["cls"].endswith("RadioButton") and re.search(r"^Offline(?:\s*\(Beta\))?$", n["text"] or "", re.I)), None)
        has_3 = bool(self.find_node(vt_nodes, r"^Rambler(?:\+)?$|رامبلر|র.?্যাম্বলার")) or len([n for n in vt_nodes if n["cls"].endswith("RadioButton")]) >= 3
        if self.expect_offline_unlocked:
            if not (has_off and not has_cs and has_3): return self._bug("voice_selector_rtl_missing", "voice-typing-rtl", "Unlocked Offline/Rambler+ selector missing in RTL")
            if off_rtl is not None and not off_rtl.get("enabled", True): return self._bug("offline_rtl_still_disabled", "voice-typing-rtl", "Offline radio in RTL still disabled")
        else:
            if not (has_off and has_cs and has_3): return self._bug("voice_selector_rtl_missing", "voice-typing-rtl", "Offline (Coming soon)/Rambler+ missing in RTL")
            if off_rtl is not None and (off_rtl.get("checked") or off_rtl.get("enabled", True)): return self._bug("offline_rtl_not_gated", "voice-typing-rtl", "Offline radio in RTL checked or enabled instead of grayed out")
        self.press_back(); self.launch_rambler_hub("layla-hub-rtl")
        studio_row, hub_rtl = self.scroll_find(r"^Offline Voice Studio$", "layla-find-studio-rtl", max_scrolls=5, pkg=self.pkg)
        if not self._check_hub_studio(studio_row, hub_rtl, "rambler-hub-rtl", "layla-studio-rtl", wait=1.4): return False
        if self.expect_offline_unlocked and not self.find_node(self.snap("layla-studio-back-rtl", run_ad_audit=False)[1], r"Offline Voice Studio|Floating Voice Toolbar", pkg=self.pkg):
            self.launch_rambler_hub("layla-hub-rtl-recover")
        tb_row, _ = self.scroll_find(r"Floating Voice Toolbar", "layla-find-toolbar-rtl", max_scrolls=5, pkg=self.pkg)
        if not tb_row: return self._bug("missing_hub_row", "rambler-hub-rtl", "'Floating Voice Toolbar' unreachable in RTL")
        self.tap(tb_row, "open-toolbar-rtl", wait=1.5); self.snap("layla-toolbar-rtl", run_ad_audit=True); self.press_back(); return self.verify_ime_inflates("layla-ime-rtl")

    def scan_logcat(self) -> dict:
        logcat_path, logcat_err = os.path.join(self.out_dir, "logcat.txt"), None
        try:
            rc, _, err = self.sh(f"adb logcat -d -t 5000 -v threadtime > '{logcat_path}'", timeout=25)
            if rc != 0 or not os.path.isfile(logcat_path) or os.path.getsize(logcat_path) == 0:
                logcat_err = f"adb logcat failed (rc={rc}): {err.strip()[:200]}"; self.log(f"scan_logcat failed: {logcat_err}"); self._bug("logcat_capture_failed", "logcat", logcat_err)
        except Exception as exc:
            logcat_err = repr(exc); self.log(f"scan_logcat failed: {logcat_err}"); self._bug("emulator_or_adb_disconnect", "logcat", logcat_err)
        lc = pathlib.Path(logcat_path).read_text(encoding="utf-8", errors="replace") if os.path.isfile(logcat_path) else ""
        res = common.scan_logcat_errors(lc, self.pkg, on_filtered=lambda line: self._filt("unrelated_process_art_warning", "logcat", line[:200]) if len(self.false_positives_filtered) < 50 else None)
        if res["fatal"]: self._bug("fatal_exception", "logcat", f"FATAL EXCEPTION for {self.pkg}")
        if res["anr"]: self._bug("anr", "logcat", f"ANR in {self.pkg}")
        if res["art_errors"]: self._bug("art_linkage_error", "logcat", res["art_errors"][0])
        return {**res, "logcat_error": logcat_err}

    def run(self) -> int:
        completed, journeys = False, {"onboarding_and_voice_selector": self.journey_onboarding_and_voice_selector, "offline_studio_playground_and_updates": self.journey_offline_studio_playground_and_updates,
                                      "low_vision_a11y_and_settings_audit": self.journey_low_vision_a11y_and_settings_audit, "rtl_navigation_and_ime": self.journey_rtl_navigation_and_ime}
        try:
            self.apply_persona_environment(); self.start_screen_recording()
            completed = journeys[self.persona["journey"]]() if self.persona["journey"] in journeys else self._bug("unknown_journey", "init", self.persona["journey"])
        except Exception as exc: self._bug("driver_exception", "runtime", repr(exc)); completed = False
        finally: self.stop_and_pull_recording(); health = self.scan_logcat(); self.restore_environment()
        passed, p = completed and not self.blocking_bugs, self.persona
        common.write_json(os.path.join(self.out_dir, "report.json"), {
            "persona": p, "journey_completed": completed, "passed": passed, "blocking_bugs": self.blocking_bugs, "advisory_findings": self.advisory_findings,
            "false_positives_filtered": self.false_positives_filtered, "health": health, "telemetry": self.telemetry, "action_count": len(self.actions),
        })
        md = [f"### Persona: `{p['id']}` ({p['name']})",
              f"- **Device / Variation:** `{p['profile']}`, locale=`{p['locale']}`, font_scale=`{p['font_scale']}`, RTL=`{p['force_rtl']}`, theme=`{p['theme']}`, network=`{p['network']}`",
              f"- **Journey:** `{p['journey']}` -> **{'PASS' if passed else 'FAIL'}** (completed={completed})",
              f"- **Blocking bugs:** {len(self.blocking_bugs)} | **Advisory UX/A11y findings:** {len(self.advisory_findings)} | **Filtered stock noise:** {len(self.false_positives_filtered)}",
              f"- **agent-device CLI:** `{self.telemetry['agent_device_version'] or 'not available'}` ({len(self.telemetry['agent_device_checks'])} audited screens)"]
        if self.blocking_bugs: md += ["- **Blocking Details:**"] + [f"  - `{b['type']}` on `{b['screen']}`: {sanitize_md_text(b['detail'])}" for b in self.blocking_bugs]
        if self.advisory_findings: md += ["- **Top Advisory UX/A11y Findings:**"] + [f"  - `{f['type']}` on `{f['screen']}`: {sanitize_md_text(f['detail'])}" for f in self.advisory_findings[:8]]
        pathlib.Path(self.out_dir, "report.md").write_text("\n".join(md) + "\n", encoding="utf-8")
        self.log(f"Finished persona {p['id']}: passed={passed}, blocking={len(self.blocking_bugs)}, advisory={len(self.advisory_findings)}"); return 0 if passed else 1

def main() -> int:
    ap = argparse.ArgumentParser(description="Run one Android 15 UX persona test in CI.")
    for f, k in (("--persona", {"required": True}), ("--personas-file", {"default": "tests/e2e/android/personas.json"}), ("--out-dir", {"required": True}),
                 ("--package", {"default": os.environ.get("PACKAGE_NAME", common.PKG)}), ("--release-tag", {"default": os.environ.get("RELEASE_TAG", "")})):
        ap.add_argument(f, **k)
    args = ap.parse_args(); personas = json.loads(pathlib.Path(args.personas_file).read_text(encoding="utf-8"))
    if (persona := next((p for p in personas if p["id"] == args.persona), None)) is None: raise SystemExit(f"Unknown persona id: {args.persona}")
    return PersonaDriver(persona, args.package, args.out_dir, release_tag=args.release_tag).run()

if __name__ == "__main__":
    raise SystemExit(main())
