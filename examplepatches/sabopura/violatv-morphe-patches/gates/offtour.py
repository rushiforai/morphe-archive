"""Gate G6 past the start screen: with its switches off, ViolaTV is the original Twitch on every screen the tour opens.

Gate G6 (gates/offdiff.py) compares the start screen only. This compares, screen by screen, what is on the screen
(each view's class and resource id, each name once), the hosts connected to while the screen was being reached (TLS
server names from the emulator's capture, Wi-Fi off), and the app's exceptions in the log. As in G6, an item is a
difference only when it shows in every run of one side and in no run of the other (what a stream or the
recommendations happen to show changes from run to run), and a host only when the other side never even looked it up.

Signed out, the original Twitch 32.2.0 opens no stream, video or clip (it asks to sign in). So there are two parts:

  open   the screens the original opens signed out: the start screen (Log In / Sign Up), the Log In and Sign Up pages
         it leads to (nothing is typed), and Browse's and search's links, which the original answers with the start
         screen again (seen 2026-12-01; Home, Browse and channels don't open signed out). Compared: the store's APKM
         against ViolaTV with every switch off.
  watch  the stream, its controls, a channel, a video and a clip: compared within ViolaTV, between "Watch without
         signing in" alone and, for each settings page, that page's switches that apply without a restart turned on
         (written before the start), then turned off on the page while the stream is open, and the tour gone on from
         there. Whatever a switch left behind once off (a view still hidden, a host still reached, a feature's
         exception) shows as a difference. A last variant turns every switch on, runs the tour, writes them off and
         starts again: what stays after a restart.

In "open", a difference found in the three runs of each side is measured again, and only what both rounds show counts.
Each variant of "watch" runs once; a variant that differs runs twice more beside a baseline run taken at the same time
(the same streams), and only differences in all three count. There the views differ only against that baseline beside,
when its screen could be read (it is taken again up to twice); a host only when the other side's run never reached it
on any screen (Google's log batches leave when due); Home with the switches on is "home.on", not compared. A run that
stops short of the screens the baseline reached (no stream opened) is taken again up to twice. What still could not be
compared (a screen some runs did not reach, views without a readable baseline beside, views no run of one side could
read) is BLIND: it fails the gate, as a capture that saw nothing does. A video is read once its chat replay came (up to
20 s): Twitch's servers leave it empty in some runs, the baseline's too.

usage: python -I gates/offtour.py <serial> <twitch.apkm> <patched.apk> <out-dir> [--part open|watch|both] [--runs 3]
       [--slot OWNER]  (hold the emulator's slot a run at a time, for a run by hand)
       [--on KEY,...]  (those switches on in the open part's patched app: a check of the gate, which must then fail)
"""
import argparse
import json
import pathlib
import re
import sys
import time

GATES = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(GATES))
import emulator  # noqa: E402
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)
import netlog  # noqa: E402
import offdiff  # noqa: E402
import pairwise  # noqa: E402
import slot  # noqa: E402
import tour  # noqa: E402

PACKAGE = pairwise.PACKAGE
SIGNED_OUT = pairwise.SIGNED_OUT
KINDS = ("screen", "tls", "exceptions")
KNOWN = GATES / "offtour_known.txt"
FIRST_START = 30  # seconds of the start before the journey, on both sides: long enough for its once-a-day fetches
BESIDE_RETAKES = 2  # baseline runs more beside a variant whose views differ while the baseline's screen was unread
# What a screen must show to be read, by screen: a video's chat replay comes from Twitch's servers, a few seconds after
# the video (2 to 6 s, 2026-12-03), and in some runs not at all, the baseline's too (Q16).
NEEDS = {"vod": ("chomment_root_view",)}
NEEDS_WAIT = 20  # seconds a screen is read again for what it needs


class Recorder:
    """One run of one side: a capture per screen, read when the screen is recorded."""

    def __init__(self, t, out, label):
        self.t, self.out, self.label = t, out, label
        self.folder = offdiff.capture_folder(t.d.serial)
        self.screens = {}
        self.capture = None
        self.begin()

    def begin(self):
        self.capture = f"violatv-offtour-{len(self.screens)}.pcap"
        self.t.d.adb("logcat", "-c")
        self.t.d.adb("emu", "network", "capture", "start", self.capture)

    def record(self, name, settle=4):
        time.sleep(settle)
        d = self.t.d
        nodes, read = read_screen(d, NEEDS.get(name, ()))
        views = {f"{n['class']}#{n['id']}" for n in nodes}
        d.adb("emu", "network", "capture", "stop")
        pcap = self.folder / self.capture
        captured = pcap.exists()
        hosts = netlog.hosts(pcap.read_bytes()) if captured else {"dns": set(), "tls": set()}
        pcap.unlink(missing_ok=True)
        log = d.adb("logcat", "-d")
        pid = d.shell("pidof", d.package).strip()
        (self.out / "logs").mkdir(parents=True, exist_ok=True)
        (self.out / "logs" / f"{self.label}-{name}.log").write_text(log, encoding="utf-8")
        d.screenshot(self.out / "logs" / f"{self.label}-{name}.png")
        self.screens[name] = {"screen": views, "tls": hosts["tls"], "dns": hosts["dns"], "hosts": hosts["tls"] | hosts["dns"],
                              "exceptions": offdiff.exceptions(log, pid) if pid else set(), "captured": captured,
                              "alive": bool(pid), "read": read}
        print(f"    {self.label} {name}: {len(views)} views, {len(hosts['tls'])} TLS hosts"
              f"{'' if pid else ', not running'}{'' if read else ', unread' if not nodes else ', without ' + ' '.join(NEEDS[name])}",
              flush=True)
        self.begin()

    def close(self):
        self.t.d.adb("emu", "network", "capture", "stop")
        (self.folder / self.capture).unlink(missing_ok=True)

    def restart(self):
        """Drops what was captured since the last screen: the next screen's hosts start now."""
        self.close()
        self.begin()


def read_screen(d, needs, wait=NEEDS_WAIT, sleep=time.sleep):
    """(nodes, read): the screen's views by uiautomator (the view server names classes another way), read again every
    3 s up to [wait] while none of the ids [needs] shows; it is read when uiautomator gave views and, with [needs],
    one of them came."""
    waited = 0
    while True:
        nodes = d.nodes(tries=3)[1]
        if nodes and (not needs or any(n["id"] in needs for n in nodes)):
            return nodes, True
        if not nodes or waited >= wait:
            return nodes, False
        sleep(3)
        waited += 3


def compared(runs, name):
    """Whether [name] is compared: a run that reached it only with the switches still on (".on", the variant's Home)
    takes it out, since it is meant to differ there."""
    return not name.endswith(".on") and not any(f"{name}.on" in r and name not in r for r in runs)


def compare(side_a, side_b, current=None, anywhere=False):
    """{screen: differences} between two sides' runs ([{screen: record}]), over the screens both reached in every
    run; a screen one side reached in every run and the other in none is a difference too. With [current] (the
    baseline runs of side A taken beside side B's, on the same streams) the views differ only where one of those could
    be read: earlier baselines watched other streams, whose own panels (a gift leaderboard) come and go. With
    [anywhere], a host counts only when the other side's runs never reached it on any screen (".on" ones too): a batch
    of Google's logs (firebaselogging) leaves when it is due, on the video's screen in one run and on the stream's in
    the next, and a variant's settings visit moves when (DEV-12, 2026-12-03)."""
    result = {}
    runs = side_a + side_b
    names = {n for n in set().union(*(r.keys() for r in runs)) if compared(runs, n)}
    for name in sorted(names):
        a = [dict(r[name], hosts=run_hosts(r)) if anywhere else r[name] for r in side_a if name in r]
        b = [dict(r[name], hosts=run_hosts(r)) if anywhere else r[name] for r in side_b if name in r]
        if len(a) == len(side_a) and not b or len(b) == len(side_b) and not a:
            result[name] = {"reached": {"onlyA": bool(a), "onlyB": bool(b)}}
            continue
        if len(a) < len(side_a) or len(b) < len(side_b):
            continue  # not compared: unseen() tells
        found = offdiff.compare(a, b, [k for k in KINDS if k != "screen"])
        if views_comparable(a, b, current, name):
            found.update(offdiff.compare(*read_runs(a, b), ["screen"]))
        found = {kind: {("onlyA" if side == "onlyOriginal" else "onlyB"): items for side, items in d.items() if items}
                 for kind, d in found.items()}
        found = {kind: d for kind, d in found.items() if d}
        if found:
            result[name] = found
    return result


def run_hosts(run):
    """Every host a run reached or looked up, on any of its screens."""
    return set().union(*(s["hosts"] for s in run.values()))


def read_runs(a, b):
    """The runs whose screen could be read: uiautomator gives up on a screen that never stops moving (a stream with
    its chat flowing), and an unread screen is no view at all, not a screen without views."""
    return [r for r in a if r["read"]], [r for r in b if r["read"]]


def views_comparable(a, b, current, name):
    read_a, read_b = read_runs(a, b)
    return bool(read_a and read_b) and (current is None or any(r[name]["read"] for r in current if name in r))


def unseen(side_a, side_b, current=None):
    """What compare() could not look at, one line each (blind, as a capture that saw nothing: neither a difference
    nor a pass): a screen some runs did not reach, and views that differ from the earlier baselines' while the
    baseline beside the variant ([current]) could not be read there (unread_beside())."""
    lines = []
    runs = side_a + side_b
    for name in sorted(n for n in set().union(*(r.keys() for r in runs)) if compared(runs, n)):
        a = [r[name] for r in side_a if name in r]
        b = [r[name] for r in side_b if name in r]
        if (len(a) < len(side_a) or len(b) < len(side_b)) and a and b:
            lines.append(f"{name}: reached in {len(a)} of {len(side_a)} baseline runs and {len(b)} of {len(side_b)} "
                         "of the variant's, so not compared")
    for name, side in unread_side(side_a, side_b).items():
        lines.append(f"{name}: no run of the {side} could be read (uiautomator gave up, or {' '.join(NEEDS.get(name, ())) or 'what it needs'} "
                     "did not come), so the views were not compared")
    for name, count in unread_beside(side_a, side_b, current).items():
        lines.append(f"{name}: {count} views differ from earlier baselines', but the baseline taken beside the variant "
                     "could not be read there, so the views were not compared")
    return lines


def unread_side(side_a, side_b):
    """{screen: "baseline" or "variant"} where every run reached the screen and some run of one side could be read
    but no run of the other, so compare() left the views out."""
    found = {}
    runs = side_a + side_b
    for name in sorted(n for n in set().union(*(r.keys() for r in runs)) if compared(runs, n)):
        a = [r[name] for r in side_a if name in r]
        b = [r[name] for r in side_b if name in r]
        if len(a) < len(side_a) or len(b) < len(side_b):
            continue
        read_a, read_b = read_runs(a, b)
        if bool(read_a) != bool(read_b):
            found[name] = "variant" if read_a else "baseline"
    return found


def unread_beside(side_a, side_b, current):
    """{screen: views that differ from the earlier baselines'} where no baseline run beside the variant ([current])
    could be read, so compare() left the views out."""
    found = {}
    if current is None:
        return found
    runs = side_a + side_b
    for name in sorted(n for n in set().union(*(r.keys() for r in runs)) if compared(runs, n)):
        a = [r[name] for r in side_a if name in r]
        b = [r[name] for r in side_b if name in r]
        if len(a) < len(side_a) or len(b) < len(side_b) or views_comparable(a, b, current, name):
            continue
        read_a, read_b = read_runs(a, b)
        if read_a and read_b:
            views = offdiff.compare(read_a, read_b, ["screen"])["screen"]
            if views["onlyOriginal"] or views["onlyPatched"]:
                found[name] = len(views["onlyOriginal"]) + len(views["onlyPatched"])
    return found


def missing(run, reference):
    """The screens of [reference] that [run] did not reach (a screen reached with the switches on counts)."""
    return {n for n in reference if n not in run and f"{n}.on" not in run}


def complete(take, reference, retakes=2, first=None):
    """[take](attempt) ([first] when that run was taken already), and again up to [retakes] times while the run stops
    short of [reference]'s screens: a journey that could not open the stream (Browse's list slow to come) ends at Home,
    and the screens after it would go uncompared. The run that reached the most is kept."""
    best = take(0) if first is None else first
    for attempt in range(1, retakes + 1):
        if not missing(best, reference):
            break
        again = take(attempt)
        if len(missing(again, reference)) < len(missing(best, reference)):
            best = again
    return best


def agreed(*rounds):
    """The differences every comparison found (by screen, kind, side and item)."""
    first, rest = rounds[0], rounds[1:]
    out = {}
    for name, kinds in first.items():
        for kind, sides in kinds.items():
            for side, items in sides.items():
                if kind == "reached":
                    keep = items and all(r.get(name, {}).get("reached", {}).get(side) for r in rest)
                    if keep:
                        out.setdefault(name, {}).setdefault(kind, {})[side] = True
                    continue
                keep = [i for i in items if all(i in r.get(name, {}).get(kind, {}).get(side, []) for r in rest)]
                if keep:
                    out.setdefault(name, {}).setdefault(kind, {})[side] = keep
    return out


def blind(runs):
    """A run's start screen whose capture saw nothing of Twitch's own traffic (see offdiff.blind)."""
    return [f"{label} run {i}: no capture or no {', '.join(offdiff.CERTAIN)} on the first screen"
            for label, rs in runs.items() for i, r in enumerate(rs)
            if r and (not next(iter(r.values()))["captured"] or not set(offdiff.CERTAIN) <= set().union(*(s["tls"] for s in r.values())))]


# region The journeys


def journey_open(t, rec):
    """The screens the original opens signed out."""
    t.fresh(settle=12)
    rec.record("start", settle=0)
    for name, ids in (("log_in", ("login_button",)), ("sign_up", ("sign_up_button",))):
        if t.tap(ids=ids, why=f"the {name} page (nothing is typed)", wait=4):
            rec.record(name)
            t.d.key("KEYCODE_BACK")  # the keyboard
            time.sleep(1)
            if tour.find(t.ui(), ids=ids) is None:
                t.d.key("KEYCODE_BACK")
                time.sleep(2)
    for name, link in (("browse", "https://www.twitch.tv/directory"), ("search", "https://www.twitch.tv/search")):
        t.d.shell("am", "force-stop", t.d.package)
        t.d.start("-a", "android.intent.action.VIEW", "-d", link, "-p", t.d.package)
        time.sleep(8)
        t.dismiss_prompts()
        rec.record(name)


def journey_watch(t, rec, switch_off=None, on=False):
    """Home, a live stream (portrait, controls), [switch_off] on the stream if given, a channel, a video, a clip.
    [on]: the switches are on from the start, so Home is recorded as "home.on" (not compared: with the privacy page's
    switches on, Home reaches fewer hosts, as it should)."""
    t.fresh()
    rec.record("home.on" if on else "home", settle=2)
    if not t.open_stream():
        return
    if switch_off:
        # With the switches on (".on": not compared, it is meant to differ), then turned off with the stream open: the
        # stream after that is compared with the baseline's stream.
        rec.record("stream.on", settle=2)
        rec.screens["stream.on"]["left on"] = switch_off(t)
        if t.player is None or tour.find(t.ui(), ids=tour.PLAYER) is None:
            t.open_stream()
        # What was reached while the switches were still on (a chat line's pronouns looked up before the tap) is not
        # what they left behind: the stream's hosts are those of the 8 seconds after.
        rec.restart()
        rec.record("stream", settle=8)
    else:
        rec.record("stream", settle=2)
    if t.show_controls():
        rec.record("stream.controls", settle=0)
        t.resume()
    if not t.to_live_channels() or not t.tap(ids=("streamer_avatar",), why="the first live channel's page", wait=6):
        return
    rec.record("channel")
    if t.tap(texts=("Videos", "動画", "ビデオ"), why="the channel's videos tab", wait=4) and \
            t.tap(ids=("vod_thumbnail", "duration_text"), why="the channel's first video", wait=10):
        t.dismiss_prompts()
        rec.record("vod")  # read once its chat replay came (NEEDS)
        t.d.key("KEYCODE_BACK")
        time.sleep(2)
    if t.tap(texts=("Clips", "クリップ"), why="the channel's clips tab", wait=4) and open_first_clip(t):
        t.dismiss_prompts()
        rec.record("clip")


def open_first_clip(t, sleep=time.sleep):
    """The channel's first clip, by its thumbnail's id; in 32.2.0's clips tab, drawn by Compose, the cards have no ids
    (no run reached a clip until 2026-12-03, Q16-5): its thumbnail, between the sort and filter row and the first
    card's title under it."""
    if t.tap(ids=("clip_thumbnail", "thumbnail", "duration_text", "aspect_ratio_image"), why="the first clip", wait=8):
        return True
    nodes = t.ui()
    row = tour.find(nodes, texts=("FILTER BY", "ALL TIME"))
    title = row and next((n for n in nodes if n["text"] and n["bounds"][1] > row["bounds"][3] + 100), None)
    if not title:
        return False
    t.d.tap({"bounds": (title["bounds"][0], row["bounds"][3], title["bounds"][2], title["bounds"][1])}, "the first clip")
    sleep(8)
    return True


def switch_rows(nodes, titles):
    """[(key, checkable node)] for the settings rows on screen whose title (theirs, or a text drawn inside them) is a
    switch's ([titles]: title to key)."""
    found = []
    for i, node in enumerate(nodes):
        if not node["checkable"]:
            continue
        inner = [n["text"] for n in nodes[i + 1:] if n["text"] and tour.check.inside(n["bounds"], node["bounds"], 0)]
        key = next((titles[c] for label in [node["text"], node["desc"]] + inner
                    for c in tour.check.title_candidates(label) if c in titles), None)
        if key:
            found.append((key, node))
    return found


def page_switcher(index, keys, titles):
    """Opens ViolaTV's settings page [index] over the stream and taps each of [keys] that shows on, then goes back;
    returns the keys it did not find (left on)."""
    def switch_off(t):
        t.d.start("-n", f"{t.d.package}/{tour.SETTINGS_ENTRY}", "--ei", tour.EXTRA + "group", index)
        time.sleep(2)
        left, turned, already, seen = set(keys), [], [], set()
        # Up to 40 scrolls: a tap is no scroll, and a page of 30 switches spent 40 readings on taps and scrolls before
        # its last five rows came (the player page, 2026-12-03). Each reading taps a key it then leaves out, so the
        # taps end with the keys.
        scrolls = 0
        while left and scrolls < 40:
            # uiautomator's reading alone: the view server's, where uiautomator can't read (a tap redrawing the page),
            # has no row checkable (2026-12-03: 2 of the player page's 30 turned off).
            nodes = t.d.nodes(tries=3)[1]
            # One tap per reading: a tap can redraw the page (a row's choices show or hide), so the rest of a reading
            # may be where it no longer is.
            # The screen's size from what is on it: over a stream the player page turned to landscape (its "landscape"
            # switch on), the page with it (2026-12-03: 2400 by 1080, and a swipe from y 1700 moved nothing).
            width = max((n["bounds"][2] for n in nodes), default=1080)
            height = max((n["bounds"][3] for n in nodes), default=2400)
            row = next(((key, node) for key, node in switch_rows(nodes, titles)
                        if key in left and (node["bounds"][1] + node["bounds"][3]) // 2 < height - 150), None)
            if row:
                key, node = row
                left.discard(key)
                if node["checked"]:
                    t.d.tap(node, f"turning {key} off")
                    turned.append(key)
                    time.sleep(1.2)
                else:
                    already.append(key)
                continue
            texts = tuple(n["text"] for n in nodes if n["text"])
            if texts in seen:
                break
            seen.add(texts)
            drag(t, width // 2, height * 7 // 10, height * 45 // 100)
            scrolls += 1
            time.sleep(1.5)
        print(f"    page {index}: turned off {len(turned)}" + (f"; already off: {', '.join(already)}" if already else "")
              + (f"; not found: {', '.join(sorted(left))}" if left else ""), flush=True)
        t.d.key("KEYCODE_BACK")
        time.sleep(3)
        return sorted(left)
    return switch_off


def drag(t, x, start, end, step=40):
    """Moves the page under a finger from [start] to [end] (y) [step] pixels at a time and rests before letting go,
    so nothing flings. Measured on the chat page (2026-12-03, build/q16/drag_probe.py), for a drag of 600: input swipe
    over 0.9 s moved 470 to 540 on a quiet emulator but flung past a row on a busy one (its last moves came at once),
    and two moves of 300 flung 1400 or more; moves of 40, each its own command, moved 440 to 560: a busier emulator
    only spaces them more."""
    ys = list(range(start - step, end, -step)) if end < start else list(range(start + step, end, step))
    moves = "; ".join(f"input motionevent MOVE {x} {y}" for y in ys + [end])
    t.d.shell(f"input motionevent DOWN {x} {start}; {moves}; sleep 0.4; input motionevent UP {x} {end}")


# endregion


def tour_for(serial, out):
    import argparse as _argparse
    d = tour.Device(serial, PACKAGE)
    d.density = d.base_density = int(re.findall(r"\d+", d.shell("wm", "density"))[-1])
    t = tour.Tour(d, out, _argparse.Namespace(long=False, package=None, signed_in=False))
    # Moving around reads the views where uiautomator can't (Browse's live channels playing previews read as nothing,
    # 2026-12-03, and no run opened a stream), as the tour does; what is recorded is read by uiautomator alone (Recorder:
    # the view server names classes another way).
    return t


def first_start(t, write):
    """Both sides start once before the journey: the first start after an install does things only once (Firebase's
    installation, 2026-12-01: the original's first start against the patched app's second showed as a host only one
    side reached). The patched app's settings are written before it ([write]; the folder is there once installed):
    with its defaults at the first start, crash reports stopped, Crashlytics fetched its settings at the measured
    start instead, which the original does at its first (Q5-4, 2026-12-02)."""
    if write is not None and not write():
        return False
    t.d.shell("am", "start", "-W", "-n", f"{PACKAGE}/{PACKAGE}.core.LandingActivity")
    time.sleep(FIRST_START)
    t.d.shell("am", "force-stop", PACKAGE)
    return True


def start_again(t, write):
    """The restart variant's switches written off ([write]) and the app started as each run starts before its journey:
    once with them, not recorded (first_start), on Wi-Fi, which then goes off. Started at once instead, the restarted
    app's journey held what a first start with new settings does once (Crashlytics fetched its settings, as Q5-4) and
    lacked what the change to the cellular link brings (Google Play services' push connection, mtalk.google.com, which
    the baseline's Home makes right after Wi-Fi goes off), 2026-12-03."""
    t.d.shell("am", "force-stop", PACKAGE)
    t.d.shell("svc", "wifi", "enable")
    try:
        return first_start(t, write)
    finally:
        t.d.shell("svc", "wifi", "disable")


def one_run(serial, out, label, install, settings, journey):
    """Installs a side with [settings] ({key: on} or None for the original), runs [journey], returns its screens."""
    t = tour_for(serial, out)
    pairwise.standard_screen(serial)
    if not install():
        sys.exit(f"could not install {label}")
    write = None
    if settings is not None:
        keys = pairwise.switches()
        write = lambda: pairwise.write_settings(serial, keys, [settings.get(k, False) for k in keys], out)
    if not first_start(t, write):
        sys.exit(f"could not write {label}'s settings")
    t.d.shell("svc", "wifi", "disable")
    tour.app_locale(t.d, PACKAGE, "en-US")
    rec = Recorder(t, out, label)
    try:
        journey(t, rec)
    finally:
        rec.close()
        t.d.shell("svc", "wifi", "enable")
        t.d.shell("am", "force-stop", PACKAGE)
    return rec.screens


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    parser.add_argument("apkm")
    parser.add_argument("patched")
    parser.add_argument("out")
    parser.add_argument("--part", default="both", choices=("open", "watch", "both"))
    parser.add_argument("--runs", type=int, default=3)
    parser.add_argument("--slot")
    parser.add_argument("--pages", help="only these settings pages, by name (watch)")
    parser.add_argument("--on", default="", help="switches on in the patched app of the open part (a check of the gate)")
    parser.add_argument("--known", default=str(KNOWN))
    a = parser.parse_args(argv[1:])
    out = pathlib.Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    if not pairwise.online(a.serial):
        print(f"G6 tour: no device {a.serial}, so nothing was compared")
        return 2
    turns = slot.Turns(a.serial if a.slot else None, a.slot)
    keys = pairwise.switches()
    report, failures, found, parts = {}, 0, [], []

    def install_original():
        return offdiff.install_original(a.serial, a.apkm, out)

    def install_patched():
        return offdiff.install_patched(a.serial, a.patched)

    def run(label, install, settings, journey):
        with turns.turn():
            emulator.refresh(a.serial)  # the watch part takes hours, in which the emulator swells
            offdiff.adb(a.serial, "root")
            offdiff.adb(a.serial, "wait-for-device")
            return one_run(a.serial, out, label, install, settings, journey)

    if a.part in ("open", "both"):
        runs = {"original": [], "patched": []}
        for i in range(a.runs):
            runs["original"].append(run(f"original-{i}", install_original, None, journey_open))
            runs["patched"].append(run(f"patched-{i}", install_patched, {k: True for k in a.on.split(",") if k}, journey_open))
        unseen = blind(runs)
        differences = compare(runs["original"], runs["patched"])
        if differences:
            # Measured again, as G6 does: only what both rounds show counts (an image host reached in two runs of one
            # side by chance, static-cdn.jtvnw.net, 2026-12-01).
            again = {"original": [], "patched": []}
            for i in range(a.runs):
                again["original"].append(run(f"original-2-{i}", install_original, None, journey_open))
                again["patched"].append(run(f"patched-2-{i}", install_patched, {k: True for k in a.on.split(",") if k}, journey_open))
            unseen += blind(again)
            differences = agreed(differences, compare(again["original"], again["patched"]))
        report["open"] = {"compared": "the store's APKM (A) with ViolaTV, every switch off (B)", "blind": unseen,
                          "differences": differences,
                          "screens": {label: [sorted(r) for r in rs] for label, rs in runs.items()},
                          "hosts": hosts_by_screen(runs)}
        failures += len(unseen)
        print_differences("open", differences, unseen)
        found += [signature("open", *item) for item in walk(differences)]
        parts.append("open")
    if a.part in ("watch", "both"):
        report["watch"] = watch(a, run, install_patched, keys, out)
        unseen_watch = report["watch"]["blind"] + [f"{name}: {line}" for name, v in report["watch"]["variants"].items()
                                                   for line in v["blind"]]
        for line in report["watch"]["blind"]:
            print(f"  watch BLIND {line}")
        failures += len(unseen_watch)
        found += [signature(f"watch {name}", *item) for name, v in report["watch"]["variants"].items() for item in walk(v["differences"])]
        parts.append("watch")
    known_path = pathlib.Path(a.known)
    known = tour.check.read_known(known_path.read_text(encoding="utf-8")) if known_path.exists() else []
    new, stale = judge(found, known, parts)
    report["new"], report["stale"] = new, [k["finding"] + " " + k["pattern"] for k in stale]
    for line in new:
        print(f"  NEW {line}")
    for k in stale:
        print(f"  NOT SEEN {k['finding']} {k['pattern']}: remove it from {known_path.name} if it is fixed")
    failures += len(new) + len(stale)
    if turns.since is not None or not a.slot:  # the app is ours only while the slot is
        offdiff.adb(a.serial, "uninstall", PACKAGE)
    turns.close()
    (out / "offtour.json").write_text(json.dumps(report, indent=2, default=sorted) + "\n", encoding="utf-8")
    print("G6 tour", "FAIL" if failures else "PASS", failures)
    return 1 if failures else 0


def watch(a, run, install_patched, keys, out):
    titles, _ = tour.titles()
    restart = needs_restart()
    base = {SIGNED_OUT: True}
    # Every side opens a settings page over the stream and comes back (the baseline and the restart tap nothing), so
    # the stream's hosts are those of the same 8 seconds after it, on both sides.
    visit = page_switcher(0, [], titles)
    base_journey = lambda t, rec: journey_watch(t, rec, visit)
    base_run = lambda name, n: run(name + (f"-again-{n}" if n else ""), install_patched, base, base_journey)
    baseline = [base_run(f"base-{i}", 0) for i in range(a.runs)]
    reached = set().union(*baseline)  # a run that stopped short of what another reached is taken again
    baseline = [complete(lambda n, i=i: base_run(f"base-{i}", n), reached, first=r) for i, r in enumerate(baseline)]
    reference = set.intersection(*(set(r) for r in baseline))
    unseen_base = [f"baseline run {i}: did not reach {', '.join(sorted(missing(r, reached)))}"
                   for i, r in enumerate(baseline) if missing(r, reached)]
    unseen_base += blind({"baseline": baseline})

    def base_again(label):
        return complete(lambda n: base_run(f"base-by-{label}", n), reference)
    variants = {}
    pages = [p for p in tour.GROUPS if not a.pages or p in a.pages.split(",")]
    for page in pages:
        live = [k for k in keys if group_of(k) == page and k not in restart and k != SIGNED_OUT]
        if not live:
            continue
        settings = dict(base, **{k: True for k in live})
        switcher = page_switcher(tour.GROUPS.index(page), live, titles)
        journey = lambda t, rec, s=switcher: journey_watch(t, rec, s, on=True)
        variants[page] = measure_variant(run, f"page-{page}", install_patched, settings, journey, baseline, live,
                                         base_again, reference)
    every = {k: True for k in keys}

    def restarted(t, rec):
        journey_watch(t, tour_rec_null(), None)  # every switch on: the tour once, not recorded
        if not start_again(t, lambda: pairwise.write_settings(a.serial, keys, [k == SIGNED_OUT for k in keys], out)):
            sys.exit("could not write the settings back")
        rec.restart()  # the tour with every switch on is not the restarted app's
        journey_watch(t, rec, visit)
    variants["restart"] = measure_variant(run, "restart", install_patched, every, restarted, baseline, keys, base_again,
                                          reference)
    return {"compared": "ViolaTV with Watch without signing in alone (A) with each variant (B): the switches named turned on, "
                        "then off on their settings page with the stream open (restart: every switch on, then off and "
                        "the app started again)", "blind": unseen_base, "variants": variants}


def measure_variant(run, label, install, settings, journey, baseline, switched, base_again, reference):
    """The variant once; when it differs, a baseline run and two variant runs more, side by side, so a stream that
    changed since the baseline (another channel on top of Browse) shows on both sides; only what all three runs of
    the variant show against all the baseline's counts, and the views only against the baseline taken beside them.
    A run that stops short is taken again (complete()), and so is the baseline beside when its screen could not be
    read where the views differ from the earlier baselines'; what still could not be compared is blind."""
    take = lambda i: complete(lambda n: run(f"{label}-{i}" + (f"-again-{n}" if n else ""), install, settings, journey),
                              reference)
    once = [take(0)]
    differences, unseen_now = compare(baseline, once, anywhere=True), []
    if differences or unread_side(baseline, once):
        now = [base_again(label)]
        once += [take(i) for i in (1, 2)]
        for attempt in range(BESIDE_RETAKES):
            if not unread_beside(baseline + now, once, now):
                break
            now.append(base_again(f"{label}-{attempt + 2}"))
        differences = compare(baseline + now, once, now, anywhere=True)
        unseen_now = unseen(baseline + now, once, now)
    unseen_now += blind({"variant": once})
    unseen_now += [f"run {i}: not turned off, not found on the page: {', '.join(r['stream.on']['left on'])}"
                   for i, r in enumerate(once) if r.get("stream.on", {}).get("left on")]
    print_differences(f"watch {label}", differences, unseen_now)  # as it goes: the whole part takes hours
    return {"switches": switched, "runs": len(once), "differences": differences, "blind": unseen_now,
            "hosts": hosts_by_screen({"variant": once}), "screens": [sorted(r) for r in once]}


class tour_rec_null:  # noqa: N801 (a recorder that keeps nothing)
    def record(self, name, settle=4):
        time.sleep(settle)

    def restart(self):
        pass


def needs_restart():
    text = tour.REGISTRY.read_text(encoding="utf-8")
    found = set()
    for block in re.split(r'\n\s+id = "', text)[1:]:
        if re.search(r"restart = Restart\.APP", block.split("\n    )", 1)[0]):
            found.add(block.split('"', 1)[0])
    return found


def group_of(key):
    """The settings page (tour.GROUPS) a switch's feature is on, from the registry's group."""
    text = tour.REGISTRY.read_text(encoding="utf-8")
    match = re.search(rf'id = "{re.escape(key)}",\s*group = Group\.(\w+)', text)
    group = match.group(1).lower() if match else ""
    return {"playback": "player", "interface": "home"}.get(group, group)


def hosts_by_screen(runs):
    """{side: [{screen: {"tls": [...], "dns": [...]}}]} for the report: which hosts each screen's capture held."""
    return {label: [{name: {"tls": sorted(s["tls"]), "dns": sorted(s["dns"])} for name, s in r.items()} for r in rs]
            for label, rs in runs.items()}


def signature(part, name, kind, side, item):
    """One difference as a line of gates/offtour_known.txt matches it: "open start tls onlyB host"."""
    return f"{part} {name} {kind} {side} {item}"


def judge(found, known, parts):
    """(new, stale): differences no known line matches, and known lines of a part that ran that matched nothing
    (unless "(sometimes)"), as the tour does (gates/tour_check.py judge)."""
    import fnmatch
    new = [line for line in found if not any(fnmatch.fnmatchcase(line, k["pattern"]) for k in known)]
    stale = [k for k in known if not k["sometimes"] and k["pattern"].split(" ")[0] in parts
             and not any(fnmatch.fnmatchcase(line, k["pattern"]) for line in found)]
    return new, stale


def walk(differences):
    for name, kinds in differences.items():
        for kind, sides in kinds.items():
            for side, items in sides.items():
                for item in (items if isinstance(items, list) else [items]):
                    yield name, kind, side, item


def print_differences(part, differences, unseen):
    for line in unseen:
        print(f"  {part} BLIND {line}")
    for name, kind, side, item in walk(differences):
        print(f"  {part} {name} {kind} {side}: {item}")


if __name__ == "__main__":
    sys.exit(main(sys.argv))
