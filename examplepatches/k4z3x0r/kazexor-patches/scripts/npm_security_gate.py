#!/usr/bin/env python3
"""Record npm audit state and fail only for critical findings."""
from __future__ import annotations

import argparse
import json
import os
import pathlib
import subprocess
import sys
from datetime import datetime, timezone


def collect() -> dict:
    command = "npm.cmd audit --json" if os.name == "nt" else ["npm", "audit", "--json"]
    proc = subprocess.run(command, shell=os.name == "nt", capture_output=True, text=True, timeout=180)
    try:
        raw = json.loads(proc.stdout)
    except json.JSONDecodeError as exc:
        raise RuntimeError(f"npm audit did not return valid JSON (exit={proc.returncode}): {proc.stderr[-1000:]}") from exc
    if not isinstance(raw, dict):
        raise RuntimeError(f"npm audit returned unexpected JSON type: {type(raw).__name__}")
    if "error" in raw and raw["error"]:
        err_obj = raw["error"]
        err_code = err_obj.get("code", "UNKNOWN") if isinstance(err_obj, dict) else str(err_obj)
        err_summary = err_obj.get("summary", "") if isinstance(err_obj, dict) else ""
        raise RuntimeError(f"npm audit error ({err_code}): {err_summary}".strip())
    metadata = raw.get("metadata")
    counts = metadata.get("vulnerabilities") if isinstance(metadata, dict) else None
    required_levels = ("critical", "high", "moderate", "low")
    if not isinstance(counts, dict) or not all(isinstance(counts.get(lvl), int) for lvl in required_levels):
        raise RuntimeError(
            f"npm audit missing vulnerability summary counts (exit={proc.returncode}, keys={list(raw.keys())})"
        )
    vulns = []
    for name, item in sorted((raw.get("vulnerabilities") or {}).items()):
        advisories = [via for via in item.get("via", []) if isinstance(via, dict)]
        vulns.append({"name": name, "severity": item.get("severity"), "direct": item.get("isDirect", False),
                      "fix_available": item.get("fixAvailable"),
                      "advisories": [{"title": a.get("title"), "url": a.get("url"), "range": a.get("range")}
                                     for a in advisories]})
    return {"schema_version": 1, "generated_at": datetime.now(timezone.utc).isoformat(),
            "audit_exit_code": proc.returncode, "counts": counts, "vulnerabilities": vulns}


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out", type=pathlib.Path, required=True)
    args = parser.parse_args()
    try:
        report = collect()
    except (RuntimeError, subprocess.SubprocessError) as exc:
        print(f"npm audit collection failed: {exc}", file=sys.stderr)
        return 2
    args.out.parent.mkdir(parents=True, exist_ok=True)
    args.out.write_text(json.dumps(report, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    counts = report["counts"]
    print("npm audit: " + ", ".join(f"{level}={counts.get(level, 0)}" for level in ("critical", "high", "moderate", "low")))
    if counts.get("critical", 0):
        print("::error::Critical npm dependency vulnerabilities detected")
        return 1
    if counts.get("high", 0):
        print("::warning::High severity findings remain in release tooling; see npm audit artifact and Dependabot updates")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
