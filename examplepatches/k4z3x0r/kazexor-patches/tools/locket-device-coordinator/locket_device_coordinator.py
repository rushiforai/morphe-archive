#!/usr/bin/env python3
"""Host-wide Shared-Device Coordinator, Persistent FIFO Testing Queue, and ADB Broker.

Provides OS-mutex-backed atomic device ownership per Android ADB serial number,
persistent transactional FIFO scheduling, duplicate-job prevention, heartbeat
tracking, safe crash recovery (verifying BOTH owner PID termination and stale
heartbeat), cross-coordinator peer awareness, and token-gated ADB execution so
concurrent agents never collide on a shared physical Android device.
"""

from __future__ import annotations

import argparse
import contextlib
import ctypes
import hashlib
import hmac
import json
import os
import secrets
import shutil
import socket
import subprocess
import sys
import tempfile
import time
import uuid
from datetime import datetime, timezone
from pathlib import Path
from typing import Any, Dict, Iterator, List, Optional, Sequence

if os.name == "nt":
    from ctypes import wintypes

    _KERNEL32 = ctypes.WinDLL("kernel32", use_last_error=True)
    _KERNEL32.OpenProcess.argtypes = [wintypes.DWORD, wintypes.BOOL, wintypes.DWORD]
    _KERNEL32.OpenProcess.restype = wintypes.HANDLE
    _KERNEL32.GetExitCodeProcess.argtypes = [wintypes.HANDLE, ctypes.POINTER(wintypes.DWORD)]
    _KERNEL32.GetExitCodeProcess.restype = wintypes.BOOL
    _KERNEL32.CreateMutexW.argtypes = [ctypes.c_void_p, wintypes.BOOL, wintypes.LPCWSTR]
    _KERNEL32.CreateMutexW.restype = wintypes.HANDLE
    _KERNEL32.WaitForSingleObject.argtypes = [wintypes.HANDLE, wintypes.DWORD]
    _KERNEL32.WaitForSingleObject.restype = wintypes.DWORD
    _KERNEL32.ReleaseMutex.argtypes = [wintypes.HANDLE]
    _KERNEL32.ReleaseMutex.restype = wintypes.BOOL
    _KERNEL32.CloseHandle.argtypes = [wintypes.HANDLE]
    _KERNEL32.CloseHandle.restype = wintypes.BOOL
else:
    _KERNEL32 = None


def resolve_default_coordinator_dir() -> Path:
    env_dir = os.environ.get("ZAXOR_DEVICE_COORDINATOR_DIR")
    if env_dir:
        return Path(env_dir)
    if os.name == "nt":
        base = os.environ.get("LOCALAPPDATA") or str(Path.home() / "AppData" / "Local")
        return Path(base) / "zaxor-device-coordinator"
    xdg_state = os.environ.get("XDG_STATE_HOME")
    if xdg_state:
        return Path(xdg_state) / "zaxor-device-coordinator"
    return Path.home() / ".local" / "state" / "zaxor-device-coordinator"


def resolve_default_adb_path() -> str:
    env_adb = os.environ.get("ADB_PATH")
    if env_adb:
        return env_adb
    which_adb = shutil.which("adb")
    if which_adb:
        return which_adb
    candidates: List[Path] = []
    for sdk_env in ("ANDROID_SDK_ROOT", "ANDROID_HOME"):
        sdk_root = os.environ.get(sdk_env)
        if sdk_root:
            candidates.append(Path(sdk_root) / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb"))
    if os.name == "nt":
        local_app_data = os.environ.get("LOCALAPPDATA")
        if local_app_data:
            candidates.append(Path(local_app_data) / "Android" / "Sdk" / "platform-tools" / "adb.exe")
    else:
        candidates.append(Path.home() / "Android" / "Sdk" / "platform-tools" / "adb")
    for candidate in candidates:
        if candidate.is_file():
            return str(candidate)
    return "adb"


DEFAULT_COORDINATOR_DIR = resolve_default_coordinator_dir()
DEFAULT_ADB_PATH = resolve_default_adb_path()
STALE_HEARTBEAT_SECONDS = 180.0
HISTORY_LIMIT = 50
DEFAULT_ADB_TIMEOUT_SECONDS = 120.0

FORBIDDEN_ADB_SUBCOMMANDS = frozenset(
    {
        "kill-server",
        "start-server",
        "reconnect",
        "reboot",
        "disconnect",
        "usb",
        "tcpip",
    }
)


def utc_now_iso() -> str:
    return datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")


def sanitize_serial(serial: str) -> str:
    return "".join(c if c.isalnum() or c in "-_." else "_" for c in serial.strip())


def default_caller_pid() -> int:
    ppid = os.getppid()
    return ppid if ppid > 0 else os.getpid()


def redact_job(job: Optional[Dict[str, Any]]) -> Optional[Dict[str, Any]]:
    if not job:
        return None
    copy = dict(job)
    copy.pop("ownershipToken", None)
    return copy


def _ensure_private_dir(path: Path) -> None:
    path.mkdir(parents=True, exist_ok=True)
    if os.name != "nt":
        try:
            os.chmod(path, 0o700)
        except OSError:
            pass


def is_pid_alive(pid: int) -> bool:
    if pid <= 0:
        return False
    if os.name == "nt":
        assert _KERNEL32 is not None
        PROCESS_QUERY_LIMITED_INFORMATION = 0x1000
        STILL_ACTIVE = 259
        handle = _KERNEL32.OpenProcess(PROCESS_QUERY_LIMITED_INFORMATION, False, int(pid))
        if not handle:
            err = ctypes.get_last_error()
            return err == 5
        try:
            exit_code = wintypes.DWORD(0)
            if not _KERNEL32.GetExitCodeProcess(handle, ctypes.byref(exit_code)):
                return False
            return exit_code.value == STILL_ACTIVE
        finally:
            _KERNEL32.CloseHandle(handle)
    try:
        os.kill(pid, 0)
        return True
    except ProcessLookupError:
        return False
    except PermissionError:
        return True


@contextlib.contextmanager
def device_mutex(coord_dir: Path, serial: str, timeout_sec: float = 15.0) -> Iterator[None]:
    """Acquires an atomic OS-backed lock (Windows Named Mutex or POSIX flock)."""
    _ensure_private_dir(coord_dir)
    safe = sanitize_serial(serial)
    if os.name == "nt":
        assert _KERNEL32 is not None
        dir_hash = hashlib.sha256(str(coord_dir.resolve()).lower().encode("utf-8")).hexdigest()[:12]
        mutex_name = f"Local\\ZaxorDeviceCoordinator_{dir_hash}_{safe}"
        handle = _KERNEL32.CreateMutexW(None, False, mutex_name)
        if not handle:
            err = ctypes.get_last_error()
            raise RuntimeError(f"CreateMutexW failed for {mutex_name} (winerr={err})")
        owned = False
        try:
            wait_ms = int(max(100, timeout_sec * 1000))
            res = _KERNEL32.WaitForSingleObject(handle, wait_ms)
            if res not in (0x0, 0x80):
                raise TimeoutError(f"Timed out waiting for OS mutex {mutex_name} (code={res})")
            owned = True
            yield
        finally:
            if owned:
                _KERNEL32.ReleaseMutex(handle)
            _KERNEL32.CloseHandle(handle)
    else:
        import fcntl

        lock_path = coord_dir / f"device_{safe}.lock"
        with open(lock_path, "a+") as lf:
            deadline = time.monotonic() + timeout_sec
            while True:
                try:
                    fcntl.flock(lf.fileno(), fcntl.LOCK_EX | fcntl.LOCK_NB)
                    break
                except BlockingIOError:
                    if time.monotonic() >= deadline:
                        raise TimeoutError(f"Timed out waiting for flock {lock_path}")
                    time.sleep(0.05)
            try:
                yield
            finally:
                fcntl.flock(lf.fileno(), fcntl.LOCK_UN)


def state_file_path(coord_dir: Path, serial: str) -> Path:
    return coord_dir / f"device_{sanitize_serial(serial)}.json"


def _empty_state(serial: str) -> Dict[str, Any]:
    return {
        "schemaVersion": 1,
        "serial": serial,
        "activeOwner": None,
        "queue": [],
        "history": [],
        "updatedAt": utc_now_iso(),
    }


def load_state(coord_dir: Path, serial: str) -> Dict[str, Any]:
    path = state_file_path(coord_dir, serial)
    if not path.exists():
        return _empty_state(serial)
    try:
        with open(path, "r", encoding="utf-8") as f:
            data = json.load(f)
        if not isinstance(data, dict):
            raise ValueError("Coordinator state root is not a JSON object")
    except (ValueError, json.JSONDecodeError, OSError):
        quarantine = path.with_name(f"{path.name}.corrupt.{int(time.time())}")
        try:
            os.replace(path, quarantine)
        except OSError:
            pass
        return _empty_state(serial)
    data.setdefault("schemaVersion", 1)
    data.setdefault("serial", serial)
    data.setdefault("activeOwner", None)
    data.setdefault("queue", [])
    data.setdefault("history", [])
    return data


def save_state_atomic(coord_dir: Path, serial: str, state: Dict[str, Any]) -> None:
    _ensure_private_dir(coord_dir)
    state["updatedAt"] = utc_now_iso()
    target = state_file_path(coord_dir, serial)
    fd, tmp_name = tempfile.mkstemp(
        prefix=f".tmp_{sanitize_serial(serial)}_",
        suffix=".json",
        dir=str(coord_dir),
    )
    try:
        if os.name != "nt":
            try:
                os.fchmod(fd, 0o600)
            except OSError:
                pass
        with os.fdopen(fd, "w", encoding="utf-8", newline="\n") as f:
            json.dump(state, f, indent=2, ensure_ascii=False)
            f.flush()
            os.fsync(f.fileno())
        last_err: Optional[OSError] = None
        for attempt in range(8):
            try:
                os.replace(tmp_name, target)
                last_err = None
                break
            except PermissionError as exc:
                last_err = exc
                time.sleep(0.02 * (attempt + 1))
        if last_err is not None:
            raise last_err
    except Exception:
        try:
            os.unlink(tmp_name)
        except OSError:
            pass
        raise


def maybe_recover_dead_owner(
    state: Dict[str, Any],
    stale_sec: float = STALE_HEARTBEAT_SECONDS,
) -> Optional[Dict[str, Any]]:
    """Recovers abandoned ownership ONLY when heartbeat is stale AND owning host PID is verified dead."""
    owner = state.get("activeOwner")
    if not owner:
        return None
    owner_host = owner.get("host")
    owner_pid = int(owner.get("pid") or 0)
    local_host = socket.gethostname()
    if owner_host != local_host or owner_pid <= 0:
        return None
    if is_pid_alive(owner_pid):
        return None
    hb_epoch = float(owner.get("heartbeatEpoch") or 0.0)
    if stale_sec > 0.0 and hb_epoch > 0.0 and (time.time() - hb_epoch) < stale_sec:
        return None
    recovered = dict(owner)
    recovered.pop("ownershipToken", None)
    recovered["status"] = "RECOVERED_CRASH"
    recovered["releasedAt"] = utc_now_iso()
    recovered["recoveryReason"] = (
        f"Verified owner PID {owner_pid} on {local_host} exited and heartbeat exceeded {stale_sec:.0f}s"
    )
    state["activeOwner"] = None
    hist = state.setdefault("history", [])
    hist.append(recovered)
    if len(hist) > HISTORY_LIMIT:
        del hist[:-HISTORY_LIMIT]
    return recovered


def prune_dead_queued_heads(
    state: Dict[str, Any],
    stale_sec: float = STALE_HEARTBEAT_SECONDS,
) -> List[Dict[str, Any]]:
    """Prunes confirmed-dead head-of-queue entries whose waiter PID died and exceeded stale_sec."""
    local_host = socket.gethostname()
    pruned: List[Dict[str, Any]] = []
    now = time.time()
    queue = state.get("queue") or []
    while queue:
        head = queue[0]
        if head.get("host") != local_host:
            break
        head_pid = int(head.get("pid") or 0)
        enqueued_epoch = float(head.get("enqueuedEpoch") or 0.0)
        if head_pid <= 0 or is_pid_alive(head_pid):
            break
        if stale_sec > 0.0 and enqueued_epoch > 0.0 and (now - enqueued_epoch) < stale_sec:
            break
        dead = queue.pop(0)
        dead["status"] = "ABANDONED_QUEUED"
        dead["releasedAt"] = utc_now_iso()
        dead["recoveryReason"] = f"Queued waiter PID {head_pid} on {local_host} exited before acquire"
        hist = state.setdefault("history", [])
        hist.append(dead)
        if len(hist) > HISTORY_LIMIT:
            del hist[:-HISTORY_LIMIT]
        pruned.append(dead)
    return pruned


def find_active_peer_owner(
    serial: str,
    coord_dir: Path,
    peer_state_files: Optional[Sequence[Path]] = None,
) -> Optional[Dict[str, Any]]:
    """Read-only inspection of known host peer coordinators to avoid split-brain device collisions."""
    candidates: List[Path] = []
    if peer_state_files is not None:
        candidates.extend(peer_state_files)
    elif coord_dir.resolve() == DEFAULT_COORDINATOR_DIR.resolve():
        safe = sanitize_serial(serial)
        candidates.append(Path.home() / ".gemini" / "shared-device-coordinator" / f"device_{safe}.json")
        candidates.append(Path.home() / ".zaxor-device-coordinator" / "state.json")
        candidates.append(Path.home() / ".gemini" / "device-coordinator" / "state.json")

    local_host = socket.gethostname()
    for peer_path in candidates:
        if not peer_path.is_file():
            continue
        try:
            raw = json.loads(peer_path.read_text(encoding="utf-8"))
        except (OSError, ValueError):
            continue
        if not isinstance(raw, dict):
            continue
        active: Optional[Dict[str, Any]] = None
        if raw.get("serial") == serial and isinstance(raw.get("active"), dict):
            active = raw["active"]
        elif isinstance(raw.get("devices"), dict):
            slot = raw["devices"].get(serial)
            if isinstance(slot, dict):
                cand = slot.get("active") or slot.get("owner")
                if isinstance(cand, dict):
                    active = cand
        if not active:
            continue
        host = active.get("host") or active.get("hostname") or local_host
        pid = int(active.get("pid") or active.get("owner_pid") or 0)
        hb_at = float(active.get("heartbeat_at") or active.get("last_heartbeat_at") or 0.0)
        live_by_pid = (host == local_host and pid > 0 and is_pid_alive(pid))
        live_by_lease = (pid == 0 and hb_at > 0.0 and (time.time() - hb_at) < float(active.get("lease_seconds") or 180.0))
        if live_by_pid or live_by_lease:
            return {
                "coordinatorFile": str(peer_path),
                "owner": active.get("owner") or active.get("agent_id") or active.get("agent"),
                "jobId": active.get("job_id") or active.get("jobId"),
                "project": active.get("project"),
                "pid": pid,
            }
    return None


def enqueue_job(
    coord_dir: Path,
    serial: str,
    project: str,
    package: str,
    artifact_sha256: str,
    owner: str,
    pid: int,
    stale_sec: float = STALE_HEARTBEAT_SECONDS,
) -> Dict[str, Any]:
    with device_mutex(coord_dir, serial):
        state = load_state(coord_dir, serial)
        dirty = bool(maybe_recover_dead_owner(state, stale_sec=stale_sec))
        if prune_dead_queued_heads(state, stale_sec=stale_sec):
            dirty = True

        active = state.get("activeOwner")
        if (
            active
            and active.get("project") == project
            and active.get("package") == package
            and active.get("artifactSha256") == artifact_sha256
        ):
            if dirty:
                save_state_atomic(coord_dir, serial, state)
            return {"duplicate": True, "state": "ACTIVE", "job": redact_job(active)}
        for idx, q in enumerate(state["queue"]):
            if (
                q.get("project") == project
                and q.get("package") == package
                and q.get("artifactSha256") == artifact_sha256
            ):
                if dirty:
                    save_state_atomic(coord_dir, serial, state)
                return {"duplicate": True, "state": "QUEUED", "position": idx + 1, "job": redact_job(q)}
        now_ts = time.time()
        job = {
            "jobId": f"job-{uuid.uuid4().hex[:12]}",
            "serial": serial,
            "project": project,
            "package": package,
            "artifactSha256": artifact_sha256,
            "owner": owner,
            "host": socket.gethostname(),
            "pid": int(pid),
            "status": "QUEUED",
            "enqueuedAt": utc_now_iso(),
            "enqueuedEpoch": now_ts,
        }
        state["queue"].append(job)
        save_state_atomic(coord_dir, serial, state)
        return {"duplicate": False, "state": "QUEUED", "position": len(state["queue"]), "job": redact_job(job)}


def try_acquire(
    coord_dir: Path,
    serial: str,
    job_id: str,
    pid: int,
    wait_seconds: float = 0.0,
    poll_interval: float = 0.25,
    stale_sec: float = STALE_HEARTBEAT_SECONDS,
    peer_state_files: Optional[Sequence[Path]] = None,
) -> Dict[str, Any]:
    deadline = time.monotonic() + max(0.0, wait_seconds)
    while True:
        with device_mutex(coord_dir, serial):
            state = load_state(coord_dir, serial)
            recovered = maybe_recover_dead_owner(state, stale_sec=stale_sec)
            pruned = prune_dead_queued_heads(state, stale_sec=stale_sec)
            dirty = bool(recovered or pruned)

            active = state.get("activeOwner")
            peer_owner = find_active_peer_owner(serial, coord_dir, peer_state_files=peer_state_files)
            if (
                active is None
                and peer_owner is None
                and state["queue"]
                and state["queue"][0]["jobId"] == job_id
            ):
                job = state["queue"].pop(0)
                token = secrets.token_hex(24)
                now_iso = utc_now_iso()
                now_ts = time.time()
                job["status"] = "ACTIVE"
                job["pid"] = int(pid)
                job["host"] = socket.gethostname()
                job["ownershipToken"] = token
                job["acquiredAt"] = now_iso
                job["heartbeatAt"] = now_iso
                job["heartbeatEpoch"] = now_ts
                state["activeOwner"] = job
                save_state_atomic(coord_dir, serial, state)
                return {
                    "acquired": True,
                    "job": redact_job(job),
                    "ownershipToken": token,
                    "recoveredPrevious": recovered["jobId"] if recovered else None,
                }

            if dirty:
                save_state_atomic(coord_dir, serial, state)

            if active and active.get("jobId") == job_id:
                return {
                    "acquired": False,
                    "alreadyActive": True,
                    "activeOwner": active.get("owner"),
                    "activeJobId": active.get("jobId"),
                }

            pos = next((i + 1 for i, q in enumerate(state["queue"]) if q["jobId"] == job_id), -1)
            if pos == -1:
                return {"acquired": False, "error": f"Job {job_id} is not in queue for {serial}"}
            if time.monotonic() >= deadline:
                out: Dict[str, Any] = {
                    "acquired": False,
                    "queuePosition": pos,
                    "activeOwner": active.get("owner") if active else None,
                    "activeJobId": active.get("jobId") if active else None,
                }
                if peer_owner is not None:
                    out["peerBusy"] = True
                    out["peerOwner"] = peer_owner
                return out
        time.sleep(poll_interval)


def validate_token_locked(state: Dict[str, Any], job_id: str, token: str) -> Dict[str, Any]:
    active = state.get("activeOwner")
    if not active:
        raise PermissionError("No active owner holds this device.")
    stored_token = str(active.get("ownershipToken") or "")
    if (
        active.get("jobId") != job_id
        or not stored_token
        or not token
        or not hmac.compare_digest(stored_token, str(token))
    ):
        raise PermissionError(
            f"Stale or invalid ownership token for job={job_id} (active={active.get('jobId')})."
        )
    return active


def heartbeat(coord_dir: Path, serial: str, job_id: str, token: str) -> Dict[str, Any]:
    with device_mutex(coord_dir, serial):
        state = load_state(coord_dir, serial)
        active = validate_token_locked(state, job_id, token)
        active["heartbeatAt"] = utc_now_iso()
        active["heartbeatEpoch"] = time.time()
        save_state_atomic(coord_dir, serial, state)
        return {"ok": True, "jobId": job_id, "heartbeatAt": active["heartbeatAt"]}


def release(
    coord_dir: Path,
    serial: str,
    job_id: str,
    token: str,
    outcome: str = "COMPLETED",
    note: str = "",
) -> Dict[str, Any]:
    with device_mutex(coord_dir, serial):
        state = load_state(coord_dir, serial)
        active = validate_token_locked(state, job_id, token)
        finished = dict(active)
        finished.pop("ownershipToken", None)
        finished["status"] = outcome
        finished["releasedAt"] = utc_now_iso()
        if note:
            finished["note"] = note
        state["activeOwner"] = None
        hist = state.setdefault("history", [])
        hist.append(finished)
        if len(hist) > HISTORY_LIMIT:
            del hist[:-HISTORY_LIMIT]
        save_state_atomic(coord_dir, serial, state)
        return {
            "released": True,
            "job": finished,
            "nextQueuedJobId": state["queue"][0]["jobId"] if state["queue"] else None,
        }


def validate_adb_args(adb_args: Sequence[str]) -> None:
    if not adb_args:
        raise ValueError("Missing ADB arguments")
    first = adb_args[0].strip().lower()
    if first in FORBIDDEN_ADB_SUBCOMMANDS:
        raise PermissionError(f"Disruptive ADB command '{adb_args[0]}' is forbidden on shared devices.")
    if first == "logcat" and any(arg in ("-c", "--clear") for arg in adb_args[1:]):
        raise PermissionError("Clearing shared logcat buffer ('logcat -c/--clear') is forbidden.")
    if first == "shell":
        joined = " ".join(adb_args[1:]).lower()
        if "reboot" in joined.split() or "svc power reboot" in joined:
            raise PermissionError("Rebooting a shared device is forbidden.")


def exec_adb_guarded(
    coord_dir: Path,
    serial: str,
    job_id: str,
    token: str,
    adb_args: List[str],
    adb_path: str = DEFAULT_ADB_PATH,
    timeout_sec: float = DEFAULT_ADB_TIMEOUT_SECONDS,
) -> int:
    validate_adb_args(adb_args)
    with device_mutex(coord_dir, serial):
        state = load_state(coord_dir, serial)
        active = validate_token_locked(state, job_id, token)
        active["heartbeatAt"] = utc_now_iso()
        active["heartbeatEpoch"] = time.time()
        save_state_atomic(coord_dir, serial, state)

    cmd = [adb_path, "-s", serial, *adb_args]
    proc = subprocess.run(cmd, timeout=timeout_sec)

    try:
        heartbeat(coord_dir, serial, job_id, token)
    except PermissionError:
        pass
    return proc.returncode


def get_status(
    coord_dir: Path,
    serial: str,
    stale_sec: float = STALE_HEARTBEAT_SECONDS,
    peer_state_files: Optional[Sequence[Path]] = None,
) -> Dict[str, Any]:
    with device_mutex(coord_dir, serial):
        state = load_state(coord_dir, serial)
        recovered = maybe_recover_dead_owner(state, stale_sec=stale_sec)
        pruned = prune_dead_queued_heads(state, stale_sec=stale_sec)
        if recovered or pruned:
            save_state_atomic(coord_dir, serial, state)
        sanitized = json.loads(json.dumps(state))
        if sanitized.get("activeOwner"):
            sanitized["activeOwner"].pop("ownershipToken", None)
        peer_owner = find_active_peer_owner(serial, coord_dir, peer_state_files=peer_state_files)
        if peer_owner is not None:
            sanitized["peerActiveOwner"] = peer_owner
        return sanitized


def sha256_file(path: str) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1024 * 1024), b""):
            h.update(chunk)
    return h.hexdigest()


def main(argv: Optional[List[str]] = None) -> int:
    parser = argparse.ArgumentParser(description="Zaxor Shared-Device FIFO Coordinator & ADB Broker")
    parser.add_argument("--dir", default=str(DEFAULT_COORDINATOR_DIR), help="Coordinator state directory")
    parser.add_argument("--serial", required=True, help="Target Android ADB serial number")
    parser.add_argument("--stale-seconds", type=float, default=STALE_HEARTBEAT_SECONDS)
    sub = parser.add_subparsers(dest="cmd", required=True)

    p_enq = sub.add_parser("enqueue", help="Enqueue a testing job into FIFO queue")
    p_enq.add_argument("--project", required=True)
    p_enq.add_argument("--package", required=True)
    p_enq.add_argument("--artifact-sha256", required=True)
    p_enq.add_argument("--owner", required=True)
    p_enq.add_argument("--pid", type=int, default=default_caller_pid())

    p_acq = sub.add_parser("acquire", help="Acquire exclusive device ownership when at head of FIFO")
    p_acq.add_argument("--job-id", required=True)
    p_acq.add_argument("--pid", type=int, default=default_caller_pid())
    p_acq.add_argument("--wait-seconds", type=float, default=0.0)

    p_hb = sub.add_parser("heartbeat", help="Refresh active session heartbeat")
    p_hb.add_argument("--job-id", required=True)
    p_hb.add_argument("--token", required=True)

    p_rel = sub.add_parser("release", help="Release device ownership and advance FIFO queue")
    p_rel.add_argument("--job-id", required=True)
    p_rel.add_argument("--token", required=True)
    p_rel.add_argument("--outcome", default="COMPLETED")
    p_rel.add_argument("--note", default="")

    sub.add_parser("status", help="Inspect active owner, FIFO queue, and history (read-only)")

    p_adb = sub.add_parser("exec-adb", help="Execute ADB command guarded by valid ownership token")
    p_adb.add_argument("--job-id", required=True)
    p_adb.add_argument("--token", required=True)
    p_adb.add_argument("--adb-path", default=DEFAULT_ADB_PATH)
    p_adb.add_argument("--timeout-seconds", type=float, default=DEFAULT_ADB_TIMEOUT_SECONDS)
    p_adb.add_argument("adb_args", nargs=argparse.REMAINDER)

    args = parser.parse_args(argv)
    coord_dir = Path(args.dir)

    try:
        if args.cmd == "enqueue":
            out = enqueue_job(
                coord_dir,
                args.serial,
                args.project,
                args.package,
                args.artifact_sha256,
                args.owner,
                args.pid,
                stale_sec=args.stale_seconds,
            )
            print(json.dumps(out, indent=2))
            return 0
        if args.cmd == "acquire":
            out = try_acquire(
                coord_dir,
                args.serial,
                args.job_id,
                args.pid,
                args.wait_seconds,
                stale_sec=args.stale_seconds,
            )
            print(json.dumps(out, indent=2))
            return 0 if out.get("acquired") else 2
        if args.cmd == "heartbeat":
            out = heartbeat(coord_dir, args.serial, args.job_id, args.token)
            print(json.dumps(out, indent=2))
            return 0
        if args.cmd == "release":
            out = release(coord_dir, args.serial, args.job_id, args.token, args.outcome, args.note)
            print(json.dumps(out, indent=2))
            return 0
        if args.cmd == "status":
            out = get_status(coord_dir, args.serial, stale_sec=args.stale_seconds)
            print(json.dumps(out, indent=2))
            return 0
        if args.cmd == "exec-adb":
            adb_args = list(args.adb_args)
            if adb_args and adb_args[0] == "--":
                adb_args = adb_args[1:]
            if not adb_args:
                raise ValueError("Missing ADB arguments after --")
            return exec_adb_guarded(
                coord_dir,
                args.serial,
                args.job_id,
                args.token,
                adb_args,
                args.adb_path,
                timeout_sec=args.timeout_seconds,
            )
    except PermissionError as exc:
        print(json.dumps({"error": str(exc)}), file=sys.stderr)
        return 3
    except Exception as exc:
        print(json.dumps({"error": str(exc)}), file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
