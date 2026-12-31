"""Tests for .github/scripts/check_app_versions.py.

Run with:

    python3 -m unittest discover -s .github/scripts/tests
"""

from __future__ import annotations

import io
import json
import subprocess
import sys
import tempfile
import time
import unittest
import urllib.error
from pathlib import Path
from unittest import mock

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

import check_app_versions as cav  # noqa: E402


def make_patches_list(patches: list[dict], version: str = "9.9.9") -> str:
    return json.dumps({"version": version, "patches": patches})


def patch(name: str, packages: list[dict]) -> dict:
    return {"name": name, "compatiblePackages": packages}


def package(package_name: str, app_name: str, versions: list[str]) -> dict:
    return {
        "packageName": package_name,
        "name": app_name,
        "targets": [{"version": version} for version in versions],
    }


def app(package_name: str, app_name: str, versions: tuple[str, ...] = ("1.0",)) -> cav.App:
    return cav.App(package=package_name, name=app_name, supported=versions)


class VersionKeyTests(unittest.TestCase):
    def test_numeric_segments_compare_numerically(self) -> None:
        self.assertLess(cav.version_key("1.261211.51"), cav.version_key("1.261216.19"))
        self.assertLess(cav.version_key("2.5.2"), cav.version_key("2.6.0"))
        self.assertLess(cav.version_key("4.30.0"), cav.version_key("4.31.0"))

    def test_trailing_zero_segments_are_equal(self) -> None:
        self.assertEqual(cav.compare_versions("2.8", "2.8.0"), 0)
        self.assertEqual(cav.compare_versions("2.8.0", "2.8"), 0)

    def test_release_sorts_above_its_own_suffix(self) -> None:
        self.assertGreater(cav.compare_versions("3.1.1", "3.1.1-ad_mob"), 0)
        self.assertLess(cav.compare_versions("3.1.1-ad_mob", "3.1.1"), 0)

    def test_release_sorts_above_prerelease_with_digits(self) -> None:
        for prerelease in ("1.0-alpha1", "1.0-beta2", "1.0-rc1", "1.0.0-rc1"):
            with self.subTest(prerelease=prerelease):
                self.assertGreater(cav.compare_versions("1.0", prerelease), 0)
                self.assertLess(cav.compare_versions(prerelease, "1.0"), 0)
        self.assertLess(cav.compare_versions("1.0-alpha", "1.0-alpha1"), 0)
        self.assertLess(cav.compare_versions("1.0-alpha1", "1.0-beta2"), 0)
        self.assertLess(cav.compare_versions("1.0-beta2", "1.0-rc1"), 0)
        self.assertGreater(cav.compare_versions("1.0.1-alpha1", "1.0"), 0)
        self.assertGreater(cav.compare_versions("2.8.0.1", "2.8"), 0)

    def test_extra_numeric_segment_is_newer(self) -> None:
        self.assertGreater(cav.compare_versions("2.8.1", "2.8"), 0)

    def test_empty_version_sorts_lowest(self) -> None:
        self.assertEqual(cav.newest([]), "")
        self.assertLess(cav.version_key(""), cav.version_key("0.0.1"))

    def test_newest_picks_highest_not_last(self) -> None:
        self.assertEqual(cav.newest(["2.5.2", "2.5.10", "2.6.0"]), "2.6.0")


class LoadAppsTests(unittest.TestCase):
    def load(self, payload: str) -> tuple[list[cav.App], str]:
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "patches-list.json"
            path.write_text(payload, encoding="utf-8")
            return cav.load_apps(path)

    def test_merges_packages_and_sorts_versions(self) -> None:
        payload = make_patches_list(
            [
                patch("one", [package("com.b.app", "B App", ["2.8", "2.7"])]),
                patch("two", [package("com.a.app", "A App", ["1.0.12"])]),
                patch("three", [package("com.b.app", "B App", ["2.8"])]),
            ]
        )
        apps, version = self.load(payload)

        self.assertEqual(version, "9.9.9")
        self.assertEqual([app.package for app in apps], ["com.a.app", "com.b.app"])
        self.assertEqual(apps[1].supported, ("2.7", "2.8"))
        self.assertEqual(apps[1].latest_supported, "2.8")

    def test_packages_without_targets_report_any_version(self) -> None:
        payload = make_patches_list([patch("one", [package("com.a.app", "A App", [])])])
        apps, _ = self.load(payload)
        self.assertEqual(apps[0].supported, ())
        self.assertEqual(cav.supported_label(apps[0]), "any")

    def test_entries_without_a_package_name_are_skipped(self) -> None:
        payload = make_patches_list([patch("one", [{"name": "Broken"}])])
        apps, _ = self.load(payload)
        self.assertEqual(apps, [])


class SourceParsingTests(unittest.TestCase):
    def test_app_slug(self) -> None:
        self.assertEqual(cav.app_slug("Scientific Calculator 991+"), "scientific-calculator-991-plus")
        self.assertEqual(cav.app_slug("1.1.1.1"), "1-1-1-1")
        self.assertEqual(cav.app_slug("G Navigation"), "g-navigation")
        self.assertEqual(cav.app_slug("W3Schools"), "w3schools")
        self.assertEqual(cav.app_slug("HTTP Sniffer"), "http-sniffer")

    def test_apkcube_version_regex(self) -> None:
        html = '<script type="application/ld+json">{"softwareVersion":"2.9.1"}</script>'
        match = cav.APKCUBE_VERSION_RE.search(html)
        self.assertIsNotNone(match)
        self.assertEqual(match.group(1), "2.9.1")
        self.assertIsNone(cav.APKCUBE_VERSION_RE.search("<html>generic downloader</html>"))

    def test_parse_apkmirror_search_rows(self) -> None:
        html = (
            '<div class="appRow">'
            '<img src="https://downloadr2.apkmirror.com/x/6a18_com.locket.Locket.png?w=32">'
            '<h5 title="Locket Widget" class="appRowTitle wrapText">'
            '<a class="fontBlack" href="/apk/locket-labs-inc/locket-widget/">Locket Widget</a>'
            "</h5></div>"
            '<div class="appRow">'
            '<img src="https://downloadr2.apkmirror.com/x/generic.png">'
            '<h5 title="EZVIZ TV (Android TV)" class="appRowTitle">'
            '<a href="/apk/ezviz-inc/ezviz-android-tv/">EZVIZ TV</a>'
            "</h5></div>"
        )
        rows = cav.parse_apkmirror_search(html)
        self.assertEqual(len(rows), 2)
        self.assertEqual(rows[0]["title"], "Locket Widget")
        self.assertEqual(rows[0]["link"], "/apk/locket-labs-inc/locket-widget/")
        self.assertEqual(rows[0]["package"], "com.locket.Locket")
        self.assertEqual(rows[1]["package"], "")

    def test_parse_apkmirror_search_decodes_resized_icon_and_developer(self) -> None:
        html = (
            '<div class="appRow">'
            '<img src="/wp-content/themes/APKMirror/ap_resize/ap_resize.php?src='
            'https%3A%2F%2Fdownloadr2.apkmirror.com%2Fuploads%2F6abfd1afc9d8d_com.ex3ndr.happy.png&w=32">'
            '<h5 title="Happy: Codex &amp; Claude Code App" class="appRowTitle">'
            '<a href="/apk/bulka-llc/happy-coder/">Happy</a></h5>'
            '<a href="/apk/bulka-llc/" class="byDeveloper block-on-mobile">by Bulka LLC</a>'
            "</div>"
        )
        rows = cav.parse_apkmirror_search(html)
        self.assertEqual(len(rows), 1)
        self.assertEqual(rows[0]["package"], "com.ex3ndr.happy")
        self.assertEqual(rows[0]["developer"], "Bulka LLC")

    def test_select_apkmirror_prefers_matching_package(self) -> None:
        rows = [
            {"title": "EZVIZ TV (Android TV)", "link": "/apk/ezviz-inc/ezviz-android-tv/", "package": ""},
            {"title": "EZVIZ hd", "link": "/apk/ezviz-inc/ezviz-hd/", "package": "com.ezviz.hd"},
            {"title": "EZVIZ", "link": "/apk/ezviz-inc/ezviz/", "package": ""},
        ]
        link = cav.select_apkmirror_app(rows, app("com.ezviz", "EZVIZ"))
        self.assertEqual(link, "/apk/ezviz-inc/ezviz/")

    def test_select_apkmirror_rejects_unrelated_names(self) -> None:
        rows = [
            {"title": "Chess Rush", "link": "/apk/tencent-games/chess-rush/", "package": ""},
            {"title": "Happy: Codex & Claude Code App", "link": "/apk/bulka-llc/happy-coder/", "package": "com.ex3ndr.happy"},
        ]
        self.assertEqual(cav.select_apkmirror_app(rows, app("com.proxyman.proxymanandroid", "Proxyman")), "")
        self.assertEqual(cav.select_apkmirror_app(rows, app("com.anthropic.claude", "Claude")), "")

    def test_select_apkmirror_uses_title_prefix_when_icon_missing(self) -> None:
        rows = [
            {"title": "1.1.1.1 + WARP: Safer Internet", "link": "/apk/cloudflare/1-1-1-1-faster-safer-internet/", "package": ""},
        ]
        link = cav.select_apkmirror_app(rows, app("com.cloudflare.onedotonedotonedotone", "1.1.1.1"))
        self.assertEqual(link, "/apk/cloudflare/1-1-1-1-faster-safer-internet/")

    def test_select_apkmirror_uses_developer_when_icon_and_title_do_not_match(self) -> None:
        rows = [
            {
                "title": "Shopee: Mua Sắm Online",
                "link": "/apk/shopee-vn/shopee-6-6-mua-sam-giua-nam/",
                "package": "",
                "developer": "Shopee VN",
            },
        ]
        link = cav.select_apkmirror_app(rows, app("com.shopee.vn", "Shopee VN"))
        self.assertEqual(link, "/apk/shopee-vn/shopee-6-6-mua-sam-giua-nam/")

    def test_latest_on_apkmirror_reads_configured_feed_directly(self) -> None:
        feed = (
            "<rss><item><title>VTV Go - TV Mọi nơi, Mọi lúc 12.12.18 by VTV Digital "
            "Center</title></item></rss>"
        )
        with (
            mock.patch.object(cav, "apkmirror_fetch", return_value=feed) as fetch,
            mock.patch.object(cav, "apkmirror_get") as get,
        ):
            version = cav.latest_on_apkmirror(app("vn.vtv.vtvgo", "VTVGo"), 5)
        self.assertEqual(version, "12.12.18")
        fetch.assert_called_once()
        self.assertEqual(
            fetch.call_args[0][0],
            "https://www.apkmirror.com/apk/vtv-digital-center/vtv-go-tv-moi-noi-moi-luc/feed/",
        )
        get.assert_not_called()

    def test_latest_on_apkmirror_searches_when_no_path_configured(self) -> None:
        search_html = (
            '<div class="appRow">'
            '<img src="https://downloadr2.apkmirror.com/x/abc_com.proxyman.proxymanandroid.png">'
            '<h5 class="appRowTitle"><a href="/apk/proxyman-llc/proxyman-capture-https/">'
            "Proxyman</a></h5></div>"
        )
        feed = (
            "<rss><item><title>Proxyman - Capture HTTPS 1.35.0 by Proxyman LLC"
            "</title></item></rss>"
        )
        with mock.patch.object(
            cav, "apkmirror_fetch", side_effect=[search_html, feed]
        ) as fetch:
            version = cav.latest_on_apkmirror(
                app("com.proxyman.proxymanandroid", "Proxyman"), 5
            )
        self.assertEqual(version, "1.35.0")
        self.assertEqual(fetch.call_count, 2)
        self.assertIn("s=com.proxyman.proxymanandroid", fetch.call_args_list[0][0][0])
        self.assertEqual(
            fetch.call_args_list[1][0][0],
            "https://www.apkmirror.com/apk/proxyman-llc/proxyman-capture-https/feed/",
        )

    def test_latest_on_apkmirror_falls_back_to_name_search(self) -> None:
        search_html = (
            '<div class="appRow">'
            '<img src="https://downloadr2.apkmirror.com/x/abc_com.proxyman.proxymanandroid.png">'
            '<h5 class="appRowTitle"><a href="/apk/proxyman-llc/proxyman-capture-https/">'
            "Proxyman</a></h5></div>"
        )
        feed = "<rss><item><title>Proxyman 1.35.0 by Proxyman LLC</title></item></rss>"
        with mock.patch.object(
            cav, "apkmirror_fetch", side_effect=["<html></html>", search_html, feed]
        ) as fetch:
            version = cav.latest_on_apkmirror(
                app("com.proxyman.proxymanandroid", "Proxyman"), 5
            )
        self.assertEqual(version, "1.35.0")
        self.assertEqual(fetch.call_count, 3)
        self.assertIn("s=com.proxyman.proxymanandroid", fetch.call_args_list[0][0][0])
        self.assertIn("s=Proxyman", fetch.call_args_list[1][0][0])

    def test_latest_on_apkmirror_search_fails_fast_without_flaresolverr(self) -> None:
        with (
            mock.patch.object(
                cav,
                "apkmirror_fetch",
                side_effect=RuntimeError("request failed: HTTP Error 403: Forbidden"),
            ),
            mock.patch.object(cav, "apkmirror_get") as get,
            mock.patch.object(cav, "solve_with_flaresolverr") as solve,
        ):
            with self.assertRaises(RuntimeError) as caught:
                cav.latest_on_apkmirror(
                    app("com.proxyman.proxymanandroid", "Proxyman"), 5
                )
        self.assertIn("no matching app listing", str(caught.exception))
        get.assert_not_called()
        solve.assert_not_called()

    def test_latest_on_apkmirror_challenged_feed_uses_flaresolverr(self) -> None:
        feed = (
            "<rss><item><title>Locket Widget 2.6.2 by Locket Labs, Inc."
            "</title></item></rss>"
        )
        with (
            mock.patch.object(
                cav,
                "apkmirror_fetch",
                side_effect=RuntimeError("request failed: HTTP Error 403: Forbidden"),
            ) as fetch,
            mock.patch.object(cav, "apkmirror_get", return_value=feed) as get,
        ):
            version = cav.latest_on_apkmirror(app("com.locket.Locket", "Locket Widget"), 5)
        self.assertEqual(version, "2.6.2")
        fetch.assert_called_once()
        self.assertEqual(
            fetch.call_args[0][0],
            "https://www.apkmirror.com/apk/locket-labs-inc/locket-widget/feed/",
        )
        get.assert_called_once()

    def test_parse_apkmirror_feed_skips_beta_and_strips_developer(self) -> None:
        html = (
            "<item><title>Locket Widget 2.7.0-beta by Locket Labs, Inc.</title></item>"
            "<item><title>Locket Widget 2.6.0 by Locket Labs, Inc.</title></item>"
            "<item><title>Locket Widget 2.5.2 by Locket Labs, Inc.</title></item>"
        )
        self.assertEqual(cav.parse_apkmirror_feed(html), "2.6.0")

    def test_parse_apkmirror_page_reads_row_titles(self) -> None:
        html = (
            '<h5 class="appRowTitle"><a href="/x">Locket Widget 2.7.0</a></h5>'
            '<h5 class="appRowTitle"><a href="/x">Locket Widget 2.6.0</a></h5>'
        )
        self.assertEqual(cav.parse_apkmirror_page(html), "2.7.0")


class StatusTests(unittest.TestCase):
    def result(self, supported: tuple[str, ...], versions: dict[str, str]) -> cav.AppResult:
        errors = {} if versions else {"play": "404"}
        return cav.AppResult(
            app=app("com.a.app", "A App", supported),
            versions=versions,
            errors=errors,
        )

    def test_newer_upstream_is_reported(self) -> None:
        result = self.result(("2.5.2",), {"play": "2.6.0"})
        self.assertEqual(result.status, cav.STATUS_UPDATE)
        self.assertEqual(result.latest, "2.6.0")
        self.assertEqual(result.source, "play")

    def test_same_upstream_is_current(self) -> None:
        result = self.result(("2.8",), {"play": "2.8.0"})
        self.assertEqual(result.status, cav.STATUS_CURRENT)

    def test_older_upstream_is_current(self) -> None:
        # The store can lag behind a version the bundle already supports.
        self.assertEqual(self.result(("2.8", "2.9"), {"play": "2.8"}).status, cav.STATUS_CURRENT)

    def test_unpinned_package_is_not_reported(self) -> None:
        self.assertEqual(self.result((), {"play": "9.9.9"}).status, cav.STATUS_ANY)

    def test_missing_lookup_is_unknown(self) -> None:
        self.assertEqual(self.result(("2.5.2",), {}).status, cav.STATUS_UNKNOWN)

    def test_newest_source_wins_across_sources(self) -> None:
        result = self.result(("2.5.2",), {"play": "2.6.0", "apkcube": "2.7.0"})
        self.assertEqual(result.latest, "2.7.0")
        self.assertEqual(result.source, "apkcube")
        self.assertEqual(result.status, cav.STATUS_UPDATE)

    def test_tied_sources_are_all_named(self) -> None:
        result = self.result(("2.5.2",), {"play": "2.6.0", "apkcube": "2.6.0"})
        self.assertEqual(result.source, "play, apkcube")

    def test_equivalent_source_versions_are_tied(self) -> None:
        result = self.result(("2.5",), {"play": "2.6", "apkcube": "2.6.0"})
        self.assertEqual(result.source, "play, apkcube")

    def test_failed_source_does_not_discard_other_sources(self) -> None:
        with mock.patch.object(cav, "SOURCES", (
            ("play", lambda app, timeout: "2.6.0"),
            ("apkslow", lambda app, timeout: (_ for _ in ()).throw(RuntimeError("timeout"))),
        )):
            result = cav.check_app(app("com.a.app", "A App", ("2.5.2",)), 1.0)
        self.assertEqual(result.versions, {"play": "2.6.0"})
        self.assertEqual(result.errors, {"apkslow": "timeout"})
        self.assertEqual(result.status, cav.STATUS_UPDATE)


class RenderingTests(unittest.TestCase):
    def results(self) -> list[cav.AppResult]:
        return [
            cav.AppResult(
                app=app("com.locket.Locket", "Locket Widget", ("2.5.2",)),
                versions={"play": "2.6.0", "apkcube": "2.6.0"},
            ),
            cav.AppResult(
                app=app("com.w3schools.app.prod", "W3Schools", ("1.0.12",)),
                versions={"play": "1.0.12"},
            ),
            cav.AppResult(
                app=app("com.gnavigation.mobile", "G Navigation", ("2.8",)),
                versions={},
                errors={"play": "no version block", "apkpure": "HTTP 400"},
            ),
        ]

    def test_app_issue_body_renders_only_that_app(self) -> None:
        results = self.results()
        body = cav.render_app_issue_body(results[0], "1.15.4", "2026-01-01 00:00 UTC", "")

        self.assertIn(cav.app_marker("com.locket.Locket"), body)
        self.assertNotIn(cav.REPORT_MARKER, body)
        self.assertIn("Locket Widget", body)
        self.assertIn("2.6.0", body)
        self.assertIn("play 2.6.0, apkcube 2.6.0", body)
        self.assertNotIn("com.w3schools.app.prod", body)
        self.assertNotIn("G Navigation", body)
        self.assertEqual(
            cav.parse_previous_latest(body), {"com.locket.Locket": "2.6.0"}
        )

    def test_app_issue_body_lists_source_errors(self) -> None:
        results = self.results()
        body = cav.render_app_issue_body(results[2], "1.15.4", "2026-01-01 00:00 UTC", "")

        self.assertIn("G Navigation", body)
        self.assertIn("apkpure: HTTP 400", body)
        self.assertEqual(cav.parse_previous_latest(body), {})

    def test_issue_title_shows_supported_and_latest(self) -> None:
        results = self.results()
        self.assertEqual(
            cav.issue_title(results[0]),
            "App update available: Locket Widget 2.5.2 → 2.6.0",
        )

    def test_app_marker_does_not_match_legacy_marker(self) -> None:
        self.assertIsNone(cav.APP_MARKER_RE.search(cav.REPORT_MARKER))
        match = cav.APP_MARKER_RE.search(cav.app_marker("com.locket.Locket"))
        self.assertIsNotNone(match)
        self.assertEqual(match.group(1), "com.locket.Locket")

    def test_summary_reports_counts(self) -> None:
        summary = cav.render_summary(self.results(), "1.15.4", "2026-01-01 00:00 UTC")

        self.assertIn("1 of 3 supported apps", summary)
        self.assertIn("Could not be checked", summary)


class ApkmirrorCookieCacheTests(unittest.TestCase):
    def setUp(self) -> None:
        cav.reset_apkmirror_session()
        self._state_dir = tempfile.TemporaryDirectory()
        self.addCleanup(self._state_dir.cleanup)
        patcher = mock.patch.object(
            cav,
            "_flaresolverr_state_path",
            lambda: Path(self._state_dir.name) / "flaresolverr_hosts.json",
        )
        patcher.start()
        self.addCleanup(patcher.stop)

    def tearDown(self) -> None:
        cav.reset_apkmirror_session()

    def test_cookie_header_filters_domain_and_expiry(self) -> None:
        session = cav.ApkmirrorSession()
        now = int(time.time())
        session.update(
            {
                "userAgent": "Browser/1.0",
                "cookies": [
                    {
                        "name": "cf_clearance",
                        "value": "abc",
                        "domain": ".apkmirror.com",
                        "expiry": now + 3600,
                        "httpOnly": True,
                        "secure": True,
                    },
                    {
                        "name": "stale",
                        "value": "old",
                        "domain": ".apkmirror.com",
                        "expiry": now - 10,
                    },
                    {"name": "other", "value": "no", "domain": ".example.com"},
                ],
            }
        )
        header = session.cookie_header("https://www.apkmirror.com/apk/x/")
        self.assertIn("cf_clearance=abc", header)
        self.assertNotIn("stale", header)
        self.assertNotIn("other", header)
        self.assertIn("cf_clearance=abc", session.cookie_header("https://apkmirror.com/"))
        self.assertEqual(session.cookie_header("https://evilapkmirror.com/"), "")
        self.assertEqual(session.cookie_header("https://not-apkmirror.com/"), "")
        self.assertEqual(session.cookie_header("https://example.com/"), "")
        self.assertEqual(session.request_headers()["User-Agent"], "Browser/1.0")

    def test_cookie_header_requires_dot_boundary_for_cookie_domain(self) -> None:
        session = cav.ApkmirrorSession()
        session.update(
            {
                "cookies": [
                    {"name": "exact", "value": "1", "domain": "apkmirror.com"},
                    {"name": "partial", "value": "2", "domain": "mirror.com"},
                    {"name": "subdomain_partial", "value": "3", "domain": "ww.apkmirror.com"},
                    {"name": "subdomain_exact", "value": "4", "domain": "www.apkmirror.com"},
                ]
            }
        )
        www_header = session.cookie_header("https://www.apkmirror.com/")
        self.assertIn("exact=1", www_header)
        self.assertIn("subdomain_exact=4", www_header)
        self.assertNotIn("partial", www_header)
        self.assertNotIn("subdomain_partial", www_header)
        root_header = session.cookie_header("https://apkmirror.com/")
        self.assertEqual(root_header, "exact=1")

    def test_cookie_cache_file_round_trip(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "apkmirror-cookies.json"
            session = cav.ApkmirrorSession(path)
            session.update(
                {
                    "userAgent": "Browser/1.0",
                    "cookies": [
                        {
                            "name": "session",
                            "value": "s1",
                            "domain": "www.apkmirror.com",
                        },
                    ],
                }
            )
            self.assertTrue(path.exists())
            restored = cav.ApkmirrorSession(path)
            self.assertEqual(restored.user_agent, "Browser/1.0")
            self.assertEqual(
                [cookie["name"] for cookie in restored.seed_cookies()], ["session"]
            )

    def test_solve_uses_one_session_and_seeds_cookies_once(self) -> None:
        payloads: list[dict] = []

        def fake_post(payload: dict, timeout: float) -> dict:
            payloads.append(payload)
            return {
                "status": "ok",
                "solution": {
                    "response": "<html>ok</html>",
                    "userAgent": "Browser/1.0",
                    "cookies": [
                        {
                            "name": "cf_clearance",
                            "value": "fresh",
                            "domain": ".apkmirror.com",
                            "path": "/",
                        },
                    ],
                },
            }

        with (
            mock.patch.object(cav, "flaresolverr_ready", return_value=True),
            mock.patch.object(cav, "flaresolverr_post", side_effect=fake_post),
        ):
            session = cav.apkmirror_session()
            session.update(
                {
                    "userAgent": "",
                    "cookies": [
                        {"name": "seeded", "value": "yes", "domain": ".apkmirror.com"},
                    ],
                }
            )
            self.assertEqual(
                cav.solve_with_flaresolverr("https://www.apkmirror.com/a", 10),
                "<html>ok</html>",
            )
            self.assertEqual(
                cav.solve_with_flaresolverr("https://www.apkmirror.com/b", 10),
                "<html>ok</html>",
            )

        self.assertEqual(payloads[0]["cmd"], "request.get")
        self.assertEqual(payloads[0]["session"], cav.FLARESOLVERR_SESSION)
        self.assertIn("cookies", payloads[0])
        self.assertNotIn("cookies", payloads[1])
        self.assertEqual(cav.apkmirror_session().user_agent, "Browser/1.0")
        self.assertIn(
            "cf_clearance=fresh",
            cav.apkmirror_session().cookie_header("https://www.apkmirror.com/"),
        )

    def test_apkmirror_get_uses_direct_fetch_then_falls_back(self) -> None:
        session = cav.apkmirror_session()
        session.update(
            {
                "userAgent": "Browser/1.0",
                "cookies": [
                    {
                        "name": "cf_clearance",
                        "value": "fresh",
                        "domain": ".apkmirror.com",
                    },
                ],
            }
        )
        direct = mock.Mock(return_value="<html>direct</html>")
        with mock.patch.object(cav, "fetch", direct):
            self.assertEqual(
                cav.apkmirror_get("https://www.apkmirror.com/x", 5),
                "<html>direct</html>",
            )
        headers = direct.call_args[0][1]
        self.assertEqual(headers["Cookie"], "cf_clearance=fresh")
        self.assertEqual(headers["User-Agent"], "Browser/1.0")

        with (
            mock.patch.object(cav, "fetch", side_effect=RuntimeError("HTTP 403")),
            mock.patch.object(
                cav, "solve_with_flaresolverr", return_value="<html>solved</html>"
            ) as solve,
        ):
            self.assertEqual(
                cav.apkmirror_get("https://www.apkmirror.com/x", 5),
                "<html>solved</html>",
            )
        solve.assert_called_once()

    def test_close_destroys_used_session_only(self) -> None:
        with mock.patch.object(cav, "flaresolverr_post") as post:
            cav.close_flaresolverr_session()
            post.assert_not_called()

        cav.apkmirror_session().mark_used()
        with mock.patch.object(cav, "flaresolverr_post") as post:
            cav.close_flaresolverr_session()
            post.assert_called_once()
            self.assertEqual(post.call_args[0][0]["cmd"], "sessions.destroy")

    def test_close_is_idempotent(self) -> None:
        cav.apkmirror_session().mark_used()
        with mock.patch.object(cav, "flaresolverr_post") as post:
            cav.close_flaresolverr_session()
            cav.close_flaresolverr_session()
            post.assert_called_once()

    def test_post_surfaces_flaresolverr_error_message(self) -> None:
        body = json.dumps(
            {
                "status": "error",
                "message": "Error: Error solving the challenge. Message: timed out",
            }
        ).encode()
        error = urllib.error.HTTPError(
            cav.flaresolverr_url(), 500, "Internal Server Error", {}, io.BytesIO(body)
        )
        with (
            mock.patch.object(cav.urllib.request, "urlopen", side_effect=error),
            self.assertRaises(RuntimeError) as caught,
        ):
            cav.flaresolverr_post({"cmd": "request.get"}, 5)
        self.assertIn("timed out", str(caught.exception))

    def test_solve_retries_once_without_reseeding(self) -> None:
        payloads: list[dict] = []

        def fake_post(payload: dict, timeout: float) -> dict:
            payloads.append(payload)
            if payload["cmd"] != "request.get":
                return {"status": "ok"}
            if len(payloads) == 1:
                raise RuntimeError(
                    "FlareSolverr request failed: Error: Error solving the "
                    "challenge. Message: timed out"
                )
            return {
                "status": "ok",
                "solution": {
                    "response": "<html>ok</html>",
                    "userAgent": "Browser/1.0",
                    "cookies": [],
                },
            }

        with (
            mock.patch.object(cav, "flaresolverr_ready", return_value=True),
            mock.patch.object(cav, "flaresolverr_post", side_effect=fake_post),
            mock.patch.object(cav, "_FLARESOLVERR_RETRY_DELAY", 0),
        ):
            session = cav.apkmirror_session()
            session.update(
                {
                    "userAgent": "",
                    "cookies": [
                        {"name": "seeded", "value": "yes", "domain": ".apkmirror.com"},
                    ],
                }
            )
            self.assertEqual(
                cav.solve_with_flaresolverr("https://www.apkmirror.com/a", 10),
                "<html>ok</html>",
            )

        gets = [p for p in payloads if p["cmd"] == "request.get"]
        self.assertEqual(len(gets), 2)
        self.assertIn("cookies", gets[0])
        self.assertNotIn("cookies", gets[1])
        # A plain solve timeout retries on the same session, no recreate.
        self.assertEqual(
            [p["cmd"] for p in payloads], ["request.get", "request.get"]
        )
        # The 30s --timeout default must not cap challenge solving.
        self.assertGreaterEqual(gets[0]["maxTimeout"], 120000)

    def test_solve_recreates_dead_session(self) -> None:
        payloads: list[dict] = []

        def fake_post(payload: dict, timeout: float) -> dict:
            payloads.append(payload)
            if payload["cmd"] != "request.get":
                return {"status": "ok"}
            if sum(1 for p in payloads if p["cmd"] == "request.get") == 1:
                raise RuntimeError(
                    "FlareSolverr request failed: Error: Error solving the "
                    "challenge. Message: invalid session id: session deleted "
                    "as the browser has closed the connection"
                )
            return {
                "status": "ok",
                "solution": {
                    "response": "<html>ok</html>",
                    "userAgent": "Browser/1.0",
                    "cookies": [],
                },
            }

        with (
            mock.patch.object(cav, "flaresolverr_ready", return_value=True),
            mock.patch.object(cav, "flaresolverr_post", side_effect=fake_post),
            mock.patch.object(cav, "_FLARESOLVERR_RETRY_DELAY", 0),
        ):
            self.assertEqual(
                cav.solve_with_flaresolverr("https://www.apkmirror.com/a", 10),
                "<html>ok</html>",
            )

        self.assertEqual(
            [p["cmd"] for p in payloads],
            ["request.get", "sessions.destroy", "sessions.create", "request.get"],
        )

    def test_solve_raises_after_exhausting_retries_and_cools_down_host(self) -> None:
        payloads: list[dict] = []

        def always_fail(payload: dict, timeout: float) -> dict:
            payloads.append(payload)
            raise RuntimeError("FlareSolverr request failed: HTTP Error 500")

        with (
            mock.patch.object(cav, "flaresolverr_ready", return_value=True),
            mock.patch.object(cav, "flaresolverr_post", side_effect=always_fail),
            mock.patch.object(cav, "_FLARESOLVERR_RETRY_DELAY", 0),
        ):
            session = cav.apkmirror_session()
            session.update(
                {
                    "userAgent": "",
                    "cookies": [
                        {"name": "seeded", "value": "yes", "domain": ".apkmirror.com"},
                    ],
                }
            )
            with self.assertRaises(RuntimeError):
                cav.solve_with_flaresolverr("https://www.apkmirror.com/a", 10)
            with self.assertRaises(RuntimeError) as caught:
                cav.solve_with_flaresolverr("https://www.apkmirror.com/b", 10)

        gets = [p for p in payloads if p["cmd"] == "request.get"]
        self.assertEqual(len(gets), 2)
        self.assertIn("cookies", gets[0])
        self.assertNotIn("cookies", gets[1])
        self.assertIn("cooldown", str(caught.exception))
        self.assertTrue(
            cav.flaresolverr_host_in_cooldown("https://www.apkmirror.com/apk/c/")
        )
        self.assertFalse(cav.flaresolverr_host_in_cooldown("https://apkpure.com/x"))

    def test_failed_host_is_cooled_down_for_later_lookups(self) -> None:
        calls: list[dict] = []

        def always_fail(payload: dict, timeout: float) -> dict:
            calls.append(payload)
            raise RuntimeError(
                "FlareSolverr request failed: Error: Error solving the "
                "challenge. Timeout after 120.0 seconds."
            )

        with (
            mock.patch.object(cav, "flaresolverr_ready", return_value=True),
            mock.patch.object(cav, "flaresolverr_post", side_effect=always_fail),
            mock.patch.object(cav, "_FLARESOLVERR_RETRY_DELAY", 0),
        ):
            with self.assertRaises(RuntimeError):
                cav.solve_with_flaresolverr("https://www.apkmirror.com/apk/a/", 10)
            self.assertEqual(len(calls), 2)
            # Every remaining APKMirror page for the rest of the run must fail
            # fast instead of paying the 120s solve timeout again.
            with self.assertRaises(RuntimeError):
                cav.solve_with_flaresolverr("https://www.apkmirror.com/apk/b/", 10)
        self.assertEqual(len(calls), 2, "a cooled-down host must not be solved again")
        self.assertTrue(cav.flaresolverr_host_in_cooldown("https://www.apkmirror.com/"))

    def test_failed_provider_subdomains_share_one_cooldown(self) -> None:
        calls: list[dict] = []

        def always_fail(payload: dict, timeout: float) -> dict:
            calls.append(payload)
            raise RuntimeError("FlareSolverr request failed: HTTP Error 500")

        with (
            mock.patch.object(cav, "flaresolverr_ready", return_value=True),
            mock.patch.object(cav, "flaresolverr_post", side_effect=always_fail),
            mock.patch.object(cav, "_FLARESOLVERR_RETRY_DELAY", 0),
        ):
            with self.assertRaises(RuntimeError):
                cav.solve_with_flaresolverr(
                    "https://reddit.en.aptoide.com/versions", 10
                )
            solved = len(calls)
            with self.assertRaises(RuntimeError):
                cav.solve_with_flaresolverr(
                    "https://facebook.en.aptoide.com/versions", 10
                )
        self.assertEqual(len(calls), solved)


class PublishIssuesTests(unittest.TestCase):
    def result(self, package: str, name: str, supported: str, latest: str, status: str) -> cav.AppResult:
        return cav.AppResult(
            app=app(package, name, (supported,)),
            versions={"play": latest} if latest else {},
        )

    def test_creates_updates_edits_changed_and_closes_current(self) -> None:
        update = self.result("com.a.app", "A App", "1.0", "1.1", cav.STATUS_UPDATE)
        current = self.result("com.b.app", "B App", "2.0", "2.0", cav.STATUS_CURRENT)
        issues = {
            "com.a.app": {
                "number": 10,
                "body": cav.app_marker("com.a.app")
                + "\n| App | Package | Supported | Latest | Sources |\n"
                "| --- | --- | --- | --- | --- |\n"
                "| A App | `com.a.app` | 1.0 | 1.1 | play 1.1 |\n",
            },
            "com.b.app": {"number": 11, "body": cav.app_marker("com.b.app")},
        }
        calls: list[tuple[str, ...]] = []

        def fake_gh(*args: str):
            calls.append(args)
            return subprocess.CompletedProcess(["gh", *args], 0, "https://example/12\n", "")

        with mock.patch.object(cav, "gh", side_effect=fake_gh), mock.patch.object(
            cav, "ensure_label"
        ):
            cav.publish_issues(
                [update, current], "1.0.0", "2026-01-01 00:00 UTC", "", issues, []
            )

        verbs = [(args[0], args[1], args[2]) for args in calls]
        self.assertIn(("issue", "edit", "10"), verbs)
        self.assertIn(("issue", "close", "11"), verbs)
        self.assertNotIn(("issue", "create"), verbs)
        edit = next(args for args in calls if args[:3] == ("issue", "edit", "10"))
        self.assertIn("App update available: A App 1.0 → 1.1", edit)
        # The reported latest did not change, so no comment is posted.
        self.assertFalse(any(args[:2] == ("issue", "comment") for args in calls))

    def test_creates_issue_for_new_update_with_label(self) -> None:
        update = self.result("com.c.app", "C App", "3.0", "3.1", cav.STATUS_UPDATE)
        calls: list[tuple[str, ...]] = []

        def fake_gh(*args: str):
            calls.append(args)
            return subprocess.CompletedProcess(["gh", *args], 0, "https://example/12\n", "")

        with mock.patch.object(cav, "gh", side_effect=fake_gh), mock.patch.object(
            cav, "ensure_label"
        ) as ensure:
            cav.publish_issues([update], "1.0.0", "2026-01-01 00:00 UTC", "", {}, [])

        ensure.assert_called_once()
        create = next(args for args in calls if args[:2] == ("issue", "create"))
        self.assertIn("--label", create)
        self.assertIn(cav.REPORT_LABEL, create)
        self.assertIn("App update available: C App 3.0 → 3.1", create)

    def test_comments_when_reported_version_increases(self) -> None:
        update = self.result("com.a.app", "A App", "1.0", "1.2", cav.STATUS_UPDATE)
        issues = {
            "com.a.app": {
                "number": 10,
                "body": cav.app_marker("com.a.app")
                + "\n| App | Package | Supported | Latest | Sources |\n"
                "| --- | --- | --- | --- | --- |\n"
                "| A App | `com.a.app` | 1.0 | 1.1 | play 1.1 |\n",
            }
        }
        calls: list[tuple[str, ...]] = []

        def fake_gh(*args: str):
            calls.append(args)
            return subprocess.CompletedProcess(["gh", *args], 0, "", "")

        with mock.patch.object(cav, "gh", side_effect=fake_gh):
            cav.publish_issues(
                [update], "1.0.0", "2026-01-01 00:00 UTC", "", issues, []
            )
        self.assertTrue(any(args[:2] == ("issue", "comment") for args in calls))

    def test_stale_store_cannot_downgrade_or_close_outstanding_update(self) -> None:
        prior = self.result("com.a.app", "A App", "1.0", "1.2", cav.STATUS_UPDATE)
        body = cav.render_app_issue_body(prior, "1", "yesterday", "")
        issues = {"com.a.app": {"number": 10, "body": body}}
        for latest in ("1.0", "1.1"):
            with self.subTest(latest=latest), mock.patch.object(cav, "gh") as gh:
                result = cav.AppResult(prior.app, {"play": latest}, {"apkcube": "timeout"})
                cav.publish_issues([result], "1", "today", "", issues, [])
                gh.assert_not_called()

    def test_equivalent_and_older_versions_do_not_send_notifications(self) -> None:
        prior = self.result("com.a.app", "A App", "1.0", "1.2", cav.STATUS_UPDATE)
        body = cav.render_app_issue_body(prior, "1", "yesterday", "")
        issues = {"com.a.app": {"number": 10, "body": body}}
        for latest in ("1.2.0", "1.1"):
            result = self.result("com.a.app", "A App", "1.0", latest, cav.STATUS_UPDATE)
            with self.subTest(latest=latest), mock.patch.object(cav, "gh") as gh, mock.patch.object(
                cav.urllib.request, "urlopen"
            ) as post:
                gh.return_value.returncode = 0
                cav.publish_issues([result], "1", "today", "", issues, [])
                self.assertFalse(any(call.args[:2] == ("issue", "comment") for call in gh.call_args_list))
                cav.notify_discord("https://example.org", [result], "1", {"com.a.app": "1.2"})
                post.assert_not_called()

    def test_closes_legacy_tracking_issue(self) -> None:
        legacy = [{"number": 7, "body": cav.REPORT_MARKER}]
        calls: list[tuple[str, ...]] = []

        def fake_gh(*args: str):
            calls.append(args)
            return subprocess.CompletedProcess(["gh", *args], 0, "", "")

        with mock.patch.object(cav, "gh", side_effect=fake_gh):
            cav.publish_issues([], "1.0.0", "2026-01-01 00:00 UTC", "", {}, legacy)
        self.assertTrue(
            any(args[:3] == ("issue", "close", "7") for args in calls)
        )

    def test_find_report_issues_returns_none_on_gh_failure(self) -> None:
        failed = subprocess.CompletedProcess(["gh", "issue", "list"], 1, "", "auth error")
        stderr = io.StringIO()
        with (
            mock.patch.object(cav, "gh", return_value=failed),
            mock.patch.object(sys, "stderr", stderr),
        ):
            self.assertIsNone(cav.find_report_issues())
        self.assertIn("auth error", stderr.getvalue())

    def test_main_skips_issue_and_discord_when_issue_lookup_fails(self) -> None:
        with tempfile.TemporaryDirectory() as directory:
            patches_path = Path(directory) / "patches-list.json"
            patches_path.write_text(
                make_patches_list([patch("one", [package("com.a.app", "A App", ["1.0"])])]),
                encoding="utf-8",
            )
            json_out = Path(directory) / "report.json"
            summary_out = Path(directory) / "summary.md"
            sample_result = cav.AppResult(
                app=app("com.a.app", "A App", ("1.0",)),
                versions={"play": "1.1"},
            )
            stderr = io.StringIO()
            with (
                mock.patch.object(cav, "check_all", return_value=[sample_result]),
                mock.patch.object(cav, "find_report_issues", return_value=None),
                mock.patch.object(cav, "publish_issues") as publish,
                mock.patch.object(cav, "notify_discord") as notify,
                mock.patch.object(cav, "close_flaresolverr_session") as close_session,
                mock.patch.object(sys, "stderr", stderr),
                mock.patch.dict(
                    "os.environ",
                    {
                        "GITHUB_STEP_SUMMARY": str(summary_out),
                        "DISCORD_WEBHOOK_URL": "https://discord.example/hook",
                    },
                ),
            ):
                exit_code = cav.main(
                    ["--patches-list", str(patches_path), "--json-out", str(json_out)]
                )

            self.assertEqual(exit_code, 0)
            self.assertTrue(json_out.exists())
            self.assertTrue(summary_out.exists())
            publish.assert_not_called()
            notify.assert_not_called()
            close_session.assert_called_once()
            self.assertIn("Skipping issue updates and Discord notification", stderr.getvalue())


if __name__ == "__main__":
    unittest.main()
