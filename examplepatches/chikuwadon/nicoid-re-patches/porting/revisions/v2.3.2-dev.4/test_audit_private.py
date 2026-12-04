import importlib.util
import unittest
from pathlib import Path
p=Path(__file__).with_name("audit_private.py")
spec=importlib.util.spec_from_file_location("audit_private",p)
m=importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)
class Test(unittest.TestCase):
    def test_only_private_synthetic_unreferenced(self):
        n=m.VENDOR+"androidx/Test;"
        def raw(name,flags="private static synthetic"):
            return ".class public "+n+"\n.super Ljava/lang/Object;\n.method "+flags+" "+name+"()V\n    .locals 0\n    return-void\n.end method\n"
        a=raw("lambda$unused")
        self.assertEqual([x[1] for x in m.select({n:a},{},[])[1]],["lambda$unused"])
        for ext in ('const-string v0, "lambda$unused"','invoke-static {}, '+n+'->lambda$unused()V'):
            self.assertEqual(m.select({n:a},{"Lapp/A;":ext},[])[1],[])
        self.assertEqual(m.select({n:a},{},["lambda$unused".encode("utf-16le")])[1],[])
        self.assertEqual(m.select({n:raw("lambda$unused","public static synthetic")},{},[])[1],[])
        self.assertEqual(m.select({n:raw("normal")},{},[])[1],[])
    def test_counterpart_not_equivalence_claim(self):
        n=m.VENDOR+"androidx/Test;"
        original="Landroidx/Test;"
        text=".class public "+n+"\n.super Ljava/lang/Object;\n"
        self.assertTrue(m.counterpart_inventory({n:text},{original:text.replace(n,original)})[0]["normalized_smali_equal"])
        self.assertFalse(m.counterpart_inventory({n:text},{original:text.replace(n,original).replace("public","final")})[0]["normalized_smali_equal"])
if __name__=="__main__":unittest.main()
