#!/usr/bin/env python3
"""Live Android 15 KVM emulator E2E verification for Day/Night custom theme switching."""
import json, os, pathlib, shlex, sys, time

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import adb_e2e_common as common  # noqa: E402
from adb_e2e_common import PNG_SIGNATURE, _paeth_predictor, decode_png_rgb, measure_region_luma  # noqa: E402

PKG = os.environ.get("PACKAGE_NAME", "com.aidev2024.ramblerbangla")
OUT = os.environ.get("SMOKE_ARTIFACTS_DIR", "smoke-artifacts")
LUMA_DELTA_MIN = 35.0

def build_daynight_prefs_xml() -> str:
    return (
        '<?xml version="1.0" encoding="utf-8" standalone="yes" ?><map>'
        '<boolean name="pref_custom_theme_enabled" value="true" />'
        '<boolean name="pref_custom_theme_day_night_enabled" value="true" />'
        '<string name="pref_custom_theme_day_spec">__stock_system_light__</string>'
        '<string name="pref_custom_theme_night_spec">__stock_system_dark__</string>'
        '<string name="pref_custom_theme_day_key_border">on</string>'
        '<string name="pref_custom_theme_night_key_border">off</string></map>\n'
    )

def ensure_adb_root() -> None: common.ensure_adb_root(sleep_s=2.0)

def install_daynight_prefs(pkg: str = PKG, out_dir: str = OUT) -> None:
    ensure_adb_root(); os.makedirs(out_dir, exist_ok=True)
    prefs_local = pathlib.Path(out_dir) / "daynight-prefs.xml"
    prefs_local.write_text(build_daynight_prefs_xml(), encoding="utf-8")
    common.adb(f"push {shlex.quote(str(prefs_local))} /data/local/tmp/daynight-prefs.xml")
    pkg_dir, prefs_dir = f"/data/user/0/{pkg}", f"/data/user/0/{pkg}/shared_prefs"
    prefs_dest = f"{prefs_dir}/gboard_patches_settings.xml"
    remote_cmd = (
        f"mkdir -p {shlex.quote(prefs_dir)} && owner=$(stat -c '%u:%g' {shlex.quote(pkg_dir)}) && "
        f"mv /data/local/tmp/daynight-prefs.xml {shlex.quote(prefs_dest)} && rm -f {shlex.quote(prefs_dest + '.bak')} && "
        f"chown \"$owner\" {shlex.quote(prefs_dir)} {shlex.quote(prefs_dest)} && chmod 771 {shlex.quote(prefs_dir)} && "
        f"chmod 660 {shlex.quote(prefs_dest)} && (command -v restorecon >/dev/null 2>&1 && restorecon -RF {shlex.quote(prefs_dir)} || true)"
    )
    common.adb(f"shell {shlex.quote(remote_cmd)}")
    if (pids := [p for p in common.adb(f"shell pidof {shlex.quote(pkg)}").split() if p.isdigit()]):
        common.adb("shell kill -9 " + " ".join(pids)); time.sleep(1.5)
    if not common.wait_and_enable_ime(pkg): raise RuntimeError(f"IME service missing for {pkg} after prefs update")
    active = common.adb("shell settings get secure default_input_method").strip()
    if not active.startswith(pkg + "/"): raise RuntimeError(f"default_input_method expected {pkg}/..., got {active!r}")

def _capture_ime_state(phase: str, step_ref):
    pid, ime_dump = common.adb(f"shell pidof {shlex.quote(PKG)}").strip(), common.adb("shell dumpsys input_method")
    snap_fn = lambda name: common.parse_nodes(common.snap(name, out_dir=OUT, step_ref=step_ref))
    ns = common.dismiss_system_dialogs(snap_fn(f"{phase}-kb"), prefix=f"{phase}-kb-anr", snap_fn=snap_fn)
    return pid, ime_dump, (f"mCurMethodId={PKG}/" in ime_dump and "mInputShown=true" in ime_dump), common.count_qwerty_keys(ns, PKG)

def open_keyboard_and_capture(phase: str, uimode_night: str, step_ref) -> dict:
    common.adb("logcat -c"); common.adb(f"shell cmd uimode night {shlex.quote(uimode_night)}"); time.sleep(2.0)
    common.adb("shell input keyevent 3"); time.sleep(1.0)
    snap_fn = lambda n: common.dismiss_system_dialogs(common.parse_nodes(common.snap(f"{phase}-{n}", out_dir=OUT, step_ref=step_ref)), prefix=f"{phase}-anr",
                                                     snap_fn=lambda an: common.parse_nodes(common.snap(an, out_dir=OUT, step_ref=step_ref)))
    field = common.open_text_field(pkg=PKG, out_dir=OUT, step_ref=step_ref, attempts=10, sleep_s=2.5, clear_task=True, tap_wait=1.5, snap_fn=snap_fn)
    if field is None: raise RuntimeError(f"[{phase}] Could not find an EditText field in Contacts")
    time.sleep(2.5)
    pid, ime_dump, ime_shown, qwerty_keys = _capture_ime_state(phase, step_ref)
    if not pid or (not ime_shown and qwerty_keys < 10):
        common.tap(field["cx"], field["cy"], wait=2.5); pid, ime_dump, ime_shown, qwerty_keys = _capture_ime_state(phase, step_ref)
    pathlib.Path(OUT, f"pid-{phase}.txt").write_text(pid + ("\n" if pid else ""), encoding="utf-8")
    pathlib.Path(OUT, f"ime-{phase}.txt").write_text(ime_dump, encoding="utf-8")
    png_path, logcat_path = os.path.join(OUT, f"{phase}-theme.png"), os.path.join(OUT, f"logcat-{phase}.txt")
    common.sh(f"adb exec-out screencap -p > {shlex.quote(png_path)}")
    common.sh(f"adb logcat -d -v threadtime > {shlex.quote(logcat_path)}", timeout=30)
    health = common.scan_logcat_errors(pathlib.Path(logcat_path).read_text(encoding="utf-8", errors="replace"), PKG)
    luma = measure_region_luma(png_path) if os.path.exists(png_path) else -1.0
    result = {"pid": pid, "ime_shown": ime_shown, "qwerty_keys": qwerty_keys, "luma": round(luma, 2), **health}
    common.log(f"[{phase}]", json.dumps(result, ensure_ascii=False), out_dir=OUT)
    if health["fatal"] or health["anr"] or health["art_errors"]: raise RuntimeError(f"[{phase}] Runtime health failure: {health}")
    if not pid: raise RuntimeError(f"[{phase}] Empty pidof {PKG}")
    if f"mCurMethodId={PKG}/" not in ime_dump:
        raise RuntimeError(f"[{phase}] Wrong active IME: {next((l.strip() for l in ime_dump.splitlines() if 'mCurMethodId=' in l), 'missing')}")
    if not ime_shown and qwerty_keys < 10: raise RuntimeError(f"[{phase}] IME did not appear (ime_shown={ime_shown}, qwerty_keys={qwerty_keys})")
    return result

def verify_luma_contrast(day: dict, night: dict, day_return: dict) -> None:
    if day["luma"] <= night["luma"] + LUMA_DELTA_MIN: raise AssertionError(f"Day theme luma ({day['luma']}) not bright enough vs Night ({night['luma']})")
    if day_return["luma"] <= night["luma"] + LUMA_DELTA_MIN: raise AssertionError(f"Day-return theme luma ({day_return['luma']}) not bright enough vs Night ({night['luma']})")

def main() -> int:
    os.makedirs(OUT, exist_ok=True); step_ref, results, exit_code = [0], {}, 0
    try:
        install_daynight_prefs(PKG, OUT)
        day, night, day_return = open_keyboard_and_capture("day", "no", step_ref), open_keyboard_and_capture("night", "yes", step_ref), open_keyboard_and_capture("day-return", "no", step_ref)
        results = {"day": day, "night": night, "day_return": day_return,
                   "luma_delta_day_vs_night": round(day["luma"] - night["luma"], 2), "luma_delta_return_vs_night": round(day_return["luma"] - night["luma"], 2), "passed": True}
        verify_luma_contrast(day, night, day_return)
    except Exception as exc:
        common.log("DAYNIGHT SMOKE FAIL:", repr(exc), out_dir=OUT); results, exit_code = {"passed": False, "failure": repr(exc)}, 1
    finally:
        common.adb("shell cmd uimode night auto || true")
    common.write_json(os.path.join(OUT, "daynight-results.json"), results)
    print("::notice title=daynight-smoke results::" + json.dumps(results, ensure_ascii=False).replace("%", "%25"), flush=True)
    return exit_code

if __name__ == "__main__":
    sys.exit(main())
