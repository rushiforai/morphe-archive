import json
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).resolve().parent))
import write_release_notes


class WriteReleaseNotesTests(unittest.TestCase):
    def test_counts_only_translatable_settings(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            metadata = root / "metadata.json"
            summary = root / "summary.json"
            output = root / "release-notes.md"
            metadata.write_text(json.dumps({
                "version": "2.2.0-dev.1",
                "piko_branch": "dev",
                "x_targets_declared_by_upstream": ["12.50.0-prod.01"],
                "piko_version": "3.13.0-dev.2",
                "piko_commit": "4fa7bf222368241896781e23aec3280385d9fd5d",
            }), encoding="utf-8")
            summary.write_text(json.dumps({
                "manifest": {"Patcher-Version": "2.8.2"},
                "listed_patch_count": 204,
                "newx_patch_count": 55,
                "twitter_patch_count": 76,
                "instagram_patch_count": 72,
                "shared_patch_count": 1,
                "japanese_settings_strings": 573,
                "japanese_settings_translatable": 572,
                "japanese_settings_untranslated": [],
            }), encoding="utf-8")
            arguments = [
                "write_release_notes.py",
                "--metadata", str(metadata),
                "--summary", str(summary),
                "--out", str(output),
            ]
            with patch.object(sys, "argv", arguments):
                write_release_notes.main()

            notes = output.read_text(encoding="utf-8")
            self.assertIn("Piko NewX設定画面の日本語文字列: 572/572件。", notes)
            self.assertIn("合計: 204件（NewX: 55件、旧Twitter: 76件、Instagram: 72件、共通: 1件）", notes)
            self.assertIn("`dev` v3.13.0-dev.2", notes)
            self.assertNotIn("573/572", notes)


if __name__ == "__main__":
    unittest.main()
