#!/usr/bin/env python3
"""Offline regression tests for the narrow runtime overlay and CI routes."""
import unittest
from pathlib import Path
import overlay as o

ROOT=Path(__file__).resolve().parents[3]
FACTORY=Path(__file__).with_name("ripple233.smali").read_text(encoding="utf-8")
FIXTURE=(".class public final Le/e/a/UiDialogs;\n.super Ljava/lang/Object;\n\n"
         "# direct methods\n.method public static "+o.ACTION+"\n    .registers 19\n"
         "    invoke-static {v1}, Le/e/a/UiDialogs;->primaryAccent(Landroid/content/Context;)I\n"
         "    new-instance v11, Landroid/graphics/drawable/InsetDrawable;\n"
         "    new-instance v11, Landroid/graphics/drawable/ColorDrawable;\n"
         +o.ALLOC+"\n"+o.CTOR+"\n"+o.SET+"\n"
         "    invoke-static {v1}, Le/e/a/UiDialogs;->actionTextAccent(Landroid/content/Context;)I\n"
         "    return-void\n.end method\n\n.method private static untouched()V\n"
         "    .registers 0\n    return-void\n.end method\n")

class MotionTest(unittest.TestCase):
    def test_only_approved_action_and_factory(self):
        result=o.update_class(FIXTURE,FACTORY)
        o.verify_class(FIXTURE,result,FACTORY)
        self.assertIn(o.CALL,result)
        self.assertNotIn(o.CTOR,result)
        self.assertEqual(o.methods(FIXTURE)["untouched()V"],o.methods(result)["untouched()V"])
        self.assertEqual(set(o.methods(result))-set(o.methods(FIXTURE)),{o.FACTORY})
    def test_unexpected_constructor_rejected(self):
        with self.assertRaises(ValueError):
            o.update_class(FIXTURE.replace(o.CTOR,o.CTOR.replace("v9","v8")),FACTORY)
    def test_duplicate_constructor_rejected(self):
        with self.assertRaises(ValueError):
            o.update_class(FIXTURE.replace(o.CTOR,o.CTOR+"\n"+o.CTOR),FACTORY)
    def test_unrelated_change_rejected(self):
        result=o.update_class(FIXTURE,FACTORY).replace(".registers 0\n    return-void",".registers 1\n    return-void")
        with self.assertRaises(ValueError):o.verify_class(FIXTURE,result,FACTORY)
    def test_factory_policy(self):
        self.assertIn("DialogColors;->onAccent(I)I",FACTORY)
        self.assertIn("UiDialogs;->primaryAccent",FACTORY)
        self.assertIn("UiDialogs;->actionTextAccent",FACTORY)
        self.assertIn("PanelUi;->round",FACTORY)
        self.assertIn("const/high16 v2, 0x33000000",FACTORY)
        self.assertIn("ushr-int/lit8 v1, v1, 0x18",FACTORY)
        self.assertNotIn("Switch",FACTORY)
        self.assertNotIn("setOnTouchListener",FACTORY)
        self.assertNotIn("setStateListAnimator",FACTORY)
    def test_label_canonicalization(self):
        self.assertEqual(o.normalize_body(FACTORY),o.normalize_body(FACTORY.replace(":cond_secondary",":cond_0").replace(":cond_fallback",":cond_1").replace(":goto_color",":goto_0")))
    def test_routes(self):
        import re
        read=lambda p:(ROOT/p).read_text(encoding="utf-8")
        wf=read(".github/workflows/private-build.yml")
        stage=read("porting/revisions/v2.3.0-release/gradle/stage.sh")
        ql=read(".github/workflows/codeql-advanced.yml")
        props=read("gradle.properties")
        versions=re.findall(r"(?m)^version\s*=\s*(\S+)\s*$",props)
        self.assertEqual(len(versions),1)
        version=versions[0]
        if version=="2.3.3-dev.1":
            # Original assertions remain active on the historical checkout.
            self.assertIn("v2.3.3-dev.1",wf)
            self.assertIn("porting/revisions/v2.3.3-dev.1/build_candidate.sh",wf)
            self.assertIn("porting/revisions/v2.3.3-dev.1/build_candidate.sh",stage)
            self.assertIn("2[.]3[.]3-dev[.]1",ql)
            return
        if version=="2.4.0":
            # Stable promotion uses the immutable release path, not the dev dispatcher.
            import subprocess, sys
            subprocess.run([sys.executable, str(ROOT/"porting/tests/VerifyV240ReleaseContract.py")], cwd=ROOT, check=True)
            self.assertIn('"$version" == 2.4.0',stage)
            self.assertIn('verify-release-mpp.py" check 2.4.0',stage)
            patterns=re.findall(r"grep -Eq '([^']+)' gradle\.properties",ql)
            self.assertTrue(any(re.fullmatch(p.replace("[[:space:]]",r"\s"),"version = "+version)
                                for p in patterns if "[.]3[.]3-dev[.]" in p and "(" in p),
                            "No cumulative CodeQL route for "+version)
            return
        # A cumulative candidate uses the reviewed dispatcher, not dev.1.
        match=re.fullmatch(r"2\.3\.3-dev\.(\d+)",version)
        if version != "2.4.0-rc.1":
            self.assertIsNotNone(match,"Review routes for the new version family")
            self.assertGreaterEqual(int(match.group(1)),11)
        dispatcher="porting/revisions/v2.3.3-dev.11/build_candidate.sh"
        runner="porting/revisions/v"+version+"/build_candidate.sh"
        gate='"$version" == "'+version+'"'
        self.assertIn(gate,wf)
        self.assertIn('echo "ui233=true"',wf)
        self.assertIn("run: bash "+dispatcher,wf)
        self.assertIn('"$version" == '+version,stage)
        self.assertIn("bash \"$repo/"+dispatcher+"\"",stage)
        self.assertTrue((ROOT/runner).is_file())
        if version=="2.4.0-rc.1" or int(match.group(1))>=24:
            self.assertIn('exec bash "$repo/'+runner+'"',read(dispatcher))
        patterns=re.findall(r"grep -Eq '([^']+)' gradle\.properties",ql)
        self.assertTrue(any(re.fullmatch(p.replace("[[:space:]]",r"\s"),"version = "+version)
                            for p in patterns if "[.]3[.]3-dev[.]" in p and "(" in p),
                        "No CodeQL route for "+version)

if __name__=="__main__":unittest.main()
