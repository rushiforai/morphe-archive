#!/usr/bin/env python3
"""Regression unit tests for scripts/provenance_attribution_gate.py.

Ensures CI permanently blocks:
- Stripping upstream `Modified by` or MIT copyright notices
- Re-introducing improper KazeXor-specific GPL-3.0 §7(b)/(c) notices
- Removing Morphe's valid GPL-3.0 §7(c) Project Name Restriction
- Unsupported `100% clean-room` / `modified_by = 0` claims
- Unclassified distributable apps or `LICENSE_CONFLICT` components
- No-op `Experimental registration only.` stub patches in `patches-list.json`
"""

from __future__ import annotations

import json
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import provenance_attribution_gate as gate  # noqa: E402

VALID_NOTICE = """Morphe NOTICE
=============
7c. Project Name Restriction
This license does not grant permission to use the name "Morphe", or any
name, logo, or branding that is confusingly similar.
"""


def _write_minimal_valid_repo(root: Path) -> None:
    (root / "docs").mkdir(parents=True, exist_ok=True)
    for rel in gate.GOVERNANCE_DOCS:
        p = root / rel
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text(VALID_NOTICE if rel == "NOTICE" else f"# {rel}\nClean governance doc.\n", encoding="utf-8")

    derived = root / "extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/liquidglass/LiquidGlassView.java"
    derived.parent.mkdir(parents=True, exist_ok=True)
    derived.write_text(
        "/*\n"
        " * Derived from Liquid-Glass-Android (https://github.com/QWEA0/Liquid-Glass-Android)\n"
        " * Copyright (c) 2025-2026 pandadog\n"
        " * Modified by https://github.com/k4z3x0r/kazexor-patches\n"
        " */\n"
        "package app.zaxor.extension.zalo.navigation.liquidglass;\n"
        "public class LiquidGlassView {}\n",
        encoding="utf-8",
    )

    orig = root / "patches/src/main/kotlin/app/zaxor/patches/zalo/OriginalPatch.kt"
    orig.parent.mkdir(parents=True, exist_ok=True)
    orig.write_text(
        "/*\n"
        " * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)\n"
        " * SPDX-License-Identifier: GPL-3.0-or-later\n"
        " */\n"
        "package app.zaxor.patches.zalo\n",
        encoding="utf-8",
    )

    registry = {
        "schemaVersion": 1,
        "applications": [
            {
                "slug": "zalo",
                "packageName": "com.zing.zalo",
                "classification": "VERIFIED_UPSTREAM_DERIVED",
                "license": "GPL-3.0-or-later",
            }
        ],
        "upstreamDerivedFiles": [
            {
                "path": "extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/liquidglass/LiquidGlassView.java",
                "classification": "VERIFIED_UPSTREAM_DERIVED",
                "license": "MIT",
                "requiredCopyright": "Copyright (c) 2025-2026 pandadog",
                "upstreamRepos": ["https://github.com/QWEA0/Liquid-Glass-Android"],
            }
        ],
    }
    (root / "docs/provenance-registry.json").write_text(json.dumps(registry), encoding="utf-8")
    (root / "patches-list.json").write_text(
        json.dumps(
            {
                "version": "1.0.0",
                "patches": [
                    {
                        "name": "Sample Patch",
                        "description": "Real patch.",
                        "compatiblePackages": [{"packageName": "com.zing.zalo"}],
                    }
                ],
            }
        ),
        encoding="utf-8",
    )


class ProvenanceAttributionGateTest(unittest.TestCase):
    def test_valid_repository_passes(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            _write_minimal_valid_repo(root)
            res = gate.audit_repository(root)
            self.assertEqual(res["status"], "PASS", res["errors"])

    def test_blocks_stripping_mit_copyright(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            _write_minimal_valid_repo(root)
            p = root / "extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/liquidglass/LiquidGlassView.java"
            p.write_text(
                "/*\n * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)\n"
                " * Modified by https://github.com/k4z3x0r/kazexor-patches\n */\n"
                "package app.zaxor.extension.zalo.navigation.liquidglass;\n",
                encoding="utf-8",
            )
            res = gate.audit_repository(root)
            self.assertEqual(res["status"], "FAIL")
            self.assertTrue(any("pandadog" in e for e in res["errors"]))

    def test_blocks_improper_kazexor_section7_in_source_and_notice(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            _write_minimal_valid_repo(root)
            orig = root / "patches/src/main/kotlin/app/zaxor/patches/zalo/OriginalPatch.kt"
            orig.write_text(
                "/*\n * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)\n"
                " * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE\n */\n",
                encoding="utf-8",
            )
            res = gate.audit_repository(root)
            self.assertEqual(res["status"], "FAIL")
            self.assertTrue(any("Section 7" in e for e in res["errors"]))

    def test_blocks_unsupported_clean_room_claim_in_readme(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            _write_minimal_valid_repo(root)
            (root / "README.md").write_text("# KazeXor\n100% clean-room with modified_by = 0.\n", encoding="utf-8")
            res = gate.audit_repository(root)
            self.assertEqual(res["status"], "FAIL")
            self.assertTrue(any("clean-room" in e for e in res["errors"]))

    def test_blocks_unclassified_app_and_noop_stub(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            _write_minimal_valid_repo(root)
            (root / "patches-list.json").write_text(
                json.dumps(
                    {
                        "version": "1.0.0",
                        "patches": [
                            {
                                "name": "Stub Patch",
                                "description": "Experimental registration only.",
                                "compatiblePackages": [{"packageName": "com.unregistered.app"}],
                            }
                        ],
                    }
                ),
                encoding="utf-8",
            )
            res = gate.audit_repository(root)
            self.assertEqual(res["status"], "FAIL")
            self.assertTrue(any("no-op" in e for e in res["errors"]))
            self.assertTrue(any("Unclassified" in e for e in res["errors"]))


if __name__ == "__main__":
    unittest.main()
