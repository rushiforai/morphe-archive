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


FIELDS = {
    "patch_ms": ("(patch=", r"\(patch=(\d+(?:\.\d+)?)s\b", 1000),
    "compile_ms": ("compile=", r"\bcompile=(\d+(?:\.\d+)?)s\b", 1000),
    "total_ms": ("Patching succeeded:", r"Patching succeeded:.*?\belapsed=(\d+)ms\b", 1),
    "heap_max_mb": ("Heap after patching:", r"Heap after patching:.*?\bmax=(\d+)MB\b", 1),
    "network_audit_ms": ("legacy dependency audit:", r"legacy dependency audit:.*?, (\d+) ms\b", 1),
    "ads_audit_ms": ("removed 4066 obsolete advertising classes", r"removed 4066 obsolete advertising classes.*?audit (\d+) ms\b", 1),
    "residual_audit_ms": ("full reference audit ", r"full reference audit (\d+) ms\b", 1),
}
FIELDS = {key:(marker,re.compile(pattern),scale) for key,(marker,pattern,scale) in FIELDS.items()}
REQUIRED = frozenset(("patch_ms","compile_ms","total_ms","heap_max_mb"))
SOURCES = re.compile(r'Source:.*?\bversion="([^"]+)"')
FAILURE = re.compile(r'\b(?:patching|compilation|signing)\s+(?:failed|aborted)\b',re.I)
FORMAT = 2
ENVIRONMENT_FIELDS = {
    'patch': ('host','os','patcher','stock_apk_sha256','cache','signing','build_kind'),
    'device': ('device','os','refresh_rate','thermal','power','network','cache','compilation','dataset','procedure'),
}


def patch_metrics(paths, diagnostics=False):
    import hashlib
    from compact_log import Summary, bounded_lines
    reports, input_hashes, samples = [], [], {}
    version, expected = None, None
    seen_paths = set()
    for path in paths:
        path = Path(path)
        if path.resolve() in seen_paths:
            raise ValueError("Duplicate run path")
        seen_paths.add(path.resolve())
        current, values, pending = None, {}, None
        state = Summary() if diagnostics else None
        digest = hashlib.sha256()
        with path.open('rb') as stream:
            for raw, size in bounded_lines(stream, digest):
                if raw is None:
                    raise ValueError("Oversized metric line: cannot verify run completeness")
                if state:
                    state.feed(raw, size)
                line = raw.decode('utf-8').rstrip()
                lowered = line.lower()
                if ('failed' in lowered or 'aborted' in lowered) and FAILURE.search(line):
                    raise ValueError("Failed run is not a measurement")
                if pending:
                    # A marker can end a line and continue on the next unprefixed
                    # line. Do not attach independent timestamped entries.
                    if line.startswith((' ', '\t','elapsed=','max=','version=')):
                        line = pending + ' ' + line.lstrip()
                    pending = None
                if line.rstrip().endswith(('Source:', 'Patching succeeded:', 'Heap after patching:')):
                    pending = line[-1024:]
                    continue
                if 'Source:' in line:
                    hits=SOURCES.findall(line)
                    if current is not None or len(hits)!=1 or line.count('Source:')!=1:
                        raise ValueError("Ambiguous source version")
                    current=hits[0]
                for key,(marker,pattern,multiplier) in FIELDS.items():
                    if marker not in line:
                        continue
                    matches=pattern.findall(line)
                    if key in values or len(matches)!=1 or line.count(marker)!=1:
                        raise ValueError(f"Expected one valid {key} measurement")
                    value=float(Decimal(matches[0])*multiplier)
                    if not math.isfinite(value):
                        raise ValueError(f"Non-finite {key}")
                    values[key]=value
        if pending or not current or (version is not None and version!=current) or not REQUIRED <= values.keys():
            raise ValueError("Supply one complete successful run per file, all from the same version")
        if expected is not None and values.keys()!=expected:
            raise ValueError("Different metric coverage across trials")
        expected=set(values)
        version=current
        for key,value in values.items():
            samples.setdefault(key,[]).append(value)
        input_hashes.append(digest.hexdigest())
        if state:
            reports.append(state.result(digest.hexdigest()))
    if not samples:
        raise ValueError("No run supplied")
    result = {"scenario":"patch","version":version,"metrics":{key:summarize(v) for key,v in samples.items()},
              "input_sha256":input_hashes}
    if diagnostics:
        result['diagnostics']=reports
    return result


def metric_unit(name):
    if name.endswith('_ms'):
        return 'ms'
    if name.endswith('_mb'):
        return 'MB'
    if name.endswith('_per_sec'):
        return '1/s'
    raise ValueError('Unknown metric unit: '+name)


def stamp_report(report, trials, environment=None):
    mode = 'patch' if report['scenario']=='patch' else 'device'
    if environment is not None:
        keys = ENVIRONMENT_FIELDS[mode]
        if not isinstance(environment,dict) or set(environment)!=set(keys) or not all(
                isinstance(v,str) and v.strip() and len(v)<=256 and v.lower() not in ('unknown','n/a')
                for v in environment.values()):
            raise ValueError('Supply exactly the nonempty comparison fields: '+', '.join(keys))
        if mode=='patch' and not re.fullmatch('[0-9a-f]{64}',environment['stock_apk_sha256']):
            raise ValueError('Invalid stock APK sha256')
    report.update(format_version=FORMAT,trials=trials,environment=environment,
                  quantile_method="nearest rank; small-sample p95 is descriptive only",
                  units={key:metric_unit(key) for key in report['metrics']})
    return report


def compare(baseline, report, threshold):
    if not isinstance(baseline,dict) or baseline.get('format_version')!=FORMAT:
        raise ValueError("Baseline format unknown or incompatible; cannot compare")
    for field in ('scenario','trials','units','environment'):
        if report[field] is None or baseline.get(field)!=report[field]:
            raise ValueError(f"Incomparable baseline {field}")
    metrics=baseline.get('metrics')
    if not isinstance(metrics,dict) or metrics.keys()!=report['metrics'].keys() or not metrics:
        raise ValueError('Metric coverage differs')
    if type(baseline['trials']) is not int or baseline['trials']<=0:
        raise ValueError('Invalid trial count')
    if report['scenario']=='patch':
        for item in (baseline,report):
            if (not isinstance(item.get('version'),str) or not item['version'] or
                not isinstance(item.get('input_sha256'),list) or len(item['input_sha256'])!=item['trials'] or
                not all(isinstance(s,str) and re.fullmatch('[0-9a-f]{64}',s) for s in item['input_sha256'])):
                raise ValueError('Missing patch input provenance')
    changes,delta,regressions={},{},[]
    for name,current in report['metrics'].items():
        old=metrics[name]
        for row in (current,old):
            if (not isinstance(row,dict) or row.get('samples')!=report['trials'] or type(row.get('samples')) is not int
                or not all(type(row.get(k)) in (float,int) and math.isfinite(row[k]) and row[k]>=0 for k in ('median','p95','max'))
                or not row['median']<=row['p95']<=row['max']):
                raise ValueError(f"Invalid sample summary: {name}")
        d=current['median']-old['median']
        delta[name]=d
        changes[name]=100*d/old['median'] if old['median'] else None
        worse=-d if name.endswith('_per_sec') else d
        if threshold is not None and worse>0 and (not old['median'] or 100*worse/old['median']>threshold):
            regressions.append(name)
    report.update(change_percent=changes,absolute_change=delta,regressions=regressions)
    return regressions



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
    parser.add_argument("--environment", type=Path, help="Matching JSON comparison conditions; required for --baseline")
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
    env = json.loads(args.environment.read_text()) if args.environment else None
    if args.mode == "device" and env is not None:
        # Bind operator-entered conditions to the actual invocation; serials are not recorded.
        setup = [args.component, args.swipe, args.window if args.scenario=="comments" else None]
        env = dict(env, procedure=json.dumps([env.get('procedure'), setup], separators=(',',':')))
    stamp_report(report, len(args.logs) if args.mode=="patch" else args.trials, env)
    regressions = compare(json.loads(args.baseline.read_text()), report, args.max_regression_percent) if args.baseline else []
    data = json.dumps(report, indent=2)
    if args.output:
        args.output.write_text(data + "\n")
    print(data)
    return 1 if regressions else 0


if __name__ == "__main__":
    raise SystemExit(main())
