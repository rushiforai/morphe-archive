"""Strict cumulative text/Java ownership and mutation rejection."""
from pathlib import Path
from tempfile import TemporaryDirectory
from unittest.mock import patch
import difflib
import json
import unittest
import reproduce as r

class CumulativeTest(unittest.TestCase):
    def test_expected_public_contract(self):
        contract=r.lock()
        self.assertEqual({k:len(v) for k,v in contract['owners'].items()},{'helper':15,'material':2,'native':3})
        self.assertEqual(len(contract['immutable_members']),152)
        self.assertEqual(len(r.source_files()),3)
        self.assertEqual(len({p.name for p in r.source_files()}),3)

    def test_strict_owner_changes(self):
        lock=r.lock()
        for mutate in (
          lambda x:x['owners']['native'].update(x['owners']['helper']),
          lambda x:x['owners']['helper']['Le/e/a/PatchVersion237;'].update(expected='invalid'),
          lambda x:x.update(approved_predecessor='0'*64),
          lambda x:x['owners']['material']['Le/e/a/WebTlsDevice267;'].update(kind='patch'),
          lambda x:x['owners']['native'].update({'Landroid/Bad;':dict(next(iter(x['owners']['native'].values())))}),
        ):
            o=json.loads(json.dumps(lock));mutate(o)
            with TemporaryDirectory() as t:
                work=Path(t);(work/'cumulative').mkdir();(work/'cumulative/owners.json').write_text(json.dumps(o))
                with patch.object(r,'HERE',work),self.assertRaises(ValueError):
                    r.lock()

    def test_no_fuzzy_edit(self):
        with TemporaryDirectory() as tmp:
            p=Path(tmp);src=p/'base';delta=p/'delta'
            src.write_text('old\n');delta.write_text('--- base.smali\n+++ current.smali\n@@ -1 +1 @@\n-old\n+new\n')
            row={'before':r.digest(b'old\n'),'expected':r.digest(b'new\n')}
            r.apply_patch(src,delta,p/'dest',row)
            self.assertEqual((p/'dest').read_text(),'new\n')
            for changed in (dict(row,before='0'*64),dict(row,expected='0'*64)):
                target=p/('failure'+str(len(list(p.iterdir()))))
                with self.assertRaises(ValueError):r.apply_patch(src,delta,target,changed)
            with self.assertRaises(ValueError):r.apply_patch(src,delta,p/'dest',row)

if __name__=='__main__':unittest.main()
