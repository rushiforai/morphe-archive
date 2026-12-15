# /// script
# requires-python = ">=3.10"
# ///
"""
Fails where a setting that looks private is not registered in PrivateSettings, or where one is
put on the screen without being hidden while the screen is being recorded.

Sync's Backup writes out every key in its settings files, and a backup is handed to whoever is
helping. A secret of ours kept there travels with it: the translation keys did, and a reader's
DeepL key was found in plain text in an ordinary backup. So every key of ours whose name says it
is a key, a password, a certificate, an address or a server is registered in PrivateSettings,
which keeps it in a file of our own and drops it from every backup.

This reads the extension's sources, finds every `sync_up_*` key whose name looks private, and
checks that each one is registered. A name that looks private and is not — a switch saying a
certificate is wanted, a row that is pressed — is listed below with the reason.

    uv run test/check_private_settings.py
"""

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SOURCES = ROOT / "extensions/syncforreddit/src/main/java/app/morphe/extension/syncforreddit"
REGISTRY = SOURCES / "settings/PrivateSettings.java"

# What a private setting tends to be called.
LOOKS_PRIVATE = re.compile(
    r"(key|password|passphrase|secret|token|salt|certificate|cert_pw\||cert\||"
    r"_instance|_own|address|endpoint|bucket|client_id|user_agent|redirect_uri|_user|"
    r"_chosen|rimgo_last|_pin|_certified)$"
)

# Looks private, is not. Each with why.
NOT_PRIVATE = {
    "sync_up_redirect_imgur_rimgo_instances": "the row the instances are listed on, never a value",
    "sync_up_translate_deepl_usage": "a row showing the allowance left, never a value",
    "sync_up_pin_start": "a switch saying whether a PIN is asked at start",
    "sync_up_redirect_imgur_proxy_certified": "a mark holding 1 or nothing, never an address",
    "sync_up_instagram_was_certified": "a switch, kept in sync_up_servers with the address",
    "sync_up_x_was_certified": "a switch, kept in sync_up_servers with the address",
    "sync_up_handoff_address": "an intent extra carrying the public Reddit address handed to "
                               "another device, never stored",
}

# A mirror's keys are its prefix plus a suffix, so they are composed rather than written whole.
MIRROR_PREFIXES = ["sync_up_instagram", "sync_up_x"]
MIRROR_SITE = SOURCES / "mirror/MirrorSite.java"


def keys_in_sources() -> set[str]:
    found: set[str] = set()
    for source in SOURCES.rglob("*.java"):
        if source == REGISTRY:
            continue
        for literal in re.findall(r'"(sync_up_[A-Za-z0-9_|]+)"', source.read_text()):
            found.add(literal)
    suffixes = re.findall(r'keyPrefix\(\) \+ "(_[a-z_]+)"', MIRROR_SITE.read_text())
    for prefix in MIRROR_PREFIXES:
        for suffix in suffixes:
            found.add(prefix + suffix)
    return found


def registered() -> list[str]:
    text = REGISTRY.read_text()
    block = text[text.index("static {"):text.index("private static volatile boolean swept")]
    keys = re.findall(r'"(sync_up_[A-Za-z0-9_|]+)"', block)
    sites = re.search(r'for \(String site : new String\[\]\{([^}]*)\}', block)
    parts = re.search(r'for \(String part : new String\[\]\{([^}]*)\}', block)
    if sites and parts:
        for site in re.findall(r'"([^"]+)"', sites.group(1)):
            for part in re.findall(r'"([^"]+)"', parts.group(1)):
                keys.append(site + part)
    return keys


def is_registered(key: str, registry: list[str]) -> bool:
    return any(key.startswith(r) if r.endswith("|") else key == r for r in registry)


# Reading a private value: the registry's own accessors and every class that keeps one.
READS_PRIVATE = re.compile(
    r"PrivateSettings\.text\(|RedirectSettings\.privately\(|ClientSettings\.text\("
    r"|S3Settings\.value\(|MirrorCredentials\.held\(|\bheld\(site|MirrorAddress\.instance\("
    r"|RimgoInstances\.(own|all|chosen)\(|TranslationSettings\.text\([^)]*_KEY"
)

# Putting words on the screen anywhere other than a settings row, which is hidden for itself.
SHOWS_TEXT = re.compile(r"\.setText\(|\bH4\(|\.setMessage\(|new EditText\(")

# Read a private value and show text, and neither is the value. Each with why.
SHOWS_NOTHING_PRIVATE = {
    "redirects/RedirectSettings.java": "keeps the values; shows nothing",
    "settings/PrivateSettings.java": "keeps the values; shows nothing",
    "api/ClientSettings.java": "keeps the values; shows nothing",
    "settings/S3Settings.java": "keeps the values; shows nothing",
    "mirror/MirrorAddress.java": "keeps the values; shows nothing",
}


def unhidden_screens() -> list[str]:
    """Files that read a private value and put text on the screen without OnScreen."""
    found = []
    for source in SOURCES.rglob("*.java"):
        relative = source.relative_to(SOURCES).as_posix()
        if relative.startswith("ui/feedback/record/") or relative in SHOWS_NOTHING_PRIVATE:
            continue
        text = source.read_text()
        if READS_PRIVATE.search(text) and SHOWS_TEXT.search(text) and "OnScreen." not in text:
            found.append(relative)
    return sorted(found)


# A dialog is a window of its own, which no activity's watching reaches.
OPENS_A_DIALOG = re.compile(r"new AlertDialog\.Builder\(|new (?:android\.app\.)?Dialog\(")
SHOWS_A_DIALOG_WATCHED = re.compile(r"OnScreen\.show\(|OnScreen\.shown\(")

# A message the system draws, which nothing can hide once shown: anything but fixed words is
# cleaned first.
MESSAGE = re.compile(r"(?:gb\.p\.d|Utils\.showToastShort)\(\s*(?!\"[^\"+]*\"\s*\)|[A-Z_]+\s*\)"
                     r"|app\.morphe\.extension\.syncforreddit\.ui\.feedback\.record\.OnScreen)")


def unwatched_dialogs() -> list[str]:
    """Files that open more dialogs than they show through OnScreen."""
    found = []
    for source in SOURCES.rglob("*.java"):
        relative = source.relative_to(SOURCES).as_posix()
        if relative == "ui/feedback/record/OnScreen.java":
            continue
        text = source.read_text()
        opened = len(OPENS_A_DIALOG.findall(text))
        watched = len(SHOWS_A_DIALOG_WATCHED.findall(text))
        if opened > watched:
            found.append(f"{relative} opens {opened} dialogs and shows {watched} through OnScreen")
    return sorted(found)


def uncleaned_messages() -> list[str]:
    found = []
    for source in SOURCES.rglob("*.java"):
        relative = source.relative_to(SOURCES).as_posix()
        if relative == "ui/feedback/record/OnScreen.java":
            continue
        for number, line in enumerate(source.read_text().splitlines(), 1):
            if MESSAGE.search(line):
                found.append(f"{relative}:{number}")
    return found


def main() -> int:
    registry = registered()
    missing = sorted(
        key for key in keys_in_sources()
        if LOOKS_PRIVATE.search(key) and key not in NOT_PRIVATE
        and not is_registered(key, registry)
    )
    stale = sorted(key for key in NOT_PRIVATE if key in registry)
    unhidden = unhidden_screens()
    for each in unhidden:
        print(f"NOT HIDDEN WHILE RECORDING: {each} reads a private value and puts text on the "
              "screen without OnScreen.text or OnScreen.refuseEditing")
    for each in unwatched_dialogs():
        print(f"DIALOG NOT WATCHED: {each}; show it with OnScreen.show or OnScreen.shown")
    for each in uncleaned_messages():
        print(f"MESSAGE NOT CLEANED: {each} shows words built from a value without "
              "OnScreen.said")
    if unhidden or unwatched_dialogs() or uncleaned_messages():
        return 1
    if missing or stale:
        for key in missing:
            print(f"NOT REGISTERED: {key} looks private and is not in PrivateSettings")
        for key in stale:
            print(f"CONTRADICTION: {key} is both registered and listed as not private")
        return 1
    print(f"ok: {len(registry)} private keys registered, nothing unregistered looks private")
    return 0


if __name__ == "__main__":
    sys.exit(main())
