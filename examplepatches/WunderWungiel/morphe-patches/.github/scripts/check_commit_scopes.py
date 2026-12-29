#!/usr/bin/env python3
"""
Checks that the commits since the last release name their apps like Morphe Manager does.

Manager shows an update for an app only if the changelog has an entry with the app's name.
A commit that names an unknown app stops the release. A commit without an app only warns,
as that can be intended for changes that do not concern one app.

python3 check_commit_scopes.py [patches-list.json]

Generate patches-list.json first, or apps added since the last release are unknown.
"""

import json
import re
import subprocess
import sys
from pathlib import Path

# The commit types that .releaserc lists in the release notes.
COMMIT = re.compile(r"(?:feat|fix|bump|perf)(?:\((?P<scope>.*?)\))?!?: ")


def compact(text):
    """Letters and digits only, lowercased, which is how Manager compares names."""
    return "".join(filter(str.isalnum, text)).lower()


def names_app(scope, app_names):
    """Whether Manager recognizes every app in a scope such as `App`, `App - Patch` or `App, App`.

    Manager takes everything after the first " - " as the patch, so an app with " - " in its
    name is only recognized without a patch. Manager also accepts parts of the package name,
    which the commit guidelines do not.
    """
    known = {compact(name) for name in app_names}
    apps = scope.split(" - ")[0]
    if compact(scope) in known or compact(apps) in known:
        return True
    return all(compact(app) in known for app in re.split("[/&,]", apps))


def check(subjects, app_names):
    """The commit subjects that name an unknown app, and the ones that name no app."""
    unknown, unscoped = [], []
    for subject in subjects:
        commit = COMMIT.match(subject)
        if not commit:
            continue
        if not commit["scope"]:
            unscoped.append(subject)
        elif not names_app(commit["scope"], app_names):
            unknown.append(subject)
    return unknown, unscoped


def git(*args):
    return subprocess.run(["git", *args], check=True, capture_output=True, text=True).stdout.strip()


def main():
    path = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("patches-list.json")
    patches = json.loads(path.read_text(encoding="utf-8"))["patches"]
    app_names = sorted({app["name"] for patch in patches for app in patch["compatiblePackages"] or []})
    last_release = git("describe", "--tags", "--abbrev=0", "--match", "v*")
    subjects = git("log", "--format=%s", f"{last_release}..HEAD").splitlines()

    unknown, unscoped = check(subjects, app_names)
    for subject in unscoped:
        print(f"::warning::Names no app, so Manager may show no update for it: {subject}")
    for subject in unknown:
        print(f"::error::Names an app that Manager does not know: {subject}")
    if unknown:
        print(f"Known apps: {', '.join(app_names)}")
        print("See 'Commit names' in docs/releases.md.")
        sys.exit(1)
    print(f"Checked {len(subjects)} commits since {last_release}")


if __name__ == "__main__":
    main()
