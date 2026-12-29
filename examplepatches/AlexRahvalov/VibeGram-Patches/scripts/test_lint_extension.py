#!/usr/bin/env python3
"""Unit tests for scripts/lint_extension.py and the stub-descriptor logic of verify_mpp.py."""

from __future__ import annotations

import os
import sys
import unittest

SCRIPTS_DIR = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, SCRIPTS_DIR)
import lint_extension  # noqa: E402
import verify_mpp  # noqa: E402


class LintExtensionTests(unittest.TestCase):
    def test_empty_broad_catch_is_violation(self) -> None:
        src = "class A {\n void f() {\n try { x(); } catch (Throwable ignored) {\n }\n }\n}\n"
        self.assertEqual(lint_extension.find_violations(src), [3])

    def test_logged_catch_is_allowed(self) -> None:
        src = 'try { x(); } catch (Throwable t) { VibeGramLog.warn("site", t); return null; }'
        self.assertEqual(lint_extension.find_violations(src), [])

    def test_rethrow_is_allowed(self) -> None:
        src = "try { x(); } catch (Exception e) { throw new IllegalStateException(e); }"
        self.assertEqual(lint_extension.find_violations(src), [])

    def test_narrow_exception_is_allowed(self) -> None:
        src = "try { x(); } catch (NoSuchFieldException ignored) { cls = cls.getSuperclass(); }"
        self.assertEqual(lint_extension.find_violations(src), [])

    def test_nested_braces_do_not_hide_violation(self) -> None:
        src = "try { x(); } catch (Exception e) { if (a) { b(); } }"
        self.assertEqual(lint_extension.find_violations(src), [1])

    def test_current_extension_sources_are_clean(self) -> None:
        self.assertEqual(lint_extension.main(), 0)


class StubDescriptorTests(unittest.TestCase):
    def test_stub_descriptors_cover_known_stubs(self) -> None:
        descriptors = verify_mpp.load_stub_descriptors()
        self.assertTrue(descriptors, "stubs directory must not be empty")
        self.assertIn("Lrd;", descriptors)
        self.assertIn("Lx87;", descriptors)
        self.assertIn("Lorg/telegram/ui/ActionBar/e;", descriptors)


if __name__ == "__main__":
    unittest.main()
