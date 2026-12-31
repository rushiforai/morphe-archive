"""Release text for HushTelegram, in the shape the shared Hush release driver asks every repo for.

  py -3.13 tools/release_text.py cut --version 0.0.30 [--date 2026-12-30] [--intro FILE]
  py -3.13 tools/release_text.py guide
  py -3.13 tools/release_text.py github-notes --version 0.0.30 --intro FILE --out FILE [--install FILE]
  py -3.13 tools/release_text.py index --version 0.0.30 --created 2026-12-30T17:03:42
        --readme-summary FILE --bundle-summary FILE [--device-line TEXT] [--runtime N] [--patch N]

The driver calls them in that order (guide right after cut). They keep the rules the staged
release's text had (scripts/release/release-text.ps1):

cut turns "## Unreleased" into "## <version> (<date>)", less the "Working version X.Y.Z." line source
preparation uses. Every bullet has to be one line under ### Added, ### Changed or ### Fixed, since
Morphe Manager reads a scoped bullet one line at a time and the notes sort by those groups, and
there has to be at least one. No new Unreleased heading goes above it: the next change adds one.
The README's version badge and its alt text take the version. --intro holds the notes' opening
paragraph to the notes' rules now, so publish can't refuse it after the walk.

guide syncs no developer guide (HushTelegram keeps none). The driver runs it once gradle.properties
has the version and the catalog is regenerated, so it points the README's latest release sentence
at the version from there, with the regenerated catalog's patch count and Telegram builds, as the
staged release's prepare did. The facts check lets the sentence name the source's version before
it's published.

github-notes lays the GitHub release out like every Hush repository's: the intro, the version's
bullets less the **Tooling:** ones under New in this release, Fixes and Other changes, a link to the
CHANGELOG, How to update and a line on the .mpp. Each bullet keeps its CHANGELOG words, less its
scope, with bold names in backticks. How to update is written from the catalog, the version pins
and the signing key, or taken from --install. An em or en dash anywhere refuses the notes.

index writes patches-bundle.json: the facts (version, both Telegram builds, the patch count, Plus
Messenger's share), the bundle summary, the test counts and the walk, the Manager floor, then the
version's bullets less the Tooling ones under "### What's new", which Manager lists for the release
a phone is on. The test counts come from this checkout's JUnit results (or --runtime and --patch),
read the way validate-release-facts.ps1 reads them. It also points the bug form's version
placeholder at the release and writes the README's latest release sentence again, which leaves it
as guide wrote it on a cut that went through the driver. That keeps README.md out of the index
push, so its pre-push hook checks the release facts without running the test suites again. The README sentence
keeps its fixed form, so the readme summary is accepted and left out.

Copyright 2026 HushTelegram contributors. https://github.com/SysAdminDoc/HushTelegram
GPL-3.0-only.
"""

from __future__ import annotations

import argparse
import base64
import datetime
import hashlib
import json
import re
import sys
import xml.etree.ElementTree as ElementTree
from pathlib import Path
from typing import NoReturn

ROOT = Path(__file__).resolve().parents[1]
REPOSITORY = "SysAdminDoc/HushTelegram"
VERSION = re.compile(r"^\d+\.\d+\.\d+$")
WEB = "org.telegram.messenger.web"
PLAY = "org.telegram.messenger"
# The "### " groups a version's section sorts its bullets under, and the heading each gets in the
# GitHub notes, in the order the notes list them.
GROUPS = {"Added": "New in this release", "Fixed": "Fixes", "Changed": "Other changes"}
TOOLING = "* **Tooling:**"
DASHES = re.compile("[^\n]*[\u2013\u2014][^\n]*")
BUG_FORM_PLACEHOLDER = re.compile(
    r"^([ \t]*placeholder: )HushTelegram \d+\.\d+\.\d+ on Telegram \d+(?:\.\d+)*[ \t]*$", re.MULTILINE)
LATEST_RELEASE = re.compile(r"^The latest release is \[v\d+\.\d+\.\d+\]\([^)\s]+\).*$", re.MULTILINE)
# The JUnit results validate-release-facts.ps1 holds the description's counts to.
RUNTIME_RESULTS = ("extensions/telegram/build/test-results/testDebugUnitTest",)
PATCH_RESULTS = ("patches/build/test-results/test", "patches/build/test-results/fixtureTest")


class ReleaseTextError(Exception):
    """Text that breaks a rule the release holds it to."""


def fail(message: str) -> NoReturn:
    raise SystemExit(f"[release] {message}")


def read(path: Path) -> str:
    return path.read_text(encoding="utf-8").replace("\r\n", "\n")


def write(path: Path, text: str) -> None:
    path.write_text(text, encoding="utf-8", newline="\n")


def version_key(version: str) -> tuple[int, ...]:
    return tuple(int(part) for part in version.split("."))


# --- the CHANGELOG ---------------------------------------------------------------------------------

def changelog_section(text: str, name: str) -> dict | None:
    """The "## <name>" section, name being a version or Unreleased: its heading, its date if it has
    one, its body up to the next level-two heading, and where the whole section starts and ends."""
    heading = re.search(rf"^## {re.escape(name)}(?: \((\d{{4}}-\d{{2}}-\d{{2}})\))?[ \t]*(?:\n|\Z)", text,
                        re.MULTILINE)
    if not heading:
        return None
    body_start = heading.end()
    following = re.search(r"^## ", text[body_start:], re.MULTILINE)
    body_end = body_start + following.start() if following else len(text)
    return {"heading": heading.group(0).rstrip("\n").rstrip(), "date": heading.group(1),
            "body": text[body_start:body_end], "start": heading.start(), "end": body_end}


def changelog_bullets(body: str) -> list[str]:
    """A section body's "* " bullets, in order. A bullet that runs onto a second line is refused:
    Morphe Manager reads a scoped bullet one line at a time and drops the rest."""
    found = []
    previous_was_bullet = False
    for line in body.split("\n"):
        if line.startswith("* "):
            found.append(line.rstrip())
            previous_was_bullet = True
            continue
        if previous_was_bullet and line.strip():
            raise ReleaseTextError(f"A CHANGELOG bullet runs onto a second line. Join it into one line: {line}")
        previous_was_bullet = False
    return found


def changelog_groups(body: str) -> dict[str, list[str]]:
    """The bullets by the ### Added, ### Changed or ### Fixed heading above each, groups in GROUPS
    order and bullets in CHANGELOG order. A bullet above every group heading, or under any other
    "### " heading, is refused, since the notes would have nowhere to put it."""
    found: dict[str, list[str]] = {}
    group = None
    for line in body.split("\n"):
        heading = re.match(r"^###\s+(.+?)\s*$", line)
        if heading:
            group = heading.group(1)
            if group not in GROUPS:
                raise ReleaseTextError(f'The CHANGELOG section has a "### {group}" heading. Sort its bullets under '
                                       "### Added, ### Changed or ### Fixed.")
            continue
        if not line.startswith("* "):
            continue
        if not group:
            raise ReleaseTextError("A CHANGELOG bullet sits above the section's ### Added, ### Changed and ### Fixed "
                                   f"headings. Put it under one: {line}")
        found.setdefault(group, []).append(line.rstrip())
    return {name: found[name] for name in GROUPS if name in found}


def notes_bullet(bullet: str) -> str:
    """A CHANGELOG bullet the way the GitHub notes show it: "- " and its text, without the
    "**Telegram:**" or "**Tooling:**" scope Manager needs, and each bold name in backticks."""
    text = re.sub(r"^\* \*\*[^*]+:\*\* ", "", bullet, count=1)
    return "- " + re.sub(r"\*\*([^*]+)\*\*", r"`\1`", text)


def cut_changelog(text: str, version: str, date: str) -> tuple[str, str]:
    """The CHANGELOG with Unreleased released as "## <version> (<date>)", and what happened. Once the
    heading is there it changes nothing and says so."""
    if not VERSION.match(version):
        raise ReleaseTextError(f"{version} isn't a version like 0.0.12.")
    if not re.fullmatch(r"\d{4}-\d{2}-\d{2}", date):
        raise ReleaseTextError(f"{date} isn't a date like 2026-10-09.")
    released = changelog_section(text, version)
    if released:
        if not released["date"]:
            raise ReleaseTextError(f'The CHANGELOG has a {version} heading with no date. Make it "## {version} ({date})".')
        return text, f"the CHANGELOG already has {released['heading']}"
    unreleased = changelog_section(text, "Unreleased")
    if not unreleased:
        raise ReleaseTextError('The CHANGELOG has no "## Unreleased" section to release.')
    marker = re.compile(rf"^Working version {re.escape(version)}\.\s*$")
    body = "\n".join(line for line in unreleased["body"].split("\n") if not marker.search(line)).strip("\n")
    found = changelog_bullets(body)
    if not found:
        raise ReleaseTextError("The Unreleased section has no bullets to release.")
    changelog_groups(body)
    heading = f"## {version} ({date})"
    rest = text[unreleased["end"]:]
    cut = text[:unreleased["start"]] + f"{heading}\n\n{body}\n" + (f"\n{rest}" if rest else "")
    return cut, f"{len(found)} bullets under {heading}"


def dated_section(changelog: str, version: str) -> dict:
    section = changelog_section(changelog, version)
    if not section or not section["date"]:
        raise ReleaseTextError(f"The CHANGELOG has no dated {version} section. Run the cut first.")
    return section


def missing_bullets(changelog: str, version: str, notes: str) -> list[str]:
    """The version's bullets, less the Tooling ones, that the notes don't carry word for word."""
    section = changelog_section(changelog, version)
    if not section:
        raise ReleaseTextError(f"The CHANGELOG has no {version} section.")
    lines = {line.rstrip() for line in notes.replace("\r\n", "\n").split("\n")}
    return [bullet for bullet in changelog_bullets(section["body"])
            if not bullet.startswith(TOOLING) and notes_bullet(bullet) not in lines]


def check_dashes(text: str, what: str) -> None:
    dash = DASHES.search(text)
    if dash:
        raise ReleaseTextError(f"{what} carries an em or en dash. Reword it: {dash.group(0)}")


def release_notes(changelog: str, version: str, intro: str, install: str, repository: str = REPOSITORY) -> str:
    """The GitHub release notes. The notes are for the people patching Telegram, so the
    development-only Tooling bullets stay in the CHANGELOG."""
    section = dated_section(changelog.replace("\r\n", "\n"), version)
    if not changelog_bullets(section["body"]):
        raise ReleaseTextError(f"The {version} section has no bullets.")
    groups = changelog_groups(section["body"])
    parts = [intro.replace("\r\n", "\n").strip()]
    for group, items in groups.items():
        shipped = [bullet for bullet in items if not bullet.startswith(TOOLING)]
        if not shipped:
            continue
        parts.append(GROUPS[group])
        parts.extend(notes_bullet(bullet) for bullet in shipped)
    parts += [
        f"The [changelog](https://github.com/{repository}/blob/main/CHANGELOG.md) has every earlier release too.",
        "How to update", install.replace("\r\n", "\n").strip(),
        f"The `.mpp` download is a patch bundle, not a Telegram APK. [Installation instructions](https://github.com/{repository}#install)."]
    notes = "\n\n".join(parts) + "\n"
    check_dashes(notes, "The release notes")
    missing = missing_bullets(changelog, version, notes)
    if missing:
        raise ReleaseTextError(f"The notes left out {len(missing)} of the section's bullets.")
    return notes


def manager_changes(changelog: str, version: str) -> str:
    """"### What's new" and every bullet of the version's section but the Tooling ones, word for
    word, or nothing when the section has only Tooling bullets."""
    section = dated_section(changelog.replace("\r\n", "\n"), version)
    shipped = [bullet for bullet in changelog_bullets(section["body"]) if not bullet.startswith(TOOLING)]
    return "### What's new\n\n" + "\n".join(shipped) if shipped else ""


def previous_release(changelog: str, version: str) -> str | None:
    """The newest dated version below this one."""
    older = [found for found in re.findall(r"^## (\d+\.\d+\.\d+) \(\d{4}-\d{2}-\d{2}\)", changelog, re.MULTILINE)
             if version_key(found) < version_key(version)]
    return max(older, key=version_key) if older else None


# --- the catalog and the pins ----------------------------------------------------------------------

def catalog_targets(catalog: dict) -> tuple[list[dict], list[dict]]:
    """The packages every patch declares and the ones only some do (Plus Messenger), each with its
    versions newest first, the version codes each is pinned to and the patches that declare it."""
    patches = catalog.get("patches") or []
    if not patches:
        raise ReleaseTextError("patches-list.json lists no patches.")
    packages: dict[str, dict] = {}
    for patch in patches:
        for package, versions in (patch.get("compatiblePackages") or {}).items():
            entry = packages.setdefault(package, {"package": package, "versions": set(), "codes": {}, "patches": []})
            entry["versions"].update(str(version) for version in versions or [])
            entry["patches"].append(patch["name"])
        for app in patch.get("compatibility") or []:
            entry = packages.get(app.get("packageName"))
            if entry is None:
                continue
            for target in app.get("targets") or []:
                codes = entry["codes"].setdefault(str(target.get("version")), set())
                codes.update(str(code) for code in (target.get("versionCodes") or {}).values())
    full, partial = [], []
    for entry in sorted(packages.values(), key=lambda e: (e["package"] != WEB, e["package"])):
        entry["versions"] = sorted(entry["versions"], key=version_key, reverse=True)
        entry["codes"] = {version: sorted(codes) for version, codes in entry["codes"].items()}
        (full if len(entry["patches"]) == len(patches) else partial).append(entry)
    if not full:
        raise ReleaseTextError("No package is declared by every patch in patches-list.json.")
    return full, partial


def target_of(targets: list[dict], package: str) -> dict:
    found = [target for target in targets if target["package"] == package]
    if len(found) != 1:
        raise ReleaseTextError(f"patches-list.json doesn't declare {package} for every patch.")
    return found[0]


def newest_code(target: dict) -> str:
    codes = target["codes"].get(target["versions"][0]) or []
    if not codes:
        raise ReleaseTextError(f"patches-list.json pins {target['package']} {target['versions'][0]} to no version code.")
    return " or ".join(codes)


def version_pin(root: Path, name: str) -> str:
    match = re.search(rf'^{re.escape(name)} = "(\d+(?:\.\d+)+)"', read(root / "gradle/libs.versions.toml"), re.MULTILINE)
    if not match:
        raise ReleaseTextError(f"gradle/libs.versions.toml pins no {name}.")
    return match.group(1)


def signer_fingerprint(root: Path) -> str:
    """The bundle signer as Morphe Manager shows it: the first eight bytes of the public key's
    SHA-256, in groups of two."""
    key = read(root / "morphe-signing.pub").strip()
    if not re.fullmatch(r"[A-Za-z0-9+/]{43}=", key):
        raise ReleaseTextError(f"morphe-signing.pub isn't a Base64 Ed25519 public key: {key}")
    digest = hashlib.sha256(base64.b64decode(key)).hexdigest()[:16]
    return " ".join(digest[at:at + 4] for at in range(0, 16, 4))


def builds_sentence(web: dict, play: dict) -> tuple[str, str]:
    """What the release patches, for the Manager description, and the README's Telegram words."""
    web_version, play_version = web["versions"][0], play["versions"][0]
    if web_version == play_version:
        return (f"targets Telegram {web_version}, both telegram.org's build ({WEB}, version code {newest_code(web)}) "
                f"and the Google Play build ({PLAY}, version code {newest_code(play)})",
                f"Telegram {web_version} from Google Play and telegram.org")
    return (f"targets Telegram {web_version} from telegram.org ({WEB}, version code {newest_code(web)}) and the "
            f"Google Play build {play_version} ({PLAY}, version code {newest_code(play)})",
            f"Telegram {web_version} from telegram.org and {play_version} from Google Play")


def install_steps(root: Path, catalog: dict, changelog: str, version: str) -> str:
    """How to update, from the catalog, the version pins, the signing key and the CHANGELOG."""
    full, partial = catalog_targets(catalog)
    web, play = target_of(full, WEB), target_of(full, PLAY)
    web_version, play_version = web["versions"][0], play["versions"][0]
    floor, patcher = version_pin(root, "manager-floor"), version_pin(root, "morphe-patcher")
    steps = [
        f"Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager) {floor} or newer. Older Managers "
        f"won't load this bundle, since it's built on Morphe patcher {patcher}.",
        "Add HushTelegram as a patch source: https://morphe.software/add-source?github=SysAdminDoc%2FHushTelegram. "
        f"If you already have it, refresh the source. Morphe Manager shows it as signed by {signer_fingerprint(root)}.",
    ]
    apkmirror = "[APKMirror](https://www.apkmirror.com/apk/telegram-fz-llc/telegram/)"
    download = "[Download button](https://telegram.org/android)"
    if web_version == play_version:
        get = (f"Get Telegram {web_version}. From Google Play that's `{PLAY}` with version code {newest_code(play)}, "
               f"which {apkmirror} carries too. telegram.org's build is `{WEB}` with version code {newest_code(web)}, "
               f"from the {download}. Once telegram.org moves past {web_version}, Telegram's own "
               "[Telegram APKs for Android](https://t.me/TAndroidAPK) channel still has this one.")
        patch = f"Patch {web_version}"
    else:
        get = (f"Get Telegram {play_version} from Google Play (`{PLAY}`, version code {newest_code(play)}), which "
               f"{apkmirror} carries too, or Telegram {web_version} from telegram.org's {download} (`{WEB}`, version "
               f"code {newest_code(web)}). Telegram's own [Telegram APKs for Android](https://t.me/TAndroidAPK) "
               "channel keeps both once they move on.")
        patch = "Patch the build above"
    for plus in partial:
        get += f" Plus Messenger users need {plus['versions'][0]} (version code {newest_code(plus)})."
    steps.append(get + " The patched app needs Android 9 or newer.")
    previous = previous_release(changelog, version)
    coming = f"Coming from {previous}? " if previous else ""
    steps += [
        f"{coming}{patch} and install it over your current HushTelegram with the same Morphe Manager signing key. "
        "Your settings and chats stay. New to HushTelegram? Uninstall the stock Telegram first, since Android won't put "
        "a patched app over one signed with a different key. Your chats come back when you sign in, but secret chats "
        "don't. Back up Morphe Manager's signing key after your first patch. You'll need it for every update.",
        "If Telegram turns down your login code with `API_ID_PUBLISHED_FLOOD`, it's refusing the public API ID that "
        "ships with any patched build. Register your own app at [my.telegram.org/apps](https://my.telegram.org/apps), "
        "using only letters and numbers in the short name. If the site answers `Too many attempts`, it's usually "
        "reacting to a VPN, so try again with the VPN off or from another network. Then tap **Enter your API ID** in "
        "Telegram's message and type its `App api_id` and `App api_hash`. Keep both values private.",
        "Want HushTelegram's own icon, or Telegram's logo in white on the black launch screen? Turn on Expert mode in "
        "Morphe Manager and pick `HushTelegram icon and name` or `Black and white launch logo` before you patch.",
        "To change HushTelegram's switches, open Telegram's Settings and tap HushTelegram settings, or press and hold "
        "the Telegram title at the top of your chat list.",
    ]
    return "\n".join(f"{number}. {step}" for number, step in enumerate(steps, 1))


# --- the index -------------------------------------------------------------------------------------

def count_results(root: Path, folders: tuple[str, ...], what: str) -> int:
    """The test cases in the JUnit files under the folders, held to no failures, errors or skips."""
    total = 0
    files = [file for folder in folders for file in sorted((root / folder).glob("*.xml"))]
    if not files:
        raise ReleaseTextError(f"No {what} test results in {', '.join(folders)}. The release's test step writes them.")
    for file in files:
        suite = ElementTree.parse(file).getroot()
        for field in ("failures", "errors", "skipped"):
            if int(suite.get(field) or 0):
                raise ReleaseTextError(f"{file.name} has {field}={suite.get(field)}, so its count can't be quoted.")
        total += len(suite.findall("testcase"))
    return total


def manager_index(version: str, created: str, description: str, public_key: str | None,
                  repository: str = REPOSITORY) -> str:
    """patches-bundle.json: its five keys in the order the file has always kept them, then
    public_key. created_at is the publish time in UTC with no Z, which is how Manager wants it."""
    if public_key and not re.fullmatch(r"[A-Za-z0-9+/]{43}=", public_key):
        raise ReleaseTextError(f"{public_key} isn't a Base64 Ed25519 public key.")
    if not VERSION.match(version):
        raise ReleaseTextError(f"{version} isn't a version like 0.0.12.")
    if not re.fullmatch(r"\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}", created):
        raise ReleaseTextError(f"created_at is the UTC publish time with no Z, like 2026-10-08T23:35:35, not {created}.")
    text = description.replace("\r\n", "\n").strip()
    if not text:
        raise ReleaseTextError("The Manager description is empty.")
    url = f"https://github.com/{repository}/releases/download/v{version}/patches-{version}.mpp"
    fields = [("created_at", created), ("description", text), ("download_url", url),
              ("signature_download_url", ""), ("version", version)]
    if public_key:
        fields.append(("public_key", public_key))
    body = ",\n".join(f"  {json.dumps(key)}: {json.dumps(value, ensure_ascii=False)}" for key, value in fields)
    return "{\n" + body + "\n}\n"


def bug_form_version(text: str, version: str, telegram_version: str) -> str:
    """The bug form with its "HushTelegram X on Telegram Y" placeholder on the release. There has to
    be exactly one."""
    found = len(BUG_FORM_PLACEHOLDER.findall(text))
    if found != 1:
        raise ReleaseTextError(f'The bug form has {found} "HushTelegram X on Telegram Y" placeholders, not one.')
    return BUG_FORM_PLACEHOLDER.sub(lambda m: f"{m.group(1)}HushTelegram {version} on Telegram {telegram_version}", text)


def undash(text: str) -> str:
    return re.sub(r"\s*[\u2013\u2014]\s*", ", ", text)


def manager_description(catalog: dict, version: str, summary: str, runtime: int, patch: int, device_line: str,
                        floor: str, changes: str) -> str:
    full, partial = catalog_targets(catalog)
    web, play = target_of(full, WEB), target_of(full, PLAY)
    count = len(catalog["patches"])
    targets, _ = builds_sentence(web, play)
    facts = f"HushTelegram v{version} {targets}, with {count} patches."
    for plus in partial:
        facts += f" Plus Messenger {plus['versions'][0]} takes {len(plus['patches'])} of them."
    tested = f"Before release, {runtime} runtime tests passed and {patch} patch tests passed."
    if device_line.strip():
        tested += " " + device_line.strip()
    paragraphs = [facts, undash(summary.strip()), tested, f"Needs Morphe Manager {floor} or newer."]
    text = "\n\n".join(part for part in paragraphs if part)
    return text + (f"\n\n{changes}" if changes else "")


def latest_release_line(readme: str, version: str, count: int, telegram_words: str, floor: str) -> str:
    sentence = (f"The latest release is [v{version}](https://github.com/{REPOSITORY}/releases/tag/v{version}), with "
                f"{count} patches for {telegram_words}. It needs Morphe Manager {floor} or newer. What changed in each "
                "version is in the [changelog](CHANGELOG.md).")
    new, swapped = LATEST_RELEASE.subn(lambda _: sentence, readme, count=1)
    if swapped != 1:
        raise ReleaseTextError("README.md has no line starting \"The latest release is [vX.Y.Z](...)\" to point at "
                               "the release.")
    return new


def readme_for_release(readme: str, catalog: dict, version: str) -> str:
    """The README's latest release sentence for this version, from the catalog and the Manager floor."""
    full, _ = catalog_targets(catalog)
    _, telegram_words = builds_sentence(target_of(full, WEB), target_of(full, PLAY))
    return latest_release_line(readme, version, len(catalog["patches"]), telegram_words,
                               version_pin(ROOT, "manager-floor"))


# --- the commands ----------------------------------------------------------------------------------

def cut(args) -> None:
    date = args.date or datetime.datetime.now().astimezone().date().isoformat()
    changelog_path = ROOT / "CHANGELOG.md"
    text, said = cut_changelog(read(changelog_path), args.version, date)
    if args.intro:
        check_dashes(read(Path(args.intro)), "The notes' intro")
    write(changelog_path, text)
    readme_path = ROOT / "README.md"
    readme = read(readme_path)
    readme, badges = re.subn(r"badge/version-\d+\.\d+\.\d+-", f"badge/version-{args.version}-", readme)
    readme, alts = re.subn(r'\balt="Version \d+\.\d+\.\d+"', f'alt="Version {args.version}"', readme)
    if not badges or not alts:
        raise ReleaseTextError('README.md has no version badge with the alt text "Version X.Y.Z".')
    write(readme_path, readme)
    print(f"[release] {said}; the README badge says {args.version}")


def guide(args) -> None:
    # The driver runs this right after it sets the version in gradle.properties and regenerates the
    # catalog, so the sentence names the build and count the release ships, not a catalog the
    # sources moved past (0.0.29's prepare regenerated it from 13.4.4 to 13.4.6).
    match = re.search(r"(?m)^version = (\d+\.\d+\.\d+)\s*$", read(ROOT / "gradle.properties"))
    if not match:
        raise ReleaseTextError('gradle.properties has no "version = X.Y.Z" line.')
    version = match.group(1)
    readme_path = ROOT / "README.md"
    write(readme_path, readme_for_release(read(readme_path), json.loads(read(ROOT / "patches-list.json")), version))
    print(f"[release] HushTelegram keeps no developer guide to sync; the README's latest release sentence says "
          f"v{version}")


def github_notes(args) -> None:
    changelog = read(ROOT / "CHANGELOG.md")
    install = read(Path(args.install)) if args.install else install_steps(
        ROOT, json.loads(read(ROOT / "patches-list.json")), changelog, args.version)
    notes = release_notes(changelog, args.version, read(Path(args.intro)), install)
    write(Path(args.out), notes)
    print(f"[release] notes for {args.version}: {len(notes)} characters")


def index(args) -> None:
    catalog = json.loads(read(ROOT / "patches-list.json"))
    changelog = read(ROOT / "CHANGELOG.md")
    full, _ = catalog_targets(catalog)
    web = target_of(full, WEB)
    floor = version_pin(ROOT, "manager-floor")
    runtime = args.runtime if args.runtime is not None else count_results(ROOT, RUNTIME_RESULTS, "runtime")
    patch = args.patch if args.patch is not None else count_results(ROOT, PATCH_RESULTS, "patch")
    description = manager_description(catalog, args.version, read(Path(args.bundle_summary)), runtime, patch,
                                      args.device_line, floor, manager_changes(changelog, args.version))
    public_key_path = ROOT / "morphe-signing.pub"
    public_key = read(public_key_path).strip() if public_key_path.is_file() else None
    index_text = manager_index(args.version, args.created, description, public_key)
    readme = readme_for_release(read(ROOT / "README.md"), catalog, args.version)
    bug_form_path = ROOT / ".github/ISSUE_TEMPLATE/bug_report.yml"
    bug_form = bug_form_version(read(bug_form_path), args.version, web["versions"][0])
    write(ROOT / "patches-bundle.json", index_text)
    write(ROOT / "README.md", readme)
    write(bug_form_path, bug_form)
    print(f"[release] patches-bundle.json, the README and the bug form point at v{args.version} "
          f"({len(catalog['patches'])} patches, {runtime} runtime and {patch} patch tests)")


def main() -> None:
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = parser.add_subparsers(dest="command", required=True)
    p = sub.add_parser("cut")
    p.add_argument("--version", required=True)
    p.add_argument("--date")
    p.add_argument("--intro", help="the GitHub notes' opening paragraph, checked now so publish can't refuse it")
    p.set_defaults(run=cut)
    p = sub.add_parser("guide")
    p.add_argument("--date")
    p.set_defaults(run=guide)
    p = sub.add_parser("github-notes")
    for name in ("--version", "--intro", "--out"):
        p.add_argument(name, required=True)
    p.add_argument("--install", help="How to update, instead of the steps written from the catalog and the pins")
    p.set_defaults(run=github_notes)
    p = sub.add_parser("index")
    for name in ("--version", "--created", "--readme-summary", "--bundle-summary"):
        p.add_argument(name, required=True)
    p.add_argument("--device-line", default="")
    p.add_argument("--runtime", type=int, help="the runtime test count, instead of this checkout's results")
    p.add_argument("--patch", type=int, help="the patch test count, instead of this checkout's results")
    p.set_defaults(run=index)
    args = parser.parse_args()
    try:
        args.run(args)
    except ReleaseTextError as error:
        fail(str(error))


if __name__ == "__main__":
    main()
