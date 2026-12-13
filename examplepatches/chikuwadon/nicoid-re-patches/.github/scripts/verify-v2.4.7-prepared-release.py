#!/usr/bin/env python3
"""Verify the v2.4.7 release candidate without rebuilding or publishing it."""
from __future__ import annotations

import json
import re
import subprocess
import sys
from pathlib import Path
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[2]
VERSION = "2.4.7"
REQUIRED = {
    "classes.dex",
    "META-INF/MANIFEST.MF",
    "nicoid/helpers.mpe",
    "nicoid/method-delta.dex",
    "nicoid/resources.zip",
    "nicoid/input-hashes.txt",
}


def require(condition: bool, message: str) -> None:
    if not condition:
        raise SystemExit("FAIL: " + message)


def main() -> None:
    require(len(sys.argv) in (2, 4), "Usage: verify-v2.4.7-prepared-release.py 2.4.7 [--candidate MPP]")
    require(sys.argv[1] == VERSION, "This check is specific to v2.4.7")
    candidate_mode = len(sys.argv) == 4
    if candidate_mode:
        require(sys.argv[2] == "--candidate", "Expected --candidate")
        bundle = Path(sys.argv[3])
    else:
        bundle = ROOT / "patches/build/libs/patches-2.4.7.mpp"

    properties = (ROOT / "gradle.properties").read_text(encoding="utf-8")
    require(re.findall(r"(?m)^version\s*=\s*([^\s#]+)", properties) == [VERSION],
            "Gradle version mismatch")
    metadata = json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))
    require(metadata.get("version") == VERSION, "Wrong patch metadata version")
    patches = metadata.get("patches", [])
    require(len(patches) == 1 and patches[0].get("name") == "nicoid Re", "Wrong patch inventory")
    require(any(package.get("packageName") == "com.sauzask.nicoid"
                and package.get("apkFileType") == "APK"
                and any(target.get("version") == "6.49" for target in package.get("targets", []))
                for package in patches[0].get("compatiblePackages", [])),
            "Missing stock nicoid 6.49 compatibility")
    require((ROOT / ".github/release-notes/v2.4.7.md").is_file(), "Release notes missing")
    require(bundle.is_file() and bundle.stat().st_size > 0, "Release MPP missing or empty")

    with ZipFile(bundle) as archive:
        require(archive.testzip() is None, "Corrupt release MPP ZIP")
        names = archive.namelist()
        require(len(names) == len(set(names)), "Duplicate MPP member names")
        require(REQUIRED.issubset(set(names)), "Required MPP members are missing")
        manifest = archive.read("META-INF/MANIFEST.MF")
        require(manifest.count(b"Version: 2.4.7\r\n") == 1, "Wrong stable MPP manifest version")
        helpers = archive.read("nicoid/helpers.mpe")
        native = archive.read("nicoid/method-delta.dex")
        require(helpers.startswith(b"dex\n") and native.startswith(b"dex\n"), "Invalid runtime DEX")
        require(b"2.4.6-dev." not in helpers + native, "Development version leaked into stable MPP")

    subprocess.run([sys.executable, str(ROOT / ".github/scripts/verify_android_mpp.py"),
                    str(bundle), VERSION], cwd=ROOT, check=True)
    if not candidate_mode:
        subprocess.run([sys.executable, str(ROOT / ".github/scripts/verify-release-mpp.py"),
                        "check", VERSION, str(bundle)], cwd=ROOT, check=True)
    print("PASS: v2.4.7 release metadata and MPP" + (" candidate" if candidate_mode else " locked MPP"))


if __name__ == "__main__":
    main()
