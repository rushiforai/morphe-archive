import sys,unittest
from pathlib import Path
from scroll247 import *
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/"v2.3.3-dev.17"))
from prune_scope244 import require_unprotected

class ScrollContract(unittest.TestCase):
    def test_scope(self):
        require_unprotected([HOST+"->capture()V",PENDING+"->"+INIT])
    def test_capture(self):
        src=(".registers 4\n"
             "    invoke-static {v1}, Le/e/a/SmoothTabRestore204;->restoring(Landroid/widget/ListView;)Z\n\n"
             "    move-result v2\n\n    if-nez v2, :cond_3\n\n"
             "    invoke-virtual {v1}, Landroid/widget/ListView;->getFirstVisiblePosition()I\n"
             "    iput v2, v0, Le/e/a/SavedTabs227$Tab;->position:I\n"
             "    iput v2, v0, Le/e/a/SavedTabs227$Tab;->top:I\n"
             "    :cond_3\n    return-void\n")
        out=capture(src)
        self.assertIn("    if-eqz v2, :cond_3\n",out)
        self.assertEqual(out.count("->restoring("),1)
        self.assertLess(out.index("->captureReady247("),out.index("->getFirstVisiblePosition("))
        self.assertEqual(out.count("->position:I"),1)
        self.assertEqual(out.count("->top:I"),1)
        with self.assertRaises(ValueError):capture(out)
        with self.assertRaises(ValueError):capture(src.replace(".registers 4",".registers 5"))
    def test_deadline(self):
        src=".registers 10\n    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J\n    const-wide/16 v2, 0x44c\n    iput-wide v0, p0, "+PENDING+"->deadline:J\n"
        self.assertIn("const-wide/16 v2, 0xfa0",deadline(src))
        with self.assertRaises(ValueError):deadline(deadline(src))
        self.assertEqual(policy(".field public static final MAX_WAIT_MS:J = 0x44cL"),".field public static final MAX_WAIT_MS:J = 0xfa0L")
    def test_runtime_scope(self):
        body=Path(__file__).with_name("TabMotion241.java").read_text().split("static boolean captureReady247(int",1)[1]
        for guard in ("attached&&!layoutRequested&&hasRow","children>0","first>=0&&first<count","list.getChildAt(0)!=null"):
            self.assertIn(guard,body)
        for forbidden in ("setSelectionFromTop","setOnTouchListener","setOnScrollListener","postDelayed","notifyDataSetChanged"):
            self.assertNotIn(forbidden,body)
if __name__=="__main__":unittest.main()
