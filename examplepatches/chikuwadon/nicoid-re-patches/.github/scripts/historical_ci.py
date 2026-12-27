#!/usr/bin/env python3
"""Select historical replay. Unknown or unverified inputs always replay.

Only the dev push route may reuse an earlier successful historical check.
No private artifact, cache marker or user-controlled commit message is trusted.
"""
from datetime import datetime, timedelta, timezone
import json
import os
from pathlib import Path
import re
import subprocess

PRIVATE = re.compile(r"porting/revisions/v2\.6\.4-dev\.([3-9]|[1-9][0-9]+)/.+")
VERSION = re.compile(rb"(?m)^version\s*=\s*2\.6\.4-dev\.(?:[3-9]|[1-9][0-9]+)[ \t]*$")
SHA = re.compile(r"[a-f0-9]{40}")
# These documents are not inputs of either historical replay recipe.
DOCS = {"AGENTS.md", "porting/quality-audit/diagnostics.md"}
REPLAY_STEPS = {
    "verify-v243-candidate": "Reproduce and verify the approved development artifact",
}
# A proof is the complete successful replay from one workflow attempt, not
# merely a green aggregate (which can also mean a verified prior proof).
HISTORICAL_LANES = {
    "Historical replay (early)": (
        "Build and verify v2.5.1-dev.3 MPP",
        "Build and verify v2.5.4-dev.2 MPP",
    ),
    "Historical replay (baseline)": (
        "Reproduce historical development baseline",
    ),
    "Historical replay (runtime)": (
        "Prepare verified runtime replay inputs",
        "Verify development runtime and regression models",
        "Build v2.4.7 candidate without publishing",
        "Build stable-version recovery candidate without publishing",
    ),
}
MAX_PROOF_AGE = timedelta(days=7)


def successful_job(jobs, name, steps):
    matches = [j for j in jobs if j["name"] == name]
    if len(matches) != 1 or matches[0]["conclusion"] != "success":
        return False
    for step in steps:
        outcomes = [s["conclusion"] for s in matches[0]["steps"] if s["name"] == step]
        if outcomes != ["success"]:
            return False
    return True


def full_replay(jobs, job):
    if job == "dev-mpp":
        return (successful_job(jobs, job, ("Require all historical replay lanes or verified previous proof",))
                and successful_job(jobs, "Select historical MPP replay", (
                    "Select historical replay from verified input scope", "Verify performance report parsing"))
                and all(successful_job(jobs, name, steps) for name, steps in HISTORICAL_LANES.items()))
    return job in REPLAY_STEPS and successful_job(jobs, job, (REPLAY_STEPS[job],))



def git(*args):
    return subprocess.check_output(["git", *args], stderr=subprocess.DEVNULL)


def equivalent(base, head):
    """Only isolated new private revisions, version and non-input docs may differ."""
    rows = git("diff", "--no-renames", "--name-status", "-z", base, head).decode().split("\0")
    rows.pop()
    if len(rows) % 2:
        return False
    for status, path in zip(rows[::2], rows[1::2]):
        match = PRIVATE.fullmatch(path)
        if status == "A" and match:
            # Never treat additions to an existing revision as isolated.
            directory = path.split("/", 3)[:3]
            if git("ls-tree", base, "--", "/".join(directory)).strip():
                return False
        elif status == "M" and path in DOCS:
            # Do not generalize this to every Markdown file.
            continue
        elif status == "M" and path == "gradle.properties":
            old, new = (git("show", f"{ref}:{path}") for ref in (base, head))
            if not VERSION.search(old) or not VERSION.search(new):
                return False
            if VERSION.sub(b"version = PRIVATE", old) != VERSION.sub(b"version = PRIVATE", new):
                return False
        else:
            return False
    return True


def api(path):
    return json.loads(subprocess.check_output(["gh", "api", path], timeout=20))


def choose(job):
    head = os.environ.get("GITHUB_SHA", "")
    repo = os.environ.get("GITHUB_REPOSITORY", "")
    if (os.environ.get("GITHUB_EVENT_NAME") != "push" or
            os.environ.get("GITHUB_REF") != "refs/heads/dev" or not SHA.fullmatch(head)):
        return None
    if job != "dev-mpp" and job not in REPLAY_STEPS:
        return None
    try:
        runs = api(f"repos/{repo}/actions/workflows/private-build.yml/runs?branch=dev&event=push&status=success&per_page=5")
        for run in runs["workflow_runs"]:
            base = run["head_sha"]
            if not SHA.fullmatch(base) or base == head or run["head_repository"]["full_name"] != repo:
                continue
            jobs = api(f"repos/{repo}/actions/runs/{run['id']}/attempts/{run['run_attempt']}/jobs?per_page=100")
            created = datetime.fromisoformat(run["created_at"].replace("Z", "+00:00"))
            age = datetime.now(timezone.utc) - created
            if not timedelta(0) <= age <= MAX_PROOF_AGE:
                continue
            # Reuse a real full replay, never a chain of skipped replays.
            if not full_replay(jobs["jobs"], job):
                continue
            subprocess.run(["git", "fetch", "--no-tags", "--depth=1", "origin", base],
                           check=True, timeout=30, stdout=subprocess.DEVNULL)
            if equivalent(base, head):
                return base, run["id"]
        return None
    except (OSError, ValueError, KeyError, TypeError, subprocess.SubprocessError):
        return None


if __name__ == "__main__":
    import sys
    proof = choose(sys.argv[1])
    if proof:
        message = f"Historical replay not required: isolated inputs unchanged from {proof[0]}, successful run {proof[1]}."
    else:
        message = "Historical replay required: manual run, changed/unknown inputs, or no verified prior run."
    print(message)
    with open(os.environ["GITHUB_OUTPUT"], "a") as f:
        print(f"replay={'false' if proof else 'true'}", file=f)
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a") as f:
        print(message, file=f)
