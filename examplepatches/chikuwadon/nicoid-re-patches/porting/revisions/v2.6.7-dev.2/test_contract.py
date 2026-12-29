from pathlib import Path
from tempfile import TemporaryDirectory
import json
import unittest
from unittest.mock import patch
import reproduce as r

def helper(replace=(),add=()):
    return {'helper':{'replace':list(replace),'add':list(add)}}

class ScopeTests(unittest.TestCase):
    def exercise(self,a,b):
        with TemporaryDirectory() as t:
            folder=Path(t)
            for name,scope in zip(r.FEATURES,(a,b)):
                (folder/name).mkdir()
                (folder/name/'ownership.json').write_text(json.dumps(scope))
            with patch.object(r,'HERE',folder):return r.plan()
    def test_disjoint(self):
        self.assertEqual(self.exercise(helper(['Le/e/a/Clock;']),{})['comment']['helper']['replace'],{'Le/e/a/Clock;'})
    def test_wrong_ownership(self):
        for a,b in [(helper(['Le/e/a/X;']),helper(add=['Le/e/a/X;'])),
                    (helper(['Le/e/a/X;','Le/e/a/X;']),{}),
                    (helper(['Le/e/a/PatchVersion237;']),{}),
                    (helper(['Landroid/Bad;']),{}),({'bogus':{}},{})]:
            with self.subTest(a=a,b=b),self.assertRaises(ValueError):self.exercise(a,b)
    def test_duplicate_json(self):
        with self.assertRaises(ValueError):r.prior.unique([('add',[]),('add',[])])
if __name__=='__main__':unittest.main()
