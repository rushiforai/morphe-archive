#!/usr/bin/env python3
"""Build the bundled Penguin Lila theme pack and update its catalog entry.

Each directory under themes/ becomes one inner theme archive. The archives use fixed
timestamps and sorted entries, so the same sources always produce the same pack and
SHA-256. Run from any directory after editing a theme.
"""
import hashlib
import io
import json
import re
import zipfile
from pathlib import Path

TOOL_DIR = Path(__file__).resolve().parent
REPOSITORY = TOOL_DIR.parents[1]
RESOURCES = REPOSITORY / "patches/src/main/resources/custom-theme-assets"
PACK_FILE = RESOURCES / "packs/penguin-lila.zip"
CATALOG_FILE = RESOURCES / "catalog.json"
PACK_NAME = "Penguin Lila"
FIXED_TIME = (1980, 1, 1, 0, 0, 0)
PACKS_OPENING = '"packs":  [\n'
# The catalog keeps its generated formatting; only this pack's own block is rewritten.
EXISTING_BLOCK = re.compile(r'\{\n    "name": "Penguin Lila",\n.*?\n\},\n', re.DOTALL)


def deterministic_zip(files):
    buffer = io.BytesIO()
    with zipfile.ZipFile(buffer, "w") as archive:
        for name, data in sorted(files.items()):
            info = zipfile.ZipInfo(name, FIXED_TIME)
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            archive.writestr(info, data)
    return buffer.getvalue()


def main():
    theme_dirs = sorted(path for path in (TOOL_DIR / "themes").iterdir() if path.is_dir())
    inner_archives = {}
    themes = []
    for theme_dir in theme_dirs:
        files = {path.name: path.read_bytes() for path in theme_dir.iterdir() if path.is_file()}
        entry = theme_dir.name + ".zip"
        inner_archives[entry] = deterministic_zip(files)
        themes.append({"name": theme_dir.name, "entry": entry, "preview": None, "preferKeyBorder": True})
    pack = deterministic_zip(inner_archives)
    PACK_FILE.parent.mkdir(parents=True, exist_ok=True)
    PACK_FILE.write_bytes(pack)

    entry = {
        "name": PACK_NAME,
        "author": "Penguin Patches",
        "fileName": PACK_FILE.name,
        "asset": "gboard-custom-themes/packs/" + PACK_FILE.name,
        "sha256": hashlib.sha256(pack).hexdigest(),
        "bytes": len(pack),
        "themes": themes,
    }
    block = json.dumps(entry, ensure_ascii=False, indent=4) + ",\n"
    catalog = CATALOG_FILE.read_text(encoding="utf-8")
    catalog, replaced = EXISTING_BLOCK.subn(lambda match: block, catalog)
    if replaced == 0:
        if catalog.count(PACKS_OPENING) != 1:
            raise SystemExit("Cannot locate the packs list in catalog.json")
        catalog = catalog.replace(PACKS_OPENING, PACKS_OPENING + block)
    packs = json.loads(catalog)["packs"]
    if [pack["name"] for pack in packs].count(PACK_NAME) != 1:
        raise SystemExit("catalog.json must contain exactly one Penguin Lila pack")
    CATALOG_FILE.write_text(catalog, encoding="utf-8")
    print(f"{PACK_FILE.relative_to(REPOSITORY)}: {len(pack)} bytes, sha256 {entry['sha256']}")


if __name__ == "__main__":
    main()
