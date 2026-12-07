"""Gate G13, the tour: opens Twitch's real screens one after another, the way a viewer would, and checks each.

The other app gates open the start screen only; the viewer's first ten minutes go much further (2026-11-30: five
problems found by hand on screens past it). The tour opens Home, Browse, search, a category, a live stream
(portrait, with the player's controls, with chat scrolled back, landscape full screen), a channel's pages, a video
and a clip, Activity, the profile tab, Twitch's settings and every page of ViolaTV's settings; then on the stream it
turns the screen, changes the screen's size (a Fold's inner screen and an ordinary phone), goes to picture in picture
and back, to the background and back, and records taps on the player. It does it in English, then again in Japanese.

On each screen it checks (gates/tour_check.py):
  * the app is alive, and the log has no crash, ANR, or ViolaTV feature that failed (self-repair stopping one
    counts as a failure);
  * nothing a hiding feature that is on should hide is on screen (gates/tour_hidden.json, keyed by the registry's
    feature ids; the features' states are read from ViolaTV's settings pages, which the tour opens first);
  * ViolaTV's views are inside the screen, not zero sized, not on top of each other, big enough to tap, named for a
    screen reader (a button with a text or description of its own or inside it), and no
    text is cut short (ViolaTV's, any number, any text clipped without an ellipsis); the video fills the view it
    plays in. This needs Android's view server for each view's real class, place and text, which only an emulator
    (ro.debuggable) has: on a phone it is skipped and the results say so. Whether Android cut a text is read
    from the screenshot (the ellipsis's three dots), as nothing outside the app tells it;
  * with Nocturne on, no part of Twitch's screens is painted in Twitch's own purple (a colour Nocturne left out),
    the pictures and the video aside (from the screenshot and the views, so on the emulator only);
  * after a tap on the player, no dark bar shows for a moment (frames of a screen recording).
Every screen leaves a screenshot, and a contact sheet of them all is drawn for a person to look over.

The current app has known problems; they are listed in gates/tour_known.txt, one finding per line. The tour fails
on a problem that is not listed, and on a listed one that no longer shows on a screen the tour visited (so the list
is cleaned as problems are fixed). A line that ends in "(sometimes)" needs what a stream happens to show (a gift
leaderboard, an uptime over an hour) and is not required to show every run.

Nothing a person could see is done: the tour never posts, follows, subscribes, buys, gifts, redeems, or saves
Twitch's settings (ViolaTV's own settings are written only on a rooted emulator, before the app starts). Each step
in STEPS is marked safe, and a step that is not cannot run; every tap goes through Device.tap, which refuses a
target whose text or description reads like one of those actions.

usage:
  python -I gates/tour.py <serial> <patched.apk> <out-dir>                  (installs it fresh: the gates' emulator)
  python -I gates/tour.py <serial> --package <pkg> <out-dir> [--signed-in]  (an installed app, data kept)
  options: --known <file> (default gates/tour_known.txt), --long (every screen in both languages, more taps),
           --no-profile (keep the app's settings instead of writing the tour's), --languages en,ja

On the signed-in test phone (the operator runs it; the phone's slot is "phone" in gates/slot.py):
  python -I gates/tour.py <phone serial> --package tv.twitch.android.app.sabopura build/gates/tour-phone --signed-in
The phone has no root: the tour keeps the clone's settings and reads them from ViolaTV's settings pages, and the
layout checks are skipped (no view server). --signed-in adds Following, the own profile, Activity, the chat's
message box (opened, nothing typed) and the Bits and channel points menus (opened, nothing picked).
"""
import argparse
import dataclasses
import json
import os
import pathlib
import re
import socket
import subprocess
import sys
import time
import zipfile

GATES = pathlib.Path(__file__).resolve().parent
ROOT = GATES.parent
sys.path.insert(0, str(GATES))
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)
import pairwise  # noqa: E402
import tour_check as check  # noqa: E402

SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
ADB = str(SDK / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb"))
AAPT2 = SDK / "build-tools" / "37.0.0" / ("aapt2.exe" if os.name == "nt" else "aapt2")
REGISTRY = ROOT / "registry" / "src" / "main" / "kotlin" / "io" / "github" / "sabopura" / "violatv" / "registry" / "Registry.kt"
TABLE = GATES / "tour_hidden.json"
KNOWN = GATES / "tour_known.txt"
SETTINGS_ENTRY = "io.github.sabopura.violatv.ui.SettingsEntry"
# The Nocturne look: while it is on, Twitch's screens are checked for its purple left over (check.purple_problems).
NOCTURNE = "interface.nocturne"
EXTRA = "io.github.sabopura.violatv."
# ViolaTV's settings pages, by Group's order in Model.kt; the two patch-only groups have no page.
# Group.SIGNED_OUT (its last) only names a patch: the top page doesn't list it and it has no rows (Q8-4).
GROUPS = ["core", "ads", "privacy", "player", "chat", "emotes", "danmaku", "rewards", "home", "appearance"]
SCREENS = ["health", "log", "destinations", "notifications", "starts"]
# What a tap must never press: anything a person could see, or that costs money (Device.tap refuses it).
DANGER = re.compile(r"follow|subscri|gift|buy|purchase|send|redeem|cheer|claim|report|block|\bban\b|donat|vote|predict|"
                    r"フォロー|サブスク|贈|購入|送信|引き換え|応援|受け取|報告|ブロック|投票|予想", re.I)
# Labels that read like an action but only open something: Home's tab of followed channels (opening it doesn't
# follow), and the chat's empty message box, whose hint is shown as its text (opening it sends nothing; nothing is typed).
SAFE_LABELS = {"Following", "フォロー中", "Send a message", "メッセージを送信", "Send chat", "チャットを送信"}
FOLD = ("1968x2184", "374")  # a Fold's inner screen
PHONE = ("1080x2340", "420")  # an ordinary phone
SETTLE = 3
# How long to wait before the views of a view read off the screen are read again, and how many times.
OFFSCREEN_WAIT = 3
OFFSCREEN_READS = 3
PLAYER = ("player_background", "player_wrapper")  # a stream's player, a video's (Browse's cards have a player_pane too)


@dataclasses.dataclass(frozen=True)
class Step:
    """One stop of the tour. [safe] has no default: a step must be marked safe to run (Tour.run refuses one that is
    not). [when]: always, signed-in, signed-out or long (only with --long)."""
    name: str
    run: object
    safe: bool
    when: str = "always"


class Refused(Exception):
    pass


class Device:
    def __init__(self, serial, package):
        self.serial, self.package = serial, package
        self.port = None
        self.density = 420

    def adb(self, *args, binary=False, timeout=120):
        env = dict(os.environ, MSYS_NO_PATHCONV="1")
        result = subprocess.run([ADB, "-s", self.serial, *map(str, args)], capture_output=True, timeout=timeout, env=env)
        return result.stdout if binary else result.stdout.decode("utf-8", "replace")

    def shell(self, *args, timeout=120):
        return self.adb("shell", *args, timeout=timeout)

    def rooted(self):
        return self.shell("id", "-u").strip() == "0"

    def nodes(self, tries=1):
        """uiautomator's dump of the screen. It waits for the screen to be still, which a stream with its chat
        flowing may never be: the device ends it after 12 seconds, and ([], "") tells the caller to read the views."""
        for _ in range(tries):
            self.shell("rm", "-f", "/sdcard/violatv-tour.xml")
            if "dumped" in self.shell("timeout", "12", "uiautomator", "dump", "/sdcard/violatv-tour.xml", timeout=60):
                raw = self.adb("shell", "cat", "/sdcard/violatv-tour.xml", binary=True).decode("utf-8", "replace")
                return raw, check.ui_nodes(raw)
            time.sleep(2)
        return "", []

    def width(self):
        """The screen's width as it is turned now, in pixels."""
        match = re.search(r"cur=(\d+)x(\d+)", self.shell("dumpsys", "window", "displays"))
        return int(match.group(1)) if match else 1080

    def focus(self):
        line = next((l for l in self.shell("dumpsys", "window").splitlines() if "mCurrentFocus" in l), "")
        match = re.search(r"Window\{([0-9a-f]+) u\d+ ([^}]*)\}", line)
        return (match.group(1), match.group(2)) if match else (None, line.strip())

    def view_server(self):
        """Starts Android's view server and forwards a free port to it; False where the system refuses
        (a phone: it needs ro.debuggable)."""
        if self.port:
            return True
        if self.shell("getprop", "ro.debuggable").strip() != "1":
            return False
        self.shell("service", "call", "window", "1", "i32", "4939")
        port = self.adb("forward", "tcp:0", "tcp:4939").strip()
        if not port.isdigit():
            return False
        self.port = int(port)
        return "DONE" in self.view_command("LIST")

    def view_command(self, command, limit=30):
        """The view server's answer, read until its "DONE." line. The server sometimes keeps the connection open
        without that line: once data has come, two quiet seconds end the read with what came."""
        data = b""
        try:
            with socket.create_connection(("127.0.0.1", self.port), timeout=limit) as s:
                s.sendall((command + "\n").encode())
                while not data.rstrip().endswith(b"DONE."):
                    chunk = s.recv(1 << 20)
                    if not chunk:
                        break
                    data += chunk
                    s.settimeout(2)
        except OSError:
            pass
        return data.decode("utf-8", "replace")

    def screenshot(self, path):
        path.write_bytes(self.adb("exec-out", "screencap", "-p", binary=True))

    def tap(self, node, why=""):
        """Taps a node's middle, unless its text or description reads like an action a person could see."""
        for label in (node.get("text", ""), node.get("desc", "")):
            if label.strip() and label.strip() not in SAFE_LABELS and DANGER.search(label):
                raise Refused(f"refused to tap {label!r} ({why})")
        left, top, right, bottom = node["bounds"]
        self.shell("input", "tap", (left + right) // 2, (top + bottom) // 2)

    def key(self, name):
        self.shell("input", "keyevent", name)

    def start(self, *args):
        return self.shell("am", "start", *args)

    def launch(self, clear=True):
        launcher = self.shell("cmd", "package", "resolve-activity", "--brief", "-a", "android.intent.action.MAIN",
                              "-c", "android.intent.category.LAUNCHER", self.package).strip().splitlines()[-1]
        extra = ["--activity-clear-task"] if clear else []
        self.start(*extra, "-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", "-n", launcher)

    def alive(self):
        return bool(self.shell("pidof", self.package).strip())


def find(nodes, ids=(), texts=(), below=0):
    for node in nodes:
        if node["bounds"][1] < below or check.area(node["bounds"]) == 0:
            continue
        if (node["id"] and node["id"] in ids) or (node["text"] and node["text"] in texts) or (node["desc"] and node["desc"] in texts):
            return node
    return None


def welcome_sheet(nodes):
    """Whether a bottom sheet holding both Sign Up and Log In is open (Twitch's signed-out welcome), not the start
    screen, whose two buttons are not in a sheet."""
    sheet = next((n for n in nodes if n["id"] == "design_bottom_sheet"), None)
    if sheet is None:
        return False
    inside = {n["text"] for n in nodes if n["text"] and check.inside(n["bounds"], sheet["bounds"], 0)}
    return bool(inside & {"Sign Up", "登録"}) and bool(inside & {"Log In", "ログイン"})


def center(node):
    left, top, right, bottom = node["bounds"]
    return (left + right) // 2, (top + bottom) // 2


def any_language():
    """Lets this run print the screens' text, which is any language: the console's or a log file's code page may
    lack a character (a run sent to a file on this computer writes cp932)."""
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")


class Tour:
    def __init__(self, device, out, args):
        any_language()
        self.d, self.out, self.args = device, out, args
        self.shots = out / "shots"
        self.shots.mkdir(parents=True, exist_ok=True)
        self.results, self.skipped, self.problems = [], [], []
        self.ran = []
        self.language = "en"
        self.on, self.checked = set(), set()
        self.table = check.load_table(TABLE)
        self.views_available = device.view_server()
        self.strings = {}
        self.measure = None
        self.player = None

    # region Looking at a screen

    def look(self, screen, twitch=True, settle=SETTLE, scroll=False):
        """Checks the screen now open, as [screen] (with "@ja" in the Japanese pass). With [scroll], scrolls a
        long page down and checks each part, under the same name."""
        name = screen if self.language == "en" else f"{screen}@{self.language}"
        time.sleep(settle)
        log = self.d.adb("logcat", "-d")
        self.d.adb("logcat", "-c")
        (self.out / "logs").mkdir(exist_ok=True)
        (self.out / "logs" / f"{len(self.results) + 1:03d}-{name.replace('@', '-')}.log").write_text(log, encoding="utf-8")
        found = check.log_problems(log, name, self.d.package)
        if not self.d.alive():
            found.append(check.problem("dead", name, "app", "the app is not running"))
        seen_parts, part = set(), 0
        while True:
            index = len(self.results) + 1
            shot = self.shots / f"{index:03d}-{name.replace('@', '-')}{f'-{part}' if part else ''}.png"
            # The screenshot and the views first, back to back: uiautomator takes seconds, and the player's
            # controls fade in that time (the cut uptime was missed so, 2026-12-01).
            self.d.screenshot(shot)
            views = self.views(shot)
            raw, nodes = self.d.nodes()
            read = "uiautomator"
            if not nodes and views:
                nodes, read = check.view_nodes(views), "views"  # uiautomator couldn't: the views say what is shown
            if not nodes:
                found.append(check.problem("unread", name, "screen", "neither uiautomator nor the view server could read the screen"))
            (self.out / "ui").mkdir(exist_ok=True)
            (self.out / "ui" / f"{shot.stem}.xml").write_text(raw, encoding="utf-8")
            if twitch:
                found += check.hidden_problems(nodes, name, self.on, self.checked, self.table, self.strings)
            else:
                self.read_settings(nodes)
            if views:
                image = self.image(shot)
                found += self.settled(check.layout_problems(views, name, self.d.density, self.measure, nodes, image), name, shot, nodes)
                found += check.unlabeled_problems(views, name)
                found += check.video_problems(views, name, image)
                if twitch and NOCTURNE in self.on:
                    found += check.purple_problems(views, name, image, self.d.density)
            if screen == "stream.player_options":
                found += check.sheet_seam_problems(name, self.image(shot))
            if screen == "stream.after_chat_input" and nodes:
                found += check.clear_stage_missing_problem(nodes, views, name, self.on)
            self.results.append({"screen": name, "shot": str(shot.relative_to(self.out)), "nodes": len(nodes), "read": read})
            key = tuple((n["text"], n["bounds"]) for n in nodes if n["text"])
            if not scroll or key in seen_parts or part >= (8 if self.args.long or self.args.package else 0):
                break
            # One part of each page, unless --long or on an installed app (a phone), whose settings the tour keeps
            # and reads from these pages: every row of the hiding features' pages is needed then.
            seen_parts.add(key)
            part += 1
            self.d.shell("input", "swipe", 540, 1700, 540, 700, 400)
            time.sleep(1.5)
        found = check.dedupe(found)
        self.problems += found
        self.ran.append(name)
        print(f"  {name}: {len(found)} problem(s)" + "".join(f"\n    {check.signature(p)}  {p['detail']}" for p in found), flush=True)
        return nodes

    def settled(self, layout, name, shot, nodes):
        """[layout] with its offscreen views read again until they are in, or OFFSCREEN_READS times: after the screen's
        size changes, the views of the message bar's buttons read below the screen for some seconds while they are
        drawn in place (Q8-3: out at 5 seconds, in at 10, in place on both screenshots). One still out is a problem."""
        for read in range(1, OFFSCREEN_READS + 1):
            if not any(p["kind"] == "offscreen" for p in layout):
                break
            time.sleep(OFFSCREEN_WAIT)
            again = self.views(shot.with_name(f"{shot.stem}-again{read}{shot.suffix}"))
            if not again:
                break
            still = [p for p in check.layout_problems(again, name, self.d.density, self.measure, nodes) if p["kind"] == "offscreen"]
            layout = [p for p in layout if p["kind"] != "offscreen"] + still
        return layout

    def views(self, shot):
        """The focused window's views from the view server (none where there is no view server, or when the
        focus is not the app's: picture in picture, the launcher)."""
        if not self.views_available or self.measure is None:
            return []
        handle, title = self.d.focus()
        if not handle or self.d.package not in title:
            return []
        dump = self.d.view_command(f"DUMP {handle}")
        (self.out / "views").mkdir(exist_ok=True)
        (self.out / "views" / f"{shot.stem}.txt").write_text(dump, encoding="utf-8")
        return check.owned_window(check.parse_views(dump), "io.github.sabopura.violatv" in title)

    @staticmethod
    def image(shot):
        import cv2
        image = cv2.imread(str(shot))
        return None if image is None else cv2.cvtColor(image, cv2.COLOR_BGR2RGB)

    def read_settings(self, nodes):
        for key, value in check.features_on(nodes, self.titles).items():
            target = self.checked if key in self.check_keys else self.on
            (target.add if value else target.discard)(key)

    # endregion

    # region Moving around

    def ui(self):
        """What is on screen, for moving around: uiautomator's nodes, or the views' when it can't read the screen."""
        nodes = self.d.nodes()[1]
        if nodes or not self.views_available:
            return nodes
        handle, title = self.d.focus()
        if not handle or self.d.package not in title:
            return []
        return check.view_nodes(check.parse_views(self.d.view_command(f"DUMP {handle}")))

    def tap(self, ids=(), texts=(), why="", below=0, wait=2.5):
        node = find(self.ui(), ids, texts, below)
        if node is None:
            return None
        self.d.tap(node, why)
        time.sleep(wait)
        return node

    def dismiss_prompts(self):
        """Closes Twitch's one-time tips (they cover what the tour looks at); each choice is the "not now" one."""
        for _ in range(3):
            nodes = self.ui()
            if welcome_sheet(nodes):
                # "Welcome to Twitch" with Sign Up and Log In, over signed-out Home: Twitch's newer screens (downloaded
                # when "Keep Twitch's screens as installed" is off) show it on the first start and it hides the tabs
                # (G8's tour, 2026-12-01). Back closes it; nothing in it is pressed.
                self.d.key("KEYCODE_BACK")
                time.sleep(1.5)
                continue
            node = find(nodes, ids=("tooltip_close_button",), texts=("Not Now", "Not now", "今はしない", "後で", "Dismiss", "閉じる"))
            if node is None:
                return
            self.d.tap(node, "a one-time tip")
            time.sleep(1.5)

    def fresh(self, settle=9):
        """The app started anew from the launcher, on its first screen."""
        self.d.shell("am", "force-stop", self.d.package)
        self.d.launch()
        time.sleep(settle)
        self.dismiss_prompts()

    def to_live_channels(self):
        self.fresh()
        if not self.tap(ids=("viewer_bottom_nav_explore",), why="Browse"):
            return False
        return self.live_tab()

    def live_tab(self):
        """Browse's second tab, its live channels."""
        nodes = self.ui()
        tabs = [n for n in nodes if n["class"].endswith("LinearLayout") and n["desc"] and 200 < n["bounds"][1] < 500]
        if len(tabs) < 2:
            return False
        self.d.tap(tabs[1], "Browse's second tab, live channels")
        time.sleep(4)
        return True

    def open_stream(self):
        """The first live stream of Browse's live channels (whatever is at the top: no name is chosen or kept).
        Browse's list is opened anew unless it is on screen already."""
        for attempt in range(2):
            if (attempt or find(self.ui(), ids=("stream_thumbnail",)) is None) and not self.to_live_channels():
                continue
            if not self.tap(ids=("stream_thumbnail",), why="the first live stream", wait=4):
                continue
            for _ in range(5):  # the player comes up within some seconds, longer on a slow start
                self.dismiss_prompts()
                player = find(self.ui(), ids=PLAYER)
                if player is not None:
                    self.player = player["bounds"]
                    time.sleep(3)
                    return True
                time.sleep(2)
        self.player = None
        return False

    def show_controls(self):
        """Shows the player's controls and pauses, so they stay while the tour reads the screen: the second tap
        lands on the pause button, which sits in the middle (both taps in one command: the controls fade fast)."""
        player = find(self.ui(), ids=PLAYER)
        bounds = player["bounds"] if player else self.player  # uiautomator may not read a playing video's screen
        if bounds is None:
            return False
        x, y = (bounds[0] + bounds[2]) // 2, (bounds[1] + bounds[3]) // 2
        self.d.shell(f"input tap {x} {y}; sleep 0.7; input tap {x} {y}")
        time.sleep(1)
        return True

    def resume(self):
        """Plays again after show_controls paused: through the media session, which doesn't depend on where the
        controls are or whether they are still shown."""
        self.d.key("KEYCODE_MEDIA_PLAY")
        time.sleep(2)

    # endregion

    def run(self, steps):
        for step in steps:
            if step.safe is not True:
                raise SystemExit(f"step {step.name} is not marked safe; the tour runs only steps marked safe")
            if step.when == "signed-in" and not self.args.signed_in or step.when == "signed-out" and self.args.signed_in:
                continue
            if step.when == "long" and not self.args.long:
                continue
            print(f"step {step.name}", flush=True)
            began = time.time()
            try:
                result = step.run(self)
            except Refused as refused:
                result = str(refused)
            except subprocess.TimeoutExpired as timeout:
                result = f"timed out: {timeout.cmd}"
            except Exception as error:  # noqa: BLE001 (a fault of the tour itself fails it, and the rest still runs)
                self.problems.append(check.problem("tour", f"step:{step.name}", type(error).__name__, repr(error)[:300]))
                result = f"the tour failed: {error!r}"
            if isinstance(result, str):
                self.skipped.append({"step": step.name, "language": self.language, "why": result})
                print(f"  skipped: {result}", flush=True)
            print(f"  ({round(time.time() - began)} s)", flush=True)


# region The steps


def violatv_pages(t):
    """ViolaTV's settings: every page with --long; else the top, the pages of the features that hide (whose switches
    the hiding checks read) and feature health."""
    t.d.start("--activity-clear-task", "-n", f"{t.d.package}/{SETTINGS_ENTRY}")
    t.look("violatv.top", twitch=False, settle=1.5, scroll=True)
    for index, name in enumerate(GROUPS):
        if not t.args.long and name not in ("ads", "privacy", "player", "chat", "home"):
            continue
        t.d.start("--activity-clear-task", "-n", f"{t.d.package}/{SETTINGS_ENTRY}", "--ei", EXTRA + "group", index)
        t.look(f"violatv.{name}", twitch=False, settle=1.5, scroll=True)
    for screen in SCREENS if t.args.long else ["health"]:
        t.d.start("--activity-clear-task", "-n", f"{t.d.package}/{SETTINGS_ENTRY}", "--es", EXTRA + "screen", screen)
        t.look(f"violatv.{screen}", twitch=False, settle=1.5, scroll=True)
    if t.args.long:
        t.d.start("--activity-clear-task", "-n", f"{t.d.package}/{SETTINGS_ENTRY}", "--ez", EXTRA + "search", "true")
        t.look("violatv.search", twitch=False, settle=1.5)
        t.d.key("KEYCODE_BACK")


def violatv_top_only(t):
    t.d.start("--activity-clear-task", "-n", f"{t.d.package}/{SETTINGS_ENTRY}")
    t.look("violatv.top", twitch=False, settle=1.5, scroll=True)
    t.d.start("--activity-clear-task", "-n", f"{t.d.package}/{SETTINGS_ENTRY}", "--ei", EXTRA + "group", GROUPS.index("player"))
    t.look("violatv.player", twitch=False, settle=1.5, scroll=True)


def home(t):
    t.fresh()
    nodes = t.look("home")
    tabs = [n for n in nodes if n["desc"] and n["bounds"][3] < 300 and n["class"].endswith(("LinearLayout", "FrameLayout"))]
    for number, tab in enumerate([tab for tab in tabs if tab["id"] != "stories_button_xml"][1:3], 2):
        t.d.tap(tab, "a tab of Home")
        t.look(f"home.tab{number}")


def browse(t):
    t.fresh()
    if not t.tap(ids=("viewer_bottom_nav_explore",), why="Browse"):
        return "no Browse tab"
    t.look("browse.categories")
    if not t.args.long:  # a category and search: only with --long
        if not t.live_tab():
            return "no live channels tab"
        t.look("browse.live")
        return None
    if not t.tap(ids=("game_icon",), why="the first category", wait=5):
        return "no category"
    t.look("category")
    t.d.key("KEYCODE_BACK")
    time.sleep(2)
    if not t.tap(ids=("search_entrypoint",), why="search"):
        return "no search"
    t.look("search")
    t.d.key("KEYCODE_BACK")
    time.sleep(1.5)
    if find(t.ui(), ids=("search_entrypoint",)) is None:
        t.d.key("KEYCODE_BACK")  # the first press only closed the keyboard
        time.sleep(1.5)
    if not t.live_tab() and not t.to_live_channels():
        return "no live channels tab"
    t.look("browse.live")


def stream(t):
    if not t.open_stream():
        return "no live stream opened"
    t.look("stream.portrait", settle=2)
    if t.show_controls():
        t.look("stream.controls", settle=0)
        t.resume()
    chat = [n for n in t.ui() if n["id"] == "chat_message_item"]
    if chat and (t.args.long or t.language == "en"):
        top = chat[0]["bounds"][1]
        t.d.shell("input", "swipe", 540, top + 100, 540, top + 900, 600)
        t.look("stream.chat_scrolled", settle=2)


def taps(t):
    """Taps on the player, each recorded: a dark bar that shows for a moment and goes (2026-11-30: a black bar ran
    across the player for a few frames) is a problem when it shows in two of the three taps. The stream's own dark
    parts under the controls' dim are not one (2026-12-01: a dark bar in a stream of a screen counted in every tap)."""
    import cv2
    if t.player is None and not t.open_stream():
        return "no live stream opened"
    left, top, right, bottom = t.player
    x, y = (left + right) // 2, (top + bottom) // 2
    hits = []
    for attempt in range(3 if not t.args.long else 5):
        time.sleep(5)  # the controls are gone: the tap shows them
        t.d.shell(f"screenrecord --time-limit 3 --bit-rate 16000000 /sdcard/violatv-tap.mp4 & sleep 1; input tap {x} {y}; wait")
        video = t.out / f"tap-{t.language}-{attempt}.mp4"
        video.write_bytes(t.d.adb("exec-out", "cat", "/sdcard/violatv-tap.mp4", binary=True))
        capture = cv2.VideoCapture(str(video))
        fps = capture.get(cv2.CAP_PROP_FPS)
        frames = []
        while True:
            ok, frame = capture.read()
            if not ok:
                break
            frames.append(frame)
        capture.release()
        if not frames:
            continue
        scale = frames[0].shape[1] / float(t.d.width())  # the recording's pixels per screen pixel
        region = tuple(int(v * scale) for v in t.player)
        bands = check.transient_bands(frames, region, fps)
        if bands:
            hits.append(attempt)
            index, band = bands[0]
            cv2.imwrite(str(t.out / f"tap-{t.language}-{attempt}-band.png"), frames[index])
        else:
            video.unlink()
    name = "stream.tap" if t.language == "en" else f"stream.tap@{t.language}"
    t.ran.append(name)
    if len(hits) >= 2:
        p = check.problem("band", name, "player", f"a dark bar showed for a moment after taps {hits}")
        t.problems.append(p)
        print(f"  {check.signature(p)}  {p['detail']}", flush=True)
    else:
        print(f"  {name}: no dark bar ({len(hits)} of the taps)", flush=True)


def rotate(t):
    if t.player is None and not t.open_stream():
        return "no live stream opened"
    t.d.shell("settings", "put", "system", "accelerometer_rotation", "0")
    t.d.shell("settings", "put", "system", "user_rotation", "1")
    time.sleep(3)
    t.dismiss_prompts()
    t.look("stream.landscape")
    if t.show_controls():
        t.look("stream.landscape.controls", settle=0)
        t.resume()
    t.d.shell("settings", "put", "system", "user_rotation", "0")
    t.look("stream.turned_back")


def sizes(t):
    if t.player is None and not t.open_stream():
        return "no live stream opened"
    try:
        for label, (size, density) in (("fold", FOLD), ("phone", PHONE)):
            t.d.shell("wm", "size", size)
            t.d.shell("wm", "density", density)
            t.d.density = int(density)
            t.look(f"stream.{label}", settle=5)
    finally:
        t.d.shell("wm", "size", "reset")
        t.d.shell("wm", "density", "reset")
        t.d.density = t.d.base_density
    t.look("stream.size_reset", settle=5)


def pip_and_back(t):
    if t.player is None and not t.open_stream():
        return "no live stream opened"
    t.d.key("KEYCODE_HOME")
    time.sleep(4)
    pinned = "mode=pinned" in t.d.shell("dumpsys", "activity", "activities")
    t.look("stream.pip" if pinned else "stream.home_pressed")
    t.d.launch(clear=False)
    t.look("stream.after_pip", settle=6)
    t.d.start("-a", "android.settings.SETTINGS")
    time.sleep(5)
    t.d.launch(clear=False)
    t.look("stream.after_background", settle=6)
    t.d.shell("am", "start", "-a", "android.intent.action.MAIN", "-c", "android.intent.category.HOME")
    time.sleep(1)


def channel(t):
    if not t.to_live_channels():
        return "no live channels tab"
    if not t.tap(ids=("streamer_avatar",), why="the first live channel's page", wait=6):
        return "no channel"
    t.look("channel.home")
    for name, texts in (("about", ("About", "概要")), ("clips", ("Clips", "クリップ")), ("videos", ("Videos", "動画", "ビデオ"))):
        if name == "about" and not t.args.long:
            continue
        if t.tap(texts=texts, why=f"the channel's {name} tab", wait=4):
            t.look(f"channel.{name}")
    # The videos tab is open (when it was found): its first video.
    if not t.tap(ids=("vod_thumbnail", "duration_text"), why="the channel's first video", wait=10):
        return "no video"
    t.dismiss_prompts()
    t.look("vod")
    if t.show_controls():
        t.look("vod.controls", settle=0)
    t.d.key("KEYCODE_BACK")
    time.sleep(2)
    if t.tap(texts=("Clips", "クリップ"), why="the channel's clips tab", wait=4) and t.tap(
            ids=("clip_thumbnail", "thumbnail", "duration_text", "aspect_ratio_image"), why="the first clip", wait=8):
        t.dismiss_prompts()
        t.look("clip")


def tabs(t):
    t.fresh()
    for name, node_id in (("activity", "viewer_bottom_nav_activity"), ("profile", "viewer_bottom_nav_profile")):
        if t.tap(ids=(node_id,), why=name, wait=4):
            t.look(name)


def twitch_settings(t):
    t.d.start("-n", f"{t.d.package}/tv.twitch.android.settings.SettingsActivity")
    t.look("twitch.settings", settle=5)
    t.d.key("KEYCODE_BACK")


def following(t):
    t.fresh()
    if not t.tap(texts=("Following", "フォロー中"), why="Home's Following tab", wait=5):
        return "no Following tab"
    t.look("home.following")


def own_profile(t):
    t.fresh()
    if not t.tap(ids=("viewer_bottom_nav_profile",), why="the profile tab", wait=5):
        return "no profile tab"
    t.look("profile.own")


def player_options(t):
    """Opens Twitch's player options sheet (stream_settings_fragment) over the live stream to catch tint/glow seams
    and layout faults on modal sheets inside the stream container (2026-12-04, Q19-2)."""
    if t.player is None and not t.open_stream():
        return "no live stream opened"
    opened = False
    if t.tap(texts=("More player tools", "ほかのプレイヤーの操作"), why="Clear Stage more sheet", wait=2):
        quality = next((n for n in t.ui() if any(n.get("desc", "").startswith(p) for p in ("Quality", "画質"))), None)
        if quality is not None:
            t.d.tap(quality, "Quality in Clear Stage sheet")
            time.sleep(2.5)
            opened = True
        else:
            t.d.key("KEYCODE_BACK")
            time.sleep(1.5)
    if not opened and t.show_controls():
        opened = bool(t.tap(ids=("settings_button",), why="player settings gear", wait=2.5))
    if not opened or find(t.ui(), ids=("stream_settings_container", "background_audio_wrapper", "video_layout_section"),
                          texts=("Options", "オプション")) is None:
        return "could not open player options"
    t.look("stream.player_options", settle=2)
    t.d.key("KEYCODE_BACK")
    time.sleep(1.5)
    return None


def chat_menus(t):
    if not t.open_stream():
        return "no live stream opened"
    if t.tap(ids=("message_input",), why="the chat's message box (nothing is typed)", wait=3):
        t.look("stream.chat_input", settle=1)
        t.d.key("KEYCODE_BACK")
        time.sleep(2)
        t.look("stream.after_chat_input", settle=1)
    for name, ids in (("bits_menu", ("bit_picker", "bits_button")), ("points_menu", ("community_points_button", "channel_points_button"))):
        if t.tap(ids=ids, why=f"the {name} (opened, nothing picked)", wait=3):
            t.look(f"stream.{name}", settle=1)
            t.d.key("KEYCODE_BACK")
            time.sleep(1)


def home_only(t):
    t.fresh()
    t.look("home")


def still(t):
    """The stream's picture moves: two screenshots ten seconds apart differ inside the player. A video that froze, or
    a screen that hangs (the app stuck, the player stopped), shows the same pixels twice."""
    import cv2
    if t.player is None and not t.open_stream():
        return "no live stream opened"
    t.resume()  # the controls' second tap paused it
    time.sleep(3)
    shots = []
    for index in range(2):
        path = t.shots / f"still-{t.language}-{index}.png"
        t.d.screenshot(path)
        shots.append(cv2.imread(str(path)))
        if index == 0:
            time.sleep(10)
    name = "stream.still" if t.language == "en" else f"stream.still@{t.language}"
    t.ran.append(name)
    if any(s is None for s in shots) or shots[0].shape != shots[1].shape:
        p = check.problem("frozen", name, "screen", "the two screenshots could not be read")
    else:
        changed = moved(shots[0], shots[1], t.player)
        if changed >= STILL:
            print(f"  {name}: the picture moved ({changed:.1%} of the player changed in 10 s)", flush=True)
            return None
        p = check.problem("frozen", name, "player", f"{changed:.3%} of the player changed in 10 s")
    t.problems.append(p)
    print(f"  {check.signature(p)}  {p['detail']}", flush=True)
    return None


def moved(first, second, region):
    """The share of [region]'s pixels (left, top, right, bottom) that differ by more than a little between two
    images (arrays of the same shape)."""
    import numpy
    left, top, right, bottom = region
    a, b = (image[max(top, 0):bottom, max(left, 0):right].astype(int) for image in (first, second))
    return float(numpy.mean(numpy.abs(a - b).max(axis=2) > 16)) if a.size else 0.0


def one_video(t):
    """A channel's first video, with its controls (the long tour's channel step does it with the channel's pages)."""
    if not t.to_live_channels():
        return "no live channels tab"
    if not t.tap(ids=("streamer_avatar",), why="the first live channel's page", wait=6):
        return "no channel"
    if not t.tap(texts=("Videos", "動画", "ビデオ"), why="the channel's videos tab", wait=4):
        return "no videos tab"
    if not t.tap(ids=("vod_thumbnail", "duration_text"), why="the channel's first video", wait=10):
        return "no video"
    t.dismiss_prompts()
    t.look("vod")
    if t.show_controls():
        t.look("vod.controls", settle=0)
    return None


STEPS = [
    Step("ViolaTV's settings", violatv_pages, safe=True),
    Step("Home", home, safe=True),
    Step("Browse, a category, search", browse, safe=True),
    Step("a live stream", stream, safe=True),
    Step("player options", player_options, safe=True),
    Step("taps on the player", taps, safe=True),
    Step("turning the screen", rotate, safe=True),
    Step("a Fold's and a phone's screen", sizes, safe=True),
    Step("picture in picture, the background", pip_and_back, safe=True),
    Step("a channel, a video, a clip", channel, safe=True),
    Step("Activity, profile", tabs, safe=True),
    Step("Twitch's settings", twitch_settings, safe=True),
    Step("Following", following, safe=True, when="signed-in"),
    Step("own profile", own_profile, safe=True, when="signed-in"),
    Step("chat's message box, Bits and points menus", chat_menus, safe=True, when="signed-in"),
]
# The second language: what changes with it (text lengths, Japanese fonts), without the whole tour twice.
SECOND = [
    Step("ViolaTV's settings", violatv_top_only, safe=True),
    Step("Home", home, safe=True),
    Step("a live stream", stream, safe=True),
    Step("Twitch's settings", twitch_settings, safe=True),
]
# The short tour of one setting (gate G8 with --tour, gate P1): Home, a stream in portrait with its controls and the
# chat scrolled back, and the picture still moving; SHORT_MORE adds landscape and back, picture in picture and back,
# the background and back, and a video.
SHORT = [
    Step("Home", home_only, safe=True),
    Step("a live stream", stream, safe=True),
    Step("the picture moves", still, safe=True),
]
SHORT_MORE = [
    Step("turning the screen", rotate, safe=True),
    Step("picture in picture, the background", pip_and_back, safe=True),
    Step("a video", one_video, safe=True),
]
STILL = 0.002  # the share of the player's pixels that must change in 10 s (a live picture changes far more)

# endregion

# region Setting up


def string_texts(apk, names):
    """{name: [English, Japanese]} for Twitch's string resources [names], from the APK."""
    dump = subprocess.run([str(AAPT2), "dump", "resources", str(apk)], capture_output=True, text=True, encoding="utf-8",
                          errors="replace").stdout
    found, current = {}, None
    for line in dump.splitlines():
        match = re.match(r"\s+resource 0x[0-9a-f]+ string/(\S+)", line)
        if match:
            current = match.group(1) if match.group(1) in names else None
            continue
        match = re.match(r'\s+\((|ja)\) "(.*)"$', line)
        if current and match and match.group(2):
            found.setdefault(current, []).append(match.group(2).replace("\\'", "'").replace('\\"', '"'))
    return found


class Widths:
    """How wide text is, in pixels, at a text size: per character, the narrowest of the fonts a Twitch screen may
    use (Twitch's Roobert, Nocturne's Inter, Android's Roboto, and Noto CJK for Japanese). The narrowest keeps the
    estimate on the safe side: text found too wide is too wide in every one of them."""

    def __init__(self, paths):
        from fontTools.ttLib import TTCollection, TTFont
        self.fonts = []
        for path in paths:
            try:
                fonts = TTCollection(str(path)).fonts[:1] if str(path).endswith(".ttc") else [TTFont(str(path))]
            except Exception:  # noqa: BLE001 (a font that can't be read is left out)
                continue
            for font in fonts:
                self.fonts.append((font.getBestCmap(), font["hmtx"].metrics, font["head"].unitsPerEm))
        self.cache = {}

    def em(self, char):
        if char not in self.cache:
            widths = [metrics[cmap[ord(char)]][0] / float(units) for cmap, metrics, units in self.fonts
                      if ord(char) in cmap and cmap[ord(char)] in metrics]
            self.cache[char] = min(widths) if widths else (1.0 if ord(char) > 0x2E80 else 0.5)
        return self.cache[char]

    def __call__(self, text, size):
        return sum(self.em(c) for c in text) * size


def fonts(device, apk, out):
    folder = out / "fonts"
    folder.mkdir(exist_ok=True)
    paths = []
    with zipfile.ZipFile(apk) as z:
        for name in ("res/font/roobert_regular.otf", "res/font/inter_regular.otf"):
            if name in z.namelist():
                paths.append(folder / pathlib.Path(name).name)
                paths[-1].write_bytes(z.read(name))
    for name in ("Roboto-Regular.ttf", "NotoSansCJK-Regular.ttc"):
        target = folder / name
        if not target.exists():
            target.write_bytes(device.adb("exec-out", "cat", f"/system/fonts/{name}", binary=True))
        paths.append(target)
    return Widths(paths)


def profile_keys(table):
    """The tour's settings: every hiding feature with each of its checks, exact numbers (long counts are where
    text runs out of room), and Stream Tint (so stream screens and modal sheets are checked with tinting active);
    the rest keep their defaults."""
    text = REGISTRY.read_text(encoding="utf-8")
    checks = [key for key in re.findall(r'Check\("([^"]+)"', text) if key.split(".")[0] + "." + key.split(".")[1] in table]
    return sorted(table) + checks + ["interface.exact_counts", "interface.stream_tint"]


def titles():
    """{title: key} for ViolaTV's settings rows, features' and checks', English and Japanese."""
    text = REGISTRY.read_text(encoding="utf-8")
    found = {}
    for feature, (en, ja) in check.registry_titles(text).items():
        found[en], found[ja] = feature, feature
    checks = re.finditer(r'Check\("([^"]+)", Text\("((?:[^"\\]|\\.)*)", "((?:[^"\\]|\\.)*)"\)', text)
    check_keys = set()
    for match in checks:
        found[match.group(2)] = found[match.group(3)] = match.group(1)
        check_keys.add(match.group(1))
    return found, check_keys


def defaults():
    """(features on, checks ticked) as a fresh install has them, from the registry."""
    text = REGISTRY.read_text(encoding="utf-8")
    on = set()
    blocks = re.split(r'\n\s+id = "', text)
    for block in blocks[1:]:
        match = re.search(r"defaultOn = (true|false)", block)
        if match and match.group(1) == "true":
            on.add(block.split('"', 1)[0])
    ticked = {m.group(1) for m in re.finditer(r'Check\("([^"]+)", Text\("(?:[^"\\]|\\.)*", "(?:[^"\\]|\\.)*"\), true\)', text)}
    return on, ticked


def app_locale(device, package, locale=None):
    if locale is None:
        shown = device.shell("cmd", "locale", "get-app-locales", package)
        match = re.search(r"\[(.*)\]", shown)
        return match.group(1) if match else ""
    device.shell("cmd", "locale", "set-app-locales", package, "--locales", locale or "''")
    return locale


def contact_sheet(out, results):
    from PIL import Image, ImageDraw
    width, height, columns = 216, 480, 8
    shots = [out / r["shot"] for r in results]
    for page, start in enumerate(range(0, len(shots), columns * 4)):
        batch = shots[start:start + columns * 4]
        rows = (len(batch) + columns - 1) // columns
        sheet = Image.new("RGB", (width * columns, (height + 24) * rows), "white")
        draw = ImageDraw.Draw(sheet)
        for i, path in enumerate(batch):
            try:
                image = Image.open(path).convert("RGB")
            except OSError:
                continue
            image.thumbnail((width - 4, height))
            x, y = (i % columns) * width, (i // columns) * (height + 24)
            sheet.paste(image, (x + 2, y + 22))
            draw.text((x + 3, y + 4), path.stem[:34], fill="black")
        sheet.save(out / f"sheet-{page:02d}.png")


class Short:
    """The short tour of one setting (gate G8 with --tour; gate P1, the patches' combinations): the app is installed
    and its settings written by the caller; this starts it fresh, runs SHORT (and SHORT_MORE with [more]) in English,
    and returns the problems no line of gates/tour_known.txt matches. A problem counts only when a second tour of
    the same setting shows it again (what a stream happens to show changes between two tours; a fault of the setting
    does not), and a step that could not run (no stream opened) counts the same way."""

    def __init__(self, serial, apk, out, package=None, known=KNOWN):
        self.apk, self.out = pathlib.Path(apk), pathlib.Path(out)
        self.out.mkdir(parents=True, exist_ok=True)
        self.device = Device(serial, package or pairwise.smoke.package_of(apk))
        self.device.density = self.device.base_density = int(re.findall(r"\d+", self.device.shell("wm", "density"))[-1])
        self.table = check.load_table(TABLE)
        names = {n for entry in self.table.values() for rule in entry.get("rules", []) for n in rule.get("strings", [])}
        self.strings = string_texts(self.apk, names)
        self.titles, self.check_keys = titles()
        self.known = check.read_known(pathlib.Path(known).read_text(encoding="utf-8")) if pathlib.Path(known).exists() else []
        self.measure = None

    def tour(self, label, on, more):
        args = argparse.Namespace(long=False, package=None, signed_in=False)
        # The view server's forward is set again each tour: another run may have had the emulator in between, and a
        # forward that is gone would leave the layout checks reading nothing.
        self.device.port = None
        tour = Tour(self.device, self.out / label, args)
        tour.titles, tour.check_keys, tour.strings = self.titles, self.check_keys, self.strings
        tour.on = set(on)
        tour.checked = defaults()[1]
        if tour.views_available and self.measure is None:
            self.measure = fonts(self.device, self.apk, self.out)
        tour.measure = self.measure
        d = self.device
        # The emulator is left upright after (a stopped run once left it turned, 2026-12-01).
        rotation = (d.shell("settings", "get", "system", "accelerometer_rotation").strip(), "0")
        locale = app_locale(d, d.package)
        app_locale(d, d.package, "en-US")
        d.key("KEYCODE_WAKEUP")
        d.shell("settings", "put", "system", "screen_off_timeout", "1800000")
        pairwise.standard_screen(d.serial)  # whatever another run left
        d.adb("logcat", "-c")
        try:
            tour.run(SHORT + (SHORT_MORE if more else []))
        finally:
            d.shell("wm", "size", "reset")
            d.shell("wm", "density", "reset")
            d.density = d.base_density
            if rotation[0] in ("0", "1"):
                d.shell("settings", "put", "system", "accelerometer_rotation", rotation[0])
            if rotation[1].isdigit():
                d.shell("settings", "put", "system", "user_rotation", rotation[1])
            app_locale(d, d.package, locale)
            d.shell("am", "force-stop", d.package)
        new, _ = check.judge(tour.problems, self.known, tour.ran)
        found = {check.signature(p): p["detail"][:160] for p in new}
        found.update({f"skipped {s['step']}": s["why"] for s in tour.skipped})
        if not tour.ran:
            found["no screen"] = "the tour checked no screen"
        if not tour.views_available and d.shell("getprop", "ro.debuggable").strip() == "1":
            found["no layout checks"] = "the view server did not answer on an emulator, so no layout was checked"
        (self.out / label).mkdir(parents=True, exist_ok=True)
        (self.out / label / "tour.json").write_text(json.dumps(
            {"on": sorted(on), "visited": tour.ran, "skipped": tour.skipped, "problems": tour.problems, "new": new},
            indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
        return found

    def check(self, label, on, more=False):
        """["kind screen target: detail", ...] for the setting with [on] switched on, already written."""
        first = self.tour(label, on, more)
        if not first:
            return []
        again = self.tour(label + "-again", on, more)
        return [f"{signature}: {detail}" for signature, detail in first.items() if signature in again]


# endregion


def main(argv):
    any_language()
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    parser.add_argument("apk", nargs="?")
    parser.add_argument("out")
    parser.add_argument("--package")
    parser.add_argument("--signed-in", action="store_true")
    parser.add_argument("--known", default=str(KNOWN))
    parser.add_argument("--long", action="store_true")
    parser.add_argument("--no-profile", action="store_true")
    parser.add_argument("--languages", default="en,ja")
    args = parser.parse_args(argv[1:])
    if bool(args.apk) == bool(args.package):
        sys.exit("give either the patched APK or --package")
    out = pathlib.Path(args.out)
    out.mkdir(parents=True, exist_ok=True)
    package = args.package or pairwise.smoke.package_of(args.apk)
    device = Device(args.serial, package)
    if args.apk:
        device.adb("root")
        device.adb("wait-for-device")
        device.adb("uninstall", package)
        if "Success" not in device.adb("install", "-r", args.apk, timeout=600):
            sys.exit("the patched app did not install")
        apk = pathlib.Path(args.apk)
    else:
        path = device.shell("pm", "path", package).splitlines()[0].replace("package:", "").strip()
        apk = out / "base.apk"
        apk.write_bytes(device.adb("exec-out", "cat", path, binary=True, timeout=600))
    device.density = device.base_density = int(re.findall(r"\d+", device.shell("wm", "density"))[-1])
    table = check.load_table(TABLE)
    names = {n for entry in table.values() for rule in entry.get("rules", []) for n in rule.get("strings", [])}
    tour = Tour(device, out, args)
    tour.titles, tour.check_keys = titles()
    tour.strings = string_texts(apk, names)
    # What is on: the defaults and the tour's settings, until ViolaTV's settings pages, which the tour opens first,
    # show it (they are what counts on a phone, whose settings the tour keeps).
    tour.on, tour.checked = defaults()
    tour.measure = fonts(device, apk, out) if tour.views_available else None
    if args.apk and not args.no_profile:
        # The settings file is the app's private data: written as root, after a first start made the folder.
        keys = profile_keys(table)
        device.shell("am", "start", "-W", "-n", f"{package}/tv.twitch.android.app.core.LandingActivity")
        time.sleep(5)
        device.shell("am", "force-stop", package)
        if package != pairwise.PACKAGE or not device.rooted() or not pairwise.write_settings(args.serial, keys, [True] * len(keys), out):
            sys.exit("could not write the tour's settings (needs a rooted emulator and the app under Twitch's own name)")
        tour.on |= {k for k in keys if k not in tour.check_keys}
        tour.checked |= {k for k in keys if k in tour.check_keys}
    rotation = (device.shell("settings", "get", "system", "accelerometer_rotation").strip(),
                device.shell("settings", "get", "system", "user_rotation").strip())
    original_locale = app_locale(device, package)
    device.key("KEYCODE_WAKEUP")
    device.shell("settings", "put", "system", "screen_off_timeout", "1800000")
    start = time.time()
    device.adb("logcat", "-c")  # each screen's log starts with the tour, not with what ran before it
    try:
        for index, language in enumerate(args.languages.split(",")):
            tour.language = language
            app_locale(device, package, {"en": "en-US", "ja": "ja-JP"}.get(language, language))
            device.shell("am", "force-stop", package)
            tour.run(STEPS if index == 0 or args.long else SECOND)
    finally:
        device.shell("wm", "size", "reset")
        device.shell("wm", "density", "reset")
        if rotation[0] in ("0", "1"):
            device.shell("settings", "put", "system", "accelerometer_rotation", rotation[0])
        if rotation[1].isdigit():
            device.shell("settings", "put", "system", "user_rotation", rotation[1])
        app_locale(device, package, original_locale)
        if device.port:
            device.adb("forward", "--remove", f"tcp:{device.port}")
        device.shell("am", "force-stop", package)
        if args.apk:
            device.adb("uninstall", package)
    contact_sheet(out, tour.results)
    known_path = pathlib.Path(args.known)
    known = check.read_known(known_path.read_text(encoding="utf-8")) if known_path.exists() else []
    new, stale = check.judge(tour.problems, known, tour.ran)
    report = {"screens": len(tour.results), "visited": tour.ran, "skipped": tour.skipped, "minutes": round((time.time() - start) / 60, 1),
              "layoutChecks": tour.views_available, "featuresOn": sorted(tour.on), "checksOn": sorted(tour.checked),
              "problems": tour.problems, "new": new, "stale": stale, "results": tour.results}
    (out / "tour.json").write_text(json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"screens checked: {len(tour.results)} ({len(set(tour.ran))} names), steps skipped: {len(tour.skipped)}, "
          f"problems: {len(tour.problems)} ({len(new)} not in {known_path.name}), known lines not seen: {len(stale)}, "
          f"layout checks: {'on' if tour.views_available else 'off (no view server)'}, {report['minutes']} min")
    for p in new:
        print(f"  NEW {check.signature(p)}  {p['detail']}")
    for k in stale:
        print(f"  NOT SEEN {k['finding']} {k['pattern']}: remove it from {known_path.name} if it is fixed")
    failed = bool(new or stale or not tour.results)
    print("G13", "FAIL" if failed else "PASS")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
