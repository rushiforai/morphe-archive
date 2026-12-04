import unittest
from like_hook import add_like_feedback, HOOK

BASE='''.method public static like(Landroid/widget/Button;Z)V
    .registers 22
    invoke-virtual/range {v17 .. v18}, Landroid/widget/Button;->setBackground(Landroid/graphics/drawable/Drawable;)V
    if-eqz v0, :cond_0
    return-void
    :cond_0
    return-void
.end method
'''
class LikeHookTest(unittest.TestCase):
    def test_multiple_returns(self):
        result=add_like_feedback(BASE)
        self.assertEqual(result.count(HOOK),1)
        self.assertEqual(result.count('return-void'),2)
        self.assertEqual(result.replace('\n\n    invoke-static/range {v17 .. v17}, '+HOOK,''),BASE)
    def test_nonrange_receiver(self):
        raw=BASE.replace('invoke-virtual/range {v17 .. v18}','invoke-virtual {v3, v4}')
        self.assertIn('invoke-static/range {v3 .. v3}, '+HOOK,add_like_feedback(raw))
    def test_parameter_receiver(self):
        raw=BASE.replace('v17 .. v18','p0 .. p1')
        self.assertIn('invoke-static/range {p0 .. p0}, '+HOOK,add_like_feedback(raw))
    def test_missing(self):
        with self.assertRaises(ValueError):add_like_feedback(BASE.replace('->setBackground','->setForeground'))
    def test_duplicate(self):
        line=BASE.splitlines()[2]
        with self.assertRaises(ValueError):add_like_feedback(BASE.replace(line,line+'\n'+line))
    def test_double_install(self):
        with self.assertRaises(ValueError):add_like_feedback(add_like_feedback(BASE))
if __name__=='__main__':unittest.main()
