import importlib.util
import os
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest
from unittest.mock import patch
import hashlib

import historical_ci

SPEC = importlib.util.spec_from_file_location("finalizer", Path(__file__).with_name("finalize-private-mpp.py"))
finalizer = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(finalizer)

PARALLEL = importlib.util.spec_from_file_location("parallel", Path(__file__).with_name("build-private-parallel.py"))
parallel = importlib.util.module_from_spec(PARALLEL)
PARALLEL.loader.exec_module(parallel)


class HistoryTest(unittest.TestCase):
    def test_scope(self):
        def check(rows, tree=b"", wanted=True):
            def git(*args):
                if args[0] == "diff":
                    return rows
                if args[0] == "ls-tree":
                    return tree
                if args[0] == "show":
                    return (b"version = 2.6.4-dev.20\n" if args[1].startswith("old") else
                            b"version = 2.6.4-dev.21\n")
                raise AssertionError(args)
            with patch.object(historical_ci, "git", git):
                self.assertEqual(historical_ci.equivalent("old", "new"), wanted)
        check(b"A\0porting/revisions/v2.6.4-dev.21/reproduce.py\0M\0gradle.properties\0")
        check(b"A\0porting/revisions/v2.6.4-dev.21/reproduce.py\0", b"existing", False)
        check(b"M\0porting/revisions/v2.6.4-dev.20/reproduce.py\0", wanted=False)
        check(b"M\0.github/workflows/private-build.yml\0", wanted=False)
        check(b"M\0patches/build.gradle.kts\0", wanted=False)
        check(b"M\0AGENTS.md\0M\0porting/quality-audit/diagnostics.md\0")
        check(b"M\0porting/revisions/v2.5.4-dev.1/README.md\0", wanted=False)
        check(b"D\0porting/revisions/v2.6.4-dev.21/reproduce.py\0", wanted=False)

    def test_manual_and_unverified_replay(self):
        with patch.dict(os.environ, {"GITHUB_EVENT_NAME": "workflow_dispatch"}):
            self.assertIsNone(historical_ci.choose("dev-mpp"))
        with patch.dict(os.environ, {"GITHUB_EVENT_NAME": "push", "GITHUB_REF": "refs/heads/dev",
                                    "GITHUB_SHA": "1"*40, "GITHUB_REPOSITORY": "x/y"}):
            with patch.object(historical_ci, "api", side_effect=OSError):
                self.assertIsNone(historical_ci.choose("dev-mpp"))

    def test_parallel_handoff(self):
        with tempfile.TemporaryDirectory() as work:
            root = Path(work)
            data = b"candidate"
            pin = hashlib.sha256(data).hexdigest()
            with self.assertRaises(TimeoutError):
                finalizer.wait_prepared(root, pin, timeout=0)
            candidate = root / "candidate.mpp"
            candidate.write_bytes(data)
            self.assertEqual(finalizer.wait_prepared(root, pin), candidate)
            with self.assertRaises(ValueError):
                finalizer.wait_prepared(root, "0"*64)
        env = os.environ.copy()
        fine = [sys.executable, "-c", "pass"]
        fail = [sys.executable, "-c", "raise SystemExit(3)"]
        parallel.concurrent_build([fine, fine], env)
        with self.assertRaises(RuntimeError):
            parallel.concurrent_build([fail, fine], env)

    def test_history_requires_recent_real_replay(self):
        from datetime import datetime, timedelta, timezone
        now = datetime.now(timezone.utc)
        run = {"id": 123, "run_attempt": 1, "head_sha": "2"*40,
               "head_repository": {"full_name": "x/y"}, "created_at": now.isoformat()}
        def job(name, steps):
            return {"name": name, "conclusion": "success",
                    "steps": [{"name": s, "conclusion": "success"} for s in steps]}
        jobs = [
            job("dev-mpp", ["Require all historical replay lanes or verified previous proof"]),
            job("Select historical MPP replay", [
                "Select historical replay from verified input scope", "Verify performance report parsing"]),
            *[job(name, steps) for name, steps in historical_ci.HISTORICAL_LANES.items()],
        ]
        with patch.dict(os.environ, {"GITHUB_EVENT_NAME": "push", "GITHUB_REF": "refs/heads/dev",
                                    "GITHUB_SHA": "1"*40, "GITHUB_REPOSITORY": "x/y"}):
            def check(wanted, proof=jobs):
                with patch.object(historical_ci, "api", side_effect=[
                    {"workflow_runs": [run]}, {"jobs": proof}]), \
                    patch.object(historical_ci, "equivalent", return_value=True), \
                    patch.object(historical_ci.subprocess, "run"):
                    self.assertEqual(historical_ci.choose("dev-mpp"), wanted)
            check(("2"*40, 123))
            for lane in jobs[2:]:
                check(None, [x for x in jobs if x is not lane])
                lane["conclusion"] = "failure"
                check(None)
                lane["conclusion"] = "success"
                for step in lane["steps"]:
                    step["conclusion"] = "skipped"
                    check(None)
                    step["conclusion"] = "success"
            check(None, jobs + [jobs[-1]])
            check(None, jobs[:2])  # a green aggregate alone is not replay proof
            run["created_at"] = (now - timedelta(days=8)).isoformat()
            check(None)

    def test_aggregate_requires_exact_selector_and_matrix_outcome(self):
        # Execute the real aggregate shell body (not a mock) with failure cases.
        workflow = (Path(__file__).resolve().parents[1] / "workflows/private-build.yml").read_text()
        block = workflow.split("      - name: Require all historical replay lanes or verified previous proof", 1)[1]
        body = block.split("        run: |\n", 1)[1].split("\n  v241-candidate:", 1)[0]
        script = "\n".join(line[10:] for line in body.splitlines() if line.strip())
        for selector, replay, shards, allowed in [
                ("success","true","success",True), ("success","false","skipped",True),
                ("success","true","skipped",False), ("failure","false","skipped",False),
                ("success","true","failure",False), ("success","true","cancelled",False),
                ("success","","skipped",False), ("success","false","success",False)]:
            env = dict(os.environ, SELECTOR=selector, REPLAY=replay, SHARDS=shards)
            result = subprocess.run(["bash","-c",script], env=env, capture_output=True)
            self.assertEqual(result.returncode==0, allowed, (selector,replay,shards,result))

    def test_private_parent(self):
        self.assertEqual(finalizer.parent_file("2.6.4-dev.21"), "verified-2.6.4-dev.20.mpp")
        self.assertEqual(finalizer.parent_file("2.6.4-dev.3"), "official-v263.mpp")
        with self.assertRaises(ValueError):
            finalizer.parent_file("2.6.4-dev.2")
        with tempfile.TemporaryDirectory() as work:
            root = Path(work)
            source, cache = root / "source", root / "cache"
            source.mkdir()
            filename = finalizer.parent_file("2.6.4-dev.21")
            revision = root / "porting/revisions/v2.6.4-dev.20"
            revision.mkdir(parents=True)
            data = b"test-only candidate"
            (revision / "candidate.sha256").write_text(hashlib.sha256(data).hexdigest())
            with patch.object(finalizer, "ROOT", root):
                self.assertFalse(finalizer.import_verified_parent(cache, "2.6.4-dev.21", source))
                (source / filename).write_bytes(data)
                self.assertTrue(finalizer.import_verified_parent(cache, "2.6.4-dev.21", source))
                self.assertEqual((cache / filename).read_bytes(), data)
                (source / filename).write_bytes(b"tampered")
                with self.assertRaises(ValueError):
                    finalizer.import_verified_parent(cache, "2.6.4-dev.21", source)
                self.assertEqual((cache / filename).read_bytes(), data)


if __name__ == "__main__":
    unittest.main()
