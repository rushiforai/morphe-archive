"""Regression checks for collision-safe CodeQL javac batching (no network)."""
from collections import Counter
from pathlib import Path
import importlib.util
import unittest


source = Path(__file__).with_name("trace-private-build-tools.py")
spec = importlib.util.spec_from_file_location("trace_private_build_tools", source)
trace = importlib.util.module_from_spec(spec)
spec.loader.exec_module(trace)


class TraceToolBatchTests(unittest.TestCase):
    def test_cumulative_inputs_are_preserved(self):
        rev = trace.REV
        groups = trace.source_groups(rev)
        batches = trace.compilation_batches(groups)
        all_sources = [p for group in groups for p in group]
        before = Counter(all_sources)
        self.assertEqual(before, Counter(p for batch in batches for p in batch))
        self.assertTrue(all(p.is_file() for p in before))
        self.assertTrue(all(n == 1 for n in before.values()))
        # Never collapse duplicate source paths containing identical Java into
        # a single extracted revision. Require the known historical source set.
        required = {
            "v2.6.3-dev.9/OverlayDex9.java", "v2.6.4-dev.10/RegistryEditor.java",
            "v2.6.4-dev.14/qa/JvmRegistryAudit14.java", "v2.6.4-dev.15/qa/PlaybackRegisterGate.java",
            "v2.6.4-dev.18/qa/CacheReg.java", "v2.6.4-dev.18/qa/Callers.java",
        } | {f"v2.6.4-dev.{n}/qa/DexParity.java" for n in (3, 4, 5, 6)} | {
            f"v2.6.4-dev.{n}/qa/JvmRegistryAudit.java" for n in (4, 8, 9)
        } | {f"v2.6.4-dev.{n}/registry/Registry{300+n}.java" for n in (8, 9)}
        self.assertTrue(required <= {p.relative_to(rev).as_posix() for p in before})
        self.assertLess(len(batches), len(groups))
        for group in groups:
            self.assertTrue(any(set(group) <= set(batch) for batch in batches))
        for batch in batches:
            self.assertEqual(len(batch), len({p.name for p in batch}))

    def test_new_collisions_add_batches_without_splitting_source_groups(self):
        groups = [[Path("1/X.java"), Path("1/Y.java")], [Path("2/Y.java"), Path("2/Z.java")],
                  [Path("3/Z.java"), Path("3/X.java")]]
        batches = trace.compilation_batches(groups)
        self.assertEqual(batches, groups)
        self.assertEqual(trace.compilation_batches([]), [])
        with self.assertRaises(ValueError):
            trace.compilation_batches([[Path("old/X.java"), Path("new/X.java")]])


if __name__ == "__main__":
    unittest.main()
