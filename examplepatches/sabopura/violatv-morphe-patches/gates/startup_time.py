"""Gate G10, first part (F1): a cold start of the patched app takes at most 3% longer than the original's.

Both apps are re-signed by the same key and started cold (`am start -S -W`, TotalTime) in rounds
that alternate the two, so drift in the device's load falls on both. A single median ratio is not
enough: on the emulator one app's own starts spread by 6-10%, more than the limit. So the gate
bootstraps a 95% interval for the ratio of medians and decides only when the interval allows it:
  PASS when the interval's top is at most 1.03, FAIL when its bottom is above 1.03.
Otherwise it measures another round, up to --max starts per app, and then reports INCONCLUSIVE
(exit 2), which blocks a release like a failure.

usage: python -I gates/startup_time.py <serial> <original.apk> <patched.apk> <out-dir> [--round 10] [--max 120]
"""
import argparse
import json
import os
import pathlib
import random
import re
import statistics
import subprocess
import sys

SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
ADB = str(SDK / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb"))
PACKAGE = "tv.twitch.android.app"
LAUNCH = f"{PACKAGE}/{PACKAGE}.core.LandingActivity"
LIMIT = 1.03


def adb(serial, *args, timeout=600):
    return subprocess.run([ADB, "-s", serial, *map(str, args)], capture_output=True, text=True, timeout=timeout).stdout


def cold_start(serial):
    out = adb(serial, "shell", "am", "start", "-S", "-W", "-n", LAUNCH)
    match = re.search(r"TotalTime: (\d+)", out)
    return int(match.group(1)) if match else None


def measure(serial, apk, runs):
    adb(serial, "uninstall", PACKAGE)
    if "Success" not in adb(serial, "install", "-r", apk):
        sys.exit(f"could not install {apk}")
    adb(serial, "shell", "pm", "compile", "-m", "speed-profile", "-f", PACKAGE)  # as after a day of use
    cold_start(serial)  # warm-up
    return [t for t in (cold_start(serial) for _ in range(runs)) if t is not None]


def interval(original, patched, resamples=4000, seed=1):
    """95% bootstrap interval of median(patched) / median(original)."""
    rng = random.Random(seed)
    ratios = sorted(statistics.median(rng.choices(patched, k=len(patched)))
                    / statistics.median(rng.choices(original, k=len(original))) for _ in range(resamples))
    return ratios[int(resamples * 0.025)], ratios[int(resamples * 0.975) - 1]


def verdict(low, high):
    return "PASS" if high <= LIMIT else "FAIL" if low > LIMIT else "INCONCLUSIVE"


def online(serial):
    try:
        return subprocess.run([ADB, "-s", serial, "get-state"], capture_output=True, text=True, timeout=20).stdout.strip() == "device"
    except (OSError, subprocess.TimeoutExpired):
        return False


def main(argv):
    parser = argparse.ArgumentParser()
    parser.add_argument("serial")
    parser.add_argument("original")
    parser.add_argument("patched")
    parser.add_argument("out")
    parser.add_argument("--round", type=int, default=10, help="starts per app per round")
    parser.add_argument("--max", type=int, default=120, help="starts per app at most")
    a = parser.parse_args(argv[1:])
    out = pathlib.Path(a.out)
    out.mkdir(parents=True, exist_ok=True)
    if not online(a.serial):
        print(f"G10: no device {a.serial}, so nothing was measured")
        return 2
    times = {"original": [], "patched": []}
    result = "INCONCLUSIVE"
    try:
        attempts = 0
        while len(times["original"]) < a.max and attempts < max(2, (a.max // max(1, a.round)) + 2):
            attempts += 1
            for label, apk in (("original", a.original), ("patched", a.patched)):
                times[label] += measure(a.serial, apk, a.round)
            if not times["original"] or not times["patched"]:
                break
            if len(times["original"]) < 20:
                continue
            low, high = interval(times["original"], times["patched"])
            result = verdict(low, high)
            print(f"{len(times['original'])} starts each: ratio interval {low:.3f}-{high:.3f}: {result}", flush=True)
            if result != "INCONCLUSIVE":
                break
    finally:
        adb(a.serial, "uninstall", PACKAGE)
    if not times["original"] or not times["patched"]:
        print("G10 INCONCLUSIVE: no cold start times were recorded")
        return 2
    medians = {label: statistics.median(values) for label, values in times.items()}
    ratio = medians["patched"] / medians["original"]
    low, high = interval(times["original"], times["patched"])
    (out / "startup_time.json").write_text(json.dumps(
        {"runs": times, "medians": medians, "ratio": ratio, "interval": [low, high], "verdict": result}, indent=2)
        + "\n", encoding="utf-8")
    for label, values in times.items():
        q1, _, q3 = statistics.quantiles(values, n=4)
        print(f"{label}: median {medians[label]:.0f} ms, middle half {q1:.0f}-{q3:.0f} ms, {len(values)} starts")
    print(f"G10 {result}: patched / original {ratio:.3f}, 95% interval {low:.3f}-{high:.3f} (limit {LIMIT})")
    return {"PASS": 0, "FAIL": 1}.get(result, 2)


if __name__ == "__main__":
    sys.exit(main(sys.argv))
