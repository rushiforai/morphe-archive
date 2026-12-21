#!/usr/bin/env python3
"""Open or update the pull request adding the newest Snapchat release to the supported versions.

python3 .github/scripts/bump_pr.py [--dry-run]

Adapted from .github/scripts/bump_prs.py in https://github.com/hxreborn/morphe-patches
(commit 910eb4e, GPL-3.0). Modified in December 2026: reads the version from APKMirror's feed
instead of a report, handles one app, and opens a ready pull request instead of a draft.
"""

import json
import os
import re
import subprocess
import sys
import tempfile
import urllib.request
from pathlib import Path

FEED_URL = "https://www.apkmirror.com/apk/snap-inc/snapchat/feed/"
COMPAT_PATH = "patches/src/main/kotlin/fr/josselinonduty/snapchat/Snapchat.kt"
BASE = "dev"
BRANCH = "bump/snapchat"
BOT_EMAIL = "41898282+github-actions[bot]@users.noreply.github.com"
BOT_IDENTITY = {"GIT_AUTHOR_NAME": "github-actions[bot]", "GIT_AUTHOR_EMAIL": BOT_EMAIL,
                "GIT_COMMITTER_NAME": "github-actions[bot]", "GIT_COMMITTER_EMAIL": BOT_EMAIL}


def gh(*args):
    return subprocess.run(["gh", *args], check=True, capture_output=True, text=True).stdout


def git(*args, **kwargs):
    return subprocess.run(["git", *args], check=True, capture_output=True, text=True, **kwargs).stdout


def version_key(version):
    return tuple(int(part) for part in version.split("."))


def latest_stable(feed):
    """Highest stable version in the feed, or None when it only lists pre-releases."""
    titles = re.findall(r"<title>Snapchat (\d+(?:\.\d+)+)( [^<]*?)? by ", feed)
    if not titles:
        raise ValueError("no Snapchat release in the feed, has its format changed?")
    return max((version for version, label in titles if not label), key=version_key, default=None)


def read_feed():
    request = urllib.request.Request(FEED_URL, headers={"User-Agent": "version-check/0.1"})
    with urllib.request.urlopen(request, timeout=30) as response:
        return response.read().decode("utf-8", "replace")


def add_target(source, version):
    """The source with `version` listed first, or None if it is not newer than every target."""
    match = re.search(r"^( *)targets = listOf\((?:([^\n]*)\),|\n([\s\S]*?)\n\1\),)$", source, re.MULTILINE)
    declared = re.findall(r'AppTarget\(version = "([^"]+)"', match.group(0)) if match else []
    if not declared:
        raise ValueError(f"no `targets = listOf(AppTarget(...))` in {COMPAT_PATH}")
    if version_key(version) <= max(map(version_key, declared)):
        return None
    indent, inline, lines = match.groups()
    entry_indent = indent + "    "
    if inline is not None:
        lines = f"{entry_indent}{inline.rstrip(', ')},"
    block = f'{indent}targets = listOf(\n{entry_indent}AppTarget(version = "{version}"),\n{lines}\n{indent}),'
    return source[:match.start()] + block + source[match.end():]


def pr_body(version):
    return f"""Snapchat `{version}` is out on [APKMirror]({FEED_URL.removesuffix("feed/")}).

The patches have **not** been run against it. Before merging:

- [ ] All patches apply
- [ ] Tested on a phone
- [ ] The Snapchat note in the README is still right
"""


def bump_commit(text, subject):
    blob = git("hash-object", "-w", "--stdin", input=text).strip()
    env = {**os.environ, **BOT_IDENTITY}
    with tempfile.TemporaryDirectory() as temp:
        index = {**env, "GIT_INDEX_FILE": str(Path(temp) / "index")}
        git("read-tree", f"origin/{BASE}", env=index)
        git("update-index", "--cacheinfo", f"100644,{blob},{COMPAT_PATH}", env=index)
        tree = git("write-tree", env=index).strip()
    return git("commit-tree", tree, "-p", f"origin/{BASE}", "-m", subject, env=env).strip()


def sync_pr(text, version):
    subject = f"bump(snapchat): add support for `{version}`"
    prs = json.loads(gh("pr", "list", "--head", BRANCH, "--state", "all",
                        "--json", "number,title,state,headRefOid"))
    open_pr = next((pr for pr in prs if pr["state"] == "OPEN"), None)
    if not open_pr and any(pr["title"] == subject for pr in prs):
        return "a pull request for it was already closed, left alone"

    branch_subject = None
    if git("ls-remote", "--heads", "origin", f"refs/heads/{BRANCH}").strip():
        git("fetch", "-q", "--depth=1", "origin", f"refs/heads/{BRANCH}")
        tip, author, branch_subject = git("log", "-1", "--format=%H%n%ae%n%s", "FETCH_HEAD").strip().split("\n", 2)
        merged = any(pr["state"] == "MERGED" and pr["headRefOid"] == tip for pr in prs)
        if author != BOT_EMAIL and not merged:
            return f"{BRANCH} has commits by {author}, left alone"

    push = branch_subject != subject
    if push:
        git("push", "-q", "--force", "origin", f"{bump_commit(text, subject)}:refs/heads/{BRANCH}")
    body = pr_body(version)
    if not open_pr:
        gh("pr", "create", "--base", BASE, "--head", BRANCH, "--title", subject, "--body", body)
        result = "pull request created"
    elif open_pr["title"] != subject:
        gh("pr", "edit", str(open_pr["number"]), "--title", subject, "--body", body)
        result = f"pull request #{open_pr['number']} updated"
    else:
        result = f"pull request #{open_pr['number']} unchanged"

    # Pushes made with the Actions token start no workflow by themselves.
    if push:
        gh("workflow", "run", "build_pull_request.yml", "--ref", BRANCH)
    return result


def main():
    version = latest_stable(read_feed())
    if not version:
        print("No stable release in the feed")
        return
    git("fetch", "-q", "--depth=1", "origin", f"+refs/heads/{BASE}:refs/remotes/origin/{BASE}")
    text = add_target(git("show", f"origin/{BASE}:{COMPAT_PATH}"), version)
    if not text:
        print(f"Latest stable release {version} is already covered")
    elif "--dry-run" in sys.argv[1:]:
        print(f"Would add {version}:\n{text}")
    else:
        print(f"{version}: {sync_pr(text, version)}")


if __name__ == "__main__":
    main()
