#!/usr/bin/env python3
"""Fail when a unit test fails that tools/unit-test-baseline.txt does not already list.

tools/build-extension.sh runs the extension module's whole testDebugUnitTest task, so every test
in it runs on every build, including one nobody remembered to add to a filter. The module has
tests that already fail on a clean tree, and a gate that is red on arrival gets bypassed, so those
are listed by name in the baseline and counted as expected. Anything else is an error.

The baseline may only ever shrink: an entry whose test passes is reported so it can be removed,
and an entry for a test that no longer exists is reported the same way.

Usage: check-unit-test-results.py --results <test-results dir> --baseline <file>
"""
import argparse
import sys
import xml.etree.ElementTree as ET
from pathlib import Path


def read_baseline(path: Path) -> tuple[dict[str, str], list[str]]:
    """`fully.qualified.Class#method` per line, optionally followed by `# reason`, or blank/`#`."""
    entries: dict[str, str] = {}
    problems: list[str] = []
    if not path.is_file():
        return entries, [f"{path} is missing"]
    for number, raw in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
        line = raw.strip()
        if not line or line.startswith("#"):
            continue
        name, _, reason = line.partition("  #")
        name = name.strip()
        if "#" not in name:
            problems.append(f"{path}:{number}: expected Class#method, found {name!r}")
            continue
        entries[name] = reason.strip()
    return entries, problems


def read_results(directory: Path) -> tuple[int, dict[str, str]]:
    """Total tests and every failing `Class#method` with the first line of its message."""
    if not directory.is_dir():
        return 0, {}
    total = 0
    failures: dict[str, str] = {}
    for report in sorted(directory.glob("*.xml")):
        root = ET.parse(report).getroot()
        for case in root.iter("testcase"):
            total += 1
            name = f"{case.get('classname')}#{case.get('name')}"
            for tag in ("failure", "error"):
                found = case.find(tag)
                if found is None:
                    continue
                message = (found.get("message") or found.get("type") or tag).strip()
                failures.setdefault(name, message.splitlines()[0][:200])
    return total, failures


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--results", required=True, type=Path)
    parser.add_argument("--baseline", required=True, type=Path)
    options = parser.parse_args()

    total, failures = read_results(options.results)
    baseline, problems = read_baseline(options.baseline)
    if not total:
        print(f"error: no unit test results in {options.results}", file=sys.stderr)
        print("error: the test task did not get as far as running tests", file=sys.stderr)
        return 1

    unexpected = sorted(set(failures) - set(baseline))
    stale = sorted(set(baseline) - set(failures))

    for name in unexpected:
        print(f"error: unit test failed: {name}", file=sys.stderr)
        print(f"error:   {failures[name]}", file=sys.stderr)
    for name in stale:
        print(f"warning: no longer failing, remove it from the baseline: {name}")
    for problem in problems:
        print(f"error: {problem}", file=sys.stderr)

    if unexpected or problems:
        print(
            f"error: {total} unit tests ran, {len(failures)} failed, {len(unexpected)} of them "
            f"not in {options.baseline.name}",
            file=sys.stderr,
        )
        return 1

    known = "" if not failures else f", {len(failures)} known failure(s) expected"
    print(f"ok: {total} unit tests ran{known}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
