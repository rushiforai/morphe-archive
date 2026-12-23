"""Smoke-test an installed build on a named Android emulator. No install or data reset."""
import argparse
import re
import subprocess
import time
import xml.etree.ElementTree as ET

PACKAGES = ("com.opera.browser", "com.opera.browser.beta", "com.opera.mini.native", "com.opera.gx")


def check_window(xml, package):
    try:
        root = ET.fromstring(xml)
    except ET.ParseError as exc:
        raise RuntimeError("No UI hierarchy. Review the launch screenshot") from exc
    if root.tag != "hierarchy":
        raise RuntimeError("No UI hierarchy. Review the launch screenshot")
    if "but detected hardware is" in xml.lower():
        raise RuntimeError("Incompatible CPU architecture reported by Opera")
    nodes = list(root.iter("node"))
    if any(n.get("resource-id", "").startswith(("android:id/aerr_", "android:id/anr_"))
           for n in nodes):
        raise RuntimeError("Android crash or not-responding dialog")
    if not any(n.get("package") == package and n.get("visible-to-user") != "false"
               and n.get("bounds") != "[0,0][0,0]" for n in nodes):
        raise RuntimeError("No visible UI nodes from the expected package")


def run(serial, package, version, seconds=35):
    if not re.fullmatch(r"emulator-[0-9]+", serial) or package not in PACKAGES:
        raise ValueError("Select an emulator and a supported package")

    def adb(*args, optional=False):
        return subprocess.run(["adb", "-s", serial, "shell", *args], text=True,
                              timeout=20, check=not optional, stdout=subprocess.PIPE).stdout.strip()

    if adb("getprop", "ro.kernel.qemu") != "1":
        raise RuntimeError("Emulator required")
    info = adb("dumpsys", "package", package)
    if "versionName=" + version not in info.split():
        raise RuntimeError("Missing or wrong package version")
    print(package, version, adb("getprop", "ro.product.cpu.abilist"))
    for attempt in range(2):
        adb("am", "force-stop", package)
        result = adb("am", "start", "-W", "-a", "android.intent.action.MAIN",
                     "-c", "android.intent.category.LAUNCHER", "-p", package, optional=True)
        print(result, flush=True)
        if "Status: ok" not in result:
            if "Status: timeout" in result:
                raise RuntimeError("Timed out opening the main activity")
            # Resolve launcher aliases through Android's launcher event path.
            print(adb("monkey", "-p", package, "-c", "android.intent.category.LAUNCHER", "1"))
            time.sleep(3)
        pid = adb("pidof", package)
        if not pid:
            raise RuntimeError("Missing main process")
        for _ in range(seconds):
            time.sleep(1)
            if adb("pidof", package, optional=True) != pid:
                raise RuntimeError("Exited or restarted during startup")
        activity = adb("dumpsys", "activity", "activities")
        if not any(("mResumedActivity" in line or "topResumedActivity" in line or "ResumedActivity:" in line)
                   and package + "/" in line for line in activity.splitlines()):
            print([line for line in activity.splitlines() if "Resumed" in line][:8])
            raise RuntimeError("Expected activity is not foreground, inspect emulator")
        ui = f"/data/local/tmp/opera-check-{pid}.xml"
        try:
            adb("uiautomator", "dump", ui)
            check_window(adb("cat", ui), package)
        finally:
            adb("rm", "-f", ui, optional=True)
        print("PASS foreground process only. Review screenshot", attempt + 1, pid)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("serial")
    parser.add_argument("package", choices=PACKAGES)
    parser.add_argument("version")
    run(**vars(parser.parse_args()))
