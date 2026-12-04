"""Validate the actual AOT hook in each supplied candidate APK using Unicorn."""
import struct
import sys
import zipfile
from unicorn import Uc, UC_ARCH_ARM64, UC_MODE_ARM
from unicorn.arm64_const import *

for path in sys.argv[1:]:
    with zipfile.ZipFile(path) as z:
        b = z.read("lib/arm64-v8a/libapp.so")
    site = 0x90a1b8
    assert struct.unpack_from("<I", b, site)[0] == 0x94067252
    for n, cap, change in [(23,39,True),(27,39,True),(27,28,False),(22,39,False)]:
        u = Uc(UC_ARCH_ARM64, UC_MODE_ARM)
        u.mem_map(0x900000, 0x100000)
        u.mem_write(site, b[site:site+4])
        u.mem_map(0xaa6000, 0x2000)
        u.mem_write(0xaa6b00, b[0xaa6b00:0xaa6b70])
        target = site + ((0x97f55bf7 & 0x3ffffff) - (1 << 26)) * 4
        if not 0x900000 <= target < 0xa00000:
            u.mem_map(target & ~0xfff, 0x1000)
        heap = 0x100000000
        u.mem_map(heap, 0x40000)
        obj, arr, pp = heap+0x101, heap+0x1001, heap+0x4000
        def w(a,v): u.mem_write(a, struct.pack("<I", v))
        def r(a): return struct.unpack("<I", u.mem_read(a,4))[0]
        w(obj+11,n*2)
        w(obj+15,0x1001)
        w(arr+11,cap*2)
        seq = [0x3001+i*8 for i in range(n)]
        for i,v in enumerate(seq): w(arr+15+4*i,v)
        w(pp+0x29898,0x7777)
        w(arr+15+cap*4,0xdeadbeef)
        for reg,val in [(UC_ARM64_REG_X0,101),(UC_ARM64_REG_X1,102),
                        (UC_ARM64_REG_X2,obj),(UC_ARM64_REG_X3,103),
                        (UC_ARM64_REG_X4,104),(UC_ARM64_REG_X27,pp),
                        (UC_ARM64_REG_X28,1)]:
            u.reg_write(reg,val)
        u.emu_start(site,target,count=2000)
        assert u.reg_read(UC_ARM64_REG_PC)==target
        assert u.reg_read(UC_ARM64_REG_LR)==site+4
        assert [u.reg_read(x) for x in (UC_ARM64_REG_X0,UC_ARM64_REG_X1,
                 UC_ARM64_REG_X2,UC_ARM64_REG_X3,UC_ARM64_REG_X4)] == [101,102,obj,103,104]
        expected = [0x7777]*2+seq if change else seq
        assert r(obj+11)==len(expected)*2
        assert [r(arr+15+4*i) for i in range(len(expected))]==expected
        assert r(arr+15+cap*4)==0xdeadbeef
        print(path,n,cap,"PASS")
