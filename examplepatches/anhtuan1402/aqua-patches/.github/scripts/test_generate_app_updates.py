#!/usr/bin/env python3
"""Regression tests for generate_app_updates.py."""

import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import generate_app_updates as gen


SAMPLE_CONSTANTS_OLD = """\
object Constants {
    val COMPATIBILITY_ZALO = Compatibility(
        name = "Zalo",
        targets = listOf(
            AppTarget(version = "26.12.01"),
        ),
    )

    val COMPATIBILITY_BLOCK_BLAST = Compatibility(
        name = "Block Blast!",
        targets = listOf(
            AppTarget(version = "11.2.2"),
        ),
    )
}
"""

SAMPLE_CONSTANTS_NEW_BLOCK_BLAST = """\
object Constants {
    val COMPATIBILITY_ZALO = Compatibility(
        name = "Zalo",
        targets = listOf(
            AppTarget(version = "26.12.01"),
        ),
    )

    val COMPATIBILITY_BLOCK_BLAST = Compatibility(
        name = "Block Blast!",
        targets = listOf(
            AppTarget(version = "11.2.4"),
            AppTarget(version = "11.2.2"),
        ),
    )
}
"""


class TestGenerateAppUpdates(unittest.TestCase):
    def test_extract_compatibility_block_isolates_app(self):
        zalo_old = gen.extract_compatibility_block(SAMPLE_CONSTANTS_OLD, "COMPATIBILITY_ZALO")
        zalo_new = gen.extract_compatibility_block(SAMPLE_CONSTANTS_NEW_BLOCK_BLAST, "COMPATIBILITY_ZALO")
        bb_old = gen.extract_compatibility_block(SAMPLE_CONSTANTS_OLD, "COMPATIBILITY_BLOCK_BLAST")
        bb_new = gen.extract_compatibility_block(SAMPLE_CONSTANTS_NEW_BLOCK_BLAST, "COMPATIBILITY_BLOCK_BLAST")

        self.assertEqual(zalo_old, zalo_new)
        self.assertNotEqual(bb_old, bb_new)
        self.assertIn("11.2.4", bb_new)

    def test_app_changed_only_marks_touched_app_in_constants(self):
        zalo_spec = next(s for s in gen.APP_SPECS if s.key == "zalo")
        bb_spec = next(s for s in gen.APP_SPECS if s.key == "blockblast")
        changed = [gen.SHARED_CONSTANTS_PATH]

        self.assertEqual(
            gen.app_changed(zalo_spec, changed, SAMPLE_CONSTANTS_OLD, SAMPLE_CONSTANTS_NEW_BLOCK_BLAST),
            (False, False),
        )
        self.assertEqual(
            gen.app_changed(bb_spec, changed, SAMPLE_CONSTANTS_OLD, SAMPLE_CONSTANTS_NEW_BLOCK_BLAST),
            (False, True),
        )

    def test_app_changed_marks_glass_consumers(self):
        changed = ["extensions/extension/src/main/java/app/aqua/extension/glass/GlassBar.java"]
        hit_keys = {
            s.key
            for s in gen.APP_SPECS
            if any(gen.app_changed(s, changed, None, None))
        }
        self.assertEqual(hit_keys, {"zalo", "facebook", "messenger", "locket"})

    def test_app_changed_ignores_unrelated_ci_files(self):
        changed = [".github/workflows/release.yml", "README.md"]
        hit_keys = {
            s.key
            for s in gen.APP_SPECS
            if any(gen.app_changed(s, changed, None, None))
        }
        self.assertEqual(hit_keys, set())

    def test_version_sort_key_orders_semver_numerically(self):
        tags = ["v1.10.0", "v1.2.0", "v1.24.0", "v1.9.1"]
        self.assertEqual(
            sorted(tags, key=gen.version_sort_key),
            ["v1.2.0", "v1.9.1", "v1.10.0", "v1.24.0"],
        )

    def test_discover_app_specs_includes_mihome_without_hardcoding(self):
        repo_root = Path(__file__).resolve().parents[2]
        specs = gen.discover_app_specs(repo_root)
        by_key = {s.key: s for s in specs}
        self.assertIn("mihome", by_key)
        self.assertEqual(by_key["mihome"].package, "com.xiaomi.smarthome")


if __name__ == "__main__":
    unittest.main()
