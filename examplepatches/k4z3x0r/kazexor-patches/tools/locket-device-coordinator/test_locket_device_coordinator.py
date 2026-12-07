#!/usr/bin/env python3
"""Automated unit & concurrency verification for tools/locket-device-coordinator/locket_device_coordinator.py."""

from __future__ import annotations

import concurrent.futures
import json
import os
import socket
import tempfile
import time
import unittest
from pathlib import Path

import locket_device_coordinator as coord


class LocketDeviceCoordinatorTest(unittest.TestCase):
    def setUp(self) -> None:
        self.tmp = tempfile.TemporaryDirectory()
        self.coord_dir = Path(self.tmp.name)
        self.serial = "49d8c506"

    def tearDown(self) -> None:
        self.tmp.cleanup()

    def test_fifo_dedup_token_redaction_and_handover(self) -> None:
        r1 = coord.enqueue_job(self.coord_dir, self.serial, "locket", "com.locket.Locket", "sha1", "agent-a", os.getpid())
        self.assertFalse(r1["duplicate"])
        self.assertEqual(1, r1["position"])
        j1 = r1["job"]["jobId"]

        dup_q = coord.enqueue_job(self.coord_dir, self.serial, "locket", "com.locket.Locket", "sha1", "agent-other", os.getpid())
        self.assertTrue(dup_q["duplicate"])
        self.assertEqual("QUEUED", dup_q["state"])
        self.assertEqual(j1, dup_q["job"]["jobId"])

        r2 = coord.enqueue_job(self.coord_dir, self.serial, "locket", "com.locket.Locket", "sha2", "agent-b", os.getpid())
        self.assertFalse(r2["duplicate"])
        self.assertEqual(2, r2["position"])
        j2 = r2["job"]["jobId"]

        acq_early = coord.try_acquire(self.coord_dir, self.serial, j2, os.getpid())
        self.assertFalse(acq_early["acquired"])
        self.assertEqual(2, acq_early["queuePosition"])

        acq1 = coord.try_acquire(self.coord_dir, self.serial, j1, os.getpid())
        self.assertTrue(acq1["acquired"])
        tok1 = acq1["ownershipToken"]
        self.assertEqual(48, len(tok1))
        self.assertNotIn("ownershipToken", acq1["job"])

        dup_a = coord.enqueue_job(self.coord_dir, self.serial, "locket", "com.locket.Locket", "sha1", "attacker", os.getpid())
        self.assertTrue(dup_a["duplicate"])
        self.assertEqual("ACTIVE", dup_a["state"])
        self.assertNotIn("ownershipToken", dup_a["job"])

        re_acq = coord.try_acquire(self.coord_dir, self.serial, j1, os.getpid())
        self.assertFalse(re_acq["acquired"])
        self.assertTrue(re_acq["alreadyActive"])
        self.assertNotIn("ownershipToken", re_acq)

        self.assertTrue(coord.heartbeat(self.coord_dir, self.serial, j1, tok1)["ok"])
        with self.assertRaises(PermissionError):
            coord.heartbeat(self.coord_dir, self.serial, j1, "forged-token")

        rel1 = coord.release(self.coord_dir, self.serial, j1, tok1, outcome="PASSED", note="ok")
        self.assertTrue(rel1["released"])
        self.assertEqual(j2, rel1["nextQueuedJobId"])
        with self.assertRaises(PermissionError):
            coord.heartbeat(self.coord_dir, self.serial, j1, tok1)

        acq2 = coord.try_acquire(self.coord_dir, self.serial, j2, os.getpid())
        self.assertTrue(acq2["acquired"])
        coord.release(self.coord_dir, self.serial, j2, acq2["ownershipToken"])

    def test_parallel_acquire_single_winner(self) -> None:
        jobs = [
            coord.enqueue_job(self.coord_dir, self.serial, "locket", "com.locket.Locket", f"sha-{i}", f"agent-{i}", os.getpid())["job"]["jobId"]
            for i in range(6)
        ]

        def worker(job_id: str) -> bool:
            return bool(coord.try_acquire(self.coord_dir, self.serial, job_id, os.getpid())["acquired"])

        with concurrent.futures.ThreadPoolExecutor(max_workers=6) as pool:
            results = list(pool.map(worker, jobs))
        self.assertEqual(1, sum(results))
        self.assertTrue(results[0])

    def test_crash_recovery_requires_dead_pid_and_stale_heartbeat_and_prunes_dead_head(self) -> None:
        j_live = coord.enqueue_job(self.coord_dir, self.serial, "locket", "com.locket.Locket", "sha-live", "live", os.getpid())["job"]["jobId"]
        acq_live = coord.try_acquire(self.coord_dir, self.serial, j_live, os.getpid(), stale_sec=0.01)
        self.assertTrue(acq_live["acquired"])
        j_wait = coord.enqueue_job(self.coord_dir, self.serial, "locket", "com.locket.Locket", "sha-wait", "waiter", os.getpid())["job"]["jobId"]
        time.sleep(0.05)
        blocked = coord.try_acquire(self.coord_dir, self.serial, j_wait, os.getpid(), stale_sec=0.01)
        self.assertFalse(blocked["acquired"])
        coord.release(self.coord_dir, self.serial, j_live, acq_live["ownershipToken"])

        acq_dead = coord.try_acquire(self.coord_dir, self.serial, j_wait, 999999, stale_sec=60.0)
        self.assertTrue(acq_dead["acquired"])
        j_next = coord.enqueue_job(self.coord_dir, self.serial, "locket", "com.locket.Locket", "sha-next", "next", os.getpid())["job"]["jobId"]
        not_yet = coord.try_acquire(self.coord_dir, self.serial, j_next, os.getpid(), stale_sec=60.0)
        self.assertFalse(not_yet["acquired"])

        st_path = coord.state_file_path(self.coord_dir, self.serial)
        raw = json.loads(st_path.read_text(encoding="utf-8"))
        raw["activeOwner"]["heartbeatEpoch"] = time.time() - 500.0
        st_path.write_text(json.dumps(raw), encoding="utf-8")

        acq_next = coord.try_acquire(self.coord_dir, self.serial, j_next, os.getpid(), stale_sec=60.0)
        self.assertTrue(acq_next["acquired"])
        self.assertEqual(j_wait, acq_next["recoveredPrevious"])
        coord.release(self.coord_dir, self.serial, j_next, acq_next["ownershipToken"])

        j_dead_q = coord.enqueue_job(self.coord_dir, self.serial, "locket", "com.locket.Locket", "sha-dq", "deadq", 999999)["job"]["jobId"]
        j_tail = coord.enqueue_job(self.coord_dir, self.serial, "locket", "com.locket.Locket", "sha-tail", "tail", os.getpid())["job"]["jobId"]
        raw = json.loads(st_path.read_text(encoding="utf-8"))
        raw["queue"][0]["enqueuedEpoch"] = time.time() - 500.0
        st_path.write_text(json.dumps(raw), encoding="utf-8")
        acq_tail = coord.try_acquire(self.coord_dir, self.serial, j_tail, os.getpid(), stale_sec=60.0)
        self.assertTrue(acq_tail["acquired"])
        self.assertNotEqual(j_dead_q, acq_tail["job"]["jobId"])
        coord.release(self.coord_dir, self.serial, j_tail, acq_tail["ownershipToken"])

    def test_corrupt_state_quarantine_forbidden_adb_and_peer_awareness(self) -> None:
        st_path = coord.state_file_path(self.coord_dir, self.serial)
        st_path.write_text("{corrupt json", encoding="utf-8")
        st = coord.get_status(self.coord_dir, self.serial)
        self.assertIsNone(st["activeOwner"])
        self.assertTrue(any(p.name.startswith(st_path.name + ".corrupt.") for p in self.coord_dir.iterdir()))

        for bad in (["kill-server"], ["reboot"], ["logcat", "-c"], ["logcat", "--clear"], ["shell", "reboot"]):
            with self.assertRaises(PermissionError):
                coord.validate_adb_args(bad)

        peer_file = self.coord_dir / "peer_device.json"
        peer_file.write_text(
            json.dumps(
                {
                    "serial": self.serial,
                    "active": {
                        "job_id": "zalo-live-1",
                        "owner": "zalo-agent",
                        "project": "zalo",
                        "host": socket.gethostname(),
                        "pid": os.getpid(),
                    },
                }
            ),
            encoding="utf-8",
        )
        j = coord.enqueue_job(self.coord_dir, self.serial, "locket", "com.locket.Locket", "sha-p", "locket-agent", os.getpid())["job"]["jobId"]
        res = coord.try_acquire(self.coord_dir, self.serial, j, os.getpid(), peer_state_files=[peer_file])
        self.assertFalse(res["acquired"])
        self.assertTrue(res["peerBusy"])
        self.assertEqual("zalo-agent", res["peerOwner"]["owner"])


if __name__ == "__main__":
    unittest.main()
