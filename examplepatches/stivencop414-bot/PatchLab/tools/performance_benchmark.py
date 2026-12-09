#!/usr/bin/env python3
"""
PatchLab Performance Benchmark Report Formatter (Section 13).
Reads a Limrun benchmark JSON report produced by `regression_test_engine.py` and emits a
reproducible Markdown benchmark comparison table (never inventing metrics).
"""
import argparse, json, sys


def format_report(data: dict) -> str:
    base = data.get("baseline", {})
    pat = data.get("patched", {})
    comp = data.get("comparison", {})
    inst = data.get("instance", {})

    lines = [
        "# PatchLab YouTube 21.49.124 — Performance Benchmark Report",
        "",
        f"- **Timestamp:** `{data.get('timestamp')}`",
        f"- **Limrun Instance:** `{inst.get('id')}` (`{inst.get('model')}`, ABI `{inst.get('abi')}`, Android SDK `{inst.get('sdk')}`)",
        "",
        "## Original YouTube 21.49.124 vs PatchLab YouTube 21.49.124 (Measured)",
        "",
        "| Metric | Original YouTube | PatchLab YouTube | Delta |",
        "|---|---:|---:|---:|",
        f"| Cold Start Median (ms) | {base.get('cold_median_ms', 'N/A')} | {pat.get('cold_median_ms', 'N/A')} | {comp.get('cold_start_delta_ms', 'N/A')} |",
        f"| Warm Start Median (ms) | {base.get('warm_median_ms', 'N/A')} | {pat.get('warm_median_ms', 'N/A')} | — |",
        f"| Memory PSS (KB) | {base.get('pss_kb', 'N/A')} | {pat.get('pss_kb', 'N/A')} | {comp.get('pss_delta_kb', 'N/A')} |",
        f"| Memory PSS After Stability Dwell (KB) | — | {pat.get('pss_after_kb', 'N/A')} | — |",
        f"| Janky Frames | {base.get('gfx', {}).get('janky_frames', 'N/A')} / {base.get('gfx', {}).get('total_frames', 'N/A')} | {pat.get('gfx', {}).get('janky_frames', 'N/A')} / {pat.get('gfx', {}).get('total_frames', 'N/A')} | — |",
        "",
        "## Emulator Limitations (Pending Physical Device Validation)",
    ]
    for lim in data.get("emulator_limitations", []):
        lines.append(f"- {lim}")
    return "\n".join(lines) + "\n"


def main():
    ap = argparse.ArgumentParser(description="PatchLab Performance Benchmark Formatter")
    ap.add_argument("--input", required=True)
    ap.add_argument("--output", required=True)
    args = ap.parse_args()
    data = json.load(open(args.input))
    md = format_report(data)
    with open(args.output, "w") as f:
        f.write(md)
    print(f"Wrote benchmark report to {args.output}")


if __name__ == "__main__":
    main()
