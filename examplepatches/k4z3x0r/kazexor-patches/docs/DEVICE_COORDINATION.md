# Shared Physical & Non-Root Device Coordination Protocol (`DEVICE_COORDINATION.md`)

> **Coordinator Implementation:** [`scripts/device_coordinator.py`](../scripts/device_coordinator.py) (unit-tested via [`scripts/test_device_coordinator.py`](../scripts/test_device_coordinator.py))  
> **Lock Directory:** Host-wide atomic lock files under `%LOCALAPPDATA%\zaxor-device-locks\` (shared across all concurrent engineering sessions on the workstation).

---

## 1. Authorized Verification Devices

| Device Label | ADB Serial | Model / Platform | Android API | Root Status | Protection Policy |
|---|---|---|---|---|---|
| **Genuine Non-Root Emulator** | `127.0.0.1:16544` | `ASUS_AI2205_A` (MuMuPlayer, `x86_64,arm64-v8a`) | **Android 12L (API 32)** | **100% Unrooted (`SU=NO_SU`)** | Full 11-app non-root install, ART `compile -m verify`, cold launch, Hub deep-link, SELinux `untrusted_app`, PSS/gfxinfo, and Logcat audit |
| **Physical ARM64 Device** | `49d8c506` | Xiaomi 12T Pro (`22081212G`, `arm64-v8a`, 120Hz) | **Android 15 (API 35)** | Rooted (`/system/bin/su` present, **NEVER** used by production code) | Strict **personal app preservation**: NEVER uninstall or clear data on user's pre-installed stock apps (`com.zing.zalo`, `com.spotify.music`, `com.tinder`, `com.facebook.orca`). Test non-pre-installed targets or isolated side-by-side clones only |

---

## 2. Mandatory FIFO Acquisition & Release Protocol

Every automation script or agent MUST acquire an exclusive FIFO lock before executing any device-affecting ADB command (`install`, `uninstall`, `pm`, `am start`, `am force-stop`, `monkey`, `input`, `cmd package compile`, `logcat -c`):

```powershell
# 1. Inspect current lock & queue state (read-only)
python scripts/device_coordinator.py --serial 127.0.0.1:16544 status

# 2. Enqueue a job into the host-wide FIFO queue (returns job.job_id)
python scripts/device_coordinator.py --serial 127.0.0.1:16544 enqueue --project <proj> --package <pkg> --sha256 <sha> --owner <agent-id> --pid $PID

# 3. Acquire exclusive FIFO ownership token (auto-waits until head of queue)
python scripts/device_coordinator.py --serial 127.0.0.1:16544 acquire --job-id <JOB_ID> --owner <agent-id> --pid $PID --check-device

# 4. Refresh heartbeat during long multi-app test suites (or run guarded adb-exec)
python scripts/device_coordinator.py --serial 127.0.0.1:16544 heartbeat --token <TOKEN>

# 5. Always release inside a try/finally block
python scripts/device_coordinator.py --serial 127.0.0.1:16544 release --token <TOKEN> --final-status COMPLETED
```

### Crash Safety & Fairness Guarantees
- **FIFO Queueing:** Multiple concurrent sessions wait cleanly in FIFO order without colliding on `adb install` or `am force-stop`.
- **Automatic Stale-Lock Reclamation:** Expired TTL leases or dead owner PIDs are reclaimed automatically so a crashed process never deadlocks the device.
- **No Uncoordinated ADB:** Running device-mutating commands while another job holds the active lock is strictly forbidden.
