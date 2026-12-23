#!/usr/bin/env python3
"""Run real bin/patch with a controlled Java boundary that extracts beside its input.

Regresses repository/input pollution, failure cleanup and overlapping staging runs.
The fixture input/bundle/JAR are inert bytes; no APK tooling or device is invoked.
Also covers bin/bump's sorting of patch failures, the version-literal scanner and the smali-import scanner.
"""
from __future__ import annotations

import collections
import contextlib
import hashlib
import importlib.util
import io
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile
import unittest
import unittest.mock
import zipfile

REPO = Path(__file__).resolve().parents[1]
DESKTOP = "tools/morphe-desktop-{}-all.jar".format(
    re.search(r"^MORPHE_DESKTOP_VERSION=(\S+)$", (REPO / "bin/lib/common.sh").read_text(), re.M)[1])

# Model the observed Morphe APKM side effect below the real shell command.
JAVA = r'''
import hashlib, json, os, pathlib, sys, time
args = sys.argv[1:]
source = pathlib.Path(args[-1])
work = pathlib.Path(os.environ["MORPHE_WORK"])
record = {"args": args, "input_sha256": hashlib.sha256(source.read_bytes()).hexdigest(),
          "signing_dir": os.environ["MORPHE_DATA_DIR"]}
(source.parent / "base.apk").write_bytes(b"extracted base")
(source.parent / "split_config.arm64_v8a.apk").write_bytes(b"extracted split")
(work / ("observed-" + str(os.getpid()) + ".json")).write_text(json.dumps(record))
if os.environ.get("PATCH_TEST_CONCURRENT"):
    deadline = time.monotonic() + 10
    while len(list(work.glob("observed-*.json"))) < 2:
        if time.monotonic() > deadline:
            sys.exit(92)
        time.sleep(.02)
    if not source.exists():
        sys.exit(93)
if os.environ.get("PATCH_TEST_FAIL"):
    sys.exit(27)
pathlib.Path(args[args.index("-o") + 1]).write_bytes(b"patched output")
'''


class PatchInputTests(unittest.TestCase):
    def setUp(self):
        scratch = Path(os.environ.get("MORPHE_WORK", Path.home() / "build/lurk-morphe-patches")) / "patch-tests"
        scratch.mkdir(parents=True, exist_ok=True)
        self.fixture = Path(tempfile.mkdtemp(prefix="run-", dir=scratch))
        self.root = self.fixture / "repository"
        self.work = self.fixture / "scratch"
        self.data = self.fixture / "existing-signing"
        for directory in [self.root / "bin/lib", self.root / "tools", self.root / "apks/kick/1.0",
                          self.root / "patches/build/libs", self.work, self.data, self.fixture / "boundary"]:
            directory.mkdir(parents=True, exist_ok=True)
        for name in ["bin/patch", "bin/lib/common.sh"]:
            shutil.copy2(REPO / name, self.root / name)
        self.bundle = self.root / "patches/build/libs/patches-fixture.mpp"
        self.bundle.write_bytes(b"existing bundle")
        (self.root / DESKTOP).write_bytes(b"inert jar")
        build = self.root / "bin/build"
        build.write_text('#!/bin/bash\ntouch "$MORPHE_WORK/build-called"\n'
                         'printf "%s\\n" "$PWD/patches/build/libs/patches-fixture.mpp"\n')
        build.chmod(0o755)
        java = self.fixture / "boundary/java"
        java.write_text(f"#!{sys.executable}\n" + JAVA)
        java.chmod(0o755)
        (self.data / "signing.keystore").write_bytes(b"keep existing signing key")
        self.env = dict(os.environ, MORPHE_WORK=str(self.work), MORPHE_DATA_DIR=str(self.data),
                        PATH=str(java.parent) + os.pathsep + os.environ["PATH"])

    def tearDown(self):
        if sys.platform == "darwin":
            print(f"Retained on macOS: {self.fixture}")
        else:
            shutil.rmtree(self.fixture)

    def input(self, suffix=".apkm"):
        self.original = self.root / ("apks/kick/1.0/original upload" + suffix)
        self.original.write_bytes(b"unchanged original input")
        self.before = {str(p.relative_to(self.root)): p.read_bytes()
                       for p in self.root.rglob("*") if p.is_file()}

    def command(self, *args, **env):
        return subprocess.run(["bash", str(self.root / "bin/patch"), "kick", *args],
                              cwd=self.root, env=dict(self.env, **env), text=True,
                              capture_output=True, timeout=20)

    def check_result(self, result, *, failed=False, forwarded=()):
        self.assertEqual(result.returncode, 27 if failed else 0, result.stderr)
        records = [json.loads(p.read_text()) for p in self.work.glob("observed-*.json")]
        self.assertTrue(records, result.stderr)
        for record in records:
            args = record["args"]
            staged = Path(args[-1])
            self.assertTrue(staged.is_relative_to(self.work / "tmp"),
                            f"CLI input must be staged in scratch, got {staged}")
            self.assertEqual(staged.name, self.original.name)
            self.assertEqual(record["input_sha256"], hashlib.sha256(b"unchanged original input").hexdigest())
            self.assertEqual(record["signing_dir"], str(self.data))
            self.assertEqual(args[:3], ["-jar", str(self.root / DESKTOP),
                                       "patch"])
            self.assertEqual(args[args.index("-p") + 1], str(self.bundle))
            self.assertEqual(args[args.index("-o") + 1], str(self.work / "out/kick-1.0-patched.apk"))
            for value in forwarded:
                self.assertIn(value, args)
            if "Patch with spaces" in forwarded:
                self.assertEqual(args[args.index("-e") + 1], "Patch with spaces")
            temporary = Path(args[args.index("-t") + 1])
            self.assertTrue(temporary.is_relative_to(self.work / "tmp"))
            self.assertFalse(staged.exists(), "staging must be removed after success or failure")
        after = {str(p.relative_to(self.root)): p.read_bytes()
                 for p in self.root.rglob("*") if p.is_file()}
        self.assertEqual(after, self.before, "original input and repository must remain untouched")
        self.assertEqual(list((self.work / "tmp").iterdir()), [], "all extraction/temp artifacts must be cleaned")
        self.assertEqual((self.data / "signing.keystore").read_bytes(), b"keep existing signing key")
        output = self.work / "out/kick-1.0-patched.apk"
        if failed:
            self.assertFalse(output.exists())
            self.assertEqual(result.stdout, "")
        else:
            self.assertEqual(output.read_bytes(), b"patched output")
            self.assertEqual(result.stdout.strip(), str(output))
        return records

    def test_apkm_build_install_and_options_stage_unchanged_input(self):
        self.input()
        result = self.command("1.0", "--install=fixture-serial", "--", "-e", "Patch with spaces", "-f")
        self.check_result(result, forwarded=("--install=fixture-serial", "-e", "Patch with spaces", "-f"))
        self.assertTrue((self.work / "build-called").exists())

    def test_failed_cli_preserves_input_and_cleans_extraction(self):
        self.input()
        self.check_result(self.command("--no-build", "--install", PATCH_TEST_FAIL="1"),
                          failed=True, forwarded=("--install",))
        self.assertFalse((self.work / "build-called").exists())

    def test_plain_apk_uses_same_isolation(self):
        self.input(".apk")
        self.check_result(self.command("--no-build"))

    def test_overlapping_runs_have_independent_staging(self):
        self.input()
        commands = [subprocess.Popen(["bash", str(self.root / "bin/patch"), "kick", "--no-build"],
                                    cwd=self.root, env=dict(self.env, PATCH_TEST_CONCURRENT="1"),
                                    text=True, stdout=subprocess.PIPE, stderr=subprocess.PIPE) for _ in range(2)]
        try:
            for command in commands:
                stdout, stderr = command.communicate(timeout=20)
                self.assertEqual(command.returncode, 0, stderr)
                self.assertEqual(stdout.strip(), str(self.work / "out/kick-1.0-patched.apk"))
        finally:
            for command in commands:
                if command.poll() is None:
                    command.kill()
                    command.wait()
        result = subprocess.CompletedProcess([], 0, str(self.work / "out/kick-1.0-patched.apk"), "")
        records = self.check_result(result)
        self.assertEqual(len(records), 2)
        self.assertNotEqual(records[0]["args"][-1], records[1]["args"][-1])


class WorkDirectoryTests(unittest.TestCase):
    """Where bin/lib/common.sh puts a checkout's output: a linked git worktree gets a directory of its own."""

    def setUp(self):
        scratch = Path(os.environ.get("MORPHE_WORK", Path.home() / "build/lurk-morphe-patches")) / "patch-tests"
        scratch.mkdir(parents=True, exist_ok=True)
        self.fixture = Path(tempfile.mkdtemp(prefix="work-", dir=scratch))
        self.addCleanup(shutil.rmtree, self.fixture)
        self.main = self.fixture / "checkout"
        constants = "patches/src/main/kotlin/io/github/jordanwoodson/patches/kick/shared/Constants.kt"
        for path, text in {"bin/lib/common.sh": (REPO / "bin/lib/common.sh").read_text(), constants: "// kick\n",
                           "apks/keep": "", "tools/keep": ""}.items():
            (self.main / path).parent.mkdir(parents=True, exist_ok=True)
            (self.main / path).write_text(text)
        (self.main / ".gitignore").write_text("apks/\ntools/\n")
        self.linked = self.fixture / "second"
        for command in (["init", "--quiet", "-b", "main"], ["add", "."],
                        ["-c", "user.name=t", "-c", "user.email=t@example.invalid", "commit", "--quiet", "-m", "fixture"],
                        ["worktree", "add", "--quiet", str(self.linked)]):
            subprocess.run(["git", *command], cwd=self.main, check=True, capture_output=True)
        self.base = self.fixture / "home/build/lurk-morphe-patches"

    def variables(self, checkout, **env):
        """WORK, SHARED_WORK, APKS and TOOLS as a script of that checkout sees them."""
        environment = {k: v for k, v in os.environ.items() if k != "MORPHE_WORK"}
        environment.update(HOME=str(self.fixture / "home"), **env)
        result = subprocess.run(["bash", "-c", 'source bin/lib/common.sh; printf "%s\\n" "$WORK" "$SHARED_WORK" "$APKS" "$TOOLS"'],
                                cwd=checkout, env=environment, text=True, capture_output=True, timeout=20)
        self.assertEqual(result.returncode, 0, result.stderr)
        return result.stdout.splitlines()

    def test_the_main_checkout_writes_to_the_shared_directory(self):
        self.assertEqual(self.variables(self.main), [str(self.base), str(self.base), str(self.main / "apks"),
                                                    str(self.main / "tools")])
        self.assertFalse((self.base / "worktrees").exists())

    def test_a_linked_worktree_gets_its_own_directory_with_the_shared_trees_linked_in(self):
        work = self.base / "worktrees/second"
        self.assertEqual(self.variables(self.linked), [str(work), str(self.base), str(self.main / "apks"),
                                                      str(self.main / "tools")])
        for shared in ("kick", "refs", "apktool-framework", "avd", "hermes-find"):
            self.assertEqual((work / shared).resolve(), self.base / shared)
        # A decompiled version written through the link is the shared one; out/ is the worktree's own.
        (work / "kick/1.0").mkdir()
        self.assertTrue((self.base / "kick/1.0").is_dir())
        (work / "out").mkdir()
        self.assertFalse((self.base / "out").exists())
        self.assertEqual(self.variables(self.linked)[0], str(work), "A second run keeps the links it finds")

    def test_an_explicit_work_directory_is_used_as_it_is(self):
        chosen = str(self.fixture / "chosen")
        self.assertEqual(self.variables(self.linked, MORPHE_WORK=chosen)[:2], [chosen, chosen])
        self.assertFalse(self.base.exists())


def load(name, path):
    spec = importlib.util.spec_from_file_location(name, REPO / path)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


class BumpSummaryTests(unittest.TestCase):
    """bin/bump's sorting of Morphe's failedPatches, with errors shaped like Morphe Desktop 2.8's."""

    @classmethod
    def setUpClass(cls):
        sys.dont_write_bytecode = True
        cls.bump = load("lurk_bump", "bin/lib/bump.py")

    @staticmethod
    def failed(name, *lines):
        frames = "\n\tat app.morphe.patcher.Patcher$invoke$1.invokeSuspend(Patcher.kt:120)"
        return {"name": name, "error": "\n".join(lines) + frames + "\n"}

    def test_failures_are_sorted_by_cause_and_dependents_inherit_the_root_cause(self):
        exception = "app.morphe.patcher.patch.PatchException: "
        cause = "Caused by: " + exception
        result = {"appliedPatches": ["Sleep timer"], "stepResults": [{"step": "PATCHING", "success": False}],
                  "failedPatches": [
                      self.failed("Anonymous chat",
                                  exception + 'The patch "Anonymous chat" depends on "TwitchHermesPatch.twitchHermesPatch", which raised an exception',
                                  cause + "Twitch Hermes: unrecognized Twitch bundle",
                                  "\tat io.github.jordanwoodson.patches.twitch.shared.HermesKt.fail(Hermes.kt:368)"),
                      self.failed("Chat timestamps",
                                  exception + 'The patch "Chat timestamps" depends on "RNChatPatch.twitchRNChatPatch", which raised an exception',
                                  cause + 'The patch "RNChatPatch.twitchRNChatPatch" depends on "TwitchHermesPatch.twitchHermesPatch", which raised an exception',
                                  cause + "The patch 'TwitchHermesPatch.twitchHermesPatch' failed previously"),
                      self.failed("Hide Clips", exception + "Twitch Hermes: expected one pattern in DiscoveryFeedContent"),
                      self.failed("Mute stitched ads", exception + "Could not find class: Lcom/twitchrn/player/PlaybackSession;"),
                      self.failed("Block client ads", exception + "Failed to match the fingerprint: AdFingerprint"),
                      self.failed("Normal latency", exception + "Twitch: no free register after the chat clear"),
                      self.failed("Clone app", "java.lang.IllegalStateException: disk full"),
                  ]}
        lines, stage = self.bump.patch_report("twitch", "31.8.0", result, expected=8)
        text = "\n".join(lines)
        self.assertEqual(stage, ("FAIL", "1 of 8 patches applied, 7 failed"))
        self.assertIn("twitch 31.8.0: 1 of 8 patches applied, 7 failed", text)
        sections = {line.split(" (")[0]: line for line in lines if line and not line.startswith(" ")}
        self.assertIn("SHA gate: the Hermes bundle is not the pinned one (2)", text)
        self.assertIn("  - Twitch Hermes: unrecognized Twitch bundle (in TwitchHermesPatch.twitchHermesPatch)\n    Anonymous chat, Chat timestamps", text)
        self.assertIn("Hermes pattern (1)", text)
        self.assertIn("Fingerprint, class or bytecode match (3)", text)
        self.assertIn("  - Could not find class: Lcom/twitchrn/player/PlaybackSession;\n    Mute stitched ads", text)
        self.assertIn("Other (1)", text)
        self.assertIn("  - disk full\n    Clone app", text)
        self.assertNotIn("failed step", text)  # the patches above are why PATCHING failed
        self.assertEqual(list(sections)[1:], ["SHA gate: the Hermes bundle is not the pinned one", "Hermes pattern",
                                             "Fingerprint, class or bytecode match", "Other"])

    def test_a_clean_run_passes_and_a_missing_result_file_fails(self):
        result = {"appliedPatches": ["A"], "failedPatches": [], "stepResults": [{"step": "PATCHING", "success": True}]}
        lines, stage = self.bump.patch_report("rumble", "3.22.0", result, expected=1)
        self.assertEqual((lines, stage), (["rumble 3.22.0: 1 of 1 patches applied, 0 failed"],
                                          ("ok", "1 of 1 patches applied, 0 failed")))
        result["stepResults"].append({"step": "REBUILDING", "success": False, "error": "java.io.IOException: disk full"})
        lines, stage = self.bump.patch_report("rumble", "3.22.0", result, expected=1)
        self.assertEqual((lines[1:], stage[0]), (["  failed step: REBUILDING: java.io.IOException: disk full"], "FAIL"))
        lines, stage = self.bump.patch_report("kick", "41.0.0", None)
        self.assertEqual(stage[0], "FAIL")
        self.assertIn("no result file", lines[0])

    def test_patches_morphe_did_not_try_fail_the_run(self):
        # bin/bump enables the patches that are off by default from Morphe's listing; when that list comes
        # out short, everything that ran applied and the run would look clean.
        result = {"appliedPatches": ["A", "B"], "failedPatches": [], "stepResults": []}
        lines, stage = self.bump.patch_report("twitch", "32.2.0", result, expected=3)
        self.assertEqual(stage, ("FAIL", "2 of 2 patches applied, 0 failed, but the bundle has 3 for twitch"))
        self.assertIn("the bundle has 3 patches for twitch and Morphe tried 2", lines[1])

    def probes(self, **files):
        """Pins of a tests/<app> directory with these files (name without its dot: Probe_java)."""
        scratch = Path(os.environ.get("MORPHE_WORK", Path.home() / "build/lurk-morphe-patches")) / "patch-tests"
        scratch.mkdir(parents=True, exist_ok=True)
        root = Path(tempfile.mkdtemp(prefix="probes-", dir=scratch))
        self.addCleanup(shutil.rmtree, root)
        (root / "tests").mkdir()
        scripts = []
        for name, text in files.items():
            if name.startswith("test_"):
                scripts.append(root / name.replace("_", "-"))
                scripts[-1].write_text(text)
            else:
                (root / "tests" / name.replace("_", ".")).write_text(text)
        return self.bump.probe_pins(root / "tests", "twitch", scripts)

    PROBE = '''
        // A comment naming "Lcom/gone/InAComment;" pins nothing.
        Class<?> raid = Class.forName("r69");
        Object notice = allocate("er6");
        Class<?> own = Class.forName("Probe$Double");
        Class<?> platform = Class.forName("sun.misc.Unsafe");
        Object presenter = allocate(ProbeLocators.type("twitch.match.highlight_presenter", "k89"));
        String name = ProbeLocators.method("twitch.match.mapper", "b");
        Object entity = ProbeSupport.type("twitch.chat.entity", "LKe/l;");
        Object composer = typeOf("LZ0/r;");
        Method m = raid.getDeclaredMethod("a");
        Object toolbar = state("kr70", true);
        String file = "index.android.bundle"; String key = "twitch.match.not_a_class"; String url = "https://example.com/a.b";
    '''

    def test_pins_are_found_where_only_a_class_can_be_named(self):
        pins = self.probes(Probe_java=self.PROBE, verify_py='names.type("twitch.match.spade", "tv/twitch/Spade")\n',
                           test_twitch_privacy='cat > "$out/stub-src/jb3.java" <<EOF\ncat > "$out/stub-src/com/twitchrn/Edge.java"\n'
                                               # A name the script read from the locators pins nothing.
                                               'cat > "$out/stub-src/$callback.java" <<EOF\n')
        self.assertEqual(dict(pins.direct), {"r69": {"Probe.java"}, "er6": {"Probe.java"}, "Z0.r": {"Probe.java"},
                                             "jb3": {"bin/test-twitch-privacy"},
                                             "com.twitchrn.Edge": {"bin/test-twitch-privacy"}})
        self.assertEqual(sorted(pins.fallbacks), [("Probe.java", "twitch.chat.entity", "Ke.l"),
                                                  ("Probe.java", "twitch.match.highlight_presenter", "k89"),
                                                  ("Probe.java", "twitch.match.mapper", None),
                                                  ("verify.py", "twitch.match.spade", "tv.twitch.Spade")])
        # A name passed to the probe's own helper is only a candidate; a member name isn't even that.
        self.assertIn("kr70", pins.loose)
        self.assertIn("index.android.bundle", pins.loose)
        for name in ("a", "b", "k89", "twitch.match.not_a_class", "com.gone.InAComment", "sun.misc.Unsafe", "Probe$Double"):
            self.assertNotIn(name, pins.loose)
            self.assertNotIn(name, pins.direct)

    def test_gone_pins_fail_and_recorded_locator_keys_are_not_pins(self):
        pins = self.probes(Probe_java=self.PROBE)
        new = {"r69", "Z0.r", "kr70", "tv.twitch.Kept"}
        locators = {"twitch.match.highlight_presenter": "Lxyz;", "twitch.match.mapper": "Lxyz;->c()V"}
        lines, stage = self.bump.probe_report("32.2.0", pins, new, None, "32.1.0", locators)
        text = "\n".join(lines)
        self.assertEqual(stage, ("FAIL", "2 pinned class names are gone from 32.2.0"))
        # er6 is named directly; Ke.l is the fallback of a key the APK doesn't record. k89's key is recorded.
        self.assertIn("  - Probe.java: Ke.l, er6", lines)
        self.assertIn("  - Probe.java: twitch.chat.entity (falls back to Ke.l)", lines)
        self.assertIn("  - Probe.java: Z0.r, r69", lines)  # still defined: to look at
        self.assertNotIn("k89", text)
        self.assertNotIn("twitch.match.mapper", text)
        # Without the version the patches target, strings aren't guessed to be classes: nothing about
        # index.android.bundle or the locator keys, only the note that the comparison wasn't made.
        self.assertNotIn("index.android.bundle", text)
        self.assertIn("Probes: not compared with 32.1.0, which isn't stored.", text)

    def test_other_names_are_reported_only_by_comparing_versions(self):
        pins = self.probes(Probe_java=self.PROBE)
        locators = {"twitch.match.highlight_presenter": "Lxyz;", "twitch.match.mapper": "Lxyz;->c()V",
                    "twitch.chat.entity": "Lxyz;"}
        current = {"r69", "er6", "Z0.r", "kr70"}
        lines, stage = self.bump.probe_report("32.2.0", pins, {"r69", "er6", "Z0.r"}, current, "32.1.0", locators)
        self.assertEqual(stage, ("FAIL", "1 pinned class names are gone from 32.2.0"))
        self.assertIn("  - Probe.java: kr70", lines)
        self.assertNotIn("not compared", "\n".join(lines))
        lines, stage = self.bump.probe_report("32.2.0", pins, current, current, "32.1.0", locators)
        self.assertEqual(stage, ("check", "3 pinned R8 names to look at"))

    def test_without_a_patched_apk_every_fallback_counts(self):
        pins = self.probes(Probe_java=self.PROBE)
        lines, stage = self.bump.probe_report("32.2.0", pins, {"r69", "er6", "Z0.r", "Ke.l"}, {"x"}, "32.1.0", None)
        self.assertEqual(stage, ("FAIL", "1 pinned class names are gone from 32.2.0"))
        self.assertIn("  - Probe.java: k89", lines)
        self.assertIn("no assets/lurk/locators.json to read", "\n".join(lines))


class HookListTests(unittest.TestCase):
    """tests/verify_extension_calls.py --expected: the list's layouts, and the check in both directions."""

    LIST = ("# Comment before any group: these are always expected.\n"
            "Settings.init\n"
            "\n# if optional:shared-helper\n# A comment inside a group.\nSettings.isEnabled\n"
            "\n# if sleep_timer other_key\nPlayer.onStop\n"
            "\n# if asset:assets/lurk-hermes.json\nBundle.prepare\n"
            "\n# always\nSettings.openAction\n"
            "hide_shorts|hide_tipping  Interface.buttons  # keyed line\n"
            "*  Settings.getInt\n")

    def setUp(self):
        self.check = load("lurk_extension_calls", "tests/verify_extension_calls.py")
        scratch = Path(os.environ.get("MORPHE_WORK", Path.home() / "build/lurk-morphe-patches")) / "patch-tests"
        scratch.mkdir(parents=True, exist_ok=True)
        self.dir = Path(tempfile.mkdtemp(prefix="hooks-", dir=scratch))
        self.addCleanup(shutil.rmtree, self.dir)
        self.list = self.dir / "expected-hooks.txt"
        self.list.write_text(self.LIST)

    def run_check(self, called, keys, files=()):
        """The check's output and failure text for an APK with these calls, setting keys and files."""
        apk = self.dir / "app.apk"
        with zipfile.ZipFile(apk, "w") as archive:
            for name in files:
                archive.writestr(name, "")
        counted = collections.Counter({tuple(name.split(".")): 1 for name in called})
        output = io.StringIO()
        with unittest.mock.patch.object(self.check, "calls", return_value=(counted, {})), \
                unittest.mock.patch.object(self.check, "registry_keys", return_value=set(keys)), \
                contextlib.redirect_stdout(output):
            try:
                self.check.check_expected(str(apk), str(self.list))
                failure = ""
            except SystemExit as error:
                failure = str(error)
        return output.getvalue(), failure

    def test_both_layouts_parse_with_their_conditions(self):
        self.assertEqual(self.check.listed_hooks(self.list), [
            (None, "Settings.init"), (["optional:shared-helper"], "Settings.isEnabled"),
            (["sleep_timer", "other_key"], "Player.onStop"), (["asset:assets/lurk-hermes.json"], "Bundle.prepare"),
            (None, "Settings.openAction"), (["hide_shorts", "hide_tipping"], "Interface.buttons"),
            (None, "Settings.getInt")])

    def test_only_the_hooks_of_included_patches_are_required(self):
        always = ["Settings.init", "Settings.openAction", "Settings.getInt"]
        text, failure = self.run_check(always, keys={"debug_logging"})
        self.assertEqual(failure, "", text)
        self.assertIn("3 of the 7 hooks", text)
        text, failure = self.run_check(always, keys={"sleep_timer", "hide_tipping"}, files=["assets/lurk-hermes.json"])
        self.assertEqual(failure, "FAIL: never called from app code: Player.onStop, Bundle.prepare, Interface.buttons")
        # An optional hook is never required, and known when it is called.
        text, failure = self.run_check(always + ["Settings.isEnabled"], keys={"debug_logging"})
        self.assertEqual(failure, "", text)

    def test_a_called_extension_method_that_is_not_listed_fails(self):
        text, failure = self.run_check(["Settings.init", "Settings.openAction", "Settings.getInt", "Player.newHook"],
                                       keys={"debug_logging"})
        self.assertIn("called from app code but not in expected-hooks.txt", failure)
        self.assertIn("Player.newHook", failure)
        self.assertIn("Player.newHook  (not listed)", text)

    def test_an_apk_without_the_settings_registry_is_refused(self):
        _, failure = self.run_check(["Settings.init"], keys=set())
        self.assertIn("no Lurk settings registry", failure)

    def test_an_apk_without_lurks_code_is_told_apart(self):
        # Rename app alone brings no extension: bin/verify-hooks asks this before it wants a registry.
        for data, expected in ((b"dex Lcom/app/Main; ", False),
                               (b"dex Lio/github/jordanwoodson/extension/shared/Logger; ", True)):
            apk = self.dir / "code.apk"
            with zipfile.ZipFile(apk, "w") as archive:
                archive.writestr("classes.dex", b"dex Lcom/app/Main; ")
                archive.writestr("classes2.dex", data)
                archive.writestr("assets/note.txt", "Lio/github/jordanwoodson/extension/shared/Logger;")
            self.assertEqual(self.check.has_extension(apk), expected)

    def test_the_apps_lists_parse(self):
        for app in ("twitch", "kick", "rumble"):
            hooks = self.check.listed_hooks(REPO / "tests" / app / "expected-hooks.txt")
            self.assertGreater(len(hooks), 20, app)


class FingerprintStringTests(unittest.TestCase):
    """tests/verify_fingerprint_strings.py with and without the app's APK, on a small source tree."""

    def setUp(self):
        self.check = load("lurk_fingerprint_strings", "tests/verify_fingerprint_strings.py")
        scratch = Path(os.environ.get("MORPHE_WORK", Path.home() / "build/lurk-morphe-patches")) / "patch-tests"
        scratch.mkdir(parents=True, exist_ok=True)
        self.root = Path(tempfile.mkdtemp(prefix="strings-", dir=scratch))
        self.addCleanup(shutil.rmtree, self.root)
        self.app = self.root / "patches/src/main/kotlin/io/github/jordanwoodson/patches/app"
        (self.app / "shared").mkdir(parents=True)
        (self.root / "tests/app").mkdir(parents=True)
        self.target("1.0.0")
        self.fingerprint("whole string", "another one")
        self.dex = {"1.0.0": {"whole string", "another one", "a longer label", "third"}}  # version: its dex strings
        self.check.ROOT = self.root
        self.check.PATCHES = self.app.parent
        self.check.stored = lambda app, version: Path(version) if version in self.dex else None
        self.check.dex_strings = lambda path: self.dex[path.name]

    def target(self, version):
        (self.app / "shared/Constants.kt").write_text(f'val targets = listOf(AppTarget(version = "{version}"))\n')

    def fingerprint(self, *strings):
        quoted = ", ".join(f'"{s}"' for s in strings)
        (self.app / "Fingerprints.kt").write_text(f"val F = Fingerprint(strings = listOf({quoted}))\n")

    def run_check(self, *args):
        output = io.StringIO()
        with unittest.mock.patch.object(sys, "argv", ["verify_fingerprint_strings.py", *args]), \
                contextlib.redirect_stdout(output):
            status = self.check.main()
        return status, output.getvalue()

    def test_strings_are_checked_against_the_stored_apk(self):
        status, text = self.run_check()
        self.assertEqual(status, 0, text)
        self.assertIn("1 against the stored APK (app 1.0.0)", text)
        self.fingerprint("whole string", "a longer")
        status, text = self.run_check()
        self.assertEqual(status, 1)
        self.assertIn("'a longer' is only part of 1 string", text)

    def test_nothing_checked_is_a_skip_and_not_a_pass(self):
        self.dex.clear()
        status, text = self.run_check()
        self.assertEqual(status, 77)
        self.assertIn("SKIPPED app 1.0.0", text)
        self.assertIn("SKIPPED: no fingerprint string was checked", text)
        self.assertNotIn("PASS", text)

    def test_the_committed_list_stands_in_for_the_apk_and_fails_on_a_string_it_lacks(self):
        status, text = self.run_check("--update")
        self.assertEqual(status, 0, text)
        listed = json.loads((self.root / "tests/app/fingerprint-strings.json").read_text())["versions"]
        self.assertEqual(listed, {"1.0.0": ["another one", "whole string"]})
        dex, self.dex = self.dex, {}  # as in CI: no APK
        status, text = self.run_check()
        self.assertEqual(status, 0, text)
        self.assertIn("1 against the committed list (app 1.0.0)", text)
        # A string nobody verified against the app fails without the APK, also when it would be a whole one.
        self.fingerprint("whole string", "third")
        status, text = self.run_check()
        self.assertEqual(status, 1)
        self.assertIn("'third' isn't in tests/app/fingerprint-strings.json", text)
        # With the APK the string is fine, but the list CI reads is behind: that fails until --update.
        self.dex = dex
        status, text = self.run_check()
        self.assertEqual(status, 1)
        self.assertIn("'third' is new to tests/app/fingerprint-strings.json", text)
        self.assertEqual(self.run_check("--update")[0], 0)
        self.assertEqual(self.run_check()[0], 0)
        # Dropping a fingerprint needs no update.
        self.fingerprint("whole string")
        self.dex = {}
        self.assertEqual(self.run_check()[0], 0)

    def test_update_writes_nothing_for_a_string_that_is_not_whole(self):
        self.fingerprint("a longer")
        status, text = self.run_check("--update")
        self.assertEqual(status, 1)
        self.assertFalse((self.root / "tests/app/fingerprint-strings.json").exists())
        self.assertIn("not written", text)

    def test_a_list_for_another_version_than_the_target_fails_without_the_apk(self):
        self.assertEqual(self.run_check("--update")[0], 0)
        self.target("1.1.0")
        status, text = self.run_check()
        self.assertEqual(status, 1)
        self.assertIn("is for 1.0.0, and apks/app/1.1.0 isn't stored", text)
        # bin/bump's form: the sources against the new version's APK, the list left alone.
        self.dex["1.1.0"] = {"whole string"}
        status, text = self.run_check("--version", "1.1.0", "app")
        self.assertEqual(status, 1)
        self.assertIn("app 1.1.0: patches/src/main/kotlin/io/github/jordanwoodson/patches/app/Fingerprints.kt:1: 'another one' is in no string", text)
        self.dex["1.1.0"].add("another one")
        self.assertEqual(self.run_check("--version", "1.1.0", "app")[0], 0)
        self.assertEqual(json.loads((self.root / "tests/app/fingerprint-strings.json").read_text())["versions"].keys(),
                         {"1.0.0"})


class VersionLiteralTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.check = load("lurk_version_literals", "tests/verify_version_literals.py")

    def literals(self, source):
        return self.check.Literals(source).found

    def test_strings_are_found_and_comments_and_templates_are_not_strings(self):
        source = ('// "1.2.3" in a comment\n'
                  '/* nested /* "4.5.6" */ still a comment */\n'
                  'val a = "Twitch 31.7.0: ${f("inner")} done"\n'
                  "val c = '\"'\n"
                  'val raw = """raw "x" 7.8.9"""\n'
                  'val url = "https://example.com" // "9.9.9"\n')
        self.assertEqual(self.literals(source), [(3, "inner"), (3, "Twitch 31.7.0:  done"), (5, 'raw "x" 7.8.9'),
                                                 (6, "https://example.com")])

    def test_only_string_literals_with_versions_outside_constants_fail(self):
        scratch = Path(os.environ.get("MORPHE_WORK", Path.home() / "build/lurk-morphe-patches")) / "patch-tests"
        scratch.mkdir(parents=True, exist_ok=True)
        root = Path(tempfile.mkdtemp(prefix="literals-", dir=scratch))
        self.addCleanup(shutil.rmtree, root)
        app = root / "patches/src/main/kotlin/app"
        (app / "shared").mkdir(parents=True)
        (app / "shared/Constants.kt").write_text('val v = "31.7.0"\n')
        (app / "Patch.kt").write_text('// for 31.7.0\nthrow PatchException("Twitch 31.7.0: no match")\n'
                                      'val ip = "10.0.0.1"\nval tool = "hermes-dec 0.1.7 is ${version}"\n')
        self.assertEqual(self.check.offenders(root), [
            ("patches/src/main/kotlin/app/Patch.kt", 2, "Twitch 31.7.0: no match"),
            ("patches/src/main/kotlin/app/Patch.kt", 4, "hermes-dec 0.1.7 is "),
        ])


class SmaliImportTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.check = load("lurk_smali_imports", "tests/verify_smali_imports.py")

    def test_morphes_insertions_fail_outside_the_checked_wrappers(self):
        scratch = Path(os.environ.get("MORPHE_WORK", Path.home() / "build/lurk-morphe-patches")) / "patch-tests"
        scratch.mkdir(parents=True, exist_ok=True)
        root = Path(tempfile.mkdtemp(prefix="smali-imports-", dir=scratch))
        self.addCleanup(shutil.rmtree, root)
        patches = root / "patches/src/main/kotlin/io/github/jordanwoodson/patches"
        (patches / "shared").mkdir(parents=True)
        (patches / "app").mkdir()
        morphe = "import app.morphe.patcher.extensions.InstructionExtensions."
        (patches / "shared/Smali.kt").write_text(f"{morphe}addInstructions as morpheAddInstructions\n")
        (patches / "app/Patch.kt").write_text(
            f"{morphe}getInstruction\n{morphe}removeInstruction\n"
            f"{morphe}addInstructions\n{morphe}addInstructionsWithLabels as raw\n{morphe}*\n"
            "import app.morphe.patcher.util.smali.ExternalLabel\nimport app.morphe.patcher.util.smali.toInstructions\n"
            "import io.github.jordanwoodson.patches.shared.addInstructions\n// " + morphe + "replaceInstruction\n")
        path = "patches/src/main/kotlin/io/github/jordanwoodson/patches/app/Patch.kt"
        self.assertEqual(self.check.offenders(root), [
            (path, 3, f"{morphe}addInstructions"),
            (path, 4, f"{morphe}addInstructionsWithLabels as raw"),
            (path, 5, f"{morphe}*"),
            (path, 7, "import app.morphe.patcher.util.smali.toInstructions"),
        ])

    def test_the_sources_are_clean(self):
        self.assertEqual(self.check.offenders(), [])


if __name__ == "__main__":
    unittest.main()
