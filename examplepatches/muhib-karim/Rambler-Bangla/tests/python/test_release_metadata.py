#!/usr/bin/env python3
"""Release manifest parity, metadata hygiene, and privacy regression guards.

Needs only Python 3 (stdlib unittest): no JDK, toolchain or network.
    python3 -m unittest discover -s tests/python -v
"""
import datetime
import json
import os
import re
import subprocess
import unittest

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
REQUIRED_BUNDLE_KEYS = {
    "created_at",
    "description",
    "download_url",
    "signature_download_url",
    "version",
}


def _read_text(rel_path):
    with open(os.path.join(ROOT, rel_path), encoding="utf-8") as fh:
        return fh.read()


def _tracked_files():
    if os.path.exists(os.path.join(ROOT, ".git")):
        out = subprocess.check_output(
            ["git", "-C", ROOT, "ls-files"], text=True, encoding="utf-8"
        )
        return [line.strip() for line in out.splitlines() if line.strip()]
    collected = []
    for dirpath, dirnames, filenames in os.walk(ROOT):
        dirnames[:] = [d for d in dirnames if d != ".git"]
        for name in filenames:
            collected.append(os.path.relpath(os.path.join(dirpath, name), ROOT))
    return collected


class ReleaseMetadataTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.bundle = json.loads(_read_text("patches-bundle.json"))
        cls.patch_list = json.loads(_read_text("patches-list.json"))
        cls.gradle_props = _read_text("gradle.properties")
        cls.updater_java = _read_text(
            "extensions/rambler-enhancements/src/main/java/dev/abotmaker/"
            "ramblerenhancements/RamblerAutoUpdater.java"
        )
        cls.runtime_test_java = _read_text(
            "extensions/rambler-enhancements/src/test/java/dev/abotmaker/"
            "ramblerenhancements/RamblerBanglaRuntimeTest.java"
        )

    def test_patches_bundle_schema_and_utc_timestamp(self):
        self.assertEqual(set(self.bundle.keys()), REQUIRED_BUNDLE_KEYS)
        ts = self.bundle["created_at"]
        self.assertRegex(ts, r"^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}$")
        datetime.datetime.fromisoformat(ts)
        self.assertTrue(str(self.bundle["description"]).strip())

    def test_version_parity_across_manifests_and_updater(self):
        gradle_m = re.search(r"^version\s*=\s*([^\s#]+)", self.gradle_props, re.M)
        self.assertIsNotNone(gradle_m, "version missing in gradle.properties")
        updater_m = re.search(
            r'CURRENT_VERSION\s*=\s*"([^"]+)"', self.updater_java
        )
        self.assertIsNotNone(updater_m, "CURRENT_VERSION missing in RamblerAutoUpdater.java")
        test_m = re.search(
            r'assertEquals\("([^"]+)",\s*RamblerAutoUpdater\.CURRENT_VERSION\)',
            self.runtime_test_java,
        )
        self.assertIsNotNone(test_m, "CURRENT_VERSION assertion missing in RamblerBanglaRuntimeTest.java")

        gradle_ver = gradle_m.group(1)
        bundle_ver = self.bundle["version"]
        list_ver = self.patch_list["version"]
        updater_ver = updater_m.group(1)
        test_ver = test_m.group(1)

        self.assertEqual(bundle_ver, gradle_ver)
        self.assertEqual(list_ver, gradle_ver)
        self.assertEqual(updater_ver, gradle_ver)
        self.assertEqual(test_ver, gradle_ver)

    def test_patches_bundle_download_url_matches_version(self):
        ver = self.bundle["version"]
        expected = (
            f"https://github.com/muhib-karim/Rambler-Bangla/releases/download/"
            f"v{ver}/patches-{ver}.mpp"
        )
        self.assertEqual(self.bundle["download_url"], expected)

    def test_patches_list_is_valid_non_empty_inventory(self):
        patches = self.patch_list.get("patches")
        self.assertIsInstance(patches, list)
        self.assertEqual(len(patches), 70)
        for idx, patch in enumerate(patches):
            self.assertTrue(str(patch.get("name", "")).strip(), f"patch[{idx}] empty name")
            self.assertTrue(
                str(patch.get("description", "")).strip(),
                f"patch[{idx}] ({patch.get('name')}) empty description",
            )

    def test_no_personal_emails_or_local_paths_in_tracked_files(self):
        forbidden = [
            re.compile(
                r"(?<![A-Za-z0-9._%+-])[A-Za-z0-9._%+-]+@"
                r"(?:gmail|yahoo|hotmail|outlook|icloud|live)\.(?:com|net|org)\b",
                re.I,
            ),
            re.compile(
                r"(?<![A-Za-z0-9._%+-])[A-Za-z0-9._%+-]+@proton(?:mail)?\.(?:com|me)\b",
                re.I,
            ),
            re.compile(r"/" + r"root/"),
            re.compile(r"/" + r"home/ubuntu"),
            re.compile(r"11nam" + r"e"),
            re.compile(r"@(?:grok|claude)\b", re.I),
            re.compile(r"\bSM-[A-Z0-9]{4,}\b"),
            re.compile(r"\bgofile\.io/d/[A-Za-z0-9]{5,}", re.I),
        ]
        hits = []
        for rel in _tracked_files():
            if rel == "tests/python/test_release_metadata.py":
                continue
            fp = os.path.join(ROOT, rel)
            if not os.path.isfile(fp) or os.path.getsize(fp) > 2_000_000:
                continue
            with open(fp, "rb") as fh:
                raw = fh.read()
            if b"\x00" in raw[:4096]:
                continue
            text = raw.decode("utf-8", "replace")
            for pat in forbidden:
                if pat.search(text):
                    hits.append(f"{rel} matched {pat.pattern}")
        self.assertEqual(hits, [], f"Forbidden sensitive matches: {hits}")

    def test_no_internal_agent_docs_or_private_artifacts_tracked(self):
        internal_prefixes = (
            "ledger/",
            "verification/",
            "docs/releases/",
            "docs/historical/",
        )
        internal_names = {
            "HANDOFF.md",
            "AGENTS.md",
            "CLAUDE.md",
            "SKILLS_USED.md",
            "PROJECT_BRAIN.md",
            "SPELLING-PLAN.md",
            "CONTEXT-REPAIR-DESIGN.md",
            "BETA-PERSONALIZATION-ANALYSIS.md",
            "EVIDENCE.md",
            "VALIDATION.md",
        }
        binary_exts = (".apk", ".mpp", ".keystore", ".jks", ".p12")
        bad = []
        for rel in _tracked_files():
            if rel.startswith(internal_prefixes) or os.path.basename(rel) in internal_names:
                bad.append(rel)
            elif rel.lower().endswith(binary_exts):
                bad.append(rel)
        script = _read_text("scripts/build_bangla_lexicon.py")
        self.assertNotIn("/" + "root/", script)
        self.assertEqual(bad, [], f"Internal docs or binary artifacts tracked: {bad}")

    def test_svg_banners_match_current_version_and_no_stale_claims(self):
        gradle_m = re.search(r"^version\s*=\s*([^\s#]+)", self.gradle_props, re.M)
        self.assertIsNotNone(gradle_m)
        ver = f"v{gradle_m.group(1)}"

        banner_svg = _read_text("docs/banner.svg")
        showcase_svg = _read_text("docs/feature-showcase.svg")
        self.assertIn(ver, banner_svg)
        self.assertIn(ver, showcase_svg)

        readme_active = _read_text("README.md").split("## Roadmap", 1)[0]
        site_active = _read_text("docs/index.html").split('<section id="roadmap"', 1)[0]
        user_guide = _read_text("docs/USER_GUIDE.md")
        architecture = _read_text("docs/ARCHITECTURE.md")
        stale_claims = (
            "SwiftKey Preset",
            "190k lexicon",
            "190k-lexicon",
            "89,556-word",
            "Morphe 2.1",
            "RBLM v3",
            "RBCS v1",
            "RBPN v1",
            "150,230-word",
        )
        for label, body in (
            ("docs/feature-showcase.svg", showcase_svg),
            ("README.md (active)", readme_active),
            ("docs/index.html (active)", site_active),
            ("docs/USER_GUIDE.md", user_guide),
            ("docs/ARCHITECTURE.md", architecture),
            ("patches-list.json", _read_text("patches-list.json")),
            ("docs/RELEASING.md", _read_text("docs/RELEASING.md")),
            ("docs/LICENSING-AUDIT.md", _read_text("docs/LICENSING-AUDIT.md")),
            ("NOTICE", _read_text("NOTICE")),
        ):
            for stale in stale_claims:
                self.assertNotIn(stale, body, f"Stale claim {stale!r} in {label}")

    def test_docs_reference_current_version(self):
        gradle_m = re.search(r"^version\s*=\s*([^\s#]+)", self.gradle_props, re.M)
        self.assertIsNotNone(gradle_m)
        raw_ver = gradle_m.group(1)
        tag_ver = f"v{raw_ver}"

        self.assertIn(tag_ver, _read_text("README.md"))
        self.assertIn(tag_ver, _read_text("docs/index.html"))
        self.assertIn(tag_ver, _read_text("ATTRIBUTION.md"))
        self.assertIn(f"## [{raw_ver}]", _read_text("CHANGELOG.md"))

    def test_changelog_starts_with_h1_before_first_release(self):
        changelog = _read_text("CHANGELOG.md").lstrip("\ufeff")
        self.assertTrue(
            changelog.lstrip().startswith("# Changelog"),
            "CHANGELOG.md must start with '# Changelog'",
        )
        first_h1 = changelog.find("# Changelog")
        first_release = changelog.find("## [")
        self.assertNotEqual(first_release, -1, "CHANGELOG.md missing '## [' release heading")
        self.assertLess(
            first_h1,
            first_release,
            "CHANGELOG.md must place '# Changelog' before the first '## [' release heading",
        )

    def test_python_tools_and_scripts_compile_cleanly(self):
        target_dirs = ("scripts", "legacy/standalone-patcher", "legacy/rename", "legacy/fixtures")
        checked = []
        for rel_dir in target_dirs:
            dir_path = os.path.join(ROOT, rel_dir)
            self.assertTrue(os.path.isdir(dir_path), f"Missing directory: {rel_dir}")
            py_files = sorted(fn for fn in os.listdir(dir_path) if fn.endswith(".py"))
            self.assertTrue(py_files, f"No .py files found in {rel_dir}")
            for fn in py_files:
                rel_path = os.path.join(rel_dir, fn)
                compile(_read_text(rel_path), rel_path, "exec")
                checked.append(rel_path)
        self.assertGreaterEqual(len(checked), 4)

    def test_github_workflows_pin_actions_and_declare_permissions(self):
        wf_dir = os.path.join(ROOT, ".github", "workflows")
        workflows = sorted(
            fn for fn in os.listdir(wf_dir) if fn.endswith((".yml", ".yaml"))
        )
        self.assertTrue(workflows)
        for fn in workflows:
            text = _read_text(os.path.join(".github", "workflows", fn))
            self.assertRegex(text, r"(?m)^permissions:", f"{fn} missing permissions block")
            for target in re.findall(r"uses:\s*([^\s#]+)", text):
                if target.startswith("./"):
                    continue
                self.assertRegex(
                    target,
                    r"@[0-9a-f]{40}$",
                    f"{fn} has unpinned action {target!r}",
                )

    def test_no_raw_text_diagnostics_capture_in_extensions(self):
        forbidden = (
            "PREF_KEY_DIAG_ARMED",
            "dumpDiagToDownloads",
            "onDiagToggled",
            "diagBuffer",
            "ramblerdiag",
            "RamblerBangla-diag",
        )
        hits = []
        for rel in _tracked_files():
            if not rel.startswith("extensions/") or not rel.endswith(".java"):
                continue
            text = _read_text(rel)
            for token in forbidden:
                if token in text:
                    hits.append(f"{rel}: {token}")
        self.assertEqual(hits, [], f"Raw-text diagnostics must remain removed: {hits}")


if __name__ == "__main__":
    unittest.main()
