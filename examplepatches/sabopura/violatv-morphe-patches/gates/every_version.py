"""Gate S3 (before a release): every Twitch version on this computer takes ViolaTV cleanly.

Twitch updates on its own and Morphe Manager can force ViolaTV onto a version it does not declare, so the
patches must hold on every version here, not only the two declared (gate S2). For each APKM in the folder, oldest
first, this patches Twitch with every patch (with Morphe's --force on a version ViolaTV does not declare, as a
viewer forcing it would), then checks:
  * patching ends cleanly and the app holds the ledger of that version, naming every feature the newest version's
    ledger names (applied or left out): a feature whose target misses is left out, never half applied;
  * G2: ART's verifier finds nothing worse in the patched code than in the original;
  * the app installs and starts, ViolaTV's start hook runs once and logs the ledger of that version, and nothing
    crashes, fails to verify or stops answering;
  * a live channel opened by link really plays: the stream screen holds Twitch's video container, and the app's media
    session says PLAYING with its position moving on (a login or landing screen, or a stalled player, fails); nothing
    crashes, stops answering or starts again. Some older versions send a viewer who is not signed in to Twitch's
    sign-in screen: when the patched app shows it, the original Twitch of that version opens the same link, and only
    if it shows the sign-in screen too is the stream marked "not checked" (counted and printed at the end) rather than
    failed. A declared version must be seen playing, "not checked" fails it, and a run on the emulator where no version
    was seen playing fails (Q6-W3);
  * no applied feature hits an error (self-repair turns it off): its target matched, but the code around it
    differs from what the extension expects.
The emulator's slot is taken for one version at a time and given back between them, so other worktrees can use
the emulator during the hour this takes. Patching needs no emulator and happens outside the slot.
A run that checks nothing fails: no APKM in the folder, no --serial (without --patch-only), a version in --only that
is not in the folder, or the newest version failing to patch (its ledger names the features every other must name).

usage: python -I gates/every_version.py <versions.json> <apks-dir> <out-dir> --serial <serial>
                                       [--only <version,...>] [--patch-only]
Writes <out-dir>/every-version.json and every-version.md (one row per version).
"""
import argparse
from concurrent.futures import ThreadPoolExecutor
import json
import os
import pathlib
import queue
import re
import subprocess
import sys
import threading
import time
import urllib.request
import zipfile

GATES = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(GATES))
import emulator  # noqa: E402
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)
import slot  # noqa: E402
import smoke  # noqa: E402
import versions  # noqa: E402

# Twitch's web client ID, which its own site sends with every public query (no account).
PUBLIC_CLIENT = "kimne78kx3ncx6brgo4mv6wki5h1ko"
FAILED_FEATURE = re.compile(r"ViolaTV\s*: ([a-z_]+\.[a-z_]+) failed")
PLAYBACK_STATE = re.compile(r"state=PlaybackState \{state=(\w+)\(\d+\), position=(-?\d+)")
PLAYER_VIEW = "id/video_presenter_container"
LOGIN = "tv.twitch.android.login.LoginActivity"


def ledger_problems(version, ledger, every):
    """What is wrong with the ledger the patches wrote into the app of Twitch [version]: it must be that version's,
    and name each feature in [every] (the newest version's ledger) as applied or left out, so no patch was dropped
    whole by Morphe."""
    if ledger.get("twitch") != version:
        return [f"the app holds no ledger of {version} (found {ledger.get('twitch')})"]
    named = set(ledger.get("applied") or {}) | set(ledger.get("skipped") or {})
    missing = sorted(set(every) - named)
    return [f"not in the ledger at all, so their patch never ran: {missing}"] if missing else []


def log_problems(log, package, version):
    """What a logcat of the patched app shows went wrong: a crash, a verify error, an ANR, a start hook that did not
    run exactly once with this version's ledger, and features that hit an error (self-repair turned them off)."""
    lines = log.splitlines()
    problems = [line[:300] for line in lines if "FATAL EXCEPTION" in line or "VerifyError" in line
                or f"ANR in {package}" in line][:10]
    started = [line for line in lines if f"I ViolaTV : started in {package};" in line]
    if len(started) != 1:
        problems.append(f"ViolaTV's start hook ran {len(started)} times")
    elif f'patches: {{"twitch":"{version}"' not in started[0]:
        problems.append(f"the start hook logged another ledger: {started[0][:200]}")
    failed = sorted({m.group(1) for m in map(FAILED_FEATURE.search, lines) if m})
    if failed:
        problems.append(f"features hit an error and self-repair turned them off: {failed}")
    return problems


def sessions(dump, package):
    """The playback states of [package]'s media sessions in a `dumpsys media_session`, in order: [(state, position)]."""
    found, owner = [], None
    for line in dump.splitlines():
        stripped = line.strip()
        if stripped.startswith("package="):
            owner = stripped[len("package="):]
        match = PLAYBACK_STATE.search(stripped)
        if match and owner == package:
            found.append((match.group(1), int(match.group(2))))
    return found


def playing(before, after):
    """Whether a session played between two reads of sessions(): PLAYING in both, its position moved on."""
    return any(a[0] == b[0] == "PLAYING" and b[1] > a[1] for a, b in zip(before, after))


def stream_problems(focus, top, before, after, package):
    """What shows the live channel did not open and play: the window in front is another app's, the stream screen
    has no video container, or no media session of the app played between [before] and [after] (sessions())."""
    problems = []
    if package not in focus:
        problems.append(f"another window is in front, not the app's: {focus.strip()[:160]}")
    if PLAYER_VIEW not in top:
        problems.append("the screen in front has no video container: the stream did not open")
    if not playing(before, after):
        problems.append(f"the stream did not play (media session {before} then {after})")
    return problems


def live_channel():
    """The login of a live channel with many viewers (public data, no account), or None when Twitch can't be asked."""
    query = '{ streams(first: 5) { edges { node { broadcaster { login } } } } }'
    request = urllib.request.Request("https://gql.twitch.tv/gql", data=json.dumps({"query": query}).encode(),
                                     headers={"Client-ID": PUBLIC_CLIENT, "Content-Type": "application/json"})
    try:
        answer = json.loads(urllib.request.urlopen(request, timeout=15).read(1_000_000))
        edges = answer["data"]["streams"]["edges"]
        return next(e["node"]["broadcaster"]["login"] for e in edges if e and e.get("node") and e["node"].get("broadcaster"))
    except Exception as error:  # noqa: BLE001  any failure means no channel: the step reports it
        print(f"no live channel: {error}", flush=True)
        return None


def patch(apkm, build, declared):
    """Patches [apkm] into [build] with every patch, forced when the version is not [declared]; the exit code."""
    command = [sys.executable, "-I", str(GATES / "patch.py"), str(apkm), str(build), "--all"]
    if not declared:
        command.append("-f")
    return subprocess.run(command).returncode


def open_stream(serial, package, channel, shot):
    """Opens the live [channel] by link in [package] and polls up to 35 s until it plays (or shows Twitch's sign-in
    screen), then confirms the playback position advances over 4 s: healthy versions finish in ~12-15 s instead of
    waiting a fixed 40 s, while stalled versions still wait the full 35 s before failing."""
    smoke.adb(serial, "shell", "am", "start", "-a", "android.intent.action.VIEW", "-d", f"https://www.twitch.tv/{channel}", "-p", package)
    deadline = time.time() + 35
    time.sleep(6)
    focus, top, before = "", "", []
    while True:
        focus = next((line for line in smoke.adb(serial, "shell", "dumpsys", "window").splitlines() if "mCurrentFocus" in line), "")
        if asks_to_sign_in(focus):
            top = smoke.adb(serial, "shell", "dumpsys", "activity", "top")
            before = sessions(smoke.adb(serial, "shell", "dumpsys", "media_session"), package)
            after = before
            shot.write_bytes(subprocess.run([smoke.ADB, "-s", serial, "exec-out", "screencap", "-p"], capture_output=True, timeout=60).stdout)
            return focus, top, before, after
        before = sessions(smoke.adb(serial, "shell", "dumpsys", "media_session"), package)
        top = smoke.adb(serial, "shell", "dumpsys", "activity", "top")
        if (PLAYER_VIEW in top and any(st == "PLAYING" for st, _ in before)) or time.time() >= deadline:
            break
        time.sleep(2.5)
    time.sleep(4)
    after = sessions(smoke.adb(serial, "shell", "dumpsys", "media_session"), package)
    focus = next((line for line in smoke.adb(serial, "shell", "dumpsys", "window").splitlines() if "mCurrentFocus" in line), "")
    top = smoke.adb(serial, "shell", "dumpsys", "activity", "top")
    shot.write_bytes(subprocess.run([smoke.ADB, "-s", serial, "exec-out", "screencap", "-p"], capture_output=True, timeout=60).stdout)
    return focus, top, before, after


def asks_to_sign_in(focus):
    """Whether the window in front is Twitch's sign-in screen."""
    return LOGIN in focus


def original_focus(serial, apkm, build, channel):
    """The original app's sign-in or verified playback window. An empty result means neither was confirmed."""
    smoke.adb(serial, "uninstall", smoke.OFFICIAL)
    try:
        if not smoke.install_official(serial, apkm, build):
            return ""
        launcher = smoke.adb(serial, "shell", "cmd", "package", "resolve-activity", "--brief", "-a",
                             "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", smoke.OFFICIAL).strip().splitlines()[-1]
        smoke.adb(serial, "shell", "am", "start", "--activity-clear-task", "-n", launcher)
        time.sleep(15)
        focus, top, before, after = open_stream(serial, smoke.OFFICIAL, channel, build / "original-stream.png")
        if not asks_to_sign_in(focus) and stream_problems(focus, top, before, after, smoke.OFFICIAL):
            return ""
        return focus
    finally:
        smoke.adb(serial, "uninstall", smoke.OFFICIAL)
        for part in build.glob("*.apk"):
            if part.name != "patched.apk":
                part.unlink()


def on_device(serial, apkm, build, version, channel):
    """The checks that need the emulator: (the problems found, what became of the stream: "plays", or why it could not
    be checked)."""
    problems, stream = [], ""
    patched = build / "patched.apk"
    original = build / "original-base.apk"
    with zipfile.ZipFile(apkm) as z, open(original, "wb") as f:
        f.write(z.read("base.apk"))
    art_cache = pathlib.Path(os.environ.get("BUILD_TEMP", GATES.parent / "build" / "tmp")) / "violatv-art-cache"
    verify = [sys.executable, "-I", str(GATES / "art_verify.py"), serial, str(original), str(patched), str(build / "art"),
              "--original-cache", str(art_cache)]
    if subprocess.run(verify).returncode != 0:
        problems.append(f"the ART verifier rejects the patched app ({build / 'art'})")
    original.unlink(missing_ok=True)
    package = smoke.package_of(patched)
    smoke.adb(serial, "uninstall", package)
    smoke.adb(serial, "shell", "input", "keyevent", "KEYCODE_WAKEUP")
    if "Success" not in smoke.adb(serial, "install", str(patched), timeout=600):
        return problems + ["the patched app did not install"], ""
    try:
        smoke.adb(serial, "logcat", "-c")
        launcher = smoke.adb(serial, "shell", "cmd", "package", "resolve-activity", "--brief", "-a",
                             "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", package).strip().splitlines()[-1]
        smoke.adb(serial, "shell", "am", "start", "--activity-clear-task", "-n", launcher)
        start_deadline = time.time() + 15
        time.sleep(5)
        while time.time() < start_deadline:
            log_now = smoke.adb(serial, "logcat", "-d")
            if f"I ViolaTV : started in {package};" in log_now or "FATAL EXCEPTION" in log_now:
                break
            time.sleep(1.5)
        if not smoke.adb(serial, "shell", "pidof", package).strip():
            problems.append("the app is not running after start")
        if channel:
            focus, top, before, after = open_stream(serial, package, channel, build / "stream.png")
            log = smoke.adb(serial, "logcat", "-d")
            if not smoke.adb(serial, "shell", "pidof", package).strip():
                problems.append("the app is not running after a live channel was opened")
            else:
                found = stream_problems(focus, top, before, after, package)
                stream = "plays" if not found else ""
                # Twitch's own sign-in screen in front: the original Twitch of this version is asked the same.
                if found and asks_to_sign_in(focus):
                    smoke.adb(serial, "shell", "am", "force-stop", package)
                    original_window = original_focus(serial, apkm, build, channel)
                    if not original_window:
                        found.append("could not verify playback in the original Twitch of this version")
                    elif asks_to_sign_in(original_window):
                        found, stream = [], f"not checked: Twitch {version} sends a viewer not signed in to its sign-in screen, the original too"
                    else:
                        found.append("the original Twitch of this version opened the stream where the patched app showed the sign-in screen")
                problems += found
        else:
            problems.append("no live channel to open (Twitch's public query failed)")
            log = smoke.adb(serial, "logcat", "-d")
        (build / "logcat.txt").write_text(log, encoding="utf-8")
        problems += log_problems(log, package, version)
    finally:
        smoke.adb(serial, "uninstall", package)
    return problems, stream


def table(results):
    rows = ["| Twitch | declared | patched | applied | left out | on the emulator | stream | problems |", "|---|---|---|---|---|---|---|---|"]
    for r in results:
        rows.append(f"| {r['version']} | {'yes' if r['declared'] else 'forced'} | {'yes' if r['patched'] else 'no'} | "
                    f"{r.get('applied', '')} | {r.get('leftOut', '')} | {r.get('device', '')} | {r.get('stream', '')} | "
                    f"{'; '.join(p.replace('|', '/') for p in r['problems'])[:400]} |")
    return "\n".join(rows) + "\n"


def write(out, results):
    ordered = sorted(results, key=lambda r: versions.version_of(r["version"]))
    (out / "every-version.json").write_text(json.dumps(ordered, indent=1) + "\n", encoding="utf-8")
    (out / "every-version.md").write_text(table(ordered), encoding="utf-8")


def stream_problems_of(result):
    """What a version's stream fails on the emulator beyond its own checks: a declared version must be seen playing, so
    one whose stream was not checked (Twitch's sign-in screen) fails (Q6-W3)."""
    if result["declared"] and result.get("device") and result.get("stream") != "plays":
        return [f"Twitch {result['version']} is declared, so its stream must be seen playing ({result.get('stream') or 'it did not play'})"]
    return []


def verdict(results):
    """(the versions that failed, the versions whose stream was not checked, the versions seen playing). A run on the
    emulator where no version was seen playing checked no stream at all, and fails as a whole (Q6-W3)."""
    failed = [r["version"] for r in results if r["problems"]]
    unchecked = [r["version"] for r in results if r.get("stream", "").startswith("not checked")]
    plays = [r["version"] for r in results if r.get("stream") == "plays"]
    if any(r.get("device") for r in results) and not plays:
        failed.append("no version was seen playing a stream")
    return failed, unchecked, plays


def run_problems(found, only, serial, patch_only, folder):
    """Why a run would check nothing (so it fails): no APKM in [folder], no emulator to run on, or a version in [only]
    that is not there. [found] maps versions to APKMs."""
    problems = []
    if not found:
        problems.append(f"no Twitch APKM (twitch-*.apkm) in {folder}")
    if not serial and not patch_only:
        problems.append("no emulator: give --serial, or --patch-only to only patch")
    missing = sorted(only - {versions.text(key) for key in found})
    if missing:
        problems.append(f"not in {folder}: {missing}")
    return problems


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("versions")
    parser.add_argument("apks")
    parser.add_argument("out")
    parser.add_argument("--serial", help="one emulator serial, or comma-separated serials for parallel verification")
    parser.add_argument("--only", default="")
    parser.add_argument("--patch-only", action="store_true")
    a = parser.parse_args(argv[1:])
    declared = {d["version"] for d in json.loads(pathlib.Path(a.versions).read_text(encoding="utf-8"))}
    found = versions.apkms(a.apks)
    only = {v for v in a.only.split(",") if v}
    serials = [s.strip() for s in (a.serial or "").split(",") if s.strip()]
    unchecked = run_problems(found, only, ",".join(serials) if serials else None, a.patch_only, a.apks)
    if unchecked:
        for problem in unchecked:
            print(problem)
        print("EVERY VERSION FAIL")
        return 1
    out = pathlib.Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    channel = None if a.patch_only or not serials else live_channel()
    results, every = [], set()
    # The newest first, for the features every older ledger must name; then the rest, oldest first.
    order = sorted(found)
    order = order[-1:] + order[:-1]
    selected_keys = [key for key in order if not only or versions.text(key) in only or key == order[0]]

    def patch_one(key):
        version = versions.text(key)
        build = out / version
        result = {"version": version, "declared": version in declared, "problems": []}
        code = patch(found[key], build, result["declared"])
        result["patched"] = code == 0
        if code != 0:
            result["problems"].append(f"patching failed (exit {code}, {build / 'patch.log'})")
            return key, build, result, None
        ledger = smoke.ledger(build / "patched.apk")
        return key, build, result, ledger

    # 1. Patch the newest version first so [every] is known for all older versions.
    newest_key, newest_build, newest_res, newest_ledger = patch_one(selected_keys[0])
    if newest_ledger:
        every = set(newest_ledger.get("applied") or {}) | set(newest_ledger.get("skipped") or {})

    def finalize_patch(key, build, result, ledger):
        version = versions.text(key)
        if not result["patched"]:
            return result
        if not every:
            result["problems"].append(f"the newest version ({versions.text(order[0])}) did not patch: the features its ledger names, "
                                      "which every version's must name, are unknown")
        result["applied"] = len(ledger.get("applied") or {})
        result["leftOut"] = len(ledger.get("skipped") or {})
        result["skipped"] = ledger.get("skipped") or {}
        result["problems"] += ledger_problems(version, ledger, every)
        return result

    finalize_patch(newest_key, newest_build, newest_res, newest_ledger)

    # 2. Pipeline: patch remaining versions on CPU (up to 4 parallel workers) while emulators verify ready APKs.
    lock = threading.Lock()
    ready_q = queue.Queue()

    def record_done(result, build):
        (build / "patched.apk").unlink(missing_ok=True)
        with lock:
            results.append(result)
            write(out, results)
            print(f"Twitch {result['version']}: applied {result.get('applied', 0)}, left out {result.get('leftOut', 0)}, "
                  f"{result.get('device', 'not run')}{', stream ' + result['stream'] if result.get('stream') else ''}"
                  f"{': ' + '; '.join(result['problems']) if result['problems'] else ''}", flush=True)

    def needs_device(key, result):
        version = versions.text(key)
        return bool(serials and not a.patch_only and result["patched"] and (not only or version in only))

    def enqueue_or_finish(key, build, result):
        if needs_device(key, result):
            ready_q.put((key, build, result))
        else:
            record_done(result, build)

    enqueue_or_finish(newest_key, newest_build, newest_res)

    def producer():
        try:
            rest = selected_keys[1:]
            if len(rest) <= 1:
                for key in rest:
                    k, b, r, l = patch_one(key)
                    finalize_patch(k, b, r, l)
                    enqueue_or_finish(k, b, r)
            else:
                # 4 parallel Morphe patchers keep CPU fast without starving emulators (HANDOVER.md).
                with ThreadPoolExecutor(max_workers=min(4, len(rest))) as pool:
                    futs = [pool.submit(patch_one, key) for key in rest]
                    for fut in futs:
                        k, b, r, l = fut.result()
                        finalize_patch(k, b, r, l)
                        enqueue_or_finish(k, b, r)
        finally:
            for _ in (serials or [None]):
                ready_q.put(None)

    def consumer(serial):
        while True:
            item = ready_q.get()
            if item is None:
                break
            key, build, result = item
            version = versions.text(key)
            with slot.held(serial, f"every Twitch version ({version}) from {GATES.parent}"):
                emulator.refresh(serial)
                found_problems, result["stream"] = on_device(serial, found[key], build, version, channel)
            result["device"] = "fail" if found_problems else "pass"
            result["problems"] += found_problems + stream_problems_of(result)
            record_done(result, build)

    if not serials or a.patch_only:
        producer()
    elif len(serials) == 1:
        prod = threading.Thread(target=producer, daemon=True)
        prod.start()
        consumer(serials[0])
        prod.join()
    else:
        prod = threading.Thread(target=producer, daemon=True)
        prod.start()
        with ThreadPoolExecutor(max_workers=len(serials)) as pool:
            futs = [pool.submit(consumer, s) for s in serials]
            for fut in futs:
                fut.result()
        prod.join()

    write(out, results)
    failed, unchecked, plays = verdict(results)
    if any(r.get("device") for r in results):
        print(f"streams seen playing: {len(plays)}; not checked (Twitch's own sign-in screen, the original too): {len(unchecked)} {unchecked}")
    if failed:
        print(f"failed: {failed}")
    print("EVERY VERSION", "FAIL" if failed else "PASS")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
