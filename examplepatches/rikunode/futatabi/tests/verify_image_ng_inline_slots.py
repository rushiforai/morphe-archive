"""Run on a real beta.3 candidate APK. Simulated ARM64 list slots, not UI proof."""
import struct
import sys
import zipfile
from unicorn import Uc, UC_ARCH_ARM64, UC_MODE_ARM
from unicorn.arm64_const import *

def main():
    with zipfile.ZipFile(sys.argv[1]) as z:
        b = z.read("lib/arm64-v8a/libapp.so")
    for site, stop, n, arr_reg, stackslot in (
        (0x873ed4, 0x873ed8, 6, UC_ARM64_REG_X2, None),
        (0x8ea7b4, 0x8ea7b8, 12, UC_ARM64_REG_X1, -0x40),
    ):
        u = Uc(UC_ARCH_ARM64, UC_MODE_ARM)
        page = site & ~4095
        u.mem_map(page, 4096)
        u.mem_write(page, b[page:page + 4096])
        u.mem_map(0xaa7000, 4096)
        u.mem_write(0xaa7000, b[0xaa7000:0xaa8000])
        pp = 0x10000000
        u.mem_map(pp, 0x30000)
        u.mem_write(pp + 0x29898, struct.pack("<Q", 0x55555551))
        u.mem_write(pp + 0x6480, struct.pack("<Q", 0x66666661))
        u.reg_write(UC_ARM64_REG_X27, pp)
        arr = 0x20000001
        u.mem_map(arr - 1, 0x1000)
        u.mem_map(0x30000000, 4096)
        fp = 0x30000800
        u.reg_write(UC_ARM64_REG_X29, fp)
        initial = [0x1001 + i * 4 for i in range(n)]
        sz = n + (4 if n == 6 else 2)
        u.mem_write(arr + 0xf, struct.pack("<" + "I" * sz, *initial, *([0xdeadbeef] * (sz - n))))
        u.mem_write(arr + 0xf + 4 * sz, struct.pack("<I", 0x12345678))
        u.reg_write(arr_reg, arr)
        if stackslot is not None:
            u.mem_write(fp + stackslot, struct.pack("<Q", arr))
        u.emu_start(site, stop, count=100)
        expected = (initial[:4] + [0x55555551] * 4 + initial[4:] if n == 6
                    else initial[:6] + [0x55555551] * 2 + initial[6:])
        assert u.reg_read(UC_ARM64_REG_PC) == stop
        assert u.reg_read(UC_ARM64_REG_X1) == 0x66666661
        assert list(struct.unpack("<" + "I" * sz, u.mem_read(arr + 0xf, 4 * sz))) == expected
        assert struct.unpack("<I", u.mem_read(arr + 0xf + 4 * sz, 4))[0] == 0x12345678
        lengths = ((0x873e94, 2), (0x873eec, 0)) if n == 6 else ((0x8ea1c4, 2), (0x8ea7cc, 0))
        for loc, reg in lengths:
            assert struct.unpack_from("<I", b, loc)[0] == (0xd2800000 | (sz * 2 << 5) | reg)
        print("PASS", hex(site), "all stock slots preserved", n, "->", sz, "guard intact")
    print("PASS actual production slot insertion and allocation lengths")

if __name__ == "__main__":
    main()
