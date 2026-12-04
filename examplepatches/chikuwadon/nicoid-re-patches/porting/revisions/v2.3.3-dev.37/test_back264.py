import struct
import unittest
from back264 import TOP, LOGGER, previous, patch_manifest

def fixture(existing_top=False, omit_logger=False, extra=False):
    names = ["activity","name",previous.ACTIVITY,LOGGER,TOP,previous.ANDROID,previous.ATTR,"application","other"]
    raw=b""; offsets=[]
    for name in names:
        offsets.append(len(raw)); raw+=struct.pack("<H",len(name))+name.encode("utf-16le")+b"\0\0"
    raw+=b"\0"*((-len(raw))%4)
    start=28+len(offsets)*4
    pool=struct.pack("<HHIIIIII",1,28,start+len(raw),len(names),0,0,start,0)+struct.pack("<9I",*offsets)+raw
    ids=struct.pack("<HHI9I",0x180,8,44,0,0x01010003,0,0,0,0,previous.ATTR_ID,0,0)
    def el(tag,attrs):
        return struct.pack("<HHIIIIIHHHHHH",0x102,16,36+20*len(attrs),1,0xffffffff,0xffffffff,tag,20,20,len(attrs),0,0,0)+b"".join(struct.pack("<IIIHBBI",*a) for a in attrs)
    name=lambda value:(5,1,0xffffffff,8,0,3,value)
    opt=(5,6,0xffffffff,8,0,0x12,0xffffffff)
    body=pool+ids+el(0,[name(2),opt])+el(0,[name(3)]+([] if omit_logger else [opt]))+el(0,[name(4)]+([opt] if existing_top else []))+el(0,[name(8)]+([opt] if extra else []))
    return struct.pack("<HHI",3,8,len(body)+8)+body

class Tests(unittest.TestCase):
    def test_top_only(self):
        before=fixture()
        after=patch_manifest(before)
        self.assertEqual(len(after),len(before)+20)
        self.assertEqual(previous.chunks(before)[:-2],previous.chunks(after)[:-2])
        self.assertEqual(previous.chunks(before)[-1],previous.chunks(after)[-1])
    def test_reject_wrong_scope(self):
        for before in (fixture(existing_top=True),fixture(omit_logger=True),fixture(extra=True),b""):
            with self.assertRaises(ValueError):patch_manifest(before)
if __name__=="__main__":unittest.main()
