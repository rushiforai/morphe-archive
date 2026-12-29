#!/usr/bin/env python3
"""Verify integrity of a built Morphe .mpp patch bundle and optionally emit patches-list.json."""

from __future__ import annotations

import argparse
import hashlib
import io
import json
import os
import re
import struct
import sys
import zipfile
from datetime import datetime, timezone

# Compile-only Telegram stubs live in stubs/telegram-api; any class defined there must never be
# packaged into extension.mpe. The list is derived from the sources so it cannot drift.
STUBS_DIR = os.path.join(
    os.path.dirname(os.path.abspath(__file__)),
    os.pardir,
    "stubs",
    "telegram-api",
    "src",
    "main",
    "java",
)


def load_stub_descriptors(stubs_dir: str = STUBS_DIR) -> set[str]:
    descriptors: set[str] = set()
    if not os.path.isdir(stubs_dir):
        return descriptors
    for root, _dirs, files in os.walk(stubs_dir):
        for name in files:
            if not name.endswith(".java"):
                continue
            rel = os.path.relpath(os.path.join(root, name), stubs_dir)
            descriptors.add("L" + rel[: -len(".java")].replace(os.sep, "/") + ";")
    return descriptors


SHORT_TOP_LEVEL_RE = re.compile(r"^L[a-zA-Z0-9_]{1,3};$")


def parse_dex_classes(dex_bytes: bytes) -> list[str]:
    if len(dex_bytes) < 112 or not dex_bytes.startswith(b"dex\n"):
        raise ValueError("Invalid DEX header inside extension.mpe")

    string_ids_size, string_ids_off = struct.unpack_from("<II", dex_bytes, 56)
    type_ids_size, type_ids_off = struct.unpack_from("<II", dex_bytes, 64)
    class_defs_size, class_defs_off = struct.unpack_from("<II", dex_bytes, 96)

    def read_uleb128(pos: int) -> tuple[int, int]:
        result = 0
        shift = 0
        while True:
            b = dex_bytes[pos]
            pos += 1
            result |= (b & 0x7F) << shift
            if (b & 0x80) == 0:
                return result, pos
            shift += 7

    strings: list[str] = []
    for i in range(string_ids_size):
        str_data_off = struct.unpack_from("<I", dex_bytes, string_ids_off + i * 4)[0]
        _, pos = read_uleb128(str_data_off)
        end = dex_bytes.index(0, pos)
        strings.append(dex_bytes[pos:end].decode("utf-8", errors="replace"))

    types = [
        strings[struct.unpack_from("<I", dex_bytes, type_ids_off + i * 4)[0]]
        for i in range(type_ids_size)
    ]

    classes: list[str] = []
    for i in range(class_defs_size):
        class_idx = struct.unpack_from("<I", dex_bytes, class_defs_off + i * 32)[0]
        classes.append(types[class_idx])
    return sorted(classes)


def parse_manifest(manifest_text: str) -> dict[str, str]:
    fields: dict[str, str] = {}
    current_key: str | None = None
    for raw_line in manifest_text.splitlines():
        if not raw_line.strip():
            continue
        if raw_line.startswith(" ") and current_key is not None:
            fields[current_key] += raw_line[1:]
        elif ":" in raw_line:
            key, value = raw_line.split(":", 1)
            current_key = key.strip()
            fields[current_key] = value.strip()
    return fields


def scan_patch_descriptors(zf: zipfile.ZipFile) -> list[dict[str, object]]:
    patch_classes = sorted(
        name[:-6].replace("/", ".")
        for name in zf.namelist()
        if name.startswith("app/vibegram/patches/")
        and name.endswith("PatchKt.class")
        and "$" not in name
    )
    return [{"class": cls} for cls in patch_classes]


def main() -> int:
    parser = argparse.ArgumentParser(description="Verify a VibeGram Morphe .mpp bundle.")
    parser.add_argument("mpp_path", help="Path to patches-*.mpp")
    parser.add_argument("--expected-version", help="Expected Manifest Version value")
    parser.add_argument("--write-patches-list", help="Optional path to write patches-list.json")
    args = parser.parse_args()

    if not os.path.isfile(args.mpp_path):
        print(f"ERROR: MPP file not found: {args.mpp_path}", file=sys.stderr)
        return 1

    with open(args.mpp_path, "rb") as f:
        mpp_bytes = f.read()
    sha256 = hashlib.sha256(mpp_bytes).hexdigest()

    with zipfile.ZipFile(args.mpp_path, "r") as zf:
        names = set(zf.namelist())
        if "META-INF/MANIFEST.MF" not in names:
            print("ERROR: META-INF/MANIFEST.MF missing in MPP", file=sys.stderr)
            return 1

        manifest = parse_manifest(zf.read("META-INF/MANIFEST.MF").decode("utf-8"))
        version = manifest.get("Version", "")
        print(f"MPP: {os.path.basename(args.mpp_path)} ({len(mpp_bytes)} bytes, sha256={sha256[:16]}...)")
        print(f"Manifest Name={manifest.get('Name', '')!r} Version={version!r}")

        if args.expected_version and version != args.expected_version:
            print(
                f"ERROR: Manifest Version {version!r} != expected {args.expected_version!r}",
                file=sys.stderr,
            )
            return 1

        if "extensions/extension.mpe" not in names:
            print("ERROR: extensions/extension.mpe missing in MPP", file=sys.stderr)
            return 1

        ext_bytes = zf.read("extensions/extension.mpe")
        ext_classes: list[str] = []
        if ext_bytes.startswith(b"dex\n"):
            ext_classes.extend(parse_dex_classes(ext_bytes))
        else:
            with zipfile.ZipFile(io.BytesIO(ext_bytes), "r") as ext_zf:
                dex_names = sorted(n for n in ext_zf.namelist() if n.endswith(".dex"))
                if not dex_names:
                    print("ERROR: No .dex files inside extensions/extension.mpe", file=sys.stderr)
                    return 1
                for dn in dex_names:
                    ext_classes.extend(parse_dex_classes(ext_zf.read(dn)))

        ext_classes = sorted(set(ext_classes))
        stub_descriptors = load_stub_descriptors()
        if not stub_descriptors:
            print("ERROR: stubs/telegram-api sources not found; cannot check for stub leaks", file=sys.stderr)
            return 1
        leaked_stubs = [
            c
            for c in ext_classes
            if c.startswith("Lorg/telegram/") or c in stub_descriptors
        ]
        short_collisions = [c for c in ext_classes if SHORT_TOP_LEVEL_RE.match(c)]

        print(f"Extension DEX classes: {len(ext_classes)} (leaked_stubs={len(leaked_stubs)}, short_collisions={len(short_collisions)})")
        for c in ext_classes:
            print(f"  - {c}")

        if leaked_stubs:
            print(f"ERROR: Compile-only Telegram stubs leaked into extension.mpe: {leaked_stubs}", file=sys.stderr)
            return 1
        if short_collisions:
            print(f"ERROR: Short obfuscated top-level classes found in extension.mpe: {short_collisions}", file=sys.stderr)
            return 1

        patch_descriptors = scan_patch_descriptors(zf)
        print(f"Patch definition files: {len(patch_descriptors)}")
        for pd in patch_descriptors:
            print(f"  * {pd['class']}")

        if not patch_descriptors:
            print("ERROR: No patch definitions found in MPP", file=sys.stderr)
            return 1

        if args.write_patches_list:
            payload = {
                "bundle_name": manifest.get("Name", "VibeGram Patches"),
                "version": version or "ci",
                "generated_at": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"),
                "sha256": sha256,
                "target": {
                    "package": "org.telegram.messenger",
                    "version": "13.4.6",
                    "build": 74211,
                },
                "patch_modules": [pd["class"] for pd in patch_descriptors],
                "extension_class_count": len(ext_classes),
            }
            parent_dir = os.path.dirname(args.write_patches_list)
            if parent_dir:
                os.makedirs(parent_dir, exist_ok=True)
            with open(args.write_patches_list, "w", encoding="utf-8") as out:
                json.dump(payload, out, indent=2, ensure_ascii=False)
                out.write("\n")
            print(f"Wrote {args.write_patches_list}")

    print("MPP verification PASSED.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
