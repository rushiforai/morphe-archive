#!/usr/bin/env python3
"""Host-wide Shared Android Device Coordinator & Persistent FIFO Testing Queue.

Provides atomic OS-backed synchronization (Windows named Mutex via kernel32),
transactional JSON state per ADB device serial, unique ownership tokens,
duplicate-job prevention, heartbeat tracking, crash-safe stale-owner recovery
(verifying owning PID termination), and a token-enforced ADB execution wrapper.
"""

from __future__ import annotations

import argparse
import ctypes
import json
import os
import secrets
import socket
import subprocess
import sys
import time
import uuid
from contextlib import contextmanager
from pathlib import Path
from typing import Any, Dict, Iterator, List, Optional

DEFAULT_COORDINATOR_DIR = Path.home() / ".zaxor-device-coordinator"
MUTEX_NAME = "Local\\ZaxorSharedDeviceCoordinatorV1"
DEFAULT_TTL_SEC = 120.0
WAIT_OBJECT_0 = 0x00000000
WAIT_ABANDONED = 0x00000080
STILL_ACTIVE = 259
PROCESS_QUERY_LIMITED_INFORMATION = 0x1000


def coordinator_dir(override: Optional[str] = None) -> Path:
    raw = override or os.environ.get("ZAXOR_DEVICE_COORDINATOR_DIR")
    path = Path(raw) if raw else DEFAULT_COORDINATOR_DIR
    path.mkdir(parents=True, exist_ok=True)
    return path


def is_pid_alive(pid: int) -> bool:
    if pid <= 0:
        return False
    if os.name == "nt":
        kernel32 = ctypes.windll.kernel32
        handle = kernel32.OpenProcess(PROCESS_QUERY_LIMITED_INFORMATION, False, int(pid))
        if not handle:
            return False
        try:
            exit_code = ctypes.c_ulong(0)
            if not kernel32.GetExitCodeProcess(handle, ctypes.byref(exit_code)):
                return False
            return exit_code.value == STILL_ACTIVE
        finally:
            kernel32.CloseHandle(handle)
    try:
        os.kill(pid, 0)
        return True
    except OSError:
        return False


@contextmanager
def host_mutex(base_dir: Path, timeout_ms: int = 15000) -> Iterator[None]:
    """Acquire an atomic host-wide Windows named mutex (or lockfile fallback)."""
    if os.name == "nt":
        kernel32 = ctypes.windll.kernel32
        suffix = hex(abs(hash(str(base_dir.resolve()))))[2:10]
        name = f"{MUTEX_NAME}_{suffix}"
        handle = kernel32.CreateMutexW(None, False, name)
        if not handle:
            raise RuntimeError(f"CreateMutexW failed: {ctypes.GetLastError()}")
        res = kernel32.WaitForSingleObject(handle, int(timeout_ms))
        if res not in (WAIT_OBJECT_0, WAIT_ABANDONED):
            kernel32.CloseHandle(handle)
            raise TimeoutError(f"Timed out acquiring coordinator mutex {name} (code={res})")
        try:
            yield
        finally:
            kernel32.ReleaseMutex(handle)
            kernel32.CloseHandle(handle)
    else:
        import fcntl

        lock_path = base_dir / ".coordinator.lock"
        with open(lock_path, "a+") as fh:
            fcntl.flock(fh.fileno(), fcntl.LOCK_EX)
            try:
                yield
            finally:
                fcntl.flock(fh.fileno(), fcntl.LOCK_UN)


def _state_path(base_dir: Path) -> Path:
    return base_dir / "state.json"


def _load_state(base_dir: Path) -> Dict[str, Any]:
    path = _state_path(base_dir)
    if not path.is_file():
        return {"version": 1, "devices": {}, "history": []}
    with open(path, "r", encoding="utf-8") as fh:
        data = json.load(fh)
    data.setdefault("version", 1)
    data.setdefault("devices", {})
    data.setdefault("history", [])
    return data


def _save_state_atomic(base_dir: Path, state: Dict[str, Any]) -> None:
    path = _state_path(base_dir)
    tmp = base_dir / f"state.{os.getpid()}.{secrets.token_hex(4)}.tmp"
    with open(tmp, "w", encoding="utf-8") as fh:
        json.dump(state, fh, indent=2, sort_keys=True)
        fh.flush()
        os.fsync(fh.fileno())
    os.replace(tmp, path)


def _device_slot(state: Dict[str, Any], serial: str) -> Dict[str, Any]:
    devices = state["devices"]
    if serial not in devices:
        devices[serial] = {"serial": serial, "active": None, "queue": []}
    return devices[serial]


def _maybe_recover_stale_owner(slot: Dict[str, Any], state: Dict[str, Any], now: float) -> Optional[Dict[str, Any]]:
    """Safely recover ONLY when heartbeat expired AND owning process is confirmed dead on this host."""
    active = slot.get("active")
    if not active:
        return None
    ttl = float(active.get("ttl_sec", DEFAULT_TTL_SEC))
    last_hb = float(active.get("last_heartbeat_at", active.get("acquired_at", 0.0)))
    expired = (now - last_hb) > ttl
    if not expired:
        return None
    same_host = active.get("hostname") == socket.gethostname()
    pid = int(active.get("pid", -1))
    # Never steal from a live process merely because a timeout elapsed.
    if same_host and is_pid_alive(pid):
        return None
    if not same_host:
        return None
    recovered = dict(active)
    recovered["status"] = "RECOVERED"
    recovered["recovered_at"] = now
    recovered["token"] = "<redacted>"
    state["history"].append(recovered)
    state["history"] = state["history"][-100:]
    slot["active"] = None
    return recovered


def enqueue_job(
    base_dir: Path,
    serial: str,
    project: str,
    package_name: str,
    artifact_sha256: str,
    owner: str,
    pid: Optional[int] = None,
    ttl_sec: float = DEFAULT_TTL_SEC,
) -> Dict[str, Any]:
    now = time.time()
    host = socket.gethostname()
    proc_pid = int(pid if pid is not None else os.getpid())
    with host_mutex(base_dir):
        state = _load_state(base_dir)
        slot = _device_slot(state, serial)
        _maybe_recover_stale_owner(slot, state, now)

        # Duplicate-job prevention across active + queued entries
        active = slot.get("active")
        if active and active.get("package_name") == package_name and active.get("artifact_sha256") == artifact_sha256:
            return {"status": "DUPLICATE_ACTIVE", "job_id": active["job_id"], "position": 0}
        for idx, q in enumerate(slot["queue"]):
            if q.get("package_name") == package_name and q.get("artifact_sha256") == artifact_sha256:
                return {"status": "DUPLICATE_QUEUED", "job_id": q["job_id"], "position": idx + 1}

        job = {
            "job_id": f"job-{uuid.uuid4().hex[:12]}",
            "device_serial": serial,
            "project": project,
            "package_name": package_name,
            "artifact_sha256": artifact_sha256,
            "owner": owner,
            "hostname": host,
            "pid": proc_pid,
            "ttl_sec": float(ttl_sec),
            "queued_at": now,
            "status": "QUEUED",
        }
        slot["queue"].append(job)
        pos = len(slot["queue"])
        _save_state_atomic(base_dir, state)
        return {"status": "QUEUED", "job_id": job["job_id"], "position": pos}


def try_acquire(base_dir: Path, serial: str, job_id: str, pid: Optional[int] = None) -> Dict[str, Any]:
    now = time.time()
    proc_pid = int(pid if pid is not None else os.getpid())
    with host_mutex(base_dir):
        state = _load_state(base_dir)
        slot = _device_slot(state, serial)
        recovered = _maybe_recover_stale_owner(slot, state, now)

        if slot.get("active") is not None:
            active = slot["active"]
            pos = next((i + 1 for i, q in enumerate(slot["queue"]) if q["job_id"] == job_id), -1)
            return {
                "acquired": False,
                "reason": "DEVICE_BUSY",
                "active_job_id": active["job_id"],
                "active_owner": active["owner"],
                "queue_position": pos,
            }

        queue: List[Dict[str, Any]] = slot["queue"]
        if not queue:
            return {"acquired": False, "reason": "JOB_NOT_QUEUED", "queue_position": -1}
        if queue[0]["job_id"] != job_id:
            pos = next((i + 1 for i, q in enumerate(queue) if q["job_id"] == job_id), -1)
            return {
                "acquired": False,
                "reason": "NOT_HEAD_OF_QUEUE",
                "head_job_id": queue[0]["job_id"],
                "queue_position": pos,
            }

        head = queue.pop(0)
        token = secrets.token_hex(24)
        head["status"] = "ACTIVE"
        head["token"] = token
        head["pid"] = proc_pid
        head["acquired_at"] = now
        head["last_heartbeat_at"] = now
        slot["active"] = head
        _save_state_atomic(base_dir, state)
        return {
            "acquired": True,
            "job_id": head["job_id"],
            "token": token,
            "device_serial": serial,
            "recovered_previous": recovered["job_id"] if recovered else None,
        }


def heartbeat(base_dir: Path, serial: str, token: str) -> Dict[str, Any]:
    now = time.time()
    with host_mutex(base_dir):
        state = _load_state(base_dir)
        slot = _device_slot(state, serial)
        active = slot.get("active")
        if not active or not secrets.compare_digest(str(active.get("token", "")), str(token)):
            return {"ok": False, "reason": "STALE_OR_INVALID_TOKEN"}
        active["last_heartbeat_at"] = now
        _save_state_atomic(base_dir, state)
        return {"ok": True, "job_id": active["job_id"], "last_heartbeat_at": now}


def release(base_dir: Path, serial: str, token: str, outcome: str = "RELEASED") -> Dict[str, Any]:
    now = time.time()
    with host_mutex(base_dir):
        state = _load_state(base_dir)
        slot = _device_slot(state, serial)
        active = slot.get("active")
        if not active or not secrets.compare_digest(str(active.get("token", "")), str(token)):
            return {"released": False, "reason": "STALE_OR_INVALID_TOKEN"}
        done = dict(active)
        done["status"] = outcome
        done["released_at"] = now
        done["token"] = "<redacted>"
        state["history"].append(done)
        state["history"] = state["history"][-100:]
        slot["active"] = None
        next_job = slot["queue"][0]["job_id"] if slot["queue"] else None
        _save_state_atomic(base_dir, state)
        return {"released": True, "job_id": done["job_id"], "next_queued_job_id": next_job}


def validate_token(base_dir: Path, serial: str, token: str) -> bool:
    now = time.time()
    with host_mutex(base_dir):
        state = _load_state(base_dir)
        slot = _device_slot(state, serial)
        active = slot.get("active")
        if not active:
            return False
        if not secrets.compare_digest(str(active.get("token", "")), str(token)):
            return False
        ttl = float(active.get("ttl_sec", DEFAULT_TTL_SEC))
        last_hb = float(active.get("last_heartbeat_at", active.get("acquired_at", 0.0)))
        return (now - last_hb) <= ttl


def adb_exec(base_dir: Path, serial: str, token: str, adb_path: str, adb_args: List[str]) -> int:
    """Enforces exclusive device ownership token before invoking ADB on the target serial."""
    if not validate_token(base_dir, serial, token):
        sys.stderr.write(f"ERROR: Stale or invalid device ownership token for serial {serial}.\n")
        return 2
    # Prevent disruptive global ADB commands through the wrapper.
    if adb_args and adb_args[0] in ("kill-server", "start-server", "reconnect"):
        sys.stderr.write(f"ERROR: Disruptive global ADB command '{adb_args[0]}' is forbidden.\n")
        return 3
    if len(adb_args) >= 2 and adb_args[0] == "logcat" and "-c" in adb_args:
        sys.stderr.write("ERROR: Clearing shared Logcat buffer ('logcat -c') is forbidden.\n")
        return 3
    cmd = [adb_path, "-s", serial] + adb_args
    proc = subprocess.run(cmd)
    return int(proc.returncode)


def status_snapshot(base_dir: Path, serial: Optional[str] = None) -> Dict[str, Any]:
    now = time.time()
    with host_mutex(base_dir):
        state = _load_state(base_dir)
        out: Dict[str, Any] = {"coordinator_dir": str(base_dir), "timestamp": now, "devices": {}}
        for dev_serial, slot in state["devices"].items():
            if serial and dev_serial != serial:
                continue
            active = slot.get("active")
            redacted_active = None
            if active:
                redacted_active = {k: ("<redacted>" if k == "token" else v) for k, v in active.items()}
            out["devices"][dev_serial] = {
                "active": redacted_active,
                "queue_length": len(slot.get("queue", [])),
                "queue": slot.get("queue", []),
            }
        return out


def main(argv: Optional[List[str]] = None) -> int:
    parser = argparse.ArgumentParser(description="Zaxor Shared Android Device Coordinator")
    parser.add_argument("--dir", dest="coord_dir", default=None, help="Coordinator state directory")
    sub = parser.add_subparsers(dest="cmd", required=True)

    p_status = sub.add_parser("status")
    p_status.add_argument("--serial", default=None)

    p_enq = sub.add_parser("enqueue")
    p_enq.add_argument("--serial", required=True)
    p_enq.add_argument("--project", required=True)
    p_enq.add_argument("--package", required=True)
    p_enq.add_argument("--sha256", required=True)
    p_enq.add_argument("--owner", required=True)
    p_enq.add_argument("--ttl", type=float, default=DEFAULT_TTL_SEC)

    p_acq = sub.add_parser("acquire")
    p_acq.add_argument("--serial", required=True)
    p_acq.add_argument("--job-id", required=True)

    p_hb = sub.add_parser("heartbeat")
    p_hb.add_argument("--serial", required=True)
    p_hb.add_argument("--token", required=True)

    p_rel = sub.add_parser("release")
    p_rel.add_argument("--serial", required=True)
    p_rel.add_argument("--token", required=True)
    p_rel.add_argument("--outcome", default="RELEASED")

    p_adb = sub.add_parser("adb-exec")
    p_adb.add_argument("--serial", required=True)
    p_adb.add_argument("--token", required=True)
    p_adb.add_argument("--adb", default="adb")
    p_adb.add_argument("adb_args", nargs=argparse.REMAINDER)

    args = parser.parse_args(argv)
    base_dir = coordinator_dir(args.coord_dir)

    if args.cmd == "status":
        print(json.dumps(status_snapshot(base_dir, args.serial), indent=2))
        return 0
    if args.cmd == "enqueue":
        print(json.dumps(enqueue_job(base_dir, args.serial, args.project, args.package, args.sha256, args.owner, ttl_sec=args.ttl)))
        return 0
    if args.cmd == "acquire":
        res = try_acquire(base_dir, args.serial, args.job_id)
        print(json.dumps(res))
        return 0 if res.get("acquired") else 1
    if args.cmd == "heartbeat":
        res = heartbeat(base_dir, args.serial, args.token)
        print(json.dumps(res))
        return 0 if res.get("ok") else 1
    if args.cmd == "release":
        res = release(base_dir, args.serial, args.token, args.outcome)
        print(json.dumps(res))
        return 0 if res.get("released") else 1
    if args.cmd == "adb-exec":
        adb_args = args.adb_args
        if adb_args and adb_args[0] == "--":
            adb_args = adb_args[1:]
        return adb_exec(base_dir, args.serial, args.token, args.adb, adb_args)
    return 1


if __name__ == "__main__":
    raise SystemExit(main())
