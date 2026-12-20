#!/usr/bin/env python3
"""Unit tests for the pure helpers in legacy/standalone-patcher/dex_patch.py."""
import hashlib, json, os, re, tempfile, unittest, zipfile
from unittest import mock
import _test_support as ts

ROOT, PATCHER = str(ts.ROOT), ts.ROOT / "legacy/standalone-patcher/dex_patch.py"
FIXTURE_PROFILE = str(ts.ROOT / "legacy/fixtures/fixture-profile.json")
dp = ts.load_module("dex_patch", "legacy/standalone-patcher/dex_patch.py")
CLEANUP_PROTO = "(Lhrl;Ljava/lang/String;ILqqi;Laebb;Ljava/lang/String;Laugd;Ljava/util/concurrent/atomic/AtomicBoolean;)V"
FIXTURE_LINES = ts.read_text("legacy/fixtures/src/kfd.smali").splitlines()


class SmaliStringTests(unittest.TestCase):
    def test_unescape_basic_escapes(self): self.assertEqual(dp.smali_unescape(r"a\nb\tc\\d\"e\'f"), "a\nb\tc\\d\"e'f")
    def test_unescape_unicode(self): self.assertEqual(dp.smali_unescape(r"\u09ac\u09be"), "বা")
    def test_unescape_rejects_trailing_backslash(self): self.assertRaises(dp.PatchError, dp.smali_unescape, "abc\\")
    def test_unescape_rejects_unknown_escape(self): self.assertRaises(dp.PatchError, dp.smali_unescape, r"\q")
    def test_unescape_rejects_malformed_unicode(self):
        for bad in (r"\u12", r"\uZZZZ", r"\u+abc", r"\u1_23", "\\u"):
            with self.subTest(bad=bad), self.assertRaises(dp.PatchError): dp.smali_unescape(bad)
    def test_parse_const_string(self):
        self.assertEqual(dp.parse_const_string('    const-string v1, "{ENABLED_LANGUAGES}"'), ("v1", "{ENABLED_LANGUAGES}"))
        self.assertEqual(dp.parse_const_string('    const-string/jumbo p0, "x\\ny"'), ("p0", "x\ny"))
        self.assertIsNone(dp.parse_const_string("    const/4 v0, 0x1"))
    def test_sha256_text_is_utf8(self):
        self.assertEqual(dp.sha256_text("বাংলা"), hashlib.sha256("বাংলা".encode("utf-8")).hexdigest())

class InvokeParseTests(unittest.TestCase):
    def test_parse_invoke_list(self): self.assertEqual(dp.parse_invoke("    invoke-virtual {p1, v1, v2}, " + dp.STRING_REPLACE), (["p1", "v1", "v2"], dp.STRING_REPLACE))
    def test_parse_invoke_range(self): self.assertEqual(dp.parse_invoke("    invoke-static/range {v3 .. v5}, Lx;->y()V")[0], ["v3", "v4", "v5"])
    def test_parse_invoke_range_keeps_param_prefix(self): self.assertEqual(dp.parse_invoke("    invoke-virtual/range {p1 .. p3}, " + dp.STRING_REPLACE)[0], ["p1", "p2", "p3"])
    def test_parse_invoke_rejects_unresolvable_ranges(self):
        for regs in ("v14 .. p1", "p0 .. v2", "v5 .. v3", "v3 .. ", "v3 .. v4 .. v5"):
            with self.subTest(regs=regs), self.assertRaises(dp.PatchError): dp.parse_invoke(f"    invoke-static/range {{{regs}}}, Lx;->y()V")
    def test_parse_invoke_empty_and_non_invoke(self):
        self.assertEqual(dp.parse_invoke("    invoke-static {}, Lx;->y()V"), ([], "Lx;->y()V")); self.assertIsNone(dp.parse_invoke("    move-result-object v0"))

class RegisterMathTests(unittest.TestCase):
    def test_param_slots_static_and_instance(self): self.assertEqual((dp.param_slots("()V", True), dp.param_slots("()V", False), dp.param_slots("(ILjava/lang/String;Z)V", True)), (0, 1, 3))
    def test_param_slots_wide_types(self): self.assertEqual(dp.param_slots("(JD)V", True), 4)
    def test_param_slots_arrays_are_one_slot(self): self.assertEqual((dp.param_slots("([J)V", True), dp.param_slots("([[D)V", True), dp.param_slots("([Ljava/lang/String;I)V", True)), (1, 1, 2))
    def test_param_slots_cleanup_builder(self): self.assertEqual(dp.param_slots(CLEANUP_PROTO, True), 8)
    def test_bump_locals_from_locals(self):
        lines = [".method public static f()V", "    .locals 3", ".end method"]
        self.assertEqual((dp.bump_locals(lines, 0, 3, "()V", True), lines[1]), (3, "    .locals 6"))
    def test_bump_locals_from_registers(self):
        lines = [".method public f(J)V", "    .registers 6", ".end method"]
        self.assertEqual((dp.bump_locals(lines, 0, 2, "(J)V", False), lines[1]), (3, "    .locals 5"))
    def test_bump_locals_missing_directive(self): self.assertRaises(dp.PatchError, dp.bump_locals, [".method f()V", ".end method"], 0, 1, "()V", True)

class FixtureSmaliTests(unittest.TestCase):
    def test_method_bounds(self):
        s, e = dp.method_bounds(FIXTURE_LINES, "d", CLEANUP_PROTO)
        self.assertTrue(FIXTURE_LINES[s].startswith(".method")); self.assertEqual(FIXTURE_LINES[e].strip(), ".end method")
    def test_method_bounds_missing(self): self.assertRaises(dp.PatchError, dp.method_bounds, FIXTURE_LINES, "nope", "()V")
    def test_method_bounds_matches_whole_method_token(self):
        lines = [".method public static xd()V", ".end method", ".method public static d()V", ".end method"]
        self.assertEqual(dp.method_bounds(lines, "d", "()V"), (2, 3)); self.assertRaises(dp.PatchError, dp.method_bounds, lines[:2], "d", "()V")
    def test_find_enabled_languages_site(self):
        s, e = dp.method_bounds(FIXTURE_LINES, "d", CLEANUP_PROTO)
        lr, rr, idx = dp.find_enabled_languages_site(FIXTURE_LINES, s, e, "{ENABLED_LANGUAGES}")
        self.assertEqual((lr, rr), ("v2", "v0")); self.assertIn("move-result-object", FIXTURE_LINES[idx])
    def test_find_enabled_languages_site_fails_closed(self):
        s, e = dp.method_bounds(FIXTURE_LINES, "d", CLEANUP_PROTO)
        self.assertRaises(dp.PatchError, dp.find_enabled_languages_site, FIXTURE_LINES, s, e, "{NOT_THERE}")
    def test_hook_snippet_uses_consecutive_temps(self):
        snip = dp.hook_snippet("v3", "v0", "v2", dp.EXT_DEFAULT, dp.RULE_HOOK)
        self.assertEqual((len(snip), snip[-1].split()), (5, ["move-object/from16", "v0,", "v3"]))
        self.assertIn("invoke-static/range {v3 .. v4}", snip[2]); self.assertTrue(snip[2].endswith(dp.RULE_HOOK + "(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"))


class PatchMethodTests(unittest.TestCase):
    def setUp(self): self.lines, self.profile = list(FIXTURE_LINES), dp.Profile(FIXTURE_PROFILE)

    def test_fixture_gets_both_hooks_and_a_saved_languages_register(self):
        out = dp.patch_method(list(self.lines), self.profile, {}); text = "\n".join(out)
        self.assertIn("    .locals 6", out); self.assertIn("    move-object/from16 v3, v2", out)
        self.assertIn(f"->{dp.PROMPT_HOOK}(", text); self.assertIn(f"->{dp.RULE_HOOK}(", text)
        self.assertNotIn("invoke-static/range {v4 .. v4}", text)
        self.assertLess(text.index(dp.PROMPT_HOOK), text.index(dp.RULE_HOOK))

    def test_aborts_when_result_register_is_the_languages_register(self):
        self.lines[self.lines.index("    move-result-object v0")] = "    move-result-object v2"; before = list(self.lines)
        with self.assertRaises(dp.PatchError) as ctx: dp.patch_method(self.lines, self.profile, {})
        self.assertIn("enabled-languages register", str(ctx.exception)); self.assertEqual(self.lines, before)

    def test_empty_input_fails_closed(self): self.assertRaises(dp.PatchError, dp.patch_method, [], self.profile, {})


class InputGuardTests(unittest.TestCase):
    def setUp(self): tmp = tempfile.TemporaryDirectory(); self.addCleanup(tmp.cleanup); self.dir = tmp.name

    def file(self, name, data=None):
        p = os.path.join(self.dir, name)
        if data is not None:
            with open(p, "wb") as fh: fh.write(data)
        return p

    def test_extension_dex_accepts_none_and_a_dex_file(self):
        dp.check_extension_dex(None); dp.check_extension_dex(self.file("ok.dex", b"dex\n037\x00rest"))

    def test_extension_dex_rejects_missing_directory_and_non_dex(self):
        for bad in (self.file("absent.dex"), self.dir, "", self.file("zip.dex", b"PK\x03\x04"), self.file("empty.dex", b"")):
            with self.subTest(path=bad), self.assertRaises(dp.PatchError): dp.check_extension_dex(bad)

    def test_workdir_rejects_cwd_root_repo_home_and_their_ancestors(self):
        home = os.path.join(self.dir, "home"); os.makedirs(home)
        with mock.patch.dict(os.environ, {"HOME": home}):
            for bad in (".", "", "/", ROOT, os.path.join(ROOT, "tests", ".."), os.path.dirname(ROOT), home, self.dir):
                with self.subTest(workdir=bad), self.assertRaises(dp.PatchError): dp.check_workdir(bad)

    def test_workdir_accepts_a_dedicated_scratch_directory(self):
        dp.check_workdir(os.path.join(self.dir, "work")); dp.check_workdir(os.path.join(ROOT, "build", "dex-patch-work"))


class OutputApkTests(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory(); self.addCleanup(tmp.cleanup); self.dir = tmp.name
        self.apk = os.path.join(self.dir, "stock.apk")
        with zipfile.ZipFile(self.apk, "w") as zf:
            for k, v in (("AndroidManifest.xml", b"manifest"), ("classes.dex", b"old dex"), ("classes2.dex", b"other dex")): zf.writestr(k, v)
        self.new_dex, self.ext = self.file("patched-classes.dex", b"new dex"), self.file("ext.dex", b"dex\n037\x00ext")
        self.absent, self.out = os.path.join(self.dir, "absent.dex"), os.path.join(self.dir, "out.apk")

    def file(self, name, data):
        p = os.path.join(self.dir, name)
        with open(p, "wb") as fh: fh.write(data)
        return p

    def partials(self): return [n for n in os.listdir(self.dir) if ".partial-" in n]

    def test_success_swaps_the_dex_and_appends_the_extension(self):
        dp.write_output_apk(self.apk, self.out, "classes.dex", self.new_dex, self.ext, "classes3.dex")
        with zipfile.ZipFile(self.out) as zf:
            self.assertEqual({n: zf.read(n) for n in zf.namelist()},
                             {"AndroidManifest.xml": b"manifest", "classes.dex": b"new dex", "classes2.dex": b"other dex", "classes3.dex": b"dex\n037\x00ext"})
        self.assertEqual(self.partials(), [])

    def test_failure_leaves_no_output_and_no_partial(self):
        self.assertRaises(OSError, dp.write_output_apk, self.apk, self.out, "classes.dex", self.absent)
        self.assertFalse(os.path.exists(self.out)); self.assertEqual(self.partials(), [])

    def test_failure_keeps_an_existing_output_untouched(self):
        self.file("out.apk", b"previous run")
        self.assertRaises(OSError, dp.write_output_apk, self.apk, self.out, "classes.dex", self.new_dex, self.absent, "classes3.dex")
        with open(self.out, "rb") as fh: self.assertEqual(fh.read(), b"previous run")
        self.assertEqual(self.partials(), [])


class ProfileTests(unittest.TestCase):
    PROFILES = ["legacy/fingerprints/gboard-18.3.1.json", "legacy/fixtures/fixture-profile.json"]

    def test_profiles_load_and_are_well_formed(self):
        for rel in self.PROFILES:
            with self.subTest(profile=os.path.basename(rel)):
                prof = dp.Profile(os.path.join(ROOT, rel))
                for key in ("cleanup_builder", "prompt_owner"):
                    cls, _, sig = prof.method(key); self.assertRegex(cls, r"^L[\w/$]+;$"); self.assertTrue(sig.startswith("(") and ")" in sig)
                self.assertEqual(set(prof.anchors), {"enabled_languages_placeholder", "hinglish_placeholder"})
                for fp in prof.fingerprints.values(): self.assertRegex(fp["sha256"], r"^[0-9a-f]{64}$"); self.assertGreater(fp["bytes"], 0)
                self.assertEqual(prof.ext_class, dp.EXT_DEFAULT)

    def test_profile_stores_hashes_not_strings(self):
        for fp in ts.load_json(self.PROFILES[0])["fingerprints"].values():
            self.assertNotIn("text", fp); self.assertNotIn("value", fp)


class CliTests(unittest.TestCase):
    def test_help(self):
        with self.assertRaises(SystemExit) as ctx: ts.run_inproc(dp.main, ["--help"])
        self.assertEqual(ctx.exception.code, 0)

    def test_missing_required_args(self):
        with self.assertRaises(SystemExit) as ctx: ts.run_inproc(dp.main, ["analyze"])
        self.assertNotEqual(ctx.exception.code, 0)

    def test_bad_extension_dex_aborts_before_any_work(self):
        with tempfile.TemporaryDirectory() as tmp:
            work = os.path.join(tmp, "work"); os.makedirs(work); sentinel = os.path.join(work, "keep"); open(sentinel, "w").close()
            out = os.path.join(tmp, "out.apk")
            proc = ts.run_subproc(PATCHER, "patch", "--apk", os.path.join(tmp, "absent.apk"), "--out", out, "--profile", FIXTURE_PROFILE, "--workdir", work, "--extension-dex", os.path.join(tmp, "absent.dex"))
            self.assertEqual(proc.returncode, 2); self.assertIn("FAIL-CLOSED ABORT", proc.stderr); self.assertTrue(os.path.exists(sentinel)); self.assertFalse(os.path.exists(out))

    def test_workdir_that_is_home_is_refused_and_left_alone(self):
        with tempfile.TemporaryDirectory() as home:
            sentinel = os.path.join(home, "keep"); open(sentinel, "w").close()
            with mock.patch.dict(os.environ, {"HOME": home}):
                rc, _, err = ts.run_inproc(dp.main, ["analyze", "--apk", os.path.join(home, "absent.apk"), "--profile", FIXTURE_PROFILE, "--workdir", home])
            self.assertEqual(rc, 2); self.assertIn("FAIL-CLOSED ABORT", err); self.assertTrue(os.path.exists(sentinel))

    def _surrogate_dex_dir(self, tmp):
        ddir = os.path.join(tmp, "smali"); os.makedirs(ddir)
        with open(os.path.join(ddir, "A.smali"), "w", encoding="utf-8") as fh: fh.write('.class public LA;\n.method m()V\n    const-string v0, "\\ud83d\\ude00"\n.end method\n')
        return ddir

    def test_surrogate_pair_const_string_aborts_fail_closed(self):
        with tempfile.TemporaryDirectory() as tmp:
            ddir, work, out = self._surrogate_dex_dir(tmp), os.path.join(tmp, "work"), os.path.join(tmp, "out.apk")
            with mock.patch.object(dp, "disassemble_all", return_value=[("classes.dex", ddir)]):
                rc, stdout, stderr = ts.run_inproc(dp.main, ["analyze", "--apk", "in.apk", "--out", out, "--profile", FIXTURE_PROFILE, "--workdir", work])
            self.assertEqual((rc, stdout), (2, "")); self.assertIn("FAIL-CLOSED ABORT", stderr); self.assertNotIn("Traceback", stderr); self.assertFalse(os.path.exists(out))

    def test_surrogate_pair_scan_raises_patch_error_not_unicode_error(self):
        with tempfile.TemporaryDirectory() as tmp:
            self.assertRaises(dp.PatchError, dp.scan_fingerprints, [("classes.dex", self._surrogate_dex_dir(tmp))], {})

    def test_main_patch_recreates_the_workdir_and_returns_zero(self):
        with tempfile.TemporaryDirectory() as tmp:
            work = os.path.join(tmp, "work"); os.makedirs(work); stale = os.path.join(work, "stale"); open(stale, "w").close()
            ext = os.path.join(tmp, "ext.dex")
            with open(ext, "wb") as fh: fh.write(b"dex\n037\x00")
            out = os.path.join(tmp, "out.apk")
            with mock.patch.object(dp, "patch", return_value={"out": out}) as fake:
                rc, stdout, _ = ts.run_inproc(dp.main, ["patch", "--apk", "in.apk", "--out", out, "--profile", FIXTURE_PROFILE, "--workdir", work, "--extension-dex", ext])
            self.assertEqual(rc, 0); fake.assert_called_once(); self.assertTrue(os.path.isdir(work)); self.assertFalse(os.path.exists(stale)); self.assertEqual(json.loads(stdout), {"out": out})


class LoanspellDataTests(unittest.TestCase):
    def test_overrides_in_sync_with_java(self):
        rows = [l.rstrip("\n").split("\t") for l in ts.read_text("data/loanspell/overrides.tsv").splitlines() if l.strip()]
        src = ts.read_text("legacy/extension-src/com/akshaykadam/pixelboard/extension/rambler/GboardRamblerLoanSpell.java")
        block = re.search(r"OVERRIDE = map\(\n(.*?)\);", src, re.S).group(1)
        decoded = [(w, b.encode("ascii").decode("unicode_escape")) for w, b in re.findall(r'"((?:[^"\\]|\\.)*)",\s*"((?:[^"\\]|\\.)*)"', block)]
        self.assertEqual(decoded, [(r[0], r[1]) for r in rows])


if __name__ == "__main__":
    unittest.main()
