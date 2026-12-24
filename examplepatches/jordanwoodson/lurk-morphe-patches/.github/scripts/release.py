#!/usr/bin/env python3
"""
Publishes a release of the patch bundle from the branch release.yml runs on.

main publishes stable releases (v1.2.3), dev publishes pre-releases (v1.2.3-dev.4). The version follows
the conventional commits since the last release reachable from the branch: a breaking change (`feat!:` or
a `BREAKING CHANGE:` footer) is major, `feat` minor, `fix`, `perf`, `bump` and `revert` patch. Without any
of those there is no release. Git's own `Revert "fix(twitch): ..."` subject counts as a revert when the
commit it reverts could release. A subject that is no conventional commit at all (`Fix(twitch): ...`,
`feat (twitch): ...`, free text) neither releases nor shows in the notes; the run warns about each.

The release notes group the commits by app (the commit scope: `fix(twitch): ...`), with commits for no
app under Shared, and point out the patch a subject names. `bump(<app>): support <App> <version>` lists
under Updated App Support, and is a release by itself: the new target is the version Manager offers.
Manager shows the notes without the commit links.

main only releases what was merged into it with its history. A squash or rebase merge of dev leaves
main with dev's files but none of its commits and tags, so the run refuses it and says how to repair it.
Release and merge commits carry no "[skip ci]": pushes made with the workflow's token start no workflow
anyway, and the marker kept a branch whose tip is such a commit (dev fast-forwarded or rebased onto main,
a squash commit listing it) from getting a run at all.

A release sets the version, writes CHANGELOG.md, patches-bundle.json, patches-list.json and the README
patch list, builds the bundle, pushes the release commit and its tag together (both or neither), then
creates the GitHub release with the .mpp. If that last step fails, the next run (or "Run workflow" on the
Release workflow) publishes the missing release from its own commit before anything else. A stable
release is then merged back into dev; reruns finish that merge even if publication already succeeded.

    python3 .github/scripts/release.py [--dry-run | --build-to DIR | --publish-from DIR] [--branch dev]

--dry-run prints what would be published, with the release notes, and changes nothing. It reads the
branch as origin/<branch>, so fetch first.

release.yml does a release in two jobs, so that no build, test or build dependency ever runs with
permission to change the repository. --build-to checks and builds what is due and leaves it in DIR, one
folder per release, without pushing or publishing anything. --publish-from works out by itself which
releases are due, takes only their files from DIR, and commits, tags, pushes and publishes; it runs no
build and no test. Without either option one run does both.
"""

from __future__ import annotations

import argparse
from contextlib import contextmanager, nullcontext
import datetime
import json
import os
import re
import shutil
import subprocess
import sys
import time
import zipfile
from pathlib import Path
from typing import NamedTuple

ROOT = Path(__file__).resolve().parents[2]
LIBS = ROOT / "patches" / "build" / "libs"

STABLE_BRANCH = "main"
PRERELEASE_BRANCHES = {"dev": "dev"}  # branch: pre-release name
BACKMERGE_BRANCH = "dev"
# The title open_pull_request.yml gives the pull request of dev into main; a squash merge keeps it as its subject.
PULL_REQUEST = "chore: Merge branch `dev` to `main`"
GENERATED = ["CHANGELOG.md", "gradle.properties", "patches-bundle.json", "patches-list.json", "README.md"]
# Release and merge commits are made as the Actions bot.
AS_BOT = ["-c", "user.name=github-actions[bot]",
          "-c", "user.email=41898282+github-actions[bot]@users.noreply.github.com"]

PATCH, MINOR, MAJOR = 1, 2, 3
# bump(<app>): support <App> <version> releases by itself: it changes the version Manager offers and
# the bundle's targets. Every type here has a section below, so no release has empty notes.
LEVELS = {"feat": MINOR, "fix": PATCH, "perf": PATCH, "bump": PATCH, "revert": PATCH}
# Release note sections in order, within each app. Commits of other types are left out of the notes.
SECTIONS = [
    ("feat", "✨ New Features"),
    ("bump", "🚀 Updated App Support"),
    ("fix", "🐛 Bug Fixes"),
    ("perf", "🔧 Improvements"),
    ("revert", "⏪ Reverts"),
    ("build", "📦 Dependencies"),  # build(Needs bump): a dependency update that should reach users
]
# Types that don't release. A subject with any other type, or none, is reported: it is most likely a typo
# for one that should have released.
QUIET_TYPES = {"build", "chore", "ci", "docs", "refactor", "style", "test"}
# Commits whose scope is no app (or that have none) are listed under this heading, after the apps.
SHARED = "Shared"
PATCHES_SRC = Path("patches/src/main/kotlin/io/github/jordanwoodson/patches")
PATCH_DECLARATION = re.compile(r"=\s*(?:bytecodePatch|resourcePatch|rawResourcePatch|hermesPatch)\(\s*name\s*=\s*\"([^\"]+)\"")
APP_NAME = re.compile(r"Compatibility\(\s*name\s*=\s*\"([^\"]+)\"")

TAG = re.compile(r"v(\d+)\.(\d+)\.(\d+)(?:-([0-9A-Za-z]+)\.(\d+))?")
HEADER = re.compile(r"(\w+)(?:\(([^()]*)\))?(!)?: (.+)")
BREAKING = re.compile(r"^BREAKING[ -]CHANGE: *(.*)", re.M | re.S)
# The subject `git revert` writes, and `Reapply` for the revert of a revert (Git 2.43 and newer).
WRAPPED = re.compile(r'(Revert|Reapply) "(.+)"')
# Release commits up to v1.21.0 end in " [skip ci]".
RELEASE_SUBJECT = re.compile(r"chore: Release (v\S+)(?: \[skip ci\])?")


class Version(NamedTuple):
    major: int
    minor: int
    patch: int
    pre: str | None = None
    number: int = 0

    @classmethod
    def parse(cls, tag: str) -> Version | None:
        match = TAG.fullmatch(tag)
        if not match:
            return None
        major, minor, patch, pre, number = match.groups()
        return cls(int(major), int(minor), int(patch), pre, int(number or 0))

    def order(self) -> tuple:
        # A pre-release comes before its stable version.
        return self.major, self.minor, self.patch, self.pre is None, self.number

    def bump(self, level: int) -> Version:
        if level == MAJOR:
            return Version(self.major + 1, 0, 0)
        if level == MINOR:
            return Version(self.major, self.minor + 1, 0)
        return Version(self.major, self.minor, self.patch + 1)

    @property
    def tag(self) -> str:
        return f"v{self}"

    def __str__(self) -> str:
        core = f"{self.major}.{self.minor}.{self.patch}"
        return f"{core}-{self.pre}.{self.number}" if self.pre else core


class Commit(NamedTuple):
    sha: str
    type: str
    scope: str
    subject: str
    breaking: str  # what breaks; "" when nothing does

    @property
    def needs_bump(self) -> bool:
        """`build(Needs bump): ...`: a build change (a dependency update) that should reach users."""
        return self.type == "build" and self.scope == "Needs bump"

    @property
    def level(self) -> int:
        if self.breaking:
            return MAJOR
        if self.needs_bump:
            return PATCH
        return LEVELS.get(self.type, 0)

    @property
    def listed(self) -> bool:
        """Whether the release notes have a section for it: of the build commits, only those."""
        return self.type in LEVELS or self.needs_bump


class Plan(NamedTuple):
    version: Version
    previous: Version | None
    commits: list[Commit]


class App(NamedTuple):
    name: str  # as Manager shows it: "Twitch"
    patches: tuple[str, ...]  # the patch names, as Manager shows them


class Progress:
    """Keep published assets even if a later build or stable finalization fails."""
    def __init__(self) -> None:
        self.assets: list[Path] = []
        self.built = False
        self.pending = False

    def write_output(self, stage: Stage) -> None:
        if stage.publish_from is None:
            output(built=str(self.built).lower())
        if stage.build_to is None:
            output(published=str(bool(self.assets)).lower(), assets="\n".join(str(path) for path in self.assets))
        else:
            output(pending=str(self.pending).lower())
            if self.pending:
                # A stable release that only still has to be merged back leaves no other file to hand over.
                stage.build_to.mkdir(parents=True, exist_ok=True)
                (stage.build_to / "README.txt").write_text("What release.py --publish-from publishes.\n", encoding="utf-8")


class Stage(NamedTuple):
    """The half of a release this run does: build into a folder, publish from it, or (neither) both at once."""
    build_to: Path | None = None
    publish_from: Path | None = None


class HostVerificationError(SystemExit):
    """A source failed its required gate; do not publish any further release this run."""


# -------------------------------------------------------------------------------------------------
# Git and commands


def git(*args: str, check: bool = True) -> str:
    result = subprocess.run(["git", *args], cwd=ROOT, capture_output=True, text=True)
    if check and result.returncode:
        sys.exit(f"git {' '.join(args)} failed:\n{result.stderr.strip()}")
    # Only newlines: str.strip() would also take the \x1f and \x1e separators commits() asks for.
    return result.stdout.strip("\n")


def git_ok(*args: str) -> bool:
    return subprocess.run(["git", *args], cwd=ROOT, capture_output=True).returncode == 0


@contextmanager
def restore_checkout():
    """Restore a branch or detached HEAD, including when a build, merge or push fails."""
    branch = git("symbolic-ref", "--quiet", "--short", "HEAD", check=False)
    original = branch or git("rev-parse", "HEAD")
    try:
        yield
    finally:
        git("checkout", "--quiet", *([] if branch else ["--detach"]), original)


def run(*command: str) -> None:
    print("$", " ".join(command), flush=True)
    if subprocess.run(command, cwd=ROOT).returncode:
        sys.exit(f"{command[0]} failed")


def repository() -> str:
    if repo := os.environ.get("GITHUB_REPOSITORY"):
        return repo
    match = re.search(r"github\.com[:/]([^/]+/[^/]+?)(?:\.git)?$", git("remote", "get-url", "origin"))
    if not match:
        sys.exit("Set GITHUB_REPOSITORY to owner/repo")
    return match.group(1)


def tags(merged: str | None = None) -> set[Version]:
    """The release tags' versions: all of them, or those reachable from `merged`."""
    names = git("tag", "--list", "v*", *(["--merged", merged] if merged else [])).split()
    return {version for name in names if (version := Version.parse(name))}


def parse(sha: str, subject: str, body: str = "") -> Commit | None:
    """
    The commit as a conventional commit, or None when its subject isn't one. `Revert "fix(twitch): x"`,
    as `git revert` writes it, becomes a revert in the reverted commit's scope when that commit could
    release, and keeps the reverted commit's type (so it releases nothing) when it couldn't. Wrappers
    nest: the revert of a revert, or `Reapply "..."`, is the original commit again.
    """
    subject, undone = subject.strip(), False
    while wrapped := WRAPPED.fullmatch(subject):
        undone = undone != (wrapped.group(1) == "Revert")
        subject = wrapped.group(2)
    match = HEADER.fullmatch(subject)
    if not match:
        return None
    kind, scope, bang, text = match.groups()
    if undone:
        # Undoing a breaking change is not itself one.
        return Commit(sha, "revert" if bang or LEVELS.get(kind) else kind, scope or "", text, "")
    footer = BREAKING.search(body)
    breaking = footer.group(1).strip() if footer else (text if bang else "")
    return Commit(sha, kind, scope or "", text, breaking)


def history(since: str | None, head: str) -> tuple[list[Commit], list[str]]:
    """
    The conventional commits after `since` up to `head`, newest first, and the subjects of the other
    commits there: ones that don't parse or whose type is unknown. Merges are left out.
    """
    found, strays = [], []
    span = f"{since}..{head}" if since else head
    for record in git("log", "--no-merges", "--format=%H%x1f%s%x1f%b%x1e", span).split("\x1e"):
        if not record.strip():
            continue
        sha, subject, body = record.strip("\n").split("\x1f", 2)
        commit = parse(sha, subject, body)
        if commit is None:
            strays.append(f"{sha[:7]} {subject.strip()}")
            continue
        if not commit.level and commit.type not in QUIET_TYPES and commit.type not in LEVELS:
            strays.append(f"{sha[:7]} {subject.strip()}")
        found.append(commit)
    return found, strays


def commits(since: str | None, head: str) -> list[Commit]:
    """The conventional commits after `since` up to `head`, newest first. Merges are left out."""
    return history(since, head)[0]


# -------------------------------------------------------------------------------------------------
# What to release


def reachable_releases(pre: str | None, head: str, visible: set[Version] | None = None) -> set[Version]:
    """The releases `head` builds on: every reachable tag, or for a stable release the stable ones."""
    reachable = tags(merged=head)
    if visible is not None:
        reachable &= visible
    return reachable if pre is not None else {version for version in reachable if version.pre is None}


def strays(pre: str | None, head: str) -> list[str]:
    """Subjects since the last release that are no conventional commits, as "<sha> <subject>"."""
    previous = max(reachable_releases(pre, head), key=Version.order, default=None)
    return history(previous.tag if previous else None, head)[1]


def plan(pre: str | None, head: str, visible: set[Version] | None = None) -> Plan | None:
    """
    The next release from `head`: a `pre` pre-release, or a stable release when `pre` is None. None when
    no commit since the last release calls for one. `visible` limits the tags considered (for tests).
    """
    def known(versions: set[Version]) -> set[Version]:
        return versions if visible is None else versions & visible

    reachable = reachable_releases(pre, head, visible)
    previous = max(reachable, key=Version.order, default=None)
    found = commits(previous.tag if previous else None, head)
    level = max((commit.level for commit in found), default=0)
    if not level:
        return None

    stable = max((version for version in reachable if version.pre is None), key=Version.order, default=None)
    core = stable.bump(level) if stable else Version(1, 0, 0)
    if pre is None:
        return Plan(core, previous, found)

    version = Version(core.major, core.minor, core.patch, pre, 1)
    if previous and previous.pre == pre:
        version = max(version, previous._replace(number=previous.number + 1), key=Version.order)
    taken = known(tags())
    while version in taken:  # a tag outside this branch, left by an earlier failed release
        version = version._replace(number=version.number + 1)
    return Plan(version, previous, found)


def apps() -> dict[str, App]:
    """The bundle's apps by slug (the folders with a shared/Constants.kt) with their patch names."""
    source = ROOT / PATCHES_SRC
    found = {}
    for constants in sorted(source.glob("*/shared/Constants.kt")):
        slug = constants.parent.parent.name
        named = APP_NAME.search(constants.read_text(encoding="utf-8"))
        patches = {name for path in (source / slug).rglob("*.kt")
                   for name in PATCH_DECLARATION.findall(path.read_text(encoding="utf-8"))}
        found[slug] = App(named.group(1) if named else slug.title(), tuple(sorted(patches)))
    return found


def highlight(text: str, patches: tuple[str, ...]) -> str:
    """
    Point out the patch a commit is about. A subject that starts with a patch name and a colon
    ("Sleep timer: keep counting in picture-in-picture") gets it as a label; otherwise the longest patch
    name the subject mentions is set in bold.
    """
    longest_first = sorted(patches, key=len, reverse=True)
    for name in longest_first:
        if text.casefold().startswith(f"{name.casefold()}:"):
            return f"**{name}:**{text[len(name) + 1:]}"
    for name in longest_first:
        match = re.search(rf"(?<![\w-]){re.escape(name)}(?![\w-])", text, re.I)
        if match:
            # A subject that is only the name ("hide rating prompt") shows it as Manager does.
            shown = name if match.group(0) == text else match.group(0)
            return f"{text[:match.start()]}**{shown}**{text[match.end():]}"
    return text


def notes(version: Version, previous: Version | None, found: list[Commit], date: str, repo: str,
          catalog: dict[str, App] | None = None) -> str:
    """
    Release notes in the changelog's format, without a trailing newline: breaking changes first, then
    one heading per app (by the commit's scope) and a Shared one, each with its sections. Patch names in
    the subjects are pointed out, so the notes read as what changed in which patch.
    """
    catalog = apps() if catalog is None else catalog
    # The same change twice (a cherry-pick next to its original, a rebased copy of dev merged again) is
    # one entry, linked to the newest commit.
    found = list({(c.type, c.scope, c.subject, c.breaking): c for c in reversed(found)}.values())[::-1]
    url = f"https://github.com/{repo}"
    title = f"[{version}]({url}/compare/{previous.tag}...{version.tag})" if previous else str(version)
    lines = [f"## {title} ({date})"]

    def linked(text: str) -> str:
        return re.sub(r"(?<![\w/\[])#(\d+)\b", lambda m: f"[#{m[1]}]({url}/issues/{m[1]})", text)

    def scoped(commit: Commit, text: str) -> str:
        # "Needs bump" asks for a release, it doesn't name a part of the project.
        scope = f"**{commit.scope}:** " if commit.scope and not commit.needs_bump else ""
        return f"* {scope}{linked(text)}"

    # As the changelog always has: by scope (a commit without one by its subject in its place), then text.
    def order(commit: Commit, text: str) -> tuple:
        return collate(commit.scope or text), collate(text)

    breaking = sorted((c for c in found if c.breaking), key=lambda c: order(c, c.breaking))
    if breaking:
        lines += ["", "### ⚠ BREAKING CHANGES", ""] + [scoped(c, c.breaking) for c in breaking]

    # Each commit goes under every app its scope names ("fix(kick,twitch): ..."), else under Shared.
    groups: dict[str, list[Commit]] = {slug: [] for slug in sorted(catalog, key=lambda s: collate(catalog[s].name))}
    groups[SHARED] = []
    for commit in found:
        slugs = [s for s in (part.strip().lower() for part in commit.scope.split(",")) if s in catalog]
        for slug in slugs or [SHARED]:
            groups[slug].append(commit)

    every_patch = tuple(sorted({name for app in catalog.values() for name in app.patches}))
    for slug, commits in groups.items():
        app = catalog.get(slug)
        sections = [(heading, [c for c in commits if c.type == kind and c.listed]) for kind, heading in SECTIONS]
        sections = [(heading, entries) for heading, entries in sections if entries]
        if not sections:
            continue
        lines += ["", f"### {app.name if app else SHARED}"]
        for heading, entries in sections:
            lines += ["", f"#### {heading}", ""]
            for c in sorted(entries, key=lambda c: collate(c.subject) if app else order(c, c.subject)):
                text = highlight(c.subject, app.patches if app else every_patch)
                entry = f"* {linked(text)}" if app else scoped(c, text)
                lines.append(f"{entry} ([{c.sha[:7]}]({url}/commit/{c.sha}))")
    return "\n".join(lines)


def manager_description(text: str) -> str:
    """The release notes as Manager shows them: without the commit links, which mean nothing there."""
    return re.sub(r" \(\[[0-9a-f]{7,}\]\([^)\s]*/commit/[0-9a-f]+\)\)", "", text)


def star_line(repo: str) -> str:
    """
    The last line of the notes Manager shows. Most people get Lurk through Manager and never see its page,
    so this is the one place that can say a star helps. The changelog and the GitHub release don't carry it.
    """
    return f"\n\n---\n\n⭐ Like Lurk? A star at https://github.com/{repo} helps other people find it."


def collate(text: str) -> tuple[str, str]:
    """A sort key that orders like JavaScript's localeCompare: letters ignore case, lowercase first."""
    return text.casefold(), text.swapcase()


def release_exists(repo: str, tag: str) -> bool:
    result = subprocess.run(["gh", "api", f"repos/{repo}/releases/tags/{tag}", "--silent"],
                            capture_output=True, text=True)
    if result.returncode == 0:
        return True
    if "HTTP 404" in result.stderr:
        return False
    sys.exit(f"Couldn't check for the {tag} release: {result.stderr.strip()}")


def latest_release(pre: str | None, head: str) -> tuple[str, Version, str] | None:
    """
    The newest release commit of this branch's kind (stable, or the `pre` pre-release), including one still
    needing stable finalization. Release commits of the other kind are skipped, since merges put them in
    both branches' logs: dev's pre-releases reach main with every merge, and stable releases reach dev
    with the backmerge, either of them possibly newer than the release to recover. A pre-release that a
    newer stable release in the log has superseded is not recovered.
    """
    newest_stable = None
    for line in git("log", "--format=%H%x1f%s", "-E", "--grep=^chore: Release v", head).splitlines():
        sha, subject = line.split("\x1f", 1)
        match = RELEASE_SUBJECT.fullmatch(subject)
        version = Version.parse(match.group(1)) if match else None
        if version is None:
            continue
        if version.pre != pre:
            if version.pre is None and newest_stable is None:
                newest_stable = version
            continue
        if pre is not None and newest_stable and newest_stable.order() > version.order():
            return None
        text = git("log", "-1", "--format=%b", sha)
        if not text:
            changelog = git("show", f"{sha}:CHANGELOG.md")
            text = re.split(r"\n(?=## )", changelog, maxsplit=1)[0].strip()
        return sha, version, text
    return None


# -------------------------------------------------------------------------------------------------
# Releasing


def verify_source() -> None:
    """Run the selected source's mandatory gate, including older recovery checkouts."""
    sha = git("rev-parse", "HEAD")
    if not (ROOT / "bin/test-host").is_file():
        raise HostVerificationError(f"{sha[:7]} has no bin/test-host; cannot verify or publish this source")
    print(f"Verifying release source {sha}", flush=True)
    try:
        run("bash", "bin/test-host")
    except SystemExit as error:
        raise HostVerificationError(f"Host verification failed for {sha[:7]}: {error}") from error


def build(version: Version, *tasks: str) -> Path:
    run("./gradlew", *tasks, ":patches:buildAndroid", "--no-daemon")
    mpp = LIBS / f"patches-{version}.mpp"
    if not mpp.is_file():
        sys.exit(f"The build made no {mpp.relative_to(ROOT)}")
    with zipfile.ZipFile(mpp) as bundle:
        names = bundle.namelist()
    if "classes.dex" not in names or not any(n.startswith("extensions/") and n.endswith(".mpe") for n in names):
        sys.exit(f"{mpp.name} has no classes.dex or extension: Manager couldn't use it")
    return mpp


def shelve(folder: Path, version: Version, source: str, text: str, mpp: Path, generated: list[str]) -> None:
    """Leaves a built release for the publishing job: its bundle, its notes and the files its commit changes."""
    shelf = folder / version.tag
    shutil.rmtree(shelf, ignore_errors=True)
    (shelf / "files").mkdir(parents=True)
    shutil.copyfile(mpp, shelf / mpp.name)
    for name in generated:
        shutil.copyfile(ROOT / name, shelf / "files" / name)
    (shelf / "notes.md").write_text(text, encoding="utf-8")
    # Last: without it the release counts as not built.
    (shelf / "source").write_text(source, encoding="utf-8")


def shelved(folder: Path, version: Version, source: str) -> Path:
    """The folder of a release the build job made from exactly the commit `source`."""
    shelf = folder / version.tag
    built = (shelf / "source").read_text(encoding="utf-8") if (shelf / "source").is_file() else None
    if built != source:
        made = f"was built from {built[:7]}" if built else "wasn't built"
        sys.exit(f"{version.tag} {made}, and {source[:7]} is what would be released: the build failed or the "
                 f"branch moved. Run the workflow again")
    return shelf


def publish(repo: str, version: Version, text: str, mpp: Path) -> None:
    flags = ["--prerelease", "--latest=false"] if version.pre else ["--latest"]
    command = ["gh", "release", "create", version.tag, str(mpp), "--repo", repo, "--verify-tag",
               "--title", version.tag, *flags]
    # gh deletes its draft when the upload fails, so trying again is safe.
    for attempt in range(1, 4):
        print("$", " ".join(command), "--notes ...", flush=True)
        if subprocess.run([*command, "--notes", text], cwd=ROOT).returncode == 0:
            return
        if attempt < 3:
            time.sleep(20 * attempt)
    sys.exit(f"Couldn't create the {version.tag} release; the next run publishes it")


def merged_back(sha: str) -> bool:
    return git_ok("fetch", "--quiet", "origin", f"+refs/heads/{BACKMERGE_BRANCH}:refs/remotes/origin/{BACKMERGE_BRANCH}") \
        and git_ok("merge-base", "--is-ancestor", sha, f"origin/{BACKMERGE_BRANCH}")


def finalize(repo: str, sha: str, version: Version, text: str, mpp: Path | None,
             progress: Progress) -> None:
    """Publish once, then complete the retryable stable backmerge."""
    if mpp is not None:
        publish(repo, version, text, mpp)
        progress.assets.append(mpp)
    if version.pre is None:
        backmerge(sha, text)


def finish_unpublished(repo: str, branch: str, pre: str | None, head: str, dry_run: bool,
                       progress: Progress, stage: Stage = Stage()) -> Path | None:
    """Recover publication and stable finalization independently, even without new commits."""
    pending = latest_release(pre, head)
    if not pending:
        return None
    sha, version, text = pending
    if release_exists(repo, version.tag):
        if stage.build_to:
            progress.pending = version.pre is None and not merged_back(sha)
        elif not dry_run:
            finalize(repo, sha, version, text, None, progress)
        return None
    print(f"{version.tag}: release commit {sha[:7]} has no GitHub release yet, publishing it", flush=True)
    if dry_run:
        print(f"\n{text}\n")
        return None
    tagged = git("rev-list", "-n", "1", version.tag, "--", check=False)
    if tagged and tagged != sha:
        sys.exit(f"{version.tag} points at {tagged[:7]}, not at its release commit {sha[:7]}")
    if stage.publish_from:
        mpp = shelved(stage.publish_from, version, sha) / f"patches-{version}.mpp"
    else:
        with restore_checkout():
            git("checkout", "--quiet", "--detach", sha)
            verify_source()
            mpp = build(version)
    if not tagged:
        # The next release counts from it, also in the job that only builds; the publishing job pushes it.
        git("tag", version.tag, sha)
    if stage.build_to:
        shelve(stage.build_to, version, sha, text, mpp, [])
        progress.pending = True
        return mpp
    if not tagged:
        git("push", "origin", f"refs/tags/{version.tag}")
    finalize(repo, sha, version, text, mpp, progress)
    return mpp


def write_files(repo: str, version: Version, text: str) -> None:
    properties = ROOT / "gradle.properties"
    content = properties.read_text(encoding="utf-8")
    content, count = re.subn(r"^version\s*=.*$", f"version = {version}", content, flags=re.M)
    properties.write_text(content if count else f"{content.rstrip()}\nversion = {version}\n", encoding="utf-8")

    changelog = ROOT / "CHANGELOG.md"
    existing = changelog.read_text(encoding="utf-8") if changelog.exists() else ""
    changelog.write_text(f"{text}\n\n{existing}" if existing.strip() else f"{text}\n", encoding="utf-8")

    now = datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%S")
    write_json(ROOT / "patches-bundle.json", {
        "created_at": now,
        "description": manager_description(text) + star_line(repo),
        "download_url": f"https://github.com/{repo}/releases/download/{version.tag}/patches-{version}.mpp",
        "signature_download_url": "",
        "version": str(version),
    })


def write_json(path: Path, data: dict) -> None:
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def backmerge(release: str, text: str) -> None:
    """
    Brings a stable release commit into dev: a fast-forward when dev has nothing newer, else a merge. The
    merge keeps dev's own generated files (its version and pre-release bundle) and adds the stable release
    to dev's changelog.
    """
    target = BACKMERGE_BRANCH
    with restore_checkout():
        if not git_ok("fetch", "--quiet", "origin", f"+refs/heads/{target}:refs/remotes/origin/{target}"):
            sys.exit(f"Couldn't fetch {target}; rerun to finish the stable backmerge")
        # Already merged (including an earlier successful retry): no new merge commit or push.
        if git_ok("merge-base", "--is-ancestor", release, f"origin/{target}"):
            return
        if git_ok("merge-base", "--is-ancestor", f"origin/{target}", release):
            git("push", "origin", f"{release}:refs/heads/{target}")
            return
        git("checkout", "--quiet", "-B", target, f"origin/{target}")
        try:
            git_ok(*AS_BOT, "merge", "--no-ff", "--no-commit", release)
            conflicted = git("diff", "--name-only", "--diff-filter=U").split()
            if not git_ok("rev-parse", "-q", "--verify", "MERGE_HEAD") or set(conflicted) - set(GENERATED):
                sys.exit(f"{STABLE_BRANCH} doesn't merge cleanly into {target}; merge it by hand, then rerun")
            # A generated path can merge cleanly when dev advanced only in source. Always
            # restore dev's complete generated state, then combine the changelog explicitly.
            git("restore", "--source=HEAD", "--staged", "--worktree", "--", *GENERATED)
            changelog = ROOT / "CHANGELOG.md"
            changelog.write_text(f"{text}\n\n{changelog.read_text(encoding='utf-8')}", encoding="utf-8")
            git("add", "--", *GENERATED)
            git(*AS_BOT, "commit", "--quiet", "--no-edit", "-m", f"chore: merge {STABLE_BRANCH} into {target}")
            git("push", "origin", f"HEAD:refs/heads/{target}")
        finally:
            if git_ok("rev-parse", "-q", "--verify", "MERGE_HEAD"):
                git("merge", "--abort")


def copied_without_history(head: str, source: str) -> str | None:
    """
    A commit of `source` whose files `head` has exactly, without having the commit: what a squash or
    rebase merge of `source` leaves behind. A merge commit or a fast-forward makes it an ancestor, and a
    commit made on `head` itself has other files, so neither is found.
    """
    if not git_ok("rev-parse", "--quiet", "--verify", f"{source}^{{commit}}"):
        return None
    tree = git("rev-parse", f"{head}^{{tree}}")
    for line in git("log", "--format=%H %T", f"{head}..{source}").splitlines():
        sha, other = line.split()
        if other == tree:
            return sha
    return None


def squashed_pull_request(head: str, source: str) -> str | None:
    """
    The commit a squash merge of the pull request from `source` left on `head`, also when conflicts were resolved
    in it and its files are no commit's of `source`. None once `source` was merged after it, which repairs it.
    """
    base = git("merge-base", head, source, check=False)
    for line in git("log", "--no-merges", "--format=%H %s", f"{source}..{head}", check=False).splitlines():
        sha, subject = line.split(" ", 1)
        if subject.startswith(PULL_REQUEST) and git("merge-base", sha, source, check=False) == base:
            return sha
    return None


def refuse_copied_history(head: str, dry_run: bool) -> None:
    """
    Stops a stable release from a squash or rebase merge of dev. Such a merge gives main dev's files
    under new commits: dev's commits and pre-release tags stay unreachable, so the notes and the version
    would come from the wrong history, and the backmerge would bring every already released commit back
    into dev as a new one.
    """
    source = BACKMERGE_BRANCH
    if not dry_run and not git_ok("fetch", "--quiet", "origin", f"+refs/heads/{source}:refs/remotes/origin/{source}"):
        print(f"::warning::Couldn't fetch {source} to check how it was merged into {STABLE_BRANCH}", flush=True)
    copied = copied_without_history(head, f"origin/{source}")
    squashed = None if copied else squashed_pull_request(head, f"origin/{source}")
    if copied is None and squashed is None:
        return
    message = (f"{STABLE_BRANCH}'s {squashed[:7]} is the pull request of {source} squashed into one commit, without "
               f"{source}'s own commits, so no stable release is made from it. Repair it with a merge commit: "
               f"git checkout {STABLE_BRANCH} && git pull && git merge --no-ff origin/{source}, keep "
               f"{STABLE_BRANCH}'s side of any conflict, and push. Then this workflow releases as usual. Merge "
               f"{source} into {STABLE_BRANCH} with \"Create a merge commit\" only.") if squashed else (f"{STABLE_BRANCH} has the files of {source}'s {copied[:7]} but not its commits: the pull request "
               f"was squashed or rebased instead of merged, so no stable release is made from it. Repair it "
               f"with a merge commit (it changes no file): git checkout {STABLE_BRANCH} && git pull && "
               f"git merge --no-ff {copied[:7]} && git push. Then this workflow releases as usual. "
               f"Merge {source} into {STABLE_BRANCH} with \"Create a merge commit\" only.")
    print(f"::error::{message}", flush=True)
    sys.exit(message)


def release(repo: str, branch: str, pre: str | None, head: str, dry_run: bool,
            progress: Progress, stage: Stage = Stage()) -> Path | None:
    """Publishes a new release when the commits since the last one call for it."""
    if pre is None:
        refuse_copied_history(head, dry_run)
    unparsed = strays(pre, head)
    if unparsed:
        # One line: an annotation ends at the first newline.
        print(f"::warning::{len(unparsed)} commit subject(s) since the last release are no conventional commits "
              f"(type(scope): text), so they don't release and aren't in the notes: {'; '.join(unparsed)}", flush=True)
    next_release = plan(pre, head)
    if next_release is None:
        print("No release: no feat, fix, perf, bump, revert or breaking commit since the last release")
        return None
    version, previous, found = next_release
    if version in tags():
        sys.exit(f"{version.tag} is already a tag outside this branch; delete it or merge its commit")
    text = notes(version, previous, found, datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%d"), repo)
    print(f"Releasing {version.tag} (after {previous.tag if previous else 'nothing'})\n\n{text}\n", flush=True)
    if dry_run:
        return None

    if git("status", "--porcelain", "--untracked-files=all", "--", *GENERATED):
        sys.exit("Generated release files have local changes; commit or stash them before releasing")
    original = git("rev-parse", "HEAD")
    if stage.publish_from:
        shelf = shelved(stage.publish_from, version, original)
        text = (shelf / "notes.md").read_text(encoding="utf-8")  # as in its CHANGELOG.md, also after midnight
    else:
        verify_source()
    try:
        if stage.publish_from:
            mpp = shelf / f"patches-{version}.mpp"
            for name in GENERATED:
                shutil.copyfile(shelf / "files" / name, ROOT / name)
        else:
            write_files(repo, version, text)
            mpp = build(version, "generatePatchesList")
            progress.built = True
            patch_list = ROOT / "patches-list.json"
            write_json(patch_list, {**json.loads(patch_list.read_text(encoding="utf-8")), "version": str(version)})
            run(sys.executable, ".github/scripts/generate_patches_readme.py", repo, branch, "patches-list.json", "README.md")
        if stage.build_to:
            shelve(stage.build_to, version, original, text, mpp, GENERATED)
            git("restore", f"--source={original}", "--staged", "--worktree", "--", *GENERATED)
            progress.pending = True
            return mpp

        git("add", *GENERATED)
        git(*AS_BOT, "commit", "--quiet", "-m", f"chore: Release {version.tag}", "-m", text)
    except BaseException:
        # Only clean paths owned by this release were changed above. Keep unrelated work and
        # staging intact, and allow the caller to restore a checkout with a different version.
        git("restore", f"--source={original}", "--staged", "--worktree", "--", *GENERATED)
        raise
    git("tag", version.tag)
    # Atomic: the branch never gets a release commit without its tag, or the other way round.
    if not git_ok("push", "--atomic", "origin", f"HEAD:refs/heads/{branch}", f"refs/tags/{version.tag}"):
        # The branch moved while this run worked, typically a stable release's back-merge into dev.
        # Drop the local release commit and tag, keep unrelated work, and plan again from the new tip:
        # when it already carries a release that supersedes this one there is nothing to publish.
        git("tag", "-d", version.tag)
        git("reset", "--quiet", "--soft", original)
        git("restore", f"--source={original}", "--staged", "--worktree", "--", *GENERATED)
        git("fetch", "--quiet", "--tags", "--force", "origin", f"+refs/heads/{branch}:refs/remotes/origin/{branch}")
        if plan(pre, f"origin/{branch}") is None:
            print(f"No release: origin/{branch} moved during the release and {version.tag} is superseded")
            return None
        sys.exit(f"origin/{branch} moved during the release; run the workflow again from its new tip")
    finalize(repo, git("rev-parse", "HEAD"), version, text, mpp, progress)
    return mpp


def output(**values: str) -> None:
    path = os.environ.get("GITHUB_OUTPUT")
    if path:
        with open(path, "a", encoding="utf-8") as file:
            for key, value in values.items():
                file.write(f"{key}<<EOF\n{value}\nEOF\n")


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__.split("\n\n")[0].strip())
    half = parser.add_mutually_exclusive_group()
    half.add_argument("--dry-run", action="store_true", help="print what would be published, change nothing")
    half.add_argument("--build-to", type=Path, metavar="DIR", help="check and build what is due into DIR, publish nothing")
    half.add_argument("--publish-from", type=Path, metavar="DIR", help="publish what is due from DIR, build nothing")
    parser.add_argument("--branch", default=os.environ.get("GITHUB_REF_NAME"), help="default: GITHUB_REF_NAME")
    args = parser.parse_args()

    branch = args.branch or git("rev-parse", "--abbrev-ref", "HEAD")
    stage = Stage(args.build_to and args.build_to.resolve(), args.publish_from and args.publish_from.resolve())
    if branch != STABLE_BRANCH and branch not in PRERELEASE_BRANCHES:
        print(f"No releases from {branch}")
        Progress().write_output(stage)
        return
    pre = PRERELEASE_BRANCHES.get(branch)
    repo = repository()

    progress = Progress()
    try:
        # Both release and recovery/backmerge commits consume the index. Refuse
        # staged local work before any checkout or mutation can include it.
        if not args.dry_run and not git_ok("diff", "--cached", "--quiet"):
            sys.exit("The index has local changes; commit or stash them before releasing")
        with restore_checkout() if not args.dry_run else nullcontext():
            if args.dry_run:
                head = f"origin/{branch}"
            else:
                # A waiting run releases the latest branch, including a prior release commit.
                git("fetch", "--quiet", "--tags", "--force", "origin", f"+refs/heads/{branch}:refs/remotes/origin/{branch}")
                git("checkout", "--quiet", "-B", branch, f"origin/{branch}")
                head = "HEAD"

            # A recovery failure mustn't hold up a newer release, but the run still fails.
            unfinished = None
            try:
                finish_unpublished(repo, branch, pre, head, args.dry_run, progress, stage)
            except HostVerificationError:
                raise
            except SystemExit as error:
                unfinished = error
                print(f"::error::{error}", flush=True)
            release(repo, branch, pre, head, args.dry_run, progress, stage)
            if unfinished:
                sys.exit(1)
    finally:
        progress.write_output(stage)


if __name__ == "__main__":
    main()
