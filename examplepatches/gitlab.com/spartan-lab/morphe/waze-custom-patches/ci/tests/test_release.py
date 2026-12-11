import hashlib
import io
import os
import json
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch
from urllib.error import HTTPError
from bs4 import BeautifulSoup

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import gitlab_api
import upstream
import publish

GITLAB = {"CI_API_V4_URL": "https://gitlab.example/api/v4", "CI_PROJECT_ID": "7", "WAZE_CI_TOKEN": "test",
          "CI_PROJECT_URL": "https://gitlab.example/group/repo"}


class FakeResponse(io.BytesIO):
    def __init__(self, value, next_page=False):
        super().__init__(json.dumps(value).encode())
        self.headers = {"Link": '<https://gitlab.example/next>; rel="next"'} if next_page else {}

    def __enter__(self):
        return self

    def __exit__(self, *exc):
        return False


def html(value):
    return BeautifulSoup(value, "html.parser")


class DiscoveryTests(unittest.TestCase):
    listing = html('<h5 class="appRowTitle"><a href="/apk/waze/waze-5-25-0-0-release/">Waze 5.25.0.0</a></h5>')

    def test_prefers_arm64_and_captures_identity(self):
        variants = html('''<div class="table-row">5.25.0.0 BUNDLE 33 S 1030800 arm64-v8a + armeabi-v7a
          <a href="/universal-android-apk-download/">5.25.0.0</a></div>
          <div class="table-row">5.25.0.0 BUNDLE 27 S 1030800 arm64-v8a
          <a href="/arm64-android-apk-download/">5.25.0.0</a></div>''')
        with patch.object(upstream, "page", side_effect=[self.listing, variants]):
            result = upstream.discover(None)
        self.assertEqual(result["tag"], f"waze-5.25.0.0-1030800-patches-{upstream.BUNDLE_SERIES}")
        self.assertTrue(result["variant_url"].endswith('/arm64-android-apk-download/'))
        self.assertEqual(result["extension"], ".apkm")

    def test_never_falls_back_when_latest_has_no_arm64(self):
        with patch.object(upstream, "page", side_effect=[self.listing, html('<div>armeabi-v7a</div>')]):
            with self.assertRaisesRegex(ValueError, "no ARM64"):
                upstream.discover(None)

    def test_auth_and_rate_limit_errors_do_not_trigger_builds(self):
        for status in [401, 403, 404, 429, 500]:
            with patch.dict(os.environ, GITLAB), patch.object(gitlab_api.time, "sleep"), patch.object(
                    gitlab_api, "urlopen", side_effect=HTTPError('', status, '', {}, None)):
                with self.assertRaises(HTTPError):
                    upstream.published_waze_releases()

def waze(version="5.24.90.901", code=1030734, series="1.15"):
    return {"version": version, "version_code": code,
            "tag": f"waze-{version}-{code}-patches-{series}"}


class ReleaseGateTests(unittest.TestCase):
    def test_fixture_plan_is_explicit_pinned_and_never_publishes(self):
        with self.assertRaisesRegex(ValueError, "requires --force"):
            upstream.fixture_plan("5.28.90.901")
        for version in ("../untrusted", "99.0.0.0", "5.15.5.0"):
            with self.assertRaises(ValueError):
                upstream.fixture_plan(version, force=True)
        metadata = upstream.fixture_plan("5.28.90.901", force=True)
        self.assertFalse(metadata["publish"])
        self.assertFalse(metadata["skip"])
        self.assertEqual(metadata["source_tag"], "")
        self.assertEqual(metadata["version_code"], 1030756)

    def test_fixture_check_never_contacts_live_discovery(self):
        with tempfile.TemporaryDirectory() as directory, patch.object(upstream, "discover") as discover, patch.object(
                upstream, "published_waze_releases") as releases:
            output = Path(directory) / "upstream.json"
            with patch.object(sys, "argv", ["upstream.py", "check", "--force", "--fixture-version", "5.28.90.901", "--metadata", str(output)]):
                upstream.main()
            discover.assert_not_called()
            releases.assert_not_called()
            self.assertFalse(json.loads(output.read_text())["publish"])

    def test_fixture_download_rechecks_identity_and_publication_flags(self):
        import build
        metadata = upstream.fixture_plan("5.28.90.901", force=True)
        destination = Path("unused.apkm")
        with patch.object(build, "fetch_fixture") as fetch:
            upstream.download_fixture(metadata, destination)
            self.assertEqual(fetch.call_args.args[0]["sha256"], metadata["fixture_sha256"])
            self.assertEqual(fetch.call_args.args[1], destination)
            for key, value in {"publish": True, "source_tag": "unexpected", "version_code": 1,
                               "fixture_url": "https://example.invalid/app.apkm", "fixture_sha256": "0" * 64}.items():
                with self.subTest(key=key), self.assertRaisesRegex(ValueError, "metadata changed"):
                    upstream.download_fixture({**metadata, key: value}, destination)
            self.assertEqual(fetch.call_count, 1)

    def test_version_gate_ignores_patch_series_and_compares_numbers(self):
        baseline = waze()
        for candidate, expected in [
            (waze(), False),
            (waze(series="1.99"), False),
            (waze("5.24.5.0", 1030732), False),
            (waze("5.24.5.0", 1030900), False),
            (waze("5.25.0.0", 1030734), False),
            (waze("5.25.0.0", 1030800), True),
            (waze("5.24.90.901", 1030735), True),
            (waze("5.100.0.0", 1030900), True),
            (waze("5.9.0.0", 1030900), False),
        ]:
            with self.subTest(candidate=candidate):
                plan = upstream.release_plan(candidate, [baseline])
                self.assertEqual(plan["publish"], expected)
                self.assertEqual(plan["skip"], not expected)
                self.assertEqual(plan["source_tag"], candidate["tag"] if expected else baseline["tag"])

    def test_no_release_allows_initial_build_or_retry_after_failure(self):
        plan = upstream.release_plan(waze(), [])
        self.assertTrue(plan["publish"])
        self.assertFalse(plan["skip"])

    def test_uses_highest_waze_build_not_most_recent_publication(self):
        releases = [waze("5.24.5.0", 1030732, "1.99"), waze(), waze(series="1.14")]
        plan = upstream.release_plan(waze(series="2.0"), releases)
        self.assertTrue(plan["skip"])
        self.assertEqual(plan["source_tag"], releases[1]["tag"])

    def test_force_only_builds_artifacts_for_existing_new_and_first_versions(self):
        for candidate, releases in [(waze(), [waze()]),
                                    (waze("5.25.0.0", 1030800), [waze()]), (waze(), [])]:
            with self.subTest(candidate=candidate, releases=releases):
                plan = upstream.release_plan(candidate, releases, force=True)
                self.assertFalse(plan["skip"])
                self.assertFalse(plan["publish"])
                self.assertEqual(plan["source_tag"], releases[0]["tag"] if releases else "")

    def test_paginates_and_ignores_upcoming_but_counts_legacy_tags(self):
        first = [{"tag_name": "unrelated"}] * 98 + [
            {"tag_name": "ci-compatibility-fixtures-v1"},
            {"tag_name": waze("6.0.0.0", 2000000)["tag"], "upcoming_release": True}]
        second = [{"tag_name": "waze-5.24.5.0-1030732"}, {"tag_name": waze()["tag"]}]
        with patch.dict(os.environ, GITLAB), patch.object(
                gitlab_api, "urlopen", side_effect=[FakeResponse(first, True), FakeResponse(second)]) as api:
            releases = upstream.published_waze_releases()
        self.assertEqual([x["version_code"] for x in releases], [1030732, 1030734])
        self.assertIn("page=2", api.call_args_list[1].args[0].full_url)
        self.assertEqual(api.call_args_list[1].args[0].get_header("Private-token"), "test")
        self.assertTrue(upstream.release_plan(waze(), releases)["skip"])
        self.assertEqual(upstream.release_plan(waze(), releases)["source_tag"], waze()["tag"])

    def test_upcoming_release_does_not_block_retry(self):
        upcoming = [{"tag_name": waze()["tag"], "upcoming_release": True}]
        with patch.dict(os.environ, GITLAB), patch.object(
                gitlab_api, "urlopen", return_value=FakeResponse(upcoming)):
            releases = upstream.published_waze_releases()
        self.assertEqual(releases, [])
        self.assertTrue(upstream.release_plan(waze(), releases)["publish"])

    def test_unrecognised_published_waze_tag_stops_check(self):
        with patch.dict(os.environ, GITLAB), patch.object(
                gitlab_api, "urlopen", return_value=FakeResponse([{"tag_name": "waze-changed-format"}])):
            with self.assertRaisesRegex(ValueError, "Cannot determine"):
                upstream.published_waze_releases()

    def test_check_outputs_skip_and_existing_source_tag_for_new_patch_series(self):
        with tempfile.TemporaryDirectory() as directory:
            metadata = Path(directory) / "upstream.json"
            with patch.object(sys, "argv", ["upstream.py", "check", "--metadata", str(metadata)]), \
                    patch.object(upstream, "discover", return_value=waze(series="1.99")), \
                    patch.object(upstream, "published_waze_releases", return_value=[waze()]), \
                    patch("sys.stdout", new_callable=io.StringIO):
                upstream.main()
            fields = json.loads(metadata.read_text())
            self.assertTrue(fields["skip"])
            self.assertFalse(fields["publish"])
            self.assertEqual(fields["source_tag"], waze()["tag"])

    def test_publisher_rechecks_history_before_uploading_changed_patch_series(self):
        info = {**waze(series="1.99"), "publish": True}
        with patch.dict(publish.os.environ, RELEASE_TAG=info["tag"]), \
                patch.object(Path, "read_text", return_value=json.dumps(info)), \
                patch.object(publish, "published_waze_releases", return_value=[waze()]) as history, \
                patch.object(publish, "gitlab_api") as api, patch("sys.stdout", new_callable=io.StringIO):
            publish.main()
        history.assert_called_once()
        self.assertEqual(api.mock_calls, [])

    def test_publisher_cannot_publish_forced_or_unchecked_build(self):
        for flag in [{"publish": False}, {}]:
            info = {**waze(), **flag}
            with patch.dict(publish.os.environ, RELEASE_TAG=info["tag"]), \
                    patch.object(Path, "read_text", return_value=json.dumps(info)), \
                    patch.object(publish, "published_waze_releases") as history, \
                    patch.object(publish, "gitlab_api") as api, patch("sys.stdout", new_callable=io.StringIO):
                publish.main()
            history.assert_not_called()
            self.assertEqual(api.mock_calls, [])

    def test_publisher_uploads_everything_before_creating_the_release(self):
        info = {**waze("5.25.0.0", 1030800), "publish": True, "extension": ".apkm",
                "bundle_version": "1.15.1030800", "source_commit": "abc123", "variant_url": "https://example.com"}
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory) / "dist/nightly"
            root.mkdir(parents=True)
            (Path(directory) / "build").mkdir()
            names = ["waze-5.25.0.0-original-arm64.apkm", "waze-5.25.0.0-patched-arm64.apk",
                     "waze-theme-selector-1.15.1030800.mpp", "SHA256SUMS.txt", "patch-report.json", "native-profile.json"]
            for name in names:
                (root / name).write_bytes(name.encode())
            (root / "build-info.json").write_text(json.dumps(info))
            digests = {name: hashlib.sha256(name.encode()).hexdigest() for name in names}
            digests["build-info.json"] = hashlib.sha256((root / "build-info.json").read_bytes()).hexdigest()
            order = []
            cwd = Path.cwd()
            try:
                os.chdir(directory)
                with patch.dict(publish.os.environ, {**GITLAB, "RELEASE_TAG": info["tag"]}), \
                        patch.object(publish, "published_waze_releases", return_value=[waze()]), \
                        patch.object(gitlab_api, "package_files", return_value={"SHA256SUMS.txt": {"sha256": digests["SHA256SUMS.txt"]}}), \
                        patch.object(gitlab_api, "upload", side_effect=lambda pkg, tag, path: order.append(("upload", Path(path).name)) or digests[Path(path).name]), \
                        patch.object(gitlab_api, "release", return_value=None), \
                        patch.object(gitlab_api, "create_release", side_effect=lambda *a: order.append(("release", a))), \
                        patch("sys.stdout", new_callable=io.StringIO):
                    publish.main()
            finally:
                os.chdir(cwd)
        uploads = [name for kind, name in order if kind == "upload"]
        self.assertNotIn("SHA256SUMS.txt", uploads)  # already stored with the same digest
        self.assertEqual(len(uploads), 6)
        self.assertEqual(order[-1][0], "release")
        tag, ref, title, notes, links = order[-1][1]
        self.assertEqual((tag, ref), (info["tag"], "abc123"))
        self.assertEqual(len(links), 7)
        self.assertTrue(all(link["url"].startswith("https://gitlab.example/api/v4/projects/7/packages/generic/waze-release/")
                            for link in links))

    def test_publisher_refuses_to_overwrite_an_existing_release(self):
        info = {**waze("5.25.0.0", 1030800), "publish": True, "extension": ".apkm",
                "bundle_version": "1.15.1030800", "source_commit": "abc123", "variant_url": "https://example.com"}
        with patch.dict(publish.os.environ, {**GITLAB, "RELEASE_TAG": info["tag"]}), \
                patch.object(Path, "read_text", return_value=json.dumps(info)), \
                patch.object(Path, "is_file", return_value=True), patch.object(Path, "write_text"), \
                patch.object(Path, "open", side_effect=lambda *a, **k: io.BytesIO(b"x")), \
                patch.object(publish, "published_waze_releases", return_value=[waze()]), \
                patch.object(gitlab_api, "package_files", return_value={}), \
                patch.object(gitlab_api, "upload", return_value=hashlib.sha256(b"x").hexdigest()), \
                patch.object(gitlab_api, "release", return_value={"tag_name": info["tag"]}), \
                patch.object(gitlab_api, "create_release") as create, patch("sys.stdout", new_callable=io.StringIO):
            with self.assertRaisesRegex(ValueError, "already exists"):
                publish.main()
        create.assert_not_called()

if __name__ == "__main__":
    unittest.main()
