"""Check locally built release evidence before publishing a patch bundle."""

import argparse
import base64
import contextlib
import hashlib
import json
import os
import re
import shutil
import signal
import subprocess
import sys
import tempfile
import time
import zipfile
import zlib
from datetime import datetime, timezone
from pathlib import Path

if __package__:
    from . import bundle_signature, release_notes
    from .build_queue import gradle, time_limit
    from .readme_captures import check as check_captures
else:
    # Run as a script, or loaded by file path from the tests.
    if str(Path(__file__).resolve().parent) not in sys.path:
        sys.path.insert(0, str(Path(__file__).resolve().parent))
    import bundle_signature
    import release_notes
    from build_queue import gradle, time_limit
    from readme_captures import check as check_captures

BUNDLE_PUBLIC_KEY = Path("morphe-signing.pub")
BUG_REPORT_FORM = Path(".github/ISSUE_TEMPLATE/bug_report.yml")
RELEASE_SIGNERS = Path("scripts/release_signers")
RELEASE_SIGNER = "SysAdminDoc"
SIGNATURE_NAMESPACE = "hushmessenger-release"
KEY_TYPES = ("ssh-ed25519", "ssh-rsa", "ecdsa-sha2-")
CATALOG_TIMEOUT = 600
STAGING_REMOVAL_DELAYS = (0.25, 0.5, 1.0, 2.0)


def require(condition, message):
    if not condition:
        raise ValueError(message)


def read_json(path):
    def unique_pairs(pairs):
        result = {}
        for key, value in pairs:
            require(key not in result, f"Duplicate JSON key: {key}")
            result[key] = value
        return result

    return json.loads(path.read_text(encoding="utf-8"), object_pairs_hook=unique_pairs)


def changelog_groups(root, version):
    """The ### groups of the version's CHANGELOG section, with LF line endings.

    Morphe Manager shows the source index description instead of CHANGELOG.md for the release an
    app was patched with, so a one-paragraph description hid every change of the newest release
    (Hushfacebook #143, same here). The description is the summary written by hand, then these.
    """
    text = (root / "CHANGELOG.md").read_text(encoding="utf-8").replace("\r\n", "\n")
    section = re.search(
        rf"^## {re.escape(version)} \([^)\n]*\)\n(.*?)(?=^## |\Z)",
        text,
        re.MULTILINE | re.DOTALL,
    )
    require(section is not None, f"CHANGELOG.md has no section for {version}")
    groups = re.search(r"^### .*", section.group(1), re.MULTILINE | re.DOTALL)
    require(
        groups is not None,
        f"The {version} CHANGELOG section has no ### groups for the source index description",
    )
    return groups.group(0).strip()


def describe(root):
    """Write the project version's CHANGELOG groups after the source index description's summary."""
    version = re.search(
        r"^version=(.+)$",
        (root / "gradle.properties").read_text(encoding="utf-8"),
        re.MULTILINE,
    )
    require(version is not None, "Missing project version")
    version = version[1].strip()
    groups = changelog_groups(root, version)
    path = root / "patches-bundle.json"
    index = read_json(path)
    require(index.get("version") == version, "Source index version differs from source")
    # The summary is everything ahead of the groups a previous run wrote.
    summary = str(index.get("description") or "").split("\n\n### ", 1)[0].rstrip()
    require(summary.strip(), "Source index description has no summary to keep")
    index["description"] = f"{summary}\n\n{groups}"
    with path.open("w", encoding="utf-8", newline="\n") as out:
        out.write(json.dumps(index, indent=2, ensure_ascii=False) + "\n")
    return f"Source index description carries the {version} CHANGELOG groups"


# morphe-patcher 2.1 loads a bundle's classes on Java 17 and refuses any compiled for a newer one,
# except under META-INF/versions/, which a multi-release jar keeps for newer runtimes.
MAX_CLASS_MAJOR = 61
CLASS_MAGIC = b"\xca\xfe\xba\xbe"


def check_class_versions(archive):
    """Refuse a class the patcher won't load, naming it, so only people on the newer patcher don't find out."""
    for name in archive.namelist():
        if not name.endswith(".class") or name.startswith("META-INF/versions/"):
            continue
        header = archive.read(name)[:8]
        require(
            len(header) == 8 and header[:4] == CLASS_MAGIC,
            f"{name} isn't a class file",
        )
        major = int.from_bytes(header[6:8], "big")
        require(
            major <= MAX_CLASS_MAJOR,
            f"{name} is compiled for class file version {major}; morphe-patcher loads up to"
            f" {MAX_CLASS_MAJOR} (Java 17)",
        )


# The first Morphe Manager and Desktop releases that bundle each patcher. Manager refuses a bundle
# whose Patcher-Version is newer than its own patcher, so these are the README's minimum versions.
PATCHER_CLIENTS = {
    "2.0.1": ("2.2.0", "1.19.1"),
    "2.1.0": ("2.3.0", "1.20.0"),
    "2.2.0": ("2.4.0", "2.0.0"),
    "2.3.0": ("2.5.0", "2.1.0"),
    "2.4.0": ("2.6.0", "2.2.0"),
    "2.5.0": ("2.7.0", "2.3.0"),
    "2.6.0": ("2.8.0", "2.4.0"),
    "2.8.2": ("2.10.2", "2.6.3"),
    "2.9.0": ("2.11.0", "2.7.0"),
    "2.9.1": ("2.12.0", "2.8.0"),
    "2.9.2": ("2.13.0", "2.9.0"),
}


def check_client_minimums(readme, patcher):
    """Refuse a README that sends people to a Manager or Desktop too old for the bundle's patcher."""
    require(patcher, "Bundle manifest has no Patcher-Version")
    require(
        patcher in PATCHER_CLIENTS,
        f"Bundle is built with patcher {patcher}; add the first Manager and Desktop that bundle it"
        " to PATCHER_CLIENTS",
    )
    manager, desktop = PATCHER_CLIENTS[patcher]
    require(
        re.findall(r"Morphe Manager \((\d+\.\d+\.\d+) or newer\)", readme) == [manager],
        f"README must ask once for Morphe Manager ({manager} or newer), the first to bundle patcher"
        f" {patcher}, and name no other Manager that way",
    )
    require(
        re.findall(r"Morphe Desktop (\d+\.\d+\.\d+) or newer", readme) == [desktop],
        f"README must ask once for Morphe Desktop {desktop} or newer, the first to bundle patcher"
        f" {patcher}, and name no other Desktop that way",
    )


def bundle_signer(root, data, required):
    """The key the bundle is signed with, which has to be the one morphe-signing.pub publishes.

    Morphe Manager 2.3 pins the first key a source signs with and refuses a later bundle signed with
    another key or none, so every release after the first signed one has to carry this key.
    """
    signer = bundle_signature.verify(data)
    if signer is None:
        require(
            not required,
            "Bundle isn't signed. Build it with MORPHE_SIGNING_KEY set, which release.ps1 does",
        )
        return None
    require(
        signer == bundle_signature.read_public(root / BUNDLE_PUBLIC_KEY),
        f"Bundle is signed with another key than {BUNDLE_PUBLIC_KEY}",
    )
    return signer


def read_properties(root):
    return dict(
        re.findall(
            r"^([A-Za-z][A-Za-z0-9.]*)=(.+)$",
            (root / "gradle.properties").read_text(encoding="utf-8"),
            re.MULTILINE,
        )
    )


def pinned_patcher(root):
    """The patcher gradle/libs.versions.toml pins, which a bundle built from it names as its Patcher-Version."""
    pin = re.search(
        r'^morphe-patcher = "([^"]+)"\s*$',
        (root / "gradle/libs.versions.toml").read_text(encoding="utf-8"),
        re.MULTILINE,
    )
    require(pin is not None, "gradle/libs.versions.toml pins no morphe-patcher")
    return pin[1]


def check_source_index(index, version, properties, public_key):
    """The source index Manager reads names this release's download, its signing key and its timestamp."""
    require(index.get("version") == version, "Source index version differs from source")
    require(
        index.get("download_url")
        == f"https://github.com/SysAdminDoc/HushMessenger/releases/download/v{version}/patches-{version}.mpp",
        "Source download URL differs from release version or artifact name",
    )
    require(
        index.get("public_key") == public_key,
        "Source index public_key differs from the bundle's signing key",
    )
    timestamp = index.get("created_at", "")
    require(
        re.fullmatch(r"\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d(?:\.\d{1,3})?", timestamp),
        "Source timestamp must be a local date-time without Z",
    )
    millis = round(
        datetime.fromisoformat(timestamp).replace(tzinfo=timezone.utc).timestamp()
        * 1000
    )
    require(
        str(millis) == properties.get("bundleTimestampMillis"),
        "Source and bundle timestamps differ",
    )


def check_release_links(readme, version):
    """Every README link to one of this repository's releases or bundles names [version]."""
    # Only this repository's release links (absolute in any case, or relative) and
    # its own bundle names; another project's release or bundle is not ours to pin.
    release_links = re.compile(
        r"(?i)(?:SysAdminDoc/HushMessenger/|\.\./)releases/(?:tag|download)/v"
        r"(\d+\.\d+\.\d+)(?!\.?\d)"
        r"|(?<![\w.-])patches-(\d+\.\d+\.\d+)(?!\.?\d)"
    )
    for link in release_links.finditer(readme):
        advertised = link.group(1) or link.group(2)
        require(advertised == version, "README download link differs from source")


def check_install_text(root, readme, version, entries, patcher):
    """What people read before they patch: the clients, the Messenger build, the bug form and the captures."""
    # Between releases these name the clients the published bundle needs, so they move at release.
    check_client_minimums(readme, patcher)
    # Between releases the install step names the published release's Messenger version (#111),
    # so a release that moves the target has to move that step with it.
    targets = {
        target["version"]
        for entry in entries
        for package in entry.get("compatiblePackages") or []
        for target in package.get("targets") or []
        if isinstance(target, dict) and isinstance(target.get("version"), str)
    }
    if targets:
        step = re.search(r"^\d+\. \*\*Get the APK\.\*\*(.*)$", readme, re.MULTILINE)
        require(step is not None, "README has no Get the APK step")
        require(
            all(target in step.group(1) for target in targets),
            "README Get the APK step names a different Messenger version than the bundle targets",
        )
        # The Messenger badge sits next to the version badge, so it can't name a build the release refuses.
        require(
            all(
                badge in targets
                for badge in re.findall(r"shields\.io/badge/Messenger-([\d.]+)-", readme)
            ),
            "README Messenger badge names a different Messenger version than the bundle targets",
        )
        # The bug form's example answer names the release the same way, so a report copies a real pair.
        form = (root / BUG_REPORT_FORM).read_text(encoding="utf-8")
        example = re.search(
            r"^\s*placeholder: HushMessenger (\S+) on Messenger (\S+)\s*$", form, re.MULTILINE
        )
        require(example is not None, "Bug report form has no HushMessenger ... on Messenger ... placeholder")
        require(
            example.group(1) == version,
            "Bug report form placeholder names a different HushMessenger version than source",
        )
        require(
            example.group(2) in targets,
            "Bug report form placeholder names a Messenger version the bundle doesn't target",
        )
    # Its settings screenshots show this catalog, and the app's help links reach real headings.
    check_captures(root)


def check_release_history(root, version, index):
    """CHANGELOG opens with this release, and the source index description is its summary, then its groups."""
    headings = re.findall(
        r"^## (.+)$", (root / "CHANGELOG.md").read_text(encoding="utf-8"), re.MULTILINE
    )
    require(
        bool(headings) and headings[0].startswith(version + " ("),
        "First changelog entry must be the release version",
    )
    groups = changelog_groups(root, version)
    description = index.get("description")
    summary = (
        description[: -len(groups) - 2]
        if isinstance(description, str) and description.endswith("\n\n" + groups)
        else ""
    )
    require(
        summary.strip() and not re.search(r"(?m)^#", summary),
        f"Source index description must be a summary, then the CHANGELOG's {version} groups; "
        "run -Stage prepare again",
    )


def check_extension_version(root):
    extension_build = (root / "extensions/messenger/build.gradle.kts").read_text(
        encoding="utf-8"
    )
    require(
        re.findall(r"versionName\s*=\s*([^\n]+)", extension_build)
        == ["project.version.toString()"],
        "Extension version name must follow the project",
    )


def check_catalog_entries(entries):
    require(
        isinstance(entries, list) and bool(entries),
        "Expected a nonempty patch catalog",
    )
    require(
        all(
            isinstance(entry, dict) and isinstance(entry.get("name"), str)
            for entry in entries
        ),
        "Invalid catalog patch entry",
    )
    require(
        len({entry["name"] for entry in entries}) == len(entries),
        "Duplicate catalog patch names",
    )


def verify(root, bundle=None, evidence=None, release_tag=None, checksums=None):
    properties = read_properties(root)
    version = properties.get("version", "")
    require(
        re.fullmatch(r"\d+\.\d+\.\d+", version), "Missing or invalid project version"
    )
    filename = f"patches-{version}.mpp"
    bundle = bundle or root / "patches/build/libs" / filename
    evidence = evidence or root / "patches/build/reports/catalog-evidence.json"
    require(bundle.name == filename, "Bundle filename differs from project version")
    require(
        release_tag is None or release_tag == f"v{version}",
        "Release tag differs from project version",
    )
    data = bundle.read_bytes()
    digest = hashlib.sha256(data).hexdigest()
    signer = bundle_signer(root, data, required=True)
    with zipfile.ZipFile(bundle) as archive:
        require(
            {"classes.dex", "extensions/messenger.mpe"}.issubset(archive.namelist()),
            "Incomplete Android bundle",
        )
        check_class_versions(archive)
        manifest = (
            archive.read("META-INF/MANIFEST.MF")
            .decode("utf-8")
            .replace("\r\n ", "")
            .replace("\n ", "")
        )
        attributes = dict(
            line.split(": ", 1) for line in manifest.splitlines() if ": " in line
        )
    require(
        attributes.get("Version") == version,
        "Bundle manifest version differs from source",
    )
    # Two missing values are equal, so a source without its timestamp would compare nothing.
    require(
        re.fullmatch(r"\d+", properties.get("bundleTimestampMillis", "")),
        "Source has no bundle timestamp",
    )
    require(
        attributes.get("Timestamp") == properties["bundleTimestampMillis"],
        "Bundle timestamp differs from source",
    )

    index = read_json(root / "patches-bundle.json")
    check_source_index(index, version, properties, signer)

    public = read_json(root / "patches-list.json")
    fresh = read_json(evidence)
    require(
        fresh.get("bundle") == filename and fresh.get("sha256") == digest,
        "Catalog evidence is stale for this bundle; run :patches:checkPatchCatalog",
    )
    require(fresh.get("dexValidated") is True, "Missing structural DEX validation")
    require(
        json.dumps(public, sort_keys=True, allow_nan=False)
        == json.dumps(fresh.get("catalog"), sort_keys=True, allow_nan=False),
        "Public catalog differs from loaded bundle metadata",
    )
    require(public.get("version") == version, "Catalog version differs from source")
    entries = public.get("patches")
    check_catalog_entries(entries)

    readme = (root / "README.md").read_text(encoding="utf-8")
    badges = re.findall(r"shields\.io/badge/version-([^-/\s]+)-", readme)
    require(badges == [version], "README version badge differs from source")
    hashes = re.findall(
        r"^([a-f0-9]{64})\s+(patches-[\d.]+\.mpp)\s*$", readme, re.MULTILINE
    )
    require(
        hashes == [(digest, filename)],
        "README artifact checksum differs from built bundle",
    )
    # Manager 2.3 shows this fingerprint when it meets the source, for people to compare.
    key_fingerprint = bundle_signature.fingerprint(signer)
    require(
        f"`{key_fingerprint}`" in readme,
        "README doesn't print the bundle signing key's fingerprint",
    )
    check_release_links(readme, version)
    check_install_text(root, readme, version, entries, attributes.get("Patcher-Version"))
    check_release_history(root, version, index)
    check_extension_version(root)
    if checksums is not None:
        require(
            checksums.read_text(encoding="utf-8").strip() == f"{digest}  {filename}",
            "Release checksum file differs from built bundle",
        )
    return (
        f"Release metadata passed: v{version}, {len(entries)} patches, SHA-256 {digest}, "
        f"signed by {key_fingerprint}"
    )


def verify_metadata(root, version=None, summary=None):
    """verify()'s README, bug form, source index and release notes checks, with no bundle.

    verify() reads the bundle's signature first, so an unsigned local build never reached these,
    and v0.28.0, v0.32.0 and v0.33.0 each failed one only after the gate. release.ps1 runs this in
    -DryRun and preflight. Once prepare has cut [version] they hold the text to it, the patcher to
    the toml pin and the key to morphe-signing.pub. Before the cut, when CHANGELOG still opens with
    Unreleased, the text prepare rewrites has to name the published version it moves from, and the
    notes are written from the Unreleased section with [summary], the release summary's text.
    """
    properties = read_properties(root)
    version = version or properties.get("version", "")
    require(re.fullmatch(r"\d+\.\d+\.\d+", version), "Missing or invalid release version")
    index = read_json(root / "patches-bundle.json")
    published = str(index.get("version") or "")
    headings = re.findall(
        r"^## (.+?)\r?$", (root / "CHANGELOG.md").read_text(encoding="utf-8"), re.MULTILINE
    )
    first = headings[0] if headings else ""
    cut = first.startswith(version + " (")
    if not cut:
        require(
            first == "Unreleased",
            f"The first CHANGELOG heading is '{first}', neither Unreleased nor {version}",
        )
        require(
            re.fullmatch(r"\d+\.\d+\.\d+", published)
            and tuple(map(int, version.split("."))) > tuple(map(int, published.split("."))),
            f"{version} isn't newer than the published {published}",
        )
        require(summary is not None and summary.strip(), "Before the cut, the release summary is needed")
    # The version README and the bug form name now: the release once it's cut, before that the
    # published one, which prepare's rewrite looks for.
    named = version if cut else published
    readme = (root / "README.md").read_text(encoding="utf-8")
    require(
        re.findall(r"shields\.io/badge/version-([^-/\s]+)-", readme) == [named],
        f"README version badge doesn't name {named}",
    )
    check_release_links(readme, named)
    catalog = read_json(root / "patches-list.json")
    entries = catalog.get("patches")
    check_catalog_entries(entries)
    check_install_text(root, readme, named, entries, pinned_patcher(root))
    public_key = bundle_signature.read_public(root / BUNDLE_PUBLIC_KEY)
    require(
        f"`{bundle_signature.fingerprint(public_key)}`" in readme,
        "README doesn't print the bundle signing key's fingerprint",
    )
    check_extension_version(root)
    if cut:
        require(properties.get("version") == version, "gradle.properties isn't at the release version")
        require(
            re.fullmatch(r"\d+", properties.get("bundleTimestampMillis", "")),
            "Source has no bundle timestamp",
        )
        check_source_index(index, version, properties, public_key)
        require(catalog.get("version") == version, "Catalog version differs from source")
        check_release_history(root, version, index)
    try:
        notes = release_notes.build_notes(root, version, pending_summary=None if cut else summary)
    except release_notes.NotesError as error:
        raise ValueError(f"Release notes: {error}") from None
    state = "cut" if cut else f"not cut yet, the text still names {published}"
    return (
        f"Release text passed without a bundle: v{version} ({state}), {len(entries)} patches, "
        f"patcher {pinned_patcher(root)}, {notes.count(chr(10) + '- ')} note bullets"
    )


def tagged_public_feed(root, version):
    """Return patches-bundle.json exactly as committed at the public release tag."""
    try:
        result = subprocess.run(
            ["git", "cat-file", "blob", f"refs/tags/v{version}:patches-bundle.json"],
            cwd=root,
            capture_output=True,
            timeout=60,
            check=False,
        )
    except (OSError, subprocess.SubprocessError) as error:
        raise ValueError(
            f"Couldn't read the v{version} public feed with git: {error}"
        ) from error
    require(
        result.returncode == 0,
        f"Release tag v{version} or its patches-bundle.json is missing: "
        + result.stderr.decode("utf-8", "replace").strip(),
    )
    return result.stdout


def verify_development(root, bundle, evidence, held_index_sha256, checksums=None):
    """Check current source metadata while preserving an intentionally older feed."""
    require(
        re.fullmatch(r"[a-fA-F0-9]{64}", held_index_sha256 or ""),
        "A recorded held-index SHA-256 is required",
    )
    require(
        hashlib.sha256((root / "patches-bundle.json").read_bytes()).hexdigest()
        == held_index_sha256.lower(),
        "Held public metadata changed",
    )
    properties = dict(
        re.findall(
            r"^([A-Za-z][A-Za-z0-9.]*)=(.+)$",
            (root / "gradle.properties").read_text(encoding="utf-8"),
            re.MULTILINE,
        )
    )
    version = properties.get("version", "")
    require(re.fullmatch(r"\d+\.\d+\.\d+", version), "Invalid project version")
    require(
        bundle.name == f"patches-{version}.mpp", "Bundle filename differs from source"
    )
    data = bundle.read_bytes()
    digest = hashlib.sha256(data).hexdigest()
    # A development build may go unsigned, but a signature it carries has to be the release key's.
    bundle_signer(root, data, required=False)
    with zipfile.ZipFile(bundle) as archive:
        require(archive.testzip() is None, "Corrupt bundle entry")
        check_class_versions(archive)
        manifest = (
            archive.read("META-INF/MANIFEST.MF")
            .decode("utf-8")
            .replace("\r\n ", "")
            .replace("\n ", "")
        )
        attributes = dict(
            line.split(": ", 1) for line in manifest.splitlines() if ": " in line
        )
    require(attributes.get("Version") == version, "Bundle version differs from source")
    # Two missing values are equal, so a source without its timestamp would compare nothing.
    require(
        re.fullmatch(r"\d+", properties.get("bundleTimestampMillis", "")),
        "Source has no bundle timestamp",
    )
    require(
        attributes.get("Timestamp") == properties["bundleTimestampMillis"],
        "Bundle timestamp differs from source",
    )
    fresh = read_json(evidence)
    catalog = read_json(root / "patches-list.json")
    require(
        fresh.get("bundle") == bundle.name and fresh.get("sha256") == digest,
        "Catalog evidence is stale for this bundle",
    )
    require(fresh.get("dexValidated") is True, "Missing structural DEX validation")
    require(
        json.dumps(catalog, sort_keys=True, allow_nan=False)
        == json.dumps(fresh.get("catalog"), sort_keys=True, allow_nan=False),
        "Development catalog differs from loaded bundle metadata",
    )
    require(catalog.get("version") == version, "Catalog version differs from source")
    entries = catalog.get("patches")
    require(
        isinstance(entries, list)
        and bool(entries)
        and all(
            isinstance(entry, dict) and isinstance(entry.get("name"), str)
            for entry in entries
        ),
        "Invalid development patch entries",
    )
    require(
        len({entry["name"] for entry in entries}) == len(entries),
        "Duplicate catalog patch names",
    )
    index = read_json(root / "patches-bundle.json")
    public_version = index.get("version", "")
    require(
        re.fullmatch(r"\d+\.\d+\.\d+", public_version), "Invalid held public version"
    )
    require(
        tuple(map(int, public_version.split(".")))
        < tuple(map(int, version.split("."))),
        "Held public version must be older than development",
    )
    require(
        index.get("download_url")
        == f"https://github.com/SysAdminDoc/HushMessenger/releases/download/v{public_version}/patches-{public_version}.mpp",
        "Invalid held download URL",
    )
    # The operator's hash only pins the file it was taken from; the tag pins what was published.
    # Git stores this text file with LF endings, so a CRLF checkout of the same feed matches.
    feed = (root / "patches-bundle.json").read_bytes()
    tagged = tagged_public_feed(root, public_version)
    require(
        feed == tagged or feed.replace(b"\r\n", b"\n") == tagged,
        f"Held public feed differs from patches-bundle.json at tag v{public_version}",
    )
    readme = (root / "README.md").read_text(encoding="utf-8")
    require(
        re.findall(r"shields\.io/badge/development-([^-/\s]+)-", readme) == [version],
        "README development badge differs from source",
    )
    headings = re.findall(
        r"^## (.+)$", (root / "CHANGELOG.md").read_text(encoding="utf-8"), re.MULTILINE
    )
    require(
        bool(headings) and headings[0] == "Unreleased",
        "Development changes need an Unreleased changelog entry",
    )
    extension = (root / "extensions/messenger/build.gradle.kts").read_text(
        encoding="utf-8"
    )
    require(
        re.findall(r"versionName\s*=\s*([^\n]+)", extension)
        == ["project.version.toString()"],
        "Extension version name must follow the project",
    )
    if checksums is not None:
        require(
            checksums.read_text(encoding="utf-8").strip() == f"{digest}  {bundle.name}",
            "Development checksum differs from frozen bundle",
        )
    return f"Development metadata passed: v{version}, {len(entries)} patches, held public v{public_version}, SHA-256 {digest}"


def stop_process_tree(process):
    """Kill a validation run together with the Gradle JVMs it started."""
    with contextlib.suppress(OSError, subprocess.SubprocessError):
        if sys.platform == "win32":
            subprocess.run(
                ["taskkill", "/T", "/F", "/PID", str(process.pid)],
                capture_output=True,
                timeout=60,
                check=False,
            )
        else:
            os.killpg(process.pid, signal.SIGKILL)
    process.kill()


def run_bounded(command, *, timeout, capture_output=False, **kwargs):
    """subprocess.run that stops the whole process tree when the limit passes.

    Through the build queue the direct child is PowerShell, which starts the real job.
    subprocess.run kills only that child and then waits on pipes the job still holds, so a
    hung job would hang the caller and keep running outside any queue slot.
    """
    if capture_output:
        kwargs["stdout"] = kwargs["stderr"] = subprocess.PIPE
    with subprocess.Popen(command, start_new_session=sys.platform != "win32", **kwargs) as process:
        try:
            stdout, stderr = process.communicate(timeout=timeout)
        except subprocess.TimeoutExpired:
            stop_process_tree(process)
            with contextlib.suppress(subprocess.TimeoutExpired):
                process.communicate(timeout=30)
            raise subprocess.TimeoutExpired(command, timeout) from None
        except BaseException:
            stop_process_tree(process)
            raise
    return subprocess.CompletedProcess(command, process.returncode, stdout, stderr)


def validate_catalog(root, bundle, evidence):
    """Run the same catalog/definition checks without invoking a bundle producer."""
    evidence.unlink(missing_ok=True)
    limit = time_limit(CATALOG_TIMEOUT, gradle_job=True)
    process = subprocess.Popen(
        gradle(
            root,
            [
                ":patches:checkFrozenPatchCatalog",
                f"-PvalidationBundle={bundle.resolve()}",
                f"-PvalidationEvidence={evidence.resolve()}",
                "--no-daemon",
                "--no-configuration-cache",
            ],
        ),
        cwd=root,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        text=True,
        encoding="utf-8",
        errors="replace",
        start_new_session=sys.platform != "win32",
    )
    try:
        stdout, stderr = process.communicate(timeout=limit)
    except subprocess.TimeoutExpired:
        # Killing only the wrapper leaves the Gradle JVM holding the output pipes.
        stop_process_tree(process)
        try:
            stdout, stderr = process.communicate(timeout=30)
        except subprocess.TimeoutExpired:
            stdout, stderr = "", "A leftover process still holds the output pipes."
        raise ValueError(
            f"Catalog/DEX validation timed out after {limit} s\n"
            + (stdout + stderr)[-4000:]
        ) from None
    require(
        process.returncode == 0,
        "Catalog/DEX validation failed\n" + (stdout + stderr)[-4000:],
    )


def mutable_output(root, path):
    relative = (
        path.resolve().relative_to(root.resolve())
        if path.resolve().is_relative_to(root.resolve())
        else None
    )
    return relative is not None and any(
        part.lower() in {"build", ".gradle"} for part in relative.parts
    )


def freeze_development(root, bundle, destination, held_index_sha256):
    require(
        not mutable_output(root, destination),
        "Freeze destination must be outside mutable Gradle outputs",
    )
    require(not destination.exists(), "Freeze destination already exists")
    original = bundle.read_bytes()
    digest = hashlib.sha256(original).hexdigest()
    destination.parent.mkdir(parents=True, exist_ok=True)
    staging = Path(tempfile.mkdtemp(prefix=".hush-freeze-", dir=destination.parent))
    try:
        frozen = staging / bundle.name
        frozen.write_bytes(original)
        evidence = staging / "catalog-evidence.json"
        validate_catalog(root, frozen, evidence)
        message = verify_development(root, frozen, evidence, held_index_sha256)
        require(
            hashlib.sha256(bundle.read_bytes()).hexdigest() == digest,
            "Producer bundle changed during validation",
        )
        require(
            hashlib.sha256(frozen.read_bytes()).hexdigest() == digest,
            "Validated snapshot changed",
        )
        (staging / "SHA256SUMS.txt").write_text(
            f"{digest}  {bundle.name}\n", encoding="utf-8", newline="\n"
        )
        staging.rename(destination)
    except Exception as error:
        if not remove_staging(staging):
            raise ValueError(f"{error}\nLeftover staging folder: {staging}") from error
        raise
    except BaseException:
        remove_staging(staging)
        raise
    return message + f"\nFrozen bundle: {destination / bundle.name}"


def remove_staging(path):
    """Delete a freeze staging folder, allowing Windows time to release files a JVM held."""
    for delay in (*STAGING_REMOVAL_DELAYS, None):
        try:
            shutil.rmtree(path)
            return True
        except FileNotFoundError:
            return True
        except PermissionError:
            if delay is None:
                return False
            time.sleep(delay)


def signer_fingerprints(path):
    """SHA256 fingerprints, as ssh-keygen -l prints them, of the keys an allowed_signers file lists."""
    prints = []
    for line in path.read_text(encoding="utf-8").splitlines():
        fields = line.split()
        if not fields or fields[0].startswith("#"):
            continue
        at = next((i for i, f in enumerate(fields) if f.startswith(KEY_TYPES)), None)
        if at is None or at + 1 >= len(fields):
            raise ValueError(f"{path.name} has a signer line with no key: {line[:60]!r}")
        digest = hashlib.sha256(base64.b64decode(fields[at + 1])).digest()
        prints.append("SHA256:" + base64.b64encode(digest).decode().rstrip("="))
    return prints


def verify_signature(root, checksums):
    """Check <checksums>.sig with ssh-keygen against the committed release_signers file."""
    signature = checksums.with_name(checksums.name + ".sig")
    require(signature.is_file(), f"Missing signature file {signature.name}")
    ssh_keygen = shutil.which("ssh-keygen")
    require(
        ssh_keygen is not None,
        "ssh-keygen (OpenSSH 8.1 or newer) is needed to check the signature",
    )
    with checksums.open("rb") as data:
        result = subprocess.run(
            [
                ssh_keygen,
                "-Y",
                "verify",
                "-f",
                str(root / RELEASE_SIGNERS),
                "-I",
                RELEASE_SIGNER,
                "-n",
                SIGNATURE_NAMESPACE,
                "-s",
                str(signature),
            ],
            stdin=data,
            capture_output=True,
            timeout=60,
            check=False,
        )
    output = (result.stdout + result.stderr).decode("utf-8", "replace").strip()
    require(
        result.returncode == 0,
        f"{checksums.name} isn't signed by the key in {RELEASE_SIGNERS.as_posix()}: {output}",
    )
    return output


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--root", type=Path, default=Path(__file__).resolve().parents[1]
    )
    parser.add_argument("--bundle", type=Path)
    parser.add_argument("--evidence", type=Path)
    parser.add_argument("--release-tag")
    parser.add_argument("--checksums", type=Path)
    parser.add_argument(
        "--development",
        action="store_true",
        help="validate development while keeping the public feed held",
    )
    parser.add_argument(
        "--held-index-sha256", help="recorded SHA-256 of the unchanged public feed"
    )
    parser.add_argument(
        "--freeze",
        type=Path,
        help="new directory for the validated bundle, catalog evidence and checksum",
    )
    parser.add_argument(
        "--bundle-sha256",
        help="expected frozen bundle hash when rechecking development",
    )
    parser.add_argument(
        "--verify-signature",
        action="store_true",
        help="also check <checksums>.sig against scripts/release_signers",
    )
    parser.add_argument(
        "--describe",
        action="store_true",
        help="write the release's CHANGELOG groups after the source index description's summary",
    )
    parser.add_argument(
        "--metadata-only",
        action="store_true",
        help="check the README, bug form, source index and release notes without a bundle"
        " (release.ps1 -DryRun and preflight); --release-tag names the release",
    )
    parser.add_argument(
        "--summary",
        type=Path,
        help="with --metadata-only before the cut: the release summary file the notes open with",
    )
    args = parser.parse_args(argv)
    args.root = args.root.resolve()
    checks = (
        args.bundle,
        args.evidence,
        args.release_tag,
        args.checksums,
        args.development,
        args.held_index_sha256,
        args.freeze,
        args.bundle_sha256,
        args.verify_signature,
    )
    if args.describe and (any(checks) or args.metadata_only):
        parser.error("--describe only writes the source index description")
    if args.metadata_only and any(check for check in checks if check is not args.release_tag):
        parser.error("--metadata-only reads no bundle, evidence or checksum; --release-tag is its only other option")
    if args.summary and not args.metadata_only:
        parser.error("--summary goes with --metadata-only")
    if args.metadata_only and args.release_tag and not re.fullmatch(r"v\d+\.\d+\.\d+", args.release_tag):
        parser.error("--release-tag names the release as v<major>.<minor>.<patch>")
    if args.verify_signature and args.checksums is None:
        parser.error("--verify-signature needs --checksums")
    if args.development:
        if args.evidence:
            parser.error(
                "development validation reloads the bundle instead of accepting supplied evidence"
            )
        if not args.held_index_sha256 or args.release_tag:
            parser.error(
                "--development needs --held-index-sha256 and cannot propose a release tag"
            )
        if not args.freeze and (args.bundle is None or args.bundle_sha256 is None):
            parser.error("development rechecks need --bundle and --bundle-sha256")
        if args.freeze and (
            args.checksums or args.bundle_sha256 or args.verify_signature
        ):
            parser.error("freeze first, then sign and recheck the frozen checksum")
    elif args.freeze or args.held_index_sha256 or args.bundle_sha256:
        parser.error("development options need --development")
    try:
        if args.describe:
            print(describe(args.root))
            return 0
        if args.metadata_only:
            summary = args.summary.read_text(encoding="utf-8") if args.summary else None
            version = args.release_tag[1:] if args.release_tag else None
            print(verify_metadata(args.root, version, summary))
            return 0
        if args.development:
            bundle = args.bundle
            if bundle is None:
                version = re.search(
                    r"^version=(.+)$",
                    (args.root / "gradle.properties").read_text(encoding="utf-8"),
                    re.MULTILINE,
                )
                require(version is not None, "Missing project version")
                bundle = args.root / "patches/build/libs" / f"patches-{version[1]}.mpp"
            if args.freeze:
                print(
                    freeze_development(
                        args.root, bundle, args.freeze, args.held_index_sha256
                    )
                )
            else:
                require(
                    not mutable_output(args.root, bundle),
                    "Recheck requires a frozen bundle outside Gradle outputs",
                )
                require(
                    hashlib.sha256(bundle.read_bytes()).hexdigest()
                    == args.bundle_sha256,
                    "Frozen bundle checksum changed",
                )
                with tempfile.TemporaryDirectory(prefix="hush-catalog-") as temporary:
                    evidence = Path(temporary) / "catalog-evidence.json"
                    validate_catalog(args.root, bundle, evidence)
                    print(
                        verify_development(
                            args.root,
                            bundle,
                            evidence,
                            args.held_index_sha256,
                            args.checksums,
                        )
                    )
                require(
                    hashlib.sha256(bundle.read_bytes()).hexdigest()
                    == args.bundle_sha256,
                    "Frozen bundle changed during validation",
                )
            if args.verify_signature:
                print(verify_signature(args.root, args.checksums))
                require(
                    hashlib.sha256(bundle.read_bytes()).hexdigest()
                    == args.bundle_sha256,
                    "Frozen bundle changed during signature verification",
                )
            require(
                hashlib.sha256(
                    (args.root / "patches-bundle.json").read_bytes()
                ).hexdigest()
                == args.held_index_sha256.lower(),
                "Held public metadata changed during validation",
            )
            return 0
        print(
            verify(
                args.root, args.bundle, args.evidence, args.release_tag, args.checksums
            )
        )
        if args.verify_signature:
            print(verify_signature(args.root, args.checksums))
        return 0
    except (
        OSError,
        ValueError,
        TypeError,
        AttributeError,
        KeyError,
        zipfile.BadZipFile,
        zlib.error,
        subprocess.SubprocessError,
    ) as error:
        print(f"CHECK FAILED: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
