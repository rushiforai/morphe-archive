# SPDX-License-Identifier: GPL-3.0-or-later
"""Check the actual Morphe catalog and archive in the regular release build."""
import hashlib
import json
from pathlib import Path
import zipfile

UI_SELECTIONS = {
    "Accessible Share Actions": b"AccessibleShareActionsPatchKt",
    "Compact Close-Friend Birthday Cards": b"CompactBirthdayCardsPatchKt",
    "Quiet Reaction Picker": b"QuietReactionPickerPatchKt",
    "Readable Chat Resume Button": b"ReadableChatResumePatchKt",
    "Readable Mention Jump Buttons": b"ReadableMentionJumpPatchKt",
    "Readable Photo Selection Count": b"ReadablePhotoSelectionCountPatchKt",
}

PREVIEW_TARGET = ("26.12.02", 29, True, {"ARM64_V8A": 261202903})
DEFAULT_PREVIEW_SELECTIONS = {
    "Confirm Calls in Floating Chats",
    "OLED Night Comfort Dimmer & 120Hz Refresh Lock",
    "Bottom Navigation Customizer & Minimal Top Bar",
    "Notification Burst Cooldown & History Log",
    "Recents Shield, Message Blur & Lockscreen Redactor",
}
PREVIEW_SELECTIONS = UI_SELECTIONS.keys() | {
    "Zalo custom app name",
    "True-Black OLED Static Theme",
} | DEFAULT_PREVIEW_SELECTIONS


def verify_preview_dependencies(nodes):
    """Reject unknown edges or legacy protection dependencies on the preview path."""
    for name in sorted(PREVIEW_SELECTIONS):
        roots = [symbol for symbol, node in nodes.items() if node[0] == name]
        if len(roots) != 1:
            raise ValueError(f"Missing or ambiguous preview declaration: {name}")
        pending = roots
        seen = set()
        while pending:
            symbol = pending.pop()
            if symbol in seen:
                continue
            seen.add(symbol)
            if symbol == "nativeSignaturePatch":
                raise ValueError(f"Legacy protection dependency on preview: {name}")
            if symbol not in nodes:
                raise ValueError(f"Unresolved preview dependency for {name}: {symbol}")
            pending.extend(nodes[symbol][1])


def verify_catalog(catalog, *, require_preview=False):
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
    expected_count = 79 + len(UI_SELECTIONS)
    if len(zalo) != expected_count or len(names) != expected_count or not (extra | UI_SELECTIONS.keys()) <= names:
        raise ValueError("Missing or duplicate Zalo research entries")
    opt_in = {"Wristwatch Video Speaker Routing", "Personal Maps SDK Credential", "True-Black OLED Static Theme",
              "Zalo custom app name", "Google Photos Picker Redirect", "Side-by-side app clone", "Video Call Speaker Volume Fix"}
    if {p["name"] for p in zalo if not p["default"]} != (opt_in | UI_SELECTIONS.keys()):
        raise ValueError("Unexpected Zalo defaults")
    preview_names = set()
    for patch in zalo:
        name = patch["name"]
        package, = patch["compatiblePackages"]
        targets = package["targets"]
        if not targets:
            raise ValueError(f"Missing stable Zalo target for {name}")
        stable, *preview = targets
        if (stable["version"], stable["minSdk"], stable["isExperimental"]) != ("26.12.01", 32, False):
            raise ValueError(f"Unexpected stable Zalo target for {name}")
        if preview:
            actual = [(t["version"], t["minSdk"], t["isExperimental"], t.get("versionCodes")) for t in preview]
            if name not in PREVIEW_SELECTIONS or actual != [PREVIEW_TARGET]:
                raise ValueError(f"Invalid preview target: {name}")
            if patch["default"] != (name in DEFAULT_PREVIEW_SELECTIONS):
                raise ValueError(f"Unexpected preview selection default: {name}")
            preview_names.add(name)
    # The checked-in release snapshot may predate the port; a fresh bundle must
    # advertise every statically audited opt-in patch on the exact new build.
    if require_preview and preview_names != PREVIEW_SELECTIONS:
        raise ValueError(f"Missing preview targets: {sorted(PREVIEW_SELECTIONS - preview_names)}")


def main():
    from catalog import OUT, generate
    if OUT.read_text(encoding='utf-8') != generate():
        raise ValueError('Stale Zalo diagnostics. Run engineering/zalo-901-preview/catalog.py')
    catalog = Path("patches-list.json")
    verify_catalog(json.loads(catalog.read_bytes()), require_preview=True)
    source, = [p for p in Path("patches/build/libs").glob("patches-*.mpp")
               if not p.name.endswith(("-sources.mpp", "-javadoc.mpp"))]
    with zipfile.ZipFile(source) as bundle:
        if bundle.testzip() or not {"classes.dex", "extensions/zalo.mpe"}.issubset(bundle.namelist()):
            raise ValueError("Missing Android DEX or Zalo extension")
        dex = bundle.read("classes.dex")
        if b"ZaloResearchLabKt" not in dex:
            raise ValueError("Research declaration missing from DEX")
        for name, symbol in UI_SELECTIONS.items():
            if symbol not in dex:
                raise ValueError(f"UI patch declaration missing from DEX: {name}")
        extension = bundle.read("extensions/zalo.mpe")
        if not extension.startswith(b"dex\n") or not all(symbol in extension for symbol in (
            b"ChatCallWindow;", b"ChatGlassFinish;", b"SmartCallShield;", b"Blocklist only", b"Wave901;", b"ConversationTools;", b"Studio;", b"DeviceTools;",
            b"ArchiveTools;", b"ComposerTools;", b"Transparency;", b"LocalPolicy;",
            b"ScheduledDrafts;", b"CacheReview;", b"PatchDiagnostics;",
            b"DraftShelf;", b"ChatCalendar;", b"GlassPresetCode;", b"RuntimeSample;",
        )):
            raise ValueError("Missing Lab code in Zalo extension")
    print(f"Verified {79 + len(UI_SELECTIONS)} Zalo entries and embedded Lab in",
          source.name, hashlib.sha256(source.read_bytes()).hexdigest())


if __name__ == "__main__":
    main()
