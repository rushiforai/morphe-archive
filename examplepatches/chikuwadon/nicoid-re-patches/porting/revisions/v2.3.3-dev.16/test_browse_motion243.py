import unittest
from pathlib import Path
from browse_motion243 import ACTIVITIES, BASE, on_create
SOURCE=Path(__file__).with_name("TabMotion241.java").read_text()
class BrowseMotionContract(unittest.TestCase):
    def test_hooks(self):
        for activity,reg in ACTIVITIES.items():
            for args in ("p0, p1",f"v{reg-2}, v{reg-1}"):
                src=f".registers {reg}\n    invoke-super {{{args}}}, {BASE}->onCreate(Landroid/os/Bundle;)V\n    return-void\n    invoke-virtual {{{args}}}, {BASE}->setContentView(Landroid/view/View;)V\n    return-void\n"
                out=on_create(activity,src)
                self.assertEqual(out.count("return-void"),2)
                self.assertEqual(out.count("->prepareSettings242("),1)
                self.assertEqual(out.count("->enterBrowse243("),1)
                self.assertLess(out.index("->prepareSettings242("),out.index("return-void"))
                self.assertGreater(out.index("->enterBrowse243("),out.index("->setContentView("))
                for bad in (out,src.replace("->setContentView(","->other("),src.replace(f"registers {reg}",f"registers {reg+1}")):
                    with self.assertRaises(ValueError):on_create(activity,bad)
    def test_scope(self):
        code=SOURCE.split("private static View browseList243",1)[1].split("/** Missing URL",1)[0]
        for guard in ("++visited>128","v.getVisibility()!=View.VISIBLE","v instanceof android.widget.ListView","if(found!=null)return null","root.getRootView()!=decor","fresh!=Boolean.TRUE","!enabled()","current!=null&&!current.hasEnded()","fade.setFillAfter(false)","decor.setTag(SETTINGS_ENTRY,null)"):
            self.assertIn(guard,code)
        for forbidden in ("setOnClickListener","setOnBackInvoked","overridePendingTransition","finish()","setAlpha(","setTranslation","setContentView","postDelayed","setSelection","setAdapter"):
            self.assertNotIn(forbidden,code)
        self.assertEqual(len(ACTIVITIES),5)
if __name__=="__main__":unittest.main()
