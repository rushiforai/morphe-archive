"""Starts and stops the gates' own emulator. Other projects share this PC's emulators, so this script
only ever stops the process it started (its PID is kept in build/gates/emulator.json).

usage: python -I gates/emulator.py start [--avd TwitchLab37] [--port 5578]
       python -I gates/emulator.py stop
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
STATE = ROOT / "build" / "gates" / "emulator.json"
sys.path.insert(0, str(ROOT / "gates"))
import localenv  # noqa: E402,F401  (this computer's folders, from gates/local.env)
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
    STATE.parent.mkdir(parents=True, exist_ok=True)
    log = open(STATE.parent / "emulator.log", "w")
    flags = (0x00000008 | 0x00000200 | 0x01000000) if os.name == "nt" else 0  # detached, own group, no job
    process = subprocess.Popen(
        [EMULATOR, "-avd", avd, "-port", str(port), "-no-window", "-gpu", "swiftshader_indirect", "-cores", "4",
         "-memory", "4096", "-no-snapshot-save", "-no-boot-anim", "-no-audio"],
        env=env, stdout=log, stderr=subprocess.STDOUT, creationflags=flags)
    STATE.write_text(json.dumps({"serial": serial, "pid": process.pid, "avd": avd}), encoding="utf-8")
    deadline = time.time() + 600
    while time.time() < deadline:
        if process.poll() is not None:
            sys.exit(f"the emulator exited with code {process.returncode}; see {STATE.parent / 'emulator.log'}")
        if booted(serial):
            print(serial)
            return 0
        time.sleep(5)
    sys.exit(f"{serial} did not boot within 10 minutes")


def stop():
    if not STATE.exists():
        print("no emulator started by the gates")
        return 0
    state = json.loads(STATE.read_text(encoding="utf-8"))
    subprocess.run([ADB, "-s", state["serial"], "emu", "kill"], capture_output=True, timeout=30)
    time.sleep(3)
    if os.name == "nt":
        subprocess.run(["taskkill", "/PID", str(state["pid"]), "/T", "/F"], capture_output=True)
    STATE.unlink()
    print(f"stopped {state['serial']}")
    return 0


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("command", choices=["start", "stop"])
    parser.add_argument("--avd", default="TwitchLab37")
    parser.add_argument("--port", type=int, default=5578)
    a = parser.parse_args()
    return start(a.avd, a.port) if a.command == "start" else stop()


if __name__ == "__main__":
    sys.exit(main())
