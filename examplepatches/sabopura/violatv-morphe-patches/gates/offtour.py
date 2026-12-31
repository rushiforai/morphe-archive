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
         starts again: what stays after a restart. Its control watches the same stream and video twice, restarting
         with guest viewing alone both times. A first visit can contact hosts the second no longer needs.

In "open", a difference found in the three runs of each side is measured again, and only what both rounds show counts.
Each variant of "watch" runs once. A variant that differs is checked up to twice more. The views are compared
against fresh baseline runs on the same streams. An unread screen or a view difference with only one fresh reading
triggers another baseline, up to two retakes in all. A host differs only when the other side never reached it on any
screen (Google's log batches leave when due). Home with the switches on is "home.on", excluded from comparison. A run that
stops short of the screens the baseline reached (no stream opened) is taken again up to twice. What still could not be
compared (a screen some runs did not reach, views without a readable baseline beside, views no run of one side could
read) is BLIND: it fails the gate, as a capture that saw nothing does. A video is read once its chat replay came (up to
20 s): Twitch's servers leave it empty in some runs, the baseline's too.

usage: python -I gates/offtour.py <serial> <twitch.apkm> <patched.apk> <out-dir> [--part open|watch|both] [--runs 3]
       [--slot OWNER]  (hold the emulator's slot a run at a time, for a run by hand)
       [--on KEY,...]  (those switches on in the open part's patched app: a check of the gate, which must then fail)
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import json
import pathlib
import queue
import re
import sys
import threading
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
FIRST_START = 10  # seconds after am start -W (~2.5 s) before the journey, on both sides: enough for once-a-day fetches
BESIDE_RETAKES = 2  # extra baselines for an unread screen or a view difference seen in just one fresh baseline
PAGE_ALIASES = {"playback": "player", "interface": "home"}
# What a screen must show to be read, by screen: a video's chat replay comes from Twitch's servers, a few seconds after
# the video (2 to 6 s, 2026-12-03), and in some runs not at all, the baseline's too (Q16).
# With every switch off, either app can still be on the blank landing screen when the first reading starts.
NEEDS = {"start": ("login_button", "sign_up_button"), "vod": ("chomment_root_view",)}
NEEDS_WAIT = 20  # seconds a screen is read again for what it needs
VOD_AD_WAIT = 60  # separate retry budget only while an ad is visible on an archive
PREROLL_COOLDOWN_S = 300  # Twitch 32.5.0 enforces a 300 s preroll spacing window after any live/VOD ad
PREROLL_COOLDOWN_PAD_S = 5
AD_PREF_RE = re.compile(r'name="lastAdCompletionTime"\s+value="(\d+)"')
# Transient loading spinner on VOD playback whose visibility depends solely on buffering timing.
TRANSIENT_VIEWS = frozenset({"android.widget.ProgressBar#overlay_progress_bar"})
# Twitch's own HLS / media CDN shards assign random shard numbers or hex hashes per session; normalize only these
# known video-delivery shard prefixes so CDN route rotation never triggers false diffs while every third-party or
# API host stays literal.
CDN_SHARDS = (
    (re.compile(r"^[a-z]{2,4}\d+\.playlist\.ttvnw\.net$"), "*.playlist.ttvnw.net"),
    (re.compile(r"^[0-9a-f]+\.j\.cloudfront\.hls\.ttvnw\.net$"), "*.j.cloudfront.hls.ttvnw.net"),
    (re.compile(r"^[0-9a-f]+\.rufio\.hls\.live-video\.net$"), "*.rufio.hls.live-video.net"),
    (re.compile(r"^video-(?:edge|weaver)\.[^.]+\..*\.ttvnw\.net$"), "video-cdn.ttvnw.net"),
    (re.compile(r"^[a-z0-9]{10,}\.cloudfront\.net$"), "*.cloudfront.net"),
)


def normalize_host(host):
    for pattern, repl in CDN_SHARDS:
        if pattern.match(host):
            return repl
    return host


def _read_ad_completion_ms(d):
    """Reads Twitch 32.5.0's latest preroll completion timestamp (ms) from shared_prefs/twitch_app_prefs.xml."""
    shell = getattr(d, "shell", None)
    pkg = getattr(d, "package", None)
    if shell is None or not pkg:
        return 0
    try:
        xml = shell("cat", f"/data/data/{pkg}/shared_prefs/twitch_app_prefs.xml")
    except Exception:
        return 0
    if not isinstance(xml, str):
        return 0
    stamps = [int(m) for m in AD_PREF_RE.findall(xml)]
    return max(stamps, default=0)


class RunResult(dict):
    """Per-screen record dict with optional prior-visit metadata (keeps dict compatibility everywhere)."""

    def __init__(self, *args, **kwargs):
        super().__init__(*args, **kwargs)
        self.prior = []


def _read_pcap_hosts(d, folder, capture):
    d.adb("emu", "network", "capture", "stop")
    pcap = folder / capture
    try:
        raw = pcap.read_bytes() if pcap.exists() else b""
    finally:
        pcap.unlink(missing_ok=True)
    captured = len(raw) >= 24
    hosts = netlog.hosts(raw) if captured else {"dns": set(), "tls": set()}
    return {k: {normalize_host(h) for h in v} for k, v in hosts.items()}, captured


class _AdTracker:
    """Shared ad-completion tracking for Recorder and FirstVisit."""

    def _init_ad_state(self, d):
        self.last_ad_monotonic = None
        self.last_ad_pref_ms = _read_ad_completion_ms(d)
        self.live_ad = False

    def inherit_ad_state(self, other):
        self.last_ad_monotonic = getattr(other, "last_ad_monotonic", None)
        self.last_ad_pref_ms = max(self.last_ad_pref_ms, getattr(other, "last_ad_pref_ms", 0))

    def note_live_ad(self, now=time.monotonic):
        self.live_ad = True
        self.last_ad_monotonic = now()

    def _advance_ad_pref(self, d):
        pref_ms = _read_ad_completion_ms(d)
        if pref_ms > self.last_ad_pref_ms:
            self.last_ad_pref_ms = pref_ms
            self.last_ad_monotonic = time.monotonic()
            return True
        return False


class Recorder(_AdTracker):
    """One run of one side: a capture per screen, read when the screen is recorded."""

    def __init__(self, t, out, label, use_views=False):
        self.t, self.out, self.label = t, out, label
        self.use_views = use_views
        self.folder = offdiff.capture_folder(t.d.serial)
        self.screens = RunResult()
        self.capture = None
        self._init_ad_state(t.d)
        self.begin()

    def begin(self):
        self.capture = f"violatv-offtour-{self.t.d.serial}-{self.label}-{len(self.screens)}.pcap"
        self.t.d.adb("logcat", "-c")
        self.t.d.adb("emu", "network", "capture", "start", self.capture)

    def record(self, name, settle=4):
        time.sleep(settle)
        d = self.t.d
        ad_seen = []
        nodes, read = read_screen(d, NEEDS.get(name, ()), use_views=self.use_views, ad_seen=ad_seen)
        views = {f"{n['class']}#{n['id']}" for n in nodes} - TRANSIENT_VIEWS
        hosts, captured = self.read_capture()
        log = d.adb("logcat", "-d")
        pid = d.shell("pidof", d.package).strip()
        pref_advanced = self._advance_ad_pref(d)
        saw_ad = bool(ad_seen) or pref_advanced or (name == "stream" and self.live_ad)
        if name == "stream" and saw_ad and self.last_ad_monotonic is None:
            self.last_ad_monotonic = time.monotonic()
        (self.out / "logs").mkdir(parents=True, exist_ok=True)
        (self.out / "logs" / f"{self.label}-{name}.log").write_text(log, encoding="utf-8")
        d.screenshot(self.out / "logs" / f"{self.label}-{name}.png")
        self.screens[name] = {"screen": views, "tls": hosts["tls"], "dns": hosts["dns"], "hosts": hosts["tls"] | hosts["dns"],
                              "exceptions": offdiff.exceptions(log, pid) if pid else set(), "captured": captured,
                              "alive": bool(pid), "read": read, "ad": saw_ad}
        print(f"    {self.label} {name}: {len(views)} views, {len(hosts['tls'])} TLS hosts"
              f"{', ad' if saw_ad else ''}"
              f"{'' if pid else ', not running'}{'' if read else ', unread' if not nodes else ', without ' + ' '.join(NEEDS[name])}",
              flush=True)
        self.begin()

    def read_capture(self):
        return _read_pcap_hosts(self.t.d, self.folder, self.capture)

    def close(self):
        self.t.d.adb("emu", "network", "capture", "stop")
        (self.folder / self.capture).unlink(missing_ok=True)

    def restart(self, *, switching=False):
        """Only a batch actually sent while switching counts toward the preceding .on screen."""
        if switching:
            hosts, _ = self.read_capture()
            sent = hosts["tls"] & BATCHED_HOSTS
            self.screens["stream.on"]["tls"].update(sent)
            self.screens["stream.on"]["hosts"].update(sent)
        else:
            self.close()
        self.begin()


HEX_ID = re.compile(r"0x[0-9a-fA-F]+")


def _view_server_nodes(d):
    """Reads the active app window via Android's ViewServer (~0.2 s, never hangs on live chat).
    React Native assigns dynamic per-mount hex tags (0x2CE, 0x2056) as mID; normalize those to "" just as
    uiautomator does while keeping all named Android R.id.* resources intact."""
    if not d.view_server():
        return []
    handle, title = d.focus()
    if not handle or d.package not in title:
        return []
    nodes = tour.check.view_nodes(tour.check.parse_views(d.view_command(f"DUMP {handle}")))
    for n in nodes:
        if HEX_ID.fullmatch(n.get("id", "")):
            n["id"] = ""
    return nodes


def read_screen(d, needs, wait=NEEDS_WAIT, sleep=time.sleep, use_views=False, ad_seen=None):
    """(nodes, read): reads the screen's views via ViewServer when [use_views] (the watch part: both sides are
    ViolaTV on the same debuggable emulator, so ViewServer gives identical class names in ~0.2 s without hanging
    on flowing live chat), or via uiautomator otherwise. Retries up to [wait] while none of [needs] shows.
    A visible archive preroll has a separate bounded wait and cannot itself confirm a replay."""
    step = 1.5 if use_views else 3
    waited = ad_waited = 0
    while True:
        nodes = _view_server_nodes(d) if use_views else d.nodes(tries=3)[1]
        if ad_seen is not None and any(tour.ad_overlay(n) for n in nodes):
            ad_seen.append(True)
        if needs == NEEDS["vod"] and any(tour.ad_overlay(n) for n in nodes):
            # The replay begins after the preroll. Keep recording the whole break, including its traffic.
            if ad_waited >= VOD_AD_WAIT:
                return nodes, False
            ad_waited += step
        elif nodes and (not needs or any(n["id"] in needs for n in nodes)):
            return nodes, True
        elif (not nodes and not use_views) or waited >= wait:
            return nodes, False
        else:
            waited += step
        sleep(step)


def compared(runs, name):
    """Whether [name] is compared: a run that reached it only with the switches still on (".on", the variant's Home)
    takes it out, since it is meant to differ there."""
    return not name.endswith(".on") and not any(f"{name}.on" in r and name not in r for r in runs)


# Batched telemetry and cached integrity-token hosts (DEV-12) whose TLS handshake occurs once on .on and is reused after switches turn off.
BATCHED_HOSTS = frozenset({
    "firebaselogging.googleapis.com",
    "firebaselogging-pa.googleapis.com",
    "passport.twitch.tv",
})


def compare(side_a, side_b, current=None, anywhere=False):
    """{screen: differences} between two sides' runs ([{screen: record}]), over the screens both reached in every
    run; a screen one side reached in every run and the other in none is a difference too. With [current] (the
    baseline runs of side A taken beside side B's, on the same streams) the views are compared ONLY against [current]
    (never mixed with earlier baselines, which watched other streams). With [anywhere], a host counts only when the
    other side's runs never reached it on any compared screen (plus BATCHED_HOSTS on .on screens for DEV-12)."""
    result = {}
    runs = side_a + side_b
    names = {n for n in set().union(*(r.keys() for r in runs)) if compared(runs, n)}
    for name in sorted(names):
        a = [dict(r[name], hosts=run_hosts(r, names)) if anywhere else r[name] for r in side_a if name in r]
        b = [dict(r[name], hosts=run_hosts(r, names, include_batched_on=True)) if anywhere else r[name] for r in side_b if name in r]
        if len(a) == len(side_a) and not b or len(b) == len(side_b) and not a:
            result[name] = {"reached": {"onlyA": bool(a), "onlyB": bool(b)}}
            continue
        if len(a) < len(side_a) or len(b) < len(side_b):
            continue  # not compared: unseen() tells
        found = offdiff.compare(a, b, [k for k in KINDS if k != "screen"])
        if views_comparable(a, b, current, name):
            a_views = [r[name] for r in current if name in r] if current is not None else a
            found.update(offdiff.compare(*read_runs(a_views, b), ["screen"]))
        found = {kind: {("onlyA" if side == "onlyOriginal" else "onlyB"): items for side, items in d.items() if items}
                 for kind, d in found.items()}
        found = {kind: d for kind, d in found.items() if d}
        if found:
            result[name] = found
    return result


def run_hosts(run, names=None, include_batched_on=False):
    """Every host a run reached or looked up on compared screens [names] (or all screens if [names] is None),
    plus BATCHED_HOSTS from .on screens when [include_batched_on] is set."""
    hosts = set()
    for screen_name, s in run.items():
        if names is None or screen_name in names:
            hosts |= s["hosts"]
        elif include_batched_on and screen_name.endswith(".on"):
            hosts |= (s["hosts"] & BATCHED_HOSTS)
    return hosts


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
        who = "either side" if side == "both" else f"the {side}"
        lines.append(f"{name}: no run of {who} could be read (uiautomator/view server gave up, or {' '.join(NEEDS.get(name, ())) or 'what it needs'} "
                     "did not come), so the views were not compared")
    for name, count in unread_beside(side_a, side_b, current).items():
        prefix = f"{count} views differ from earlier baselines', and " if count else ""
        lines.append(f"{name}: {prefix}the baseline taken beside the variant "
                     "could not be read there, so the views were not compared")
    return lines


def unread_side(side_a, side_b):
    """{screen: "baseline", "variant", or "both"} where every run reached the screen and at least one side had no
    readable run, so compare() left the views out."""
    found = {}
    runs = side_a + side_b
    for name in sorted(n for n in set().union(*(r.keys() for r in runs)) if compared(runs, n)):
        a = [r[name] for r in side_a if name in r]
        b = [r[name] for r in side_b if name in r]
        if len(a) < len(side_a) or len(b) < len(side_b):
            continue
        read_a, read_b = read_runs(a, b)
        if not read_a and not read_b:
            found[name] = "both"
        elif bool(read_a) != bool(read_b):
            found[name] = "variant" if read_a else "baseline"
    return found


def unread_beside(side_a, side_b, current):
    """{screen: count of views differing from earlier baselines (or 0)} where no baseline run beside the variant
    ([current]) could be read while the variant could, so compare() left the views out."""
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
        if read_b and not any(r[name]["read"] for r in current if name in r):
            diff_count = 0
            if read_a:
                views = offdiff.compare(read_a, read_b, ["screen"])["screen"]
                diff_count = len(views["onlyOriginal"]) + len(views["onlyPatched"])
            found[name] = diff_count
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
    """A run that recorded no screens, left any screen without a capture, or saw none of Twitch's own traffic."""
    problems = []
    for label, rs in runs.items():
        for i, r in enumerate(rs):
            if not r:
                problems.append(f"{label} run {i}: recorded no screens")
            elif "start" in r and not r["start"]["read"]:
                problems.append(f"{label} run {i}: the signed-out start screen did not open")
            elif any(not s.get("captured", True) for s in r.values()):
                missing_cap = sorted(k for k, s in r.items() if not s.get("captured", True))
                problems.append(f"{label} run {i}: no capture on {', '.join(missing_cap)}")
            elif not set(offdiff.CERTAIN) <= set().union(*(s["tls"] for s in r.values())):
                problems.append(f"{label} run {i}: no {', '.join(offdiff.CERTAIN)} in any capture")
    return problems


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


def _wait_out_stream_ad(t, rec, limit=35, sleep=time.sleep):
    """If Twitch is currently playing an unblocked preroll ad on the live stream (offtour runs with ads.* switches off),
    waits up to [limit] seconds for the preroll break to finish and resets [rec]'s capture window before recording
    `stream` and `stream.controls`. Otherwise the 4 s baseline `visit` records mid-ad (missing live controls SVGs and
    killing the app before Twitch records a completed ad break, which then triggers a VOD preroll ad on baseline only),
    whereas a 30+ s settings-page `switch_off` finishes after the preroll ad."""
    read_nodes = getattr(t, "view_nodes", None) if getattr(t, "views_available", False) else getattr(t, "ui", None)
    if read_nodes is None:
        return False
    waited = 0
    saw_ad = False
    while waited < limit:
        nodes = read_nodes() or []
        if not any(tour.ad_overlay(n) for n in nodes):
            break
        saw_ad = True
        sleep(2)
        waited += 2
    if saw_ad:
        note = getattr(rec, "note_live_ad", None)
        if note is not None:
            note()
        rec.restart()
    return saw_ad


def _wait_out_preroll_cooldown(d, rec, sleep=time.sleep, now=time.monotonic, wall=time.time):
    """Waits out Twitch 32.5.0's 300 s preroll spacing window before opening a VOD so prior live/VOD ads never
    suppress VOD ad requests (VAST_AD_INELIGIBLE_SPACING). Always restarts capture before opening the VOD so
    waited and non-waited runs record the exact same VOD window."""
    pref_ms = _read_ad_completion_ms(d)
    if pref_ms > getattr(rec, "last_ad_pref_ms", 0):
        rec.last_ad_pref_ms = pref_ms
    pref_rem = max(0.0, PREROLL_COOLDOWN_S - max(0.0, wall() - pref_ms / 1000.0)) if pref_ms > 0 else 0.0
    last_mono = getattr(rec, "last_ad_monotonic", None)
    mono_rem = max(0.0, PREROLL_COOLDOWN_S - max(0.0, now() - last_mono)) if last_mono is not None else 0.0
    rem = max(pref_rem, mono_rem)
    if rem > 0.0:
        sleep(rem + PREROLL_COOLDOWN_PAD_S)
    rec.restart()
    return rem > 0.0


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
        if t.player is None or tour.find_player(t.ui(prefer_views=True)) is None:
            t.open_stream()
        # What was reached while the switches were still on (a chat line's pronouns looked up before the tap) is not
        # what they left behind: the stream's hosts are those of the 8 seconds after.
        rec.restart(switching=True)
        _wait_out_stream_ad(t, rec)
        rec.record("stream", settle=8)
    else:
        _wait_out_stream_ad(t, rec)
        rec.record("stream", settle=2)
    if t.show_controls():
        rec.record("stream.controls", settle=0)
        t.resume()
    if not t.to_live_channels() or not t.tap(ids=("streamer_avatar",), why="the first live channel's page", wait=6):
        return
    rec.record("channel")
    if t.tap(texts=("Clips", "クリップ"), why="the channel's clips tab", wait=4) and open_first_clip(t):
        t.dismiss_prompts()
        rec.record("clip")
        t.d.key("KEYCODE_BACK")
        time.sleep(2)
    direct_vod = getattr(t, "direct_vod", None)
    if direct_vod:
        _wait_out_preroll_cooldown(t.d, rec)
        t.d.start("-a", "android.intent.action.VIEW", "-d", f"https://www.twitch.tv/videos/{direct_vod}", "-p", t.d.package)
        time.sleep(8)
        t.dismiss_prompts()
        rec.record("vod")  # read once its chat replay came (NEEDS)
    elif t.tap(texts=("Videos", "動画", "ビデオ"), why="the channel's videos tab", wait=4):
        _wait_out_preroll_cooldown(t.d, rec)
        if t.tap(ids=("vod_thumbnail", "duration_text"), why="the channel's first video", wait=10):
            t.dismiss_prompts()
            rec.record("vod")  # read once its chat replay came (NEEDS)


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


def switches_that_redraw():
    """Switches whose toggle changes row heights on their settings page (sub-controls choices/checks/lists, or preset membership)."""
    if not tour.REGISTRY.is_file():
        return set()
    text = tour.REGISTRY.read_text(encoding="utf-8")
    found = set()
    for block in re.split(r'\n\s+id = "', text)[1:]:
        body = block.split("\n    )", 1)[0]
        if any(token in body for token in ("choices =", "checks =", "lists =")):
            found.add(block.split('"', 1)[0])
    for preset_block in re.split(r"Preset\(", text)[1:]:
        body = preset_block.split("\n    )", 1)[0]
        found.update(re.findall(r'"([a-z_]+\.[a-z0-9_]+)"', body))
    return found


def page_switcher(index, keys, titles):
    """Opens ViolaTV's settings page [index] over the stream and taps each of [keys] that shows on, then goes back;
    returns the keys it did not find (left on)."""
    redrawing = switches_that_redraw()

    def switch_off(t):
        t.d.start("-n", f"{t.d.package}/{tour.SETTINGS_ENTRY}", "--ei", tour.EXTRA + "group", index)
        time.sleep(2)
        left, turned, already, seen = set(keys), [], [], set()
        opened = set()
        # Up to 40 scrolls: a tap is no scroll, and a page of 30 switches spent 40 readings on taps and scrolls before
        # its last five rows came (the player page, 2026-12-03). Each reading taps plain switches that cannot shift row
        # heights and stops to re-read immediately after any switch whose sub-controls or preset row could shift heights.
        scrolls = 0
        while left and scrolls < 40:
            # uiautomator's reading alone: the view server's, where uiautomator can't read (a tap redrawing the page),
            # has no row checkable (2026-12-03: 2 of the player page's 30 turned off).
            nodes = t.d.nodes(tries=3)[1]
            # The screen's size from what is on it: over a stream the player page turned to landscape (its "landscape"
            # switch on), the page with it (2026-12-03: 2400 by 1080, and a swipe from y 1700 moved nothing).
            width = max((n["bounds"][2] for n in nodes), default=1080)
            height = max((n["bounds"][3] for n in nodes), default=2400)
            visible_rows = [(key, node) for key, node in switch_rows(nodes, titles)
                            if key in left and (node["bounds"][1] + node["bounds"][3]) // 2 < height - 150]
            if visible_rows:
                for key, node in visible_rows:
                    if key not in left:
                        continue
                    left.discard(key)
                    if node["checked"]:
                        t.d.tap(node, f"turning {key} off")
                        turned.append(key)
                        time.sleep(0.3)
                        if key in redrawing:
                            break
                    else:
                        already.append(key)
                continue
            # Opening the next card closes the previous one. Finish all its visible switches first.
            header = tour.next_panel(nodes, opened)
            if header:
                t.d.tap(header, "opening settings section")
                time.sleep(0.8)
                continue
            texts = tuple(n["text"] for n in nodes if n["text"])
            if texts in seen:
                break
            seen.add(texts)
            drag(t, width // 2, height * 7 // 10, height * 45 // 100)
            scrolls += 1
            time.sleep(0.6)
        print(f"    page {index}: turned off {len(turned)}" + (f"; already off: {', '.join(already)}" if already else "")
              + (f"; not found: {', '.join(sorted(left))}" if left else ""), flush=True)
        t.d.key("KEYCODE_BACK")
        time.sleep(2)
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
        if not write():
            return False
        # A bound service can start a process with the old settings between force-stop and the write.
        # Stop that process too, so the initialization launch reads the settings just written.
        t.d.shell("am", "force-stop", PACKAGE)
        return first_start(t, None)
    finally:
        t.d.shell("svc", "wifi", "disable")


def one_run(serial, out, label, install, settings, journey, use_views=False, direct_channel=None, direct_vod=None):
    """Installs (or clears) a side with [settings] ({key: on} or None for the original), runs [journey], returns its screens."""
    t = tour_for(serial, out)
    t.direct_channel, t.direct_vod = direct_channel, direct_vod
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
    rec = Recorder(t, out, label, use_views=use_views)
    try:
        journey(t, rec)
    finally:
        rec.close()
        if t.d.port:
            t.d.adb("forward", "--remove", f"tcp:{t.d.port}")
            t.d.port = None
        t.d.shell("svc", "wifi", "enable")
        t.d.shell("am", "force-stop", PACKAGE)
    return rec.screens


class Worker:
    """One emulator driving offtour runs, staging APKs on-device once and reusing patched installs via pm clear."""

    def __init__(self, serial, apkm, patched, out, slot_owner, direct_channel=None, direct_vod=None):
        self.serial, self.apkm, self.patched, self.out = serial, apkm, patched, out
        self.direct_channel, self.direct_vod = direct_channel, direct_vod
        self.out.mkdir(parents=True, exist_ok=True)
        self.turns = slot.Turns(serial if slot_owner else None, slot_owner)
        self.has_patched = False
        self._installers = None
        self._cleanup_stage = None

    def _ensure_staged(self):
        if self._installers is None:
            self._installers, self._cleanup_stage = offdiff._stage_installers(self.serial, self.apkm, self.patched, self.out)
        return self._installers

    def install_original(self):
        self.has_patched = False
        return self._ensure_staged()["original"]()

    def install_patched(self):
        self.has_patched = self._ensure_staged()["patched"]()
        return self.has_patched

    def clear_or_install_patched(self):
        if self.has_patched:
            out = offdiff.adb(self.serial, "shell", "pm", "clear", PACKAGE)
            if "Success" in out:
                return True
        return self.install_patched()

    def run(self, label, install, settings, journey, use_views=False):
        with self.turns.turn() as fresh:
            if emulator.refresh(self.serial) or fresh:
                self.has_patched = False
                self._installers = None
                self._cleanup_stage = None
            offdiff.adb(self.serial, "root")
            offdiff.adb(self.serial, "wait-for-device")
            return one_run(self.serial, self.out, label, install, settings, journey, use_views=use_views,
                           direct_channel=self.direct_channel, direct_vod=self.direct_vod)

    def cleanup(self, slot_owner):
        if self.turns.since is not None or not slot_owner:
            if self._cleanup_stage is not None:
                self._cleanup_stage()
                self._cleanup_stage = None
            offdiff.adb(self.serial, "uninstall", PACKAGE)
        self.turns.close()


def resolve_pages(raw):
    """Resolves comma-separated --pages (accepting Registry Group names playback/interface as player/home)
    into (ordered subset of tour.GROUPS, include_restart, unknown_names)."""
    if not raw:
        return list(tour.GROUPS), True, []
    requested = [PAGE_ALIASES.get(p.strip().lower(), p.strip().lower()) for p in raw.split(",") if p.strip()]
    valid = set(tour.GROUPS) | {"restart"}
    unknown = [p for p in requested if p not in valid]
    wanted = set(requested)
    return [p for p in tour.GROUPS if p in wanted], ("restart" in wanted), unknown


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("serial", help="one emulator serial, or comma-separated serials for parallel execution")
    parser.add_argument("apkm")
    parser.add_argument("patched")
    parser.add_argument("out")
    parser.add_argument("--part", default="both", choices=("open", "watch", "both"))
    parser.add_argument("--runs", type=int, default=3)
    parser.add_argument("--slot")
    parser.add_argument("--pages", help="only these settings pages, by name (watch)")
    parser.add_argument("--on", default="", help="switches on in the patched app of the open part (a check of the gate)")
    parser.add_argument("--watch-keep-on", default="", help="switches NOT turned off during watch (a canary check of the gate)")
    parser.add_argument("--known", default=str(KNOWN))
    a = parser.parse_args(argv[1:])
    if a.part in ("watch", "both"):
        _, _, unknown_pages = resolve_pages(a.pages)
        if unknown_pages:
            print(f"G6 tour: unknown --pages {', '.join(unknown_pages)}, so nothing was compared")
            return 2
    serials = [s.strip() for s in a.serial.split(",") if s.strip()]
    out = pathlib.Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    for s in serials:
        if not pairwise.online(s):
            print(f"G6 tour: no device {s}, so nothing was compared")
            return 2
    direct_channel, direct_vod = tour.public_live_target(finished=True) if a.part in ("watch", "both") else (None, None)
    workers = [Worker(s, a.apkm, a.patched, out if len(serials) == 1 else out / f"worker-{i}", a.slot,
                      direct_channel=direct_channel, direct_vod=direct_vod)
               for i, s in enumerate(serials)]
    keys = pairwise.switches()
    report, failures, found, parts = {}, 0, [], []

    def run_open_round(pool_workers, prefix=""):
        on_settings = {k: True for k in a.on.split(",") if k}
        buckets = [[] for _ in pool_workers]
        for i in range(a.runs):
            buckets[i % len(pool_workers)].append(i)
        active = [(w, b) for w, b in zip(pool_workers, buckets) if b]

        def drive(w, indices):
            got = {}
            for i in indices:
                orig = w.run(f"original{prefix}-{i}", w.install_original, None, journey_open)
                pat = w.run(f"patched{prefix}-{i}", w.install_patched, on_settings, journey_open)
                got[i] = (orig, pat)
            return got

        by_idx = {}
        if len(active) <= 1:
            for w, b in active:
                by_idx.update(drive(w, b))
        else:
            with ThreadPoolExecutor(max_workers=len(active)) as pool:
                futs = [pool.submit(drive, w, b) for w, b in active]
                for fut in futs:
                    by_idx.update(fut.result())
        return {
            "original": [by_idx[i][0] for i in range(a.runs)],
            "patched": [by_idx[i][1] for i in range(a.runs)],
        }

    def run_open(pool_workers):
        runs = run_open_round(pool_workers)
        unseen_open = blind(runs) + unseen(runs["original"], runs["patched"])
        differences = compare(runs["original"], runs["patched"])
        if differences:
            again = run_open_round(pool_workers, "-2")
            unseen_open += blind(again) + unseen(again["original"], again["patched"])
            differences = agreed(differences, compare(again["original"], again["patched"]))
        return {"compared": "the store's APKM (A) with ViolaTV, every switch off (B)", "blind": unseen_open,
                "differences": differences,
                "screens": {label: [sorted(r) for r in rs] for label, rs in runs.items()},
                "hosts": hosts_by_screen(runs)}

    try:
        if a.part in ("open", "both"):
            open_rep = run_open(workers)
            report["open"] = open_rep
            failures += len(open_rep["blind"])
            print_differences("open", open_rep["differences"], open_rep["blind"])
            found += [signature("open", *item) for item in walk(open_rep["differences"])]
            parts.append("open")
        if a.part in ("watch", "both"):
            report["watch"] = _run_watch(a, workers, keys)
        if a.part in ("watch", "both"):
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
    finally:
        for w in workers:
            w.cleanup(a.slot)
    (out / "offtour.json").write_text(json.dumps(report, indent=2, default=sorted) + "\n", encoding="utf-8")
    print("G6 tour", "FAIL" if failures else "PASS", failures)
    return 1 if failures else 0


def _build_watch_tasks(a, keys, titles):
    restart = needs_restart()
    base = {SIGNED_OUT: True}
    keep_on = {k.strip() for k in a.watch_keep_on.split(",") if k.strip()}
    pages, include_restart, _ = resolve_pages(a.pages)
    tasks = []
    for page in pages:
        live = [k for k in keys if group_of(k) == page and k not in restart and k != SIGNED_OUT]
        if not live:
            continue
        to_turn_off = [k for k in live if k not in keep_on]
        settings = dict(base, **{k: True for k in live})
        switcher = page_switcher(tour.GROUPS.index(page), to_turn_off, titles)
        tasks.append(("page", page, settings, switcher, live))
    if include_restart:
        every = {k: True for k in keys}
        tasks.append(("restart", "restart", every, None, keys))
    return tasks, keep_on


def _task_journey(keys, keep_on, visit, kind, switcher, warm_after_restart=False):
    if kind == "page":
        return lambda t, rec, s=switcher: journey_watch(t, rec, s, on=True)

    def restarted(t, rec):
        label = getattr(rec, "label", "")
        if hasattr(rec, "close"):
            rec.close()
        prior = FirstVisit(t.d, label=f"{label}-prior" if label else "")
        try:
            journey_watch(t, prior)
        finally:
            prior.close()
        if not prior.video:
            return  # No first visit. complete() retries, and blind() rejects an empty run.
        write_back = lambda: pairwise.write_settings(
            t.d.serial, keys, [k == SIGNED_OUT or k in keep_on for k in keys], t.out)
        if not start_again(t, write_back):
            sys.exit("could not write the settings back")
        priors = [prior.summary("on" if warm_after_restart else "guest")]
        last_visit = prior
        if warm_after_restart:
            # Match the baseline's unblocked first-visit ad/VAES exposure before measuring the reopened replay.
            after = FirstVisit(t.d, label=f"{label}-after-restart" if label else "")
            after.inherit_ad_state(prior)
            try:
                journey_watch(t, after)
            finally:
                after.close()
            if not after.video:
                return
            if not start_again(t, write_back):
                sys.exit("could not restart after warming")
            priors.append(after.summary("after_restart"))
            last_visit = after
        inherit = getattr(rec, "inherit_ad_state", None)
        if inherit is not None:
            inherit(last_visit)
        if hasattr(rec.screens, "prior"):
            rec.screens.prior = priors
        rec.restart()
        journey_watch(t, rec, visit)
    return restarted


def _run_watch(a, workers, keys):
    """Keep first visits and post-restart replays in separate comparisons, including all retakes."""
    titles, _ = tour.titles()
    tasks, keep_on = _build_watch_tasks(a, keys, titles)
    visit = page_switcher(0, [], titles)
    report = {"compared": "Guest viewing alone (A) against each group switched on and then off (B). "
                          "For restart, both sides complete an unblocked prior visit and wait out Twitch's 300 s preroll cooldown before measuring the reopening.",
              "blind": [], "baselines": {}, "variants": {}}
    for kind in ("page", "restart"):
        group = [task for task in tasks if task[0] == kind]
        if not group:
            continue
        # The negative control (--watch-keep-on) is deliberately kept on only in B.
        if kind == "restart":
            control = _task_journey(keys, set(), visit, "restart", None)
            prefix = "base-restart"
        else:
            control = lambda t, rec: journey_watch(t, rec, visit)
            prefix = "base"
        unseen_base, baseline_runs, variants = _watch_group(a, workers, keys, group, keep_on, visit, control, prefix)
        report["blind"].extend(f"{kind} {line}" for line in unseen_base)
        report["baselines"][kind] = {
            "screens": [sorted(r) for r in baseline_runs],
            "hosts": hosts_by_screen({"baseline": baseline_runs})["baseline"],
            "ads": [run_ads(r) for r in baseline_runs],
        }
        report["variants"].update(variants)
    return report


def _watch_group(a, workers, keys, tasks, keep_on, visit, base_journey, prefix):
    """Run this group's controls and first variants on the shared queue, then check persistent differences."""
    base = {SIGNED_OUT: True}
    init_q = queue.Queue()
    for i in range(a.runs):
        init_q.put(("base", i))
    for task in tasks:
        init_q.put(("first", task))

    lock = threading.Lock()
    base_by_idx = {}
    first_by_name = {}

    def make_journey(kind, switcher):
        return _task_journey(keys, keep_on, visit, kind, switcher, warm_after_restart=(kind == "restart"))

    def drain_initial(w):
        while True:
            try:
                tag, payload = init_q.get_nowait()
            except queue.Empty:
                break
            if tag == "base":
                i = payload
                res = w.run(f"{prefix}-{i}", w.clear_or_install_patched, base, base_journey, use_views=True)
                with lock:
                    base_by_idx[i] = res
            else:
                kind, name, settings, switcher, _ = payload
                label = f"page-{name}" if kind == "page" else "restart"
                res = w.run(f"{label}-0", w.clear_or_install_patched, settings, make_journey(kind, switcher), use_views=True)
                with lock:
                    first_by_name[name] = res

    if len(workers) == 1:
        drain_initial(workers[0])
    else:
        with ThreadPoolExecutor(max_workers=len(workers)) as pool:
            futs = [pool.submit(drain_initial, w) for w in workers]
            for fut in futs:
                fut.result()

    baseline = [base_by_idx[i] for i in range(a.runs)]
    reached = set().union(*baseline) if baseline else set()
    short_bases = [i for i, r in enumerate(baseline) if missing(r, reached)]
    if short_bases:
        retake_q = queue.Queue()
        for i in short_bases:
            retake_q.put(i)

        def drain_base_retakes(w):
            while True:
                try:
                    i = retake_q.get_nowait()
                except queue.Empty:
                    break
                fixed = complete(
                    lambda n, idx=i: w.run(f"{prefix}-{idx}-again-{n}", w.clear_or_install_patched, base, base_journey, use_views=True),
                    reached,
                    first=baseline[i],
                )
                with lock:
                    baseline[i] = fixed

        if len(workers) == 1:
            drain_base_retakes(workers[0])
        else:
            with ThreadPoolExecutor(max_workers=min(len(workers), len(short_bases))) as pool:
                futs = [pool.submit(drain_base_retakes, w) for w in workers[:len(short_bases)]]
                for fut in futs:
                    fut.result()

    reference = set.intersection(*(set(r) for r in baseline)) if baseline else set()
    unseen_base = [f"baseline run {i}: did not reach {', '.join(sorted(missing(r, reached)))}"
                   for i, r in enumerate(baseline) if missing(r, reached)]
    unseen_base += blind({"baseline": baseline})

    variants = {}
    work_q = queue.Queue()
    for task in tasks:
        work_q.put(task)

    def run_on_worker(w):
        def w_run(label, install, settings, journey):
            return w.run(label, install, settings, journey, use_views=True)

        def base_again(label):
            return complete(lambda n: w_run(f"base-by-{label}" + (f"-again-{n}" if n else ""),
                                            w.clear_or_install_patched, base, base_journey), reference)

        idle_peer = next((peer for peer in workers if peer is not w), None) if len(tasks) == 1 and len(workers) >= 2 else None
        peer_base_again = None
        if idle_peer is not None:
            def peer_base_again(label):
                return complete(lambda n: idle_peer.run(f"base-by-{label}" + (f"-again-{n}" if n else ""),
                                                        idle_peer.clear_or_install_patched, base, base_journey, use_views=True),
                                reference)

        while True:
            try:
                kind, name, settings, switcher, switched = work_q.get_nowait()
            except queue.Empty:
                break
            label = f"page-{name}" if kind == "page" else "restart"
            res = measure_variant(w_run, label, w.clear_or_install_patched, settings, make_journey(kind, switcher),
                                  baseline, switched, base_again, reference,
                                  first_run=first_by_name.get(name), parallel_base_again=peer_base_again)
            with lock:
                variants[name] = res

    if len(workers) == 1:
        run_on_worker(workers[0])
    else:
        with ThreadPoolExecutor(max_workers=len(workers)) as pool:
            futs = [pool.submit(run_on_worker, w) for w in workers]
            for fut in futs:
                fut.result()
    ordered = {name: variants[name] for _, name, *_ in tasks if name in variants}
    return unseen_base, baseline, ordered


def measure_variant(run, label, install, settings, journey, baseline, switched, base_again, reference,
                    first_run=None, parallel_base_again=None):
    """The variant once; when it differs, a baseline run and two variant runs more, side by side, so a stream that
    changed since the baseline (another channel on top of Browse) shows on both sides; only what all three runs of
    the variant show against all the baseline's counts, and the views only against the baseline taken beside them.
    Retake a short run (complete()), an unread baseline, or a screen difference based on a single fresh reading.
    What still could not be compared is blind."""
    take = lambda i: complete(lambda n: run(f"{label}-{i}" + (f"-again-{n}" if n else ""), install, settings, journey),
                              reference, first=(first_run if i == 0 else None))
    once = [take(0)]
    differences, unseen_now = compare(baseline, once, anywhere=True), []
    if differences or unread_side(baseline, once):
        # Confirm with a second variant run first: if the first run's single-run transient host/view noise
        # vanishes across 2 runs (and both read cleanly), no 3-run difference can exist, saving base_again + take(2).
        once.append(take(1))
        differences = compare(baseline, once, anywhere=True)
        if differences or unread_side(baseline, once):
            if parallel_base_again is not None:
                with ThreadPoolExecutor(max_workers=2) as pool:
                    base_fut = pool.submit(parallel_base_again, label)
                    take2_fut = pool.submit(take, 2)
                    now = [base_fut.result()]
                    once.append(take2_fut.result())
            else:
                now = [base_again(label)]
                once.append(take(2))
            for attempt in range(BESIDE_RETAKES + 1):
                differences = compare(baseline + now, once, now, anywhere=True)
                # A Turbo animation can appear in just one baseline. Check a second readable screen on
                # the same stream before reporting a difference. Keep earlier streams out of view checks.
                single = any("screen" in diff and sum(r.get(name, {}).get("read", False) for r in now) == 1
                             for name, diff in differences.items())
                if attempt == BESIDE_RETAKES or not (single or unread_beside(baseline + now, once, now)):
                    break
                now.append(base_again(f"{label}-{attempt + 2}"))
            unseen_now = unseen(baseline + now, once, now) + blind({"beside": now})
        else:
            unseen_now = unseen(baseline, once)
    else:
        unseen_now = unseen(baseline, once)
    unseen_now += blind({"variant": once})
    unseen_now += [f"run {i}: not turned off, not found on the page: {', '.join(r['stream.on']['left on'])}"
                   for i, r in enumerate(once) if r.get("stream.on", {}).get("left on")]
    print_differences(f"watch {label}", differences, unseen_now)  # as it goes: the whole part takes hours
    return {"switches": switched, "runs": len(once), "differences": differences, "blind": unseen_now,
            "hosts": hosts_by_screen({"variant": once}), "screens": [sorted(r) for r in once],
            "ads": [run_ads(r) for r in once]}


class FirstVisit(_AdTracker):
    """Confirm the same video screen as on the measured pass, recording prior-visit hosts and ad state without
    mixing them into the measured run's screens."""

    def __init__(self, device, label=""):
        self.device = device
        self.label = label
        self.video = False
        self.vod_ad = False
        self.tls = set()
        self.dns = set()
        self.captured = False
        self._init_ad_state(device)
        self._capture = None
        self._folder = offdiff.capture_folder(device.serial) if label and hasattr(device, "adb") else None
        self._begin()

    def _begin(self):
        if self._folder is None:
            return
        self._capture = f"violatv-offtour-{self.device.serial}-{self.label}-{int(time.monotonic() * 1000)}.pcap"
        self.device.adb("emu", "network", "capture", "start", self._capture)

    def _collect(self):
        if self._folder is None or not self._capture:
            return
        hosts, captured = _read_pcap_hosts(self.device, self._folder, self._capture)
        self._capture = None
        if captured:
            self.captured = True
            self.tls |= hosts["tls"]
            self.dns |= hosts["dns"]

    def record(self, name, settle=4):
        time.sleep(settle)
        if name == "vod":
            ad_seen = []
            if self.label:
                _, self.video = read_screen(self.device, NEEDS[name], use_views=True, ad_seen=ad_seen)
            else:
                _, self.video = read_screen(self.device, NEEDS[name], use_views=True)
            if self._advance_ad_pref(self.device):
                self.vod_ad = True
            elif ad_seen:
                self.vod_ad = True
                self.last_ad_monotonic = time.monotonic()
        elif self._advance_ad_pref(self.device) and name == "stream":
            self.live_ad = True
        self._collect()
        self._begin()

    def restart(self):
        self._collect()
        self._begin()

    def close(self):
        self._collect()

    def summary(self, phase):
        return {
            "phase": phase,
            "video": self.video,
            "captured": self.captured,
            "ads": {"live": self.live_ad, "vod": self.vod_ad},
            "tls": sorted(self.tls),
            "dns": sorted(self.dns),
        }


def run_ads(run):
    """Per-run ad-occurrence and prior-visit summary written to offtour.json."""
    out = {
        "live": bool(run.get("stream", {}).get("ad", False) or run.get("stream.on", {}).get("ad", False)),
        "vod": bool(run.get("vod", {}).get("ad", False)),
    }
    prior = getattr(run, "prior", None)
    if prior:
        out["prior"] = prior
    return out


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
