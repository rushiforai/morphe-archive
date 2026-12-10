#!/usr/bin/env python3
"""Unit tests for scripts/provenance_attribution_gate.py."""

from __future__ import annotations

import json
import tempfile
import unittest
from pathlib import Path

import provenance_attribution_gate as gate


class ProvenanceAttributionGateTest(unittest.TestCase):
    def _seed_valid_repo(self, root: Path) -> None:
        for doc in gate.REQUIRED_DOCS:
            p = root / doc
            p.parent.mkdir(parents=True, exist_ok=True)
            if doc == "NOTICE":
                p.write_text("\n".join(gate.REQUIRED_NOTICE_CLAUSES) + "\n", encoding="utf-8")
            else:
                p.write_text("# Valid doc\n", encoding="utf-8")
        (root / "patches-list.json").write_text(
            json.dumps({"version": "1.95.0", "patches": [{"name": "Safe patch", "compatiblePackages": [{"packageName": "com.zing.zalo"}]}]}),
            encoding="utf-8",
        )
        src = root / "patches/src/main/kotlin/app/zaxor/patches/demo/DemoPatch.kt"
        src.parent.mkdir(parents=True, exist_ok=True)
        src.write_text(
            f"// Copyright (C) 2026 k4z3x0r ({gate.KAZEXOR_REPO_URL})\n"
            "// Derived from https://github.com/example/upstream (GPL-3.0)\n"
            f"// {gate.MORPHE_MODIFIED_BY}\n"
            "package app.zaxor.patches.demo\n",
            encoding="utf-8",
        )

    def test_valid_repo_passes(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            self._seed_valid_repo(root)
            res = gate.audit_repository(root)
            self.assertEqual(res["status"], "PASS")
            self.assertEqual(res["errors"], [])
            self.assertEqual(res["attributed_modified_sources"], 1)

    def test_missing_modified_by_fails(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            self._seed_valid_repo(root)
            bad = root / "extensions/zalo/src/main/java/app/zaxor/extension/zalo/Bad.java"
            bad.parent.mkdir(parents=True, exist_ok=True)
            bad.write_text(
                "/*\n * Derived from example/upstream (GPL-3.0)\n */\npackage app.zaxor.extension.zalo;\n",
                encoding="utf-8",
            )
            res = gate.audit_repository(root)
            self.assertEqual(res["status"], "FAIL")
            self.assertTrue(any("Missing exact Morphe attribution" in e for e in res["errors"]))

    def test_duplicate_modified_by_fails(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            self._seed_valid_repo(root)
            dup = root / "extensions/zalo/src/main/java/app/zaxor/extension/zalo/Dup.java"
            dup.parent.mkdir(parents=True, exist_ok=True)
            dup.write_text(
                f"// Derived from example/upstream\n// {gate.MORPHE_MODIFIED_BY}\n// {gate.MORPHE_MODIFIED_BY}\npackage app.zaxor.extension.zalo;\n",
                encoding="utf-8",
            )
            res = gate.audit_repository(root)
            self.assertEqual(res["status"], "FAIL")
            self.assertTrue(any("Duplicate Morphe attribution" in e for e in res["errors"]))

    def test_placeholder_fails(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            self._seed_valid_repo(root)
            ph = root / "patches/src/main/kotlin/app/zaxor/patches/demo/Ph.kt"
            ph.write_text("// Modified on <2026-10-20>\npackage app.zaxor.patches.demo\n", encoding="utf-8")
            res = gate.audit_repository(root)
            self.assertEqual(res["status"], "FAIL")
            self.assertTrue(any("Unresolved attribution placeholder" in e for e in res["errors"]))

    def test_verbatim_template_with_modified_by_fails(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            self._seed_valid_repo(root)
            tpl = root / "patches/src/main/kotlin/util/PatchListGenerator.kt"
            tpl.parent.mkdir(parents=True, exist_ok=True)
            tpl.write_text(f"// {gate.MORPHE_MODIFIED_BY}\npackage util\n", encoding="utf-8")
            res = gate.audit_repository(root)
            self.assertEqual(res["status"], "FAIL")
            self.assertTrue(any("Verbatim unmodified" in e for e in res["errors"]))

    def test_forbidden_policy_patch_fails(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            self._seed_valid_repo(root)
            (root / "patches-list.json").write_text(
                json.dumps({"version": "1.95.0", "patches": [{"name": "Unlock Gold", "compatiblePackages": [{"packageName": "com.locket.Locket"}]}]}),
                encoding="utf-8",
            )
            res = gate.audit_repository(root)
            self.assertEqual(res["status"], "FAIL")
            self.assertTrue(any("Forbidden Section 19 policy patch" in e for e in res["errors"]))

    def test_missing_copyright_header_fails(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            self._seed_valid_repo(root)
            bare = root / "shared-ui/src/main/java/app/zaxor/aurora/Bare.java"
            bare.parent.mkdir(parents=True, exist_ok=True)
            bare.write_text("package app.zaxor.aurora;\npublic final class Bare {}\n", encoding="utf-8")
            res = gate.audit_repository(root)
            self.assertEqual(res["status"], "FAIL")
            self.assertTrue(any("Missing Copyright &" in e for e in res["errors"]))

    def test_missing_notice_7b_clause_fails(self) -> None:
        with tempfile.TemporaryDirectory() as td:
            root = Path(td)
            self._seed_valid_repo(root)
            (root / "NOTICE").write_text("Morphe NOTICE only\n", encoding="utf-8")
            res = gate.audit_repository(root)
            self.assertEqual(res["status"], "FAIL")
            self.assertTrue(any("NOTICE missing required GPL-3.0" in e for e in res["errors"]))


if __name__ == "__main__":
    unittest.main()
