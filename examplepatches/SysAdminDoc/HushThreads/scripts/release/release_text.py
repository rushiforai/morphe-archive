"""Release text for HushThreads: the CHANGELOG cut, the README, the GitHub notes and the index.

  python scripts/release/release_text.py cut --version 0.0.13 [--date 2026-10-09]
  python scripts/release/release_text.py readme --version 0.0.13
  python scripts/release/release_text.py notes --version 0.0.13 --intro FILE --update FILE --out FILE
  python scripts/release/release_text.py index --version 0.0.13 --created 2026-10-09T17:03:42 --summary FILE
  python scripts/release/release_text.py description --version 0.0.13 --current FILE --out FILE
  python scripts/release/release_text.py signed --version 0.0.13

Each command checks its inputs and writes nothing when a check fails. scripts/release/release.ps1
runs them stage by stage, and they can also run alone. scripts/validate-release-facts.ps1 stays the
judge of what they write: the stages run it after them.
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

ROOT = Path(__file__).resolve().parents[2]
APP = "Threads"
# The scopes a released section may use. A bullet with no label is a Threads change, because this
# repo patches one app and a "Threads:" label only repeated it. A bullet that still carries
# "**Threads:**" counts the same and loses the label at the cut. Docs and Tooling bullets are
# development and documentation notes that Manager and the GitHub notes list for nobody.
SCOPES = ("Threads", "Docs", "Tooling")
VERSION = re.compile(r"^\d+\.\d+\.\d+$")
DASHES = ("\u2014", "\u2013")
BULLET = re.compile(r"^\* (?:\*\*(?P<scope>[^*]+?):\*\* )?(?P<text>\S.*)$")
MANAGER_NAMED = re.compile(r"\bMorphe Manager(?:\]\([^)\s]*\))?\s+(\d+(?:\.\d+)+)\s+or newer\b")
# The release check test sends a User-Agent naming the version, so the cut moves it with the rest.
USER_AGENT_TEST = "extensions/threads/src/test/java/app/morphe/extension/hushthreads/settings/ReleaseTransportTest.java"
WRAPPER = "gradle/wrapper/gradle-wrapper.properties"
RUNTIME_RESULTS = ("extensions/threads/build/test-results/testDebugUnitTest",)
PATCH_RESULTS = ("patches/build/test-results/test", "patches/build/test-results/fixtureTest")
SMALL = ("zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten")


def fail(message: str) -> NoReturn:
    raise SystemExit(f"[release] {message}")


def here(name: str) -> Path:
    return ROOT / name


def read(path: Path) -> str:
    if not path.is_file():
        fail(f"{path} is missing")
    return path.read_text(encoding="utf-8").replace("\r\n", "\n")


def write(path: Path, text: str) -> None:
    path.write_text(text, encoding="utf-8", newline="\n")


def key(version: str) -> tuple[int, ...]:
    return tuple(int(part) for part in version.split("."))


def check_version(version: str) -> None:
    if not VERSION.match(version):
        fail(f"{version} isn't X.Y.Z")


# Ed25519 verification (RFC 8032, 5.1.7) for the MorpheSig1 check. The standard library has no
# Ed25519 and the release runs Python with -I, so no package can supply it. Points are in
# extended coordinates (X, Y, Z, T).
P = 2 ** 255 - 19
L = 2 ** 252 + 27742317777372353535851937790883648493
D = -121665 * pow(121666, P - 2, P) % P
ROOT_OF_MINUS_ONE = pow(2, (P - 1) // 4, P)


def point_add(a, b):
    x1, y1, z1, t1 = a
    x2, y2, z2, t2 = b
    e, f, g, h = (y1 - x1) * (y2 - x2), (y1 + x1) * (y2 + x2), 2 * t1 * t2 * D, 2 * z1 * z2
    e, f, g, h = f - e, h - g, h + g, f + e
    return e * f % P, g * h % P, f * g % P, e * h % P


def point_times(point, scalar: int):
    result = (0, 1, 1, 0)
    while scalar:
        if scalar & 1:
            result = point_add(result, point)
        point = point_add(point, point)
        scalar >>= 1
    return result


def point_encode(point) -> bytes:
    x, y, z, _ = point
    inverse = pow(z, P - 2, P)
    x, y = x * inverse % P, y * inverse % P
    return (y | (x & 1) << 255).to_bytes(32, "little")


def point_decode(raw: bytes):
    """The point a 32-byte encoding names, or None for bytes that name no point."""
    y = int.from_bytes(raw, "little")
    sign, y = y >> 255, y & ((1 << 255) - 1)
    if y >= P:
        return None
    square = (y * y - 1) * pow(D * y * y + 1, P - 2, P) % P
    x = pow(square, (P + 3) // 8, P)
    if (x * x - square) % P:
        x = x * ROOT_OF_MINUS_ONE % P
    if (x * x - square) % P or (x == 0 and sign):
        return None
    if x & 1 != sign:
        x = P - x
    return x, y, 1, x * y % P


BASE = point_decode((4 * pow(5, P - 2, P) % P).to_bytes(32, "little"))


def ed25519_verify(public: bytes, message: bytes, signature: bytes) -> bool:
    if len(public) != 32 or len(signature) != 64:
        return False
    key, nonce = point_decode(public), point_decode(signature[:32])
    s = int.from_bytes(signature[32:], "little")
    if key is None or nonce is None or s >= L:
        return False
    h = int.from_bytes(hashlib.sha512(signature[:32] + public + message).digest(), "little") % L
    return point_encode(point_times(BASE, s)) == point_encode(point_add(nonce, point_times(key, h)))


def bundle_signer(version: str, bundle: str | None = None) -> str:
    """The published key, once it's checked that this key signed the release bundle as it is now.

    `bundle` is the copy release.ps1 tags and publishes, held to the bundle.sha256 the build
    wrote beside the original. Without it, the original in patches/build/release is read.

    Morphe Manager pins the key named here when it first adds the source, and it refuses an
    update signed by another key or by none. So the index only ever names the key in
    morphe-signing.pub, and only for a bundle that key signed: the bundle still matches the
    bundle.sha256 buildAndroid wrote, and its MorpheSig1 signature checks out over the bytes
    PatchBundleSignature signs, the archive with an empty comment. A bundle changed after signing
    that kept its comment fails here.
    """
    published = read(here("morphe-signing.pub")).strip()
    if not re.fullmatch(r"[A-Za-z0-9+/]{43}=", published):
        fail("morphe-signing.pub isn't a Base64 Ed25519 public key")
    release = here("patches/build/release")
    path = Path(bundle) if bundle else release / f"patches-{version}.mpp"
    name = str(path) if bundle else f"patches/build/release/patches-{version}.mpp"
    if not path.is_file():
        fail(f"{name} is missing")
    data = path.read_bytes()
    recorded = read(release / "bundle.sha256").strip().lower()
    if recorded != hashlib.sha256(data).hexdigest():
        fail(f"{name} doesn't match the bundle.sha256 the build wrote, so it changed after the build")
    # The end record is the last one whose comment reaches the end of the file, as signBundle finds it.
    end = data.rfind(b"PK\x05\x06")
    while end >= 0 and (end + 22 > len(data) or int.from_bytes(data[end + 20:end + 22], "little") != len(data) - end - 22):
        end = data.rfind(b"PK\x05\x06", 0, end)
    if end < 0:
        fail(f"{name} isn't a zip")
    fields = data[end + 22:].decode("ascii", "replace").split(" ")
    if len(fields) != 3 or fields[0] != "MorpheSig1":
        fail(f"{name} isn't signed. Build it again with HUSHTHREADS_BUNDLE_SIGNING_KEY set")
    if fields[1] != published:
        fail(f"{name} is signed by another key than morphe-signing.pub")
    try:
        signature = base64.b64decode(fields[2], validate=True)
    except ValueError:  # binascii.Error, or a field that isn't ASCII
        signature = b""
    message = b"MorpheSig1" + hashlib.sha256(data[:end + 20] + b"\x00\x00").digest()
    if not ed25519_verify(base64.b64decode(published), message, signature):
        fail(f"{name}'s signature doesn't match its contents, so it changed after it was signed")
    return published


def signed(args) -> None:
    """Stops a release whose bundle isn't signed by the published key, before anything is tagged."""
    check_version(args.version)
    key = bundle_signer(args.version, getattr(args, "bundle", None))
    print(f"[release] patches-{args.version}.mpp matches bundle.sha256 and morphe-signing.pub's key ({key}) signed it")


def swap(text: str, pattern: str, replacement: str, what: str, expected: int | None = 1) -> str:
    """Replaces every match, and fails unless there were `expected` of them (at least one for None)."""
    new, count = re.subn(pattern, replacement, text, flags=re.MULTILINE)
    if count == 0 or (expected is not None and count != expected):
        fail(f"{what}: expected {expected if expected is not None else 'at least one'} match, found {count}")
    return new


def section_span(text: str, heading: str) -> tuple[int, int, int] | None:
    """Where the `## <heading>` line starts, where its body starts and where the body ends."""
    match = re.search(rf"^## {re.escape(heading)}[^\n]*\n", text, re.MULTILINE)
    if not match:
        return None
    following = re.search(r"^#{1,2}(?!#)\s", text[match.end():], re.MULTILINE)
    end = match.end() + following.start() if following else len(text)
    return match.start(), match.end(), end


def bullets(body: str, where: str) -> list[tuple[str, str]]:
    """Each `* text` or `* **Scope:** text` line as (scope, text), refusing anything Manager would misread.

    No label means the app and so does the app's own label, so both come back as (APP, text).
    """
    items = []
    for line in body.split("\n"):
        if not line.strip():
            continue
        match = BULLET.match(line)
        if not match:
            if line.lstrip().startswith(("- ", "+ ")):
                fail(f"{where}: Manager reads '* ' bullets only, so rewrite this one: {line[:80]}")
            fail(f"{where}: every line has to be a one-line '* ' bullet, so join it onto one line: {line[:80]}")
        scope = match.group("scope") or APP
        if scope not in SCOPES:
            fail(f"{where}: {scope} isn't one of the scopes {', '.join(SCOPES)}: {line[:80]}")
        if any(dash in line for dash in DASHES):
            fail(f"{where}: em or en dash in: {line[:80]}")
        items.append((scope, match.group("text")))
    return items


def source_version() -> str:
    match = re.search(r"(?m)^\s*version\s*=\s*(\S+)\s*$", read(here("gradle.properties")))
    if not match:
        fail("gradle.properties names no version")
    return match.group(1)


def manager_floor() -> str:
    match = re.search(r'(?m)^\s*manager-floor\s*=\s*"([^"]+)"', read(here("gradle/libs.versions.toml")))
    if not match:
        fail("gradle/libs.versions.toml pins no manager-floor")
    return match.group(1)


def catalog() -> dict:
    """The facts patches-list.json gives: its version, the patch count, the package and its builds."""
    data = json.loads(read(here("patches-list.json")))
    patches = data.get("patches") or []
    if not patches:
        fail("patches-list.json lists no patches")
    packages: dict[str, set] = {}
    for patch in patches:
        for package, versions in (patch.get("compatiblePackages") or {}).items():
            packages.setdefault(package, set()).update(str(v) for v in versions or [])
    if len(packages) != 1:
        fail(f"patches-list.json names {len(packages)} packages, and a release targets one")
    package, versions = next(iter(packages.items()))
    if not versions:
        fail(f"patches-list.json names no {package} build")
    targets = sorted(versions, key=key, reverse=True)
    return {
        "version": str(data.get("version") or ""),
        "count": len(patches),
        "package": package,
        "targets": targets,
    }


def test_count(folders: tuple[str, ...], what: str) -> int:
    """Test cases in the JUnit results under the folders, refusing a run with a failure or a skip."""
    total = 0
    files = 0
    for folder in folders:
        directory = here(folder)
        for path in sorted(directory.glob("*.xml")) if directory.is_dir() else []:
            files += 1
            document = ElementTree.parse(path).getroot()
            suites = [document] if document.tag == "testsuite" else document.findall("testsuite")
            for suite in suites:
                for kind in ("failures", "errors", "skipped"):
                    if int(suite.get(kind) or 0):
                        fail(f"{path.name} has {kind}={suite.get(kind)}, so it isn't a clean {what} run to quote")
                total += len(suite.findall("testcase"))
    if files == 0:
        fail(f"no {what} test results under {', '.join(folders)}. -Stage build runs them in this checkout")
    return total


def spoken(items: list[str]) -> str:
    return items[0] if len(items) == 1 else ", ".join(items[:-1]) + " and " + items[-1]


def counted(n: int) -> str:
    """A count as the prose around it writes one: words up to ten, digits above."""
    return SMALL[n] if 0 <= n < len(SMALL) else str(n)


def dated_section(version: str) -> list[tuple[str, str]]:
    changelog = read(here("CHANGELOG.md"))
    span = section_span(changelog, f"{version} (")
    if span is None:
        fail(f"CHANGELOG has no dated {version} heading. Run -Stage prepare first")
    items = bullets(changelog[span[1]:span[2]], version)
    if not any(scope == APP for scope, _ in items):
        fail(f"the {version} section has no {APP} change, only Docs and Tooling bullets, so Manager would show no update")
    return items


def cut(args) -> None:
    version = args.version
    check_version(version)
    date = args.date or datetime.date.today().isoformat()
    try:
        datetime.date.fromisoformat(date)
    except ValueError:
        fail(f"{date} isn't a YYYY-MM-DD date")
    old = source_version()
    if not VERSION.match(old) or key(version) <= key(old):
        fail(f"gradle.properties is at {old}, and a release moves forward from it, so {version} can't be cut")
    changelog = read(here("CHANGELOG.md"))
    if re.search(rf"^##\s+\[?v?{re.escape(version)}(?![\d.])", changelog, re.MULTILINE):
        fail(f"CHANGELOG already has a {version} heading")
    span = section_span(changelog, "Unreleased")
    if span is None:
        fail("CHANGELOG has no ## Unreleased section to release")
    start, body, end = span
    items = bullets(changelog[body:end], "Unreleased")
    if not items:
        fail("Unreleased has no bullets")
    if not any(scope == APP for scope, _ in items):
        fail(f"Unreleased has no {APP} change, only Docs and Tooling bullets, so Manager would show no update")
    heading = f"## {version} ({date})"
    # A bullet that still opens with "**Threads:** " loses the label here, so released text never has it.
    kept = re.sub(rf"(?m)^\* \*\*{APP}:\*\* ", "* ", changelog[body:end]) + changelog[end:]
    edits = {"CHANGELOG.md": changelog[:start] + heading + "\n" + kept}
    edits["gradle.properties"] = swap(read(here("gradle.properties")),
                                      rf"^(\s*version\s*=\s*){re.escape(old)}(\s*)$", rf"\g<1>{version}\g<2>",
                                      "gradle.properties version")
    readme = swap(read(here("README.md")), rf"(img\.shields\.io/badge/version-){re.escape(old)}-",
                  rf"\g<1>{version}-", "README version badge")
    edits["README.md"] = swap(readme, rf'alt="Version {re.escape(old)}"', f'alt="Version {version}"',
                              "README version badge text")
    # Any version, not only the previous one: v0.0.14's prep left this test on 0.0.13.
    edits[USER_AGENT_TEST] = swap(read(here(USER_AGENT_TEST)), r"HushThreads/\d+\.\d+\.\d+(?![\w.])",
                                  f"HushThreads/{version}", "the release check test's User-Agent", expected=None)
    for name, text in edits.items():
        write(here(name), text)
    scopes = ", ".join(f"{sum(1 for s, _ in items if s == scope)} {scope}" for scope in SCOPES)
    print(f"[release] {len(items)} bullets under {heading} ({scopes}); {old} moves to {version} in "
          "gradle.properties, the README badge and the release check test")


def readme(args) -> None:
    version = args.version
    check_version(version)
    info = catalog()
    if info["version"] != f"v{version}":
        fail(f"patches-list.json is at {info['version']}, not v{version}. Run :patches:generatePatchesList after the cut")
    path = here("README.md")
    text = read(path)
    latest = re.compile(r"^(The latest release is )\[v(\d+\.\d+\.\d+)\]\((https://github\.com/[^)\s]+/releases/tag/)"
                        r"v\d+\.\d+\.\d+\), with \d+ patches\.", re.MULTILINE)
    found = latest.findall(text)
    if len(found) != 1:
        fail(f"README has {len(found)} 'The latest release is [vX](...), with N patches.' lines, and needs one")
    previous = found[0][1]
    text = latest.sub(rf"\g<1>[v{version}](\g<3>v{version}), with {info['count']} patches.", text)
    text, moved = re.subn(r"^HushThreads v\d+\.\d+\.\d+ has \d+ patches\.", f"HushThreads v{version} has {info['count']} patches.",
                          text, flags=re.MULTILINE)
    text = with_wrapper_gradle(text)
    write(path, text)
    print(f"[release] README names v{version} as the latest release, with {info['count']} patches"
          + (", and its Patches section does too" if moved else "") + f", built with Gradle {wrapper_gradle()}")
    stale = [(number, line) for number, line in enumerate(text.split("\n"), 1)
             if re.search(rf"(?<![\d.]){re.escape(previous)}(?![\d.])", line)]
    if stale:
        print(f"[release] README lines that still name {previous}, for review:")
        for number, line in stale:
            print(f"  {number}: {line[:120]}")


def wrapper_gradle() -> str:
    """The Gradle version the checked-in wrapper downloads."""
    match = re.search(r"^distributionUrl=\S*/gradle-(\d+(?:\.\d+)+)-(?:bin|all)\.zip\s*$", read(here(WRAPPER)), re.MULTILINE)
    if not match:
        fail(f"{WRAPPER} names no Gradle distribution")
    return match.group(1)


def with_wrapper_gradle(text: str) -> str:
    """The README's build section, naming the Gradle the wrapper has now. A wrapper bump between
    releases left it on 9.8.1 for three releases."""
    return swap(text, r"^(The checked-in wrapper uses Gradle )\d+(?:\.\d+)+\.", rf"\g<1>{wrapper_gradle()}.",
                "README Gradle version")


def with_download_hash(text: str, version: str) -> str:
    """The README's Verify a download section, naming the published bundle and its SHA-256 from
    the release receipt the build wrote. It still named v0.0.18 two releases later."""
    receipt = json.loads(read(here(f"release-receipt-{version}.json")))
    bundle = receipt.get("bundle") if isinstance(receipt, dict) else None
    name = str((bundle or {}).get("file") or "")
    digest = str((bundle or {}).get("sha256") or "").lower()
    if name != f"patches-{version}.mpp" or not re.fullmatch(r"[0-9a-f]{64}", digest):
        fail(f"release-receipt-{version}.json names no SHA-256 for patches-{version}.mpp")
    text = swap(text, r"(Compare the `\.mpp` hash with your download\. For )v\d+\.\d+\.\d+( it's:)$",
                rf"\g<1>v{version}\g<2>", "README download hash release")
    text = swap(text, r"^[0-9a-f]{64}  patches-\d+\.\d+\.\d+\.mpp$", f"{digest}  patches-{version}.mpp",
                "README download hash")
    return swap(text, r"(Get-FileHash -Algorithm SHA256 \.\\)patches-\d+\.\d+\.\d+\.mpp`",
                rf"\g<1>patches-{version}.mpp`", "README Get-FileHash line")


def notes(args) -> None:
    version = args.version
    check_version(version)
    items = dated_section(version)
    intro = read(Path(args.intro)).strip()
    update = read(Path(args.update)).strip()
    for name, text in (("intro", intro), ("update", update)):
        if not text:
            fail(f"the {name} file is empty")
        if re.search(r"^#{1,2} ", text, re.MULTILINE):
            fail(f"the {name} has a heading of its own, and the notes add those")
    floor = manager_floor()
    named = sorted(set(MANAGER_NAMED.findall(intro + "\n" + update)) - {floor})
    if named:
        fail(f"the notes name Morphe Manager {', '.join(named)} or newer, but the catalog pins {floor}")
    runtime = test_count(RUNTIME_RESULTS, "runtime")
    patch = test_count(PATCH_RESULTS, "patch")
    # The notes are for the people patching Threads, so the Docs and Tooling bullets stay in the
    # CHANGELOG. dated_section already refused a section without a Threads bullet.
    shown = [f"- {text}" for scope, text in items if scope == APP]
    text = intro + "\n\n" + f"## {APP}\n\n" + "\n".join(shown) + "\n\n## Update\n\n" + update + "\n"
    if any(dash in text for dash in DASHES):
        fail("the notes have an em or en dash")
    write(Path(args.out), text)
    print(f"[release] notes for v{version}: {len(shown)} {APP} bullets, {len(items) - len(shown)} Docs and Tooling "
          f"left in the CHANGELOG, {runtime} runtime and {patch} patch tests passed, {len(text)} characters")


def changelog_groups(version: str) -> str:
    """The version's Threads bullets as one `### Changes` group, every bullet as the CHANGELOG writes it.

    Morphe Manager shows the bundle description, not the CHANGELOG, for the release an app was
    patched with, so the description carries the bullets Manager would list. Docs and Tooling
    bullets reach nobody there and stay out. The facts readers stop at this heading.
    """
    lines = [f"* {text}" for scope, text in dated_section(version) if scope == APP]
    return "### Changes\n\n" + "\n".join(lines)


def index(args) -> None:
    version = args.version
    check_version(version)
    try:
        datetime.datetime.strptime(args.created, "%Y-%m-%dT%H:%M:%S")
    except ValueError:
        fail(f"{args.created} isn't a UTC time written yyyy-MM-ddTHH:mm:ss, which Manager needs")
    info = catalog()
    if info["version"] != f"v{version}":
        fail(f"patches-list.json is at {info['version']}, not v{version}")
    summary = read(Path(args.summary)).strip()
    if not summary:
        fail("the summary file is empty")
    floor = manager_floor()
    targets = info["targets"]
    target, rest = targets[0], targets[1:]
    count = info["count"]
    # Every "Threads <build>" here names the newest declared build, the one the release check
    # reads as the target; the older builds follow it without the app's name. Manager users read
    # this before they install, so it says what to patch and how, and nothing about how the
    # release was checked: that's in the CHANGELOG and the release receipt.
    description = (
        f"HushThreads v{version} has {count} patches for Threads {target} ({info['package']})"
        + (f", and builds {spoken(rest)} work too" if rest else "") + ".\n\n"
        + summary + "\n\n"
        + f"Needs Morphe Manager {floor} or newer. Patch the APKMirror bundle of Threads {target}"
        + (f" or {spoken(rest)}" if rest else "") + " that matches your phone. Every variant APKMirror "
        + "has of that version works, 32-bit phones included. "
        + "The .mpp is a patch bundle, not a Threads APK. Uninstall the stock Threads first and keep the "
        + "manager's signing key for updates. To keep the stock app as well, select Change package name and "
        + "the patched copy installs beside it with its own sign-in."
    )
    if any(dash in description for dash in DASHES):
        fail("the summary has an em or en dash")
    # After the dash check, which the CHANGELOG bullets already passed. The facts checks read the
    # description up to this first ### line, so a bullet may name an older build or count.
    description += "\n\n" + changelog_groups(version)
    bundle_path = here("patches-bundle.json")
    bundle = json.loads(read(bundle_path))
    url = swap(str(bundle.get("download_url") or ""), r"/releases/download/v\d+\.\d+\.\d+/patches-\d+\.\d+\.\d+\.mpp$",
               f"/releases/download/v{version}/patches-{version}.mpp", "patches-bundle.json download_url")
    bundle.update({"created_at": args.created, "description": description, "download_url": url,
                   "public_key": bundle_signer(version), "version": version})
    form_path = here(".github/ISSUE_TEMPLATE/bug_report.yml")
    form = swap(read(form_path), r"^([ \t]*placeholder:[ \t]*)Version \d+\.\d+\.\d+ for Threads \S+[ \t]*$",
                rf"\g<1>Version {version} for Threads {target}", "bug report form version placeholder")
    readme_path = here("README.md")
    readme_text = with_download_hash(read(readme_path), version)
    write(bundle_path, json.dumps(bundle, indent=2, ensure_ascii=False) + "\n")
    write(form_path, form)
    write(readme_path, readme_text)
    print(f"[release] the index, the bug report form and the README's download hash point at v{version}: "
          f"{count} patches for Threads {target}")


def names_release_facts(text: str) -> bool:
    """Whether a repository description names a release version, a patch count or a Threads build.
    One that names none of them has nothing a release can leave stale."""
    return any(re.search(pattern, text) for pattern in (
        r"\bv\d+\.\d+\.\d+\b", r"(?<![\d.])\d+ patches\b", r"\bThreads\s+\d+(?:\.\d+)+(?!\d)"))


def description(args) -> None:
    version = args.version
    check_version(version)
    info = catalog()
    count, target = info["count"], info["targets"][0]
    current = read(Path(args.current)).strip()
    if not names_release_facts(current):
        if any(dash in current for dash in DASHES):
            fail("the repository description has an em or en dash")
        write(Path(args.out), current + "\n")
        print(f"[release] the repository description names no version, count or build, so it stays: {current}")
        return
    new = re.sub(r"\bHushThreads v\d+\.\d+\.\d+", f"HushThreads v{version}", current)
    new = re.sub(r"(?<![\d.])\d+ patches\b", f"{count} patches", new)
    new = re.sub(r"\bThreads\s+\d+(?:\.\d+)+(?!\d)", f"Threads {target}", new)
    missing = [fact for fact, pattern in ((f"HushThreads v{version}", rf"\bHushThreads v{re.escape(version)}\b"),
                                           (f"{count} patches", rf"(?<![\d.]){count} patches\b"),
                                           (f"Threads {target}", rf"\bThreads {re.escape(target)}(?!\d)"))
               if not re.search(pattern, new)]
    if missing:
        fail(f"the repository description doesn't name {', '.join(missing)}. It reads: {current}\n"
             f"Write one in this shape and set it by hand: HushThreads v{version}: ... {count} patches for Threads {target}.")
    if any(dash in new for dash in DASHES):
        fail("the repository description has an em or en dash")
    write(Path(args.out), new + "\n")
    print(f"[release] repository description: {new}")


def main() -> None:
    # A Windows console can't print every character a bullet holds, and a failed print is no reason
    # to stop after the files were written.
    for stream in (sys.stdout, sys.stderr):
        if hasattr(stream, "reconfigure"):
            stream.reconfigure(errors="replace")
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    commands = parser.add_subparsers(dest="command", required=True)
    command = commands.add_parser("cut")
    command.add_argument("--version", required=True)
    command.add_argument("--date")
    command.set_defaults(run=cut)
    command = commands.add_parser("readme")
    command.add_argument("--version", required=True)
    command.set_defaults(run=readme)
    command = commands.add_parser("notes")
    for name in ("--version", "--intro", "--update", "--out"):
        command.add_argument(name, required=True)
    command.set_defaults(run=notes)
    command = commands.add_parser("index")
    for name in ("--version", "--created", "--summary"):
        command.add_argument(name, required=True)
    command.set_defaults(run=index)
    command = commands.add_parser("description")
    for name in ("--version", "--current", "--out"):
        command.add_argument(name, required=True)
    command.set_defaults(run=description)
    command = commands.add_parser("signed")
    command.add_argument("--version", required=True)
    command.add_argument("--bundle")
    command.set_defaults(run=signed)
    args = parser.parse_args()
    args.run(args)


if __name__ == "__main__":
    main()
