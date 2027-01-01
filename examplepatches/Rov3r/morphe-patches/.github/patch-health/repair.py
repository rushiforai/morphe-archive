"""Plan, constrain and publish source-only patch repair proposals."""
import json
import os
from pathlib import Path
import re
import subprocess
import sys

from report import FAILURES, gh, validate, VERSION

REPO = "Rov3r/morphe-patches"
PREFIX = "codex/patch-health/"
SOURCE = re.compile(r"extensions/vsco/src/main/java/com/rov3r/extension/vsco/[A-Za-z][A-Za-z0-9]*\.java")
SHA = re.compile(r"[a-f0-9]{40}")
MAX_BYTES = 32_768
MAX_FILES = 3
MAX_LINES = 100


def git(*args):
    return subprocess.run(["git", *args], capture_output=True, check=True,
                          timeout=60).stdout


def select(results):
    # Only declared supported versions with a confirmed repeated failure.
    return [item for item in validate(results)
            if item["supported"] and item["status"] in FAILURES]


def metadata(version, status, sha):
    if not VERSION.fullmatch(version) or status not in FAILURES or not SHA.fullmatch(sha):
        raise ValueError("Invalid repair metadata")
    return f"{PREFIX}vsco-{version}-{status}-{sha[:12]}"


def api(path, data=None):
    args = ("api", path) if data is None else ("api", "--method", "POST", path, "--input", "-")
    return json.loads(gh(*args, input_text=None if data is None else json.dumps(data)))


def pages(path):
    return [item for page in json.loads(gh("api", "--paginate", "--slurp", path))
            for item in page]


def available(sha):
    if api(f"repos/{REPO}/git/ref/heads/dev")["object"]["sha"] != sha:
        print("Repair skipped: dev differs from the tested revision.")
        return False
    if any(pr["head"]["ref"].startswith(PREFIX) and pr["head"]["repo"]
           and pr["head"]["repo"]["full_name"] == REPO
           for pr in pages(f"repos/{REPO}/pulls?state=open&per_page=100")):
        print("Repair skipped: an existing repair PR awaits review.")
        return False
    return True


def unused(branch):
    if pages(f"repos/{REPO}/pulls?state=all&head=Rov3r:{branch}&per_page=100"):
        print("Repair skipped: this failure at this revision already had a PR.")
        return False
    if any(ref["ref"] == f"refs/heads/{branch}"
           for ref in api(f"repos/{REPO}/git/matching-refs/heads/{branch}")):
        print("Repair skipped: proposal branch already exists; maintainer action may be needed.")
        return False
    return True


def eligible(branch, sha):
    return available(sha) and unused(branch)


def plan():
    records = select(os.environ["HEALTH_RESULTS"])
    sha = os.environ["GITHUB_SHA"]
    if not records or not SHA.fullmatch(sha) or not available(sha):
        return
    for item in records:
        version, status = item["version"], item["status"]
        if unused(metadata(version, status, sha)):
            with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as output:
                output.write(f"version={version}\nstatus={status}\n")
            return


def candidate_file(directory):
    entries = list(directory.iterdir())
    if len(entries) != 1 or not re.fullmatch(r"repair-candidate-[0-9]+\.patch", entries[0].name):
        raise ValueError("Unexpected artifact contents")
    return entries[0]


def apply_candidate(candidate, sha):
    """Apply untrusted patch data in a fresh checkout, never execute it here."""
    if not SHA.fullmatch(sha) or git("rev-parse", "HEAD").decode().strip() != sha:
        raise ValueError("Wrong candidate base")
    if git("status", "--porcelain", "--untracked-files=all"):
        raise ValueError("Candidate checkout must be clean")
    if not candidate.is_file() or candidate.is_symlink():
        raise ValueError("Missing or invalid patch file")
    if not 0 < candidate.stat().st_size <= MAX_BYTES:
        raise ValueError("Candidate patch size outside policy")
    raw = candidate.read_bytes()
    if b"\0" in raw or b"GIT binary patch" in raw:
        raise ValueError("Binary changes are not allowed")
    raw.decode("utf-8")
    git("apply", "--check", "--index", "--", str(candidate.resolve()))
    git("apply", "--index", "--", str(candidate.resolve()))

    return staged_files(sha)


def staged_files(sha):
    if not SHA.fullmatch(sha) or git("rev-parse", "HEAD").decode().strip() != sha:
        raise ValueError("Wrong candidate base")
    # The staged index, not model-supplied filenames or text, defines the delta.
    entries = git("diff", "--cached", "--no-renames", "--name-status", "-z").split(b"\0")[:-1]
    if not entries or len(entries) % 2 or len(entries) // 2 > MAX_FILES:
        raise ValueError("Invalid file count")
    files = {}
    for change, raw_path in zip(entries[::2], entries[1::2]):
        path = raw_path.decode("utf-8")
        if change != b"M" or not SOURCE.fullmatch(path):
            raise ValueError("Only existing VSCO runtime Java source may be modified")
        old = git("ls-tree", "HEAD", "--", path).split()
        new = git("ls-files", "--stage", "--", path).split()
        if old[:2] != [b"100644", b"blob"] or new[0] != b"100644":
            raise ValueError("File mode or type is not allowed")
        contents = git("show", f":{path}")
        if b"\0" in contents:
            raise ValueError("Non-text candidate")
        files[path] = contents.decode("utf-8")

    total = 0
    for line in git("diff", "--cached", "--numstat", "--no-renames").splitlines():
        added, removed, _ = line.split(b"\t", 2)
        total += int(added) + int(removed)
    if total > MAX_LINES:
        raise ValueError("Candidate exceeds change budget")
    git("diff", "--cached", "--check")
    return files


def publish(files, version, status, sha):
    branch = metadata(version, status, sha)
    run_id = os.environ["GITHUB_RUN_ID"]
    if not re.fullmatch(r"[0-9]+", run_id):
        raise ValueError("Invalid run ID")
    if not eligible(branch, sha):
        return

    # Git Data API creates new objects and a new ref only. Never update an
    # existing ref, run the candidate, or invoke Git hooks with a write token.
    base_tree = git("rev-parse", "HEAD^{tree}").decode().strip()
    tree = api(f"repos/{REPO}/git/trees", {
        "base_tree": base_tree,
        "tree": [{"path": path, "mode": "100644", "type": "blob", "content": content}
                 for path, content in sorted(files.items())],
    })["sha"]
    commit = api(f"repos/{REPO}/git/commits", {
        "message": f"fix(vsco): propose repair for {version} {status}",
        "tree": tree, "parents": [sha],
    })["sha"]
    # Recheck freshness just before publishing. A changed base must be retested.
    if not eligible(branch, sha):
        return
    api(f"repos/{REPO}/git/refs", {"ref": f"refs/heads/{branch}", "sha": commit})
    body = (
        f"Automated **draft proposal**, not a verified repair.\n\n"
        f"- VSCO {version}: {FAILURES[status]}\n"
        f"- Tested base: `{sha}`\n"
        f"- [Health and candidate build run](https://github.com/{REPO}/actions/runs/{run_id})\n"
        "- Candidate passed the source-diff policy and Android bundle build.\n"
        "- Private fixture application, install, launch and affected feature regression "
        "checks are **not run on the proposed code**. Reproduce with the authorized "
        "fixture in a reviewed local environment before approval.\n\n"
        "Review the actual diff against AGENTS.md. Do not merge merely because the "
        "build succeeded. This automation does not approve, merge or promote the PR."
    )
    pr = api(f"repos/{REPO}/pulls", {
        "title": f"fix(vsco): proposed repair for {version} {status}",
        "body": body, "head": branch, "base": "dev", "draft": True,
    })
    print(f"Created draft repair PR #{pr['number']}")


def main():
    if os.environ.get("GITHUB_REPOSITORY") != REPO:
        raise ValueError("Unexpected repository")
    if os.environ.get("GITHUB_REF") not in {"refs/heads/main", "refs/heads/dev"}:
        raise ValueError("Unexpected source ref")
    command = sys.argv[1]
    if command == "plan":
        plan()
    elif command == "validate":
        files = apply_candidate(candidate_file(Path(sys.argv[2])), os.environ["GITHUB_SHA"])
        print(f"Candidate validated: {len(files)} existing runtime source file(s).")
    elif command == "publish":
        sha = os.environ["GITHUB_SHA"]
        # The preceding trusted validation step applied the diff without a write token.
        files = staged_files(sha)
        publish(files, os.environ["REPAIR_VERSION"], os.environ["REPAIR_STATUS"], sha)
    else:
        raise ValueError("Unknown command")


if __name__ == "__main__":
    try:
        main()
    except (ValueError, KeyError, IndexError, TypeError, OSError, subprocess.SubprocessError):
        raise SystemExit("Repair stopped: invalid candidate, stale inputs or API failure; inspect configuration.") from None
