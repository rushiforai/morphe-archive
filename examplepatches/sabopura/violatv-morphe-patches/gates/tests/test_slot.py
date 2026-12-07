import os
import pathlib
import sys
import tempfile
import time
import unittest
from unittest import mock

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parents[1]))
import slot  # noqa: E402


class Slots(unittest.TestCase):
    def setUp(self):
        self.folder = tempfile.TemporaryDirectory()
        self.locks = mock.patch.object(slot, "LOCKS", pathlib.Path(self.folder.name) / "locks")
        self.locks.start()

    def tearDown(self):
        self.locks.stop()
        self.folder.cleanup()

    def test_a_free_slot_is_taken_and_given_back(self):
        self.assertTrue(slot.take("emulator-5578", "worker A"))
        self.assertEqual(slot.holder("emulator-5578")["owner"], "worker A")
        slot.give("emulator-5578")
        self.assertIsNone(slot.holder("emulator-5578"))

    def test_a_held_slot_is_not_taken_without_waiting(self):
        self.assertTrue(slot.take("phone", "worker A"))
        self.assertFalse(slot.take("phone", "worker B", wait=False))
        self.assertEqual(slot.holder("phone")["owner"], "worker A")

    def test_a_held_slot_is_taken_once_freed(self):
        slot.take("emulator-5580", "worker A")
        said = []

        def free_after_first_wait(seconds):
            said.append(seconds)
            slot.path("emulator-5580").unlink()
        with mock.patch.object(slot.time, "sleep", free_after_first_wait):
            self.assertTrue(slot.take("emulator-5580", "worker B", poll=1, say=lambda text: None))
        self.assertEqual(said, [1])
        self.assertEqual(slot.holder("emulator-5580")["owner"], "worker B")

    def waiting(self, name, owner, age=0, order="00000000000000000001-1"):
        ticket = slot.queue(name) / order
        ticket.parent.mkdir(parents=True, exist_ok=True)
        ticket.write_text(owner, encoding="utf-8")
        then = time.time() - age
        os.utime(ticket, (then, then))
        return ticket

    def test_waiters_take_turns_in_the_order_they_came(self):
        earlier = self.waiting("emulator-5580", "worker A")
        turns = []

        def earlier_takes_its_turn(seconds):
            turns.append(seconds)
            if len(turns) == 2:
                earlier.unlink()  # worker A took the slot and went
        with mock.patch.object(slot.time, "sleep", earlier_takes_its_turn):
            self.assertTrue(slot.take("emulator-5580", "worker B", poll=1, say=lambda text: None))
        self.assertEqual(len(turns), 2)  # the free slot was not taken while worker A waited before it
        self.assertEqual(slot.holder("emulator-5580")["owner"], "worker B")
        self.assertEqual(list(slot.queue("emulator-5580").glob("*")), [])  # its own ticket is gone

    def test_a_free_slot_is_not_taken_without_waiting_while_others_wait(self):
        self.waiting("phone", "worker A")
        self.assertFalse(slot.take("phone", "worker B", wait=False))

    def test_a_dead_waiter_loses_its_turn(self):
        self.waiting("phone", "worker A", age=slot.TICKET_LIFE + 1)
        self.assertTrue(slot.take("phone", "worker B", wait=False))

    def held_since(self, name, pid, age):
        slot.LOCKS.mkdir(parents=True, exist_ok=True)
        slot.path(name).write_text(__import__("json").dumps({"owner": "A", "pid": pid, "since": time.time() - age}),
                                   encoding="utf-8")

    def test_a_slot_held_by_hand_for_too_long_is_taken(self):
        self.held_since("phone", 0, slot.STALE + 1)
        self.assertTrue(slot.take("phone", "worker B", wait=False))

    def test_a_run_longer_than_a_slot_by_hand_may_be_held_keeps_its_slot(self):
        # The gates before a release run 8 hours; at 4 the watchdog took their emulator and restarted it (DEV-17).
        self.held_since("emulator-5578", os.getpid(), slot.STALE + 1)
        self.assertFalse(slot.take("emulator-5578", "the watchdog", wait=False))
        self.held_since("emulator-5578", os.getpid(), slot.LONGEST + 1)  # a process number another program got
        self.assertTrue(slot.take("emulator-5578", "the watchdog", wait=False))

    def test_a_slot_whose_holder_ended_is_taken_at_once(self):
        import subprocess
        ended = subprocess.run([sys.executable, "-c", "import os; print(os.getpid())"], capture_output=True, text=True)
        slot.take("phone", "worker A")
        held = slot.holder("phone")
        held["pid"] = int(ended.stdout)
        slot.path("phone").write_text(__import__("json").dumps(held), encoding="utf-8")
        self.assertTrue(slot.take("phone", "worker B", wait=False))
        self.assertEqual(slot.holder("phone")["owner"], "worker B")

    def test_a_living_holder_or_a_holder_by_hand_keeps_its_slot(self):
        import subprocess
        living = subprocess.Popen([sys.executable, "-c", "import time; time.sleep(30)"])
        slot.LOCKS.mkdir(parents=True, exist_ok=True)
        try:
            for pid in (living.pid, 0):
                slot.path("phone").write_text(__import__("json").dumps({"owner": "A", "pid": pid, "since": time.time()}),
                                              encoding="utf-8")
                self.assertFalse(slot.take("phone", "worker B", wait=False))
        finally:
            living.kill()

    def test_another_process_slot_is_not_given_back(self):
        slot.take("phone", "worker A")
        held = slot.holder("phone")
        held["pid"] = os.getpid() + 1
        slot.path("phone").write_text(__import__("json").dumps(held), encoding="utf-8")
        slot.give("phone")
        self.assertIsNotNone(slot.holder("phone"))

    def test_held_frees_the_slot_after_the_block(self):
        with slot.held("emulator-5578", "worker A"):
            self.assertIsNotNone(slot.holder("emulator-5578"))
        self.assertIsNone(slot.holder("emulator-5578"))


class Turns(unittest.TestCase):
    """A long run by hand holds the emulator a turn at a time (gates/pairwise.py, patchsets.py, offtour.py --slot)."""

    def turns(self, budget, pieces):
        calls = []
        with mock.patch.object(slot, "take", side_effect=lambda *a, **k: calls.append("take")), \
                mock.patch.object(slot, "give", side_effect=lambda *a: calls.append("give")):
            turns = slot.Turns("emulator-5580", "a run", budget)
            fresh = []
            for _ in range(pieces):
                with turns.turn() as just_taken:
                    fresh.append(just_taken)
            turns.close()
        return calls, fresh

    def test_the_slot_is_given_back_once_the_budget_is_spent(self):
        calls, fresh = self.turns(0, 3)
        self.assertEqual(["take", "give"] * 3, calls)
        self.assertEqual([True, True, True], fresh, "each turn may follow someone else's")

    def test_within_the_budget_the_slot_is_kept(self):
        calls, fresh = self.turns(3600, 3)
        self.assertEqual(["take", "give"], calls)
        self.assertEqual([True, False, False], fresh)

    def test_without_a_name_nothing_is_held(self):
        with mock.patch.object(slot, "take") as take:
            turns = slot.Turns(None, None)
            with turns.turn() as just_taken:
                self.assertFalse(just_taken)
            take.assert_not_called()


if __name__ == "__main__":
    unittest.main()
