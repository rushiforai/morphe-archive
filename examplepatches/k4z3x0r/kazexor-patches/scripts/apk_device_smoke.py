#!/usr/bin/env python3
"""Install a supplied patched APK on an attached Android device and smoke its launch."""
from __future__ import annotations

import argparse
from collections import Counter
import hashlib
import json
import os
import pathlib
import re
import socket
import subprocess
import sys
import time
import uuid
from datetime import datetime, timezone


COORDINATOR = pathlib.Path(__file__).with_name("device_coordinator.py")


def coordinator_command(adb: str, serial: str, state_dir: pathlib.Path | None,
                        *args: str) -> list[str]:
    command = [sys.executable, str(COORDINATOR), "--serial", serial]
    if state_dir is not None:
        command.extend(("--state-dir", str(state_dir)))
    command.extend(("--adb", adb, *args))
    return command


def adb_run(adb: str, serial: str, state_dir: pathlib.Path | None, token: str,
            *args: str, timeout: int = 45) -> str:
    command = coordinator_command(
        adb, serial, state_dir, "adb-exec", "--token", token,
        "--timeout", str(timeout), "--", *args,
    )
    proc = subprocess.run(command, text=True, capture_output=True, timeout=timeout + 10)
    if proc.returncode:
        raise RuntimeError(
            f"coordinated adb {args[0]} failed ({proc.returncode}): "
            f"{proc.stderr.strip()[:1200]}"
        )
    return proc.stdout.strip()


def coordinator_json(adb: str, serial: str, state_dir: pathlib.Path | None,
                     *args: str, allowed: tuple[int, ...] = (0,), timeout: int = 20) -> tuple[int, dict]:
    proc = subprocess.run(
        coordinator_command(adb, serial, state_dir, *args),
        text=True, capture_output=True, timeout=timeout,
    )
    try:
        payload = json.loads(proc.stdout)
    except json.JSONDecodeError as exc:
        raise RuntimeError(
            f"Device coordinator returned invalid JSON ({proc.returncode}): "
            f"{proc.stderr.strip()[:1000]}"
        ) from exc
    if proc.returncode not in allowed:
        raise RuntimeError(
            f"Device coordinator {args[0]} failed ({proc.returncode}): "
            f"{payload.get('reason', proc.stderr.strip())}"
        )
    return proc.returncode, payload


def new_log_lines(previous: str, current: str) -> str:
    remaining = Counter(previous.splitlines())
    added = []
    for line in current.splitlines():
        if remaining[line]:
            remaining[line] -= 1
        else:
            added.append(line)
    return "\n".join(added)


def acquire_lease(args: argparse.Namespace, owner: str, artifact_sha256: str) -> tuple[str, str]:
    _, enqueued = coordinator_json(
        args.adb, args.serial, args.state_dir,
        "enqueue", "--project", "apk-device-smoke", "--package", args.package,
        "--sha256", artifact_sha256, "--owner", owner, "--pid", str(os.getpid()),
    )
    if enqueued.get("status") != "ENQUEUED":
        raise RuntimeError(
            "The same package and APK already has a queued or active device job; "
            "preserving the existing owner's FIFO position."
        )
    job_id = enqueued["job"]["job_id"]
    deadline = time.monotonic() + args.queue_timeout_seconds
    last_reason = "waiting for FIFO lease"
    while time.monotonic() < deadline:
        code, acquired = coordinator_json(
            args.adb, args.serial, args.state_dir,
            "acquire", "--job-id", job_id, "--owner", owner,
            "--pid", str(os.getpid()), "--check-device", allowed=(0, 2),
        )
        if code == 0 and acquired.get("acquired"):
            return job_id, acquired["token"]
        last_reason = acquired.get("reason", "device lease not acquired")
        if code != 2 or "owner mismatch" in last_reason:
            break
        time.sleep(min(5, max(0, deadline - time.monotonic())))
    coordinator_json(
        args.adb, args.serial, args.state_dir, "cancel",
        "--job-id", job_id, "--owner", owner, allowed=(0, 2),
    )
    raise RuntimeError(f"Could not acquire device FIFO lease: {last_reason}")


def check_launch(package: str, launch: str, activities: str) -> None:
    if not re.search(r"^Status:\s*ok\s*$", launch, re.MULTILINE):
        raise RuntimeError("Activity manager did not confirm launch")
    # A native process can exit without leaving an AndroidRuntime exception.
    component = re.compile(rf"(?<![\w.]){re.escape(package)}/")
    if not any(component.search(line) and re.search(r"(?:ResumedActivity|mResumed|topResumed)", line)
               for line in activities.splitlines()):
        raise RuntimeError("Target has no resumed activity after launch")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--adb", default="adb")
    parser.add_argument("--aapt", default="aapt")
    parser.add_argument("--serial", required=True)
    parser.add_argument("--state-dir", type=pathlib.Path,
                        help="Shared coordinator directory; defaults to the coordinator's host-wide store")
    parser.add_argument("--owner", default=f"{socket.gethostname()}-apk-smoke-{uuid.uuid4().hex[:10]}")
    parser.add_argument("--queue-timeout-seconds", type=int, default=600)
    parser.add_argument("--apk", required=True, type=pathlib.Path)
    parser.add_argument("--package", required=True)
    parser.add_argument("--expected-api", type=int)
    parser.add_argument("--locales", default="en-US,vi-VN,ar")
    parser.add_argument("--screenshots", type=pathlib.Path)
    parser.add_argument("--launch-seconds", type=int, default=8)
    parser.add_argument("--report", type=pathlib.Path, required=True)
    args = parser.parse_args()
    if not args.apk.is_file():
        parser.error(f"APK does not exist: {args.apk}")
    if not re.fullmatch(r"[A-Za-z0-9_.]+", args.package):
        parser.error("--package must be an Android package name")
    if args.queue_timeout_seconds <= 0:
        parser.error("--queue-timeout-seconds must be positive")
    result = {"serial": args.serial, "package": args.package, "apk": args.apk.name,
              "started_at": datetime.now(timezone.utc).isoformat(), "locales": [],
              "status": "failed", "device_lease": "not_acquired"}
    token = None
    try:
        manifest = subprocess.run([args.aapt, "dump", "badging", str(args.apk)], text=True,
                                  capture_output=True, timeout=30)
        package_match = re.search(r"^package: name='([^']+)'", manifest.stdout, re.M)
        if manifest.returncode or not package_match:
            raise RuntimeError("Could not read APK application id with aapt")
        if package_match.group(1) != args.package:
            raise RuntimeError(f"APK package {package_match.group(1)} does not match requested {args.package}")
        devices = subprocess.run([args.adb, "devices"], text=True, capture_output=True, check=True).stdout
        if not re.search(rf"^{re.escape(args.serial)}\s+device$", devices, re.M):
            raise RuntimeError(f"Device {args.serial} is not attached and authorized")
        artifact_sha256 = hashlib.sha256(args.apk.read_bytes()).hexdigest()
        result["apk_sha256"] = artifact_sha256
        job_id, token = acquire_lease(args, args.owner, artifact_sha256)
        result["device_lease"] = "acquired"
        result["device_job_id"] = job_id
        coordinated = lambda *command, timeout=45: adb_run(
            args.adb, args.serial, args.state_dir, token, *command, timeout=timeout
        )
        result["model"] = coordinated("shell", "getprop", "ro.product.model")
        result["android"] = coordinated("shell", "getprop", "ro.build.version.release")
        result["api"] = coordinated("shell", "getprop", "ro.build.version.sdk")
        if args.expected_api is not None and result["api"].strip() != str(args.expected_api):
            raise RuntimeError(f"Expected API {args.expected_api}, got {result['api']}")
        installed = coordinated("shell", "pm", "path", args.package)
        if not installed.startswith("package:"):
            raise RuntimeError(f"Baseline app {args.package} must already be installed; no APK is uninstalled")
        install_output = coordinated("install", "-r", "-t", str(args.apk), timeout=180)
        if "Success" not in install_output:
            raise RuntimeError(f"APK install did not report success: {install_output[:400]}")
        resolved = coordinated("shell", "cmd", "package", "resolve-activity", "--brief", args.package)
        component = next((line for line in reversed(resolved.splitlines()) if "/" in line and args.package in line), "")
        if not component:
            raise RuntimeError(f"No launch activity resolved for {args.package}: {resolved[:500]}")
        crash_log_args = ("logcat", "-d", "-t", "1500", "AndroidRuntime:E", "*:S")
        log_before_launch = coordinated(*crash_log_args, timeout=45)
        for locale in (item.strip() for item in args.locales.split(",") if item.strip()):
            if not re.fullmatch(r"[A-Za-z]{2,3}(?:-[A-Za-z0-9]{2,8})*", locale):
                raise RuntimeError(f"Invalid locale tag: {locale}")
            coordinated("shell", "am", "force-stop", args.package)
            # Android 13+ supports per-app locales. Older releases use the system locale only
            # when the caller has configured a dedicated test device accordingly.
            if int(result["api"]) >= 33:
                coordinated("shell", "cmd", "locale", "set-app-locales",
                            args.package, "--user", "0", "--locales", locale)
            launch = coordinated("shell", "am", "start", "-W", "-n", component, timeout=60)
            time.sleep(max(1, min(args.launch_seconds, 30)))
            if args.screenshots:
                args.screenshots.mkdir(parents=True, exist_ok=True)
                safe = re.sub(r"[^A-Za-z0-9_-]", "_", locale)
                remote = f"/sdcard/zaxor-smoke-{safe}.png"
                coordinated("shell", "screencap", "-p", remote)
                coordinated("pull", remote, str(args.screenshots / f"{safe}.png"))
                coordinated("shell", "rm", "-f", remote)
            args_log = coordinated(*crash_log_args, timeout=45)
            new_logs = new_log_lines(log_before_launch, args_log)
            if re.search(
                    rf"FATAL EXCEPTION.*?Process:\s*{re.escape(args.package)}(?:,|\s)", new_logs, re.S):
                raise RuntimeError(f"Fatal AndroidRuntime crash after launch at locale {locale}")
            check_launch(args.package, launch, coordinated("shell", "dumpsys", "activity", "activities"))
            log_before_launch = args_log
            result["locales"].append({"locale": locale, "launched": True,
                                       "screenshot": f"{re.sub(r'[^A-Za-z0-9_-]', '_', locale)}.png" if args.screenshots else None})
        result["status"] = "passed"
    except Exception as exc:
        result["error"] = str(exc)
    finally:
        if token:
            try:
                _, released = coordinator_json(
                    args.adb, args.serial, args.state_dir,
                    "release", "--token", token,
                    "--final-status", "COMPLETED" if result["status"] == "passed" else "FAILED",
                )
                if not released.get("released"):
                    raise RuntimeError(released.get("reason", "device lease release failed"))
                result["device_lease"] = "released"
            except Exception as exc:
                result["status"] = "failed"
                result["error"] = f"{result.get('error', '')}; device lease release failed: {exc}".strip("; ")
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(result, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(json.dumps(result, indent=2, ensure_ascii=False))
    return 0 if result["status"] == "passed" else 1


if __name__ == "__main__":
    raise SystemExit(main())
