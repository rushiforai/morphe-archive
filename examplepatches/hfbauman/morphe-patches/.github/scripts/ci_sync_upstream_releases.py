#!/usr/bin/env python3
"""Check for and sync new stable upstream releases (e.g. Forsigh/waze-patches).

Modeled after Unstable Slicer's upstream release sync workflow, adapted for
directory-scoped 3-way merges so upstream patches coexist cleanly with other
apps and custom local additions in morphe-patches.

Subcommands:
  check  Query the GitHub Releases API for newer stable releases than the current
         baseline in .github/upstream-sync.json and output a JSON plan.
  sync   Fetch the previous baseline commit and the new upstream tag, perform a
         3-way merge across the configured upstream paths on sync/<upstream>-<tag>,
         and either open a Pull Request (on clean merge) or open/update a GitHub
         Issue listing conflicts and local resolution steps.
"""

from __future__ import annotations

import argparse
import dataclasses
import json
import os
import re
import subprocess
import sys
import tempfile
import urllib.error
import urllib.parse
import urllib.request
from pathlib import Path
from typing import Any, Optional

REPO_ROOT = Path(__file__).resolve().parent.parent.parent
DEFAULT_STATE_FILE = REPO_ROOT / ".github" / "upstream-sync.json"

UPSTREAM_SPECS: dict[str, dict[str, Any]] = {
    "waze": {
        "display_name": "Forsigh Waze Patches",
        "default_repo": "Forsigh/waze-patches",
        "default_paths": [
            "patches/src/main/kotlin/io/github/forsigh/waze",
            "extensions/waze",
        ],
        "watch_build_files": [
            "settings.gradle.kts",
            "gradle/libs.versions.toml",
            "patches/build.gradle.kts",
            "extensions/proguard-rules.pro",
        ],
    },
}

SEMVER_RE = re.compile(r"^v?(\d+)\.(\d+)\.(\d+)(?:-(.+))?$")
SYNC_LABEL = "upstream-sync"
SYNC_LABEL_COLOR = "0e8a16"
SYNC_LABEL_DESC = "Automated sync of stable releases from upstream repositories"


@dataclasses.dataclass(frozen=True)
class SemVer:
    major: int
    minor: int
    patch: int
    prerelease: Optional[str] = None

    def sort_key(self) -> tuple[int, int, int, int, str]:
        return (
            self.major,
            self.minor,
            self.patch,
            0 if self.prerelease is not None else 1,
            self.prerelease or "",
        )

    def __lt__(self, other: "SemVer") -> bool:
        return self.sort_key() < other.sort_key()

    def __le__(self, other: "SemVer") -> bool:
        return self.sort_key() <= other.sort_key()

    def __gt__(self, other: "SemVer") -> bool:
        return self.sort_key() > other.sort_key()

    def __ge__(self, other: "SemVer") -> bool:
        return self.sort_key() >= other.sort_key()

    def __str__(self) -> str:
        base = f"{self.major}.{self.minor}.{self.patch}"
        return f"{base}-{self.prerelease}" if self.prerelease else base


def parse_version(raw: str) -> Optional[SemVer]:
    """Parse a tag or version string like 'v0.30.79' or '0.30.80-dev.2'."""
    m = SEMVER_RE.match(raw.strip())
    if not m:
        return None
    return SemVer(int(m.group(1)), int(m.group(2)), int(m.group(3)), m.group(4))


def load_state(path: Path) -> dict[str, Any]:
    if not path.exists():
        return {
            "upstreams": {
                key: {
                    "repo": spec["default_repo"],
                    "last_merged_tag": None,
                    "last_merged_sha": None,
                    "paths": list(spec["default_paths"]),
                }
                for key, spec in UPSTREAM_SPECS.items()
            }
        }
    return json.loads(path.read_text(encoding="utf-8"))


def save_state(path: Path, state: dict[str, Any]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(state, indent=2) + "\n", encoding="utf-8")


def effective_baseline(upstream_key: str, state: dict[str, Any]) -> Optional[SemVer]:
    entry = state.get("upstreams", {}).get(upstream_key, {})
    last_tag = entry.get("last_merged_tag")
    if isinstance(last_tag, str) and last_tag:
        return parse_version(last_tag)
    return None


def is_stable_release(release: dict[str, Any]) -> bool:
    if release.get("draft") or release.get("prerelease"):
        return False
    tag = str(release.get("tag_name") or "")
    ver = parse_version(tag)
    return ver is not None and ver.prerelease is None


def select_latest_new_release(
    releases: list[dict[str, Any]],
    baseline: Optional[SemVer],
    explicit_tag: Optional[str] = None,
) -> Optional[dict[str, Any]]:
    """Pick the newest stable release strictly greater than baseline, or match explicit_tag."""
    if explicit_tag:
        for rel in releases:
            if rel.get("tag_name") == explicit_tag:
                return rel
        return None

    best: Optional[tuple[SemVer, dict[str, Any]]] = None
    for rel in releases:
        if not is_stable_release(rel):
            continue
        ver = parse_version(str(rel["tag_name"]))
        assert ver is not None
        if baseline is not None and not (ver > baseline):
            continue
        if best is None or ver > best[0]:
            best = (ver, rel)
    return best[1] if best is not None else None


def sync_branch_name(upstream_key: str, tag: str) -> str:
    safe_tag = re.sub(r"[^A-Za-z0-9._-]", "-", tag)
    return f"sync/{upstream_key}-{safe_tag}"


def conflict_issue_title(upstream_key: str, tag: str) -> str:
    display = UPSTREAM_SPECS[upstream_key]["display_name"]
    return f"Upstream sync conflict: {display} {tag}"


def pr_title(upstream_key: str, tag: str, has_code_changes: bool) -> str:
    display = UPSTREAM_SPECS[upstream_key]["display_name"]
    if has_code_changes:
        return f"bump({upstream_key}): Sync {display} {tag}"
    return f"chore({upstream_key}): Track {display} {tag}"


class GitHubAPI:
    def __init__(self, token: Optional[str], api_base: str = "https://api.github.com"):
        self.token = token
        self.api_base = api_base.rstrip("/")

    def request(self, method: str, path: str, body: Optional[dict[str, Any]] = None) -> Any:
        url = path if path.startswith("http") else f"{self.api_base}{path}"
        headers = {
            "Accept": "application/vnd.github+json",
            "User-Agent": "morphe-patches-upstream-sync",
            "X-GitHub-Api-Version": "2022-11-28",
        }
        if self.token:
            headers["Authorization"] = f"Bearer {self.token}"
        data = None
        if body is not None:
            data = json.dumps(body).encode("utf-8")
            headers["Content-Type"] = "application/json"
        req = urllib.request.Request(url, data=data, headers=headers, method=method)
        try:
            with urllib.request.urlopen(req, timeout=30) as resp:
                raw = resp.read().decode("utf-8")
                return json.loads(raw) if raw else None
        except urllib.error.HTTPError as e:
            detail = e.read().decode("utf-8", errors="replace")
            raise RuntimeError(f"GitHub API {method} {url} failed ({e.code}): {detail}") from e

    def list_releases(self, repo: str, per_page: int = 30) -> list[dict[str, Any]]:
        return self.request("GET", f"/repos/{repo}/releases?per_page={per_page}") or []

    def get_release_by_tag(self, repo: str, tag: str) -> Optional[dict[str, Any]]:
        encoded = urllib.parse.quote(tag, safe="")
        try:
            return self.request("GET", f"/repos/{repo}/releases/tags/{encoded}")
        except RuntimeError as e:
            if "(404)" in str(e):
                return None
            raise

    def find_open_pr(self, repo: str, head_branch: str) -> Optional[dict[str, Any]]:
        owner = repo.split("/", 1)[0]
        head = urllib.parse.quote(f"{owner}:{head_branch}", safe="")
        prs = self.request("GET", f"/repos/{repo}/pulls?state=open&head={head}") or []
        return prs[0] if prs else None

    def create_pr(
        self,
        repo: str,
        title: str,
        head: str,
        base: str,
        body: str,
    ) -> dict[str, Any]:
        return self.request(
            "POST",
            f"/repos/{repo}/pulls",
            {"title": title, "head": head, "base": base, "body": body},
        )

    def ensure_label(self, repo: str, name: str, color: str, description: str) -> None:
        encoded = urllib.parse.quote(name, safe="")
        try:
            self.request("GET", f"/repos/{repo}/labels/{encoded}")
            return
        except RuntimeError as e:
            if "(404)" not in str(e):
                raise
        try:
            self.request(
                "POST",
                f"/repos/{repo}/labels",
                {"name": name, "color": color, "description": description},
            )
        except RuntimeError as e:
            if "(422)" not in str(e):
                raise

    def find_open_issue(self, repo: str, title: str, label: str) -> Optional[dict[str, Any]]:
        encoded_label = urllib.parse.quote(label, safe="")
        issues = self.request(
            "GET",
            f"/repos/{repo}/issues?state=open&labels={encoded_label}&per_page=100",
        ) or []
        for issue in issues:
            if "pull_request" not in issue and issue.get("title") == title:
                return issue
        return None

    def create_issue(self, repo: str, title: str, body: str, labels: list[str]) -> dict[str, Any]:
        return self.request(
            "POST",
            f"/repos/{repo}/issues",
            {"title": title, "body": body, "labels": labels},
        )

    def update_issue(
        self,
        repo: str,
        number: int,
        body: Optional[str] = None,
        state: Optional[str] = None,
    ) -> dict[str, Any]:
        payload: dict[str, Any] = {}
        if body is not None:
            payload["body"] = body
        if state is not None:
            payload["state"] = state
        return self.request("PATCH", f"/repos/{repo}/issues/{number}", payload)

    def comment_issue(self, repo: str, number: int, body: str) -> dict[str, Any]:
        return self.request("POST", f"/repos/{repo}/issues/{number}/comments", {"body": body})

    def add_labels(self, repo: str, number: int, labels: list[str]) -> None:
        self.request("POST", f"/repos/{repo}/issues/{number}/labels", {"labels": labels})


def run_git(
    args: list[str],
    cwd: Path,
    check: bool = True,
) -> subprocess.CompletedProcess[str]:
    proc = subprocess.run(
        ["git", *args],
        cwd=str(cwd),
        text=True,
        capture_output=True,
    )
    if check and proc.returncode != 0:
        raise RuntimeError(
            f"git {' '.join(args)} failed (rc={proc.returncode}):\n"
            f"stdout: {proc.stdout}\nstderr: {proc.stderr}"
        )
    return proc


def run_git_bytes(
    args: list[str],
    cwd: Path,
    check: bool = True,
) -> subprocess.CompletedProcess[bytes]:
    proc = subprocess.run(
        ["git", *args],
        cwd=str(cwd),
        capture_output=True,
    )
    if check and proc.returncode != 0:
        raise RuntimeError(
            f"git {' '.join(args)} failed (rc={proc.returncode}):\n"
            f"stderr: {proc.stderr.decode('utf-8', errors='replace')}"
        )
    return proc


def git_show_blob(cwd: Path, rev: str, rel_path: str) -> bytes:
    return run_git_bytes(["show", f"{rev}:{rel_path}"], cwd=cwd).stdout


def write_github_output(outputs: dict[str, str]) -> None:
    out_path = os.environ.get("GITHUB_OUTPUT")
    if not out_path:
        return
    with open(out_path, "a", encoding="utf-8") as fh:
        for key, value in outputs.items():
            if "\n" in value:
                delim = "EOF_UPSTREAM_SYNC"
                fh.write(f"{key}<<{delim}\n{value}\n{delim}\n")
            else:
                fh.write(f"{key}={value}\n")


def build_pr_body(
    upstream_key: str,
    upstream_repo: str,
    tag: str,
    release_url: str,
    prev_tag: Optional[str],
    prev_sha: Optional[str],
    upstream_sha: str,
    changed_files: list[tuple[str, str]],
    build_files_changed: list[str],
    paths: list[str],
) -> str:
    display = UPSTREAM_SPECS[upstream_key]["display_name"]
    lines = [
        f"Automated sync of stable release **{tag}** from [{upstream_repo}](https://github.com/{upstream_repo}).",
        "",
        f"- **Release:** [{display} {tag}]({release_url})" if release_url else f"- **Release:** `{display} {tag}`",
        f"- **Previous baseline:** `{prev_tag or 'none'}` (`{(prev_sha or 'none')[:10]}`)",
        f"- **Upstream commit:** `{upstream_sha}`",
        f"- **Synced paths:** {', '.join(f'`{p}`' for p in paths)}",
        f"- **Files updated:** {len(changed_files)}",
    ]

    if prev_tag:
        lines.append(
            f"- **Upstream diff:** [{prev_tag}...{tag}](https://github.com/{upstream_repo}/compare/{prev_tag}...{tag})"
        )

    if build_files_changed:
        lines.extend(
            [
                "",
                "> [!WARNING]",
                "> Upstream also modified build/config files outside the synced patch paths:",
                *[f"> - `{f}`" for f in build_files_changed],
                "> Review those changes in the upstream diff above in case `settings.gradle.kts`, `gradle/libs.versions.toml`, or `extensions/proguard-rules.pro` needs a matching update.",
            ]
        )

    if changed_files:
        shown = changed_files[:50]
        lines.extend(["", "<details>", f"<summary>Changed files ({len(changed_files)})</summary>", ""])
        for status, path in shown:
            lines.append(f"- `{status}` `{path}`")
        if len(changed_files) > len(shown):
            lines.append(f"- *... and {len(changed_files) - len(shown)} more files*")
        lines.extend(["", "</details>"])

    return "\n".join(lines) + "\n"


def build_conflict_issue_body(
    upstream_key: str,
    upstream_repo: str,
    tag: str,
    release_url: str,
    prev_tag: Optional[str],
    prev_sha: Optional[str],
    upstream_sha: str,
    base_branch: str,
    base_sha: str,
    branch: str,
    conflicted_files: list[str],
    paths: list[str],
    state_file_rel: str,
) -> str:
    display = UPSTREAM_SPECS[upstream_key]["display_name"]
    shown = conflicted_files[:100]
    file_list = "\n".join(f"- `{f}`" for f in shown)
    if len(conflicted_files) > len(shown):
        file_list += f"\n- *... and {len(conflicted_files) - len(shown)} more files*"

    remote_name = f"upstream-{upstream_key}"
    path_args = " ".join(paths)
    lines = [
        f"<!-- upstream-sync:base={base_sha} -->",
        f"Attempting to automatically 3-way sync **{display} `{tag}`** from `{upstream_repo}` into `{base_branch}` (`{base_sha[:10]}`) hit merge conflicts.",
        "",
        f"- **Release:** [{display} {tag}]({release_url})" if release_url else f"- **Release:** `{display} {tag}`",
        f"- **Previous baseline:** `{prev_tag or 'none'}` (`{(prev_sha or 'none')[:10]}`)",
        f"- **Upstream commit:** `{upstream_sha}`",
        f"- **Conflicted files ({len(conflicted_files)}):**",
        "",
        file_list,
        "",
        "### Resolve locally",
        "```bash",
        f"git fetch origin {base_branch}",
        f"git checkout -B {branch} origin/{base_branch}",
        f"git remote add {remote_name} https://github.com/{upstream_repo}.git 2>/dev/null || true",
        f"git fetch --no-tags {remote_name} refs/tags/{tag}:refs/remotes/{remote_name}/{tag}",
        f"git fetch --no-tags {remote_name} {prev_sha}" if prev_sha else f"# No previous SHA recorded; inspect refs/remotes/{remote_name}/{tag}",
        f"git diff {prev_sha} refs/remotes/{remote_name}/{tag} -- {path_args} | git apply --3way"
        if prev_sha
        else f"git checkout refs/remotes/{remote_name}/{tag} -- {path_args}",
        "# Resolve the conflicts listed above, then update the sync state and commit:",
        f"# Update {state_file_rel}: set upstreams.{upstream_key}.last_merged_tag = \"{tag}\" and last_merged_sha = \"{upstream_sha}\"",
        f"git add {path_args} {state_file_rel}",
        f"git commit -m \"bump({upstream_key}): Sync {display} {tag}\"",
        f"git push -u origin {branch}",
        "```",
        "",
        f"Then open a Pull Request from `{branch}` into `{base_branch}`.",
    ]
    return "\n".join(lines) + "\n"


def three_way_merge_bytes(
    ours: bytes,
    base: bytes,
    theirs: bytes,
    cwd: Path,
    ours_label: str = "ours",
    base_label: str = "base",
    theirs_label: str = "theirs",
) -> tuple[bool, bytes]:
    """Run `git merge-file -p` on raw bytes. Returns (is_clean, merged_bytes)."""
    with tempfile.TemporaryDirectory(prefix="upstream-sync-") as tmp:
        tmp_path = Path(tmp)
        f_ours = tmp_path / "ours"
        f_base = tmp_path / "base"
        f_theirs = tmp_path / "theirs"
        f_ours.write_bytes(ours)
        f_base.write_bytes(base)
        f_theirs.write_bytes(theirs)
        proc = subprocess.run(
            [
                "git",
                "merge-file",
                "-p",
                "-L",
                ours_label,
                "-L",
                base_label,
                "-L",
                theirs_label,
                str(f_ours),
                str(f_base),
                str(f_theirs),
            ],
            cwd=str(cwd),
            capture_output=True,
        )
        # returncode == 0 -> clean merge; > 0 -> number of conflicts; < 0 -> error
        return (proc.returncode == 0, proc.stdout)


def attempt_sync(
    repo_root: Path,
    upstream_key: str,
    upstream_repo: str,
    upstream_url: str,
    tag: str,
    base_branch: str,
    state_file: Path,
) -> dict[str, Any]:
    """Fetch upstream baseline + tag and 3-way sync tracked paths onto a sync branch."""
    state = load_state(state_file)
    entry = state.get("upstreams", {}).get(upstream_key, {})
    prev_tag: Optional[str] = entry.get("last_merged_tag")
    prev_sha: Optional[str] = entry.get("last_merged_sha")
    paths: list[str] = list(entry.get("paths") or UPSTREAM_SPECS[upstream_key]["default_paths"])

    branch = sync_branch_name(upstream_key, tag)
    tag_ref = f"refs/remotes/upstream-{upstream_key}/{tag}"
    base_ref = f"refs/remotes/upstream-{upstream_key}/base"

    run_git(["fetch", "--no-tags", "--depth=1", upstream_url, f"refs/tags/{tag}:{tag_ref}"], cwd=repo_root)
    upstream_sha = run_git(["rev-parse", f"{tag_ref}^{{commit}}"], cwd=repo_root).stdout.strip()

    if prev_sha and prev_sha == upstream_sha:
        return {
            "status": "already_synced",
            "branch": branch,
            "upstream_sha": upstream_sha,
            "prev_tag": prev_tag,
            "prev_sha": prev_sha,
            "paths": paths,
        }

    if prev_sha:
        # Fetch the previous baseline commit so we can compute exact 3-way diffs.
        fetch_base = run_git(
            ["fetch", "--no-tags", "--depth=1", upstream_url, f"{prev_sha}:{base_ref}"],
            cwd=repo_root,
            check=False,
        )
        if fetch_base.returncode != 0 and prev_tag:
            run_git(
                ["fetch", "--no-tags", "--depth=1", upstream_url, f"refs/tags/{prev_tag}:{base_ref}"],
                cwd=repo_root,
            )
            prev_sha = run_git(["rev-parse", f"{base_ref}^{{commit}}"], cwd=repo_root).stdout.strip()
        elif fetch_base.returncode != 0:
            raise RuntimeError(f"Could not fetch previous upstream baseline {prev_sha} from {upstream_url}")

    # Inspect build/config files changed upstream so we can flag them in the PR body.
    watch_files: list[str] = list(UPSTREAM_SPECS[upstream_key].get("watch_build_files", []))
    build_files_changed: list[str] = []
    if prev_sha and watch_files:
        watch_diff = run_git(
            ["diff", "--name-only", prev_sha, upstream_sha, "--", *watch_files],
            cwd=repo_root,
            check=False,
        )
        if watch_diff.returncode == 0:
            build_files_changed = [l.strip() for l in watch_diff.stdout.splitlines() if l.strip()]

    # Determine changed files in tracked paths.
    changes: list[tuple[str, str]] = []
    if prev_sha:
        diff_proc = run_git(
            ["diff", "--name-status", "--no-renames", prev_sha, upstream_sha, "--", *paths],
            cwd=repo_root,
        )
        for line in diff_proc.stdout.splitlines():
            if not line.strip():
                continue
            status, rel_path = line.split("\t", 1)
            changes.append((status.strip(), rel_path.strip()))
    else:
        tree_proc = run_git(
            ["ls-tree", "-r", "--name-only", upstream_sha, "--", *paths],
            cwd=repo_root,
        )
        for line in tree_proc.stdout.splitlines():
            if line.strip():
                changes.append(("A", line.strip()))

    run_git(["checkout", "-B", branch, base_branch], cwd=repo_root)

    conflicted_files: list[str] = []
    applied_changes: list[tuple[str, str]] = []

    try:
        for status, rel_path in changes:
            target = repo_root / rel_path
            if status == "A":
                theirs_bytes = git_show_blob(repo_root, upstream_sha, rel_path)
                if not target.exists():
                    target.parent.mkdir(parents=True, exist_ok=True)
                    target.write_bytes(theirs_bytes)
                    run_git(["add", "--", rel_path], cwd=repo_root)
                    applied_changes.append(("A", rel_path))
                else:
                    ours_bytes = target.read_bytes()
                    if ours_bytes != theirs_bytes:
                        clean, merged = three_way_merge_bytes(
                            ours_bytes,
                            b"",
                            theirs_bytes,
                            repo_root,
                            ours_label=base_branch,
                            base_label="empty",
                            theirs_label=tag,
                        )
                        if not clean:
                            conflicted_files.append(rel_path)
                        else:
                            target.write_bytes(merged)
                            run_git(["add", "--", rel_path], cwd=repo_root)
                            applied_changes.append(("M", rel_path))
            elif status == "D":
                if not target.exists():
                    continue
                assert prev_sha is not None
                base_bytes = git_show_blob(repo_root, prev_sha, rel_path)
                ours_bytes = target.read_bytes()
                if ours_bytes == base_bytes:
                    run_git(["rm", "-f", "--", rel_path], cwd=repo_root)
                    applied_changes.append(("D", rel_path))
                else:
                    # Local modifications exist for a file deleted upstream.
                    conflicted_files.append(rel_path)
            elif status == "M":
                assert prev_sha is not None
                base_bytes = git_show_blob(repo_root, prev_sha, rel_path)
                theirs_bytes = git_show_blob(repo_root, upstream_sha, rel_path)
                if not target.exists():
                    # Deleted locally but modified upstream.
                    conflicted_files.append(rel_path)
                    continue
                ours_bytes = target.read_bytes()
                if ours_bytes == theirs_bytes:
                    continue
                if ours_bytes == base_bytes:
                    target.write_bytes(theirs_bytes)
                    run_git(["add", "--", rel_path], cwd=repo_root)
                    applied_changes.append(("M", rel_path))
                else:
                    clean, merged = three_way_merge_bytes(
                        ours_bytes,
                        base_bytes,
                        theirs_bytes,
                        repo_root,
                        ours_label=base_branch,
                        base_label=prev_tag or prev_sha[:10],
                        theirs_label=tag,
                    )
                    if not clean:
                        conflicted_files.append(rel_path)
                    else:
                        target.write_bytes(merged)
                        run_git(["add", "--", rel_path], cwd=repo_root)
                        applied_changes.append(("M", rel_path))

        if conflicted_files:
            run_git(["reset", "--hard", base_branch], cwd=repo_root)
            run_git(["clean", "-fd"], cwd=repo_root)
            run_git(["checkout", base_branch], cwd=repo_root)
            run_git(["branch", "-D", branch], cwd=repo_root, check=False)
            return {
                "status": "conflict",
                "branch": branch,
                "upstream_sha": upstream_sha,
                "prev_tag": prev_tag,
                "prev_sha": prev_sha,
                "paths": paths,
                "conflicted_files": conflicted_files,
            }

        # Clean sync: update state file and commit.
        state.setdefault("upstreams", {}).setdefault(upstream_key, {})
        state["upstreams"][upstream_key]["repo"] = upstream_repo
        state["upstreams"][upstream_key]["last_merged_tag"] = tag
        state["upstreams"][upstream_key]["last_merged_sha"] = upstream_sha
        state["upstreams"][upstream_key]["paths"] = paths
        save_state(state_file, state)

        rel_state = state_file.resolve().relative_to(repo_root.resolve()).as_posix()
        run_git(["add", "--", rel_state], cwd=repo_root)

        commit_msg = pr_title(upstream_key, tag, has_code_changes=bool(applied_changes))
        run_git(["commit", "-m", commit_msg], cwd=repo_root)
        head_sha = run_git(["rev-parse", "HEAD"], cwd=repo_root).stdout.strip()
        run_git(["checkout", base_branch], cwd=repo_root)

        return {
            "status": "clean",
            "branch": branch,
            "upstream_sha": upstream_sha,
            "prev_tag": prev_tag,
            "prev_sha": prev_sha,
            "paths": paths,
            "merge_commit_sha": head_sha,
            "changed_files": applied_changes,
            "build_files_changed": build_files_changed,
        }
    except Exception:
        run_git(["reset", "--hard", base_branch], cwd=repo_root, check=False)
        run_git(["clean", "-fd"], cwd=repo_root, check=False)
        run_git(["checkout", base_branch], cwd=repo_root, check=False)
        run_git(["branch", "-D", branch], cwd=repo_root, check=False)
        raise


def cmd_check(args: argparse.Namespace) -> int:
    state = load_state(Path(args.state_file))
    api = GitHubAPI(token=args.token)
    target_repo = args.target_repo

    keys = list(UPSTREAM_SPECS.keys()) if args.upstream == "all" else [args.upstream]
    if args.tag and len(keys) != 1:
        raise SystemExit("--tag requires --upstream to be a single upstream.")

    plan: list[dict[str, Any]] = []
    for key in keys:
        entry = state.get("upstreams", {}).get(key, {})
        upstream_repo = entry.get("repo") or UPSTREAM_SPECS[key]["default_repo"]
        baseline = effective_baseline(key, state)

        if args.tag:
            rel = api.get_release_by_tag(upstream_repo, args.tag)
            if rel is None:
                rel = {"tag_name": args.tag, "html_url": f"https://github.com/{upstream_repo}/releases/tag/{args.tag}"}
        else:
            releases = api.list_releases(upstream_repo)
            rel = select_latest_new_release(releases, baseline)

        if rel is None:
            print(f"[{key}] {upstream_repo}: no stable release newer than baseline {baseline}")
            continue

        tag = str(rel["tag_name"])
        branch = sync_branch_name(key, tag)
        if target_repo and not args.force:
            existing_pr = api.find_open_pr(target_repo, branch)
            if existing_pr:
                print(f"[{key}] {upstream_repo} {tag}: open PR #{existing_pr['number']} already exists; skipping")
                continue
            if args.base_sha:
                existing_issue = api.find_open_issue(target_repo, conflict_issue_title(key, tag), SYNC_LABEL)
                if existing_issue and f"<!-- upstream-sync:base={args.base_sha} -->" in str(existing_issue.get("body") or ""):
                    print(
                        f"[{key}] {upstream_repo} {tag}: conflict issue #{existing_issue['number']} "
                        f"already recorded for base {args.base_sha[:10]}; skipping"
                    )
                    continue

        print(f"[{key}] {upstream_repo}: found new release {tag} (baseline: {baseline})")
        plan.append(
            {
                "upstream": key,
                "repo": upstream_repo,
                "tag": tag,
                "release_url": str(rel.get("html_url") or ""),
            }
        )

    plan_json = json.dumps(plan)
    write_github_output(
        {
            "has_updates": "true" if plan else "false",
            "plan": plan_json,
        }
    )
    print(f"Plan: {plan_json}")
    return 0


def cmd_sync(args: argparse.Namespace) -> int:
    plan: list[dict[str, Any]] = json.loads(args.plan)
    if not plan:
        print("Nothing to sync.")
        return 0

    repo_root = Path(args.repo_root).resolve()
    state_file = Path(args.state_file).resolve()
    rel_state = state_file.relative_to(repo_root).as_posix()
    base_branch = args.base_branch
    api = GitHubAPI(token=args.token)
    target_repo = args.target_repo

    for item in plan:
        key = item["upstream"]
        upstream_repo = item["repo"]
        tag = item["tag"]
        release_url = item.get("release_url", "")
        upstream_url = f"https://github.com/{upstream_repo}.git"

        print(f"=== Syncing {key}: {upstream_repo} {tag} ===")
        res = attempt_sync(
            repo_root=repo_root,
            upstream_key=key,
            upstream_repo=upstream_repo,
            upstream_url=upstream_url,
            tag=tag,
            base_branch=base_branch,
            state_file=state_file,
        )
        status = res["status"]
        branch = res["branch"]
        upstream_sha = res["upstream_sha"]
        print(f"Result for {key} {tag}: {status} (upstream sha {upstream_sha})")

        if status == "already_synced":
            continue

        if args.dry_run:
            if status == "conflict":
                print(f"[dry-run] Conflicted files ({len(res['conflicted_files'])}): {res['conflicted_files'][:20]}")
            else:
                print(
                    f"[dry-run] Clean sync created locally on branch {branch} "
                    f"({res['merge_commit_sha']}, {len(res['changed_files'])} file(s) changed)"
                )
            continue

        if not target_repo:
            raise SystemExit("--target-repo is required unless --dry-run is set.")

        api.ensure_label(target_repo, SYNC_LABEL, SYNC_LABEL_COLOR, SYNC_LABEL_DESC)
        base_sha = run_git(["rev-parse", base_branch], cwd=repo_root).stdout.strip()

        if status == "clean":
            run_git(["push", "--force", "origin", f"{branch}:{branch}"], cwd=repo_root)
            existing_pr = api.find_open_pr(target_repo, branch)
            if existing_pr:
                pr_number = existing_pr["number"]
                pr_url = existing_pr["html_url"]
                print(f"Updated existing PR #{pr_number}: {pr_url}")
            else:
                body = build_pr_body(
                    upstream_key=key,
                    upstream_repo=upstream_repo,
                    tag=tag,
                    release_url=release_url,
                    prev_tag=res.get("prev_tag"),
                    prev_sha=res.get("prev_sha"),
                    upstream_sha=upstream_sha,
                    changed_files=res.get("changed_files", []),
                    build_files_changed=res.get("build_files_changed", []),
                    paths=res.get("paths", []),
                )
                pr = api.create_pr(
                    repo=target_repo,
                    title=pr_title(key, tag, has_code_changes=bool(res.get("changed_files"))),
                    head=branch,
                    base=base_branch,
                    body=body,
                )
                pr_number = pr["number"]
                pr_url = pr["html_url"]
                api.add_labels(target_repo, pr_number, [SYNC_LABEL])
                print(f"Opened PR #{pr_number}: {pr_url}")

            existing_issue = api.find_open_issue(target_repo, conflict_issue_title(key, tag), SYNC_LABEL)
            if existing_issue:
                api.comment_issue(
                    target_repo,
                    existing_issue["number"],
                    f"This release now syncs cleanly against `{base_branch}` (`{base_sha[:10]}`). Opened PR #{pr_number}: {pr_url}",
                )
                api.update_issue(target_repo, existing_issue["number"], state="closed")
                print(f"Closed superseded conflict issue #{existing_issue['number']}")
        elif status == "conflict":
            title = conflict_issue_title(key, tag)
            body = build_conflict_issue_body(
                upstream_key=key,
                upstream_repo=upstream_repo,
                tag=tag,
                release_url=release_url,
                prev_tag=res.get("prev_tag"),
                prev_sha=res.get("prev_sha"),
                upstream_sha=upstream_sha,
                base_branch=base_branch,
                base_sha=base_sha,
                branch=branch,
                conflicted_files=res["conflicted_files"],
                paths=res.get("paths", []),
                state_file_rel=rel_state,
            )
            existing_issue = api.find_open_issue(target_repo, title, SYNC_LABEL)
            if existing_issue:
                api.update_issue(target_repo, existing_issue["number"], body=body)
                print(f"Updated existing conflict issue #{existing_issue['number']}: {existing_issue['html_url']}")
            else:
                issue = api.create_issue(target_repo, title, body, [SYNC_LABEL])
                print(f"Opened conflict issue #{issue['number']}: {issue['html_url']}")

    return 0


def main(argv: Optional[list[str]] = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    sub = parser.add_subparsers(dest="cmd", required=True)

    p_check = sub.add_parser("check", help="Check upstream repos for newer stable releases")
    p_check.add_argument("--upstream", choices=["all", *UPSTREAM_SPECS.keys()], default="all")
    p_check.add_argument("--tag", default="", help="Optional explicit tag to sync (single upstream only)")
    p_check.add_argument("--state-file", default=str(DEFAULT_STATE_FILE))
    p_check.add_argument("--target-repo", default=os.environ.get("GITHUB_REPOSITORY", ""))
    p_check.add_argument("--base-sha", default=os.environ.get("GITHUB_SHA", ""))
    p_check.add_argument("--token", default=os.environ.get("GH_TOKEN") or os.environ.get("GITHUB_TOKEN") or "")
    p_check.add_argument("--force", action="store_true", help="Include release even if a sync PR is already open")

    p_sync = sub.add_parser("sync", help="Attempt 3-way syncs and open PRs or conflict issues")
    p_sync.add_argument("--plan", required=True, help="JSON plan emitted by the check subcommand")
    p_sync.add_argument("--repo-root", default=str(REPO_ROOT))
    p_sync.add_argument("--state-file", default=str(DEFAULT_STATE_FILE))
    p_sync.add_argument("--base-branch", default="dev")
    p_sync.add_argument("--target-repo", default=os.environ.get("GITHUB_REPOSITORY", ""))
    p_sync.add_argument("--token", default=os.environ.get("GH_TOKEN") or os.environ.get("GITHUB_TOKEN") or "")
    p_sync.add_argument("--dry-run", action="store_true")

    args = parser.parse_args(argv)
    if args.cmd == "check":
        return cmd_check(args)
    if args.cmd == "sync":
        return cmd_sync(args)
    return 1


if __name__ == "__main__":
    sys.exit(main())
