"""Offline tests for check_release_bundle.py and how the release uses it.

Run with: python -m unittest discover -s .github/scripts/tests -v
"""

import contextlib
import io
import json
import sys
import tempfile
import unittest
import warnings
import zipfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import check_release_bundle as check  # noqa: E402

ROOT = Path(__file__).resolve().parents[3]


def manifest(version="1.0.0-dev.1", timestamp="1798102637446", website="https://morphe.software/add-\r\n source",
             extra=""):
    return (f"Manifest-Version: 1.0\r\nVersion: {version}\r\nTimestamp: {timestamp}\r\nWebsite: {website}\r\n"
            f"Patcher-Version: 2.9.0\r\n{extra}\r\n").encode()


class CheckReleaseBundleTest(unittest.TestCase):
    ENTRIES = {"classes.dex": b"dex", "app/A.class": b"a", "extensions/x.mpe": b"x", "app/": b""}

    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.dir = Path(folder.name)
        self.tested = self.dir / "tested.mpp"
        self.release = self.dir / "patches-1.0.0-dev.2.mpp"
        self.write(self.tested, manifest())

    def write(self, path, manifest_bytes, entries=None, date=(1980, 2, 1, 0, 0, 0)):
        with zipfile.ZipFile(path, "w") as bundle:
            if manifest_bytes is not None:
                bundle.writestr(zipfile.ZipInfo(check.MANIFEST, date), manifest_bytes)
            for name, data in (self.ENTRIES if entries is None else entries).items():
                bundle.writestr(zipfile.ZipInfo(name, date), data)

    def check_release(self, manifest_bytes=None, entries=None, **kwargs):
        """Writes the release bundle and checks it."""
        if manifest_bytes is None:
            manifest_bytes = manifest("1.0.0-dev.2", "1798102999999")
        self.write(self.release, manifest_bytes, entries, **kwargs)
        return self.run_check()

    def run_check(self):
        out = io.StringIO()
        with contextlib.redirect_stdout(out), contextlib.redirect_stderr(out):
            code = check.main(["--tested", str(self.tested), "--libs", str(self.dir), "--version", "1.0.0-dev.2"])
        return code, out.getvalue()

    def test_version_build_time_and_entry_dates_may_differ(self):
        code, out = self.check_release(date=(2026, 12, 24, 8, 57, 18))
        self.assertEqual(code, 0, out)
        self.assertIn("holds exactly what was tested", out)

    def test_any_changed_entry_stops_the_release(self):
        for name in ("classes.dex", "app/A.class", "extensions/x.mpe"):
            with self.subTest(name=name):
                code, out = self.check_release(entries={**self.ENTRIES, name: b"other"})
                self.assertEqual(code, 1)
                self.assertIn(f"different contents: {name}", out)

    def test_missing_and_extra_entries_stop_the_release(self):
        code, out = self.check_release(entries={k: v for k, v in self.ENTRIES.items() if k != "extensions/x.mpe"})
        self.assertEqual(code, 1)
        self.assertIn("missing from the release bundle: extensions/x.mpe", out)
        code, out = self.check_release(entries={**self.ENTRIES, "app/B.class": b"b"})
        self.assertEqual(code, 1)
        self.assertIn("not in the tested bundle: app/B.class", out)

    def test_other_manifest_changes_stop_the_release(self):
        for data in (manifest("1.0.0-dev.2", website="https://example.invalid"),
                     manifest("1.0.0-dev.2", extra="Class-Path: other.jar\r\n"),
                     manifest("1.0.0-dev.2").replace(b"2.9.0", b"2.9.1")):
            with self.subTest(data=data):
                self.assertEqual(self.check_release(data)[0], 1)

    def test_wrong_version_or_build_time_stops_the_release(self):
        code, out = self.check_release(manifest("1.0.0-dev.1"))
        self.assertEqual(code, 1)
        self.assertIn("manifest Version is 1.0.0-dev.1, expected 1.0.0-dev.2", out)
        self.assertEqual(self.check_release(manifest("1.0.0-dev.2", "yesterday"))[0], 1)

    def test_missing_or_damaged_bundles_stop_the_release(self):
        self.assertEqual(self.run_check()[0], 1)
        self.release.write_bytes(b"not a zip")
        self.assertEqual(self.run_check()[0], 1)
        self.assertEqual(self.check_release()[0], 0)
        self.tested.unlink()
        self.assertEqual(self.run_check()[0], 1)

    def test_no_manifest_or_a_double_entry_stops_the_release(self):
        self.write(self.release, None)
        code, out = self.run_check()
        self.assertEqual(code, 1)
        self.assertIn("has no META-INF/MANIFEST.MF", out)
        self.write(self.release, manifest("1.0.0-dev.2"))
        with warnings.catch_warnings(), zipfile.ZipFile(self.release, "a") as bundle:
            warnings.simplefilter("ignore")
            bundle.writestr("classes.dex", b"dex")
        code, out = self.run_check()
        self.assertEqual(code, 1)
        self.assertIn("duplicate", out)


class ReleaseUsesTheCheckTest(unittest.TestCase):
    """The release does not run the tests again on its own bundle, so these checks must stay in place."""

    def test_bundle_is_checked_before_the_commit_and_before_the_upload(self):
        plugins = json.loads((ROOT / ".releaserc").read_text(encoding="utf-8"))["plugins"]
        names = [plugin if isinstance(plugin, str) else plugin[0] for plugin in plugins]
        config = plugins[names.index("@semantic-release/exec")][1]
        call = ('python3 .github/scripts/check_release_bundle.py --tested "$TESTED_BUNDLE" '
                '--libs patches/build/libs --version "${nextRelease.version}"')
        self.assertIn(f"./gradlew generatePatchesList && {call} && ", config["prepareCmd"])
        # stdout of publishCmd is read by semantic-release as release details, so the check may not write there.
        self.assertTrue(config["publishCmd"].startswith(f"{call} >&2 && "))
        # In this order: Gradle builds, the check follows, then the commit and the upload.
        order = [names.index(name) for name in ("gradle-semantic-release-plugin", "@semantic-release/exec",
                                                "@semantic-release/git", "@semantic-release/github")]
        self.assertEqual(order, sorted(order))

    def test_workflow_hands_the_tested_bundle_to_the_release_step(self):
        text = (ROOT / ".github/workflows/release.yml").read_text(encoding="utf-8")
        test, summary = text.index("- name: Test\n"), text.index("- name: Test summary\n")
        release, published = text.index("- name: Release\n"), text.index("- name: Check for a release published")
        self.assertIn('mv "${bundles[0]}" "$RUNNER_TEMP/tested-bundle.mpp"', text[test:summary])
        self.assertIn("TESTED_BUNDLE: ${{ runner.temp }}/tested-bundle.mpp", text[release:published])


if __name__ == "__main__":
    unittest.main()
