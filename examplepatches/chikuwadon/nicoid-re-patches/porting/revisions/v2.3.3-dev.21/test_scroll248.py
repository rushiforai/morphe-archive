import sys,unittest
from pathlib import Path
from scroll248 import *
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/"v2.3.3-dev.17"))
from prune_scope244 import require_unprotected
class ScrollContract(unittest.TestCase):
    def test_scope(self):
        require_unprotected([owner+"->"+sig for owner,methods in HOOKS.items() for sig in methods]+[MULTI+"->saveExit248()V"])
    def test_pending(self):
        c="    invoke-direct {p0}, "+PENDING+"->cancel()V\n"
        s=(".registers 9\n"+c+
           "    invoke-static {v1, v5, v6, v7, v2}, Le/e/a/ScrollRestorePolicy205;->userMoved(IIIIZ)Z\n\n    move-result v1\n"+
           c+c+c+"    invoke-virtual {v0, p0, v1, v2}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z\n")
        out=pending(s)
        self.assertEqual(out.count(c),4)
        self.assertEqual(out.count("->layoutMoved248("),1)
        self.assertEqual(out.count("->timeout248("),1)
        with self.assertRaises(ValueError):pending(out)
    def test_exit(self):
        s="    invoke-static {}, "+MULTI+"->save()V"
        self.assertIn("->saveExit248()V",pause(s))
        self.assertIn("->persistExit248(",durable_save("->lastSaved:Ljava/lang/String;\n->lastSaved:Ljava/lang/String;"))
    def test_policy(self):
        source=Path(__file__).with_name("TabMotion241.java").read_text().split("private static final int NATIVE_RESTORE248",1)[1]
        for guard in ("targetReached248","capture preserved: target=","getTag(NATIVE_RESTORE248) instanceof int[]","ACTION_DOWN","ACTION_SCROLL","list.getRootView()!=decor",".commit()","WeakHashMap"):
            self.assertIn(guard,source)
        for forbidden in ("setOnTouchListener","setOnScrollListener","setAdapter","postDelayed"):
            self.assertNotIn(forbidden,source)
if __name__=="__main__":unittest.main()
