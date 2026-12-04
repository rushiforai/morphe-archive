import sys,unittest
from pathlib import Path
from refresh246 import *
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/"v2.3.3-dev.17"))
from prune_scope244 import require_unprotected

class RefreshContract(unittest.TestCase):
    def test_scope(self):
        require_unprotected([REFRESH+"->"+FINISH,JOB+"->complete()V"])
    def test_remote(self):
        src=(".registers 7\n    invoke-static {p0, v1}, "+TOP+"\n\n"
             "    :cond_4\n    const/4 p0, 0x0\n\n    :goto_2\n"
             "    iget-object v1, p1, "+SESSION+"->anchor:Ljava/lang/String;\n\n"
             "    invoke-static {v1, v2}, "+OWNER+"->sameRefreshAnchor(Ljava/lang/String;Ljava/lang/Object;)Z\n\n"
             "    :goto_3\n    invoke-virtual {v1, p0, p2}, "+LIST+"->setSelectionFromTop(II)V\n\n"
             "    :cond_7\n    add-int/lit8 p0, p0, 0x1\n\n    goto :goto_2\n\n    return-void\n")
        result=refresh(src)
        self.assertEqual(result.count(TOP),1)
        self.assertEqual(result.count("->findRow246("),1)
        self.assertEqual(result.count("->restorePosition246("),1)
        self.assertNotIn(":goto_2",result)
        self.assertNotIn(":goto_3",result)
        with self.assertRaises(ValueError):refresh(result)
    def test_cache(self):
        src=(".registers 10\n    invoke-static {v2, v3}, "+TOP+"\n\n"
             "    iget-wide v4, v2, "+CACHE+"->M:J\n\n"
             "    iget-object v2, p0, "+JOB+"->list:"+LIST+"\n\n"
             "    const/4 v3, 0x0\n\n    invoke-static {v3, v2}, "+TOP+"\n\n    return-void\n")
        result=cache(src)
        for marker in (".registers 11","->snapshotCache246(","->restoreCache246(",":cache_fallback246",":cache_restored246"):
            self.assertIn(marker,result)
        self.assertEqual(result.count(TOP),2)
        self.assertEqual(result.count("->M:J"),1)
        with self.assertRaises(ValueError):cache(src.replace(".registers 10",".registers 10\n    move v1, v9"))
        with self.assertRaises(ValueError):cache(result)
    def test_runtime_scope(self):
        code=Path(__file__).with_name("TabMotion241.java").read_text().split("static int boundedRow246",1)[1]
        for word in ("anchor==null||anchor.isEmpty()","distance!=0","list.isAttachedToWindow()","list.getCount()-headers-footers!=rows.size()","if(first==0&&top>=0)return null"):
            self.assertIn(word,code)
        for word in ("setAdapter","postDelayed","notifyDataSetChanged","setOnBackInvoked","setEnabled"):
            self.assertNotIn(word,code)
if __name__=="__main__":unittest.main()
