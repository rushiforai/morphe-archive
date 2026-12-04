#!/usr/bin/env python3
import unittest
import optimize_locals as opt

class DebugLocalPolicy(unittest.TestCase):
    def test_preserves_code_and_line_records(self):
        raw=('.class public Lapp/nicoid/castvendor/Test;\n'
             '.super Ljava/lang/Object;\n.source "Test.java"\n'
             '.method public f(I)V\n    .registers 2\n'
             '    .param p1, "arg" # I\n'
             '    .prologue\n    .line 42\n'
             '    .local v0, "x":I\n    const/4 v0, 0x0\n'
             '    .end local v0\n    .line 43\n'
             '    .restart local v0 # "x":I\n'
             '    const-string v0, ".local v0"\n'
             '    .epilogue\n    return-void\n.end method\n')
        expected=raw.replace('    .local v0, "x":I\n','').replace(
            '    .end local v0\n','').replace('    .restart local v0 # "x":I\n','')
        self.assertEqual(opt.strip_local(raw),(expected,3))
        self.assertNotEqual(opt.norm(expected),opt.norm(expected.replace(".line 42",".line 44")))
        self.assertNotEqual(opt.norm(expected),opt.norm(expected.replace("0x0","0x1")))
        self.assertNotEqual(opt.norm(expected),opt.norm(expected.replace('"arg"','"other"')))
    def test_no_method_or_nonlocal(self):
        raw='.class public LTest;\n    .local v0, "x":I\n'
        self.assertEqual(opt.strip_local(raw),(raw,0))
        raw='.method public f()V\n    .locals 1\n    return-void\n.end method\n'
        self.assertEqual(opt.strip_local(raw),(raw,0))
    def test_jumbo_and_blank_only(self):
        self.assertEqual(opt.norm('    const-string/jumbo v0, "x"\n\n'),
                         opt.norm('    const-string v0, "x"\n'))
        self.assertNotEqual(opt.norm('    const-string v0, "x"\n'),
                            opt.norm('    const-string v0, "y"\n'))

if __name__=="__main__":unittest.main()
