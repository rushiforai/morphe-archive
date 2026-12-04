#!/usr/bin/env python3
import hashlib
import importlib.util
import subprocess
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch
p=Path(__file__).resolve().parents[1]/"v2.3.0-release/tools/fetch_kotlin.py"
spec=importlib.util.spec_from_file_location("fetch_kotlin",p)
mod=importlib.util.module_from_spec(spec)
spec.loader.exec_module(mod)

class Test(unittest.TestCase):
    def test_fallback_exact_digest_and_cache(self):
        payload=b"locked kotlin input"
        row={"url":mod.CENTRAL+"org/test/test.jar","sha256":hashlib.sha256(payload).hexdigest()}
        calls=[]
        def curl(args,check):
            calls.append(args[-3])
            if len(calls)==1:
                return subprocess.CompletedProcess(args,22)
            Path(args[-1]).write_bytes(payload)
            return subprocess.CompletedProcess(args,0)
        with tempfile.TemporaryDirectory() as tmp, patch.object(mod.subprocess,"run",side_effect=curl):
            out=Path(tmp)
            mod.fetch(row,out)
            self.assertEqual((out/"test.jar").read_bytes(),payload)
            self.assertEqual(len(calls),2)
            mod.fetch(row,out)
            self.assertEqual(len(calls),2)
    def test_reject_wrong_digest(self):
        row={"url":mod.CENTRAL+"org/test/test.jar","sha256":"0"*64}
        def curl(args,check):
            Path(args[-1]).write_bytes(b"bad")
            return subprocess.CompletedProcess(args,0)
        with tempfile.TemporaryDirectory() as tmp, patch.object(mod.subprocess,"run",side_effect=curl):
            with self.assertRaisesRegex(ValueError,"digest mismatch"):
                mod.fetch(row,Path(tmp))
            self.assertFalse((Path(tmp)/"test.jar").exists())
if __name__=="__main__":
    unittest.main()
