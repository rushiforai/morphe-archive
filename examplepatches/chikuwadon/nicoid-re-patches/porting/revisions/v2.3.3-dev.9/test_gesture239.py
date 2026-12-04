"""Regression tests for seek hook insertion and presentation contract."""
import unittest
from pathlib import Path
from hooks239 import *
HERE=Path(__file__).resolve().parent
JAVA=(HERE/"Gesture239.java").read_text()
class GestureTests(unittest.TestCase):
    def test_all_callbacks(self):
        for sig,(regs,params,hook) in ENTRIES.items():
            raw=".method public "+sig+"\n    .registers "+str(regs)+"\n\n    .line 50\n    return-void\n.end method"
            result=entry(raw,sig)
            added="    invoke-static/range {"+params+"}, "+OWNER+"->"+hook+"\n\n"
            self.assertEqual(result.replace(added,""),raw)
            self.assertIn(added+"    return-void",result)
            with self.assertRaises(ValueError):entry(result,sig)
    def test_bad_registers(self):
        sig=next(iter(ENTRIES))
        with self.assertRaises(ValueError):entry(".registers 99\n    return-void",sig)
    def test_cancel_and_detach(self):
        self.assertIn("MotionEvent.ACTION_CANCEL",JAVA)
        self.assertIn("MotionEvent.ACTION_UP",JAVA)
        self.assertEqual(ENTRIES["onViewDetachedFromWindow(Landroid/view/View;)V"][2],"hideSeek239(Landroid/view/View;)V")
        self.assertIn("getOverlay().remove",JAVA)
        self.assertIn("if(!fromUser||bar==null)return",JAVA)
    def test_image_animation_identity(self):
        self.assertIn("own==v.getAnimation()",JAVA)
        self.assertIn("resetThumbnail239(v);v.setImageBitmap(image)",JAVA)
        self.assertIn("resetThumbnail239(v);v.setImageDrawable(drawable)",JAVA)
    def test_no_playback_or_network_mutation(self):
        for forbidden in ("seekTo(","setProgress(","setOnSeekBarChangeListener","setOnTouchListener","setPlaybackSpeed","postDelayed(","HttpURLConnection"):
            self.assertNotIn(forbidden,JAVA)
if __name__=="__main__":unittest.main()
