#!/usr/bin/env python3
"""Resolve a fork-on-store conflict when the fork wraps a call the store app does not have.

The store file is older than the fork. A conflict is often the fork calling a function that
upstream added after this store release (so the function is not in the app) and renaming the
result. Keep the store's call, under the fork's name, so the fork's later lines still compile.
A wrapper that does exist in this checkout is kept. Anything else is left for a person.
"""

import re
import subprocess
import sys

CONFLICT = re.compile(r"<<<<<<< ours\n(.*?)=======\n(.*?)>>>>>>> theirs\n", re.S)
BINDING = re.compile(r"(\s*)const (\w+) = (\w+)\(")
# One object property. The fork side is kept when the name it passes is declared
# in this checkout (the folder list passes listedThreads, which the store file
# does not have). Otherwise the store's property is kept.
PROPERTY = re.compile(r"(\s*)(?:(\w+):\s*(\w+)|(\w+)),\s*\n?\Z")


def defined(name: str) -> bool:
    pattern = (
        rf"(^|\s)(export\s+)?(async\s+)?function {name}\b"
        rf"|(^|\s)(export\s+)?const {name}\b"
    )
    found = subprocess.run(
        ["git", "grep", "-q", "-E", pattern, "--", "apps", "packages"],
        check=False,
    )
    return found.returncode == 0


def resolve_hunk(ours: str, theirs: str) -> str | None:
    theirs_binding = BINDING.match(theirs)
    ours_binding = BINDING.match(ours)
    if not theirs_binding or not ours_binding:
        return resolve_property(ours, theirs)
    wrapper = theirs_binding.group(3)
    if defined(wrapper):
        return theirs
    indent, name, _store_name = ours_binding.group(1), theirs_binding.group(2), ours_binding.group(2)
    return f"{indent}const {name} ={ours.split('=', 1)[1]}"


def resolve_property(ours: str, theirs: str) -> str | None:
    theirs_prop = PROPERTY.fullmatch(theirs)
    ours_prop = PROPERTY.fullmatch(ours)
    if theirs_prop is None or ours_prop is None:
        return None
    name = theirs_prop.group(3) or theirs_prop.group(4)
    if name is not None and defined(name):
        return theirs
    return ours


def resolve_file(path: str) -> bool:
    text = open(path).read()
    failed = False

    def replace(match: re.Match[str]) -> str:
        nonlocal failed
        resolved = resolve_hunk(match.group(1), match.group(2))
        if resolved is None:
            failed = True
            return match.group(0)
        return resolved

    updated = CONFLICT.sub(replace, text)
    if failed or "<<<<<<<" in updated:
        return False
    with open(path, "w") as fh:
        fh.write(updated)
    subprocess.run(["git", "add", "--", path], check=True)
    return True


def main() -> None:
    listed = subprocess.run(
        ["git", "diff", "--name-only", "--diff-filter=U"],
        check=True,
        capture_output=True,
        text=True,
    )
    paths = [line for line in listed.stdout.splitlines() if line]
    if not paths:
        return
    stuck = [path for path in paths if not resolve_file(path)]
    if stuck:
        print("Could not resolve:", ", ".join(stuck), file=sys.stderr)
        sys.exit(1)


if __name__ == "__main__":
    main()
