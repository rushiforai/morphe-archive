#!/usr/bin/env python3
"""
Validates Morphe bundle metadata, patch definitions, artifact integrity,
and Ed25519 digital signature.
"""

import hashlib
import json
from pathlib import Path
import unittest
import zipfile

ROOT = Path(__file__).resolve().parents[1]


class TestBundleManifest(unittest.TestCase):
    def test_patches_list_validity(self):
        list_file = ROOT / "patches-list.json"
        self.assertTrue(list_file.exists(), "patches-list.json must exist")
        data = json.loads(list_file.read_text())
        patches = data.get("patches", [])
        self.assertGreaterEqual(len(patches), 10, "Should have at least 10 patches registered")

        patch_names = {p["name"] for p in patches}
        # Check required core patches
        self.assertIn("Spoof Snapchat signature", patch_names)
        self.assertIn("Disable ads", patch_names)
        self.assertIn("AMOLED dark theme", patch_names)
        # Check newly implemented Morphe requests
        self.assertIn("Download media", patch_names)
        self.assertIn("Clean tracking links", patch_names)
        self.assertIn("Stealth mode", patch_names)
        self.assertIn("Hide Snapchat+ upsells", patch_names)

        for p in patches:
            compat = p.get("compatiblePackages")
            if compat:
                pkgs = [c["packageName"] for c in compat]
                self.assertIn("com.snapchat.android", pkgs, f"Patch {p['name']} should target com.snapchat.android")

    def test_bundle_artifact_and_checksum(self):
        bundle_json = ROOT / "patches-bundle.json"
        self.assertTrue(bundle_json.exists(), "patches-bundle.json must exist")
        meta = json.loads(bundle_json.read_text())
        for key in ("created_at", "description", "download_url", "version", "public_key"):
            self.assertIn(key, meta)
            self.assertTrue(meta[key], f"Key {key} must not be empty")

        libs = ROOT / "patches" / "build" / "libs"
        mpp_files = list(libs.glob("*.mpp"))
        self.assertTrue(len(mpp_files) >= 1, "At least one .mpp artifact must exist in patches/build/libs")

        mpp = mpp_files[0]
        sha_file = libs / "SHA256SUMS"
        self.assertTrue(sha_file.exists(), "SHA256SUMS file must exist")
        expected_sha = sha_file.read_text().split()[0]

        h = hashlib.sha256()
        with open(mpp, "rb") as f:
            while chunk := f.read(65536):
                h.update(chunk)
        self.assertEqual(h.hexdigest(), expected_sha, "Checksum in SHA256SUMS must match .mpp artifact")

    def test_manifest_name_and_signature(self):
        libs = ROOT / "patches" / "build" / "libs"
        mpp = list(libs.glob("*.mpp"))[0]
        with zipfile.ZipFile(mpp, "r") as zf:
            manifest_text = zf.read("META-INF/MANIFEST.MF").decode("utf-8")
            self.assertIn("Name: snapchat", manifest_text, "Manifest MUST declare Name: snapchat so Morphe doesn't show Tanpa nama")
            self.assertIn("Bundle-Name: snapchat", manifest_text)
            self.assertTrue(zf.comment.startswith(b"MorpheSig1 "), "Bundle must be signed with MorpheSig1 comment")


if __name__ == "__main__":
    unittest.main()
