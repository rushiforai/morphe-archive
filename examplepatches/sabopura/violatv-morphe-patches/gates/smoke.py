"""Launch check: the patched app installs, starts, runs ViolaTV's start hook, and stays alive.
With --beside, the official Twitch from the APKM is installed first and must stay installed: the
patched app must sit next to it (feature B6). This is the first case of gate G7 (R3); the full matrix
of launches comes later.

With --keep-data the app is updated in place and left installed, for the test phone where the
clone is signed in with the test account; --expect then checks the signed-in screen opened.

usage: python -I gates/smoke.py <serial> <patched.apk> <out-dir> [--beside <twitch.apkm>]
                                [--keep-data] [--expect <activity>] [--left-out <feature,...>]
"""
import argparse
import os
import pathlib
import json
import re
import subprocess
import sys
import time
import zipfile

SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
ADB = str(SDK / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb"))
AAPT2 = SDK / "build-tools" / "37.0.0" / ("aapt2.exe" if os.name == "nt" else "aapt2")
OFFICIAL = "tv.twitch.android.app"


def adb(serial, *args, timeout=300):
    return subprocess.run([ADB, "-s", serial, *map(str, args)], capture_output=True, text=True, encoding="utf-8",
                          errors="replace", timeout=timeout).stdout


def package_of(apk):
    badging = subprocess.run([str(AAPT2), "dump", "badging", str(apk)], capture_output=True, text=True).stdout
    return re.search(r"package: name='([^']+)'", badging).group(1)


def install_official(serial, apkm, out):
    abi = adb(serial, "shell", "getprop", "ro.product.cpu.abi").strip().replace("-", "_")
    parts = []
    with zipfile.ZipFile(apkm) as z:
        for name in ("base.apk", f"split_config.{abi}.apk", "split_config.xxhdpi.apk"):
            if name in z.namelist():
                (out / name).write_bytes(z.read(name))
                parts.append(out / name)
    return "Success" in adb(serial, "install-multiple", *parts, timeout=600)



def past_start_screen(focus, package):
    """Whether the focused window (a dumpsys mCurrentFocus line) is a screen of [package] past Twitch's
    start screen. The start screen is tv.twitch.android.app.core.LandingActivity; the main screen,
    ViewerLandingActivity, also ends in "LandingActivity"."""
    return package in focus and ".core.LandingActivity" not in focus


def ledger(apk):
    """The ledger the patches wrote into the app (the string Applied.json() returns), from the APK's dex."""
    with zipfile.ZipFile(apk) as z:
        for name in z.namelist():
            if re.fullmatch(r"classes\d*\.dex", name):
                dex = z.read(name)
                start = dex.find(b'{"twitch":')
                if start >= 0:
                    return json.loads(dex[start:dex.index(b"\0", start)].decode("utf-8"))
    return {}

def left_out(ledger_json, declared=()):
    """The problems in a ledger of a Twitch version ViolaTV supports: there, a feature left out at patch
    time is a bug, not a version change, unless the version is declared to go without it ([declared], an
    older version's leftOut in Core.kt; gate S2 checks that list). That covers a feature that hooks a method
    another feature (or itself) already hooks, which the patches leave out on any version instead of stopping
    (Ledger.kt), and a ledger that is missing (the patches stopped writing it)."""
    skipped = ledger_json.get("skipped")
    if skipped is None:
        return ["the patched app holds no ledger (Applied.json)"]
    skipped = {feature: why for feature, why in skipped.items() if feature not in declared}
    return [f"features were left out at patch time: {json.dumps(skipped)[:300]}"] if skipped else []


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    parser.add_argument("apk")
    parser.add_argument("out")
    parser.add_argument("--beside")
    parser.add_argument("--keep-data", action="store_true",
                        help="update in place and keep the app afterwards (a phone signed in with the test account)")
    parser.add_argument("--expect", help="part of the focused activity's name, such as ViewerLandingActivity")
    parser.add_argument("--left-out", default="", help="features this Twitch version is declared to go without, comma separated")
    a = parser.parse_args(argv[1:])
    out = pathlib.Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    package = package_of(a.apk)
    problems = []
    if not a.keep_data:
        # The gates' emulator holds only test installs; a different signature needs a clean install.
        adb(a.serial, "uninstall", package)
    adb(a.serial, "shell", "input", "keyevent", "KEYCODE_WAKEUP")
    if a.beside:
        adb(a.serial, "uninstall", OFFICIAL)
        if not install_official(a.serial, a.beside, out):
            problems.append("the official app did not install")
    if "Success" not in adb(a.serial, "install", "-r", a.apk, timeout=600):
        problems.append("the patched app did not install")
    if a.beside:
        installed = adb(a.serial, "shell", "pm", "list", "packages", OFFICIAL)
        if f"package:{OFFICIAL}\n" not in installed + "\n" or package == OFFICIAL:
            problems.append("the official app is gone: the patched app replaced it")
    adb(a.serial, "logcat", "-c")
    # Started from the launcher with its task cleared: a kept install keeps its task, and the launcher
    # would bring back whatever screen was last open there (ViolaTV's settings, 2026-11-25).
    launcher = adb(a.serial, "shell", "cmd", "package", "resolve-activity", "--brief", "-a", "android.intent.action.MAIN",
                   "-c", "android.intent.category.LAUNCHER", package).strip().splitlines()[-1]
    adb(a.serial, "shell", "am", "start", "--activity-clear-task", "-a", "android.intent.action.MAIN",
        "-c", "android.intent.category.LAUNCHER", "-n", launcher)
    deadline = time.time() + 15
    time.sleep(5)
    log, focus = "", ""
    for _ in range(10):
        log = adb(a.serial, "logcat", "-d")
        alive_now = bool(adb(a.serial, "shell", "pidof", package).strip())
        window = adb(a.serial, "shell", "dumpsys", "window")
        found_focus = re.search(r"mCurrentFocus=.*", window)
        focus = found_focus.group(0) if found_focus else ""
        started_ok = f"I ViolaTV : started in {package};" in log
        screen_ok = (a.expect in focus) if a.expect else past_start_screen(focus, package)
        crashed = "FATAL EXCEPTION" in log or "VerifyError" in log or f"ANR in {package}" in log
        if crashed or (alive_now and started_ok and screen_ok) or time.time() >= deadline:
            if not crashed and alive_now and started_ok and screen_ok:
                time.sleep(2.5)
            break
        time.sleep(1)
    log = adb(a.serial, "logcat", "-d")
    (out / "smoke.log").write_text(log, encoding="utf-8")
    alive = bool(adb(a.serial, "shell", "pidof", package).strip())
    started = [line for line in log.splitlines() if f"I ViolaTV : started in {package};" in line]
    bad = [line for line in log.splitlines() if "FATAL EXCEPTION" in line or "VerifyError" in line
           or f"ANR in {package}" in line or re.search(r" E ViolaTV\s*: [a-z]+\.[a-z0-9_]+ failed", line)]
    if not alive:
        problems.append(f"{package} is not running")
    if len(started) != 1:
        problems.append(f"ViolaTV's start hook ran {len(started)} times in {package}")
    # The ledger is read from the APK: the logged copy is cut at logcat's line limit (about 4 KB).
    problems += left_out(ledger(a.apk), [f for f in a.left_out.split(",") if f])
    problems += [line[:300] for line in bad[:10]]
    focus = re.search(r"mCurrentFocus=.*", adb(a.serial, "shell", "dumpsys", "window"))
    focus = focus.group(0) if focus else ""
    if a.expect and a.expect not in focus:
        problems.append(f"expected {a.expect} on screen, found: {focus[:200]}")
    if a.keep_data:
        adb(a.serial, "shell", "am", "force-stop", package)
        adb(a.serial, "shell", "input", "keyevent", "KEYCODE_SLEEP")
    else:
        adb(a.serial, "uninstall", package)
    if a.beside:
        adb(a.serial, "uninstall", OFFICIAL)
    print(f"{package}: started {len(started)}, alive {alive}, crashes or verify errors {len(bad)}")
    for p in problems:
        print(f"  {p}")
    print("SMOKE", "FAIL" if problems else "PASS")
    return 1 if problems else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
