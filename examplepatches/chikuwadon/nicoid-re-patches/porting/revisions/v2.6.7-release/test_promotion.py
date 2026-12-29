"""Reject unstable/foreign promotions; keep approved dev definitions as source."""
from pathlib import Path
import tempfile
import unittest
import json
import reproduce as stable

class StableTests(unittest.TestCase):
    def test_only_display_owner_changes(self):
        prior=stable.accepted.reviewed();new=stable.reviewed()
        self.assertNotEqual(prior['owners']['helper'][stable.TYPE]['expected'],
                            new['owners']['helper'][stable.TYPE]['expected'])
        new['owners']['helper'][stable.TYPE]['expected']=prior['owners']['helper'][stable.TYPE]['expected']
        self.assertEqual(prior,new)
        self.assertEqual(stable.lock()['changed_members'],
            json.loads((stable.REV/('v'+stable.DEV)/'candidate.json').read_text())['changed_members'])

    def test_wrong_promotion_is_rejected_before_tools(self):
        with tempfile.TemporaryDirectory() as t:
            w=Path(t);out=w/'out'
            for version,delta in (('3.0.0',stable.HERE/'display.patch'),
                                  (stable.VERSION,w/'wrong.patch'),
                                  (stable.DEV,stable.HERE/'display.patch')):
                with self.subTest(version=version),self.assertRaises(ValueError):
                    stable.r.raw(w/'unreviewed-base',w/'cache',w,out,stable.reviewed(),version=version,display_patch=delta)
            self.assertFalse(out.exists())

if __name__=='__main__':unittest.main()
