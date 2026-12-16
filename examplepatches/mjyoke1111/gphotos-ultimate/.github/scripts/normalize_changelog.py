#!/usr/bin/env python3
"""Normalizes changelog bullet scopes so Morphe Manager recognizes Google Photos updates."""
import json
import re
from pathlib import Path

BULLET_RE = re.compile(r"^(\s*\*\s+)(.*)$")
SCOPE_RE = re.compile(r"^\*\*(.+?):\*\*\s*(.*)$")


def normalize_bullet(line: str) -> str:
    m = BULLET_RE.match(line)
    if not m:
        return line
    prefix, body = m.group(1), m.group(2)
    sm = SCOPE_RE.match(body)
    if not sm:
        return f"{prefix}**Google Photos:** {body.strip()}"
    scope, text = sm.group(1).strip(), sm.group(2).strip()
    low = scope.lower()
    if low in ("googlephotos", "photos", "google-photos", "google photos"):
        new_scope = "Google Photos"
    elif low.startswith(("google photos - ", "photos - ")):
        new_scope = scope
    elif low.startswith(("googlephotos - ", "google-photos - ")):
        new_scope = f"Google Photos - {scope.split('-', 1)[1].strip()}"
    else:
        new_scope = f"Google Photos - {scope.replace('-', ' ').strip().title()}"
    return f"{prefix}**{new_scope}:** {text}"


normalize_text = lambda text: "\n".join(normalize_bullet(l) for l in text.splitlines())

cl = Path("CHANGELOG.md")
if cl.exists():
    orig = cl.read_text(encoding="utf-8")
    norm = normalize_text(orig)
    if orig != norm:
        cl.write_text(norm, encoding="utf-8")
        print(f"✅ Normalized {cl}")

bj = Path("patches-bundle.json")
if bj.exists():
    data = json.loads(bj.read_text(encoding="utf-8"))
    if data.get("description") and normalize_text(data["description"]) != data["description"]:
        data["description"] = normalize_text(data["description"])
        bj.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")
        print(f"✅ Normalized {bj}")
