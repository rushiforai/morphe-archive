import json
import pathlib
import sys
import tempfile
import unittest

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import regressions  # noqa: E402


def entry(**fields):
    spec = {"id": "X-1", "bug": "a bug", "source": "a review", "kind": "unit",
            "guards": ["io.github.sabopura.violatv.chat.LayerRuleTest"],
            "undo": [{"file": "Code.java", "find": "fixed();", "replace": "broken();"}]}
    spec.update(fields)
    return spec


class Regressions(unittest.TestCase):
    def setUp(self):
        self.folder = tempfile.TemporaryDirectory()
        self.root = pathlib.Path(self.folder.name)
        (self.root / "Code.java").write_text("class Code { void run() { fixed(); } }", encoding="utf-8")
        test = self.root / "extensions/extension/src/test/java/io/github/sabopura/violatv/chat/LayerRuleTest.java"
        test.parent.mkdir(parents=True)
        test.write_text("class LayerRuleTest {}", encoding="utf-8")

    def tearDown(self):
        self.folder.cleanup()

    def test_every_entry_still_undoes_its_fix_in_todays_code(self):
        # When code moves on, an undo that no longer finds its text guards nothing: update the entry with the code.
        self.assertEqual([], regressions.problems(regressions.load()))

    def test_an_entry_that_fits_has_no_problems(self):
        self.assertEqual([], regressions.problems([entry()], self.root))

    def test_an_undo_whose_text_is_gone_is_a_problem(self):
        found = regressions.problems([entry(undo=[{"file": "Code.java", "find": "gone();", "replace": "x();"}])], self.root)
        self.assertEqual(["X-1: the undo's text is in Code.java 0 times, not once"], found)

    def test_an_undo_whose_text_is_there_twice_is_a_problem(self):
        (self.root / "Code.java").write_text("fixed(); fixed();", encoding="utf-8")
        self.assertIn("2 times", regressions.problems([entry()], self.root)[0])

    def test_a_missing_guard_and_a_device_entry_without_a_reason_are_problems(self):
        found = regressions.problems([entry(guards=["io.github.sabopura.violatv.chat.NoSuchTest"]),
                                      entry(id="X-2", kind="device", guards=[], undo=[])], self.root)
        self.assertEqual(["X-1: no test io.github.sabopura.violatv.chat.NoSuchTest", "X-2: device needs a reason"], found)

    def test_an_id_used_twice_is_a_problem(self):
        self.assertIn("X-1: the id is used twice", regressions.problems([entry(), entry()], self.root))

    def test_undone_replaces_the_fix_once(self):
        change = {"file": "Code.java", "find": "fixed();", "replace": "broken();"}
        self.assertEqual("a broken(); b", regressions.undone("a fixed(); b", change))
        with self.assertRaises(ValueError):
            regressions.undone("fixed(); fixed();", change)

    def test_the_entries_load_from_every_file_of_the_folder(self):
        folder = self.root / "regressions"
        folder.mkdir()
        (folder / "a.json").write_text(json.dumps([entry()]), encoding="utf-8")
        (folder / "b.json").write_text(json.dumps([entry(id="X-2")]), encoding="utf-8")
        self.assertEqual(["X-1", "X-2"], [spec["id"] for spec in regressions.load(folder)])


if __name__ == "__main__":
    unittest.main()
