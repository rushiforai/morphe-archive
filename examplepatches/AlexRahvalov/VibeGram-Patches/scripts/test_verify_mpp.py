#!/usr/bin/env python3
"""Unit tests for scripts/verify_mpp.py (runs in CI without Android SDK or APK)."""

from __future__ import annotations

import io
import json
import os
import struct
import subprocess
import sys
import tempfile
import unittest
import zipfile

SCRIPTS_DIR = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, SCRIPTS_DIR)
import verify_mpp  # noqa: E402


def _uleb128(val: int) -> bytes:
    out = bytearray()
    while True:
        b = val & 0x7F
        val >>= 7
        if val:
            out.append(b | 0x80)
        else:
            out.append(b)
            return bytes(out)


def build_minimal_dex(class_descriptors: list[str]) -> bytes:
    """Build a minimal syntactically valid DEX header/tables for verify_mpp.parse_dex_classes."""
    strings = sorted(set(class_descriptors))
    header_size = 112
    str_count = len(strings)
    type_count = str_count
    cls_count = str_count

    string_ids_off = header_size
    type_ids_off = string_ids_off + str_count * 4
    class_defs_off = type_ids_off + type_count * 4
    data_off = class_defs_off + cls_count * 32

    str_data = bytearray()
    str_offsets = []
    for s in strings:
        str_offsets.append(data_off + len(str_data))
        raw = s.encode("utf-8")
        str_data.extend(_uleb128(len(raw)))
        str_data.extend(raw)
        str_data.append(0)

    buf = bytearray(data_off + len(str_data))
    buf[0:8] = b"dex\n035\x00"
    struct.pack_into("<I", buf, 32, len(buf))
    struct.pack_into("<I", buf, 36, header_size)
    struct.pack_into("<II", buf, 56, str_count, string_ids_off)
    struct.pack_into("<II", buf, 64, type_count, type_ids_off)
    struct.pack_into("<II", buf, 96, cls_count, class_defs_off)

    for i, off in enumerate(str_offsets):
        struct.pack_into("<I", buf, string_ids_off + i * 4, off)
        struct.pack_into("<I", buf, type_ids_off + i * 4, i)
        struct.pack_into("<I", buf, class_defs_off + i * 32, i)

    buf[data_off:] = str_data
    return bytes(buf)


def build_test_mpp(path: str, version: str, dex_classes: list[str], patch_classes: list[str]) -> None:
    dex_bytes = build_minimal_dex(dex_classes)
    mpe_buf = io.BytesIO()
    with zipfile.ZipFile(mpe_buf, "w") as mpe_zf:
        mpe_zf.writestr("classes.dex", dex_bytes)

    with zipfile.ZipFile(path, "w") as zf:
        zf.writestr(
            "META-INF/MANIFEST.MF",
            f"Manifest-Version: 1.0\nName: VibeGram Patches\nVersion: {version}\n",
        )
        zf.writestr("extensions/extension.mpe", mpe_buf.getvalue())
        for pc in patch_classes:
            zf.writestr(pc, b"\xca\xfe\xba\xbe")


class VerifyMppTests(unittest.TestCase):
    def test_valid_mpp_passes_and_writes_patches_list(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            mpp = os.path.join(tmp, "patches-1.4.0.mpp")
            out_json = os.path.join(tmp, "patches-list.json")
            build_test_mpp(
                mpp,
                "1.4.0",
                ["LVibeGramGhostMode;", "Lapp/vibegram/extension/settings/VibeGramLog;"],
                ["app/vibegram/patches/privacy/GhostModePatchKt.class"],
            )
            res = subprocess.run(
                [
                    sys.executable,
                    os.path.join(SCRIPTS_DIR, "verify_mpp.py"),
                    mpp,
                    "--expected-version",
                    "1.4.0",
                    "--write-patches-list",
                    out_json,
                ],
                capture_output=True,
                text=True,
            )
            self.assertEqual(res.returncode, 0, res.stderr)
            with open(out_json, "r", encoding="utf-8") as f:
                data = json.load(f)
            self.assertEqual(data["version"], "1.4.0")
            self.assertEqual(data["extension_class_count"], 2)
            self.assertEqual(
                data["patch_modules"],
                ["app.vibegram.patches.privacy.GhostModePatchKt"],
            )

    def test_stub_leak_fails(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            mpp = os.path.join(tmp, "patches-leak.mpp")
            build_test_mpp(
                mpp,
                "1.4.0",
                ["LVibeGramGhostMode;", "Lrd;"],
                ["app/vibegram/patches/privacy/GhostModePatchKt.class"],
            )
            res = subprocess.run(
                [sys.executable, os.path.join(SCRIPTS_DIR, "verify_mpp.py"), mpp],
                capture_output=True,
                text=True,
            )
            self.assertNotEqual(res.returncode, 0)
            self.assertIn("leaked", res.stderr)

    def test_short_obfuscated_class_collision_fails(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            mpp = os.path.join(tmp, "patches-short.mpp")
            build_test_mpp(
                mpp,
                "1.4.0",
                ["LVibeGramGhostMode;", "Laa;"],
                ["app/vibegram/patches/privacy/GhostModePatchKt.class"],
            )
            res = subprocess.run(
                [sys.executable, os.path.join(SCRIPTS_DIR, "verify_mpp.py"), mpp],
                capture_output=True,
                text=True,
            )
            self.assertNotEqual(res.returncode, 0)
            self.assertIn("Short obfuscated", res.stderr)

    def test_version_mismatch_fails(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            mpp = os.path.join(tmp, "patches-ver.mpp")
            build_test_mpp(
                mpp,
                "1.3.2",
                ["LVibeGramGhostMode;"],
                ["app/vibegram/patches/privacy/GhostModePatchKt.class"],
            )
            res = subprocess.run(
                [
                    sys.executable,
                    os.path.join(SCRIPTS_DIR, "verify_mpp.py"),
                    mpp,
                    "--expected-version",
                    "1.4.0",
                ],
                capture_output=True,
                text=True,
            )
            self.assertNotEqual(res.returncode, 0)
            self.assertIn("!=", res.stderr)


if __name__ == "__main__":
    unittest.main()
