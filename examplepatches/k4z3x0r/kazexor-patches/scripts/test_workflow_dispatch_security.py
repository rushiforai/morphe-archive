#!/usr/bin/env python3
"""Static regression checks for manually dispatched build workflows."""

from pathlib import Path
import re
import unittest


ROOT = Path(__file__).resolve().parents[1]
GRADLE_ACTION_SHA = "3f5f9adaf7d9fecd50b5935e54106014257a94e6"


class WorkflowDispatchSecurityTests(unittest.TestCase):
    def test_canary_build_uses_workflow_commit_and_no_persisted_credentials(self):
        workflow = (ROOT / ".github/workflows/canary-rollback.yml").read_text(
            encoding="utf-8"
        )
        checkout = re.search(
            r"- uses: actions/checkout@[^\n]+\n(?P<with_block>(?:[ \t]+[^\n]*\n)*)",
            workflow,
        )
        self.assertIsNotNone(checkout)
        self.assertIn("ref: ${{ github.sha }}", checkout.group("with_block"))
        self.assertIn("persist-credentials: false", checkout.group("with_block"))
        self.assertNotIn("inputs.ref", workflow)
        self.assertIn("git rev-parse HEAD > candidate/source-commit.txt", workflow)

    def test_gradle_action_is_pinned_and_canary_cache_is_disabled(self):
        workflows = sorted((ROOT / ".github/workflows").glob("*.yml"))
        self.assertTrue(workflows, "No GitHub Actions workflows found")
        for path in workflows:
            relative_path = path.relative_to(ROOT).as_posix()
            workflow = path.read_text(encoding="utf-8")
            refs = re.findall(r"uses: gradle/actions/setup-gradle@([^\s]+)", workflow)
            self.assertTrue(
                all(ref == GRADLE_ACTION_SHA for ref in refs),
                f"Unpinned setup-gradle action in {relative_path}: {refs}",
            )

        canary = (ROOT / ".github/workflows/canary-rollback.yml").read_text(
            encoding="utf-8"
        )
        self.assertRegex(
            canary,
            rf"uses: gradle/actions/setup-gradle@{GRADLE_ACTION_SHA}\n"
            r"[ \t]+with:\n[ \t]+cache-disabled: true",
        )


if __name__ == "__main__":
    unittest.main()
