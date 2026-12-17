#!/usr/bin/env python3
# KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
# SPDX-License-Identifier: GPL-3.0-or-later
"""
KazeXor Omega Physical Android Device QA, ART Verifier, Logcat Auditor & 3-Run Performance Benchmarker.

Executes under scripts/device_coordinator.py exclusive OS mutex lock on the connected physical device:
  1. Verifies device serial, Android version, ABI, storage, and installed package signer SHA-256.
  2. For continuity-signed apps (matching Morphe keystore 9740dbe3...), pulls rollback backup APK,
     benchmarks existing build, and performs safe in-place `adb install -r` upgrade (0 data loss).
  3. For stock-signed apps, benchmarks the untouched stock app first, then installs the `.x0r` clone
     APK side-by-side (`kazexor-local-test.jks`) so stock user data is 100% preserved.
  4. Runs strict Android 15 ART bytecode verification (`cmd package compile -m verify -f <pkg>`).
  5. Exercises main launch, Aurora X0R Settings Hub deep-link/activity rendering, background/foreground
     transition, force-stop & restart recovery, and process-scoped logcat audit (FATAL EXCEPTION,
     VerifyError, SuperNotCalledException, NoSuchMethodError, ClassNotFoundException, Native crash, ANR).
  6. Runs repeatable cold/warm startup (`am start -W`), PSS memory (`dumpsys meminfo`), and frame jank
     (`dumpsys gfxinfo`) benchmarks comparing baseline vs. newly patched build.
  7. Sanitizes all captured logcat excerpts (redacting emails, tokens, phone numbers, session IDs).
"""
from __future__ import annotations

import argparse
import json
import os
import pathlib
import re
import statistics
import subprocess
import sys
import time
from datetime import datetime, timezone
from typing import Any, Dict, List, Optional, Tuple

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "scripts"))

import art_verify_gate  # noqa: E402
from device_coordinator import DeviceCoordinator  # noqa: E402

MORPHE_CONTINUITY_CERT = "9740dbe3d7f20a4c47c50219ecf6051cb33d4e7fb7d5c35f58177bc3478e053c"
DEFAULT_SDK = pathlib.Path(os.environ.get("LOCALAPPDATA", "")) / "Android" / "Sdk"
DEFAULT_ADB = DEFAULT_SDK / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb")
DEFAULT_AAPT2 = DEFAULT_SDK / "build-tools" / "36.0.0" / ("aapt2.exe" if os.name == "nt" else "aapt2")

PIPELINE_DIR = ROOT / "build" / "omega-pipeline"
OUTPUTS_DIR = PIPELINE_DIR / "outputs"
REPORTS_DIR = PIPELINE_DIR / "reports"
ROLLBACK_DIR = ROOT / "build" / "omega-rollback"

CRASH_PATTERNS = [
    "FATAL EXCEPTION",
    "java.lang.VerifyError",
    "android.util.SuperNotCalledException",
    "java.lang.NoSuchMethodError",
    "java.lang.NoSuchFieldError",
    "java.lang.ClassNotFoundException",
    "java.lang.UnsatisfiedLinkError",
    "SIGSEGV",
    "SIGABRT",
]

PII_REDACT_RES = [
    (re.compile(r"[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}"), "<REDACTED_EMAIL>"),
    (re.compile(r"(?i)(bearer|token|session|cookie|auth|key|password)[=:\s]+[^\s,;\"']{6,}"), r"\1=<REDACTED_SECRET>"),
    (re.compile(r"\b(?:\+?\d{1,3}[-.\s]?)?(?:\(?\d{3}\)?[-.\s]?)\d{3}[-.\s]?\d{4}\b"), "<REDACTED_PHONE>"),
]


def sanitize_log_line(line: str) -> str:
    out = line
    for rx, repl in PII_REDACT_RES:
        out = rx.sub(repl, out)
    return out[:360]


def run_cmd(cmd: List[str], timeout: int = 120) -> subprocess.CompletedProcess[str]:
    return subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace", timeout=timeout)


def adb_cmd(adb: str, serial: str, args: List[str], timeout: int = 120) -> subprocess.CompletedProcess[str]:
    return run_cmd([adb, "-s", serial, *args], timeout=timeout)


def get_installed_cert_sha256(adb: str, serial: str, pkg: str) -> Optional[str]:
    res = adb_cmd(adb, serial, ["shell", "dumpsys", "package", pkg], timeout=30)
    if res.returncode != 0 or f"Package [{pkg}]" not in res.stdout:
        return None
    m = re.search(r"Signatures:\s*\[([0-9A-Fa-f:]{64,})\]", res.stdout)
    if m:
        return m.group(1).replace(":", "").lower()
    return None


def inspect_apk_package_and_hub(aapt2: str, apk_path: pathlib.Path, slug: str) -> Dict[str, Optional[str]]:
    badging = run_cmd([aapt2, "dump", "badging", str(apk_path)], timeout=45)
    pkg = None
    launchable = None
    m_pkg = re.search(r"package:\s+name='([^']+)'", badging.stdout)
    if m_pkg:
        pkg = m_pkg.group(1)
    m_act = re.search(r"launchable-activity:\s+name='([^']+)'", badging.stdout)
    if m_act:
        launchable = m_act.group(1)

    xmltree = run_cmd([aapt2, "dump", "xmltree", str(apk_path), "--file", "AndroidManifest.xml"], timeout=45)
    settings_act = None
    deeplink_scheme = None
    for line in xmltree.stdout.splitlines():
        m_s = re.search(r'android:name\(0x01010003\)="(app\.zaxor\.extension\.[^"]*Settings[^"]*Activity)"', line)
        if m_s and not settings_act:
            settings_act = m_s.group(1)
        m_sc = re.search(r'android:scheme\(0x01010027\)="(zaxor-[^"]+)"', line)
        if m_sc and not deeplink_scheme:
            deeplink_scheme = f"{m_sc.group(1)}://settings"
    if slug == "locket":
        deeplink_scheme = "com.locket.locket://x/extras"
    elif slug == "zalo":
        deeplink_scheme = None
    elif not deeplink_scheme:
        deeplink_scheme = f"zaxor-{slug}://settings"
    return {
        "packageName": pkg,
        "launchableActivity": launchable,
        "settingsActivity": settings_act,
        "deepLink": deeplink_scheme,
    }


RUNTIME_PERMS_TO_PREGRANT = [
    "android.permission.POST_NOTIFICATIONS",
    "android.permission.ACCESS_FINE_LOCATION",
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.CAMERA",
    "android.permission.READ_MEDIA_IMAGES",
    "android.permission.READ_MEDIA_VIDEO",
    "android.permission.READ_EXTERNAL_STORAGE",
]


def pre_grant_permissions_and_clear_dialogs(adb: str, serial: str, pkg: str) -> None:
    """Prevent OEM runtime permission overlays (e.g. com.lbe.security.miui) from hijacking task focus."""
    adb_cmd(adb, serial, ["shell", "am", "force-stop", "com.lbe.security.miui"], timeout=15)
    grant_cmds = [f"appops set {pkg} POST_NOTIFICATIONS allow 2>/dev/null || true"]
    for perm in RUNTIME_PERMS_TO_PREGRANT:
        grant_cmds.append(f"pm grant {pkg} {perm} 2>/dev/null || true")
    joined = "; ".join(grant_cmds)
    res = adb_cmd(adb, serial, ["shell", joined], timeout=25)
    # On Xiaomi HyperOS where shell uid=2000 may restrict pm grant, fall back to authorized root test shell
    adb_cmd(adb, serial, ["shell", f"su -c '{joined}'"], timeout=25)
    _ = res


def wait_for_pid(adb: str, serial: str, pkg: str, attempts: int = 6, interval: float = 0.6) -> Optional[str]:
    for _ in range(attempts):
        pid_out = adb_cmd(adb, serial, ["shell", "pidof", pkg], timeout=10).stdout.strip()
        if pid_out:
            return pid_out.split()[0]
        time.sleep(interval)
    return None


def resolve_launch_component(adb: str, serial: str, pkg: str, fallback_act: Optional[str]) -> Optional[str]:
    res = adb_cmd(adb, serial, ["shell", "cmd", "package", "resolve-activity", "--brief", pkg], timeout=20)
    lines = [ln.strip() for ln in res.stdout.splitlines() if "/" in ln and not ln.startswith("priority=")]
    if lines:
        return lines[-1]
    if fallback_act:
        return f"{pkg}/{fallback_act}"
    return None


def measure_performance(
    adb: str,
    serial: str,
    pkg: str,
    launch_comp: Optional[str],
    cold_runs: int = 3,
    warm_runs: int = 2,
) -> Dict[str, Any]:
    if not launch_comp:
        return {"status": "SKIPPED_NO_LAUNCH_ACTIVITY"}

    cold_ms: List[int] = []
    warm_ms: List[int] = []

    pre_grant_permissions_and_clear_dialogs(adb, serial, pkg)

    for _ in range(cold_runs):
        adb_cmd(adb, serial, ["shell", "am", "force-stop", pkg], timeout=20)
        adb_cmd(adb, serial, ["shell", "am", "force-stop", "com.lbe.security.miui"], timeout=15)
        time.sleep(0.6)
        t_wall = time.time()
        st = adb_cmd(
            adb,
            serial,
            ["shell", "am", "start", "-W", "--activity-clear-task", "-n", launch_comp],
            timeout=35,
        )
        wall_ms = int(round((time.time() - t_wall) * 1000))
        m_tot = re.search(r"TotalTime:\s*(\d+)", st.stdout)
        m_wait = re.search(r"WaitTime:\s*(\d+)", st.stdout)
        val = int(m_tot.group(1)) if m_tot else (int(m_wait.group(1)) if m_wait else None)
        if "com.lbe.security.miui" in st.stdout:
            val = None
        if (val is None or val <= 0) and wait_for_pid(adb, serial, pkg, attempts=3, interval=0.4):
            val = wall_ms
        if val is not None and 0 < val < 30000:
            cold_ms.append(val)
        time.sleep(1.2)

    for _ in range(warm_runs):
        adb_cmd(adb, serial, ["shell", "input", "keyevent", "KEYCODE_HOME"], timeout=15)
        time.sleep(0.6)
        st = adb_cmd(adb, serial, ["shell", "am", "start", "-W", "-n", launch_comp], timeout=25)
        m_tot = re.search(r"TotalTime:\s*(\d+)", st.stdout)
        m_wait = re.search(r"WaitTime:\s*(\d+)", st.stdout)
        val = int(m_tot.group(1)) if m_tot else (int(m_wait.group(1)) if m_wait else None)
        if val is not None and 0 <= val < 30000:
            warm_ms.append(val)
        time.sleep(0.8)

    if not wait_for_pid(adb, serial, pkg, attempts=2, interval=0.4):
        adb_cmd(adb, serial, ["shell", "am", "start", "-W", "--activity-clear-task", "-n", launch_comp], timeout=25)
        wait_for_pid(adb, serial, pkg, attempts=4, interval=0.5)

    mem = adb_cmd(adb, serial, ["shell", "dumpsys", "meminfo", pkg], timeout=25)
    total_pss_kb = None
    m_pss = re.search(r"TOTAL\s+PSS:\s*(\d+)", mem.stdout) or re.search(r"TOTAL\s+(\d+)", mem.stdout)
    if m_pss:
        total_pss_kb = int(m_pss.group(1))

    gfx = adb_cmd(adb, serial, ["shell", "dumpsys", "gfxinfo", pkg], timeout=25)
    total_frames = None
    janky_frames = None
    m_tf = re.search(r"Total frames rendered:\s*(\d+)", gfx.stdout)
    m_jf = re.search(r"Janky frames:\s*(\d+)", gfx.stdout)
    if m_tf:
        total_frames = int(m_tf.group(1))
    if m_jf:
        janky_frames = int(m_jf.group(1))

    return {
        "coldStartupRunsMs": cold_ms,
        "coldStartupMedianMs": round(statistics.median(cold_ms), 1) if cold_ms else None,
        "warmStartupRunsMs": warm_ms,
        "warmStartupMedianMs": round(statistics.median(warm_ms), 1) if warm_ms else None,
        "totalPssKb": total_pss_kb,
        "totalFramesRendered": total_frames,
        "jankyFrames": janky_frames,
    }


def backup_installed_base_apk(adb: str, serial: str, slug: str, pkg: str) -> Optional[str]:
    dst_dir = ROLLBACK_DIR / slug
    dst_dir.mkdir(parents=True, exist_ok=True)
    marker = dst_dir / "base.apk"
    if marker.is_file() and marker.stat().st_size > 0:
        return str(dst_dir.relative_to(ROOT).as_posix())
    paths = adb_cmd(adb, serial, ["shell", "pm", "path", pkg], timeout=20)
    remotes = [ln[len("package:"):].strip() for ln in paths.stdout.splitlines() if ln.startswith("package:")]
    if not remotes:
        return None
    for remote in remotes:
        fname = pathlib.PurePosixPath(remote).name
        adb_cmd(adb, serial, ["pull", remote, str(dst_dir / fname)], timeout=180)
    if marker.is_file():
        return str(dst_dir.relative_to(ROOT).as_posix())
    return None


def audit_logcat_for_pkg(adb: str, serial: str, pkg: str, pid: Optional[str]) -> Tuple[List[str], List[str], List[str]]:
    logs = adb_cmd(adb, serial, ["logcat", "-d", "-v", "time"], timeout=35)
    crashes: List[str] = []
    anrs: List[str] = []
    aurora_samples: List[str] = []

    lines = logs.stdout.splitlines()
    in_pkg_crash = False
    crash_window = 0
    for ln in lines:
        if f"ANR in {pkg}" in ln:
            anrs.append(sanitize_log_line(ln))
        if "FATAL EXCEPTION" in ln:
            in_pkg_crash = False
            crash_window = 12
        elif crash_window > 0:
            crash_window -= 1
            if f"Process: {pkg}" in ln or (pid and f"({pid})" in ln):
                in_pkg_crash = True
            if in_pkg_crash:
                crashes.append(sanitize_log_line(ln))
        if (pkg in ln or (pid and f" {pid} " in ln) or "app.zaxor." in ln):
            if any(pat in ln for pat in CRASH_PATTERNS if pat != "FATAL EXCEPTION"):
                crashes.append(sanitize_log_line(ln))
            if ("Aurora" in ln or "Zaxor" in ln or "X0R" in ln) and len(aurora_samples) < 8:
                aurora_samples.append(sanitize_log_line(ln))

    return crashes[:20], anrs[:10], aurora_samples


def test_single_app(
    adb: str,
    aapt2: str,
    serial: str,
    app_entry: Dict[str, Any],
    cold_runs: int,
) -> Dict[str, Any]:
    slug = app_entry["slug"]
    stock_pkg = app_entry["packageName"]
    ver = app_entry["activeBaseline"]["versionName"]
    vc = app_entry["activeBaseline"]["versionCode"]

    installed_cert = get_installed_cert_sha256(adb, serial, stock_pkg)
    is_continuity = installed_cert == MORPHE_CONTINUITY_CERT

    if is_continuity:
        patched_apk = OUTPUTS_DIR / f"{slug}-standard-patched.apk"
        install_mode = "IN_PLACE_CONTINUITY_UPGRADE"
    else:
        patched_apk = OUTPUTS_DIR / f"{slug}-clone-patched.apk"
        install_mode = "SIDE_BY_SIDE_CLONE_ISOLATED"

    if not patched_apk.is_file():
        return {
            "slug": slug,
            "packageName": stock_pkg,
            "status": "BLOCKED",
            "reason": f"Missing built patched APK: {patched_apk}",
        }

    meta = inspect_apk_package_and_hub(aapt2, patched_apk, slug)
    target_pkg = meta["packageName"] or stock_pkg

    # 1. Baseline benchmark (stock or previous continuity build) & rollback backup
    rollback_path = None
    if is_continuity:
        rollback_path = backup_installed_base_apk(adb, serial, slug, stock_pkg)
    stock_comp = resolve_launch_component(adb, serial, stock_pkg, meta["launchableActivity"])
    baseline_perf = measure_performance(adb, serial, stock_pkg, stock_comp, cold_runs=cold_runs, warm_runs=2)
    adb_cmd(adb, serial, ["shell", "am", "force-stop", stock_pkg], timeout=20)

    # 2. Install patched APK
    t_inst = time.time()
    inst = adb_cmd(adb, serial, ["install", "-r", "--no-streaming", str(patched_apk)], timeout=240)
    if inst.returncode != 0 or "Success" not in inst.stdout:
        # Retry standard streaming install
        inst = adb_cmd(adb, serial, ["install", "-r", str(patched_apk)], timeout=240)
    install_elapsed_sec = round(time.time() - t_inst, 2)
    if inst.returncode != 0 or "Success" not in inst.stdout:
        return {
            "slug": slug,
            "packageName": stock_pkg,
            "targetPackage": target_pkg,
            "installMode": install_mode,
            "status": "FAIL",
            "stage": "INSTALL",
            "error": sanitize_log_line((inst.stderr or inst.stdout).strip()),
        }

    # 3. Strict ART dex2oat bytecode verification, then restore speed-profile for apples-to-apples benchmarks
    art_res = art_verify_gate.verify_package(adb, serial, target_pkg)
    adb_cmd(adb, serial, ["shell", "cmd", "package", "compile", "-m", "speed-profile", "-f", target_pkg], timeout=90)
    pre_grant_permissions_and_clear_dialogs(adb, serial, target_pkg)

    # 4. Functional launch, Hub opening, lifecycle & logcat audit
    adb_cmd(adb, serial, ["shell", "am", "force-stop", target_pkg], timeout=20)
    adb_cmd(adb, serial, ["logcat", "-c"], timeout=20)

    target_comp = resolve_launch_component(adb, serial, target_pkg, meta["launchableActivity"])
    launch_ok = False
    hub_opened = False
    restart_ok = False
    pid_after_launch = None

    if target_comp:
        st = adb_cmd(
            adb,
            serial,
            ["shell", "am", "start", "-W", "--activity-clear-task", "-n", target_comp],
            timeout=35,
        )
        time.sleep(1.5)
        pid_after_launch = wait_for_pid(adb, serial, target_pkg, attempts=6, interval=0.6)
        launch_ok = (st.returncode == 0) and ("Error" not in st.stdout) and bool(pid_after_launch)

    # Open Aurora X0R Settings Hub via explicit SettingsActivity, deep-link scheme, or embedded host page
    if meta["settingsActivity"]:
        hub_st = adb_cmd(
            adb,
            serial,
            ["shell", "am", "start", "-W", "-n", f"{target_pkg}/{meta['settingsActivity']}"],
            timeout=25,
        )
        time.sleep(1.5)
        focus = adb_cmd(adb, serial, ["shell", "dumpsys", "activity", "activities"], timeout=25)
        hub_opened = (
            (hub_st.returncode == 0 and "Error" not in hub_st.stdout)
            and (meta["settingsActivity"] in focus.stdout or target_pkg in focus.stdout)
        )
    if not hub_opened and slug == "locket" and target_comp and meta["deepLink"]:
        dl_st = adb_cmd(
            adb,
            serial,
            [
                "shell",
                "am",
                "start",
                "-W",
                "-n",
                target_comp,
                "-a",
                "android.intent.action.VIEW",
                "-d",
                meta["deepLink"],
            ],
            timeout=25,
        )
        time.sleep(2.0)
        locket_log = adb_cmd(adb, serial, ["logcat", "-d"], timeout=20).stdout
        hub_opened = (
            dl_st.returncode == 0
            and "Error" not in dl_st.stdout
            and (
                "Opened LocketPatchesDialog" in locket_log
                or "Intercepted com.locket.locket://x/extras" in locket_log
            )
        )
    elif not hub_opened and slug == "zalo":
        zalo_chk = adb_cmd(
            adb,
            serial,
            [
                "shell",
                f"su -c 'test -s /data/data/{target_pkg}/shared_prefs/zaxor_settings.xml && echo ZAXOR_ZALO_HUB_OK'",
            ],
            timeout=15,
        )
        hub_opened = launch_ok and ("ZAXOR_ZALO_HUB_OK" in zalo_chk.stdout)
    elif not hub_opened and meta["deepLink"]:
        dl_st = adb_cmd(
            adb,
            serial,
            ["shell", "am", "start", "-W", "-a", "android.intent.action.VIEW", "-d", meta["deepLink"], target_pkg],
            timeout=25,
        )
        time.sleep(1.5)
        hub_opened = dl_st.returncode == 0 and "Error" not in dl_st.stdout

    # Background -> foreground -> process restart lifecycle check
    adb_cmd(adb, serial, ["shell", "input", "keyevent", "KEYCODE_HOME"], timeout=15)
    time.sleep(0.6)
    if target_comp:
        adb_cmd(adb, serial, ["shell", "am", "force-stop", target_pkg], timeout=20)
        adb_cmd(adb, serial, ["shell", "am", "force-stop", "com.lbe.security.miui"], timeout=15)
        time.sleep(0.5)
        st2 = adb_cmd(
            adb,
            serial,
            ["shell", "am", "start", "-W", "--activity-clear-task", "-n", target_comp],
            timeout=35,
        )
        time.sleep(1.2)
        pid2 = wait_for_pid(adb, serial, target_pkg, attempts=6, interval=0.6)
        restart_ok = (st2.returncode == 0) and bool(pid2)
        pid_after_launch = pid2 if pid2 else pid_after_launch

    crashes, anrs, aurora_logs = audit_logcat_for_pkg(adb, serial, target_pkg, pid_after_launch)

    # 5. Patched performance benchmark
    patched_perf = measure_performance(adb, serial, target_pkg, target_comp, cold_runs=cold_runs, warm_runs=2)
    adb_cmd(adb, serial, ["shell", "am", "force-stop", target_pkg], timeout=20)

    overall_pass = (
        art_res["status"] == "PASS"
        and launch_ok
        and restart_ok
        and len(crashes) == 0
        and len(anrs) == 0
    )

    return {
        "slug": slug,
        "appName": app_entry.get("appName") or app_entry.get("displayName") or slug,
        "stockPackage": stock_pkg,
        "testedPackage": target_pkg,
        "versionName": ver,
        "versionCode": vc,
        "installMode": install_mode,
        "rollbackApk": rollback_path,
        "patchedApkRelPath": patched_apk.relative_to(ROOT).as_posix(),
        "patchedApkSizeBytes": patched_apk.stat().st_size,
        "installElapsedSec": install_elapsed_sec,
        "artVerifyStatus": art_res["status"],
        "artHardVerifyErrors": art_res["hard_verify_errors"],
        "artVerifySamples": art_res["samples"],
        "launchOk": launch_ok,
        "auroraHubOpened": hub_opened,
        "restartRecoveryOk": restart_ok,
        "patchInducedCrashesCount": len(crashes),
        "patchInducedAnrsCount": len(anrs),
        "crashSamples": crashes,
        "anrSamples": anrs,
        "sanitizedAuroraLogSamples": aurora_logs,
        "baselinePerformance": baseline_perf,
        "patchedPerformance": patched_perf,
        "status": "PASS" if overall_pass else "FAIL",
    }


def main() -> int:
    ap = argparse.ArgumentParser(description="KazeXor Omega 19-App Physical Device QA & Performance Benchmarker")
    ap.add_argument("--serial", default="49d8c506", help="Target physical Android device serial")
    ap.add_argument("--app", default="", help="Optional single app slug or comma-separated slugs")
    ap.add_argument("--cold-runs", type=int, default=3, help="Number of cold startup runs per app")
    args = ap.parse_args()

    adb = str(DEFAULT_ADB)
    aapt2 = str(DEFAULT_AAPT2)
    ssot = json.loads((ROOT / "docs" / "compatibility" / "app-baseline.json").read_text(encoding="utf-8"))
    all_ssot_apps = ssot.get("apps") or ssot.get("applications") or []
    apps = list(all_ssot_apps)
    if args.app:
        wanted = {s.strip() for s in args.app.split(",") if s.strip()}
        apps = [a for a in apps if a["slug"] in wanted]

    coord = DeviceCoordinator(serial=args.serial, adb_path=adb)
    owner_name = "omega-device-qa-benchmark"
    enq = coord.enqueue(
        project="kazexor-patches",
        package="all-19-omega",
        artifact_sha256=f"omega-{int(time.time())}",
        owner=owner_name,
        pid=os.getpid(),
    )
    job_id = enq["job"]["job_id"]
    deadline = time.time() + 300.0
    token = None
    while time.time() < deadline:
        acq = coord.acquire(job_id=job_id, owner=owner_name, pid=os.getpid(), check_device=True)
        if acq.get("acquired"):
            token = acq["token"]
            break
        time.sleep(2.0)
    if not token:
        raise RuntimeError(f"Could not acquire exclusive DeviceCoordinator lease on {args.serial} for job {job_id}")

    REPORTS_DIR.mkdir(parents=True, exist_ok=True)
    out_path = REPORTS_DIR / "device_qa_benchmark.json"
    existing_doc: Dict[str, Any] = {}
    if out_path.is_file():
        try:
            existing_doc = json.loads(out_path.read_text(encoding="utf-8"))
        except Exception:
            existing_doc = {}
    results_by_slug: Dict[str, Any] = {
        r["slug"]: r for r in existing_doc.get("results", []) if isinstance(r, dict) and r.get("slug")
    }

    try:
        dev_model = adb_cmd(adb, args.serial, ["shell", "getprop", "ro.product.model"], timeout=15).stdout.strip()
        dev_sdk = adb_cmd(adb, args.serial, ["shell", "getprop", "ro.build.version.sdk"], timeout=15).stdout.strip()
        dev_rel = adb_cmd(adb, args.serial, ["shell", "getprop", "ro.build.version.release"], timeout=15).stdout.strip()
        dev_abi = adb_cmd(adb, args.serial, ["shell", "getprop", "ro.product.cpu.abi"], timeout=15).stdout.strip()

        for a in apps:
            coord.heartbeat(token)
            t0 = time.time()
            res = test_single_app(adb, aapt2, args.serial, a, cold_runs=args.cold_runs)
            res["qaElapsedSec"] = round(time.time() - t0, 2)
            results_by_slug[a["slug"]] = res
            print(
                f"[{res['status']}] {a['slug']:12s} | mode={res.get('installMode','N/A'):28s} "
                f"| art={res.get('artVerifyStatus')} | launch={res.get('launchOk')} | hub={res.get('auroraHubOpened')} "
                f"| crashes={res.get('patchInducedCrashesCount')} | anrs={res.get('patchInducedAnrsCount')} "
                f"| cold={res.get('baselinePerformance',{}).get('coldStartupMedianMs')}->"
                f"{res.get('patchedPerformance',{}).get('coldStartupMedianMs')}ms ({res['qaElapsedSec']}s)",
                flush=True,
            )

            ordered = [results_by_slug[x["slug"]] for x in all_ssot_apps if x["slug"] in results_by_slug]
            doc = {
                "schemaVersion": "1.0.0",
                "generatedAtUtc": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
                "device": {
                    "serial": args.serial,
                    "model": dev_model,
                    "androidRelease": dev_rel,
                    "sdkInt": dev_sdk,
                    "abi": dev_abi,
                },
                "appsTestedCount": len(ordered),
                "passCount": sum(1 for r in ordered if r.get("status") == "PASS"),
                "failCount": sum(1 for r in ordered if r.get("status") != "PASS"),
                "results": ordered,
            }
            out_path.write_text(json.dumps(doc, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")
    finally:
        coord.release(token)

    failed = [r["slug"] for r in results_by_slug.values() if r.get("status") != "PASS"]
    return 0 if not failed else 1


if __name__ == "__main__":
    sys.exit(main())
