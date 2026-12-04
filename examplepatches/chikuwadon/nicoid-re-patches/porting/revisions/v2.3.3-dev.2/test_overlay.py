#!/usr/bin/env python3
import unittest
import overlay as o
class OverlayTest(unittest.TestCase):
    def test_wrapper(self):
        raw=".class public final Le/e/a/UiDialogs;\n.super Ljava/lang/Object;\n\n.method public static secondaryButton(Landroid/widget/Button;)V\n    .registers 1\n    return-void\n.end method\n"
        result=o.wrap(raw,"secondaryButton(Landroid/widget/Button;)V","secondaryButton233Base(Landroid/widget/Button;)V","button233(Landroid/widget/Button;)V")
        self.assertIn(".method private static secondaryButton233Base",result)
        self.assertIn("invoke-static {p0}, Le/e/a/FlatUi191;->button233",result)
        self.assertIn("secondaryButton(Landroid/widget/Button;)V",o.prev.methods(result))
    def test_calls(self):
        raw=".class public final Le/e/a/Example;\n.super Ljava/lang/Object;\n\n.method public static show()V\n    .registers 22\n    invoke-virtual/range {v17 .. v21}, Landroid/widget/PopupWindow;->showAtLocation(Landroid/view/View;III)V\n    return-void\n.end method\n"
        result,count=o.hook_calls(raw,lambda s:True,"Landroid/widget/PopupWindow;->showAtLocation(","popup233(Landroid/widget/PopupWindow;)V",1,1)
        self.assertEqual(count,1)
        self.assertIn("invoke-static/range {v17 .. v17}",result)
        with self.assertRaises(ValueError):
            o.hook_calls(raw,lambda s:False,"Landroid/widget/PopupWindow;->showAtLocation(","popup233(Landroid/widget/PopupWindow;)V",1,1)
if __name__=="__main__":unittest.main()
