"""Source contract checks. Runtime rendering remains a device test."""
import re, unittest
from pathlib import Path
HERE=Path(__file__).resolve().parent
JAVA=(HERE/"Feedback237.java").read_text()
OVERLAY=(HERE/"overlay.py").read_text()
class FeedbackContract(unittest.TestCase):
    def test_transport_symbols(self):
        self.assertEqual(set(re.findall(r'"(\w+)"\.equals\(symbol\)',JAVA)),{"play","pause","prev","next"})
        self.assertIn("0x33ffffff",JAVA)
    def test_selected_capsule(self):
        self.assertIn("selectedCapsule237((View)v.getParent(),color)",JAVA)
        self.assertIn("boolean selected=Color.alpha(color)!=0",JAVA)
        self.assertIn("Drawable background=original;",JAVA)
        self.assertIn("ink237(cell,24,18)",JAVA)
    def test_press_and_selection(self):
        self.assertIn("capsule237(v,Color.WHITE)",JAVA)
        self.assertIn("v.setForeground(ripple)",JAVA)
        self.assertIn("getTag(0x7e023336)",JAVA)
        self.assertIn("dp236(v,6)",JAVA)
        self.assertIn("lineShape236(v,color)",JAVA)
    def test_no_listener_or_layout_replacement(self):
        for forbidden in ("setOnClickListener","setOnTouchListener","setOnLongClickListener","setLayoutParams","setSelected(","setTextColor("):
            self.assertNotIn(forbidden,JAVA)
        self.assertIn("return {OWNER:raw}",OVERLAY)
    def test_exact_baseline(self):
        self.assertIn('BASE="9cb69e67aa0254bdbe72982c167e90465f33bbad4115653eba6d283bced0feef"',OVERLAY)
        self.assertIn('OLD="2.3.3-dev.6";NEW="2.3.3-dev.7"',OVERLAY)
if __name__=="__main__":unittest.main()
