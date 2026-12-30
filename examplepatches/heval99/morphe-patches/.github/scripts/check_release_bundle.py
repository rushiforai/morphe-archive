"""Check that a release bundle holds exactly what the tested bundle holds.

The Test step of release.yml tests patches-<current version>.mpp. semantic-release picks the next version only
later, and the version is written into the bundle, so the release has to package its own patches-<next>.mpp. This
check takes the place of running the same tests again on it: every entry must be byte-identical to the tested
bundle, except META-INF/MANIFEST.MF, where only the values of Version and Timestamp may differ.

    check_release_bundle.py --tested TESTED.mpp --libs patches/build/libs --version 4.0.0-dev.7

Exit 0: same contents. Exit 1: the bundles differ, or one is missing or unreadable; the release must stop.
"""

import argparse
import hashlib
import re
import sys
import zipfile
from pathlib import Path

MANIFEST = "META-INF/MANIFEST.MF"
# What the build itself changes: the version, and the build time the Morphe Gradle plugin writes.
MAY_DIFFER = {"Version", "Timestamp"}


def parse_manifest(data):
    """[(name, value)] of a jar manifest in file order, with the 72-byte continuation lines joined."""
    lines = data.decode("utf-8").replace("\r\n", "\n").replace("\n ", "").split("\n")
    return [tuple(line.split(": ", 1)) if ": " in line else (line, None) for line in lines]


def read_bundle(path):
    """({entry: sha256}, manifest bytes). Raises ValueError on a missing manifest or a name that occurs twice."""
    with zipfile.ZipFile(path) as bundle:
        names = bundle.namelist()
        if len(names) != len(set(names)):
            raise ValueError(f"{path} has duplicate entries")
        if MANIFEST not in names:
            raise ValueError(f"{path} has no {MANIFEST}")
        # read() also checks the CRC of every entry.
        entries = {name: hashlib.sha256(bundle.read(name)).hexdigest() for name in names}
        return entries, bundle.read(MANIFEST)


def compare(tested, release, version):
    """The reasons why `release` is not the tested bundle under `version`; empty when it is."""
    tested_entries, tested_manifest = read_bundle(tested)
    entries, manifest = read_bundle(release)
    problems = []
    for name in sorted(tested_entries.keys() | entries.keys()):
        if name not in entries:
            problems.append(f"missing from the release bundle: {name}")
        elif name not in tested_entries:
            problems.append(f"not in the tested bundle: {name}")
        elif name != MANIFEST and entries[name] != tested_entries[name]:
            problems.append(f"different contents: {name}")

    old, new = parse_manifest(tested_manifest), parse_manifest(manifest)
    if [name for name, _ in old] != [name for name, _ in new]:
        problems.append("the manifests do not have the same attributes")
    else:
        problems += [f"different manifest value: {name}" for (name, before), (_, after) in zip(old, new)
                     if before != after and name not in MAY_DIFFER]
    values = dict(new)
    if values.get("Version") != version:
        problems.append(f"manifest Version is {values.get('Version')}, expected {version}")
    if not re.fullmatch(r"\d+", values.get("Timestamp") or ""):
        problems.append(f"manifest Timestamp is not a number: {values.get('Timestamp')}")
    return problems


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    parser.add_argument("--tested", required=True, help="the bundle the Test step tested")
    parser.add_argument("--libs", required=True, help="folder with patches-<version>.mpp")
    parser.add_argument("--version", required=True, help="the version being released")
    args = parser.parse_args(argv)
    release = Path(args.libs) / f"patches-{args.version}.mpp"
    try:
        problems = compare(args.tested, release, args.version)
        digests = [hashlib.sha256(Path(path).read_bytes()).hexdigest() for path in (args.tested, release)]
    except (OSError, ValueError, zipfile.BadZipFile) as error:
        problems, digests = [f"cannot compare: {error}"], None
    if problems:
        for problem in problems[:20]:
            print(f"::error::{problem}", file=sys.stderr)
        print(f"{release.name} is not the tested bundle ({len(problems)} problems); not releasing it.",
              file=sys.stderr)
        return 1
    print(f"{release.name} (sha256 {digests[1]}) holds exactly what was tested (sha256 {digests[0]}); "
          "only the manifest's Version and Timestamp may differ.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
