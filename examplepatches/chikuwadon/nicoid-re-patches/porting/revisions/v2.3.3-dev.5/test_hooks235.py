import unittest
from hooks235 import *
class Hooks(unittest.TestCase):
    def test_meter(self):
        raw=".registers 14\n"+SAMPLE+"\nreturn-void"
        new=meter_body(raw)
        self.assertEqual(new.count("->earlySample235()V"),1)
        self.assertEqual(new.replace("\n\n    invoke-direct {p0}, "+METER+"->earlySample235()V",""),raw)
        with self.assertRaises(ValueError):meter_body(raw.replace("registers 14","registers 15"))
    def test_adaptive(self):
        raw=".registers 16\n->minDurationForQualityIncreaseUs(JJ)J\n"+COMPARE+"\n->maxDurationForQualityDecreaseUs:J\n    cmp-long p1, p3, p1\n\n    if-ltz p1, :cond_7"
        new=adaptive_body(raw)
        self.assertIn("invoke-static/range {v0 .. v9}",new)
        self.assertEqual(new.count(COMPARE),1)
        self.assertIn("->maxDurationForQualityDecreaseUs:J\n    cmp-long p1, p3, p1\n\n    if-ltz p1, :cond_7",new)
        self.assertIn("move-wide p1, p5",new)
        with self.assertRaises(ValueError):adaptive_body(raw.replace(COMPARE,COMPARE+"\n"+COMPARE))
        with self.assertRaises(ValueError):adaptive_body(raw.replace("registers 16","registers 17"))
    def test_icon(self):
        raw="    .registers 9\n"+2*"    invoke-virtual {v0, v1}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V\n"
        self.assertEqual(icon_body(raw).count("->iconState235"),1)
        with self.assertRaises(ValueError):icon_body(raw.replace("setBackground","setForeground"))
if __name__=="__main__":unittest.main()
