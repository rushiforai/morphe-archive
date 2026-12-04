import struct
import unittest
from back253 import LOGGER, previous, patch_manifest

def fixture():
    names = ["activity", "name", previous.ACTIVITY, LOGGER, previous.ANDROID, previous.ATTR, "application"]
    raw = b""
    offsets = []
    for name in names:
        offsets.append(len(raw))
        raw += struct.pack("<H",len(name))+name.encode("utf-16le")+b"\0\0"
    raw += b"\0"*((-len(raw))%4)
    start = 28+len(offsets)*4
    pool = struct.pack("<HHIIIIII",1,28,start+len(raw),len(names),0,0,start,0)+struct.pack("<7I",*offsets)+raw
    ids = struct.pack("<HHI7I",0x180,8,36,0,0x01010003,0,0,0,previous.ATTR_ID,0)
    def element(tag, attrs):
        return struct.pack("<HHIIII IHHHHHH",0x102,16,36+20*len(attrs),1,0xffffffff,0xffffffff,tag,20,20,len(attrs),0,0,0)+b"".join(struct.pack("<IIIHBBI",*a) for a in attrs)
    name = lambda value:(4,1,0xffffffff,8,0,3,value)
    attr = (4,5,0xffffffff,8,0,0x12,0xffffffff)
    body=pool+ids+element(0,[name(2),attr])+element(0,[name(3)])
    return struct.pack("<HHI",3,8,len(body)+8)+body

class Tests(unittest.TestCase):
    def test_only_logger(self):
        before=fixture()
        after=patch_manifest(before)
        self.assertEqual(len(after),len(before)+20)
        with self.assertRaises(ValueError): patch_manifest(after)
    def test_bad_xml(self):
        with self.assertRaises(ValueError): patch_manifest(b"")
if __name__=="__main__":unittest.main()
