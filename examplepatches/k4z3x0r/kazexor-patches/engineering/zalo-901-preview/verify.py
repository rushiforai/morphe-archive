# SPDX-License-Identifier: GPL-3.0-or-later
"""Check the actual Morphe catalog and archive in the regular release build."""
import hashlib
import json
from pathlib import Path
import zipfile


def verify_catalog(catalog):
    extra = {
        "Confirm Calls in Floating Chats",
        "Sculpted Glass Chat Controls",
        "Conversation Notification Groups and Quiet Hours",
        "Highlighted Chat Filter",
        "Draft Countdown and Text Attachments",
        "Chat Attachment Audit and PDF Export",
        "Local OA List and Timed Chat Mute",
        "Metered Network Photo Rules",
        "Composer Translation and Checked Copy",
        "Conversation Tints and Bubble Contrast",
        "Wristwatch Video Speaker Routing",
        "Visible Profile Image Export",
        "Offline Chat Image Text Search",
        "Personal Maps SDK Credential",
    }
    zalo = [p for p in catalog["patches"] if any(c["packageName"] == "com.zing.zalo" for c in p["compatiblePackages"])]
    names = {p["name"] for p in zalo}
    if len(zalo) != 79 or len(names) != 79 or not extra <= names:
        raise ValueError("Missing or duplicate Zalo research entries")
    opt_in = {"Wristwatch Video Speaker Routing", "Personal Maps SDK Credential", "True-Black OLED Static Theme",
              "Zalo custom app name", "Google Photos Picker Redirect", "Side-by-side app clone", "Video Call Speaker Volume Fix"}
    if {p["name"] for p in zalo if not p["default"]} != opt_in:
        raise ValueError("Unexpected Zalo defaults")
    for patch in zalo:
        package, = patch["compatiblePackages"]
        target, = package["targets"]
        if (target["version"], target["minSdk"], target["isExperimental"]) != ("26.12.01", 32, False):
            raise ValueError(patch["name"])


def main():
    catalog = Path("patches-list.json")
    verify_catalog(json.loads(catalog.read_bytes()))
    source, = [p for p in Path("patches/build/libs").glob("patches-*.mpp")
               if not p.name.endswith(("-sources.mpp", "-javadoc.mpp"))]
    with zipfile.ZipFile(source) as bundle:
        if bundle.testzip() or not {"classes.dex", "extensions/zalo.mpe"}.issubset(bundle.namelist()):
            raise ValueError("Missing Android DEX or Zalo extension")
        if b"ZaloResearchLabKt" not in bundle.read("classes.dex"):
            raise ValueError("Research declaration missing from DEX")
        extension = bundle.read("extensions/zalo.mpe")
        if not extension.startswith(b"dex\n") or not all(symbol in extension for symbol in (
            b"ChatCallWindow;", b"ChatGlassFinish;", b"SmartCallShield;", b"Blocklist only", b"Wave901;", b"ConversationTools;", b"Studio;", b"DeviceTools;",
            b"ArchiveTools;", b"ComposerTools;", b"Transparency;", b"LocalPolicy;",
        )):
            raise ValueError("Missing Lab code in Zalo extension")
    print("Verified 79 Zalo entries and embedded Lab in", source.name, hashlib.sha256(source.read_bytes()).hexdigest())


if __name__ == "__main__":
    main()
