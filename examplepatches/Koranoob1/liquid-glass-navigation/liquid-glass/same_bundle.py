#!/usr/bin/env python3
"""Tell whether a build would publish the same bundle as the current manifest.

A bundle is the same when the official upstream commit is the same and every file
under liquid-glass/ that can change the bundle has the same Git blob in both
source commits. Markdown documents and the release tooling that never ends up in
the bundle (release notes, this check) are ignored. Workflow-only or documentation-only
changes then compile as a check but publish no new release.

Exit status: 0 = same bundle (skip publishing), 1 = different or unknown (publish).
"""
import argparse
import json
import re
import subprocess
import sys


def run(*args):
    return subprocess.run(["git", *args], check=True, capture_output=True, text=True).stdout


NOT_IN_BUNDLE = {"liquid-glass/release_notes.py", "liquid-glass/same_bundle.py"}


def bundle_files(commit):
    out = {}
    for line in run("ls-tree", "-r", commit, "--", "liquid-glass").splitlines():
        meta, path = line.split("\t", 1)
        if not path.endswith(".md") and path not in NOT_IN_BUNDLE:
            out[path] = meta.split()[2]
    return out


def previous_source(manifest):
    source = manifest.get("source_commit", "")
    if re.fullmatch(r"[0-9a-f]{40}", source):
        return source
    # Manifests before source_commit existed name the source in the build line.
    found = re.findall(r"build from ([0-9a-f]{40})", manifest.get("description", ""))
    return found[-1] if found else None


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--manifest", required=True)
    parser.add_argument("--upstream-commit", required=True)
    parser.add_argument("--source", required=True)
    args = parser.parse_args()
    try:
        with open(args.manifest, encoding="utf-8") as handle:
            manifest = json.load(handle)
    except (OSError, ValueError):
        print("No readable manifest; publish.")
        return 1
    if manifest.get("upstream_commit") != args.upstream_commit:
        print("Official upstream commit changed; publish.")
        return 1
    previous = previous_source(manifest)
    if previous is None:
        print("Previous source commit unknown; publish.")
        return 1
    try:
        subprocess.run(["git", "cat-file", "-e", previous + "^{commit}"], check=True, capture_output=True)
    except subprocess.CalledProcessError:
        try:
            run("fetch", "--quiet", "--depth=1", "origin", previous)
        except subprocess.CalledProcessError:
            print("Previous source commit not reachable; publish.")
            return 1
    old, new = bundle_files(previous), bundle_files(args.source)
    if old != new:
        changed = sorted(p for p in set(old) | set(new) if old.get(p) != new.get(p))
        print("Bundle sources changed: " + ", ".join(changed))
        return 1
    print(f"Same official upstream and bundle sources as {previous[:7]}; skip publishing.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
