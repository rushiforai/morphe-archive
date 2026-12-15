import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import sync_piko_upstream as sync


class SyncPikoUpstreamTests(unittest.TestCase):
    def test_tracks_stable_main(self):
        self.assertEqual(sync.UPSTREAM_BRANCH, "main")

    def test_extracts_all_patches_including_cross_package_names(self):
        source = '''{"patches":[
            {"name":"NewX: One","compatiblePackages":[{"packageName":"com.twitter.android"}]},
            {"name":"Change app icon","compatiblePackages":[{"packageName":"com.instagram.android"}]},
            {"name":"Change app icon","compatiblePackages":[{"packageName":"com.twitter.android"}]}
        ]}'''
        entries = sync.all_patch_entries(source)
        self.assertEqual(len(entries), 3)

    def test_extracts_only_newx_patches_for_x(self):
        source = '''{"patches":[
            {"name":"NewX: One","compatiblePackages":[{"packageName":"com.twitter.android"}]},
            {"name":"Instagram: One","compatiblePackages":[{"packageName":"com.instagram.android"}]},
            {"name":"Legacy X patch","compatiblePackages":[{"packageName":"com.twitter.android"}]}
        ]}'''
        entries = sync.x_patch_entries(source)
        self.assertEqual([item["name"] for item in entries], ["NewX: One"])

    def test_rejects_duplicate_resource_keys(self):
        xml = '<resources><string name="same">one</string><string name="same">two</string></resources>'
        with self.assertRaisesRegex(ValueError, "Duplicate string resource key: same"):
            sync.xml_string_map(xml)

    def test_rejects_placeholder_mismatch(self):
        with self.assertRaisesRegex(ValueError, "Placeholder mismatch for string sample"):
            sync.validate_placeholders(
                {"sample": "Hello %1$s (%2$d)"},
                {"sample": "こんにちは %1$s"},
            )

    def test_merges_existing_japanese_and_new_upstream_japanese(self):
        english = '''<resources>
            <string name="existing">Source %1$s</string>
            <string name="new">Source %1$d</string>
            <string name="brand" translatable="false">Piko %s</string>
        </resources>'''
        local = '''<resources>
            <string name="existing">既存 %1$s</string>
            <string name="removed">古い項目</string>
        </resources>'''
        upstream_japanese = '''<resources>
            <string name="existing">上流の表現 %1$s</string>
            <string name="new">新しい項目 %1$d</string>
        </resources>'''
        merged, missing = sync.merge_japanese_settings(local, english, upstream_japanese)
        result = sync.xml_string_map(merged)
        self.assertEqual(result["existing"], "既存 %1$s")
        self.assertEqual(result["new"], "新しい項目 %1$d")
        self.assertNotIn("brand", result)
        self.assertNotIn("removed", result)
        self.assertEqual(missing, [])

    def test_untranslated_setting_is_reported_but_brand_is_not(self):
        english = '''<resources>
            <string name="label">Label</string>
            <string name="brand" translatable="false">Piko %s</string>
        </resources>'''
        merged, missing = sync.merge_japanese_settings(None, english, "<resources />")
        self.assertEqual(missing, ["label"])
        self.assertEqual(sync.translatable_string_keys(english), {"label"})
        self.assertEqual(sync.xml_string_map(merged), {})

    def test_source_parity_ignores_only_tracking_and_settings_translation(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            upstream = root / "upstream"
            staged = root / "staged"
            upstream.mkdir()
            staged.mkdir()
            for directory in (upstream, staged):
                (directory / "patches").mkdir()
                (directory / sync.JAPANESE_STRINGS).parent.mkdir(parents=True)
                (directory / "patches" / "patch.kt").write_text("upstream code")
                (directory / sync.JAPANESE_STRINGS).write_text("language-specific")
            (staged / "UPSTREAM_BASE.md").write_text("local tracking record")
            sync.assert_upstream_parity(upstream, staged)
            (staged / "patches" / "patch.kt").write_text("modified patch")
            with self.assertRaisesRegex(ValueError, "differs from upstream"):
                sync.assert_upstream_parity(upstream, staged)


if __name__ == "__main__":
    unittest.main()
