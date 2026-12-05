"""Version-agnostic patching of libd.so / liba.so.

Every target is discovered from the file itself - the constructor table, the PLT stubs, the
relocations and the JNI symbols - so a new build of the app needs no new offsets.
"""
import struct
import sys

from elfscan import Elf

BX_LR = 0x4770
MOVS_R0_0 = 0x2000


def find_return_gadget(e):
    """Address of an existing `ret` / `bx lr` inside a LOAD segment.

    Any one will do: a constructor that returns immediately is all the patch needs, and reusing an
    existing instruction avoids writing new code into the library.
    """
    for s in e.sections:
        if s['type'] != 1 or s['size'] < 0x1000:
            continue
        if e.is64:
            start, end = s['offset'], s['offset'] + s['size'] - 4
            for o in range(start, end, 4):
                if struct.unpack_from('<I', e.d, o)[0] == 0xD65F03C0:
                    return e.vaddr_of(o)
        else:
            start, end = s['offset'], s['offset'] + s['size'] - 2
            for o in range(start, end, 2):
                if struct.unpack_from('<H', e.d, o)[0] == BX_LR:
                    return e.vaddr_of(o) | 1
    raise SystemExit("no return gadget found")


def neutralise_ctors(buf):
    e = Elf(buf)
    dyn = e.dynamic()
    gadget = find_return_gadget(e)
    count = 0
    for slot_off, _value in e.init_array(dyn):
        if e.is64:
            buf[slot_off:slot_off + 8] = struct.pack('<Q', gadget)
        else:
            buf[slot_off:slot_off + 4] = struct.pack('<I', gadget)
        count += 1
    return count, gadget


def noop_plt(buf, plt_vaddr):
    off = Elf(buf).off_of(plt_vaddr)
    buf[off:off + 12] = struct.pack('<III', 0xE3A00000, 0xE12FFF1E, 0xE1A00000)


def nop_calls_to(buf, plt_vaddr, quiet=True):
    e = Elf(buf)
    hits = []
    for s in e.sections:
        if s['type'] != 1 or s['size'] < 0x1000:
            continue
        for target_off in e.calls_to(0, 0, 0) if False else []:
            pass
    # scan every LOAD for calls to the stub
    for s in e.sections:
        if s['type'] != 1 or s['size'] < 0x1000:
            continue
        o, end = s['offset'], s['offset'] + s['size'] - 4
        while o < end:
            va = e.vaddr_of(o)
            hit = False
            w = struct.unpack_from('<I', e.d, o)[0]
            if (w & 0xFF000000) == 0xEB000000:
                imm = w & 0x00FFFFFF
                if imm & 0x00800000:
                    imm -= 0x01000000
                hit = ((va + 8 + imm * 4) & 0xFFFFFFFF) == plt_vaddr
            else:
                hw1, hw2 = struct.unpack_from('<HH', e.d, o)
                if 0xF000 <= hw1 <= 0xF7FF and (hw2 & 0xD000) in (0xD000, 0xC000):
                    sv = (hw1 >> 10) & 1
                    j1 = (hw2 >> 13) & 1
                    j2 = (hw2 >> 11) & 1
                    i1 = (~(j1 ^ sv)) & 1
                    i2 = (~(j2 ^ sv)) & 1
                    imm = (sv << 24) | (i1 << 23) | (i2 << 22) | ((hw1 & 0x3FF) << 12) | ((hw2 & 0x7FF) << 1)
                    if sv:
                        imm -= 1 << 25
                    hit = ((((va + 4) & ~3) + imm) & 0xFFFFFFFF) == plt_vaddr
            if hit:
                if (w & 0xFF000000) == 0xEB000000:
                    buf[o:o + 4] = struct.pack('<I', 0xE1A00000)
                else:
                    buf[o:o + 4] = struct.pack('<I', 0xBF00BF00)
                hits.append(va)
            o += 4 if (w & 0xFF000000) == 0xEB000000 else 2
    return hits


def neutralise_jni(buf, name, returns_value=False):
    e = Elf(buf)
    dyn = e.dynamic()
    value = e.symbol_value(dyn, name)
    if not value:
        return None
    off = e.off_of(value & ~1)
    patch = struct.pack('<HH', MOVS_R0_0, BX_LR) if returns_value else struct.pack('<H', BX_LR)
    buf[off:off + len(patch)] = patch
    return value & ~1


def patch_library(data, jni_names=(), verbose=True):
    buf = bytearray(data)
    e = Elf(buf)
    dyn = e.dynamic()
    count, gadget = neutralise_ctors(buf)
    if verbose:
        print(f"    {count} constructors -> gadget 0x{gadget:x}")
    for sym in ('pthread_mutex_destroy', 'dlclose'):
        plt = e.plt_of(dyn, sym)
        if not plt:
            continue
        noop_plt(buf, plt)
        hits = nop_calls_to(buf, plt)
        if verbose:
            print(f"    {sym}: PLT 0x{plt:x} -> no-op, {len(hits)} call sites -> nop")
    for name, returns_value in jni_names:
        addr = neutralise_jni(buf, name, returns_value)
        if verbose:
            print(f"    {name}: " + (f"0x{addr:x} -> neutralised" if addr else "not found"))
    return bytes(buf)


ARM32_JNI = (('Java_p0_e_nativeControl', False),)

if __name__ == '__main__':
    for path in sys.argv[1:]:
        out = patch_library(open(path, 'rb').read(), ARM32_JNI)
        target = path.replace('.so', '.patched.so')
        open(target, 'wb').write(out)
        print(f"  {path} -> {target}")
