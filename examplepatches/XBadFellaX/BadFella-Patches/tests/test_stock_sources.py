"""Offline validation of the optional stock-input manifest, not of live mirrors."""
from datetime import date
import json
from pathlib import Path
import unittest
from urllib.parse import urlsplit

ROOT = Path(__file__).resolve().parents[1]
ABIS = {"arm64-v8a", "armeabi-v7a", "x86", "x86_64"}


class StockSourceTests(unittest.TestCase):
    def assert_public_https(self, value):
        url = urlsplit(value)
        self.assertEqual(url.scheme, "https")
        self.assertTrue(url.hostname)
        self.assertIsNone(url.username)
        self.assertIsNone(url.password)
        self.assertFalse(url.query, "Use public discovery/evidence links, not download tokens")

    def test_manifest_contract(self):
        data = json.loads((ROOT / "stock-sources.json").read_text(encoding="utf-8"))
        self.assertEqual(data["schema"], 1)
        self.assertIsInstance(data["artifacts"], list)
        seen = set()
        for item in data["artifacts"]:
            with self.subTest(package=item["package"], version=item["version"], source=item["source"]):
                self.assertRegex(item["package"], r"^[A-Za-z0-9_]+(?:\.[A-Za-z0-9_]+)+$")
                self.assertTrue(item["version"] and item["source"])
                self.assertIs(type(item["version_code"]), int)
                self.assertGreater(item["version_code"], 0)
                self.assertIn(item["format"], {"apk", "apkm", "xapk", "apks"})
                abis = item["abis"]
                self.assertIsInstance(abis, list)
                self.assertTrue(abis and set(abis) <= ABIS)
                self.assertEqual(len(abis), len(set(abis)))
                self.assert_public_https(item["release_page"])
                key = (item["package"], item["version"], item["version_code"],
                       item["source"], item["release_page"], tuple(sorted(abis)), item.get("archive_sha256"))
                self.assertNotIn(key, seen)
                seen.add(key)
                verification = item["verification"]
                self.assertIn(verification["status"], {"verified", "reported"})
                self.assertEqual(date.fromisoformat(verification["date"]).isoformat(), verification["date"])
                self.assertTrue(verification["evidence"])
                for link in verification["evidence"]:
                    self.assert_public_https(link)
                for field in ("archive_sha256", "publisher_certificate_sha256"):
                    if verification["status"] == "verified" or field in item:
                        self.assertRegex(item[field], r"^[0-9a-f]{64}$")
                if verification["status"] == "verified":
                    self.assertTrue(verification["merge_tool"])
                    self.assertIs(type(verification["original_apks_verified"]), int)
                    self.assertGreater(verification["original_apks_verified"], 0)
                if "archive_bytes" in item:
                    self.assertIs(type(item["archive_bytes"]), int)
                    self.assertGreater(item["archive_bytes"], 0)
                for library in item.get("required_native_libraries", []):
                    self.assertRegex(library, r"^lib/[^/]+/[^/]+\.so$")
                    self.assertIn(library.split("/")[1], abis)
