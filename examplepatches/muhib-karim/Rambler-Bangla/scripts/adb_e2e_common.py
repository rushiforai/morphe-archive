"""Shared ADB, UIAutomator, PNG, logcat, and reporting helpers for Android E2E scripts."""
from __future__ import annotations

import json, os, re, shlex, struct, subprocess, sys, time, traceback, zlib
import xml.etree.ElementTree as ET

PKG = os.environ.get("PACKAGE_NAME", "com.aidev2024.ramblerbangla")
PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"
VERTICAL_SLOT_FRACS = {"drag": 20/314, "mic": 48/314, "backspace": 86/314, "enter": 120/314, "language": 154/314, "settings": 187/314, "flip": 219/314, "shrink": 251/314, "keyboard": 284/314}
HORIZONTAL_SLOT_FRACS = {"drag": 20/320, "mic": 48/320, "backspace": 86/320, "enter": 120/320, "language": 157/320, "settings": 193/320, "flip": 225/320, "shrink": 257/320, "keyboard": 290/320}
TOOLBAR_DESC_RE, ORB_DESC_RE = r"Rambler Floating Voice Toolbar", r"Rambler Voice Orb"
EDGE_HANDLE_DESC_RE, BACKSPACE_CHIP_DESC_RE, SEND_CHIP_DESC_RE = r"Rambler docked handle", r"^Delete character$", r"^Enter$"
MODE_PILL_RE = re.compile(r"(MIX\s*·\s*Bangla\s*\+\s*English|বাংলা\s*·\s*Pure\s*Bangla|EN\s*·\s*English)", re.I)
QWERTY_LETTERS = set("qwertyuiopasdfghjklzxcvbnm")
BANGLA_KEY_RE = re.compile(r"^[\u0980-\u09FF]{1,2}$")
ART_ERROR_RE = re.compile(r"(VerifyError|Verifier rejected class|Rejecting class|Verification error|Hard fail|LinkageError|IllegalAccessError|AbstractMethodError|NoSuchMethodError|NoSuchFieldError|ClassNotFoundException)")
LOGCAT_PID_RE = re.compile(r"^\d{2}-\d{2}\s+\d{2}:\d{2}:\d{2}\.\d+\s+(\d+)\s+\d+\s+[VDIWEFA]\s+")
ART_SCOPE_RE = re.compile(r"(rambler|gboardpatches|pixelboard|abotmaker|com\.google\.android\.(?:inputmethod|libraries\.inputmethod)|dex2oat)")

def sanitize_md(text: str, *, collapse_ws: bool = False) -> str:
    s = re.sub(r"\s+", " ", str(text or "")).strip() if collapse_ws else str(text or "").replace("\n", " ")
    return re.sub(r"@([A-Za-z0-9_-]+)", r"ref:\1", s)

def write_json(path: str, data) -> None:
    os.makedirs(os.path.dirname(os.path.abspath(path)), exist_ok=True)
    with open(path, "w", encoding="utf-8") as fh:
        json.dump(data, fh, indent=2, ensure_ascii=False)

def log(*args, out_dir: str = ".", console_prefix: str = "", file_prefix: str = "") -> None:
    os.makedirs(out_dir, exist_ok=True)
    msg = " ".join(str(x) for x in args)
    print(f"{console_prefix}{msg}", flush=True)
    with open(os.path.join(out_dir, "driver.log"), "a", encoding="utf-8") as fh:
        fh.write(f"{file_prefix}{msg}\n")

def sh_raw(cmd: str, timeout: int = 60) -> tuple[int, str, str]:
    p = subprocess.run(cmd, shell=True, capture_output=True, text=True, timeout=timeout)
    return p.returncode, p.stdout or "", p.stderr or ""

def sh(cmd: str, check: bool = False, timeout: int = 60, out_dir: str | None = None) -> str:
    rc, out, err = sh_raw(cmd, timeout=timeout)
    if check and rc != 0:
        log("CMD FAIL", cmd, out, err, out_dir=out_dir or ".")
    return out

def adb(args: str, timeout: int = 60) -> str:
    return sh("adb " + args, timeout=timeout)

def ensure_adb_root(sleep_s: float = 2.0, adb_fn=adb) -> None:
    if adb_fn("shell id -u").strip() != "0":
        adb_fn("root"); time.sleep(sleep_s); adb_fn("wait-for-device")
    adb_fn("shell settings put secure anr_show_background 0")
    adb_fn("shell wm dismiss-keyguard")

def get_screen_size(adb_fn=adb) -> tuple[int, int]:
    m = re.search(r"(\d+)x(\d+)", adb_fn("shell wm size"))
    return (int(m.group(1)), int(m.group(2))) if m else (1080, 2340)

def tap(x: int, y: int, wait: float = 0.9, adb_fn=adb) -> None:
    adb_fn(f"shell input tap {int(x)} {int(y)}")
    if wait > 0: time.sleep(wait)

def fast_drag(x1: int, y1: int, x2: int, y2: int, duration_ms: int = 240, wait: float = 1.0, adb_fn=adb) -> None:
    adb_fn(f"shell input swipe {int(x1)} {int(y1)} {int(x2)} {int(y2)} {int(duration_ms)}")
    if wait > 0: time.sleep(wait)

def press_back(wait: float = 1.0, adb_fn=adb) -> None:
    adb_fn("shell input keyevent 4")
    if wait > 0: time.sleep(wait)

def screencap_only(name: str, out_dir: str = ".", step_ref: list[int] | None = None) -> str:
    os.makedirs(out_dir, exist_ok=True)
    if step_ref is not None:
        step_ref[0] += 1; fname = f"{step_ref[0]:02d}-{name}.png"
    else:
        fname = f"{name}.png"
    png_path = os.path.join(out_dir, fname)
    sh(f"adb exec-out screencap -p > {shlex.quote(png_path)}", timeout=25)
    return png_path

def dump_uiautomator_xml(remote: str = "/sdcard/d.xml", adb_fn=adb) -> str:
    xml = ""
    for flag in ("--windows ", ""):
        adb_fn(f"shell rm -f {remote}")
        adb_fn(f"shell uiautomator dump {flag}{remote}")
        xml = adb_fn(f"exec-out cat {remote}")
        if "<hierarchy" in xml: break
    return xml

def snap(name: str, out_dir: str = ".", step_ref: list[int] | None = None, remote: str = "/sdcard/d.xml") -> str:
    png_path = screencap_only(name, out_dir=out_dir, step_ref=step_ref)
    xml = dump_uiautomator_xml(remote=remote)
    with open(png_path[:-4] + ".xml", "w", encoding="utf-8") as fh:
        fh.write(xml)
    return xml

def parse_nodes(xml: str, log_fn=None) -> list[dict]:
    if not xml or "<hierarchy" not in xml: return []
    xml = xml[xml.index("<"):]
    if (end := xml.rfind(">")) < 0: return []
    try:
        root = ET.fromstring(xml[: end + 1])
    except ET.ParseError as err:
        if log_fn: log_fn("xml parse error", err)
        return []
    out = []
    for n in root.iter("node"):
        if len(b := re.findall(r"-?\d+", n.get("bounds", ""))) != 4: continue
        x1, y1, x2, y2 = map(int, b)
        out.append({
            "text": n.get("text", ""), "desc": n.get("content-desc", ""), "cls": n.get("class", ""), "pkg": n.get("package", ""), "res": n.get("resource-id", ""),
            "focused": n.get("focused") == "true", "checked": n.get("checked") == "true", "selected": n.get("selected") == "true",
            "clickable": n.get("clickable") == "true", "enabled": n.get("enabled", "true") == "true",
            "b": (x1, y1, x2, y2), "w": max(0, x2 - x1), "h": max(0, y2 - y1), "cx": (x1 + x2) // 2, "cy": (y1 + y2) // 2,
        })
    return out

def find_node(ns: list[dict], pat: str, fields: tuple[str, ...] = ("text", "desc"), pkg: str | None = None):
    rx = re.compile(pat, re.I)
    return next((n for n in ns if (not pkg or n["pkg"] == pkg) and any(rx.search(n[f] or "") for f in fields)), None)

def find_system_anr_action(ns: list[dict]):
    if not find_node(ns, r"(isn't responding|keeps stopping)"): return None
    return next((btn for pat in (r"^Close app$", r"^Wait$", r"^OK$") if (btn := find_node(ns, pat, fields=("text",)))), None)

def dismiss_system_dialogs(ns: list[dict], prefix: str = "dismiss-dialog", max_attempts: int = 4, snap_fn=None) -> list[dict]:
    for attempt in range(max_attempts):
        if not (btn := find_system_anr_action(ns)): return ns
        log("dismissing system dialog via:", btn["text"])
        tap(btn["cx"], btn["cy"], wait=1.5)
        ns = snap_fn(f"{prefix}-{attempt}") if snap_fn else parse_nodes(snap(f"{prefix}-{attempt}"))
    return ns

def toolbar_button_center(bounds, vertical: bool, button_name: str) -> tuple[int, int]:
    x1, y1, x2, y2 = bounds
    if vertical: return (x1 + x2) // 2, int(round(y1 + (y2 - y1) * VERTICAL_SLOT_FRACS[button_name]))
    return int(round(x1 + (x2 - x1) * HORIZONTAL_SLOT_FRACS[button_name])), (y1 + y2) // 2

def count_qwerty_keys(ns: list[dict], pkg: str = PKG) -> int:
    return len({c for n in ns if n["pkg"] == pkg and n["w"] > 0 and n["h"] > 0 for val in (n["text"], n["desc"])
                if (c := (val or "").strip().lower()) and ((len(c) == 1 and c in QWERTY_LETTERS) or BANGLA_KEY_RE.match(c))})

def extract_mode_pills(ns: list[dict], pkg: str = PKG) -> list[str]:
    return list(dict.fromkeys(m.group(1) for n in ns if n["pkg"] == pkg for val in (n["text"], n["desc"]) if (m := MODE_PILL_RE.search(val or ""))))

def scan_logcat_errors(logcat_text: str, pkg: str = PKG, on_filtered=None) -> dict:
    lines = logcat_text.splitlines()
    fatal = bool(re.search(r"FATAL EXCEPTION[^\n]*\n(?:[^\n]*\n){0,5}[^\n]*Process:\s*" + re.escape(pkg), logcat_text))
    pkg_pids = set(re.findall(r"Start proc (\d+):" + re.escape(pkg) + r"\b", logcat_text)) | set(re.findall(r"Process:\s*" + re.escape(pkg) + r",\s*PID:\s*(\d+)", logcat_text))
    art_hits = []
    for idx, line in enumerate(lines):
        if not ART_ERROR_RE.search(line): continue
        m = LOGCAT_PID_RE.match(line); pid = m.group(1) if m else None
        raw_w = lines[max(0, idx - (2 if pid is not None else 1)) : min(len(lines), idx + (8 if pid is not None else 6))]
        w = "\n".join(wl for wl in raw_w if pid is None or (m2 := LOGCAT_PID_RE.match(wl)) is None or m2.group(1) == pid)
        if (pid is not None and pid in pkg_pids) or pkg in w or ART_SCOPE_RE.search(w):
            art_hits.append(line.strip())
        elif on_filtered is not None:
            on_filtered(line.strip())
    return {"fatal": fatal, "anr": ("ANR in " + pkg) in logcat_text, "art_errors": art_hits[:10]}

def radial_wheel_gesture(cx, cy, tx, ty, hold_secs=0.45, capture_name=None, steps=6, step_sleep=0.05, end_sleep=0.15, out_dir=".", step_ref=None):
    adb(f"shell input motionevent DOWN {cx} {cy}"); time.sleep(hold_secs)
    if capture_name: screencap_only(capture_name, out_dir=out_dir, step_ref=step_ref)
    if tx != cx or ty != cy:
        for i in range(1, steps + 1):
            adb(f"shell input motionevent MOVE {cx + (tx - cx) * i // steps} {cy + (ty - cy) * i // steps}"); time.sleep(step_sleep)
        time.sleep(end_sleep)
    adb(f"shell input motionevent UP {tx} {ty}")

def wait_and_enable_ime(pkg: str = PKG, retries: int = 20, interval: float = 3.0, clear_logcat: bool = True, post_set_sleep: float = 0.0) -> str:
    for _ in range(retries):
        if (ime := sh(f"adb shell ime list -a -s | tr -d '\\r' | grep -m1 '^{pkg}/'").strip()):
            adb("shell ime enable " + ime); adb("shell ime set " + ime)
            if post_set_sleep > 0: time.sleep(post_set_sleep)
            if clear_logcat: adb("logcat -c")
            return ime
        time.sleep(interval)
    return ""

def open_text_field(pkg: str = PKG, out_dir: str = ".", step_ref: list[int] | None = None, attempts: int = 12, sleep_s: float = 3.0, clear_task: bool = False, tap_wait: float = 1.5, snap_fn=None, log_fn=None):
    cmd = f"shell am start -W {'--activity-clear-task ' if clear_task else ''}-a android.intent.action.INSERT -t vnd.android.cursor.dir/contact"
    adb(cmd)
    for attempt in range(attempts):
        time.sleep(sleep_s)
        ns = snap_fn(f"field-{attempt}") if snap_fn else parse_nodes(snap(f"field-{attempt}", out_dir=out_dir, step_ref=step_ref))
        if (anr := find_node(ns, r"isn't responding")):
            if log_fn: log_fn("system ANR dialog:", anr["text"])
            if (w := find_node(ns, r"^wait$", fields=("text",))): tap(w["cx"], w["cy"], wait=1.0)
            adb(cmd); continue
        edits = [n for n in ns if n["cls"].endswith("EditText") and n["pkg"] != pkg]
        if log_fn: log_fn("field attempt", attempt, "edits", len(edits))
        if edits:
            field = find_node(edits, r"^first name$", fields=("text",)) or edits[0]
            tap(field["cx"], field["cy"], wait=tap_wait)
            return field
    return None

def read_first_edit_text(ns: list[dict], target_res: str | None = None, pkg: str = PKG) -> str:
    edits = [n for n in ns if n["cls"].endswith("EditText") and n["pkg"] != pkg]
    if target_res and (m := next((e["text"] for e in edits if e["res"] == target_res), None)) is not None: return m
    return next((e["text"] for e in edits if e["focused"]), edits[0]["text"] if edits else "")

def scroll_find(snap_fn, swipe_fn, pattern: str, label: str, max_scrolls: int = 8, pkg: str | None = None, check_stale: bool = False, audit_first: bool = False):
    _fp = lambda items: tuple((n["text"], n["desc"], n["b"]) for n in items if (n["pkg"] == pkg if pkg else n["pkg"] != "com.android.systemui"))
    ns = snap_fn(f"{label}-0", audit_first)
    found, prev_fp = find_node(ns, pattern, pkg=pkg), _fp(ns)
    for idx in range(1, max_scrolls + 1):
        if found: return found, ns
        swipe_fn()
        ns = snap_fn(f"{label}-{idx}", False)
        found, cur_fp = find_node(ns, pattern, pkg=pkg), _fp(ns)
        if check_stale and cur_fp == prev_fp and not found: break
        prev_fp = cur_fp
    return found, ns

def scroll_collect(ns, patterns, *, label, max_scrolls, y1_frac, y2_frac, dur_ms, wait, pkg=None, snap_fn=None):
    found = {k: find_node(ns, pat, pkg=pkg) for k, pat in patterns.items()}
    w, h = get_screen_size()
    for s_idx in range(max_scrolls):
        if all(found.values()): break
        fast_drag(w // 2, int(h * y1_frac), w // 2, int(h * y2_frac), duration_ms=dur_ms, wait=wait)
        ns = snap_fn(f"{label}-{s_idx}") if snap_fn else parse_nodes(snap(f"{label}-{s_idx}"))
        for k, pat in patterns.items():
            if not found[k]: found[k] = find_node(ns, pat, pkg=pkg)
    return ns, found

def finish_run(code: int, *, out_dir: str, results: dict, pkg: str, notice_title: str, log_tag: str, log_filter: str) -> None:
    os.makedirs(out_dir, exist_ok=True)
    logcat_path, lc = os.path.join(out_dir, "logcat.txt"), ""
    try:
        sh(f"adb logcat -d -v threadtime > {shlex.quote(logcat_path)}", timeout=20, out_dir=out_dir)
        if os.path.exists(logcat_path):
            with open(logcat_path, encoding="utf-8", errors="replace") as fh: lc = fh.read()
    except Exception as exc:
        log("logcat capture skipped:", repr(exc), out_dir=out_dir)
    health = scan_logcat_errors(lc, pkg); results.update(health)
    if (health["fatal"] or health["anr"] or health["art_errors"]) and code == 0:
        code, results["failure"] = 1, "fatal/anr/art error in logcat"
    results["exit"] = code
    write_json(os.path.join(out_dir, "results.json"), results)
    log("RESULTS", json.dumps(results, ensure_ascii=False), out_dir=out_dir)
    print(f"::notice title={notice_title}::" + json.dumps(results, ensure_ascii=False).replace("%", "%25"), flush=True)
    for line in [l[31:].strip() for l in lc.splitlines() if log_filter in l][-8:]:
        print(f"::notice title={log_tag}::" + line[:400].replace("%", "%25"), flush=True)
    sys.exit(code)

def run_e2e_main(main_fn, fail_fn, log_fn) -> None:
    try:
        main_fn()
    except SystemExit:
        raise
    except Exception as exc:
        log_fn("DRIVER EXCEPTION", traceback.format_exc())
        fail_fn(2, f"driver exception: {exc!r}")

def _paeth_predictor(a: int, b: int, c: int) -> int:
    p = a + b - c; pa, pb, pc = abs(p - a), abs(p - b), abs(p - c)
    return a if (pa <= pb and pa <= pc) else (b if pb <= pc else c)

def decode_png_rgb(png_path: str):
    """Decode an 8-bit non-interlaced RGB/RGBA PNG into (width, height, bpp, rows)."""
    with open(png_path, "rb") as fh: raw = fh.read()
    if len(raw) < len(PNG_SIGNATURE) or raw[:8] != PNG_SIGNATURE:
        raise ValueError(f"Not a valid PNG signature: {png_path}")
    pos, width, height, color_type, bit_depth, interlace, idat_parts = 8, None, None, None, None, None, []
    while pos + 8 <= len(raw):
        length, ctype = struct.unpack(">I4s", raw[pos : pos + 8]); chunk = raw[pos + 8 : pos + 8 + length]; pos += 12 + length
        if ctype == b"IHDR": width, height, bit_depth, color_type, _c, _f, interlace = struct.unpack(">IIBBBBB", chunk)
        elif ctype == b"IDAT": idat_parts.append(chunk)
        elif ctype == b"IEND": break
    if width is None or height is None or not idat_parts: raise ValueError(f"Missing IHDR/IDAT chunks in PNG: {png_path}")
    if bit_depth != 8 or interlace != 0 or color_type not in (2, 6):
        raise ValueError(f"Unsupported PNG format (bit_depth={bit_depth}, color_type={color_type}, interlace={interlace})")
    bpp, stride = (3 if color_type == 2 else 4), width * (3 if color_type == 2 else 4)
    dec = zlib.decompress(b"".join(idat_parts))
    if len(dec) < height * (1 + stride): raise ValueError(f"Truncated PNG image data: expected {height * (1 + stride)}, got {len(dec)}")
    rows, prev, idx = [], bytearray(stride), 0
    for _ in range(height):
        filt, scan, recon = dec[idx], dec[idx + 1 : idx + 1 + stride], bytearray(stride); idx += 1 + stride
        if filt == 0: recon[:] = scan
        elif filt in (1, 2, 3, 4):
            for i in range(stride):
                a = recon[i - bpp] if i >= bpp else 0
                pred = a if filt == 1 else (prev[i] if filt == 2 else ((a + prev[i]) >> 1 if filt == 3 else _paeth_predictor(a, prev[i], prev[i - bpp] if i >= bpp else 0)))
                recon[i] = (scan[i] + pred) & 0xFF
        else:
            raise ValueError(f"Unsupported PNG scanline filter type: {filt}")
        rows.append(bytes(recon)); prev = recon
    return width, height, bpp, rows

def measure_region_luma(png_path: str, y_start_frac: float = 0.64, y_end_frac: float = 0.92) -> float:
    width, height, bpp, rows = decode_png_rgb(png_path)
    y0, y1 = max(0, min(height - 1, int(height * y_start_frac))), 0
    y1 = max(y0 + 1, min(height, int(height * y_end_frac)))
    total = sum(0.299 * rows[y][x] + 0.587 * rows[y][x + 1] + 0.114 * rows[y][x + 2] for y in range(y0, y1) for x in range(0, width * bpp, bpp))
    return total / float((y1 - y0) * width)

def compute_crop_diff(png_a: str, png_b: str, bounds: tuple[int, int, int, int], channel_threshold: int = 18) -> dict:
    wa, ha, bppa, rows_a = decode_png_rgb(png_a); wb, hb, bppb, rows_b = decode_png_rgb(png_b)
    x1, y1, x2, y2 = max(0, int(bounds[0])), max(0, int(bounds[1])), min(wa, wb, int(bounds[2])), min(ha, hb, int(bounds[3]))
    if x2 <= x1 or y2 <= y1: raise ValueError(f"Empty overlap crop box for {bounds} on {wa}x{ha} vs {wb}x{hb}")
    pixels = changed = total_delta = 0
    for y in range(y1, y2):
        ra, rb = rows_a[y], rows_b[y]
        for x in range(x1, x2):
            ia, ib = x * bppa, x * bppb
            d = abs(ra[ia] - rb[ib]) + abs(ra[ia + 1] - rb[ib + 1]) + abs(ra[ia + 2] - rb[ib + 2])
            total_delta += d; changed += d >= channel_threshold; pixels += 1
    return {"crop_bounds": [x1, y1, x2, y2], "pixels": pixels, "changed_pixels": changed,
            "changed_fraction": round(changed / max(1, pixels), 4), "mean_abs_delta": round(total_delta / max(1, pixels * 3), 2)}

def parse_meminfo_total_pss_kb(text: str) -> int | None:
    for line in (text or "").splitlines():
        if (m := re.search(r"TOTAL PSS:\s*(\d+)", line)) or (m := re.match(r"^\s*TOTAL\s+(\d+)\b", line)): return int(m.group(1))
    return None

def launch_gboard_home(pkg: str, snap_fn, *, label: str = "gboard-home", ready_re: str = r"^Languages$", onboard_re: str = r"^(Done|Skip|Get started|Continue|Allow|Next)$", wizard_re: str | None = None, enable_fn=None, adb_fn=adb, tap_fn=tap, sleep_s: float = 2.8) -> list[dict]:
    comp = f"{pkg}/com.google.android.libraries.inputmethod.launcher.LauncherActivity"
    adb_fn(f"shell am start -W --activity-clear-task -n {comp}"); time.sleep(sleep_s)
    ns = snap_fn(label, True)
    if wizard_re and enable_fn:
        for idx in range(2):
            if not find_node(ns, wizard_re): break
            enable_fn(); adb_fn(f"shell am start -W --activity-clear-task -n {comp}"); time.sleep(2.5)
            ns = snap_fn(f"{label}-enabled-{idx}", True)
    for idx in range(4):
        if find_node(ns, ready_re) or not (btn := find_node(ns, onboard_re)): break
        tap_fn(btn, f"onboarding-{btn['text']}")
        ns = snap_fn(f"{label}-onboard-{idx}", False)
    return ns

def launch_rambler_hub(pkg: str, snap_fn, *, label: str = "rambler-hub", adb_fn=adb, section: str | None = None, sleep_s: float = 2.4) -> tuple[str, list[dict]]:
    extra = f" --es section {section}" if section else ""
    out = adb_fn(f"shell am start -W --activity-clear-task -n {pkg}/dev.abotmaker.ramblerenhancements.RamblerEnhancementsActivity{extra}")
    time.sleep(sleep_s)
    return out, snap_fn(label, True)

def open_gboard_bangla_layouts(pkg: str, snap_fn, prefix: str = "settings") -> tuple[dict | None, list[dict], str | None]:
    ns = launch_gboard_home(pkg, lambda name, _aud: snap_fn(name, f"{prefix}-anr"), label=f"{prefix}-home", tap_fn=lambda b, _l: tap(b["cx"], b["cy"], wait=2.0), sleep_s=3.0)
    for pat, sname, missing in ((r"^Languages$", f"{prefix}-languages", "Languages row"), (r"Add keyboard", f"{prefix}-add-keyboard", "Add keyboard button")):
        if not (row := find_node(ns, pat)): return None, ns, f"{missing} not visible"
        tap(row["cx"], row["cy"], wait=1.5); ns = snap_fn(sname, sname + "-anr")
    search = find_node(ns, r"search\s+language|^search$", ("text", "desc"), pkg) or find_node(ns, r"search", ("text", "desc", "res"), pkg)
    if not search: return None, ns, "search box not visible"
    tap(search["cx"], search["cy"], wait=1.0); adb("shell input text Bangla"); time.sleep(1.5)
    ns = snap_fn(f"{prefix}-search-bangla", f"{prefix}-search-anr")
    bn_re = r"বাংলা\s*\(বাংলাদেশ\)|Bangla\s*\(Bangladesh\)|Bengali\s*\(Bangladesh\)"
    if not (bn_bd := find_node(ns, bn_re, pkg=pkg)):
        press_back(1.0); bn_bd = find_node(snap_fn(f"{prefix}-search-bangla-back", f"{prefix}-search-anr2"), bn_re, pkg=pkg)
    if not bn_bd: return None, ns, "Bangla (Bangladesh) not found"
    tap(bn_bd["cx"], bn_bd["cy"], wait=2.0)
    return bn_bd, ns, None
