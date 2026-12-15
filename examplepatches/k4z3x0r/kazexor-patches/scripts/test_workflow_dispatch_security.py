#!/usr/bin/env python3
"""Static regression checks for manually dispatched build workflows."""

import json
from pathlib import Path
import re
import unittest


ROOT = Path(__file__).resolve().parents[1]
GRADLE_ACTION_SHA = "e8fca55a592a1b6a1217db26eec54c8faaf5aceb"


class WorkflowDispatchSecurityTests(unittest.TestCase):
    def test_release_checks_the_tested_sha_under_a_shared_queue(self):
        release = (ROOT / ".github/workflows/release.yml").read_text(encoding="utf-8")
        queue = release.split("concurrency:", 1)[1].split("permissions:", 1)[0]
        self.assertIn("group: release-main-and-dev", queue)
        self.assertIn("queue: max", queue)
        self.assertNotIn("github.ref", queue)
        gate = release.index('git ls-remote --exit-code --refs origin "$GITHUB_REF"')
        publish = release.index("run: npm run release")
        self.assertLess(gate, publish)
        self.assertIn('"$remote" == "$GITHUB_SHA"', release[gate:publish])
        self.assertIn("if: steps.head.outputs.current == 'true'", release[gate:publish])
        self.assertIn("steps.release.outputs.superseded != 'true'", release[publish:])
        self.assertIn("!cancelled() && steps.release.outputs.new_release_published == 'true'", release[publish:])

    def test_release_head_is_rechecked_before_the_git_plugin(self):
        plugins = json.loads((ROOT / ".releaserc").read_text(encoding="utf-8"))["plugins"]
        names = [p[0] if isinstance(p, list) else p for p in plugins]
        self.assertEqual(names[names.index("./scripts/release-bundle.mjs") + 1], "@semantic-release/git")
        bundle = (ROOT / "scripts/release-bundle.mjs").read_text(encoding="utf-8")
        prepare = bundle.split("export function prepare(", 1)[1].split("export function publish(", 1)[0]
        self.assertLess(prepare.index("Missing or empty release bundle"), prepare.index("verifyReleaseHead("))

    def test_release_tooling_uses_the_locked_node_and_audit_gate(self):
        for name in ("ci", "release", "upstream-version-watch"):
            workflow = (ROOT / f".github/workflows/{name}.yml").read_text(encoding="utf-8")
            self.assertIn("node-version-file: '.nvmrc'", workflow)
            self.assertNotIn("node-version:", workflow)
            self.assertIn("npm ci --ignore-scripts --include=dev", workflow)
            if name in ("ci", "release"):
                self.assertIn("python3 scripts/bytecode_safety_gate.py --strict", workflow)
                self.assertIn("python3 scripts/npm_security_gate.py", workflow)
                self.assertIn("npm test", workflow)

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
