#!/usr/bin/env python3
"""Unified one-command Bettercord quality & APK verification runner (parallel fast gates + CI mode)."""
import argparse
import concurrent.futures
import glob
import json
import os
import shutil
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


def js_runner(prefer_bun: bool) -> str:
    if prefer_bun and shutil.which("bun"):
        return "bun"
    return "node"


def find_oxlint() -> str | None:
    w = shutil.which("oxlint")
    if w:
        return w
    cand = Path.home() / ".bun" / "bin" / ("oxlint.exe" if os.name == "nt" else "oxlint")
    return str(cand) if cand.is_file() else None


def run_step(name, cmd, env, failures=None):
    t0 = time.time()
    print(f"\n==> {name}", flush=True)
    res = subprocess.run(cmd, cwd=ROOT, env=env)
    dt = time.time() - t0
    if res.returncode != 0:
        print(f"[FAIL] {name} ({dt:.1f}s, exit {res.returncode})")
        if failures is not None:
            failures.append((name, res.returncode, dt))
            return False
        sys.exit(res.returncode)
    print(f"[PASS] {name} ({dt:.1f}s)")
    return True


def check_i18n_parity(runner: str):
    proc = subprocess.run([runner, "scripts/i18n_strings.cjs"], cwd=ROOT, capture_output=True, text=True, encoding="utf-8")
    if proc.returncode != 0:
        return False, proc.stderr or proc.stdout
    keys = json.loads(proc.stdout)
    files = sorted(glob.glob(str(ROOT / "patches" / "src" / "main" / "resources" / "bettercord" / "i18n" / "*.json")))
    missing_summary = []
    for path in files:
        doc = json.loads(Path(path).read_text(encoding="utf-8"))
        strings = doc.get("strings") or {}
        miss = [k for k in keys if k not in strings]
        if miss:
            missing_summary.append(f"{Path(path).name}: {len(miss)} missing (e.g. {miss[0]!r})")
    if missing_summary:
        return False, "\n".join(missing_summary)
    return True, f"{len(keys)} keys x {len(files)} locales OK"


def run_ci_suite(env):
    """Exact authoritative preflight suite shared by GitHub Actions (build.yml) and local dev.

    Collects exit codes across all gates so every failure is printed in a single run.
    """
    py = sys.executable
    failures = []
    run_step("Signing self-test", [py, "scripts/sign_bundle.py", "--self-test"], env, failures)
    run_step("JS syntax check (bootstrap.js)", ["node", "-c", "patches/src/main/resources/bettercord/bootstrap.js"], env, failures)
    run_step("Modular JS & version sync", [py, "scripts/bc_tool.py", "check-sync"], env, failures)
    run_step("Release notes check", [py, "scripts/release_notes.py", "--check"], env, failures)
    run_step("Release metadata parity check", [py, "scripts/sync_release_meta.py", "--check"], env, failures)
    t0 = time.time()
    print("\n==> i18n parity check", flush=True)
    ok_i18n, msg_i18n = check_i18n_parity("node")
    dt = time.time() - t0
    if ok_i18n:
        print(f"[PASS] i18n parity check ({dt:.1f}s): {msg_i18n}")
    else:
        print(f"[FAIL] i18n parity check ({dt:.1f}s)\n{msg_i18n}")
        failures.append(("i18n parity check", 1, dt))
    build_ok = run_step("Build Morphe bundle (.mpp)", [py, "scripts/build.py"], env, failures)
    if build_ok:
        run_step("Verify metadata parity", [py, "scripts/build.py", "--check-metadata"], env, failures)
        if env.get("MORPHE_SIGNING_KEY"):
            mpps = sorted(str(p) for p in (ROOT / "patches" / "build" / "libs").glob("patches-*.mpp"))
            if mpps:
                run_step("Verify bundle signature", [py, "scripts/sign_bundle.py", "--verify", *mpps], env, failures)
    run_step("Port check self-check", [py, "scripts/hbc/port_check.py", "--self-check"], env, failures)
    run_step("Drift checker self-test", [py, "scripts/check_drift.py", "--self-test"], env, failures)
    run_step("UI ratchet lint", ["node", "tests/ui_lint.cjs"], env, failures)
    run_step("Hotspot regression contracts", ["node", "tests/hotspots.cjs"], env, failures)
    run_step("Badge engine tests", ["node", "tests/badge_engine.cjs"], env, failures)
    run_step("Whole-suite patch audit", ["node", "tests/audit_all_patches.cjs"], env, failures)
    run_step("OFF passthrough frozen suite", ["node", "tests/off_passthrough.cjs"], env, failures)
    run_step("Feature hook tests", ["node", "tests/feature_hooks.cjs"], env, failures)
    run_step("Hook signature & Rules-of-Hooks contracts", ["node", "tests/hook_contracts.cjs"], env, failures)
    if build_ok:
        run_step("Built bundle runtime audit", ["node", "scripts/hbc/runtime_audit.cjs", "--built"], env, failures)
    if failures:
        print(f"\nCI PREFLIGHT FAILED ({len(failures)} failing check(s)):")
        for name, rc, elapsed in failures:
            print(f"  - {name} (exit {rc}, {elapsed:.1f}s)")
        sys.exit(1)
    print("\nALL CI PREFLIGHT GATES PASSED.")


def run_parallel_fast_gates(env, quick: bool = False, hook_filter: str = ""):
    py = sys.executable
    bun_or_node = js_runner(prefer_bun=True)
    gates = []
    if not quick:
        gates.append(("HBC port & runtime audit", [py, "scripts/hbc/port_check.py"]))
    ox = find_oxlint()
    if ox:
        gates.append(("oxlint (bootstrap.js)", [ox, "--quiet", "patches/src/main/resources/bettercord/bootstrap.js"]))
    hook_cmd = [bun_or_node, "tests/feature_hooks.cjs"] + (["--filter", hook_filter] if hook_filter else [])
    gates += [
        ("JS syntax check", ["node", "-c", "patches/src/main/resources/bettercord/bootstrap.js"]),
        ("Modular JS sync", [py, "scripts/bc_tool.py", "check-sync"]),
        ("Signature audit", [py, "scripts/hbc/signature_audit.py"]),
        ("AST structural audit (sg)", [py, "scripts/ast_audit.py"]),
        ("Drift checker self-test", [py, "scripts/check_drift.py", "--self-test"]),
        ("UI ratchet lint", [bun_or_node, "tests/ui_lint.cjs"]),
        ("Hotspot regression contracts", [bun_or_node, "tests/hotspots.cjs"]),
        ("Badge engine tests", [bun_or_node, "tests/badge_engine.cjs"]),
        ("Feature hook tests", hook_cmd),
        ("Whole-suite patch audit", [bun_or_node, "tests/audit_all_patches.cjs"]),
        ("OFF passthrough frozen suite", [bun_or_node, "tests/off_passthrough.cjs"]),
        ("Release notes check", [py, "scripts/release_notes.py", "--check"]),
    ]

    def exec_cmd(label, cmd):
        t0 = time.time()
        res = subprocess.run(cmd, cwd=ROOT, env=env, capture_output=True, text=True, encoding="utf-8", errors="replace")
        return label, res.returncode == 0, time.time() - t0, (res.stdout or "") + (res.stderr or "")

    def exec_i18n():
        t0 = time.time()
        ok, msg = check_i18n_parity(bun_or_node)
        return "i18n parity check", ok, time.time() - t0, msg

    t_all = time.time()
    results = []
    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:
        futs = [pool.submit(exec_cmd, lbl, cmd) for lbl, cmd in gates]
        futs.append(pool.submit(exec_i18n))
        for fut in concurrent.futures.as_completed(futs):
            results.append(fut.result())

    # Preserve deterministic display order
    order = [lbl for lbl, _ in gates] + ["i18n parity check"]
    results.sort(key=lambda r: order.index(r[0]))
    failed = False
    print(f"\n==> Parallel Fast Gates (runner={bun_or_node})")
    for lbl, ok, dt, out in results:
        status = "PASS" if ok else "FAIL"
        print(f"  [{status}] {lbl:<30} ({dt:.2f}s)")
        if not ok:
            failed = True
            print(f"--- {lbl} output ---\n{out.strip()}\n--------------------")
    print(f"Total fast wall time: {time.time() - t_all:.2f}s")
    if failed:
        sys.exit(1)


def main():
    parser = argparse.ArgumentParser(description="Run Bettercord fast, CI, or full release verification")
    parser.add_argument("--ci", action="store_true", help="Run exact CI preflight suite (matches build.yml, no auto-stitch)")
    parser.add_argument("--fast", action="store_true", help="Run parallel static + JS + AST + i18n checks (~8s)")
    parser.add_argument("--quick", action="store_true", help="Run sub-2s inner-loop gates (skips 120MB HBC bundle reload)")
    parser.add_argument("--fast-apk", action="store_true", help="Single-pass all-patch APK verification for dev loops")
    parser.add_argument("--filter", default="", help="Filter tests/feature_hooks.cjs output by substring")
    parser.add_argument("--apkm", type=Path, help="Discord APKM path for APK verification")
    parser.add_argument("--device", action="store_true", help="Also run ADB live device boot & crash probe")
    args = parser.parse_args()

    env = find_java21_env()
    if args.ci:
        run_ci_suite(env)
        return

    sys.path.insert(0, str(ROOT / "scripts"))
    import bc_tool
    bc_tool.stitch(quiet=True)

    py = sys.executable

    run_parallel_fast_gates(env, quick=args.quick, hook_filter=args.filter)

    if (args.fast or args.quick) and not args.apkm:
        print("\nALL FAST GATES PASSED." if not args.quick else "\nALL QUICK GATES PASSED.")
        return

    run_step("Build Morphe bundle (.mpp)", [py, "scripts/build.py"], env)
    run_step("Verify metadata parity", [py, "scripts/build.py", "--check-metadata"], env)
    run_step("Built bundle runtime audit", ["node", "scripts/hbc/runtime_audit.cjs", "--built"], env)

    if args.apkm:
        apkm = str(args.apkm)
        if not args.fast_apk:
            run_step("Verify APK (--recommended)", [py, "scripts/verify_apk.py", "--recommended", "--apkm", apkm], env)
        run_step("Verify APK (all patches)", [py, "scripts/verify_apk.py", "--apkm", apkm], env)

    if args.device:
        run_step("ADB live device boot probe", [py, "scripts/device_probe.py"], env)

    print("\nALL REQUESTED GATES PASSED.")


if __name__ == "__main__":
    main()
