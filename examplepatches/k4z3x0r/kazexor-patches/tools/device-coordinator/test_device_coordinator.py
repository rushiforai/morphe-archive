#!/usr/bin/env python3
"""Unit and concurrency tests for the Shared-Device FIFO Coordinator & ADB Broker."""

import json
import os
import secrets
import subprocess
import sys
import tempfile
import threading
import unittest
from pathlib import Path

SCRIPT = Path(__file__).resolve().parent / "device_coordinator.py"


class DeviceCoordinatorTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.env = dict(os.environ)
        self.env["KAZEXOR_DEVICE_COORD_DIR"] = self.tmp.name
        self.env.pop("KAZEXOR_QUEUE_SECRET", None)
        self.env.pop("KAZEXOR_LEASE_TOKEN", None)
        self.job_secrets = {}
        self.leases = {}
        self.serial = "TEST_SERIAL_49D8C506"

    def tearDown(self):
        self.tmp.cleanup()

    def run_cli(self, *args):
        env = dict(self.env)
        if args[0] == "enqueue":
            env["KAZEXOR_QUEUE_SECRET"] = secrets.token_hex(32)
        elif args[0] == "acquire":
            env["KAZEXOR_LEASE_TOKEN"] = secrets.token_hex(32)
        args = list(args)
        for option, name in [("--queue-secret", "KAZEXOR_QUEUE_SECRET"), ("--token", "KAZEXOR_LEASE_TOKEN")]:
            if option in args:
                pos = args.index(option)
                env[name] = args[pos + 1]
                del args[pos:pos + 2]
        proc = subprocess.run(
            [sys.executable, str(SCRIPT), *args],
            env=env,
            capture_output=True,
            text=True,
            check=False,
        )
        for name in ("KAZEXOR_QUEUE_SECRET", "KAZEXOR_LEASE_TOKEN"):
            if name in env and len(env[name]) == 64:
                self.assertFalse(env[name] in proc.stdout or env[name] in proc.stderr, "Secret in CLI output")
        if proc.returncode == 0 and args[0] in ("enqueue", "acquire"):
            data = json.loads(proc.stdout)
            self.assertNotIn("queue_secret", data)
            self.assertNotIn("token", data)
            if args[0] == "enqueue" and not data["duplicate"]:
                self.job_secrets[data["job_id"]] = env["KAZEXOR_QUEUE_SECRET"]
            if args[0] == "acquire":
                self.leases[data["job_id"]] = env["KAZEXOR_LEASE_TOKEN"]
        return proc.returncode, proc.stdout.strip(), proc.stderr.strip()

    def test_missing_secret_never_creates_a_job(self):
        result = subprocess.run([sys.executable, str(SCRIPT), "enqueue", "--serial", self.serial,
            "--project", "test", "--package", "example.test", "--sha256", "sample", "--owner", "test"],
            env=self.env, capture_output=True, text=True)
        self.assertEqual(result.returncode, 3)
        self.assertFalse(json.loads(result.stdout)["ok"])
        self.assertFalse(list(Path(self.tmp.name).glob("device_*.json")))

    def test_fifo_ordering_duplicate_prevention_stale_token_and_release(self):
        # 1. Enqueue Job 1 and duplicate Job 1
        rc, out, _ = self.run_cli(
            "enqueue", "--serial", self.serial, "--project", "chatgpt",
            "--package", "com.openai.chatgpt", "--sha256", "aaa111", "--owner", "agent-a",
            "--pid", str(os.getpid()),
        )
        self.assertEqual(rc, 0)
        j1 = json.loads(out)
        self.assertFalse(j1["duplicate"])
        self.assertEqual(j1["position"], 0)

        rc, out, _ = self.run_cli(
            "enqueue", "--serial", self.serial, "--project", "chatgpt",
            "--package", "com.openai.chatgpt", "--sha256", "aaa111", "--owner", "agent-a",
            "--pid", str(os.getpid()),
        )
        self.assertEqual(rc, 0)
        dup = json.loads(out)
        self.assertTrue(dup["duplicate"])
        self.assertEqual(dup["job_id"], j1["job_id"])

        # 2. Enqueue Job 2 (different app)
        rc, out, _ = self.run_cli(
            "enqueue", "--serial", self.serial, "--project", "locket",
            "--package", "com.locket.Locket", "--sha256", "bbb222", "--owner", "agent-b",
            "--pid", str(os.getpid()),
        )
        self.assertEqual(rc, 0)
        j2 = json.loads(out)
        self.assertEqual(j2["position"], 1)

        # 3. Job 2 MUST NOT jump ahead of Job 1 in FIFO queue, and wrong queue_secret MUST fail!
        rc, _, _ = self.run_cli("acquire", "--serial", self.serial, "--job-id", j1["job_id"], "--queue-secret", "wrong-secret")
        self.assertEqual(rc, 3)
        rc, out, _ = self.run_cli("acquire", "--serial", self.serial, "--job-id", j2["job_id"], "--queue-secret", self.job_secrets[j2["job_id"]])
        self.assertEqual(rc, 1)
        self.assertFalse(json.loads(out)["acquired"])

        # 4. Job 1 acquires cleanly and raw bearer token MUST NOT appear in state JSON on disk
        rc, out, _ = self.run_cli(
            "acquire", "--serial", self.serial, "--job-id", j1["job_id"],
            "--queue-secret", self.job_secrets[j1["job_id"]], "--pid", str(os.getpid()),
        )
        self.assertEqual(rc, 0)
        acq1 = json.loads(out)
        self.assertTrue(acq1["acquired"])
        tok1 = self.leases[acq1["job_id"]]
        state_files = list(Path(self.tmp.name).glob("device_*.json"))
        self.assertEqual(len(state_files), 1)
        self.assertNotIn(tok1, state_files[0].read_text(encoding="utf-8"))

        # 5. Live Job 1 cannot be stolen by recover or Job 2
        rc, out, _ = self.run_cli("recover", "--serial", self.serial)
        self.assertEqual(rc, 0)
        self.assertFalse(json.loads(out)["recovered"])
        rc, _, _ = self.run_cli("acquire", "--serial", self.serial, "--job-id", j2["job_id"], "--queue-secret", self.job_secrets[j2["job_id"]])
        self.assertEqual(rc, 1)

        # 6. Heartbeat succeeds with valid token, fails with wrong token
        rc, _, _ = self.run_cli("heartbeat", "--serial", self.serial, "--token", tok1)
        self.assertEqual(rc, 0)
        rc, _, _ = self.run_cli("heartbeat", "--serial", self.serial, "--token", "bad-token")
        self.assertEqual(rc, 3)

        # 7. Release Job 1 -> stale tok1 is immediately rejected by heartbeat & adb broker
        rc, out, _ = self.run_cli("release", "--serial", self.serial, "--token", tok1, "--status", "COMPLETED")
        self.assertEqual(rc, 0)
        self.assertTrue(json.loads(out)["released"])

        rc, _, _ = self.run_cli("heartbeat", "--serial", self.serial, "--token", tok1)
        self.assertEqual(rc, 3)
        rc, _, err = self.run_cli("adb", "--serial", self.serial, "--token", tok1, "--", "get-state")
        self.assertEqual(rc, 3)
        self.assertIn("Stale or invalid", err)

        # 8. Job 2 can now acquire and rejects forbidden kill-server/reboot/forward commands
        rc, out, _ = self.run_cli(
            "acquire", "--serial", self.serial, "--job-id", j2["job_id"],
            "--queue-secret", self.job_secrets[j2["job_id"]], "--pid", str(os.getpid()),
        )
        self.assertEqual(rc, 0)
        tok2 = self.leases[j2["job_id"]]
        for forbidden in (["kill-server"], ["reboot"], ["sideload", "x.zip"], ["forward", "tcp:1", "tcp:2"]):
            rc, _, err = self.run_cli("adb", "--serial", self.serial, "--token", tok2, "--", *forbidden)
            self.assertEqual(rc, 4)
            self.assertIn("forbidden", err.lower())

        rc, _, _ = self.run_cli("release", "--serial", self.serial, "--token", tok2, "--status", "COMPLETED")
        self.assertEqual(rc, 0)

    def test_dead_owner_crash_recovery_and_simultaneous_contenders(self):
        # Enqueue live job, acquire and simulate crash by recording dead PID (9999999) on the active lease
        rc, out, _ = self.run_cli(
            "enqueue", "--serial", self.serial, "--project", "crashed",
            "--package", "com.dead.app", "--sha256", "dead00", "--owner", "dead-agent",
            "--pid", str(os.getpid()),
        )
        self.assertEqual(rc, 0)
        j_dead = json.loads(out)
        rc, _, _ = self.run_cli(
            "acquire", "--serial", self.serial, "--job-id", j_dead["job_id"],
            "--queue-secret", self.job_secrets[j_dead["job_id"]], "--pid", "9999999",
        )
        self.assertEqual(rc, 0)

        # Enqueue 4 simultaneous contenders; only queue head should win after dead owner auto-recovers
        jobs = []
        for i in range(4):
            rc, out, _ = self.run_cli(
                "enqueue", "--serial", self.serial, "--project", f"p{i}",
                "--package", f"com.app.p{i}", "--sha256", f"hash{i}", "--owner", f"a{i}",
                "--pid", str(os.getpid()),
            )
            self.assertEqual(rc, 0)
            jobs.append(json.loads(out))

        results = {}
        threads = []

        def contender(job):
            rc_c, out_c, _ = self.run_cli(
                "acquire", "--serial", self.serial, "--job-id", job["job_id"],
                "--queue-secret", self.job_secrets[job["job_id"]], "--pid", str(os.getpid()),
            )
            results[job["job_id"]] = (rc_c, json.loads(out_c))

        for job in jobs:
            t = threading.Thread(target=contender, args=(job,))
            threads.append(t)
            t.start()
        for t in threads:
            t.join()

        winners = [jid for jid, (rc_c, _) in results.items() if rc_c == 0]
        self.assertEqual(winners, [jobs[0]["job_id"]], "Exactly the FIFO head must win after dead-owner recovery")
        tok = self.leases[jobs[0]["job_id"]]
        rc, _, _ = self.run_cli("release", "--serial", self.serial, "--token", tok, "--status", "COMPLETED")
        self.assertEqual(rc, 0)

    def test_dead_queued_head_and_non_head_recovery_cancel_and_corrupt_state_fail_closed(self):
        # 1. Dead queued head AND dead non-head entry MUST auto-prune so live jobs never deadlock or hit stale duplicates!
        rc, _, _ = self.run_cli(
            "enqueue", "--serial", self.serial, "--project", "dead-q",
            "--package", "com.dead.q", "--sha256", "deadq1", "--owner", "crashed-q",
            "--pid", "9999998",
        )
        self.assertEqual(rc, 0)
        rc, out, _ = self.run_cli(
            "enqueue", "--serial", self.serial, "--project", "live-q",
            "--package", "com.live.q", "--sha256", "liveq1", "--owner", "live-agent",
            "--pid", str(os.getpid()),
        )
        self.assertEqual(rc, 0)
        live_job = json.loads(out)
        # Dead non-head entry behind live_job
        rc, _, _ = self.run_cli(
            "enqueue", "--serial", self.serial, "--project", "dead-tail",
            "--package", "com.dead.tail", "--sha256", "deadtail1", "--owner", "crashed-tail",
            "--pid", "9999997",
        )
        self.assertEqual(rc, 0)
        # Re-enqueuing same package+sha256 as dead-tail MUST NOT match dead-tail as duplicate!
        rc, out, _ = self.run_cli(
            "enqueue", "--serial", self.serial, "--project", "live-tail",
            "--package", "com.dead.tail", "--sha256", "deadtail1", "--owner", "live-tail",
            "--pid", str(os.getpid()),
        )
        self.assertEqual(rc, 0)
        live_tail = json.loads(out)
        self.assertFalse(live_tail["duplicate"])

        rc, out, _ = self.run_cli(
            "acquire", "--serial", self.serial, "--job-id", live_job["job_id"],
            "--queue-secret", self.job_secrets[live_job["job_id"]], "--pid", str(os.getpid()),
        )
        self.assertEqual(rc, 0)
        tok = self.leases[live_job["job_id"]]

        # 2. Leading global flags (-s, -H) and disruptive subcommands MUST be blocked!
        for bad in (["-s", "OTHER", "shell", "id"], ["-H", "localhost", "kill-server"], ["disconnect"], ["tcpip", "5555"], ["root"], ["reboot-bootloader"], ["remount"], ["reverse", "tcp:1", "tcp:2"]):
            rc, _, err = self.run_cli("adb", "--serial", self.serial, "--token", tok, "--", *bad)
            self.assertEqual(rc, 4, f"Expected exit 4 for forbidden adb args {bad}, got {rc} ({err})")
            self.assertIn("forbidden", err.lower())

        # 3. Invalid --adb-path pointing to a non-adb binary MUST be rejected!
        rc, _, err = self.run_cli("adb", "--serial", self.serial, "--token", tok, "--adb-path", sys.executable, "--", "get-state")
        self.assertEqual(rc, 4)
        self.assertIn("Invalid --adb-path", err)

        # 4. KAZEXOR_LEASE_TOKEN env var works for heartbeat and release!
        env_tok = dict(self.env)
        env_tok["KAZEXOR_LEASE_TOKEN"] = tok
        p_hb = subprocess.run([sys.executable, str(SCRIPT), "heartbeat", "--serial", self.serial], env=env_tok, capture_output=True, text=True)
        self.assertEqual(p_hb.returncode, 0)
        p_rel = subprocess.run([sys.executable, str(SCRIPT), "release", "--serial", self.serial, "--status", "COMPLETED"], env=env_tok, capture_output=True, text=True)
        self.assertEqual(p_rel.returncode, 0)

        # 5. Cancel requires valid queue_secret; wrong secret fails with exit 3.
        rc, _, _ = self.run_cli("cancel", "--serial", self.serial, "--job-id", live_tail["job_id"], "--queue-secret", "forged")
        self.assertEqual(rc, 3)
        rc, out, _ = self.run_cli("cancel", "--serial", self.serial, "--job-id", live_tail["job_id"], "--queue-secret", self.job_secrets[live_tail["job_id"]])
        self.assertEqual(rc, 0)
        self.assertTrue(json.loads(out)["canceled"])

        # 6. Corrupted state JSON MUST fail closed (exit 5), never silently wipe state!
        state_files = list(Path(self.tmp.name).glob("device_*.json"))
        state_files[0].write_text("{corrupt-json", encoding="utf-8")
        rc, _, err = self.run_cli("status", "--serial", self.serial)
        self.assertEqual(rc, 5)
        self.assertIn("Failed to read coordinator state", err)

        # 7. Invalid serial rejected (exit 5 from validate_serial or exit 2 from argparse)!
        rc, _, _ = self.run_cli("status", "--serial", "bad/serial!@#")
        self.assertEqual(rc, 5)
        rc, _, _ = self.run_cli("status", "--serial", "-bad-serial")
        self.assertIn(rc, (2, 5))


if __name__ == "__main__":
    unittest.main(verbosity=2)
