import argparse
import hashlib
import json
import subprocess
import tempfile
import time
import zipfile
from pathlib import Path

from emulator import (
    adb, create_avd_if_missing, find_node, is_running, load_snapshot, save_snapshot, shell, snapshot_names, start,
    stop, tap_node, wait_until,
)

PACKAGE = "fr.recettetek"
APP_NAME = "My Recipe Box"
PATCH_NAME = "Unlock all features"
MENU_BUTTON = "Open menu"
PLAN_MENU_TITLE = "My Recipe Box"
FREE_BADGE = "Free"
PREMIUM_BADGE = "Premium"
UPGRADE_ITEM = "Upgrade to Premium"
CONSENT_BUTTON = "Consent"
LATER_BUTTON = "Later"
SNAPSHOT_VERSION = 1


def launch():
    shell("input keyevent KEYCODE_WAKEUP")
    shell("input keyevent 82")
    shell(f"am force-stop {PACKAGE}")
    # monkey's launcher-activity cache goes stale across reinstalls; resolve it fresh.
    activity = adb("shell", f"cmd package resolve-activity --brief {PACKAGE}").strip().splitlines()[-1]
    shell(f"am start -n {activity}")
    # A wiped data dir brings back the Google UMP GDPR consent sheet over the home screen,
    # but only after its network fetch, so it can appear long after the activity starts.
    # A fresh data dir also raises a "Get the most out of Premium" sheet that hides the menu.
    wait_until(
        lambda: find_node(CONSENT_BUTTON) is not None or find_node(MENU_BUTTON) is not None
        or find_node(LATER_BUTTON) is not None or None,
        "the home page or a sheet over it", 90,
    )
    if find_node(CONSENT_BUTTON) is not None:
        tap_node(find_node(CONSENT_BUTTON))
    if find_node(LATER_BUTTON) is not None:
        tap_node(find_node(LATER_BUTTON))
    wait_for_node(MENU_BUTTON, "the home page")


def wait_for_node(label, description, timeout_seconds=60):
    # wait_until needs a truthy result; a leaf uiautomator Element is falsy, so hand it the node itself.
    def found():
        node = find_node(label)
        return None if node is None else node

    return wait_until(found, description, timeout_seconds)


def open_plan_menu():
    tap_node(wait_for_node(MENU_BUTTON, "the navigation menu button"))
    wait_for_node(PLAN_MENU_TITLE, "the navigation menu", 30)


def plan_is_free():
    open_plan_menu()
    free = find_node(FREE_BADGE) is not None or find_node(UPGRADE_ITEM) is not None
    shell("input keyevent BACK")
    return free


def patch(stock_bundle, patches, working_directory):
    patched_apk = working_directory / "patched.apk"
    report = working_directory / "report.json"
    subprocess.run(
        ["morphe-desktop", "patch", "--patches", patches, "--exclusive", "--enable", PATCH_NAME,
         "--result-file", report, "--out", patched_apk, "--temporary-files-path", working_directory / "patching",
         stock_bundle],
        check=True,
    )
    applied_patches = json.loads(report.read_text())["appliedPatches"]
    if applied_patches != [PATCH_NAME]:
        raise RuntimeError(f"Expected only '{PATCH_NAME}' to be applied, got {applied_patches}")
    return patched_apk


def prepare_emulator(patched_apk):
    digest = hashlib.sha256(f"{SNAPSHOT_VERSION} {PACKAGE} {patched_apk.read_bytes()}".encode()).hexdigest()
    snapshot = f"mrb-ready-{digest[:16]}"
    create_avd_if_missing()
    if snapshot in snapshot_names():
        if is_running():
            load_snapshot(snapshot)
        else:
            start("-snapshot", snapshot)
        return
    if is_running():
        stop()
    start("-no-snapshot-load", "-wipe-data")
    for animation in ["window_animation_scale", "transition_animation_scale", "animator_duration_scale"]:
        shell(f"settings put global {animation} 0")
    # The patched APK is signed with Morphe's key, so it needs a clean install.
    adb("uninstall", PACKAGE, check=False)
    adb("install", patched_apk)
    launch()
    wait_until(lambda: not plan_is_free() or None, "the Premium plan menu", 90)
    shell("input keyevent HOME")
    save_snapshot(snapshot)


def main():
    parser = argparse.ArgumentParser(description="Checks in an emulator that the My Recipe Box patch unlocks premium.")
    parser.add_argument("stock_bundle", type=Path, help="unpatched My Recipe Box as .apks, .apkm or .xapk")
    parser.add_argument("patches", type=Path, help="patch bundle to test, an .mpp file")
    parser.add_argument("--keep-emulator", action="store_true", help="leave the emulator running afterwards")
    arguments = parser.parse_args()

    with tempfile.TemporaryDirectory() as directory:
        working_directory = Path(directory)
        patched_apk = patch(arguments.stock_bundle, arguments.patches, working_directory)
        try:
            prepare_emulator(patched_apk)
            launch()
            premium = wait_until(lambda: not plan_is_free() or None, "the Premium plan menu", 90)
            passed = bool(premium)
            outcome = ("PASS" if passed else "FAIL") + ": the patched app shows the Premium plan menu"
            print(outcome, flush=True)
        finally:
            if not arguments.keep_emulator:
                stop()
    raise SystemExit(0 if passed else 1)


if __name__ == "__main__":
    main()