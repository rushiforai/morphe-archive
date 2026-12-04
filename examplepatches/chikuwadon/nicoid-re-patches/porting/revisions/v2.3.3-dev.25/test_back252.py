import unittest
from back252 import *
class Back252(unittest.TestCase):
    def test_attr_identity(self):
        self.assertEqual(ATTR_ID,0x0101066c)
        self.assertEqual(ACTIVITY,"com.sauzask.nicoid.NicoidSetting")
    def test_reject_unreviewed(self):
        with self.assertRaises(ValueError):patch_manifest(b"")
        with self.assertRaises(ValueError):resource_zip(b"")
        with self.assertRaises(ValueError):version_dex(b"")
    def test_string_pool_append(self):
        raw=b"\x01\0a\0\0\0\0\0"
        p=struct.pack("<HHIIIIII",1,28,40,1,0,0,32,0)+struct.pack("<I",0)+raw
        q=append_string(p,ATTR)
        self.assertEqual(strings(q)[0],["a",ATTR])
        self.assertEqual(strings(q)[1][0],0)
        with self.assertRaises(ValueError):append_string(q,ATTR)
if __name__=="__main__":unittest.main()
