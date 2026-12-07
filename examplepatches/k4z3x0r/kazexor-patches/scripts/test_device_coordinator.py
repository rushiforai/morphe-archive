#!/usr/bin/env python3
"""Self-tests for Shared Android Device Coordinator (Section 28)."""
from __future__ import annotations

import os
import tempfile
import threading
import unittest
from pathlib import Path

from device_coordinator import DeviceCoordinator


class DeviceCoordinatorTest(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.state_dir = Path(self.tmp.name)
        self.coord = DeviceCoordinator("TEST_SERIAL_49D8", state_dir=self.state_dir, adb_path="nonexistent_adb")

    def tearDown(self) -> None:
        self.tmp.cleanup()

    def test_fifo_ordering_and_handover(self) -> None:
        j1 = self.coord.enqueue("zalo", "com.zing.zalo.clone", "sha1", "agent-zalo", pid=os.getpid())
        j2 = self.coord.enqueue("locket", "com.locket.Locket", "sha2", "agent-locket", pid=os.getpid())
        self.assertEqual(j1["position"], 1)
        self.assertEqual(j2["position"], 2)

        # Job 2 MUST NOT jump ahead of Job 1.
        r2_early = self.coord.acquire(j2["job"]["job_id"], "agent-locket", pid=os.getpid())
        self.assertFalse(r2_early["acquired"])
        self.assertIn("not at FIFO head", r2_early["reason"])

        # Job 1 acquires head cleanly.
        r1 = self.coord.acquire(j1["job"]["job_id"], "agent-zalo", pid=os.getpid())
        self.assertTrue(r1["acquired"])
        t1 = r1["token"]
        self.assertTrue(self.coord.validate_token(t1))

        # Job 2 still blocked while Job 1 is active and alive.
        r2_busy = self.coord.acquire(j2["job"]["job_id"], "agent-locket", pid=os.getpid())
        self.assertFalse(r2_busy["acquired"])

        # Job 1 releases; stale token t1 is rejected immediately.
        rel1 = self.coord.release(t1)
        self.assertTrue(rel1["released"])
        self.assertEqual(rel1["next_queued_job_id"], j2["job"]["job_id"])
        self.assertFalse(self.coord.validate_token(t1))
        self.assertEqual(self.coord.adb_exec(t1, ["devices"]), 42)
        self.assertFalse(self.coord.heartbeat(t1)["ok"])

        # Job 2 now acquires cleanly.
        r2 = self.coord.acquire(j2["job"]["job_id"], "agent-locket", pid=os.getpid())
        self.assertTrue(r2["acquired"])
        self.assertTrue(self.coord.release(r2["token"])["released"])

    def test_duplicate_job_prevention_and_token_redaction(self) -> None:
        a = self.coord.enqueue("zalo", "com.zing.zalo.clone", "same_sha", "agent-zalo", pid=os.getpid())
        b = self.coord.enqueue("zalo", "com.zing.zalo.clone", "same_sha", "agent-zalo", pid=os.getpid())
        self.assertEqual(a["status"], "ENQUEUED")
        self.assertEqual(b["status"], "EXISTING_QUEUED")
        self.assertEqual(a["job"]["job_id"], b["job"]["job_id"])
        self.assertEqual(self.coord.status()["queue_length"], 1)

        # Acquire job and verify duplicate enqueue NEVER leaks the raw secret token.
        r1 = self.coord.acquire(a["job"]["job_id"], "agent-zalo", pid=os.getpid())
        self.assertTrue(r1["acquired"])
        raw_token = r1["token"]
        dup_active = self.coord.enqueue("zalo", "com.zing.zalo.clone", "same_sha", "attacker", pid=os.getpid())
        self.assertEqual(dup_active["status"], "EXISTING_ACTIVE")
        self.assertEqual(dup_active["job"]["token"], "<redacted>")
        self.assertNotEqual(dup_active["job"]["token"], raw_token)
        self.assertTrue(self.coord.release(raw_token)["released"])

    def test_reacquire_cannot_hijack_active_token(self) -> None:
        j1 = self.coord.enqueue("zalo", "com.zing.zalo.clone", "s_hijack", "agent-zalo", pid=os.getpid())
        r1 = self.coord.acquire(j1["job"]["job_id"], "agent-zalo", pid=os.getpid())
        self.assertTrue(r1["acquired"])
        raw_token = r1["token"]

        # Knowing public job_id and owner MUST NOT allow stealing or re-issuing the active token.
        hijack = self.coord.acquire(j1["job"]["job_id"], "agent-zalo", pid=os.getpid())
        self.assertFalse(hijack["acquired"])
        self.assertNotIn("token", hijack)
        self.assertEqual(hijack["active"]["token"], "<redacted>")
        self.assertTrue(self.coord.validate_token(raw_token))
        self.assertTrue(self.coord.release(raw_token)["released"])

    def test_simultaneous_acquisition_only_one_owner(self) -> None:
        j1 = self.coord.enqueue("zalo", "com.zing.zalo.clone", "s1", "agent-1", pid=os.getpid())
        j2 = self.coord.enqueue("locket", "com.locket.Locket", "s2", "agent-2", pid=os.getpid())
        results = {}

        def worker(key: str, jid: str, owner: str) -> None:
            results[key] = self.coord.acquire(jid, owner, pid=os.getpid())

        t1 = threading.Thread(target=worker, args=("a", j1["job"]["job_id"], "agent-1"))
        t2 = threading.Thread(target=worker, args=("b", j2["job"]["job_id"], "agent-2"))
        t1.start()
        t2.start()
        t1.join()
        t2.join()

        self.assertTrue(results["a"]["acquired"])
        self.assertFalse(results["b"]["acquired"])
        self.coord.release(results["a"]["token"])

    def test_crash_recovery_only_when_owner_pid_dead(self) -> None:
        j1 = self.coord.enqueue("zalo", "com.zing.zalo.clone", "dead1", "crashed-agent", pid=999999)
        j2 = self.coord.enqueue("zalo", "com.zing.zalo.clone", "next2", "healthy-agent", pid=os.getpid())
        r1 = self.coord.acquire(j1["job"]["job_id"], "crashed-agent", pid=999999)
        self.assertTrue(r1["acquired"])
        old_token = r1["token"]

        r2 = self.coord.acquire(j2["job"]["job_id"], "healthy-agent", pid=os.getpid())
        self.assertTrue(r2["acquired"])
        self.assertFalse(self.coord.validate_token(old_token))
        self.assertTrue(self.coord.release(r2["token"])["released"])

    def test_dead_queued_head_is_evicted_without_deadlock(self) -> None:
        j_dead = self.coord.enqueue("locket", "com.locket.Locket", "d_head", "dead-waiter", pid=999999)
        j_live = self.coord.enqueue("zalo", "com.zing.zalo.clone", "live_next", "healthy-waiter", pid=os.getpid())
        self.assertEqual(j_dead["position"], 1)
        self.assertEqual(j_live["position"], 2)

        # Healthy waiter acquires cleanly once dead head waiter is evicted.
        r = self.coord.acquire(j_live["job"]["job_id"], "healthy-waiter", pid=os.getpid())
        self.assertTrue(r["acquired"])
        self.assertTrue(self.coord.release(r["token"])["released"])
        self.assertGreaterEqual(self.coord.status()["history_count"], 2)

    def test_cancel_queued_job_enforces_owner(self) -> None:
        j1 = self.coord.enqueue("zalo", "com.zing.zalo.clone", "c1", "owner-a", pid=os.getpid())
        bad = self.coord.cancel(j1["job"]["job_id"], "owner-b")
        self.assertFalse(bad["cancelled"])
        ok = self.coord.cancel(j1["job"]["job_id"], "owner-a")
        self.assertTrue(ok["cancelled"])
        self.assertEqual(self.coord.status()["queue_length"], 0)

    def test_distinct_serials_never_collide_on_sanitized_filename(self) -> None:
        c1 = DeviceCoordinator("192.168.1.5:5555", state_dir=self.state_dir, adb_path="nonexistent_adb")
        c2 = DeviceCoordinator("192.168.1.5_5555", state_dir=self.state_dir, adb_path="nonexistent_adb")
        self.assertNotEqual(c1.state_file, c2.state_file)
        j1 = c1.enqueue("zalo", "com.zing.zalo.clone", "s_a", "a", pid=os.getpid())
        r1 = c1.acquire(j1["job"]["job_id"], "a", pid=os.getpid())
        self.assertTrue(r1["acquired"])
        self.assertIsNone(c2.status()["active"])
        self.assertIsNotNone(c1.status()["active"])
        self.assertTrue(c1.release(r1["token"])["released"])


if __name__ == "__main__":
    unittest.main(verbosity=2)
