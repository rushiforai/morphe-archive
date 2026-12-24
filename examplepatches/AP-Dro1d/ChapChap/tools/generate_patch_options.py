#!/usr/bin/env python3
"""Generates the ChapChap Morphe patch set from the registry sources.

Design (Bettercord-style slim options):
  - Every FeatureRegistry toggle becomes its own selectable Morphe Patch (no redundant
    "Enabled" option: selecting the patch writes its default `true` to manifest meta-data,
    deselecting leaves the patch-managed key off).
  - Every FeatureRegistry choice becomes its own patch with one stringOption.
  - The 244 HiderRules label rules are grouped into one "Hide UI labels" patch with eight
    grouped boolean options (one per label family) instead of 244 single-rule options.
    Fine-grained per-label switches remain in the in-app hub.
  - A new opt-in "Quiet hours" patch configures the local reminder quiet window.
  - A small set of genuinely configurable patches expose extra patch-time options
    (Auto Spotlight filters/interval, scheduled sender cadence/content, fake score/streak
    values, translation/transcript languages, hidden names, COF IDs, device overrides,
    emoji/theme JSON, branding, Fake Traveler start position, auto-reply/auto-delete timing).

Patch execute writes chosen defaults to AndroidManifest meta-data
`fr.josselinonduty.snapchat.opt.<prefKey>`. Prefs.java applies them only when no explicit
saved user value exists; if a toggle patch is not selected, its managed key defaults to off.
It also emits PatchManagedPrefs.java for the 403 managed boolean registry keys.

Sources of truth:
  - extensions/snapchat/src/main/java/fr/josselinonduty/snapchat/ui/FeatureRegistry.java
  - extensions/snapchat/src/main/java/fr/josselinonduty/snapchat/filter/HiderRules.java
  - extensions/snapchat/src/main/java/fr/josselinonduty/snapchat/Prefs.java
"""
from __future__ import annotations

import argparse
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
EXT_JAVA = ROOT / "extensions/snapchat/src/main/java/fr/josselinonduty/snapchat"
FEATURE_REGISTRY = EXT_JAVA / "ui/FeatureRegistry.java"
HIDER_RULES = EXT_JAVA / "filter/HiderRules.java"
PREFS = EXT_JAVA / "Prefs.java"
OUT_PATCHES = ROOT / "patches/src/main/kotlin/fr/josselinonduty/snapchat/ChapChapFeaturePatches.kt"
OUT_MANAGED = EXT_JAVA / "PatchManagedPrefs.java"

# Existing structural patch names. These are never generated as feature patches.
STRUCTURAL_PATCH_NAMES = {
    "Allow screen recording", "Allow screenshots", "Allow text selection",
    "Bypass screenshot detection", "ChapChap Valdi host routing", "ChapChap branding",
    "Deleted messages", "Disable SSL pinning", "Disable ads", "Disable location",
    "Extra features", "Fake Snapscore hooks", "Fake Traveler", "Force refresh rate",
    "GMS support", "Hide app icon", "Hollowify ports", "Privacy controls", "Remove Games tab",
    "Remove Map tab", "Remove Spotlight tab", "Remove Stories tab", "Rename app label",
    "Show disclaimer", "SnapTweaks Menu", "SnapVault auto-save hooks",
    "Snapchat+ state spoof", "Spoof Snapchat signature", "Spoof install source",
    "Strip sensitive permissions", "Toast on launch",
}

# Hook-owner patch variable that must be applied for a feature patch's setting to have an
# implementation. Keys are the owner patch names above.
OWNER_VARS = {
    "SnapTweaks Menu": "snapTweaksCorePatch",
    "Deleted messages": "deletedMessagesPatch",
    "Hollowify ports": "hollowifyPortsPatch",
    "Disable ads": "disableAdsPatch",
    "Privacy controls": "privacyControlsPatch",
    "Extra features": "extraFeaturesPatch",
    "Fake Snapscore hooks": "fakeSnapScorePatch",
    "Snapchat+ state spoof": "plusSpoofPatch",
    "Fake Traveler": "fakeTravelerPatch",
    "SnapVault auto-save hooks": "mediaVaultPatch",
}
OWNER_CONSTANTS = {
    "Deleted messages": [
        "KEEP_DELETED_MSGS", "RESTORE_DELETED_MSGS", "MSG_DELETED_PREFIX", "RESTORE_FROM_DB",
    ],
    "Hollowify ports": [
        "PREVENT_FORCED_LOGOUT", "BYPASS_MSG_ACTIONS", "UNSAVEABLE_MESSAGES", "HIDE_STREAK_RESTORE",
        "DISABLE_SNAP_MODE_RESTRICTIONS", "REMOVE_GROUPS_LOCKED", "UNLIMITED_SNAP_VIEW",
    ],
    "Disable ads": ["DISABLE_ADS", "BLOCK_ANALYTICS", "CHAT_AD_REQUEST_BLOCK"],
    "Privacy controls": [
        "HIDE_READS", "HIDE_SAVE_EVENTS", "HIDE_TYPING", "HIDE_PRESENCE",
        "HIDE_TYPING_LEGACY", "HIDE_TYPING_VALDI", "HIDE_READS_CHAT", "HIDE_READS_MEDIA",
        "HIDE_UPD_READ", "HIDE_UPD_RELEASE", "HIDE_UPD_SAVE", "HIDE_UPD_UNSAVE",
        "HIDE_UPD_SCREENSHOT", "HIDE_UPD_SCREENREC", "HIDE_UPD_REPLAY",
        "HIDE_CAPTURE_SCREENSHOT", "HIDE_CAPTURE_RECORD", "HIDE_PRESENCE_ENTER", "HIDE_PRESENCE_EXIT",
        "SECURE_WINDOW",
    ],
    "Extra features": [
        "DISABLE_CUSTOM_TABS", "DISABLE_GMS_DIALOGS", "DISABLE_MEMORIES_FEED",
        "DEFAULT_VOLUME_CONTROLS", "HIDE_ACTIVE_MUSIC", "MEO_BYPASS", "DISABLE_REPLAY_FF",
        "INFINITE_STORY_BOOST", "BYPASS_VIDEO_LENGTH", "PREVENT_FORCED_KEYBOARD", "DISABLE_TELECOM",
        "PREVENT_SEND", "NO_FRIEND_SCORE_DELAY",
    ],
    "Fake Snapscore hooks": ["FAKE_SNAP_SCORE_ON", "FAKE_SNAPSTREAK_ON"],
    "Fake Traveler": ["SPOOFER_ENABLED", "TRAVEL_BOOT_RESUME"],
    "SnapVault auto-save hooks": [
        "AUTO_SAVE_MEDIA", "VAULT_SAVE_IMAGES", "VAULT_SAVE_VIDEOS", "VAULT_SAVE_AUDIO", "VAULT_TOASTS",
    ],
    "Snapchat+ state spoof": ["SNAP_PLUS_ENTITLEMENT", "PLUS_FEATURES", "SNAPCHAT_PLUS_SPOOF"],
}

# Bettercord-style risk tiers, encoded as a description prefix ("Safe: ...", "Client-only: ...",
# "Account risk: ...") that the PATCHES.md generator turns into the Risk column.
CLIENT_ONLY_KEYS = {
    "fake_snap_score_on", "fake_snapstreak_on", "snapchat_plus_spoof",
}
ACCOUNT_RISK_KEYS = {
    # Outgoing message / API action automation and message transforms.
    "unsaveable_messages", "send_override", "auto_reply", "auto_delete_sent", "auto_read",
    "auto_open_snaps", "emoji_strip_send", "emoji_shortcodes_send", "emoji_clean_invisible",
    "text_normalize_nfkc", "emoji_expand_shortcodes_send", "custom_emoji_on", "emoji_neutral_tone",
    "auto_schedule_enabled", "auto_spotlight_enabled",
    # Client state / gate spoofing.
    "disable_snap_mode_restrictions", "unlimited_snap_view", "remove_groups_locked",
    "hide_streak_restore", "prevent_forced_logout", "force_msg_saveable", "force_msg_reactable",
    "meo_passcode_bypass", "bypass_video_length", "device_spoofer", "cof_override",
    "snap_plus_entitlement", "plus_features", "spoofer_enabled",
    # Ghost receipts / presence / update dropping.
    "hide_reads", "hide_save_events", "hide_typing", "hide_presence", "hide_typing_legacy",
    "hide_typing_valdi", "hide_reads_chat", "hide_reads_media", "hide_upd_read", "hide_upd_release",
    "hide_upd_save", "hide_upd_unsave", "hide_upd_screenshot", "hide_upd_scrnrec", "hide_upd_replay",
    "hide_presence_enter", "hide_presence_exit",
}

# Short patch-level description overrides where the registry line is too terse or outdated.
DESC_OVERRIDES = {
    "auto_spotlight_enabled":
        "Background loop every 2-3 minutes: fetch the newest unseen trending video + caption, "
        "add it to Camera Roll as a real indexed video (width/height/duration), drive Snapchat's "
        "native Spotlight uploader with Share to Story forced off, then remove the temporary copy. "
        "Honours the topic/keyword filter options below and the in-app Auto Spotlight dialog.",
    "auto_schedule_enabled":
        "Send chat messages or Camera Snaps on a background cadence through Android alarms: "
        "interval (every 6/12/24 h) or daily at a fixed time, with recipient/message/count/engine "
        "defaults below. Live delivery needs Snapchat's native sender to be ready.",
    "auto_save_media":
        "Copy newly cached Snapchat photos, videos and audio into SnapVault (Pictures/Movies/"
        "SnapVault via MediaStore). Save photos/videos/audio and toasts remain separate switches.",
    "fake_snap_score_on":
        "Show a custom Snapscore value on your own profile and score pill. Display-only and local: "
        "the real server-side score is unchanged.",
    "fake_snapstreak_on":
        "Show a custom Snapstreak count on your own profile badge. Display-only and local.",
    "cof_override":
        "Force listed Snapchat config boolean IDs to true (prefix ! to force false) by rewriting "
        "config provider getters at return. Configure the IDs below or in the in-app editor.",
    "device_spoofer":
        "Rewrite android.os.Build fields plus app-side Android ID and installer-package reads "
        "in-process to a chosen device profile. Framework/native property readers are not hooked.",
    "spoofer_enabled":
        "Non-root mock GPS location spoofer with the Snap Map right-rail button (Teleport, Routes, "
        "Schedules, Instant reset) and optional start coordinates/accuracy below.",
    "custom_emoji_on":
        "Replace emoji characters in outgoing messages using a JSON map of emoji -> replacement "
        "text (the same map drives the in-app text emoji transform).",
    "custom_theme_on":
        "Use colours from a custom JSON theme object for the ChapChap panel (bg, card, cardAlt, "
        "text, dim, chip, accent).",
    "bc_inapp_branding":
        "Use your own hub title and subtitle in the ChapChap panel; leave the options blank for "
        "the default branding. The strings can also be edited in Extensions & Styling.",
    "hide_ui_labels":
        "Hide batches of Snapchat's built-in text labels at runtime. Each option toggles one label "
        "family (244 rules in total); per-label switches remain available in the in-app hub.",
}


def java_unescape(s: str) -> str:
    def repl(m):
        esc = m.group(1)
        if esc == "n":
            return "\n"
        if esc == "r":
            return "\r"
        if esc == "t":
            return "\t"
        if esc == '"':
            return '"'
        if esc == "\\":
            return "\\"
        if esc == "'":
            return "'"
        if esc.startswith("u"):
            return chr(int(esc[1:], 16))
        return esc
    return re.sub(r"\\(u[0-9a-fA-F]{4}|.)", repl, s)


def split_args(body: str) -> list[str]:
    args, cur, depth, in_str, esc = [], [], 0, False, False
    for ch in body:
        if in_str:
            cur.append(ch)
            if esc:
                esc = False
            elif ch == "\\":
                esc = True
            elif ch == '"':
                in_str = False
            continue
        if ch == '"':
            in_str = True
            cur.append(ch)
        elif ch in "([{":
            depth += 1
            cur.append(ch)
        elif ch in ")]}":
            depth -= 1
            cur.append(ch)
        elif ch == "," and depth == 0:
            args.append("".join(cur).strip())
            cur = []
        else:
            cur.append(ch)
    if cur:
        args.append("".join(cur).strip())
    return args


def find_calls(src: str, names: tuple[str, ...]):
    """Yield (name, raw_args) for top-level calls to names(...) in Java source."""
    pattern = re.compile(r"(?<![\w.])(?<!void )(" + "|".join(names) + r")\s*\(")
    pos = 0
    while True:
        m = pattern.search(src, pos)
        if not m:
            break
        start = m.end()
        depth, i, in_str, esc = 1, start, False, False
        while i < len(src) and depth:
            ch = src[i]
            if in_str:
                if esc:
                    esc = False
                elif ch == "\\":
                    esc = True
                elif ch == '"':
                    in_str = False
            else:
                if ch == '"':
                    in_str = True
                elif ch == "(":
                    depth += 1
                elif ch == ")":
                    depth -= 1
            i += 1
        yield m.group(1), src[start:i - 1]
        pos = i


def string_literal(expr: str) -> str:
    expr = expr.strip()
    if not (expr.startswith('"') and expr.endswith('"')):
        raise ValueError(f"Not a string literal: {expr!r}")
    return java_unescape(expr[1:-1])


def int_literal(expr: str) -> int:
    value = int(expr.strip().replace("_", ""), 0)
    return value - (1 << 32) if value >= (1 << 31) else value


def parse_prefs():
    src = PREFS.read_text(encoding="utf-8")
    return dict(re.findall(r'public static final String (\w+)\s*=\s*"([^"]*)";', src))


def resolve_key(expr: str, prefs: dict[str, str]) -> str:
    expr = expr.strip()
    if expr.startswith("Prefs."):
        name = expr.split(".", 1)[1]
        if name not in prefs:
            raise ValueError(f"Unknown Prefs constant: {expr}")
        return prefs[name]
    return string_literal(expr)


def parse_feature_registry():
    src = FEATURE_REGISTRY.read_text(encoding="utf-8")
    prefs = parse_prefs()
    cat_vars = dict(re.findall(r'String\s+([A-Z])\s*=\s*"([a-z]+)";', src))
    cat_titles = {}
    for kind, body in find_calls(src, ("cat",)):
        cargs = split_args(body)
        if len(cargs) >= 4:
            try:
                cat_titles[string_literal(cargs[0])] = (string_literal(cargs[2]), string_literal(cargs[3]))
            except ValueError:
                pass
    options = []
    counts = {"tog": 0, "choice": 0, "stealth": 0}
    for kind, body in find_calls(src, ("tog", "choice", "stealth")):
        counts[kind] += 1
        args = split_args(body)
        if kind == "stealth":
            continue
        if kind == "tog":
            if len(args) != 9:
                raise ValueError(f"tog call has {len(args)} args: {body[:160]}")
            _fid, _cat, _icon, title, desc, _tag, key_expr, default_expr, _flag = args
            cat_expr = _cat.strip()
            category = cat_vars.get(cat_expr) or string_literal(cat_expr)
            options.append({
                "prefKey": resolve_key(key_expr, prefs),
                "title": string_literal(title),
                "description": string_literal(desc),
                "isChoice": False,
                "boolDefault": default_expr.strip() == "true",
                "intDefault": 0,
                "choiceValues": [],
                "category": category,
            })
        else:
            if len(args) != 9:
                raise ValueError(f"choice call has {len(args)} args: {body[:160]}")
            _fid, _cat, _icon, title, desc, key_expr, default_expr, labels_expr, values_expr = args
            cat_expr = _cat.strip()
            category = cat_vars.get(cat_expr) or string_literal(cat_expr)
            labels = [java_unescape(m.group(1)) for m in re.finditer(r'"((?:[^"\\]|\\.)*)"', labels_expr)]
            values = [int_literal(tok) for tok in re.findall(r"-?0x[0-9a-fA-F]+|-?\d+", values_expr)]
            if len(labels) != len(values) or not labels:
                raise ValueError(f"choice labels/values mismatch: {labels} {values}")
            options.append({
                "prefKey": resolve_key(key_expr, prefs),
                "title": string_literal(title),
                "description": string_literal(desc),
                "isChoice": True,
                "boolDefault": False,
                "intDefault": int_literal(default_expr),
                "choiceValues": list(zip(labels, values)),
                "category": category,
            })
    return options, counts, cat_titles


def parse_hider_rules():
    src = HIDER_RULES.read_text(encoding="utf-8")
    rules = []
    for kind, body in find_calls(src, ("exact", "prefix")):
        args = split_args(body)
        if len(args) != 4:
            raise ValueError(f"{kind} call has {len(args)} args: {body[:160]}")
        rid = string_literal(args[0])
        label = string_literal(args[1])
        title = string_literal(args[2])
        quote = "\u201c" + label + "\u201d"
        desc = ("Hide " + quote + " labels") if kind == "prefix" else ("Hide " + quote)
        rules.append({
            "prefKey": "hide_ui_" + rid,
            "rid": rid,
            "title": title,
            "description": desc,
        })
    return rules


def kt_str(s: str) -> str:
    """Kotlin string literal, ASCII-safe (non-ASCII becomes \\uXXXX)."""
    out = []
    for ch in s:
        if ch == "\\":
            out.append("\\\\")
        elif ch == '"':
            out.append('\\"')
        elif ch == "$":
            out.append("\\$")
        elif ch == "\r":
            out.append("\\r")
        elif ch == "\n":
            out.append("\\n")
        elif ch == "\t":
            out.append("\\t")
        elif 0x20 <= ord(ch) < 0x7F:
            out.append(ch)
        elif ord(ch) <= 0xFFFF:
            out.append("\\u%04x" % ord(ch))
        else:
            cp = ord(ch) - 0x10000
            out.append("\\u%04x\\u%04x" % (0xD800 + (cp >> 10), 0xDC00 + (cp & 0x3FF)))
    return '"' + "".join(out) + '"'


def java_str(s: str) -> str:
    out = s.replace("\\", "\\\\").replace('"', '\\"').replace("\r", "\\r").replace("\n", "\\n").replace("\t", "\\t")
    return '"' + out + '"'


# ---------------------------------------------------------------------------------------------
# Extra patch-time options (only genuinely configurable patches; every key is read by the app).
# ---------------------------------------------------------------------------------------------

def b(key, title, desc, default=False):
    return {"kind": "boolean", "key": key, "title": title, "description": desc, "default": default}


def c(key, title, desc, default, values):
    return {"kind": "choice", "key": key, "title": title, "description": desc,
            "default": str(default), "values": [(str(a), str(v)) for a, v in values]}


def t(key, title, desc, default="", max_len=500):
    return {"kind": "text", "key": key, "title": title, "description": desc,
            "default": default, "max_len": max_len}


EXTRA_OPTIONS = {
    "auto_spotlight_enabled": [
        c("auto_spotlight_interval_min", "Upload interval",
          "How often the background loop posts a new trending Spotlight video. Also adjustable live from the Auto Spotlight dialog.",
          "2", [("Every 2 minutes", "2"), ("Every 3 minutes", "3")]),
        t("auto_spotlight_topics", "Topics filter",
          "Comma-separated topic keys to allow: comedy, gaming, sports, food, animals, travel, nature, music, dance, fitness, tech, art, cars, fashion, science, motivation, home, family, asmr, magic. Leave blank for any topic.",
          "", 400),
        t("auto_spotlight_include_keywords", "Required keywords",
          "Comma-separated extra keywords that also allow a trending item even when no selected topic matches. Leave blank for none.",
          "", 400),
        t("auto_spotlight_exclude_keywords", "Blocked keywords",
          "Comma-separated words that always skip a trending item. Leave blank for none.",
          "", 400),
        b("auto_spotlight_avoid_thirst_traps", "Bait / thirst-trap filter",
          "Skip captions that match thirst-trap, age-bait or follow-for-follow bait patterns.", True),
        b("bc_spotlight_audience_check", "Review manual Run now before Post",
          "On manual Run now, show the destination, Share-to-Story state and caption with a Cancel button before posting. Background runs are unaffected.", True),
    ],
    "auto_schedule_enabled": [
        c("auto_schedule_mode", "Schedule mode",
          "Interval repeats every N hours; Daily runs once a day at the chosen local time.",
          "interval", [("Interval (every N hours)", "interval"), ("Daily at a fixed time", "daily")]),
        c("auto_interval_hours", "Interval hours",
          "How often the sender runs while in Interval mode.", "12",
          [("Every 6 hours", "6"), ("Every 12 hours", "12"), ("Every 24 hours", "24")]),
        c("auto_schedule_minutes", "Daily run time",
          "Local time used in Daily mode (24-hour clock).", "480",
          [("00:00", "0"), ("06:00", "360"), ("08:00", "480"), ("09:00", "540"),
           ("12:00", "720"), ("18:00", "1080"), ("21:00", "1260")]),
        t("auto_recipients", "Recipient chat names",
          "Comma-separated chat titles from your chat list (friend, group or chat name). Leave blank to set recipients in the in-app Auto-Sender dialog.",
          "", 500),
        t("auto_message", "Message text",
          "Text sent to every recipient. Auto-sender numbering, uppercase, jitter and retry switches still apply.",
          "streak \U0001F525 keep it alive", 300),
        c("auto_repeat_count", "Repeat count",
          "How many passes over the recipient list each run.", "1",
          [("1", "1"), ("2", "2"), ("3", "3"), ("5", "5"), ("10", "10")]),
        c("auto_repeat_delay_sec", "Delay between repeats",
          "Pause between repeat passes.", "2",
          [("2 seconds", "2"), ("5 seconds", "5"), ("10 seconds", "10"), ("30 seconds", "30")]),
        c("auto_mode", "Send mode",
          "Chat message uses Snapchat's native text sender; Camera Snap sends a photo Snap instead.",
          "message", [("Chat message", "message"), ("Camera Snap (streak)", "photo")]),
        c("auto_photo_engine", "Camera Snap engine",
          "Only used in Camera Snap mode: in-app UI automation, off-screen virtual display or headless capture.",
          "ui", [("In-app UI automation", "ui"), ("Virtual display", "virtual"), ("Headless camera", "headless")]),
    ],
    "auto_reply": [
        t("auto_reply_text", "Reply text",
          "Message sent to incoming chats by Auto reply.", "Auto reply: I'll get back to you soon.", 300),
        c("auto_reply_cooldown", "Cooldown per chat",
          "Minimum time between automatic replies in the same chat.", "60",
          [("30 seconds", "30"), ("60 seconds", "60"), ("2 minutes", "120"), ("5 minutes", "300"), ("15 minutes", "900")]),
    ],
    "auto_delete_sent": [
        c("auto_delete_delay_sec", "Delete delay",
          "How long an outgoing message stays before Auto delete sent removes it.", "3",
          [("1 second", "1"), ("3 seconds", "3"), ("5 seconds", "5"), ("10 seconds", "10"), ("30 seconds", "30")]),
    ],
    "fake_snap_score_on": [
        t("fake_snap_score", "Snapscore value",
          "Digits shown on your own profile instead of the real score (capped at 9999999).", "9999999", 12),
    ],
    "fake_snapstreak_on": [
        t("fake_snapstreak", "Snapstreak count",
          "Digits shown for your own streak badge (capped at 9999).", "999", 8),
    ],
    "better_transcript": [
        c("transcript_language", "Transcript language",
          "BCP-47 language tag applied to the VoiceML ASR model/UI language before native transcription.",
          "en-US", [("English (US)", "en-US"), ("English (UK)", "en-GB"), ("T\u00fcrk\u00e7e", "tr-TR"),
                    ("Deutsch", "de-DE"), ("Espa\u00f1ol", "es-ES"), ("Fran\u00e7ais", "fr-FR"),
                    ("Italiano", "it-IT"), ("Portugu\u00eas (Brasil)", "pt-BR"), ("\u0420\u0443\u0441\u0441\u043a\u0438\u0439", "ru-RU"),
                    ("\u0627\u0644\u0639\u0631\u0628\u064a\u0629", "ar-SA"), ("\u0939\u093f\u0928\u094d\u0926\u0940", "hi-IN"),
                    ("\u65e5\u672c\u8a9e", "ja-JP"), ("\ud55c\uad6d\uc5b4", "ko-KR"), ("\u4e2d\u6587 (\u7b80\u4f53)", "zh-CN")]),
    ],
    "instant_translation": [
        c("translate_target", "Target language",
          "Kept CHAT text is translated into this language before the bubble renders (text is sent to translate.googleapis.com).",
          "en", [("English", "en"), ("T\u00fcrk\u00e7e", "tr"), ("Espa\u00f1ol", "es"), ("Fran\u00e7ais", "fr"),
                 ("Deutsch", "de"), ("Italiano", "it"), ("Portugu\u00eas", "pt"), ("\u0420\u0443\u0441\u0441\u043a\u0438\u0439", "ru"),
                 ("\u0627\u0644\u0639\u0631\u0628\u064a\u0629", "ar"), ("\u0939\u093f\u0928\u094d\u0926\u0940", "hi"), ("Bahasa Indonesia", "id"),
                 ("\u65e5\u672c\u8a9e", "ja"), ("\ud55c\uad6d\uc5b4", "ko"), ("\u4e2d\u6587 (\u7b80\u4f53)", "zh-CN")]),
    ],
    "hide_friend_feed": [
        t("hidden_chat_names", "Hidden chat names",
          "Comma or newline separated display names hidden from the chat feed.", "", 1000),
    ],
    "pin_conversations": [
        t("pinned_conversations", "Pinned chats",
          "Comma or newline separated chat titles or conversation hex ids kept pinned to the top.", "", 1000),
    ],
    "cof_override": [
        t("cof_experiments", "Forced config IDs",
          "Comma or space separated Snapchat config names to force true; prefix with ! to force false (for example ANDROID_ACTION_MENU_V2, !SOME_FLAG).",
          "", 1000),
    ],
    "device_spoofer": [
        t("device_spoof_config", "Build field overrides",
          "KEY=VALUE entries (newline or semicolon separated). Supported keys: MODEL, MANUFACTURER, BRAND, DEVICE, PRODUCT, HARDWARE, BOARD, DISPLAY, ID, FINGERPRINT, BOOTLOADER, HOST, USER, TAGS, ANDROID_ID, INSTALLER_PACKAGE.",
          "", 1500),
    ],
    "custom_emoji_on": [
        t("custom_emoji_json", "Emoji map JSON",
          "JSON object mapping emoji to replacement text used on send, for example {\"\\ud83d\\udd25\":\"FIRE\"}. Shared with the in-app Custom emoji map editor.",
          "", 4000),
    ],
    "custom_theme_on": [
        t("custom_theme_json", "Theme JSON",
          "JSON object of hex colours for the ChapChap panel: bg, card, cardAlt, text, dim, chip, accent. Leave blank to keep the built-in theme.",
          "", 4000),
    ],
    "bc_inapp_branding": [
        t("bc_hub_title", "Hub title",
          "Custom panel title shown when Custom in-app branding is on. Leave blank for ChapChap.", "", 60),
        t("bc_hub_subtitle", "Hub subtitle",
          "Custom subtitle under the panel title. Leave blank for the default subtitle.", "", 120),
    ],
    "spoofer_enabled": [
        t("spoof_lat", "Start latitude",
          "Latitude (-90 to 90) the Fake Traveler map and mock GPS start at before any teleport. Leave blank for the default.",
          "", 24),
        t("spoof_lon", "Start longitude",
          "Longitude (-180 to 180) the Fake Traveler map and mock GPS start at before any teleport. Leave blank for the default.",
          "", 24),
        c("travel_accuracy", "GPS accuracy",
          "Reported horizontal accuracy of the mock location fix.", "5",
          [("3 m", "3"), ("5 m", "5"), ("10 m", "10"), ("25 m", "25"), ("50 m", "50")]),
    ],
}

# HiderRules families: 8 grouped options covering all 244 rules (deterministic slices of the
# declaration order, which already groups related labels together).
HIDE_GROUP_NAMES = [
    "Chat list, receipts & message actions",
    "Profile & privacy rows",
    "Navigation, tabs & settings",
    "Stories, chats & premium labels",
    "Status, discovery & social labels",
    "Generic actions & badges",
    "Generic buttons 1",
    "Generic buttons 2",
]
HIDE_GROUP_COUNTS = [22, 7, 18, 27, 23, 17, 65, 65]

QUIET_OPTIONS = [
    t("bc_quiet_start", "Quiet start (HH:mm)",
      "Local start time of the reminder quiet window, 24-hour clock (for example 22:00). May cross midnight.",
      "22:00", 16),
    t("bc_quiet_end", "Quiet end (HH:mm)",
      "Local end time of the reminder quiet window, 24-hour clock (for example 07:00).",
      "07:00", 16),
    b("bc_quiet_important", "Still notify important reminders",
      "Allow reminders marked urgent/important to alert during the quiet window.", True),
]


def build_files():
    prefs = parse_prefs()
    features, counts, cat_titles = parse_feature_registry()
    rules = parse_hider_rules()
    owner_by_key: dict[str, str] = {}
    for owner, constants in OWNER_CONSTANTS.items():
        if owner not in OWNER_VARS:
            raise ValueError(f"Unknown owner patch variable: {owner}")
        for const in constants:
            if const not in prefs:
                raise ValueError(f"Owner constant missing from Prefs: {const}")
            key = prefs[const]
            if key in owner_by_key:
                raise ValueError(f"Key owned twice: {key}")
            owner_by_key[key] = owner
    all_keys = [f["prefKey"] for f in features] + [r["prefKey"] for r in rules]
    if len(all_keys) != 417:
        raise ValueError(f"Expected 417 registry features (408 baseline + 9 ChapChap extensions incl. panel language), got {len(all_keys)} (counts={counts})")
    if len(set(all_keys)) != len(all_keys):
        raise ValueError("Duplicate registry prefKey")
    bool_keys = [f["prefKey"] for f in features if not f["isChoice"]] + [r["prefKey"] for r in rules]
    if len(bool_keys) != 403:
        raise ValueError(f"Expected 403 boolean registry keys, got {len(bool_keys)}")

    all_pref_values = set(prefs.values())
    for key, opts in EXTRA_OPTIONS.items():
        if key not in all_keys:
            raise ValueError(f"EXTRA_OPTIONS key is not a registry feature: {key}")
        for o in opts:
            if o["key"] not in all_pref_values:
                raise ValueError(f"Extra option key is not a Prefs constant value: {o['key']}")

    # Feature title collisions are impossible after structural rename; still guard uniqueness.
    reserved_names = set(STRUCTURAL_PATCH_NAMES) | {"Hide UI labels", "Quiet hours"}
    seen_names = set(reserved_names)

    specs = []
    for f in features:
        name = f["title"]
        if name in seen_names:
            raise ValueError(f"Duplicate patch name: {name}")
        seen_names.add(name)
        risk = ("Account risk" if f["prefKey"] in ACCOUNT_RISK_KEYS
                else "Client-only" if f["prefKey"] in CLIENT_ONLY_KEYS else "Safe")
        base_desc = DESC_OVERRIDES.get(f["prefKey"], f["description"])
        description = f"{risk}: {base_desc}"
        owner = owner_by_key.get(f["prefKey"], "SnapTweaks Menu")
        specs.append({
            **f,
            "name": name,
            "description": description,
            "owner": owner,
            "var": "feature_" + re.sub(r"[^A-Za-z0-9_]", "_", f["prefKey"]),
            "extras": EXTRA_OPTIONS.get(f["prefKey"], []),
            "risk": risk,
        })

    # Hide UI labels family validation.
    if len(rules) != 244 or sum(HIDE_GROUP_COUNTS) != len(rules):
        raise ValueError(f"Hide rules mismatch: {len(rules)} rules vs {sum(HIDE_GROUP_COUNTS)} slots")
    hide_groups = []
    pos = 0
    for idx, size in enumerate(HIDE_GROUP_COUNTS):
        chunk = rules[pos:pos + size]
        pos += size
        label_list = ", ".join(r["rid"] for r in chunk[:4]) + ", ..."
        hide_groups.append({
            "name": f"{HIDE_GROUP_NAMES[idx]} ({size} labels)",
            "const": f"HIDE_LABELS_GROUP_{idx + 1}",
            "keys": [r["prefKey"] for r in chunk],
            "title": f"{HIDE_GROUP_NAMES[idx]} ({size} labels)",
            "description": f"Hide these {size} labels: {label_list} Per-label switches remain in the in-app hub.",
        })

    lines = [
        "// Auto-generated by tools/generate_patch_options.py from FeatureRegistry.java, HiderRules.java and Prefs.java.",
        "// Do not edit by hand; run `python tools/generate_patch_options.py` and rebuild.",
        "// One selectable Morphe Patch per registry feature; genuinely configurable patches carry options.",
        "package fr.josselinonduty.snapchat",
        "",
        "import app.morphe.patcher.patch.booleanOption",
        "import app.morphe.patcher.patch.patch",
        "import app.morphe.patcher.patch.stringOption",
        "import fr.josselinonduty.snapchat.ads.disableAdsPatch",
        "import fr.josselinonduty.snapchat.core.spoofSignaturePatch",
        "import fr.josselinonduty.snapchat.hollowify.extraFeaturesPatch",
        "import fr.josselinonduty.snapchat.hollowify.fakeSnapScorePatch",
        "import fr.josselinonduty.snapchat.hollowify.hollowifyPortsPatch",
        "import fr.josselinonduty.snapchat.hollowify.plusSpoofPatch",
        "import fr.josselinonduty.snapchat.messages.deletedMessagesPatch",
        "import fr.josselinonduty.snapchat.privacy.privacyControlsPatch",
        "",
        "private fun writeFeatureDefault(prefKey: String, value: String) {",
        "    addManifestMeta(META_PREFIX + \"opt.\" + prefKey, value)",
        "}",
        "",
    ]

    option_total = 0

    def emit_option(opt, var):
        nonlocal option_total
        option_total += 1
        if opt["kind"] == "boolean":
            return [
                f"    val {var} by booleanOption(",
                f"        key = {kt_str(opt['key'])},",
                f"        default = {'true' if opt['default'] else 'false'},",
                f"        title = {kt_str(opt['title'])},",
                f"        description = {kt_str(opt['description'])},",
                "    )",
            ]
        if opt["kind"] == "choice":
            pairs = ", ".join(f"{kt_str(a)} to {kt_str(v)}" for a, v in opt["values"])
            return [
                f"    val {var} by stringOption(",
                f"        key = {kt_str(opt['key'])},",
                f"        default = {kt_str(opt['default'])},",
                f"        values = mapOf({pairs}),",
                f"        title = {kt_str(opt['title'])},",
                f"        description = {kt_str(opt['description'])},",
                "    )",
            ]
        if opt["kind"] == "text":
            return [
                f"    val {var} by stringOption(",
                f"        key = {kt_str(opt['key'])},",
                f"        default = {kt_str(opt['default'])},",
                f"        title = {kt_str(opt['title'])},",
                f"        description = {kt_str(opt['description'])},",
                "        required = false,",
                f"    ) {{ v -> v == null || v.length <= {int(opt['max_len'])} }}",
            ]
        raise ValueError(f"Unknown option kind: {opt['kind']}")

    def emit_write(opt, var):
        if opt["kind"] == "boolean":
            return f"        writeFeatureDefault({kt_str(opt['key'])}, {var}.toString())"
        return f"        writeFeatureDefault({kt_str(opt['key'])}, {var} ?: {kt_str(opt['default'])})"

    for s in specs:
        lines += [
            f"val {s['var']} = patch(",
            f"    name = {kt_str(s['name'])},",
            f"    description = {kt_str(s['description'])},",
            f"    default = {'true' if (s['isChoice'] or s['boolDefault']) else 'false'},",
            ") {",
            "    compatibleWith(SNAPCHAT)",
            f"    dependsOn(spoofSignaturePatch, {OWNER_VARS[s['owner']]})",
        ]
        if s["isChoice"]:
            pairs = ", ".join(f"{kt_str(a)} to {kt_str(str(v))}" for a, v in s["choiceValues"])
            main_opt = {
                "kind": "choice", "key": s["prefKey"], "default": str(s["intDefault"]),
                "values": [(a, str(v)) for a, v in s["choiceValues"]],
                "title": s["title"], "description": choice_option_desc(s),
            }
            lines += emit_option(main_opt, "opt0")
            lines += ["    execute {", emit_write(main_opt, "opt0"), "    }"]
        else:
            opt_index = 0
            decls = []
            writes = [f"        writeFeatureDefault({kt_str(s['prefKey'])}, \"true\")"]
            for opt in s["extras"]:
                var = f"opt{opt_index}"
                opt_index += 1
                decls += emit_option(opt, var)
                writes.append(emit_write(opt, var))
            lines += decls
            lines += ["    execute {"] + writes + ["    }"]
        lines += ["}", ""]

    # ---- Hide UI labels: one patch, eight grouped options (244 rules -> 8 options) ----
    for g in hide_groups:
        keys = ", ".join(kt_str(k) for k in g["keys"])
        lines += [
            f"private val {g['const']} = arrayOf({keys})",
        ]
    lines += [
        "",
        "private fun enableHideRules(keys: Array<String>) {",
        '    for (key in keys) writeFeatureDefault(key, "true")',
        "}",
        "",
        "val hideUiLabelsPatch = patch(",
        f"    name = {kt_str('Hide UI labels')},",
        f"    description = {kt_str('Safe: ' + DESC_OVERRIDES['hide_ui_labels'])},",
        "    default = false,",
        ") {",
        "    compatibleWith(SNAPCHAT)",
        "    dependsOn(spoofSignaturePatch, snapTweaksCorePatch)",
    ]
    for idx, g in enumerate(hide_groups):
        opt = {"kind": "boolean", "key": f"hide_labels_group_{idx + 1}", "default": False,
               "title": g["title"], "description": g["description"]}
        lines += emit_option(opt, f"opt{idx}")
    lines += ["    execute {"]
    for idx, g in enumerate(hide_groups):
        lines += [f"        if (opt{idx} == true) enableHideRules({g['const']})"]
    lines += ["    }", "}", ""]

    # ---- Quiet hours: opt-in local reminder window with three options ----
    q_desc = ("Safe: Local quiet hours for ChapChap reminder notifications. Inside the window, "
              "reminder alerts are muted (important ones can still alert); Snapchat notifications "
              "and message delivery are unchanged. Configured defaults can be edited in-app.")
    lines += [
        "val quietHoursPatch = patch(",
        f"    name = {kt_str('Quiet hours')},",
        f"    description = {kt_str(q_desc)},",
        "    default = false,",
        ") {",
        "    compatibleWith(SNAPCHAT)",
        "    dependsOn(spoofSignaturePatch, snapTweaksCorePatch)",
    ]
    q_writes = ['        writeFeatureDefault("bc_quiet_enabled", "true")']
    for i, opt in enumerate(QUIET_OPTIONS):
        var = f"opt{i}"
        lines += emit_option(opt, var)
        q_writes.append(emit_write(opt, var))
    lines += ["    execute {"] + q_writes + ["    }", "}", ""]
    patches_text = "\n".join(lines).rstrip() + "\n"

    # ---- Managed boolean registry keys ----
    managed = [
        "// Auto-generated by tools/generate_patch_options.py.",
        "// Boolean registry keys whose effective default comes from a selectable feature patch.",
        "package fr.josselinonduty.snapchat;",
        "",
        "import java.util.Arrays;",
        "import java.util.Collections;",
        "import java.util.HashSet;",
        "import java.util.Set;",
        "",
        "public final class PatchManagedPrefs {",
        "    public static final Set<String> BOOL_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(",
    ]
    for i, key in enumerate(bool_keys):
        comma = "," if i < len(bool_keys) - 1 else ""
        managed.append(f"            {java_str(key)}{comma}")
    managed += [
        "    )));",
        "",
        "    private PatchManagedPrefs() {}",
        "}",
        "",
    ]
    managed_text = "\n".join(managed)

    # ---- Stats / option budget ----
    structural_options = 18  # 8 Lustx option patches: 2+2+2+10+1+1 (counted from PATCHES.md)
    total_patches = len(specs) + 2 + 31
    total_options = option_total + structural_options
    if total_options > 180:
        raise ValueError(f"Option budget exceeded: {total_options} > 180")
    stats = {
        "feature_patches": len(specs),
        "generated_patches": len(specs) + 2,
        "patches": total_patches,
        "generated_options": option_total,
        "options": total_options,
        "bool_keys": len(bool_keys),
        "extras": sum(len(s["extras"]) for s in specs),
        "hide_groups": len(hide_groups),
    }
    return patches_text, managed_text, stats


def choice_option_desc(s):
    """Description used on a choice feature patch's own option (plain registry wording)."""
    return s["description"].split(": ", 1)[1] if ": " in s["description"] else s["description"]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--check", action="store_true", help="fail if generated files are stale")
    args = ap.parse_args()
    patches_text, managed_text, stats = build_files()
    if args.check:
        stale = []
        if not OUT_PATCHES.exists() or OUT_PATCHES.read_text(encoding="utf-8") != patches_text:
            stale.append(str(OUT_PATCHES.relative_to(ROOT)))
        if not OUT_MANAGED.exists() or OUT_MANAGED.read_text(encoding="utf-8") != managed_text:
            stale.append(str(OUT_MANAGED.relative_to(ROOT)))
        if stale:
            print("Generated files are stale: " + ", ".join(stale) + "; run python tools/generate_patch_options.py")
            sys.exit(1)
        print("Generated files are up to date "
              f"({stats['patches']} patches = {stats['feature_patches']} feature + hide + quiet + 31 structural, "
              f"{stats['options']} options, {stats['bool_keys']} managed boolean keys)")
        return
    OUT_PATCHES.parent.mkdir(parents=True, exist_ok=True)
    OUT_PATCHES.write_text(patches_text, encoding="utf-8", newline="\n")
    OUT_MANAGED.write_text(managed_text, encoding="utf-8", newline="\n")
    print(f"Wrote {OUT_PATCHES.relative_to(ROOT)}: {stats['generated_patches']} generated patches "
          f"({stats['feature_patches']} feature + Hide UI labels + Quiet hours)")
    print(f"Wrote {OUT_MANAGED.relative_to(ROOT)}: {stats['bool_keys']} managed boolean keys")
    print(f"Options: {stats['generated_options']} generated (incl. {stats['extras']} extra config options and "
          f"{stats['hide_groups']} grouped hide-label options) + 18 structural = {stats['options']} total")
    print(f"Bundle total: {stats['patches']} patches / {stats['options']} options")


if __name__ == "__main__":
    main()
