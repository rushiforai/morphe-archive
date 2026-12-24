#!/usr/bin/env python3
"""Verify six local 1.135 ARM64 edits and APK payloads; not a device test."""
import argparse
import hashlib
import io
import json
import zipfile
from pathlib import Path

from elftools.elf.elffile import ELFFile
from unicorn import Uc, UC_ARCH_ARM64, UC_MODE_ARM
from unicorn.arm64_const import UC_ARM64_REG_PC, UC_ARM64_REG_W0, UC_ARM64_REG_W1, UC_ARM64_REG_W19

LIBRARY = 'lib/arm64-v8a/libil2cpp.so'
SIZE = 101_312_928
STOCK_SHA = 'e4b454ee32967bb67e04fbe36c52c2792fd4f174e401f6922970c7ad7a127e54'
# (ELF VA, file offset, stock instruction, patched instruction, stock false/true PC, patched PC)
SITES = (
    (0x28ebdbc, 0x28e7dbc, '400b0036', '1f2003d5', (0x28ebf24, 0x28ebdc0), 0x28ebdc0),
    (0x28dbc40, 0x28d7c40, '20050036', '29000014', (0x28dbce4, 0x28dbc44), 0x28dbce4),
    (0x28a823c, 0x28a423c, 'f303012a', '33008052', (0x28a8240, 0x28a8240), 0x28a8240),
    (0x28ea31c, 0x28e631c, 'a0040036', '1f2003d5', (0x28ea3b0, 0x28ea320), 0x28ea320),
    (0x288b394, 0x2887394, 'a0040036', '1f2003d5', (0x288b428, 0x288b398), 0x288b398),
    (0x2955a94, 0x2951a94, 'a0000036', '1f2003d5', (0x2955aa8, 0x2955a98), 0x2955a98),
)

def sha(data): return hashlib.sha256(data).hexdigest()

def native(path):
    with zipfile.ZipFile(path) as archive:
        if LIBRARY in archive.namelist():
            return archive.read(LIBRARY)
        candidates = []
        for name in archive.namelist():
            if name.endswith('.apk'):
                with zipfile.ZipFile(io.BytesIO(archive.read(name))) as split:
                    if LIBRARY in split.namelist(): candidates.append(split.read(LIBRARY))
        assert len(candidates) == 1, 'Expected exactly one native-bearing split'
        return candidates[0]

def elf_offsets(data):
    with io.BytesIO(data) as stream:
        segments = [dict(x.header) for x in ELFFile(stream).iter_segments() if x['p_type'] == 'PT_LOAD']
    for va, off, *_ in SITES:
        assert any(s['p_vaddr'] <= va < s['p_vaddr'] + s['p_filesz']
                   and s['p_offset'] + va - s['p_vaddr'] == off for s in segments), hex(va)

def instruction(image, va, off, value):
    u = Uc(UC_ARCH_ARM64, UC_MODE_ARM)
    u.mem_map(va & ~0xfff, 0x1000)
    u.mem_write(va, image[off:off+4])
    u.reg_write(UC_ARM64_REG_W0, value)
    u.reg_write(UC_ARM64_REG_W1, value)
    u.emu_start(va, va+4, count=1)
    return u.reg_read(UC_ARM64_REG_PC), u.reg_read(UC_ARM64_REG_W19)

def payloads(baseline, output):
    def keep(name):
        upper = name.upper()
        return (not name.endswith('/') and name != 'stamp-cert-sha256'
                and upper != 'META-INF/MANIFEST.MF'
                and not (upper.startswith('META-INF/') and upper.endswith(('.SF','.RSA','.DSA','.EC'))))
    with zipfile.ZipFile(baseline) as before, zipfile.ZipFile(output) as after:
        assert len(after.namelist()) == len(set(after.namelist())), 'Duplicate ZIP entries'
        old, new = {n for n in before.namelist() if keep(n)}, {n for n in after.namelist() if keep(n)}
        assert old == new, f'Changed archive inventory: {old ^ new}'
        changed = {n for n in old if before.read(n) != after.read(n)}
        assert changed == {LIBRARY}, f'Unrelated payloads modified: {changed}'
        return len(old) - 1

def verify(source, result, baseline=None):
    original, patched = native(source), native(result)
    assert len(original) == SIZE and sha(original) == STOCK_SHA, 'Wrong original image'
    assert len(patched) == SIZE, 'Wrong patched size'
    elf_offsets(original)
    expected = bytearray(original)
    for va, off, stock, opened, pcs, target in SITES:
        assert original[off:off+4] == bytes.fromhex(stock), f'Wrong stock at {hex(va)}'
        expected[off:off+4] = bytes.fromhex(opened)
    assert patched == expected, 'Native output differs from the six audited instructions'
    cases = 0
    for va, off, stock, opened, pcs, target in SITES:
        for value in (0, 1):
            stock_pc, stock_w19 = instruction(original, va, off, value)
            open_pc, open_w19 = instruction(patched, va, off, value)
            assert stock_pc == pcs[value] and open_pc == target, f'Wrong PC at {hex(va)} input={value}'
            if va == 0x28a823c:
                assert stock_w19 == value and open_w19 == 1, 'Collider polarity wrong'
            cases += 2
    count = payloads(baseline, result) if baseline else None
    summary = {'native_sha256':sha(patched), 'instruction_cases':cases,
               'unchanged_payloads':count, 'device_tested':False}
    print('PASS six exact native edits;', cases, 'stock/patched isolated ARM64 instruction cases')
    if count is not None: print('PASS',count,'other merged payloads unchanged')
    print('PATCHED NATIVE SHA-256',sha(patched))
    print('No Android/Unity gameplay test')
    return summary

if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('original', type=Path)
    parser.add_argument('patched', type=Path)
    parser.add_argument('--baseline', type=Path)
    parser.add_argument('--report', type=Path)
    args = parser.parse_args()
    summary = verify(args.original, args.patched, args.baseline)
    if args.report: args.report.write_text(json.dumps(summary, indent=2)+'\n')
