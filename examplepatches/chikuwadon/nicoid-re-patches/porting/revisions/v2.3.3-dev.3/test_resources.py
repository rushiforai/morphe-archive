#!/usr/bin/env python3
import unittest,struct
from menu_resources import *
class Resources(unittest.TestCase):
    def test_shape(self):
        data=shape_xml()
        self.assertEqual(u(data,4),len(data))
        found=[]
        for _,k,head,c in chunks(data,8):
            if k==0x102:
                found.append((u(c,20),h(c,28)))
                if h(c,28):
                    q=16+h(c,24)
                    self.assertEqual(h(c,q+12),8)
        self.assertEqual(found,[(8,0),(9,1),(10,1),(11,4)])
    def test_append_pool(self):
        old=string_pool(["original"])
        new=append_pool(old,"extra",1)
        self.assertEqual(u(new,8),2)
        self.assertEqual(u(new,4),len(new))
        base=u(new,20)
        self.assertEqual(new[base:base+11],old[u(old,20):u(old,20)+11])
        q=base+u(new,32)
        self.assertEqual(new[q:q+8],b"\x05\x05extra\0")
    def test_style_inventory(self):
        raw=H(16,1)+P(7,0,1)+value_map(POPUP,0x1c,0xff000000)
        count=401;head=84;offsets=[0xffffffff]*count;offsets[0x180]=0
        hdr=H(0x201,head)+P(head+count*4+len(raw))+bytes([16,0,0,0])+P(count,head+count*4)+P(64)+bytes(60)
        data=hdr+P(*offsets)+raw
        report=[];out=style_chunk(data,{},report)
        self.assertEqual(u(out,4),len(out))
        p=u(out,16);self.assertEqual(u(out,p+12),3)
        vals={u(out,q):u(out,q+8) for q in range(p+16,len(out),12)}
        self.assertEqual(vals,{POPUP:DRAWABLE,ANIM:0x7f100003,ELEV:1})
        self.assertEqual(len(report),1)
if __name__=="__main__":unittest.main()
