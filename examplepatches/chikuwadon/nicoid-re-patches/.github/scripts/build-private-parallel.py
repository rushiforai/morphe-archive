#!/usr/bin/env python3
"""Run one canonical Gradle build and one locked reproduction concurrently.

The Gradle finalizer waits for the fresh, exact-digest local handoff, and
performs all mandatory gates before replacing its host output. Never uploads.
"""
import os
from pathlib import Path
import re
import signal
import subprocess
import sys
import tempfile
import time

ROOT = Path(__file__).resolve().parents[2]


def terminate(processes):
    for process in processes:
        # The worker and Gradle may own children; kill only their new groups.
        if process.poll() is None:
            try:
                os.killpg(process.pid, signal.SIGTERM)
            except ProcessLookupError:
                pass
    for process in processes:
        try:
            process.wait(timeout=5)
        except subprocess.TimeoutExpired:
            try:
                os.killpg(process.pid, signal.SIGKILL)
            except ProcessLookupError:
                pass
            process.wait()


def concurrent_build(commands, env):
    processes = []
    try:
        for command in commands:
            processes.append(subprocess.Popen(command, cwd=ROOT, env=env, start_new_session=True))
        while True:
            states = [p.poll() for p in processes]
            if any(code not in (None, 0) for code in states):
                raise RuntimeError(f"private parallel build failed: {states}")
            if states == [0, 0]:
                return
            time.sleep(0.25)
    finally:
        terminate(processes)


def main():
    version = sys.argv[1]
    if not re.fullmatch(r"2\.6\.4-dev\.(?:[3-9]|[1-9][0-9]+)", version):
        raise ValueError("not a private cumulative revision")
    version_file = (ROOT / "gradle.properties").read_text()
    if re.findall(r"(?m)^version\s*=\s*([^\s]+)[ \t]*$", version_file) != [version]:
        raise ValueError("wrong private build version")
    env = os.environ.copy()
    started = time.monotonic()
    with tempfile.TemporaryDirectory(prefix="nicoid-private-handoff-", dir=env["RUNNER_TEMP"]) as tmp:
        env["NICOID_PRIVATE_BUILD_HANDOFF"] = tmp
        commands = [
            [sys.executable, str(ROOT / ".github/scripts/finalize-private-mpp.py"),
             "--prepare", str(ROOT / "build/private-candidate-inputs"), tmp, version],
            [str(ROOT / "gradlew"), ":patches:buildAndroid", ":patches:generatePatchesList", "--no-daemon"],
        ]
        try:
            concurrent_build(commands, env)
        except BaseException:
            # A failed worker may have interrupted Gradle before its finalizer.
            # Never leave an unverified host/legacy artifact under the delivery name.
            (ROOT / "patches/build/libs" / f"patches-{version}.mpp").unlink(missing_ok=True)
            raise
    print(f"Private parallel build and verification: {time.monotonic() - started:.3f}s", flush=True)


if __name__ == "__main__":
    main()
