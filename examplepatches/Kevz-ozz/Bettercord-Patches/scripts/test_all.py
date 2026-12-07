#!/usr/bin/env python3
"""Unified one-command Bettercord quality & APK verification runner."""
import argparse
import os
import subprocess
import sys
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def find_java21_env():
    env = os.environ.copy()
    candidates = [
        *sorted(str(p) for p in Path(r"C:\Program Files\Eclipse Adoptium").glob("jdk-21*")),
        *sorted(str(p) for p in Path(r"C:\Program Files\Java").glob("jdk-21*")),
        env.get("JAVA_HOME", ""),
    ]
    for cand in candidates:
        if cand and (Path(cand) / "bin" / ("java.exe" if os.name == "nt" else "java")).is_file():
            env["JAVA_HOME"] = cand
            env["PATH"] = str(Path(cand) / "bin") + os.pathsep + env.get("PATH", "")
            break
    if not env.get("BETTERCORD_ORIGINAL_APK") and (ROOT / "work" / "new" / "base.apk").is_file():
        env["BETTERCORD_ORIGINAL_APK"] = "work/new/base.apk"
    return env


def run_step(name, cmd, env):
    t0 = time.time()
    print(f"\n==> {name}", flush=True)
    res = subprocess.run(cmd, cwd=ROOT, env=env)
    dt = time.time() - t0
    if res.returncode != 0:
        print(f"[FAIL] {name} ({dt:.1f}s, exit {res.returncode})")
        sys.exit(res.returncode)
    print(f"[PASS] {name} ({dt:.1f}s)")


def main():
    parser = argparse.ArgumentParser(description="Run Bettercord fast or full release verification")
    parser.add_argument("--fast", action="store_true", help="Run fast static + JS behavioral + changelog checks (~5s)")
    parser.add_argument("--apkm", type=Path, help="Discord APKM path for full --recommended & all-patch APK verification")
    parser.add_argument("--device", action="store_true", help="Also run ADB live device boot & crash probe")
    args = parser.parse_args()

    env = find_java21_env()
    py = sys.executable

    run_step("HBC port & runtime audit", [py, "scripts/hbc/port_check.py"], env)
    run_step("Signature audit", [py, "scripts/hbc/signature_audit.py"], env)
    run_step("Badge engine tests", ["node", "tests/badge_engine.cjs"], env)
    run_step("Feature hook behavioral tests", ["node", "tests/feature_hooks.cjs"], env)
    run_step("Release notes check", [py, "scripts/release_notes.py", "--check"], env)

    if args.fast and not args.apkm:
        print("\nALL FAST GATES PASSED.")
        return

    run_step("Build Morphe bundle (.mpp)", [py, "scripts/build.py"], env)
    run_step("Verify metadata parity", [py, "scripts/build.py", "--check-metadata"], env)
    run_step("Built bundle runtime audit", ["node", "scripts/hbc/runtime_audit.cjs", "--built"], env)

    if args.apkm:
        apkm = str(args.apkm)
        run_step("Verify APK (--recommended)", [py, "scripts/verify_apk.py", "--recommended", "--apkm", apkm], env)
        run_step("Verify APK (all patches)", [py, "scripts/verify_apk.py", "--apkm", apkm], env)

    if args.device:
        run_step("ADB live device boot probe", [py, "scripts/device_probe.py"], env)

    print("\nALL REQUESTED GATES PASSED.")


if __name__ == "__main__":
    main()
