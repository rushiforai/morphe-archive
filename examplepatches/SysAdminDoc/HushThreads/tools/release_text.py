"""Release text for HushThreads, in the shape the shared Hush release driver asks every repo for.

  py -3.13 tools/release_text.py cut --version 0.0.21 [--date 2026-12-30] [--intro FILE]
  py -3.13 tools/release_text.py guide
  py -3.13 tools/release_text.py github-notes --version 0.0.21 --intro FILE --out FILE
  py -3.13 tools/release_text.py index --version 0.0.21 --created 2026-12-30T17:03:42
        --readme-summary FILE --bundle-summary FILE [--device-line TEXT] [--facts-check=BUNDLE]
  py -3.13 tools/release_text.py signed --version 0.0.21 [--bundle FILE]
  py -3.13 tools/release_text.py description --version 0.0.21 --current FILE --out FILE

The driver calls the first four in that order (guide right after the patch list is regenerated).
Every one of them runs the code in scripts/release/release_text.py, the staged driver's text
step, so both ways of releasing write the same text and the release facts check reads either the
same way.

cut is the staged cut: the dated CHANGELOG heading, gradle.properties, the README badge and the
release check test's User-Agent. --intro checks the GitHub notes' opening paragraphs now, so
publish can't refuse them after the walk.

guide has no developer guide to sync, so it writes the README's latest-release line, the step the
staged driver ran right after the patch list.

github-notes is the staged notes, with the Update steps written from the catalog: the Manager
floor, the Threads build, the patches Manager leaves out by default and, when the build moved,
the last release for the old one.

index is the staged index, with --bundle-summary as the description's summary. The README
summary and the device line are accepted and left out: the description says what to patch and
how, never how the release was checked. With --facts-check it then runs
scripts/validate-release-facts.ps1 against the published bundle, as the staged index stage did
before its commit, so a failure stops the release before the index is committed or pushed.

signed and description are the staged commands of those names, for the release profile.
"""

from __future__ import annotations

import argparse
import importlib.util
import json
import re
import shutil
import subprocess
import sys
from pathlib import Path
from typing import NoReturn
from urllib.parse import quote

sys.stdout.reconfigure(encoding="utf-8", errors="replace")

ROOT = Path(__file__).resolve().parents[1]
_SPEC = importlib.util.spec_from_file_location("hushthreads_staged_release_text",
                                               ROOT / "scripts" / "release" / "release_text.py")
staged = importlib.util.module_from_spec(_SPEC)
_SPEC.loader.exec_module(staged)


def fail(message: str) -> NoReturn:
    raise SystemExit(f"[release] {message}")


def check_intro(text: str) -> str:
    """The notes' opening paragraphs, held to what the staged notes refuse in them."""
    intro = text.strip()
    if not intro:
        fail("the intro is empty")
    if re.search(r"^#{1,2} ", intro, re.MULTILINE):
        fail("the intro has a heading of its own, and the notes add those")
    floor = staged.manager_floor()
    named = sorted(set(staged.MANAGER_NAMED.findall(intro)) - {floor})
    if named:
        fail(f"the intro names Morphe Manager {', '.join(named)} or newer, but the catalog pins {floor}")
    if any(dash in intro for dash in staged.DASHES):
        fail("the intro has an em or en dash")
    return intro


def repository() -> str:
    """The GitHub repository patches-bundle.json points Manager at."""
    url = str(json.loads(staged.read(staged.here("patches-bundle.json"))).get("download_url") or "")
    match = re.match(r"^https://github\.com/([^/\s]+/[^/\s]+)/releases/download/", url)
    if not match:
        fail(f"patches-bundle.json's download_url names no GitHub repository: {url}")
    return match.group(1)


def previous_release() -> tuple[str, str] | None:
    """The release the index still points at while this one publishes, and its Threads build."""
    bundle = json.loads(staged.read(staged.here("patches-bundle.json")))
    target = re.search(r"\bfor Threads (\d+(?:\.\d+)+) \(", str(bundle.get("description") or ""))
    version = str(bundle.get("version") or "").lstrip("v")
    if not target or not staged.VERSION.match(version):
        return None
    return version, target.group(1)


def update_steps(version: str) -> str:
    """The notes' Update steps, the five every HushThreads release gives, from the catalog."""
    info = staged.catalog()
    target = info["targets"][0]
    floor = staged.manager_floor()
    patches = json.loads(staged.read(staged.here("patches-list.json")))["patches"]
    left_out = sorted(str(patch["name"]) for patch in patches if patch.get("use") is False)
    slug = repository()
    get = f"2. Get Threads {target} from APKMirror, the build that matches your phone, and patch that."
    previous = previous_release()
    if previous and previous[0] != version and previous[1].split(".")[0] != target.split(".")[0]:
        get += f" v{previous[0]} was the last release for Threads {previous[1].split('.')[0]}."
    steps = [
        f"1. You need [Morphe Manager](https://github.com/MorpheApp/morphe-manager) {floor} or newer. If HushThreads "
        f"is already one of your patch sources, Manager shows {version} once it refreshes. If it isn't, add it: "
        f"https://morphe.software/add-source?github={quote(slug, safe='')}",
        get,
    ]
    if left_out:
        steps.append("3. Manager's default selection has every patch except "
                     + staged.spoken([f"`{name}`" for name in left_out]) + ". Turn on Expert mode if you want any of those.")
    steps.append(f"{len(steps) + 1}. Patch with the Morphe Manager signing key you used last time. That's what lets the "
                 "update install over your patched Threads and keep your data and your login. Coming from the stock "
                 "Threads, uninstall it first, or patch with `Change package name` to keep both.")
    steps.append(f"{len(steps) + 1}. On a fresh install, sign in with your Instagram username and password.")
    return ("\n".join(steps) + "\n\nThe `.mpp` download is a patch bundle, not a Threads APK. "
            f"[Installation instructions](https://github.com/{slug}#install).")


def cut(args) -> None:
    if args.intro:
        check_intro(staged.read(Path(args.intro)))
    staged.cut(argparse.Namespace(version=args.version, date=args.date))


def guide(args) -> None:
    staged.readme(argparse.Namespace(version=staged.source_version()))


def github_notes(args) -> None:
    intro = check_intro(staged.read(Path(args.intro)))
    out = Path(args.out)
    parts = out.parent / f"{out.stem}-parts"
    parts.mkdir(parents=True, exist_ok=True)
    intro_file, update_file = parts / "intro.md", parts / "update.md"
    staged.write(intro_file, intro + "\n")
    staged.write(update_file, update_steps(args.version) + "\n")
    staged.notes(argparse.Namespace(version=args.version, intro=str(intro_file), update=str(update_file), out=str(out)))


def facts_check(version: str, bundle: str) -> None:
    """The release facts against the published bundle, the staged index stage's last check."""
    shell = shutil.which("pwsh")
    if not shell:
        fail("PowerShell 7 (pwsh) isn't on PATH, and the release facts check runs in it")
    receipt = ROOT / f"release-receipt-{version}.json"
    if not receipt.is_file():
        fail(f"there's no {receipt.name} in {ROOT}, and the published release facts check reads it")
    command = [shell, "-NoProfile", "-File", str(ROOT / "scripts" / "validate-release-facts.ps1"), "-Root", str(ROOT),
               "-VerifyPublishedAsset", "-ArtifactPath", str(Path(bundle).resolve()), "-Receipt", str(receipt)]
    print("[release] release facts against the published assets", flush=True)
    if subprocess.run(command, stdin=subprocess.DEVNULL).returncode != 0:
        fail("the published release facts check failed (above), so the index wasn't committed")


def index(args) -> None:
    staged.index(argparse.Namespace(version=args.version, created=args.created, summary=args.bundle_summary))
    if args.facts_check:
        facts_check(args.version, args.facts_check)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    commands = parser.add_subparsers(dest="command", required=True)
    command = commands.add_parser("cut")
    command.add_argument("--version", required=True)
    command.add_argument("--date")
    command.add_argument("--intro", help="the GitHub notes' opening paragraphs, checked now so publish can't refuse them")
    command.set_defaults(run=cut)
    command = commands.add_parser("guide")
    command.add_argument("--date")
    command.set_defaults(run=guide)
    command = commands.add_parser("github-notes")
    for name in ("--version", "--intro", "--out"):
        command.add_argument(name, required=True)
    command.set_defaults(run=github_notes)
    command = commands.add_parser("index")
    for name in ("--version", "--created", "--readme-summary", "--bundle-summary"):
        command.add_argument(name, required=True)
    command.add_argument("--device-line", default="")
    command.add_argument("--facts-check", metavar="BUNDLE",
                         help="run the published release facts check against this bundle after writing the index")
    command.set_defaults(run=index)
    command = commands.add_parser("signed")
    command.add_argument("--version", required=True)
    command.add_argument("--bundle")
    command.set_defaults(run=staged.signed)
    command = commands.add_parser("description")
    for name in ("--version", "--current", "--out"):
        command.add_argument(name, required=True)
    command.set_defaults(run=staged.description)
    args = parser.parse_args()
    args.run(args)


if __name__ == "__main__":
    main()
