import unittest
from hooks236 import *
class Hooks236(unittest.TestCase):
    def test_player(self):
        raw="    invoke-static/range {p0 .. p1}, "+OWNER+"->iconState235(Landroid/view/View;Ljava/lang/String;)V\n"+2*("    invoke-virtual {p0, p1}, "+BG+"\n")
        self.assertEqual(player(raw).count("->playerBackground236"),2)
        with self.assertRaises(ValueError):player(raw.replace("iconState235","other"))
    def test_main_tab(self):
        raw="    .registers 17\n"+"".join("    invoke-static/range {v"+str(n)+" .. v"+str(n)+"}, "+PRESS+"\n" for n in (1,5,12))+"    invoke-virtual {v2, v3}, "+LINE+"\n"
        out=main_bar(raw)
        self.assertEqual(out.count(PRESS),2)
        self.assertIn("{v12 .. v12}, "+OWNER+"->tabPress236",out)
        self.assertIn("{v2, v3}, "+OWNER+"->indicator233",out)
        with self.assertRaises(ValueError):main_bar(raw.replace("v12","v11"))
    def test_settings(self):
        raw="    invoke-static/range {v1 .. v1}, "+PRESS+"\n"
        self.assertIn("->tabPress236",settings_tabs(raw))
        with self.assertRaises(ValueError):settings_tabs(raw+raw)
if __name__=="__main__":unittest.main()
