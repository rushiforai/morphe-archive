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
from maintenance import config as config_file  # noqa: E402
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


class NotificationTest(unittest.TestCase):
    def test_a_reached_version_is_no_news(self):
        old = {"version": "2", "verify": {"version": "2", "status": C.REGRESSION}}
        for status in (C.CURRENT, C.SOURCE_BEHIND):
            self.assertIsNone(C.notification_fingerprint(dict(old, status=status)))
        self.assertIn(C.REGRESSION, C.notification_fingerprint(dict(old, status=C.NEWER_CONFIRMED)))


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

    def test_lagging_mirror_is_behind_not_current(self):
        r = C.discovery(self.e, [ok("apkpure", "1.9", ordering_confident=True)])
        self.assertEqual((r["status"], r["confidence"]), (C.SOURCE_BEHIND, None))
        r = C.discovery(self.e, [ok("apkpure", "2.0.1", ordering_confident=True)])
        self.assertEqual((r["status"], r["confidence"]), (C.CURRENT, "low"))

    def test_developer_older_than_target(self):
        r = C.discovery(self.e, [ok("github", "2.0.0", developer=True)])
        self.assertEqual((r["status"], r["version"], r["confidence"]), (C.SOURCE_BEHIND, "2.0.0", None))
        self.assertIn("older", r["note"])

    def test_a_stored_answer_is_judged_against_todays_target(self):
        def stored(status, version, source="play", **kw):
            return dict({"status": status, "version": version, "source": source, "verified": "1.9", "history": [],
                         "last_checked": "2026-12-20T00:00:00Z", "next_due": "2026-12-25T00:00:00Z"}, **kw)
        for app, want in ((stored(C.NEWER_CONFIRMED, "2.0.1"), C.CURRENT), (stored(C.NEWER_REPORTED, "2.0.0"), C.SOURCE_BEHIND),
                          (stored(C.CURRENT, "2.0.0"), C.SOURCE_BEHIND), (stored(C.CURRENT, "2.0.2"), C.NEWER_CONFIRMED),
                          (stored(C.NEWER_CONFIRMED, "2.0.2", "apkpure"), C.NEWER_CONFIRMED),
                          (stored(C.NEWER_REPORTED, "2.0.2", "apkpure"), C.NEWER_REPORTED)):
            state = {"apps": {"COMPATIBILITY_FOO": app}}
            self.assertEqual(R.rejudge(state, {"COMPATIBILITY_FOO": self.e}, S.now()), ["COMPATIBILITY_FOO"])
            new = state["apps"]["COMPATIBILITY_FOO"]
            self.assertEqual((new["status"], new["verified"]), (want, "2.0.1"))
            self.assertEqual((new["last_checked"], new["next_due"]), (app["last_checked"], app["next_due"]))
            self.assertEqual(R.rejudge(state, {"COMPATIBILITY_FOO": self.e}, S.now()), [])  # settled
        for status in (C.UNKNOWN, C.PROVIDER_FAILED, C.EXCLUDED):
            self.assertIsNone(C.rejudge(self.e, stored(status, "2.0.1")))
        self.assertEqual(R.rejudge({"apps": {"X": stored(C.CURRENT, "9")}}, {"X": self.e}, S.now(), {"com.foo": "frozen"}), [])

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

    def test_only_a_new_version_counts_as_a_release_seen(self):
        at = S.now()
        app = S.update_app(None, {"status": C.NEWER_CONFIRMED, "version": "2.0"}, at)
        later = at + timedelta(days=1)
        for result in ({"status": C.NEWER_CONFIRMED, "version": "2.0"}, {"status": C.UNKNOWN, "version": None},
                       {"status": C.SOURCE_BEHIND, "version": "1.9"}):
            new = S.update_app(app, result, later)
            self.assertEqual((new["history"], new["first_seen"]), (app["history"], S.iso(at)))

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


class KnownUpdateTest(unittest.TestCase):
    """GitHub names 2.1.0; then GitHub does not answer while the Play page still shows the target."""
    def setUp(self):
        self.e = {x["constant"]: x for x in parse_constants(text=SAMPLE)}["COMPATIBILITY_FOO"]
        self.at = S.now()
        self.target = C.discovery(self.e, [])["verified"]
        self.app = self.step({}, [ok("github", self.target, developer=True)], 0)
        self.app = self.step(self.app, [ok("github", "2.1.0", developer=True)], 1)

    def step(self, app, found, day):
        out = C.keep_known(app, C.discovery(self.e, found), {r["source"] for r in found if not r.get("whole")})
        return S.update_app(app, out, self.at + timedelta(days=day))

    def test_another_channel_cannot_take_it_back(self):
        app = self.step(self.app, [{"kind": "error", "source": "github", "error": "timeout"},
                                   ok("play", self.target, developer=True)], 16)
        self.assertEqual((app["status"], app["version"], app["source"]), (C.NEWER_CONFIRMED, "2.1.0", "github"))
        self.assertNotIn("caught_up", app)

    def test_its_own_channel_can_and_that_is_no_lead_time(self):
        app = self.step(self.app, [ok("github", self.target, developer=True)], 16)
        self.assertEqual(app["status"], C.CURRENT)
        self.assertNotIn("caught_up", app)  # nobody supported 2.1.0

    def test_a_channel_whose_releases_are_all_gone_does_not_hold_it(self):
        gone = {"kind": "no-data", "source": "github", "error": "no stable release matched", "whole": True}
        self.assertEqual(self.step(self.app, [gone, ok("play", self.target, developer=True)], 16)["status"], C.CURRENT)

    def test_only_a_list_without_any_stable_release_is_an_empty_channel(self):
        """The file got another name: the release is still there, so nothing was taken back."""
        cfg = {"github": "o/r", "asset_regex": r"^app-arm64.*\.apk$"}
        rel = {"tag_name": "v2.1.0", "assets": [{"name": "App_arm64.apk"}]}
        for releases, whole in (([rel], False), ([dict(rel, prerelease=True)], True), ([dict(rel, draft=True)], True), ([], True)):
            got = sources.github_lookup(type("C", (), {"json": lambda *a, **k: releases})(), "x", cfg)
            self.assertEqual((got["kind"], got["whole"]), ("no-data", whole))
            app = self.step(self.app, [got, ok("play", self.target, developer=True)], 16)
            self.assertEqual(app["status"], C.CURRENT if whole else C.NEWER_CONFIRMED)

    def test_a_channel_that_is_no_longer_asked_does_not_hold_it(self):
        self.assertEqual(self.step(self.app, [ok("play", self.target, developer=True)], 16)["status"], C.CURRENT)


class ReleaseTitleTest(unittest.TestCase):
    def pick(self, tag, name):
        return sources.github_pick([{"tag_name": "v5.2", "assets": []}, {"tag_name": tag, "name": name, "assets": []}], {})

    def test_words_in_a_title_do_not_hide_a_stable_release(self):
        for name in ("v5.3: link preview fixed", "5.3, thanks to all beta testers", "Dev tools 5.3", "5.3", None):
            self.assertEqual(self.pick("v5.3", name)["version"], "5.3", name)

    def test_a_pre_release_by_tag_or_by_its_whole_title(self):
        for tag, name in (("v5.3-beta1", None), ("v5.3", "App 5.3 beta 2"), ("v5.3", "5.3-rc1"), ("5.3", "App 5.3 (Preview)")):
            self.assertEqual((self.pick(tag, name)["version"], bool(self.pick(tag, name)["prerelease"])), ("5.2", True), name)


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


class PatchNamesTest(unittest.TestCase):
    def test_a_patch_that_needs_a_file_of_the_user_is_left_out_and_named(self):
        # Brave 1.101.68: the wallpaper patch had no image, failed, and the update looked like a regression.
        def patch(name, package="x", **option):
            return {"name": name, "compatiblePackages": [{"packageName": package}],
                    "options": [option] if option else []}
        doc = {"patches": [patch("Wallpaper", key="wallpaperFile", required=True, default=""),
                           patch("Font", key="fontFile", required=True, default=None),
                           patch("Accent", key="colour", required=True, default="#FFFFFF"),
                           patch("Label", key="label", required=False, default=""),
                           patch("Plain"), patch("Other app", package="y")]}
        with tempfile.TemporaryDirectory() as d:
            path = Path(d) / "patches-list.json"
            path.write_text(json.dumps(doc), encoding="utf-8")
            self.assertEqual(V.patch_names("x", path), (["Accent", "Label", "Plain"], ["Font", "Wallpaper"]))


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

    def test_play_is_asked_in_the_country_of_the_app(self):
        asked = []
        play = lambda package, country: asked.append((package, country)) or {"kind": "no-data", "source": "play"}  # noqa: E731
        lookups = R.Lookups(None, {"play_country": {"com.dk": "dk"}, "apkpure": False}, play=play)
        lookups.get("com.dk"), lookups.get("com.foo")
        self.assertEqual(asked, [("com.dk", "dk"), ("com.foo", "us")])
        seen = []
        sources.play_lookup("p", scraper=lambda p, lang, country: seen.append(country) or {}, country="dk")
        self.assertEqual(seen, ["dk"])

    def test_a_play_country_is_two_letters_and_belongs_to_a_supported_app(self):
        with tempfile.TemporaryDirectory() as d:
            for bad in ("DK", "Denmark", 45, None):
                (Path(d) / "c.json").write_text(json.dumps({"play_country": {"com.foo": bad}}), encoding="utf-8")
                with self.assertRaisesRegex(ValueError, "com.foo"):
                    config_file.load(Path(d) / "c.json")
        packages = {e["package"] for e in parse_constants(path=CONSTANTS)}
        self.assertLessEqual(set(config_file.load()["play_country"]), packages)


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

    def test_a_withdrawn_release_is_given_up_in_a_real_run(self):
        def status(found):
            self.cycle({"com.foo": found, "com.wear": []}, force_all=True)
            return json.loads((self.dir / "state.json").read_text())["apps"]["COMPATIBILITY_FOO"]["status"]
        old = C.discovery({x["constant"]: x for x in parse_constants(text=SAMPLE)}["COMPATIBILITY_FOO"], [])["verified"]
        page = ok("play", old, developer=True)
        self.assertEqual(status([ok("github", "2.1.0", developer=True)]), C.NEWER_CONFIRMED)
        self.assertEqual(status([{"kind": "error", "source": "github", "error": "timeout"}, page]), C.NEWER_CONFIRMED)
        nightly = [{"tag_name": f"v3.0-nightly{i}", "prerelease": True, "assets": []} for i in range(sources.PAGE)]
        for releases, after in ((nightly, C.NEWER_CONFIRMED), (nightly[1:], C.CURRENT)):
            client = SimpleNamespace(json=lambda url, cache=False, releases=releases: releases)
            answer = sources.github_lookup(client, "com.foo", {"github": "o/r"})
            self.assertEqual(answer["kind"], "no-data")
            self.assertEqual(status([answer, page]), after)  # 40 nightlies say nothing about older releases

    def test_an_unusable_source_map_ends_before_any_lookup(self):
        bad = self.dir / "bad.json"
        bad.write_text("[]", encoding="utf-8")
        lookups = FakeLookups({})
        self.assertEqual(R.discover(self.args(config=str(bad)), gh=FakeGitHub(), lookups=lookups), 2)
        self.assertEqual(lookups.calls, [])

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

    def test_patches_left_out_reach_the_dashboard(self):
        with tempfile.TemporaryDirectory() as d:
            st = {"apps": {"A": {"version": "1.2"}}}
            Path(d, "verify-p-x.json").write_text(json.dumps(
                {"constants": ["A"], "version": "1.2", "status": "APPLIES_CLEAN", "not_run": ["Wallpaper"]}), encoding="utf-8")
            R.merge_verifications(st, d)
            self.assertEqual(st["apps"]["A"]["verify"]["not_run"], ["Wallpaper"])
            self.assertIn("not run: Wallpaper", dashboard._verify_text(st["apps"]["A"]))

    def test_app_whose_patches_all_need_the_user_says_so(self):
        with tempfile.TemporaryDirectory() as d:
            prep = {"status": C.ACQUIRED_VERIFIED, "package": "com.foo", "apk_path": "x.apk", "version": "2"}
            Path(d, "prep.json").write_text(json.dumps(prep), encoding="utf-8")
            Path(d, "pl.json").write_text(json.dumps({"patches": [
                {"name": "Wallpaper", "compatiblePackages": [{"packageName": "com.foo"}],
                 "options": [{"key": "image", "required": True, "default": None}]}]}), encoding="utf-8")
            args = SimpleNamespace(prepared=str(Path(d, "prep.json")), patches_list=str(Path(d, "pl.json")),
                                   bundle=str(Path(d, "missing.mpp")), cli="cli.jar", work=d)
            res = V.apply(args)
            self.assertEqual((res["status"], res["not_run"]), (C.INCOMPLETE, ["Wallpaper"]))
            self.assertIn("from the user", res["reason"])

    def test_apply_without_bundle_is_incomplete_and_never_runs_cli(self):
        with tempfile.TemporaryDirectory() as d:
            prep = {"status": C.ACQUIRED_VERIFIED, "package": "com.foo", "apk_path": "x.apk", "constants": ["F"],
                    "version": "2", "evidence": {}}
            Path(d, "prep.json").write_text(json.dumps(prep), encoding="utf-8")
            Path(d, "pl.json").write_text(json.dumps({"patches": [
                {"name": "Disable ads", "compatiblePackages": [{"packageName": "com.foo"}]},
                {"name": "Other", "compatiblePackages": [{"packageName": "com.bar"}]},
                {"name": "Universal", "compatiblePackages": None}]}), encoding="utf-8")
            self.assertEqual(V.patch_names("com.foo", Path(d, "pl.json")), (["Disable ads"], []))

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

    def test_changes_outside_the_cut_lists_count(self):
        a = signature.from_comparison({**self.doc(), "code": {"digest": "1", "without_code": 0}})
        b = signature.from_comparison({**self.doc(), "code": {"digest": "2", "without_code": 0}})
        self.assertNotEqual(a["digest"], b["digest"])
        self.assertTrue(a["complete"])
        self.assertFalse(signature.from_comparison({**self.doc(), "code": {"digest": "1", "without_code": 3}})["complete"])
        self.assertFalse(signature.from_comparison(self.doc())["complete"])  # a receipt from before `code`

    def test_methods_known_only_by_name_are_counted(self):
        rows = [{"sig": "La/b;->c()V", "change": "changed"}, {"sig": "La/b;->d()V", "change": "added"},
                {"sig": "La/b;->e()V", "change": "removed"}, {"sig": "La/b;->f:I", "change": "changed"},
                {"sig": "Lapp/template/extension/x/Hook;->g()V", "change": "added"}]
        self.assertEqual(signature.compute(rows)["without_code"], 2)
        self.assertNotEqual(signature.compute(rows[:1])["digest"],
                            signature.compute([dict(rows[0], change="added")])["digest"])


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


    def test_what_a_mirror_or_a_lagging_source_says_is_marked(self):
        st, names = S.empty(), {f"COMPATIBILITY_{c}": c for c in "ABC"}
        st["apps"] = {"COMPATIBILITY_A": {"status": C.CURRENT, "verified": "1.0", "version": "1.0", "source": "apkpure"},
                      "COMPATIBILITY_B": {"status": C.CURRENT, "verified": "2.0", "version": "2.0", "source": "play"},
                      "COMPATIBILITY_C": {"status": C.SOURCE_BEHIND, "verified": "3.0", "version": "2.9", "source": "play"}}
        body = dashboard.render(st, names)
        self.assertIn("1 source behind, 2 current (1 by a mirror only)", body)
        self.assertIn("A 1.0 (mirror only), B 2.0\n", body)
        self.assertIn("Source behind (1)", body)
        self.assertIn("| C | 3.0 | 2.9 | play |", body)
        del st["apps"]["COMPATIBILITY_A"], st["apps"]["COMPATIBILITY_C"]
        body = dashboard.render(st, names)
        self.assertNotIn("mirror", body)
        self.assertNotIn("ource behind", body)


class ListingTest(unittest.TestCase):
    """The public store page: a page that could not be read is not a page without a version."""
    # Shaped after the two formats google-play-scraper's JavaScript sibling reads (lib/app.js 8babe29); not captured pages.
    DENSE = {"title": "X", "version": "3.1", "updated": 1_798_000_000}
    VARIES = {"title": "X", "version": "Varies with device", "updated": 1_798_000_000}
    SPARSE = {"title": "X", "version": "Varies with device", "updated": None}  # the library's defaults for paths it misses

    def ask(self, info):
        return sources.play_lookup("com.foo", scraper=lambda *a, **k: info)

    def test_both_formats(self):
        self.assertEqual((self.ask(self.DENSE)["version"], self.ask(self.DENSE)["listed"]), ("3.1", "2026-12-23T04:26:40Z"))
        varies, sparse = self.ask(self.VARIES), self.ask(self.SPARSE)
        self.assertEqual((varies["kind"], varies.get("miss")), ("no-data", None))
        self.assertEqual((sparse["kind"], sparse["miss"]), ("no-data", True))
        for odd in (True, "yesterday", -1, 10**15):
            self.assertIsNone(self.ask(dict(self.DENSE, updated=odd))["listed"])

    def foo(self, info, app=None, at=None):
        e = {x["constant"]: x for x in parse_constants(text=SAMPLE)}["COMPATIBILITY_FOO"]
        return S.update_app(app, C.discovery(e, [self.ask(info)]), at or S.now())

    def test_a_new_date_under_the_same_name_makes_the_app_due(self):
        at = S.parse_iso("2026-12-20T00:00:00Z")
        info = dict(self.DENSE, version="2.0.1")
        app = self.foo(info, at=at)
        self.assertNotIn("relisted", app)
        again = self.foo(info, app, at + timedelta(days=2))
        self.assertGreater(again["next_due"], S.iso(at + timedelta(days=2)))
        later = self.foo(dict(info, updated=info["updated"] + 86400), again, at + timedelta(days=4))
        self.assertEqual((later["relisted"], later["next_due"]), ("2026-12-24T04:26:40Z", S.iso(at + timedelta(days=4))))
        failed = S.update_app(later, {"status": C.PROVIDER_FAILED, "version": None, "verified": "2.0.1"}, at + timedelta(days=5))
        self.assertEqual(failed["relisted"], later["relisted"])  # a failed check forgets nothing
        self.assertNotIn("relisted", self.foo(dict(info, version="2.0.2", updated=info["updated"] + 90000), later))
        varies = self.foo(dict(self.VARIES, updated=info["updated"] + 5), self.foo(self.VARIES, at=at), at)
        self.assertIn("relisted", varies)  # the only early signal for an app that shows no version

    def test_a_new_target_ends_the_hint(self):
        app = {"status": C.CURRENT, "source": "play", "version": "2.0.1", "verified": "2.0.0", "verifiedCode": 2000,
               "relisted": "2026-12-24T00:00:00Z", "listed": "2026-12-24T00:00:00Z", "unread": True, "history": []}
        e = {x["constant"]: x for x in parse_constants(text=SAMPLE)}["COMPATIBILITY_FOO"]
        out = S.rejudge_app(app, C.rejudge(e, app), S.now())
        self.assertEqual((out.get("relisted"), out["listed"], out["unread"]), (None, "2026-12-24T00:00:00Z", True))

    def test_the_dashboard_counts_unread_pages_apart(self):
        st = S.empty()
        st["apps"] = {"COMPATIBILITY_FOO": self.foo(self.SPARSE), "COMPATIBILITY_BAR": self.foo(self.VARIES),
                      "COMPATIBILITY_WEAR": dict(self.foo(self.DENSE), relisted="2026-12-24T00:00:00Z")}
        body = dashboard.render(st, {"COMPATIBILITY_FOO": "Foo", "COMPATIBILITY_WEAR": "Wear"})
        self.assertIn("**1 store pages could not be read** (another page format, not \"no version shown\"): Foo\n", body)
        self.assertIn("maybe a rebuild (only a hint): Wear (2026-12-24)", body)
        back = S.decode(body)[0]["apps"]
        self.assertTrue(back["COMPATIBILITY_FOO"]["unread"])
        self.assertNotIn("unread", back["COMPATIBILITY_BAR"])
        self.assertEqual(back["COMPATIBILITY_WEAR"]["relisted"], "2026-12-24T00:00:00Z")


class SourceMapTest(unittest.TestCase):
    def test_the_real_map_and_the_older_shape(self):
        doc = config_file.load()
        self.assertIn("net.osmand", doc["excluded"])
        self.assertTrue(doc["github"]["com.adguard.android"]["version_only"])
        self.assertEqual(set(doc["direct_links"]) - {e["constant"] for e in parse_constants(CONSTANTS)}, set())
        with tempfile.TemporaryDirectory() as d:
            f = Path(d) / "m.json"
            f.write_text('{"packages": {"a": {"github": "o/r"}}, "ignored_packages": {"b": "why"}}', encoding="utf-8")
            old = config_file.load(f)
            self.assertEqual((old["github"], old["excluded"], old["direct_links"]), ({"a": {"github": "o/r"}}, {"b": "why"}, {}))
            for bad in ("", "[]", '{"github": []}', '{"github": {"a": "o/r"}}', '{"direct_links": {"A": {"slug": "x"}}}'):
                f.write_text(bad, encoding="utf-8")
                with self.assertRaises(ValueError):
                    config_file.load(f)

    def test_a_version_only_app_is_reported_and_never_verified_from_there(self):
        rels = [{"tag_name": "v2.1.0", "prerelease": False, "assets": [{"name": "x.apk", "browser_download_url": "u"}]}]
        rec = sources.github_pick(rels, {"github": "o/r", "version_only": True, "asset_regex": "apk$"})
        e = {x["constant"]: x for x in parse_constants(text=SAMPLE)}
        out = C.discovery(e["COMPATIBILITY_FOO"], [rec])
        self.assertEqual((out["status"], out["version"]), (C.NEWER_CONFIRMED, "2.1.0"))
        self.assertIn("is not where its APK comes from", out["note"])
        st = {"apps": {"COMPATIBILITY_FOO": out}}
        self.assertEqual(R.verify_matrix(st, e, ["COMPATIBILITY_FOO"], {"com.foo": [rec]}), [])


if __name__ == "__main__":
    unittest.main()
