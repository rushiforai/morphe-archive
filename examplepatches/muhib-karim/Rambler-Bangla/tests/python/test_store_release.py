#!/usr/bin/env python3
"""Store release automation contract tests."""
import json
import tempfile
import unittest
from pathlib import Path
from unittest import mock

import _test_support as ts

sync = ts.load_module("store_release_sync", "scripts/store_release_sync.py")


def sample_release(version="2.3.4", **overrides):
    apk = f"RamblerBangla-v{version}-gboard-18.5.4-arm64-v8a.apk"
    mpp = f"patches-{version}.mpp"
    release = {
        "id": 1,
        "tag_name": f"v{version}",
        "draft": False,
        "prerelease": False,
        "published_at": "2026-12-26T22:59:19Z",
        "body": "## Release\n",
        "assets": [
            {"name": apk, "browser_download_url": f"https://example.invalid/{apk}"},
            {"name": mpp, "browser_download_url": f"https://example.invalid/{mpp}"},
            {"name": "SHA256SUMS.txt", "browser_download_url": "https://example.invalid/SHA256SUMS.txt"},
        ],
    }
    release.update(overrides)
    return release


class StoreReleaseTests(unittest.TestCase):
    def test_release_asset_contract_accepts_complete_release(self):
        version, assets = sync.select_release_assets(sample_release())
        self.assertEqual(version, "2.3.4")
        self.assertEqual(assets["apk"]["name"], "RamblerBangla-v2.3.4-gboard-18.5.4-arm64-v8a.apk")
        self.assertEqual(assets["mpp"]["name"], "patches-2.3.4.mpp")
        self.assertEqual(assets["sums"]["name"], "SHA256SUMS.txt")

    def test_release_asset_contract_rejects_incomplete_or_unsafe_release(self):
        with self.assertRaises(ValueError):
            sync.select_release_assets(sample_release(prerelease=True))
        release = sample_release()
        release["assets"] = [a for a in release["assets"] if a["name"] != "patches-2.3.4.mpp"]
        with self.assertRaises(ValueError):
            sync.select_release_assets(release)
        release = sample_release()
        release["assets"].append({"name": "RamblerBangla-extra.apk"})
        with self.assertRaises(ValueError):
            sync.select_release_assets(release)

    def test_sha256sums_parser_and_digest_verification(self):
        name = "RamblerBangla-v2.3.4-gboard-18.5.4-arm64-v8a.apk"
        digest = "a" * 64
        sums = sync.parse_sha256sums(f"{digest}  {name}\n")
        self.assertEqual(sums[name], digest)
        with self.assertRaises(ValueError):
            sync.parse_sha256sums("not-a-checksum  file.apk\n")
        _, assets = sync.select_release_assets(sample_release())
        sums_text = f"{'a' * 64}  {assets['apk']['name']}\n{'b' * 64}  {assets['mpp']['name']}\n"
        with mock.patch.object(sync, "_get_text", return_value=sums_text):
            verified = sync.verify_release_digests(
                assets,
                sha256_fn=lambda url, token: "a" * 64 if url.endswith(".apk") else "b" * 64,
            )
        self.assertEqual(set(verified), {assets["apk"]["name"], assets["mpp"]["name"]})

    def test_manifest_sync_is_idempotent(self):
        with tempfile.TemporaryDirectory() as tmp:
            path = Path(tmp) / "patches-bundle.json"
            path.write_text(json.dumps({
                "created_at": "2026-01-01T00:00:00",
                "description": "Rambler Bangla v1.0.0 — test",
                "download_url": "https://example.invalid/old.mpp",
                "signature_download_url": "",
                "version": "1.0.0",
            }), encoding="utf-8")
            changed = sync.sync_manifest(path, "2.3.4", "2026-12-26T22:59:19Z", "https://example.invalid/patches-2.3.4.mpp")
            self.assertTrue(changed)
            data = json.loads(path.read_text(encoding="utf-8"))
            self.assertEqual(data["version"], "2.3.4")
            self.assertEqual(data["created_at"], "2026-12-26T22:59:19")
            self.assertEqual(data["download_url"], "https://example.invalid/patches-2.3.4.mpp")
            self.assertIn("v2.3.4", data["description"])
            self.assertFalse(sync.sync_manifest(path, "2.3.4", "2026-12-26T22:59:19Z", "https://example.invalid/patches-2.3.4.mpp"))

    def test_release_install_block_is_idempotent(self):
        _, assets = sync.select_release_assets(sample_release())
        body = sync.ensure_install_block("## Fixes\n", "muhib-karim/Rambler-Bangla", assets)
        self.assertIn("docs/assets/install-banner.png", body)
        self.assertIn("### Install options", body)
        self.assertIn(assets["apk"]["name"], body)
        self.assertIn("Obtainium", body)
        self.assertIn("Orion Store", body)
        self.assertEqual(sync.ensure_install_block(body, "muhib-karim/Rambler-Bangla", assets), body)

    def test_orion_catalog_lookup_matches_repo_and_platform(self):
        apps = [
            {"id": "other", "githubRepo": "someone/else", "platform": "Android"},
            {"id": "rambler-bangla", "githubRepo": "muhib-karim/Rambler-Bangla",
             "platform": "Android", "releaseKeyword": "RamblerBangla-"},
        ]
        self.assertEqual(sync.find_orion_entry(apps, "muhib-karim/Rambler-Bangla")["id"], "rambler-bangla")
        self.assertIsNone(sync.find_orion_entry(apps, "muhib-karim/missing"))

    def test_release_workflow_and_rule_are_present(self):
        workflow = ts.read_text(".github/workflows/store-release.yml")
        for needle in ("release:", "types: [published]", "contents: write",
                       "scripts/store_release_sync.py", "--sync", "--check-orion"):
            self.assertIn(needle, workflow)
        self.assertIn("Store distribution rule", ts.read_text("docs/RELEASING.md"))


if __name__ == "__main__":
    unittest.main()
