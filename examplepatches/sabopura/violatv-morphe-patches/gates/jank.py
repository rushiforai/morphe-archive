"""Gate G14: 120Hz frame-time and jank gate using `adb shell dumpsys gfxinfo <pkg> framestats`.

Parses both the `gfxinfo` summary counters (`Total frames rendered`, `Janky frames`) and the
`---PROFILEDATA---` per-frame CSV timestamps (`Flags == 0`, duration = `(FrameCompleted - IntendedVsync) / 1e6` ms)
to compute `total_frames`, `janky_frames`, `jank_percent`, `p50_ms`, `p95_ms`, and `p99_ms`.

CLI examples:
  python -I gates/jank.py --parse framestats.txt --max-jank-pct 2.0 --max-p95-ms 8.5
  python -I gates/jank.py --serial <adb_serial> --package tv.twitch.android.app --reset
  python -I gates/jank.py --serial <adb_serial> --package tv.twitch.android.app --reset --measure-seconds 5 --max-jank-pct 3.0 --max-p95-ms 8.5
"""
import argparse
import json
import os
import pathlib
import re
import subprocess
import sys
import time

DEFAULT_PACKAGE = "tv.twitch.android.app"
DEFAULT_MAX_JANK_PCT = 5.0
DEFAULT_MAX_P95_MS = 16.7
BUDGET_120HZ_MS = 1000.0 / 120.0

TOTAL_RE = re.compile(r"^\s*Total frames rendered:\s*(\d+)\b")
JANKY_RE = re.compile(r"^\s*Janky frames:\s*(\d+)\b")
PCT_RE = re.compile(r"^\s*(50|95|99)th percentile:\s*(\d+(?:\.\d+)?)\s*ms\b")


def adb_binary():
    sdk = os.environ.get("ANDROID_HOME")
    if not sdk and "LOCALAPPDATA" in os.environ:
        sdk = str(pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk")
    if sdk:
        candidate = pathlib.Path(sdk) / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb")
        if candidate.exists():
            return str(candidate)
    return "adb"


def run_adb(serial, *args, timeout=60):
    proc = subprocess.run(
        [adb_binary(), "-s", serial, *map(str, args)],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
        timeout=timeout,
    )
    if proc.returncode != 0:
        detail = (proc.stderr or proc.stdout or f"exit {proc.returncode}").strip()
        raise RuntimeError(f"adb {' '.join(map(str, args))} failed: {detail}")
    return proc.stdout


def percentile(sorted_values, pct):
    """Linearly interpolated percentile (0..100) over an already-sorted non-empty list of floats."""
    if not sorted_values:
        return 0.0
    if len(sorted_values) == 1:
        return float(sorted_values[0])
    pos = (pct / 100.0) * (len(sorted_values) - 1)
    lo = int(pos)
    hi = min(lo + 1, len(sorted_values) - 1)
    frac = pos - lo
    return sorted_values[lo] + (sorted_values[hi] - sorted_values[lo]) * frac


def parse_framestats(text, frame_budget_ms=BUDGET_120HZ_MS):
    """Parses `dumpsys gfxinfo <pkg> framestats` text into summary counts and frame-time percentiles."""
    summary_total = 0
    saw_total = False
    summary_janky = 0
    saw_janky = False
    summary_pcts = {}

    durations_ms = []
    in_profile = False
    flags_col = 0
    intended_col = 1
    completed_col = 13

    for raw_line in text.splitlines():
        line = raw_line.strip()
        if not line:
            continue
        if line == "---PROFILEDATA---":
            in_profile = not in_profile
            if in_profile:
                flags_col, intended_col, completed_col = 0, 1, 13
            continue
        if in_profile:
            parts = [p.strip() for p in line.rstrip(",").split(",")]
            if parts and parts[0] == "Flags":
                if "Flags" in parts:
                    flags_col = parts.index("Flags")
                if "IntendedVsync" in parts:
                    intended_col = parts.index("IntendedVsync")
                if "FrameCompleted" in parts:
                    completed_col = parts.index("FrameCompleted")
                continue
            needed = max(flags_col, intended_col, completed_col)
            if len(parts) <= needed:
                continue
            try:
                flags = int(parts[flags_col])
                intended = int(parts[intended_col])
                completed = int(parts[completed_col])
            except ValueError:
                continue
            if flags == 0 and intended > 0 and completed >= intended:
                durations_ms.append((completed - intended) / 1e6)
            continue

        m_total = TOTAL_RE.match(raw_line)
        if m_total:
            summary_total += int(m_total.group(1))
            saw_total = True
            continue
        m_janky = JANKY_RE.match(raw_line)
        if m_janky:
            summary_janky += int(m_janky.group(1))
            saw_janky = True
            continue
        m_pct = PCT_RE.match(raw_line)
        if m_pct:
            key = int(m_pct.group(1))
            val = float(m_pct.group(2))
            summary_pcts[key] = max(summary_pcts.get(key, 0.0), val)

    if saw_total and (summary_total > 0 or not durations_ms):
        total_frames = summary_total
        if saw_janky:
            janky_frames = summary_janky
            jank_denom = total_frames
        else:
            janky_frames = sum(1 for d in durations_ms if d > frame_budget_ms)
            jank_denom = len(durations_ms)
    else:
        total_frames = len(durations_ms)
        janky_frames = sum(1 for d in durations_ms if d > frame_budget_ms)
        jank_denom = total_frames

    jank_percent = (janky_frames * 100.0 / jank_denom) if jank_denom > 0 else 0.0

    if durations_ms:
        ordered = sorted(durations_ms)
        p50_ms = percentile(ordered, 50.0)
        p95_ms = percentile(ordered, 95.0)
        p99_ms = percentile(ordered, 99.0)
        if total_frames > len(durations_ms):
            p50_ms = max(p50_ms, summary_pcts.get(50, 0.0))
            p95_ms = max(p95_ms, summary_pcts.get(95, 0.0))
            p99_ms = max(p99_ms, summary_pcts.get(99, 0.0))
    else:
        p50_ms = summary_pcts.get(50, 0.0)
        p95_ms = summary_pcts.get(95, 0.0)
        p99_ms = summary_pcts.get(99, 0.0)

    return {
        "total_frames": total_frames,
        "janky_frames": janky_frames,
        "jank_percent": round(jank_percent, 4),
        "p50_ms": round(p50_ms, 3),
        "p95_ms": round(p95_ms, 3),
        "p99_ms": round(p99_ms, 3),
        "sampled_frames": len(durations_ms),
    }


def evaluate(stats, max_jank_pct=DEFAULT_MAX_JANK_PCT, max_p95_ms=DEFAULT_MAX_P95_MS, min_frames=1):
    """Evaluates parsed frame stats against jank percentage and p95 frame-time budgets."""
    reasons = []
    if stats["total_frames"] < min_frames:
        reasons.append(f"total_frames={stats['total_frames']} (< {min_frames})")
    if max_jank_pct is not None and stats["jank_percent"] > max_jank_pct:
        reasons.append(f"jank_percent={stats['jank_percent']:.2f}% (> {max_jank_pct:.2f}%)")
    if max_p95_ms is not None and stats["p95_ms"] > max_p95_ms:
        reasons.append(f"p95_ms={stats['p95_ms']:.2f}ms (> {max_p95_ms:.2f}ms)")
    return len(reasons) == 0, reasons


def format_verdict(passed, stats, reasons=()):
    summary = (
        f"frames={stats['total_frames']} janky={stats['janky_frames']} "
        f"({stats['jank_percent']:.2f}%) p50={stats['p50_ms']:.2f}ms "
        f"p95={stats['p95_ms']:.2f}ms p99={stats['p99_ms']:.2f}ms"
    )
    if passed:
        return f"JANK: PASS {summary}"
    detail = "; ".join(reasons)
    return f"JANK: FAIL {summary}" + (f" [{detail}]" if detail else "")


def main(argv=None):
    parser = argparse.ArgumentParser(description="Gate G14: 120Hz frame-time and jank gate.")
    parser.add_argument("--parse", metavar="FILE", help="Parse an offline dumpsys gfxinfo framestats file.")
    parser.add_argument("--serial", default=os.environ.get("VIOLATV_SERIAL"), help="ADB device serial.")
    parser.add_argument("--package", default=DEFAULT_PACKAGE, help="Android package name to inspect.")
    parser.add_argument("--reset", action="store_true", help="Reset gfxinfo counters via adb.")
    parser.add_argument("--measure-seconds", type=float, default=None, help="Sleep N seconds before reading framestats.")
    parser.add_argument("--max-jank-pct", type=float, default=None, help="Maximum allowed jank percentage.")
    parser.add_argument("--max-p95-ms", type=float, default=None, help="Maximum allowed p95 frame duration in ms.")
    parser.add_argument("--frame-budget-ms", type=float, default=BUDGET_120HZ_MS, help="Per-frame budget for CSV-only jank fallback.")
    parser.add_argument("--out", metavar="JSON", default=None, help="Optional path to write JSON metrics.")
    args = parser.parse_args(sys.argv[1:] if argv is None else argv[1:])

    max_jank_pct = DEFAULT_MAX_JANK_PCT if args.max_jank_pct is None else args.max_jank_pct
    max_p95_ms = DEFAULT_MAX_P95_MS if args.max_p95_ms is None else args.max_p95_ms

    if args.parse is not None:
        path = pathlib.Path(args.parse)
        if not path.is_file():
            print(f"JANK: FAIL file not found: {path}")
            return 1
        raw = path.read_text(encoding="utf-8", errors="replace")
    else:
        if not args.serial:
            print("JANK: FAIL missing --serial (or VIOLATV_SERIAL) and --parse")
            return 1
        try:
            if args.reset:
                run_adb(args.serial, "shell", "dumpsys", "gfxinfo", args.package, "reset")
                if args.measure_seconds is None and args.max_jank_pct is None and args.max_p95_ms is None:
                    print(f"JANK: PASS reset {args.package} on {args.serial}")
                    return 0
            if args.measure_seconds is not None and args.measure_seconds > 0:
                time.sleep(args.measure_seconds)
            raw = run_adb(args.serial, "shell", "dumpsys", "gfxinfo", args.package, "framestats")
        except (OSError, RuntimeError, subprocess.TimeoutExpired) as err:
            print(f"JANK: FAIL {err}")
            return 1

    stats = parse_framestats(raw, frame_budget_ms=args.frame_budget_ms)
    passed, reasons = evaluate(stats, max_jank_pct=max_jank_pct, max_p95_ms=max_p95_ms)
    if args.out:
        out_path = pathlib.Path(args.out)
        out_path.parent.mkdir(parents=True, exist_ok=True)
        payload = dict(stats, passed=passed, reasons=reasons, max_jank_pct=max_jank_pct, max_p95_ms=max_p95_ms)
        out_path.write_text(json.dumps(payload, indent=2) + "\n", encoding="utf-8")
    print(format_verdict(passed, stats, reasons))
    return 0 if passed else 1


if __name__ == "__main__":
    sys.exit(main(sys.argv))
