"""Tests for .github/scripts/maintenance (no network, no APKs)."""
import io
import itertools
import json
import sys
import tempfile
import unittest
import urllib.error
from datetime import timedelta
from pathlib import Path
from types import SimpleNamespace

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from maintenance import classify as C  # noqa: E402
from maintenance import dashboard, issues, signature, sources  # noqa: E402
from maintenance import run as R  # noqa: E402
from maintenance import state as S  # noqa: E402
from maintenance import verify_public as V  # noqa: E402
from maintenance.net import Client, HttpError  # noqa: E402
from maintenance.targets import parse_constants, verified_target  # noqa: E402
from maintenance.versions import compare, newest_version  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]
CONSTANTS = ROOT / "patches/src/main/kotlin/app/template/patches/shared/Constants.kt"

SAMPLE = '''
object Constants {
    // val COMPATIBILITY_OLD = Compatibility(name = "Old", packageName = "x.old", targets = listOf(AppTarget(version = "1")))
    val COMPATIBILITY_FOO = Compatibility(
        name = "Foo App",
        packageName = "com.foo",
        signatures = setOf("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"), // CN=Foo
        targets = listOf(
            // 2026-12-01: updated to version 2.0
            AppTarget(version = "2.0.1", versionCode = 2_001, minSdk = 26),
        ),
    )
    val COMPATIBILITY_BAR = Compatibility(
        name = "Bar",
        packageName = "com.bar",
        targets = listOf(AppTarget(version = null)),
    )
    val COMPATIBILITY_WEAR = Compatibility(
        name = "Wearish",
        packageName = "com.wear",
        targets = listOf(AppTarget(version = "236.25", versionCode = 2360)),
    )
}
'''


def ok(source, version, developer=False, **kw):
    return {"kind": "ok", "source": source, "version": version, "versionCode": kw.pop("code", None),
            "developer": developer, "confidence": "high" if developer else "medium", **kw}


class TargetsTest(unittest.TestCase):
    def test_sample(self):
        e = {x["constant"]: x for x in parse_constants(text=SAMPLE)}
        self.assertEqual(set(e), {"COMPATIBILITY_FOO", "COMPATIBILITY_BAR", "COMPATIBILITY_WEAR"})
        self.assertEqual(e["COMPATIBILITY_FOO"]["signers"], ["a" * 64])
        t = verified_target(e["COMPATIBILITY_FOO"])
        self.assertEqual((t["version"], t["versionCode"]), ("2.0.1", 2001))
        self.assertTrue(verified_target(e["COMPATIBILITY_BAR"])["any_version"])

    def test_real_constants_every_entry_has_package_and_one_target(self):
        entries = parse_constants(CONSTANTS)
        self.assertGreater(len(entries), 100)
        for e in entries:
            self.assertTrue(e["package"], e["constant"])
            self.assertGreaterEqual(len(e["targets"]), 1, e["constant"])
            self.assertTrue(e["signers"], f"{e['constant']} has no signer pin")

    def test_parity_with_local_update_scout(self):
        scout_dir = ROOT / ".claude" / "tools"
        if not (scout_dir / "update_scout.py").is_file():
            self.skipTest("private Update Scout not present (CI)")
        sys.path.insert(0, str(scout_dir))
        try:
            import update_scout  # noqa: PLC0415
        except Exception as e:  # noqa: BLE001 - optional local dependency chain
            self.skipTest(f"update_scout not importable: {e}")
        mine = {e["constant"]: (e["package"], verified_target(e)) for e in parse_constants(CONSTANTS)}
        theirs = {e["constant"]: (e["package"], update_scout.verified_target(e))
                  for e in update_scout.parse_constants(str(CONSTANTS))}
        self.assertEqual(mine, theirs)


class VersionsTest(unittest.TestCase):
    T = {"version": "2.0.1", "versionCode": 2001, "any_version": False, "known": True, "versionCodes": None}

    def test_compare(self):
        self.assertEqual(compare(self.T, "2.0.2", None, False)[0], "NEWER")
        self.assertEqual(compare(self.T, "2.0.1", 2001, False)[0], "CURRENT")
        self.assertEqual(compare(self.T, "2.0.0", None, False)[0], "OLDER-ON-PLAY")
        self.assertEqual(compare(self.T, "2.1w", None, False)[0], "AMBIGUOUS")  # Wear build
        self.assertEqual(compare(self.T, "20.1", None, True)[0], "AMBIGUOUS")  # scheme mismatch on a mirror
        self.assertEqual(compare(self.T, "2.0.2", 1999, False)[0], "AMBIGUOUS")  # name and code disagree

    def test_newest_version_unsorted(self):
        info = newest_version(["26.11.16", "6.0.5", "26.11.30"])
        self.assertEqual(info["latest"], "26.11.30")
        self.assertFalse(info["ordering_confident"])


class ClassifyTest(unittest.TestCase):
    def setUp(self):
        self.e = {x["constant"]: x for x in parse_constants(text=SAMPLE)}["COMPATIBILITY_FOO"]

    def test_developer_source_confirms(self):
        r = C.discovery(self.e, [ok("github", "2.1.0", developer=True)])
        self.assertEqual((r["status"], r["version"]), (C.NEWER_CONFIRMED, "2.1.0"))

    def test_single_mirror_only_reports(self):
        r = C.discovery(self.e, [ok("apkpure", "2.1.0", ordering_confident=True)])
        self.assertEqual(r["status"], C.NEWER_REPORTED)

    def test_two_mirrors_agree(self):
        r = C.discovery(self.e, [ok("apkpure", "2.1.0", ordering_confident=True), ok("fdroid", "2.1.0")])
        self.assertEqual(r["status"], C.NEWER_CONFIRMED)

    def test_unsorted_mirror_list_still_only_reports(self):
        r = C.discovery(self.e, [ok("apkpure", "2.1.0", ordering_confident=False)])
        self.assertEqual(r["status"], C.NEWER_REPORTED)
        r = C.discovery(self.e, [ok("apkpure", "20.1", ordering_confident=False)])
        self.assertEqual(r["status"], C.AMBIGUOUS)  # different version scheme

    def test_lagging_mirror_is_unknown_not_current(self):
        r = C.discovery(self.e, [ok("apkpure", "1.9", ordering_confident=True)])
        self.assertEqual((r["status"], r["version"]), (C.UNKNOWN, None))
        r = C.discovery(self.e, [ok("apkpure", "2.0.1", ordering_confident=True)])
        self.assertEqual((r["status"], r["confidence"]), (C.CURRENT, "low"))

    def test_developer_older_than_target(self):
        r = C.discovery(self.e, [ok("github", "2.0.0", developer=True)])
        self.assertEqual(r["status"], C.CURRENT)
        self.assertIn("older", r["note"])

    def test_failures(self):
        r = C.discovery(self.e, [{"kind": "rate-limited", "source": "play", "error": "429"}])
        self.assertEqual(r["status"], C.PROVIDER_FAILED)
        r = C.discovery(self.e, [{"kind": "no-data", "source": "play", "error": "Varies with device"}])
        self.assertEqual(r["status"], C.UNKNOWN)

    def test_excluded_and_any_version(self):
        self.assertEqual(C.discovery(self.e, [], "frozen")["status"], C.EXCLUDED)
        bar = {x["constant"]: x for x in parse_constants(text=SAMPLE)}["COMPATIBILITY_BAR"]
        self.assertEqual(C.discovery(bar, [])["status"], C.EXCLUDED)

    def test_numeric_not_lexical_ordering(self):
        r = C.discovery(self.e, [ok("play", "2.10.0", developer=True), ok("github", "2.9.0", developer=True)])
        self.assertEqual(r["version"], "2.10.0")


class MetricsTest(unittest.TestCase):
    def test_lead_time_when_support_catches_up(self):
        at = S.now()
        app = S.update_app(None, {"status": C.NEWER_CONFIRMED, "version": "2.0", "verified": "1.0"}, at)
        later = at + timedelta(days=3)
        app = S.update_app(app, {"status": C.CURRENT, "version": "2.0", "verified": "2.0"}, later)
        self.assertEqual(app["caught_up"], {"version": "2.0", "days": 3.0})
        app = S.update_app(app, {"status": C.CURRENT, "version": "2.0", "verified": "2.0"}, later)
        self.assertNotIn("caught_up", app)  # counted once

    def test_run_metrics_are_kept_bounded_and_sanitised(self):
        state = S.empty()
        report = {"seconds": 44.8, "targets": 119, "due": 119, "checked": 119, "answered": 108,
                  "statuses": {C.NEWER_CONFIRMED: 12, C.UNKNOWN: 10}, "requests": {"api.github.com": 3},
                  "caught_up": [{"constant": "X", "days": 2.0}, {"constant": "Y", "days": 5.0}]}
        for _ in range(S.METRICS + 5):
            R.record_metrics(state, report, [C.APPLIES_CLEAN, C.FINGERPRINT_DRIFT], 3, "live", False)
        self.assertEqual(len(state["metrics"]), S.METRICS)
        m = state["metrics"][-1]
        self.assertEqual((m["newer"], m["unknown"], m["verified"], m["verify_ok"], m["lead_days"]), (12, 10, 2, 1, 5.0))
        state["metrics"].append({"at": "not a date", "checked": 5})
        state["metrics"].append({"at": m["at"], "checked": -4, "seconds": "x", "evil": "<script>"})
        clean, _ = S.sanitize(state)
        self.assertEqual(len(clean["metrics"]), S.METRICS - 1)  # last 60 kept, the invalid one dropped
        self.assertNotIn("checked", clean["metrics"][-1])  # negative counts are rejected
        self.assertNotIn("evil", clean["metrics"][-1])
        self.assertNotIn("seconds", clean["metrics"][-1])
        body = dashboard.render(clean, {}, {"checked": 1})
        self.assertIn("Recent runs", body)
        decoded, note = S.decode(body)
        self.assertEqual(len(decoded["metrics"]), S.METRICS - 1)


class ModeSwitchTest(unittest.TestCase):
    def test_live_run_does_not_inherit_dry_run_notifications(self):
        dry = {"mode": "dry-run", "apps": {"X": {"notified": "fp"}}, "links": {"242": ["pkg=x:v=1"]}}
        live = R.for_mode(json.loads(json.dumps(dry)), True)
        self.assertNotIn("notified", live["apps"]["X"])
        self.assertNotIn("links", live)
        again = R.for_mode(json.loads(json.dumps(dry)), False)  # dry runs keep their own markers
        self.assertEqual(again["apps"]["X"]["notified"], "fp")
        kept = R.for_mode(dict(dry, mode="live"), True)  # a state written live keeps them
        self.assertEqual(kept["links"], {"242": ["pkg=x:v=1"]})
        self.assertEqual(S.sanitize({"mode": "live"})[0]["mode"], "live")
        self.assertEqual(S.sanitize({"mode": "<b>"})[0]["mode"], "dry-run")


class VerifyRetryTest(unittest.TestCase):
    def test_incomplete_is_retried_three_times_final_results_are_not(self):
        import tempfile
        from maintenance import run as R
        entry = {"constant": "COMPATIBILITY_F", "package": "f.pkg", "formFactor": "MOBILE", "abis": []}
        cache = {"f.pkg": [{"source": "github", "kind": "ok", "asset": {"url": "u", "digest": "d"}}]}
        state = {"apps": {"COMPATIBILITY_F": {"status": C.NEWER_CONFIRMED, "source": "github", "version": "2"}}}
        matrix = lambda: R.verify_matrix(state, {"COMPATIBILITY_F": entry}, ["COMPATIBILITY_F"], cache)
        with tempfile.TemporaryDirectory() as out:
            for attempt in (1, 2, 3):
                self.assertEqual(len(matrix()), 1, attempt)
                Path(out, "verify-f.json").write_text(json.dumps(
                    {"constants": ["COMPATIBILITY_F"], "version": "2", "status": C.INCOMPLETE}))
                R.merge_verifications(state, out)
            self.assertEqual(state["apps"]["COMPATIBILITY_F"]["verify"]["attempts"], 3)
            self.assertEqual(matrix(), [])  # gave up after three INCOMPLETE runs
            state["apps"]["COMPATIBILITY_F"]["verify"] = {"status": C.FINGERPRINT_DRIFT, "version": "2"}
            self.assertEqual(matrix(), [])  # deterministic results are final
            state["apps"]["COMPATIBILITY_F"]["version"] = "3"
            self.assertEqual(len(matrix()), 1)  # a new version is verified again


class BumpConstantsTest(unittest.TestCase):
    def test_version_only_target_and_comments(self):
        from maintenance import verify_public
        text = (
            'object C {\n    val COMPATIBILITY_X = Compatibility(\n        packageName = "x",\n'
            '        targets = listOf(\n            AppTarget(\n'
            '                // was version = "0.9" until 2026-01-01\n'
            '                version = "1.0",\n                isExperimental = true,\n            ),\n        )\n    )\n}\n')
        out = verify_public.bump_constants(text, "COMPATIBILITY_X", "1.1", 1234)
        self.assertIn('version = "1.1"', out)
        self.assertIn('// was version = "0.9"', out)  # the comment is untouched
        self.assertNotIn("versionCode", out)          # version-only pins stay version-only
        coded = text.replace('version = "1.0",', 'version = "1.0",\n                versionCode = 100,')
        out = verify_public.bump_constants(coded, "COMPATIBILITY_X", "1.1", 1234)
        self.assertIn("versionCode = 1234", out)
        self.assertIn('// was version = "0.9"', out)


class VariantTest(unittest.TestCase):
    EXTRA = '''
    val COMPATIBILITY_FOO_EXPERIMENTAL = Compatibility(
        name = "Foo App",
        packageName = "com.foo",
        signatures = setOf("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"),
        targets = listOf(AppTarget(version = "2.0.1", versionCode = 2_001)),
    )
    val COMPATIBILITY_FOO_TV = Compatibility(
        name = "Foo App (TV)",
        packageName = "com.foo",
        formFactor = FormFactor.TV,
        signatures = setOf("AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"),
        targets = listOf(AppTarget(version = "2.0.1", versionCode = 2_002)),
    )
'''

    def entries(self):
        return {x["constant"]: x for x in parse_constants(text=SAMPLE + self.EXTRA)}

    def test_artifact_keys(self):
        from maintenance.targets import artifact_key
        e = self.entries()
        self.assertEqual(artifact_key(e["COMPATIBILITY_FOO"]), artifact_key(e["COMPATIBILITY_FOO_EXPERIMENTAL"]))
        self.assertEqual(e["COMPATIBILITY_FOO_TV"]["formFactor"], "TV")
        self.assertNotEqual(artifact_key(e["COMPATIBILITY_FOO"]), artifact_key(e["COMPATIBILITY_FOO_TV"]))

    def test_tv_build_is_noted_and_never_verified_from_the_phone_asset(self):
        e = self.entries()
        r = C.discovery(e["COMPATIBILITY_FOO_TV"], [ok("github", "2.1.0", developer=True)])
        self.assertEqual((r["status"], r["confidence"]), (C.NEWER_CONFIRMED, "medium"))
        self.assertIn("TV build", r["note"])
        st = {"apps": {c: {"status": C.NEWER_CONFIRMED, "source": "github", "version": "2.1.0"}
                       for c in ("COMPATIBILITY_FOO", "COMPATIBILITY_FOO_EXPERIMENTAL", "COMPATIBILITY_FOO_TV")}}
        cache = {"com.foo": [{"source": "github", "kind": "ok", "asset": {"url": "u"}}]}
        m = R.verify_matrix(st, e, list(st["apps"]), cache)
        self.assertEqual([j["constants"] for j in m], ["COMPATIBILITY_FOO,COMPATIBILITY_FOO_EXPERIMENTAL"])


class StateTest(unittest.TestCase):
    def test_round_trip_and_corruption(self):
        st = S.empty()
        st["apps"]["COMPATIBILITY_X"] = {"status": "CURRENT", "history": []}
        back, why = S.decode("text\n" + S.encode(st))
        self.assertIsNone(why)
        self.assertEqual(back["apps"], st["apps"])
        for bad in ("", "<!-- heval-maintenance:state !!!! -->", "<!-- heval-maintenance:state QUJD -->"):
            fresh, why = S.decode(bad)
            self.assertEqual(fresh["apps"], {})
            self.assertTrue(why)

    def test_cadence(self):
        at = S.now()
        app = {"history": [{"version": str(i), "seen": S.iso(at - timedelta(days=12 * (5 - i)))} for i in range(5)]}
        self.assertEqual(S.interval(app), timedelta(days=4))
        self.assertEqual(S.interval({"history": []}), S.DEFAULT_INTERVAL)
        fast = {"history": [{"version": str(i), "seen": S.iso(at - timedelta(hours=10 * i))} for i in range(4)]}
        self.assertEqual(S.interval(fast), S.MIN_INTERVAL)

    def test_new_candidate_drops_old_verification(self):
        at = S.now()
        app = S.update_app({"version": "2.1", "verify": {"version": "2.1", "status": "APPLIES_CLEAN"}},
                           {"status": C.NEWER_CONFIRMED, "version": "2.2"}, at)
        self.assertNotIn("verify", app)
        self.assertEqual(app["first_seen"], S.iso(at))


class UntrustedStateTest(unittest.TestCase):
    def test_hostile_content_is_dropped(self):
        st = S.empty()
        st["apps"] = {"COMPATIBILITY_OK": {"status": "CURRENT", "note": "x" * 5000, "evil": {"a": 1},
                                           "history": [{"version": "1", "seen": "2026-01-01T00:00:00Z"},
                                                       {"version": "2", "seen": "not a date"}, "junk"],
                                           "verify": {"status": "APPLIES_CLEAN", "version": "1",
                                                      "evidence": {"applied": "PASS", "x" * 99: "PASS"}}},
                      "not_a_constant": {"status": "CURRENT"},
                      "COMPATIBILITY_BADSTATUS": {"status": "SHIPPED"},
                      "COMPATIBILITY_BADTYPE": "string"}
        st["links"] = {"242": ["<!-- heval-maintenance:pkg=com.x:v=1 -->", "<script>"], "x": ["a"]}
        back, why = S.decode(S.encode(st))
        self.assertEqual(set(back["apps"]), {"COMPATIBILITY_OK"})
        ok = back["apps"]["COMPATIBILITY_OK"]
        self.assertNotIn("evil", ok)
        self.assertEqual(len(ok["note"]), 300)
        self.assertEqual([h["version"] for h in ok["history"]], ["1"])
        self.assertEqual(list(ok["verify"]["evidence"]), ["applied"])
        self.assertEqual(back["links"], {"242": ["<!-- heval-maintenance:pkg=com.x:v=1 -->"]})
        self.assertIn("dropped 3", why)

    def test_edited_duplicated_or_inflating_blocks_are_refused(self):
        block = S.encode(S.empty())
        payload = block.split()[-2]
        self.assertIn("checksum", S.decode(f"<!-- {S.MARKER} sha256:{'0' * 16} {payload} -->")[1])
        self.assertEqual(S.decode(block + block)[1], "several state blocks")
        import base64, zlib  # noqa: E401
        bomb = base64.b64encode(zlib.compress(b"{" + b" " * 5_000_000 + b"}", 9)).decode()
        self.assertIn("beyond", S.decode(f"<!-- {S.MARKER} {bomb} -->")[1])

    def test_only_the_bots_dashboard_is_used(self):
        fake = {"number": 1, "body": dashboard.MARKER, "user": {"login": "someone"}}
        real = {"number": 9, "body": dashboard.MARKER, "user": {"login": "github-actions[bot]"}}
        self.assertEqual(dashboard.find([fake, real])["number"], 9)
        self.assertIsNone(dashboard.find([fake]))

    def test_live_recovers_from_cache_when_dashboard_state_is_corrupt(self):
        with tempfile.TemporaryDirectory() as d:
            cached = S.empty()
            cached["apps"]["COMPATIBILITY_FOO"] = {"status": "CURRENT", "history": []}
            Path(d, "state.json").write_text(json.dumps(cached), encoding="utf-8")
            board = {"number": 7, "state": "open", "body": dashboard.MARKER + f"\n<!-- {S.MARKER} sha256:{'0' * 16} QUJD -->"}
            gh = FakeGitHub(live=True, issues_=[board])
            state, found, why = R.load_state(gh, str(Path(d, "state.json")))
            self.assertEqual(found["number"], 7)
            self.assertIn("COMPATIBILITY_FOO", state["apps"])
            self.assertIn("recovered from the cache", why)
            state, _, why = R.load_state(gh, None)
            self.assertEqual(state["apps"], {})
            self.assertIn("starting fresh", why)


class SourcesTest(unittest.TestCase):
    def test_github_pick_channels_and_asset(self):
        cfg = {"asset_regex": r"arm64\.apk$", "exclude_name_regex": "(?i)nightly"}
        rels = [
            {"tag_name": "v1.3.0", "name": "Nightly", "prerelease": False, "assets": [{"name": "a-arm64.apk"}]},
            {"tag_name": "v1.2.10", "prerelease": False,
             "assets": [{"name": "a-arm64.apk", "browser_download_url": "u", "digest": "sha256:ab"}]},
            {"tag_name": "v1.2.9", "prerelease": False, "assets": [{"name": "a-arm64.apk"}]},
            {"tag_name": "v1.2.11", "prerelease": True, "assets": [{"name": "a-arm64.apk"}]},
            {"tag_name": "v1.4", "prerelease": False, "assets": [{"name": "x86.apk"}]},
        ]
        r = sources.github_pick(rels, cfg)
        self.assertEqual((r["version"], r["prerelease"], r["asset"]["url"]), ("1.2.10", "1.2.11", "u"))

    def test_apkeep_one_line_listing(self):
        out = ("Versions available for com.sofascore.results on APKPure:\n"
               "| 24.06.19, 25.10.23, 26.11.23, 26.11.30, 6.0.5\n")
        self.assertEqual(sources.parse_apkeep_list(out), ["24.06.19", "25.10.23", "26.11.23", "26.11.30", "6.0.5"])
        self.assertEqual(newest_version(sources.parse_apkeep_list(out))["latest"], "26.11.30")

    def test_breaker_opens(self):
        b = sources.Breaker(limit=2)
        b.record("x", {"kind": "error"})
        self.assertTrue(b.allowed("x"))
        b.record("x", {"kind": "error"})
        self.assertFalse(b.allowed("x"))
        b.record("y", {"kind": "rate-limited"})
        self.assertFalse(b.allowed("y"))

    def test_apkpure_parsing_and_missing_tool(self):
        fake = lambda *a, **k: SimpleNamespace(stdout=b"Versions available for com.foo:\n2.0.1\n2.1.0\n",  # noqa: E731
                                               stderr=b"", returncode=0)
        r = sources.apkpure_lookup("com.foo", apkeep="apkeep", run=fake)
        self.assertEqual(r["version"], "2.1.0")
        self.assertEqual(sources.apkpure_lookup("com.foo", apkeep="", run=fake)["kind"] in ("unavailable", "ok"), True)

    def test_play_varies_is_no_data(self):
        self.assertEqual(sources.play_lookup("p", scraper=lambda *a, **k: {"version": "Varies with device"})["kind"],
                         "no-data")
        self.assertEqual(sources.play_lookup("p", scraper=lambda *a, **k: {"version": "3.1"})["version"], "3.1")


class NetTest(unittest.TestCase):
    def test_retries_then_succeeds_and_etag(self):
        calls = []

        class Resp(io.BytesIO):
            headers = {"ETag": "W/1"}

            def __enter__(self):
                return self

            def __exit__(self, *a):
                return False

        def opener(req, timeout):
            calls.append(req.get_header("If-none-match"))
            if len(calls) == 1:
                raise urllib.error.HTTPError(req.full_url, 503, "busy", {}, io.BytesIO(b""))
            if len(calls) == 3:
                raise urllib.error.HTTPError(req.full_url, 304, "same", {}, io.BytesIO(b""))
            return Resp(b'{"a": 1}')

        c = Client(sleep=lambda s: None, opener=opener)
        self.assertEqual(c.json("https://api.github.com/x", cache=True), {"a": 1})
        self.assertEqual(c.json("https://api.github.com/x", cache=True), {"a": 1})  # 304 -> cached body
        self.assertEqual(calls, [None, None, "W/1"])

    def test_gives_up(self):
        def opener(req, timeout):
            raise urllib.error.HTTPError(req.full_url, 500, "down", {}, io.BytesIO(b""))
        with self.assertRaises(HttpError):
            Client(sleep=lambda s: None, opener=opener, retries=2).request("https://x/y")


class FakeGitHub:
    def __init__(self, live=False, issues_=None, comments=None):
        self.live, self.planned = live, []
        self._issues = issues_ or []
        self._comments = comments or {}
        self.created = None

    def bot_issues(self):
        return [i for i in self._issues if dashboard.MARKER in (i.get("body") or "")]

    def open_issues(self):
        return [i for i in self._issues if dashboard.MARKER not in (i.get("body") or "")]

    def comments(self, n):
        return self._comments.get(n, [])

    def create_issue(self, title, body, labels=()):
        self.planned.append({"action": "create_issue", "path": "issues"})
        self.created = body
        return {"number": 900}

    def edit_issue(self, n, body):
        self.planned.append({"action": "edit_issue", "path": f"issues/{n}"})

    def comment(self, n, body):
        self.planned.append({"action": "comment", "path": f"issues/{n}", "text": body})
        self._comments.setdefault(n, []).append({"body": body})

    def add_labels(self, n, labels):
        self.planned.append({"action": "add_labels", "path": f"issues/{n}"})


class FakeLookups:
    def __init__(self, answers):
        self.answers, self.cache, self.stats, self.calls = answers, {}, {}, []
        self.breaker = sources.Breaker()

    def get(self, package):
        self.calls.append(package)
        self.cache[package] = self.answers.get(package, [])
        return self.cache[package]


class RunTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.dir = Path(self.tmp.name)
        (self.dir / "Constants.kt").write_text(SAMPLE, encoding="utf-8")
        self.config = self.dir / "config.json"
        self.config.write_text(json.dumps({"github": {}, "excluded": {}}), encoding="utf-8")

    def tearDown(self):
        self.tmp.cleanup()

    def args(self, **kw):
        base = dict(repo="o/r", mode="dry-run", out=str(self.dir / "out"), state_file=str(self.dir / "state.json"),
                    constants=str(self.dir / "Constants.kt"), config=str(self.config), only=None, force_all=False,
                    cache_dir=None, budget_s=1000)
        base.update(kw)
        return SimpleNamespace(**base)

    def cycle(self, answers, gh=None, **kw):
        gh = gh or FakeGitHub()
        lookups = FakeLookups(answers)
        R.discover(self.args(**kw), gh=gh, lookups=lookups)
        R.report(self.args(**kw), gh=gh)
        return gh, lookups

    def test_repeat_runs_do_not_renotify_and_respect_cadence(self):
        answers = {"com.foo": [ok("play", "2.1.0", developer=True)], "com.wear": [ok("play", "236.25", True)]}
        gh, lookups = self.cycle(answers)
        comments = [p for p in gh.planned if p["action"] == "comment"]
        self.assertEqual(len(comments), 1)  # one digest for the new Foo update
        self.assertIn("Foo App", comments[0]["text"])
        st = json.loads((self.dir / "state.json").read_text())
        self.assertEqual(st["apps"]["COMPATIBILITY_FOO"]["status"], C.NEWER_CONFIRMED)
        # Second run at once: nothing is due, nothing is looked up, no comment.
        gh2, lookups2 = self.cycle(answers)
        self.assertEqual(lookups2.calls, [])
        self.assertFalse([p for p in gh2.planned if p["action"] == "comment"])
        # Forced run with the same answers: looked up again, still no new comment.
        gh3, lookups3 = self.cycle(answers, force_all=True)
        self.assertTrue(lookups3.calls)
        self.assertFalse([p for p in gh3.planned if p["action"] == "comment"])

    def test_user_issue_is_linked_once(self):
        user = {"number": 242, "title": "feat: Update Foo App to 2.1.0", "body": "", "labels": []}
        gh = FakeGitHub(issues_=[user])
        self.cycle({"com.foo": [ok("play", "2.1.0", developer=True)]}, gh=gh)
        acts = [(p["action"], p["path"]) for p in gh.planned]
        self.assertIn(("add_labels", "issues/242"), acts)
        self.assertIn(("comment", "issues/242"), acts)
        gh.planned.clear()
        self.cycle({"com.foo": [ok("play", "2.1.0", developer=True)]}, gh=gh, force_all=True)
        self.assertNotIn(("comment", "issues/242"), [(p["action"], p["path"]) for p in gh.planned])

    def test_partial_on_budget(self):
        gh = FakeGitHub()
        ticks = itertools.count(0, 600)
        rc = R.discover(self.args(budget_s=500), gh=gh, lookups=FakeLookups({}), clock=lambda: next(ticks))
        self.assertEqual(rc, R.EXIT_PARTIAL)
        rep = json.loads((self.dir / "out/report.json").read_text())
        self.assertTrue(rep["stopped_early"])
        self.assertLess(rep["checked"], rep["due"])

    def test_live_conflict_refuses_to_write(self):
        st = S.empty()
        st["revision"] = 5
        board = {"number": 7, "state": "open", "body": dashboard.MARKER + "\n" + S.encode(st)}
        gh = FakeGitHub(live=True, issues_=[board])
        R.discover(self.args(mode="live"), gh=gh, lookups=FakeLookups({}))
        st["revision"] = 6  # someone else wrote meanwhile
        board["body"] = dashboard.MARKER + "\n" + S.encode(st)
        self.assertEqual(R.report(self.args(mode="live"), gh=gh), R.EXIT_CONFLICT)
        self.assertFalse(gh.planned)

    def test_bot_and_dashboard_are_never_linked(self):
        board = {"number": 7, "title": "Maintenance dashboard", "body": dashboard.MARKER, "labels": []}
        self.assertEqual(issues.candidates([board], "Foo App", "com.foo", "2.1", dashboard_number=7), [])
        closed_ok = {"number": 8, "title": "Foo App update 2.1", "labels": [{"name": "wontfix"}]}
        self.assertEqual(issues.candidates([closed_ok], "Foo App", "com.foo", "2.1"), [])


class NamesTest(unittest.TestCase):
    def test_variant_names_are_distinct(self):
        n = R.display_names({"COMPATIBILITY_BRAVE": {"name": "Brave"}, "COMPATIBILITY_BRAVE_EXPERIMENTAL": {"name": "Brave"},
                             "COMPATIBILITY_FOO": {"name": "Foo"}})
        self.assertEqual(n, {"COMPATIBILITY_BRAVE": "Brave", "COMPATIBILITY_BRAVE_EXPERIMENTAL": "Brave (experimental)",
                             "COMPATIBILITY_FOO": "Foo"})


class IssueSyncTest(unittest.TestCase):
    def test_variants_of_one_package_comment_once_and_mirrors_never(self):
        gh = FakeGitHub(issues_=[])
        user = {"number": 242, "title": "feat: Update Brave to 1.101.63", "body": "", "labels": []}
        st = {"apps": {"BRAVE": {"status": C.NEWER_CONFIRMED, "version": "1.101.63", "source": "github"},
                       "BRAVE_EXP": {"status": C.NEWER_CONFIRMED, "version": "1.101.63", "source": "github"},
                       "FOO": {"status": C.NEWER_REPORTED, "version": "2.2", "source": "apkpure"}}}
        names = {"BRAVE": "Brave", "BRAVE_EXP": "Brave", "FOO": "Foo App"}
        packages = {"BRAVE": "com.brave.browser", "BRAVE_EXP": "com.brave.browser", "FOO": "com.foo"}
        foo = {"number": 5, "title": "Update Foo App please", "body": "", "labels": []}
        issues.sync(gh, st, names, packages, [user, foo], "new-dashboard")
        acts = [(p["action"], p["path"]) for p in gh.planned]
        self.assertEqual(acts, [("add_labels", "issues/242"), ("comment", "issues/242")])


class VerifyFlowTest(unittest.TestCase):
    def test_matrix_one_job_per_package_version(self):
        st = {"apps": {c: {"status": C.NEWER_CONFIRMED, "source": "github", "version": "1.2"} for c in ("A", "B")}}
        st["apps"]["C"] = {"status": C.NEWER_CONFIRMED, "source": "play", "version": "9"}
        st["apps"]["D"] = {"status": C.NEWER_CONFIRMED, "source": "github", "version": "3",
                           "verify": {"version": "3", "status": "APPLIES_CLEAN"}}
        entries = {"A": {"package": "p.x"}, "B": {"package": "p.x"}, "C": {"package": "p.y"}, "D": {"package": "p.z"}}
        cache = {p: [{"source": "github", "kind": "ok", "asset": {"url": "u"}}] for p in ("p.x", "p.y", "p.z")}
        m = R.verify_matrix(st, entries, ["A", "B", "C", "D"], cache)
        self.assertEqual([(j["package"], j["constants"], j["id"]) for j in m], [("p.x", "A,B", "p-x")])

    def test_merge_ignores_stale_and_corrupt_results(self):
        with tempfile.TemporaryDirectory() as d:
            st = {"apps": {"A": {"version": "1.3"}, "B": {"version": "1.2"}}}
            Path(d, "verify-p-x.json").write_text(json.dumps(
                {"constants": ["A", "B"], "version": "1.2", "status": "APPLIES_CLEAN"}), encoding="utf-8")
            Path(d, "verify-bad.json").write_text("{not json", encoding="utf-8")
            Path(d, "verify-matrix.json").write_text('{"include": []}', encoding="utf-8")
            R.merge_verifications(st, d)
            self.assertNotIn("verify", st["apps"]["A"])  # result is for an older candidate
            self.assertEqual(st["apps"]["B"]["verify"]["status"], "APPLIES_CLEAN")

    def test_apply_without_bundle_is_incomplete_and_never_runs_cli(self):
        with tempfile.TemporaryDirectory() as d:
            prep = {"status": C.ACQUIRED_VERIFIED, "package": "com.foo", "apk_path": "x.apk", "constants": ["F"],
                    "version": "2", "evidence": {}}
            Path(d, "prep.json").write_text(json.dumps(prep), encoding="utf-8")
            Path(d, "pl.json").write_text(json.dumps({"patches": [
                {"name": "Disable ads", "compatiblePackages": [{"packageName": "com.foo"}]},
                {"name": "Other", "compatiblePackages": [{"packageName": "com.bar"}]},
                {"name": "Universal", "compatiblePackages": None}]}), encoding="utf-8")
            self.assertEqual(V.patch_names("com.foo", Path(d, "pl.json")), ["Disable ads"])

            def boom(*a, **k):
                raise AssertionError("CLI must not run")
            args = SimpleNamespace(prepared=str(Path(d, "prep.json")), patches_list=str(Path(d, "pl.json")),
                                   bundle=str(Path(d, "missing.mpp")), cli="cli.jar", work=d)
            res = V.apply(args, run=boom)
            self.assertEqual(res["status"], C.INCOMPLETE)
            self.assertNotIn("apk_path", res)

    def test_failed_prepare_passes_through(self):
        with tempfile.TemporaryDirectory() as d:
            Path(d, "prep.json").write_text(json.dumps({"status": C.SIGNER_MISMATCH}), encoding="utf-8")
            args = SimpleNamespace(prepared=str(Path(d, "prep.json")))
            self.assertEqual(V.apply(args)["status"], C.SIGNER_MISMATCH)

    def test_cli_result_parsing_rejects_partial_documents(self):
        with tempfile.TemporaryDirectory() as d:
            p = Path(d, "r.json")
            p.write_text(json.dumps({"appliedPatches": ["A"], "failedPatches": [], "success": True,
                                     "stepResults": [{"success": True}]}), encoding="utf-8")
            self.assertTrue(V.parse_cli_result(p)["steps_ok"])
            p.write_text(json.dumps({"appliedPatches": ["A"], "success": True}), encoding="utf-8")
            self.assertIsNone(V.parse_cli_result(p))
            self.assertIsNone(V.parse_cli_result(Path(d, "missing.json")))


class VerifyPublicTest(unittest.TestCase):
    def test_bump_constants(self):
        new = V.bump_constants(SAMPLE, "COMPATIBILITY_FOO", "2.1.0", 2100)
        e = {x["constant"]: x for x in parse_constants(text=new)}
        self.assertEqual(verified_target(e["COMPATIBILITY_FOO"])["version"], "2.1.0")
        self.assertEqual(verified_target(e["COMPATIBILITY_FOO"])["versionCode"], 2100)
        self.assertIn("// 2026-12-01: updated to version 2.0", new)  # comments untouched
        with self.assertRaises(ValueError):
            V.bump_constants(SAMPLE, "COMPATIBILITY_MISSING", "1", 1)

    def test_badging(self):
        info = V.parse_badging("package: name='com.foo' versionCode='2100' versionName='2.1.0' platformBuild\n"
                               "native-code: 'arm64-v8a' 'x86_64'\n")
        self.assertEqual((info["package"], info["versionCode"], info["abis"]), ("com.foo", 2100, ["arm64-v8a", "x86_64"]))

    def test_classify_apply(self):
        names = ["A", "B"]
        good = {"applied": names, "failed": [], "success": True, "steps_ok": True}
        self.assertEqual(V.classify_apply(names, good, 0)[0], C.APPLIES_CLEAN)
        drift = dict(good, applied=["A"], failed=[{"name": "B", "error": "Failed to match the fingerprint"}])
        self.assertEqual(V.classify_apply(names, drift, 1)[0], C.FINGERPRINT_DRIFT)
        self.assertEqual(V.classify_apply(names, dict(good, applied=["A"]), 0)[0], C.INCOMPLETE)
        self.assertEqual(V.classify_apply(names, None, 0)[0], C.INCOMPLETE)

    def test_signer_mismatch_stops_before_bump(self):
        tmp = tempfile.TemporaryDirectory()
        d = Path(tmp.name)
        (d / "Constants.kt").write_text(SAMPLE, encoding="utf-8")

        class Resp(io.BytesIO):
            def __enter__(self):
                return self

            def __exit__(self, *a):
                return False

        def fake_run(cmd, **kw):
            if "verify" in cmd:
                return SimpleNamespace(returncode=0, stdout="Signer #1 certificate SHA-256 digest: " + "b" * 64 + "\n",
                                       stderr="")
            return SimpleNamespace(returncode=0, stdout="package: name='com.foo' versionCode='2100' "
                                   "versionName='2.1.0'\n", stderr="")
        args = SimpleNamespace(constants_list="COMPATIBILITY_FOO", version="2.1.0", asset_url="https://x/a.apk",
                               asset_digest=None, constants=str(d / "Constants.kt"), work=str(d / "w"))
        orig = V.build_tool
        V.build_tool = lambda name: name
        try:
            res = V.prepare(args, run=fake_run, opener=lambda req, timeout: Resp(b"apk"))
        finally:
            V.build_tool = orig
        self.assertEqual(res["status"], C.SIGNER_MISMATCH)
        self.assertEqual((d / "Constants.kt").read_text(encoding="utf-8"), SAMPLE)  # never bumped
        tmp.cleanup()


class SignatureTest(unittest.TestCase):
    def rows(self, cls, op="invoke-static", owner="Lbp1;"):
        sig = f"{owner}-><init>(Ljava/lang/String;)V"
        before = {"sig": sig, "insns": [{"op": "invoke-direct", "ref": "Ljava/lang/Object;-><init>()V", "r": [0]}]}
        after = {"sig": sig, "insns": [
            {"op": op, "ref": f"Lapp/template/extension/flashscore/RatingScale;->colour(Ljava/lang/String;)"
                                 f"Ljava/lang/String;", "r": [3]},
            {"op": "move-result-object", "r": [3]},
            {"op": "invoke-direct", "ref": "Ljava/lang/Object;-><init>()V", "r": [0]}]}
        return [{"sig": sig}, {"sig": sig, "side": "before", "body": before}, {"sig": sig, "side": "after", "body": after}]

    def test_r8_rename_is_equal_opcode_change_is_not(self):
        a = signature.compute(self.rows("x", owner="Lbp1;"))
        b = signature.compute(self.rows("x", owner="Lzq7;"))
        self.assertEqual(a["digest"], b["digest"])
        c = signature.compute(self.rows("x", op="invoke-virtual"))
        self.assertNotEqual(a["digest"], c["digest"])
        self.assertFalse(signature.explain(a, c)["same"])

    def test_kept_names_are_kept(self):
        self.assertEqual(signature.normalize_ref("Lcom/brave/Foo;->bar()V"), "Lcom/brave/Foo;->bar()V")
        self.assertEqual(signature.normalize_ref("Lbp1;->a:Ljava/lang/String;"), "L?;->?:Ljava/lang/String;")


class ComparisonSignatureTest(unittest.TestCase):
    def doc(self, owner="LA/l;", lit=None):
        before = [{"o": "4", "op": "packed-switch", "r": "[2]", "offset": "654"},
                  {"o": "7", "op": "iget-object", "r": "[0, 8]", "ref": f"{owner}->k:Ljava/lang/Object;"}]
        after = [{"o": "4", "op": "packed-switch", "r": "[2]", "offset": "656"},
                 {"o": "7", "op": "invoke-static", "r": "[0]", "lit": lit,
                  "ref": "Lapp/template/extension/x/Hook;->skip()Z"},
                 {"o": "9", "op": "iget-object", "r": "[0, 8]", "ref": f"{owner}->k:Ljava/lang/Object;"}]
        return {"methods": [{"sig": f"{owner}->run()V", "change": "changed", "window": [before, after]}],
                "fields": [{"sig": "Lapp/template/extension/x/Hook;->HOSTS:Ljava/util/Set;", "change": "added"}],
                "resources": ["assets/www/index.html"], "manifest_unchanged": True}

    def test_same_change_after_r8_rename_and_offset_shift(self):
        a = signature.from_comparison(self.doc("LA/l;"), ["Disable ads"])
        b = signature.from_comparison(self.doc("Lzq/b;"), ["Disable ads"])
        self.assertEqual(a["digest"], b["digest"])

    def test_different_patch_set_or_change_differs(self):
        a = signature.from_comparison(self.doc(), ["Disable ads"])
        self.assertNotEqual(a["digest"], signature.from_comparison(self.doc(), ["Disable ads", "X"])["digest"])
        self.assertNotEqual(a["digest"], signature.from_comparison(self.doc(lit=1), ["Disable ads"])["digest"])


class DashboardTest(unittest.TestCase):
    def test_render_contains_state_and_sections(self):
        st = S.empty()
        st["apps"] = {"COMPATIBILITY_FOO": {"status": C.NEWER_CONFIRMED, "verified": "2.0.1", "version": "2.1",
                                            "source": "github", "verify": {"status": "APPLIES_CLEAN",
                                                                           "evidence": {"applied": "PASS"}}},
                      "COMPATIBILITY_BAR": {"status": C.EXCLUDED, "note": "frozen"}}
        body = dashboard.render(st, {"COMPATIBILITY_FOO": "Foo App", "COMPATIBILITY_BAR": "Bar"})
        self.assertIn("## Needs attention", body)
        self.assertIn("APPLIES_CLEAN (applied)", body)
        self.assertIn("Bar: frozen", body)
        self.assertEqual(S.decode(body)[0]["apps"], S.sanitize(st)[0]["apps"])
        self.assertLess(len(body), 65000)


if __name__ == "__main__":
    unittest.main()
