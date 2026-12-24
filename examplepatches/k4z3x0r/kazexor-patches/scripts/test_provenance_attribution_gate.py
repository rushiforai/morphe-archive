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

    declaration = 'val example = patch(name = "Sample Patch") {'
    implementation = 'applyExample()'
    orig.write_text(orig.read_text(encoding="utf8") + declaration + "\n" + implementation + "\n}\n", encoding="utf8")
    site = {"path": orig.relative_to(root).as_posix(), "commit": "a" * 40, "originalLine": 1}
    registry = {
        "schemaVersion": 2,
        "patches": [{"packageName": "com.zing.zalo", "name": "Sample Patch", "classification": "ORIGINAL",
                     "declaration": dict(site, line=6, anchor=declaration),
                     "implementation": [dict(site, line=7, anchor=implementation)]}],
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
    def test_per_patch_evidence_cannot_be_dropped_or_relabelled(self):
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            _write_minimal_valid_repo(root)
            path = root / "docs/provenance-registry.json"
            data = json.loads(path.read_text(encoding="utf8"))
            row, = data["patches"]
            link = "https://github.com/example/project/blob/" + "b" * 40 + "/Example.kt"
            for records in [[], [row, row], [dict(row, classification="UNVERIFIED")],
                            [dict(row, name="Wrong patch")], [dict(row, implementation=[])],
                            [dict(row, declaration=dict(row["declaration"], line=2))],
                            [dict(row, classification="UPSTREAM_PERMITTED", upstream=[link])],
                            [dict(row, classification="UPSTREAM_SUBSTANTIALLY_MODIFIED", upstream=[link])],
                            [dict(row, classification="UPSTREAM_PERMITTED", permission="GPL", upstream=["main"])]]:
                with self.subTest(records=records):
                    path.write_text(json.dumps(dict(data, patches=records)), encoding="utf8")
                    self.assertEqual(gate.audit_repository(root)["status"], "FAIL")

    def test_registry_and_source_must_agree(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            _write_minimal_valid_repo(root)
            path = root / "docs/provenance-registry.json"
            data = json.loads(path.read_text(encoding="utf8"))
            entry = data["upstreamDerivedFiles"][0]
            for entries, count, expected in (
                ([], 0, "not registered"),
                ([entry, entry], 1, "Duplicate derived file"),
                ([entry], 2, "upstreamDerivedSourceFiles"),
                ([dict(entry, path="")], 0, "Missing derived file path"),
                ([dict(entry, path="missing.java")], 1, "not found on disk"),
            ):
                with self.subTest(expected=expected):
                    data["upstreamDerivedFiles"] = entries
                    data["summary"] = {"upstreamDerivedSourceFiles": count}
                    path.write_text(json.dumps(data), encoding="utf8")
                    result = gate.audit_repository(root, review_only=True)
                    self.assertEqual(result["status"], "FAIL")
                    self.assertTrue(any(expected in e for e in result["errors"]), result)

    def test_review_mode_keeps_distribution_blocked(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            _write_minimal_valid_repo(root)
            path = root / "docs/provenance-registry.json"
            data = json.loads(path.read_text(encoding="utf8"))
            app = dict(data["applications"][0], packageName="com.locket.Locket",
                       classification="UNVERIFIED", historicalAttribution={
                           "repository": "https://github.com/toidicakhia/morphe-app-patches"})
            data["applications"].append(app)
            path.write_text(json.dumps(data), encoding="utf8")
            self.assertEqual(gate.audit_repository(root)["status"], "FAIL")
            result = gate.audit_repository(root, review_only=True)
            self.assertEqual(result["status"], "PASS")
            self.assertEqual(result["release_holds"], ["com.locket.Locket"])
            for key, value in (("classification", "LICENSE_CONFLICT"),
                               ("packageName", "another.app"), ("historicalAttribution", {})):
                original = app[key]
                app[key] = value
                path.write_text(json.dumps(data), encoding="utf8")
                self.assertEqual(gate.audit_repository(root, review_only=True)["status"], "FAIL")
                app[key] = original

    def test_missing_intermediate_source(self) -> None:
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            _write_minimal_valid_repo(root)
            path = root / "docs/provenance-registry.json"
            data = json.loads(path.read_text(encoding="utf8"))
            data["upstreamDerivedFiles"][0]["upstreamRepos"].append("https://github.com/owner/source")
            path.write_text(json.dumps(data), encoding="utf8")
            result = gate.audit_repository(root, review_only=True)
            self.assertTrue(any("Missing registered upstream" in msg for msg in result["errors"]))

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
