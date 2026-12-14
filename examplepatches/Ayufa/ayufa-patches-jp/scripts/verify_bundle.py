#!/usr/bin/env python3
"""Verify a combined Ayufa Patches JP bundle (.mpp).

Checks that the single bundle really contains both patch sets:

- bundle structure: patch classes dex plus all three extension
  payloads (newx, shared, lurk) and the resource sets (addresources
  with the Japanese settings resources, lurk/strings/ja.json,
  compiled Hermes runtimes kick/chat.hbc, twitch/chat.hbc,
  twitch/delayed.hbc).
- MANIFEST metadata points at this project and carries a
  Patcher-Version.
- patch inventory: since v1.2.0 the bundle ships upstream's patches
  individually again (no umbrella patches). When a patches-list.json
  from the build is given, it must contain exactly the patches of the
  two source copies -- 51 for X (com.twitter.android) and 156 for
  Lurk (Twitch 67, Kick 44, Rumble 45).
  Since v1.2.1 the patch NAMES are upstream's English names, never
  translated: the Morphe patcher executes patches sorted by name, so
  translated names changed the execution order versus upstream and
  broke patches on device (see docs/UPSTREAM.md). Only descriptions
  and in-app UI strings are Japanese, so every listed description
  must contain Japanese text. Every listed name must also be present
  in classes.dex. When upstream adds/removes/renames a patch, update
  EXPECTED_PATCHES together with the source copies (see
  docs/UPSTREAM.md).

Writes a bundle-summary.json next to the bundle and exits non-zero
when any check fails.
"""

import argparse
import json
import re
import sys
import zipfile
from pathlib import Path

EXPECTED_EXTENSIONS = {
    "extensions/newx.mpe",
    "extensions/shared.mpe",
    "extensions/lurk.mpe",
}
JA_STRINGS_ENTRY = "addresources/values-ja-rJP/newx/strings.xml"
LURK_JA_STRINGS_ENTRY = "lurk/strings/ja.json"
EXPECTED_LURK_HERMES_ASSETS = {
    "kick/chat.hbc",
    "kick/chat.json",
    "twitch/chat.hbc",
    "twitch/chat.json",
    "twitch/delayed.hbc",
    "twitch/delayed.json",
}
# Named patches with no compatible packages that the bundle
# legitimately contains. Currently none: the only one, upstream's
# "Disable Sentry telemetry" (a dependency of the KakaoTalk
# "Disable Sentry" patch), left the bundle together with the
# KakaoTalk patch set in v1.9.0.
EXPECTED_UNIVERSAL_PATCHES: set[str] = set()
# The full listed patch inventory of the two source copies
# (sources/piko @ 340dd02, sources/twitch @ v1.5.0 base). Patch names
# are upstream's English names and are NEVER translated (the patcher
# sorts execution by name; see docs/UPSTREAM.md). The X list is kept
# in the exact order of upstream crimera/piko-newx v3.73.0's
# published patches-list.json.
EXPECTED_PATCHES = {
    "com.twitter.android": {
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
    },
    "com.kick.mobile": {
        "Background audio",
        "Black theme",
        "Block update prompts",
        "Chat filters",
        "Chat search",
        "Chat text size",
        "Chat timestamps",
        "Clean share links",
        "Clone app",
        "Default video quality",
        "Disable analytics",
        "Disable autoplay",
        "Disable low latency",
        "Don't save searches",
        "Fill screen",
        "Fix Back on Home",
        "Fix chat replay",
        "Guest chat",
        "Hide Clips",
        "Hide Home sections",
        "Hide KICKs tipping",
        "Hide chat highlights",
        "Hide mature content warning",
        "Hide rating prompt",
        "Hide subscription upsells",
        "Lurk icon",
        "Lurk in account menu",
        "Mute live ads",
        "Player gestures",
        "Refresh stream",
        "Remove tracking permissions",
        "Rename app",
        "Show deleted messages",
        "Show exact counts",
        "Show video stats",
        "Skip VOD ad sessions",
        "Skip interval",
        "Sleep timer",
        "Startup tab",
        "Stop host redirects",
        "System navigation bar",
        "Tabletop mode",
        "Third-party badges",
        "Third-party emotes",
    },
    "com.rumble.battles": {
        "Audio interruptions",
        "Background audio",
        "Black theme",
        "Block ads",
        "Block update prompts",
        "Chat filters",
        "Chat timestamps",
        "Clean share links",
        "Clone app",
        "Default playback speed",
        "Default video quality",
        "Disable analytics",
        "Disable autoplay",
        "Disable tracking SDKs",
        "Don't save searches",
        "Fill screen",
        "Guest chat",
        "Hide Create tab",
        "Hide Home sections",
        "Hide Join and Shop buttons",
        "Hide Premium upsells",
        "Hide Shorts",
        "Hide chat clutter",
        "Hide comments and related videos",
        "Hide cookie notice",
        "Hide premium-only videos",
        "Hide tipping and Rants",
        "Keep screen on while paused",
        "Local Premium features",
        "Lurk icon",
        "Player gestures",
        "Refresh stream",
        "Remember playback speed",
        "Remote control",
        "Remove tracking permissions",
        "Rename app",
        "Resume videos when signed out",
        "Show deleted messages",
        "Show exact counts",
        "Show video stats",
        "Skip interval",
        "Sleep timer",
        "Startup tab",
        "Tabletop mode",
        "Video info while paused",
    },
    "tv.twitch.android.app": {
        "Audio button in picture-in-picture",
        "Auto-claim Drops",
        "Auto-claim channel points",
        "Avoid stitched ads",
        "Background audio",
        "Black theme",
        "Block client ads",
        "Block display ads",
        "Block update prompts",
        "Chat appearance",
        "Chat filters",
        "Chat overlay",
        "Chat timestamps",
        "Clean share links",
        "Clone app",
        "Compact chat",
        "Compact stream info",
        "Default video quality",
        "Disable analytics",
        "Disable autoplay",
        "Disable low latency",
        "Don't save searches",
        "Download clips",
        "Emote and badge info",
        "Fill screen",
        "Fix notifications",
        "Fix startup hangs",
        "Fix web page errors",
        "Force ExoPlayer",
        "Force landscape",
        "Guest chat",
        "Hide Bits tipping",
        "Hide Clips",
        "Hide Home sections",
        "Hide chat header and input",
        "Hide chat highlights",
        "Hide content label",
        "Hide cookie notice",
        "Hide follow and notification buttons",
        "Hide mature content warning",
        "Hide player buttons",
        "Hide subscription upsells",
        "Highlight first-time chatters",
        "Hold backspace",
        "Hold for 2x speed",
        "Keep Drops banner",
        "Latency badge",
        "Lurk icon",
        "Mute live ads",
        "Navigation bar",
        "Player gestures",
        "Playlist proxy",
        "Refresh stream",
        "Remove tracking permissions",
        "Rename app",
        "Show deleted messages",
        "Show exact counts",
        "Show video stats",
        "Sleep timer",
        "Startup tab",
        "Tablet layout",
        "Tabletop mode",
        "Third-party badges",
        "Third-party emotes",
        "Use native player",
        "VOD chapters",
        "Watch without signing in",
    },
}
# Upstream crimera/piko-newx v3.73.0's published patches-list.json
# order for X (the generated list must keep this order).
EXPECTED_X_ORDER = [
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
EXPECTED_LISTED_COUNT = sum(
    len(names) for names in EXPECTED_PATCHES.values()
) + len(EXPECTED_UNIVERSAL_PATCHES)
# Code markers proving both patch sets survived in classes.dex,
# plus the settings key of a settings-gated opt-in NewX patch (Hide
# post dividers).
DEX_CODE_MARKERS = [
    b"app/crimera/patches/newx",
    b"io/github/jordanwoodson/patches/twitch",
    b"io/github/jordanwoodson/patches/kick",
    b"io/github/jordanwoodson/patches/rumble",
    b"newx.timeline.hide_post_dividers",
]
LURK_EXTENSION_MARKER = b"io/github/jordanwoodson/extension"
def fail(message: str, failures: list[str]) -> None:
    failures.append(message)
    print(f"FAIL: {message}")


def ok(message: str) -> None:
    print(f"ok: {message}")


def load_patches(patches_list_path: Path) -> list[dict]:
    """Return [{name, description, packages}] from a patches-list.json."""
    data = json.loads(patches_list_path.read_text(encoding="utf-8"))
    entries = data["patches"] if isinstance(data, dict) else data
    patches = []
    for entry in entries:
        if isinstance(entry, str):
            patches.append({"name": entry, "description": None, "packages": []})
        else:
            compat = entry.get("compatiblePackages") or []
            if isinstance(compat, dict):
                packages = sorted(compat.keys())
            else:
                packages = sorted(
                    item["packageName"] for item in compat if item.get("packageName")
                )
            patches.append(
                {
                    "name": str(entry["name"]),
                    "description": entry.get("description"),
                    "packages": packages,
                }
            )
    return patches


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("bundle", help="Path to the .mpp bundle")
    parser.add_argument("--version", default=None, help="Expected bundle version")
    parser.add_argument(
        "--patches-list",
        default=None,
        help="patches-list.json generated alongside the bundle",
    )
    parser.add_argument(
        "--summary",
        default=None,
        help="Where to write bundle-summary.json (default: next to the bundle)",
    )
    args = parser.parse_args()

    bundle_path = Path(args.bundle)
    failures: list[str] = []
    summary: dict = {"bundle": bundle_path.name}

    with zipfile.ZipFile(bundle_path) as archive:
        names = set(archive.namelist())

        for entry in sorted(EXPECTED_EXTENSIONS):
            if entry in names:
                ok(f"extension payload present: {entry}")
            else:
                fail(f"missing extension payload: {entry}", failures)
        summary["extensions"] = sorted(names & EXPECTED_EXTENSIONS)

        if "classes.dex" in names:
            ok("classes.dex present")
            dex = archive.read("classes.dex")
        else:
            fail("classes.dex missing", failures)
            dex = b""
        summary["dex_bytes"] = len(dex)

        lurk_ext = (
            archive.read("extensions/lurk.mpe")
            if "extensions/lurk.mpe" in names
            else b""
        )

        missing_hermes = sorted(EXPECTED_LURK_HERMES_ASSETS - names)
        if not missing_hermes:
            ok(f"Lurk compiled Hermes assets present: {len(EXPECTED_LURK_HERMES_ASSETS)} files")
        else:
            fail(f"Lurk Hermes assets missing: {missing_hermes}", failures)

        if LURK_JA_STRINGS_ENTRY in names:
            lurk_ja = json.loads(archive.read(LURK_JA_STRINGS_ENTRY).decode("utf-8"))
            lurk_screen_count = len(lurk_ja.get("screen", {}))
            lurk_settings_count = len(lurk_ja.get("settings", {}))
            lurk_total = lurk_screen_count + lurk_settings_count
            if lurk_ja.get("language") == "日本語" and lurk_total >= 600:
                ok(
                    f"Lurk Japanese strings present: {lurk_total} "
                    f"(screen {lurk_screen_count} + settings {lurk_settings_count})"
                )
            else:
                fail(
                    f"Lurk Japanese strings incomplete: language={lurk_ja.get('language')!r}, "
                    f"total={lurk_total}",
                    failures,
                )
            summary["lurk_ja_strings"] = lurk_total
        else:
            fail(f"Lurk Japanese strings missing: {LURK_JA_STRINGS_ENTRY}", failures)

        if JA_STRINGS_ENTRY in names:
            ja_xml = archive.read(JA_STRINGS_ENTRY).decode("utf-8")
            string_count = len(re.findall(r"<string\s+name=", ja_xml))
            if string_count >= 400:
                ok(f"Japanese settings resources present: {string_count} strings")
            else:
                fail(f"Japanese settings resources too small: {string_count} strings", failures)
            if not re.search(r"[\u3040-\u30ff]", ja_xml):
                fail("Japanese settings resources contain no kana", failures)
            summary["ja_overlay_strings"] = string_count
        else:
            fail(f"Japanese settings resources missing: {JA_STRINGS_ENTRY}", failures)

        # Unfold continuation lines of the JAR manifest format at the
        # byte level: lines wrap at 72 bytes, which can split a
        # multi-byte UTF-8 character (the Japanese bundle description)
        # across the wrap, so decoding first would fail.
        manifest = (
            archive.read("META-INF/MANIFEST.MF")
            .replace(b"\r\n ", b"")
            .replace(b"\n ", b"")
            .decode("utf-8")
        )
        fields = dict(
            line.split(": ", 1) for line in manifest.splitlines() if ": " in line
        )
        summary["manifest"] = fields
        if fields.get("Name") == "Ayufa Patches JP":
            ok("MANIFEST Name is Ayufa Patches JP")
        else:
            fail(f"MANIFEST Name is {fields.get('Name')!r}", failures)
        if args.version and fields.get("Version") != args.version:
            fail(
                f"MANIFEST Version is {fields.get('Version')!r}, "
                f"expected {args.version!r}",
                failures,
            )
        if fields.get("Patcher-Version"):
            ok(f"Patcher-Version: {fields['Patcher-Version']}")
        else:
            fail("MANIFEST has no Patcher-Version", failures)

    for marker in DEX_CODE_MARKERS:
        if marker in dex:
            ok(f"dex code marker present: {marker.decode()}")
        else:
            fail(f"dex code marker missing: {marker.decode()}", failures)
    if LURK_EXTENSION_MARKER in lurk_ext:
        ok("Lurk extension contains io/github/jordanwoodson/extension classes")
    else:
        fail("Lurk extension lacks io/github/jordanwoodson/extension classes", failures)

    listed: list[dict] = []
    if args.patches_list:
        listed = load_patches(Path(args.patches_list))
        if len(listed) == EXPECTED_LISTED_COUNT:
            ok(f"patches list contains exactly {len(listed)} patches")
        else:
            fail(
                f"patches list contains {len(listed)} patches, "
                f"expected exactly {EXPECTED_LISTED_COUNT} "
                f"(X {len(EXPECTED_PATCHES['com.twitter.android'])} + "
                f"Twitch {len(EXPECTED_PATCHES['tv.twitch.android.app'])} + "
                f"Kick {len(EXPECTED_PATCHES['com.kick.mobile'])} + "
                f"Rumble {len(EXPECTED_PATCHES['com.rumble.battles'])} + "
                f"universal {len(EXPECTED_UNIVERSAL_PATCHES)})",
                failures,
            )
        seen: set[tuple[str, str]] = set()
        for patch in listed:
            if not patch["packages"] and patch["name"] not in EXPECTED_UNIVERSAL_PATCHES:
                fail(
                    f"listed patch has no compatible packages and is not a "
                    f"known universal patch: {patch['name']!r}",
                    failures,
                )
            for package in patch["packages"]:
                seen.add((package, patch["name"]))
                expected_names = EXPECTED_PATCHES.get(package)
                if expected_names is None:
                    fail(f"listed patch targets unexpected app: {package}", failures)
                elif patch["name"] not in expected_names:
                    fail(
                        f"listed patch for {package} is {patch['name']!r}, "
                        f"expected one of the upstream English patch names",
                        failures,
                    )
            description = patch.get("description")
            if description is not None and not re.search(
                r"[\u3040-\u30ff\u4e00-\u9fff]", description
            ):
                fail(
                    f"listed patch {patch['name']!r} has a non-Japanese "
                    f"description: {description!r}",
                    failures,
                )
            if patch["name"].encode("utf-8") not in dex:
                fail(f"listed patch name missing from classes.dex: {patch['name']}", failures)
        expected_pairs = {
            (package, name)
            for package, names in EXPECTED_PATCHES.items()
            for name in names
        }
        if seen != expected_pairs:
            fail(
                f"listed (app, patch) pairs differ: missing "
                f"{sorted(expected_pairs - seen)}, unexpected {sorted(seen - expected_pairs)}",
                failures,
            )
        x_order = [
            patch["name"]
            for patch in listed
            if "com.twitter.android" in patch["packages"]
        ]
        if x_order == EXPECTED_X_ORDER:
            ok("X patches are listed in upstream's published order")
        else:
            fail(
                "X patches are not listed in upstream's published order: "
                f"{x_order}",
                failures,
            )
    else:
        for package, names in EXPECTED_PATCHES.items():
            for name in names:
                if name.encode("utf-8") in dex:
                    listed.append({"name": name, "packages": [package]})
                else:
                    fail(f"patch name missing from dex: {name}", failures)
        if listed:
            ok(f"all {len(listed)} patch names found in dex (no list given)")

    summary["listed_patches"] = listed
    summary["listed_patch_count"] = len(listed)
    summary["newx_patch_count"] = sum(
        1 for p in listed if "com.twitter.android" in p["packages"]
    )
    summary["twitch_patch_count"] = sum(
        1 for p in listed if "tv.twitch.android.app" in p["packages"]
    )
    summary["kick_patch_count"] = sum(
        1 for p in listed if "com.kick.mobile" in p["packages"]
    )
    summary["rumble_patch_count"] = sum(
        1 for p in listed if "com.rumble.battles" in p["packages"]
    )

    summary_path = (
        Path(args.summary)
        if args.summary
        else bundle_path.parent / "bundle-summary.json"
    )
    summary_path.write_text(
        json.dumps(summary, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )
    print(f"summary written: {summary_path}")
    print(
        f"patches: NewX (X) = {summary['newx_patch_count']}, "
        f"Twitch = {summary['twitch_patch_count']}, "
        f"Kick = {summary['kick_patch_count']}, "
        f"Rumble = {summary['rumble_patch_count']}"
    )

    if failures:
        print(f"\n{len(failures)} check(s) FAILED")
        return 1
    print("\nAll bundle checks passed")
    return 0


if __name__ == "__main__":
    sys.exit(main())
