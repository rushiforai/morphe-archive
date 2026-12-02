#!/usr/bin/env python3
"""Select one immutable successful main CI artifact for an exact release commit."""

import argparse
import json
import os
import re
import subprocess
from pathlib import Path
from urllib.parse import urlencode


WORKFLOW = "ci.yml"


def select_run(runs: list[dict], source_sha: str) -> dict:
    if not re.fullmatch(r"[0-9a-f]{40}", source_sha):
        raise ValueError("SOURCE_SHA must be a full commit SHA")
    candidates = [run for run in runs if
                  run.get("head_sha") == source_sha
                  and run.get("head_branch") == "main"
                  and run.get("event") == "push"
                  and run.get("status") == "completed"
                  and run.get("conclusion") == "success"]
    if len(candidates) != 1:
        raise ValueError(f"Expected exactly one successful main push CI for {source_sha}; found {len(candidates)}")
    return candidates[0]


def select_artifact(artifacts: list[dict], source_sha: str, run_id: int) -> dict:
    expected = f"patch-bundle-{source_sha}"
    candidates = [artifact for artifact in artifacts if
                  artifact.get("name") == expected and not artifact.get("expired", True)]
    if len(candidates) != 1:
        raise ValueError(f"Expected exactly one unexpired {expected} artifact; found {len(candidates)}")
    artifact = candidates[0]
    origin = artifact.get("workflow_run")
    if origin and (origin.get("id") != run_id or origin.get("head_sha") != source_sha):
        raise ValueError("Artifact origin does not match the selected source/run")
    if not isinstance(artifact.get("id"), int) or artifact["id"] <= 0:
        raise ValueError("Artifact has no immutable ID")
    return artifact


def api_pages(path: str) -> list[dict]:
    result = subprocess.run(["gh", "api", "--paginate", "--slurp", path],
                            text=True, capture_output=True, check=True)
    pages = json.loads(result.stdout)
    if not isinstance(pages, list):
        raise ValueError("Unexpected paginated GitHub API response")
    return pages


def select(repository: str, source_sha: str) -> tuple[dict, dict]:
    # Filtered run indexes can omit a fresh successful run. Paginate this
    # workflow's complete history and enforce all source constraints locally.
    pages = api_pages(f"repos/{repository}/actions/workflows/{WORKFLOW}/runs?per_page=100")
    run = select_run([run for page in pages for run in page.get("workflow_runs", [])], source_sha)
    query = urlencode({"name": f"patch-bundle-{source_sha}", "per_page": 100})
    pages = api_pages(f"repos/{repository}/actions/runs/{run['id']}/artifacts?{query}")
    artifact = select_artifact([item for page in pages for item in page.get("artifacts", [])], source_sha, run["id"])
    return run, artifact


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repository", required=True)
    parser.add_argument("--source-sha", required=True)
    args = parser.parse_args()
    if not re.fullmatch(r"[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+", args.repository):
        parser.error("Repository must be owner/name")
    run, artifact = select(args.repository, args.source_sha)
    output = f"run-id={run['id']}\nartifact-id={artifact['id']}\n"
    if target := os.environ.get("GITHUB_OUTPUT"):
        with Path(target).open("a", encoding="utf-8") as stream:
            stream.write(output)
    print(f"Using successful main CI run {run['id']}, immutable artifact {artifact['id']}, source {args.source_sha}; no rebuild")


if __name__ == "__main__":
    main()
