import sys,unittest
from pathlib import Path
from scroll249 import *
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/"v2.3.3-dev.17"))
from prune_scope244 import require_unprotected
class NativePaging(unittest.TestCase):
    def test_scope(self):
        require_unprotected([PENDING+"->"+INIT,PENDING+"->run()V"])
    def test_hooks(self):
        src=".registers 9\n    invoke-static {v0,v1}, X->layoutMoved248()V\n"+READY+"\n    invoke-static {}, X->timeout248()V\n"
        out=paging(src)
        self.assertEqual(out.count(READY),1)
        self.assertEqual(out.count("->page249("),1)
        self.assertLess(out.index("->page249("),out.index(READY))
        with self.assertRaises(ValueError):paging(src.replace("v4, v3, v3","v4, v5, v3"))
        init=".registers 10\n    const-wide/16 v2, 0xfa0\n    iput-wide v0,p0,"+PENDING+"->deadline:J\n"
        self.assertIn("->waitMillis249(",deadline(init))
        with self.assertRaises(ValueError):deadline(deadline(init))
    def test_runtime(self):
        s=Path(__file__).with_name("TabMotion241.java").read_text()
        for guard in ("count<=previous","steps>=16","target<count","getFooterViewsCount()","state[2]=count;state[3]++","list.setSelectionFromTop(next,0)","12000L:4000L","verticalIntent249(x-down[0],y-down[1]","RESTORE_TOUCH249.put(list,new float[]{x,y})"):
            self.assertIn(guard,s)
        self.assertIn("state.length!=4||state[0]!=position",s)
        self.assertIn("list.isLayoutRequested()||list.getChildCount()==0",s)
        self.assertNotIn("restore cancelled: list interaction",s)
if __name__=="__main__":unittest.main()
