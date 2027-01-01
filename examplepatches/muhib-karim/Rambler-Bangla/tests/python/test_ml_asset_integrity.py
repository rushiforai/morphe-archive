"""Verify pinned SHA-256 integrity across rambler_ml assets, manifest, Java constants, and Morphe patches."""
import gzip
import hashlib
import re
import unittest

import _test_support as ts

ASSETS_DIR = ts.ROOT / "extensions/rambler-enhancements/src/main/resources/rambler_ml"
JAVA_DIR = ts.ROOT / "extensions/rambler-enhancements/src/main/java/com/akshaykadam/pixelboard/extension/rambler"


class MlAssetIntegrityTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.manifest = ts.load_json("tests/fixtures/rambler_ml_manifest.json")

    def test_shipped_assets_match_manifest_sha256_and_sizes_1_to_1(self):
        entries = self.manifest["assets"]
        self.assertEqual(len(entries), 11)
        manifested = set()
        for entry in entries:
            name = entry["asset_name"]; manifested.add(name)
            path = ASSETS_DIR / name
            self.assertTrue(path.is_file(), f"Missing asset file: {path}")
            gz_bytes = path.read_bytes()
            self.assertEqual((len(gz_bytes), hashlib.sha256(gz_bytes).hexdigest()), (entry["gz_bytes"], entry["gz_sha256"]), name)
            raw_bytes = gzip.decompress(gz_bytes)
            self.assertEqual((len(raw_bytes), hashlib.sha256(raw_bytes).hexdigest()), (entry["raw_bytes"], entry["raw_sha256"]), name)
        self.assertEqual({p.name for p in ASSETS_DIR.iterdir() if p.is_file()}, manifested)

    def test_java_data_classes_pin_exact_asset_names_and_sha256(self):
        for e in self.manifest["assets"]:
            jf = JAVA_DIR / f"{e['java_class']}.java"
            self.assertTrue(jf.is_file(), f"Missing Java data file: {jf}")
            src = jf.read_text(encoding="utf-8")
            m_name = re.search(rf'\b{re.escape(e["java_asset_field"])}\s*=\s*"([^"]+)"', src)
            m_sha = re.search(rf'\b{re.escape(e["java_sha256_field"])}\s*=\s*"([0-9a-f]{{64}})"', src)
            self.assertIsNotNone(m_name); self.assertEqual(m_name.group(1), e["asset_name"])
            self.assertIsNotNone(m_sha); self.assertEqual(m_sha.group(1), e["gz_sha256"])

    def test_morphe_shared_patches_bundles_exact_manifested_assets(self):
        kt = ts.read_text("patches/src/main/kotlin/dev/abotmaker/ramblerenhancements/patches/RamblerSharedPatches.kt")
        m = re.search(r"RAMBLER_ML_ASSET_NAMES\s*=\s*listOf\((.*?)\)", kt, re.S)
        self.assertIsNotNone(m, "RAMBLER_ML_ASSET_NAMES not found in RamblerSharedPatches.kt")
        self.assertEqual(set(re.findall(r'"([^"]+)"', m.group(1))), {e["asset_name"] for e in self.manifest["assets"]})


if __name__ == "__main__":
    unittest.main()
