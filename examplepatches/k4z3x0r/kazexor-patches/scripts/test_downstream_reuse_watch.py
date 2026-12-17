#!/usr/bin/env python3
"""Unit tests for scripts/downstream_reuse_watch.py."""
from __future__ import annotations

import base64
import json
import pathlib
import tempfile
import unittest
from unittest.mock import patch
from typing import Any, Dict, List, Optional, Tuple

import downstream_reuse_watch as watch


def _b64(text: str) -> str:
    return base64.b64encode(text.encode("utf-8")).decode("ascii")


class FakeHttpClient(watch.HttpClient):
    def __init__(self, routes: Dict[Tuple[str, str], Tuple[int, Any, Dict[str, str]]]) -> None:
        super().__init__(github_token="test-token-placeholder", timeout_sec=5)
        self.routes = routes
        self.calls: List[Tuple[str, str, Optional[Dict[str, Any]]]] = []

    def request_json(
        self,
        url: str,
        method: str = "GET",
        payload: Optional[Dict[str, Any]] = None,
        extra_headers: Optional[Dict[str, str]] = None,
    ) -> Tuple[int, Optional[Any], Dict[str, str]]:
        self._validate_url(url)
        self.calls.append((method, url, payload))
        if (method, url) in self.routes:
            return self.routes[(method, url)]
        return 404, None, {}


class DownstreamReuseWatchTests(unittest.TestCase):
    def _seed_local_repo(self, root: pathlib.Path) -> None:
        (root / "patches-list.json").write_text(
            json.dumps({
                "version": "1.106.0",
                "patches": [
                    {
                        "name": "Offline VietQR, OCR & Entity Studio",
                        "description": "Offline live scannable VietQR invoice PNG card renderer for 45 VN NAPAS banks with CRC-16, group bill splitter, and CCCD anti-fraud watermark.",
                        "compatiblePackages": [{"packageName": "com.zing.zalo"}],
                    },
                    {
                        "name": "Analog Film, 3D LUT & Optical FX Studio",
                        "description": "15 GPU iOS film filters, Fujifilm recipe book .kxfilm codes, Laplacian best-shot sharpness ranker, and custom .cube 3D LUT grading.",
                        "compatiblePackages": [{"packageName": "com.locket.Locket"}],
                    },
                    {
                        "name": "Custom app name",
                        "description": "Changes the launcher display label.",
                        "compatiblePackages": [{"packageName": "com.locket.Locket"}],
                    },
                ],
            }),
            encoding="utf-8",
        )

    def test_token_scoped_to_github_origin_without_redirects(self) -> None:
        client = watch.HttpClient(github_token="fixture")
        with patch.object(watch.urllib.request, "urlopen", side_effect=OSError) as send:
            client.request_json("https://morphe-patches.software/data/catalog.json?q=api.github.com")
            self.assertFalse(send.call_args.args[0].has_header("Authorization"))
            client.request_json("https://api.github.com/repos/example/project")
            req = send.call_args.args[0]
            self.assertTrue(req.has_header("Authorization"))
            self.assertNotIn("Authorization", req.headers)
            for url in ["https://api.github.com:8443/", "https://user@api.github.com/"]:
                with self.assertRaises(ValueError):
                    client.request_json(url)

    def test_url_allowlist_blocks_untrusted_hosts_and_http(self) -> None:
        client = watch.HttpClient()
        with self.assertRaises(ValueError):
            client.request_json("http://api.github.com/repos/k4z3x0r/kazexor-patches")
        with self.assertRaises(ValueError):
            client.request_json("https://evil.example.com/data/catalog.json")

    def test_catalog_detects_exact_feature_and_description_copy_while_ignoring_generic(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = pathlib.Path(td)
            self._seed_local_repo(root)
            fps = watch.load_local_fingerprints(root)

            catalog = {
                "compatibilities": [
                    [{"packageName": "com.zing.zalo"}],
                    [{"packageName": "com.locket.Locket"}],
                ],
                "bundles": [
                    {
                        "source": "github",
                        "repo": "thief/rebranded-zalo",
                        "name": "Rebranded Zalo",
                        "author": "thief",
                        "patches": [
                            {
                                "name": "Totally Renamed Payment Suite",
                                "description": "Offline live scannable VietQR invoice PNG card renderer for 45 VN NAPAS banks with CRC-16, group bill splitter, and CCCD anti-fraud watermark.",
                                "compatiblePackagesKey": 0,
                            },
                            {
                                "name": "Analog Film, 3D LUT & Optical FX Studio",
                                "description": "Filters and LUTs.",
                                "compatiblePackagesKey": 1,
                            },
                        ],
                    },
                    {
                        "source": "github",
                        "repo": "innocent/other-patches",
                        "name": "Innocent Bundle",
                        "author": "innocent",
                        "patches": [
                            {
                                "name": "Custom app name",
                                "description": "Changes app name on launcher.",
                                "compatiblePackagesKey": 1,
                            },
                        ],
                    },
                    {
                        "source": "github",
                        "repo": "rushiforai/morphe-archive",
                        "name": "Archive",
                        "author": "rushiforai",
                        "patches": [
                            {
                                "name": "Offline VietQR, OCR & Entity Studio",
                                "description": "Mirror copy.",
                                "compatiblePackagesKey": 0,
                            },
                        ],
                    },
                ],
            }

            hits = watch.scan_morphe_catalog(catalog, fps, watch.DEFAULT_ALLOWLIST_REPOS)
            self.assertIn("thief/rebranded-zalo", hits)
            self.assertNotIn("innocent/other-patches", hits)
            self.assertNotIn("rushiforai/morphe-archive", hits)

            thief = hits["thief/rebranded-zalo"]
            self.assertEqual(len(thief["exact_name_hits"]), 1)
            self.assertGreaterEqual(len(thief["feature_signature_hits"]), 2)
            self.assertEqual(len(thief["description_overlap_hits"]), 1)
            self.assertGreaterEqual(thief["description_overlap_hits"][0]["jaccard"], 0.55)

    def test_end_to_end_tiers_classification_and_rate_limit_graceful_stop(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = pathlib.Path(td)
            self._seed_local_repo(root)

            q0 = watch.urllib.parse.quote('"app.zaxor" -repo:k4z3x0r/kazexor-patches', safe="")
            q1 = watch.urllib.parse.quote('"AuroraRedactor" -repo:k4z3x0r/kazexor-patches', safe="")

            routes: Dict[Tuple[str, str], Tuple[int, Any, Dict[str, str]]] = {
                # Tier 1B forks
                ("GET", f"{watch.GITHUB_API_BASE}/repos/{watch.OWNER_REPO}/forks?per_page=100&sort=newest&page=1"): (
                    200,
                    [
                        {
                            "full_name": "mirror/clean-fork",
                            "html_url": "https://github.com/mirror/clean-fork",
                            "owner": {"login": "mirror"},
                            "default_branch": "main",
                            "pushed_at": "2026-12-11T00:00:00Z",
                            "stargazers_count": 0,
                            "archived": False,
                        },
                        {
                            "full_name": "badfork/stripped-patches",
                            "html_url": "https://github.com/badfork/stripped-patches",
                            "owner": {"login": "badfork"},
                            "default_branch": "main",
                            "pushed_at": "2026-12-11T01:00:00Z",
                            "stargazers_count": 2,
                            "archived": False,
                        },
                    ],
                    {},
                ),
                ("GET", f"{watch.GITHUB_API_BASE}/repos/{watch.OWNER_REPO}/compare/main...mirror:main"): (
                    200,
                    {"ahead_by": 0, "behind_by": 5, "status": "behind", "commits": []},
                    {},
                ),
                ("GET", f"{watch.GITHUB_API_BASE}/repos/{watch.OWNER_REPO}/compare/main...badfork:main"): (
                    200,
                    {
                        "ahead_by": 3,
                        "behind_by": 0,
                        "status": "ahead",
                        "commits": [{"sha": "abcdef123456", "commit": {"message": "rebrand as MyPatches"}}],
                    },
                    {},
                ),
                # Tier 2 code search (first succeeds, second hits rate limit 403)
                ("GET", f"{watch.GITHUB_API_BASE}/search/code?q={q0}&per_page=30"): (
                    200,
                    {
                        "total_count": 3,
                        "items": [
                            {"repository": {"full_name": "good/credit-repo"}, "path": "src/A.kt"},
                            {"repository": {"full_name": "partial/no-notice"}, "path": "src/B.kt"},
                            {"repository": {"full_name": "noise/expired-domains"}, "path": "06/23/52"},
                        ],
                    },
                    {},
                ),
                ("GET", f"{watch.GITHUB_API_BASE}/search/code?q={q1}&per_page=30"): (
                    403,
                    {"message": "API rate limit exceeded"},
                    {"x-ratelimit-remaining": "0"},
                ),
                # Tier 3 audits
                ("GET", f"{watch.GITHUB_API_BASE}/repos/badfork/stripped-patches"): (
                    200,
                    {"full_name": "badfork/stripped-patches", "fork": True, "license": {"spdx_id": "MIT"}, "description": "My own patches"},
                    {},
                ),
                ("GET", f"{watch.GITHUB_API_BASE}/repos/badfork/stripped-patches/contents/README.md"): (
                    200,
                    {"content": _b64("# My own patches\n100% original")},
                    {},
                ),
                ("GET", f"{watch.GITHUB_API_BASE}/repos/good/credit-repo"): (
                    200,
                    {"full_name": "good/credit-repo", "fork": False, "license": {"spdx_id": "GPL-3.0"}, "description": "Uses k4z3x0r/kazexor-patches"},
                    {},
                ),
                ("GET", f"{watch.GITHUB_API_BASE}/repos/good/credit-repo/contents/NOTICE"): (
                    200,
                    {"content": _b64("KazeXor NOTICE https://github.com/k4z3x0r/kazexor-patches")},
                    {},
                ),
                ("GET", f"{watch.GITHUB_API_BASE}/repos/good/credit-repo/contents/README.md"): (
                    200,
                    {"content": _b64("Credits https://github.com/k4z3x0r/kazexor-patches")},
                    {},
                ),
                ("GET", f"{watch.GITHUB_API_BASE}/repos/partial/no-notice"): (
                    200,
                    {"full_name": "partial/no-notice", "fork": False, "license": {"spdx_id": "GPL-3.0"}, "description": "Auto-sync from k4z3x0r/kazexor-patches"},
                    {},
                ),
                ("GET", f"{watch.GITHUB_API_BASE}/repos/partial/no-notice/contents/README.md"): (
                    200,
                    {"content": _b64("Synced from k4z3x0r/kazexor-patches")},
                    {},
                ),
            }

            client = FakeHttpClient(routes)
            report = watch.run_watch(
                root=root,
                client=client,
                allowlist=watch.DEFAULT_ALLOWLIST_REPOS,
                skip_catalog=True,
                skip_forks=False,
                enable_code_search=True,
                max_search_queries=3,
                search_delay_sec=0.0,
                sleep_fn=lambda _: None,
            )

            by_repo = {f["repo"]: f for f in report["findings"]}
            self.assertEqual(by_repo["badfork/stripped-patches"]["status"], "STRIPPED_NOTICE")
            self.assertEqual(by_repo["badfork/stripped-patches"]["severity"], "HIGH")
            self.assertEqual(by_repo["partial/no-notice"]["status"], "PARTIAL_ATTRIBUTION")
            self.assertEqual(by_repo["partial/no-notice"]["severity"], "MEDIUM")
            self.assertEqual(by_repo["good/credit-repo"]["status"], "ATTRIBUTION_INTACT")
            self.assertEqual(by_repo["good/credit-repo"]["severity"], "INFO")
            self.assertEqual(by_repo["mirror/clean-fork"]["status"], "MIRROR_FORK_SYNC")
            self.assertEqual(by_repo["mirror/clean-fork"]["severity"], "INFO")
            self.assertNotIn("noise/expired-domains", by_repo)
            self.assertTrue(report["summary"]["code_search_rate_limited"])
            self.assertEqual(report["summary"]["code_search_queries_executed"], 1)

            md = watch.build_markdown_report(report)
            self.assertIn("STRIPPED_NOTICE", md)
            self.assertIn("badfork/stripped-patches", md)
            self.assertIn("partial/no-notice", md)

    def test_publish_owner_tracking_issue_updates_existing_or_creates_new(self) -> None:
        issues_url = f"{watch.GITHUB_API_BASE}/repos/{watch.OWNER_REPO}/issues?state=open&per_page=50"
        patch_url = f"{watch.GITHUB_API_BASE}/repos/{watch.OWNER_REPO}/issues/99"
        client = FakeHttpClient({
            ("GET", issues_url): (200, [{"number": 99, "title": watch.TRACKING_ISSUE_TITLE}], {}),
            ("PATCH", patch_url): (200, {"number": 99, "html_url": "https://github.com/k4z3x0r/kazexor-patches/issues/99"}, {}),
        })
        res = watch.publish_owner_tracking_issue(client, watch.OWNER_REPO, "# Report")
        self.assertTrue(res["published"])
        self.assertEqual(res["action"], "updated")
        self.assertEqual(res["issue_number"], 99)

        create_url = f"{watch.GITHUB_API_BASE}/repos/{watch.OWNER_REPO}/issues"
        client_new = FakeHttpClient({
            ("GET", issues_url): (200, [], {}),
            ("POST", create_url): (201, {"number": 100, "html_url": "https://github.com/k4z3x0r/kazexor-patches/issues/100"}, {}),
        })
        res_new = watch.publish_owner_tracking_issue(client_new, watch.OWNER_REPO, "# New Report")
        self.assertTrue(res_new["published"])
        self.assertEqual(res_new["action"], "created")
        self.assertEqual(res_new["issue_number"], 100)


if __name__ == "__main__":
    unittest.main()
