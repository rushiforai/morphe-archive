#!/usr/bin/env python3
"""
Compatibility check for the Yahoo Fantasy Sports patches.

Patches a Yahoo Fantasy release with every patch and reports which patches break. Then checks
the app classes and texts that the extension looks up at runtime, which patching does not
verify. With --device, also installs the patched app and checks that it runs.

  python3 tests/yahoofantasy/check.py --build --apk path/to/yahoo-fantasy.apkm
  python3 tests/yahoofantasy/check.py --apk path/to/yahoo-fantasy.apkm --device emulator-5554

See tests/yahoofantasy/README.md.
"""

import argparse
import glob
import json
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
HERE = Path(__file__).resolve().parent
CONFIG_FILE = HERE / "config.local.json"
OUTPUT_DIR = HERE / "output"
CONSTANTS_FILE = ROOT / "patches/src/main/kotlin/app/morphe/patches/yahoofantasy/shared/Constants.kt"

PACKAGE = "com.yahoo.mobile.client.android.fantasyfootball"
CLONE_PACKAGE = PACKAGE + ".morphe"

PATCHES = [
    "Hide ads",
    "Hide sports",
    "Customize home screen",
    "Classic players list",
    "Remember Players filters",
    "Game start reminder",
    "Disable league tab swiping",
    "GmsCore support",
    "Support cloned app sign-in",
    "Custom app name",
    "Clone app",
]

# Texts the extension matches at runtime. A missing text means the feature silently stops working.
EXPECTED_STRINGS = {
    "MerchandisingBanner": "Customize home screen: promo banner key",
    "MerchandisingSpotlightBanner": "Customize home screen: promo banner key",
    "SubscriptionPromotionalCard": "Customize home screen: Fantasy Plus card key",
    "Dashboard_NewsCarousel": "Hide sports: home news carousel key",
    "DashboardNflTab": "Hide sports: home tab name",
    "DashboardNbaTab": "Hide sports: home tab name",
    "MockDraft(": "Hide sports: Play Now game name",
}

# Classes and methods the extension finds by name at runtime: (class, method, method type).
EXPECTED_METHODS = [
    ("Lcom/yahoo/mobile/client/android/fantasyfootball/push/t;", None, None,
     "Hide sports: notification payload (HideSportsPatch.PAYLOAD_CLASS)"),
    ("Lkotlinx/collections/immutable/a;", "e", "(Ljava/lang/Iterable;)Lkotlinx/collections/immutable/e;",
     "Hide sports: rebuilds the Scores and news lists (HideSportsPatch.filterPersistentList)"),
    ("Lcom/yahoo/mobile/client/android/fantasyfootball/data/FilterSearchDefaultStatFilter;", "<init>",
     "(Lcom/yahoo/mobile/client/android/fantasyfootball/ui/StatFilter;)V",
     "Remember Players filters: restores the stats filter (PlayersFiltersPatch.SIMPLE_STAT_FILTER)"),
    ("Lcom/yahoo/mobile/client/android/fantasyfootball/data/model/LeagueSettings;", "getSport",
     "()Lcom/yahoo/mobile/client/android/fantasyfootball/data/model/enums/Sport;",
     "Remember Players filters: the league's sport (PlayersFiltersPatch.sport)"),
    ("Lcom/yahoo/mobile/client/android/fantasyfootball/data/model/Roster;", "getPlayers", "()Ljava/util/List;",
     "Game start reminder: the team's players (GameReminderPatch.rosterPlayers)"),
    ("Lcom/yahoo/mobile/client/android/fantasyfootball/data/model/Team;", "isOwnedByCurrentLogin", "()Z",
     "Game start reminder: the user's own teams (GameReminderPatch.onTeamPlayers)"),
    ("Lcom/yahoo/mobile/client/android/fantasyfootball/data/model/Team;", "getKey", "()Ljava/lang/String;",
     "Game start reminder: the fantasy team key (GameReminderPatch.onTeamPlayers)"),
    ("Lcom/yahoo/mobile/client/android/fantasyfootball/data/model/Player;", "getEditorialPlayerKey", "()Ljava/lang/String;",
     "Game start reminder: the player's sport (GameReminderPatch.onTeamPlayers)"),
    ("Lcom/yahoo/mobile/client/android/fantasyfootball/data/model/Player;", "getEditorialTeamFullName", "()Ljava/lang/String;",
     "Game start reminder: the player's pro team (GameReminderPatch.onTeamPlayers)"),
]

# Bottom tabs visited on a signed-in device.
TABS = ["Scores", "News", "Games", "Home"]


class Results:
    def __init__(self):
        self.rows = []

    def add(self, name, ok, message=""):
        self.rows.append((name, ok, message))
        print(f"  {'PASS' if ok else 'FAIL'} {name}" + (f": {message}" if message and not ok else ""))

    def failed(self):
        return [row for row in self.rows if not row[1]]


def run(command, **kwargs):
    return subprocess.run(command, capture_output=True, text=True, **kwargs)


def load_config():
    config = {"java": "java", "cli": None, "keystore": None, "keystorePassword": None, "device": None}
    if CONFIG_FILE.exists():
        config.update(json.loads(CONFIG_FILE.read_text()))
    if not config["cli"]:
        sys.exit(f"Set \"cli\" in {CONFIG_FILE.relative_to(ROOT)} (copy config.example.json).")
    return config


def patches_file():
    files = sorted((ROOT / "patches/build/libs").glob("patches-*.mpp"), key=lambda f: f.stat().st_mtime)
    if not files:
        sys.exit("No patches file in patches/build/libs. Run with --build.")
    return files[-1]


def supported_versions():
    return re.findall(r'version\s*=\s*"([^"]+)"', CONSTANTS_FILE.read_text())


# region Patching

def patch(config, apk, output, signed):
    temp = OUTPUT_DIR / "tmp"
    result_file = OUTPUT_DIR / "result.json"
    result_file.unlink(missing_ok=True)
    command = [
        config["java"], "-jar", config["cli"], "patch",
        "-p", str(patches_file()), "--force", "--continue-on-error", "--validate", "--exclusive",
    ]
    for name in PATCHES:
        command += ["-e", name]
    command += [
        "-O", "appName=Yahoo Fantasy Morphe",
        "-O", f"packageName={CLONE_PACKAGE}", "-O", "updatePermissions=true", "-O", "updateProviders=true",
        "-t", str(temp), "-r", str(result_file), "-o", str(output),
    ]
    if signed:
        command += [f"--keystore={config['keystore']}", f"--keystore-password={config['keystorePassword']}",
                    f"--keystore-entry-password={config['keystorePassword']}"]
    else:
        command.append("--unsigned")
    command.append(str(apk))

    process = run(command)
    (OUTPUT_DIR / "patch.log").write_text(process.stdout + process.stderr)
    result = json.loads(result_file.read_text()) if result_file.exists() else {}
    return process, result


def check_patching(results, process, result, output):
    version = result.get("packageVersion", "unknown")
    print(f"App version {version}")
    if version not in supported_versions():
        print(f"  Not yet listed in {CONSTANTS_FILE.relative_to(ROOT)}. Add it once every check passes.")

    applied = set(result.get("appliedPatches", []))
    failed = {}
    for entry in result.get("failedPatches", []):
        if isinstance(entry, dict):
            name = entry.get("name") or entry.get("patchName") or str(entry)
            failed[name] = entry.get("error") or entry.get("message") or ""
        else:
            failed[str(entry)] = ""

    log = process.stdout + process.stderr
    for name in PATCHES:
        if name in applied:
            results.add(f"patch: {name}", True)
            continue
        message = failed.get(name) or next(
            (line.strip() for line in log.splitlines() if name in line and re.search("SEVERE|ERROR|fail", line)),
            "not applied, see output/patch.log")
        results.add(f"patch: {name}", False, message.splitlines()[0])

    results.add("patched APK written", output.exists() and result.get("success", False),
                f"exit code {process.returncode}, see output/patch.log")

# endregion


# region Runtime lookups

def dex_files(apk, folder):
    folder.mkdir(parents=True, exist_ok=True)
    for old in folder.glob("*.dex"):
        old.unlink()
    with zipfile.ZipFile(apk) as archive:
        for name in archive.namelist():
            if re.fullmatch(r"classes\d*\.dex", name):
                archive.extract(name, folder)
    return sorted(folder.glob("*.dex"))


def dexdump_path():
    tools = sorted(glob.glob(str(Path.home() / "Library/Android/sdk/build-tools/*/dexdump")) +
                   glob.glob(str(Path.home() / "Android/Sdk/build-tools/*/dexdump")))
    if not tools:
        sys.exit("dexdump not found. Install the Android SDK build tools.")
    return tools[-1]


def class_methods(dexdump, dex, wanted_classes):
    """The methods (name, type) of the wanted classes found in a dex file."""
    found = {}
    current = None
    name = None
    process = subprocess.Popen([dexdump, str(dex)], stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, text=True,
                               errors="replace")
    for line in process.stdout:
        line = line.strip()
        if line.startswith("Class descriptor"):
            descriptor = line.split("'")[1]
            current = descriptor if descriptor in wanted_classes else None
            if current:
                found.setdefault(current, set())
        elif current and line.startswith("name "):
            name = line.split("'")[1]
        elif current and line.startswith("type ") and name:
            found[current].add((name, line.split("'")[1]))
            name = None
    process.wait()
    return found


def check_lookups(results, apk):
    dexes = dex_files(apk, OUTPUT_DIR / "dex")
    data = b"".join(dex.read_bytes() for dex in dexes)
    for text, feature in EXPECTED_STRINGS.items():
        results.add(f"text \"{text}\"", text.encode() in data, f"missing ({feature})")

    dexdump = dexdump_path()
    wanted = {cls for cls, _, _, _ in EXPECTED_METHODS}
    found = {}
    for dex in dexes:
        found.update(class_methods(dexdump, dex, wanted))
    for cls, method, method_type, feature in EXPECTED_METHODS:
        if cls not in found:
            results.add(f"class {cls}", False, f"missing ({feature})")
        elif method:
            results.add(f"method {cls}->{method}{method_type}", (method, method_type) in found[cls],
                        f"missing ({feature})")
        else:
            results.add(f"class {cls}", True)

# endregion


# region Device

class Device:
    def __init__(self, serial):
        self.serial = serial

    def adb(self, *args, timeout=120):
        return run(["adb", "-s", self.serial, *args], timeout=timeout).stdout

    def texts(self):
        self.adb("shell", "uiautomator dump /sdcard/morphe_ui.xml")
        xml = self.adb("shell", "cat /sdcard/morphe_ui.xml")
        if not xml.strip().startswith("<?xml"):
            return {}
        nodes = {}
        for node in ET.fromstring(xml).iter("node"):
            for label in (node.get("text"), node.get("content-desc")):
                if label:
                    nodes.setdefault(label, node.get("bounds"))
        return nodes

    def tap_text(self, text):
        bounds = self.texts().get(text)
        if not bounds:
            return False
        x1, y1, x2, y2 = map(int, re.findall(r"\d+", bounds))
        self.adb("shell", f"input tap {(x1 + x2) // 2} {(y1 + y2) // 2}")
        return True

    def screenshot(self, name):
        path = OUTPUT_DIR / f"{name}.png"
        path.write_bytes(subprocess.run(["adb", "-s", self.serial, "exec-out", "screencap", "-p"],
                                        capture_output=True).stdout)
        return path


def check_device(results, device, apk):
    install = device.adb("install", "-r", str(apk), timeout=300)
    results.add("install", "Success" in install, install.strip()[-300:])
    if "Success" not in install:
        return

    device.adb("logcat", "-c")
    device.adb("logcat", "-b", "crash", "-c")
    device.adb("shell", f"am force-stop {CLONE_PACKAGE}")
    device.adb("shell", f"monkey -p {CLONE_PACKAGE} -c android.intent.category.LAUNCHER 1")
    time.sleep(15)
    results.add("app starts", bool(device.adb("shell", f"pidof {CLONE_PACKAGE}").strip()), "not running")

    signed_in = signed_out = False
    for _ in range(10):
        screen = device.texts()
        signed_out = "Sign in to Yahoo" in screen or "Sign in with Google" in screen
        signed_in = any(tab in screen for tab in TABS)
        if signed_in or signed_out:
            break
        time.sleep(3)
    if signed_out:
        print("  Signed out: sign in to the patched app once to also check the tabs.")
    else:
        for tab in TABS:
            tapped = device.tap_text(tab)
            time.sleep(4)
            if not tapped:
                device.screenshot(f"tab-{tab}")
            results.add(f"tab {tab}", tapped, f"no \"{tab}\" tab, screenshot in output/")

    crashes = device.adb("logcat", "-d", "-b", "crash")
    results.add("no crashes", f"Process: {CLONE_PACKAGE}," not in crashes, crashes.strip()[-1500:])
    errors = [line for line in device.adb("logcat", "-d", "*:E").splitlines() if " morphe: " in line]
    results.add("no Morphe errors", not errors, "\n".join(errors[:10]))

# endregion


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--apk", required=True, help="Yahoo Fantasy APK or APKM to patch")
    parser.add_argument("--build", action="store_true", help="Build the patches first")
    parser.add_argument("--device", nargs="?", const="config", help="Also install and run on this adb device")
    args = parser.parse_args()

    config = load_config()
    device_serial = config["device"] if args.device == "config" else args.device
    if args.device and not device_serial:
        sys.exit("Pass a device serial, or set \"device\" in config.local.json.")
    if device_serial and not config["keystore"]:
        sys.exit("Set \"keystore\" and \"keystorePassword\" in config.local.json to install on a device.")
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

    if args.build:
        print("Building patches")
        subprocess.run(["./gradlew", ":patches:buildAndroid", "-q"], cwd=ROOT, check=True)

    results = Results()
    output = OUTPUT_DIR / "yahoo-fantasy-patched.apk"
    output.unlink(missing_ok=True)
    print(f"Patching {Path(args.apk).name} with {patches_file().name}")
    process, result = patch(config, args.apk, output, signed=bool(device_serial))
    check_patching(results, process, result, output)

    if output.exists():
        print("Runtime lookups")
        check_lookups(results, output)
        if device_serial:
            print(f"Device {device_serial}")
            check_device(results, Device(device_serial), output)

    failed = results.failed()
    print(f"\n{len(results.rows) - len(failed)} passed, {len(failed)} failed")
    for name, _, message in failed:
        print(f"  FAIL {name}: {message.splitlines()[0] if message else ''}")
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
