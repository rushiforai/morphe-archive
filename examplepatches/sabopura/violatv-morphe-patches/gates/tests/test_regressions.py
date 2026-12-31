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

    def assert_guards(self, kind, guard, source, valid, missing):
        file = regressions.guard_file(kind, guard, self.root)
        file.parent.mkdir(parents=True, exist_ok=True)
        file.write_text(source, encoding="utf-8")
        found = regressions.problems([entry(kind=kind, guards=valid + missing)], self.root)
        self.assertEqual([f"X-1: no test {g}" for g in missing], found)

    def test_python_guards_must_name_a_test_case_method(self):
        source = ("class Sample(unittest.TestCase):\n"
                  "    def test_run(self): pass\n"
                  "    def helper(self): pass\n"
                  "    # def test_old(self): pass\n"
                  "class Helper:\n"
                  "    def test_old(self): pass\n")
        self.assert_guards("gate-test", "test_sample", source,
                          ["test_sample#test_run", "test_sample.Sample#test_run"],
                          ["test_sample#test_old", "test_sample#helper", "test_sample.Other#test_run"])

    def test_java_guards_exclude_comments_literals_helpers_and_inner_classes(self):
        source = ('class Sample {\n'
                  '    String text = "@Test public void test_old() {}";\n'
                  '    /* @Test public void test_old() {} */\n'
                  '    @Test public void test_run() {}\n'
                  '    public void helper() {}\n'
                  '    class Other { @Test public void test_old() {} }\n'
                  '}')
        self.assert_guards("unit", "example.Sample", source, ["example.Sample#test_run"],
                          ["example.Sample#test_old", "example.Sample#helper"])

    def test_kotlin_guards_use_the_backtick_name_in_the_named_class(self):
        source = ('class Sample {\n'
                  '    // @Test fun test_old() {}\n'
                  '    @Test\n'
                  '    fun `the test runs`() {}\n'
                  '    fun helper() {}\n'
                  '}\n'
                  'class Other { @Test fun test_old() {} }')
        self.assert_guards("kotlin", "patches:example.Sample", source, ["patches:example.Sample#the test runs"],
                          ["patches:example.Sample#test_old", "patches:example.Sample#helper"])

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
