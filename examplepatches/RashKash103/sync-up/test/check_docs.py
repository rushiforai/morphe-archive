# /// script
# requires-python = ">=3.10"
# dependencies = ["pyyaml"]
# ///
"""Fails where a patch has no detailed page: neither its own `docs/patches/<anchor>.md` nor an
entry under the README's "What the patches do" (which the pages are replacing).

The documentation site is written from that section and from `patches-list.json`, so a patch
missing from the section is a patch whose page says nothing but its one-line description. The
anchor is the patch's name in lower case with words joined by hyphens, as the README writes it:

    - <a name="label-ai-pictures"></a>**Label AI pictures** — ...

It also reads the settings each page's front matter names against `docs/settings-list.json`,
which is read out of a patched APK by `docs/site/settings_from_apk.py`: a screen or a key that
no longer exists fails, and every setting no page describes yet is counted. Pass `--settings` to
list those, and `--strict` to fail on them once every page is written.

    uv run test/check_docs.py [--settings] [--strict]
"""

import json
import re
import sys
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parents[1]


def slug(text: str) -> str:
    return re.sub(r"[^a-z0-9]+", "-", re.sub(r"['’]", "", text.lower())).strip("-")


def main() -> int:
    readme = (ROOT / "README.md").read_text(encoding="utf-8")
    patches = json.loads((ROOT / "patches-list.json").read_text(encoding="utf-8"))["patches"]
    written = set(re.findall(r'^- <a name="([^"]+)"></a>', readme, flags=re.M))
    pages = {page.stem for page in (ROOT / "docs" / "patches").glob("*.md")}
    named = {slug(p["name"]) for p in patches}
    missing = sorted(p["name"] for p in patches
                     if slug(p["name"]) not in written | pages)
    stale = sorted(written - named)
    for page in sorted(pages - named):
        print(f"stale: docs/patches/{page}.md is for no patch in patches-list.json")
    for page in sorted(pages & named):
        text = (ROOT / "docs" / "patches" / f"{page}.md").read_text(encoding="utf-8")
        said = re.search(r"^patch:\s*(.+)$", text, flags=re.M)
        if not said or slug(said.group(1)) != page:
            print(f"wrong: docs/patches/{page}.md must say `patch: <the patch's name>` at the top")
            stale.append(page)
    for name in missing:
        print(f'missing: "{name}" has no entry; add `- <a name="{slug(name)}"></a>'
              f'**{name}** — ...` under its category in the README')
    for anchor in stale:
        print(f"stale: the README has an entry `{anchor}` for no patch in patches-list.json")
    broken, undescribed = settings_coverage(pages & named)
    if missing or stale or broken or ("--strict" in sys.argv and undescribed):
        return 1
    print(f"ok: all {len(patches)} patches have a detailed entry")
    return 0


def sync_screens() -> set[str]:
    """Sync's own settings screens, by the names the root of its settings gives them. A screen
    of the bundle's own is reached through a row whose title can differ from the screen's."""
    import importlib.util

    spec = importlib.util.spec_from_file_location(
        "settings_from_apk", ROOT / "docs" / "site" / "settings_from_apk.py")
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return set(module.SCREENS.values()) - {"Settings"}


def settings_coverage(pages: set[str]) -> tuple[int, list[dict]]:
    """Checks what each page says it covers, and returns how many references were broken and
    the settings no page describes."""
    listed = ROOT / "docs" / "settings-list.json"
    if not listed.exists():
        print("note: no docs/settings-list.json; run docs/site/settings_from_apk.py")
        return 0, []
    settings = json.loads(listed.read_text(encoding="utf-8"))
    screens = {row["screen"] for row in settings}
    keys = {row["key"] for row in settings}
    covered: set[str] = set()
    broken = 0
    files = [ROOT / "docs" / "patches" / f"{page}.md" for page in sorted(pages)]
    files += sorted((ROOT / "docs" / "categories").glob("*.md"))
    by_key = {row["key"]: row for row in settings}
    for file in files:
        page = file.relative_to(ROOT)
        text = file.read_text(encoding="utf-8")
        if not text.startswith("---"):
            continue
        front = yaml.safe_load(text.split("---", 2)[1]) or {}
        for entry in front.get("settings") or []:
            if "screen" in entry:
                if entry["screen"] not in screens:
                    print(f"wrong: {page} names a screen "
                          f"\"{entry['screen']}\" that holds none of our settings")
                    broken += 1
                covered |= {r["key"] for r in settings if r["screen"] == entry["screen"]}
            elif entry.get("key") not in keys:
                print(f"wrong: {page} names {entry.get('key')}, "
                      f"which is no setting")
                broken += 1
            else:
                covered.add(entry["key"])
            # A path into the settings has to name the screen the row is really on.
            where = entry.get("where", "")
            screen = (by_key.get(entry.get("key")) or {}).get("screen") or entry.get("screen")
            if (where.startswith("Settings >") and screen in sync_screens()
                    and not where.startswith(f"Settings > {screen}")
                    and f"> {screen}" not in where):
                print(f"wrong: {page} says {entry.get('key') or screen} is under "
                      f"\"{where}\", but its screen is \"{screen}\"")
                broken += 1
        for key in list(front.get("notes") or {}) + list(front.get("defaults") or {}):
            if key not in covered:
                print(f"wrong: {page} has a note on {key}, "
                      f"which the page does not cover")
                broken += 1
    # Rows that lead somewhere rather than set anything: the credits and the documentation.
    credits = {"sync_up_credit", "sync_up_repository", "sync_up_version",
               "sync_up_documentation", "sync_up_documentation_page"}
    undescribed = [row for row in settings if row["key"] not in covered | credits]
    print(f"settings: {len(settings) - len(undescribed)} of {len(settings)} described "
          f"on a patch's page")
    if "--settings" in sys.argv:
        for row in undescribed:
            print(f"  undescribed: {row['key']} ({row['screen']} > {row['title']})")
    return broken, undescribed


if __name__ == "__main__":
    sys.exit(main())
