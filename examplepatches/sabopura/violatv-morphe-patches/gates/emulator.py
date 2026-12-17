"""Starts and stops the gates' own emulator. Other projects share this PC's emulators, so this script
only ever stops the process it started (its PID is kept per port in VIOLATV_TOOLS/emulators, which every
worktree sees). The gates' emulators: TwitchLab37 on port 5578 and TwitchLab37B on port 5580.

usage: python -I gates/emulator.py start [--avd TwitchLab37] [--port 5578]
       python -I gates/emulator.py stop [--port 5578]
`start` prints the serial once the emulator has booted.
"""
import argparse
import json
import os
import pathlib
import subprocess
import sys
import time

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "gates"))
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)
import slot  # noqa: E402

# One state file per port, beside the slots, so every worktree sees which emulators the gates started.
STATES = slot.LOCKS.parent / "emulators"


def state_of(port):
    return STATES / f"emulator-{port}.json"
SDK = pathlib.Path(os.environ.get("ANDROID_HOME", pathlib.Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
ADB = str(SDK / "platform-tools" / ("adb.exe" if os.name == "nt" else "adb"))
EMULATOR = str(SDK / "emulator" / ("emulator.exe" if os.name == "nt" else "emulator"))


def adb(serial, *args, timeout=60):
    return subprocess.run([ADB, "-s", serial, *args], capture_output=True, text=True, timeout=timeout).stdout.strip()


def booted(serial):
    try:
        return adb(serial, "shell", "getprop", "sys.boot_completed", timeout=10) == "1"
    except subprocess.TimeoutExpired:
        return False


def start(avd, port):
    serial = f"emulator-{port}"
    if booted(serial):
        print(serial)
        return 0
    env = dict(os.environ)
    state = state_of(port)
    state.parent.mkdir(parents=True, exist_ok=True)
    log = open(state.with_suffix(".log"), "w")
    cmd = [EMULATOR, "-avd", avd, "-port", str(port), "-no-window", "-gpu", "swiftshader_indirect", "-cores", "4",
           "-memory", "4096", "-no-snapshot-save", "-no-boot-anim", "-no-audio"]
    flags = (0x00000008 | 0x00000200 | 0x01000000) if os.name == "nt" else 0  # detached, own group, no job
    try:
        try:
            process = subprocess.Popen(cmd, env=env, stdout=log, stderr=subprocess.STDOUT, creationflags=flags)
        except PermissionError:
            if os.name != "nt":
                raise
            # Some Windows job objects forbid CREATE_BREAKAWAY_FROM_JOB (WinError 5); retry detached without breakaway.
            process = subprocess.Popen(cmd, env=env, stdout=log, stderr=subprocess.STDOUT, creationflags=(0x00000008 | 0x00000200))
    finally:
        log.close()
    state.write_text(json.dumps({"serial": serial, "pid": process.pid, "avd": avd}), encoding="utf-8")
    deadline = time.time() + 600
    while time.time() < deadline:
        if process.poll() is not None:
            sys.exit(f"the emulator exited with code {process.returncode}; see {state.with_suffix('.log')}")
        if booted(serial):
            print(serial)
            return 0
        time.sleep(5)
    sys.exit(f"{serial} did not boot within 10 minutes")


def stop(port):
    file = state_of(port)
    if not file.exists():
        print(f"no emulator started by the gates on port {port}")
        return 0
    state = json.loads(file.read_text(encoding="utf-8-sig"))
    subprocess.run([ADB, "-s", state["serial"], "emu", "kill"], capture_output=True, timeout=30)
    time.sleep(3)
    if os.name == "nt":
        subprocess.run(["taskkill", "/PID", str(state["pid"]), "/T", "/F"], capture_output=True)
    file.unlink()
    print(f"stopped {state['serial']}")
    return 0


# A long-running emulator's engine (its qemu child process) swells: one reached 46 GB of private memory in a few
# hours and left Gradle no memory to build with. Past this size, the gates restart an emulator they started.
SWOLLEN = 20 * 1024 ** 3


def engine_bytes(pid, avd=None):
    """The private memory, in bytes, of the processes [pid] started (the emulator's qemu), falling back to matching
    qemu by [avd] if [pid] has no direct children, or 0 if unknown."""
    if os.name != "nt":
        return 0
    command = f"(Get-CimInstance Win32_Process -Filter 'ParentProcessId={int(pid)}' | Measure-Object PrivatePageCount -Sum).Sum"
    try:
        out = subprocess.run(["powershell", "-NoProfile", "-Command", command],
                             capture_output=True, text=True, timeout=60).stdout.strip()
    except (OSError, subprocess.TimeoutExpired):
        return 0
    if out.isdigit() and int(out) > 0:
        return int(out)
    if avd:
        cmd2 = (f"(Get-CimInstance Win32_Process | Where-Object {{ $_.Name -match '^qemu' -and "
                f"$_.CommandLine -match '-avd\\s+\"?{avd}(\"| |$)' }} | Measure-Object PrivatePageCount -Sum).Sum")
        try:
            out2 = subprocess.run(["powershell", "-NoProfile", "-Command", cmd2],
                                  capture_output=True, text=True, timeout=60).stdout.strip()
            if out2.isdigit():
                return int(out2)
        except (OSError, subprocess.TimeoutExpired):
            pass
    return 0


def refresh(serial):
    """Restarts [serial] when the gates started it and its engine has swollen past SWOLLEN; returns whether it did.
    An emulator the gates did not start (another project's, or one started by hand) is never touched."""
    if not serial.startswith("emulator-"):
        return False
    port = int(serial.rsplit("-", 1)[1])
    file = state_of(port)
    if not file.exists():
        return False
    state = json.loads(file.read_text(encoding="utf-8-sig"))
    size = engine_bytes(state["pid"])
    if size <= SWOLLEN:
        return False
    print(f"{serial} has swollen to {size / 1024 ** 3:.1f} GB; restarting it", flush=True)
    stop(port)
    # adb lists the old emulator for a while after it was told to quit, and start() would take it as booted; and a new
    # emulator of the same AVD exits at once while the old engine still holds the AVD's lock.
    deadline = time.time() + 120
    while (serial in listed() or running(state["avd"])) and time.time() < deadline:
        time.sleep(2)
    for attempt in (1, 2):
        try:
            start(state["avd"], port)
            return True
        except SystemExit as failed:
            print(f"{serial} did not start ({failed}); attempt {attempt} of 2", flush=True)
            time.sleep(10)
    sys.exit(f"{serial} could not be started again after it swelled; see {state_of(port).with_suffix('.log')}")


def running(avd):
    """Whether a process of AVD [avd] (the emulator or its engine) still runs."""
    if os.name != "nt":
        return False
    command = (f"@(Get-CimInstance Win32_Process | Where-Object {{ $_.Name -match '^(emulator|qemu)' -and "
               f"$_.CommandLine -match '-avd {avd}( |$)' }}).Count")
    try:
        out = subprocess.run(["powershell", "-NoProfile", "-Command", command],
                             capture_output=True, text=True, timeout=60).stdout.strip()
    except (OSError, subprocess.TimeoutExpired):
        return False
    return out.isdigit() and int(out) > 0


def listed():
    """The serials adb lists now."""
    try:
        out = subprocess.run([ADB, "devices"], capture_output=True, text=True, timeout=30).stdout
    except (OSError, subprocess.TimeoutExpired):
        return set()
    return {line.split()[0] for line in out.splitlines()[1:] if line.strip()}


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("command", choices=["start", "stop"])
    parser.add_argument("--avd", default="TwitchLab37")
    parser.add_argument("--port", type=int, default=5578)
    a = parser.parse_args()
    return start(a.avd, a.port) if a.command == "start" else stop(a.port)


if __name__ == "__main__":
    sys.exit(main())
