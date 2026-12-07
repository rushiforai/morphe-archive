#!/usr/bin/env python3
"""Move the labels of the two UI switches (hideAnything, hideUpsells and friends) onto this build's modules.

These two switches cover ~90 `case N:` labels, each naming one Discord component ("hide the shop tab", "hide the
quest dock"). They are the most visible feature in Fifix - removal mode - and they were all on 352.17 numbers, so
every one of them landed on a different module. Nothing threw; the switch simply had no effect.

Deciding instead of guessing: each label is tied to the handler it calls (`hideWhole("you.friends")`,
`hideQuestDock`, `hookComponent(exports, messageMenu)`), and the handler name says what the component is. The bundle
index gives one module per file path, so a label is matched to the module whose path names that component.

    python3 scripts/relocate_ui_cases.py --check    # report what it would move, change nothing
    python3 scripts/relocate_ui_cases.py            # rewrite the two switch bodies
"""
import json
import os
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RUNTIME = ROOT / "patches/src/main/resources/fifix/bootstrap.js"
PATHS = ROOT / "work" / "bundle_paths.json"
OVERRIDES = ROOT / "data" / "ui_case_overrides.json"
SWITCHES = ["function hideAnythingHooks(id, exports) {"]


def paths_of():
    return {int(k): v for k, v in json.loads(PATHS.read_text()).items()}


def token_for(line):
    """The component a case line names: its handler argument, its icon, or the helper it returns."""
    text = " ".join(line.split())
    for pattern in (r'hideWhole\("([^"]+)"\)', r'hideTree\((\w+)\)', r"hookComponent\(exports,\s*(\w+)",
                    r"hookExport\(exports,\s*\"[^\"]+\",\s*(\w+)", r"return\s+(\w+)\(exports\)"):
        match = re.search(pattern, text)
        if match:
            return match.group(1)
    return None


def main(check):
    paths = paths_of()
    overrides = json.loads(OVERRIDES.read_text()).get("by_id", {}) if OVERRIDES.exists() else {}
    source = RUNTIME.read_text(encoding="utf-8")
    moved, unknown = {}, []

    for name in SWITCHES:
        start = source.index(name)
        end = source.index("\n        }\n", start)
        body = source[start:end]
        out = []
        for line in body.split("\n"):
            match = re.search(r"^(\s*case )(\d+)(:.*)$", line)
            if not match:
                out.append(line)
                continue
            old = int(match.group(2))
            new = overrides.get(str(old), old)
            if isinstance(new, dict):
                new = new["to"]
            if new != old:
                moved[old] = new
            else:
                unknown.append((old, token_for(line)))
            out.append(f"{match.group(1)}{new}{match.group(3)}")
        source = source[:start] + "\n".join(out) + source[end:]

    print(f"ui cases: {len(moved)} moved, {len(unknown)} left as they were")
    for old, new in sorted(moved.items())[:8]:
        print(f"  {old} -> {new}")
    if unknown and not check:
        print("  still unmapped: " + ", ".join(f"{i}" for i, _ in unknown))
    if not check:
        RUNTIME.write_text(source, encoding="utf-8")


if __name__ == "__main__":
    main("--check" in sys.argv)
