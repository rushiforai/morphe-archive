import contextlib
import io
import json
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import Mock, patch
from urllib.error import HTTPError
from bs4 import BeautifulSoup

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import upstream
import publish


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
            with patch.dict(upstream.os.environ, GH_TOKEN="test"), patch.object(upstream, "urlopen", side_effect=HTTPError('',status,'',{},None)):
                with self.assertRaises(HTTPError):
                    upstream.published_waze_releases("owner/repo")

    def response(self, status, text="<p>ok</p>", headers=None):
        result = Mock(status_code=status, text=text, headers=headers or {})
        result.raise_for_status.side_effect = None if status < 400 else RuntimeError(f"HTTP {status}")
        return result

    def test_listing_retries_transient_edge_rejections(self):
        session = Mock()
        session.get.side_effect = [self.response(403), self.response(503), self.response(200)]
        with patch.object(upstream.time, "sleep") as sleep, contextlib.redirect_stdout(io.StringIO()):
            document = upstream.page(session, upstream.LISTING)
        self.assertEqual(document.p.text, "ok")
        self.assertEqual(session.get.call_count, 3)
        self.assertEqual(sleep.call_count, 2)

    def test_listing_fails_after_retries_are_exhausted(self):
        session = Mock()
        session.get.return_value = self.response(403)
        with patch.object(upstream.time, "sleep") as sleep, contextlib.redirect_stdout(io.StringIO()), \
                self.assertRaisesRegex(RuntimeError, "HTTP 403"):
            upstream.page(session, upstream.LISTING)
        self.assertEqual(session.get.call_count, len(upstream.RETRY_DELAYS) + 1)
        self.assertEqual(sleep.call_count, len(upstream.RETRY_DELAYS))

    def test_listing_honours_bounded_retry_after(self):
        session = Mock()
        session.get.side_effect = [self.response(429, headers={"Retry-After": "300"}),
                                   self.response(429, headers={"Retry-After": "86400"}), self.response(200)]
        with patch.object(upstream.time, "sleep") as sleep, contextlib.redirect_stdout(io.StringIO()):
            upstream.page(session, upstream.LISTING)
        self.assertEqual([call.args[0] for call in sleep.call_args_list], [300, upstream.MAX_RETRY_AFTER])

    def test_listing_does_not_retry_missing_pages(self):
        session = Mock()
        session.get.return_value = self.response(404)
        with patch.object(upstream.time, "sleep") as sleep, self.assertRaisesRegex(RuntimeError, "HTTP 404"):
            upstream.page(session, upstream.LISTING)
        sleep.assert_not_called()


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
                upstream, "published_waze_releases") as releases, patch.dict(upstream.os.environ, GITHUB_OUTPUT=""):
            output = Path(directory) / "upstream.json"
            with patch.object(sys, "argv", ["upstream.py", "check", "--force", "--fixture-version", "5.28.90.901", "--metadata", str(output)]):
                upstream.main()
            discover.assert_not_called()
            releases.assert_not_called()
            self.assertFalse(json.loads(output.read_text())["publish"])

    def test_quick_plan_uses_newest_published_original_and_never_publishes(self):
        releases = [waze("5.29.0.0", 1030757, "1.19"), waze("5.29.4.900", 1030758, "1.19"), waze("5.28.5.0", 1030754)]
        asset = {"name": "waze-5.29.4.900-original-arm64.apkm", "size": 101511060,
                 "browser_download_url": "https://github.com/owner/repo/releases/download/t/waze-5.29.4.900-original-arm64.apkm"}
        other = {"name": "waze-5.29.4.900-patched-arm64.apk", "size": 1, "browser_download_url": "https://github.com/x"}
        with patch.object(upstream, "github_json", return_value={"assets": [other, asset]}) as api:
            plan = upstream.quick_plan("owner/repo", releases)
        self.assertTrue(api.call_args.args[0].endswith("/releases/tags/waze-5.29.4.900-1030758-patches-1.19"))
        self.assertEqual((plan["version"], plan["version_code"], plan["extension"]), ("5.29.4.900", 1030758, ".apkm"))
        self.assertEqual(plan["tag"], f"waze-5.29.4.900-1030758-patches-{upstream.BUNDLE_SERIES}")
        self.assertEqual((plan["publish"], plan["skip"], plan["source_tag"], plan["quick"]), (False, False, "", True))
        self.assertEqual(plan["original_url"], asset["browser_download_url"])

    def test_quick_plan_requires_a_single_stored_original(self):
        with self.assertRaisesRegex(ValueError, "published Waze release"):
            upstream.quick_plan("owner/repo", [])
        for assets in ([], [{"name": "waze-5.24.90.901-original-arm64.apkm"}, {"name": "waze-5.24.90.901-original-arm64.apk"}]):
            with patch.object(upstream, "github_json", return_value={"assets": assets}), \
                    self.assertRaisesRegex(ValueError, "no single original"):
                upstream.quick_plan("owner/repo", [waze()])

    def test_stored_original_download_is_limited_to_unpublished_quick_builds(self):
        metadata = {"original_url": "https://github.com/owner/repo/releases/download/t/a.apkm", "original_size": 4,
                    "publish": False, "quick": True}
        with tempfile.TemporaryDirectory() as directory:
            destination = Path(directory) / "a.apkm"
            for changed in ({"publish": True}, {"quick": False}, {"original_url": "https://example.com/a.apkm"}):
                with patch.object(upstream, "urlopen") as fetch, self.assertRaisesRegex(ValueError, "only used for quick"):
                    upstream.download_original({**metadata, **changed}, destination)
                fetch.assert_not_called()
            with patch.object(upstream, "urlopen", return_value=io.BytesIO(b"PK\x03")), self.assertRaisesRegex(ValueError, "incomplete"):
                upstream.download_original(metadata, destination)
            self.assertFalse(destination.exists())
            with patch.object(upstream, "urlopen", return_value=io.BytesIO(b"PK\x03\x04")):
                upstream.download_original(metadata, destination)
            self.assertEqual(destination.read_bytes(), b"PK\x03\x04")

    def test_bundle_update_publishes_only_a_newer_series_for_the_newest_waze(self):
        current = waze("5.29.4.900", 1030758, "1.19")
        metadata = {"version": "5.29.4.900", "version_code": 1030758, "tag": "waze-5.29.4.900-1030758-patches-1.20"}
        plan = upstream.bundle_update_plan(metadata, [waze("5.29.0.0", 1030757, "1.19"), current])
        self.assertEqual((plan["publish"], plan["bundle_update"], plan["source_tag"]), (True, True, metadata["tag"]))
        with self.assertRaisesRegex(ValueError, "already published"):
            upstream.bundle_update_plan(metadata, [current, waze("5.29.4.900", 1030758, "1.20")])
        with self.assertRaisesRegex(ValueError, "must be newer"):
            upstream.bundle_update_plan(metadata, [current, waze("5.29.4.900", 1030758, "1.21")])
        with self.assertRaisesRegex(ValueError, "newest published"):
            upstream.bundle_update_plan(metadata, [current, waze("5.30.0.0", 1030760, "1.19")])
        self.assertGreater(upstream.series("waze-1-2-patches-1.20"), upstream.series("waze-1-2-patches-1.9"))

    def test_publisher_rechecks_bundle_update_before_uploading(self):
        info = {"tag": "waze-5.29.4.900-1030758-patches-1.20", "version": "5.29.4.900", "version_code": 1030758,
                "publish": True, "bundle_update": True}
        with tempfile.TemporaryDirectory() as directory, patch.object(publish, "Path", side_effect=lambda p: Path(directory) / p), \
                patch.dict(publish.os.environ, RELEASE_TAG=info["tag"], GITHUB_REPOSITORY="owner/repo"), \
                patch.object(publish, "published_waze_releases", return_value=[waze("5.29.4.900", 1030758, "1.20")]), \
                patch.object(publish.subprocess, "run") as run:
            (Path(directory) / "dist/nightly").mkdir(parents=True)
            (Path(directory) / "dist/nightly/build-info.json").write_text(json.dumps(info))
            with self.assertRaisesRegex(ValueError, "already published"):
                publish.main()
        run.assert_not_called()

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

    def test_paginates_and_ignores_drafts_but_counts_legacy_and_prerelease_tags(self):
        first = [{"tag_name": "unrelated", "draft": False}] * 98 + [
            {"tag_name": "ci-compatibility-fixtures-v1", "draft": False, "prerelease": True},
            {"tag_name": waze("6.0.0.0", 2000000)["tag"], "draft": True}]
        second = [{"tag_name": "waze-5.24.5.0-1030732", "draft": False},
                  {"tag_name": waze()["tag"], "draft": False, "prerelease": True}]
        with patch.dict(upstream.os.environ, GH_TOKEN="test"), patch.object(
                upstream, "urlopen", side_effect=[io.BytesIO(json.dumps(x).encode()) for x in [first, second]]) as api:
            releases = upstream.published_waze_releases("owner/repo")
        self.assertEqual([x["version_code"] for x in releases], [1030732, 1030734])
        self.assertIn("page=2", api.call_args_list[1].args[0].full_url)
        self.assertTrue(upstream.release_plan(waze(), releases)["skip"])
        self.assertEqual(upstream.release_plan(waze(), releases)["source_tag"], "waze-5.24.5.0-1030732")

    def test_unpublished_draft_does_not_block_retry(self):
        draft = [{"tag_name": waze()["tag"], "draft": True}]
        with patch.dict(upstream.os.environ, GH_TOKEN="test"), patch.object(
                upstream, "urlopen", return_value=io.BytesIO(json.dumps(draft).encode())):
            releases = upstream.published_waze_releases("owner/repo")
        self.assertEqual(releases, [])
        self.assertTrue(upstream.release_plan(waze(), releases)["publish"])

    def test_unrecognised_published_waze_tag_stops_check(self):
        with patch.dict(upstream.os.environ, GH_TOKEN="test"), patch.object(
                upstream, "urlopen", return_value=io.BytesIO(b'[{"tag_name":"waze-changed-format"}]')):
            with self.assertRaisesRegex(ValueError, "Cannot determine"):
                upstream.published_waze_releases("owner/repo")

    def test_check_outputs_skip_and_existing_source_tag_for_new_patch_series(self):
        with tempfile.TemporaryDirectory() as directory:
            metadata = Path(directory) / "upstream.json"
            output = Path(directory) / "output"
            with patch.dict(upstream.os.environ, GITHUB_REPOSITORY="owner/repo", GITHUB_OUTPUT=str(output)), \
                    patch.object(sys, "argv", ["upstream.py", "check", "--metadata", str(metadata)]), \
                    patch.object(upstream, "discover", return_value=waze(series="1.99")), \
                    patch.object(upstream, "published_waze_releases", return_value=[waze()]), \
                    patch("sys.stdout", new_callable=io.StringIO):
                upstream.main()
            self.assertTrue(json.loads(metadata.read_text())["skip"])
            fields = dict(line.split("=", 1) for line in output.read_text().splitlines())
            self.assertEqual(fields["build"], "false")
            self.assertEqual(fields["publish"], "false")
            self.assertEqual(fields["source_tag"], waze()["tag"])

    def test_publisher_rechecks_history_before_uploading_changed_patch_series(self):
        info = {**waze(series="1.99"), "publish": True}
        with patch.dict(publish.os.environ, GITHUB_REPOSITORY="owner/repo", RELEASE_TAG=info["tag"]), \
                patch.object(Path, "read_text", return_value=json.dumps(info)), \
                patch.object(publish, "published_waze_releases", return_value=[waze()]) as history, \
                patch.object(publish.subprocess, "run") as command, patch("sys.stdout", new_callable=io.StringIO):
            publish.main()
        history.assert_called_once()
        command.assert_not_called()

    def test_publisher_cannot_publish_forced_or_unchecked_build(self):
        for flag in [{"publish": False}, {}]:
            info = {**waze(), **flag}
            with patch.dict(publish.os.environ, RELEASE_TAG=info["tag"]), \
                    patch.object(Path, "read_text", return_value=json.dumps(info)), \
                    patch.object(publish, "published_waze_releases") as history, \
                    patch.object(publish.subprocess, "run") as command, patch("sys.stdout", new_callable=io.StringIO):
                publish.main()
            history.assert_not_called()
            command.assert_not_called()

    def test_publisher_uploads_validated_newer_waze(self):
        info = {**waze("5.25.0.0", 1030800), "publish": True, "extension": ".apkm",
                "bundle_version": "1.15.1030800", "source_commit": "abc123", "variant_url": "https://example.com"}
        with patch.dict(publish.os.environ, GITHUB_REPOSITORY="owner/repo", RELEASE_TAG=info["tag"]), \
                patch.object(Path, "read_text", return_value=json.dumps(info)), \
                patch.object(Path, "is_file", return_value=True), patch.object(Path, "write_text"), \
                patch.object(publish, "published_waze_releases", return_value=[waze()]), \
                patch.object(publish.subprocess, "run") as command:
            command.return_value.returncode = 1
            publish.main()
        commands = [call.args[0] for call in command.call_args_list]
        self.assertEqual([args[2] for args in commands], ["view", "create", "upload", "edit"])
        self.assertIn("--draft", commands[1])
        self.assertIn("--draft=false", commands[3])


if __name__ == "__main__":
    unittest.main()
