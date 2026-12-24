"""Tests for check_issue_forms.py: syncing docs/apps.md, the issue forms, and
the README with a patches-list.json.

Run from the repository root: python3 -m unittest discover -s .github/scripts -p 'test_*.py'
"""

import contextlib
import io
import json
import os
import tempfile
import unittest
import unittest.mock
from pathlib import Path

import check_issue_forms as forms


class SyncVersionsTest(unittest.TestCase):
    def test_adds_new_versions_newest_first_and_drops_old_ones(self):
        cell = "`10.46.1`<br>`10.9.0`"
        targets = {"10.48.0": False, "10.46.1": False, "10.47.0": True}
        self.assertEqual(forms.sync_versions(cell, targets),
                         "`10.48.0`<br>`10.47.0` (experimental)<br>`10.46.1`")

    def test_keeps_build_numbers_and_other_notes(self):
        cell = "`9.95.0 build 3 74836`<br>`2026.23.0` (beta)"
        targets = {"9.95.0": False, "2026.23.0": True}
        self.assertEqual(forms.sync_versions(cell, targets),
                         "`2026.23.0` (beta) (experimental)<br>`9.95.0 build 3 74836`")

    def test_clears_a_stale_experimental_marker(self):
        self.assertEqual(forms.sync_versions("`13.160.0` (experimental)", {"13.160.0": False}), "`13.160.0`")

    def test_matches_a_target_on_its_first_word(self):
        self.assertEqual(forms.sync_versions("`6.33`", {"6.33 PROD": False}), "`6.33`")

    def test_reads_versions_separated_by_commas(self):
        self.assertEqual(forms.sync_versions("`2611.2.1`, `2610.4.0`", {"2611.2.1": False, "2610.4.0": False}),
                         "`2611.2.1`<br>`2610.4.0`")


class SyncPatchesTest(unittest.TestCase):
    PATCHES = {
        "Hide ads": (True, False, False),
        "Skip intro": (True, False, False),
        "Block analytics & tracking": (False, False, False),
        "Unlock extras": (False, False, False),
        "Hide device identifiers": (False, True, False),
    }

    def test_adds_a_missing_patch_in_its_group_in_order(self):
        cell = "Hide ads<br>Block analytics & tracking (off by default)"
        cell, problems = forms.sync_patches(cell, self.PATCHES, set())
        self.assertEqual(cell, "Hide ads<br>Skip intro<br>Block analytics & tracking (off by default)"
                               "<br>Unlock extras (off by default)")
        self.assertEqual(problems, [])

    def test_leaves_out_shared_patches_and_keeps_listed_ones(self):
        cell = ("Hide ads<br>Skip intro (experimental)<br>Block analytics & tracking (off by default)"
                "<br>Hide device identifiers (experimental, off by default)<br>Unlock extras (off by default)")
        self.assertEqual(forms.sync_patches(cell, self.PATCHES, set()), (cell, []))

    def test_reports_a_renamed_patch_but_not_a_patch_for_any_app(self):
        cell = ("Hide ads<br>Skip intro<br>Hide Braze in-app messages<br>Old name (1.2.3 only)"
                "<br>Block analytics & tracking (off by default)<br>Unlock extras (off by default)")
        _, problems = forms.sync_patches(cell, self.PATCHES, {"Hide Braze in-app messages"})
        self.assertEqual(problems, ['lists "Old name", which is not one of its patches'])

    def test_adds_a_missing_experimental_patch_with_its_note(self):
        patches = {**self.PATCHES, "Auto-skip": (False, False, True), "Pause ads": (True, False, True)}
        cell = "Hide ads<br>Skip intro<br>Block analytics & tracking (off by default)<br>Unlock extras (off by default)"
        cell, problems = forms.sync_patches(cell, patches, set())
        self.assertEqual(cell, "Hide ads<br>Pause ads (experimental)<br>Skip intro"
                               "<br>Auto-skip (experimental, off by default)"
                               "<br>Block analytics & tracking (off by default)<br>Unlock extras (off by default)")
        self.assertEqual(problems, [])

    def test_adds_a_missing_experimental_note(self):
        patches = {**self.PATCHES, "Auto-skip": (False, False, True)}
        cell = ("Hide ads<br>Skip intro<br>Auto-skip (off by default)"
                "<br>Block analytics & tracking (off by default)<br>Unlock extras (off by default)")
        cell, problems = forms.sync_patches(cell, patches, set())
        self.assertIn("<br>Auto-skip (experimental, off by default)<br>", cell)
        self.assertEqual(problems, ['"Auto-skip" is experimental, which the row does not say'])

    def test_reports_a_wrong_off_by_default_note(self):
        cell = "Hide ads (off by default)<br>Skip intro<br>Block analytics & tracking<br>Unlock extras (off by default)"
        _, problems = forms.sync_patches(cell, self.PATCHES, set())
        self.assertEqual(problems, ['"Hide ads" is on by default, which the row does not say',
                                    '"Block analytics & tracking" is off by default, which the row does not say'])


APPS_MD = """# Supported apps

## Streaming

| App | Patches | Tested version | Get it from | Last updated |
|-----|---------|----------------|-------------|--------------|
| Alpha | Hide ads | `1.0.0` | Any | 01/01/26 |
"""

README = """[![1 supported apps](https://img.shields.io/badge/apps-1-0ea5e9)](docs/apps.md)

| [Streaming](docs/apps.md#streaming) | 1 |
"""

FORM = """name: Bug report
description: Report a problem with a patched app.
body:
  - type: dropdown
    id: app
    attributes:
      label: App
      options:
        - "Alpha"
        - "Other (name it in the description)"
  - type: input
    id: version
"""

# The Patches discussion form: no "Other" option, and the App dropdown is required.
FORM_WITHOUT_OTHER = """title: "patch: "
body:
  - type: dropdown
    id: app
    attributes:
      label: App
      options:
        - "Alpha"
    validations:
      required: true
  - type: input
    id: version
"""


def compatibility(name, package, version, experimental=False):
    return {"name": name, "packageName": package, "apkFileType": "APKM",
            "targets": [{"version": version, "isExperimental": experimental}]}


PATCH_LIST = {"patches": [
    {"name": "Hide ads", "default": True, "compatiblePackages": [compatibility("Alpha", "a.alpha", "1.1.0", True)]},
    {"name": "Skip ads (experimental)", "default": True,
     "compatiblePackages": [compatibility("Beta", "b.beta", "2.0.0")]},
    {"name": "Block analytics & tracking", "default": False,
     "compatiblePackages": [compatibility("Beta", "b.beta", "2.0.0")]},
]}

SOURCE = """
val A = Compatibility(name = "Alpha", packageName = "a.alpha")
val B = Compatibility(name = "Beta", packageName = "b.beta")
"""


class FixTest(unittest.TestCase):
    """Runs the script in a small copy of the repository's layout."""

    def setUp(self):
        self.old_cwd = os.getcwd()
        self.dir = tempfile.TemporaryDirectory()
        os.chdir(self.dir.name)
        for path, text in {
            "docs/apps.md": APPS_MD, "README.md": README, "patches/build.gradle.kts": "",
            "patches/src/main/kotlin/Constants.kt": SOURCE, "patches-list.json": json.dumps(PATCH_LIST),
            **{str(form): FORM for form in forms.FORMS},
        }.items():
            Path(path).parent.mkdir(parents=True, exist_ok=True)
            Path(path).write_text(text)

    def tearDown(self):
        os.chdir(self.old_cwd)
        self.dir.cleanup()

    def run_script(self, *args):
        output = io.StringIO()
        with contextlib.redirect_stdout(output), unittest.mock.patch("sys.argv", ["check_issue_forms.py", *args]):
            try:
                forms.main()
                code = 0
            except SystemExit as exit:
                code = exit.code
        return code, output.getvalue()

    def test_check_reports_without_changing_files(self):
        code, output = self.run_script("--patches-list", "patches-list.json")
        self.assertEqual(code, 1)
        self.assertIn('docs/apps.md: no row for "Beta"', output)
        self.assertIn('"Alpha" should list `1.1.0` (experimental)', output)
        self.assertEqual(Path("docs/apps.md").read_text(), APPS_MD)

    def test_fix_adds_the_new_app_everywhere_and_asks_for_a_section(self):
        code, output = self.run_script("--patches-list", "patches-list.json", "--fix")
        apps_md = Path("docs/apps.md").read_text()
        self.assertIn("| Alpha | Hide ads | `1.1.0` (experimental) | Any |", apps_md)
        self.assertIn("## Unsorted", apps_md)
        self.assertIn("| Beta | Skip ads (experimental)<br>Block analytics & tracking (off by default) | `2.0.0` | "
                      "Google Play, or a full bundle |", apps_md)
        for form in forms.FORMS:
            self.assertIn('        - "Alpha"\n        - "Beta"\n        - "Other', form.read_text())
        self.assertIn("badge/apps-2-", Path("README.md").read_text())
        # Unsorted is the one thing left for a person to do.
        self.assertEqual(code, 1)
        self.assertEqual(output.strip().splitlines()[-1],
                         'docs/apps.md: move the apps under "## Unsorted" into their sections, '
                         "and fill in their Get it from")

    def test_fix_keeps_validations_on_a_form_without_other(self):
        form = Path(".github/DISCUSSION_TEMPLATE/patches.yml")
        self.assertIn(form, forms.FORMS)
        form.write_text(FORM_WITHOUT_OTHER)
        self.run_script("--fix")
        self.assertEqual(form.read_text(), FORM_WITHOUT_OTHER.replace(
            '        - "Alpha"\n', '        - "Alpha"\n        - "Beta"\n'))
        self.run_script("--fix")
        self.assertIn("    validations:\n      required: true\n", form.read_text(),
                      "a run with nothing to change keeps the validations")

    def test_fix_twice_changes_nothing_more(self):
        self.run_script("--patches-list", "patches-list.json", "--fix")
        first = Path("docs/apps.md").read_text()
        self.run_script("--patches-list", "patches-list.json", "--fix")
        self.assertEqual(Path("docs/apps.md").read_text(), first)


if __name__ == "__main__":
    unittest.main()
