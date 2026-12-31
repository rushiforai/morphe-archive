"""Offline regression tests. Run with python3 -m unittest discover -s .github/scripts."""

import contextlib
import io
import json
import os
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import check_app_updates as tracker


class CompatibilityTest(unittest.TestCase):
    row = {"package": "example.app", "supported": "2.5.2", "latest": "2.5.4"}

    def check_report(self, exit_code=0, **fields):
        report = dict(packageName=self.row["package"], packageVersion=self.row["latest"],
                      success=True, appliedPatches=["Example"], failedPatches=[])
        report.update(fields)

        def download(pkg, target, supported, directory):
            apk = directory / "fixture.apk"
            apk.touch()
            return apk, "fixture"

        def run(cmd, **kwargs):
            Path(cmd[cmd.index("-r") + 1]).write_text(json.dumps(report), encoding="utf-8")
            return subprocess.CompletedProcess(cmd, exit_code)

        with patch.object(tracker, "download_from_apkpure_v3", download), \
                patch.object(subprocess, "run", run), contextlib.redirect_stdout(io.StringIO()):
            return tracker.run_compatibility_test(self.row, "", "cli.jar", "test.mpp")

    def test_exact_version(self):
        self.assertEqual(self.check_report()["status"], "passed")

    def test_mirror_has_intermediate_version(self):
        result = self.check_report(packageVersion="2.5.3")
        self.assertEqual(result["status"], "source_mismatch")
        self.assertEqual(result["version"], "2.5.3")
        self.assertIn(result["status"], tracker.RETRYABLE_RESULTS)

    def test_stale_source(self):
        self.assertEqual(self.check_report(packageVersion="2.5.2")["status"], "outdated_source")

    def test_missing_or_wrong_metadata(self):
        for fields in ({"packageName": "another.app"}, {"packageVersion": ""}, {"packageVersion": None}):
            with self.subTest(fields=fields):
                self.assertEqual(self.check_report(**fields)["status"], "source_mismatch")

    def test_abi_suffix(self):
        self.assertTrue(tracker.same_version("3.0-release-arm64-v8a", "3.0-release"))
        self.assertFalse(tracker.same_version("3.0-release-arm64-v8a", "3.0-release-x86"))

    def test_unsuccessful_run(self):
        for fields in ({"exit_code": 1}, {"appliedPatches": []}, {"success": False},
                       {"failedPatches": [{"name": "Example", "error": "failed"}]}):
            with self.subTest(fields=fields):
                result = self.check_report(**fields)
                self.assertEqual(result["status"], "failed")
                self.assertTrue(result["failed_patches"])


class WorkflowTest(unittest.TestCase):
    def test_reuse_scan_and_retry_mismatch(self):
        app = {"name": "Example", "package": "example.app", "latest_supported": "2.5.2"}
        result = {"status": "source_mismatch", "version": "2.5.3", "error": "wrong APK"}
        env = {"GITHUB_TOKEN": "fixture", "GITHUB_REPOSITORY": "owner/repo"}
        with tempfile.TemporaryDirectory() as folder, contextlib.ExitStack() as stack:
            scan = Path(folder) / "scan.json"
            output = Path(folder) / "actions-output"
            stack.enter_context(patch.dict(os.environ, env, GITHUB_OUTPUT=str(output)))
            stack.enter_context(contextlib.redirect_stdout(io.StringIO()))
            stack.enter_context(patch.object(tracker, "parse_supported_apps", return_value=[app]))
            stack.enter_context(patch.object(tracker, "ensure_label"))
            issue = stack.enter_context(patch.object(tracker, "find_tracker_issue", return_value=None))
            api = stack.enter_context(patch.object(tracker, "gh_api", return_value={"number": 1}))
            pr = stack.enter_context(patch.object(tracker, "create_or_update_pr"))
            lookup = stack.enter_context(patch.object(tracker, "fetch_best_version",
                                                      return_value=("2.5.4", "fixture", None)))
            stack.enter_context(patch.object(tracker, "run_compatibility_test", return_value=result))

            def run(*args):
                with patch.object(sys, "argv", ["tracker", "--scan-file", str(scan), *args]):
                    self.assertEqual(tracker.main(), 0)

            run("--check-only")
            run("--test-updates", "--mpp", "test.mpp", "--morphe-jar", "cli.jar")
            lookup.assert_called_once()
            pr.assert_not_called()
            body = api.call_args_list[0].kwargs["payload"]["body"]
            state = tracker.parse_state(body)["example.app"]
            self.assertEqual(state, {"reported": "2.5.4", "result": "source_mismatch"})
            issue.return_value = {"number": 1, "body": body}
            output.unlink()
            run("--check-only")
            self.assertIn("needs_test=true", output.read_text(encoding="utf-8"))

    def test_failed_lookup_is_not_up_to_date(self):
        row = {"name": "Example", "package": "example.app", "latest": None, "supported": "1.0"}
        body = tracker.build_issue_body([row], {}, "now")
        self.assertNotIn("All tracked apps are up to date", body)
        self.assertIn("Version checks unavailable: 1", body)

    def test_two_updates_share_one_open_pr(self):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            work = root / "checkout"
            work.mkdir()

            def git(*args):
                return subprocess.run(["git", *args], cwd=work, check=True,
                                      capture_output=True, text=True).stdout.strip()

            git("init", "-b", "main")
            git("init", "--bare", str(root / "remote.git"))
            git("remote", "add", "origin", str(root / "remote.git"))
            git("config", "user.name", "Fixture")
            git("config", "user.email", "test@example.org")
            constants = tracker.CONSTANTS_FILES[0]
            (work / constants).parent.mkdir(parents=True)
            (work / constants).write_text("".join(
                f'val COMPATIBILITY_{name} = Compatibility(\n    name = "{name}",\n'
                f'    packageName = "app.{name}",\n    targets = listOf(\n'
                '        AppTarget(version = "1.0"),\n    ),\n)\n'
                for name in ("A", "B")
            ), encoding="utf-8")
            git("add", str(constants))
            git("commit", "-m", "Initial versions")
            apps = tracker.parse_supported_apps(work)
            pr = {"number": 1, "html_url": "fixture", "body": ""}

            def github(repo, path, token, method="GET", payload=None):
                if method == "GET":
                    return [pr] if pr["body"] else []
                pr["body"] = payload["body"]
                return pr

            with patch.object(tracker, "gh_api", github):
                for app, version in zip(apps, ["1.1", "1.2"], strict=True):
                    item = dict(app, supported="1.0", test_version=version, applied=1)
                    tracker.create_or_update_pr("example/repo", "test", work, "main", [item])
                    self.assertEqual(git("branch", "--show-current"), "main")
                    # An unrelated commit on main forces a real merge on the next run.
                    git("commit", "--allow-empty", "-m", "Unrelated change")
            updated = git("show", f"refs/remotes/origin/{tracker.PR_BRANCH}:{constants}")
            for version in ("1.1", "1.2"):
                self.assertIn(f'version = "{version}"', updated)
                self.assertIn(f"`{version}`", pr["body"])

    def test_discover_constants_files_finds_new_app(self):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            shared = root / "patches/src/main/kotlin/app/aqua/patches/shared/Constants.kt"
            new_app = root / "patches/src/main/kotlin/app/aqua/patches/newapp/Constants.kt"
            shared.parent.mkdir(parents=True)
            new_app.parent.mkdir(parents=True)
            shared.write_text(
                'val COMPATIBILITY_A = Compatibility(\n    name = "A",\n'
                '    packageName = "app.a",\n    targets = listOf(AppTarget(version = "1.0")),\n)\n',
                encoding="utf-8",
            )
            new_app.write_text(
                'internal object Constants {\n    const val PKG = "app.new"\n'
                '    val COMPATIBILITY_NEW = Compatibility(\n        name = "New App",\n'
                '        packageName = PKG,\n        targets = listOf(AppTarget(version = "2.0")),\n    )\n}\n',
                encoding="utf-8",
            )
            apps = tracker.parse_supported_apps(root)
            self.assertEqual([a["package"] for a in apps], ["app.a", "app.new"])
            self.assertEqual(apps[1]["constants_file"], "patches/src/main/kotlin/app/aqua/patches/newapp/Constants.kt")

    def test_prune_resolved_issue_comments(self):
        comments = [
            {
                "id": 1,
                "user": {"login": "github-actions[bot]"},
                "body": "🆕 **New app version(s) detected:**\n\n- **AppA** (`app.a`): `1.0` → **`1.2`** (apkmirror)",
            },
            {
                "id": 2,
                "user": {"login": "github-actions[bot]"},
                "body": "🤖 **Automated compatibility test report:**\n\n- ❌ **AppB** `2.0` → **`2.1`**: 1 patch(es) failed",
            },
            {
                "id": 3,
                "user": {"login": "human-user"},
                "body": "🆕 **New app version(s) detected:**\n\n- **AppA** (`app.a`): `1.0` → **`1.2`** (manual note)",
            },
            {
                "id": 4,
                "user": {"login": "github-actions[bot]"},
                "body": "🤖 **Automated compatibility test report:**\n\n- ⏳ **AppB** `2.0` → **`2.2`**: still waiting",
            },
        ]
        deleted_ids = []

        def fake_api(repo, path, token, method="GET", payload=None):
            if method == "GET":
                return comments
            if method == "DELETE":
                deleted_ids.append(int(path.rsplit("/", 1)[-1]))
                return {}
            raise AssertionError(f"Unexpected call: {method} {path}")

        rows = [
            {"name": "AppA", "package": "app.a", "supported": "1.2", "latest": "1.2"},
            {"name": "AppB", "package": "app.b", "supported": "2.0", "latest": "2.2"},
        ]
        with patch.object(tracker, "gh_api", fake_api):
            pruned = tracker.prune_resolved_issue_comments("owner/repo", "tok", 1, rows)

        self.assertEqual(pruned, 2)
        self.assertEqual(deleted_ids, [1, 2])

    def test_revision_suffix_detection(self):
        self.assertEqual(tracker.VERSION_TOKEN_RE.search("Zalo 26.12.02.r1 by Zalo Group").group(1), "26.12.02.r1")
        self.assertEqual(tracker.revision_number("26.12.02.r1"), 1)
        self.assertEqual(tracker.revision_number("26.12.02.r10-arm64-v8a"), 10)
        self.assertEqual(tracker.revision_number("26.12.02"), 0)
        self.assertTrue(tracker.is_newer("26.12.02.r1", "26.12.02"))
        self.assertTrue(tracker.is_newer("26.12.02.r2", "26.12.02.r1"))
        self.assertTrue(tracker.is_newer("26.12.02.r10", "26.12.02.r2"))
        self.assertFalse(tracker.is_newer("26.12.02.r1", "26.12.02.r1"))
        self.assertFalse(tracker.is_newer("26.12.02", "26.12.02.r1"))
        self.assertTrue(tracker.is_newer("26.12.03", "26.12.02.r1"))
        rss = (
            b"<rss><channel>"
            b"<item><title>Zalo 26.12.02 by Zalo Group</title><link>https://example.com/1</link></item>"
            b"<item><title>Zalo 26.12.02.r1 by Zalo Group</title><link>https://example.com/2</link></item>"
            b"</channel></rss>"
        )
        with patch.object(tracker, "http_get", return_value=rss):
            ver, link = tracker.fetch_from_apkmirror_rss("com.zing.zalo")
        self.assertEqual(ver, "26.12.02.r1")
        self.assertEqual(link, "https://example.com/2")

    def test_archive_supports_arm64(self):
        import zipfile
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            armv7 = root / "v7.xapk"
            with zipfile.ZipFile(armv7, "w") as zf:
                zf.writestr("com.zing.zalo.apk", b"x")
                zf.writestr("config.armeabi_v7a.apk", b"x")
            arm64 = root / "v8.xapk"
            with zipfile.ZipFile(arm64, "w") as zf:
                zf.writestr("com.zing.zalo.apk", b"x")
                zf.writestr("config.arm64_v8a.apk", b"x")
            universal = root / "univ.apk"
            with zipfile.ZipFile(universal, "w") as zf:
                zf.writestr("classes.dex", b"x")
            self.assertFalse(tracker._archive_supports_arm64(armv7))
            self.assertTrue(tracker._archive_supports_arm64(arm64))
            self.assertTrue(tracker._archive_supports_arm64(universal))


if __name__ == "__main__":
    unittest.main()
