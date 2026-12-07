#!/usr/bin/env python3
"""
Verify ARM64 native hex anchors against a new app version BEFORE updating patches.

Reads the live anchor definitions directly from Kotlin source files so this script
never drifts out of sync with the actual patches.

Supports passing:
  - A raw native library (`libil2cpp.so` or `libtrueaxis.so`)
  - A split APK (`split_config.arm64_v8a.apk` or `config.arm64_v8a.apk`)
  - A full bundle archive (`.xapk`, `.apkm`, `.zip`) — inspects nested split APKs in memory!

Usage:
  python3 scripts/verify-anchors.py intothedead2 path/to/new_bundle_or_libil2cpp.so
  python3 scripts/verify-anchors.py truesurf     path/to/new_bundle_or_libtrueaxis.so
"""

import io
import re
import sys
import zipfile
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent

APP_CONFIG = {
    "intothedead2": {
        "kotlin_file": REPO_ROOT / "patches/src/main/kotlin/app/intothedead2/patches/il2cpp/NativeIapStaticPatch.kt",
        "lib_path": "lib/arm64-v8a/libil2cpp.so",
    },
    "truesurf": {
        "kotlin_file": REPO_ROOT / "patches/src/main/kotlin/app/truesurf/patches/billing/FreeIapPatch.kt",
        "lib_path": "lib/arm64-v8a/libtrueaxis.so",
    },
}


def parse_kotlin_anchors(kotlin_file: Path):
    """Extract (label, find_hex, replace_hex) tuples from Kotlin source."""
    text = kotlin_file.read_text(encoding="utf-8")
    pattern = re.compile(
        r'"([^"]+)"\s+to\s*\(\s*"([0-9A-Fa-f ]+)"\s+to\s*"([0-9A-Fa-f ]+)"\s*\)',
        re.MULTILINE,
    )
    anchors = []
    for match in pattern.finditer(text):
        label, find_hex, replace_hex = match.group(1), match.group(2), match.group(3)
        anchors.append((label, bytes.fromhex(find_hex), bytes.fromhex(replace_hex)))
    return anchors


def load_native_library(target_path: Path, expected_lib_path: str) -> bytes:
    """Load the target .so bytes from a raw .so, split APK, or outer XAPK/APKM/ZIP."""
    if not target_path.exists():
        raise FileNotFoundError(f"File not found: {target_path}")

    if target_path.suffix.lower() == ".so":
        return target_path.read_bytes()

    if zipfile.is_zipfile(target_path):
        with zipfile.ZipFile(target_path, "r") as zf:
            if expected_lib_path in zf.namelist():
                print(f"Found {expected_lib_path} directly inside {target_path.name}")
                return zf.read(expected_lib_path)

            # Inspect nested split APKs (e.g. split_config.arm64_v8a.apk / config.arm64_v8a.apk)
            apk_entries = [n for n in zf.namelist() if n.lower().endswith(".apk")]
            for apk_name in apk_entries:
                apk_bytes = zf.read(apk_name)
                with zipfile.ZipFile(io.BytesIO(apk_bytes), "r") as inner:
                    if expected_lib_path in inner.namelist():
                        print(f"Found {expected_lib_path} inside nested split {apk_name}")
                        return inner.read(expected_lib_path)

    raise RuntimeError(f"Could not locate {expected_lib_path} inside {target_path}")


def find_all(data: bytes, needle: bytes):
    offsets = []
    start = 0
    while True:
        idx = data.find(needle, start)
        if idx == -1:
            break
        offsets.append(idx)
        start = idx + 1
    return offsets


def main():
    if len(sys.argv) != 3 or sys.argv[1] not in APP_CONFIG:
        print("Usage: python3 scripts/verify-anchors.py <intothedead2|truesurf> <bundle|apk|lib.so>")
        sys.exit(1)

    app_key = sys.argv[1]
    target_path = Path(sys.argv[2])
    cfg = APP_CONFIG[app_key]

    anchors = parse_kotlin_anchors(cfg["kotlin_file"])
    if not anchors:
        print(f"Error: Failed to parse anchors from {cfg['kotlin_file']}", file=sys.stderr)
        sys.exit(1)

    print(f"Loading {cfg['lib_path']} from {target_path} ...")
    so_bytes = load_native_library(target_path, cfg["lib_path"])
    print(f"Library size: {len(so_bytes):,} bytes\n")

    ok = 0
    already_patched = 0
    broken = 0

    print(f"{'Anchor':<42} {'Status':<16} {'Matches':<8} {'Offset'}")
    print("-" * 80)
    for label, find_b, repl_b in anchors:
        matches = find_all(so_bytes, find_b)
        if len(matches) == 1:
            ok += 1
            print(f"{label:<42} {'OK':<16} {1:<8} 0x{matches[0]:x}")
        elif len(matches) > 1:
            broken += 1
            offsets = ", ".join(f"0x{m:x}" for m in matches)
            print(f"{label:<42} {'AMBIGUOUS':<16} {len(matches):<8} {offsets}")
        else:
            patched_matches = find_all(so_bytes, repl_b)
            if len(patched_matches) == 1:
                already_patched += 1
                print(f"{label:<42} {'ALREADY PATCHED':<16} {1:<8} 0x{patched_matches[0]:x}")
            else:
                broken += 1
                print(f"{label:<42} {'BROKEN':<16} {0:<8} -")

    print("-" * 80)
    print(f"Summary: {ok} OK, {already_patched} already patched, {broken} broken (total {len(anchors)})")
    sys.exit(0 if broken == 0 else 2)


if __name__ == "__main__":
    main()
