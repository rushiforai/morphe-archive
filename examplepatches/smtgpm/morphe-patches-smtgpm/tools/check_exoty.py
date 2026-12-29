#!/usr/bin/env python3
"""Exercise the compiled patches on an APKPure Exoty XAPK, including unlisted versions."""

import io
import pathlib
import shutil
import subprocess
import sys
import tempfile
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]
PACKAGE = "com.gampark.belote"


def check(path):
    with tempfile.TemporaryDirectory() as directory:
        fixture = pathlib.Path(directory) / "exoty.apk"
        # This is a patcher fixture only. Keep the original binary manifest and DEX files.
        with zipfile.ZipFile(path) as bundle:
            with bundle.open(PACKAGE + ".apk") as source, fixture.open("wb") as target:
                shutil.copyfileobj(source, target)
            with zipfile.ZipFile(io.BytesIO(bundle.read("config.arm64_v8a.apk"))) as split, \
                    zipfile.ZipFile(fixture, "a") as apk:
                for name in split.namelist():
                    if name.startswith("lib/arm64-v8a/") and name.endswith(".so"):
                        apk.writestr(name, split.read(name))
        subprocess.run(
            ["./gradlew", ":patches:testPatches", "-Ppatch=exoty", f"-Pfixtures={directory}"],
            cwd=ROOT, check=True,
        )


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit("Usage: python3 tools/check_exoty.py GAME.xapk")
    check(sys.argv[1])
