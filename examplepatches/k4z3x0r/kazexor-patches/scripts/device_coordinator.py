#!/usr/bin/env python3
"""
Host-wide Shared Android Device Coordinator & Persistent FIFO Testing Queue.

Guarantees exclusive ownership of each physical Android device (keyed by ADB serial)
using an OS-backed Windows named mutex (fallback flock on POSIX), transactional JSON
state persistence, duplicate-job prevention, heartbeat tracking, stale-token rejection,
dead-waiter queue eviction, and safe crash recovery without ever stealing an active session.
"""
from __future__ import annotations

import argparse
import ctypes
import hashlib
import json
import os
import secrets
import shutil
import socket
import subprocess
import sys
import time
import uuid
from contextlib import contextmanager
from pathlib import Path
from typing import Any, Dict, List, Optional

DEFAULT_STATE_DIR = Path.home() / ".gemini" / "shared-device-coordinator"
STALE_HEARTBEAT_SEC = 180.0


def _resolve_default_adb() -> str:
    found = shutil.which("adb")
    if found:
        return found
    exe = "adb.exe" if os.name == "nt" else "adb"
    for env_key in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        sdk = os.environ.get(env_key)
        if sdk:
            cand = Path(sdk) / "platform-tools" / exe
            if cand.is_file():
                return str(cand)
    local_app = os.environ.get("LOCALAPPDATA")
    if local_app:
        cand = Path(local_app) / "Android" / "Sdk" / "platform-tools" / exe
        if cand.is_file():
            return str(cand)
    return exe


DEFAULT_ADB = _resolve_default_adb()


def _sanitize_serial(serial: str) -> str:
    clean = serial.strip()
    prefix = "".join(c if c.isalnum() or c in "-_." else "_" for c in clean)
    digest = hashlib.sha256(clean.encode("utf-8")).hexdigest()[:8]
    return f"{prefix}_{digest}"


def _now() -> float:
    return time.time()


def _pid_alive(pid: int) -> bool:
    if pid <= 0:
        return False
    if os.name == "nt":
        PROCESS_QUERY_LIMITED_INFORMATION = 0x1000
        STILL_ACTIVE = 259
        kernel32 = ctypes.WinDLL("kernel32", use_last_error=True)
        kernel32.OpenProcess.argtypes = [ctypes.c_ulong, ctypes.c_bool, ctypes.c_ulong]
        kernel32.OpenProcess.restype = ctypes.c_void_p
        kernel32.GetExitCodeProcess.argtypes = [ctypes.c_void_p, ctypes.POINTER(ctypes.c_ulong)]
        kernel32.GetExitCodeProcess.restype = ctypes.c_bool
        kernel32.CloseHandle.argtypes = [ctypes.c_void_p]
        kernel32.CloseHandle.restype = ctypes.c_bool

        handle = kernel32.OpenProcess(PROCESS_QUERY_LIMITED_INFORMATION, False, int(pid))
        if not handle:
            err = ctypes.get_last_error()
            # ERROR_ACCESS_DENIED (5) means process exists but owned by another context.
            return err == 5
        try:
            code = ctypes.c_ulong(0)
            if kernel32.GetExitCodeProcess(handle, ctypes.byref(code)):
                return code.value == STILL_ACTIVE
            return False
        finally:
            kernel32.CloseHandle(handle)
    try:
        os.kill(pid, 0)
        return True
    except ProcessLookupError:
        return False
    except PermissionError:
        return True


def _ensure_private_dir(path: Path) -> None:
    path.mkdir(parents=True, exist_ok=True)
    if os.name != "nt":
        try:
            os.chmod(path, 0o700)
        except OSError:
            pass


@contextmanager
def _os_mutex(serial: str, state_dir: Path, timeout_sec: float = 15.0):
    """OS-backed critical section guarding transactional queue/ownership updates."""
    _ensure_private_dir(state_dir)
    safe = _sanitize_serial(serial)
    if os.name == "nt":
        kernel32 = ctypes.WinDLL("kernel32", use_last_error=True)
        kernel32.CreateMutexW.argtypes = [ctypes.c_void_p, ctypes.c_bool, ctypes.c_wchar_p]
        kernel32.CreateMutexW.restype = ctypes.c_void_p
        kernel32.WaitForSingleObject.argtypes = [ctypes.c_void_p, ctypes.c_ulong]
        kernel32.WaitForSingleObject.restype = ctypes.c_ulong
        kernel32.ReleaseMutex.argtypes = [ctypes.c_void_p]
        kernel32.ReleaseMutex.restype = ctypes.c_bool
        kernel32.CloseHandle.argtypes = [ctypes.c_void_p]
        kernel32.CloseHandle.restype = ctypes.c_bool

        mutex_name = f"Local\\ZaxorSharedDeviceCoordinator_{safe}"
        handle = kernel32.CreateMutexW(None, False, mutex_name)
        if not handle:
            raise OSError(f"CreateMutexW failed for {mutex_name} (err={ctypes.get_last_error()})")
        WAIT_OBJECT_0 = 0x00000000
        WAIT_ABANDONED = 0x00000080
        res = kernel32.WaitForSingleObject(handle, int(timeout_sec * 1000))
        if res not in (WAIT_OBJECT_0, WAIT_ABANDONED):
            kernel32.CloseHandle(handle)
            raise TimeoutError(f"Timed out waiting for OS mutex {mutex_name} (code={res})")
        try:
            yield
        finally:
            kernel32.ReleaseMutex(handle)
            kernel32.CloseHandle(handle)
    else:
        import fcntl
        lock_file = state_dir / f".mutex_{safe}.lock"
        fd = os.open(lock_file, os.O_CREAT | os.O_RDWR, 0o600)
        with os.fdopen(fd, "a+") as fh:
            deadline = _now() + timeout_sec
            while True:
                try:
                    fcntl.flock(fh.fileno(), fcntl.LOCK_EX | fcntl.LOCK_NB)
                    break
                except BlockingIOError:
                    if _now() >= deadline:
                        raise TimeoutError(f"Timed out waiting for flock {lock_file}")
                    time.sleep(0.05)
            try:
                yield
            finally:
                fcntl.flock(fh.fileno(), fcntl.LOCK_UN)


class DeviceCoordinator:
    def __init__(self, serial: str, state_dir: Path = DEFAULT_STATE_DIR, adb_path: str = DEFAULT_ADB):
        self.serial = serial.strip()
        self.state_dir = Path(state_dir)
        self.adb_path = adb_path
        self.state_file = self.state_dir / f"device_{_sanitize_serial(self.serial)}.json"

    def _default_state(self) -> Dict[str, Any]:
        return {
            "schema_version": 1,
            "serial": self.serial,
            "active": None,
            "queue": [],
            "history": [],
            "updated_at": _now(),
        }

    def _load(self) -> Dict[str, Any]:
        if not self.state_file.is_file():
            return self._default_state()
        try:
            data = json.loads(self.state_file.read_text(encoding="utf-8"))
            if not isinstance(data, dict) or data.get("serial") != self.serial:
                return self._default_state()
            active = data.get("active")
            if active is not None and not isinstance(active, dict):
                active = None
            raw_queue = data.get("queue")
            queue = [item for item in raw_queue if isinstance(item, dict)] if isinstance(raw_queue, list) else []
            raw_history = data.get("history")
            history = [item for item in raw_history if isinstance(item, dict)] if isinstance(raw_history, list) else []
            return {
                "schema_version": 1,
                "serial": self.serial,
                "active": active,
                "queue": queue,
                "history": history,
                "updated_at": float(data.get("updated_at") or _now()),
            }
        except (OSError, ValueError, TypeError):
            return self._default_state()

    def _save(self, state: Dict[str, Any]) -> None:
        _ensure_private_dir(self.state_dir)
        state["updated_at"] = _now()
        if len(state.get("history", [])) > 50:
            state["history"] = state["history"][-50:]
        tmp = self.state_file.with_suffix(f".tmp.{os.getpid()}.{secrets.token_hex(4)}")
        payload = json.dumps(state, indent=2, sort_keys=False)
        try:
            if os.name != "nt":
                fd = os.open(tmp, os.O_WRONLY | os.O_CREAT | os.O_TRUNC, 0o600)
                with os.fdopen(fd, "w", encoding="utf-8") as fh:
                    fh.write(payload)
            else:
                tmp.write_text(payload, encoding="utf-8")
            os.replace(tmp, self.state_file)
        except Exception:
            try:
                tmp.unlink(missing_ok=True)
            except OSError:
                pass
            raise

    @staticmethod
    def _safe_int(value: Any, default: int = 0) -> int:
        try:
            return int(value)
        except (TypeError, ValueError):
            return default

    @staticmethod
    def _safe_float(value: Any, default: float = 0.0) -> float:
        try:
            return float(value)
        except (TypeError, ValueError):
            return default

    def _is_entry_dead(self, entry: Dict[str, Any], timestamp_key: str) -> Optional[str]:
        """Returns a dead-owner reason string if the owner process is verified dead, else None."""
        host = str(entry.get("host") or "")
        pid = self._safe_int(entry.get("pid"), 0)
        same_host = (host == socket.gethostname())
        if same_host:
            if _pid_alive(pid):
                return None
            return f"owner pid={pid} is dead on {host}"
        ts = self._safe_float(entry.get(timestamp_key), 0.0)
        age = _now() - ts
        if age < STALE_HEARTBEAT_SEC:
            return None
        return f"remote owner {host} stale ({age:.1f}s)"

    def _can_safely_recover_active(self, active: Dict[str, Any], check_device: bool) -> Dict[str, Any]:
        """Never steal solely on timeout on the local host; require owner PID dead and no active test runner."""
        dead_reason = self._is_entry_dead(active, "heartbeat_at")
        if dead_reason is None:
            host = str(active.get("host") or "")
            pid = self._safe_int(active.get("pid"), 0)
            return {"recoverable": False, "reason": f"owner pid={pid} is still alive on {host}"}
        if check_device and Path(self.adb_path).is_file():
            try:
                proc = subprocess.run(
                    [self.adb_path, "-s", self.serial, "shell", "ps -A -o PID,ARGS"],
                    capture_output=True, text=True, timeout=5,
                )
                for raw_line in proc.stdout.splitlines():
                    line = raw_line.strip()
                    if not line:
                        continue
                    lower = line.lower()
                    if "ps -a" in lower:
                        continue
                    if "uiautomator" in lower or "am instrument" in lower:
                        return {"recoverable": False, "reason": f"device-side test process active: {line}"}
            except (OSError, subprocess.SubprocessError):
                pass
        return {"recoverable": True, "reason": f"{dead_reason} and no active test runner"}

    def _evict_dead_queue_heads(self, state: Dict[str, Any], keep_job_id: str) -> None:
        """Evicts crashed queued head waiters so subsequent healthy jobs never deadlock."""
        queue: List[Dict[str, Any]] = state["queue"]
        while queue and queue[0].get("job_id") != keep_job_id:
            head = queue[0]
            dead_reason = self._is_entry_dead(head, "enqueued_at")
            if dead_reason is None:
                break
            evicted = queue.pop(0)
            evicted["status"] = "EVICTED_DEAD_WAITER"
            evicted["released_at"] = _now()
            evicted["recovery_reason"] = dead_reason
            evicted["token"] = None
            state["history"].append(evicted)

    def enqueue(
        self,
        project: str,
        package: str,
        artifact_sha256: str,
        owner: str,
        pid: Optional[int] = None,
    ) -> Dict[str, Any]:
        pid_val = int(pid if pid is not None else os.getppid())
        with _os_mutex(self.serial, self.state_dir):
            state = self._load()
            active = state["active"]
            if (
                active
                and active.get("project") == project
                and active.get("package") == package
                and active.get("artifact_sha256") == artifact_sha256
            ):
                return {"status": "EXISTING_ACTIVE", "job": self._public_job(active), "position": 0}
            for idx, item in enumerate(state["queue"]):
                if (
                    item.get("project") == project
                    and item.get("package") == package
                    and item.get("artifact_sha256") == artifact_sha256
                ):
                    return {"status": "EXISTING_QUEUED", "job": self._public_job(item), "position": idx + 1}
            job = {
                "job_id": f"{project}-{uuid.uuid4().hex[:10]}",
                "serial": self.serial,
                "project": project,
                "package": package,
                "artifact_sha256": artifact_sha256,
                "owner": owner,
                "host": socket.gethostname(),
                "pid": pid_val,
                "status": "QUEUED",
                "enqueued_at": _now(),
                "acquired_at": None,
                "heartbeat_at": None,
                "token": None,
            }
            state["queue"].append(job)
            self._save(state)
            return {"status": "ENQUEUED", "job": self._public_job(job), "position": len(state["queue"])}

    def cancel(self, job_id: str, owner: str) -> Dict[str, Any]:
        with _os_mutex(self.serial, self.state_dir):
            state = self._load()
            queue: List[Dict[str, Any]] = state["queue"]
            for idx, item in enumerate(queue):
                if item.get("job_id") == job_id:
                    if item.get("owner") != owner:
                        return {"cancelled": False, "reason": "owner mismatch for queued job"}
                    removed = queue.pop(idx)
                    removed["status"] = "CANCELLED"
                    removed["released_at"] = _now()
                    removed["token"] = None
                    state["history"].append(removed)
                    self._save(state)
                    return {"cancelled": True, "job_id": job_id}
            return {"cancelled": False, "reason": f"queued job {job_id} not found"}

    def acquire(
        self,
        job_id: str,
        owner: str,
        pid: Optional[int] = None,
        check_device: bool = False,
    ) -> Dict[str, Any]:
        pid_val = int(pid if pid is not None else os.getppid())
        with _os_mutex(self.serial, self.state_dir):
            state = self._load()
            active = state["active"]
            if active:
                if active.get("job_id") == job_id:
                    return {
                        "acquired": False,
                        "reason": "job already active; use heartbeat with existing ownership token",
                        "active": self._public_job(active),
                        "position": 0,
                    }
                rec = self._can_safely_recover_active(active, check_device=check_device)
                if not rec["recoverable"]:
                    pos = self._queue_position(state["queue"], job_id)
                    return {
                        "acquired": False,
                        "reason": f"device busy (owner={active.get('owner')}, job={active.get('job_id')}; {rec['reason']})",
                        "active": self._public_job(active),
                        "position": pos,
                    }
                recovered = dict(active)
                recovered["status"] = "RECOVERED"
                recovered["released_at"] = _now()
                recovered["recovery_reason"] = rec["reason"]
                recovered["token"] = None
                state["history"].append(recovered)
                state["active"] = None

            self._evict_dead_queue_heads(state, keep_job_id=job_id)
            queue: List[Dict[str, Any]] = state["queue"]
            if not queue:
                self._save(state)
                return {"acquired": False, "reason": f"job {job_id} not in FIFO queue"}
            head = queue[0]
            if head.get("job_id") != job_id:
                self._save(state)
                pos = self._queue_position(queue, job_id)
                return {
                    "acquired": False,
                    "reason": f"not at FIFO head (head={head.get('job_id')}, your_position={pos})",
                    "head_job_id": head.get("job_id"),
                    "position": pos,
                }
            # Promote head to active owner with fresh unguessable token.
            job = queue.pop(0)
            now = _now()
            token = secrets.token_hex(24)
            job["status"] = "ACTIVE"
            job["owner"] = owner
            job["host"] = socket.gethostname()
            job["pid"] = pid_val
            job["acquired_at"] = now
            job["heartbeat_at"] = now
            job["token"] = token
            state["active"] = job
            self._save(state)
            return {"acquired": True, "job": self._public_job(job), "token": token}

    def heartbeat(self, token: str) -> Dict[str, Any]:
        with _os_mutex(self.serial, self.state_dir):
            state = self._load()
            active = state["active"]
            if not active or not token or not secrets.compare_digest(str(active.get("token") or ""), str(token)):
                return {"ok": False, "reason": "invalid or stale ownership token"}
            active["heartbeat_at"] = _now()
            self._save(state)
            return {"ok": True, "job_id": active["job_id"], "heartbeat_at": active["heartbeat_at"]}

    def validate_token(self, token: str) -> bool:
        with _os_mutex(self.serial, self.state_dir):
            state = self._load()
            active = state["active"]
            return bool(active and token and secrets.compare_digest(str(active.get("token") or ""), str(token)))

    def release(self, token: str, final_status: str = "RELEASED") -> Dict[str, Any]:
        with _os_mutex(self.serial, self.state_dir):
            state = self._load()
            active = state["active"]
            if not active or not token or not secrets.compare_digest(str(active.get("token") or ""), str(token)):
                return {"released": False, "reason": "invalid or stale ownership token"}
            done = dict(active)
            done["status"] = final_status
            done["released_at"] = _now()
            done["token"] = None
            state["history"].append(done)
            state["active"] = None
            next_head = state["queue"][0]["job_id"] if state["queue"] else None
            self._save(state)
            return {"released": True, "job_id": done["job_id"], "next_queued_job_id": next_head}

    def status(self) -> Dict[str, Any]:
        with _os_mutex(self.serial, self.state_dir):
            state = self._load()
            return {
                "serial": state["serial"],
                "active": self._public_job(state["active"]) if state["active"] else None,
                "queue_length": len(state["queue"]),
                "queue": [self._public_job(j) for j in state["queue"]],
                "history_count": len(state["history"]),
                "updated_at": state["updated_at"],
            }

    def adb_exec(self, token: str, adb_args: List[str], timeout_sec: float = 60.0) -> int:
        if not self.validate_token(token):
            sys.stderr.write("ERROR: stale or invalid device ownership token; refusing adb command.\n")
            return 42
        self.heartbeat(token)
        cmd = [self.adb_path, "-s", self.serial] + adb_args
        proc = subprocess.run(cmd, timeout=timeout_sec)
        self.heartbeat(token)
        return proc.returncode

    @staticmethod
    def _queue_position(queue: List[Dict[str, Any]], job_id: str) -> int:
        for idx, item in enumerate(queue):
            if item.get("job_id") == job_id:
                return idx + 1
        return -1

    @staticmethod
    def _public_job(job: Optional[Dict[str, Any]]) -> Optional[Dict[str, Any]]:
        if not job:
            return None
        copy = dict(job)
        if "token" in copy:
            copy["token"] = "<redacted>" if copy["token"] else None
        return copy


def main(argv: Optional[List[str]] = None) -> int:
    parser = argparse.ArgumentParser(description="Shared Android Device FIFO Coordinator")
    parser.add_argument("--serial", required=True, help="ADB device serial number")
    parser.add_argument("--state-dir", default=str(DEFAULT_STATE_DIR))
    parser.add_argument("--adb", default=DEFAULT_ADB)
    sub = parser.add_subparsers(dest="cmd", required=True)

    p_enq = sub.add_parser("enqueue")
    p_enq.add_argument("--project", required=True)
    p_enq.add_argument("--package", required=True)
    p_enq.add_argument("--sha256", required=True)
    p_enq.add_argument("--owner", required=True)
    p_enq.add_argument("--pid", type=int, default=os.getppid())

    p_acq = sub.add_parser("acquire")
    p_acq.add_argument("--job-id", required=True)
    p_acq.add_argument("--owner", required=True)
    p_acq.add_argument("--pid", type=int, default=os.getppid())
    p_acq.add_argument("--check-device", action="store_true")

    p_can = sub.add_parser("cancel")
    p_can.add_argument("--job-id", required=True)
    p_can.add_argument("--owner", required=True)

    p_hb = sub.add_parser("heartbeat")
    p_hb.add_argument("--token", required=True)

    p_rel = sub.add_parser("release")
    p_rel.add_argument("--token", required=True)
    p_rel.add_argument("--final-status", default="RELEASED")

    sub.add_parser("status")

    p_adb = sub.add_parser("adb-exec")
    p_adb.add_argument("--token", required=True)
    p_adb.add_argument("--timeout", type=float, default=60.0)
    p_adb.add_argument("adb_args", nargs=argparse.REMAINDER)

    args = parser.parse_args(argv)
    coord = DeviceCoordinator(args.serial, Path(args.state_dir), args.adb)

    if args.cmd == "enqueue":
        res = coord.enqueue(args.project, args.package, args.sha256, args.owner, args.pid)
        print(json.dumps(res, indent=2))
        return 0
    if args.cmd == "acquire":
        res = coord.acquire(args.job_id, args.owner, args.pid, check_device=args.check_device)
        print(json.dumps(res, indent=2))
        return 0 if res.get("acquired") else 2
    if args.cmd == "cancel":
        res = coord.cancel(args.job_id, args.owner)
        print(json.dumps(res, indent=2))
        return 0 if res.get("cancelled") else 2
    if args.cmd == "heartbeat":
        res = coord.heartbeat(args.token)
        print(json.dumps(res, indent=2))
        return 0 if res.get("ok") else 42
    if args.cmd == "release":
        res = coord.release(args.token, args.final_status)
        print(json.dumps(res, indent=2))
        return 0 if res.get("released") else 42
    if args.cmd == "status":
        print(json.dumps(coord.status(), indent=2))
        return 0
    if args.cmd == "adb-exec":
        adb_args = list(args.adb_args)
        if adb_args and adb_args[0] == "--":
            adb_args = adb_args[1:]
        return coord.adb_exec(args.token, adb_args, timeout_sec=args.timeout)
    return 1


if __name__ == "__main__":
    sys.exit(main())
