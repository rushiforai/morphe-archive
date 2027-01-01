"""Exercise repair selection, untrusted delta policy and publishing boundaries."""
import json
import os
from pathlib import Path
import subprocess
import tempfile
import unittest
from unittest.mock import patch

import repair

SOURCE = "extensions/vsco/src/main/java/com/rov3r/extension/vsco/Example.java"
OTHER = "patches/src/main/kotlin/Fingerprints.kt"
SHA = "a" * 40


class SelectionTests(unittest.TestCase):
    def test_select_only_supported_confirmed_failure(self):
        records = [
            {"version": "509", "supported": False, "status": "patch-failed"},
            {"version": "508", "supported": True, "status": "blocked"},
            {"version": "489.1", "supported": True, "status": "launch-failed"},
            {"version": "489.2", "supported": True, "status": "install-failed"},
        ]
        self.assertEqual(repair.select(json.dumps(records)), records[2:])
        self.assertEqual(repair.select(json.dumps(records[:2])), [])
        with self.assertRaises(ValueError):
            repair.select('[{"version":"508;evil","supported":true,"status":"launch-failed"}]')

    def test_branch_name_rejects_invalid_inputs(self):
        self.assertEqual(repair.metadata("508", "launch-failed", SHA),
                         "codex/patch-health/vsco-508-launch-failed-aaaaaaaaaaaa")
        for version, status, sha in [("508/evil", "launch-failed", SHA),
                                     ("508", "blocked", SHA), ("508", "launch-failed", "main")]:
            with self.assertRaises(ValueError):
                repair.metadata(version, status, sha)

    @patch("repair.pages")
    @patch("repair.api")
    def test_stale_dev_skips_before_querying_prs(self, api, pages):
        api.return_value = {"object": {"sha": "b" * 40}}
        self.assertFalse(repair.eligible("branch", SHA))
        pages.assert_not_called()

    @patch("repair.pages")
    @patch("repair.api")
    def test_existing_open_or_closed_proposal_skips(self, api, pages):
        branch = repair.metadata("508", "launch-failed", SHA)
        api.return_value = {"object": {"sha": SHA}}
        pages.return_value = [{"head": {"ref": branch, "repo": {"full_name": repair.REPO}}}]
        self.assertFalse(repair.eligible(branch, SHA))
        pages.side_effect = [[], [{"number": 1}]]
        self.assertFalse(repair.eligible(branch, SHA))

    @patch("repair.pages", return_value=[])
    @patch("repair.api")
    def test_orphan_branch_skips_and_fresh_proposal_allowed(self, api, pages):
        branch = repair.metadata("508", "launch-failed", SHA)
        api.side_effect = [{"object": {"sha": SHA}}, [{"ref": "refs/heads/" + branch}]]
        self.assertFalse(repair.eligible(branch, SHA))
        api.side_effect = [{"object": {"sha": SHA}}, []]
        self.assertTrue(repair.eligible(branch, SHA))


class DeltaTests(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.addCleanup(self.temp.cleanup)
        self.root = Path(self.temp.name)
        self.checkout = self.root / "checkout"
        self.checkout.mkdir()
        old_cwd = Path.cwd()
        os.chdir(self.checkout)
        self.addCleanup(os.chdir, old_cwd)
        self.git("init", "-q")
        self.git("config", "user.name", "Test")
        self.git("config", "user.email", "test@example.invalid")
        self.git("config", "core.filemode", "true")
        self.write(SOURCE, "class Example {\n    int value = 0;\n}\n")
        self.write(OTHER, "original\n")
        self.git("add", ".")
        self.git("commit", "-qm", "base")
        self.sha = self.git("rev-parse", "HEAD").decode().strip()
        self.candidate = self.root / "repair-candidate-1.patch"

    def git(self, *args):
        return subprocess.check_output(["git", *args], stderr=subprocess.PIPE)

    def write(self, path, contents):
        Path(path).parent.mkdir(parents=True, exist_ok=True)
        Path(path).write_text(contents)

    def delta(self):
        self.git("add", "-A")
        self.candidate.write_bytes(self.git("diff", "--cached", "--binary", "--no-renames"))
        self.git("reset", "--hard", "HEAD")
        return self.candidate

    def test_existing_java_edit(self):
        self.write(SOURCE, "class Example {\n    int value = 1;\n}\n")
        files = repair.apply_candidate(self.delta(), self.sha)
        self.assertEqual(list(files), [SOURCE])
        self.assertIn("value = 1", files[SOURCE])

    def test_forbidden_file_alongside_valid_change(self):
        self.write(SOURCE, "changed\n")
        self.write(OTHER, "changed\n")
        with self.assertRaises(ValueError):
            repair.apply_candidate(self.delta(), self.sha)

    def test_add_delete_and_mode_change_rejected(self):
        self.write(SOURCE.replace("Example", "New"), "new\n")
        with self.assertRaises(ValueError):
            repair.apply_candidate(self.delta(), self.sha)
        self.git("reset", "--hard", "HEAD")
        Path(SOURCE).unlink()
        with self.assertRaises(ValueError):
            repair.apply_candidate(self.delta(), self.sha)
        self.git("reset", "--hard", "HEAD")
        Path(SOURCE).chmod(0o755)
        with self.assertRaises(ValueError):
            repair.apply_candidate(self.delta(), self.sha)

    def test_symlink_rejected(self):
        Path(SOURCE).unlink()
        Path(SOURCE).symlink_to("/etc/passwd")
        with self.assertRaises(ValueError):
            repair.apply_candidate(self.delta(), self.sha)

    def test_large_line_count_and_binary_rejected(self):
        self.write(SOURCE, "line\n" * 101)
        with self.assertRaises(ValueError):
            repair.apply_candidate(self.delta(), self.sha)
        self.git("reset", "--hard", "HEAD")
        Path(SOURCE).write_bytes(b"\0binary")
        with self.assertRaises(ValueError):
            repair.apply_candidate(self.delta(), self.sha)

    def test_empty_wrong_base_and_dirty_checkout(self):
        self.candidate.write_bytes(b"")
        with self.assertRaises(ValueError):
            repair.apply_candidate(self.candidate, self.sha)
        with self.assertRaises(ValueError):
            repair.apply_candidate(self.candidate, SHA)
        self.write("untracked.txt", "unexpected\n")
        with self.assertRaises(ValueError):
            repair.apply_candidate(self.candidate, self.sha)

    def test_candidate_directory_must_have_one_expected_file(self):
        directory = self.root / "input"
        directory.mkdir()
        file = directory / "repair-candidate-2.patch"
        file.write_text("patch")
        self.assertEqual(repair.candidate_file(directory), file)
        (directory / "extra").touch()
        with self.assertRaises(ValueError):
            repair.candidate_file(directory)

    @patch.dict(os.environ, {"GITHUB_RUN_ID": "123"})
    @patch("repair.eligible", return_value=True)
    @patch("repair.api")
    def test_publish_creates_objects_new_ref_and_draft_pr_only(self, api, eligible):
        api.side_effect = [{"sha": "b" * 40}, {"sha": "c" * 40}, {}, {"number": 42}]
        repair.publish({SOURCE: "new\n"}, "508", "launch-failed", self.sha)
        calls = [c.args for c in api.call_args_list]
        self.assertEqual([path.rsplit("/", 1)[-1] for path, _ in calls],
                         ["trees", "commits", "refs", "pulls"])
        self.assertEqual(calls[1][1]["parents"], [self.sha])
        self.assertTrue(calls[2][1]["ref"].startswith("refs/heads/codex/patch-health/"))
        self.assertEqual(calls[3][1]["base"], "dev")
        self.assertTrue(calls[3][1]["draft"])
        self.assertIn("not run", calls[3][1]["body"])
        self.assertEqual(eligible.call_count, 2)

    @patch.dict(os.environ, {"GITHUB_RUN_ID": "123"})
    @patch("repair.eligible", side_effect=[True, False])
    @patch("repair.api")
    def test_base_moves_before_publish_never_creates_ref(self, api, eligible):
        api.side_effect = [{"sha": "b" * 40}, {"sha": "c" * 40}]
        repair.publish({SOURCE: "new\n"}, "508", "launch-failed", self.sha)
        self.assertEqual(api.call_count, 2)


if __name__ == "__main__":
    unittest.main()
