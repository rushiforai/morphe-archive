"""Verify actual ThumbDialog/ThumbOrCatCNI branch entry and capture ABI in Unicorn.
This is a host proof, not a deployed menu or real Flutter isolate.
"""
import hashlib
import struct
import sys
import zipfile
from pathlib import Path
from verify_image_ng_aot_probe import fixture, BASES, HEAP, STACK
from unicorn.arm64_const import *

CAVE=0xaa7400
EVENTS=0xacc020
SITES=((0x873880,0xaa7400,1),(0x873958,0xaa7420,0),(0x873af4,0xaa7440,2))
def branch(site,target):
    return struct.pack("<I",0x14000000|(((target-site)//4)&0x3ffffff))

def prepare(lib,code,base,number,wide):
    u,data=fixture(lib,base,number,wide)
    u.mem_map(0xaa7000,0x1000)
    u.mem_write(CAVE,code)
    u.mem_map(0xacc000,0x4000)
    for site,target,variant in SITES:
        assert lib[site:site+4].hex()==("810080d2" if variant==2 else "01b040b8")
        u.mem_write(site,branch(site,target))
    return u,data

def run(u,data,variant,cid=None):
    site,target,_=next(s for s in SITES if s[2]==variant)
    widget=HEAP+0x8001
    u.mem_write(widget-1,struct.pack("<I",(cid if cid is not None else (3834 if variant==2 else 3835))<<12))
    u.mem_write(widget+0xb,struct.pack("<I",data&0xffffffff))
    fp=STACK+0x1000
    u.mem_write(fp-8,struct.pack("<Q",widget))
    u.reg_write(UC_ARM64_REG_X29,fp)
    u.reg_write(UC_ARM64_REG_X15,fp-0x60)
    u.reg_write(UC_ARM64_REG_X28,HEAP>>32)
    u.reg_write(UC_ARM64_REG_X0,widget)
    before=bytes(u.mem_read(HEAP,0x10000))
    u.emu_start(site,site+4,count=10000)
    assert u.reg_read(UC_ARM64_REG_PC)==site+4
    assert u.reg_read(UC_ARM64_REG_X29)==fp
    assert u.reg_read(UC_ARM64_REG_X15)==fp-0x60
    assert bytes(u.mem_read(HEAP,0x10000))==before
    if variant==2:
        assert u.reg_read(UC_ARM64_REG_X1)==4
    else:
        assert u.reg_read(UC_ARM64_REG_X0)==widget
        assert u.reg_read(UC_ARM64_REG_X1)==data&0xffffffff

def read_record(u,address):
    seq,board,variant,n=struct.unpack("<IBBB",bytes(u.mem_read(address,7)))
    return seq,board,variant,bytes(u.mem_read(address+7,n)) if 0<n<=20 else b""

def main():
    with zipfile.ZipFile(sys.argv[1]) as z:lib=z.read("lib/arm64-v8a/libapp.so")
    code=Path(sys.argv[2]).read_bytes()
    assert hashlib.sha256(code).hexdigest()=="7a54ad04616eafd859445e75550e31af9ab20e74cfba3273d16cea4f4111c4b7"
    checks=0
    for board,base in enumerate(BASES,1):
        for wide in (False,True):
            for alias in ([base,base.replace("https:","http:")] if board<=3 else [base]):
                for variant in (0,1):
                    number="1234567890123"
                    u,data=prepare(lib,code,alias,number,wide)
                    run(u,data,variant)
                    assert read_record(u,EVENTS+0x60+28)==(2,board,variant,number.encode())
                    run(u,data,2)
                    assert read_record(u,EVENTS+8)==(4,board,2,number.encode())
                    # Wrong widget must invalidate prior menu event, not register stale selection.
                    run(u,data,2,cid=3835)
                    assert read_record(u,EVENTS+8)[0]==0
                    checks+=3
    for base,number in [(BASES[0],"123"),(BASES[0],"123456789012X"),("https://invalid.example/","1234567890123")]:
        u,data=prepare(lib,code,base,number,False)
        run(u,data,1)
        run(u,data,2)
        assert bytes(u.mem_read(EVENTS,4))==b"\0"*4
        assert read_record(u,EVENTS+8)[0]==0
        checks+=2
    print("PASS",checks,"actual capture-hook branch cases; six boards, CAT/THUMB, narrow/wide strings, stale menu invalidation")
    print("NOT VERIFIED: running Flutter capture, native menu action, rebuild.")
if __name__=="__main__":main()
