#!/usr/bin/env python3
"""Verify the real BimiBoo Puzzles 3.45 ARM64 APK (static + native block only).

Usage: python verify_bimiboo.py ORIGINAL.apks PATCHED.apk
Requires unicorn==2.1.4. This does not simulate Unity gameplay or installation.
"""
import argparse
import hashlib
import io
from pathlib import Path
import struct
import zipfile

from unicorn import Uc, UC_ARCH_ARM64, UC_MODE_ARM
from unicorn.arm64_const import UC_ARM64_REG_PC, UC_ARM64_REG_W0
from unicorn.arm64_const import UC_ARM64_REG_SP, UC_ARM64_REG_X19, UC_ARM64_REG_X20
from unicorn.arm64_const import UC_ARM64_REG_X21, UC_ARM64_REG_X22, UC_ARM64_REG_X23
from unicorn.arm64_const import UC_ARM64_REG_X24, UC_ARM64_REG_X25, UC_ARM64_REG_X30

ENTRY = "lib/arm64-v8a/libil2cpp.so"
OFFSET = 0x2001A48
VA = 0x2005A48
GATES = (("menu pack", 0x200161C, 0x200561C), ("character", OFFSET, VA))
ORIGINAL = bytes.fromhex("20 01 00 36")
PATCHED = bytes.fromhex("1f 20 03 d5")
SHA256 = "265da23bfc6882af7cee69a6146d53ffb40c9be9f6a941c1c61377d1d91954d7"


def digest(data):
    return hashlib.sha256(data).hexdigest()


def original_library(path):
    with zipfile.ZipFile(path) as apks:
        for name in apks.namelist():
            if name == ENTRY:
                return apks.read(ENTRY)
            if name.endswith(".apk"):
                with zipfile.ZipFile(io.BytesIO(apks.read(name))) as split:
                    if ENTRY in split.namelist():
                        return split.read(ENTRY)
    raise AssertionError("Input lacks the ARM64 native split")


def next_pc(instruction, w0, va=VA):
    u = Uc(UC_ARCH_ARM64, UC_MODE_ARM)
    base = va & ~0xFFF
    u.mem_map(base, 0x1000)
    # Include the real following mov w0,#1, so executing the real branch is testable.
    u.mem_write(va, instruction + bytes.fromhex("20 00 80 52"))
    u.reg_write(UC_ARM64_REG_W0, w0)
    u.emu_start(va, va + 8, count=1)
    return u.reg_read(UC_ARM64_REG_PC)


def execute_true_suffix(library, incoming, name="character", offset=OFFSET, va=VA):
    """Run actual edited instructions and normal epilogue, not a guessed return."""
    u = Uc(UC_ARCH_ARM64, UC_MODE_ARM)
    u.mem_map(va & ~0xFFF, 0x1000)
    u.mem_write(va, library[offset:offset+0x24])
    stack, sentinel = 0x50000800, 0x70000000
    u.mem_map(0x50000000, 0x1000)
    u.mem_map(sentinel, 0x1000)
    registers = ((UC_ARM64_REG_X20, 0x20), (UC_ARM64_REG_X19, 0x19),
                 (UC_ARM64_REG_X22, 0x22), (UC_ARM64_REG_X21, 0x21),
                 (UC_ARM64_REG_X24, 0x24), (UC_ARM64_REG_X23, 0x23),
                 (UC_ARM64_REG_X30, sentinel), (UC_ARM64_REG_X25, 0x25))
    for offset, pair in zip((0x40, 0x30, 0x20, 0x10),
                            (registers[0:2], registers[2:4], registers[4:6], registers[6:8])):
        u.mem_write(stack + offset, struct.pack('<QQ', pair[0][1], pair[1][1]))
    u.reg_write(UC_ARM64_REG_SP, stack)
    u.reg_write(UC_ARM64_REG_W0, incoming)
    u.emu_start(va, sentinel, count=20)
    assert u.reg_read(UC_ARM64_REG_PC) == sentinel
    assert u.reg_read(UC_ARM64_REG_W0) == 1
    assert u.reg_read(UC_ARM64_REG_SP) == stack + 0x50
    for register, value in registers:
        if name == "menu pack" and register == UC_ARM64_REG_X25:
            continue  # IsPackOpen saves only x19..x24; its x30 load is single-width.
        assert u.reg_read(register) == value, 'Callee-saved register corrupted'


def verify_baseline(baseline, output):
    def relevant(name):
        upper = name.upper()
        # Publisher source stamps/signatures necessarily disappear on re-signing.
        signature = upper.startswith('META-INF/') and upper.endswith(('.RSA', '.SF', '.DSA', '.EC'))
        return (not name.endswith('/') and name != 'stamp-cert-sha256'
                and upper != 'META-INF/MANIFEST.MF' and not signature)
    with zipfile.ZipFile(baseline) as stock, zipfile.ZipFile(output) as patched:
        assert len(patched.namelist()) == len(set(patched.namelist())), 'Duplicate ZIP entries'
        before = {name for name in stock.namelist() if relevant(name)}
        after = {name for name in patched.namelist() if relevant(name)}
        assert before == after, f'Changed archive inventory: {before ^ after}'
        changed = {name for name in before if stock.read(name) != patched.read(name)}
        assert changed == {ENTRY}, f'Unrelated merged APK entries changed: {changed}'
    print(f'PASS all {len(before)-1} other merged payloads unchanged, including DEX, manifest, resources and assets')


def verify(source, output, baseline=None):
    stock = original_library(source)
    assert digest(stock) == SHA256, "Unrecognized source Unity library"
    with zipfile.ZipFile(output) as apk:
        names = set(apk.namelist())
        assert "AndroidManifest.xml" in names, "Not a rebuilt single APK"
        assert ENTRY in names, "Patched library missing"
        target = apk.read(ENTRY)
        assert "assets/bin/Data/Managed/Metadata/global-metadata.dat" in names
    assert len(target) == len(stock)
    expected = bytearray(stock)
    for name, offset, va in GATES:
        assert stock[offset:offset+4] == ORIGINAL
        assert target[offset:offset+4] == PATCHED, f'Missing {name} gate edit'
        expected[offset:offset+4] = PATCHED
    assert target == bytes(expected), "Unexpected modifications to libil2cpp.so"
    for name, offset, va in GATES:
        for incoming in (0, 1):
            original_destination = next_pc(ORIGINAL, incoming, va)
            patched_destination = next_pc(PATCHED, incoming, va)
            assert original_destination == (va + 0x24 if incoming == 0 else va + 4)
            assert patched_destination == va + 4
            print(f"PASS {name} free/special={incoming}: stock next={original_destination:#x}; patched reaches true path")
            execute_true_suffix(target, incoming, name, offset, va)
            print(f'PASS actual {name} epilogue returns true and restores stack/callee registers (incoming={incoming})')
    if baseline:
        verify_baseline(baseline, output)
    print("PASS exact two-instruction native edit; all other libil2cpp.so bytes unchanged")
    print("PASS rebuilt APK contains ARM64 library and IL2CPP metadata")
    print("PATCHED SHA-256", digest(target))
    print("Static/native-instruction checks only; character selection on Android remains untested")


if __name__ == "__main__":
    args = argparse.ArgumentParser(description=__doc__)
    args.add_argument("original", type=Path)
    args.add_argument("patched", type=Path)
    args.add_argument("--baseline", type=Path, help="Independently merged untouched base + ARM64 split")
    parsed = args.parse_args()
    verify(parsed.original, parsed.patched, parsed.baseline)
