#!/usr/bin/env python3
"""Print a Markdown report of apps that have a build newer than the newest target in patches-list.json.

Every newer build is downloaded and patched with all patches of its app, ignoring the supported versions.
A build the previous report already has a result for is not downloaded again.

    JAVA_HOME=<jdk 21> scripts/check-updates.py <morphe-helper-cli launcher> <morphe-desktop jar> <patch bundle> \\
        <previous report>

Exits 1 when no source answered for any app, which means the sources block this machine.
"""

import json
import os
import re
import subprocess
import sys
import tempfile
import threading
import time
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

# Tried in order until one has a newer build. APKMirror comes after these, with one request for all apps left.
FAST_SOURCES = ("apkpure", "aptoide", "uptodown")
# APKMirror answers HTTP 429 after about a dozen lookups back to back.
APKMIRROR_PAUSE_SECONDS = 30
# Apps that are not published on any of the sources, or only as an old build.
UNLISTED = {"com.dopaminetv", "com.ion.tv", "com.rblive.app"}
# Versions a source lists that are not an update of the app we patch.
IGNORED = {("com.linkedin.android", "6.1.1")}
# Apps whose latest build APKMirror's API gets wrong, with versions that count up in the third number.
# The CLI does find a build by its version, so the next few versions after our target are looked up instead.
COUNTED = {"com.linkedin.android"}
# Result of a build that could not be downloaded. The next run tries it again.
NOT_TESTED = "not tested, download failed"


def load_targets() -> dict[str, dict]:
    """Return the app name, newest version and build code, and patch names of each package."""
    targets: dict[str, dict] = {}
    for patch in json.loads((Path(__file__).parent.parent / "patches-list.json").read_text())["patches"]:
        for app in patch["compatiblePackages"] or []:
            # The sources answer with the phone build, so a watch target has nothing to compare with.
            if app["packageName"] in UNLISTED or app["formFactor"] == "WEARABLE":
                continue
            known = targets.setdefault(app["packageName"], {"app": app["name"], "code": -1, "patches": set()})
            known["patches"].add(patch["name"])
            for target in app["targets"]:
                if (code := target["versionCodes"]["ARM64_V8A"]) > known["code"]:
                    known.update(version=target["version"], code=code)
    return targets


def log(message: str) -> None:
    """Write a line to the run's log. Stdout is the report."""
    sys.stderr.write(f"{message}\n")


def run_cli(*arguments: str, timeout: int) -> dict:
    """Return the JSON object the CLI prints for the arguments."""
    process = subprocess.Popen(
        [sys.argv[1], *arguments, "--json"], stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, text=True
    )
    timer = threading.Timer(timeout, process.kill)
    timer.start()
    # The CLI prints its answer, then idles for a minute on open connections, so stop it after the line.
    line = process.stdout.readline()  # ty:ignore[missing-union-attribute]  # stdout is a pipe
    timer.cancel()
    process.kill()
    process.wait()
    return json.loads(line or '{"ok": false, "errors": ["the CLI gave no answer"]}')


def read_build(package: str, found: dict) -> dict | None:
    """Return the build in a CLI answer, or None when it is not one of the app we patch."""
    build = {
        "source": found["source"],
        "version": found.get("versionName") or "?",
        "code": found.get("versionCode"),
        "path": found.get("path"),
    }
    # APKMirror answers with the watch build for an app that has both.
    ignored = (package, build["version"]) in IGNORED or build["version"].endswith(".watch")
    log(f"{package}: {build['source']} has {build_label(build)}{', ignored' if ignored else ''}")
    return None if ignored else build


def ask_cli(source: str, package: str, *flags: str, timeout: int) -> dict | None:
    """Return the CLI's answer about a package's latest build on one source, or None when it has no usable one."""
    found = run_cli(package, "-s", source, *flags, timeout=timeout)
    if not found["ok"]:
        log(f"{package}: {'; '.join(found['errors'])}")
        return None
    return read_build(package, found)


def ask_apkmirror(packages: list[str]) -> dict[str, dict]:
    """Return APKMirror's latest build of each package it lists, from one request that opens no download page."""
    found = run_cli(",".join(packages), "-s", "apkmirror", "--version-only", timeout=90)
    if not found["ok"]:
        log("; ".join(found["errors"]))
        return {}
    builds = {release["packageName"]: read_build(release["packageName"], release) for release in found["releases"]}
    return {package: build for package, build in builds.items() if build}


def build_label(build: dict) -> str:
    """Return a build's version name and code as a table cell."""
    return f"`{build['version']}` ({build['code'] or 'no build code'})"


def try_patches(package: str, patches: set[str], update: dict) -> str:
    """Download a build, apply every patch of its app to it and return the result as a table cell."""
    with tempfile.TemporaryDirectory() as folder:
        log(f"\n{package}: downloading {build_label(update)}")
        # A source can name another build as its latest a minute later, so ask for this one. APKPure cuts some
        # names short ("receiver.phone"), and those do not match the name in the APK.
        pin = ["-v", update["version"]] if update["version"][0].isdigit() else []
        pin += ["-c", str(update["code"])] if update["code"] else []
        apk = ask_cli(update["source"].lower(), package, *pin, "-o", folder, timeout=900)
        if not apk or apk["version"] != update["version"] or update["code"] not in (None, apk["code"]):
            return NOT_TESTED
        report = Path(folder, "result.json")
        log(f"::group::Patcher output for {package}")
        subprocess.run(
            [f"{os.environ['JAVA_HOME']}/bin/java", "-jar", sys.argv[2], "patch", "-p", sys.argv[3], "--exclusive"]
            + [argument for name in sorted(patches) for argument in ("-e", name)]
            + ["--force", "--continue-on-error", "--unsigned", "-t", f"{folder}/tmp", "-r", str(report)]
            + ["-o", f"{folder}/patched.apk", apk["path"]],
            stdout=sys.stderr,
            stderr=sys.stderr,
        )
        log("::endgroup::")
        if not report.exists():
            return "patcher crashed"
        result = json.loads(report.read_text())
    failed = sorted(patches - set(result["appliedPatches"]))
    cell = f"{len(patches) - len(failed)}/{len(patches)} applied"
    if failed:
        return f"{cell}, failed: {', '.join(failed)}"
    return cell if result["success"] else f"{cell}, but the APK was not rebuilt"


def compare(found: dict, target: dict) -> int:
    """Return 1, 0 or -1 when the found build is newer than, the same as or older than the target.

    Compares build codes, or the numbers in the version names when the source gives no code.
    """
    if found["code"] is not None:
        ours, theirs = target["code"], found["code"]
    else:
        ours, theirs = ([int(n) for n in re.findall(r"\d+", build["version"])] for build in (target, found))
    return (theirs > ours) - (theirs < ours)


def check(package: str, target: dict) -> tuple[int | None, dict | None]:
    """Return how the newest answer compares with the target (None without one), and the first newer build."""
    best = None
    for source in FAST_SOURCES:
        if found := ask_cli(source, package, "--url-only", timeout=90):
            order = compare(found, target)
            if order > 0:
                log(f"{package}: newer than our {build_label(target)}")
                return order, found
            best = order if best is None else max(best, order)
    return best, None


def probe_next(package: str, target: dict) -> dict | None:
    """Return the newest of the five versions after the target that APKMirror has. Some numbers are never released."""
    major, minor, number = target["version"].split(".")[:3]
    newest = None
    for version in (f"{major}.{minor}.{int(number) + step}" for step in range(1, 6)):
        time.sleep(APKMIRROR_PAUSE_SECONDS)
        log(f"{package}: looking up {version}")
        newest = ask_cli("apkmirror", package, "-v", version, "--url-only", timeout=90) or newest
    return newest


def main() -> None:
    """Check every app and print the report."""
    targets = load_targets()
    log(f"Checking {len(targets)} apps on {', '.join(FAST_SOURCES)}")
    with ThreadPoolExecutor(4) as pool:
        results = dict(zip(targets, pool.map(lambda item: check(*item), targets.items())))
    # A source that has our newest target keeps up, and APKMirror's latest is often older than that.
    remaining = [package for package, (best, _) in results.items() if best is None or best < 0]
    log(f"\nChecking {len(remaining)} apps the others lack or are behind on, on apkmirror")
    latest = ask_apkmirror(remaining) if remaining else {}
    for package in remaining:
        best, update = results[package][0], None
        if found := latest.get(package):
            best = compare(found, targets[package])
            update = found if best > 0 else None
        if package in COUNTED and not update:
            update = probe_next(package, targets[package])
        results[package] = (best, update)

    previous = Path(sys.argv[4]).read_text().splitlines()
    print("| App | Our newest target | Found | Source | Patches |\n|---|---|---|---|---|")
    for package, target in sorted(targets.items(), key=lambda item: item[1]["app"].lower()):
        if update := results[package][1]:
            row = f"| {target['app']} (`{package}`) | {build_label(target)} | {build_label(update)} | {update['source']} | "
            tested = [line for line in previous if line.startswith(row) and NOT_TESTED not in line]
            print(tested[0] if tested else f"{row}{try_patches(package, target['patches'], update)} |", flush=True)
    if unchecked := sorted(targets[package]["app"] for package, (best, _) in results.items() if best is None):
        print(f"\nNo source has these, check them by hand: {', '.join(unchecked)}.")
    if len(unchecked) == len(targets):
        sys.exit("no source answered for any app")


if __name__ == "__main__":
    main()
