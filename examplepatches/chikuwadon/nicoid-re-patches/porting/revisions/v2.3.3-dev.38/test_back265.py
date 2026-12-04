import unittest
from audit_back265 import *

class Tests(unittest.TestCase):
    def test_delta_does_not_erase_stock_hooks(self):
        rows=effective(STOCK,{}, {COMMON:own(COMPAT,"onBackPressed()V")})
        name=PREFIX+"NicoidRankingActivity"
        lineage,external,hooks=chain(rows,desc(name))
        self.assertEqual(set(hooks[COMMON]),{KEY,LONG,"onBackPressed()V"})
        self.assertEqual(classify(name,lineage,hooks,rows,set(),"activity"),"preserve-legacy-long-press")
    def test_dispatch_inherited(self):
        rows=effective(STOCK,{}, {})
        name=PREFIX+"NicoidVideoListActivity"
        lineage,_,hooks=chain(rows,desc(name))
        self.assertIn(DISPATCH,hooks[desc(name)])
        self.assertIn(LONG,hooks[COMMON])
    def test_scope_and_drift(self):
        rows=effective(STOCK,{}, {})
        for name in SCOPE:
            lineage,_,hooks=chain(rows,desc(name))
            self.assertEqual(classify(name,lineage,hooks,rows,SCOPE,"activity"),"reviewed-opt-in")
        name=PREFIX+"NicoidRankingActivity"
        lineage,_,hooks=chain(rows,desc(name))
        with self.assertRaises(ValueError):classify(name,lineage,hooks,rows,SCOPE|{name},"activity")
        name=PREFIX+"NicoidTopActivity"
        rows[desc(name)]["hooks"].add(LONG)
        lineage,_,hooks=chain(rows,desc(name))
        with self.assertRaises(ValueError):classify(name,lineage,hooks,rows,SCOPE,"activity")
    def test_conflict(self):
        with self.assertRaises(ValueError):effective(STOCK,{COMMON:own(COMPAT)}, {})
        with self.assertRaises(ValueError):effective(STOCK,{}, {COMMON:own(ACTIVITY)})
    def test_new_activity(self):
        name=PREFIX+"ModernLoginActivity"
        rows=effective(STOCK,{desc(name):own(ACTIVITY,"onBackPressed()V")},{})
        lineage,_,hooks=chain(rows,desc(name))
        self.assertEqual(classify(name,lineage,hooks,rows,SCOPE,"activity"),"custom-key-or-back-review")
    def test_cycle(self):
        with self.assertRaises(ValueError):chain({"x":own("x")},"x")
if __name__=="__main__":unittest.main()
