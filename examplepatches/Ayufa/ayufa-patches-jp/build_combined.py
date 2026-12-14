#!/usr/bin/env python3
"""Build the combined Ayufa Patches JP bundle (one .mpp).

Both patch sets are kept in this repository as translated source
copies (the "clone upstream + translate only" model, v1.2.0+):

- sources/piko: a copy of upstream crimera/piko (branch ``x-lite``,
  stripped to the NewX patch set) with the Japanese strings applied
  in-tree: the Piko settings UI resources under
  addresources/values-ja-rJP/ and the NewX patch descriptions
  translated in the patch declarations (patch names stay upstream
  English: the patcher executes patches sorted by name, so names are
  never translated). The upstream base commit is recorded in
  sources/piko/UPSTREAM_BASE.md.
- sources/lurk: a translated source copy of jordanwoodson/lurk-morphe-patches
  (Twitch, Kick and Rumble), with Japanese UI strings added at
  lurk/strings/ja.json and all patch descriptions translated in-tree
  (patch names stay upstream English). The upstream base commit and
  tag are recorded in sources/lurk/UPSTREAM_BASE.md.

The build itself adds no patch machinery of its own:

1. Copy sources/piko into a temporary directory (it is the build
   host: a full Piko tree with the Morphe Gradle plugin).
2. Pin the Morphe patcher version in the temporary tree's version
   catalog (see _override_patcher_version). The pin to 2.6.0 was
   introduced for the former KakaoTalk patch set and is retained:
   the X/Lurk sets build against it. Accompanying that, rewrite
   the host utility's one pre-2.4 generic PatchContext bound
   (see _adapt_piko_patch_context).
3. Report the Japanese translation coverage of the Piko settings UI
   (untranslated keys fall back to English at runtime).
4. Inject the Lurk patch set from sources/lurk: patch sources,
   patch resources (kick/, lurk/, rumble/), compiled Hermes runtime
   bundles (kick/chat.hbc, twitch/chat.hbc, twitch/delayed.hbc), and
   the extensions/lurk module (adapted from extensions/shared to
   avoid colliding with Piko's extensions/shared).
5. Rewrite the bundle metadata (name/description/source/author) in
   the temporary tree and set the bundle version.
6. Run ``./gradlew clean buildAndroid`` and copy out
   patches-<version>.mpp. A patches list is generated afterwards on a
   best-effort basis for verification/release metadata; the release
   workflow fails if the list is missing (v1.1.0 shipped without one).

Upstream repositories are only ever read (fetched / merged into the
source copies by the daily sync), never written. All build-time
adaptations happen inside the throwaway build tree.
"""

import argparse
import hashlib
import json
import os
import platform
import re
import shutil
import struct
import subprocess
import tempfile
import time
from dataclasses import dataclass, field
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent

# X side: translated source copy of crimera/piko@x-lite kept in this
# repository (see docs/UPSTREAM.md). Its patches/src tree doubles as
# the build host for the combined bundle.
PIKO_SOURCES = REPO_ROOT / "sources" / "piko"
PIKO_BASE_FILE = PIKO_SOURCES / "UPSTREAM_BASE.md"
XLITE_CONSTANTS = (
    "patches/src/main/kotlin/app/crimera/patches/newx/utils/Constants.kt"
)
ADDRESOURCES_DIR = "patches/src/main/resources/addresources"

# Lurk side: translated source copy of jordanwoodson/lurk-morphe-patches
# (Twitch, Kick, Rumble) kept in this repository (see docs/UPSTREAM.md).
# Injected into the build tree hosted by the Piko copy.
LURK_SOURCES = REPO_ROOT / "sources" / "lurk"
LURK_BASE_FILE = LURK_SOURCES / "UPSTREAM_BASE.md"
LURK_OKHTTP_COORDINATE = "com.squareup.okhttp3:okhttp:4.12.0"

# Pinned Hermes compiler versions and SHA-256 digests from
# sources/lurk/bin/lib/compile-hermes.py (used to compile
# sources/lurk/patches/src/main/runtime/{kick,twitch}/*.js into .hbc).
_HERMES_VERSIONS = {98: "250829098.0.19", 99: "260318099.0.4"}
_HERMES_SHA256 = {
    98: {
        "linux64-bin": "925ddf1bc2f17578e8af5df391c9d84dbd98441540fb43257aac3ef75c54b749",
        "osx-bin": "fb0887abe00d833c7fbd6617e6b698a8e52065278cbf5d34822839e5f2dc0830",
        "win64-bin": "eb0a9422d83b6429d8616d8653c4904234c1fddf58a0ee29effe4ebf2246fe02",
    },
    99: {
        "linux64-bin": "44d76b1e385b6584380e95e5c63d9f98a4f812cd3cc7aa0500bacd3c39fe0987",
        "osx-bin": "1ce56f036bdadab6027cfd22a43e40640212562746b1d3ec29b62ca4b13f9a23",
        "win64-bin": "7cb85cd14f918a5b81612ca2d273f646967ed59a615ee4daf7f2c51b158864df",
    },
}

# Combined bundle metadata written into the temporary tree's
# patches/build.gradle.kts about block (ends up in the .mpp MANIFEST).
BUNDLE_NAME = "Ayufa Patches JP"
BUNDLE_DESCRIPTION = (
    "X (NewX)・Twitch・Kick・Rumble の Morphe パッチを1つにまとめた日本語化バンドル"
)
BUNDLE_SOURCE = "https://github.com/Ayufa/ayufa-patches-jp"
BUNDLE_AUTHOR = "Ayufa"
BUNDLE_CONTACT = ""
BUNDLE_WEBSITE = "https://github.com/Ayufa/ayufa-patches-jp"
BUNDLE_LICENSE = "GNU General Public License v3.0"


def piko_base_commit() -> str:
    """Upstream piko commit the sources/piko copy is based on."""
    match = re.search(
        r"^- commit:\s*([0-9a-f]{40})\s*$",
        PIKO_BASE_FILE.read_text(encoding="utf-8"),
        re.M,
    )
    if not match:
        raise ValueError(f"No base commit recorded in {PIKO_BASE_FILE}")
    return match.group(1)


def _string_keys(xml_text: str) -> set[str]:
    return set(re.findall(r'<string\s+name="([^"]+)"', xml_text))


def report_translation_coverage(piko_directory: Path) -> None:
    """Report untranslated Piko settings strings in the source copy.

    Missing keys are not an error: Android falls back to the default
    (English) resources, so new upstream strings stay visible in
    English until they are translated. They are reported here so a
    release log shows the translation coverage.
    """
    english_file = (
        piko_directory / ADDRESOURCES_DIR / "values" / "newx" / "strings.xml"
    )
    japanese_file = (
        piko_directory / ADDRESOURCES_DIR / "values-ja-rJP" / "newx" / "strings.xml"
    )
    if not japanese_file.is_file():
        print("No Japanese settings resources in sources/piko; building untranslated")
        return
    english_keys = _string_keys(english_file.read_text(encoding="utf-8"))
    japanese_keys = _string_keys(japanese_file.read_text(encoding="utf-8"))
    missing = sorted(english_keys - japanese_keys)
    if missing:
        print(
            f"  {len(missing)} untranslated string(s) fall back to English: "
            + ", ".join(missing)
        )
    else:
        print(f"  translation coverage: {len(japanese_keys)}/{len(english_keys)}")


def get_supported_versions(constants: str) -> frozenset[str]:
    """Return the X-Lite app versions supported by the Piko source copy."""
    versions = frozenset(
        re.findall(r'AppTarget\(version\s*=\s*"([^"]+)"\)', constants)
    )
    if not versions:
        raise ValueError("Could not find X-Lite compatible app versions in Piko")
    return versions


def _copy_tree(source: Path, destination: Path) -> None:
    if not source.is_dir():
        raise FileNotFoundError(f"Source tree is missing: {source}")
    shutil.copytree(source, destination, dirs_exist_ok=True)
    print(f"Copied tree: {source} -> {destination}")


def _strip_extension_dsl(build_file: Path) -> None:
    """Remove the Morphe plugin 2.0.0 ``extension { ... }`` block.

    The Twitch extension build file was written for app.morphe.patches
    plugin 2.0.0, where the .mpe output name is declared explicitly.
    The Piko build tree uses plugin 1.3.4, which derives the name from
    the module path instead (extensions/twitch -> extensions/twitch.mpe,
    the same value), and does not know the block. The block is flat
    (no nested braces), so a line-based removal is exact.
    """
    lines = build_file.read_text(encoding="utf-8").splitlines(keepends=True)
    kept: list[str] = []
    removed = 0
    index = 0
    while index < len(lines):
        if lines[index].strip() == "extension {":
            end = index + 1
            while end < len(lines) and lines[end].strip() != "}":
                end += 1
            if end >= len(lines):
                raise ValueError(f"Unterminated extension block in {build_file}")
            removed += 1
            index = end + 1
            # Swallow one following blank line to keep the file tidy.
            if index < len(lines) and lines[index].strip() == "":
                index += 1
            continue
        kept.append(lines[index])
        index += 1
    if removed != 1:
        raise ValueError(
            f"Expected exactly one extension block in {build_file}, removed {removed}"
        )
    build_file.write_text("".join(kept), encoding="utf-8")
    print(f"Adapted {build_file}: removed extension {{}} block")


# Packages of the injected extensions whose classes are referenced
# from patches by class-name strings and therefore need an explicit
# keep in the extension R8 step.
_PROGUARD_KEEPS = (
    "io.github.jordanwoodson",
)


def _append_proguard_keep(piko_directory: Path) -> None:
    """Keep the injected extension classes in the extension R8 step.

    The Piko tree's extensions/proguard-rules.pro only keeps
    app.morphe.**, app.revanced.** and com.google.**. The Lurk
    extension lives in io.github.jordanwoodson.**, so it needs an
    explicit keep. Idempotent: each keep is appended only when its
    package is not mentioned yet.
    """
    rules = piko_directory / "extensions" / "proguard-rules.pro"
    text = rules.read_text(encoding="utf-8")
    for package in _PROGUARD_KEEPS:
        if package not in text:
            keep = f"-keep class {package}.** {{\n  *;\n}}\n"
            text = text.rstrip("\n") + "\n\n" + keep
    rules.write_text(text, encoding="utf-8")
    print(
        "Adapted extensions/proguard-rules.pro: keep "
        + " and ".join(f"{package}.**" for package in _PROGUARD_KEEPS)
    )


def _rewrite_about_block(piko_directory: Path) -> None:
    """Point the bundle metadata (MANIFEST) at the combined project.

    Replacements are scoped to the ``about { ... }`` block: the same
    file has other ``description =`` assignments in task registrations
    that must not be touched.
    """
    build_file = piko_directory / "patches" / "build.gradle.kts"
    lines = build_file.read_text(encoding="utf-8").splitlines(keepends=True)

    start = next(
        (i for i, line in enumerate(lines) if line.strip() == "about {"),
        None,
    )
    if start is None:
        raise ValueError("No about block in patches/build.gradle.kts")
    end = next(
        (
            i
            for i in range(start + 1, len(lines))
            if lines[i].rstrip() == "    }"
        ),
        None,
    )
    if end is None:
        raise ValueError("Unterminated about block in patches/build.gradle.kts")

    values = {
        "name": BUNDLE_NAME,
        "description": BUNDLE_DESCRIPTION,
        "source": BUNDLE_SOURCE,
        "author": BUNDLE_AUTHOR,
        "contact": BUNDLE_CONTACT,
        "website": BUNDLE_WEBSITE,
        "license": BUNDLE_LICENSE,
    }
    for key, value in values.items():
        pattern = re.compile(rf'^(\s*{key}\s*=\s*)"[^"]*"')
        replaced = 0
        for i in range(start + 1, end):
            lines[i], count = pattern.subn(
                rf'\g<1>"{value}"', lines[i], count=1
            )
            replaced += count
        if replaced != 1:
            raise ValueError(
                f"Expected exactly one about.{key} in patches/build.gradle.kts, "
                f"replaced {replaced}"
            )
    build_file.write_text("".join(lines), encoding="utf-8")
    print("Rewrote bundle about metadata for Ayufa Patches JP")


def prepare_build_tree(piko_directory: Path) -> None:
    """Copy the sources/piko tree into the throwaway build directory."""
    _copy_tree(PIKO_SOURCES, piko_directory)
    # The copy carries upstream's own stale patches-list.json; remove
    # it so only a list generated by this build can be picked up.
    stale_list = piko_directory / "patches-list.json"
    if stale_list.exists():
        stale_list.unlink()
        print("Removed stale patches-list.json from the build tree")


def _adapt_lurk_extension_build(build_file: Path) -> None:
    """Adapt Lurk's extensions/shared/build.gradle.kts for the Piko host tree."""
    _strip_extension_dsl(build_file)
    text = build_file.read_text(encoding="utf-8")
    old_dep = "compileOnly(libs.okhttp)"
    count = text.count(old_dep)
    if count != 1:
        raise ValueError(
            f"Expected 1 occurrence of {old_dep!r} in {build_file}, found {count}"
        )
    text = text.replace(
        old_dep, f'compileOnly("{LURK_OKHTTP_COORDINATE}")'
    )
    build_file.write_text(text, encoding="utf-8")
    print(f"Adapted {build_file}: pinned okhttp coordinate")


def _adapt_lurk_extension_path(piko_directory: Path) -> None:
    """Point Lurk's SHARED_EXTENSION constant at extensions/lurk.mpe.

    The Piko build host already owns extensions/shared (extensions/shared.mpe),
    so Lurk's extension is injected as extensions/lurk (extensions/lurk.mpe).
    """
    target = (
        piko_directory
        / "patches"
        / "src"
        / "main"
        / "kotlin"
        / "io"
        / "github"
        / "jordanwoodson"
        / "patches"
        / "shared"
        / "Extensions.kt"
    )
    text = target.read_text(encoding="utf-8")
    old_val = '"extensions/shared.mpe"'
    count = text.count(old_val)
    if count != 1:
        raise ValueError(
            f"Expected 1 occurrence of {old_val!r} in {target}, found {count}"
        )
    target.write_text(
        text.replace(old_val, '"extensions/lurk.mpe"'), encoding="utf-8"
    )
    print("Adapted Extensions.kt: extensions/shared.mpe -> extensions/lurk.mpe")


def _resolve_hermes_compiler(family: int, temp_root: Path) -> tuple[Path, str, str]:
    """Return (hermesc binary path, compiler version, binary sha256)."""
    version = _HERMES_VERSIONS[family]
    folder = {
        "Linux": "linux64-bin",
        "Darwin": "osx-bin",
        "Windows": "win64-bin",
    }[platform.system()]
    install_dir = temp_root / f"hermes-compiler-{family}"
    install_dir.mkdir(parents=True, exist_ok=True)
    subprocess.run(
        [
            "npm",
            "install",
            "--no-save",
            "--no-audit",
            "--no-fund",
            "--prefix",
            str(install_dir),
            f"hermes-compiler@{version}",
        ],
        check=True,
    )
    package_file = install_dir / "node_modules" / "hermes-compiler" / "package.json"
    package = json.loads(package_file.read_text(encoding="utf-8"))
    if (
        package.get("name") != "hermes-compiler"
        or package.get("version") != version
        or package.get("repository", {}).get("url")
        != "git+ssh://git@github.com/facebook/hermes.git"
    ):
        raise ValueError(f"Unexpected hermes-compiler package provenance: {package}")
    binary = (
        package_file.parent
        / "hermesc"
        / folder
        / ("hermesc.exe" if platform.system() == "Windows" else "hermesc")
    )
    compiler_sha256 = hashlib.sha256(binary.read_bytes()).hexdigest()
    expected_sha256 = _HERMES_SHA256[family][folder]
    if compiler_sha256 != expected_sha256:
        raise ValueError(
            f"{binary} has SHA-256 {compiler_sha256}, expected {expected_sha256}"
        )
    banner = subprocess.check_output([str(binary), "-version"], text=True)
    if not re.search(rf"HBC bytecode version:\s*{family}\b", banner):
        raise ValueError(f"Hermes compiler bytecode family mismatch: {banner!r}")
    return binary, version, compiler_sha256


def compile_lurk_hermes_runtimes(piko_directory: Path, temp_root: Path) -> None:
    """Compile Lurk's JS runtimes into .hbc/.json resources in the build tree."""
    runtime_root = LURK_SOURCES / "patches" / "src" / "main" / "runtime"
    resources_root = piko_directory / "patches" / "src" / "main" / "resources"
    js_files = sorted(runtime_root.rglob("*.js"))
    if not js_files:
        raise FileNotFoundError(f"No Hermes runtime JS files found in {runtime_root}")

    compilers: dict[int, tuple[Path, str, str]] = {}
    for source in js_files:
        relative = source.relative_to(runtime_root)
        app = relative.parts[0]
        if app in ("kick", "twitch"):
            family = 99
        else:
            raise ValueError(f"Unknown Lurk Hermes runtime family: {relative}")
        if family not in compilers:
            compilers[family] = _resolve_hermes_compiler(family, temp_root)
        binary, version, compiler_sha256 = compilers[family]

        output = resources_root / relative.with_suffix(".hbc")
        output.parent.mkdir(parents=True, exist_ok=True)
        subprocess.run(
            [str(binary), "-O", "-emit-binary", "-out", str(output), str(source)],
            check=True,
        )
        data = output.read_bytes()
        if (
            len(data) < 32
            or data[:8] != bytes.fromhex("c61fbc03c103191f")
            or struct.unpack_from("<I", data, 8)[0] != family
        ):
            raise ValueError(f"Emitted HBC header mismatch for {output}")
        meta = {
            "format": 1,
            "version": family,
            "compiler": version,
            "compilerRepository": "https://github.com/facebook/hermes",
            "compilerSha256": compiler_sha256,
            "sourceSha256": hashlib.sha256(source.read_bytes()).hexdigest(),
            "bytecodeSha256": hashlib.sha256(data).hexdigest(),
        }
        output.with_suffix(".json").write_text(
            json.dumps(meta, sort_keys=True) + "\n", encoding="utf-8"
        )
        print(f"Compiled Lurk Hermes runtime: {relative} -> {output.name}")


def inject_lurk_sources(piko_directory: Path, temp_root: Path) -> None:
    """Copy the Lurk patch set from sources/lurk into the build tree."""
    subprocess.run(
        ["python3", str(LURK_SOURCES / "tests" / "shared" / "test_strings.py")],
        check=True,
    )
    patches_main = LURK_SOURCES / "patches" / "src" / "main"
    _copy_tree(
        patches_main / "kotlin" / "io",
        piko_directory / "patches" / "src" / "main" / "kotlin" / "io",
    )
    for resource_dir in ("kick", "lurk", "rumble"):
        _copy_tree(
            patches_main / "resources" / resource_dir,
            piko_directory / "patches" / "src" / "main" / "resources" / resource_dir,
        )
    compile_lurk_hermes_runtimes(piko_directory, temp_root)
    _copy_tree(
        LURK_SOURCES / "extensions" / "shared",
        piko_directory / "extensions" / "lurk",
    )
    _adapt_lurk_extension_build(
        piko_directory / "extensions" / "lurk" / "build.gradle.kts"
    )
    _adapt_lurk_extension_path(piko_directory)
    _append_proguard_keep(piko_directory)
    _rewrite_about_block(piko_directory)


# The Morphe patcher version the combined build pins in the build
# tree's version catalog, overriding the host (sources/piko)
# catalog's 2.3.0. KakaoTalk upstream v1.6.0 requires APIs the host's
# patcher does not have: the replaceStrings patch API added in
# patcher 2.5.0 and the lazy-evaluation fingerprint form
# (parameters/returnType lambdas) used with patcher 2.6. 2.6.0 is
# the patcher version of the KakaoTalk upstream's own base. The
# override was approved by the user on 2026-11-28; retire it when
# the piko base's catalog catches up (the count assertion in
# _override_patcher_version fails the build if the host line
# changes, which is the signal).
PATCHER_VERSION_OVERRIDE = "2.6.0"
_HOST_PATCHER_VERSION = "2.3.0"


def _override_patcher_version(piko_directory: Path) -> None:
    """Pin the build tree's Morphe patcher to PATCHER_VERSION_OVERRIDE.

    Build-tree only: the sources/piko copy keeps upstream's catalog
    untouched. Only the [versions] entry ``morphe-patcher`` is
    rewritten, and the replacement is count-asserted so a host
    catalog change fails the build here instead of silently
    pinning over a newer host version.
    """
    catalog = piko_directory / "gradle" / "libs.versions.toml"
    text = catalog.read_text(encoding="utf-8")
    old_line = f'morphe-patcher = "{_HOST_PATCHER_VERSION}"'
    count = text.count(old_line)
    if count != 1:
        raise ValueError(
            f"Expected 1 occurrence of {old_line!r} in {catalog}, "
            f"found {count}"
        )
    text = text.replace(
        old_line, f'morphe-patcher = "{PATCHER_VERSION_OVERRIDE}"'
    )
    catalog.write_text(text, encoding="utf-8")
    print(
        "Overrode catalog morphe-patcher: "
        f"{_HOST_PATCHER_VERSION} -> {PATCHER_VERSION_OVERRIDE}"
    )


# Companion adaptation to the patcher override above: patcher
# 2.4.0 made PatchContext non-generic, and the host piko code has
# exactly one pre-2.4 bound, ``<C : PatchContext<*>>`` in
# InstallAvailability.kt. That file's unsupportedOnMount helper is
# called from the NewX patch files, so the one stale token fails
# the whole :patches compile under the pinned patcher. The token
# occurs exactly once across the piko/twitch source copies. The
# rewrite below drops the star projection in the build tree only;
# the sources/piko copy keeps upstream's code untouched. Approved
# by the user on 2026-11-28; retire this adaptation when upstream
# piko adapts to patcher 2.4+ (the count assertion in
# _adapt_piko_patch_context fails the build once the token is
# gone, which is the signal).
def _adapt_piko_patch_context(piko_directory: Path) -> None:
    """Rewrite the host's one generic PatchContext bound for patcher 2.4+.

    Build-tree only. The replacement is count-asserted: exactly
    one occurrence of ``PatchContext<*>`` must be present in
    InstallAvailability.kt, so an upstream change to that file
    fails the build here instead of silently adapting more (or
    less) than intended.
    """
    target = (
        piko_directory
        / "patches"
        / "src"
        / "main"
        / "kotlin"
        / "app"
        / "crimera"
        / "patches"
        / "newx"
        / "utils"
        / "InstallAvailability.kt"
    )
    text = target.read_text(encoding="utf-8")
    old_token = "PatchContext<*>"
    count = text.count(old_token)
    if count != 1:
        raise ValueError(
            f"Expected 1 occurrence of {old_token!r} in {target}, "
            f"found {count}"
        )
    target.write_text(
        text.replace(old_token, "PatchContext"), encoding="utf-8"
    )
    print("Adapted InstallAvailability.kt: PatchContext<*> -> PatchContext")


def set_project_version(piko_directory: Path, version: str) -> None:
    """Set the version only in the temporary Piko tree used for a build."""
    properties_path = piko_directory / "gradle.properties"
    lines = properties_path.read_text(encoding="utf-8").splitlines(keepends=True)
    version_indexes = [
        index
        for index, line in enumerate(lines)
        if re.match(r"^\s*version\s*=", line)
    ]
    if len(version_indexes) != 1:
        raise ValueError("Piko gradle.properties must contain exactly one version")

    lines[version_indexes[0]] = f"version = {version}\n"
    properties_path.write_text("".join(lines), encoding="utf-8")


def lurk_base_info() -> tuple[str, str]:
    """Return (tag, commit) of the upstream lurk-morphe-patches base."""
    text = LURK_BASE_FILE.read_text(encoding="utf-8")
    tag_match = re.search(r"^- tag:\s*(\S+)\s*$", text, re.M)
    commit_match = re.search(r"^- commit:\s*([0-9a-f]{40})\s*$", text, re.M)
    if not tag_match or not commit_match:
        raise ValueError(f"Missing tag or commit in {LURK_BASE_FILE}")
    return tag_match.group(1), commit_match.group(1)


def get_lurk_supported_versions() -> dict[str, list[str]]:
    """Return supported app versions for Twitch, Kick and Rumble from Lurk."""
    result: dict[str, list[str]] = {}
    for app in ("twitch", "kick", "rumble"):
        constants = (
            LURK_SOURCES
            / "patches"
            / "src"
            / "main"
            / "kotlin"
            / "io"
            / "github"
            / "jordanwoodson"
            / "patches"
            / app
            / "shared"
            / "Constants.kt"
        ).read_text(encoding="utf-8")
        versions = sorted(set(re.findall(r'AppTarget\(version\s*=\s*"([^"]+)"\)', constants)))
        if not versions:
            raise ValueError(f"Could not find Lurk compatible app versions for {app}")
        result[app] = versions
    return result


# The order of upstream crimera/piko-newx's published patches-list.json
# (v3.73.0). The Morphe Gradle plugin emits the generated list sorted
# by patch name instead; the generated X entries are reordered to
# match upstream's published list so the released asset reads the
# same. This is cosmetic only: the patcher sorts by name at runtime
# regardless of the list order. Keep in sync with EXPECTED_X_ORDER in
# scripts/verify_bundle.py.
UPSTREAM_X_LIST_ORDER = [
    "NewX: Remove ads",
    "NewX: Disable blur effects",
    "NewX: Restore Twitter branding",
    "NewX: Browse tweet object",
    "NewX: Open canonical URLs",
    "NewX: Clone",
    "NewX: Crash logs",
    "NewX: Custom font",
    "NewX: Custom sharing domain",
    "NewX: Permanent share links",
    "NewX: Remove share tracking parameters",
    "NewX: Customize drawer items",
    "NewX: Theme",
    "NewX: Feature switch overrides",
    "NewX: Enable quality-of-life feature flags",
    "NewX: Customize inline actions",
    "NewX: Inline download button",
    "NewX: Redirect downloads to chosen folder",
    "NewX: Customize media menu items",
    "NewX: Set default media tab",
    "NewX: Gallery profile Photos tab",
    "NewX: Customize navigation bar",
    "NewX: Hide post author actions",
    "NewX: Hide post reply bar",
    "NewX: Customize post menu items",
    "NewX: Set default profile post sorting",
    "NewX: Customize profile tabs",
    "NewX: Set default reply sorting",
    "NewX: Server error logging",
    "NewX: Disable video player scrolling",
    "NewX: Hide premium upsell",
    "NewX: Unlock color customization",
    "NewX: Unlock downloads",
    "NewX: Customize timeline tabs",
    "NewX: Disable automatic timeline refresh",
    "NewX: Filter For You by topic",
    "NewX: Hide AI-generated posts",
    "NewX: Hide Discover more",
    "NewX: Hide compose button",
    "NewX: Hide new posts pill",
    "NewX: Hide post dividers",
    "NewX: Hide Spaces bar",
    "NewX: Hide timeline tabs bar",
    "NewX: Hide who to follow",
    "NewX: Restore pinned home tab",
    "NewX: Restore timeline position",
    "NewX: Show poll results",
    "NewX: Show sensitive media",
    "NewX: Hide posts by verified account type",
    "NewX: Filter posts by keyword",
    "NewX: Translator",
]


def reorder_patches_list(patches_list: Path) -> None:
    """Reorder the X entries of a generated patches-list.json in place.

    Only the relative order among the X (com.twitter.android) entries
    changes; every other entry keeps its generated position.
    """

    def is_x_entry(entry: object) -> bool:
        if not isinstance(entry, dict):
            return False
        compat = entry.get("compatiblePackages") or []
        if isinstance(compat, dict):
            packages = list(compat.keys())
        else:
            packages = [
                item.get("packageName") for item in compat if isinstance(item, dict)
            ]
        return "com.twitter.android" in packages

    data = json.loads(patches_list.read_text(encoding="utf-8"))
    entries = data["patches"] if isinstance(data, dict) else data
    rank = {name: index for index, name in enumerate(UPSTREAM_X_LIST_ORDER)}
    x_sorted = sorted(
        (entry for entry in entries if is_x_entry(entry)),
        key=lambda entry: rank.get(entry["name"], len(rank)),
    )
    x_iter = iter(x_sorted)
    reordered = [next(x_iter) if is_x_entry(entry) else entry for entry in entries]
    if reordered == entries:
        return
    if isinstance(data, dict):
        data["patches"] = reordered
    else:
        data = reordered
    patches_list.write_text(
        json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8"
    )
    print("Reordered X patches in the patches list to upstream's published order")


@dataclass
class CombinedBuild:
    piko_commit: str
    supported_versions: frozenset[str]
    lurk_tag: str
    lurk_commit: str
    lurk_supported_versions: dict[str, list[str]]
    patches_list: Path | None = field(default=None)


def build_combined(
    bundle_version: str, output: str | None = None
) -> CombinedBuild:
    if bundle_version.startswith("v"):
        raise ValueError("bundle_version must not include the leading v")
    if output is None:
        output = f"bins/patches-{bundle_version}.mpp"
    output_path = Path(output)
    output_path.parent.mkdir(parents=True, exist_ok=True)

    base_commit = piko_base_commit()
    supported_versions = get_supported_versions(
        (PIKO_SOURCES / XLITE_CONSTANTS).read_text(encoding="utf-8")
    )
    lurk_tag, lurk_commit = lurk_base_info()
    lurk_supported_versions = get_lurk_supported_versions()

    with tempfile.TemporaryDirectory(prefix="ayufa-patches-jp-") as temporary_directory:
        temp_root = Path(temporary_directory)
        piko_directory = temp_root / "piko"

        prepare_build_tree(piko_directory)
        _override_patcher_version(piko_directory)
        _adapt_piko_patch_context(piko_directory)
        report_translation_coverage(piko_directory)
        inject_lurk_sources(piko_directory, temp_root)
        set_project_version(piko_directory, bundle_version)

        subprocess.run(
            ["./gradlew", "clean", "buildAndroid"],
            cwd=piko_directory,
            env=os.environ.copy(),
            check=True,
        )

        artifacts_directory = piko_directory / "patches" / "build" / "libs"
        artifact = artifacts_directory / f"patches-{bundle_version}.mpp"
        if not artifact.is_file():
            raise FileNotFoundError(
                f"Build did not produce the expected artifact {artifact.name}"
            )
        shutil.copy2(artifact, output_path)
        print(f"Built combined bundle: {output_path}")

        # Best effort: generate the patches list for verification and
        # release metadata. The release workflow fails the release if
        # the list is missing, so a failure here cannot ship silently.
        patches_list: Path | None = None
        try:
            list_search_after = time.time()
            subprocess.run(
                ["./gradlew", ":patches:generatePatchesList"],
                cwd=piko_directory,
                env=os.environ.copy(),
                check=True,
            )
            candidates = [
                candidate
                for candidate in piko_directory.rglob("patches-list.json")
                if ".git" not in candidate.parts
                and candidate.stat().st_mtime >= list_search_after
            ]
            if candidates:
                generated = max(candidates, key=lambda c: c.stat().st_mtime)
                patches_list = output_path.parent / "patches-list.json"
                shutil.copy2(generated, patches_list)
                reorder_patches_list(patches_list)
                print(f"Generated patches list: {patches_list}")
            else:
                print("generatePatchesList produced no fresh patches-list.json")
        except subprocess.CalledProcessError as error:
            print(f"WARNING: generatePatchesList failed ({error}); continuing")

    return CombinedBuild(
        piko_commit=base_commit,
        supported_versions=supported_versions,
        lurk_tag=lurk_tag,
        lurk_commit=lurk_commit,
        lurk_supported_versions=lurk_supported_versions,
        patches_list=patches_list,
    )


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--version",
        required=True,
        help="Combined bundle version (semver, without the leading v)",
    )
    parser.add_argument(
        "--output",
        default=None,
        help="Output .mpp path (default: bins/patches-<version>.mpp)",
    )
    parser.add_argument(
        "--metadata",
        default=None,
        help="Where to write build metadata JSON (default: next to the output)",
    )
    args = parser.parse_args()

    result = build_combined(args.version, args.output)

    output_path = Path(args.output or f"bins/patches-{args.version}.mpp")
    metadata_path = (
        Path(args.metadata)
        if args.metadata
        else output_path.parent / "build-metadata.json"
    )
    metadata = {
        "version": args.version,
        "piko_commit": result.piko_commit,
        "piko_branch": "x-lite",
        "piko_source": "sources/piko (translated source copy)",
        "x_supported_versions": sorted(result.supported_versions),
        "lurk_tag": result.lurk_tag,
        "lurk_commit": result.lurk_commit,
        "lurk_source": "sources/lurk (translated source copy)",
        "lurk_supported_versions": result.lurk_supported_versions,
        "patches_list_generated": result.patches_list is not None,
    }
    metadata_path.write_text(
        json.dumps(metadata, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )
    print(json.dumps(metadata, indent=2, ensure_ascii=False))


if __name__ == "__main__":
    main()
