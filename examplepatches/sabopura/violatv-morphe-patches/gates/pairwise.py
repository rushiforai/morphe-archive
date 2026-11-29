"""Gate G8 (R8): ViolaTV's switches work in any combination, and no two features hook one method.

1. Overlaps: the ledger in the patched app lists each feature's injections; a method that two features
   change would make each feature's "off" depend on the other, so any is a failure.
2. Pairs: from the registry's switches, the fewest settings found greedily such that every pair of
   switches is seen in all four on/off combinations. For each, the switches are written into the
   app's settings file (the gates' emulator runs adb as root), the app is started fresh, and it must
   come up past its start screen with ViolaTV started and no crash.

usage: python -I gates/pairwise.py <serial> <patched.apk> <out-dir>
"""
import itertools
import os
import pathlib
import random
import re
import subprocess
import sys
import time

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
import smoke  # noqa: E402

ROOT = pathlib.Path(__file__).resolve().parents[1]
FEATURES = ROOT / "registry" / "build" / "generated" / "extension" / "io" / "github" / "sabopura" / "violatv" / "core" / "Features.java"
SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
ADB = str(SDK / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb"))
PACKAGE = "tv.twitch.android.app"
SETTINGS = "violatv_settings"
SETTLE = 15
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


def write_settings(serial, keys, values, out):
    xml = "<?xml version='1.0' encoding='utf-8' standalone='yes' ?>\n<map>\n" + "".join(
        f'    <boolean name="{k}" value="{"true" if v else "false"}" />\n' for k, v in zip(keys, values)) + "</map>\n"
    local = out / "settings.xml"
    local.write_bytes(xml.encode("utf-8"))  # LF line ends, as Android writes them
    data = f"/data/data/{PACKAGE}"
    uid = adb(serial, "shell", "stat", "-c", "%u", data).strip()
    adb(serial, "push", local, "/data/local/tmp/violatv_settings.xml")
    target = f"{data}/shared_prefs/{SETTINGS}.xml"
    adb(serial, "shell", f"mkdir -p {data}/shared_prefs && cp /data/local/tmp/violatv_settings.xml {target} && "
                         f"chown {uid}:{uid} {data}/shared_prefs {target} && chmod 660 {target} && restorecon -R {data}/shared_prefs")
    return adb(serial, "shell", "cat", target).split() == xml.split()


def run(serial, label, out):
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
        problems.append(f"not past the start screen: {focus.strip()[:120]}")
    problems += [l.strip()[:200] for l in log.splitlines() if " ViolaTV " in l and " failed" in l]
    adb(serial, "shell", "am", "force-stop", PACKAGE)
    return problems


def main(argv):
    if len(argv) != 4:
        sys.exit(__doc__)
    serial, apk, out = argv[1], argv[2], pathlib.Path(argv[3])
    out.mkdir(parents=True, exist_ok=True)
    failures = 0
    shared = overlaps(smoke.ledger(apk))
    for method, features in shared.items():
        print(f"  OVERLAP {method}: {', '.join(features)}")
        failures += 1
    keys = switches()
    rows = pairwise(len(keys))
    # The settings file is the app's private data: only root can write it (a fresh emulator starts unrooted).
    adb(serial, "root")
    adb(serial, "wait-for-device")
    adb(serial, "uninstall", PACKAGE)
    if "Success" not in adb(serial, "install", apk):
        sys.exit("could not install the patched app")
    adb(serial, "shell", "am", "start", "-W", "-n", f"{PACKAGE}/{PACKAGE}.core.LandingActivity")
    time.sleep(5)
    adb(serial, "shell", "am", "force-stop", PACKAGE)
    try:
        for n, values in enumerate(rows, 1):
            label = "".join("1" if v else "0" for v in values)
            if not write_settings(serial, keys, values, out):
                print(f"  setting {label}: could not write the settings file")
                failures += 1
                continue
            problems = run(serial, f"setting-{label}", out)
            print(f"setting {n}/{len(rows)} {label} ({', '.join(k for k, v in zip(keys, values) if v) or 'all off'}): "
                  f"{'ok' if not problems else '; '.join(problems)}")
            failures += bool(problems)
    finally:
        adb(serial, "uninstall", PACKAGE)
    print(f"switches: {len(keys)} ({', '.join(keys)}); settings tried: {len(rows)}; methods changed by two features: {len(shared)}")
    print("G8", "FAIL" if failures else "PASS", failures)
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
