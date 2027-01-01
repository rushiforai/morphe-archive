#!/usr/bin/env python3
"""Generate GLYPHCHEMY README feature tables from patches-list.json.

Run:   python3 tools/update-readme-features.py
Check: python3 tools/update-readme-features.py --check
"""
from __future__ import annotations
import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MANIFEST = ROOT / "patches-list.json"
README = ROOT / "README.md"
START = "<!-- PATCH-FEATURES:START -->"
END = "<!-- PATCH-FEATURES:END -->"
STATS_START = "<!-- PATCH-STATS:START -->"
STATS_END = "<!-- PATCH-STATS:END -->"
COMPAT_START = "<!-- PATCH-COMPAT:START -->"
COMPAT_END = "<!-- PATCH-COMPAT:END -->"

# Every manifest patch must be assigned to exactly one visual family.
GROUPS = [
    ("🎨 Themes, visual design & effects", "Theme creation, key styling, blur, transparency, animated feedback and keyboard visual treatment.", [
        "Glide Trail Customization", "AMOLED Gboard Settings", "Gboard Theme Builder", "Keyboard Icon Packs",
        "AMOLED dark keyboard", "Key Shape Selection", "Frosted Glass", "G Logo on Spacebar", "Custom Theme",
        "Change Emoji Size", "Glass Panel", "Glass Press Effect", "Immersive Keyboard", "Theme Follows Dark Mode",
        "Translucent Bottom Bar", "Gboard Default (Gradient) Listening Bar", "Candidate Emoji Vibrancy", "Typing Effects", "Liquid Glass Keys",
        "Toolbar Round Chips", "Key Press Visual Effects", "Rounded Keyboard Panel", "Material 3 Expressive Look",
        "Z-Board UI & Glass", "Z-Board OnePlus Motion & Haptics", "Panta Science Theme", "ColorOS 17 UI & Glass",
    ]),
    ("⌨️ Typing, editing & suggestions", "Gesture typing, deletion controls, candidate handling, haptics and text-entry behaviour.", [
        "Backspace Repeat Haptic Feedback", "Multilingual Suggestion", "Close Proactive Suggestions",
        "Keypress Vibration Intensity Control", "Swipe Down to Dismiss Keyboard", "English QWERTY Flick Case",
        "Smart bar case swipe", "Spacebar double-tap tab/undo", "Swipe Left to Delete", "Punctuation spacing",
        "Smart Pair Auto-Close & Wrap Selection", "Text Shortcuts",
        "Custom Hold Popups", "MultiGlide", "Thicc Top Bar", "At-mention suggestions", "Spell Checker Chips",
        "At-Mention & Email Strip Suggestions", "SwiftKey Mode", "Long-Press Editing Shortcuts",
        "Samsung Spacebar Gestures", "Swipe Right to Undo",
        "Custom Key Sounds", "Custom Symbols", "Learn typed words", "Smooth Suggestion Animations",
    "Expressive Keyboard", "Favemoji", "Swipe Selection",
    "Disable One-Handed Mode on Long-Press Enter", "Enable cursor trackpad mode", "Modern Keypress Haptics",
    "Long Press Quick Actions Pointer Owner", "Selection Caps Cycling", "Swipe Left Delete Pointer Owner",
    "Circle to Search Enter Key", "Cursor Magnifier", "Shift Case Cycling", "Typing Statistics & Typo Analyze", "WhatsApp Enter Key",
        "Shift Recase Guard Selection Hook", "Smart Space Commit Hook", "Shift + Backspace Forward Delete",
        "Suggestion Strip Slots", "Row Swipe Undo & Redo", "Unlimited Undo History", "Typing & Layout Flags (18.8.3)",
    ]),
    ("🎙️ Voice typing & dictation", "Rambler integration, voice dictionaries, spoken editing, custom endpoints and microphone controls.", [
        "Rambler personal dictionary", "Rambler custom instructions", "Rambler cursor-aware editing", "Rambler app context",
        "Rambler Personal Dictionary", "Rambler Custom Instructions", "Rambler Cursor-Aware Editing", "Rambler App Context",
        "Rambler stop after silence", "Rambler voice typing", "Rambler Custom Endpoint", "Advanced Voice Typing",
        "Use Bluetooth Microphone", "Auto unblock microphone", "Dictation filler cleaner", "Rambler Waveform Animation", "Rambler Contact Names",
        "Rambler Phonetic & Multilingual Engine", "Mic During Call",
        "Full Transcript Chip", "Verbatim Mode", "GigaAM-Dev & Cloud Voice", "Voice & Rambler Flags (18.8.3)",
    ]),
    ("✍️ Writing, language & text tools", "Writing assistance, scan-to-text, autofill, grammar, smart suggestions and translation behaviour.", [
        "AI Writing Tools", "Enable OCR / Scan Text", "Enable Inline Autofill Suggestions", "Grammar Checker",
        "Inline Suggestions", "Remove Translate Limit", "Field adaptation",
        "Rambler Script Policy", "Rambler AI Write & Saved Prompts", "Learned words backup",
        "One-Tap AI Rewrite Button", "Dictionaries & Predictions",
    ]),
    ("📋 Clipboard, toolbar & productivity", "Clipboard controls, toolbar actions, quick insertion, local file transfer, scripts, backup and automation.", [
        "Enter Key Tasker Event", "Web Clipboard", "Toolbar Editing Buttons", "Backup & Restore",
        "Clipboard Custom Character Limit", "FTP Server", "Floating Web Search", "Quick Insert", "Snippets & Scripts",
        "Second Toolbar Row", "Top Toolbar Item Count", "Bigger Toolbar", "Clear Unpinned Clipboard Button", "Clipboard history",
        "Clipboard Drag-to-Reorder", "Clean clipboard links", "Clipboard Enhancements", "Simple Calculator", "Rambler Productivity Tools",
        "Rambler Toolbar & Revert Extras", "Toolbar Hotkeys", "Toolbar Hotkeys Resources", "Toolbar ID Admission",
        "Toolbar Text Action Buttons", "Toolbar Text Action Service Capture",
        "Autofill Toolbar Button", "Z-Board Inline Calculator", "Paste, Privacy & Promo Flags (18.8.3)",
    ]),
    ("🌐 Layouts, languages & emoji", "Keyboard layouts, accessibility, language-specific controls and emoji-panel arrangement.", [
        "Emojis, stickers & GIFs Tab Order", "Enable accessibility layout", "Enable split keyboard",
        "Zhuyin Bottom Row Key Sizes", "Zhuyin Quick Traditional/Simplified Toggle", "Zhuyin Slide Input",
        "Emoji Key On Right", "iOS QWERTY layout", "iOS flick layout", "Space bar row height",
        "Latin Globe Key Ignore Interval", "Per-app keyboard language", "Zhuyin Slide Input Pointer Anchor",
        "Swipe Space to Switch Language", "Rambler Hinglish Keyboard Layout", "Full keyboard option (18.8.3)",
        "Emoji Frequent Enhancements", "Emoji Search Fallback",
    "Hide Long-Press Accents", "Vietnamese Tone Style", "Emoji Kitchen Browse",
    "Hide Top Row Number Hints", "Show All Emoji", "Stable Emoji Fast-Access Row", "Z-Board Fonts & Emoji Packs",
    ]),
    ("🛡️ Settings, controls & privacy", "Package identity, branding, app profiles, settings access, system integration and permission controls.", [
        "Change package name", "Custom branding", "Panta Branding", "Access Points menu style", "Crash reporter (debug)",
        "Developer options", "Patch Conflict & Synergy Advisor",
        "Settings Homepage Override", "Block App Hijacking", "Disable Cloud Backup", "Disable Play Services",
        "Remove Extra Files", "Remove Permissions", "Remove Google components", "Key Mapper Watchdog", "Per-app profiles", "Panta Offline Mode",
        "Hidden Flags Override", "Hermetic flag overrides (18.8.3+)", "Suggested Settings", "Install a Copy", "Add Gboard Signature Bypass",
        "Incognito Mode Toggle", "Custom Settings", "Gboard Flag Family Composer", "Gboard Pointer Owner Composer",
        "App Name & ID", "Z-Board MicroG RE Support", "Spoof Version", "TalkBack Features Menu Fix",
    ]),
]

CJK_TEXT = re.compile(r"[\u3000-\u303f\u3400-\u9fff\u3040-\u30ff\uff00-\uffef]")

def readable_description(value: object) -> str:
    text = str(value or "No description supplied.")
    # Bilingual manifest descriptions carry the English text on its own line. Keep the
    # non-CJK lines instead of stripping characters, which leaves Chinese word order behind.
    lines = [line.strip() for line in text.splitlines() if line.strip()]
    english = [line for line in lines if not CJK_TEXT.search(line)]
    if english:
        text = " ".join(english)
    text = re.sub(r"[\u3000-\u303f\u3400-\u9fff\u3040-\u30ff\uff00-\uffef]+", " ", text)
    text = re.sub(r"\s+", " ", text).strip()
    if not text:
        text = "No English description is supplied in the manifest."
    return text.replace("|", "&#124;")

def existing_descriptions(readme: str) -> dict[str, str]:
    """Keep the README's concise editorial summaries across regeneration."""
    if readme.count(START) != 1 or readme.count(END) != 1:
        return {}
    block = readme.split(START, 1)[1].split(END, 1)[0]
    pattern = re.compile(r"^\| \*\*(.*?)\*\* \| (?:🟢 \*\*ON\*\*|🟠 \*\*OFF\*\*) \| (.*?) \|$")
    result = {}
    for line in block.splitlines():
        match = pattern.match(line)
        if match:
            # Curated summaries are kept verbatim, except for CJK punctuation left behind
            # when a bilingual manifest description was reduced to its English half.
            text = re.sub(r"[\u3000-\u303f]+", " ", match.group(2))
            result[match.group(1)] = re.sub(r"\s+", " ", text).strip()
    return result

def render_block(manifest: dict, descriptions: dict[str, str] | None = None) -> str:
    descriptions = descriptions or {}
    patches = manifest.get("patches")
    if not isinstance(patches, list):
        raise ValueError("patches-list.json must contain a patches array")
    by_name = {}
    for patch in patches:
        if not isinstance(patch, dict) or not isinstance(patch.get("name"), str) or not patch["name"].strip():
            raise ValueError("Manifest contains a patch without a valid name")
        if patch["name"] in by_name:
            raise ValueError(f"Duplicate patch name: {patch['name']}")
        if not isinstance(patch.get("use"), bool):
            raise ValueError(f"{patch['name']}: use must be true or false")
        by_name[patch["name"]] = patch

    grouped = [name for _, _, names in GROUPS for name in names]
    duplicates = sorted({name for name in grouped if grouped.count(name) > 1})
    missing = sorted(set(by_name) - set(grouped))
    if duplicates or missing:
        raise ValueError(
            "Every manifest patch must appear exactly once in the category registry. "
            f"duplicates={duplicates}; ungrouped={missing}"
        )

    on = sum(p["use"] is True for p in by_name.values())
    off = len(by_name) - on
    lines = [
        f"**Manifest:** `{manifest.get('version', 'unknown')}` · **{len(by_name)} patches** · "
        f"**{on} ON by default** · **{off} OFF by default**",
        "",
        "> 🟢 **ON** means Morphe selects the patch by default. 🟠 **OFF** means it is opt-in. "
        "These labels describe source defaults only; they do not tell you what is currently installed "
        "or active on your phone.",
        "",
    ]
    for title, summary, names in GROUPS:
        # A registry entry absent from the authoritative manifest represents a deleted patch.
        # Ignore it automatically; new manifest names still fail closed above until categorized.
        active_names = [name for name in names if name in by_name]
        if not active_names:
            continue
        lines += [f"### {title}", "", summary, "", "| Patch | Default | What it adds |", "| --- | :---: | --- |"]
        for name in active_names:
            patch = by_name[name]
            state = "🟢 **ON**" if patch["use"] else "🟠 **OFF**"
            desc = descriptions.get(name, readable_description(patch.get("description")))
            # Preserve curated one-line summaries, but always refresh manifest-backed
            # dependency and option metadata so these fields cannot drift.
            desc = re.sub(r" \*\*Requires:\*\* .*?\.", "", desc)
            desc = re.sub(r" \*\*Options:\*\* \d+ configurable options? in Morphe\.", "", desc)
            dependencies = patch.get("dependencies") or []
            if dependencies:
                desc += " **Requires:** " + ", ".join(f"`{dep}`" for dep in dependencies) + "."
            options = patch.get("options") or []
            if options:
                desc += f" **Options:** {len(options)} configurable option{'s' if len(options) != 1 else ''} in Morphe."
            lines.append(f"| **{name}** | {state} | {desc} |")
        lines.append("")
    return "\n".join(lines).rstrip()

def render_stats(manifest: dict) -> str:
    patches = manifest["patches"]
    on = sum(patch["use"] is True for patch in patches)
    off = len(patches) - on
    version = str(manifest.get("version", "unknown")).replace("-", "--")
    return "\n".join([
        f'  <img src="https://img.shields.io/badge/MANIFEST-{version}-8a6df0?style=for-the-badge&logo=json&logoColor=white&labelColor=171528" alt="Manifest version">',
        f'  <img src="https://img.shields.io/badge/PATCHES-{len(patches)}-a78bfa?style=for-the-badge&logo=stackblitz&logoColor=white&labelColor=171528" alt="Patch count">',
        f'  <img src="https://img.shields.io/badge/ON%20BY%20DEFAULT-{on}-16a36a?style=for-the-badge&logo=checkmarx&logoColor=white&labelColor=171528" alt="Patches on by default">',
        f'  <img src="https://img.shields.io/badge/OFF%20BY%20DEFAULT-{off}-c58b39?style=for-the-badge&logo=toggleleft&logoColor=white&labelColor=171528" alt="Patches off by default">',
    ])


def render_compatibility(manifest: dict) -> str:
    coverage = {}
    total = len(manifest["patches"])
    for patch in manifest["patches"]:
        packages = patch.get("compatiblePackages") or {}
        for package, builds in packages.items():
            for build in builds or []:
                key = (package, build)
                coverage[key] = coverage.get(key, 0) + 1
    lines = ["| Package | Gboard build | Manifest coverage |", "| --- | --- | :---: |"]
    for (package, build), count in sorted(coverage.items()):
        lines.append(f"| `{package}` | `{build}` | **{count} / {total} patches** |")
    return "\n".join(lines)


def replace_block(readme: str, start: str, end: str, block: str) -> str:
    if readme.count(start) != 1 or readme.count(end) != 1:
        raise ValueError(f"README must contain exactly one {start} / {end} marker pair")
    before, rest = readme.split(start, 1)
    _, after = rest.split(end, 1)
    return before + start + "\n" + block + "\n" + end + after

def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="fail if README block is stale")
    args = parser.parse_args()
    try:
        manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))
        readme = README.read_text(encoding="utf-8")
        generated = render_block(manifest, existing_descriptions(readme))
        generated_stats = render_stats(manifest)
        generated_compatibility = render_compatibility(manifest)
    except (OSError, json.JSONDecodeError, ValueError) as exc:
        print(f"error: {exc}", file=sys.stderr)
        return 1
    try:
        expected = replace_block(readme, START, END, generated)
        expected = replace_block(expected, STATS_START, STATS_END, generated_stats)
        expected = replace_block(expected, COMPAT_START, COMPAT_END, generated_compatibility)
    except ValueError as exc:
        print(f"error: {exc}", file=sys.stderr)
        return 1
    if args.check:
        if readme != expected:
            print("error: README feature tables are stale; run python3 tools/update-readme-features.py", file=sys.stderr)
            return 1
        print(f"ok: README features, summary badges and compatibility rows match manifest {manifest.get('version')} ({len(manifest['patches'])} patches)")
        return 0
    README.write_text(expected, encoding="utf-8", newline="\n")
    print(f"updated README feature tables, badges and compatibility from manifest {manifest.get('version')} ({len(manifest['patches'])} patches)")
    return 0

if __name__ == "__main__":
    raise SystemExit(main())
