#!/usr/bin/env python3
"""Unit tests for scripts/ — the parts that need neither an APK nor androguard.

Covers the coupling between the Python tools and the Kotlin sources (the
fingerprints regex, the optional-target detection, Constants.kt), and the
dex checks in verify_patched.py against small fake method bodies.

Run from the repo root:
    python3 -m unittest discover -s scripts/tests
"""

from __future__ import annotations

import re
import sys
import unittest
from pathlib import Path
from types import SimpleNamespace

SCRIPTS = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(SCRIPTS))

import preflight_fingerprints as preflight  # noqa: E402
import verify_patched as verify  # noqa: E402


def method(name, descriptor, flags=0, *insns):
    """A DexMethod whose method_ref yields (name, output) instructions."""
    ref = SimpleNamespace(
        get_instructions=lambda: (
            SimpleNamespace(get_name=lambda n=n: n, get_output=lambda o=o: o) for n, o in insns
        )
    )
    return preflight.DexMethod(name=name, descriptor=descriptor, access_flags=flags, method_ref=ref)


def index_of(*classes):
    return {cls: list(methods) for cls, methods in classes}


def heuristic(report, name):
    return next(h for h in report if h["heuristic"] == name)


class KotlinCoupling(unittest.TestCase):
    def test_every_fingerprint_block_is_parsed(self):
        source = preflight.FINGERPRINTS_KT.read_text(encoding="utf-8")
        declared = re.findall(r"^object (\w+Fingerprint) : Fingerprint\(", source, re.MULTILINE)
        self.assertEqual(declared, [fp.name for fp in preflight.parse_fingerprints()])

    def test_every_fingerprint_is_stubbed_and_every_stub_target_exists(self):
        defined = {fp.name for fp in preflight.parse_fingerprints()}
        referenced = set()
        for kt in preflight.SHEALTH_DIR.glob("*.kt"):
            if kt.name != "Fingerprints.kt":
                referenced.update(re.findall(r"\b(\w+Fingerprint)\b", kt.read_text(encoding="utf-8")))
        self.assertEqual(referenced, defined)

    def test_optional_targets_are_declared(self):
        fingerprints = preflight.parse_fingerprints()
        preflight.mark_optional(fingerprints)
        optional = {fp.name for fp in fingerprints if fp.optional}
        self.assertTrue(optional)
        self.assertLessEqual(optional, {fp.name for fp in fingerprints})

    def test_targets_are_versions_newest_first(self):
        targets = preflight.supported_targets()
        as_tuples = [tuple(map(int, t.split("."))) for t in targets]
        self.assertTrue(all(len(t) == 4 for t in as_tuples), targets)
        self.assertEqual(as_tuples, sorted(as_tuples, reverse=True))


class FingerprintChecks(unittest.TestCase):
    FP = preflight.Fingerprint("ExampleFingerprint", "Lx/A;", "run", ["PRIVATE", "STATIC"], "Z", ["I"])

    def test_status_by_shape(self):
        cases = {
            "OK": method("run", "(I)Z", 0xA),
            "FLAGS_MISMATCH": method("run", "(I)Z", 0x1),  # public, not private static
            "SIG_MISMATCH": method("run", "(J)Z", 0xA),
            "MISSING_METHOD": method("walk", "(I)Z", 0xA),
        }
        for status, m in cases.items():
            with self.subTest(status=status):
                self.assertEqual(preflight.check_fingerprint(self.FP, index_of(("Lx/A;", [m])))["status"], status)
        self.assertEqual(preflight.check_fingerprint(self.FP, {})["status"], "MISSING_CLASS")


class Heuristics(unittest.TestCase):
    KNOX = "Lcom/samsung/android/service/health/security/"
    ROOT_CHECK = ("invoke-static", f"{KNOX}KnoxControl;->checkWarrantyBit(Ljava/lang/String;)I")

    def test_counts_only_methods_matching_the_kotlin_predicates(self):
        k = self.KNOX
        index = index_of(
            ("Lx/HomeAppCloseActivity;", [
                method("isRooted", "()Z", preflight.PRIVATE, self.ROOT_CHECK),
                method("isRootedPublic", "()Z", preflight.PUBLIC, self.ROOT_CHECK),  # Kotlin requires private
            ]),
            ("Lx/KnoxHandlerViewModel;", [
                method("isEnabled", "()Z", 0, ("iget-boolean", "v0, p0, Lx;->a:Z")),
                method("setEnabled", "(Z)V", 0, ("iput-boolean", "p1, p0, Lx;->a:Z")),
                method("helper", "()Z", preflight.STATIC, ("iget-boolean", "v0, v1, Lx;->a:Z")),  # static: skipped
            ]),
            ("Lx/Root;", [method("isRooted", "(Ljava/io/File;)Z", preflight.STATIC, ("const-string", '"$this$isRooted"'))]),
            (f"{k}sak/SakChecker;", [method("isSakSupported", "()Z", preflight.PUBLIC, ("const/4", "v0, 0x1"), ("return", "v0"))]),
            ("Lqsv;", [method("isSakSupported", "()Z", preflight.PUBLIC, ("const/4", "v0, 0x1"), ("return", "v0"))]),
            ("Labstract;", [method("isSakSupported", "()Z", preflight.ABSTRACT)]),
            ("Lx/promotion/discoverplus/j;", [
                method("load", "(Lx;Ljava/lang/Object;)Ljava/lang/Object;", preflight.STATIC, ("const-string", '"SHEALTH#PromotionDiscoverCardViewModel"')),
            ]),
        )
        report = preflight.run_heuristics(index, [b"com.osp.app.signin", b"com.osp.app.signin"])
        hits = {h["heuristic"]: h["hits"] for h in report}
        self.assertEqual(hits["oobe_knox_popup_launcher"], 0)
        self.assertEqual(hits["home_app_close_root_check"], 1)
        self.assertEqual(hits["knox_handler_viewmodel_getter"], 1)
        self.assertEqual(hits["knox_handler_viewmodel_setter"], 1)
        self.assertEqual(hits["rooted_file_check"], 1)
        self.assertEqual(hits["obfuscated_sak_checker"], 1)
        self.assertEqual(hits["promotion_display_path"], 1)
        self.assertEqual(hits["signin_package_strings"], 2)
        # Drift intel: the matched root check is excluded, the public
        # (unmatched) checkWarrantyBit caller is reported.
        intel = next(h for h in report if h["heuristic"] == "drift_intel")["intel"]
        self.assertEqual(intel[0]["classes"], ["Lx/HomeAppCloseActivity;->isRootedPublic"])

    def test_popup_launcher_needs_all_three_markers(self):
        def launcher(*insns):
            return index_of(("Lx/Oobe;", [method("launch", "(Landroid/app/Activity;Z)V", 0, *insns)]))

        markers = [("const-class", "Lx/HomeAppCloseActivity;"), ("const-string", '"OOBE_ERROR_KNOX"'), ("const-string", '"extra_error_code"')]
        self.assertEqual(heuristic(preflight.run_heuristics(launcher(*markers), []), "oobe_knox_popup_launcher")["hits"], 1)
        for drop in range(len(markers)):
            with self.subTest(dropped=drop):
                partial = [m for i, m in enumerate(markers) if i != drop]
                self.assertEqual(heuristic(preflight.run_heuristics(launcher(*partial), []), "oobe_knox_popup_launcher")["hits"], 0)

    def test_provider_fetch_is_only_required_without_the_6x_redirect(self):
        six_x = ("Lcom/samsung/android/sdk/healthdata/privileged/samsungaccount/SamsungAccountUtils;", [
            method("getSamsungAccountId", "(Landroid/content/Context;)Ljava/lang/String;", preflight.PRIVATE),
        ])
        empty = preflight.run_heuristics(index_of(six_x), [])
        self.assertEqual(heuristic(empty, "account_provider_fetch"), {"heuristic": "account_provider_fetch", "required": False, "hits": 0, "classes": [], "status": "INFO"})

        fetch = method("invokeSuspend", "(Ljava/lang/Object;)Ljava/lang/Object;", preflight.PUBLIC, ("const-string", '"getSamsungAccountId"'), ("invoke-virtual", "Landroid/content/ContentResolver;->call(Ljava/lang/String;)Ljava/lang/Object;"))
        found = preflight.run_heuristics(index_of(("Lx/SamsungAccountDataSourceImpl$1;", [fetch])), [])
        self.assertEqual(heuristic(found, "account_provider_fetch")["status"], "OK")
        missing = preflight.run_heuristics(index_of(("Lx/SamsungAccountDataSourceImpl$1;", [method("other", "()V", 0)])), [])
        self.assertEqual(heuristic(missing, "account_provider_fetch")["status"], "NO_TARGET")


class VerifyChecks(unittest.TestCase):
    SOURCE = "Lx/SamsungAccountDataSourceImpl$fetchAccountId$2;"
    FETCH = method("invokeSuspend", "(Ljava/lang/Object;)Ljava/lang/Object;", preflight.PUBLIC, ("const-string", '"getSamsungAccountId"'), ("invoke-virtual", "Landroid/content/ContentResolver;->call(Ljava/lang/String;)Ljava/lang/Object;"))
    NULL_STUB = method("invokeSuspend", "(Ljava/lang/Object;)Ljava/lang/Object;", preflight.PUBLIC, ("const/4", "v0, 0x0"), ("return-object", "v0"))

    def test_stub_shapes(self):
        zero = [("const/4", "v0, 0x0"), ("return", "v0")]
        cases = [
            ([("return-void", "")], "return-void"),
            (zero, "return-zero"),
            ([(n, o.replace("0x0", "0")) for n, o in zero], "return-zero"),
            ([("const/4", "v0, 0x0"), ("return-object", "v0")], "return-null"),
            # Patcher 2.9 prepends the stub; the original body stays as dead code.
            (zero + [("invoke-static", "Lx;->y()Z"), ("return", "v0")], "return-zero"),
            # Int-valued gates: returnEarly(0) writes a plain `const`, not `const/4`.
            ([("const", "v0, 0"), ("return", "v0"), ("invoke-static", "Lx;->y()I"), ("return", "v1")], "return-zero"),
            ([("const", "v0, 1"), ("return", "v0")], None),
            ([("return-void", ""), ("invoke-static", "Lx;->y()V")], "return-void"),
            ([("const/4", "v0, 0x0"), ("return-object", "v0"), ("const-string", '"tag"')], "return-null"),
            ([("const/4", "v0, 0x1"), ("return", "v0")], None),
            ([("invoke-static", "Lx;->y()Z"), ("return", "v0")], None),
            ([], None),
        ]
        for insns, shape in cases:
            with self.subTest(insns=insns):
                self.assertEqual(verify.stub_shape(method("m", "()V", 0, *insns)), shape)
        self.assertIsNone(verify.stub_shape(preflight.DexMethod("m", "()V", 0)))

    def test_find_fingerprint(self):
        fp = preflight.Fingerprint("ExampleFingerprint", "Lx/A;", "run", [], "Z", ["I", "Z"])
        m = method("run", "(IZ)Z", 0)
        self.assertIs(verify.find_fingerprint(index_of(("Lx/A;", [m, method("run", "(I)Z", 0)])), fp), m)
        self.assertIsNone(verify.find_fingerprint(index_of(("Lx/B;", [m])), fp))

    def test_provider_fetch_verdicts(self):
        self.assertEqual(verify.account_provider_fetch(index_of((self.SOURCE, [self.FETCH])), True), (False, f"provider fetch still alive: {self.SOURCE}->invokeSuspend"))
        self.assertEqual(verify.account_provider_fetch(index_of((self.SOURCE, [self.NULL_STUB])), True)[0], True)
        self.assertEqual(verify.account_provider_fetch({}, True)[0], True)  # 6.x: getSamsungAccountId covers it
        self.assertFalse(verify.account_provider_fetch({}, False)[0])

    def test_promotion_display_path_verdicts(self):
        cls = "Lx/promotion/discoverplus/PromotionDiscoverCardViewModel;"
        tag = ("const-string", '"SHEALTH#PromotionDiscoverCardViewModel"')
        live = method("load", "(Lx;Ljava/lang/Object;)Ljava/lang/Object;", preflight.STATIC, tag)
        stub = method("load", "(Lx;Ljava/lang/Object;)Ljava/lang/Object;", preflight.STATIC, ("sget-object", "v0, Lx;->a:Lx;"), ("return-object", "v0"))
        # Patcher 2.9 prepends the early exit; the tagged body stays as dead code.
        prepended = method("load", "(Lx;Ljava/lang/Object;)Ljava/lang/Object;", preflight.STATIC, ("sget-object", "v0, Lu;->a:Lu;"), ("return-object", "v0"), tag)
        self.assertTrue(verify.promotion_display_path({})[0])  # package absent
        self.assertTrue(verify.promotion_display_path(index_of((cls, [stub])))[0])
        self.assertTrue(verify.promotion_display_path(index_of((cls, [prepended])))[0])
        self.assertTrue(verify.promotion_display_path(index_of((cls, [stub, live])))[0])  # stub wins, as before
        self.assertFalse(verify.promotion_display_path(index_of((cls, [live])))[0])
        self.assertFalse(verify.promotion_display_path(index_of((cls, [])))[0])

    def test_const_string_hits_count_methods_not_occurrences(self):
        index = index_of(("Lx;", [
            method("a", "()V", 0, ("const-string", '"com.osp.app.signin"'), ("const-string/jumbo", '"com.osp.app.signin:x"')),
            method("b", "()V", 0, ("const-string", '"com.notsamsung.dummy"')),
        ]))
        self.assertEqual(verify.const_string_hits(index, "com.osp.app.signin"), 1)
        self.assertEqual(verify.const_string_hits(index, "com.notsamsung.dummy"), 1)
        self.assertEqual(verify.const_string_hits(index, "absent"), 0)


if __name__ == "__main__":
    unittest.main()
