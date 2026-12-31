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
R1_PREVIEW_TARGET = ("26.12.02.r1", 24, True, {"ARM64_V8A": 261202911})
DEFAULT_PREVIEW_SELECTIONS = {
    "Protected Chat Screenshot & Copy Freedom",
    "Pure-Java 1:1 & Group Voice/Video Call Recorder",
    "Adaptive Launcher Icon Studio",
    "PrismGlass AGSL Nav Dock, Chat & Context Menu",
    "Non-Root Fast Push Accelerator & Keep-Alive",
    "Zero-Telemetry, Background Trackers & QoS Blocker",
    "1-Tap Master Ghost Mode & Stealth Receipts",
    "1-Tap Media, Story Saver & Expired Media",
    "44.1kHz Studio Voice Notes, Speed & .m4a Saver",
    "5x2 Contacts Grid, Focus Reader & Profile MP3 Music",
    "Ad-Free Inbox, Timeline, Stories & ZVideo Blocker",
    "Anti-Recall Keeper & Recalled Message Vault",
    "Biometric Chat & App Lock",
    "Bottom Navigation Customizer & Minimal Top Bar",
    "CRM Contact Notes, Bookmarks, Reminders & Drafts",
    "Call, Send & Sticker Confirmation Guards",
    "Chat Attachment Audit and PDF Export",
    "Chat Ergonomics, Multi-Select & Pin Jump",
    "Chat File Keeper & Bulk Media Purge",
    "Clean Search, Private DNS & Block Update/Rating Nags",
    "Composer Translation and Checked Copy",
    "Confirm Calls in Floating Chats",
    "Conversation Notification Groups and Quiet Hours",
    "Conversation Tints and Bubble Contrast",
    "Custom & Per-Contact Notification Ringtones",
    "Custom Reactions, Thanos Delete & Disable Chat FX",
    "Custom Wallpaper, Typeface, Font Scale & Timestamps",
    "Draft Countdown and Text Attachments",
    "Dynamic Accent Colors, Bubble Text & Avatar Comet",
    "EXIF Scrubber, CCCD Mosaic & Local .kxv Vault",
    "External Link Opener, Partial Copy & Exact Time",
    "Floating Mini Chat Heads & Foldable Bounds Guard",
    "Glass Inbox Filter Chips, Tags & Work Labels",
    "Group Member Nicknames & Quick Header Rename",
    "Hidden Zalo Client Features Lab (Undo, HTTP/3, CameraX, PDF)",
    "Highlighted Chat Filter",
    "Inbox Privacy Declutter & Compact Layout",
    "Inline 8-Language Chat Translator & Smart Auto-Reply",
    "Local OA List and Timed Chat Mute",
    "Lossless Original Photos & Wall Picker",
    "Metered Network Photo Rules",
    "MicroG Dynamite Google Maps Location Bridge",
    "MicroG-RE Drive Backup, OAuth, Intervals & Media Age",
    "My Cloud PIN Lock, 10-Chat & Share Pinning",
    "Notification Burst Cooldown & History Log",
    "Notification Quick Mark-Read, Promo & Stranger Filter",
    "OLED Night Comfort Dimmer & 120Hz Refresh Lock",
    "Official Accounts & zStyle Blocker",
    "Offline Chat Image Text Search",
    "Offline HTML/TXT Chat History Exporter",
    "Offline VietQR Invoice, Bill Splitter & Entity Studio",
    "On-Device Image OCR, QR Scanner & Media Inspector",
    "Passcode Relock Grace Timer",
    "Per-Contact Call Auto-Record & Auto-Mute",
    "Pro Camera & 1080p Video Capture",
    "Punycode Anti-Phishing & Link Redirect Sandbox",
    "Read-Only Composer Lock, Custom TTL & E2EE",
    "Recents Shield, Message Blur & Lockscreen Redactor",
    "Rich Text Toolbar, Inline VN Calculator & Quick Replies",
    "Scheduled Message Queue & Birthday Auto-Sender",
    "Sculpted Glass Chat Controls",
    "Smart Media & Cache Auto-Purge",
    "Stealth Hidden Chat Search & Biometric Shield",
    "Stealth Story Viewer, Online Status & Peek",
    "Sticker/GIF Saver, Hidden Packs & Compact Tray",
    "Timeline, Stories, zCloud & UI Clutter Blocker",
    "Unfriend & Group Leave Protection",
    "VN Notification Keyword Rules & @All Mute",
    "Video Call Beauty, Rotation, Volume Boost & HUD",
    "Visible Profile Image Export",
    "Voice Note Mic Gain & Noise Gate DSP",
    "Zalo Core & Aurora Hub",
    "Custom Location Picker (Map, Search & Coordinates)",
    "Custom System Message Pill",
    "Per-Conversation Notifications & Inbox Typing",
    "Smartwatch Call Notice & Bluetooth Audio Guard",
}
PREVIEW_SELECTIONS = UI_SELECTIONS.keys() | {
    "Wristwatch Video Speaker Routing",
    "Google Photos Picker Redirect",
    "Personal Maps SDK Credential",
    "Side-by-side app clone",
    "Video Call Speaker Volume Fix",
    "Zalo custom app name",
    "True-Black OLED Static Theme",
} | DEFAULT_PREVIEW_SELECTIONS


def verify_preview_source(nodes, targets):
    """Compare named Kotlin selections against the allowlist, not the release snapshot."""
    observed = set()
    for symbol, (name, _, _, _) in nodes.items():
        if name is None:
            continue
        declared = targets.get(symbol)
        if declared in (["ZALO_AUDITED_RESOURCE_COMPATIBILITY"], ["ZALO_COMPATIBILITY"]):
            observed.add(name)
        else:
            raise ValueError(f"Preview source mismatch: unexpected compatibility declaration for {name}: {declared}")
    if observed != PREVIEW_SELECTIONS:
        raise ValueError(
            f"Preview source mismatch: missing={sorted(PREVIEW_SELECTIONS - observed)}, "
            f"unexpected={sorted(observed - PREVIEW_SELECTIONS)}"
        )
    verify_preview_dependencies(nodes, targets, observed)
    return observed


def verify_preview_dependencies(nodes, targets, observed=None):
    """Require a preview declaration throughout each allowed selection's dependency graph."""
    for name in sorted(observed or PREVIEW_SELECTIONS):
        roots = [symbol for symbol, node in nodes.items() if node[0] == name]
        if len(roots) != 1:
            raise ValueError(f"Missing or ambiguous preview declaration: {name}")
        pending = [roots]
        seen = set()
        while pending:
            trail = pending.pop()
            symbol = trail[-1]
            if symbol in seen:
                continue
            seen.add(symbol)
            if symbol not in nodes:
                raise ValueError(f"Unresolved preview dependency for {name}: {symbol}")
            if targets.get(symbol) not in (None, [], ["ZALO_AUDITED_RESOURCE_COMPATIBILITY"], ["ZALO_COMPATIBILITY"]):
                chain = " -> ".join(trail)
                raise ValueError(f"Non-preview dependency for {name}: {chain}")
            pending.extend([*trail, dependency] for dependency in nodes[symbol][1])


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
    expected_count = 83 + len(UI_SELECTIONS)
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
            if actual not in ([PREVIEW_TARGET], [PREVIEW_TARGET, R1_PREVIEW_TARGET]):
                raise ValueError(f"Invalid preview target: {name}")
            preview_names.add(name)
    # The checked-in release snapshot may predate the port; a fresh bundle must
    # advertise every statically audited opt-in patch on the exact new build.
    if require_preview and not PREVIEW_SELECTIONS <= preview_names:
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
