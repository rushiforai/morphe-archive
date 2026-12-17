#!/usr/bin/env python3
"""
Host-wide Shared-Device Coordinator, FIFO Testing Queue & Enforced ADB Broker.

Uses a Windows OS-backed named mutex (kernel32.CreateMutexW) + atomic fsync/os.replace
JSON state persistence so multiple concurrent agents/projects safely serialize exclusive
physical Android device ownership per ADB serial number.

Bên gọi tạo riêng 32 byte ngẫu nhiên cho mỗi lần xếp hàng và mỗi lượt cấp quyền.
Truyền dạng hex qua KAZEXOR_QUEUE_SECRET khi gọi enqueue và KAZEXOR_LEASE_TOKEN
khi gọi acquire. Giữ các giá trị trong bộ nhớ của bên gọi. JSON chỉ trả trạng thái.
"""

from __future__ import annotations

import argparse
import ctypes
import hashlib
import json
import os
import platform
import re
import secrets
import shutil
import socket
import subprocess
import sys
import time
from contextlib import contextmanager
from datetime import datetime, timezone
from pathlib import Path
from typing import Any, Dict, List, Optional

DEFAULT_TTL_SEC = 300
DEFAULT_ADB_TIMEOUT_SEC = 180
SERIAL_RE = re.compile(r"^[A-Za-z0-9][A-Za-z0-9._:-]{0,127}$")
WAIT_OBJECT_0 = 0x00000000
WAIT_ABANDONED = 0x00000080
PROCESS_QUERY_LIMITED_INFORMATION = 0x1000
STILL_ACTIVE = 259
ERROR_ACCESS_DENIED = 5

FORBIDDEN_ADB_SUBCOMMANDS = frozenset({
    "kill-server",
    "start-server",
    "reconnect",
    "disconnect",
    "connect",
    "root",
    "unroot",
    "tcpip",
    "usb",
    "mdns",
    "pair",
    "nodaemon",
    "reboot",
    "reboot-bootloader",
    "sideload",
    "remount",
    "disable-verity",
    "enable-verity",
    "emu",
    "forward",
    "reverse",
})


class CoordinatorStateError(RuntimeError):
    """Raised when persistent state exists but cannot be safely read or parsed."""

_WIN_KERNEL32 = None


def _get_win_kernel32():
    global _WIN_KERNEL32
    if _WIN_KERNEL32 is None:
        k32 = ctypes.WinDLL("kernel32", use_last_error=True)
        k32.OpenProcess.argtypes = [ctypes.c_uint32, ctypes.c_bool, ctypes.c_uint32]
        k32.OpenProcess.restype = ctypes.c_void_p
        k32.GetExitCodeProcess.argtypes = [ctypes.c_void_p, ctypes.POINTER(ctypes.c_uint32)]
        k32.GetExitCodeProcess.restype = ctypes.c_bool
        k32.CreateMutexW.argtypes = [ctypes.c_void_p, ctypes.c_bool, ctypes.c_wchar_p]
        k32.CreateMutexW.restype = ctypes.c_void_p
        k32.WaitForSingleObject.argtypes = [ctypes.c_void_p, ctypes.c_uint32]
        k32.WaitForSingleObject.restype = ctypes.c_uint32
        k32.ReleaseMutex.argtypes = [ctypes.c_void_p]
        k32.ReleaseMutex.restype = ctypes.c_bool
        k32.CloseHandle.argtypes = [ctypes.c_void_p]
        k32.CloseHandle.restype = ctypes.c_bool
        _WIN_KERNEL32 = k32
    return _WIN_KERNEL32


def utc_now_iso() -> str:
    return datetime.now(timezone.utc).isoformat()


def default_state_dir() -> Path:
    override = os.environ.get("KAZEXOR_DEVICE_COORD_DIR")
    if override:
        return Path(override)
    local_app = os.environ.get("LOCALAPPDATA")
    if local_app:
        return Path(local_app) / "kazexor-device-coordinator"
    return Path.home() / ".kazexor-device-coordinator"


def is_pid_alive(pid: int) -> bool:
    if pid <= 0:
        return False
    if os.name == "nt":
        k32 = _get_win_kernel32()
        handle = k32.OpenProcess(PROCESS_QUERY_LIMITED_INFORMATION, False, int(pid))
        if not handle:
            err = ctypes.get_last_error()
            return err == ERROR_ACCESS_DENIED
        try:
            exit_code = ctypes.c_uint32(0)
            if not k32.GetExitCodeProcess(handle, ctypes.byref(exit_code)):
                return False
            return exit_code.value == STILL_ACTIVE
        finally:
            k32.CloseHandle(handle)
    try:
        os.kill(pid, 0)
        return True
    except ProcessLookupError:
        return False
    except PermissionError:
        return True
    except OSError:
        return False


def validate_serial(serial: str) -> str:
    if not serial or not SERIAL_RE.match(serial):
        raise ValueError(f"Invalid ADB serial format: {serial!r}")
    return serial


def _sha256_hex(secret: str) -> str:
    return hashlib.sha256(secret.encode("utf-8")).hexdigest()


def _safe_int(value: Any, default: int = 0) -> int:
    try:
        return int(value)
    except (TypeError, ValueError):
        return default


def state_file_path(state_dir: Path, serial: str) -> Path:
    validate_serial(serial)
    safe_serial = "".join(c if c.isalnum() or c in "._-" else "_" for c in serial)
    serial_hash = hashlib.sha256(serial.encode("utf-8")).hexdigest()[:8]
    return state_dir / f"device_{safe_serial}_{serial_hash}.json"


def _ensure_private_dir(state_dir: Path) -> None:
    state_dir.mkdir(parents=True, exist_ok=True)
    if os.name != "nt":
        try:
            os.chmod(state_dir, 0o700)
        except OSError:
            pass


@contextmanager
def device_mutex(state_dir: Path, serial: str, timeout_ms: int = 15000):
    _ensure_private_dir(state_dir)
    # Hash the canonical state file path so the exact serial shares a single OS mutex.
    canonical = state_file_path(state_dir, serial).resolve()
    key = hashlib.sha256(str(canonical).encode("utf-8")).hexdigest()[:24]
    if os.name == "nt":
        k32 = _get_win_kernel32()
        mutex_name = f"Local\\KazeXorDeviceCoord_{key}"
        handle = k32.CreateMutexW(None, False, mutex_name)
        if not handle:
            raise OSError(f"CreateMutexW failed for {mutex_name} (err={ctypes.get_last_error()})")
        acquired = False
        try:
            res = k32.WaitForSingleObject(handle, timeout_ms)
            if res not in (WAIT_OBJECT_0, WAIT_ABANDONED):
                raise TimeoutError(f"Timed out waiting for OS mutex {mutex_name} (code={res})")
            acquired = True
            yield
        finally:
            if acquired:
                k32.ReleaseMutex(handle)
            k32.CloseHandle(handle)
    else:
        import fcntl

        lock_path = state_dir / f".mutex_{key}.lock"
        deadline = time.monotonic() + (timeout_ms / 1000.0)
        with open(lock_path, "a+") as f:
            while True:
                try:
                    fcntl.flock(f.fileno(), fcntl.LOCK_EX | fcntl.LOCK_NB)
                    break
                except BlockingIOError:
                    if time.monotonic() >= deadline:
                        raise TimeoutError(f"Timed out waiting for POSIX lock {lock_path}")
                    time.sleep(0.05)
            try:
                yield
            finally:
                fcntl.flock(f.fileno(), fcntl.LOCK_UN)


def load_state(path: Path, serial: str) -> Dict[str, Any]:
    default_doc = {
        "schema": "kazexor-device-coord-v1",
        "serial": serial,
        "active_lease": None,
        "queue": [],
        "history": [],
    }
    if not path.exists():
        return default_doc
    last_err: Optional[Exception] = None
    data: Any = None
    for attempt in range(5):
        try:
            with open(path, "r", encoding="utf-8") as f:
                data = json.load(f)
            last_err = None
            break
        except PermissionError as exc:
            last_err = exc
            time.sleep(0.05 * (attempt + 1))
        except (OSError, json.JSONDecodeError) as exc:
            raise CoordinatorStateError(f"Failed to read coordinator state {path}: {exc}") from exc
    if last_err is not None:
        raise CoordinatorStateError(f"Timed out reading locked coordinator state {path}: {last_err}") from last_err
    if not isinstance(data, dict):
        raise CoordinatorStateError(f"Corrupted coordinator state {path}: root is not a JSON object")
    data.setdefault("schema", "kazexor-device-coord-v1")
    data.setdefault("serial", serial)
    data.setdefault("active_lease", None)
    data.setdefault("queue", [])
    data.setdefault("history", [])
    return data


def save_state_atomic(path: Path, data: Dict[str, Any]) -> None:
    _ensure_private_dir(path.parent)
    tmp = path.parent / f".{path.name}.{os.getpid()}.{secrets.token_hex(4)}.tmp"
    payload = json.dumps(data, indent=2, sort_keys=True) + "\n"
    try:
        flags = os.O_WRONLY | os.O_CREAT | os.O_EXCL
        fd = os.open(str(tmp), flags, 0o600)
        try:
            with os.fdopen(fd, "w", encoding="utf-8") as f:
                f.write(payload)
                f.flush()
                os.fsync(f.fileno())
        except Exception:
            raise
        if os.name != "nt":
            try:
                os.chmod(tmp, 0o600)
            except OSError:
                pass
        last_err: Optional[Exception] = None
        for attempt in range(5):
            try:
                os.replace(tmp, path)
                return
            except PermissionError as exc:
                last_err = exc
                time.sleep(0.05 * (attempt + 1))
        if last_err is not None:
            raise last_err
    except Exception:
        try:
            if tmp.exists():
                tmp.unlink()
        except OSError:
            pass
        raise


def archive_entry(state: Dict[str, Any], entry: Dict[str, Any]) -> None:
    history: List[Dict[str, Any]] = state["history"]
    history.append(entry)
    if len(history) > 100:
        del history[:-100]


def attempt_safe_recovery(state: Dict[str, Any], now_ts: float) -> Optional[Dict[str, Any]]:
    """
    Never steals ownership solely on timeout. Only recovers an active lease or dead queued head
    entries when the owning host matches this host AND its OS PID is confirmed dead.
    """
    local_host = socket.gethostname()
    recovered_active: Optional[Dict[str, Any]] = None

    lease = state.get("active_lease")
    if lease:
        owner_host = lease.get("host", "")
        owner_pid = _safe_int(lease.get("pid", 0))
        same_host = owner_host == local_host
        if same_host and not is_pid_alive(owner_pid):
            recovered = dict(lease)
            recovered["status"] = "RECOVERED"
            recovered["released_at"] = utc_now_iso()
            recovered["recovery_reason"] = f"Owner PID {owner_pid} confirmed dead on host {owner_host}"
            recovered.pop("token", None)
            recovered.pop("token_sha256", None)
            archive_entry(state, recovered)
            state["active_lease"] = None
            recovered_active = recovered

    # Prune crashed same-host jobs anywhere in the FIFO queue so dead jobs cannot deadlock
    # or poison duplicate detection for subsequent live submissions.
    queue: List[Dict[str, Any]] = state.get("queue", [])
    kept_queue: List[Dict[str, Any]] = []
    pruned_any = False
    for entry in queue:
        entry_host = entry.get("host", "")
        entry_pid = _safe_int(entry.get("pid", 0))
        if entry_host == local_host and entry_pid > 0 and not is_pid_alive(entry_pid):
            dead_job = dict(entry)
            dead_job["status"] = "RECOVERED_QUEUED"
            dead_job["released_at"] = utc_now_iso()
            dead_job["recovery_reason"] = f"Queued owner PID {entry_pid} confirmed dead on host {entry_host}"
            dead_job.pop("queue_secret_sha256", None)
            archive_entry(state, dead_job)
            pruned_any = True
            if recovered_active is None:
                recovered_active = dead_job
        else:
            kept_queue.append(entry)
    if pruned_any:
        state["queue"] = kept_queue

    return recovered_active


def _resolve_owner_pid(explicit_pid: Optional[int]) -> int:
    if explicit_pid is not None and _safe_int(explicit_pid) > 0:
        return _safe_int(explicit_pid)
    # Never record the ephemeral CLI subprocess os.getpid() which exits immediately; use parent PID.
    ppid = os.getppid()
    return ppid if ppid > 0 else os.getpid()


def _lease_token_matches(lease: Optional[Dict[str, Any]], provided: Optional[str]) -> bool:
    if not lease or not provided:
        return False
    expected_hash = lease.get("token_sha256")
    if expected_hash:
        return secrets.compare_digest(expected_hash, _sha256_hex(provided))
    expected_plain = lease.get("token")
    if expected_plain:
        return secrets.compare_digest(expected_plain, provided)
    return False


def _queue_secret_matches(job: Dict[str, Any], provided: Optional[str]) -> bool:
    expected_hash = job.get("queue_secret_sha256")
    if not expected_hash:
        return True
    if not provided:
        return False
    return secrets.compare_digest(expected_hash, _sha256_hex(provided))


def _resolve_token(arg_token: Optional[str]) -> Optional[str]:
    if arg_token:
        return arg_token
    return os.environ.get("KAZEXOR_LEASE_TOKEN")


def _resolve_queue_secret(arg_secret: Optional[str]) -> Optional[str]:
    if arg_secret:
        return arg_secret
    return os.environ.get("KAZEXOR_QUEUE_SECRET")


def cmd_enqueue(args: argparse.Namespace) -> int:
    state_dir = default_state_dir()
    path = state_file_path(state_dir, args.serial)
    with device_mutex(state_dir, args.serial):
        state = load_state(path, args.serial)
        now_ts = time.time()
        recovered = attempt_safe_recovery(state, now_ts)

        # Duplicate-job prevention across active lease + FIFO queue
        active = state.get("active_lease")
        if (
            active
            and active.get("package") == args.package
            and active.get("artifact_sha256") == args.sha256
        ):
            if recovered is not None:
                save_state_atomic(path, state)
            print(json.dumps({"ok": True, "duplicate": True, "status": "ACTIVE", "job_id": active["job_id"]}))
            return 0
        for idx, q in enumerate(state["queue"]):
            if q.get("package") == args.package and q.get("artifact_sha256") == args.sha256:
                if recovered is not None:
                    save_state_atomic(path, state)
                print(
                    json.dumps(
                        {
                            "ok": True,
                            "duplicate": True,
                            "status": "QUEUED",
                            "job_id": q["job_id"],
                            "position": idx,
                        }
                    )
                )
                return 0

        job_id = f"job-{int(now_ts)}-{secrets.token_hex(4)}"
        queue_secret = _resolve_queue_secret(None)
        if not queue_secret or not re.fullmatch(r"[0-9a-fA-F]{64}", queue_secret):
            print(json.dumps({"ok": False, "error": "Set a fresh 32-byte hex KAZEXOR_QUEUE_SECRET"}))
            return 3
        job = {
            "job_id": job_id,
            "queue_secret_sha256": _sha256_hex(queue_secret),
            "serial": args.serial,
            "project": args.project,
            "package": args.package,
            "artifact_sha256": args.sha256,
            "owner": args.owner,
            "host": socket.gethostname(),
            "pid": _resolve_owner_pid(args.pid),
            "enqueued_at": utc_now_iso(),
            "status": "QUEUED",
        }
        state["queue"].append(job)
        pos = len(state["queue"]) - 1
        save_state_atomic(path, state)
        print(
            json.dumps(
                {
                    "ok": True,
                    "duplicate": False,
                    "status": "QUEUED",
                    "job_id": job_id,
                    "position": pos,
                }
            )
        )
        return 0


def cmd_acquire(args: argparse.Namespace) -> int:
    state_dir = default_state_dir()
    path = state_file_path(state_dir, args.serial)
    deadline = time.monotonic() + max(0, int(args.wait_sec))
    queue_secret = _resolve_queue_secret(args.queue_secret)

    while True:
        with device_mutex(state_dir, args.serial):
            state = load_state(path, args.serial)
            now_ts = time.time()
            recovered = attempt_safe_recovery(state, now_ts)

            queue: List[Dict[str, Any]] = state["queue"]
            idx = next((i for i, q in enumerate(queue) if q["job_id"] == args.job_id), -1)
            if idx < 0:
                if recovered is not None:
                    save_state_atomic(path, state)
                print(json.dumps({"ok": False, "error": f"Job {args.job_id} not found in queue"}))
                return 2

            if not _queue_secret_matches(queue[idx], queue_secret):
                if recovered is not None:
                    save_state_atomic(path, state)
                print(json.dumps({"ok": False, "error": "Invalid or missing queue secret for job"}))
                return 3

            if state["active_lease"] is None and idx == 0:
                token = _resolve_token(None)
                if not token or not re.fullmatch(r"[0-9a-fA-F]{64}", token) or token == queue_secret:
                    print(json.dumps({"ok": False, "error": "Set a distinct 32-byte hex KAZEXOR_LEASE_TOKEN"}))
                    return 3
                job = queue.pop(0)
                lease = {
                    "job_id": job["job_id"],
                    "token_sha256": _sha256_hex(token),
                    "serial": args.serial,
                    "project": job["project"],
                    "package": job["package"],
                    "artifact_sha256": job["artifact_sha256"],
                    "owner": args.owner or job["owner"],
                    "host": socket.gethostname(),
                    "pid": _safe_int(args.pid) if args.pid is not None and _safe_int(args.pid) > 0 else _safe_int(job["pid"]),
                    "acquired_at": utc_now_iso(),
                    "heartbeat_at": utc_now_iso(),
                    "heartbeat_ts": now_ts,
                    "ttl_seconds": int(args.ttl),
                    "status": "ACTIVE",
                }
                state["active_lease"] = lease
                save_state_atomic(path, state)
                public_lease = dict(lease)
                public_lease.pop("token_sha256", None)
                print(json.dumps({"ok": True, "acquired": True, "job_id": job["job_id"], "lease": public_lease}))
                return 0

            if recovered is not None:
                save_state_atomic(path, state)
            holder = state["active_lease"]["job_id"] if state["active_lease"] else None
            if time.monotonic() >= deadline:
                print(
                    json.dumps(
                        {
                            "ok": False,
                            "acquired": False,
                            "position": idx,
                            "active_job_id": holder,
                            "error": "Device busy or job not at head of FIFO queue",
                        }
                    )
                )
                return 1
        time.sleep(0.25)


def cmd_heartbeat(args: argparse.Namespace) -> int:
    state_dir = default_state_dir()
    path = state_file_path(state_dir, args.serial)
    token = _resolve_token(args.token)
    with device_mutex(state_dir, args.serial):
        state = load_state(path, args.serial)
        lease = state.get("active_lease")
        if not lease or lease.get("serial") != args.serial or not _lease_token_matches(lease, token):
            print(json.dumps({"ok": False, "error": "Stale or invalid ownership token"}))
            return 3
        lease["heartbeat_at"] = utc_now_iso()
        lease["heartbeat_ts"] = time.time()
        save_state_atomic(path, state)
        print(json.dumps({"ok": True, "job_id": lease["job_id"], "heartbeat_at": lease["heartbeat_at"]}))
        return 0


def cmd_release(args: argparse.Namespace) -> int:
    state_dir = default_state_dir()
    path = state_file_path(state_dir, args.serial)
    token = _resolve_token(args.token)
    with device_mutex(state_dir, args.serial):
        state = load_state(path, args.serial)
        lease = state.get("active_lease")
        if not lease or lease.get("serial") != args.serial or not _lease_token_matches(lease, token):
            print(json.dumps({"ok": False, "error": "Stale or invalid ownership token"}))
            return 3
        done = dict(lease)
        done.pop("token", None)
        done.pop("token_sha256", None)
        done["status"] = args.status
        done["released_at"] = utc_now_iso()
        if args.note:
            done["note"] = args.note
        archive_entry(state, done)
        state["active_lease"] = None
        save_state_atomic(path, state)
        print(json.dumps({"ok": True, "released": True, "job_id": done["job_id"], "status": args.status}))
        return 0


def cmd_cancel(args: argparse.Namespace) -> int:
    state_dir = default_state_dir()
    path = state_file_path(state_dir, args.serial)
    queue_secret = _resolve_queue_secret(args.queue_secret)
    with device_mutex(state_dir, args.serial):
        state = load_state(path, args.serial)
        queue: List[Dict[str, Any]] = state["queue"]
        idx = next((i for i, q in enumerate(queue) if q["job_id"] == args.job_id), -1)
        if idx < 0:
            print(json.dumps({"ok": False, "error": f"Job {args.job_id} not found in queue"}))
            return 2
        if not _queue_secret_matches(queue[idx], queue_secret):
            print(json.dumps({"ok": False, "error": "Invalid or missing queue secret for job"}))
            return 3
        removed = dict(queue.pop(idx))
        removed.pop("queue_secret_sha256", None)
        removed["status"] = "CANCELED"
        removed["released_at"] = utc_now_iso()
        archive_entry(state, removed)
        save_state_atomic(path, state)
        print(json.dumps({"ok": True, "canceled": True, "job_id": removed["job_id"]}))
        return 0


def cmd_recover(args: argparse.Namespace) -> int:
    state_dir = default_state_dir()
    path = state_file_path(state_dir, args.serial)
    with device_mutex(state_dir, args.serial):
        state = load_state(path, args.serial)
        recovered = attempt_safe_recovery(state, time.time())
        if recovered:
            save_state_atomic(path, state)
        print(json.dumps({"ok": True, "recovered": recovered is not None, "entry": recovered}))
        return 0


def cmd_status(args: argparse.Namespace) -> int:
    state_dir = default_state_dir()
    path = state_file_path(state_dir, args.serial)
    with device_mutex(state_dir, args.serial):
        state = load_state(path, args.serial)
        now_ts = time.time()
        redacted = dict(state)
        redacted["queue"] = [
            {k: v for k, v in q.items() if k != "queue_secret_sha256"}
            for q in state.get("queue", [])
        ]
        if redacted.get("active_lease"):
            lease_copy = dict(redacted["active_lease"])
            lease_copy.pop("token_sha256", None)
            lease_copy["token"] = "<redacted>"
            lease_copy["pid_alive"] = (
                is_pid_alive(_safe_int(lease_copy.get("pid", 0)))
                if lease_copy.get("host") == socket.gethostname()
                else None
            )
            hb_ts = lease_copy.get("heartbeat_ts")
            if isinstance(hb_ts, (int, float)):
                age = max(0.0, now_ts - float(hb_ts))
                lease_copy["heartbeat_age_sec"] = round(age, 2)
                ttl = _safe_int(lease_copy.get("ttl_seconds"), DEFAULT_TTL_SEC)
                lease_copy["ttl_exceeded"] = age > ttl
            redacted["active_lease"] = lease_copy
        print(json.dumps(redacted, indent=2))
        return 0


def resolve_adb_binary(explicit: Optional[str]) -> str:
    if explicit:
        cand = Path(explicit)
        if cand.name.lower() not in ("adb", "adb.exe") or not cand.is_file():
            raise ValueError(f"Invalid --adb-path (must point to an existing adb/adb.exe executable): {explicit}")
        return str(cand.resolve())
    env_sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    if env_sdk:
        cand = Path(env_sdk) / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb")
        if cand.is_file():
            return str(cand)
    local_app = os.environ.get("LOCALAPPDATA")
    if local_app:
        cand = Path(local_app) / "Android" / "Sdk" / "platform-tools" / "adb.exe"
        if cand.is_file():
            return str(cand)
    found = shutil.which("adb")
    if found:
        return found
    raise FileNotFoundError("adb binary not found")


def validate_adb_args(raw_args: List[str]) -> List[str]:
    adb_args = list(raw_args)
    if adb_args and adb_args[0] == "--":
        adb_args = adb_args[1:]
    if not adb_args:
        raise ValueError("No ADB arguments specified.")
    # Reject global transport/server flags before the subcommand so callers cannot escape -s <serial>.
    if adb_args[0].startswith("-"):
        raise PermissionError(f"Leading ADB global flag '{adb_args[0]}' is forbidden through the broker.")
    subcmd = adb_args[0].lower()
    if subcmd in FORBIDDEN_ADB_SUBCOMMANDS:
        raise PermissionError(f"Disruptive ADB server/transport command '{adb_args[0]}' is forbidden.")
    return adb_args


def cmd_adb(args: argparse.Namespace) -> int:
    try:
        adb_args = validate_adb_args(args.adb_args)
    except ValueError as exc:
        sys.stderr.write(f"ERROR: {exc}\n")
        return 2
    except PermissionError as exc:
        sys.stderr.write(f"ERROR: {exc}\n")
        return 4

    try:
        adb_bin = resolve_adb_binary(args.adb_path)
    except (ValueError, FileNotFoundError) as exc:
        sys.stderr.write(f"ERROR: {exc}\n")
        return 4

    state_dir = default_state_dir()
    path = state_file_path(state_dir, args.serial)
    token = _resolve_token(args.token)
    with device_mutex(state_dir, args.serial):
        state = load_state(path, args.serial)
        lease = state.get("active_lease")
        if not lease or lease.get("serial") != args.serial or not _lease_token_matches(lease, token):
            sys.stderr.write("ERROR: Stale or invalid device ownership token; ADB command rejected.\n")
            return 3
        lease["heartbeat_at"] = utc_now_iso()
        lease["heartbeat_ts"] = time.time()
        save_state_atomic(path, state)

    timeout = max(1, int(args.timeout))
    try:
        child_env = os.environ.copy()
        child_env.pop("KAZEXOR_QUEUE_SECRET", None)
        child_env.pop("KAZEXOR_LEASE_TOKEN", None)
        proc = subprocess.run([adb_bin, "-s", args.serial, *adb_args], timeout=timeout, env=child_env)
        return proc.returncode
    except subprocess.TimeoutExpired:
        sys.stderr.write(f"ERROR: ADB command timed out after {timeout}s.\n")
        return 124


def build_parser() -> argparse.ArgumentParser:
    p = argparse.ArgumentParser(description="KazeXor Host-Wide Shared-Device FIFO Coordinator & ADB Broker")
    sub = p.add_subparsers(dest="cmd", required=True)

    enq = sub.add_parser("enqueue", help="Register a job using a fresh 32-byte hex KAZEXOR_QUEUE_SECRET")
    enq.add_argument("--serial", required=True)
    enq.add_argument("--project", required=True)
    enq.add_argument("--package", required=True)
    enq.add_argument("--sha256", required=True)
    enq.add_argument("--owner", required=True)
    enq.add_argument("--pid", type=int, default=None)
    enq.set_defaults(func=cmd_enqueue)

    acq = sub.add_parser("acquire", help="Acquire at FIFO head with a distinct 32-byte hex KAZEXOR_LEASE_TOKEN")
    acq.add_argument("--serial", required=True)
    acq.add_argument("--job-id", required=True)
    acq.add_argument("--queue-secret", default=None)
    acq.add_argument("--owner", default=None)
    acq.add_argument("--pid", type=int, default=None)
    acq.add_argument("--ttl", type=int, default=DEFAULT_TTL_SEC)
    acq.add_argument("--wait-sec", type=int, default=0)
    acq.set_defaults(func=cmd_acquire)

    hb = sub.add_parser("heartbeat", help="Refresh active lease heartbeat")
    hb.add_argument("--serial", required=True)
    hb.add_argument("--token", default=None)
    hb.set_defaults(func=cmd_heartbeat)

    rel = sub.add_parser("release", help="Safely release ownership so next FIFO job proceeds")
    rel.add_argument("--serial", required=True)
    rel.add_argument("--token", default=None)
    rel.add_argument("--status", choices=["COMPLETED", "FAILED", "RELEASED"], default="COMPLETED")
    rel.add_argument("--note", default="")
    rel.set_defaults(func=cmd_release)

    can = sub.add_parser("cancel", help="Remove a queued job cleanly before acquisition")
    can.add_argument("--serial", required=True)
    can.add_argument("--job-id", required=True)
    can.add_argument("--queue-secret", default=None)
    can.set_defaults(func=cmd_cancel)

    rec = sub.add_parser("recover", help="Safely recover lease/head ONLY if owning PID is confirmed dead")
    rec.add_argument("--serial", required=True)
    rec.set_defaults(func=cmd_recover)

    st = sub.add_parser("status", help="Read-only queue and active lease inspection")
    st.add_argument("--serial", required=True)
    st.set_defaults(func=cmd_status)

    adb = sub.add_parser("adb", help="Execute an ADB command gated by valid active ownership token")
    adb.add_argument("--serial", required=True)
    adb.add_argument("--token", default=None)
    adb.add_argument("--adb-path", default=None)
    adb.add_argument("--timeout", type=int, default=DEFAULT_ADB_TIMEOUT_SEC)
    adb.add_argument("adb_args", nargs=argparse.REMAINDER)
    adb.set_defaults(func=cmd_adb)

    return p


def main(argv: Optional[List[str]] = None) -> int:
    parser = build_parser()
    args = parser.parse_args(argv)
    try:
        validate_serial(args.serial)
        return int(args.func(args))
    except (ValueError, CoordinatorStateError) as exc:
        sys.stderr.write(f"ERROR: {exc}\n")
        return 5


if __name__ == "__main__":
    raise SystemExit(main())
