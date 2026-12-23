#!/usr/bin/env python3
"""Check the v1.4.1 catalog against the published 1.4.0 baseline, offline."""
import argparse
import copy
import json
from pathlib import Path

SNAPSHOT = {
    "Disable Rewards by default", "Disable bundled Opera Site Fixes",
    "Disable live scores by default", "Disable news feed by default",
    "Enable ad blocking on first use", "Hide VPN Pro banners",
    "Local appearance without daily check-ins", "Private usage and suggestion defaults",
    "Quiet promotional defaults", "Quiet suggestions and notification defaults",
}
PINS = {("com.opera.browser", "APK"): "105.1.5290.92006",
        ("com.opera.browser.beta", "APKM"): "105.1.5290.91889"}


def index(document):
    result = {}
    seen = set()
    for row in document["patches"]:
        name = row["name"]
        packages = row["compatiblePackages"]
        if not packages:
            raise ValueError(f"No packages for {name}")
        for package in packages:
            key = (name, package["packageName"], package["apkFileType"])
            if key in seen:
                raise ValueError(f"Duplicate patch for input {key}")
            seen.add(key)
        key = (name, tuple(sorted((p["packageName"], p["apkFileType"]) for p in packages)))
        result[key] = row
    return result


def expected(baseline):
    rows = copy.deepcopy(index(baseline))
    if baseline["version"] != "1.4.0" or len(rows) != 28:
        raise ValueError("Use the 28-entry v1.4.0 baseline")
    found = set()
    for (name, inputs), row in rows.items():
        if name not in SNAPSHOT:
            continue
        if set(inputs) != set(PINS) or row["default"] is not False:
            raise ValueError(f"Unexpected input or default for {name}")
        for package in row["compatiblePackages"]:
            version = PINS[package["packageName"], package["apkFileType"]]
            selected = [t for t in package["targets"] if t["version"] == version
                        and t["isExperimental"] is True]
            if len(selected) != 1:
                raise ValueError(f"Missing unique experimental pin for {name}")
            package["targets"] = selected
        found.add(name)
    if found != SNAPSHOT:
        raise ValueError(f"Missing snapshot patches {SNAPSHOT - found}")
    return rows


def check(baseline, candidate):
    before = expected(baseline)
    after = index(candidate)
    changes = [key for key in before.keys() | after.keys() if before.get(key) != after.get(key)]
    if changes:
        raise ValueError(f"Unexpected catalog differences: {sorted(changes)}")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("baseline", type=Path)
    parser.add_argument("candidate", type=Path)
    args = parser.parse_args()
    check(json.loads(args.baseline.read_bytes()), json.loads(args.candidate.read_bytes()))
    print("PASS 28 entries: 10 restricted to 105.1, 18 unchanged")
