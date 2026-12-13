"""Gate for goal R5: when a feature makes Twitch close right after it starts, ViolaTV finds it and stops it.

A build with the gates-only patch "ViolaTV gates: crash at start while B1 runs"
(patches/src/tools/.../CrashAtStart.kt, never shipped) is installed on the gates' emulator and started
again and again. It must name B1 in the log as the feature that kept it from starting, and be up on that start,
within CRASHES + log2(features) + 1 starts. The emulator's network is off for the run, so the
simulated crashes never reach Twitch's crash reports, and the app is removed at the end.

usage: python -I gates/crashloop.py <serial> <twitch.apkm> <out-dir>
"""
import math
import os
import pathlib
import subprocess
import sys
import time
import zipfile

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import patch  # noqa: E402
import smoke  # noqa: E402

ROOT = pathlib.Path(__file__).resolve().parents[1]
TOOL_CLASSES = ROOT / "patches" / "build" / "classes" / "kotlin" / "tools"
SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
ADB = str(SDK / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb"))
PACKAGE = "tv.twitch.android.app"
CRASH = "ViolaTV gates: crash at start while B1 runs"
CULPRIT = "playback.native_player kept the app from starting"
CRASHES = 3
SURVIVE = 14  # seconds: past ViolaTV's 10 s mark for an early crash


def adb(serial, *args):
    env = dict(os.environ, MSYS_NO_PATHCONV="1")
    return subprocess.run([ADB, "-s", serial, *map(str, args)], capture_output=True, text=True, encoding="utf-8",
                          errors="replace", timeout=600, env=env).stdout


def crash_mpp(out):
    source, target = patch.newest_mpp(), out / "crash.mpp"
    with zipfile.ZipFile(source) as src, zipfile.ZipFile(target, "w", zipfile.ZIP_DEFLATED) as dst:
        for item in src.infolist():
            dst.writestr(item, src.read(item.filename))
        for f in TOOL_CLASSES.rglob("CrashAtStart*.class"):
            dst.write(f, f.relative_to(TOOL_CLASSES).as_posix())
    return target


def online(serial):
    try:
        return adb(serial, "get-state").strip() == "device"
    except (OSError, subprocess.TimeoutExpired):
        return False


def main(argv):
    if len(argv) != 4:
        sys.exit(__doc__)
    serial, apkm, out = argv[1], argv[2], pathlib.Path(argv[3])
    out.mkdir(parents=True, exist_ok=True)
    if not online(serial):
        print(f"R5: no device {serial}, so nothing was tried")
        return 2
    os.environ["VIOLATV_MPP"] = str(crash_mpp(out))
    if patch.main(["patch.py", apkm, str(out / "crash"), "-e", CRASH]) != 0:
        sys.exit("patching the crash build failed")
    # Every applied feature but self-repair may be stopped.
    applied = len(smoke.ledger(out / "crash" / "patched.apk").get("applied", {})) - 1
    if applied <= 0:
        print("R5: patched app holds no ledger features, so nothing was tested")
        return 2
    limit = CRASHES + math.ceil(math.log2(max(applied, 2))) + 1
    adb(serial, "uninstall", PACKAGE)
    if "Success" not in adb(serial, "install", out / "crash" / "patched.apk"):
        sys.exit("could not install the crash build")
    adb(serial, "shell", "svc", "wifi", "disable")
    adb(serial, "shell", "svc", "data", "disable")
    log, started_up = "", 0
    try:
        for start in range(1, limit + 3):
            adb(serial, "logcat", "-c")
            adb(serial, "shell", "am", "start", "-n", f"{PACKAGE}/{PACKAGE}.core.LandingActivity")
            # Break early once a crash already landed (crashing starts die in ~2 s instead of waiting 14 s);
            # surviving starts still wait the full SURVIVE (14 s) past ViolaTV's 10 s mark.
            deadline = time.time() + SURVIVE
            chunk = ""
            for _ in range(SURVIVE):
                time.sleep(1)
                chunk = adb(serial, "logcat", "-d", "-s", "ViolaTV:*", "AndroidRuntime:E")
                if "FATAL EXCEPTION" in chunk or time.time() >= deadline:
                    break
            # Up means: no crash in this start, and a Twitch screen past the start screen in front
            # (after a crash Android may start the process again, so a running process proves nothing).
            focus = next((l for l in adb(serial, "shell", "dumpsys", "window").splitlines() if "mCurrentFocus" in l), "")
            alive = "FATAL EXCEPTION" not in chunk and smoke.past_start_screen(focus, PACKAGE)
            log += f"--- start {start}: {'up' if alive else 'closed'}\n{chunk}"
            print(f"start {start}: {'up' if alive else 'closed'}")
            adb(serial, "shell", "am", "force-stop", PACKAGE)
            # The search keeps halving on starts that stay up, until it names one feature.
            if alive and CULPRIT in log:
                started_up = start
                break
    finally:
        adb(serial, "shell", "svc", "data", "enable")
        adb(serial, "shell", "svc", "wifi", "enable")
        adb(serial, "uninstall", PACKAGE)
    (out / "crashloop.log").write_text(log, encoding="utf-8")
    named = CULPRIT in log
    passed = 0 < started_up <= limit and named
    print(f"features that could be stopped: {applied}; started up at start {started_up} (limit {limit}); "
          f"B1 named: {named}")
    print("R5", "PASS" if passed else "FAIL")
    return 0 if passed else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv))
