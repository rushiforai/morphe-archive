"""Tests for .github/scripts/shared_change_notes.py."""

import contextlib
import io
import re
import sys
import tempfile
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / ".github" / "scripts"))
import shared_change_notes as notes  # noqa: E402

NAMES = {"calm": "Calm", "trakt": "Trakt", "chesscom": "Chess.com"}


class SharedChangeNotesTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.patches = Path(temp.name)
        for app in NAMES:
            self.write(f"{app}/shared/Constants.kt", f"package p.{app}.shared")
        self.helper = self.write("util/Dex.kt", "package p.util\n\ninternal fun Method.helper(): Int = 1")
        self.spoof = self.write(
            "shared/Spoof.kt", "package p.shared\n\nimport p.util.helper\n\ninternal val spoofPatch = patch {}"
        )
        self.write("calm/Premium.kt", "package p.calm\n\nimport p.shared.spoofPatch")
        self.write("trakt/Vip.kt", "package p.trakt\n\nimport p.util.helper")
        self.write("chesscom/Clone.kt", "package p.chesscom\n\n// spoofPatch is not used here")

    def write(self, name, text):
        path = self.patches / name
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text, encoding="utf-8")
        return path

    def notes(self, *commits):
        return notes.release_notes(list(commits), NAMES, self.patches)

    def test_finds_direct_and_indirect_users(self):
        self.assertEqual({"calm"}, notes.affected_folders({self.spoof}, self.patches))
        self.assertEqual({"calm", "trakt"}, notes.affected_folders({self.helper}, self.patches))

    def test_lists_apps_in_an_unscoped_bullet(self):
        self.assertEqual(
            f"{notes.HEADING}\n\n* keep push working: Calm, Trakt",
            self.notes(("fix(shared): keep push working", {self.helper})),
        )

    def test_ignores_other_commits(self):
        self.assertEqual(
            "",
            self.notes(("chore(shared): tidy", {self.helper}), ("fix(calm): repair", {self.helper})),
        )

    def test_warns_when_no_app_is_affected(self):
        stderr = io.StringIO()
        with contextlib.redirect_stderr(stderr):
            self.assertEqual("", self.notes(("fix(shared): nothing", {self.patches / "README.md"})))
        self.assertIn("no app uses", stderr.getvalue())

    def test_real_app_names_are_found_by_manager(self):
        """Manager looks for the name as a whole word (nameRegex in ChangelogParser.kt)."""
        names = [app.name for app in notes.discover_apps()]
        line = f"* a change: {', '.join(names)}"
        for name in names:
            pattern = rf"(?<!\w)(?<!\w\.){re.escape(name)}(?!\w)(?!\.\w)"
            self.assertRegex(line, re.compile(pattern, re.IGNORECASE))


if __name__ == "__main__":
    unittest.main()
