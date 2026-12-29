"""Keep approved definitions; reject arbitrary version or resource overrides."""
from pathlib import Path
import tempfile
import unittest
import reproduce as s
class SuccessorTests(unittest.TestCase):
    def test_only_display_owner(self):
        old=s.r.lock();new=s.reviewed()
        self.assertNotEqual(old['owners']['helper'][s.r.TAG]['expected'],new['owners']['helper'][s.r.TAG]['expected'])
        new['owners']['helper'][s.r.TAG]['expected']=old['owners']['helper'][s.r.TAG]['expected']
        self.assertEqual(old,new)
    def test_reject_wrong_owners(self):
        with tempfile.TemporaryDirectory() as t:
            w=Path(t)
            for version,display,tls in ((s.VERSION,s.HERE/'display.patch',w/'wrong.py'),
                                        ('2.6.8-dev.4',s.HERE/'display.patch',s.HERE/'tls/change.py'),
                                        (s.r.VERSION,s.HERE/'display.patch',s.HERE/'tls/change.py')):
                with self.subTest(version=version),self.assertRaises(ValueError):
                    s.r.raw(w/'wrong',w,w,w/'out',s.reviewed(),version=version,display_patch=display,tls_change=tls)
            self.assertFalse((w/'out').exists())
if __name__=='__main__':unittest.main()
