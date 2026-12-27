"""Offline end-to-end checks. Use disposable local remotes and dummy credentials."""
import json
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

BIN = Path(__file__).resolve().parents[1] / "bin"


class BackupTest(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.tmp = Path(folder.name)
        self.root = self.tmp / "my sandbox"
        self.checkout = self.root / ".harness/vogelkop"
        self.remote = self.tmp / "remote.git"
        self.env = dict(PATH=os.environ["PATH"], HOME=str(self.tmp), GIT_CONFIG_NOSYSTEM="1",
                        VOGELKOP_SANDBOX=str(self.root), VOGELKOP_REPO=str(self.remote))
        self.cmd("git", "init", "-qb", "main", self.tmp / "base")
        seed = self.tmp / "base"
        (seed / "README").write_text("test")
        self.cmd("git", "-C", seed, "add", ".")
        self.cmd("git", "-C", seed, "-c", "user.email=test@example.invalid",
                 "-c", "user.name=Test", "commit", "-qm", "base")
        self.cmd("git", "clone", "--bare", seed, self.remote)
        self.cmd("bash", BIN / "install.sh")
        (self.root / "example.txt").write_text("original")

    def cmd(self, *args, status=0, data="", **env):
        r = subprocess.run(args, cwd=self.tmp, env={**self.env, **env}, input=data,
                           text=True, capture_output=True)
        self.assertEqual(r.returncode, status, r.stdout + r.stderr)
        return r.stdout + r.stderr

    def backup(self, **opts):
        return self.cmd("bash", BIN / "backup.sh", **opts)

    def head(self):
        return self.cmd("git", "-C", self.remote, "rev-parse", "main").strip()

    def test_existing_git_no_pat_and_restore(self):
        for path in ["upload/private.txt", "private/test.txt", ".env.dev", "signing.pem",
                     "app.apk", "x/.vault/github.token", "x/test-recovery.txt"]:
            p = self.root / path
            p.parent.mkdir(parents=True, exist_ok=True)
            p.write_text("excluded")
        (self.root / "link").symlink_to(self.root / "signing.pem")
        old = self.head()
        self.backup(VOGELKOP_DRY_RUN="1")
        self.assertEqual(old, self.head())
        self.assertIn("Verified origin/main", self.backup())
        self.assertNotEqual(old, self.head())
        self.assertFalse((self.root / ".vault").exists())
        self.assertIn("Nothing to back up", self.backup())
        self.assertEqual(self.cmd("git", "-C", self.remote, "ls-tree", "-r", "--name-only",
                                  "main:harness/backup/sandbox").strip(), "example.txt")
        manifest = self.cmd("git", "-C", self.remote, "show", "main:harness/state/MANIFEST.txt")
        self.assertEqual(manifest.split(), ["8", "./example.txt"])
        (self.root / "example.txt").unlink()
        self.assertIn("Sandbox empty", self.backup(status=1))
        self.cmd("bash", BIN / "restore.sh")
        self.assertEqual((self.root / "example.txt").read_text(), "original")

    def test_connector_requires_remote_confirmation(self):
        old = self.head()
        self.backup(VOGELKOP_TRANSPORT="connector", status=4)
        plan = json.loads((self.root / ".harness/connector-plan.json").read_text())
        self.assertEqual(old, self.head())
        record = dict(sha="a"*40, parents=[dict(sha=old)], commit=dict(tree=dict(sha=plan["tree"])))
        self.cmd("bash", BIN / "backup.sh", "--verify-connector", data=json.dumps(record))
        record["commit"]["tree"]["sha"] = "0"*40
        self.cmd("bash", BIN / "backup.sh", "--verify-connector", data=json.dumps(record), status=1)

    def test_secret_guard(self):
        old = self.head()
        dummy = "dummy-credential-do-not-print"
        (self.root / "example.txt").write_text(dummy)
        for env in ("GH_TOKEN", "GITHUB_TOKEN"):
            self.assertNotIn(dummy, self.backup(status=2, **{env: dummy}))
        vault = self.root / ".vault"
        vault.mkdir()
        (vault / "github.token").write_text(dummy)
        self.assertNotIn(dummy, self.backup(status=2))
        self.assertEqual(old, self.head())

    def test_github_helper_scope(self):
        # Exercise Git's helper selection without contacting a server.
        script = 'SANDBOX="$VOGELKOP_SANDBOX"; source "$1"; hgit credential fill'
        args = ("bash", "-c", script, "test", BIN / "git-auth.sh")
        dummy = "local-fixture"
        fake = self.tmp / "gh"
        fake.write_text('#!/bin/sh\nexit 1\n')
        fake.chmod(0o700)
        self.env["PATH"] = str(self.tmp) + os.pathsep + self.env["PATH"]
        url = "url=https://github.com/maniesh-NR/Vogelkop-MorphePatches.git\n\n"
        for env in ("GH_TOKEN", "GITHUB_TOKEN"):
            self.assertIn("password=" + dummy, self.cmd(*args, data=url, **{env: dummy}))
        self.assertNotIn(dummy, self.cmd(*args, data=url.replace("github.com", "example.invalid"),
                                         GH_TOKEN=dummy, status=128))
        token = self.tmp / "legacy token"
        token.write_text(dummy)
        self.assertIn("password=" + dummy, self.cmd(*args, data=url, VOGELKOP_TOKEN=str(token)))
        self.assertFalse((self.root / ".vault").exists())

    def test_existing_cli_auth_without_token_files(self):
        fake = self.tmp / "gh"
        fake.write_text('#!/bin/sh\n[ "$*" = "auth git-credential get" ] || exit 1\n'
                        'echo username=fixture\necho password=cli-fixture\n')
        fake.chmod(0o700)
        self.env["PATH"] = str(self.tmp) + os.pathsep + self.env["PATH"]
        script = 'SANDBOX="$VOGELKOP_SANDBOX"; source "$1"; hgit credential fill'
        for suffix in ("", ".git"):
            url = "url=https://github.com/maniesh-NR/Vogelkop-MorphePatches" + suffix + "\n\n"
            output = self.cmd("bash", "-c", script, "test", BIN / "git-auth.sh", data=url)
            self.assertIn("password=cli-fixture", output)
        self.assertFalse((self.root / ".vault").exists())

    def test_pending_commit_secret_is_still_blocked_after_deletion(self):
        old = self.head()
        dummy = "sensitive-test-value"
        path = self.checkout / "file"
        path.write_text(dummy)
        self.cmd("git", "-C", self.checkout, "add", "file")
        self.cmd("git", "-C", self.checkout, "-c", "user.name=Test", "-c", "user.email=a@example.invalid",
                 "commit", "-m", "local")
        path.unlink()
        self.assertNotIn(dummy, self.backup(GH_TOKEN=dummy, status=2))
        self.assertEqual(old, self.head())

    def test_retry_pending_commit_and_divergence(self):
        reject = self.remote / "hooks/pre-receive"
        reject.write_text("#!/bin/sh\nexit 1\n")
        reject.chmod(0o700)
        old = self.head()
        self.backup(status=1)
        self.assertEqual(old, self.head())
        reject.unlink()
        self.assertIn("Verified origin/main", self.backup())
        other = self.tmp / "other"
        self.cmd("git", "clone", self.remote, other)
        (other / "README").write_text("concurrent")
        self.cmd("git", "-C", other, "-c", "user.name=Test", "-c", "user.email=a@example.invalid",
                 "commit", "-am", "concurrent")
        self.cmd("git", "-C", other, "push")
        (self.root / "example.txt").write_text("changed")
        self.assertIn("Verified origin/main", self.backup())
        self.assertEqual(self.cmd("git", "-C", self.remote, "show", "main:README"), "concurrent")


if __name__ == "__main__":
    unittest.main()
