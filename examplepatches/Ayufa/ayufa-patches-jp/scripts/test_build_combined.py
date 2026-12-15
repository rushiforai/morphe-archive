import json
import io
import sys
import tempfile
import unittest
import zipfile
from contextlib import redirect_stdout
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
sys.path.insert(0, str(Path(__file__).resolve().parent.parent))
import build_combined as build
import verify_bundle as verify


class BuildCombinedTests(unittest.TestCase):
    def test_extracts_only_versions_declared_in_newx_compatibility(self):
        source = '''internal object Constants {
    val COMPATIBILITY_NEW_X =
        Compatibility(targets = listOf(
            AppTarget(version = "12.45.1-prod.01"),
            AppTarget(version = "12.48.1-prod.01", minSdk = 29),
        ))
    const val EXTENSION_PACKAGE = "NewX"
    val COMPATIBILITY_OLD_X = Compatibility(
        targets = listOf(AppTarget(version = "99.0.0-prod.01")),
    )
}'''
        self.assertEqual(
            build.get_declared_x_targets(source),
            ("12.45.1-prod.01", "12.48.1-prod.01"),
        )

    def test_rejects_missing_compatibility_block(self):
        with self.assertRaisesRegex(ValueError, "Could not find COMPATIBILITY_NEW_X"):
            build.get_declared_x_targets("internal object Constants { }")

    def test_translation_coverage_allows_unchanged_nontranslatable_upstream_key(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            english = root / build.ENGLISH_STRINGS
            japanese = root / build.JAPANESE_STRINGS
            english.parent.mkdir(parents=True)
            japanese.parent.mkdir(parents=True)
            english.write_text(
                '<resources><string name="label">Label</string>'
                '<string name="version" translatable="false">Piko %s</string></resources>',
                encoding="utf-8",
            )
            japanese.write_text(
                '<resources><string name="label">ラベル</string>'
                '<string name="version" translatable="false">Piko %s</string></resources>',
                encoding="utf-8",
            )
            with redirect_stdout(io.StringIO()):
                build.report_translation_coverage(root)
            japanese.write_text(
                '<resources><string name="label">ラベル</string>'
                '<string name="version" translatable="false">Piko版 %s</string></resources>',
                encoding="utf-8",
            )
            with self.assertRaisesRegex(ValueError, "Non-translatable settings differ"):
                build.report_translation_coverage(root)

    def test_preserves_all_piko_modules_in_temporary_build_tree(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            source = root / "source"
            destination = root / "build"
            paths = [
                "patches/src/main/kotlin/app/crimera/patches/newx/NewX.kt",
                "patches/src/main/kotlin/app/crimera/patches/instagram/Instagram.kt",
                "patches/src/main/kotlin/app/crimera/patches/twitter/Twitter.kt",
                "patches/src/main/kotlin/app/morphe/patches/all/misc/updates/UpdatePatch.kt",
                "patches/src/test/kotlin/app/crimera/patches/instagram/OriginalSignersPatchTest.kt",
                "patches/src/test/kotlin/app/crimera/patches/newx/NewXPatchTest.kt",
                "patches/src/main/resources/addresources/values/newx/strings.xml",
                "patches/src/main/resources/addresources/values/shared/strings.xml",
                "patches/src/main/resources/addresources/values/instagram/strings.xml",
                "patches/src/main/resources/addresources/values/twitter/strings.xml",
                "patches/src/main/resources/addresources/values/twitter-bring-back/strings.xml",
                "patches/src/main/resources/newx/settings/icon.xml",
                "patches/src/main/resources/instagram/settings/icon.xml",
                "patches/src/main/resources/twitter/settings/icon.xml",
                "extensions/newx/source.txt",
                "extensions/shared/source.txt",
                "extensions/all/change-version-code/source.txt",
                "extensions/instagram/source.txt",
                "extensions/twitter/source.txt",
                "patches-list.json",
            ]
            for relative in paths:
                target = source / relative
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_text(relative, encoding="utf-8")
            previous = build.PIKO_SOURCES
            build.PIKO_SOURCES = source
            try:
                build.prepare_build_tree(destination)
            finally:
                build.PIKO_SOURCES = previous

            for relative in paths:
                if relative == "patches-list.json":
                    self.assertFalse((destination / relative).exists(), relative)
                else:
                    self.assertTrue((destination / relative).is_file(), relative)
                    self.assertEqual((destination / relative).read_text(encoding="utf-8"), relative)
            self.assertTrue((source / "patches-list.json").is_file())


class VerifyBundleTests(unittest.TestCase):
    def _write_list(self, path: Path, description: str) -> None:
        entry = {
            "name": "NewX: Example",
            "description": description,
            "compatiblePackages": [{
                "packageName": "com.twitter.android",
                "targets": [{"version": "12.48.1-prod.01"}],
            }],
        }
        path.write_text(json.dumps({"patches": [entry]}), encoding="utf-8")

    def test_inventory_matches_all_upstream_patches_including_shared_names(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            upstream = root / "upstream.json"
            built = root / "built.json"
            entries = [
                {
                    "name": "NewX: Example",
                    "description": "Upstream description",
                    "compatiblePackages": [{
                        "packageName": "com.twitter.android",
                        "targets": [{"version": "12.50.0-prod.01"}],
                    }],
                },
                {
                    "name": "Change app icon",
                    "description": "Twitter icon",
                    "compatiblePackages": [{
                        "packageName": "com.twitter.android",
                        "targets": [{"version": "12.19.1-release.0"}],
                    }],
                },
                {
                    "name": "Change app icon",
                    "description": "Instagram icon",
                    "compatiblePackages": [{
                        "packageName": "com.instagram.android",
                        "targets": [{"version": "458.0.0.58.163"}],
                    }],
                },
                {
                    "name": "Disable Play Store updates",
                    "description": "Shared update blocker",
                    "compatiblePackages": [
                        {"packageName": "com.twitter.android", "targets": []},
                        {"packageName": "com.instagram.android", "targets": []},
                    ],
                },
            ]
            upstream.write_text(json.dumps({"patches": entries}), encoding="utf-8")
            built.write_text(json.dumps({"patches": entries}), encoding="utf-8")
            failures = []
            summary = {}
            dex = b"NewX: Example Change app icon Disable Play Store updates"
            verify.verify_patch_inventory(dex, built, upstream, failures, summary)
            self.assertEqual(failures, [])
            self.assertEqual(summary["listed_patch_count"], 4)
            self.assertEqual(summary["newx_patch_count"], 1)
            self.assertEqual(summary["twitter_patch_count"], 1)
            self.assertEqual(summary["instagram_patch_count"], 1)
            self.assertEqual(summary["shared_patch_count"], 1)

    def test_inventory_rejects_description_drift(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            upstream = root / "upstream.json"
            built = root / "built.json"
            self._write_list(upstream, "Upstream description")
            self._write_list(built, "Changed locally")
            failures = []
            with redirect_stdout(io.StringIO()):
                verify.verify_patch_inventory(
                    b"NewX: Example", built, upstream, failures, {}
                )
            self.assertTrue(any("differs from upstream" in failure for failure in failures))

    def test_japanese_resource_matches_source_and_placeholders(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            source = root / "source"
            english = source / "patches/src/main/resources/addresources/values/newx/strings.xml"
            japanese = source / "patches/src/main/resources/addresources/values-ja-rJP/newx/strings.xml"
            english.parent.mkdir(parents=True)
            japanese.parent.mkdir(parents=True)
            english.write_text(
                '<resources><string name="label">Value %1$s</string>'
                '<string name="version" translatable="false">Piko %s</string></resources>',
                encoding="utf-8",
            )
            japanese.write_text(
                '<resources><string name="label">値 %1$s</string>'
                '<string name="version" translatable="false">Piko %s</string></resources>',
                encoding="utf-8",
            )
            bundle = root / "bundle.mpp"
            with zipfile.ZipFile(bundle, "w") as archive:
                archive.writestr(verify.JA_STRINGS_ENTRY, japanese.read_text(encoding="utf-8"))
            failures = []
            summary = {}
            with zipfile.ZipFile(bundle) as archive:
                verify.verify_settings(archive, failures, summary, source)
            self.assertEqual(failures, [])
            self.assertEqual(summary["japanese_settings_strings"], 2)
            self.assertEqual(summary["japanese_settings_translatable"], 1)

    def test_japanese_resource_cannot_translate_nontranslatable_setting(self):
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            source = root / "source"
            english = source / "patches/src/main/resources/addresources/values/newx/strings.xml"
            japanese = source / "patches/src/main/resources/addresources/values-ja-rJP/newx/strings.xml"
            english.parent.mkdir(parents=True)
            japanese.parent.mkdir(parents=True)
            english.write_text(
                '<resources><string name="version" translatable="false">Piko %s</string></resources>',
                encoding="utf-8",
            )
            japanese.write_text(
                '<resources><string name="version" translatable="false">Piko版 %s</string></resources>',
                encoding="utf-8",
            )
            bundle = root / "bundle.mpp"
            with zipfile.ZipFile(bundle, "w") as archive:
                archive.writestr(verify.JA_STRINGS_ENTRY, japanese.read_text(encoding="utf-8"))
            failures = []
            with zipfile.ZipFile(bundle) as archive:
                verify.verify_settings(archive, failures, {}, source)
            self.assertTrue(any("Non-translatable" in failure for failure in failures))


if __name__ == "__main__":
    unittest.main()
