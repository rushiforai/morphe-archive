"""Keep a stable release's summary out of dev's CHANGELOG.md when its last preview already had the code.

Morphe Manager reads dev's changelog on the pre-release channel and main's on the stable one. A stable
section repeats the previews below it, so on dev it asks everyone who has them to patch again.

  drop     on dev after a stable release: move the section to tools/stable-notes.md
  check    in CI: fail when dev still repeats the previews
  restore  in the release workflow: put the section back for main
"""
import json
import os
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
CODE = ("patches", "extensions", "gradle", "settings.gradle.kts")


def headings(changelog):
    return re.findall(r"^## (\S+) \(\d{4}-\d{2}-\d{2}\)$", changelog, re.M)


def section(changelog, version):
    return re.search(rf"^## {re.escape(version)} \(.*?(?=^## |\Z)", changelog, re.M | re.S)


def same_code(preview, stable):
    result = subprocess.run(["git", "diff", "--quiet", f"v{preview}", f"v{stable}", "--", *CODE], cwd=ROOT)
    if result.returncode > 1:
        raise SystemExit(f"Cannot compare v{preview} with v{stable}. Fetch the tags first.")
    return result.returncode == 0


def repeated(changelog, held="", same=same_code):
    """The latest stable version, if it is listed and its last preview shipped the same patch code."""
    versions = headings(changelog)
    if held and headings(held)[0] not in versions:
        return None  # Already out, so the first stable section listed is an older release.
    stable = next((v for v in versions if "-" not in v), None)
    preview = next((v for v in versions if v.startswith(f"{stable}-dev.")), None)
    return stable if preview and same(preview, stable) else None


def drop(changelog, version):
    held = section(changelog, version)
    return changelog[:held.start()] + changelog[held.end():], held[0].strip() + "\n"


def restore(changelog, held):
    version = headings(held)[0]
    if version in headings(changelog):
        return changelog
    first_preview = re.search(rf"^## {re.escape(version)}-dev\.", changelog, re.M)
    if not first_preview:
        raise SystemExit(f"CHANGELOG.md lists no {version} preview to restore the stable notes above.")
    at = first_preview.start()
    return f"{changelog[:at]}{held.strip()}\n\n{changelog[at:]}"


def main(mode):
    path, notes = ROOT / "CHANGELOG.md", ROOT / "tools/stable-notes.md"
    changelog = path.read_text(encoding="utf-8")
    held = notes.read_text(encoding="utf-8") if notes.exists() else ""
    if mode == "restore":
        if held:
            path.write_text(restore(changelog, held), encoding="utf-8", newline="\n")
        return
    if mode == "check":
        advertised = json.loads((ROOT / "patches-bundle.json").read_text(encoding="utf-8"))["version"]
        if "-" not in advertised and os.environ.get("GITHUB_REF") != "refs/heads/dev":
            return  # main, or a change to it, keeps the stable section.
    version = repeated(changelog, held)
    if mode == "check" and version:
        raise SystemExit(f"The {version} section repeats its previews. Run: python tools/stable_changelog.py drop")
    if mode == "drop":
        if not version:
            raise SystemExit("Nothing dropped: the stable release changed patch code after its last preview, "
                             "or its section is already out.")
        changelog, held = drop(changelog, version)
        path.write_text(changelog, encoding="utf-8", newline="\n")
        notes.write_text(held, encoding="utf-8", newline="\n")
        print(f"Moved the {version} section to {notes.relative_to(ROOT)}")


if __name__ == "__main__":
    if len(sys.argv) != 2 or sys.argv[1] not in ("drop", "check", "restore"):
        raise SystemExit(__doc__)
    main(sys.argv[1])
