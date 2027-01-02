import os
import re
import subprocess
import time
import xml.etree.ElementTree as ElementTree
from pathlib import Path

AVD_NAME = "morphe-test"
SYSTEM_IMAGE = "system-images;android-37.0;default;arm64-v8a"
CONSOLE_PORT = 5580
SERIAL = f"emulator-{CONSOLE_PORT}"


def adb(*arguments, check=True):
    completed = subprocess.run(["adb", "-s", SERIAL, *map(str, arguments)], capture_output=True, text=True)
    if check and completed.returncode != 0:
        raise RuntimeError(f"adb {' '.join(map(str, arguments))} failed: {completed.stdout}{completed.stderr}")
    return completed.stdout.strip()


def shell(command, check=True):
    return adb("shell", command, check=check)


def wait_until(condition, description, timeout_seconds=30):
    deadline = time.monotonic() + timeout_seconds
    while time.monotonic() < deadline:
        result = condition()
        if result is not None and result is not False:
            return result
        time.sleep(1)
    raise TimeoutError(f"Timed out waiting for {description}")


def is_running():
    return adb("get-state", check=False) == "device"


def create_avd_if_missing():
    avd_home = os.environ["ANDROID_AVD_HOME"]
    if os.path.exists(f"{avd_home}/{AVD_NAME}.ini"):
        return
    os.makedirs(avd_home, exist_ok=True)
    subprocess.run(
        ["avdmanager", "create", "avd", "--name", AVD_NAME, "--device", "pixel_6", "--package", SYSTEM_IMAGE],
        input="no\n", text=True, check=True, stdout=subprocess.DEVNULL,
    )


def start(*extra_arguments):
    subprocess.Popen(
        ["emulator", "-avd", AVD_NAME, "-port", str(CONSOLE_PORT), "-no-window", "-no-audio", "-no-boot-anim",
         "-no-snapshot-save", "-memory", "4096", "-cores", "6", *map(str, extra_arguments)],
        stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, start_new_session=True,
    )
    wait_for_boot()


def wait_for_boot():
    wait_until(lambda: shell("getprop sys.boot_completed", check=False) == "1", "the emulator to boot", 180)
    adb("root", check=False)
    wait_until(lambda: shell("id -u", check=False) == "0", "adb root")


def reboot():
    boot_id = shell("cat /proc/sys/kernel/random/boot_id")
    adb("reboot")
    wait_until(lambda: shell("cat /proc/sys/kernel/random/boot_id", check=False) not in ("", boot_id), "the reboot", 60)
    wait_for_boot()


def stop():
    adb("emu", "kill", check=False)
    wait_until(lambda: not is_listed(), "the emulator to stop")


def is_listed():
    return SERIAL in subprocess.run(["adb", "devices"], capture_output=True, text=True).stdout


def snapshot_names():
    directory = Path(os.environ["ANDROID_AVD_HOME"]) / f"{AVD_NAME}.avd/snapshots"
    return [snapshot.name for snapshot in directory.iterdir()] if directory.exists() else []


def save_snapshot(name):
    for outdated_snapshot in snapshot_names():
        adb("emu", "avd", "snapshot", "delete", outdated_snapshot)
    adb("emu", "avd", "snapshot", "save", name)


def load_snapshot(name):
    adb("emu", "avd", "snapshot", "load", name)
    wait_for_boot()


def screen_nodes():
    # uiautomator dump intermittently fails or lands mid-animation on Compose screens, so retry.
    for attempt in range(4):
        shell("rm -f /data/local/tmp/screen.xml; uiautomator dump /data/local/tmp/screen.xml >/dev/null 2>&1", check=False)
        layout = shell("cat /data/local/tmp/screen.xml", check=False)
        if layout.startswith("<?xml"):
            try:
                nodes = list(ElementTree.fromstring(layout).iter("node"))
            except ElementTree.ParseError:
                nodes = []
            if nodes:
                return nodes
        time.sleep(1.5)
    return []


def has_label(node, label):
    return label in (node.get("text"), node.get("content-desc"))


def find_node(label):
    return next((node for node in screen_nodes() if has_label(node, label)), None)


def is_visible(label):
    return find_node(label) is not None


def tap_node(node):
    left, top, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))
    shell(f"input tap {(left + right) // 2} {(top + bottom) // 2}")


def tap(label):
    tap_node(wait_until(lambda: find_node(label), f"'{label}' on screen"))


def current_activity():
    match = re.search(r"topResumedActivity=.*? u0 (\S+)", shell("dumpsys activity activities"))
    return match.group(1) if match else ""
