"""Ownership-boundary regressions; actual DEX/application tests remain canonical."""
import json
from pathlib import Path
import tempfile
import unittest

from owner import checked_file, load, unique


ROOT = Path(__file__).resolve().parents[2]
RECIPE = ROOT / "porting/canonical/2.7.1"


class OwnershipTests(unittest.TestCase):
    def setUp(self):
        contract = json.loads((ROOT / "porting/current-build.json").read_text())
        self.owner = load(ROOT, RECIPE, inherited=contract["version"] != RECIPE.name)
        self.data = json.loads((RECIPE / "ownership.json").read_text())

    def test_duplicate_key(self):
        with self.assertRaisesRegex(ValueError, "duplicate"):
            unique([("a", 1), ("a", 2)])

    def test_missing_and_wrong_source(self):
        row = dict(self.data["source"], sha256="0" * 64)
        with self.assertRaisesRegex(ValueError, "SHA mismatch"):
            checked_file(ROOT, row)
        with self.assertRaisesRegex(ValueError, "unsafe/missing"):
            checked_file(ROOT, {"path": "missing-source.java", "sha256": "0" * 64})

    def test_omitted_active_plan(self):
        with self.assertRaisesRegex(ValueError, "overlay plan inventory"):
            self.owner.verify_overlay_plans(self.data["overlay_plans"][:-1])

    def test_competing_plan_shapes(self):
        descriptor = "Le/e/a/CommentSearch268;"
        for record in (
            {"patches": [{"owner": descriptor}]},
            {"changed": [descriptor]},
            {"helper_add": [descriptor]},
            {"java_replaced": [descriptor]},
            {"metadata_only": {"owner": descriptor}},
            {"additions": {descriptor: "helper"}},
            {"source_sha256": {"CommentSearch268.java": "0" * 64}},
        ):
            with self.subTest(record=record):
                with self.assertRaisesRegex(ValueError, "Smali/Java overlay"):
                    self.owner.reject_competing_plan(record)

    def test_authoritative_source_and_stub_separation(self):
        owner = self.owner
        class Compiler:
            def compile_search(self, cache, work, *, javac, source, stub):
                self.source, self.stub = source, stub
                compiled, abi = work / "compiled", work / "abi"
                for name in ("CommentSearch268", "CommentSearch268$TextOf"):
                    path = compiled / ("e/e/a/" + name + ".class")
                    path.parent.mkdir(parents=True, exist_ok=True)
                    path.touch()
                path = abi / "e/e/a/FeedLocalSearch259.class"
                path.parent.mkdir(parents=True)
                path.touch()
                if self.leak:
                    (compiled / "e/e/a/FeedLocalSearch259.class").touch()
                return compiled, abi
        with tempfile.TemporaryDirectory() as temp:
            work = Path(temp)
            compiler = Compiler()
            compiler.leak = False
            view = work / "source-view"
            copy = view / "java/e/e/a/CommentSearch268.java"
            copy.parent.mkdir(parents=True)
            copy.write_bytes(owner.historical.read_bytes())
            compile_dir = work / "good"
            compile_dir.mkdir()
            owner.compile_search(compiler, work, compile_dir, source_view=view)
            self.assertEqual(compiler.source, owner.source)
            self.assertNotEqual(compiler.source, owner.historical)
            self.assertEqual(compiler.stub, owner.stub)
            self.assertFalse(copy.exists())
            compiler.leak = True
            leak_dir = work / "bad"
            leak_dir.mkdir()
            with self.assertRaisesRegex(ValueError, "stub contamination"):
                owner.compile_search(compiler, work, leak_dir)

    def test_duplicate_donor_rejected(self):
        with tempfile.TemporaryDirectory() as temp:
            trees = {key: Path(temp) / key for key in ("helper", "material", "native")}
            for key in ("helper", "material"):
                path = trees[key] / "e/e/a/CommentSearch268.smali"
                path.parent.mkdir(parents=True)
                path.touch()
            with self.assertRaisesRegex(ValueError, "duplicate/unauthorized"):
                self.owner.verify_donors(trees)

    def test_undeclared_generated_type(self):
        with tempfile.TemporaryDirectory() as temp:
            unexpected = Path(temp) / "Unexpected.smali"
            unexpected.touch()
            with self.assertRaisesRegex(ValueError, "generated family drift"):
                self.owner.verify_generated(Path(temp), {})


if __name__ == "__main__":
    unittest.main()
