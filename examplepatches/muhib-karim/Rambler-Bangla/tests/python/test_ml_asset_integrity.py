"""Verify pinned SHA-256 integrity across rambler_ml assets, manifest, Java constants, and Morphe patches."""
import gzip
import hashlib
import json
from pathlib import Path
import re
import unittest

ROOT = Path(__file__).resolve().parents[2]
MANIFEST = ROOT / "tests/fixtures/rambler_ml_manifest.json"
ASSETS_DIR = ROOT / "extensions/rambler-enhancements/src/main/resources/rambler_ml"
JAVA_DIR = ROOT / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"
SHARED_PATCHES_KT = ROOT / "patches/src/main/kotlin/dev/abotmaker/ramblerenhancements/patches/RamblerSharedPatches.kt"


class MlAssetIntegrityTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.manifest = json.loads(MANIFEST.read_text(encoding="utf-8"))

    def test_shipped_assets_match_manifest_sha256_and_sizes_1_to_1(self):
        entries = self.manifest["assets"]
        self.assertEqual(len(entries), 9)
        manifested = set()
        for entry in entries:
            name = entry["asset_name"]
            manifested.add(name)
            path = ASSETS_DIR / name
            self.assertTrue(path.is_file(), f"Missing asset file: {path}")
            gz_bytes = path.read_bytes()
            self.assertEqual(len(gz_bytes), entry["gz_bytes"], name)
            self.assertEqual(hashlib.sha256(gz_bytes).hexdigest(), entry["gz_sha256"], name)
            raw_bytes = gzip.decompress(gz_bytes)
            self.assertEqual(len(raw_bytes), entry["raw_bytes"], name)
            self.assertEqual(hashlib.sha256(raw_bytes).hexdigest(), entry["raw_sha256"], name)

        on_disk = {p.name for p in ASSETS_DIR.iterdir() if p.is_file()}
        self.assertEqual(on_disk, manifested)

    def test_java_data_classes_pin_exact_asset_names_and_sha256(self):
        for entry in self.manifest["assets"]:
            java_file = JAVA_DIR / f"{entry['java_class']}.java"
            self.assertTrue(java_file.is_file(), f"Missing Java data file: {java_file}")
            src = java_file.read_text(encoding="utf-8")

            m_name = re.search(rf'\b{re.escape(entry["java_asset_field"])}\s*=\s*"([^"]+)"', src)
            self.assertIsNotNone(m_name, f"{entry['java_class']}.{entry['java_asset_field']}")
            self.assertEqual(m_name.group(1), entry["asset_name"])

            m_sha = re.search(rf'\b{re.escape(entry["java_sha256_field"])}\s*=\s*"([0-9a-f]{{64}})"', src)
            self.assertIsNotNone(m_sha, f"{entry['java_class']}.{entry['java_sha256_field']}")
            self.assertEqual(m_sha.group(1), entry["gz_sha256"])

    def test_morphe_shared_patches_bundles_exact_manifested_assets(self):
        kt = SHARED_PATCHES_KT.read_text(encoding="utf-8")
        m = re.search(r"RAMBLER_ML_ASSET_NAMES\s*=\s*listOf\((.*?)\)", kt, re.S)
        self.assertIsNotNone(m, "RAMBLER_ML_ASSET_NAMES not found in RamblerSharedPatches.kt")
        bundled = set(re.findall(r'"([^"]+)"', m.group(1)))
        manifested = {e["asset_name"] for e in self.manifest["assets"]}
        self.assertEqual(bundled, manifested)


if __name__ == "__main__":
    unittest.main()
