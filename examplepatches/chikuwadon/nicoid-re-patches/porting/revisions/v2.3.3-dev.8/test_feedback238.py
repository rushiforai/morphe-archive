"""Source and overlay invariants; Android rendering is verified on device."""
import unittest,re
from pathlib import Path
HERE=Path(__file__).resolve().parent
JAVA=(HERE/"Feedback238.java").read_text()
OVERLAY=(HERE/"overlay.py").read_text()
class FeedbackContract(unittest.TestCase):
    def test_transport_unchanged(self):
        prior=(HERE.parent/"v2.3.3-dev.7"/"Feedback237.java").read_text()
        def method(s):
            return s[s.index("    public static void playerBackground236"):s.index("    private static int dp236")]
        self.assertEqual(method(JAVA),method(prior))
    def test_no_persistent_capsule(self):
        self.assertNotIn("selectedCapsule237",JAVA)
        for key in ("0x7e023337","0x7e023338","0x7e023339"):
            self.assertNotIn(key,JAVA)
        self.assertIn('REMOVE="selectedCapsule237(Landroid/view/View;I)V"',OVERLAY)
        self.assertIn('m.require("->"+REMOVE not in raw',OVERLAY)
    def test_transient_foreground(self):
        press=JAVA[JAVA.index("    public static void tabPress236"):]
        self.assertIn("new RippleDrawable(ColorStateList.valueOf(ink237(v,36,24)),null,capsule237(v,Color.WHITE))",press)
        self.assertIn("v.setForeground(ripple)",press)
        for bad in ("setBackground(","setTag(","setSelected(","setOnClickListener","setOnTouchListener","setLayoutParams"):
            self.assertNotIn(bad,press)
    def test_underline(self):
        line=JAVA[JAVA.index("    public static void indicator233"):JAVA.index("    private static int ink237")]
        self.assertIn("dp236(v,6)",line)
        self.assertIn("lineShape236(v,color)",line)
        self.assertNotIn("getParent()",line)
    def test_exact_baseline(self):
        self.assertIn('BASE="6be6e2e89f347f5b539a75c7b6392e563fc797bf45f295ff2d1436f260b95bc4"',OVERLAY)
        self.assertIn('OLD="2.3.3-dev.7";NEW="2.3.3-dev.8"',OVERLAY)
        self.assertIn("return {OWNER:raw}",OVERLAY)
if __name__=="__main__":unittest.main()
