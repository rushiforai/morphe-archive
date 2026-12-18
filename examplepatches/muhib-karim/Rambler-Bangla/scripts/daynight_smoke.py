#!/usr/bin/env python3
"""Live Android 15 KVM emulator E2E verification for Day/Night custom theme switching."""
import json
import os
import shlex
import struct
import sys
import time
import zlib

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import orb_e2e  # noqa: E402

PKG = os.environ.get("PACKAGE_NAME", "com.aidev2024.ramblerbangla")
OUT = os.environ.get("SMOKE_ARTIFACTS_DIR", "smoke-artifacts")
LUMA_DELTA_MIN = 35.0
PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"

orb_e2e.OUT = OUT
orb_e2e.PKG = PKG


def build_daynight_prefs_xml() -> str:
    """Return shared_prefs XML enabling Day/Night custom themes with light/dark presets."""
    return (
        '<?xml version="1.0" encoding="utf-8" standalone="yes" ?>'
        "<map>"
        '<boolean name="pref_custom_theme_enabled" value="true" />'
        '<boolean name="pref_custom_theme_day_night_enabled" value="true" />'
        '<string name="pref_custom_theme_day_spec">__stock_system_light__</string>'
        '<string name="pref_custom_theme_night_spec">__stock_system_dark__</string>'
        '<string name="pref_custom_theme_day_key_border">on</string>'
        '<string name="pref_custom_theme_night_key_border">off</string>'
        "</map>\n"
    )


def _paeth_predictor(a: int, b: int, c: int) -> int:
    p = a + b - c
    pa = abs(p - a)
    pb = abs(p - b)
    pc = abs(p - c)
    if pa <= pb and pa <= pc:
        return a
    if pb <= pc:
        return b
    return c


def decode_png_rgb(png_path: str):
    """Decode an 8-bit non-interlaced RGB/RGBA PNG into (width, height, bpp, rows)."""
    with open(png_path, "rb") as fh:
        raw = fh.read()
    if len(raw) < len(PNG_SIGNATURE) or raw[:8] != PNG_SIGNATURE:
        raise ValueError(f"Not a valid PNG signature: {png_path}")

    pos = 8
    width = height = color_type = bit_depth = interlace = None
    idat_parts = []
    while pos + 8 <= len(raw):
        length, ctype = struct.unpack(">I4s", raw[pos : pos + 8])
        pos += 8
        chunk = raw[pos : pos + length]
        pos += length + 4  # skip data + CRC
        if ctype == b"IHDR":
            width, height, bit_depth, color_type, _comp, _filt, interlace = struct.unpack(
                ">IIBBBBB", chunk
            )
        elif ctype == b"IDAT":
            idat_parts.append(chunk)
        elif ctype == b"IEND":
            break

    if width is None or height is None or not idat_parts:
        raise ValueError(f"Missing IHDR/IDAT chunks in PNG: {png_path}")
    if bit_depth != 8 or interlace != 0 or color_type not in (2, 6):
        raise ValueError(
            f"Unsupported PNG format (bit_depth={bit_depth}, color_type={color_type}, interlace={interlace})"
        )

    bpp = 3 if color_type == 2 else 4
    stride = width * bpp
    decompressed = zlib.decompress(b"".join(idat_parts))
    expected_len = height * (1 + stride)
    if len(decompressed) < expected_len:
        raise ValueError(
            f"Truncated PNG image data: expected {expected_len}, got {len(decompressed)}"
        )

    rows = []
    prev_row = bytearray(stride)
    idx = 0
    for _y in range(height):
        filt = decompressed[idx]
        idx += 1
        scan = decompressed[idx : idx + stride]
        idx += stride
        recon = bytearray(stride)
        if filt == 0:
            recon[:] = scan
        elif filt == 1:
            for i in range(stride):
                left = recon[i - bpp] if i >= bpp else 0
                recon[i] = (scan[i] + left) & 0xFF
        elif filt == 2:
            for i in range(stride):
                recon[i] = (scan[i] + prev_row[i]) & 0xFF
        elif filt == 3:
            for i in range(stride):
                left = recon[i - bpp] if i >= bpp else 0
                up = prev_row[i]
                recon[i] = (scan[i] + ((left + up) >> 1)) & 0xFF
        elif filt == 4:
            for i in range(stride):
                left = recon[i - bpp] if i >= bpp else 0
                up = prev_row[i]
                up_left = prev_row[i - bpp] if i >= bpp else 0
                recon[i] = (scan[i] + _paeth_predictor(left, up, up_left)) & 0xFF
        else:
            raise ValueError(f"Unsupported PNG scanline filter type: {filt}")
        rows.append(bytes(recon))
        prev_row = recon
    return width, height, bpp, rows


def measure_region_luma(
    png_path: str, y_start_frac: float = 0.64, y_end_frac: float = 0.92
) -> float:
    """Return mean ITU-R BT.601 luma [0..255] over the keyboard region."""
    width, height, bpp, rows = decode_png_rgb(png_path)
    y0 = max(0, min(height - 1, int(height * y_start_frac)))
    y1 = max(y0 + 1, min(height, int(height * y_end_frac)))
    total_luma = 0.0
    pixel_count = (y1 - y0) * width
    for y in range(y0, y1):
        row = rows[y]
        for x in range(0, width * bpp, bpp):
            total_luma += 0.299 * row[x] + 0.587 * row[x + 1] + 0.114 * row[x + 2]
    return total_luma / float(pixel_count)


def ensure_adb_root() -> None:
    """Ensure adbd is elevated as root before updating package shared_prefs."""
    if orb_e2e.adb("shell id -u").strip() != "0":
        orb_e2e.adb("root")
        time.sleep(2.0)
        orb_e2e.adb("wait-for-device")
    orb_e2e.adb("shell settings put secure anr_show_background 0")
    orb_e2e.adb("shell wm dismiss-keyguard")


def install_daynight_prefs(pkg: str = PKG, out_dir: str = OUT) -> None:
    """Write Day/Night shared_prefs on the device, recycle the process, and verify default IME."""
    ensure_adb_root()
    os.makedirs(out_dir, exist_ok=True)
    prefs_local = os.path.join(out_dir, "daynight-prefs.xml")
    with open(prefs_local, "w", encoding="utf-8") as fh:
        fh.write(build_daynight_prefs_xml())

    orb_e2e.adb(f"push {shlex.quote(prefs_local)} /data/local/tmp/daynight-prefs.xml")
    pkg_dir = f"/data/user/0/{pkg}"
    prefs_dir = f"{pkg_dir}/shared_prefs"
    prefs_dest = f"{prefs_dir}/gboard_patches_settings.xml"
    remote_cmd = (
        f"mkdir -p {shlex.quote(prefs_dir)} && "
        f"owner=$(stat -c '%u:%g' {shlex.quote(pkg_dir)}) && "
        f"mv /data/local/tmp/daynight-prefs.xml {shlex.quote(prefs_dest)} && "
        f"rm -f {shlex.quote(prefs_dest + '.bak')} && "
        f"chown \"$owner\" {shlex.quote(prefs_dir)} {shlex.quote(prefs_dest)} && "
        f"chmod 771 {shlex.quote(prefs_dir)} && "
        f"chmod 660 {shlex.quote(prefs_dest)} && "
        f"(command -v restorecon >/dev/null 2>&1 && restorecon -RF {shlex.quote(prefs_dir)} || true)"
    )
    orb_e2e.adb(f"shell {shlex.quote(remote_cmd)}")
    raw_pids = orb_e2e.adb(f"shell pidof {shlex.quote(pkg)}").strip()
    pids = [p for p in raw_pids.split() if p.isdigit()]
    if pids:
        orb_e2e.adb("shell kill -9 " + " ".join(pids))
        time.sleep(1.5)
    ime_id = orb_e2e.wait_and_enable_ime(pkg)
    if not ime_id:
        raise RuntimeError(f"IME service missing for {pkg} after prefs update")
    active_default = orb_e2e.adb("shell settings get secure default_input_method").strip()
    if not active_default.startswith(pkg + "/"):
        raise RuntimeError(f"default_input_method expected {pkg}/..., got {active_default!r}")


def _find_focus_edit_field(phase: str, step_ref):
    orb_e2e.adb("shell input keyevent 3")
    time.sleep(1.0)
    orb_e2e.adb(
        "shell am start -W --activity-clear-task "
        "-a android.intent.action.INSERT -t vnd.android.cursor.dir/contact"
    )
    for attempt in range(10):
        time.sleep(2.5)
        ns = orb_e2e.parse_nodes(
            orb_e2e.snap(f"{phase}-field-{attempt}", out_dir=OUT, step_ref=step_ref)
        )
        ns = orb_e2e.dismiss_system_dialogs(ns, prefix=f"{phase}-anr-{attempt}")
        edits = [n for n in ns if n["cls"].endswith("EditText") and n["pkg"] != PKG]
        if edits:
            field = orb_e2e.find_node(edits, r"^first name$", fields=("text",)) or edits[0]
            orb_e2e.tap(field["cx"], field["cy"], wait=1.5)
            return field
    return None


def _capture_ime_state(phase: str, step_ref):
    pid = orb_e2e.adb(f"shell pidof {shlex.quote(PKG)}").strip()
    ime_dump = orb_e2e.adb("shell dumpsys input_method")
    ns = orb_e2e.parse_nodes(orb_e2e.snap(f"{phase}-kb", out_dir=OUT, step_ref=step_ref))
    ns = orb_e2e.dismiss_system_dialogs(ns, prefix=f"{phase}-kb-anr")
    ime_shown = (f"mCurMethodId={PKG}/" in ime_dump) and ("mInputShown=true" in ime_dump)
    qwerty_keys = orb_e2e.count_qwerty_keys(ns, PKG)
    return pid, ime_dump, ime_shown, qwerty_keys


def open_keyboard_and_capture(phase: str, uimode_night: str, step_ref) -> dict:
    """Switch system uiMode, open a fresh editor, verify IME + capture theme screenshot."""
    orb_e2e.adb("logcat -c")
    orb_e2e.adb(f"shell cmd uimode night {shlex.quote(uimode_night)}")
    time.sleep(2.0)

    field = _find_focus_edit_field(phase, step_ref)
    if field is None:
        raise RuntimeError(f"[{phase}] Could not find an EditText field in Contacts")

    time.sleep(2.5)
    pid, ime_dump, ime_shown, qwerty_keys = _capture_ime_state(phase, step_ref)
    if not pid or (not ime_shown and qwerty_keys < 10):
        orb_e2e.tap(field["cx"], field["cy"], wait=2.5)
        pid, ime_dump, ime_shown, qwerty_keys = _capture_ime_state(phase, step_ref)

    with open(os.path.join(OUT, f"pid-{phase}.txt"), "w", encoding="utf-8") as fh:
        fh.write(pid + ("\n" if pid else ""))
    with open(os.path.join(OUT, f"ime-{phase}.txt"), "w", encoding="utf-8") as fh:
        fh.write(ime_dump)

    png_path = os.path.join(OUT, f"{phase}-theme.png")
    orb_e2e.sh(f"adb exec-out screencap -p > {shlex.quote(png_path)}")

    logcat_path = os.path.join(OUT, f"logcat-{phase}.txt")
    orb_e2e.sh(f"adb logcat -d -v threadtime > {shlex.quote(logcat_path)}", timeout=30)
    with open(logcat_path, encoding="utf-8", errors="replace") as fh:
        logcat_text = fh.read()
    health = orb_e2e.scan_logcat_errors(logcat_text, PKG)

    luma = measure_region_luma(png_path) if os.path.exists(png_path) else -1.0
    result = {
        "pid": pid,
        "ime_shown": ime_shown,
        "qwerty_keys": qwerty_keys,
        "luma": round(luma, 2),
        **health,
    }
    orb_e2e.log(f"[{phase}]", json.dumps(result, ensure_ascii=False), out_dir=OUT)

    if health["fatal"] or health["anr"] or health["art_errors"]:
        raise RuntimeError(f"[{phase}] Runtime health failure: {health}")
    if not pid:
        raise RuntimeError(f"[{phase}] Empty pidof {PKG}")
    if f"mCurMethodId={PKG}/" not in ime_dump:
        cur_line = next((line.strip() for line in ime_dump.splitlines() if "mCurMethodId=" in line), "missing")
        raise RuntimeError(f"[{phase}] Wrong active IME: {cur_line}")
    if not ime_shown and qwerty_keys < 10:
        raise RuntimeError(
            f"[{phase}] IME did not appear (ime_shown={ime_shown}, qwerty_keys={qwerty_keys})"
        )
    return result


def verify_luma_contrast(day: dict, night: dict, day_return: dict) -> None:
    """Assert Light/Dark/Light system uiMode switches produced visible theme luma deltas."""
    if day["luma"] <= night["luma"] + LUMA_DELTA_MIN:
        raise AssertionError(
            f"Day theme luma ({day['luma']}) not bright enough vs Night ({night['luma']})"
        )
    if day_return["luma"] <= night["luma"] + LUMA_DELTA_MIN:
        raise AssertionError(
            f"Day-return theme luma ({day_return['luma']}) not bright enough vs Night ({night['luma']})"
        )


def main() -> int:
    os.makedirs(OUT, exist_ok=True)
    step_ref = [0]
    results = {}
    exit_code = 0
    try:
        install_daynight_prefs(PKG, OUT)
        day = open_keyboard_and_capture("day", "no", step_ref)
        night = open_keyboard_and_capture("night", "yes", step_ref)
        day_return = open_keyboard_and_capture("day-return", "no", step_ref)
        results = {"day": day, "night": night, "day_return": day_return}
        verify_luma_contrast(day, night, day_return)
        results["luma_delta_day_vs_night"] = round(day["luma"] - night["luma"], 2)
        results["luma_delta_return_vs_night"] = round(day_return["luma"] - night["luma"], 2)
        results["passed"] = True
    except Exception as exc:
        orb_e2e.log("DAYNIGHT SMOKE FAIL:", repr(exc), out_dir=OUT)
        results["passed"] = False
        results["failure"] = repr(exc)
        exit_code = 1
    finally:
        orb_e2e.adb("shell cmd uimode night auto || true")

    results_path = os.path.join(OUT, "daynight-results.json")
    with open(results_path, "w", encoding="utf-8") as fh:
        json.dump(results, fh, indent=2, ensure_ascii=False)
    print(
        "::notice title=daynight-smoke results::"
        + json.dumps(results, ensure_ascii=False).replace("%", "%25"),
        flush=True,
    )
    return exit_code


if __name__ == "__main__":
    sys.exit(main())
