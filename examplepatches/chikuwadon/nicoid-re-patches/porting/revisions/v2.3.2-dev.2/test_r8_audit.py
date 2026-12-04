#!/usr/bin/env python3
"""Test multiple artifacts per coordinate and exact duplicate export rows."""
import importlib.util
import io
import tempfile
import unittest
from pathlib import Path
from zipfile import ZipFile

p=Path(__file__).with_name("audit_r8_donor.py")
spec=importlib.util.spec_from_file_location("audit_r8_donor",p)
audit=importlib.util.module_from_spec(spec)
spec.loader.exec_module(audit)

def jar(classes):
    stream=io.BytesIO()
    with ZipFile(stream,"w") as z:
        for name,body in classes.items():
            z.writestr(name,body)
    return stream.getvalue()

class RuntimeInventoryTest(unittest.TestCase):
    def test_multiple_files_per_coordinate(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp)
            (root/"one.jar").write_bytes(jar({"a/One.class":b"one","a/Shared.class":b"shared"}))
            with ZipFile(root/"two.aar","w") as z:
                z.writestr("classes.jar",jar({"a/Two.class":b"two","a/Shared.class":b"shared"}))
                z.writestr("libs/extra.jar",jar({"a/Conflict.class":b"x"}))
            (root/"three.jar").write_bytes(jar({"a/Conflict.class":b"y"}))
            (root/"coordinates.tsv").write_text("g:a:1\tone.jar\ng:a:1\ttwo.aar\ng:a:1\tone.jar\ng:b:1\tthree.jar\n")
            items,duplicates,declared=audit.runtime(root)
            self.assertEqual(len(items["g:a:1"]),2)
            self.assertEqual(len(declared),4)
            self.assertEqual(set(duplicates),{"a/Shared.class","a/Conflict.class"})
            self.assertEqual(len(duplicates["a/Shared.class"]),2)
            self.assertEqual(len({r["sha256"] for r in duplicates["a/Shared.class"]}),1)
            self.assertEqual(len({r["sha256"] for r in duplicates["a/Conflict.class"]}),2)
            self.assertEqual(audit.runtime(root),(items,duplicates,declared))
    def test_desugar_helpers_not_public_api(self):
        owner="Lapp/nicoid/castmigration/NicoidCastRoutes;"
        ia=owner[:-1]+"-IA;"
        orphan="Lapp/nicoid/castmigration/Unknown-IA;"
        named="Lapp/nicoid/castmigration/NicoidCastRoutes$Callback;"
        gms="Lcom/google/android/gms/cast/Session;"
        synthetic=gms[:-1]+"$$ExternalSyntheticLambda0;"
        declared_synthetic=gms[:-1]+"$$ExternalSyntheticLambda1;"
        classes={owner,ia,orphan,named,gms,synthetic,declared_synthetic}
        declared={gms[1:-1]+".class",declared_synthetic[1:-1]+".class"}
        protected,generated=audit.protected_types(classes,declared)
        self.assertEqual(generated,{ia,synthetic})
        self.assertEqual(protected,{owner,orphan,named,gms,declared_synthetic})
        # An unusual but declared classfile must never be exempted by spelling.
        protected,_=audit.protected_types(classes,declared|{ia[1:-1]+".class"})
        self.assertIn(ia,protected)
    def test_reject_bad_archive(self):
        with tempfile.TemporaryDirectory() as tmp:
            root=Path(tmp)
            (root/"bad.jar").write_bytes(b"not a jar")
            (root/"coordinates.tsv").write_text("g:a:1\tbad.jar\n")
            from zipfile import BadZipFile
            with self.assertRaises(BadZipFile):
                audit.runtime(root)
if __name__=="__main__":
    unittest.main()
