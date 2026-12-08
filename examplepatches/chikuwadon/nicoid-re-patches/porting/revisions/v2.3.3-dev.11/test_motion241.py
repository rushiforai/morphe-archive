import unittest
from pathlib import Path
from hooks241 import *
HERE=Path(__file__).resolve().parent
JAVA=(HERE/"TabMotion241.java").read_text()
class MotionContract(unittest.TestCase):
    def test_bar(self):
        raw=".registers 17\n    move-object/from16 v0, p0\n    invoke-virtual/range {p0 .. p0}, "+HOST+"->removeBar()V\n    invoke-virtual {v8, v2}, Landroid/widget/HorizontalScrollView;->post(Ljava/lang/Runnable;)Z\n"
        out=bar(raw)
        self.assertEqual(out.count("->capture("),1)
        self.assertEqual(out.count("->schedule("),1)
        self.assertEqual(out.count("->removeBar()V"),1)
        self.assertEqual(out.count("->post("),1)
        with self.assertRaises(ValueError):bar(raw.replace("registers 17","registers 18"))
    def test_refresh(self):
        raw=".registers 7\n->anchor:Ljava/lang/String;\n->setSelectionFromTop(II)V\nLe/e/a/LocalReload244;->top\n    invoke-virtual {v1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z"
        self.assertIn("->sameRefreshAnchor",refresh(raw))
        self.assertIn("->setSelectionFromTop(II)V",refresh(raw))
        self.assertIn("anchor!=null&&!anchor.isEmpty()&&anchor.equals(candidate)",JAVA)
    def test_cleanup(self):
        for text in ("onViewDetachedFromWindow(View v){finish();}","onScrollChanged(){finish();}","onAnimationEnd(Animator animation){finish();}","target.setAlpha(255)","bar.getOverlay().remove(floating)","removeOnPreDrawListener(this)","removeOnScrollChangedListener(this)","animator.removeAllUpdateListeners()"):
            self.assertIn(text,JAVA)
    def test_motion_bounds(self):
        for text in ("insideViewport(line,old)","insideViewport(line,next)","id(line).equals(snapshot[0])","ValueAnimator.areAnimatorsEnabled()","animator.setDuration(180)","root.setTag(SNAPSHOT,null)"):
            self.assertIn(text,JAVA)
        for forbidden in ("setOnClickListener","setOnTouchListener","setLayoutParams","setSelectionFromTop","setBackground("):
            self.assertNotIn(forbidden,JAVA)
    def test_audited_inventory(self):
        from audit241 import ADDED,CTOR,WRAP,FIELD,register_motion,legacy_guard,cast_guard
        raw=".registers 78\n"+CTOR+"\n\n"+WRAP+"\n\n    move-result-object v0\n\n"+FIELD+"\n"
        fixed=register_motion(raw)
        self.assertEqual(fixed.count(ADDED),1)
        self.assertLess(fixed.index(ADDED),fixed.index(WRAP))
        with self.assertRaises(ValueError):register_motion(fixed)
        guard='    const/16 v4, 0x2ca0\n    const/16 v0, 0x20f\n    const/16 v4, 0x2c96\n    ->baseHash(\n    const-string v1, ", expected=11424, sdk="\n'
        self.assertEqual(legacy_guard(guard).replace("0x2ca1","0x2ca0").replace("11425","11424"),guard)
        cast='    const/16 v5, 0x2ca0\n    const/16 v8, 0x20f\n    const-string v0, "Cast migration requires the audited post-prune inventory"\n'
        self.assertEqual(cast_guard(cast).replace("0x2ca1","0x2ca0"),cast)
        self.assertEqual(16925-11425,5500)
    def test_source_audit_alignment(self):
        source=HERE.parents[2]/"porting/revisions/v2.3.0-release/patch-implementation"
        legacy=(source/"java/app/nicoid/patches/LegacyOkHttpPrune262.java").read_text()
        cast=(source/"kotlin/app/nicoid/patches/LateCastIntegration.kt").read_text()
        self.assertEqual(legacy.count('"Le/e/a/TabMotion241;"'),1)
        self.assertIn("names.size()!=11425||sdk!=527||baseCount(names)!=11414",legacy)
        self.assertIn("baseCount(map.keySet())!=16914||!ALL.equals(baseHash(map.keySet()))",legacy)
        self.assertIn("classMap.size == 11425 && sdk.size == 527",cast)
        self.assertIn("classMap.size == 11425 - remove.size + payload.size - replacing.size",cast)

    def test_current_cast_cleanup_contract(self):
        source=HERE.parents[2]/"patches/src/main"
        legacy=(source/"java/app/nicoid/patches/LegacyOkHttpPrune262.java").read_text()
        cast=(source/"kotlin/app/nicoid/patches/LateCastIntegration.kt").read_text()
        self.assertEqual(legacy.count('"Le/e/a/TabMotion241;"'),1)
        self.assertIn("baseCount(map.keySet())!=16914||!ALL.equals(baseHash(map.keySet()))",legacy)
        for size in (11414,11496,11808,12490,12546):
            self.assertIn(f"case {size}: expected=",legacy)
        self.assertIn("sdk!=527||!isCastInventory(names)",legacy)
        self.assertIn("check(sdk.size == 527)",cast)
        self.assertIn("classMap.size == previousSize - remove.size + payload.size - replacing.size",cast)

if __name__=="__main__":unittest.main()
