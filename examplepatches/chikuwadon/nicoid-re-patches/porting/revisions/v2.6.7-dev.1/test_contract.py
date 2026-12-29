"""Reject a competing owner, stale class scope and invalid classes before build."""
from pathlib import Path
from tempfile import TemporaryDirectory
import json
import unittest
from unittest.mock import patch
import reproduce as r
import registry_current as reg

def declarations(path,items):
    for name,scope in zip(r.FEATURES,items):
        folder=path/name;folder.mkdir()
        (folder/'ownership.json').write_text(json.dumps(scope))
def helper(replace=(),add=()):
    return {'helper':{'replace':list(replace),'add':list(add)}}

class ScopeTest(unittest.TestCase):
    def run_plan(self,*items):
        with TemporaryDirectory() as t:
            p=Path(t)
            declarations(p, list(items)+[{}]*(len(r.FEATURES)-len(items)))
            with patch.object(r,'HERE',p):return r.plan()
    def test_scoped_features(self):
        self.assertEqual(self.run_plan(helper(['Le/e/a/X;']),helper(add=['Le/e/a/Y;']))['tls']['helper']['add'],{'Le/e/a/Y;'})
    def test_duplicate_or_conflict(self):
        for a,b in [(helper(['Le/e/a/X;','Le/e/a/X;']),{}),(helper(['Le/e/a/X;']),helper(add=['Le/e/a/X;'])),
                    (helper(['Le/e/a/PatchVersion237;']),{}),(helper(['L../out;']),{}),({'foreign':{}},{}),
                    (helper(['Landroid/Foo;']),{})]:
            with self.subTest(a=a,b=b),self.assertRaises(ValueError):self.run_plan(a,b)
    def test_duplicate_owner_json_key(self):
        with self.assertRaises(ValueError):r.unique([('add',[]),('add',[])])
    def test_registry_fails_on_mismatched_constructor(self):
        with self.assertRaises(ValueError):reg.extract('.method static constructor <clinit>()V\n ->ADDED221:Ljava/util/Set;')

if __name__=='__main__':unittest.main()
