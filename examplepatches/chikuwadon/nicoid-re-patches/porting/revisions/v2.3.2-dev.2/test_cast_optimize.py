#!/usr/bin/env python3
import importlib.util
import unittest
from pathlib import Path

p=Path(__file__).resolve().parents[1]/"v2.3.0-release/tools/cast_optimize232.py"
spec=importlib.util.spec_from_file_location("cast_optimize",p)
mod=importlib.util.module_from_spec(spec)
spec.loader.exec_module(mod)
A="Lapp/nicoid/castvendor/androidx/core/Foo$$ExternalSyntheticLambda0;"
B="Lapp/nicoid/castvendor/androidx/core/Foo$$ExternalSyntheticLambda1;"
ROOT="Lcom/google/android/gms/cast/Test;"
def code(name, extra=""):
    return ".class public final synthetic "+name+"\n.super Ljava/lang/Object;\n\n.implements Ljava/lang/Runnable;\n"+extra

class Tests(unittest.TestCase):
    def test_unreferenced_synthetic_only(self):
        result=mod.graph_candidates({A:(None,code(A)),ROOT:(None,code(ROOT))},set())
        self.assertEqual(result,({A},{A}))
    def test_direct_and_reflection_incoming_references(self):
        for ref in (A, A[1:-1].replace("/","."), mod.simple(A)):
            self.assertEqual(mod.graph_candidates({A:(None,code(A)),ROOT:(None,code(ROOT,ref))},set())[1],set())
    def test_external_and_nested_ref(self):
        self.assertEqual(mod.graph_candidates({A:(None,code(A)),B:(None,code(B,A))},{mod.simple(B)})[1],set())
    def test_keep_non_synthetic_and_sdk_namespaces(self):
        self.assertFalse(mod.eligible(A,code(A).replace(" synthetic","")))
        self.assertFalse(mod.eligible(A,code(A,"\n.annotation runtime Lfoo/Bar;\n.end annotation")))
        self.assertFalse(mod.eligible(ROOT,code(ROOT)))
    def test_resource_encodings(self):
        for enc in ("utf-8","utf-16le"):
            self.assertIn(mod.simple(A),mod.resource_tokens(A[1:-1].replace("/",".").encode(enc)))
    def test_duplicate_inventory_not_a_merge(self):
        original="L"+A[len(mod.VENDOR):]
        info=mod.dependency_inventory({A:(None,code(A))},{original},set())
        self.assertEqual(len(info["unrelocated_counterparts"]),1)
        self.assertEqual(info["same_descriptor_in_helper_or_delta"],[])
if __name__=="__main__":
    unittest.main()
