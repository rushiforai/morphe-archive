"""Tests for train.load's ghost-fight filter. Run: python3 -m unittest tools/aethric-fight-model/test_train.py
(needs numpy, scipy, scikit-learn: uv run --with numpy --with scipy --with scikit-learn python -m unittest ...)."""
import json
import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(__file__))
import train as T  # noqa: E402


def row(**over):
    r = {'ts': 1000, 'type': 'world:monster', 'outcome': 'fled', 'turns': 1, 'ms': 858,
         'hero': {'hp': 2800, 'total_hp': 2800, 'level': 171, 'tier': 7},
         'foes': [{'name': 'Orc', 'level': 160, 'hp': 900, 'total_hp': 900}],
         'hero_hp_end': 2800, 'foes_hp_end': [900], 'hits': []}
    r.update(over)
    return r


def load(rows):
    with tempfile.NamedTemporaryFile('w', suffix='.jsonl', delete=False) as f:
        for r in rows:
            f.write(json.dumps(r) + '\n')
        path = f.name
    try:
        return T.load(path)
    finally:
        os.unlink(path)


class GhostFights(unittest.TestCase):
    def test_old_ghost_rows_without_turns_are_dropped(self):
        self.assertEqual(load([row(turns=0, hits=None)]), [])

    # Seen in the receiver's files (2026-12-30): 258 "fled" rows with turns 1, no damage either
    # way, both HP unchanged, under a second; the shipped filter only knew turns 0.
    def test_a_fled_row_where_nothing_happened_is_dropped_even_with_one_turn(self):
        self.assertEqual(load([row(turns=1, hits=[])]), [])
        self.assertEqual(load([row(turns=1, hits=[{'by': 'me', 'dmg': 0, 'miss': True}])]), [])

    def test_a_real_flee_is_kept_as_not_won(self):
        hurt = row(turns=3, ms=4200, hero_hp_end=1900, hits=[{'by': 'foe', 'dmg': 900}])
        hit = row(turns=1, hits=[{'by': 'me', 'dmg': 300}], foes_hp_end=[600])
        slow = row(turns=1, ms=2500)
        del slow['hits']  # logged before per-hit logs: a slow flee may have had contact
        out = load([hurt, dict(hit, ts=1001), dict(slow, ts=1002)])
        self.assertEqual([w for _, w in out], [False, False, False])

    def test_a_kill_logged_as_fled_still_counts_as_won(self):
        self.assertEqual([w for _, w in load([row(foes_hp_end=[0], hits=[{'by': 'me', 'dmg': 900}])])], [True])

    # Seen in the receiver's files (2026-12-31): 96 tier-8 "flees" at 0 mana with no hit either
    # way lasted 1.5-4 s (Run When Out Of Mana); with a hit log the time does not matter.
    def test_with_a_hit_log_a_slow_flee_where_nothing_happened_is_dropped(self):
        self.assertEqual(load([row(turns=1, ms=3500, hits=[])]), [])

    def test_without_a_hit_log_only_quick_empty_flees_are_dropped(self):
        old = row(turns=0, ms=3500)
        del old['hits']
        self.assertEqual([w for _, w in load([old])], [False])


if __name__ == '__main__':
    unittest.main()
