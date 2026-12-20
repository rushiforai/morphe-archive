#!/usr/bin/env python3
"""Release manifest parity, metadata hygiene, and privacy regression guards."""
import datetime, os, re, unittest
import _test_support as ts

ROOT = str(ts.ROOT)
REQUIRED_BUNDLE_KEYS = {"created_at", "description", "download_url", "signature_download_url", "version"}
FORBIDDEN_PATTERNS = [
    re.compile(r"(?<![A-Za-z0-9._%+-])[A-Za-z0-9._%+-]+@(?:gmail|yahoo|hotmail|outlook|icloud|live)\.(?:com|net|org)\b", re.I),
    re.compile(r"(?<![A-Za-z0-9._%+-])[A-Za-z0-9._%+-]+@proton(?:mail)?\.(?:com|me)\b", re.I),
    re.compile(r"/" + r"root/"), re.compile(r"/" + r"home/ubuntu"), re.compile(r"11nam" + r"e"),
    re.compile(r"@(?:grok|claude)\b", re.I), re.compile(r"\bSM-[A-Z0-9]{4,}\b"), re.compile(r"\bgofile\.io/d/[A-Za-z0-9]{5,}", re.I),
]
LOW_PREFILTERS = (b"@gmail", b"@yahoo", b"@hotmail", b"@outlook", b"@icloud", b"@live", b"@proton", b"@grok", b"@claude", b"gofile.io/d/")
DIAG_BYTES_RE = re.compile(rb"PREF_KEY_DIAG_ARMED|dumpDiagToDownloads|onDiagToggled|diagBuffer|ramblerdiag|RamblerBangla-diag")


class ReleaseMetadataTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.bundle, cls.patch_list = ts.load_json("patches-bundle.json"), ts.load_json("patches-list.json")
        cls.gradle_props = ts.read_text("gradle.properties")
        cls.updater_java = ts.read_text("extensions/rambler-enhancements/src/main/java/dev/abotmaker/ramblerenhancements/RamblerAutoUpdater.java")
        cls.runtime_test_java = ts.read_text("extensions/rambler-enhancements/src/test/java/dev/abotmaker/ramblerenhancements/RamblerBanglaRuntimeTest.java")
        m = re.search(r"^version\s*=\s*([^\s#]+)", cls.gradle_props, re.M)
        cls.gradle_ver = m.group(1) if m else None
        cls.ext_java_raw = {}

    def test_patches_bundle_schema_and_utc_timestamp(self):
        self.assertEqual(set(self.bundle), REQUIRED_BUNDLE_KEYS)
        ts_val = self.bundle["created_at"]; self.assertRegex(ts_val, r"^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}$")
        datetime.datetime.fromisoformat(ts_val); self.assertTrue(str(self.bundle["description"]).strip())
    def test_version_parity_across_manifests_and_updater(self):
        self.assertIsNotNone(self.gradle_ver, "version missing in gradle.properties")
        um, tm = re.search(r'CURRENT_VERSION\s*=\s*"([^"]+)"', self.updater_java), re.search(r'assertEquals\("([^"]+)",\s*RamblerAutoUpdater\.CURRENT_VERSION\)', self.runtime_test_java)
        self.assertIsNotNone(um); self.assertIsNotNone(tm)
        for v in (self.bundle["version"], self.patch_list["version"], um.group(1), tm.group(1)): self.assertEqual(v, self.gradle_ver)
    def test_patches_bundle_download_url_matches_version(self):
        v = self.bundle["version"]; self.assertEqual(self.bundle["download_url"], f"https://github.com/muhib-karim/Rambler-Bangla/releases/download/v{v}/patches-{v}.mpp")
    def test_patches_list_is_valid_non_empty_inventory(self):
        patches = self.patch_list.get("patches"); self.assertIsInstance(patches, list); self.assertEqual(len(patches), 70)
        for idx, p in enumerate(patches): self.assertTrue(str(p.get("name", "")).strip(), idx); self.assertTrue(str(p.get("description", "")).strip(), idx)

    def test_no_personal_emails_or_local_paths_in_tracked_files(self):
        hits = []
        for rel in ts.tracked_files():
            if rel in ("tests/python/test_release_metadata.py", "tests/python/_test_support.py"):
                continue
            fp = os.path.join(ROOT, rel)
            if not os.path.isfile(fp) or os.path.getsize(fp) > 2_000_000:
                continue
            with open(fp, "rb") as fh: raw = fh.read()
            if rel.startswith("extensions/") and rel.endswith(".java"): self.ext_java_raw[rel] = raw
            if b"\x00" in raw[:4096]: continue
            hit_ascii = b"SM-" in raw or b"/" + b"root/" in raw or b"/" + b"home/ubuntu" in raw or b"11nam" + b"e" in raw
            need_low = b"@" in raw or b"ofile" in raw or b"OFILE" in raw
            if not hit_ascii and not (need_low and any(tok in raw.lower() for tok in LOW_PREFILTERS)): continue
            text = raw.decode("utf-8", "replace")
            hits.extend(f"{rel} matched {pat.pattern}" for pat in FORBIDDEN_PATTERNS if pat.search(text))
        self.assertEqual(hits, [], f"Forbidden sensitive matches: {hits}")

    def test_no_internal_agent_docs_or_private_artifacts_tracked(self):
        prefixes = ("ledger/", "verification/", "docs/releases/", "docs/historical/")
        names = {"HANDOFF.md", "AGENTS.md", "CLAUDE.md", "SKILLS_USED.md", "PROJECT_BRAIN.md", "SPELLING-PLAN.md",
                 "CONTEXT-REPAIR-DESIGN.md", "BETA-PERSONALIZATION-ANALYSIS.md", "EVIDENCE.md", "VALIDATION.md"}
        exts = (".apk", ".mpp", ".keystore", ".jks", ".p12")
        bad = [r for r in ts.tracked_files() if r.startswith(prefixes) or os.path.basename(r) in names or r.lower().endswith(exts)]
        self.assertNotIn("/" + "root/", ts.read_text("scripts/build_bangla_lexicon.py"))
        self.assertEqual(bad, [], f"Internal docs or binary artifacts tracked: {bad}")

    def test_svg_banners_match_current_version_and_no_stale_claims(self):
        ver = f"v{self.gradle_ver}"
        showcase = ts.read_text("docs/feature-showcase.svg")
        self.assertIn(ver, ts.read_text("docs/banner.svg")); self.assertIn(ver, showcase)
        stale_claims = ("SwiftKey Preset", "190k lexicon", "190k-lexicon", "89,556-word", "Morphe 2.1", "RBLM v3", "RBCS v1", "RBPN v1", "150,230-word")
        for label, body in (
            ("docs/feature-showcase.svg", showcase), ("README.md (active)", ts.read_text("README.md").split("## Roadmap", 1)[0]),
            ("docs/index.html (active)", ts.read_text("docs/index.html").split('<section id="roadmap"', 1)[0]),
            ("docs/USER_GUIDE.md", ts.read_text("docs/USER_GUIDE.md")), ("docs/ARCHITECTURE.md", ts.read_text("docs/ARCHITECTURE.md")),
            ("patches-list.json", ts.read_text("patches-list.json")), ("docs/RELEASING.md", ts.read_text("docs/RELEASING.md")),
            ("docs/LICENSING-AUDIT.md", ts.read_text("docs/LICENSING-AUDIT.md")), ("NOTICE", ts.read_text("NOTICE")),
        ):
            for stale in stale_claims:
                self.assertNotIn(stale, body, f"Stale claim {stale!r} in {label}")

    def test_docs_reference_current_version(self):
        tag = f"v{self.gradle_ver}"
        for rel in ("README.md", "docs/index.html", "ATTRIBUTION.md"):
            self.assertIn(tag, ts.read_text(rel))
        self.assertIn(f"## [{self.gradle_ver}]", ts.read_text("CHANGELOG.md"))

    def test_changelog_starts_with_h1_before_first_release(self):
        cl = ts.read_text("CHANGELOG.md").lstrip("\ufeff")
        self.assertTrue(cl.lstrip().startswith("# Changelog"))
        first_rel = cl.find("## [")
        self.assertNotEqual(first_rel, -1)
        self.assertLess(cl.find("# Changelog"), first_rel)

    def test_python_tools_and_scripts_compile_cleanly(self):
        checked = []
        for rel_dir in ("scripts", "legacy/standalone-patcher", "legacy/rename", "legacy/fixtures"):
            dp = os.path.join(ROOT, rel_dir)
            self.assertTrue(os.path.isdir(dp))
            pys = sorted(fn for fn in os.listdir(dp) if fn.endswith(".py"))
            self.assertTrue(pys)
            for fn in pys:
                rp = os.path.join(rel_dir, fn)
                compile(ts.read_text(rp), rp, "exec"); checked.append(rp)
        self.assertGreaterEqual(len(checked), 4)

    def test_github_workflows_pin_actions_and_declare_permissions(self):
        wf_dir = os.path.join(ROOT, ".github", "workflows")
        wfs = sorted(fn for fn in os.listdir(wf_dir) if fn.endswith((".yml", ".yaml")))
        self.assertTrue(wfs)
        for fn in wfs:
            txt = ts.read_text(os.path.join(".github", "workflows", fn))
            self.assertRegex(txt, r"(?m)^permissions:", f"{fn} missing permissions block")
            for t in re.findall(r"uses:\s*([^\s#]+)", txt):
                if not t.startswith("./"):
                    self.assertRegex(t, r"@[0-9a-f]{40}$", f"{fn} has unpinned action {t!r}")

    def test_no_raw_text_diagnostics_capture_in_extensions(self):
        hits = []
        for rel in ts.tracked_files():
            if rel.startswith("extensions/") and rel.endswith(".java"):
                raw = self.ext_java_raw.get(rel)
                if raw is None:
                    with open(os.path.join(ROOT, rel), "rb") as fh: raw = fh.read()
                if (m := DIAG_BYTES_RE.search(raw)): hits.append(f"{rel}: {m.group(0).decode()}")
        self.assertEqual(hits, [], f"Raw-text diagnostics must remain removed: {hits}")


if __name__ == "__main__":
    unittest.main()
