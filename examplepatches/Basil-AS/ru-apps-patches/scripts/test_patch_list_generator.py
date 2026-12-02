"""Behavioural regressions for per-patch documentation and release identity."""

import importlib.util
import unittest
from pathlib import Path


MODULE_PATH = Path(__file__).resolve().parents[1] / ".github/scripts/generate_patches_readme.py"
SPEC = importlib.util.spec_from_file_location("patch_readme", MODULE_PATH)
readme = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(readme)


def patch(name, package, version, *, patch_id=None):
    value = {
        "name": name, "default": False, "description": "Test purpose",
        "compatiblePackages": [{"packageName": package, "name": package, "targets": [
            {"version": version, "versionCodes": {"ARM64_V8A": 42} if version else None,
             "isExperimental": True}
        ]}],
    }
    if patch_id:
        value["id"] = patch_id
    return value


class PatchReadmeTests(unittest.TestCase):
    def test_unrestricted_patch_does_not_hide_other_patch_version(self):
        data = {"version": "1.5.0-beta.1", "patches": [
            patch("A generic patch", "com.example", None),
            patch("Z targeted patch", "com.example", "19.38.0"),
        ]}
        result = readme.render(data, "owner/repo", "beta")
        self.assertIn("Версия не ограничена", result)
        self.assertIn("19.38.0", result)
        self.assertIn("ARM64_V8A: 42", result)
        self.assertIn("experimental", result)
        self.assertIn("2 определений", result)

    def test_same_name_in_different_apps_remains_two_definitions(self):
        data = {"version": "1.5.0-beta.1", "patches": [
            patch("Disable ads", "com.first", "1"),
            patch("Disable ads", "com.second", "2"),
        ]}
        result = readme.render(data, "owner/repo", "beta")
        self.assertEqual(2, result.count("**Disable ads**"))
        self.assertIn("com.first:disable-ads", result)
        self.assertIn("com.second:disable-ads", result)

    def test_overlapping_same_identity_fails_instead_of_silent_dedup(self):
        data = {"version": "1.5.0-beta.1", "patches": [
            patch("Remove ads", "com.example", "1"),
            patch("Remove ads", "com.example", "2"),
        ]}
        with self.assertRaisesRegex(ValueError, "Duplicate patch identity"):
            readme.render(data, "owner/repo", "beta")

    def test_missing_markers_fails_without_modifying_other_text(self):
        with self.assertRaisesRegex(ValueError, "markers"):
            readme.generate({"version": "1", "patches": []}, "project text", "owner/repo", "beta")


if __name__ == "__main__":
    unittest.main()
