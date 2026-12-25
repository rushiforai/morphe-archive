#!/usr/bin/env python3
"""
Runtime tests for the MyFitnessPal patches.

Patches a MyFitnessPal release with every patch, installs it on an emulator or device,
and checks each patched screen. Run it before declaring support for a new app version.

  python3 tests/runtime/run.py --apk path/to/myfitnesspal.apkm

See tests/runtime/README.md for setup.
"""

import argparse
import json
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
CONFIG_FILE = Path(__file__).with_name("config.local.json")
OUTPUT_DIR = ROOT / "tests" / "runtime" / "output"

SPLASH_ACTIVITY = "com.myfitnesspal.android.splash.SplashActivity"


# region Device helpers

class Device:
    def __init__(self, serial):
        self.serial = serial

    def adb(self, *args, check=True, timeout=120):
        result = subprocess.run(["adb", "-s", self.serial, *args], capture_output=True, text=True,
                                timeout=timeout)
        if check and result.returncode != 0:
            raise RuntimeError(f"adb {' '.join(args)} failed: {result.stderr.strip() or result.stdout.strip()}")
        return result.stdout

    def shell(self, command, check=True):
        return self.adb("shell", command, check=check)

    def dump(self):
        """The current screen as an XML tree."""
        for _ in range(3):
            self.shell("uiautomator dump /sdcard/morphe_ui.xml", check=False)
            xml = self.shell("cat /sdcard/morphe_ui.xml", check=False)
            if xml.strip().startswith("<?xml"):
                return ET.fromstring(xml)
            time.sleep(1)
        raise RuntimeError("Could not read the screen")

    def texts(self):
        return [n.get("text") for n in self.dump().iter("node") if n.get("text")]

    def find(self, text=None, contains=None, desc=None, root=None):
        root = root if root is not None else self.dump()
        for node in root.iter("node"):
            value = node.get("text") or ""
            description = node.get("content-desc") or ""
            if text is not None and (value == text or description == text):
                return node
            if contains is not None and (contains in value or contains in description):
                return node
            if desc is not None and description == desc:
                return node
        return None

    def wait_for(self, text=None, contains=None, timeout=15):
        end = time.time() + timeout
        while time.time() < end:
            node = self.find(text=text, contains=contains)
            if node is not None:
                return node
            time.sleep(1)
        return None

    @staticmethod
    def center(node):
        x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds")))
        return (x1 + x2) // 2, (y1 + y2) // 2

    def tap(self, node):
        x, y = self.center(node)
        self.shell(f"input tap {x} {y}")
        time.sleep(1.5)

    def long_press(self, node):
        x, y = self.center(node)
        self.shell(f"input swipe {x} {y} {x} {y} 900")
        time.sleep(1.5)

    def tap_text(self, text=None, contains=None, timeout=15, scroll=False):
        node = self.wait_for(text=text, contains=contains, timeout=timeout)
        tries = 4 if scroll else 0
        while node is None and tries > 0:
            # In the side margin: on a slow device a swipe over a card can count as a tap on it.
            self.shell("input swipe 30 1800 30 700 400")
            node = self.settled_find(text, contains)
            tries -= 1
        if node is None:
            raise AssertionError(f"Not on screen: {text or contains}")
        if scroll and self.center(node)[1] > 2120:
            # Partly hidden under the tab bar, where a tap does not reach it.
            self.shell("input swipe 30 1800 30 1200 400")
            moved = self.settled_find(text, contains)
            if moved is not None:
                node = moved
        self.tap(node)
        return node

    def tap_tab(self, name, timeout=15):
        """Taps a bottom tab. The screen can hold hidden elements with the same text."""
        end = time.time() + timeout
        while time.time() < end:
            tabs = [n for n in self.dump().iter("node") if n.get("text") == name and n.get("bounds")
                    and self.center(n)[1] > 2100]
            if tabs:
                self.tap(tabs[0])
                return
            time.sleep(1)
        raise AssertionError(f"Tab not on screen: {name}")

    def settled_find(self, text, contains, tries=5):
        """Finds the element once a scroll has stopped, so it is not tapped where it was."""
        node = None
        for _ in range(tries):
            time.sleep(1)
            found = self.find(text=text, contains=contains)
            if found is None or (node is not None and found.get("bounds") == node.get("bounds")):
                return found
            node = found
        return node

    def type_text(self, text):
        self.shell(f"input text {text}")

    def back(self):
        self.shell("input keyevent 4")
        time.sleep(1)

    def hide_keyboard(self):
        if "mInputShown=true" in self.shell("dumpsys input_method", check=False):
            self.back()

    def top_activity(self):
        out = self.shell("dumpsys activity activities", check=False)
        match = re.search(r"topResumedActivity=.*? ([\w.]+)/([\w.$]+)", out)
        return (match.group(1), match.group(2)) if match else (None, None)

    def start(self, package, timeout=30):
        """Restarts the app and waits for its main or login screen."""
        self.shell(f"am force-stop {package}")
        self.shell(f"am start -W -n {package}/{SPLASH_ACTIVITY}", check=False)
        end = time.time() + timeout
        while time.time() < end:
            top_package, activity = self.top_activity()
            if top_package == package and activity and activity.endswith(("MainActivity", "LoginActivity")):
                time.sleep(2)  # Let the screen finish loading.
                return
            time.sleep(1)

    def switch_state(self, title):
        """Checked state of the switch in the settings row with this title, or None."""
        root = self.dump()
        parents = {child: parent for parent in root.iter() for child in parent}
        node = self.find(text=title, root=root)
        while node is not None:
            for child in node.iter("node"):
                if child.get("checkable") == "true":
                    return child.get("checked") == "true"
            node = parents.get(node)
        return None

# endregion


# region Test runner

class Results:
    def __init__(self, device):
        self.device = device
        self.rows = []

    def run(self, name, function, *args):
        print(f"- {name} … ", end="", flush=True)
        try:
            function(*args)
            self.rows.append((name, "PASS", ""))
            print("PASS")
        except Exception as ex:  # noqa: BLE001 - report every failure and keep going.
            self.rows.append((name, "FAIL", str(ex)))
            print(f"FAIL: {ex}")
            self.save_screen(name)

    def save_screen(self, name):
        """Saves a screenshot and the visible text of a failed check to the output folder."""
        try:
            file = OUTPUT_DIR / ("failed-" + re.sub(r"[^\w]+", "-", name).strip("-"))
            png = subprocess.run(["adb", "-s", self.device.serial, "exec-out", "screencap", "-p"],
                                 capture_output=True, timeout=30).stdout
            file.with_suffix(".png").write_bytes(png)
            file.with_suffix(".txt").write_text("\n".join(self.device.texts()))
            print(f"    Screen saved to {file.relative_to(ROOT)}.png")
        except Exception as ex:  # noqa: BLE001
            print(f"    Could not save the screen: {ex}")

    def failed(self):
        return [row for row in self.rows if row[1] != "PASS"]


def expect(condition, message):
    if not condition:
        raise AssertionError(message)

# endregion


# region Patching

def patch(config, apk, package, app_name, output):
    command = [
        config["java"], "-jar", config["cli"], "patch",
        f"--patches={ROOT / 'patches' / 'build' / 'libs' / patches_file()}",
        "--continue-on-error", "--validate",
        "-e", "Custom app name", "-O", f"appName={app_name}",
        "-e", "Allow side-by-side install",
        "-e", "Clone app", "-O", f"packageName={package}",
        f"--keystore={config['keystore']}",
        f"--keystore-password={config['keystorePassword']}",
        f"--keystore-entry-password={config['keystorePassword']}",
        "-t", str(OUTPUT_DIR / "tmp"), "-o", str(output), str(apk),
    ]
    log = OUTPUT_DIR / f"patch-{package}.log"
    with open(log, "w") as out:
        subprocess.run(command, stdout=out, stderr=subprocess.STDOUT, check=False)
    text = log.read_text()
    failed = re.findall(r"(?:Failed|Patch \"[^\"]+\" failed)[^\n]*", text)
    applied = re.findall(r"Applied: ([^\n]+)", text)
    return applied, failed, output.exists()


def patches_file():
    files = sorted((f for f in (ROOT / "patches" / "build" / "libs").glob("patches-*.mpp")
                    if not f.stem.endswith(("-sources", "-javadoc"))), key=lambda f: f.stat().st_mtime)
    if not files:
        raise RuntimeError("No patches file. Run ./gradlew buildAndroid first, or pass --build.")
    return files[-1].name

# endregion


# region Checks, signed in

def check_signed_in(device, package):
    device.start(package)
    # After an install the consent screen can show for a moment, with nothing to answer.
    for _ in range(15):
        _, activity = device.top_activity()
        if activity and activity.endswith("MainActivity"):
            break
        time.sleep(1)
    expect(activity and activity.endswith("MainActivity"),
           f"Not signed in (top screen {activity}). Sign in to {package} on the device first.")


def check_tab_bar(device, package):
    device.start(package)
    for tab in ("Diary", "Progress", "More"):
        expect(device.wait_for(text=tab, timeout=10) is not None, f"Tab missing: {tab}")


def open_morphe_settings(device, package):
    device.start(package)
    device.tap_tab("More")
    device.tap_text("Morphe settings", scroll=True)
    expect(device.wait_for(text="MFP Morphe") is not None, "Settings title MFP Morphe missing")


def check_morphe_settings(device, package):
    open_morphe_settings(device, package)
    for title in ("Customize Today tab", "Classic dashboard", "Classic diary", "Custom weekly goal",
                  "Show Diary tab"):
        # Short swipes, to not fling past a title.
        found = (device.wait_for(text=title, timeout=3) is not None
                 or scroll_to(device, title, tries=10, distance=600) is not None)
        expect(found, f"Setting missing: {title}")


def set_setting(device, package, title, value):
    """Sets a settings switch. Returns its previous value."""
    open_morphe_settings(device, package)
    for _ in range(4):
        if device.wait_for(text=title, timeout=3) is not None:
            break
        device.shell("input swipe 540 1800 540 900 300")
        time.sleep(1)
    before = device.switch_state(title)
    expect(before is not None, f"No switch for {title}")
    if before != value:
        device.tap_text(title)
        expect(device.switch_state(title) == value, f"Could not change {title}")
    return before


def check_restart_prompt(device, package):
    """Changing a setting that needs a restart asks to restart when leaving the settings."""
    open_morphe_settings(device, package)
    device.wait_for(text="Classic diary")
    before = device.switch_state("Classic diary")
    device.tap_text("Classic diary")
    try:
        device.back()
        expect(device.wait_for(text="Restart to apply changes?", timeout=5) is not None,
               "No restart prompt after changing Classic diary")
        device.tap_text("Later")
        # Open and leave the settings again without changes: no prompt again after "Later".
        device.tap_text("Morphe settings", scroll=True)
        device.wait_for(text="Classic diary")
        device.back()
        expect(device.wait_for(text="Restart to apply changes?", timeout=3) is None,
               "Restart prompt shown again after Later, with nothing changed")
        # Change it back in the same app session: no prompt then.
        device.tap_text("Morphe settings", scroll=True)
        device.wait_for(text="Classic diary")
        device.tap_text("Classic diary")
        device.back()
        expect(device.wait_for(text="Restart to apply changes?", timeout=3) is None,
               "Restart prompt shown although nothing changed")
    finally:
        set_setting(device, package, "Classic diary", before)


def check_customize_today(device, package):
    open_morphe_settings(device, package)
    device.tap_text("Customize Today tab")
    expect(device.wait_for(contains="Today", timeout=5) is not None, "Customize Today tab screen did not open")


def check_classic_diary(device, package):
    before = set_setting(device, package, "Classic diary", True)
    try:
        device.start(package)
        device.tap_tab("Diary")
        for text in ("Calories Remaining", "ADD FOOD"):
            expect(device.wait_for(text=text, timeout=10) is not None, f"Classic diary missing: {text}")
        expect(scroll_to(device, "ADD EXERCISE") is not None, "Classic diary missing: ADD EXERCISE")
    finally:
        set_setting(device, package, "Classic diary", before)


MEALS = ("Breakfast", "Lunch", "Dinner", "Snacks")


def classic_diary_rows(device):
    """The Classic diary's rows as (meal, text, node), in order. It is drawn above the new diary,
    so its nodes come after the new diary's, from its "Calories Remaining" header on."""
    rows, meal, started = [], None, False
    for node in device.dump().iter("node"):
        text = node.get("text")
        if not text:
            continue
        if text == "Calories Remaining":
            rows, meal, started = [], None, True
        if not started:
            continue
        if text in MEALS or text == "Exercise":
            meal = text
        rows.append((meal, text, node))
    return rows


def open_classic_diary(device, package):
    device.start(package)
    device.tap_tab("Diary")
    expect(device.wait_for(text="ADD FOOD", timeout=15) is not None, "Classic diary did not open")
    time.sleep(2)


def check_classic_diary_move(device, package):
    """Move to… from an entry's long press menu moves it to another meal, and back."""
    before = set_setting(device, package, "Classic diary", True)
    try:
        open_classic_diary(device, package)
        rows = classic_diary_rows(device)
        # The first food entry: a meal header, its calories, then the entry's name. An empty
        # meal has 0 calories and ADD FOOD instead.
        entry = next((rows[i] for i in range(2, len(rows))
                      if rows[i - 2][1] in MEALS and rows[i - 1][1].replace(",", "").isdigit()
                      and rows[i - 1][1] != "0" and rows[i][1] != "ADD FOOD"), None)
        expect(entry is not None, "No food entry in the Classic diary to move")
        source, name, node = entry
        target = next(m for m in MEALS if m != source)

        def count(meal):
            return sum(1 for m, t, _ in classic_diary_rows(device) if m == meal and t == name)

        in_source, in_target = count(source), count(target)
        for to, frm in ((target, source), (source, target)):
            node = next(n for m, t, n in classic_diary_rows(device) if m == frm and t == name)
            device.long_press(node)
            device.tap_text("Move to…")
            device.tap_text(to)
            end = time.time() + 15
            while time.time() < end and count(to) == (in_target if to == target else in_source - 1):
                time.sleep(1)
            expect(count(to) == (in_target + 1 if to == target else in_source),
                   f"{name} was not moved from {frm} to {to}")
    finally:
        set_setting(device, package, "Classic diary", before)


def check_classic_diary_exercise_delete(device, package):
    """Delete Entry from an exercise's long press menu deletes it."""
    before = set_setting(device, package, "Classic diary", True)
    name = "Race walking"
    try:
        open_classic_diary(device, package)
        device.tap_text("ADD EXERCISE", scroll=True)
        device.tap_text("Cardiovascular")
        device.tap_text("Search for an Exercise")
        device.shell("input text race; input keyevent 66")
        device.tap_text("BROWSE ALL")
        device.tap_text(name)
        device.tap_text("e.g. 30")
        device.shell("input text 17")
        device.tap(device.find(desc="Add Now"))
        expect(device.wait_for(text="ADD FOOD", timeout=15) is not None, "Classic diary not shown after adding an exercise")
        row = scroll_to(device, name)
        expect(row is not None, f"{name} not in the Classic diary after adding it")
        device.long_press(row)
        device.tap_text("Delete Entry")
        end = time.time() + 10
        while time.time() < end and device.find(text=name) is not None:
            time.sleep(1)
        expect(device.find(text=name) is None, f"{name} still in the Classic diary after Delete Entry")
    finally:
        set_setting(device, package, "Classic diary", before)


def check_classic_dashboard(device, package):
    before = set_setting(device, package, "Classic dashboard", True)
    try:
        device.start(package)
        expect(device.wait_for(text="Dashboard", timeout=10) is not None, "Dashboard tab missing")
        expect(device.wait_for(contains="Remaining", timeout=10) is not None, "Dashboard calories card missing")
    finally:
        set_setting(device, package, "Classic dashboard", before)


def open_weekly_goal(device, package):
    device.start(package)
    for _ in range(2):
        device.tap_tab("Progress")
        device.tap_text(contains="Manage", scroll=True)
        time.sleep(3)
        _, activity = device.top_activity()
        # On a slow device the scroll can count as a tap on the card under it.
        if activity and activity.endswith("NutritionActivity"):
            device.back()
            continue
        break
    expect(activity and activity.endswith("GoalsActivity"), f"Goals screen did not open (top screen {activity})")
    device.tap_text(text="Weekly Goal")
    if device.wait_for(text="Are you sure?", timeout=3) is not None:
        device.tap_text("Yes")


def check_goals_screen(device, package):
    open_weekly_goal(device, package)
    expect(device.wait_for(contains="Lose a custom amount") is not None, "Custom weekly goal option missing")
    device.tap_text("Cancel")


def check_over_9000(device, package):
    open_weekly_goal(device, package)
    device.tap_text(contains="Lose a custom amount")
    device.tap_text("Set")
    expect(device.wait_for(contains="per week") is not None, "Custom amount dialog did not open")
    device.type_text("9002")
    device.tap_text("OK")
    expect(device.wait_for(text="Over 9000!") is not None, "Over 9000! alert missing")
    device.tap_text("Cancel")


def check_logging_settings(device, package):
    for title in ("Prevent double logging", "Undo quick log"):
        expect(set_setting(device, package, title, True) is True, f"{title} should be on by default")


def today_calories(device, package):
    """Calories eaten, from the Today screen's "N cal / goal" text."""
    device.start(package)
    node = device.wait_for(contains=" cal / ", timeout=15)
    expect(node is not None, "Today calories not shown")
    return int(re.match(r"([\d,]+) cal", node.get("text")).group(1).replace(",", ""))


def quick_log_first_history_item(device, taps=1):
    """On Today, opens Log Food and taps the + of the first History item, taps times in a row."""
    log_buttons = [n for n in device.dump().iter("node") if n.get("text") == "Log"]
    device.tap(log_buttons[-1])
    # A meal with entries opens a sheet with Log Food. An empty meal opens food search directly.
    log_food = device.wait_for(text="Log Food", timeout=5)
    if log_food is not None:
        device.tap(log_food)
    device.wait_for(text="History", timeout=10)
    if device.find(text="Select a Meal") is not None:
        device.tap_text("Select a Meal")
        device.tap_text("Snacks")
    root = device.dump()
    name = device.find(contains=" cal, ", root=root)
    expect(name is not None, "No history items to quick log")
    _, y = device.center(name)
    plus = [n for n in root.iter("node") if n.get("clickable") == "true" and n.get("bounds")
            and int(re.findall(r"\d+", n.get("bounds"))[0]) > 800
            and abs(device.center(n)[1] - y) < 120]
    expect(plus, "No + button on the first history item")
    x, y = device.center(plus[0])
    device.shell("; ".join([f"input tap {x} {y}"] * taps))


def check_quick_log_double_tap(device, package):
    """Two quick taps on a + button log the food once."""
    before = today_calories(device, package)
    quick_log_first_history_item(device, taps=2)
    expect(device.wait_for(text="Logged to diary", timeout=5) is not None, "Undo bar missing after quick log")
    added = today_calories(device, package) - before
    expect(added > 0, "Nothing was logged")
    expect(added == 105, f"Expected one Banana (105 cal), calories added: {added}")


def check_quick_log_undo(device, package):
    """Undo removes the quick logged item and Today shows it right away."""
    before = today_calories(device, package)
    quick_log_first_history_item(device)
    device.tap_text("UNDO")
    time.sleep(2)
    device.back()
    time.sleep(2)
    after = device.wait_for(contains=" cal / ", timeout=10)
    expect(after is not None, "Today not shown after Undo")
    eaten = int(re.match(r"([\d,]+) cal", after.get("text")).group(1).replace(",", ""))
    expect(eaten == before, f"Calories after Undo {eaten}, expected {before}")


def scroll_to(device, *texts, tries=6, distance=1300):
    """Scrolls down until one of the texts is on screen. Returns its node, or None."""
    for _ in range(tries):
        for text in texts:
            node = device.find(contains=text)
            if node is not None:
                return node
        device.shell(f"input swipe 540 1900 540 {1900 - distance} 300")
        time.sleep(1)
    return None


def card_in_view(device, title):
    """The next card peeks in at the screen edge, so only a card starting near the left edge counts."""
    node = device.find(text=title)
    return node is not None and device.center(node)[0] < 540


def swipe_cards_to(device, title):
    """Swipes the dashboard's card carousel until the card with this title is on screen."""
    for _ in range(6):
        if card_in_view(device, title):
            return True
        device.shell("input swipe 900 1400 150 1400 500")
        time.sleep(1)
    return False


def check_nutrient_cards_locked(device, package):
    """Heart Healthy and Low Carb show for free accounts unless premium features are hidden."""
    before_classic = set_setting(device, package, "Classic dashboard", True)
    before_hide = set_setting(device, package, "Hide premium features", False)
    try:
        device.start(package)
        device.tap_tab("Dashboard")
        for title in ("Heart Healthy", "Low Carb"):
            expect(swipe_cards_to(device, title), f"{title} card missing with premium features shown")
            expect(device.wait_for(text="Go Premium", timeout=5) is not None, f"{title} card is not locked")
        set_setting(device, package, "Hide premium features", True)
        device.start(package)
        device.tap_tab("Dashboard")
        expect(not swipe_cards_to(device, "Heart Healthy") and not swipe_cards_to(device, "Low Carb"),
               "Premium nutrient cards shown although premium features are hidden")
    finally:
        set_setting(device, package, "Hide premium features", before_hide)
        set_setting(device, package, "Classic dashboard", before_classic)


def check_complete_diary(device, package):
    """The Classic diary's Complete Diary button opens the app's Diary complete sheet."""
    before = set_setting(device, package, "Classic diary", True)
    try:
        device.start(package)
        device.tap_tab("Diary")
        button = scroll_to(device, "Complete Diary", "Diary Complete")
        expect(button is not None, "Complete Diary button missing")
        if "Diary Complete" in (button.get("text") or ""):
            # Completed by an earlier run today. The sheet opens only for a day not yet complete.
            print("    (today already complete, checked the button only)")
            return
        device.tap(button)
        expect(device.wait_for(contains="Diary complete", timeout=10) is not None, "Diary complete sheet did not open")
        device.back()
        expect(scroll_to(device, "Diary Complete") is not None,
               "Button not grey and checked after completing the day")
    finally:
        set_setting(device, package, "Classic diary", before)

# endregion


# region Checks, signed out

def check_login_screen(device, package, gms_core_installed):
    device.shell(f"pm clear {package}")
    device.start(package)
    device.tap_text("Log In")
    label = "Continue with Google" if gms_core_installed else "Install microG to continue with Google"
    expect(device.wait_for(text=label) is not None, f"Google button label is not '{label}'")
    device.hide_keyboard()
    if not gms_core_installed:
        device.tap_text(text=label)
        expect(device.wait_for(text="microG required") is not None, "microG required notice missing")
        device.tap_text("OK")
    device.tap_text(text="Continue with Facebook")
    expect(device.wait_for(text="Facebook sign-in unavailable") is not None, "Facebook notice missing")
    device.tap_text("OK")


def check_sign_up_screen(device, package, gms_core_installed):
    device.start(package)
    device.tap_text("Sign Up For Free")
    label = "Continue with Google" if gms_core_installed else "Install microG to continue with Google"
    expect(device.wait_for(text=label) is not None, f"Sign up Google button label is not '{label}'")

# endregion


# region Logs

def check_logs(device, packages):
    crashes = device.adb("logcat", "-d", "-b", "crash", check=False)
    for package in packages:
        expect(f"Process: {package}," not in crashes, f"{package} crashed:\n" + crashes[-3000:])
    errors = [line for line in device.adb("logcat", "-d", "*:E", check=False).splitlines() if " morphe: " in line]
    expect(not errors, "Morphe errors in the log:\n" + "\n".join(errors[:20]))

# endregion


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--apk", required=True, help="MyFitnessPal APK or APKM to patch")
    parser.add_argument("--build", action="store_true", help="Build the patches first")
    parser.add_argument("--skip-signed-out", action="store_true", help="Skip the sign-in screen checks")
    parser.add_argument("--reuse", action="store_true",
                        help="Install the APKs patched by the previous run instead of patching again")
    args = parser.parse_args()

    if not CONFIG_FILE.exists():
        sys.exit(f"Missing {CONFIG_FILE.relative_to(ROOT)}. Copy config.example.json and fill it in.")
    config = json.loads(CONFIG_FILE.read_text())
    device = Device(config["device"])
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

    if args.build:
        subprocess.run(["./gradlew", ":patches:buildAndroid", "-q"], cwd=ROOT, check=True)

    host_date = time.strftime("%Y-%m-%d")
    device_date = device.shell("date +%Y-%m-%d").strip()
    if device_date != host_date:
        print(f"Warning: device date {device_date} differs from {host_date}. "
              "Goals and diary screens load data for the device date.")

    results = Results(device)
    signed_in = config["signedInPackage"]
    signed_out = config["signedOutPackage"]
    gms_core_installed = "app.revanced.android.gms" in device.shell("pm list packages app.revanced.android.gms")

    builds = {}
    if not args.reuse:
        print(f"Patching {Path(args.apk).name} with {patches_file()}")
    for package, name in ((signed_in, "MFP Morphe"), (signed_out, "MFP Test")):
        if package == signed_out and args.skip_signed_out:
            continue
        if args.reuse:
            builds[package] = OUTPUT_DIR / f"{package}.apk"
            continue
        applied, failed, ok = patch(config, args.apk, package, name, OUTPUT_DIR / f"{package}.apk")
        results.run(f"patch {package}", expect, ok and not failed,
                    "Patching failed: " + "; ".join(failed or ["no APK written"]))
        builds[package] = OUTPUT_DIR / f"{package}.apk"
        if package == signed_in:
            print(f"  Applied {len(applied)} patches: {', '.join(applied)}")

    for package, apk in builds.items():
        if apk.exists():
            device.adb("install", "-r", "-d", str(apk), timeout=300)

    device.adb("logcat", "-c", check=False)
    device.adb("logcat", "-b", "crash", "-c", check=False)

    print("Signed in checks")
    results.run("signed in", check_signed_in, device, signed_in)
    if not results.failed():
        results.run("tab bar", check_tab_bar, device, signed_in)
        results.run("Morphe settings", check_morphe_settings, device, signed_in)
        results.run("restart prompt", check_restart_prompt, device, signed_in)
        results.run("Customize Today tab", check_customize_today, device, signed_in)
        results.run("Classic dashboard", check_classic_dashboard, device, signed_in)
        results.run("Classic diary", check_classic_diary, device, signed_in)
        results.run("Classic diary, move entry", check_classic_diary_move, device, signed_in)
        results.run("Classic diary, delete exercise", check_classic_diary_exercise_delete, device, signed_in)
        results.run("Goals screen and custom weekly goal", check_goals_screen, device, signed_in)
        results.run("Over 9000 alert", check_over_9000, device, signed_in)
        results.run("Logging settings", check_logging_settings, device, signed_in)
        results.run("Quick log, double tap", check_quick_log_double_tap, device, signed_in)
        results.run("Quick log, undo", check_quick_log_undo, device, signed_in)
        results.run("Premium nutrient cards", check_nutrient_cards_locked, device, signed_in)
        results.run("Complete Diary sheet", check_complete_diary, device, signed_in)

    if not args.skip_signed_out:
        print("Signed out checks")
        results.run("login screen", check_login_screen, device, signed_out, gms_core_installed)
        results.run("sign up screen", check_sign_up_screen, device, signed_out, gms_core_installed)

    results.run("no crashes or Morphe errors", check_logs, device, [signed_in, signed_out])

    failed = results.failed()
    print(f"\n{len(results.rows) - len(failed)} passed, {len(failed)} failed")
    for name, _, message in failed:
        print(f"  FAIL {name}: {message.splitlines()[0] if message else ''}")
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
