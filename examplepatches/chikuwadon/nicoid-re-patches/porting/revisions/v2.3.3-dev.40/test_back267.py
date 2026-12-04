import struct,unittest
from back267 import *
def fixture(extra=False,already=False):
    names=["activity","name",previous.ACTIVITY,LOGGER,TOP,LOGIN,previous.ANDROID,previous.ATTR,"other"]
    raw=b""; offsets=[]
    for name in names:
        offsets.append(len(raw));raw+=struct.pack("<H",len(name))+name.encode("utf-16le")+b"\0\0"
    raw+=b"\0"*((-len(raw))%4)
    start=28+4*len(names)
    pool=struct.pack("<HHIIIIII",1,28,start+len(raw),len(names),0,0,start,0)+struct.pack("<9I",*offsets)+raw
    ids=struct.pack("<HHI9I",0x180,8,44,0,0x01010003,0,0,0,0,0,previous.ATTR_ID,0)
    def el(value,opt):
        attrs=[(6,1,0xffffffff,8,0,3,value)]
        if opt:attrs.append((6,7,0xffffffff,8,0,0x12,0xffffffff))
        return struct.pack("<HHIIIIIHHHHHH",0x102,16,36+20*len(attrs),1,0xffffffff,0xffffffff,0,20,20,len(attrs),0,0,0)+b"".join(struct.pack("<IIIHBBI",*a) for a in attrs)
    body=pool+ids+el(2,True)+el(3,True)+el(4,True)+el(5,already)+el(8,extra)
    return struct.pack("<HHI",3,8,8+len(body))+body
class Tests(unittest.TestCase):
    def test_login_only(self):
        before=fixture();after=patch_manifest(before)
        self.assertEqual(len(after),len(before)+20)
        self.assertEqual(previous.chunks(before)[:-2],previous.chunks(after)[:-2])
        self.assertEqual(previous.chunks(before)[-1],previous.chunks(after)[-1])
    def test_reject(self):
        for value in (fixture(extra=True),fixture(already=True),b""):
            with self.assertRaises(ValueError):patch_manifest(value)
if __name__=="__main__":unittest.main()
