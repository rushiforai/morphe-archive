#!/usr/bin/env -S uv run --script
# /// script
# requires-python = ">=3.12"
# dependencies = ["uiautomator2==3.15.4"]
# ///
"""Install a patched APK on a device and check that its patches work.

    uv run tools/device_test.py .tmp/<app>/<version>/out/<patched>.apk

The APK is installed over the existing app, so its data is kept. The script never uninstalls an app,
clears its data or signs in. It checks that:

  - the installed version is the APK's version
  - the app cold-starts, stays in the foreground and does not crash
  - with a tracking patch applied, the ad permissions are gone and Analytics reports itself disabled

The screenshot, logcat and package dump go to the version's `.tmp/` directory. App-specific checks
come from the app's module in tools/device_flows/, which walks its screens. uiautomator2 reads them
through a helper that runs on the device during the test and stays there as /data/local/tmp/u2.apk.

An emulator is used by default. A phone needs --physical, which needs the user's permission first.
Exit codes: 0 all checks passed, 1 a check failed, 2 the test could not run, 3 the app's screens
changed, so its flow needs an update.
"""

from __future__ import annotations

import argparse
import importlib
import importlib.util
import os
import re
import shutil
import struct
import subprocess
import sys
import threading
import time
from collections.abc import Iterator
from contextlib import contextmanager
from dataclasses import dataclass
from http.server import BaseHTTPRequestHandler, HTTPServer
from pathlib import Path
from types import ModuleType
from typing import Any

from check_updates import discover_apps
from device_ui import FlowChanged, Ui

AD_PERMISSION = re.compile(r"\.AD_ID$|ACCESS_ADSERVICES_|INSTALL_REFERRER")
ANALYTICS_OFF_FLAG = "firebase_analytics_collection_deactivated"
ANALYTICS_OFF_LOG = "App measurement deactivated via the manifest"
START_TIMEOUT_SECONDS = 30


class TestError(Exception):
    """The test could not run, as opposed to a check that failed."""


@dataclass(frozen=True)
class Apk:
    package: str
    version: str
    analytics_off: bool


def parse_badging(badging: str) -> tuple[str, str]:
    match = re.search(r"^package: name='([^']+)'.*? versionName='([^']*)'", badging, re.M)
    if not match:
        raise TestError("aapt2 did not report a package name and version")
    return match.group(1), match.group(2)


def analytics_disabled(manifest_tree: str) -> bool:
    """Whether the manifest sets the flag that turns Google Analytics off for good."""
    _, found, after = manifest_tree.partition(f'"{ANALYTICS_OFF_FLAG}"')
    value = re.search(r"android:value\([^)]*\)=(\w+)", after)
    return bool(found and value and value.group(1) == "true")


def installed_version(package_dump: str) -> str | None:
    match = re.search(r"^\s*versionName=(.*\S)", package_dump, re.M)
    return match.group(1) if match else None


def ad_permissions(package_dump: str) -> list[str]:
    requested = re.search(r"^( *)requested permissions:\n((?:\1 +.*\n)*)", package_dump, re.M)
    names = re.findall(r"^\s*([\w.]+)", requested.group(2), re.M) if requested else []
    return [name for name in names if AD_PERMISSION.search(name)]


def crashes(logcat: str, package: str) -> list[str]:
    """Java crashes, native crashes and ANRs of the package or one of its processes."""
    name = re.escape(package) + r"(?::\w+)?"
    pattern = rf"Process: {name},|>>> {name} <<<|ANR in {name}(?!\S)"
    return [line for line in logcat.splitlines() if re.search(pattern, line)]


def run(*command: str) -> str:
    return run_binary(*command).decode(errors="replace")


def run_binary(*command: str) -> bytes:
    result = subprocess.run(command, capture_output=True)  # noqa: S603 - adb and aapt2 only
    if result.returncode:
        problem = (result.stderr or result.stdout).decode(errors="replace").strip()
        raise TestError(f"{command[0]} failed: {problem}")
    return result.stdout


def android_tool(name: str, sdk_pattern: str) -> str:
    sdk = Path(os.environ.get("ANDROID_HOME") or Path.home() / "Android/Sdk")
    candidates = sorted(sdk.glob(sdk_pattern))
    tool = shutil.which(name) or (str(candidates[-1]) if candidates else None)
    if not tool:
        raise TestError(f"{name} was not found; set ANDROID_HOME")
    return tool


def read_apk(path: Path) -> Apk:
    aapt2 = android_tool("aapt2", "build-tools/*/aapt2")
    package, version = parse_badging(run(aapt2, "dump", "badging", str(path)))
    manifest = run(aapt2, "dump", "xmltree", "--file", "AndroidManifest.xml", str(path))
    return Apk(package, version, analytics_disabled(manifest))


def choose_device(devices_output: str, serial: str | None, physical: bool) -> str:
    ready = re.findall(r"^(\S+)\tdevice$", devices_output, re.M)
    if serial and serial not in ready:
        raise TestError(f"{serial} is not attached and ready")
    candidates = [serial] if serial else ready
    if not physical:
        candidates = [name for name in candidates if name.startswith("emulator-")]
    if len(candidates) != 1:
        raise TestError(
            f"{len(candidates)} usable devices; start one emulator, or choose with --serial "
            "(a phone also needs --physical)"
        )
    return candidates[0]


class Device:
    def __init__(self, serial: str) -> None:
        self.adb = (android_tool("adb", "platform-tools/adb"), "-s", serial)
        self.reader: Any = None

    def shell(self, *command: str) -> str:
        return run(*self.adb, "shell", *command)

    def install(self, apk: Path) -> None:
        run(*self.adb, "install", "-r", str(apk))

    def package_dump(self, package: str) -> str:
        return self.shell("dumpsys", "package", package)

    def in_foreground(self, package: str) -> bool:
        activities = self.shell("dumpsys", "activity", "activities")
        return bool(re.search(rf"topResumedActivity=.* {re.escape(package)}/", activities))

    def cold_start(self, package: str, settle_seconds: int) -> str:
        """Start the app, let it settle and return the time just before the start."""
        self.shell("am", "force-stop", package)
        started = self.shell("date", "+%s").strip() + ".000"
        self.shell("monkey", "-p", package, "-c", "android.intent.category.LAUNCHER", "1")
        deadline = time.monotonic() + START_TIMEOUT_SECONDS
        while not self.in_foreground(package) and time.monotonic() < deadline:
            time.sleep(1)
        time.sleep(settle_seconds)
        return started

    def log_since(self, started: str) -> str:
        return run(*self.adb, "logcat", "-d", "-b", "main,system,crash", "-T", started)

    def screen_xml(self) -> str:
        """Everything on the screen as XML. Works while the screen is moving, unlike `uiautomator dump`."""
        try:
            if not self.reader:
                # Imported here so the unit tests and CI don't need the library.
                import uiautomator2

                self.reader = uiautomator2.connect_usb(self.adb[2])
            return self.reader.dump_hierarchy()
        except ImportError as error:
            raise TestError(f"{error}; start the script with `uv run`") from error
        except Exception as error:  # the library's errors share no public base class with adb's
            raise TestError(f"uiautomator2 could not read the screen: {error}") from error

    @contextmanager
    def serve(self, name: str, content: str) -> Iterator[str]:
        """Serve a small file from this computer and yield its address, which only the device can open."""

        class Handler(BaseHTTPRequestHandler):
            def do_GET(self) -> None:
                self.send_response(200)
                self.end_headers()
                self.wfile.write(content.encode())

            def log_message(self, *_: object) -> None:
                pass

        with HTTPServer(("127.0.0.1", 0), Handler) as server:
            port = f"tcp:{server.server_port}"
            threading.Thread(target=server.serve_forever, daemon=True).start()
            try:
                run(*self.adb, "reverse", port, port)
                try:
                    yield f"http://127.0.0.1:{server.server_port}/{name}"
                finally:
                    run(*self.adb, "reverse", "--remove", port)
            finally:
                server.shutdown()

    def close(self) -> None:
        """Stop the helper, because Android allows only one UI automation client at a time."""
        if self.reader:
            self.reader.stop_uiautomator()
            self.reader = None

    def screenshot(self, path: Path) -> None:
        path.write_bytes(run_binary(*self.adb, "exec-out", "screencap", "-p"))


    def screen_colors(self) -> set[str]:
        """Every color on the screen, as `#rrggbb`."""
        raw = run_binary(*self.adb, "exec-out", "screencap")
        # A short header with the width and height, then four bytes (RGBA) for each pixel.
        width, height = struct.unpack_from("<II", raw)
        pixels = memoryview(raw)[len(raw) - width * height * 4 :].cast("I")
        return {f"#{color.to_bytes(4, 'little')[:3].hex()}" for color in set(pixels)}


def evidence_dir(apk: Path) -> Path:
    """The version directory that holds the APK's `out/`, or the APK's own directory."""
    return next((parent.parent for parent in apk.parents if parent.name == "out"), apk.parent)


def load_flow(package: str) -> ModuleType | None:
    folder = next((app.folder for app in discover_apps() if app.package == package), None)
    name = f"device_flows.{folder}"
    return importlib.import_module(name) if folder and importlib.util.find_spec(name) else None


def test(apk_path: Path, device: Device, install: bool, settle_seconds: int) -> int:
    apk = read_apk(apk_path)
    flow = load_flow(apk.package)
    directory = evidence_dir(apk_path)
    for name in ("harness", "screenshots"):
        (directory / name).mkdir(exist_ok=True)
    # A leftover from an earlier run would look like a problem in this one.
    (directory / "screenshots/device-test-flow-changed.png").unlink(missing_ok=True)

    if install:
        device.install(apk_path)
    dump = device.package_dump(apk.package)
    started = device.cold_start(apk.package, settle_seconds)
    ui = Ui(device, apk.package, directory / "screenshots")
    ui.screenshot("cold-start")

    version = installed_version(dump)
    ui.check("installed version", version == apk.version, f"{version}, expected {apk.version}")
    ui.check(
        "in the foreground",
        device.in_foreground(apk.package),
        "another app is on top, or the screen is locked",
    )

    changed = None
    if flow:
        try:
            flow.run(ui)
        except FlowChanged as error:
            changed = error
            ui.screenshot("flow-changed")
    else:
        ui.skip("no flow in tools/device_flows/, so the app's own screens were not checked")

    log = device.log_since(started)
    crashed = crashes(log, apk.package)
    ui.check("no crash", not crashed, "; ".join(crashed))
    # The flow says what to expect, so a tracking patch that stopped working can't skip its own checks.
    if apk.analytics_off or getattr(flow, "DISABLES_ANALYTICS", False):
        ui.check("Analytics flag", apk.analytics_off, f"no {ANALYTICS_OFF_FLAG} in the manifest")
        no_log_line = f"no '{ANALYTICS_OFF_LOG}' in logcat"
        ui.check("Analytics disabled", ANALYTICS_OFF_LOG in log, no_log_line)
        if not getattr(flow, "KEEPS_AD_PERMISSIONS", False):
            remaining = ad_permissions(dump)
            ui.check("no ad permissions", not remaining, ", ".join(remaining))
    (directory / "harness/device-test-package.txt").write_text(dump, encoding="utf-8")
    (directory / "harness/device-test-logcat.txt").write_text(log, encoding="utf-8")

    print(f"{apk.package} {apk.version}")
    for name, passed, problem in ui.results:
        print(f"  {'PASS' if passed else 'FAIL'}  {name}" + ("" if passed else f": {problem}"))
    for reason in ui.skipped:
        print(f"  SKIP  {reason}")
    if changed:
        print(f"  FLOW  the app's screens changed, so the remaining checks did not run: {changed}")
        print(f"        Update {flow.__file__}")
    print(f"Evidence: {directory}/harness and {directory}/screenshots")
    if not all(passed for _, passed, _ in ui.results):
        return 1
    return 3 if changed else 0


def main() -> int:
    parser = argparse.ArgumentParser(
        description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter
    )
    parser.add_argument("apk", type=Path, help="patched APK")
    parser.add_argument("--serial", help="adb serial of the device to use")
    parser.add_argument("--physical", action="store_true", help="allow a phone or TV")
    parser.add_argument("--no-install", action="store_true", help="test the installed build")
    parser.add_argument("--settle", type=int, default=10, help="seconds to wait after the start")
    args = parser.parse_args()
    try:
        if not args.apk.is_file():
            raise TestError(f"no such file: {args.apk}")
        devices = run(android_tool("adb", "platform-tools/adb"), "devices")
        device = Device(choose_device(devices, args.serial, args.physical))
        try:
            return test(args.apk.resolve(), device, not args.no_install, args.settle)
        finally:
            device.close()
    except (TestError, OSError) as error:
        print(f"error: {error}", file=sys.stderr)
        return 2


if __name__ == "__main__":
    sys.exit(main())
