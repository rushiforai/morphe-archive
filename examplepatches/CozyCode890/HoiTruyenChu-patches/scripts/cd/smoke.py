"""CD step "smoke": installs a patched APK on an Android emulator and checks it like a person would.

    python scripts/cd/smoke.py --apk build/cd/apk/itruyenchu-3.0.0-test.apk [--serial emulator-5554]
                               [--only startup,settings,reader,titles]

Scenarios (each starts the app again; a failed one does not stop the others):
  startup   every injected script logs "[HTC-...] ready", no crash, no "modules not found";
  settings  account tab -> "Cài đặt HoiTruyenChu" opens; a switch keeps its new value after the app
            restarts (then it is switched back);
  reader    open a book, play: the voice reads (HTC-TtsFix "line spoken"), tapping another line jumps
            there ([HTC-TapSeek]), a new speed is applied while reading (HTC-TtsFix "speed changed");
  titles    the chapter list of that book shows real chapter titles, not "Vô Đề Mục".
Output in build/cd/smoke/<app version>/: logcat.txt, a screenshot per step, the UI dump of a failure.
Needs the Android SDK's adb (ANDROID_ADB_SERVER_PORT is respected) and a booted device; the device
needs internet (the app loads its books from its servers).
"""
import argparse
import os
import re
import struct
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import BUILD, JAVA_DIR, ROOT, Step, run, sdk_tool  # noqa: E402

PKG = "com.ngoctieucac.itruyenchu"
# Texts of the app and of the patches the scenarios look for (update them when the wording changes).
T_TAB_ACCOUNT = "Tài khoản"
T_TAB_LIBRARY = "Tủ truyện"
T_SETTINGS_ROW = "Cài đặt HoiTruyenChu"
T_SETTINGS_SWITCH = "Dính vào mốc khi kéo"  # harmless switch used for the persistence check
T_READER_LIST = "D.S Chương"  # chapter list button of the reader
T_READER_AUDIO = "Audio"  # opens the voice bar
READ_GREEN = (16, 185, 129)  # the book page's "Đọc truyện" button
# Sample book whose chapter list file only says "Chương N" (4,780 chapters): the app alone shows
# "Vô Đề Mục" for every chapter. Found by the app's search, ASCII words are enough.
TITLES_QUERY = "truong sinh vo dao"
T_NO_TITLE = "Vô Đề Mục"
BAD_LOG = [r"modules not found", r"could not load", r"init failed", r"\bno __r\b", r"loader not found",
           r"SyntaxError", r"ReferenceError", r"TypeError: .*__htc"]


class Node:
    """A node of a uiautomator dump: its attributes and bounds (x1, y1, x2, y2)."""

    def __init__(self, attrs, box):
        self.attrs, self.box = attrs, box

    def get(self, key, default=None):
        return self.attrs.get(key, default)


class Device:
    def __init__(self, serial, out_dir):
        self.adb = sdk_tool(os.path.join("platform-tools", "adb"), "adb")
        if not self.adb:
            raise RuntimeError("adb not found (Android SDK platform-tools)")
        self.serial, self.out = serial, out_dir
        self.size = (1080, 2400)
        self.shots = 0

    def sh(self, *args, timeout=60):
        return run([self.adb, "-s", self.serial] + list(args), timeout=timeout)

    def shell(self, cmd, timeout=60):
        return self.sh("shell", cmd, timeout=timeout)

    def screen_size(self):
        _, out = self.shell("wm size")
        m = re.findall(r"(\d+)x(\d+)", out)
        if m:
            self.size = tuple(map(int, m[-1]))
        return self.size

    # ---- app ----
    def install(self, apk):
        code, out = self.sh("install", "-r", "-g", apk, timeout=600)
        if re.search(r"INSTALL_FAILED_(UPDATE_INCOMPATIBLE|VERSION_DOWNGRADE)|signatures do not match", out):
            # Another signature or a newer app version on the test device: start from a clean install.
            self.sh("uninstall", PKG, timeout=120)
            code, out = self.sh("install", "-r", "-g", apk, timeout=600)
        return code == 0 and "Success" in out, out.strip()[-400:]

    def start(self):
        self.shell(f"am force-stop {PKG}")
        self.sh("logcat", "-c")
        self.shell(f"monkey -p {PKG} -c android.intent.category.LAUNCHER 1")

    def pid(self):
        _, out = self.shell(f"pidof {PKG}")
        return out.strip()

    def logcat(self):
        _, out = self.sh("logcat", "-d", "-v", "threadtime", timeout=60)
        return out

    def log_lines(self):
        """Number of logcat lines now (wait_log(..., since=) then only looks at newer lines)."""
        return len(self.logcat().splitlines())

    def find_color(self, rgb, region, tol=24, step=4, min_points=40):
        """Centre of the pixels of a colour in region (x1, y1, x2, y2) of the screen, or None.
        For screens uiautomator cannot dump (never idle). Uses the raw screencap (RGBA after a header)."""
        try:
            b = subprocess.run([self.adb, "-s", self.serial, "exec-out", "screencap"],
                               stdout=subprocess.PIPE, timeout=60).stdout
            w, h = struct.unpack("<II", b[:8])
            off = len(b) - w * h * 4
        except Exception:
            return None
        if off < 12:
            return None
        x1, y1, x2, y2 = region
        xs, ys = [], []
        for y in range(max(0, y1), min(y2, h), step):
            row = off + y * w * 4
            for x in range(max(0, x1), min(x2, w), step):
                i = row + x * 4
                if abs(b[i] - rgb[0]) <= tol and abs(b[i + 1] - rgb[1]) <= tol and abs(b[i + 2] - rgb[2]) <= tol:
                    xs.append(x)
                    ys.append(y)
        if len(xs) < min_points:
            return None
        return (min(xs) + max(xs)) // 2, (min(ys) + max(ys)) // 2

    def wait_log(self, pattern, timeout=60, since=0):
        """Waits for a logcat line matching pattern. @return the line, or None."""
        rx = re.compile(pattern)
        end = time.time() + timeout
        while time.time() < end:
            for line in self.logcat().splitlines()[since:]:
                if rx.search(line):
                    return line
            time.sleep(2)
        return None

    # ---- UI ----
    def dump(self):
        for _ in range(3):
            self.shell("rm -f /sdcard/cd-ui.xml")
            self.shell("uiautomator dump /sdcard/cd-ui.xml", timeout=60)
            code, xml = self.sh("exec-out", "cat /sdcard/cd-ui.xml")
            if code == 0 and xml.lstrip().startswith("<?xml"):
                try:
                    return ET.fromstring(xml[xml.index("<?xml"):].encode("utf-8"))
                except ET.ParseError:
                    pass
            time.sleep(1)
        return None

    def nodes(self, root=None):
        root = root if root is not None else self.dump()
        if root is None:
            return []
        out = []
        for n in root.iter("node"):
            b = re.findall(r"\d+", n.get("bounds", ""))
            if len(b) == 4:
                out.append(Node(dict(n.attrib), tuple(map(int, b))))
        return out

    def find(self, pattern, root=None, attr=("text", "content-desc")):
        rx = re.compile(pattern)
        return [n for n in self.nodes(root) if any(rx.search(n.get(a, "") or "") for a in attr)]

    def tap_node(self, node):
        x1, y1, x2, y2 = node.box
        self.tap((x1 + x2) // 2, (y1 + y2) // 2)

    def tap(self, x, y):
        self.shell(f"input tap {x} {y}")

    def swipe_up(self, frac=0.45):
        """Scrolls the content down (finger moves up). Slow, so lists do not fling past the target."""
        w, h = self.size
        self.shell(f"input swipe {w // 2} {int(h * 0.75)} {w // 2} {int(h * (0.75 - frac))} 900")

    def swipe_down(self, frac=0.3):
        w, h = self.size
        self.shell(f"input swipe {w // 2} {int(h * 0.35)} {w // 2} {int(h * (0.35 + frac))} 900")

    def back(self):
        self.shell("input keyevent 4")

    def dismiss_system_dialog(self, nodes):
        """Taps away a system dialog over the app (e.g. "Viewing full screen - Got it" the first time
        an app goes full screen on a new device). @return True if one was dismissed."""
        for n in nodes:
            if n.get("package", "").startswith("com.android.systemui") or n.get("package") == "android":
                if re.match(r"^(Got it|OK|Allow|Đã hiểu|Cho phép)$", n.get("text") or "", re.I):
                    self.tap_node(n)
                    time.sleep(1)
                    return True
        return False

    def wait_text(self, pattern, timeout=30, scroll=False):
        """Waits until a node matches pattern (scrolling down if asked). @return the node or None."""
        rx = re.compile(pattern)
        end = time.time() + timeout
        while time.time() < end:
            nodes = self.nodes()
            if self.dismiss_system_dialog(nodes):
                continue
            found = [n for n in nodes if rx.search(n.get("text") or "") or rx.search(n.get("content-desc") or "")]
            if found:
                return found[0]
            if scroll:
                self.swipe_up()
            time.sleep(1.5)
        return None

    def tap_text(self, pattern, timeout=30, scroll=False):
        node = self.wait_text(pattern, timeout, scroll)
        if node is not None:
            self.tap_node(node)
        return node

    def shot(self, name):
        self.shots += 1
        path = os.path.join(self.out, f"{self.shots:02d}-{name}.png")
        try:
            p = subprocess.run([self.adb, "-s", self.serial, "exec-out", "screencap", "-p"],
                               stdout=subprocess.PIPE, timeout=60)
            with open(path, "wb") as f:
                f.write(p.stdout)
        except Exception:
            pass
        return path

    def save_ui(self, name):
        root = self.dump()
        if root is not None:
            with open(os.path.join(self.out, f"ui-{name}.txt"), "w", encoding="utf-8") as f:
                for n in self.nodes(root):
                    label = n.get("text") or n.get("content-desc")
                    if label:
                        f.write(f"{label} {n.get('bounds')}\n")


def expected_tags(app_code):
    """[HTC-...] tags of the scripts in the Java sources; Titles needs app 3.0.0 (getDataFromS3)."""
    tags = set()
    for base, _, files in os.walk(JAVA_DIR):
        for f in files:
            if f.endswith(".java"):
                src = open(os.path.join(base, f), encoding="utf-8").read()
                if 'static final String SCRIPT = ""' in src:
                    tags.update(re.findall(r"TAG = '\[(HTC-[\w-]+)\] '", src))
    if app_code < 11:
        tags.discard("HTC-Titles")
    return sorted(tags)


def app_version(apk):
    aapt = sdk_tool("aapt2", "aapt")
    _, out = run([aapt, "dump", "badging", apk]) if aapt else (1, "")
    m = re.search(r"versionCode='(\d+)' versionName='([^']+)'", out)
    return (int(m.group(1)), m.group(2)) if m else (11, "unknown")


# ---------------------------------------------------------------------------------------------
# Scenarios


def scenario_startup(dev, step, code):
    dev.start()
    tags = expected_tags(code)
    end, seen, log = time.time() + 150, set(), ""
    while time.time() < end and len(seen) < len(tags):
        log = dev.logcat()
        seen = {t for t in tags if re.search(r"\[" + re.escape(t) + r"\] ready", log)}
        time.sleep(3)
    missing = [t for t in tags if t not in seen]
    step.check(not missing, "startup: every script ready",
               f"{len(seen)}/{len(tags)}: " + ", ".join(sorted(seen)) + ("" if not missing else
               "; missing: " + ", ".join(missing)))
    time.sleep(5)
    log = dev.logcat()
    with open(os.path.join(dev.out, "logcat-startup.txt"), "w", encoding="utf-8") as f:
        f.write(log)
    bad = [l for l in log.splitlines() if "HTC" in l and any(re.search(p, l) for p in BAD_LOG)]
    step.check(not bad, "startup: no script error in the log", "\n".join(bad[:8]))
    crash = [l for l in log.splitlines() if "FATAL EXCEPTION" in l or (" E AndroidRuntime" in l and PKG in l)]
    step.check(not crash and bool(dev.pid()), "startup: app running, no crash", "\n".join(crash[:8]))
    dev.shot("startup")
    return not missing


def open_settings(dev):
    if not dev.tap_text("^" + T_TAB_ACCOUNT + "$", 30):
        return False
    time.sleep(2)
    row = dev.tap_text("^" + T_SETTINGS_ROW + "$", 20, scroll=True)
    if row is None:
        return False
    return dev.wait_text(T_SETTINGS_SWITCH, 20, scroll=True) is not None


def switch_state(dev, label):
    """checked value of the Switch on the row of label (the Switch is the row's checkable node).
    The row may have scrolled out of view (a list still moving after a swipe): look again, scrolling
    back and forth."""
    for attempt in range(7):
        time.sleep(1)
        nodes = dev.nodes()
        target = next((n for n in nodes if (n.get("text") or "") == label), None)
        if target is not None:
            # The row's switch: the checkable node whose vertical span overlaps the label's.
            y = (target.box[1] + target.box[3]) // 2
            switches = [n for n in nodes if n.get("checkable") == "true" and n.box[1] - 80 <= y <= n.box[3] + 80]
            if switches:
                return switches[0].get("checked") == "true", switches[0]
        if attempt in (1, 2):
            dev.swipe_down()
        elif attempt >= 3:
            dev.swipe_up(0.3)
    return None, None


def scenario_settings(dev, step):
    dev.start()
    time.sleep(8)
    if not step.check(open_settings(dev), "settings: screen opens from the account tab",
                      f"'{T_TAB_ACCOUNT}' -> '{T_SETTINGS_ROW}' -> '{T_SETTINGS_SWITCH}'"):
        dev.save_ui("settings")
        dev.shot("settings-missing")
        return
    dev.shot("settings")
    before, node = switch_state(dev, T_SETTINGS_SWITCH)
    if not step.check(before is not None, "settings: switch found", T_SETTINGS_SWITCH):
        dev.save_ui("settings-switch")
        return
    dev.tap_node(node)
    time.sleep(1.5)
    after, node = switch_state(dev, T_SETTINGS_SWITCH)
    step.check(after == (not before), "settings: switch changes", f"{before} -> {after}")
    dev.start()
    time.sleep(8)
    reopened = open_settings(dev)
    kept, node = switch_state(dev, T_SETTINGS_SWITCH) if reopened else (None, None)
    step.check(reopened and kept == (not before), "settings: value kept after restarting the app",
               f"after restart: {kept}")
    if node is not None and kept != before:
        dev.tap_node(node)  # back to the original value
        time.sleep(1)
    dev.shot("settings-restored")


def open_book(dev, query=None):
    """Explore tab -> a book -> its reader. With query: search (ASCII words) and take the first
    result; otherwise the first book of the first list. @return the book label, or None."""
    dev.start()
    if dev.wait_text(r"^Ch\. \d+", 40) is None:
        return None
    if query:
        w, h = dev.size
        dev.tap(int(w * 0.81), int(h * 0.088))  # search icon of the header
        field = None
        end = time.time() + 15
        while field is None and time.time() < end:
            field = next(iter(n for n in dev.nodes() if n.get("class") == "android.widget.EditText"), None)
            time.sleep(1)
        if field is None:
            return None
        dev.tap_node(field)
        time.sleep(1)
        dev.shell("input text " + query.replace(" ", "%s"))
        dev.shell("input keyevent 66")
        book = dev.wait_text(r"^\[.+\].*, \d+ chương", 30)
    else:
        book = next(iter(n for n in dev.find(r"^Ch\. \d+, ") if n.box[1] > 300), None)
    if book is None:
        return None
    label = book.get("content-desc") or book.get("text")
    dev.tap_node(book)
    # The book page never gets idle for uiautomator (animated background): find its green "Đọc
    # truyện" button on the screen itself.
    w, h = dev.size
    end, button = time.time() + 30, None
    while button is None and time.time() < end:
        time.sleep(2)
        button = dev.find_color(READ_GREEN, (int(w * 0.33), int(h * 0.1), w, int(h * 0.45)))
    if button is None:
        return None
    dev.shot("book")
    since = dev.log_lines()
    dev.tap(*button)
    if dev.wait_log(r"\[HTC-TapSeek\] reader (lines )?hooked", 40, since) is None and \
            dev.wait_text("^" + T_READER_LIST + "$", 10) is None:
        return None
    dev.wait_text("^" + T_READER_AUDIO + "$", 20)
    return label


def voice_bar_buttons(dev):
    """Clickable nodes of the voice bar (bottom of the reader), left to right."""
    w, h = dev.size
    nodes = [n for n in dev.nodes() if n.get("clickable") == "true" and n.box[1] > h * 0.85
             and n.box[3] - n.box[1] < h * 0.1]
    return sorted(nodes, key=lambda n: n.box[0])


def play_button(dev):
    """The biggest round button of the voice bar (play / pause)."""
    buttons = [n for n in voice_bar_buttons(dev) if not re.search(r"\dx$", n.get("text") or "")]
    return max(buttons, key=lambda n: (n.box[2] - n.box[0]) * (n.box[3] - n.box[1]), default=None)


def scenario_reader(dev, step):
    label = open_book(dev)
    if not step.check(label is not None, "reader: a book opens in the reader", label or "home -> book -> reader failed"):
        dev.save_ui("reader-open")
        dev.shot("reader-open")
        return
    dev.shot("reader")
    button, taps = None, 0
    for taps in range(1, 4):  # the reader may ignore a tap while it is still loading the chapter
        dev.tap_text("^" + T_READER_AUDIO + "$", 10)
        end = time.time() + 8
        while button is None and time.time() < end:
            time.sleep(1.5)
            button = play_button(dev)
        if button is not None:
            break
    if not step.check(button is not None, "reader: voice bar with a play button", f"Audio -> voice bar ({taps} tap(s))"):
        dev.save_ui("voice-bar")
        return
    since = dev.log_lines()
    dev.tap_node(button)
    spoken = dev.wait_log(r"HTC-TtsFix.*(the engine reports the word being spoken|speaking from character)", 45, since)
    step.check(spoken is not None, "reader: the voice reads (TTS)",
               (spoken or "no word progress from the TTS engine (HTC-TtsFix)")[-120:])
    dev.shot("playing")
    time.sleep(3)

    # Tap-to-seek: tap lines until one that is not the line being read.
    w, h = dev.size
    jumped, tried = None, []
    for frac in (0.5, 0.65, 0.4, 0.75):
        since = dev.log_lines()
        dev.shell(f"input swipe {w // 2} {int(h * frac)} {w // 2} {int(h * frac)} 300")  # a 300 ms tap
        line = dev.wait_log(r"\[HTC-TapSeek\] (jump to line|line \d+ ignored|line \d+ is the current|"
                            r"line \d+ marked|stopped, line|tap on line)", 8, since)
        tried.append((line or "nothing").split("] ")[-1][:40])
        if line and "jump to line" in line:
            jumped = line
            break
        time.sleep(1)
    step.check(jumped is not None, "reader: tapping another line jumps there",
               jumped.split("] ")[-1] if jumped else "taps: " + "; ".join(tried))
    if jumped:
        again = dev.wait_log(r"HTC-TtsFix.*(speaking from character|line starts at|next start)", 15, since)
        step.check(again is not None, "reader: reading goes on from the tapped line", (again or "")[-100:])
    dev.shot("tapped")

    # Speed change while reading (to a quick choice other than the current speed), then back.
    since = dev.log_lines()
    speed = dev.tap_text(r"^\d\.\d{2}x$", 10)
    m = re.search(r"(\d\.\d{2})x", (speed.get("text") or "") + " " + (speed.get("content-desc") or "")) \
        if speed is not None else None
    current = float(m.group(1)) if m else 1.0
    target = "1.25" if abs(current - 1.25) > 0.01 else "0.75"
    chip = dev.tap_text("^" + re.escape(target) + "$", 10) if speed is not None else None
    applied = dev.wait_log(r"HTC-TtsFix.*speed changed to " + re.escape(target), 15, since) if chip else None
    step.check(applied is not None, "reader: new speed applied while reading",
               (applied or ("speed menu not found" if chip is None else f"no 'speed changed to {target}'"))[-100:])
    dev.shot("speed")
    if chip is not None:
        back_to = f"{current:.2f}".rstrip("0")
        back_to += "0" if back_to.endswith(".") else ""
        if not dev.tap_text("^" + re.escape(back_to) + "$", 5):  # e.g. "1.0", "1.25"
            dev.tap_text(r"^1\.0$", 5)
        time.sleep(1)
        dev.back()
        time.sleep(1)
    button = play_button(dev)
    if button is not None:
        dev.tap_node(button)  # pause


def scenario_titles(dev, step):
    label = open_book(dev, TITLES_QUERY)
    if not step.check(label is not None, "titles: sample book opens", label or f"search '{TITLES_QUERY}' failed"):
        dev.save_ui("titles-open")
        dev.shot("titles-open")
        return
    since = dev.log_lines()
    dev.tap_text("^" + T_READER_LIST + "$", 10)
    time.sleep(5)
    rows = [n for n in dev.find(r"^\d+, ") if n.get("clickable") == "true"]
    # A row is "N, <title>"; without the patch this book's titles are "Chương N" (reader list) or
    # "Vô Đề Mục" (book page).
    no_title = [n for n in rows if re.match(r"^\d+, (Chương \d+\s*|" + T_NO_TITLE + r")$",
                                            n.get("content-desc") or n.get("text") or "")]
    log = dev.wait_log(r"HTC-Titles.*: \d+ (real|new) titles", 30, since)
    dev.shot("chapters")
    dev.save_ui("chapters")
    step.check(len(rows) >= 5, "titles: chapter list shown", f"{len(rows)} rows")
    step.check(len(rows) >= 5 and len(no_title) <= len(rows) // 5, "titles: real chapter titles, not 'Vô Đề Mục'",
               f"{len(no_title)}/{len(rows)} rows without a title; e.g. "
               + "; ".join((n.get("content-desc") or "")[:40] for n in rows[:3]))
    step.check(log is not None and not re.search(r": 0 real titles", log), "titles: patch filled the list",
               (log or "no 'real titles' line from HTC-Titles").split(": ", 1)[-1][-100:])
    dev.back()


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--apk", required=True)
    ap.add_argument("--serial", default=os.environ.get("ANDROID_SERIAL", "emulator-5554"))
    ap.add_argument("--only", default="startup,settings,reader,titles")
    args = ap.parse_args()
    code, ver = app_version(args.apk)
    out = os.path.join(BUILD, "smoke", ver)
    os.makedirs(out, exist_ok=True)
    for f in os.listdir(out):
        os.remove(os.path.join(out, f))
    step = Step(f"smoke-{ver}", f"Emulator smoke test (app {ver})")
    dev = Device(args.serial, out)
    _, state = dev.sh("get-state", timeout=30)
    if not step.check(state.strip() == "device", "device ready", f"{args.serial}: {state.strip()}"):
        step.finish()
    dev.screen_size()
    # A new device shows "Viewing full screen - Got it" over the app the first time it goes full screen.
    dev.shell("settings put secure immersive_mode_confirmations confirmed")
    ok, detail = dev.install(args.apk)
    if not step.check(ok, "install the patched APK", detail.splitlines()[-1] if detail else ""):
        step.finish()
    only = args.only.split(",")
    scenarios = [("startup", lambda: scenario_startup(dev, step, code)),
                 ("settings", lambda: scenario_settings(dev, step)),
                 ("reader", lambda: scenario_reader(dev, step)),
                 ("titles", lambda: scenario_titles(dev, step))]
    for name, fn in scenarios:
        if name not in only:
            continue
        try:
            fn()
        except Exception as e:  # a broken scenario is a failure, the next one still runs
            step.fail(f"{name}: scenario crashed", repr(e))
            dev.save_ui(name + "-crash")
    with open(os.path.join(out, "logcat.txt"), "w", encoding="utf-8") as f:
        f.write(dev.logcat())
    dev.shell(f"am force-stop {PKG}")
    step.finish({"app": ver, "artifacts": os.path.relpath(out, ROOT).replace(os.sep, "/")})


if __name__ == "__main__":
    main()
