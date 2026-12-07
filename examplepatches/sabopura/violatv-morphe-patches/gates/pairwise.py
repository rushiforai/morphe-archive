"""Gate G8 (R8): ViolaTV's switches work in any combination, and no two features hook one method.

1. Overlaps: the ledger in the patched app lists each feature's injections; a method that two features
   change would make each feature's "off" depend on the other, so any is a failure.
2. Pairs: from the registry's switches, the fewest settings found greedily such that every pair of
   switches is seen in all four on/off combinations. For each, the switches are written into the
   app's settings file (the gates' emulator runs adb as root), the app is started fresh, and it must
   come up past its start screen with ViolaTV started and no crash. A start stuck on the start screen alone
   is tried once more, and the log says so.
3. Groups: switches that share something one changes and another reads (gates/interactions.py: a hooked
   method or class, a hook layer, a player property, a class that reads several switches, a Twitch view looked
   up by name) can fail only in threes or more. Each group of three to FULL switches is tried in every one of its
   combinations, a bigger one in every combination of each three of its switches (covering()); the rest of a
   row is drawn at random. pairwise-rationale.md (violatv-tools/board/QA-1.1.0) says why this is enough and what
   it still misses.
4. With --tour (before a release), each setting does more than start: it opens Home and a live stream and checks
   them (tour.SHORT: the stream in portrait, its controls, the chat scrolled back, the picture still moving), and each
   setting of the pairs also turns to landscape and back, goes to picture in picture and back, to the background and
   back, and opens a video (tour.SHORT_MORE).
   The tour's checks apply (gates/tour_check.py: no crash, ANR, failed feature; hidden things hidden; ViolaTV's
   views in place; no text cut), with gates/tour_known.txt's known problems.

usage: python -I gates/pairwise.py <serial> <patched.apk> <out-dir> [--tour] [--rows FIRST-LAST] [--slot OWNER]
  --rows: only those settings (1-based), to share the work between emulators; --slot: hold the emulator's slot
  (gates/slot.py) a turn at a time (one setting past 3 minutes, so under 15), for a long run by hand (run.py holds the slot itself).
"""
import argparse
import itertools
import json
import os
import pathlib
import random
import re
import subprocess
import sys
import time

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import emulator  # noqa: E402
import slot  # noqa: E402
import smoke  # noqa: E402

ROOT = pathlib.Path(__file__).resolve().parents[1]
FEATURES = ROOT / "registry" / "build" / "generated" / "extension" / "io" / "github" / "sabopura" / "violatv" / "core" / "Features.java"
SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
ADB = str(SDK / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb"))
PACKAGE = "tv.twitch.android.app"
SETTINGS = "violatv_settings"
SETTLE = 15
STUCK = "not past the start screen"
SIGNED_OUT = "interface.signed_out"
FULL = 6  # a group of up to this many switches is tried in all its combinations (64 at the most)
INJECTION = re.compile(r"^(SkipIf|ReplaceReturn|ReplaceResult|ReplaceCalls) (L[^;]+;->[^ ]+)(?: of (\S+))?")


def adb(serial, *args):
    env = dict(os.environ, MSYS_NO_PATHCONV="1")
    return subprocess.run([ADB, "-s", serial, *map(str, args)], capture_output=True, text=True, encoding="utf-8",
                          errors="replace", timeout=600, env=env).stdout


def switches():
    """The registry's switch keys, in order."""
    text = FEATURES.read_text(encoding="utf-8")
    keys = re.findall(r'"([a-z]+\.[a-z0-9_]+)"', re.search(r"KEYS = \{(.*?)\};", text, re.S).group(1))
    flags = re.findall(r"(true|false)", re.search(r"SWITCH = \{(.*?)\};", text, re.S).group(1))
    return [key for key, flag in zip(keys, flags) if flag == "true"]


def overlaps(ledger):
    """Methods that more than one feature changes. Features that each replace a different call in one
    method (ReplaceCalls) do not overlap: each extension makes the original call while off."""
    hooks = {}
    for feature, entries in ledger.get("applied", {}).items():
        for entry in entries:
            match = INJECTION.match(entry)
            if match:
                hooks.setdefault(match.group(2), []).append((feature, match.group(1), match.group(3)))
    shared = {}
    for method, entries in hooks.items():
        features = sorted({feature for feature, _, _ in entries})
        calls = [of for _, kind, of in entries if kind == "ReplaceCalls" and of]
        if len(features) > 1 and not (len(calls) == len(entries) and len(set(calls)) == len(calls)):
            shared[method] = features
    return shared


def pairwise(count):
    """Settings (tuples of booleans) covering every pair of positions in all four combinations."""
    needed = {(i, a, j, b) for i, j in itertools.combinations(range(count), 2) for a in (0, 1) for b in (0, 1)}
    every = list(itertools.product((0, 1), repeat=count)) if count <= 12 else None
    # Past 12 switches every row is too many to weigh: weigh rows drawn with a fixed seed instead, each
    # made to cover a pair still needed, so every pick covers one and the same registry gives the same rows.
    draw = random.Random(count)
    chosen = []
    while needed:
        if every is not None:
            rows = every
        else:
            i, a, j, b = min(needed)
            rows = []
            for _ in range(300):
                row = [draw.randint(0, 1) for _ in range(count)]
                row[i], row[j] = a, b
                rows.append(tuple(row))
        best = max(rows, key=lambda r: sum((i, r[i], j, r[j]) in needed for i, j in itertools.combinations(range(count), 2)))
        chosen.append(best)
        needed -= {(i, best[i], j, best[j]) for i, j in itertools.combinations(range(count), 2)}
    return [tuple(bool(v) for v in row) for row in chosen]


def covering(count, groups, full=FULL):
    """(rows, how many of them are the pairs'): the pairs' settings (pairwise()), and after them settings that make
    each group (lists of positions) go through every combination of its switches when it has up to [full], else
    through every combination of each three of them. A need is one group's positions and values; a row takes as
    many needs as agree with each other, and the rest of it is drawn with a fixed seed, so the same registry gives
    the same rows."""
    rows = [tuple(int(v) for v in row) for row in pairwise(count)]
    needs = set()
    for group in groups:
        group = sorted(set(group))
        if len(group) < 3:
            continue
        if len(group) <= full:
            needs |= {(tuple(group), values) for values in itertools.product((0, 1), repeat=len(group))}
        else:
            needs |= {(triple, values) for triple in itertools.combinations(group, 3)
                      for values in itertools.product((0, 1), repeat=3)}

    def met(row, need):
        return all(row[i] == v for i, v in zip(*need))

    needs = {need for need in needs if not any(met(row, need) for row in rows)}
    draw = random.Random(count + 1)
    extra = []
    while needs:
        row = [None] * count
        for positions, values in sorted(needs, key=lambda need: (-len(need[0]), need)):
            if all(row[i] in (None, v) for i, v in zip(positions, values)):
                for i, v in zip(positions, values):
                    row[i] = v
        row = tuple(draw.randint(0, 1) if v is None else v for v in row)
        extra.append(row)
        needs = {need for need in needs if not met(row, need)}
    return [tuple(bool(v) for v in row) for row in rows + extra], len(rows)


def groups_of(apk, keys):
    """(positions in [keys] of each group gates/interactions.py finds in the patched app and the extension, what it found)."""
    import interactions
    found = interactions.find(apk, apk, keys)
    index = {key: i for i, key in enumerate(keys)}
    return [[index[f] for f in g["features"] if f in index] for g in found["groups"]], found


def write_settings(serial, keys, values, out, package=PACKAGE):
    xml = "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n" + "".join(
        f'    <boolean name="{k}" value="{"true" if v else "false"}" />\n' for k, v in zip(keys, values)) + "</map>\n"
    local = out / "settings.xml"
    local.write_bytes(xml.encode("utf-8"))  # LF line ends, as Android writes them
    data = f"/data/data/{package}"
    uid = adb(serial, "shell", "stat", "-c", "%u", data).strip()
    adb(serial, "push", local, "/data/local/tmp/violatv_settings.xml")
    target = f"{data}/shared_prefs/{SETTINGS}.xml"
    adb(serial, "shell", f"mkdir -p {data}/shared_prefs && cp /data/local/tmp/violatv_settings.xml {target} && "
                         f"chown {uid}:{uid} {data}/shared_prefs {target} && chmod 660 {target} && restorecon -R {data}/shared_prefs")
    return adb(serial, "shell", "cat", target).split() == xml.split()


def run(serial, label, out):
    # Twitch can be up already (a job or broadcast woke it after the install): its start line would then come before
    # the log is cleared, so it is stopped first.
    adb(serial, "shell", "am", "force-stop", PACKAGE)
    adb(serial, "logcat", "-c")
    adb(serial, "shell", "am", "start", "-n", f"{PACKAGE}/{PACKAGE}.core.LandingActivity")
    time.sleep(SETTLE)
    log = adb(serial, "logcat", "-d")
    (out / f"{label}.log").write_text(log, encoding="utf-8")
    focus = next((l for l in adb(serial, "shell", "dumpsys", "window").splitlines() if "mCurrentFocus" in l), "")
    problems = []
    if "FATAL EXCEPTION" in log:
        problems.append("crashed")
    if f"I ViolaTV : started in {PACKAGE};" not in log:
        problems.append("ViolaTV did not start")
    if not smoke.past_start_screen(focus, PACKAGE):
        problems.append(f"{STUCK}: {focus.strip()[:120]}")
    problems += [l.strip()[:200] for l in log.splitlines() if " ViolaTV " in l and " failed" in l]
    adb(serial, "shell", "am", "force-stop", PACKAGE)
    return problems


def tried(once, say=print):
    """[once](attempt)'s problems. A start that is stuck on Twitch's start screen and has no other problem is tried
    once more (attempt "-again"): it happened now and then on a just-started emulator, and the same setting passed
    when tried again. When the second try has problems too, those count."""
    problems = once("")
    if problems and all(p.startswith(STUCK) for p in problems):
        say(f"  {problems[0]}; trying the same setting once more")
        problems = once("-again")
    return problems


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    parser.add_argument("apk")
    parser.add_argument("out")
    parser.add_argument("--tour", action="store_true")
    parser.add_argument("--rows")
    parser.add_argument("--slot")
    a = parser.parse_args(argv[1:])
    serial, apk, out = a.serial, a.apk, pathlib.Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    if not online(serial):
        print(f"G8: no device {serial}, so nothing was tried")
        return 2
    failures = 0
    shared = overlaps(smoke.ledger(apk))
    for method, features in shared.items():
        print(f"  OVERLAP {method}: {', '.join(features)}")
        failures += 1
    keys = switches()
    groups, found = groups_of(apk, keys)
    if not groups:
        # The app has always had groups (16 on 2026-12-01): none means the ledger or the sources were not read.
        print("G8: no group of switches that share something was found, so the groups were not tried")
        return 2
    rows, pairs = covering(len(keys), groups)
    (out / "groups.json").write_text(json.dumps(found, indent=2) + "\n", encoding="utf-8")
    print(f"groups of switches that share something: {len(groups)} (of {', '.join(str(len(g)) for g in groups)} switches); "
          f"settings: {pairs} for the pairs, {len(rows) - pairs} more for the groups", flush=True)
    first, last = (int(v) for v in a.rows.split("-")) if a.rows else (1, len(rows))
    chosen = [(n, values) for n, values in enumerate(rows, 1) if first <= n <= last]
    if not chosen:
        sys.exit(f"no setting in {a.rows} (there are {len(rows)})")
    turns = slot.Turns(serial if a.slot else None, a.slot)
    checker = None
    if a.tour:
        import tour  # imports this module: here, not at the top
        checker = tour.Short(serial, apk, out / "tours")
    results = []
    try:
        for n, values in chosen:
            on = [k for k, v in zip(keys, values) if v]
            with turns.turn() as fresh:
                # Someone else may have had the emulator since this run's last turn; and with --tour the settings take
                # hours, in which the emulator swells and is started again (root and the screen are set up anew).
                if emulator.refresh(serial) or fresh or n == chosen[0][0]:
                    install(serial, apk)
                if not write_settings(serial, keys, values, out):
                    problems = ["could not write the settings file"]
                else:
                    problems = tried(lambda attempt: run(serial, f"setting-{n:03d}{attempt}", out))
                    if checker and not problems:
                        # Signed out, Twitch opens no stream without "Watch without signing in": the tour turns it on
                        # (the start above saw the setting as it is).
                        toured = values if SIGNED_OUT not in keys or values[keys.index(SIGNED_OUT)] else tuple(
                            v or k == SIGNED_OUT for k, v in zip(keys, values))
                        if toured != values and not write_settings(serial, keys, toured, out):
                            problems = ["could not write the settings file for the tour"]
                        else:
                            problems = checker.check(f"setting-{n:03d}", [k for k, v in zip(keys, toured) if v],
                                                     more=n <= pairs)
            results.append({"setting": n, "on": on, "problems": problems})
            print(f"setting {n}/{len(rows)} ({len(on)} on{', a pair setting' if n <= pairs else ''}): "
                  f"{'ok' if not problems else '; '.join(problems)}", flush=True)
            failures += bool(problems)
    finally:
        if turns.since is not None or not a.slot:  # the app is ours only while the slot is
            adb(serial, "uninstall", PACKAGE)
        turns.close()
        (out / "results.json").write_text(json.dumps({"switches": keys, "results": results}, indent=2) + "\n", encoding="utf-8")
    print(f"switches: {len(keys)}; settings tried: {len(chosen)} of {len(rows)}{' with the tour' if a.tour else ''}; "
          f"methods changed by two features: {len(shared)}")
    print("G8", "FAIL" if failures else "PASS", failures)
    return 1 if failures else 0


def online(serial):
    """Whether [serial] is a device adb can reach now (a run on none would wait for it, then fail late)."""
    try:
        return subprocess.run([ADB, "-s", serial, "get-state"], capture_output=True, text=True, timeout=20).stdout.strip() == "device"
    except subprocess.TimeoutExpired:
        return False


def standard_screen(serial):
    """The emulator's own screen size, density, an upright turn and Wi-Fi on: another run may have left a phone's
    size or a landscape turn when it gave the emulator back, and a run that was stopped while it measured left Wi-Fi off,
    so the stream played on mobile data, where "Audio only on mobile data" turns the picture off (seen 2026-12-01)."""
    adb(serial, "shell", "svc", "wifi", "enable")
    adb(serial, "shell", "wm", "size", "reset")
    adb(serial, "shell", "wm", "density", "reset")
    adb(serial, "shell", "settings", "put", "system", "user_rotation", "0")


def install(serial, apk):
    # The settings file is the app's private data: only root can write it (a fresh emulator starts unrooted).
    adb(serial, "root")
    adb(serial, "wait-for-device")
    standard_screen(serial)
    adb(serial, "uninstall", PACKAGE)
    if "Success" not in adb(serial, "install", apk):
        sys.exit("could not install the patched app")
    adb(serial, "shell", "am", "start", "-W", "-n", f"{PACKAGE}/{PACKAGE}.core.LandingActivity")
    time.sleep(5)
    adb(serial, "shell", "am", "force-stop", PACKAGE)


if __name__ == "__main__":
    sys.exit(main(sys.argv))
