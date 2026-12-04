#!/usr/bin/env python3
import importlib.util
import sys
import unittest
from pathlib import Path

# This test must resolve dev.4 even when historic modules share a filename.
HERE=Path(__file__).resolve().parent
ORIGINAL_PATH=sys.path[:]
from popup_palette import *
assert sys.path==ORIGINAL_PATH, "palette import modified module search path"
spec=importlib.util.spec_from_file_location("nicoid_dev4_overlay",HERE/"overlay.py")
current=importlib.util.module_from_spec(spec)
spec.loader.exec_module(current)
change_row,v3,FOLLOW=current.change_row,current.v3,current.FOLLOW
class SurfaceTests(unittest.TestCase):
    def test_revision_import_isolation(self):
        self.assertEqual(Path(current.__file__).resolve(),HERE/"overlay.py")
        self.assertEqual(Path(v3.__file__).resolve(),HERE.parent/"v2.3.3-dev.3"/"overlay.py")
        self.assertEqual(sys.path,ORIGINAL_PATH)
        self.assertEqual(current.NEW,"2.3.3-dev.4")
        self.assertEqual(v3.NEW,"2.3.3-dev.3")
    def test_drawable_color_only(self):
        self.assertEqual(drawable(b"abc"+val(2,OLD)+b"def"),b"abc"+val(2,ATTR)+b"def")
        with self.assertRaises(ValueError):drawable(val(2,OLD)*2)
    def test_palette_preserves_existing_attribute(self):
        count=389;head=84;offsets=[0xffffffff]*count;offsets[0x17d]=0
        entry=H(16,1)+P(7,0,1)+value_map(OLD,0x1c,OLD_DARK)
        hdr=H(0x201,head)+P(head+count*4+len(entry))+bytes([16,0,0,0])+P(count,head+count*4)+P(64)+bytes(60)
        report=[];result=style_chunk(hdr+P(*offsets)+entry,head,report);pos=u(result,16)
        self.assertEqual(u(result,pos+12),2)
        self.assertEqual(result[pos+16:pos+28],value_map(OLD,0x1c,OLD_DARK))
        self.assertEqual(result[pos+28:pos+40],value_map(ATTR,0x1c,DARK))
    def test_dropdown_row(self):
        raw=".method public getDropDownView(ILandroid/view/View;Landroid/view/ViewGroup;)Landroid/view/View;\n    .registers 5\n    invoke-static {v0}, Le/e/a/ThemeChoice;->background(Landroid/view/View;)V\n    return-object v0\n.end method\n"
        new=change_row(raw)
        self.assertEqual(new,raw.replace("Le/e/a/ThemeChoice;->background","Le/e/a/FlatUi191;->spinnerRow234"))
        with self.assertRaises(ValueError):change_row(new)
    def test_follow_receiver(self):
        raw=".method state(Z)V\n    .registers 4\n    invoke-virtual {p0, p1}, "+FOLLOW+"->setBackground(Landroid/graphics/drawable/Drawable;)V\n    return-void\n.end method\n"
        new=v3.call_replace(raw,"state(",FOLLOW+"->setBackground(Landroid/graphics/drawable/Drawable;)V","follow234(Landroid/view/View;Landroid/graphics/drawable/Drawable;)V")
        self.assertIn("invoke-static {p0, p1}, Le/e/a/FlatUi191;->follow234",new)
        self.assertIn("return-void",new)
if __name__=="__main__":unittest.main()
