# SPDX-License-Identifier: AGPL-3.0-or-later
"""Validate the project lock offline or propose a single skill update with Bun."""

import json
import os
from pathlib import Path
import re
import shutil
import stat
import subprocess
import sys
import tempfile

NAME = "morphe-device-test"
REA = "reverse-engineer-anything"
LOCK = Path("skills-lock.json")
SKILL = Path(".agents/skills") / NAME
LINK = Path(".claude/skills") / NAME
SOURCE = "edbfi/skills"


def require(ok: bool, message: str) -> None:
    if not ok:
        raise ValueError(message)


def table(value: object) -> dict[str, object]:
    if not isinstance(value, dict):
        raise ValueError("Expected a JSON object")
    return value


def read(path: Path) -> dict[str, object]:
    return table(json.loads(path.read_bytes()))


def selection(path: Path, names: set[str]) -> dict[str, dict[str, object]]:
    lock = read(path)
    skills = table(lock["skills"])
    require(lock["version"] == 2 and skills.keys() == names, f"Unexpected skill selection or lock version in {path}")
    result = {key: table(entry) for key, entry in skills.items()}
    for key, entry in result.items():
        digest = entry["computedHash"]
        require(isinstance(digest, str) and bool(re.fullmatch("[0-9a-f]{64}", digest)), f"Invalid hash for {key}")
        if key != REA:
            commit = entry["commit"]
            require(isinstance(commit, str) and bool(re.fullmatch("[0-9a-f]{40}", commit)), f"Invalid commit for {key}")
    pin = result[NAME]
    require(pin.keys() == {"source", "sourceType", "skillPath", "commit", "computedHash"}
            and pin["sourceType"] == "github" and pin["source"] == SOURCE
            and pin["skillPath"] == "morphe/morphe-device-test/SKILL.md", f"Unexpected source or mode for {NAME}")
    return result


def validate() -> dict[str, object]:
    skills = selection(LOCK, {NAME, REA})
    packages = table(read(Path(".rea/package-lock.json"))["packages"])
    package = table(packages["node_modules/rea-agents"])
    rea = skills[REA]
    require(rea["sourceType"] == "download" and rea["sourceUrl"] == rea["source"] == package["resolved"]
            and rea["skillPath"] == f"skills/{REA}/SKILL.md" and "installMode" not in rea,
            "Check the REA skill against .rea/package-lock.json")

    paths = [f".{agent}/skills/{name}" for name in skills for agent in ("agents", "claude")]
    require(not subprocess.check_output(["git", "ls-files", "--", *paths]), "Generated skills must stay untracked")
    for path in paths:
        target = path + "/" if path.startswith(".agents/") else path
        rule = subprocess.check_output(["git", "-c", "core.excludesFile=/dev/null", "check-ignore", "-v", target],
                                       text=True)
        require(rule.startswith(".gitignore:") and f":/{target}\t" in rule, f"Expected /{target} in .gitignore")
    return skills[NAME]


def cli(folder: Path, *args: str) -> None:
    env = dict(os.environ, XDG_STATE_HOME=str(folder.parent / "state"), DO_NOT_TRACK="1")
    _ = env.pop("GH_HOST", None)
    result = subprocess.run(["bunx", "--bun", "skills@1.10.1", *args], cwd=folder, env=env,
                            capture_output=True, stdin=subprocess.DEVNULL)
    if result.returncode:
        raise ValueError((result.stderr or result.stdout).decode(errors="replace").strip() or "skills CLI failed")


def contents(folder: Path) -> dict[Path, tuple[int, bytes]]:
    require(folder.is_dir() and not folder.is_symlink(), f"Expected a skill directory at {folder}")
    files: dict[Path, tuple[int, bytes]] = {}
    pending = [folder]
    while pending:
        path = pending.pop()
        mode = path.lstat().st_mode
        require(stat.S_ISREG(mode) or stat.S_ISDIR(mode), f"Unexpected file at {path}")
        if stat.S_ISDIR(mode):
            pending.extend(path.iterdir())
        files[path.relative_to(folder)] = (mode, path.read_bytes() if stat.S_ISREG(mode) else b"")
    require((folder / "SKILL.md").is_file(), f"Missing SKILL.md in {folder}")
    return files


def restore(folder: Path, pin: dict[str, object]) -> None:
    folder.mkdir()
    raw = json.dumps({"version": 2, "skills": {NAME: pin}})
    _ = (folder / LOCK).write_text(raw)
    cli(folder, "install", "--frozen-lockfile", "-a", "codex", "claude-code")
    _ = contents(folder / SKILL)
    require((folder / LOCK).read_text() == raw and (folder / LINK).readlink() == Path("../..") / SKILL,
            f"Unexpected frozen restore for {NAME}")


def clean() -> None:
    result = subprocess.check_output(["git", "status", "--porcelain", "--", str(LOCK)])
    require(not result and not LOCK.is_symlink(), f"Commit or restore edits to {LOCK} first")


def guard(old: Path) -> tuple[bool, bool]:
    clean()
    for path in (SKILL, LINK):
        for parent in path.parents:
            require(not parent.is_symlink(), f"Unexpected symlink at {parent}")
    if SKILL.exists() or SKILL.is_symlink():
        require(contents(SKILL) == contents(old / SKILL), f"Local edits in {SKILL}")
    if LINK.exists() or LINK.is_symlink():
        require(LINK.is_symlink() and LINK.readlink() == (old / LINK).readlink(), f"Unexpected link at {LINK}")
    return SKILL.exists(), LINK.is_symlink()


def apply(new: Path, had_skill: bool, had_link: bool) -> None:
    # Stage on the checkout filesystem so every rename stays local, even with TMPDIR on another volume.
    stage = Path(tempfile.mkdtemp(dir=".", prefix=".skills-update-"))
    try:
        _ = shutil.copytree(new / SKILL, stage / "skill")
        _ = shutil.copyfile(new / LOCK, stage / LOCK)
        shutil.copymode(LOCK, stage / LOCK)
        SKILL.parent.mkdir(parents=True, exist_ok=True)
        LINK.parent.mkdir(parents=True, exist_ok=True)
        if not had_link:
            (stage / "link").symlink_to((new / LINK).readlink())
        try:
            if had_skill:
                _ = SKILL.rename(stage / "backup")
            _ = (stage / "skill").rename(SKILL)
            if not had_link:
                _ = (stage / "link").rename(LINK)
            require(contents(SKILL) == contents(new / SKILL) and LINK.resolve() == SKILL.resolve(),
                    "Installed skill verification failed")
            _ = (stage / LOCK).replace(LOCK)
        except BaseException:
            # Once the atomic lock replacement succeeded, both sides already match.
            if not (stage / LOCK).exists():
                raise
            if not had_link and not (stage / "link").is_symlink():
                LINK.unlink()
            if not (stage / "skill").exists():
                _ = SKILL.rename(stage / "failed")
            if (stage / "backup").exists():
                _ = (stage / "backup").rename(SKILL)
            raise
    finally:
        # Keep the original available for recovery if rollback itself failed.
        if not (stage / "backup").exists() or not (stage / LOCK).exists():
            shutil.rmtree(stage)
        else:
            print(f"Skill backup retained in {stage}", file=sys.stderr)


def update(tmp: Path, current: dict[str, object], check: bool) -> int:
    clean()
    original = LOCK.read_bytes()
    print("Held REA at its runtime pin. See the REA upgrade instructions in AGENTS.md.", flush=True)
    candidate = tmp / "candidate"
    candidate.mkdir()
    cli(candidate, "add", SOURCE, "-s", NAME, "-a", "codex", "claude-code", "-y", "--json")
    pin = selection(candidate / LOCK, {NAME})[NAME]
    require((candidate / LINK).readlink() == Path("../..") / SKILL and (candidate / SKILL / "SKILL.md").is_file(),
            f"Incomplete candidate for {NAME}")
    if pin["computedHash"] == current["computedHash"]:
        print(f"{NAME} unchanged")
        return 0

    old, new = tmp / "old", tmp / "new"
    restore(old, current)
    restore(new, pin)
    require(contents(candidate / SKILL) == contents(new / SKILL), "Candidate differs from frozen restore")
    installed = guard(old)
    lock = read(LOCK)
    table(table(lock["skills"])[NAME]).update(pin)
    _ = (new / LOCK).write_text(json.dumps(lock, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print(f"{NAME} update available https://github.com/{SOURCE}/compare/{current['commit']}...{pin['commit']}", flush=True)
    _ = (old / LOCK).write_bytes(original)
    for path in (LOCK, SKILL):
        diff = subprocess.run(["git", "--no-pager", "diff", "--no-index", "--no-ext-diff", "--no-textconv",
                               "--stat", "--patch", f"old/{path}", f"new/{path}"], cwd=tmp)
        require(diff.returncode == 1, f"Expected a reviewable diff for {path}")
    print("Check both Morphe app checklists against docs/ before committing.", flush=True)
    if check or not (sys.stdin.isatty() and sys.stdout.isatty()):
        return 1
    if input("Apply this project update? [y/N] ").strip().lower() not in ("y", "yes"):
        return 0
    require(guard(old) == installed and LOCK.read_bytes() == original and validate() == current,
            "Checkout changed during preview")
    apply(new, *installed)
    print(f"Updated {NAME}. Review and commit {LOCK}.")
    return 0


def main() -> int:
    args = sys.argv[1:]
    if args not in ([], ["--check"], ["--validate"]):
        raise ValueError("Usage: just skills-update [--check]")
    current = validate()
    if args == ["--validate"]:
        return 0
    for key in subprocess.check_output(["git", "rev-parse", "--local-env-vars"], text=True).splitlines():
        _ = os.environ.pop(key, None)
    with tempfile.TemporaryDirectory() as name:
        return update(Path(name), current, args == ["--check"])


if __name__ == "__main__":
    try:
        sys.exit(main())
    except (OSError, ValueError, KeyError, subprocess.CalledProcessError, EOFError) as error:
        print(f"skills-update failed: {error}", file=sys.stderr)
        sys.exit(2)
