import sys
import unittest
from pathlib import Path
from prune_scope244 import checked_activities,protected_methods,require_unprotected,RANKING,ON_CREATE
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/"v2.3.3-dev.16"))
from browse_motion243 import ACTIVITIES

class PruneScopeContract(unittest.TestCase):
    def test_ranking_protected(self):
        self.assertIn(RANKING+ON_CREATE,protected_methods())
        with self.assertRaisesRegex(ValueError,"overlaps audited prune method"):
            require_unprotected([activity+ON_CREATE for activity in ACTIVITIES])
    def test_four_safe_activities(self):
        result=checked_activities(ACTIVITIES)
        self.assertEqual(len(result),4)
        self.assertNotIn(RANKING,result)
        require_unprotected([activity+ON_CREATE for activity in result])
    def test_settings_and_other_known_methods(self):
        require_unprotected(["Lcom/sauzask/nicoid/NicoidSetting;"+ON_CREATE])
        with self.assertRaises(ValueError):
            require_unprotected(["Lcom/sauzask/nicoid/NicoidRankingActivity;->onPause()V"])
    def test_scope_changed(self):
        with self.assertRaises(ValueError):checked_activities({})
if __name__=="__main__":unittest.main()
