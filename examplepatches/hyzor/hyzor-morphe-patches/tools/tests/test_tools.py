import shutil
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools"))
import check_updates as cu  # noqa: E402
import download_app as da  # noqa: E402


class VersionComparisonTest(unittest.TestCase):
    def test_compare_versions_orders_numeric_and_prerelease_parts(self):
        self.assertLess(cu.compare_versions("1.2.3", "1.2.10"), 0)
        self.assertGreater(cu.compare_versions("2.0", "1.99.99"), 0)
        self.assertLess(cu.compare_versions("1.0.0-beta", "1.0.0"), 0)
        self.assertLess(cu.compare_versions("1.0.0-rc1", "1.0.0"), 0)
        self.assertEqual(cu.compare_versions("1.2.3", "1.2.3"), 0)

    def test_split_version_handles_play_version_strings(self):
        self.assertEqual(cu.split_version("4.10.38-googleplay")[0], (4, 10, 38))
        self.assertEqual(cu.split_version("90800 (9.0.8)")[0], (9, 0, 8))


class ConstantsParsingTest(unittest.TestCase):
    def test_discovers_all_supported_apps(self):
        apps = cu.discover_apps()
        self.assertEqual(len(apps), 18)
        by_folder = {app.folder: app for app in apps}
        self.assertEqual(by_folder["atvtools"].package, "dev.vodik7.atvtools")
        self.assertEqual(by_folder["atvtools"].version, "2.0.0")
        self.assertEqual(by_folder["atvtools"].min_sdk, 26)
        self.assertEqual(by_folder["symfonium"].package, "app.symfonik.music.player")
        self.assertEqual(by_folder["symfonium"].version, "16.0.0 TV")
        self.assertEqual(by_folder["symfonium"].min_sdk, 29)
        self.assertEqual(by_folder["chesscom"].package, "com.chess")
        self.assertEqual(by_folder["chesscom"].version, "4.10.38-googleplay")
        self.assertIn("6.110.2", by_folder["duolingo"].targets)
        self.assertEqual(by_folder["imdb"].min_sdk, 30)

    def test_parse_constants_ignores_commented_targets(self):
        app = cu.parse_constants(ROOT / "patches/src/main/kotlin/dev/hyzor/patches/sleep/shared/Constants.kt")
        self.assertEqual(app.package, "com.urbandroid.sleep")
        self.assertEqual(app.targets, ("20261206",))


class DownloadHelpersTest(unittest.TestCase):
    def test_validate_url_allows_only_https_on_approved_hosts(self):
        self.assertEqual(
            da.validate_url("https://apkmirror.com/uploads/?appcategory=x", ("apkmirror.com",)),
            "https://apkmirror.com/uploads/?appcategory=x",
        )
        with self.assertRaises(da.FetchError):
            da.validate_url("http://apkmirror.com/x", ("apkmirror.com",))
        with self.assertRaises(da.FetchError):
            da.validate_url("https://example.com/x", ("apkmirror.com",))
        with self.assertRaises(da.FetchError):
            da.validate_url("https://apkmirror.com:8443/x", ("apkmirror.com",))

    def test_safe_filename_rejects_path_components(self):
        self.assertEqual(da.safe_filename("app.apk"), "app.apk")
        for bad in ("", ".", "..", "../app.apk", "a/b.apk", "a\\b.apk", "a\x00b"):
            with self.assertRaises(da.SourceUnavailable):
                da.safe_filename(bad)

    def test_parse_arch_text_normalises_aliases(self):
        self.assertEqual(da.parse_arch_text("arm64_v8a + armeabi-v7a"), {"arm64-v8a", "armeabi-v7a"})
        self.assertEqual(da.parse_arch_text("universal"), set(da.ALL_ARCHES))
        self.assertEqual(da.parse_arch_text("x86_64"), {"x86_64"})

    def test_version_dir_name_normalises_spaces_to_underscores(self):
        self.assertEqual(da.version_dir_name("16.0.0 TV"), "16.0.0_TV")
        self.assertEqual(da.version_dir_name("4.10.38-googleplay"), "4.10.38-googleplay")
        with self.assertRaises(ValueError):
            da.version_dir_name("../16.0.0")

    def test_new_workdir_accepts_version_with_space(self):
        bash = shutil.which("bash")
        self.assertIsNotNone(bash)
        with tempfile.TemporaryDirectory() as tmp:
            tools_dir = Path(tmp) / "tools"
            tools_dir.mkdir()
            script = tools_dir / "new-workdir.sh"
            shutil.copy2(ROOT / "tools" / "new-workdir.sh", script)
            result = subprocess.run(  # noqa: S603 - fixed repo-local script and args
                [bash, str(script), "symfonium", "16.0.0 TV"],
                capture_output=True,
                text=True,
                check=False,
            )
            self.assertEqual(result.returncode, 0, result.stderr)
            self.assertTrue((Path(tmp) / ".tmp/symfonium/16.0.0_TV/in").is_dir())


class MirrorParsingTest(unittest.TestCase):
    def test_apkpure_page_version(self):
        body = '{"versionName": "1.2.3", "datePublished": "2026-03-01"}'
        self.assertEqual(cu.apkpure_version_from_page(body), "1.2.3")

    def test_uptodown_page_version(self):
        self.assertEqual(
            cu.uptodown_version_from_page('<div class="version">2.4.1</div>'), "2.4.1"
        )
        self.assertEqual(
            cu.uptodown_version_from_page('{"softwareVersion": "2.4.1"}'), "2.4.1"
        )

    def test_apkmirror_feed_parser(self):
        feed = """<?xml version="1.0"?>
        <rss><channel>
          <item>
            <title>App 1.2.3 beta</title>
            <link>https://www.apkmirror.com/apk/x/y/z/</link>
            <pubDate>Mon, 01 Jun 2026 10:00:00 +0000</pubDate>
          </item>
        </channel></rss>"""
        releases = cu.parse_apkmirror_feed(feed)
        self.assertEqual(len(releases), 1)
        self.assertEqual(releases[0].version, "1.2.3")
        self.assertTrue(releases[0].beta)

    def test_apkmirror_feed_parser_keeps_tv_suffix(self):
        feed = """<?xml version="1.0"?>
        <rss><channel>
          <title>Download Symfonium: Music player &amp; cast APKs for Android - APKMirror</title>
          <item>
            <title>Symfonium: Music player &#038; cast (Android TV) 16.0.0 TV by Tolriq</title>
            <link>https://www.apkmirror.com/apk/tolriq/symfonium-music-player-cast-android-tv/x/</link>
            <pubDate>Tue, 22 Dec 2026 16:47:07 +0000</pubDate>
          </item>
        </channel></rss>"""
        releases = cu.parse_apkmirror_feed(feed)
        self.assertEqual(len(releases), 1)
        self.assertEqual(releases[0].version, "16.0.0 TV")


if __name__ == "__main__":
    unittest.main()
