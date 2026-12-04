#!/usr/bin/env python3
import importlib.util
import unittest
from pathlib import Path
p=Path(__file__).with_name("integrate_cast.py")
spec=importlib.util.spec_from_file_location("integrate_cast",p)
m=importlib.util.module_from_spec(spec)
spec.loader.exec_module(m)
class Test(unittest.TestCase):
    def test_relocate_exact_names(self):
        a="Landroidx/core/Foo;"
        b="Lcom/google/android/gms/Test;"
        raw=".class public "+a+"\n.super Ljava/lang/Object;\n"
        other=".class public "+b+"\n.super "+a+'\n    const-string v0, "androidx.core.Foo"\n'
        out=m.move_donor({a:raw,b:other})
        self.assertIn(m.relocated(a),out)
        self.assertIn("app.nicoid.castvendor.androidx.core.Foo",out[b])
        self.assertIn(m.relocated(a),out[b])
    def test_abi_guard(self):
        old=".class public Lfoo/A;\n.super Ljava/lang/Object;\n.method public static f()V\n.end method\n"
        m.assert_abi(old,old,"Lfoo/A;")
        with self.assertRaisesRegex(ValueError,"ABI"):
            m.assert_abi(old,old.replace("public static","private static"),"Lfoo/A;")
    def test_r8_clinit_is_not_callable_abi(self):
        old=".class public Lfoo/A;\n.super Ljava/lang/Object;\n.field public static value:I\n.method static constructor <clinit>()V\n    .locals 0\n    return-void\n.end method\n.method public static f()V\n.end method\n"
        new=old.replace(".method static constructor <clinit>()V\n    .locals 0\n    return-void\n.end method\n","").replace("value:I\n","value:I = 0x0\n")
        m.assert_abi(old,new,"Lfoo/A;",optimized=True)
        with self.assertRaisesRegex(ValueError,"ABI"):
            m.assert_abi(old,new,"Lfoo/A;")
        with self.assertRaisesRegex(ValueError,"ABI"):
            m.assert_abi(old,new.replace("public static f()V","private static f()V"),"Lfoo/A;",optimized=True)
        with self.assertRaisesRegex(ValueError,"ABI"):
            m.assert_abi(old,new.replace(".field public static value:I = 0x0\n",""),"Lfoo/A;",optimized=True)
        with self.assertRaisesRegex(ValueError,"flags"):
            m.assert_abi(old,new.replace(".class public",".class public final"),"Lfoo/A;",optimized=True)
    def test_resource_initializer_remains_protected(self):
        old=".class public Lfoo/R$styleable;\n.super Ljava/lang/Object;\n.field public static arr:[I\n.method static constructor <clinit>()V\n    .locals 0\n    return-void\n.end method\n"
        new=old.replace(".method static constructor <clinit>()V\n    .locals 0\n    return-void\n.end method\n","")
        with self.assertRaisesRegex(ValueError,"Resource initializer"):
            m.assert_abi(old,new,"Lfoo/R$styleable;",optimized=True)
    def test_r8_guided_closure_preserves_original_dependency_chain(self):
        a=m.VENDOR+"androidx/core/A;"
        b=m.VENDOR+"androidx/core/B;"
        c=m.VENDOR+"androidx/core/C;"
        d=m.VENDOR+"androidx/core/D;"
        g="Lcom/google/android/gms/Test;"
        def raw(name,body=""):
            return ".class public "+name+"\n.super Ljava/lang/Object;\n"+body
        classes={a:raw(a,".method public Load("+b+")V\n.end method\n"),
                 b:raw(b,'const-string v0, "'+m.dotted(c)+'"\n'),
                 c:raw(c),d:raw(d),g:raw(g)}
        removed,report=m.select_closed_removals(classes,{a},{g})
        self.assertEqual(removed,{d})
        self.assertEqual(report["restored_by_baseline_closure"],2)
    def test_never_prune_shared_or_dynamic_class(self):
        vendor=m.VENDOR+"androidx/core/"
        root=vendor+"Root;"
        parcel=vendor+"Parcel;"
        native=vendor+"Native;"
        private=vendor+"Private;"
        gms="Lcom/google/android/gms/Test;"
        raw=lambda n,body="":".class public "+n+"\n.super Ljava/lang/Object;\n"+body
        classes={root:raw(root),parcel:raw(parcel,".implements Landroid/os/Parcelable;\n"),
                 native:raw(native,".method public native f()V\n.end method\n"),
                 private:raw(private),gms:raw(gms)}
        self.assertEqual(m.select_closed_removals(classes,set(),{root})[0],{private})
    def test_arrays_and_original_namespace_references(self):
        a=m.VENDOR+"androidx/core/Foo;"
        b=m.VENDOR+"androidx/core/Bar;"
        index,simple=m.alias_index({a,b})
        value=".method public getList([Landroidx/core/Foo;)"+b+'\nconst-string v0, "Bar"\n'
        self.assertEqual(m.text_references(value,index,simple),{a,b})
    def test_reflection_names(self):
        n="Lapp/nicoid/castvendor/androidx/core/Foo;"
        lookup={"androidx.core.Foo":{n},"androidx/core/Foo":{n}}
        self.assertEqual(m.names_from_text("androidx.core.Foo",lookup),{n})
        self.assertEqual(m.names_from_text("Landroidx/core/Foo;",lookup),{n})
        self.assertFalse(m.names_from_text("androidx.core.FooBar",lookup))
    def test_member_resolution(self):
        raw=".super Ljava/lang/Object;\n.method public f()V\n.end method\n"
        x={"La;":m.abi(raw),"Lb;":m.abi(".super La;\n")}
        self.assertTrue(m.resolve(x,"Lb;","f()V"))
        self.assertFalse(m.resolve(x,"Lb;","g()V"))
if __name__=="__main__":
    unittest.main()
