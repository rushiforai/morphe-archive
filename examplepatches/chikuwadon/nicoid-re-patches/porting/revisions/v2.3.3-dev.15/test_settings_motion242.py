import unittest
from pathlib import Path
from settings_motion242 import on_create

SOURCE=Path(__file__).with_name("TabMotion241.java").read_text()
class SettingsMotionContract(unittest.TestCase):
    def test_exact_hooks_and_early_return(self):
        src=".registers 10\n    invoke-super {p0, p1}, Landroid/preference/PreferenceActivity;->onCreate(Landroid/os/Bundle;)V\n    return-void\n    invoke-static {p0}, Le/e/a/SettingsPlacement233;->finish(Landroid/preference/PreferenceActivity;)V\n    return-void\n"
        new=on_create(src)
        self.assertEqual(new.count("return-void"),2)
        self.assertEqual(new.count("->prepareSettings242("),1)
        self.assertEqual(new.count("->enterSettings242("),1)
        self.assertLess(new.index("->prepareSettings242("),new.index("return-void"))
        self.assertGreater(new.index("->enterSettings242("),new.index("->finish("))
        for bad in (new,src.replace("registers 10","registers 11"),src.replace("->finish(","->other(")):
            with self.assertRaises(ValueError):on_create(bad)
        self.assertIn("->prepareSettings242(",on_create(src.replace("{p0, p1}","{v8, v9}").replace("{p0}","{v8}")))
    def test_lifecycle_and_scope(self):
        for guard in ("saved!=null","decor.setTag(SETTINGS_ENTRY,null)","fresh!=Boolean.TRUE","!enabled()","TRANSITION_ANIMATION_SCALE","ANIMATOR_DURATION_SCALE","instanceof android.widget.ListView","current!=null&&!current.hasEnded()","fade.setFillAfter(false)","settingsDuration242(scale)"):
            self.assertIn(guard,SOURCE)
        body=SOURCE.split("public static void prepareSettings242",1)[1].split("/** Missing URL",1)[0]
        for forbidden in ("setOnClickListener","setOnBackInvoked","overridePendingTransition","finish()","setAlpha(","setTranslation","setContentView","postDelayed"):
            self.assertNotIn(forbidden,body)
if __name__=="__main__":unittest.main()
