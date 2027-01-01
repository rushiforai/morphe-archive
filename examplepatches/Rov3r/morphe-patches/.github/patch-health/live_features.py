"""Opt-in authenticated live UI tests on a dedicated test emulator.

Never logs UI text, media URLs, file names, credentials or raw ADB output.
Normal email/password UI login in hosted mode only; no account changes,
network interception, session extraction or APK extraction.
"""
import argparse
from dataclasses import dataclass
import json
import os
from pathlib import Path
import re
import shlex
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PACKAGE = "com.vsco.cam"
FOLDER = "/sdcard/Download/Rov3rLiveProbe"
BUTTON = "Download post. Long press to change save folder."
PICKERS = ("com.google.android.documentsui", "com.android.documentsui", "android")
CHECKS = ("authenticated_profile", "image_download", "video_download")
VERSION = re.compile(r"[0-9]+(?:\.[0-9]+){0,3}")
USERNAME = re.compile(r"[A-Za-z0-9][A-Za-z0-9_.-]{0,63}")
HEX = re.compile(r"[a-fA-F0-9]{64}")
BOUNDS = re.compile(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]")


class Blocked(Exception):
    pass


@dataclass(frozen=True)
class Selector:
    attribute: str
    value: str


def selector(value):
    if not isinstance(value, dict) or set(value) != {"attribute", "value"}:
        raise ValueError("Invalid selector")
    attribute, text = value["attribute"], value["value"]
    if attribute not in {"text", "content-desc", "resource-id"} or not isinstance(text, str) or not text.strip() or len(text) > 200:
        raise ValueError("Invalid selector")
    return Selector(attribute, text)


def login_config(value):
    if not isinstance(value, dict) or set(value) != {"entry", "email", "continue", "password", "submit"}:
        raise ValueError("Invalid login configuration")
    return {key: None if value[key] is None and key in {"entry", "continue"} else selector(value[key]) for key in value}


def config(value):
    if not isinstance(value, dict) or set(value) != {"version", "username", "profile", "image", "video"}:
        raise ValueError("Invalid configuration")
    version, username = value["version"], value["username"]
    if not isinstance(version, str) or not VERSION.fullmatch(version) or not isinstance(username, str) or not USERNAME.fullmatch(username):
        raise ValueError("Invalid version or account")
    profile = value["profile"]
    if not isinstance(profile, dict) or set(profile) != {"url", "owner_only"} or profile["url"] != f"https://vsco.co/{username}/gallery":
        raise ValueError("Invalid profile URL")
    owner = selector(profile["owner_only"])
    if owner.value.casefold() == username.casefold():
        raise ValueError("The owner-only selector must be distinct from the username")
    result = {"version": version, "username": username, "profile": {"url": profile["url"], "owner_only": owner}}
    for kind in ("image", "video"):
        post = value[kind]
        if not isinstance(post, dict) or set(post) != {"url", "evidence", "sha256"}:
            raise ValueError("Invalid post configuration")
        url, digest = post["url"], post["sha256"]
        if not isinstance(url, str) or not re.fullmatch(r"https://vsco\.co/" + re.escape(username) + r"/media/[A-Za-z0-9_-]{1,128}", url):
            raise ValueError("Use an owned test post URL")
        if not isinstance(digest, str) or not HEX.fullmatch(digest):
            raise ValueError("Pin the expected downloaded file SHA-256")
        result[kind] = {"url": url, "evidence": selector(post["evidence"]), "sha256": digest.lower()}
    if result["image"]["url"] == result["video"]["url"]:
        raise ValueError("Use separate image and video posts")
    return result


class Device:
    def __init__(self, serial):
        if not re.fullmatch(r"emulator-[0-9]{4,5}", serial):
            raise Blocked("Dedicated emulator required")
        self.serial = serial

    def adb(self, *args, timeout=25):
        try:
            p = subprocess.run(["adb", "-s", self.serial, *args], capture_output=True, timeout=timeout, check=True)
        except (OSError, subprocess.SubprocessError):
            raise Blocked("ADB unavailable") from None
        if len(p.stdout) > 2_000_000:
            raise Blocked("Unexpected device output")
        return p.stdout

    def shell(self, *args, timeout=25):
        # adb shell joins the command arguments into a remote shell command.
        # Quote every argument, including paths read from device output.
        return self.adb("shell", shlex.join(args), timeout=timeout)

    def verify(self, version):
        if self.shell("getprop", "ro.kernel.qemu").strip() != b"1":
            raise Blocked("Dedicated emulator required")
        output = self.shell("dumpsys", "package", PACKAGE).decode("utf-8", "replace")
        versions = set(re.findall(r"^\s*versionName=([^\s]+)\s*$", output, re.M))
        if versions != {version}:
            raise Blocked("Installed target version mismatch")
        self.shell("test", "-d", FOLDER)

    def open(self, url):
        self.shell("am", "start", "-W", "-a", "android.intent.action.VIEW", "-d", url, "-p", PACKAGE, timeout=45)

    def hierarchy(self):
        # Never write hierarchies to the host, artifacts or CI logs.
        path = "/data/local/tmp/rov3r-live-window.xml"
        try:
            self.shell("uiautomator", "dump", path)
            raw = self.adb("exec-out", "cat", path)
            return ET.fromstring(raw)
        except ET.ParseError:
            raise Blocked("UI hierarchy unavailable") from None
        finally:
            self.shell("rm", "-f", path)

    def wait_for(self, selectors, seconds=45, packages=(PACKAGE,)):
        deadline = time.monotonic() + seconds
        while time.monotonic() < deadline:
            root = self.hierarchy()
            matches = [matching(root, s, packages) for s in selectors]
            if all(len(nodes) == 1 for nodes in matches):
                return [nodes[0] for nodes in matches]
            time.sleep(2)
        raise Blocked("Expected authenticated test screen unavailable")

    def tap(self, node, long=False):
        if node.get("clickable") != "true" or node.get("enabled") != "true":
            raise Blocked("Expected download control unavailable")
        bounds = BOUNDS.fullmatch(node.get("bounds", ""))
        if not bounds:
            raise Blocked("Invalid download button bounds")
        x1, y1, x2, y2 = map(int, bounds.groups())
        if not (x1 < x2 <= 10000 and y1 < y2 <= 10000):
            raise Blocked("Invalid download button bounds")
        x, y = str((x1 + x2) // 2), str((y1 + y2) // 2)
        if long:
            self.shell("input", "swipe", x, y, x, y, "850")
        else:
            self.shell("input", "tap", x, y)

    def input_secret(self, value):
        # Send the input command on stdin instead of putting secrets in the
        # host command line. The disposable emulator receives normal UI input.
        try:
            subprocess.run(["adb", "-s", self.serial, "shell", "-T"],
                           input=("input text " + shlex.quote(value) + "\nexit\n").encode(),
                           capture_output=True, timeout=20, check=True)
        except (OSError, subprocess.SubprocessError):
            raise Blocked("Login input unavailable") from None

    def login(self, steps, email, password):
        if not re.fullmatch(r"[A-Za-z0-9._+-]{1,100}@[A-Za-z0-9.-]{1,100}", email) or not re.fullmatch(r"[A-Za-z0-9._-]{16,128}", password):
            raise Blocked("Use supported dedicated account credentials")
        self.shell("am", "start", "-W", "-a", "android.intent.action.MAIN", "-c", "android.intent.category.LAUNCHER", "-p", PACKAGE, timeout=45)
        if steps["entry"] is not None:
            self.tap(self.wait_for([steps["entry"]])[0])
        for field, value in (("email", email), ("password", password)):
            node = self.wait_for([steps[field]])[0]
            if node.get("class") != "android.widget.EditText" or (node.get("password") == "true") != (field == "password"):
                raise Blocked("Expected login field unavailable")
            self.tap(node)
            self.input_secret(value)
            if field == "email" and steps["continue"] is not None:
                self.tap(self.wait_for([steps["continue"]])[0])
        self.tap(self.wait_for([steps["submit"]])[0])
        # Do not retry or solve challenges. Only a later owner-only profile
        # assertion is a successful authentication result.
        time.sleep(10)

    def tap_picker(self, selected, seconds=45):
        deadline = time.monotonic() + seconds
        while time.monotonic() < deadline:
            root = self.hierarchy()
            node = actionable(root, selected, PICKERS)
            if node is not None:
                self.tap(node)
                return
            time.sleep(2)
        raise Blocked("Expected folder picker control unavailable")

    def choose_folder(self, button):
        self.tap(button, long=True)
        folder = Selector("text", "Rov3rLiveProbe")
        try:
            self.wait_for([folder], seconds=8, packages=PICKERS)
        except Blocked:
            self.tap_picker(Selector("content-desc", "Show roots"))
            self.tap_picker(Selector("text", "Downloads"))
        self.tap_picker(folder)
        # Require the selected folder title before requesting its scoped grant.
        self.wait_for([folder, Selector("text", "Use this folder")], packages=PICKERS)
        self.tap_picker(Selector("text", "Use this folder"))
        root = self.hierarchy()
        if not any(n.get("package") in PICKERS and "Rov3rLiveProbe" in n.get("text", "") for n in root.iter("node")):
            raise Blocked("Could not confirm scoped folder grant")
        self.tap_picker(Selector("text", "Allow"), seconds=15)


    def files(self):
        raw = self.shell("find", FOLDER, "-maxdepth", "2", "-type", "f", "-print0")
        paths = set()
        for entry in raw.split(b"\0"):
            if not entry:
                continue
            try:
                path = entry.decode("utf-8", "strict")
            except UnicodeError:
                raise Blocked("Unexpected test folder entry") from None
            name = path.removeprefix(FOLDER + "/")
            parts = name.split("/")
            if path == name or not 1 <= len(parts) <= 2 or any(part in {"", ".", ".."} for part in parts) or any(ord(ch) < 32 for ch in name):
                raise Blocked("Unexpected test folder entry")
            paths.add(path)
        if len(paths) > 100:
            raise Blocked("Use an empty dedicated test folder")
        return paths

    def digest(self, path):
        value = self.shell("sha256sum", path, timeout=60).decode("utf-8", "replace").split(maxsplit=1)
        if not value or not HEX.fullmatch(value[0]):
            raise Blocked("Download digest unavailable")
        return value[0].lower()

    def await_download(self, before, expected, seconds=120):
        deadline = time.monotonic() + seconds
        previous = None
        while time.monotonic() < deadline:
            new = self.files() - before
            if len(new) > 1:
                raise Blocked("Unexpected additional downloads")
            if new:
                path = next(iter(new))
                if self.digest(path) == expected:
                    if previous == path:
                        return "passed"
                    previous = path
                else:
                    previous = None
            time.sleep(3)
        # A live network, transcoding or storage prerequisite may be at fault;
        # lack of the expected bytes is not yet proof of a patch regression.
        return "blocked"


def matching(root, selected, packages=(PACKAGE,)):
    return [node for node in root.iter("node") if node.get("package") in packages and node.get(selected.attribute) == selected.value]


def actionable(root, selected, packages):
    nodes = matching(root, selected, packages)
    if len(nodes) != 1:
        return None
    parents = {child: parent for parent in root.iter() for child in parent}
    node = nodes[0]
    while node is not None and node.get("package") in packages:
        if node.get("clickable") == "true" and node.get("enabled") == "true":
            return node
        node = parents.get(node)
    return None


def run(device, settings, hosted=False):
    outcomes = dict.fromkeys(CHECKS, "blocked")
    try:
        device.verify(settings["version"])
        device.open(settings["profile"]["url"])
        device.wait_for([Selector("text", settings["username"]), settings["profile"]["owner_only"]])
        outcomes["authenticated_profile"] = "passed"
    except Blocked as error:
        print(f"Live profile blocked: {error}")
        return outcomes
    for kind in ("image", "video"):
        post = settings[kind]
        try:
            before = device.files()
            device.open(post["url"])
            _, button = device.wait_for([post["evidence"], Selector("content-desc", BUTTON)])
            if hosted and kind == "image":
                device.choose_folder(button)
                _, button = device.wait_for([post["evidence"], Selector("content-desc", BUTTON)])
            device.tap(button)
            outcomes[kind + "_download"] = device.await_download(before, post["sha256"])
        except Blocked as error:
            print(f"Live {kind} blocked: {error}")
            # Do not continue navigation after an uncertain UI operation.
            break
        if outcomes[kind + "_download"] != "passed":
            break
    return outcomes


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--serial")
    parser.add_argument("--config", type=Path)
    parser.add_argument("--hosted", action="store_true")
    parser.add_argument("--validate-config", action="store_true")
    parser.add_argument("--authorized-test-account", action="store_true",
                        help="Confirm the dedicated account and both test posts are authorized")
    args = parser.parse_args()
    try:
        if args.validate_config:
            config(json.loads(os.environ["VSCO_LIVE_CONFIG"]))
            login_config(json.loads(os.environ["VSCO_LIVE_LOGIN_UI"]))
            print("Live test configuration validated.")
            return 0
        if args.hosted:
            # This mode is reachable only from the separately protected manual workflow.
            if (os.environ.get("GITHUB_REPOSITORY") != "Rov3r/morphe-patches" or
                    os.environ.get("GITHUB_REF") not in {"refs/heads/main", "refs/heads/dev"} or
                    os.environ.get("GITHUB_EVENT_NAME") != "workflow_dispatch" or
                    os.environ.get("EMULATOR_READY") != "true"):
                raise Blocked("Untrusted workflow context")
            settings = config(json.loads(os.environ["VSCO_LIVE_CONFIG"]))
            steps = login_config(json.loads(os.environ["VSCO_LIVE_LOGIN_UI"]))
            work = Path(os.environ["RUNNER_TEMP"]) / "patch-health"
            records = json.loads((work / "smoke-results.json").read_text())
            version = settings["version"]
            if not any(r == {"version": version, "supported": True, "status": "smoke-passed"} for r in records):
                raise Blocked("No verified supported fixture")
            apk = work / f"patched-{version}-1.apk"
            device = Device(os.environ["ANDROID_SERIAL"])
            if b"Success" not in device.adb("install", str(apk), timeout=120):
                raise Blocked("Verified patched fixture installation unavailable")
            device.shell("mkdir", "-p", FOLDER)
            device.verify(version)
            # The emulator was explicitly offline for all prior fixture checks.
            device.shell("svc", "wifi", "enable")
            device.shell("svc", "data", "enable")
            device.login(steps, os.environ["VSCO_LIVE_EMAIL"], os.environ["VSCO_LIVE_PASSWORD"])
            outcomes = run(device, settings, hosted=True)
        else:
            if not args.authorized_test_account or args.config is None or args.serial is None:
                raise Blocked("Dedicated authorized test account required")
            settings = config(json.loads(args.config.read_text(encoding="utf-8")))
            outcomes = run(Device(args.serial), settings)
    except Blocked as error:
        print(f"Live test blocked: {error}")
        return 1
    except (OSError, ValueError, KeyError, TypeError):
        print("Live test blocked: invalid configuration or unavailable dedicated emulator.")
        return 1
    for name, status in outcomes.items():
        print(f"VSCO {settings['version']} live {name}: {status}")
    return 0 if all(status == "passed" for status in outcomes.values()) else 1


if __name__ == "__main__":
    sys.exit(main())
