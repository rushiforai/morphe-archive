"""Verify the actual production APK epilogue with both published variants.
Host simulated Dart heap; not a substitute for live board/UI tests.
"""
import hashlib
import struct
import sys
import zipfile
from unicorn import UC_HOOK_CODE
from unicorn.arm64_const import *
from verify_image_ng_aot_probe import BASES, HEAP, STACK, STOP, fixture, row

CAVE=0xaa7000
SITE=0x73786c
TABLE=0xac0000
VISITS=TABLE+8+2048*24
VARIANT=TABLE+0xc010

def run(stock_lib,lib,base,number,wide,variant,rows,seq=2,count=None,stock=True,race=False):
    u,data=fixture(stock_lib,base,number,wide)
    u.mem_map(0x737000,0x1000)
    u.mem_write(0x737000,lib[0x737000:0x738000])
    u.mem_map(CAVE,0x1000)
    u.mem_write(CAVE,lib[CAVE:CAVE+0x1000])
    u.mem_map(TABLE,0x10000)
    u.mem_write(TABLE,struct.pack("<II",seq,len(rows) if count is None else count)+b"".join(rows))
    u.mem_write(VARIANT,struct.pack("<I",variant))
    if race:
        def invalidate(uc,addr,size,user):
            uc.mem_write(TABLE,struct.pack("<I",seq+2))
        u.hook_add(UC_HOOK_CODE,invalidate,begin=CAVE+0x4c,end=CAVE+0x4c)
    fp=STACK+0x1000
    null=HEAP+0x9001
    u.mem_write(fp,struct.pack("<QQQ",STACK+0x800,STOP,data))
    for reg,value in ((UC_ARM64_REG_X29,fp),(UC_ARM64_REG_X15,fp-8),
                      (UC_ARM64_REG_X22,null),(UC_ARM64_REG_X0,null+(0x20 if stock else 0x30))):
        u.reg_write(reg,value)
    heap=bytes(u.mem_read(HEAP,0x10000))
    u.emu_start(SITE,STOP,count=1000000)
    assert u.reg_read(UC_ARM64_REG_PC)==STOP
    assert u.reg_read(UC_ARM64_REG_X29)==STACK+0x800
    assert u.reg_read(UC_ARM64_REG_X15)==fp+16
    assert bytes(u.mem_read(HEAP,0x10000))==heap
    value=u.reg_read(UC_ARM64_REG_X0)
    assert value in (null+0x20,null+0x30)
    visits,matches=struct.unpack("<II",u.mem_read(VISITS,8))
    assert visits==int(stock)
    return value==null+0x20,matches

def main():
    with zipfile.ZipFile(sys.argv[1]) as z:
        stock=z.read("lib/arm64-v8a/libapp.so")
    with zipfile.ZipFile(sys.argv[2]) as z:
        lib=z.read("lib/arm64-v8a/libapp.so")
    print("production ELF",hashlib.sha256(lib).hexdigest())
    assert struct.unpack_from("<I",lib,SITE)[0]==0x14000000|(((CAVE-SITE)//4)&0x3ffffff)
    assert struct.unpack_from("<I",lib,CAVE+0x40)[0]==0xb9400a04
    h=struct.unpack_from("<16sHHIQQQIHHHHHH",lib)
    assert struct.unpack_from("<IIQQQQQQ",lib,h[5]+2*h[9])==(1,5,0x420000,0x420000,0x420000,0x687800,0x687800,0x10000)
    assert struct.unpack_from("<IIQQQQQQ",lib,h[5]+3*h[9])==(1,6,0xab0000,0xab0000,0xab0000,0x80,0x20000,0x10000)
    cases=0
    n="1234567890123"
    for board,base in enumerate(BASES,1):
        for wide in (False,True):
            for variant in (0,1):
                good=row(board,variant,n)
                wrong=row(board,1-variant,n)
                foreign=row(board%6+1,variant,n)
                for args,expected in (
                    (dict(rows=[good]),(False,1)),
                    (dict(rows=[wrong]),(True,0)),
                    (dict(rows=[foreign]),(True,0)),
                    (dict(rows=[]),(True,0)),
                    (dict(rows=[good],seq=0),(True,0)),
                    (dict(rows=[good],seq=3),(True,0)),
                    (dict(rows=[good],race=True),(True,0)),
                    (dict(rows=[good],count=2049),(True,0)),
                    (dict(rows=[good],stock=False),(False,0)),
                ):
                    assert run(stock,lib,base,n,wide,variant,**args)==expected,(board,wide,variant,args)
                    cases+=1
                assert run(stock,lib,base,n,wide,2,rows=[good])==(True,0)
                cases+=1
        print("PASS board",board,"CAT/THUMB and fail-open")
    print("PASS",cases,"production ELF hook cases")
    print("Host proof only; live board coverage is separate.")
if __name__=="__main__":
    main()
