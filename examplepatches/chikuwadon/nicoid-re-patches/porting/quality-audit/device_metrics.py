#!/usr/bin/env python3
"""Summarize repeatable Manager and Android measurements and compare a saved baseline."""
import argparse
import csv
from decimal import Decimal
import json
import math
from pathlib import Path
import re
import statistics
import subprocess
import time


def summarize(values):
    values = sorted(values)
    if not values:
        raise ValueError("No samples matched the requested measurement")
    return {"samples": len(values), "median": statistics.median(values),
            "p95": values[math.ceil(.95 * len(values)) - 1], "max": values[-1]}


def patch_metrics(paths, diagnostics=False):
    reports = []
    if diagnostics:
        from compact_log import summarize_stream
        import io
    samples = {}
    version = None
    fields = {
        "patch_ms": (r"\(patch=([\d.]+)s", 1000),
        "compile_ms": (r" compile=([\d.]+)s", 1000),
        "total_ms": (r"Patching succeeded:.*?elapsed=(\d+)ms", 1),
        "heap_max_mb": (r"Heap after patching:.*?max=(\d+)MB", 1),
        "network_audit_ms": (r"legacy dependency audit:[^\n]*?, (\d+) ms", 1),
        "ads_audit_ms": (r"removed 4066 obsolete advertising classes[^\n]*?audit (\d+) ms", 1),
        "residual_audit_ms": (r"full reference audit (\d+) ms", 1),
    }
    for path in paths:
        if diagnostics:
            raw = path.read_bytes()
            log = io.TextIOWrapper(io.BytesIO(raw)).read()
            reports.append(summarize_stream(io.BytesIO(raw)))
            del raw
        else:
            log = path.read_text()
        current = re.findall(r'Source:.*?version="([^"]+)"', log)
        if len(current) != 1 or (version is not None and current[0] != version):
            raise ValueError("Supply one successful run per file, all from the same version")
        version = current[0]
        for key, (pattern, multiplier) in fields.items():
            match = re.findall(pattern, log)
            if len(match) == 1:
                samples.setdefault(key, []).append(float(Decimal(match[0]) * multiplier))
            elif key in ("patch_ms", "compile_ms", "total_ms", "heap_max_mb") or match:
                raise ValueError(f"Expected one {key} measurement in {path.name}")
    result = {"scenario": "patch", "version": version, "metrics": {k: summarize(v) for k, v in samples.items()}}
    if diagnostics:
        result["diagnostics"] = reports
    return result


def frame_durations(log):
    for block in log.split("---PROFILEDATA---")[1::2]:
        rows = csv.DictReader(line.strip() for line in block.strip().splitlines() if line.strip())
        for row in rows:
            if row.get("Flags") != "0" or not row.get("FrameCompleted"):
                continue
            start, end = int(row["IntendedVsync"]), int(row["FrameCompleted"])
            if 0 < start < end < 2**63 - 1:
                yield (end - start) / 1_000_000


def device_metrics(args):
    if args.trials < 3:
        raise ValueError("Use at least three trials")
    package = args.component.partition("/")[0]
    if not re.fullmatch(r"[A-Za-z0-9_.]+/[A-Za-z0-9_.$]+", args.component):
        raise ValueError("Specify the installed package and one launcher component")
    adb = ["adb", "-s", args.serial] if args.serial else ["adb"]

    def run(*command):
        return subprocess.check_output([*adb, *command], text=True, timeout=45)

    result = {}
    def collect(name, value):
        result.setdefault(name, []).append(value)

    for _ in range(args.trials):
        if args.scenario == "startup":
            run("shell", "am", "force-stop", package)
            out = run("shell", "am", "start", "-W", "-n", args.component)
            match = re.search(r"^TotalTime:\s*(\d+)\s*$", out, re.M)
            if not match or "Status: ok" not in out:
                raise ValueError("Launch did not produce a successful TotalTime")
            collect("startup_ms", int(match[1]))
        elif args.scenario == "scroll":
            run("shell", "dumpsys", "gfxinfo", package, "reset")
            for x0, y0, x1, y1 in (args.swipe, reversed_swipe(args.swipe)):
                run("shell", "input", "swipe", *map(str, (x0, y0, x1, y1)), "600")
            frames = list(frame_durations(run("shell", "dumpsys", "gfxinfo", package, "framestats")))
            collect("scroll_trial_p95_ms", summarize(frames)["p95"])
        else:
            pid = run("shell", "pidof", "-s", package).strip()
            if not pid.isdigit():
                raise ValueError("Start playback with comments enabled first")
            stamp = run("shell", "date", "+%s.000").strip()
            time.sleep(args.window)
            log = run("logcat", "-d", "-T", stamp, "--pid=" + pid, "-s", "nicoid-frame-total:I")
            for name, pattern in {
                "comment_avg_draw_ms": r"drawWholeAvgMs=([\d.]+)",
                "comment_max_draw_ms": r"drawWholeMaxMs=([\d.]+)",
                "comment_draws_per_sec": r"drawsPerSec=([\d.]+)",
            }.items():
                values = [float(v) for v in re.findall(pattern, log)]
                collect(name, summarize(values)["median"])
    return {"scenario": args.scenario, "metrics": {k: summarize(v) for k, v in result.items()}}


def reversed_swipe(swipe):
    return swipe[2:] + swipe[:2]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--output", type=Path)
    parser.add_argument("--baseline", type=Path)
    parser.add_argument("--max-regression-percent", type=float)
    sub = parser.add_subparsers(dest="mode", required=True)
    patch = sub.add_parser("patch")
    patch.add_argument("logs", type=Path, nargs="+")
    patch.add_argument("--diagnostics", action="store_true", help="Include compact diagnostic summaries without changing metric validation")
    device = sub.add_parser("device")
    device.add_argument("scenario", choices=["startup", "scroll", "comments"])
    device.add_argument("--component", required=True)
    device.add_argument("--serial")
    device.add_argument("--trials", type=int, default=3)
    device.add_argument("--window", type=int, default=15, choices=range(6, 61), metavar="6..60")
    device.add_argument("--swipe", type=int, nargs=4)
    args = parser.parse_args()
    if args.mode == "device" and args.scenario == "scroll" and not args.swipe:
        parser.error("scroll requires --swipe X0 Y0 X1 Y1")
    if args.max_regression_percent is not None and (args.baseline is None or not math.isfinite(args.max_regression_percent)
                                                    or args.max_regression_percent < 0):
        parser.error("A regression threshold requires --baseline and a finite, nonnegative percentage")
    report = patch_metrics(args.logs, diagnostics=args.diagnostics) if args.mode == "patch" else device_metrics(args)
    regressions = []
    if args.baseline:
        baseline = json.loads(args.baseline.read_text())
        if baseline["scenario"] != report["scenario"]:
            raise ValueError("Baseline scenario differs")
        changes = {}
        for name, current in report["metrics"].items():
            old = baseline["metrics"].get(name)
            if old and old["median"] > 0:
                change = 100 * (current["median"] / old["median"] - 1)
                changes[name] = change
                worse = -change if name.endswith("_per_sec") else change
                if args.max_regression_percent is not None and worse > args.max_regression_percent:
                    regressions.append(name)
        if not changes:
            raise ValueError("No matching baseline metrics")
        report.update(change_percent=changes, regressions=regressions)
    data = json.dumps(report, indent=2)
    if args.output:
        args.output.write_text(data + "\n")
    print(data)
    return 1 if regressions else 0


if __name__ == "__main__":
    raise SystemExit(main())
