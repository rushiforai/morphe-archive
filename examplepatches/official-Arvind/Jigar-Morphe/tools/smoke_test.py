#!/usr/bin/env python3
"""Patch the newest local build of every app with the newest bundle and report what applied.

Support for a new app version means "every patch of that app applied", not "tried on a phone".
This runs that check locally: for each app the newest APK/APKM in the folder is patched with
the newest .mpp in patches/build/libs, and any PatchException fails the app.

    python tools/smoke_test.py                 # every app with a local build
    python tools/smoke_test.py linkedin gboard # only these packages
    python tools/smoke_test.py --apks D:/apks --bundle out.mpp

Exit code is 0 only when every app patched cleanly.
"""

from __future__ import annotations

import argparse
import os
import re
import shutil
import subprocess
import sys
import tempfile
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
# Machine-specific locations come from the environment, so the repository names no local paths.
#   JIGAR_APKS    folder of stock APK/APKM files     JIGAR_MORPHE  morphe CLI jar
#   JIGAR_KEYS    folder holding the release keystore JIGAR_JAVA    java executable (default: java on PATH)
DEFAULT_APKS = Path(os.environ.get("JIGAR_APKS", "."))
MORPHE = Path(os.environ.get("JIGAR_MORPHE", "morphe.jar"))
KEYS = Path(os.environ.get("JIGAR_KEYS", "keys"))
JAVA = Path(os.environ.get("JIGAR_JAVA", "java"))

BUILD_RE = re.compile(r"\.(apk|apkm|xapk)$", re.I)
# Already-patched outputs sometimes sit in the same folder; they say nothing about a version bump.
PATCHED_RE = re.compile(r"(morphe|patched|jigar)", re.I)


def newest_bundle() -> Path:
    candidates = sorted((ROOT / "patches" / "build" / "libs").glob("*.mpp"), key=lambda p: p.stat().st_mtime)
    if not candidates:
        sys.exit("no bundle in patches/build/libs — run ./gradlew :patches:buildAndroid first")
    return candidates[-1]


def newest_builds(apks: Path) -> dict[str, Path]:
    """package -> newest file, judged by modification time."""
    found: dict[str, Path] = {}
    for path in apks.iterdir():
        if not path.is_file() or not BUILD_RE.search(path.name):
            continue
        if PATCHED_RE.search(path.name):
            continue
        package = path.name.split("_")[0]
        previous = found.get(package)
        if previous is None or path.stat().st_mtime > previous.stat().st_mtime:
            found[package] = path
    return found


def patch(java: Path, bundle: Path, apk: Path, work: Path) -> tuple[bool, str]:
    output = work / (apk.stem + ".patched.apk")
    command = [
        str(java), "-jar", str(MORPHE), "patch",
        "-p", str(bundle),
        "-o", str(output),
        "-t", str(work / "tmp"),
        str(apk),
    ]
    if KEYS.joinpath("jigar-release.jks").exists():
        password = KEYS.joinpath("KEYSTORE-PASSWORD.txt").read_text(encoding="utf8").strip()
        command[4:4] = [
            f"--keystore={KEYS / 'jigar-release.jks'}",
            "--keystore-entry-alias=jigar",
            f"--keystore-password={password}",
            f"--keystore-entry-password={password}",
        ]
    started = time.time()
    try:
        result = subprocess.run(command, capture_output=True, text=True, timeout=900)
    except subprocess.TimeoutExpired:
        return False, "timed out after 900 s"
    elapsed = time.time() - started
    log = (result.stdout or "") + (result.stderr or "")
    failure = re.search(r"PatchException.*", log)
    applied = len(re.findall(r"INFO: Applied:", log))
    if result.returncode != 0 or failure:
        return False, f"{elapsed:.0f} s, {applied} applied, {failure.group(0)[:120] if failure else 'exit ' + str(result.returncode)}"
    if not output.exists() or output.stat().st_size < 1_000_000:
        return False, f"{elapsed:.0f} s, {applied} applied, but no output APK"
    return True, f"{elapsed:.0f} s, {applied} applied"


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("apps", nargs="*", help="package names or fragments to test")
    parser.add_argument("--apks", type=Path, default=DEFAULT_APKS)
    parser.add_argument("--bundle", type=Path)
    parser.add_argument("--keep", action="store_true", help="leave the patched APKs in place")
    options = parser.parse_args()

    bundle = options.bundle or newest_bundle()
    if not options.apks.is_dir():
        sys.exit(f"no such folder: {options.apks}")
    builds = newest_builds(options.apks)
    if options.apps:
        wanted = [word.lower() for word in options.apps]
        builds = {pkg: path for pkg, path in builds.items() if any(word in pkg.lower() for word in wanted)}
    if not builds:
        sys.exit("no local builds matched")

    print(f"bundle: {bundle.name}\napks:   {options.apks}\n", flush=True)
    work = Path(tempfile.mkdtemp(prefix="jigar-smoke-"))
    failures = 0
    try:
        for package, apk in sorted(builds.items()):
            ok, detail = patch(JAVA, bundle, apk, work)
            failures += 0 if ok else 1
            print(f"{'PASS' if ok else 'FAIL'}  {package:<46} {apk.name[:40]:<40} {detail}", flush=True)
    finally:
        if not options.keep:
            shutil.rmtree(work, ignore_errors=True)

    print(f"\n{len(builds) - failures}/{len(builds)} apps patched cleanly")
    return 0 if failures == 0 else 1


if __name__ == "__main__":
    raise SystemExit(main())
