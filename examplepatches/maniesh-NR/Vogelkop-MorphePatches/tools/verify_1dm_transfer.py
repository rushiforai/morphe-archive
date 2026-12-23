#!/usr/bin/env python3
"""Check a disposable ARM64 Stable-to-1DM run without collecting device logs."""
import argparse
from hashlib import sha256
from pathlib import Path, PurePosixPath
import re
import subprocess
import io
import zipfile

CLIENT = "idm.internet.download.manager"
OPERA = "com.opera.browser"
VERSIONS = {"103.3.5234.91185", "105.1.5290.92006"}


def check_files(paths, fixtures, read):
    for name, expected in fixtures.items():
        matches = [p for p in paths if PurePosixPath(p).name.lower().startswith(name[:-4])
                   and p.lower().endswith(".zip")]
        if len(matches) != 1:
            raise ValueError(f"Expected one copy of {name}, found {len(matches)}")
        file = PurePosixPath(matches[0])
        if (file.name != name or file.parent != PurePosixPath("/sdcard/Download/1DM/Compressed")
                or str(file) != matches[0]):
            raise ValueError(f"Unexpected destination for {name}")
        if sha256(read(str(file))).digest() != sha256(expected).digest():
            raise ValueError(f"Digest mismatch for {name}")


def check_dialog(xml, name, url):
    import xml.etree.ElementTree as ET
    texts = {n.get("text", "") for n in ET.fromstring(xml).iter("node")
             if n.get("package") == CLIENT and n.get("visible-to-user") != "false"}
    if url not in texts or not ("Download file" in texts or "Download file!" in texts):
        raise ValueError("Choose 1DM Downloader and finish initial setup before sharing")
    if name not in texts and not {name[:-4], ".zip"} <= texts:
        raise ValueError("Unexpected ZIP filename")
    if not ({"START", "Start"} & texts):
        raise ValueError("Missing transfer action")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--serial", required=True)
    parser.add_argument("--origin", required=True, help="Public test host, e.g. https://files.example.org")
    parser.add_argument("fixtures", type=Path, help="Directory with probe1.zip and probe2.zip")
    args = parser.parse_args()
    if not re.fullmatch(r"https?://[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}", args.origin):
        parser.error("Use an HTTP(S) origin without credentials, paths or parameters")

    def run(*cmd):
        return subprocess.check_output(["adb", "-s", args.serial, *cmd], timeout=45)

    def shell(*cmd):
        return run("shell", *cmd).decode().strip()

    if (shell("getprop", "ro.product.cpu.abi") != "arm64-v8a"
            or shell("getprop", "ro.build.version.sdk") != "36"):
        raise ValueError("This check needs native ARM64 Android 16")
    for package, versions in [(OPERA, VERSIONS), (CLIENT, {"21.0"})]:
        version = re.search(r"versionName=(\S+)", shell("dumpsys", "package", package))
        if not version or version[1] not in versions:
            raise ValueError(f"Unsupported or missing {package}")
        print(package, version[1])

    def paths():
        return shell("find", "/sdcard/Download", "-iname", "'probe*.zip'").splitlines()

    if paths():
        raise ValueError("Use a fresh disposable device without existing probe ZIPs")
    fixtures = {}
    for i in (1, 2):
        name = f"probe{i}.zip"
        url = f"{args.origin}/{name}"
        expected = (args.fixtures / name).read_bytes()
        if not expected or expected in fixtures.values():
            raise ValueError("Use distinct, nonempty fixture bytes")
        with zipfile.ZipFile(io.BytesIO(expected)) as archive:
            if not archive.namelist() or archive.testzip() is not None:
                raise ValueError("Invalid fixture ZIP")
        fixtures[name] = expected
        input(f"Open {url} in patched Stable. Confirm the save, choose 1DM, "
              "then press Enter with the download dialog visible. ")
        # Use a one-shot dump. Never store a screenshot or a full logcat.
        raw = run("exec-out", "uiautomator", "dump", "/dev/tty")
        end = raw.find(b"</hierarchy>")
        if end == -1:
            raise ValueError("Could not read the visible download dialog")
        check_dialog(raw[:end + len(b"</hierarchy>")], name, url)
        input("Press Start in 1DM. When the download finishes, press Enter here. ")
        current = paths()
        if len(current) != len(fixtures):
            raise ValueError("Unexpected extra or missing probe ZIP")
        check_files(current, fixtures, lambda p: run("exec-out", "cat", p))
        print("PASS", name, sha256(expected).hexdigest())
        if i == 1:
            print("Force-stop and reopen Stable. Check that the same site still shows 1DM.")
    print("Verified both dialogs, destinations and digests. Record the manual preference and reset checks separately.")


if __name__ == "__main__":
    main()
