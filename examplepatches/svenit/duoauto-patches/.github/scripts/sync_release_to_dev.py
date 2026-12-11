#!/usr/bin/env python3
"""Merge a stable release into the checked-out dev branch."""

import json
import re
import subprocess
import sys
from pathlib import Path
from tempfile import TemporaryDirectory


SNAPSHOTS = ("PATCHES.md", "patches-bundle.json", "patches-list.json")
README_INDEX = re.compile(r"<!-- PATCHES_START -->.*?<!-- PATCHES_END -->", re.S)
GRADLE_VERSION = re.compile(r"^version[ \t]*=.*$", re.M)
RELEASE_HEADING = re.compile(r"^## \[?(\d+\.\d+\.\d+(?:-dev\.\d+)?)\b", re.M)


def git(*args, check=True):
    return subprocess.run(["git", *args], check=check, stdout=subprocess.PIPE)


def read(ref, path):
    return git("show", f"{ref}:{path}").stdout.decode("utf-8")


def version_key(version):
    stable, _, prerelease = version.partition("-dev.")
    return (*map(int, stable.split(".")), not prerelease, int(prerelease or 0))


def changelog_entries(text):
    headings = list(RELEASE_HEADING.finditer(text))
    if not headings:
        raise ValueError("Expected release headings in CHANGELOG.md")
    entries = {}
    for index, heading in enumerate(headings):
        end = headings[index + 1].start() if index + 1 < len(headings) else len(text)
        entries.setdefault(heading[1], text[heading.start():end].rstrip())
    return text[:headings[0].start()], entries


def merge_changelog(stable_ref):
    _, dev = changelog_entries(read("HEAD", "CHANGELOG.md"))
    header, stable = changelog_entries(read(stable_ref, "CHANGELOG.md"))
    entries = {**dev, **stable}
    ordered = sorted(entries, key=version_key, reverse=True)
    return header + "\n\n".join(entries[version] for version in ordered) + "\n"


def merge_generated_section(path, pattern, snapshot_ref, stable_ref):
    snapshot = generated_section(pattern, read(snapshot_ref, path), path)[0]
    with TemporaryDirectory() as directory:
        files = []
        for name, ref in (("dev", "HEAD"), ("base", ":1"), ("main", stable_ref)):
            source = read(ref, path)
            normalized = replace_section(pattern, source, snapshot, path)
            file = Path(directory, name)
            file.write_bytes(normalized.encode("utf-8"))
            files.append(str(file))
        merged = git("merge-file", "-p", *files, check=False)
        if merged.returncode:
            raise SystemExit(f"Resolve the handwritten changes in {path} before syncing dev.")
        return merged.stdout.decode("utf-8")


def generated_section(pattern, text, path):
    matches = list(pattern.finditer(text))
    if len(matches) != 1:
        raise SystemExit(f"Expected one generated section in {path}")
    return matches[0]


def replace_section(pattern, text, snapshot, path):
    match = generated_section(pattern, text, path)
    return text[:match.start()] + snapshot + text[match.end():]


def save(path, text):
    Path(path).write_bytes(text.encode("utf-8"))
    git("add", "--", path)


def sync(stable_ref):
    if git("merge-base", "--is-ancestor", stable_ref, "HEAD", check=False).returncode == 0:
        print("dev already contains the stable release.")
        return

    merge = git("merge", "--no-ff", "--no-commit", stable_ref, check=False)
    print(merge.stdout.decode("utf-8"), end="")
    if git("rev-parse", "--verify", "-q", "MERGE_HEAD", check=False).returncode != 0:
        raise SystemExit("Could not start the release merge.")

    conflicts = git("diff", "--name-only", "--diff-filter=U", "-z").stdout.split(b"\0")[:-1]
    conflicts = [path.decode("utf-8") for path in conflicts]
    generated = {"README.md": README_INDEX, "gradle.properties": GRADLE_VERSION}
    known = {"CHANGELOG.md", *SNAPSHOTS, *generated}
    unresolved = [path for path in conflicts if path not in known]
    if unresolved:
        raise SystemExit("Resolve these conflicts before syncing dev: " + ", ".join(unresolved))

    def snapshot_version(ref):
        return version_key(json.loads(read(ref, "patches-bundle.json"))["version"])

    snapshot_ref = max((stable_ref, "HEAD"), key=snapshot_version)
    save("CHANGELOG.md", merge_changelog(stable_ref))
    for path in SNAPSHOTS:
        save(path, read(snapshot_ref, path))
    for path, pattern in generated.items():
        if path in conflicts:
            text = merge_generated_section(path, pattern, snapshot_ref, stable_ref)
        else:
            snapshot = generated_section(pattern, read(snapshot_ref, path), path)[0]
            text = replace_section(pattern, Path(path).read_text(encoding="utf-8"), snapshot, path)
        save(path, text)

    message = "chore(release): sync main into dev"
    print(git("commit", "-m", message).stdout.decode("utf-8"), end="")


if __name__ == "__main__":
    sync(sys.argv[1])
