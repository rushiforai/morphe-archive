import sys,unittest
from pathlib import Path
from common_motion245 import BASE,SUPER,HOOKS,MARKERS
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/"v2.3.3-dev.17"))
from prune_scope244 import require_unprotected
class CommonMotion(unittest.TestCase):
    def test_scope(self):
        require_unprotected([BASE+"->"+sig for sig in HOOKS])
        source=Path(__file__).with_name("TabMotion241.java").read_text()
        body=source.split("static boolean commonBrowse245",1)[1].split("/** Missing URL",1)[0]
        self.assertEqual(body.count("com.sauzask.nicoid."),2)
        for name in ("NicoidRankingActivity","NicoidUserVideoListActivity"):
            self.assertIn(name,body)
        for forbidden in ("NicoidVideoActivity","setOnBackInvoked","overridePendingTransition","postDelayed","setContentView"):
            self.assertNotIn(forbidden,body)
    def test_hooks(self):
        for sig,regs,args in (("onCreate(Landroid/os/Bundle;)V",2,"p0, p1"),("setContentView(Landroid/view/View;)V",8,"p0, v0")):
            src=f".registers {regs}\n    return-void\n    invoke-super {{{args}}}, {SUPER}->{sig}\n    return-void\n"
            out=HOOKS[sig](src)
            self.assertEqual(out.count(MARKERS[sig]),1)
            self.assertEqual(out.count("return-void"),2)
            for bad in (out,src.replace("invoke-super","invoke-virtual"),src.replace(f"registers {regs}",f"registers {regs+1}")):
                with self.assertRaises(ValueError):HOOKS[sig](bad)
if __name__=="__main__":unittest.main()
