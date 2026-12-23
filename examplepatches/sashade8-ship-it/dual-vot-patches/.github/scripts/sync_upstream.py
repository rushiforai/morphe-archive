#!/usr/bin/env python3
"""Prepare and publish automated Morphe upstream updates.

The prepare phase runs with a read-only GITHUB_TOKEN. It merges an exact
upstream release tag, builds and validates the patch bundle, commits the
candidate locally, and exports an incremental Git bundle plus a release plan.

The publish phase runs in a separate job with write permissions. It validates
the prepared bundle and artifact, publishes the release, and advances the
target branch. It never executes code received from upstream.
"""

from __future__ import annotations

import argparse
import hashlib
import io
import json
import os
import re
import shutil
import struct
import subprocess
import sys
import zipfile
from collections.abc import Callable
from dataclasses import asdict, dataclass
from datetime import datetime, timezone
from pathlib import Path


ROOT = Path(__file__).resolve().parents[2]
UPSTREAM_URL = "https://github.com/MorpheApp/morphe-patches.git"
PROJECT_REPOSITORY = "sashade8-ship-it/dual-vot-patches"

PROJECT_OWNED_PATHS = (
    "README.md",
    "CHANGELOG.md",
    "patches-bundle.json",
    "patches-list.json",
    "CONTRIBUTING.md",
    ".github/ISSUE_TEMPLATE/bug_report.yml",
    ".github/ISSUE_TEMPLATE/feature_request.yml",
    ".github/workflows/crowdin_pull.yml",
    ".github/workflows/crowdin_push.yml",
    ".github/workflows/build_pull_request.yml",
    ".github/workflows/release.yml",
    ".github/workflows/upstream_sync.yml",
    ".github/workflows/upstream_sync_channel.yml",
    ".github/scripts/sync_upstream.py",
)

# The updater itself always runs from main. When it first joins a newer stable
# branch into dev, retain that controller instead of the historical copy in dev;
# otherwise a controller test or workflow change can leave the published dev
# branch red even though the candidate build succeeded.
CONTROLLER_PATHS = (
    ".github/workflows/crowdin_pull.yml",
    ".github/workflows/crowdin_push.yml",
    ".github/workflows/build_pull_request.yml",
    ".github/workflows/release.yml",
    ".github/workflows/upstream_sync.yml",
    ".github/workflows/upstream_sync_channel.yml",
    ".github/scripts/sync_upstream.py",
    ".github/scripts/test_sync_upstream.py",
)

UPSTREAM_FILES_REMOVED_FROM_DERIVATIVE = (
    ".github/workflows/open_pull_request.yml",
    "patches-bundle.png",
)

REQUIRED_SOURCE_PATHS = (
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/"
    "patches/voiceovertranslation/VoiceOverTranslationCoordinator.java",
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/"
    "patches/voiceovertranslation/yandex/YandexVoiceOverTranslationPatch.java",
    "patches/src/main/kotlin/app/morphe/patches/youtube/video/"
    "voiceovertranslation/YandexVoiceOverTranslationPatch.kt",
)

REQUIRED_PATCH_NAMES = (
    "Voice over translation",
    "Yandex voice-over translation",
)

# These files overlap when Morphe's Add-on support is first merged into a Dual VoT
# branch.  They may be kept from the Dual side only after both sides prove that the
# public Add-on contract is already present.  Any later upstream redesign remains a
# manual source merge instead of silently discarding code.
ADDON_COMPATIBILITY_CONFLICTS = {
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/"
    "voiceovertranslation/VoiceOverTranslationPatch.java": (
        ("addOnTranslationStateChangeCallback", "CopyOnWriteArraySet", "deactivateTranslation", "isSessionEnabled"),
        ("addOnTranslationStateChangeCallback", "CopyOnWriteArraySet", "deactivateTranslation", "isSessionEnabled"),
    ),
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/videoplayer/"
    "VoiceOverTranslationButton.java": (
        ("VoiceOverTranslationCoordinator.toggleOfficial", "VoiceOverTranslationCoordinator.isOfficialActive"),
        ("addOnTranslationStateChangeCallback", "VoiceOverTranslationPatch.toggleTranslation"),
    ),
}

STREAMING_DATA_REQUEST_PATH = (
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/"
    "spoof/requests/StreamingDataRequest.java"
)
POTOKEN_MANAGER_PATH = (
    "extensions/shared-youtube/library/src/main/java/app/morphe/extension/shared/"
    "spoof/potoken/PoTokenManager.java"
)

# Morphe 1.44.0-dev.3 added uncached download requests in the same constructor
# and fetch loop that Dual VoT extends for ordinary byte-addressable audio
# streams. Resolve only this exact three-way conflict. A later edit to any side
# changes its blob id and deliberately falls back to a manual source merge.
STREAMING_DATA_REQUEST_DOWNLOAD_CONFLICT_BLOBS = (
    "2d468bc3ba3464b15b72dde8eadc35eeaced8811",
    "997cfd829f487b438b4190409c5e8059c09a89eb",
    "c6848c11ac1b23d985794c79973f365ae9b3f883",
)

# Morphe 1.44.0-dev.5 made download clients explicit after the earlier download
# support had already been combined with Dual VoT's direct-stream path. Keep the
# exact blob guard so any later edit to the common request loop remains manual.
STREAMING_DATA_REQUEST_CLIENT_ORDER_CONFLICT_BLOBS = (
    "c6848c11ac1b23d985794c79973f365ae9b3f883",
    "a5cac157943a1ced527aa9ac33781888c3b5ce01",
    "e3b9f5eebb00b69212c17ac4bc213fc1d9fa4c7b",
)

# Morphe 1.44.0 stable contains both download changes above, while the Dual
# stable branch still has only the direct-stream path. Compose the two verified
# transformations only for this exact cumulative stable conflict.
STREAMING_DATA_REQUEST_STABLE_CLIENT_ORDER_CONFLICT_BLOBS = (
    "2d468bc3ba3464b15b72dde8eadc35eeaced8811",
    "997cfd829f487b438b4190409c5e8059c09a89eb",
    "e3b9f5eebb00b69212c17ac4bc213fc1d9fa4c7b",
)

# Morphe dev.10 adds authenticated download headers beside Dual direct streams.
STREAMING_DATA_REQUEST_DEV10_CONFLICT_BLOBS = (
    "fbe2f812c01e99a697549dcdfd3c6dd94c2873d5",
    "5aac5e7c17ff675c3bc12bbe6419415770f2a0d5",
    "6b52423befc0e3b83e2b641d6514c0c3f30e42f8",
)

# Cumulative stable 2.0.0 combines authenticated downloads and the offline guard.
STREAMING_DATA_REQUEST_STABLE200_CONFLICT_BLOBS = (
    "256eb94549f0142ebc1d3de6d7e52e661b86cce9",
    "019242eca43f0530c027f10f96e7e309be2768f9",
    "6891092a6c638c97e6958f5fdfde6ae15c6e1948",
)

# Morphe 2.1.0-dev.4 reuses in-flight playback requests; Dual requests stay uncached.
STREAMING_DATA_REQUEST_DEV210_CONFLICT_BLOBS = (
    "6891092a6c638c97e6958f5fdfde6ae15c6e1948",
    "dd5831f51cf3698a73918c530fdbb40d240de4e3",
    "68bd0a8c5c033b0f5fbc6d835612671429e0fffe",
)
# Morphe 2.1.0-dev.7 tracks the client handed to each player, not the last fetch.
STREAMING_DATA_REQUEST_DEV217_CONFLICT_BLOBS = (
    "68bd0a8c5c033b0f5fbc6d835612671429e0fffe",
    "052cda9a09259509e23fe74f92538cf93a63c081",
    "16f2be79cdbdb4879429b9128dfa6fdc467af219",
)
# Morphe 2.1.0-dev.10 reuses player streams without tying a fetch to inline playback.
STREAMING_DATA_REQUEST_DEV2110_CONFLICT_BLOBS = (
    "16f2be79cdbdb4879429b9128dfa6fdc467af219",
    "ee41c0a5dac90aabe26a7646eb7937ae663ef19c",
    "2cf69f37a4e5114ef2954228df0284db1b2103e6",
)
# Morphe 2.3.0-dev.1 gates playback fetches; direct Dual audio stays independent.
STREAMING_DATA_REQUEST_DEV230_CONFLICT_BLOBS = (
    "9fb14c32594ac97add05a6d50c05e1adccd632af",
    "794a3a68bb32005fbebb62452bc472a305cad112",
    "f39d702feea1ced9f7c157a37417d0ec58f69a82",
)
# Stable 2.3.0 has the same reviewed constructor/gate conflict as dev.1.
STREAMING_DATA_REQUEST_STABLE230_CONFLICT_BLOBS = (
    "9fb14c32594ac97add05a6d50c05e1adccd632af",
    "794a3a68bb32005fbebb62452bc472a305cad112",
    "101dfdab5a18ff0ed5466ea76c33a3c4334701c1",
)
# Morphe 2.3.0-dev.4 adds one-shot Mobile Web fallback to the Dual client loop.
STREAMING_DATA_REQUEST_DEV234_CONFLICT_BLOBS = (
    "8d184073a010b28255b1c53ce0f92dd498639514",
    "a3d212876ff8c3f3b04d7464fd5575044e47ed09",
    "5954c526c7029dec6ba18f4d50b2510cda8c2044",
)
# dev.5 changes only an AV1 client comment in this source; the conflict is identical.
STREAMING_DATA_REQUEST_DEV235_CONFLICT_BLOBS = (
    "8d184073a010b28255b1c53ce0f92dd498639514",
    "a3d212876ff8c3f3b04d7464fd5575044e47ed09",
    "8bc03940ae52d5e74c6a46cf04072393cb677b6b",
)
# Morphe dev.6/dev.7 retries Mobile Web with a new session instead of skipping it.
STREAMING_DATA_REQUEST_DEV237_CONFLICT_BLOBS = (
    "8bc03940ae52d5e74c6a46cf04072393cb677b6b",
    "a79452a66c2994760246e680f40c94b18ee39527",
    "2a6305bce1d7ca487aa3b1bd6c2515a436873424",
)
# Morphe 2.4.0-dev.11 can skip the configured playback client.
STREAMING_DATA_REQUEST_DEV2411_CONFLICT_BLOBS = (
    "a564f44c019aa25953c2f57800879a9996aa1f76",
    "266523cc55f6e512bed5996e03be00f17d2ada88",
    "f5ed3227c4ae4b346337adda86b587c2cb628a27",
)
# Morphe 2.4.0-dev.12 records sign-in state for each fetched stream.
STREAMING_DATA_REQUEST_DEV2412_CONFLICT_BLOBS = (
    "f5ed3227c4ae4b346337adda86b587c2cb628a27",
    "10d9071add71302102781ff4b0d66e9db77737d2",
    "1ba2ae78510424162e52ecc0d2b5d281baeb40c1",
)

# Morphe 2.5.0-dev.8 adds a visitor ID retry after the client loop.
STREAMING_DATA_REQUEST_DEV2508_CONFLICT_BLOBS = (
    "0881a4f106e5309714289acf9265268e0d07704e",
    "e7207c2483a7c8a275a1def07c8da193e1738ab2",
    "54e98068b28cc7d20830c6eab47d3de8565f06bd",
)

STREAMING_DATA_REQUEST_STABLE240_CONFLICT_BLOBS = (
    "101dfdab5a18ff0ed5466ea76c33a3c4334701c1",
    "d366e3e857965b1030d221e7016a2627c34659bf",
    "0881a4f106e5309714289acf9265268e0d07704e",
)
DEV210_ARRAYS_CONFLICT_BLOBS = (
    "9c228c35994fedf5a3d8b5b04f80e0a6b37b4355",
    "a3614bdfaf1b5e6acd2d9cac08dfe9403e9d635e",
    "acb4af73c980e13b6a17ab41d16adbc7118a35ee",
)
# Stable 2.1.0 combines the already reviewed dev.4/dev.7/dev.10 changes.
STREAMING_DATA_REQUEST_STABLE210_CONFLICT_BLOBS = (
    "6891092a6c638c97e6958f5fdfde6ae15c6e1948",
    "dd5831f51cf3698a73918c530fdbb40d240de4e3",
    "2cf69f37a4e5114ef2954228df0284db1b2103e6",
)
STABLE210_ARRAYS_CONFLICT_BLOBS = (
    "9c228c35994fedf5a3d8b5b04f80e0a6b37b4355",
    "a3614bdfaf1b5e6acd2d9cac08dfe9403e9d635e",
    "154c3b6d4d6faae76b7d32ea05b960ee0e5619f0",
)
# Morphe 2.2.0-dev.1 appends custom seekbar thumb scaling choices.
DEV220_ARRAYS_CONFLICT_BLOBS = (
    "154c3b6d4d6faae76b7d32ea05b960ee0e5619f0",
    "cd901a5428b7e09219fc62f3d4716cbb7efce1ca",
    "4347822665301b6771b029049f8ca2376656289a",
)
# Stable 2.2.0 includes the seekbar choices plus later upstream array changes.
STABLE220_ARRAYS_CONFLICT_BLOBS = (
    "154c3b6d4d6faae76b7d32ea05b960ee0e5619f0",
    "cd901a5428b7e09219fc62f3d4716cbb7efce1ca",
    "4697a5d88ce4e85a44b1bda0b3c287086732c849",
)

# Morphe 2.4.0-dev.11 adds Ghost mode history limits next to the Yandex arrays.
DEV2411_ARRAYS_CONFLICT_BLOBS = (
    "1b8f9391a089bca21a88b4ddc97a3f2741af832b",
    "c72ef535131f8ad7878d004a36f12324c67a970b",
    "bc16ee37da3d4505a6c9d47d42d6c6ef42dcb7fb",
)

STABLE240_ARRAYS_CONFLICT_BLOBS = (
    "b4fddedbd4f0f1284610b543ba758a084e51a97b",
    "f34193031b84b65bce757c48ad4264c5e6d77edf",
    "fcf84c66bd02b4bd9b7e5b2bb9ed7a97585f8505",
)

STABLE250_ARRAYS_CONFLICT_BLOBS = (
    "fcf84c66bd02b4bd9b7e5b2bb9ed7a97585f8505",
    "9137e1690633590efddfd2fa876cf9e1a3f9742f",
    "ff73d9fb9b5562b3a9626107c68d7df89112dfe3",
)

# Match the reviewed Morphe dev.5 tag because dev.4 has identical casting arrays.
DEV2505_ARRAYS_UPSTREAM_COMMIT = "f69ce0c6c68a3fccb9bf6ae475d836a1354eda90"
DEV2505_ARRAYS_CONFLICT_BLOBS = (
    "e4aa4f58d14e7a599a286048ba39ac5a63f256aa",
    "66dfde763cdd4084763380b9b0afbfa379a9eaab",
    "8686e19ff249772a62979cc908244589beac6e67",
)

# One-time, fail-closed merge of Morphe 1.48.0-dev.8 Series Tracker with
# Dual VoT's Yandex settings. Any different source versions require review.
DEV148_SETTINGS_PATH = (
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/Settings.java"
)
DEV148_SETTINGS_CONFLICT_BLOBS = (
    "9814038e99517f8394e9d19c8e79bc032bd98320",  # current Dual VoT dev
    "71ce61c76347ac65a65a247ab00013359f86aaef",  # Morphe v1.48.0-dev.8
)

DEV2411_SETTINGS_CONFLICT_BLOBS = (
    "af1214dcd6523f63b84543165ca853112f1da344",
    "70f0f933e34bf91b1030a5fb958da4c574e32e06",
    "5a3ca2ebb527dde06122b7662d1419675ebedf93",
)

STABLE240_SETTINGS_CONFLICT_BLOBS = (
    "59f35d8b72b861afd34d83956cfa186c1fe82371",
    "d9d0c807ad39e4277c42ab8b1e28be4fe0ffeecf",
    "802f0dffe911b41873ff1e5db1233169a2222e2d",
)

DEV2509_SETTINGS_CONFLICT_BLOBS = (
    "aad1add9747b6812da87d9e6e9acf251d6702f86",
    "6608bcbb2f6512d23dd83249797ce35194dd742a",
    "cb52a3786c9c275490b64930e19d82b335a9c5fd",
)

# Morphe dev.10 and dev.11 have identical Settings.java and conflict sides.
DEV2510_SETTINGS_CONFLICT_BLOBS = (
    DEV2509_SETTINGS_CONFLICT_BLOBS[0],
    DEV2509_SETTINGS_CONFLICT_BLOBS[1],
    "3554085017af34603a53510951071e206ee9043e",
)

STABLE250_SETTINGS_CONFLICT_BLOBS = (
    "802f0dffe911b41873ff1e5db1233169a2222e2d",
    "60e1c9fa75cc1a1626ae867c744578fee32da571",
    "4a320ebb70ea701b20ef151582700abc44aba078",
)

DEV2509_SETTINGS_CONFLICT_SIDES = {
    DEV2509_SETTINGS_CONFLICT_BLOBS:
        "0e9212c33f9b60ca92d1c98c988fd501e2dde69fdcaf198c7943d51cae39b697",
    DEV2510_SETTINGS_CONFLICT_BLOBS:
        "fd5011aae0d8689b5a7f6643022e6a8eea54a55042cd5b79b7efb5b51965a45f",
    STABLE250_SETTINGS_CONFLICT_BLOBS:
        "fd5011aae0d8689b5a7f6643022e6a8eea54a55042cd5b79b7efb5b51965a45f",
}

DUAL_YANDEX_STRINGS_PATH = re.compile(
    r"^patches/src/main/resources/addresources/values(?:-[^/]+)?/youtube/strings\.xml$"
)

DUAL_YANDEX_ARRAYS_PATH = "patches/src/main/resources/addresources/values/youtube/arrays.xml"
# Dev16 adds Morphe icon-style arrays after the shared base, next to the
# existing Dual Yandex arrays. Only this verified three-way shape is accepted.
DEV16_ARRAYS_CONFLICT_BLOBS = (
    "388e6e06134c92b55ca65dff94a2346a508dd6c6",
    "edb341c8024a71da1629fb2b200d97a5af44c9f2",
    "983528dfbaa32da29dacc9b104cc95ce27ddbf79",
)
DEV20_ARRAYS_CONFLICT_BLOBS = (
    "983528dfbaa32da29dacc9b104cc95ce27ddbf79",
    "2b7a395c084bc706419ec62d923157f1b27d75d6",
    "c723637ecf766a547fd2aff56bcbd9c60f0671f3",
)
STABLE145_ARRAYS_CONFLICT_BLOBS = (
    "311894915ee96634ec074a8dc2e3689cc62da532",
    "e7421a0b11afa4af4679221eed6cc83da862804e",
    "5da4445db139cc9b711a72b27b2c0efde8183c50",
)
STRING_RESOURCE_LINE = re.compile(
    r'^\s*<string\s+name="([^"]+)"(?:\s[^>]*)?>.*</string>\s*$'
)
DUAL_OWNED_MORPHE_STRING_NAMES = {
    "morphe_vot_screen_title",
    "morphe_vot_screen_summary",
    "morphe_vot_enabled_title",
}
LEGACY_RESOURCE_NORMALIZATIONS = (
    ("вЂў", "•"),
    ("вЂ¦", "…"),
    ("в†’", "→"),
    ("В°", "°"),
    ("Hide 'More videos' button", r"Hide \'More videos\' button"),
    ("Hide 'More videos' overlay", r"Hide \'More videos\' overlay"),
    ("Hides 'More videos' overlay", r"Hides \'More videos\' overlay"),
    ("off, 'More videos' overlay", r"off, \'More videos\' overlay"),
)


class SyncError(RuntimeError):
    """An expected safety stop that should be reported as an automation issue."""


@dataclass(frozen=True)
class ReleasePlan:
    channel: str
    branch: str
    upstream_version: str
    version: str
    commit: str
    release: bool
    tag: str | None
    artifact_name: str | None
    artifact_sha256: str | None
    release_title: str | None
    release_notes: str | None


def run(
    *args: str,
    check: bool = True,
    capture: bool = False,
    cwd: Path = ROOT,
    env: dict[str, str] | None = None,
) -> subprocess.CompletedProcess[str]:
    print("+", " ".join(args), flush=True)
    completed = subprocess.run(
        args,
        cwd=cwd,
        env=env,
        check=False,
        text=True,
        encoding="utf-8",
        errors="replace",
        stdout=subprocess.PIPE if capture else None,
        stderr=subprocess.PIPE if capture else None,
    )
    if check and completed.returncode != 0:
        details = ""
        if capture:
            details = f"\nstdout:\n{completed.stdout}\nstderr:\n{completed.stderr}"
        raise SyncError(
            f"Command failed with exit code {completed.returncode}: "
            f"{' '.join(args)}{details}"
        )
    return completed


def output_of(*args: str, cwd: Path = ROOT) -> str:
    return run(*args, capture=True, cwd=cwd).stdout.strip()


def write_github_output(name: str, value: str) -> None:
    output = os.environ.get("GITHUB_OUTPUT")
    if output:
        with Path(output).open("a", encoding="utf-8") as stream:
            stream.write(f"{name}={value}\n")
    print(f"{name}={value}")


def git_path_exists(ref: str, path: str) -> bool:
    return run("git", "cat-file", "-e", f"{ref}:{path}", check=False).returncode == 0


def restore_path_from(ref: str, path: str) -> None:
    if git_path_exists(ref, path):
        run("git", "restore", f"--source={ref}", "--staged", "--worktree", "--", path)
    else:
        run("git", "rm", "-rf", "--ignore-unmatch", "--", path)


def unresolved_paths() -> list[str]:
    result = output_of("git", "diff", "--name-only", "--diff-filter=U")
    return [line for line in result.splitlines() if line]


def merge_dual_yandex_strings(base: str, ours: str, theirs: str) -> str:
    """Keep upstream XML plus fork-owned Dual Yandex string entries.

    The resolver is intentionally narrow: the local side may differ from the
    merge base only by single-line ``dualvot_yandex_*`` strings and the three
    labels that distinguish the built-in translator. Any other local edit
    remains a manual source conflict.
    """

    entries: dict[str, str] = {}
    ours_without_dual: list[str] = []
    for line in ours.splitlines(keepends=True):
        match = STRING_RESOURCE_LINE.fullmatch(line.rstrip("\r\n"))
        name = match.group(1) if match is not None else ""
        if not (
            name.startswith("dualvot_yandex_")
            or name in DUAL_OWNED_MORPHE_STRING_NAMES
        ):
            ours_without_dual.append(line)
            continue
        if name in entries:
            raise SyncError(f"Duplicate local Dual-owned string: {name}")
        normalized_line = line
        for legacy, canonical in LEGACY_RESOURCE_NORMALIZATIONS:
            normalized_line = normalized_line.replace(legacy, canonical)
        entries[name] = normalized_line

    dual_names = {name for name in entries if name.startswith("dualvot_yandex_")}
    if not dual_names:
        raise SyncError("No local Dual Yandex strings found in resource conflict")

    def without_owned_and_blank_lines(value: str) -> list[str]:
        remaining: list[str] = []
        for line in value.splitlines():
            match = STRING_RESOURCE_LINE.fullmatch(line)
            name = match.group(1) if match is not None else ""
            if name.startswith("dualvot_yandex_") or name in DUAL_OWNED_MORPHE_STRING_NAMES:
                continue
            if line.strip():
                remaining.append(line.strip())
        return remaining

    local_without_dual = "".join(ours_without_dual)
    for legacy, canonical in LEGACY_RESOURCE_NORMALIZATIONS:
        local_without_dual = local_without_dual.replace(legacy, canonical)

    if without_owned_and_blank_lines(local_without_dual) != without_owned_and_blank_lines(base):
        raise SyncError(
            "Local resource conflict contains changes outside approved Dual-owned strings"
        )

    upstream_names = {
        match.group(1)
        for line in theirs.splitlines()
        if (match := STRING_RESOURCE_LINE.fullmatch(line)) is not None
    }
    duplicates = sorted(dual_names & upstream_names)
    if duplicates:
        raise SyncError(
            "Upstream already defines Dual Yandex strings: " + ", ".join(duplicates)
        )

    newline = "\r\n" if "\r\n" in theirs else "\n"
    replaced_names: set[str] = set()
    upstream_lines: list[str] = []
    for line in theirs.splitlines(keepends=True):
        match = STRING_RESOURCE_LINE.fullmatch(line.rstrip("\r\n"))
        name = match.group(1) if match is not None else ""
        if name in DUAL_OWNED_MORPHE_STRING_NAMES:
            replacement = entries.get(name)
            if replacement is None:
                raise SyncError(f"Missing local Dual-owned string: {name}")
            if replacement.endswith(("\n", "\r")):
                replacement = replacement.rstrip("\r\n") + newline
            upstream_lines.append(replacement)
            replaced_names.add(name)
        else:
            upstream_lines.append(line)
    missing_replacements = DUAL_OWNED_MORPHE_STRING_NAMES - replaced_names
    # Morphe 1.47 Dev4 replaced this title with morphe_vot_screen_title.
    # Retain only this known legacy label for fork-owned callers and older bases.
    retained_names = missing_replacements & {"morphe_vot_enabled_title"}
    for name in retained_names:
        if name not in entries:
            raise SyncError(f"Missing local Dual-owned string: {name}")
    missing_replacements -= retained_names
    if missing_replacements:
        raise SyncError(
            "Upstream removed Dual-owned Morphe strings: "
            + ", ".join(sorted(missing_replacements))
        )
    merged_upstream = "".join(upstream_lines)
    closing = re.search(r"(?m)^\s*</resources>\s*$", merged_upstream)
    if closing is None:
        raise SyncError("Upstream strings resource has no closing resources element")

    block = "".join(entries[name] for name in entries if name in dual_names | retained_names)
    if block and not block.endswith(("\n", "\r")):
        block += newline
    prefix = merged_upstream[: closing.start()]
    if prefix and not prefix.endswith(("\n", "\r")):
        prefix += newline
    return prefix + block + merged_upstream[closing.start() :]


STABLE210_DEV_STRING_CONFLICTS = {
    "patches/src/main/resources/addresources/values/youtube/strings.xml": (
        ("289dd38f1fbf966e962ea79ed0faba97dc5cddaa",
         "e0653829831dff946ec51b8b9442dbe0e5cf5911",
         "fe1946b4695a95c74c8ce362177dfc1ef58acb41"),
        "fe4d8b183527d2ae6c585d3e1122168aeec63dd2bf53fadf6acde463d6bed312",
    ),
    "patches/src/main/resources/addresources/values-ru-rRU/youtube/strings.xml": (
        ("83f96f1c272a9f98b22ab3fe207a8b547f701711",
         "7f908f6dceee15dd809edea9efbfdffec66bf800",
         "a3d4844cf6f2b9e73227b678b9b3d55c804d73bf"),
        "4d1ccac3eb19fc3870af97321a797f6473ea04b1374d7d151027b8ff56cf6ac2",
    ),
}


def merge_stable210_dev_strings(source: str, expected: str) -> str:
    """Keep Git's merged translations and the four new stable timed-comment labels."""
    pattern = r"(?m)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n"
    conflicts = list(re.finditer(pattern, source, re.DOTALL | re.MULTILINE))
    if (len(conflicts) != 1
            or hashlib.sha256((conflicts[0][1] + "\0" + conflicts[0][2]).encode()).hexdigest() != expected):
        raise SyncError("Unexpected stable 2.1.0 to dev string conflict sides")
    merged = re.sub(pattern, lambda m: m[2], source, flags=re.DOTALL | re.MULTILINE)
    if re.search(r"(?m)^(<<<<<<<|=======|>>>>>>>)(?: |$)", merged):
        raise SyncError("Unresolved stable 2.1.0 to dev strings")
    return merged


def resolve_dual_yandex_string_conflicts() -> None:
    for path in unresolved_paths():
        if DUAL_YANDEX_STRINGS_PATH.fullmatch(path) is None:
            continue
        known = STABLE210_DEV_STRING_CONFLICTS.get(path)
        if known is not None:
            blobs = tuple(output_of("git", "rev-parse", f":{stage}:{path}") for stage in (1, 2, 3))
            if blobs == known[0]:
                destination = ROOT / path
                merged = merge_stable210_dev_strings(destination.read_text(encoding="utf-8"), known[1])
                destination.write_text(merged, encoding="utf-8", newline="")
                run("git", "add", "--", path)
                continue
        base = run("git", "show", f":1:{path}", capture=True).stdout
        ours = run("git", "show", f":2:{path}", capture=True).stdout
        theirs = run("git", "show", f":3:{path}", capture=True).stdout
        merged = merge_dual_yandex_strings(base, ours, theirs)
        destination = ROOT / path
        destination.write_text(merged, encoding="utf-8", newline="")
        run("git", "add", "--", path)


def merge_dual_yandex_arrays(base: str, ours: str, theirs: str) -> str:
    """Combine the verified, disjoint Yandex and Morphe icon arrays."""
    closing = "</resources>"
    if any(value.count(closing) != 1 for value in (base, ours, theirs)):
        raise SyncError("Unexpected arrays resource structure")
    base_prefix, base_suffix = base.split(closing)
    ours_prefix, ours_suffix = ours.split(closing)
    theirs_prefix, theirs_suffix = theirs.split(closing)
    if base_suffix != ours_suffix or base_suffix != theirs_suffix:
        raise SyncError("Arrays resource changed after closing element")
    if not ours_prefix.startswith(base_prefix) or not theirs_prefix.startswith(base_prefix):
        raise SyncError("Arrays resource changed outside appended blocks")

    dual_block = ours_prefix[len(base_prefix):]
    upstream_block = theirs_prefix[len(base_prefix):]
    names = re.compile(r'<string-array name="([^"]+)"')
    dual_names = names.findall(dual_block)
    upstream_names = names.findall(upstream_block)
    expected_dual = {
        "dualvot_yandex_target_language_entries",
        "dualvot_yandex_target_language_entry_values",
        "dualvot_yandex_source_language_entries",
        "dualvot_yandex_source_language_entry_values",
        "dualvot_yandex_timer_position_entries",
        "dualvot_yandex_timer_position_entry_values",
    }
    expected_upstream = {
        "morphe_player_icon_style_entries",
        "morphe_player_icon_style_entry_values",
        "morphe_shorts_icon_style_entries",
        "morphe_shorts_icon_style_entry_values",
    }
    if (set(dual_names) != expected_dual or len(dual_names) != len(expected_dual)
            or set(upstream_names) != expected_upstream
            or len(upstream_names) != len(expected_upstream)):
        raise SyncError("Unexpected Yandex or Morphe arrays")
    if (dual_block.count("</string-array>") != len(expected_dual)
            or upstream_block.count("</string-array>") != len(expected_upstream)):
        raise SyncError("Malformed appended arrays")
    return theirs_prefix + dual_block + closing + theirs_suffix


def merge_yandex_arrays_with_upstream_changes(base: str, ours: str, theirs: str) -> str:
    """Keep the exact Dual append alongside verified upstream array changes."""
    import xml.etree.ElementTree as ET

    closing = "</resources>"
    if any(value.count(closing) != 1 for value in (base, ours, theirs)):
        raise SyncError("Unexpected upstream arrays resource structure")
    base_prefix, base_suffix = base.split(closing)
    ours_prefix, ours_suffix = ours.split(closing)
    theirs_prefix, theirs_suffix = theirs.split(closing)
    if base_suffix != ours_suffix or base_suffix != theirs_suffix:
        raise SyncError("Upstream arrays resource changed after closing element")
    if not ours_prefix.startswith(base_prefix):
        raise SyncError("Dual arrays changed outside their appended block")
    dual_block = ours_prefix[len(base_prefix):]
    expected_dual = {
        "dualvot_yandex_target_language_entries",
        "dualvot_yandex_target_language_entry_values",
        "dualvot_yandex_source_language_entries",
        "dualvot_yandex_source_language_entry_values",
        "dualvot_yandex_timer_position_entries",
        "dualvot_yandex_timer_position_entry_values",
    }
    dual_root = ET.fromstring("<resources>" + dual_block + closing)
    dual_names = [element.attrib.get("name") for element in dual_root]
    if len(dual_names) != len(expected_dual) or set(dual_names) != expected_dual:
        raise SyncError("Unexpected Dual arrays in upstream conflict")
    merged = theirs_prefix + dual_block + closing + theirs_suffix
    names = [element.attrib.get("name") for element in ET.fromstring(merged)]
    if len(names) != len(set(names)):
        raise SyncError("Duplicate arrays in upstream resource merge")
    return merged


def resolve_dual_yandex_arrays_conflict() -> None:
    path = DUAL_YANDEX_ARRAYS_PATH
    if path not in unresolved_paths():
        return
    blobs = tuple(
        output_of("git", "rev-parse", f":{stage}:{path}") for stage in (1, 2, 3)
    )
    if blobs not in (
        DEV16_ARRAYS_CONFLICT_BLOBS,
        DEV20_ARRAYS_CONFLICT_BLOBS,
        STABLE145_ARRAYS_CONFLICT_BLOBS,
        DEV210_ARRAYS_CONFLICT_BLOBS,
        STABLE210_ARRAYS_CONFLICT_BLOBS,
        DEV220_ARRAYS_CONFLICT_BLOBS,
        DEV2411_ARRAYS_CONFLICT_BLOBS,
        DEV2505_ARRAYS_CONFLICT_BLOBS,
        STABLE240_ARRAYS_CONFLICT_BLOBS,
        STABLE250_ARRAYS_CONFLICT_BLOBS,
        STABLE220_ARRAYS_CONFLICT_BLOBS,
    ):
        return
    if (blobs == DEV2505_ARRAYS_CONFLICT_BLOBS
            and output_of("git", "rev-parse", "MERGE_HEAD") != DEV2505_ARRAYS_UPSTREAM_COMMIT):
        return
    base, ours, theirs = (
        run("git", "show", f":{stage}:{path}", capture=True).stdout
        for stage in (1, 2, 3)
    )
    merged = (
        merge_dual_yandex_arrays(base, ours, theirs)
        if blobs == DEV16_ARRAYS_CONFLICT_BLOBS
        else merge_yandex_arrays_with_upstream_changes(base, ours, theirs)
    )
    (ROOT / path).write_text(merged, encoding="utf-8", newline="")
    run("git", "add", "--", path)


def resolve_addon_compatibility_conflicts() -> None:
    """Resolve only the known initial Add-on API overlap after contract checks."""
    for path in unresolved_paths():
        contract = ADDON_COMPATIBILITY_CONFLICTS.get(path)
        if contract is None:
            continue

        ours_markers, theirs_markers = contract
        ours = run("git", "show", f":2:{path}", capture=True).stdout
        theirs = run("git", "show", f":3:{path}", capture=True).stdout
        if not all(marker in ours for marker in ours_markers):
            continue
        if not all(marker in theirs for marker in theirs_markers):
            continue

        restore_path_from("HEAD", path)


def replace_exact_once(value: str, old: str, new: str, label: str) -> str:
    count = value.count(old)
    if count != 1:
        raise SyncError(f"Expected one {label} block, found {count}")
    return value.replace(old, new, 1)


def merge_streaming_data_request_download_support(ours: str) -> str:
    """Combine the known Dual direct-stream path with Morphe downloads."""
    original_merged_markers = (
        "fetchDirectStreamRequest",
        "fetchRequestForDownload",
        "DIRECT_STREAM_CLIENT_ORDER",
        "lastPlayerHeaders",
        "directStreamsOnly, includeVideoDetails",
        "getPlayerResponseConnectionFromRoute(clientType, includeVideoDetails)",
    )
    client_order_merged_markers = (
        "private static List<ClientType> buildClientOrder",
        "fetchDirectStreamRequest",
        "DIRECT_STREAM_CLIENT_ORDER, false, true",
        "clientOrderToUse, false, false",
        "clientOrder, true, false",
        "boolean isDownload,",
        "boolean directStreamsOnly",
        "getPlayerResponseConnectionFromRoute(clientType, includeVideoDetails)",
    )
    if (
        all(marker in ours for marker in original_merged_markers)
        or all(marker in ours for marker in client_order_merged_markers)
    ):
        return ours

    replacements = (
        (
            "    private static volatile boolean fallbackWithTVDash;\n",
            "    private static volatile boolean fallbackWithTVDash;\n"
            "    private static volatile Map<String, String> lastPlayerHeaders = "
            "Collections.emptyMap();\n",
            "streaming header state",
        ),
        (
            "            boolean directStreamsOnly\n    ) {\n"
            "        this.videoId = videoId;",
            "            boolean directStreamsOnly,\n"
            "            boolean includeVideoDetails\n    ) {\n"
            "        this.videoId = videoId;",
            "streaming request constructor",
        ),
        (
            "                        directStreamsOnly));\n",
            "                        directStreamsOnly, includeVideoDetails));\n",
            "constructor fetch call",
        ),
        (
            "    public static void fetchRequest(String videoId, boolean isInline, "
            "Map<String, String> fetchHeaders) {\n",
            "    public static void fetchRequest(String videoId, boolean isInline, "
            "Map<String, String> fetchHeaders) {\n"
            "        // Keep the latest player headers so downloads can resolve tracks that were never opened.\n"
            "        if (fetchHeaders != null && !fetchHeaders.isEmpty()) {\n"
            "            lastPlayerHeaders = fetchHeaders;\n"
            "        }\n",
            "cached streaming request",
        ),
        (
            "new StreamingDataRequest(videoId, isInline, fetchHeaders, false)",
            "new StreamingDataRequest(videoId, isInline, fetchHeaders, false, false)",
            "cached request constructor call",
        ),
        (
            "new StreamingDataRequest(videoId, isInline, fetchHeaders, true)",
            "new StreamingDataRequest(videoId, isInline, fetchHeaders, true, false)",
            "direct request constructor call",
        ),
        (
            "    @Nullable\n"
            "    public static StreamingDataRequest getRequestForVideoId(String videoId) {",
            "    /**\n"
            "     * Resolves a video that the app never opened, using the latest player headers.\n"
            "     * Deliberately not cached, so downloads cannot evict the streams of videos being watched.\n"
            "     */\n"
            "    public static StreamingDataRequest fetchRequestForDownload(String videoId) {\n"
            "        // The video details name the saved file, so the download asks for them as well.\n"
            "        return new StreamingDataRequest(videoId, false, lastPlayerHeaders, false, true);\n"
            "    }\n\n"
            "    @Nullable\n"
            "    public static StreamingDataRequest getRequestForVideoId(String videoId) {",
            "download request method",
        ),
        (
            "                                          boolean showErrorToasts) {\n"
            "        Utils.verifyOffMainThread();",
            "                                          boolean showErrorToasts,\n"
            "                                          boolean includeVideoDetails) {\n"
            "        Utils.verifyOffMainThread();",
            "player request sender",
        ),
        (
            "            HttpURLConnection connection = "
            "PlayerRoutes.getPlayerResponseConnectionFromRoute(clientType);\n",
            "            HttpURLConnection connection =\n"
            "                    PlayerRoutes.getPlayerResponseConnectionFromRoute("
            "clientType, includeVideoDetails);\n",
            "player route creation",
        ),
        (
            "            boolean directStreamsOnly\n    ) {\n"
            "        final boolean debugEnabled = BaseSettings.DEBUG.get();",
            "            boolean directStreamsOnly,\n"
            "            boolean includeVideoDetails\n    ) {\n"
            "        final boolean debugEnabled = BaseSettings.DEBUG.get();",
            "stream fetch method",
        ),
        (
            "            HttpURLConnection connection = send("
            "clientType, videoId, authorization, showErrorToast);\n",
            "            HttpURLConnection connection =\n"
            "                    send(clientType, videoId, authorization, "
            "showErrorToast, includeVideoDetails);\n",
            "primary player request",
        ),
        (
            "                HttpURLConnection fallBackConnection = send("
            "clientType, videoId, authorization, showErrorToast);\n",
            "                HttpURLConnection fallBackConnection =\n"
            "                        send(clientType, videoId, authorization, "
            "showErrorToast, includeVideoDetails);\n",
            "fallback player request",
        ),
    )
    merged = ours
    for old, new, label in replacements:
        merged = replace_exact_once(merged, old, new, label)

    for marker in original_merged_markers:
        if marker not in merged:
            raise SyncError(f"Merged streaming request is missing: {marker}")
    return merged


def merge_streaming_data_request_client_order(ours: str) -> str:
    """Combine Morphe's explicit download clients with Dual direct streams."""
    merged_markers = (
        "private static List<ClientType> buildClientOrder",
        "fetchDirectStreamRequest",
        "DIRECT_STREAM_CLIENT_ORDER, false, true",
        "clientOrderToUse, false, false",
        "clientOrder, true, false",
        "boolean isDownload,",
        "boolean directStreamsOnly",
        "No direct stream client succeeded",
        "No client could resolve the download",
    )
    if all(marker in ours for marker in merged_markers):
        return ours

    replacements = (
        (
            "    public static void setClientOrderToUse(List<ClientType> availableClients, ClientType preferredClient) {\n"
            "        Objects.requireNonNull(preferredClient);\n\n"
            "        List<ClientType> orderToUse = new ArrayList<>(availableClients.size());\n"
            "        orderToUse.add(preferredClient);\n\n"
            "        for (ClientType client : availableClients) {\n"
            "            if (client.requireJS && !JavaScriptEngineSupport.supportsJavaScriptEngine()) {\n"
            "                Logger.printDebug(() -> \"Could not find JavaScript engine. Skipping JavaScript client: \" + client.name());\n"
            "                continue;\n"
            "            }\n\n"
            "            if (client != preferredClient) {\n"
            "                orderToUse.add(client);\n"
            "            }\n"
            "        }\n\n"
            "        clientOrderToUse = orderToUse.toArray(new ClientType[0]);\n"
            "        Logger.printDebug(() -> \"Available spoof clients: \" + orderToUse);\n"
            "    }",
            "    public static void setClientOrderToUse(List<ClientType> availableClients, ClientType preferredClient) {\n"
            "        List<ClientType> orderToUse = buildClientOrder(availableClients, preferredClient);\n\n"
            "        clientOrderToUse = orderToUse.toArray(new ClientType[0]);\n"
            "        Logger.printDebug(() -> \"Available spoof clients: \" + orderToUse);\n"
            "    }\n\n"
            "    private static List<ClientType> buildClientOrder(List<ClientType> availableClients,\n"
            "                                                     ClientType preferredClient) {\n"
            "        Objects.requireNonNull(preferredClient);\n\n"
            "        List<ClientType> orderToUse = new ArrayList<>(availableClients.size());\n"
            "        orderToUse.add(preferredClient);\n\n"
            "        for (ClientType client : availableClients) {\n"
            "            if (client.requireJS && !JavaScriptEngineSupport.supportsJavaScriptEngine()) {\n"
            "                Logger.printDebug(() -> \"Could not find JavaScript engine. Skipping JavaScript client: \" + client.name());\n"
            "                continue;\n"
            "            }\n\n"
            "            if (client != preferredClient) {\n"
            "                orderToUse.add(client);\n"
            "            }\n"
            "        }\n\n"
            "        return orderToUse;\n"
            "    }",
            "client order builder",
        ),
        (
            "            boolean directStreamsOnly,\n"
            "            boolean includeVideoDetails\n"
            "    ) {\n"
            "        this.videoId = videoId;\n"
            "        this.isInline = isInline;\n"
            "        this.future = Utils.submitOnBackgroundThread(\n"
            "                () -> fetch(resolveVideoIdToFetch(videoId), isInline, playerHeaders,\n"
            "                        directStreamsOnly, includeVideoDetails));",
            "            boolean includeVideoDetails,\n"
            "            ClientType[] clientOrder,\n"
            "            boolean isDownload,\n"
            "            boolean directStreamsOnly\n"
            "    ) {\n"
            "        this.videoId = videoId;\n"
            "        this.isInline = isInline;\n"
            "        this.future = Utils.submitOnBackgroundThread(\n"
            "                () -> fetch(resolveVideoIdToFetch(videoId), isInline, playerHeaders,\n"
            "                        includeVideoDetails, clientOrder, isDownload, directStreamsOnly));",
            "streaming request constructor",
        ),
        (
            "new StreamingDataRequest(videoId, isInline, fetchHeaders, false, false)",
            "new StreamingDataRequest(videoId, isInline, fetchHeaders, false,\n"
            "                clientOrderToUse, false, false)",
            "cached request constructor call",
        ),
        (
            "new StreamingDataRequest(videoId, isInline, fetchHeaders, true, false)",
            "new StreamingDataRequest(videoId, isInline, fetchHeaders, false,\n"
            "                DIRECT_STREAM_CLIENT_ORDER, false, true)",
            "direct request constructor call",
        ),
        (
            "    public static StreamingDataRequest fetchRequestForDownload(String videoId) {\n"
            "        // The video details name the saved file, so the download asks for them as well.\n"
            "        return new StreamingDataRequest(videoId, false, lastPlayerHeaders, false, true);\n"
            "    }",
            "    public static StreamingDataRequest fetchRequestForDownload(String videoId,\n"
            "                                                               List<ClientType> downloadClients,\n"
            "                                                               ClientType preferredClient) {\n"
            "        ClientType[] clientOrder = buildClientOrder(downloadClients, preferredClient)\n"
            "                .toArray(new ClientType[0]);\n"
            "        // The video details name the saved file, so the download asks for them as well.\n"
            "        return new StreamingDataRequest(videoId, false, lastPlayerHeaders, true,\n"
            "                clientOrder, true, false);\n"
            "    }",
            "download request method",
        ),
        (
            "            boolean directStreamsOnly,\n"
            "            boolean includeVideoDetails\n"
            "    ) {\n"
            "        final boolean debugEnabled = BaseSettings.DEBUG.get();\n"
            "        final long fetchStartTime = System.currentTimeMillis();\n"
            "        String authorization = playerHeaders.get(AUTHORIZATION_HEADER);\n"
            "        ClientType[] clients = directStreamsOnly\n"
            "                ? DIRECT_STREAM_CLIENT_ORDER\n"
            "                : clientOrderToUse;",
            "            boolean includeVideoDetails,\n"
            "            ClientType[] clientOrder,\n"
            "            boolean isDownload,\n"
            "            boolean directStreamsOnly\n"
            "    ) {\n"
            "        final boolean debugEnabled = BaseSettings.DEBUG.get();\n"
            "        final long fetchStartTime = System.currentTimeMillis();\n"
            "        String authorization = playerHeaders.get(AUTHORIZATION_HEADER);\n"
            "        ClientType[] clients = clientOrder;",
            "stream fetch method",
        ),
        (
            "            final boolean showErrorToast = !directStreamsOnly\n"
            "                    && ((++i == clients.length) || debugEnabled);",
            "            // Independent direct/download requests report their own failure.\n"
            "            final boolean showErrorToast = ((++i == clients.length) || debugEnabled)\n"
            "                    && !isDownload && !directStreamsOnly;",
            "request error reporting",
        ),
        (
            "                if (!directStreamsOnly) {\n"
            "                    lastSpoofedClientType = clientType;\n"
            "                }",
            "                // Stats for nerds describes playback, not a direct/download request.\n"
            "                if (!isDownload && !directStreamsOnly) {\n"
            "                    lastSpoofedClientType = clientType;\n"
            "                }",
            "spoof client state",
        ),
        (
            "        if (directStreamsOnly) {\n"
            "            Logger.printInfo(() -> \"No direct stream client succeeded\");\n"
            "            return null;\n"
            "        }\n\n"
            "        lastSpoofedClientType = null;",
            "        if (directStreamsOnly) {\n"
            "            Logger.printInfo(() -> \"No direct stream client succeeded\");\n"
            "            return null;\n"
            "        }\n"
            "        if (isDownload) {\n"
            "            Logger.printDebug(() -> \"No client could resolve the download: \" + videoId);\n"
            "            return null;\n"
            "        }\n\n"
            "        lastSpoofedClientType = null;",
            "independent request failure",
        ),
        (
            "        ClientType preferredClient = clientOrderToUse[0];",
            "        ClientType preferredClient = clients[0];",
            "preferred client error hint",
        ),
    )
    merged = ours
    for old, new, label in replacements:
        merged = replace_exact_once(merged, old, new, label)

    for marker in merged_markers:
        if marker not in merged:
            raise SyncError(f"Merged streaming request is missing: {marker}")
    return merged


def merge_streaming_data_request_stable_client_order(ours: str) -> str:
    """Apply both verified download merges for the cumulative stable update."""
    with_downloads = merge_streaming_data_request_download_support(ours)
    return merge_streaming_data_request_client_order(with_downloads)


def merge_streaming_data_request_dev10(source: str) -> str:
    """Keep upstream authentication and Dual's independent request flag."""
    pattern = (r"<<<<<<< (?:HEAD|ours)\n"
        r"        return new StreamingDataRequest\(videoId, false, lastPlayerHeaders, true,\n"
        r"                clientOrder, true, false\);\n=======\n"
        r"(        // The auth hook keeps the headers even if spoofing is off, but it is not used by all apps\.\n"
        r"        Map<String, String> headers = AuthUtils\.getAuthorization\(\)\.isEmpty\(\)\n"
        r"                \? lastPlayerHeaders\n                : AuthUtils\.getRequestHeader\(\);\n)"
        r"        return new StreamingDataRequest\(videoId, false, headers, true, clientOrder, true\);\n"
        r">>>>>>> [^\n]+\n")
    merged, count = re.subn(pattern, lambda m: m.group(1) +
        "        return new StreamingDataRequest(videoId, false, headers, true,\n"
        "                clientOrder, true, false);\n", source)
    if count != 1 or re.search(r"^(?:<<<<<<< |=======|>>>>>>> )", merged, re.MULTILINE):
        raise SyncError("Unexpected dev.10 streaming conflict shape")
    return merged


def merge_streaming_data_request_stable200(source: str) -> str:
    """Keep the upstream offline guard, download auth, and Dual direct streams."""
    pattern = re.escape(
        '<<<<<<< HEAD\n'
        '    private static StreamData fetch(\n'
        '            String videoId,\n'
        '            boolean isInline,\n'
        '            Map<String, String> playerHeaders,\n'
        '            boolean includeVideoDetails,\n'
        '            ClientType[] clientOrder,\n'
        '            boolean isDownload,\n'
        '            boolean directStreamsOnly\n'
        '    ) {\n'
        '=======\n'
        '    private static StreamData fetch(String videoId, boolean isInline, Map<String, String> playerHeaders,\n'
        '                                    boolean includeVideoDetails, ClientType[] clientOrder, boolean isDownload) {\n'
        '        if (!Utils.isNetworkConnected()) {\n'
        '            Logger.printDebug(() -> "Network not connected, skipping stream fetch for: " + videoId);\n'
        '            return null;\n'
        '        }\n'
        '\n'
    ) + r">>>>>>> [^\n]+\n"
    replacement = (
        '    private static StreamData fetch(\n'
        '            String videoId,\n'
        '            boolean isInline,\n'
        '            Map<String, String> playerHeaders,\n'
        '            boolean includeVideoDetails,\n'
        '            ClientType[] clientOrder,\n'
        '            boolean isDownload,\n'
        '            boolean directStreamsOnly\n'
        '    ) {\n'
        '        if (!Utils.isNetworkConnected()) {\n'
        '            Logger.printDebug(() -> "Network not connected, skipping stream fetch for: " + videoId);\n'
        '            return null;\n'
        '        }\n'
        '\n'
    )
    merged, count = re.subn(pattern, lambda _: replacement, source)
    if count != 1:
        raise SyncError("Unexpected stable 2.0.0 streaming conflict shape")
    return merge_streaming_data_request_dev10(merged)


def merge_streaming_data_request_dev210(source: str) -> str:
    """Keep upstream in-flight reuse and the separate, uncached Dual audio path."""
    pattern = r"(?m)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n"
    conflicts = list(re.finditer(pattern, source, re.DOTALL | re.MULTILINE))
    if len(conflicts) != 2:
        raise SyncError("Unexpected dev 2.1.0 streaming conflict count")
    ours, theirs = conflicts[0].group(1, 2)
    direct_start = "    /**\n     * Starts an uncached player request"
    constructor = "                    clientOrder, false));"
    if (ours.count(direct_start) != 1 or theirs.count(constructor) != 1
            or theirs.count("private boolean isFetchInProgress(") != 1
            or conflicts[1].group(1) or "@param preferredClient" not in conflicts[1].group(2)):
        raise SyncError("Unexpected dev 2.1.0 streaming conflict shape")
    # The closing brace after the conflict belongs to isFetchInProgress. Close it
    # here, then let that original brace close the appended Dual method instead.
    direct = ours[ours.index(direct_start):]
    playback = theirs.replace(constructor, "                    clientOrder, false, false));")
    replacement = playback + "    }\n\n" + direct
    replacements = iter((replacement, conflicts[1].group(2)))
    merged = re.sub(pattern, lambda _: next(replacements), source, flags=re.DOTALL | re.MULTILINE)
    if re.search(r"(?m)^(<<<<<<<|=======|>>>>>>>)(?: |$)", merged):
        raise SyncError("Unresolved dev 2.1.0 streaming conflict")
    return merged


def merge_streaming_data_request_dev217(source: str) -> str:
    """Keep per-video playback clients and Dual's direct-audio accessors/guard."""
    ours_record = (
        "    public record StreamData(\n"
        "            byte[] streamingData,\n"
        "            @Nullable byte[] playerConfig,\n"
        "            boolean hasAndroidMedia,\n"
        "            boolean usesSabr,\n"
        "            String clientUserAgent\n"
        "    ) {\n"
    )
    theirs_record = (
        "    /**\n"
        "     * @param client Client the streams are of.\n"
        "     */\n"
        "    public record StreamData(byte[] streamingData, @Nullable byte[] playerConfig, boolean hasAndroidMedia,\n"
        "                             ClientType client) {\n"
    )
    # ClientType's fields are final. Derive Dual's existing accessors from the
    # same response client consumed by the upstream player, without extra state.
    record = theirs_record + (
        "        public boolean usesSabr() {\n"
        "            return client.requireSABR;\n"
        "        }\n\n"
        "        public String clientUserAgent() {\n"
        "            return client.userAgent;\n"
        "        }\n"
    )
    ours_return = (
        "            return new StreamData(\n"
        "                    streamingDataBuffer,\n"
        "                    playerConfigBuffer,\n"
        "                    hasAndroidMedia,\n"
        "                    clientType.requireSABR,\n"
        "                    clientType.userAgent);\n"
    )
    theirs_return = "            return new StreamData(streamingDataBuffer, playerConfigBuffer, hasAndroidMedia, clientType);\n"
    ours_guard = (
        "                // Stats for nerds describes playback, not a direct/download request.\n"
        "                if (!isDownload && !directStreamsOnly) {\n"
        "                    lastSpoofedClientType = clientType;\n"
    )
    theirs_guard = (
        "                // Stats for nerds and the SABR choice describe what is playing,\n"
        "                // so the client is set when the streams are given to the player, and not here.\n"
        "                if (!isDownload) {\n"
    )
    expected = (
        (ours_record, theirs_record, record),
        (ours_return, theirs_return, theirs_return),
        (ours_guard, theirs_guard,
         theirs_guard.replace("if (!isDownload)", "if (!isDownload && !directStreamsOnly)")),
    )
    pattern = r"(?m)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n"
    conflicts = list(re.finditer(pattern, source, re.DOTALL | re.MULTILINE))
    if len(conflicts) != len(expected):
        raise SyncError("Unexpected dev 2.1.0-dev.7 streaming conflict count")
    for conflict, (ours, theirs, _) in zip(conflicts, expected):
        if conflict.group(1, 2) != (ours, theirs):
            raise SyncError("Unexpected dev 2.1.0-dev.7 streaming conflict shape")
    replacements = iter(item[2] for item in expected)
    merged = re.sub(pattern, lambda _: next(replacements), source, flags=re.DOTALL | re.MULTILINE)
    if re.search(r"(?m)^(<<<<<<<|=======|>>>>>>>)(?: |$)", merged):
        raise SyncError("Unresolved dev 2.1.0-dev.7 streaming conflict")
    return merged


def merge_streaming_data_request_dev2110(source: str) -> str:
    """Keep Morphe's reusable fetch lifecycle and Dual's uncached audio API."""
    pattern = r"(?m)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n"
    conflicts = list(re.finditer(pattern, source, re.DOTALL | re.MULTILINE))
    # SHA-256 of each exact reviewed pair: ours + NUL + theirs. Labels may vary,
    # but neither side may change, even if the index blobs were checked earlier.
    expected = (
        "208eb559b3c487b4ab5932d0924e8ea926eecaf686baccae4961b8f76396dd70",
        "db569eca4252af68fe6f6f42f5b5fd545afbd7956374b6af6df155204a2ebde0",
        "a9693f035749fcead909911222d63902b4bcfabd786dddcc8de161433ac5b590",
        "9bf794575cd58945d8bf001b229b08db6b8f01695a9d8726a1787ddcdb34765c",
        "229726face3d5443cb6d7afb79804314bf88246d45ac249fa4326c813ab2c83b",
        "c206eb1a0a2d8261e974b3b96dfa5dadc655e4a936990f68ee01ee8527efec66",
    )
    actual = tuple(hashlib.sha256((m.group(1) + "\0" + m.group(2)).encode()).hexdigest()
                   for m in conflicts)
    if actual != expected:
        raise SyncError("Unexpected dev 2.1.0-dev.10 streaming conflict sides")

    ours = [m.group(1) for m in conflicts]
    theirs = [m.group(2) for m in conflicts]
    # Inline configuration is now applied when handing streams to the player.
    # Retain the existing Dual public signature for its media transport caller.
    direct = ours[3].replace("videoId, isInline, fetchHeaders", "videoId, fetchHeaders")
    direct = direct.replace("     * or the client shown in Stats for nerds.\n",
                            "     * or the client shown in Stats for nerds.\n"
                            "     * @param isInline Kept for compatibility; inline config is applied by the player.\n")
    lifecycle = theirs[3].replace("clientOrderToUse, false);", "clientOrderToUse, false, false);")
    replacements = iter((
        ours[0].replace("            boolean isInline,\n", ""),
        ours[1].replace("videoId), isInline, playerHeaders", "videoId), playerHeaders"),
        theirs[2].replace("clientOrder, false));", "clientOrder, false, false));"),
        direct + "    }\n\n    /**\n" + lifecycle,
        theirs[4].replace("clientOrder, true);", "clientOrder, true, false);"),
        ours[5].replace("            boolean isInline,\n", ""),
    ))
    merged = re.sub(pattern, lambda _: next(replacements), source, flags=re.DOTALL | re.MULTILINE)
    if re.search(r"(?m)^(<<<<<<<|=======|>>>>>>>)(?: |$)", merged):
        raise SyncError("Unresolved dev 2.1.0-dev.10 streaming conflict")
    return merged


def merge_streaming_data_request_stable210(source: str) -> str:
    """Carry the verified dev lifecycle and independent Dual audio into stable."""
    pattern = r"(?m)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n"
    conflicts = list(re.finditer(pattern, source, re.DOTALL | re.MULTILINE))
    expected = (
        "0ced3ec26f57ac11ed0d8f3e7627d8c6cf5f763eca73f10ca981c2ecd1f41693",
        "208eb559b3c487b4ab5932d0924e8ea926eecaf686baccae4961b8f76396dd70",
        "db569eca4252af68fe6f6f42f5b5fd545afbd7956374b6af6df155204a2ebde0",
        "ed7ab958477393afd890f51a38851bf3c2c06676c1aa50311cc1d26cb426be25",
        "5e626bdc988d56e4a9e89ee54729a7f3593f707b0d46fbaf8cbbe375886a156e",
        "229726face3d5443cb6d7afb79804314bf88246d45ac249fa4326c813ab2c83b",
        "cca8a185434c58266ac90fbc2c27913b72590a441399cb4ccfa1fc7f4152d2f4",
        "c206eb1a0a2d8261e974b3b96dfa5dadc655e4a936990f68ee01ee8527efec66",
        "00b3cee2e24bb965ef220910fd459952f472b01fcc56a42e0fb5cca8170bb67f",
    )
    actual = tuple(hashlib.sha256((m.group(1) + "\0" + m.group(2)).encode()).hexdigest()
                   for m in conflicts)
    if actual != expected:
        raise SyncError("Unexpected stable 2.1.0 streaming conflict sides")
    ours = [m.group(1) for m in conflicts]
    theirs = [m.group(2) for m in conflicts]
    record = theirs[0] + (
        "        public boolean usesSabr() {\n            return client.requireSABR;\n        }\n\n"
        "        public String clientUserAgent() {\n            return client.userAgent;\n        }\n"
    )
    direct = ours[3][ours[3].index("    /**\n"):]
    direct = direct.replace("videoId, isInline, fetchHeaders", "videoId, fetchHeaders")
    direct = direct.replace("     * or the client shown in Stats for nerds.\n",
                            "     * or the client shown in Stats for nerds.\n"
                            "     * @param isInline Kept for compatibility; inline config is applied by the player.\n")
    lifecycle = theirs[3].replace("clientOrder, false));", "clientOrder, false, false));")
    lifecycle = lifecycle.replace("clientOrderToUse, false);", "clientOrderToUse, false, false);")
    anchor = "    /**\n     * Starts fetching the streams of a video"
    lifecycle = replace_exact_once(lifecycle, anchor, direct + "    }\n\n" + anchor,
                                   "stable direct audio API")
    replacements = iter((
        record,
        ours[1].replace("            boolean isInline,\n", ""),
        ours[2].replace("videoId), isInline, playerHeaders", "videoId), playerHeaders"),
        lifecycle,
        theirs[4],
        theirs[5].replace("clientOrder, true);", "clientOrder, true, false);"),
        theirs[6],
        ours[7].replace("            boolean isInline,\n", ""),
        theirs[8].replace("if (!isDownload)", "if (!isDownload && !directStreamsOnly)"),
    ))
    merged = re.sub(pattern, lambda _: next(replacements), source, flags=re.DOTALL | re.MULTILINE)
    if re.search(r"(?m)^(<<<<<<<|=======|>>>>>>>)(?: |$)", merged):
        raise SyncError("Unresolved stable 2.1.0 streaming conflict")
    return merged


def merge_streaming_data_request_dev230(source: str) -> str:
    """Preserve Morphe's playback gate and Dual's separate direct fetch path."""
    pattern = r"(?m)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n"
    conflicts = list(re.finditer(pattern, source, re.DOTALL | re.MULTILINE))
    if len(conflicts) != 1 or hashlib.sha256(
        (conflicts[0].group(1) + "\0" + conflicts[0].group(2)).encode()
    ).hexdigest() != "5f77af19c2872fc74f24fbf8a6a0be9b8ca7e02cfa4e6a5030303d1d6d499dba":
        raise SyncError("Unexpected dev 2.3.0-dev.1 streaming conflict sides")
    ours, theirs = conflicts[0].group(1, 2)
    gate = theirs[:theirs.index("    private StreamingDataRequest(")]
    constructor = replace_exact_once(
        ours,
        "        this.future = Utils.submitOnBackgroundThread(\n"
        "                () -> fetch(resolveVideoIdToFetch(videoId), playerHeaders,\n"
        "                        includeVideoDetails, clientOrder, isDownload, directStreamsOnly));\n",
        "        this.future = Utils.submitOnBackgroundThread(() -> {\n"
        "            if (!isDownload && !directStreamsOnly) passFetchGate(videoId);\n"
        "            return fetch(resolveVideoIdToFetch(videoId), playerHeaders,\n"
        "                    includeVideoDetails, clientOrder, isDownload, directStreamsOnly);\n"
        "        });\n",
        "dev 2.3.0 playback-only fetch gate",
    )
    merged = re.sub(pattern, lambda _: gate + constructor, source, flags=re.DOTALL | re.MULTILINE)
    if re.search(r"(?m)^(<<<<<<<|=======|>>>>>>>)(?: |$)", merged):
        raise SyncError("Unresolved dev 2.3.0-dev.1 streaming conflict")
    return merged


def merge_streaming_data_request_dev234(source: str) -> str:
    """Keep Dual's per-request clients and Morphe's one-shot Web fallback."""
    pattern = r"(?m)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n"
    conflicts = list(re.finditer(pattern, source, re.DOTALL | re.MULTILINE))
    if len(conflicts) != 1 or hashlib.sha256(
        (conflicts[0].group(1) + "\0" + conflicts[0].group(2)).encode()
    ).hexdigest() != "f292a07ab13b09d131f77b6b29355cae35323890f66fb5a75e8dab1d536ac009":
        raise SyncError("Unexpected dev 2.3.0-dev.4/dev.5 streaming conflict sides")
    replacement = conflicts[0].group(2).replace(
        "for (ClientType clientType : clientOrder)", "for (ClientType clientType : clients)"
    )
    merged = re.sub(pattern, lambda _: replacement, source, flags=re.DOTALL | re.MULTILINE)
    if re.search(r"(?m)^(<<<<<<<|=======|>>>>>>>)(?: |$)", merged):
        raise SyncError("Unresolved dev 2.3.0-dev.4/dev.5 streaming conflict")
    return merged


def merge_streaming_data_request_dev237(source: str) -> str:
    """Keep Dual clients while accepting Morphe's new Mobile Web retry lifecycle."""
    pattern = r"(?m)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n"
    conflicts = list(re.finditer(pattern, source, re.DOTALL | re.MULTILINE))
    if len(conflicts) != 1 or hashlib.sha256(
        (conflicts[0].group(1) + "\0" + conflicts[0].group(2)).encode()
    ).hexdigest() != "f16c2c8dd70592c8eefb2664965f8497fa53632d879a2334dbc17bd45033934b":
        raise SyncError("Unexpected dev 2.3.0-dev.6/dev.7 streaming conflict sides")
    replacement = conflicts[0].group(2).replace(
        "for (ClientType clientType : clientOrder)", "for (ClientType clientType : clients)"
    )
    merged = re.sub(pattern, lambda _: replacement, source, flags=re.DOTALL | re.MULTILINE)
    if re.search(r"(?m)^(<<<<<<<|=======|>>>>>>>)(?: |$)", merged):
        raise SyncError("Unresolved dev 2.3.0-dev.6/dev.7 streaming conflict")
    return merged


def merge_reviewed_source_conflict(
    source: str, sides_sha256: str, compose: Callable[[str, str], str]
) -> str:
    """Resolve one reviewed hunk and retain the rest of the Git merge."""
    return merge_reviewed_source_conflicts(source, ((sides_sha256, compose),))


def merge_reviewed_source_conflicts(
    source: str, resolutions: tuple[tuple[str, Callable[[str, str], str]], ...]
) -> str:
    """Require the exact ordered conflict hunks before accepting the Git merge."""
    pattern = r"(?ms)^<<<<<<< [^\n]+\n(.*?)^=======\n(.*?)^>>>>>>> [^\n]+\n"
    conflicts = list(re.finditer(pattern, source))
    if len(conflicts) != len(resolutions):
        raise SyncError("Unexpected number of reviewed source conflicts")
    parts = []
    cursor = 0
    for conflict, (sides_sha256, compose) in zip(conflicts, resolutions):
        ours, theirs = conflict.group(1, 2)
        if hashlib.sha256((ours + "\0" + theirs).encode()).hexdigest() != sides_sha256:
            raise SyncError("Unexpected reviewed source conflict sides")
        parts.extend((source[cursor:conflict.start()], compose(ours, theirs)))
        cursor = conflict.end()
    parts.append(source[cursor:])
    merged = "".join(parts)
    if re.search(r"(?m)^(<<<<<<<|=======|>>>>>>>)(?: |$)", merged):
        raise SyncError("Unresolved markers after reviewed source merge")
    return merged


# This hunk is reached only for playback failures. Direct audio and downloads
# already returned above, keeping their independent client order.
STREAMING_PREFERRED_CLIENT_CONFLICT = (
    "59e7c271963c9d52becd76c316d2bc5a935eae90265c34203a466090cc46ba72",
    lambda ours, theirs: theirs,
)

# Use the sign-in-aware record signature and retain both Dual accessors.
STREAMING_SIGN_IN_CONFLICT = (
    "53328d3cc9aedd35c6df4b064eadcea1230a36605b445a69cb03a9f8f51d71f1",
    lambda ours, theirs: theirs + ours.split("\n", 1)[1],
)


def merge_streaming_data_request_dev2411(source: str) -> str:
    return merge_reviewed_source_conflict(source, *STREAMING_PREFERRED_CLIENT_CONFLICT)


def merge_streaming_data_request_dev2412(source: str) -> str:
    return merge_reviewed_source_conflict(source, *STREAMING_SIGN_IN_CONFLICT)


def merge_streaming_data_request_stable240(source: str) -> str:
    return merge_reviewed_source_conflicts(
        source, (STREAMING_SIGN_IN_CONFLICT, STREAMING_PREFERRED_CLIENT_CONFLICT)
    )


STREAMING_DATA_REQUEST_STABLE260_CONFLICT_BLOBS = (
    "54e98068b28cc7d20830c6eab47d3de8565f06bd",
    "3db8f5fd37e4b333b98968620f1d98139bbc4b49",
    "1d282b35968cdb321c249ecf8a7c743996309577",
)


STREAMING_DATA_REQUEST_DEV2602_CONFLICT_BLOBS = (
    "54e98068b28cc7d20830c6eab47d3de8565f06bd",
    "3db8f5fd37e4b333b98968620f1d98139bbc4b49",
    "1dc4b07a46d25cbef6d09db3486b455dcbb299d4",
)


def merge_streaming_data_request_dev2602(source: str) -> str:
    increment = "        if (!isDownload) playbackFetchesInProgress.incrementAndGet();\n"
    if source.count(increment) != 1:
        raise SyncError("Unexpected dev 2.6.0-dev.2 playback counter")

    merged = merge_reviewed_source_conflict(
        source,
        "60a8d3d946befcc60deda6ecb069e7abdbb1ffbe23e397585cb1e7807ee6ef0a",
        lambda ours, theirs: theirs.replace("if (!isDownload)", "if (isPlaybackFetch)")
        .replace("clientOrder, isDownload);", "clientOrder, isDownload, directStreamsOnly);"),
    )
    return merged.replace(
        increment,
        "        final boolean isPlaybackFetch = !isDownload && !directStreamsOnly;\n"
        "        if (isPlaybackFetch) playbackFetchesInProgress.incrementAndGet();\n",
    )


STREAMING_DATA_REQUEST_DEV2703_CONFLICT_BLOBS = (
    "1d282b35968cdb321c249ecf8a7c743996309577",
    "f4367adc0140208c9f30cd27a733ee1a8356688c",
    "dedca70b7500d0ade0a951e314d2890ef8f16fa9",
)

# Stable 2.7.0 carries the same conflict hunk as dev.3.
STREAMING_DATA_REQUEST_STABLE270_CONFLICT_BLOBS = (
    "1d282b35968cdb321c249ecf8a7c743996309577",
    "f4367adc0140208c9f30cd27a733ee1a8356688c",
    "0def1adf587cb00c8f64a678b000ba80625be458",
)

# Upstream removed the video-id resolver. Keep the Dual direct-stream
# parameters and playback-fetch gate on the simplified fetch call.
STREAMING_RESOLVER_REMOVAL_CONFLICT = (
    "93bb07a7471eb4c0f29b67d48b2a3f1b14a2099a9ccfe3ee90a241a37b8364f8",
    lambda ours, theirs: ours.replace(
        "fetch(resolveVideoIdToFetch(videoId),", "fetch(videoId,", 1
    ),
)


def merge_streaming_data_request_dev2703(source: str) -> str:
    return merge_reviewed_source_conflict(source, *STREAMING_RESOLVER_REMOVAL_CONFLICT)


def merge_streaming_data_request_dev2508(source: str) -> str:
    # Keep the per-request client list and return direct audio failures before
    # Morphe's final retry, which can update the preferred playback client.
    return merge_reviewed_source_conflicts(source, (
        ("d7a854f1fe23900a97589c3656069fd2d643efbf3bceda0d0e2403b690409a02",
         lambda ours, theirs: ours + theirs),
        ("979cdf229e9226900fe5193ec41bf334fb3a9c3b9b62efcc34eaa9694453c869",
         lambda ours, theirs: ours + "\n" + theirs),
    ))


def resolve_streaming_data_request_conflict() -> None:
    if STREAMING_DATA_REQUEST_PATH not in unresolved_paths():
        return

    stage_blobs = tuple(
        output_of("git", "rev-parse", f":{stage}:{STREAMING_DATA_REQUEST_PATH}")
        for stage in (1, 2, 3)
    )
    if stage_blobs in (STREAMING_DATA_REQUEST_DEV210_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_DEV217_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_DEV2110_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_STABLE210_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_DEV230_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_STABLE230_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_DEV234_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_DEV235_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_DEV237_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_DEV2411_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_DEV2412_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_DEV2508_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_DEV2602_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_DEV2703_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_STABLE270_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_STABLE260_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_STABLE240_CONFLICT_BLOBS):
        destination = ROOT / STREAMING_DATA_REQUEST_PATH
        merge_known = {
            STREAMING_DATA_REQUEST_DEV210_CONFLICT_BLOBS: merge_streaming_data_request_dev210,
            STREAMING_DATA_REQUEST_DEV217_CONFLICT_BLOBS: merge_streaming_data_request_dev217,
            STREAMING_DATA_REQUEST_DEV2110_CONFLICT_BLOBS: merge_streaming_data_request_dev2110,
            STREAMING_DATA_REQUEST_STABLE210_CONFLICT_BLOBS: merge_streaming_data_request_stable210,
            STREAMING_DATA_REQUEST_DEV230_CONFLICT_BLOBS: merge_streaming_data_request_dev230,
            STREAMING_DATA_REQUEST_STABLE230_CONFLICT_BLOBS: merge_streaming_data_request_dev230,
            STREAMING_DATA_REQUEST_DEV234_CONFLICT_BLOBS: merge_streaming_data_request_dev234,
            STREAMING_DATA_REQUEST_DEV235_CONFLICT_BLOBS: merge_streaming_data_request_dev234,
            STREAMING_DATA_REQUEST_DEV2411_CONFLICT_BLOBS: merge_streaming_data_request_dev2411,
            STREAMING_DATA_REQUEST_DEV2412_CONFLICT_BLOBS: merge_streaming_data_request_dev2412,
            STREAMING_DATA_REQUEST_DEV2508_CONFLICT_BLOBS: merge_streaming_data_request_dev2508,
            STREAMING_DATA_REQUEST_DEV2602_CONFLICT_BLOBS: merge_streaming_data_request_dev2602,
            STREAMING_DATA_REQUEST_DEV2703_CONFLICT_BLOBS: merge_streaming_data_request_dev2703,
            STREAMING_DATA_REQUEST_STABLE270_CONFLICT_BLOBS: merge_streaming_data_request_dev2703,
            STREAMING_DATA_REQUEST_STABLE260_CONFLICT_BLOBS: merge_streaming_data_request_dev2602,
            STREAMING_DATA_REQUEST_STABLE240_CONFLICT_BLOBS: merge_streaming_data_request_stable240,
            STREAMING_DATA_REQUEST_DEV237_CONFLICT_BLOBS: merge_streaming_data_request_dev237,
        }[stage_blobs]
        merged = merge_known(destination.read_text(encoding="utf-8"))
        destination.write_text(merged, encoding="utf-8", newline="")
        run("git", "add", "--", STREAMING_DATA_REQUEST_PATH)
        return
    if stage_blobs in (STREAMING_DATA_REQUEST_DEV10_CONFLICT_BLOBS,
                       STREAMING_DATA_REQUEST_STABLE200_CONFLICT_BLOBS):
        destination = ROOT / STREAMING_DATA_REQUEST_PATH
        merge_known = (merge_streaming_data_request_stable200
                       if stage_blobs == STREAMING_DATA_REQUEST_STABLE200_CONFLICT_BLOBS
                       else merge_streaming_data_request_dev10)
        merged = merge_known(destination.read_text(encoding="utf-8"))
        destination.write_text(merged, encoding="utf-8", newline="")
        run("git", "add", "--", STREAMING_DATA_REQUEST_PATH)
        return
    if stage_blobs == STREAMING_DATA_REQUEST_DOWNLOAD_CONFLICT_BLOBS:
        merge_known_conflict = merge_streaming_data_request_download_support
    elif stage_blobs == STREAMING_DATA_REQUEST_CLIENT_ORDER_CONFLICT_BLOBS:
        merge_known_conflict = merge_streaming_data_request_client_order
    elif stage_blobs == STREAMING_DATA_REQUEST_STABLE_CLIENT_ORDER_CONFLICT_BLOBS:
        merge_known_conflict = merge_streaming_data_request_stable_client_order
    else:
        return

    ours = run(
        "git", "show", f":2:{STREAMING_DATA_REQUEST_PATH}", capture=True
    ).stdout
    merged = merge_known_conflict(ours)
    destination = ROOT / STREAMING_DATA_REQUEST_PATH
    destination.write_text(merged, encoding="utf-8", newline="")
    run("git", "add", "--", STREAMING_DATA_REQUEST_PATH)


def _single_settings_block(source: str, start: str, last_line: str) -> str:
    """Extract one known contiguous settings block, including its last newline."""
    if source.count(start) != 1 or source.count(last_line) != 1:
        raise SyncError("Unexpected Settings.java block layout")
    start_at = source.index(start)
    end_at = source.index(last_line, start_at)
    end_at = source.find("\n", end_at)
    if end_at < 0:
        raise SyncError("Settings.java block does not end in a newline")
    return source[start_at : end_at + 1]


def merge_dev148_series_tracker_settings(ours: str, theirs: str) -> str:
    """Retain every Dual VoT setting and all newly introduced Series Tracker settings.

    The full-file equality check below proves that ONLY the specified Dual block
    and the three custom slider controls distinguish this known Dual source
    from the published upstream source. Nothing else is silently discarded.
    """
    dual = _single_settings_block(
        ours,
        "    // Dual VoT - Yandex engine. Keep every key independent from the official",
        "    public static final StringSetting DUAL_VOT_YANDEX_OAUTH_TOKEN = ",
    )
    series = _single_settings_block(
        theirs,
        "    // Series tracking. Consent is account-bound and excluded from settings import/export.",
        "    public static final IntegerSetting SERIES_TRACKER_COMPLETION_SECONDS = ",
    )
    if "    // Series tracking." in ours or "    // Dual VoT - Yandex engine." in theirs:
        raise SyncError("Morphe/Dual settings already overlap unexpectedly")

    projected_upstream = ours.replace(dual, series, 1)
    for setting in ("VOT_ORIGINAL_AUDIO_VOLUME", "VOT_TRANSLATION_VOLUME"):
        old = f'SeekBarConfig({setting},\n                0, 100, 5, "%"));'
        new = f'SeekBarConfig({setting},\n                0, 100, 10, "%"));'
        if projected_upstream.count(old) != 1:
            raise SyncError(f"Unexpected Dual volume control: {setting}")
        projected_upstream = projected_upstream.replace(old, new, 1)

    dual_controls = _single_settings_block(
        projected_upstream,
        "        SeekBarPreference.register(new SeekBarConfig(DUAL_VOT_YANDEX_ORIGINAL_AUDIO_VOLUME,",
        '                1, 6, 1, "dp"));',
    )
    if (
        dual_controls.count("DUAL_VOT_YANDEX_ORIGINAL_AUDIO_VOLUME") != 1
        or dual_controls.count("DUAL_VOT_YANDEX_TRANSLATION_VOLUME") != 1
        or dual_controls.count("DUAL_VOT_YANDEX_PROGRESS_RING_THICKNESS") != 1
        or dual_controls.count("SeekBarPreference.register(") != 3
    ):
        raise SyncError("Unexpected Dual slider controls")
    projected_upstream = projected_upstream.replace(dual_controls, "", 1)
    if projected_upstream != theirs:
        raise SyncError("Settings.java contains unreviewed upstream/Dual changes")

    merged = ours.replace(dual, dual + "\n" + series, 1)
    if merged.count("SERIES_TRACKER_COMPLETION_SECONDS") != 1:
        raise SyncError("Series Tracker was not preserved exactly once")
    return merged


STABLE148_SETTINGS_CONFLICT_BLOBS = (
    "6f307b960fc93376e3330d60aafce839911de230",
    "369682164e6382f5ee35584f9a432fe5d8b5b5e7",
    "9a1cf5e95be0ed9d818cc3c96c83b9fb0bb324ee",
)


def merge_stable148_settings_conflict(merged: str, ours: str, theirs: str) -> str:
    """Join the one verified adjacent settings insertion, retaining Git's other merges."""
    dual = _single_settings_block(
        ours,
        "    // Dual VoT - Yandex engine. Keep every key independent from the official",
        "    public static final StringSetting DUAL_VOT_YANDEX_OAUTH_TOKEN = ",
    )
    series = _single_settings_block(
        theirs,
        "    // Series tracking. Consent is account-bound and excluded from settings import/export.",
        "    public static final IntegerSetting SERIES_TRACKER_COMPLETION_SECONDS = ",
    )
    pattern = (
        r"(?m)^<<<<<<< [^\n]+\n" + re.escape(dual)
        + r"=======\n" + re.escape(series) + r">>>>>>> [^\n]+\n"
    )
    result, count = re.subn(pattern, lambda _: dual + "\n" + series, merged)
    if count != 1 or re.search(r"(?m)^(<<<<<<<|=======|>>>>>>>)(?: |$)", result):
        raise SyncError("Unexpected stable 1.48 Settings.java conflict")
    return result


def resolve_stable148_settings_conflict() -> None:
    path = DEV148_SETTINGS_PATH
    if path not in unresolved_paths():
        return
    stable_blobs = tuple(output_of("git", "rev-parse", f":{stage}:{path}") for stage in (1, 2, 3))
    if stable_blobs == STABLE148_SETTINGS_CONFLICT_BLOBS:
        ours = run("git", "show", f":2:{path}", capture=True).stdout
        theirs = run("git", "show", f":3:{path}", capture=True).stdout
        destination = ROOT / path
        merged = merge_stable148_settings_conflict(
            destination.read_text(encoding="utf-8"), ours, theirs
        )
        destination.write_text(merged, encoding="utf-8", newline="")
        run("git", "add", "--", path)
        return


def resolve_dev148_settings_conflict() -> None:
    path = DEV148_SETTINGS_PATH
    if path not in unresolved_paths():
        return
    blobs = tuple(output_of("git", "rev-parse", f":{stage}:{path}") for stage in (2, 3))
    if blobs != DEV148_SETTINGS_CONFLICT_BLOBS:
        return  # Unknown source: leave conflict unresolved for manual review.

    ours = run("git", "show", f":2:{path}", capture=True).stdout
    theirs = run("git", "show", f":3:{path}", capture=True).stdout
    merged = merge_dev148_series_tracker_settings(ours, theirs)
    (ROOT / path).write_text(merged, encoding="utf-8", newline="")
    run("git", "add", "--", path)


def resolve_dev2411_settings_conflict() -> None:
    path = DEV148_SETTINGS_PATH
    if path not in unresolved_paths():
        return
    blobs = tuple(output_of("git", "rev-parse", f":{stage}:{path}") for stage in (1, 2, 3))
    if blobs not in (DEV2411_SETTINGS_CONFLICT_BLOBS, STABLE240_SETTINGS_CONFLICT_BLOBS):
        return
    destination = ROOT / path
    merged = merge_reviewed_source_conflict(
        destination.read_text(encoding="utf-8"),
        "1ada165069d7ace3d2f0e8cd4664ad95e724bb0ba003204951bb29700fe91006",
        lambda ours, theirs: ours + "\n" + theirs,
    )
    destination.write_text(merged, encoding="utf-8", newline="")
    run("git", "add", "--", path)


def merge_dev2509_settings_conflict(source: str, sides_sha256: str) -> str:
    """Reattach the Dual settings to the voice-over section moved by Morphe."""
    dual = _single_settings_block(
        source,
        "    // Dual VoT - Yandex engine. Keep every key independent from the official",
        "    public static final StringSetting DUAL_VOT_YANDEX_OAUTH_TOKEN = ",
    )
    # Morphe already moved VoT and Ghost mode elsewhere in the merged file.
    merged = merge_reviewed_source_conflict(
        source,
        sides_sha256,
        lambda ours, theirs: theirs,
    )
    anchor = (
        '    public static final BooleanSetting VOT_HIDE_EXPORT_WARNING = '
        'new BooleanSetting("morphe_vot_hide_export_warning", FALSE, false, false);\n'
    )
    if merged.count(anchor) != 1:
        raise SyncError("Unexpected location of the Morphe voice-over settings")
    return merged.replace(anchor, anchor + "\n" + dual, 1)


def resolve_dev2509_settings_conflict() -> None:
    path = DEV148_SETTINGS_PATH
    if path not in unresolved_paths():
        return
    blobs = tuple(output_of("git", "rev-parse", f":{stage}:{path}") for stage in (1, 2, 3))
    sides_sha256 = DEV2509_SETTINGS_CONFLICT_SIDES.get(blobs)
    if sides_sha256 is None:
        return
    destination = ROOT / path
    merged = merge_dev2509_settings_conflict(
        destination.read_text(encoding="utf-8"), sides_sha256
    )
    destination.write_text(merged, encoding="utf-8", newline="")
    run("git", "add", "--", path)


def migrate_yandex_oauth_dialogs() -> None:
    """Update the reviewed Yandex caller when Morphe replaces create() with Builder."""
    dialog = (
        "extensions/shared/library/src/main/java/app/morphe/extension/shared/ui/CustomDialog.java"
    )
    preference = (
        "extensions/youtube/src/main/java/app/morphe/extension/youtube/settings/"
        "preference/YandexVotOAuthPreference.java"
    )
    if output_of("git", "rev-parse", f"HEAD:{dialog}") != "423ff86e619085f567f21556a1cbc947500ae347":
        return
    if output_of("git", "rev-parse", f"HEAD:{preference}") != "c22d2b486d1674dbffe856bd410d5c521719543a":
        return
    run("git", "apply", "--index", ".github/scripts/migrations/yandex-oauth-custom-dialog-builder.patch")


def migrate_yandex_slide_dialog() -> None:
    """Use Morphe's shared animation duration on the reviewed two-argument API."""
    dialog = (
        "extensions/shared/library/src/main/java/app/morphe/extension/shared/ui/SheetBottomDialog.java"
    )
    caller = (
        "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/"
        "voiceovertranslation/yandex/YandexVotBottomSheet.java"
    )
    if output_of("git", "rev-parse", f"HEAD:{dialog}") != "31abd057dd26a44ac9082fe311876faab28cb30e":
        return
    if output_of("git", "rev-parse", f"HEAD:{caller}") != "cadf25e58138409ed61f9884091f10931ce5dd8b":
        return
    # Do not overwrite any local edits to the reviewed caller.
    run("git", "diff", "--quiet", "HEAD", "--", caller)
    use_yandex_shared_slide_duration(caller)


def migrate_potoken_reset() -> None:
    """Restore the cache reset used by the Dual VoT dedicated fallback request."""
    if output_of("git", "rev-parse", f"HEAD:{POTOKEN_MANAGER_PATH}") != (
        "c664ab0a1f4595d02fb13c992a075501ed9aa53b"
    ):
        return
    path = ROOT / POTOKEN_MANAGER_PATH
    source = path.read_text(encoding="utf-8")
    anchor = (
        "    private static final Map<String, PoTokenResult> poTokenResults = Collections.synchronizedMap(\n"
        "            Utils.createSizeRestrictedMap(MAX_CACHED_PO_TOKENS));\n"
        "\n"
        "    private PoTokenManager() {\n"
        "    }\n"
    )
    if source.count(anchor) != 1 or "public static void reset()" in source:
        raise SyncError("Unexpected PoTokenManager layout for the Dual VoT cache reset")
    reset_method = (
        "\n"
        "    public static void reset() {\n"
        "        poTokenResults.clear();\n"
        "    }\n"
    )
    path.write_text(
        source.replace(anchor, anchor + reset_method, 1),
        encoding="utf-8",
        newline="",
    )
    run("git", "add", "--", POTOKEN_MANAGER_PATH)


def use_yandex_shared_slide_duration(caller: str) -> None:
    path = ROOT / caller
    source = path.read_text(encoding="utf-8")
    source = source.replace(
        "import static app.morphe.extension.youtube.videoplayer.LegacyPlayerControlButton.fadeInDuration;\n",
        "",
    ).replace("context, mainLayout, fadeInDuration);", "context, mainLayout);")
    path.write_text(source, encoding="utf-8", newline="")
    run("git", "add", "--", caller)


def resolve_youtube_junit_conflict() -> None:
    """Accept only the verified dev.9 switch to the same JUnit catalog dependency."""
    path = "extensions/youtube/build.gradle.kts"
    if path not in unresolved_paths():
        return
    blobs = tuple(output_of("git", "rev-parse", f":{stage}:{path}") for stage in (1, 2, 3))
    if blobs != (
        "dd3e9be7c0e4daf6445c595c6db854c45abb38ab",
        "74a7e52d1138e3fbc43b152f80811f59ac2718be",
        "26b9505eb5571ffcaff0551d44e2292a8a2291e6",
    ):
        return  # Any other edits still require manual review.
    run("git", "checkout", "--theirs", "--", path)
    run("git", "add", "--", path)


VOT_BOTTOM_SHEET_PATH = (
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/patches/"
    "voiceovertranslation/VOTBottomSheet.java"
)
DEV1498_VOT_SHEET_CONFLICT_BLOBS = (
    "343b5d24071358d62120ec679ca95c38bebdc4d0",
    "95a3652b7060d4a1103eaa592da044c53e2d71ad",
    "2c208095800b07b2bce4a5036a3fe536229d68d0",
)


def merge_dev1498_vot_sheet(ours: str, theirs: str) -> str:
    """Keep the new shared title API and the fork's fine volume controls."""
    start = "    private static LinearLayout makeSliderRow("
    end = "    private static int secondaryColor("
    if ours.count(start) != 1 or ours.count(end) != 1 or theirs.count(end) != 1:
        raise SyncError("Unexpected dev.8 VOT slider helpers")
    slider = ours[ours.index(start):ours.index(end)]
    if "makeValueStepButton" not in slider or "setting.get() - 1" not in slider:
        raise SyncError("Missing Dual fine volume controls")
    if theirs.count("SheetBottomDialog.createSliderRow(context,") != 3:
        raise SyncError("Unexpected dev.8 shared slider calls")
    result = theirs.replace("SheetBottomDialog.createSliderRow(context,", "makeSliderRow(context,")
    for declaration, anchor in (
        ("android.widget.SeekBar", "android.widget.ScrollView"),
        ("java.util.function.IntConsumer", "java.util.List"),
        ("app.morphe.extension.shared.settings.IntegerSetting", "app.morphe.extension.shared.Utils"),
        ("app.morphe.extension.shared.settings.preference.SeekBarPreference", "app.morphe.extension.shared.settings.preference.CustomDialogListPreference"),
        ("app.morphe.extension.shared.settings.preference.SeekBarPreference.SeekBarConfig", "app.morphe.extension.shared.settings.preference.SeekBarPreference"),
    ):
        line = f"import {declaration};\n"
        if line not in result:
            result = result.replace(f"import {anchor};\n", f"import {anchor};\n" + line, 1)
    return result.replace(end, slider + end, 1)


def resolve_dev1498_vot_sheet_conflict() -> None:
    path = VOT_BOTTOM_SHEET_PATH
    if path not in unresolved_paths():
        return
    blobs = tuple(output_of("git", "rev-parse", f":{stage}:{path}") for stage in (1, 2, 3))
    if blobs != DEV1498_VOT_SHEET_CONFLICT_BLOBS:
        return  # Unknown source must still stop publication.
    ours = run("git", "show", f":2:{path}", capture=True).stdout
    theirs = run("git", "show", f":3:{path}", capture=True).stdout
    result = merge_dev1498_vot_sheet(ours, theirs)
    (ROOT / path).write_text(result, encoding="utf-8", newline="")
    run("git", "add", "--", path)


_YOUTUBE_EXTENSION = "extensions/youtube/src/main/java/app/morphe/extension/youtube"
_VOT_PATCH_DIR = "patches/src/main/kotlin/app/morphe/patches/youtube/video/voiceovertranslation"
DEV26013_PLAYER_CONFLICTS = {
    VOT_BOTTOM_SHEET_PATH: (
        "961ffaa36c075f630587cffebf6b3c50291f96c9",
        "d3356c173cfda3aed0df46809595d2f66627f143",
        "a2309e0f3714cb1f3aa9150ba011b664814d8da9",
    ),
    f"{_YOUTUBE_EXTENSION}/videoplayer/PlayerOverlayButton.java": (
        "5bdc04dfe7ab9ecf728232f2e6a079d08aa08a50",
        "e7150fe05007cf5d8960c4d8930d798a2b7fab23",
        "4f7e4b54655d7360f1e96ec12379d49ccd411069",
    ),
    f"{_YOUTUBE_EXTENSION}/videoplayer/VoiceOverTranslationButton.java": (
        "2b9bfe8177984e29eaaa36a9150c1443a2c3bce5",
        "84e70a4e628bac0e6e04525063c193d39b1fd914",
        "3a581a389d1d84410713b1588ac78084c701d0f6",
    ),
    f"{_VOT_PATCH_DIR}/VoiceOverTranslationPatch.kt": (
        "64637ec75d37b8b08d0525799e5e994b0a027a97",
        "b73c02b94c0fb1bdaa6cb249b7f4d17dc164372a",
        "a97f9310a245c0a711026c10f62e0dcdb59dd55e",
    ),
}
_PLAYER_BUTTON_PATH = f"{_YOUTUBE_EXTENSION}/videoplayer/PlayerButton.java"
_YANDEX_SHEET_PATH = (
    f"{_YOUTUBE_EXTENSION}/patches/voiceovertranslation/yandex/YandexVotBottomSheet.java"
)
DEV26013_PLAYER_CLEAN_BLOBS = {
    "extensions/shared/library/src/main/java/app/morphe/extension/shared/ui/SheetBottomDialog.java":
        "1e273eb6f3389fef4c2773dec49eff78472a73f7",
    _YANDEX_SHEET_PATH: "cea7dff5b0041f74d4d490522c0248133f1055ae",
    f"{_YOUTUBE_EXTENSION}/settings/preference/PlayerButtonsLayoutPreference.java":
        "942065456cd09b9a74af5b3f78a1366185161bcb",
    _PLAYER_BUTTON_PATH: "d7544bf92767e79cbc70b3f6c05104540d16c792",
    f"{_YOUTUBE_EXTENSION}/videoplayer/YandexVoiceOverTranslationButton.java":
        "6cb750603da77f3bed9b9d8af3daec0cdc6d57fe",
    f"{_VOT_PATCH_DIR}/YandexVoiceOverTranslationPatch.kt":
        "64961e0f51cd03f7ee98df0176a44a66a3ac22b6",
    "patches/src/main/resources/yandexvoiceovertranslationbutton/host/layout/"
    "youtube_controls_bottom_ui_container.xml": "49cc49fffa2ca7c7ce6138e1bce9139062569448",
}


STABLE260_PLAYER_CONFLICTS = {
    **DEV26013_PLAYER_CONFLICTS,
    VOT_BOTTOM_SHEET_PATH: (
        "24b2ceb594a10751e2d167ffe7e78cf532d8ddb8",
        "8e6f89cbeb8c21511e6b164a8bb85f88da1e694d",
        "a2309e0f3714cb1f3aa9150ba011b664814d8da9",
    ),
    f"{_YOUTUBE_EXTENSION}/videoplayer/PlayerOverlayButton.java": (
        "2a233404334ce9bf380951f64a77b6e3e5b5e27a",
        "bfaa34a3f80f10e2f4ccc3746449e1207b35534d",
        "4f7e4b54655d7360f1e96ec12379d49ccd411069",
    ),
}
STABLE260_PLAYER_CLEAN_BLOBS = {
    **DEV26013_PLAYER_CLEAN_BLOBS,
    _YANDEX_SHEET_PATH: "cadf25e58138409ed61f9884091f10931ce5dd8b",
    _PLAYER_BUTTON_PATH: "1b922d97bd0daf5ded8c278cb22cf6d490cd19d7",
}


def resolve_dev26013_player_layout() -> None:
    """Move both VoT buttons to Morphe's unified thin/bold layout after the reviewed merge."""
    if not DEV26013_PLAYER_CONFLICTS.keys() <= set(unresolved_paths()):
        return

    indexed = {}
    paths = (*DEV26013_PLAYER_CONFLICTS, *DEV26013_PLAYER_CLEAN_BLOBS)
    for entry in output_of("git", "ls-files", "--stage", "--", *paths).splitlines():
        details, path = entry.split("\t", 1)
        _, blob, stage = details.split()
        indexed.setdefault(path, {})[int(stage)] = blob

    for conflicts, clean_blobs in (
        (DEV26013_PLAYER_CONFLICTS, DEV26013_PLAYER_CLEAN_BLOBS),
        (STABLE260_PLAYER_CONFLICTS, STABLE260_PLAYER_CLEAN_BLOBS),
    ):
        expected = {path: dict(enumerate(blobs, start=1)) for path, blobs in conflicts.items()}
        expected.update({path: {0: blob} for path, blob in clean_blobs.items()})
        if indexed != expected:
            continue

        # Start with Morphe's unified overlay and reapply the Dual controls.
        for path in conflicts:
            restore_path_from("MERGE_HEAD", path)
        patch = ".github/scripts/migrations/dev26013-player-buttons.patch"
        if conflicts is STABLE260_PLAYER_CONFLICTS:
            # Stable still has the old slide duration and already checks icon
            # availability for every button. Keep its SponsorBlock layout too.
            use_yandex_shared_slide_duration(_YANDEX_SHEET_PATH)
            run("git", "apply", "--index", f"--exclude={_PLAYER_BUTTON_PATH}", patch)
            run("git", "apply", "--index", ".github/scripts/migrations/stable260-player-button.patch")
        else:
            run("git", "apply", "--index", patch)
        return


STABLE260_SHARED_PLAYER_BUTTON_BLOBS = (
    "d7544bf92767e79cbc70b3f6c05104540d16c792",
    "2bd9c8c0cb3777281a7d4bde799b87933adfc745",
    "d939b17276f0361ec0825b37a7c94a49ffaff7c4",
)


def resolve_stable260_shared_player_button() -> None:
    if _PLAYER_BUTTON_PATH not in unresolved_paths():
        return
    blobs = tuple(output_of("git", "rev-parse", f":{stage}:{_PLAYER_BUTTON_PATH}")
                  for stage in (1, 2, 3))
    if blobs == STABLE260_SHARED_PLAYER_BUTTON_BLOBS:
        # Both sides register the Yandex button. Stable checks availability
        # of its selected icon using the same API as every other button.
        restore_path_from("MERGE_HEAD", _PLAYER_BUTTON_PATH)


STABLE200_TEST_DEPENDENCY_BLOBS = (
    "7a2fff6a111f9da115c1687986b3f5fa64888287",
    "d61a7a1901f678649db40ed60f44d8cc99fca653",
    "1c48977a87c29654a927b6c39d305f56f15c94d8",
)

DEV210_TEST_DEPENDENCY_BLOBS = (
    "1c48977a87c29654a927b6c39d305f56f15c94d8",
    "f97f0743e252ec236d101459fa03bd04558e3b22",
    "aa572e43fe407c0745bc3f1939056706ad991b8d",
)

DEV2601_TEST_DEPENDENCY_BLOBS = (
    "eef5a886ce7b383fd167340478af5bf4d21908f1",
    "82256ad90088d9b73669afa265fb070177bb76b7",
    "0874f65a1dd00d678e62a178328f581b5dcc4e30",
)

# One-time stable -> dev transition when dev.1 has already received the hotfix
# and stable first removes the old inline fixture and translations.
DEV2601_ISOLATION_UPSTREAM = "1b99d6f44490bb3e2cf54c075aece54d6bc5f665"
DEV2601_ISOLATION_CONFLICTS = {
    "extensions/youtube/build.gradle.kts": (
        ("82256ad90088d9b73669afa265fb070177bb76b7",
         "6c846190675b5519e1f9395a6c8ba8d78ed12ef2",
         "eef5a886ce7b383fd167340478af5bf4d21908f1"),
        "tools/dual-vot-player-tests/build.gradle.kts",
    ),
    "patches/src/main/resources/addresources/values/youtube/strings.xml": (
        ("857242e07c10ba1468911620986f374da68a4f46",
         "cdfc6ffadbd7811b0b6910c22e8e1d229fc248de",
         "fbdd8b4388639bdd5e2b941046e03698a349f376"),
        "patches/src/main/resources/addresources/values/dualvot-youtube/strings.xml",
    ),
    "patches/src/main/resources/addresources/values-ru-rRU/youtube/strings.xml": (
        ("839971675a6529140184ce0895a2998063af9f8f",
         "151c39a81aa4a1c9e34bd05e52f6c3e2bc0bdf01",
         "d0b8576e7228c0881591ebda981f91f5af150318"),
        "patches/src/main/resources/addresources/values-ru-rRU/dualvot-youtube/strings.xml",
    ),
}


def resolve_dev2601_isolation_transition() -> None:
    for path in unresolved_paths():
        if path not in DEV2601_ISOLATION_CONFLICTS:
            continue
        expected, relocated = DEV2601_ISOLATION_CONFLICTS[path]
        blobs = tuple(output_of("git", "rev-parse", f":{stage}:{path}") for stage in (1, 2, 3))
        if blobs != expected:
            continue
        if run("git", "merge-base", "--is-ancestor", DEV2601_ISOLATION_UPSTREAM, "HEAD",
               check=False).returncode:
            continue
        if run("git", "cat-file", "-e", f"MERGE_HEAD:{relocated}", check=False).returncode:
            continue
        restore_path_from(DEV2601_ISOLATION_UPSTREAM, path)


def merge_dev2601_test_dependencies(source: str) -> str:
    # Morphe moved its libraries to providedByOtherExtensions. Keep only the
    # two Dual VoT lines from the old declarations, leaving that move intact.
    return merge_reviewed_source_conflict(
        source,
        "b966db8a9bfc3af78fa226e2660326082e33bc612e2b26127e8476f45e1a9e04",
        lambda ours, theirs: "".join(ours.splitlines(keepends=True)[:2]),
    )


def merge_dev210_test_dependencies(source: str) -> str:
    """Use upstream's JSON alias while retaining the test-only legacy fixtures."""
    pattern = (
        r"(?m)^<<<<<<< [^\n]+\n"
        r'    testImplementation\("org.json:json:20240303"\)\n'
        r'(    // Legacy event fixtures only; never package Kotlin into the Java-only extension.\n'
        r'    testImplementation\("org.jetbrains.kotlin:kotlin-stdlib:2.4.0"\)\n)'
        r"=======\n"
        r'    testImplementation\(libs.json\)\n'
        r">>>>>>> [^\n]+\n"
    )
    merged, count = re.subn(pattern, lambda m: '    testImplementation(libs.json)\n' + m.group(1), source)
    if count != 1 or re.search(r"(?m)^(<<<<<<<|=======|>>>>>>>)(?: |$)", merged):
        raise SyncError("Unexpected dev 2.1.0 test dependency conflict")
    return merged


def merge_stable200_test_dependencies(source: str) -> str:
    """Keep legacy event fixtures and the upstream test library, both test-only."""
    pattern = (
        r"(?m)^<<<<<<< [^\n]+\n"
        r'    // Legacy event fixtures only; never package Kotlin into the Java-only extension.\n'
        r'    testImplementation\("org.jetbrains.kotlin:kotlin-stdlib:2.4.0"\)\n'
        r"=======\n"
        r'    testImplementation\(libs.morphe.extensions.library\)\n'
        r">>>>>>> [^\n]+\n"
    )
    replacement = (
        '    // Legacy event fixtures only; never package Kotlin into the Java-only extension.\n'
        '    testImplementation("org.jetbrains.kotlin:kotlin-stdlib:2.4.0")\n'
        '    testImplementation(libs.morphe.extensions.library)\n'
    )
    merged, count = re.subn(pattern, lambda _: replacement, source)
    if count != 1 or re.search(r"(?m)^(<<<<<<<|=======|>>>>>>>)(?: |$)", merged):
        raise SyncError("Unexpected stable 2.0.0 test dependency conflict")
    return merged


def resolve_stable200_test_dependencies() -> None:
    path = "extensions/youtube/build.gradle.kts"
    if path not in unresolved_paths():
        return
    blobs = tuple(output_of("git", "rev-parse", f":{stage}:{path}") for stage in (1, 2, 3))
    merge_known = {
        STABLE200_TEST_DEPENDENCY_BLOBS: merge_stable200_test_dependencies,
        DEV210_TEST_DEPENDENCY_BLOBS: merge_dev210_test_dependencies,
        DEV2601_TEST_DEPENDENCY_BLOBS: merge_dev2601_test_dependencies,
    }.get(blobs)
    if merge_known is None:
        return
    destination = ROOT / path
    merged = merge_known(destination.read_text(encoding="utf-8"))
    destination.write_text(merged, encoding="utf-8", newline="")
    run("git", "add", "--", path)


DEV247_PATCH_BUILD_PATH = "patches/build.gradle.kts"
STABLE260_PATCH_BUILD_CONFLICT_BLOBS = (
    "ae3456ab07bb55b228f7b1046574b229985f5539",
    "e980f3b731862f7c166b4880d12bb199f07733d3",
    "458d8914fe8ff1204f52cce826a67fd88378de01",
)


DEV2602_PATCH_BUILD_CONFLICT_BLOBS = (
    "3a61ce4f147e9b8e15e6712e1d8c69b48cd6ed3e",
    "c34afc58dd3ecc0eab4f72ae5213bf4bad817f2a",
    "b8ba6a31733398374fe1db8afd0ee839e70f9de3",
)

DEV247_PATCH_BUILD_CONFLICT_BLOBS = (
    "6f3a1f0796cbe31ec7ab16b0896cefc3dda68b76",
    "fa65ef58756947e3c11cfc35d63ae0e467f434e8",
    "f6d87276332afaf15b0cbaa56eba70d685d2648a",
)

STABLE240_PATCH_BUILD_CONFLICT_BLOBS = (
    "6f3a1f0796cbe31ec7ab16b0896cefc3dda68b76",
    "fa65ef58756947e3c11cfc35d63ae0e467f434e8",
    "552de44bef14f9de3003f6a5d16f64b8fd514b44",
)


def merge_dev247_patch_build(source: str) -> str:
    """Keep Dual bundle metadata and upstream's test-build name override."""
    metadata = r'(?:        (?:description|source|author|contact|website) = "[^\n]+"\n){5}'
    pattern = (
        r"(?m)^<<<<<<< [^\n]+\n"
        r'        name = "Dual VoT Patches"\n'
        rf"(?P<dual_metadata>{metadata})"
        r"=======\n"
        r"(?P<comment>        // Pull request builds pass -PpatchesName to tell test builds apart from releases\.\n)"
        r'        name = providers\.gradleProperty\("patchesName"\)\.getOrElse\("Morphe Patches"\)\n'
        rf"{metadata}"
        r">>>>>>> [^\n]+\n"
    )
    replacement = (
        r'\g<comment>        name = providers.gradleProperty("patchesName").getOrElse("Dual VoT Patches")'
        "\n"
        r"\g<dual_metadata>"
    )
    merged, count = re.subn(pattern, replacement, source)
    if count != 1 or re.search(r"(?m)^(<<<<<<<|=======|>>>>>>>)(?: |$)", merged):
        raise SyncError("Unexpected dev 2.4.0-dev.7 patch build conflict")
    return merged


def merge_dev2602_patch_build(source: str) -> str:
    """Keep the Dual identity and Morphe's compression imports."""
    return merge_reviewed_source_conflict(
        source,
        "0afb3913a990867d72094e4213c5b488281a578f9f604c86139c2dc523c06061",
        lambda ours, theirs: ours + theirs,
    )


def resolve_patch_build_conflict() -> None:
    path = DEV247_PATCH_BUILD_PATH
    if path not in unresolved_paths():
        return
    blobs = tuple(output_of("git", "rev-parse", f":{stage}:{path}") for stage in (1, 2, 3))
    merge_known = {
        DEV247_PATCH_BUILD_CONFLICT_BLOBS: merge_dev247_patch_build,
        STABLE240_PATCH_BUILD_CONFLICT_BLOBS: merge_dev247_patch_build,
        DEV2602_PATCH_BUILD_CONFLICT_BLOBS: merge_dev2602_patch_build,
        STABLE260_PATCH_BUILD_CONFLICT_BLOBS: merge_dev2602_patch_build,
    }.get(blobs)
    if merge_known is None:
        return
    destination = ROOT / path
    merged = merge_known(destination.read_text(encoding="utf-8"))
    destination.write_text(merged, encoding="utf-8", newline="")
    run("git", "add", "--", path)


DEV2412_PLAYER_OVERLAY_PATH = (
    "extensions/youtube/src/main/java/app/morphe/extension/youtube/videoplayer/PlayerOverlayButton.java"
)
DEV2412_PLAYER_OVERLAY_CONFLICT_BLOBS = (
    "0fa1d5592416aafff9b7aa3e18d390a66fede864",
    "a2cada29b75eb33a023b74e3aa0437b072fd86d1",
    "2a233404334ce9bf380951f64a77b6e3e5b5e27a",
)


def resolve_dev2412_player_overlay_conflict() -> None:
    path = DEV2412_PLAYER_OVERLAY_PATH
    if path not in unresolved_paths():
        return
    blobs = tuple(output_of("git", "rev-parse", f":{stage}:{path}") for stage in (1, 2, 3))
    if blobs != DEV2412_PLAYER_OVERLAY_CONFLICT_BLOBS:
        return
    destination = ROOT / path
    # Morphe accounts for native mute here. The rest of the Git merge
    # retains Dual's caller-provided overlay button and spacing APIs.
    merged = merge_reviewed_source_conflict(
        destination.read_text(encoding="utf-8"),
        "5f072950705a79f9d95a7200c70b4fdc89d8533713c780092257586d44d54e10",
        lambda ours, theirs: theirs,
    )
    destination.write_text(merged, encoding="utf-8", newline="")
    run("git", "add", "--", path)


def merge_ref(
    ref: str,
    project_preference: str,
    label: str,
    controller_preference: str | None = None,
) -> bool:
    """Merge ref without committing and resolve only explicitly owned files.

    Unknown source conflicts stop the automation. This is the central guard
    that prevents a build from silently dropping upstream or Dual VoT code.
    """

    before = output_of("git", "rev-parse", "HEAD")
    if run("git", "merge-base", "--is-ancestor", ref, "HEAD", check=False).returncode == 0:
        return False

    merge = run("git", "merge", "--no-commit", "--no-ff", ref, check=False)
    if merge.returncode not in (0, 1):
        raise SyncError(f"Could not start merge of {label}")

    preferred_ref = "HEAD" if project_preference == "ours" else "MERGE_HEAD"
    for path in PROJECT_OWNED_PATHS:
        restore_path_from(preferred_ref, path)

    if controller_preference is not None:
        controller_ref = "HEAD" if controller_preference == "ours" else "MERGE_HEAD"
        for path in CONTROLLER_PATHS:
            restore_path_from(controller_ref, path)

    # The upstream version is authoritative; the Dual suffix is added later.
    if "gradle.properties" in unresolved_paths():
        restore_path_from("MERGE_HEAD", "gradle.properties")

    for path in UPSTREAM_FILES_REMOVED_FROM_DERIVATIVE:
        run("git", "rm", "-rf", "--ignore-unmatch", "--", path)

    if controller_preference == "theirs":
        resolve_dev2601_isolation_transition()
        resolve_stable260_shared_player_button()
    resolve_dual_yandex_string_conflicts()
    resolve_dual_yandex_arrays_conflict()
    resolve_dev26013_player_layout()
    resolve_addon_compatibility_conflicts()
    resolve_streaming_data_request_conflict()
    resolve_dev148_settings_conflict()
    resolve_stable148_settings_conflict()
    resolve_dev2411_settings_conflict()
    resolve_dev2509_settings_conflict()
    resolve_youtube_junit_conflict()
    resolve_stable200_test_dependencies()
    resolve_dev1498_vot_sheet_conflict()
    resolve_patch_build_conflict()
    resolve_dev2412_player_overlay_conflict()

    remaining = unresolved_paths()
    if remaining:
        run("git", "merge", "--abort", check=False)
        raise SyncError(
            "Manual source merge required. Unresolved paths: "
            + ", ".join(remaining)
        )

    # A merge may contain only changes to project-owned generated files that
    # were restored above. Commit the merge even when its tree is unchanged so
    # the upstream tag becomes an ancestor and is not retried forever.
    run("git", "commit", "--no-edit")

    return output_of("git", "rev-parse", "HEAD") != before


def json_from_git(ref: str, path: str) -> dict:
    raw = output_of("git", "show", f"{ref}:{path}")
    try:
        value = json.loads(raw)
    except json.JSONDecodeError as error:
        raise SyncError(f"Invalid JSON in {ref}:{path}: {error}") from error
    if not isinstance(value, dict):
        raise SyncError(f"Expected an object in {ref}:{path}")
    return value


def bundle_version_from_git(ref: str) -> str:
    version = json_from_git(ref, "patches-bundle.json").get("version")
    if not isinstance(version, str) or not version.strip():
        raise SyncError(f"Missing version in {ref}:patches-bundle.json")
    return version.strip().removeprefix("v")


def upstream_base(version: str) -> str:
    return version.split("-dualvot.", 1)[0].removeprefix("v")


def dualvot_revision(version: str) -> tuple[int, ...]:
    match = re.search(
        r"-dualvot\.(\d+(?:\.\d+)*)(?:-|$)",
        version,
        flags=re.IGNORECASE,
    )
    if match is None:
        raise SyncError(f"Missing Dual VoT revision in version: {version!r}")
    return tuple(int(part) for part in match.group(1).split("."))


def format_dualvot_revision(revision: tuple[int, ...]) -> str:
    return ".".join(str(part) for part in revision)


def validate_version(version: str) -> None:
    if not re.fullmatch(r"\d+\.\d+\.\d+(?:-[0-9A-Za-z.-]+)?", version):
        raise SyncError(f"Unsafe or unsupported upstream version: {version!r}")


def validate_manager_local_datetime(value: object) -> None:
    if not isinstance(value, str):
        raise SyncError("patches-bundle.json created_at must be a string")
    try:
        parsed = datetime.fromisoformat(value)
    except ValueError as error:
        raise SyncError(
            f"Invalid patches-bundle.json created_at: {value!r}"
        ) from error
    if parsed.tzinfo is not None:
        raise SyncError(
            "patches-bundle.json created_at must be a timezone-free "
            "LocalDateTime for Morphe Manager"
        )


def set_gradle_version(version: str) -> None:
    path = ROOT / "gradle.properties"
    text = path.read_text(encoding="utf-8")
    updated, count = re.subn(
        r"(?m)^version\s*=\s*.*$",
        f"version = {version}",
        text,
        count=1,
    )
    if count != 1:
        raise SyncError("Could not update version in gradle.properties")
    path.write_text(updated, encoding="utf-8")


def extract_dual_sections(changelog: str) -> list[str]:
    headings = list(re.finditer(r"(?m)^## (.+)$", changelog))
    sections: list[str] = []
    for index, heading in enumerate(headings):
        title = heading.group(1)
        if "-dualvot." not in title.lower():
            continue
        end = headings[index + 1].start() if index + 1 < len(headings) else len(changelog)
        sections.append(changelog[heading.start() : end].strip())
    return sections


def update_changelog(
    version: str,
    upstream_version: str,
    previous_changelog: str,
    upstream_changelog: str,
    channel: str,
) -> None:
    date = datetime.now(timezone.utc).date().isoformat()
    channel_label = "stable" if channel == "stable" else "pre-release"
    new_section = f"""## {version} ({date})

### Automated Morphe update

* Update the {channel_label} base to [Morphe Patches {upstream_version}](
  https://github.com/MorpheApp/morphe-patches/releases/tag/v{upstream_version}).
* Preserve Google/other and Yandex voice-over translation, mutual exclusion,
  volume controls, and automatic reset when the video changes.
* Build and structural Dual VoT checks passed before publication.
""".strip()

    historical = [
        section
        for section in extract_dual_sections(previous_changelog)
        if not section.startswith(f"## {version} ")
    ]
    combined = "\n\n".join([new_section, *historical, upstream_changelog.strip()])
    (ROOT / "CHANGELOG.md").write_text(combined.rstrip() + "\n", encoding="utf-8")


def release_notes(version: str, upstream_version: str, channel: str) -> str:
    release_kind = "Stable" if channel == "stable" else "Pre-release"
    return f"""## Dual VoT Patches {version}

{release_kind} automated update based on Morphe Patches {upstream_version}.

### Included

- Google/other and Yandex voice-over translation in one patch bundle.
- Separate player controls with mutual exclusion.
- Dual VoT volume controls and automatic reset when the video changes.
- Requests for previously untranslated Yandex videos.

### Validation

- Android patch bundle compiled successfully.
- Both translation patches are present in generated metadata.
- Required Dual VoT integration sources and bundle manifest were verified.

This release was produced automatically. Runtime regressions that cannot be
detected by compilation should be reported in this repository.
""".strip()


def update_bundle_metadata(
    version: str,
    notes: str,
) -> None:
    created_at = datetime.now(timezone.utc).replace(tzinfo=None).isoformat(timespec="seconds")
    data = {
        "created_at": created_at,
        "description": notes,
        "download_url": (
            f"https://github.com/{PROJECT_REPOSITORY}/releases/download/"
            f"v{version}/patches-{version}.mpp"
        ),
        "signature_download_url": "",
        "version": version,
    }
    (ROOT / "patches-bundle.json").write_text(
        json.dumps(data, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )


def gradle_environment() -> dict[str, str]:
    env = os.environ.copy()
    token = env.get("GITHUB_TOKEN") or env.get("GH_TOKEN")
    if not token:
        raise SyncError("GITHUB_TOKEN is required to read Morphe GitHub Packages")
    env["GITHUB_TOKEN"] = token
    env.setdefault("GITHUB_ACTOR", os.environ.get("GITHUB_ACTOR", "github-actions[bot]"))
    return env


def build_and_generate(repository: str, branch: str) -> None:
    gradlew = "gradlew.bat" if os.name == "nt" else "./gradlew"
    run(sys.executable, ".github/scripts/test_sync_upstream.py")
    run(sys.executable, ".github/scripts/test_dual_vot_isolation.py")
    run(gradlew, "-p", "tools/dual-vot-player-tests", "test", "--no-daemon")
    run(
        gradlew,
        ":patches:buildAndroid",
        "generatePatchesList",
        "--no-daemon",
        env=gradle_environment(),
    )
    run(
        sys.executable,
        ".github/scripts/generate_patches_readme.py",
        repository,
        branch,
        "patches-list.json",
        "README.md",
    )


def parse_manifest(raw: str) -> dict[str, str]:
    unfolded = re.sub(r"\r?\n ", "", raw)
    values: dict[str, str] = {}
    for line in unfolded.splitlines():
        if ": " in line:
            key, value = line.split(": ", 1)
            values[key] = value
    return values


def validate_candidate(version: str) -> Path:
    for relative in REQUIRED_SOURCE_PATHS:
        if not (ROOT / relative).is_file():
            raise SyncError(f"Required Dual VoT source is missing: {relative}")

    patches_list = json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))
    if patches_list.get("version") != version:
        raise SyncError(
            f"patches-list.json has version {patches_list.get('version')!r}, "
            f"expected {version!r}"
        )
    names = {
        patch.get("name")
        for patch in patches_list.get("patches", [])
        if isinstance(patch, dict)
    }
    missing_names = [name for name in REQUIRED_PATCH_NAMES if name not in names]
    if missing_names:
        raise SyncError("Required patches missing from metadata: " + ", ".join(missing_names))

    artifact = ROOT / "patches" / "build" / "libs" / f"patches-{version}.mpp"
    if not artifact.is_file() or artifact.stat().st_size < 1_000_000:
        raise SyncError(f"Missing or truncated Android patch bundle: {artifact}")

    with zipfile.ZipFile(artifact) as archive:
        bad_entry = archive.testzip()
        if bad_entry is not None:
            raise SyncError(f"Corrupted patch bundle entry: {bad_entry}")
        expected_licenses = {
            "license/MORPHE_BRANDING.TXT",
            "license/MORPHE_LICENSE.TXT",
            "license/MORPHE_LICENSE_NOTICE.TXT",
        }
        missing_licenses = expected_licenses.difference(archive.namelist())
        if missing_licenses:
            raise SyncError("Patch bundle is missing licenses: " + ", ".join(sorted(missing_licenses)))
        try:
            manifest_raw = archive.read("META-INF/MANIFEST.MF").decode("utf-8")
        except KeyError as error:
            raise SyncError("Patch bundle has no META-INF/MANIFEST.MF") from error
        properties = (ROOT / "gradle.properties").read_text(encoding="utf-8")
        if re.search(r"(?m)^android\.builtInKotlin\s*=\s*false\s*$", properties):
            validate_java_only_player_events(archive.read("extensions/youtube.mpe"))
    manifest = parse_manifest(manifest_raw)
    if manifest.get("Version") != version:
        raise SyncError(
            f"Bundle manifest version {manifest.get('Version')!r}, expected {version!r}"
        )
    if manifest.get("Name") != "Dual VoT Patches":
        raise SyncError(f"Unexpected bundle name: {manifest.get('Name')!r}")

    metadata = json.loads((ROOT / "patches-bundle.json").read_text(encoding="utf-8"))
    if metadata.get("version") != version:
        raise SyncError("patches-bundle.json version mismatch")
    validate_manager_local_datetime(metadata.get("created_at"))

    return artifact


def validate_java_only_player_events(extension: bytes) -> None:
    """Reject the hard Kotlin types that crashed dev.7, allowing reflective names."""
    if extension.startswith(b"PK"):
        with zipfile.ZipFile(io.BytesIO(extension)) as archive:
            dex_files = [archive.read(name) for name in archive.namelist() if name.endswith(".dex")]
    else:
        dex_files = [extension]
    if not dex_files:
        raise SyncError("YouTube extension contains no DEX")
    forbidden = {b"Lkotlin/Unit;", b"Lkotlin/jvm/functions/Function1;"}
    for dex in dex_files:
        try:
            if not dex.startswith(b"dex\n") or len(dex) < 112:
                raise ValueError("Missing DEX header")
            string_count, strings_offset, type_count, types_offset = struct.unpack_from("<4I", dex, 56)
            for i in range(type_count):
                string_index, = struct.unpack_from("<I", dex, types_offset + 4 * i)
                if string_index >= string_count:
                    raise ValueError("Invalid DEX type string index")
                offset, = struct.unpack_from("<I", dex, strings_offset + 4 * string_index)
                # Skip the unsigned LEB128 UTF-16 length before the MUTF-8 string.
                for _ in range(5):
                    length_byte = dex[offset]
                    offset += 1
                    if not length_byte & 128:
                        break
                else:
                    raise ValueError("Invalid DEX string length")
                descriptor = dex[offset:dex.index(b"\0", offset)]
                if descriptor in forbidden:
                    raise SyncError("Java-only YouTube extension links missing Kotlin type: "
                                    + descriptor.decode("ascii"))
        except (IndexError, ValueError, struct.error) as error:
            raise SyncError("Cannot validate YouTube DEX type table") from error


def configure_git_identity() -> None:
    run("git", "config", "user.name", "dual-vot-updater[bot]")
    run(
        "git",
        "config",
        "user.email",
        "41898282+github-actions[bot]@users.noreply.github.com",
    )


def checkout_channel(branch: str) -> None:
    run("git", "fetch", "--no-tags", "origin", "main", "dev")
    run("git", "fetch", "--tags", "upstream", "main", "dev")
    run("git", "checkout", "-B", branch, f"origin/{branch}")


def ensure_upstream_remote() -> None:
    remotes = output_of("git", "remote").splitlines()
    if "upstream" in remotes:
        run("git", "remote", "set-url", "upstream", UPSTREAM_URL)
    else:
        run("git", "remote", "add", "upstream", UPSTREAM_URL)


def create_incremental_bundle(output_dir: Path, branch: str) -> Path:
    bundle = output_dir / "candidate.bundle"
    run(
        "git",
        "bundle",
        "create",
        str(bundle),
        "HEAD",
        f"^origin/{branch}",
    )
    run("git", "bundle", "verify", str(bundle))
    return bundle


def prepare(channel: str, output_dir: Path, repository: str) -> None:
    branch = "main" if channel == "stable" else "dev"
    upstream_branch = "main" if channel == "stable" else "dev"
    output_dir.mkdir(parents=True, exist_ok=True)

    configure_git_identity()
    ensure_upstream_remote()
    checkout_channel(branch)

    upstream_version = bundle_version_from_git(f"upstream/{upstream_branch}")
    validate_version(upstream_version)
    upstream_tag = f"refs/tags/v{upstream_version}"
    if run("git", "show-ref", "--verify", "--quiet", upstream_tag, check=False).returncode != 0:
        raise SyncError(f"Upstream release tag v{upstream_version} does not exist")

    local_version = bundle_version_from_git("HEAD")
    local_base = upstream_base(local_version)
    revision = dualvot_revision(local_version)
    previous_changelog = (ROOT / "CHANGELOG.md").read_text(encoding="utf-8")
    branch_changed = False

    if channel == "dev":
        stable_version = bundle_version_from_git("origin/main")
        revision = max(revision, dualvot_revision(stable_version))
        stable_base = upstream_base(stable_version)
        if upstream_version != stable_base and upstream_version == bundle_version_from_git("upstream/main"):
            # The two Morphe channels point to the same yet unpublished stable base.
            # Wait for the shared MPP instead of racing Stable with a duplicate tag.
            print(f"Dev shares unpublished Stable base {upstream_version}; deferring", flush=True)
            write_github_output("updated", "false")
            write_github_output("deferred", "true")
            return
        dev_matches_stable = upstream_version == stable_base
        branch_changed |= merge_ref(
            "origin/main",
            project_preference="theirs" if dev_matches_stable else "ours",
            label="the latest Dual VoT stable branch",
            controller_preference="theirs",
        )
        local_version = bundle_version_from_git("HEAD")
        local_base = upstream_base(local_version)
        revision = max(revision, dualvot_revision(local_version))

        if dev_matches_stable:
            if not branch_changed:
                write_github_output("updated", "false")
                return
            commit = output_of("git", "rev-parse", "HEAD")
            plan = ReleasePlan(
                channel=channel,
                branch=branch,
                upstream_version=upstream_version,
                version=stable_version,
                commit=commit,
                release=False,
                tag=None,
                artifact_name=None,
                artifact_sha256=None,
                release_title=None,
                release_notes=None,
            )
            create_incremental_bundle(output_dir, branch)
            (output_dir / "plan.json").write_text(
                json.dumps(asdict(plan), ensure_ascii=False, indent=2) + "\n",
                encoding="utf-8",
            )
            write_github_output("updated", "true")
            write_github_output("version", stable_version)
            return

    if upstream_version == local_base:
        if branch_changed:
            commit = output_of("git", "rev-parse", "HEAD")
            plan = ReleasePlan(
                channel=channel,
                branch=branch,
                upstream_version=upstream_version,
                version=local_version,
                commit=commit,
                release=False,
                tag=None,
                artifact_name=None,
                artifact_sha256=None,
                release_title=None,
                release_notes=None,
            )
            create_incremental_bundle(output_dir, branch)
            (output_dir / "plan.json").write_text(
                json.dumps(asdict(plan), ensure_ascii=False, indent=2) + "\n",
                encoding="utf-8",
            )
            write_github_output("updated", "true")
            write_github_output("version", local_version)
        else:
            write_github_output("updated", "false")
        return

    upstream_changelog = output_of("git", "show", f"{upstream_tag}:CHANGELOG.md")
    merge_ref(upstream_tag, project_preference="ours", label=f"Morphe {upstream_version}")
    migrate_yandex_oauth_dialogs()
    migrate_yandex_slide_dialog()
    migrate_potoken_reset()

    # The Dual VoT revision identifies our feature set, not the Morphe base.
    # Preserve it when only upstream Morphe changes, and keep stable/dev on the
    # same Dual VoT generation whenever they contain the same integration.
    version = (
        f"{upstream_version}-dualvot."
        f"{format_dualvot_revision(revision)}"
    )
    validate_version(version)
    set_gradle_version(version)
    notes = release_notes(version, upstream_version, channel)
    update_changelog(
        version,
        upstream_version,
        previous_changelog,
        upstream_changelog,
        channel,
    )
    update_bundle_metadata(version, notes)
    build_and_generate(repository, branch)

    # generatePatchesList is authoritative, but the release version must stay
    # exactly aligned across the bundle, list, JSON and tag.
    patches_list_path = ROOT / "patches-list.json"
    patches_list = json.loads(patches_list_path.read_text(encoding="utf-8"))
    patches_list["version"] = version
    patches_list_path.write_text(
        json.dumps(patches_list, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    run(
        sys.executable,
        ".github/scripts/generate_patches_readme.py",
        repository,
        branch,
        "patches-list.json",
        "README.md",
    )

    artifact = validate_candidate(version)
    run("git", "add", "-A")
    if not output_of("git", "status", "--porcelain"):
        raise SyncError("Upstream version changed but candidate has no Git changes")
    run(
        "git",
        "commit",
        "-m",
        f"chore: update {channel} base to Morphe {upstream_version}",
    )

    commit = output_of("git", "rev-parse", "HEAD")
    artifact_sha256 = hashlib.sha256(artifact.read_bytes()).hexdigest()
    copied_artifact = output_dir / artifact.name
    shutil.copy2(artifact, copied_artifact)

    plan = ReleasePlan(
        channel=channel,
        branch=branch,
        upstream_version=upstream_version,
        version=version,
        commit=commit,
        release=True,
        tag=f"v{version}",
        artifact_name=artifact.name,
        artifact_sha256=artifact_sha256,
        release_title=f"Dual VoT Patches {version}",
        release_notes=notes,
    )
    create_incremental_bundle(output_dir, branch)
    (output_dir / "plan.json").write_text(
        json.dumps(asdict(plan), ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    write_github_output("updated", "true")
    write_github_output("version", version)


def load_plan(input_dir: Path) -> ReleasePlan:
    try:
        raw = json.loads((input_dir / "plan.json").read_text(encoding="utf-8"))
        plan = ReleasePlan(**raw)
    except (OSError, ValueError, TypeError) as error:
        raise SyncError("Cannot read the prepared release plan") from error
    allowed = {"stable", "dev"}
    if not isinstance(plan.channel, str) or plan.channel not in allowed:
        raise SyncError("Invalid channel in release plan")
    expected_branch = "main" if plan.channel == "stable" else "dev"
    if plan.branch != expected_branch:
        raise SyncError("Release plan branch does not match channel")
    if not all(isinstance(value, str) for value in (plan.upstream_version, plan.version, plan.commit)):
        raise SyncError("Invalid version or commit type in release plan")
    validate_version(plan.upstream_version)
    validate_version(plan.version)
    if not re.fullmatch(r"[0-9a-f]{40}", plan.commit):
        raise SyncError("Invalid commit in release plan")
    if type(plan.release) is not bool:
        raise SyncError("Invalid release flag in release plan")
    if plan.release:
        if (upstream_base(plan.version) != plan.upstream_version
                or plan.tag != f"v{plan.version}"
                or plan.artifact_name != f"patches-{plan.version}.mpp"
                or not isinstance(plan.artifact_sha256, str)
                or not re.fullmatch(r"[0-9a-f]{64}", plan.artifact_sha256)):
            raise SyncError("Inconsistent version, tag, artifact name or digest in release plan")
    elif any(value is not None for value in (plan.tag, plan.artifact_name, plan.artifact_sha256,
                                              plan.release_title, plan.release_notes)):
        raise SyncError("Branch-only plan includes release data")
    if any(value is not None and not isinstance(value, str)
           for value in (plan.release_title, plan.release_notes)):
        raise SyncError("Invalid release title or notes in release plan")
    return plan


def cleanup_release(repository: str, tag: str) -> None:
    ref = f"refs/tags/{tag}"
    local_tag = output_of("git", "rev-parse", ref)
    remote = run("git", "ls-remote", "--refs", "origin", ref, check=False, capture=True)
    if remote.returncode != 0 or remote.stdout.strip() != f"{local_tag}\t{ref}":
        print(f"Could not confirm ownership of {ref}; leaving the release intact", flush=True)
        return
    deleted = run(
        "gh",
        "release",
        "delete",
        tag,
        "--repo",
        repository,
        "--yes",
        check=False,
    )
    if deleted.returncode == 0:
        run("git", "push", f"--force-with-lease={ref}:{local_tag}", "origin", f":{ref}", check=False)


def publish(input_dir: Path, repository: str) -> None:
    # The publish job runs in a fresh checkout. Configure an identity here as
    # well as in prepare because annotated release tags require a committer.
    configure_git_identity()
    plan = load_plan(input_dir)
    run("git", "fetch", "--no-tags", "origin", plan.branch)
    candidate_ref = "refs/remotes/automation/candidate"
    run(
        "git",
        "fetch",
        str(input_dir / "candidate.bundle"),
        f"HEAD:{candidate_ref}",
    )
    candidate = output_of("git", "rev-parse", candidate_ref)
    if candidate != plan.commit:
        raise SyncError("Candidate bundle commit does not match release plan")
    if (
        run(
            "git",
            "merge-base",
            "--is-ancestor",
            f"origin/{plan.branch}",
            candidate_ref,
            check=False,
        ).returncode
        != 0
    ):
        raise SyncError(
            f"Remote {plan.branch} changed incompatibly while the candidate was building"
        )

    if not plan.release:
        run("git", "push", "origin", f"{candidate_ref}:refs/heads/{plan.branch}")
        return

    if not plan.tag or not plan.artifact_name or not plan.artifact_sha256:
        raise SyncError("Incomplete release plan")
    artifact = input_dir / plan.artifact_name
    if not artifact.is_file():
        raise SyncError(f"Prepared artifact is missing: {plan.artifact_name}")
    digest = hashlib.sha256(artifact.read_bytes()).hexdigest()
    if digest != plan.artifact_sha256:
        raise SyncError("Prepared artifact SHA-256 mismatch")

    if run("gh", "release", "view", plan.tag, "--repo", repository, check=False).returncode == 0:
        raise SyncError(f"Release {plan.tag} already exists")
    if run("git", "ls-remote", "--exit-code", "--tags", "origin", plan.tag, check=False).returncode == 0:
        raise SyncError(f"Tag {plan.tag} already exists")

    run("git", "tag", "-a", plan.tag, candidate_ref, "-m", plan.release_title or plan.tag)
    run("git", "push", "origin", f"refs/tags/{plan.tag}")

    notes_file = input_dir / "release-notes.md"
    notes_file.write_text((plan.release_notes or "").rstrip() + "\n", encoding="utf-8")
    release_command = [
        "gh",
        "release",
        "create",
        plan.tag,
        str(artifact),
        "--repo",
        repository,
        "--verify-tag",
        "--title",
        plan.release_title or plan.tag,
        "--notes-file",
        str(notes_file),
    ]
    if plan.channel == "dev":
        release_command.append("--prerelease")
    else:
        release_command.append("--latest")

    # A failed API request can still have created the release. Preserve it for
    # reconciliation unless this invocation knows that the create succeeded.
    run(*release_command)
    try:
        run("git", "push", "origin", f"{candidate_ref}:refs/heads/{plan.branch}")
    except Exception:
        fetched = run("git", "fetch", "--no-tags", "origin", plan.branch, check=False)
        if fetched.returncode == 0:
            contains_candidate = run("git", "merge-base", "--is-ancestor", candidate_ref,
                                     f"origin/{plan.branch}", check=False)
            if contains_candidate.returncode == 0:
                # The ref was updated despite the failed transport response.
                return
            if contains_candidate.returncode == 1:
                cleanup_release(repository, plan.tag)
        raise


def preview(channel: str, output_dir: Path, repository: str) -> None:
    """Build the proposed controller and latest upstream tag without publishing."""
    controller = output_of("git", "rev-parse", "HEAD")
    configure_git_identity()
    ensure_upstream_remote()
    branch = "main" if channel == "stable" else "dev"
    checkout_channel(branch)
    version = bundle_version_from_git(f"upstream/{branch}")
    # Production publishes the Stable artifact when both channels use the
    # same Morphe tag. Preview that tree, not a direct Dev-to-tag merge.
    if channel == "dev" and version == bundle_version_from_git("upstream/main"):
        branch = "main"
        run("git", "checkout", "-B", branch, f"origin/{branch}")

    validate_version(version)
    tag = f"refs/tags/v{version}"
    if run("git", "show-ref", "--verify", "--quiet", tag, check=False).returncode:
        raise SyncError(f"Upstream release tag v{version} does not exist")
    merge_ref(controller, "theirs" if branch == "main" else "ours",
              "the proposed Dual VoT controller", controller_preference="theirs")
    merge_ref(tag, "ours", f"Morphe {version}")
    migrate_yandex_oauth_dialogs()
    migrate_yandex_slide_dialog()
    migrate_potoken_reset()

    revision = dualvot_revision(bundle_version_from_git("HEAD"))
    candidate_version = f"{version}-dualvot.{format_dualvot_revision(revision)}"
    validate_version(candidate_version)
    set_gradle_version(candidate_version)
    update_bundle_metadata(candidate_version, release_notes(candidate_version, version, channel))
    build_and_generate(repository, branch)
    artifact = validate_candidate(candidate_version)
    output_dir.mkdir(parents=True, exist_ok=True)
    shutil.copy2(artifact, output_dir / artifact.name)
    (output_dir / "SHA256SUMS").write_text(
        f"{hashlib.sha256(artifact.read_bytes()).hexdigest()}  {artifact.name}\n", encoding="utf-8"
    )


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser()
    subparsers = parser.add_subparsers(dest="command", required=True)

    prepare_parser = subparsers.add_parser("prepare")
    prepare_parser.add_argument("--channel", choices=("stable", "dev"), required=True)
    prepare_parser.add_argument("--output-dir", type=Path, required=True)
    prepare_parser.add_argument(
        "--repository",
        default=os.environ.get("GITHUB_REPOSITORY", PROJECT_REPOSITORY),
    )

    publish_parser = subparsers.add_parser("publish")
    publish_parser.add_argument("--input-dir", type=Path, required=True)
    publish_parser.add_argument(
        "--repository",
        default=os.environ.get("GITHUB_REPOSITORY", PROJECT_REPOSITORY),
    )

    preview_parser = subparsers.add_parser("preview")
    preview_parser.add_argument("--channel", choices=("stable", "dev"), required=True)
    preview_parser.add_argument("--output-dir", type=Path, required=True)
    preview_parser.add_argument("--repository", default=os.environ.get("GITHUB_REPOSITORY", PROJECT_REPOSITORY))

    return parser.parse_args()


def main() -> int:
    args = parse_args()
    try:
        if args.command == "prepare":
            prepare(args.channel, args.output_dir.resolve(), args.repository)
        elif args.command == "preview":
            preview(args.channel, args.output_dir.resolve(), args.repository)
        else:
            publish(args.input_dir.resolve(), args.repository)
    except SyncError as error:
        print(f"::error::{error}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
