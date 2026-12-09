#!/usr/bin/env python3
"""
KazeXor Patches — Global In-App Support Center, Redaction & 15-App Coverage Gate.

Verifies:
  1. AuroraSupportConfig.java contains exact verified GitHub Issues / Project URLs and developer
     email (nguyenngocanhtuwork@gmail.com), ZERO embedded credentials, and ZERO fabricated Telegram
     handles/URLs (TELEGRAM_SUPPORT_URL must be empty unless officially published).
  2. Zero fabricated t.me / telegram.me URLs across shared-ui/ and extensions/.
  3. AuroraRedactor.java enforces all required PII & secret redaction categories.
  4. AuroraDiagnosticReport.java uses ACTION_SENDTO mailto:, enforces URL length ceiling fallback,
     supports API 33+ EXTRA_IS_SENSITIVE clipboard masking, and never invokes su/logcat.
  5. ALL 15 in-scope applications wire BOTH Global 96-Language + 9 RTL (applyLayoutDirection) AND
     the Global In-App Support Center (either via AuroraHubChrome.buildHeroDashboard or direct
     AuroraSupportCenterDialog + AuroraLanguagePickerDialog integration).
"""
from __future__ import annotations

import argparse
import json
import pathlib
import re
import sys
from typing import Dict, List, Tuple

REQUIRED_APPS: Dict[str, Tuple[str, ...]] = {
    "alightmotion": ("extensions/alightmotion/src/main/java/app/zaxor/extension/alightmotion/AlightMotionSettingsDialog.java",),
    "brave": ("extensions/brave/src/main/java/app/zaxor/extension/brave/BraveSettingsDialog.java",),
    "camscanner": ("extensions/camscanner/src/main/java/app/zaxor/extension/camscanner/CamScannerSettingsActivity.java",),
    "candycrushsaga": ("extensions/candycrushsaga/src/main/java/app/zaxor/extension/candycrushsaga/CandyCrushSettingsActivity.java",),
    "capcut": ("extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutSettingsDialog.java",),
    "chess": ("extensions/chess/src/main/java/app/zaxor/extension/chess/settings/ChessX0RSettingsActivity.java",),
    "cloudflare1111": ("extensions/cloudflare1111/src/main/java/app/zaxor/extension/cloudflare1111/Cloudflare1111SettingsActivity.java",),
    "deezer": ("extensions/deezer/src/main/java/app/zaxor/extension/deezer/DeezerSettingsDialog.java",),
    "discord": ("extensions/discord/src/main/java/app/zaxor/extension/discord/DiscordSettingsDialog.java",),
    "duolingo": ("extensions/duolingo/src/main/java/app/zaxor/extension/duolingo/DuolingoSettingsActivity.java",),
    "facebook": ("extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookSettingsDialog.java",),
    "facebooklite": ("extensions/facebooklite/src/main/java/app/zaxor/extension/facebooklite/FacebookLiteSettingsActivity.java",),
    "gboard": ("extensions/gboard/src/main/java/app/zaxor/extension/gboard/GboardSettingsDialog.java",),
    "inshot": ("extensions/inshot/src/main/java/app/zaxor/extension/inshot/InShotSettingsDialog.java",),
    "instagram": ("extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramSettingsDialog.java",),
    "kinemaster": ("extensions/kinemaster/src/main/java/app/zaxor/extension/kinemaster/KineMasterSettingsDialog.java",),
    "lightroom": ("extensions/lightroom/src/main/java/app/zaxor/extension/lightroom/LightroomSettingsDialog.java",),
    "line": ("extensions/line/src/main/java/app/zaxor/extension/line/LineSettingsActivity.java",),
    "locket": ("extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchesDialog.java",),
    "maps": ("extensions/maps/src/main/java/org/ungoogled/ui/CustomizationActivity.java",),
    "messenger": ("extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerSettingsDialog.java",),
    "netflix": ("extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixSettingsDialog.java",),
    "netflixtv": ("extensions/netflixtv/src/main/java/app/zaxor/extension/netflixtv/NetflixTvSettingsActivity.java",),
    "photos": ("extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosSettingsDialog.java",),
    "picsart": ("extensions/picsart/src/main/java/app/zaxor/extension/picsart/PicsArtSettingsActivity.java",),
    "pinterest": ("extensions/pinterest/src/main/java/app/zaxor/extension/pinterest/PinterestSettingsDialog.java",),
    "reddit": ("extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditSettingsDialog.java",),
    "remini": ("extensions/remini/src/main/java/app/zaxor/extension/remini/ReminiSettingsDialog.java",),
    "snapchat": ("extensions/snapchat/src/main/java/app/zaxor/extension/snapchat/SnapchatSettingsDialog.java",),
    "soundcloud": ("extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudSettingsDialog.java",),
    "spotify": ("extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifySettingsDialog.java",),
    "subwaysurfers": ("extensions/subwaysurfers/src/main/java/app/zaxor/extension/subwaysurfers/SubwaySurfersSettingsActivity.java",),
    "telegram": ("extensions/telegram/src/main/java/app/zaxor/extension/telegram/TelegramSettingsActivity.java",),
    "threads": ("extensions/threads/src/main/java/app/zaxor/extension/threads/settings/SettingsDialog.java",),
    "tiktok": ("extensions/tiktok/src/main/java/app/zaxor/extension/tiktok/TikTokSettingsActivity.java",),
    "tiktoklite": ("extensions/tiktoklite/src/main/java/app/zaxor/extension/tiktoklite/TikTokLiteSettingsDialog.java",),
    "tinder": ("extensions/tinder/src/main/java/app/zaxor/extension/tinder/TinderSettingsDialog.java",),
    "truecaller": ("extensions/truecaller/src/main/java/app/zaxor/extension/truecaller/TruecallerSettingsActivity.java",),
    "twitch": ("extensions/twitch/src/main/java/app/zaxor/extension/twitch/TwitchSettingsActivity.java",),
    "twitter": ("extensions/twitter/src/main/java/app/zaxor/extension/twitter/TwitterSettingsActivity.java",),
    "vsco": ("extensions/vsco/src/main/java/app/zaxor/extension/vsco/VscoSettingsDialog.java",),
    "whatsapp": ("extensions/whatsapp/src/main/java/app/zaxor/extension/whatsapp/WhatsAppSettingsDialog.java",),
    "youtubekids": ("extensions/youtubekids/src/main/java/app/zaxor/extension/youtubekids/YouTubeKidsSettingsActivity.java",),
    "youtubetv": ("extensions/youtubetv/src/main/java/app/zaxor/extension/youtubetv/YouTubeTvSettingsActivity.java",),
    "youtubetvunplugged": ("extensions/youtubetvunplugged/src/main/java/app/zaxor/extension/youtubetvunplugged/YouTubeTvUnpluggedSettingsActivity.java",),
    "youtubeunplugged": ("extensions/youtubeunplugged/src/main/java/app/zaxor/extension/youtubeunplugged/YouTubeUnpluggedSettingsActivity.java",),
    "youtubevr": ("extensions/youtubevr/src/main/java/app/zaxor/extension/youtubevr/YouTubeVrSettingsActivity.java",),
    "zalo": ("extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/ZaxorSettingsPage.java",),
}

REQUIRED_REDACTION_MARKERS = [
    "HEADER_SECRET",
    "AUTH_SCHEME_TOKEN",
    "JWT_TOKEN",
    "META_TOKEN",
    "DISCORD_TOKEN",
    "GITHUB_TOKEN",
    "CLOUD_API_KEY",
    "URL_QUERY_SECRET",
    "JSON_SECRET",
    "KEY_VALUE_DEVICE_ID",
    "EMAIL_PATTERN",
    "PHONE_PATTERN",
    "LONG_NUMERIC_ID",
    "UUID_PATTERN",
    "ANDROID_USER_PATH",
    "CONTEXTUAL_IPV4",
]

FABRICATED_TELEGRAM_RE = re.compile(r'https?://(?:t\.me|telegram\.me|telegram\.dog)/[A-Za-z0-9_]+', re.I)

_COMMENT_OR_STRING_RE = re.compile(
    r'"(?:\\.|[^"\\\n])*"'
    r"|'(?:\\.|[^'\\\n])*'"
    r'|/\*[\s\S]*?\*/'
    r'|//[^\n]*'
)


def strip_java_comments(text: str) -> str:
    """Strips // and /* */ comments while leaving Java string/char literals untouched."""
    def _repl(m: re.Match[str]) -> str:
        tok = m.group(0)
        if tok.startswith("//"):
            return ""
        if tok.startswith("/*"):
            return "\n" * tok.count("\n")
        return tok
    return _COMMENT_OR_STRING_RE.sub(_repl, text)


def main() -> int:
    parser = argparse.ArgumentParser(description="KazeXor Global Support Center & 15-App Wiring Gate")
    parser.add_argument("--root", default=".", help="Repository root directory")
    parser.add_argument("--strict", action="store_true", help="Fail on any warning as well as error")
    parser.add_argument("--json", action="store_true", help="Emit JSON summary")
    args = parser.parse_args()

    root = pathlib.Path(args.root).resolve()
    errors: List[str] = []
    warnings: List[str] = []

    aurora_dir = root / "shared-ui" / "src" / "main" / "java" / "app" / "zaxor" / "aurora"
    cfg_file = aurora_dir / "AuroraSupportConfig.java"
    red_file = aurora_dir / "AuroraRedactor.java"
    rep_file = aurora_dir / "AuroraDiagnosticReport.java"
    dlg_file = aurora_dir / "AuroraSupportCenterDialog.java"
    hub_file = aurora_dir / "AuroraHubChrome.java"

    for f in (cfg_file, red_file, rep_file, dlg_file, hub_file):
        if not f.is_file():
            errors.append(f"Missing required Support Center source: {f.relative_to(root)}")

    if cfg_file.is_file():
        cfg = cfg_file.read_text(encoding="utf-8")
        if 'GITHUB_REPO_URL = "https://github.com/k4z3x0r/kazexor-patches"' not in cfg:
            errors.append("AuroraSupportConfig.GITHUB_REPO_URL does not match verified repository URL")
        if 'GITHUB_ISSUES_URL = "https://github.com/k4z3x0r/kazexor-patches/issues"' not in cfg:
            errors.append("AuroraSupportConfig.GITHUB_ISSUES_URL does not match verified issues URL")
        if 'DEVELOPER_EMAIL = "nguyenngocanhtuwork@gmail.com"' not in cfg:
            errors.append("AuroraSupportConfig.DEVELOPER_EMAIL does not match verified developer email")
        if 'TELEGRAM_SUPPORT_URL = ""' not in cfg:
            errors.append("AuroraSupportConfig.TELEGRAM_SUPPORT_URL must stay empty unless an official Telegram channel is verified")

    if red_file.is_file():
        red = red_file.read_text(encoding="utf-8")
        for marker in REQUIRED_REDACTION_MARKERS:
            if marker not in red:
                errors.append(f"AuroraRedactor missing mandatory redaction pattern: {marker}")

    if rep_file.is_file():
        rep = rep_file.read_text(encoding="utf-8")
        rep_code = strip_java_comments(rep)
        if "Intent.ACTION_SENDTO" not in rep_code or 'Uri.parse("mailto:")' not in rep_code:
            errors.append("AuroraDiagnosticReport must use ACTION_SENDTO with mailto: URI")
        if "MAX_GITHUB_URL_LENGTH" not in rep_code or "bodyCopiedFallback" not in rep_code:
            errors.append("AuroraDiagnosticReport must implement GitHub URL length cap + clipboard fallback")
        if "android.content.extra.IS_SENSITIVE" not in rep_code:
            errors.append("AuroraDiagnosticReport must mark copied diagnostics sensitive on API 33+")
        if re.search(r'\blogcat\b|\bProcessBuilder\b|\bRuntime\.getRuntime\b', rep_code, re.I):
            errors.append("AuroraDiagnosticReport must not invoke logcat, ProcessBuilder, or Runtime.getRuntime")

    if dlg_file.is_file():
        dlg = dlg_file.read_text(encoding="utf-8")
        for req in ("K_SUPPORT_PUBLIC_WARNING", "K_SUPPORT_TELEGRAM_UNCONFIGURED", "AuroraRedactor.redactSecrets", "applyLayoutDirection"):
            if req not in dlg:
                errors.append(f"AuroraSupportCenterDialog missing mandatory safeguard: {req}")

    if hub_file.is_file():
        hub = hub_file.read_text(encoding="utf-8")
        if "AuroraSupportCenterDialog.show(" not in hub or "AuroraLanguagePickerDialog.show(" not in hub:
            errors.append("AuroraHubChrome must wire both AuroraLanguagePickerDialog and AuroraSupportCenterDialog")

    # Verify zero fabricated Telegram URLs in executable code/strings across ALL shared-ui/ and extensions/
    for scan_dir in (root / "shared-ui" / "src" / "main", root / "extensions"):
        if not scan_dir.is_dir():
            continue
        for p in scan_dir.rglob("*.java"):
            if "/test/" in p.as_posix():
                continue
            code_only = strip_java_comments(p.read_text(encoding="utf-8", errors="ignore"))
            m = FABRICATED_TELEGRAM_RE.search(code_only)
            if m:
                errors.append(f"Unverified Telegram URL in {p.relative_to(root)}: {m.group(0)}")

    # Verify ALL 15 apps wire RTL + Language Picker + Support Center
    app_coverage: Dict[str, Dict[str, bool]] = {}
    for app, rel_paths in REQUIRED_APPS.items():
        combined = ""
        for rel in rel_paths:
            f = root / rel
            if not f.is_file():
                errors.append(f"[{app}] Missing hub file: {rel}")
            else:
                combined += f.read_text(encoding="utf-8")
        uses_hero = "AuroraHubChrome.buildHeroDashboard(" in combined
        has_support = uses_hero or ("AuroraSupportCenterDialog.show(" in combined)
        has_picker = uses_hero or ("AuroraLanguagePickerDialog.show(" in combined)
        has_rtl = "applyLayoutDirection(" in combined
        app_coverage[app] = {
            "support_center": has_support,
            "language_picker": has_picker,
            "rtl_layout": has_rtl,
        }
        if not has_support:
            errors.append(f"[{app}] Missing Global In-App Support Center wiring")
        if not has_picker:
            errors.append(f"[{app}] Missing Global 96-Language Picker wiring")
        if not has_rtl:
            errors.append(f"[{app}] Missing AuroraI18n.applyLayoutDirection RTL wiring")

    status = "PASS" if (not errors and (not args.strict or not warnings)) else "FAIL"
    payload = {
        "status": status,
        "apps_verified": len(app_coverage),
        "developer_email": "nguyenngocanhtuwork@gmail.com",
        "github_issues": "https://github.com/k4z3x0r/kazexor-patches/issues",
        "telegram_configured": False,
        "app_coverage": app_coverage,
        "errors": errors,
        "warnings": warnings,
    }
    if args.json:
        print(json.dumps(payload, indent=2))
    else:
        print(
            f"[support_center_gate] {status} — {len(app_coverage)}/{len(REQUIRED_APPS)} apps verified "
            f"(Support Center + 96-Language Picker + RTL + Redaction + Truthful Telegram); "
            f"errors={len(errors)}, warnings={len(warnings)}"
        )
        for w in warnings:
            print(f"  WARN: {w}")
        for e in errors:
            print(f"  ERROR: {e}")

    if errors:
        return 1
    if args.strict and warnings:
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
