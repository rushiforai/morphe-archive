#!/usr/bin/env python3
"""
KazeXor Patches — Permanent Strict ART dex2oat Verification Gate.

Why this exists:
  `dexdump -c` validates DEX structural encoding only, NOT ART bytecode type
  verification (e.g., D8 parameter-register reuse before `return-void` that
  triggers `java.lang.VerifyError` on Android 15–17). Furthermore,
  `adb shell cmd package compile -m verify -f <pkg>` exits 0 even when
  dex2oat rejects individual classes with hard verification errors.

This gate clears logcat, triggers `cmd package compile -m verify -f <pkg>` for
each target package on an ADB-connected device/emulator, captures `dex2oat64`,
`dex2oat`, and `art` logs, and FAILS non-zero if ANY hard verification error
(`VerifyError`, `Verifier rejected`, `failed to verify`, `Hard failure`) is
emitted for that package.

IMPORTANT: Always run under `scripts/device_coordinator.py` FIFO lock when
targeting shared devices.
"""
from __future__ import annotations

import argparse
import json
import os
import pathlib
import re
import shlex
import shutil
import subprocess
import sys
import time
from typing import Any, Dict, List

HARD_ERROR_RE = re.compile(
    r"VerifyError|Verifier rejected|failed to verify|Hard failure|register v\d+ has type",
    re.I,
)
PKG_RE = re.compile(r"^[A-Za-z][A-Za-z0-9_]*(\.[A-Za-z][A-Za-z0-9_]*)+$")
SERIAL_RE = re.compile(r"^[A-Za-z0-9._:@-]+$")


def resolve_adb(explicit: str | None) -> str:
    if explicit:
        return explicit
    found = shutil.which("adb")
    if found:
        return found
    sdk_roots = [
        os.environ.get("ANDROID_HOME"),
        os.environ.get("ANDROID_SDK_ROOT"),
        os.path.join(os.environ.get("LOCALAPPDATA", ""), "Android", "Sdk") if os.environ.get("LOCALAPPDATA") else None,
    ]
    exe = "adb.exe" if os.name == "nt" else "adb"
    for root in sdk_roots:
        if root:
            cand = pathlib.Path(root) / "platform-tools" / exe
            if cand.is_file():
                return str(cand)
    return "adb"


def run_adb(adb: str, serial: str, args: List[str], timeout: int = 120) -> subprocess.CompletedProcess[str]:
    cmd = [adb, "-s", serial, *args]
    return subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=timeout)


def verify_package(adb: str, serial: str, pkg: str) -> Dict[str, Any]:
    if not SERIAL_RE.match(serial):
        raise ValueError(f"Invalid ADB serial: {serial!r}")
    if not PKG_RE.match(pkg):
        raise ValueError(f"Invalid Android package name: {pkg!r}")
    try:
        pm_res = run_adb(adb, serial, ["shell", "pm", "path", shlex.quote(pkg)], timeout=30)
        apk_dirs: List[str] = []
        for line in (pm_res.stdout or "").splitlines():
            if line.startswith("package:"):
                raw_path = line[len("package:"):].strip()
                parent = str(pathlib.PurePosixPath(raw_path).parent)
                if parent and parent != "/":
                    apk_dirs.append(parent)

        clr = run_adb(adb, serial, ["logcat", "-c"], timeout=20)
        if clr.returncode != 0:
            return {
                "package": pkg,
                "status": "FAIL",
                "compile_exit": -1,
                "compile_output": f"logcat -c failed (rc={clr.returncode}): {(clr.stderr or clr.stdout).strip()[:200]}",
                "elapsed_ms": 0,
                "hard_verify_errors": 1,
                "samples": ["logcat -c failed; refusing unverified PASS"],
            }
        t0 = time.monotonic()
        res = run_adb(adb, serial, ["shell", "cmd", "package", "compile", "-m", "verify", "-f", shlex.quote(pkg)], timeout=180)
        elapsed_ms = int((time.monotonic() - t0) * 1000)
        logs = run_adb(adb, serial, ["logcat", "-d", "-s", "dex2oat64:*", "dex2oat32:*", "dex2oat:*", "art:*"], timeout=30)
        if logs.returncode != 0:
            return {
                "package": pkg,
                "status": "FAIL",
                "compile_exit": res.returncode,
                "compile_output": f"logcat -d failed (rc={logs.returncode}): {(logs.stderr or logs.stdout).strip()[:200]}",
                "elapsed_ms": elapsed_ms,
                "hard_verify_errors": 1,
                "samples": ["logcat -d failed; refusing unverified PASS"],
            }

        hard_hits: List[str] = []
        other_pkg_re = re.compile(r"/data/app/[^/\s]+/([A-Za-z][A-Za-z0-9_]*(?:\.[A-Za-z][A-Za-z0-9_]*)+)-")
        for line in (logs.stdout + "\n" + res.stdout + "\n" + res.stderr).splitlines():
            if not HARD_ERROR_RE.search(line):
                continue
            # Scope out lines explicitly referencing a different app's /data/app/ directory
            m_other = other_pkg_re.search(line)
            if m_other and m_other.group(1) != pkg and not any(d in line for d in apk_dirs):
                continue
            hard_hits.append(line.strip())

        compile_out = (res.stdout + " " + res.stderr).strip()
        ok = (res.returncode == 0) and ("Success" in compile_out) and (len(hard_hits) == 0)
        return {
            "package": pkg,
            "status": "PASS" if ok else "FAIL",
            "compile_exit": res.returncode,
            "compile_output": compile_out,
            "elapsed_ms": elapsed_ms,
            "hard_verify_errors": len(hard_hits),
            "samples": hard_hits[:10],
        }
    except (subprocess.TimeoutExpired, OSError) as exc:
        return {
            "package": pkg,
            "status": "FAIL",
            "compile_exit": -1,
            "compile_output": f"{type(exc).__name__}: {exc}",
            "elapsed_ms": 0,
            "hard_verify_errors": 1,
            "samples": [f"{type(exc).__name__}: {exc}"],
        }


def main() -> int:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")

    parser = argparse.ArgumentParser(description="Strict ART dex2oat verification gate for patched APKs")
    parser.add_argument("--serial", required=True, help="ADB device serial (acquire lock first!)")
    parser.add_argument("--adb", default=None, help="Explicit path to adb executable")
    parser.add_argument("--packages", nargs="+", required=True, help="Installed Android package names to verify")
    parser.add_argument("--out", default=None, help="Optional JSON report output path")
    args = parser.parse_args()

    if not SERIAL_RE.match(args.serial):
        parser.error(f"Invalid --serial format: {args.serial!r}")
    for pkg in args.packages:
        if not PKG_RE.match(pkg):
            parser.error(f"Invalid Android package name in --packages: {pkg!r}")

    adb = resolve_adb(args.adb)
    results: List[Dict[str, Any]] = []
    failed = 0
    for pkg in args.packages:
        item = verify_package(adb, args.serial, pkg)
        results.append(item)
        if item["status"] != "PASS":
            failed += 1
        print(
            f"[art_verify_gate] {item['status']} {pkg} "
            f"(compile='{item['compile_output']}', hard_errors={item['hard_verify_errors']}, {item['elapsed_ms']}ms)"
        )
        for sample in item["samples"]:
            print(f"    ! {sample}")

    report = {
        "serial": args.serial,
        "status": "PASS" if failed == 0 else "FAIL",
        "total": len(results),
        "passed": len(results) - failed,
        "failed": failed,
        "results": results,
    }
    if args.out:
        out_p = pathlib.Path(args.out)
        out_p.parent.mkdir(parents=True, exist_ok=True)
        out_p.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    return 0 if failed == 0 else 1


if __name__ == "__main__":
    sys.exit(main())
