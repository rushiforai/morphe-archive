import unittest
from encoding import canonical_method as c

BASE=''' .method public static lookup()V
    .registers 2

    const-string v0, "取消全選"
    goto :goto_0

    :goto_0
    return-void

    :sswitch_data_0
    .sparse-switch
        0x1 -> :goto_0
    .end sparse-switch

    nop

    :pswitch_data_0
    .packed-switch 0x0
        :goto_0
    .end packed-switch
.end method
'''
NEW=BASE.replace('const-string v0','const-string/jumbo v0').replace('goto :goto_0','goto/16 :goto_0').replace('    nop\n\n','').replace('    :sswitch_data_0','    nop\n\n    :sswitch_data_0')
class TestEncoding(unittest.TestCase):
    def test_relocation(self): self.assertEqual(c(BASE),c(NEW))
    def test_operands(self):
        for a,b in [('取消全選','取消'),('v0,','v1,'),('0x1 ->','0x2 ->'),('goto/16 :goto_0','goto/16 :goto_1'),('.registers 2','.registers 3'),('return-void','throw v0'),('    :goto_0','    :goto_1')]:
            with self.subTest(a=a,b=b):self.assertNotEqual(c(NEW),c(NEW.replace(a,b)))
    def test_reachable_nop(self): self.assertNotEqual(c(BASE),c(BASE.replace('    const-string','    nop\n    const-string',1)))
    def test_labelled_nop(self): self.assertNotEqual(c(NEW),c(NEW.replace('    nop','    :goto_1\n    nop',1)))
    def test_debug(self): self.assertNotEqual(c(NEW),c(NEW.replace('    nop','    .line 77\n    nop',1)))
    def test_fallthrough(self): self.assertIn('nop',c('    const/4 v0, 0x0\n    nop\n    :array_0\n    .array-data 1\n    .end array-data'))
    def test_literal(self): self.assertNotEqual(c('    const-string v0, "goto/16 :goto_0"'),c('    const-string v0, "goto :goto_0"'))
if __name__=='__main__':unittest.main()
