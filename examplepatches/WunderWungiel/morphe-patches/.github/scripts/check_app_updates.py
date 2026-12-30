#!/usr/bin/env python3
"""
Compares the supported app versions with the ones on the Play Store.

Prints the result. With --update-issues, it also keeps one GitHub issue open per outdated app
and closes it once a release supports that version. An issue closed by hand stays closed until
the Play Store has a newer version.

Fails if a version cannot be read, as that would otherwise look like there is no update.

python3 check_app_updates.py [--update-issues] [patches-list.json]
"""

import argparse
import json
import re
import subprocess
import sys
import urllib.request
from pathlib import Path

# Apps that stay on an old version on purpose, by package name.
IGNORED = {
    "com.halfbrick.fruitninja": "the patches are for the old Classic version",
}

LABEL = "app-update"
STORE_URL = "https://play.google.com/store/apps/details?id={}&hl=en&gl=US"
# The version is followed by the target SDK and the minimum SDK.
STORE_VERSION = re.compile(r'\[\[\["([^"]+)"\]\],\[\[\[\d+\]\],\[\[\[\d+,"')
# Names the app and version of an issue, invisible on GitHub.
MARKER = re.compile(r"<!-- app-update: (?P<package>\S+) (?P<version>.+?) -->")


def parse_store_version(page):
    versions = set(STORE_VERSION.findall(page))
    if len(versions) != 1:
        raise ValueError(f"expected one version on the Play Store page, found {len(versions)}")
    version = versions.pop()
    if not numbers(version):
        raise ValueError(f"the Play Store names no version number: {version}")
    return version


def numbers(version):
    return [int(number) for number in re.findall(r"\d+", version)]


def is_newer(version, than):
    """Whether a version is newer. One that differs only in its text, such as "(G)", counts too."""
    if numbers(version) == numbers(than):
        return version != than
    return numbers(version) > numbers(than)


def supported_apps(patches):
    """The name and newest supported version of each app, by package name."""
    apps = {}
    for patch in patches:
        for app in patch["compatiblePackages"] or []:
            for target in app["targets"]:
                known = apps.get(app["packageName"])
                if not known or is_newer(target["version"], known[1]):
                    apps[app["packageName"]] = (app["name"], target["version"])
    return apps


def plan_issues(apps, store_versions, issues):
    """The versions to open issues for, the issues to move to a newer version and the ones to close."""
    create, update, close = {}, {}, []
    tracked = {}
    for issue in issues:
        marker = MARKER.search(issue["body"])
        if marker:
            tracked.setdefault(marker["package"], []).append((issue, marker["version"]))

    for package, (_, supported) in apps.items():
        known = tracked.get(package, [])
        still_open = []
        for issue, version in known:
            if issue["state"] != "OPEN":
                continue
            if is_newer(version, supported):
                still_open.append(issue["number"])
            else:
                close.append(issue["number"])

        store = store_versions.get(package)
        if not store or not is_newer(store, supported):
            continue
        # The Play Store can briefly show the previous version again during a staged rollout.
        if any(not is_newer(store, version) for _, version in known):
            continue
        if still_open:
            update[still_open[0]] = (package, store)
        else:
            create[package] = store
    return create, update, close


def fetch_store_version(package):
    request = urllib.request.Request(STORE_URL.format(package), headers={"User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(request, timeout=30) as response:
        return parse_store_version(response.read().decode("utf-8"))


def gh(*args):
    return subprocess.run(["gh", *args], check=True, stdout=subprocess.PIPE, text=True).stdout


def issue_text(package, name, supported, version):
    title = f"{name}: {version} available"
    body = (
        f"The Play Store has {name} {version}. The patches support {supported}.\n\n"
        f"{STORE_URL.format(package)}\n\n"
        "This issue closes itself after a release supports this version. "
        "Close it by hand to skip the version.\n\n"
        f"<!-- app-update: {package} {version} -->"
    )
    return ["--title", title, "--body", body]


def update_issues(apps, store_versions):
    gh("label", "create", LABEL, "--force", "--color", "0e8a16", "--description", "A new app version is available")
    # Only maintainers and workflows can set labels, so nobody else can add an issue to this list.
    fields = "number,state,body"
    issues = json.loads(gh("issue", "list", "--label", LABEL, "--state", "all", "--limit", "1000", "--json", fields))

    create, update, close = plan_issues(apps, store_versions, issues)
    for package, version in create.items():
        print(gh("issue", "create", "--label", LABEL, *issue_text(package, *apps[package], version)).strip())
    for number, (package, version) in update.items():
        print(gh("issue", "edit", str(number), *issue_text(package, *apps[package], version)).strip())
    for number in close:
        gh("issue", "close", str(number), "--comment", "The latest release supports this version.")
        print(f"Closed issue {number}")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--update-issues", action="store_true")
    parser.add_argument("path", nargs="?", type=Path, default=Path("patches-list.json"))
    args = parser.parse_args()

    apps = supported_apps(json.loads(args.path.read_text(encoding="utf-8"))["patches"])
    store_versions, failed = {}, False
    for package, (name, supported) in apps.items():
        if package in IGNORED:
            print(f"{name}: ignored, {IGNORED[package]}")
            continue
        try:
            store = store_versions[package] = fetch_store_version(package)
        except (OSError, ValueError) as error:
            print(f"::error::{name}: {error}")
            failed = True
            continue
        if is_newer(store, supported):
            print(f"{name}: {store} available, {supported} supported")
        elif store == supported:
            print(f"{name}: {supported} is current")
        else:
            print(f"{name}: {supported} supported, the Play Store still has {store}")

    if args.update_issues:
        update_issues(apps, store_versions)
    if failed:
        sys.exit(1)


if __name__ == "__main__":
    main()
