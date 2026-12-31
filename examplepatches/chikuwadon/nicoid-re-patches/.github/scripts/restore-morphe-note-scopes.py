#!/usr/bin/env python3
"""Restore only the app-scope markup of 13 already published release bodies."""
import argparse
import json
import re
import subprocess
from pathlib import Path

REPO = "chikuwadon/nicoid-re-patches"
ROOT = Path(__file__).resolve().parents[2]
# Frozen interval. Do not extend this one-time repair to future releases.
TAGS = {**{f"v2.5.{n}": count for n, count in enumerate((16, 14, 4, 3), 3)},
        **{f"v2.6.{n}": count for n, count in enumerate((59, 41, 49, 33, 46, 50, 2, 26))},
        "v2.7.0": 37}
PREFIX = re.compile(r"^([*+-] )nicoid:(?= )", re.M)


def api(path, *, body=None):
    args = ["gh", "api", f"repos/{REPO}/{path}"]
    if body is not None:
        args += ["--method", "PATCH", "--input", "-"]
    out = subprocess.run(args, input=None if body is None else json.dumps({"body": body}),
                         text=True, stdout=subprocess.PIPE, check=True)
    return json.loads(out.stdout)


def identity(rel):
    fields = ("id", "tag_name", "target_commitish", "name", "draft", "prerelease",
              "created_at", "published_at")
    return (tuple(rel[k] for k in fields),
            sorted((a["id"], a["name"], a["size"], a["digest"]) for a in rel["assets"]))


def repair(*, apply=False):
    log = (ROOT / "CHANGELOG.md").read_text(encoding="utf-8")
    plan = []
    for tag, count in TAGS.items():
        original = (ROOT / ".github/release-notes" / (tag + ".md")).read_bytes().decode("utf-8")
        formatted, changes = PREFIX.subn(r"\1**nicoid:**", original)
        # Oldest two frozen source notes have no date; never rewrite their title.
        section = re.search(r"(?ms)^## " + re.escape(tag) + r" \([^\n]+\)\n(.*?)(?=^## v|\Z)", log)
        if (changes != count or not section or
                section[1].rstrip("\n") != formatted.split("\n", 1)[1].rstrip("\n")):
            raise ValueError(f"{tag}: approved note and displayed changelog do not match")
        rel = api("releases/tags/" + tag)
        if rel["tag_name"] != tag or rel["draft"] or rel["prerelease"] or not rel["assets"]:
            raise ValueError(f"{tag}: not a published stable release with assets")
        if rel["body"] not in (original, formatted):
            raise ValueError(f"{tag}: release body differs from the approved text; nothing overwritten")
        ref = api("git/ref/tags/" + tag)["object"]
        plan.append((tag, rel, ref, formatted))
    pending = sum(rel["body"] != body for _, rel, _, body in plan)
    print(f"Checked {len(plan)} releases / {sum(TAGS.values())} entries; {pending} bodies need formatting", flush=True)
    if not apply:
        return
    for tag, previous, ref, body in plan:
        path = f"releases/{previous['id']}"
        current = api(path)
        if (identity(current) != identity(previous) or current["body"] != previous["body"]
                or api("git/ref/tags/" + tag)["object"] != ref):
            raise ValueError(f"{tag}: release changed since preflight; stopping")
        if current["body"] != body:
            api(path, body=body)
        verified = api(path)
        if (verified["body"] != body or identity(verified) != identity(previous)
                or api("git/ref/tags/" + tag)["object"] != ref):
            raise ValueError(f"{tag}: body, release metadata, assets or tag failed verification")
        print(f"{tag}: verified", flush=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apply", action="store_true", help="Apply only after all releases pass preflight")
    repair(apply=parser.parse_args().apply)
