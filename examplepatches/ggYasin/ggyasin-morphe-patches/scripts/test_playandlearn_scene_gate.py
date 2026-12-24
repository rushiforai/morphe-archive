#!/usr/bin/env python3
"""RED/GREEN regression for active GameN scene setup and ClickBlocker tap.

Executes the actual ARM64 consumer instruction from the candidate APK/native.
It does not run Unity or prove device gameplay.
"""
import io
import struct
import sys
import zipfile
from pathlib import Path
from unicorn import Uc, UC_ARCH_ARM64, UC_MODE_ARM, UC_HOOK_CODE
from unicorn.arm64_const import (UC_ARM64_REG_PC, UC_ARM64_REG_W0, UC_ARM64_REG_W1,
                                 UC_ARM64_REG_X0, UC_ARM64_REG_X19, UC_ARM64_REG_SP,
                                 UC_ARM64_REG_LR)
from elftools.elf.elffile import ELFFile

LIBRARY = 'lib/arm64-v8a/libil2cpp.so'
SITES = (
    (0x288b394, 0x288b398, 'BuyFullVersionController.Start must initialize the open scene'),
    (0x2955a94, 0x2955a98, 'ClickBlocker.dtp must disable the Image rather than call paywall'),
)

def image(path):
    if path.suffix == '.so': return path.read_bytes()
    with zipfile.ZipFile(path) as apk: return apk.read(LIBRARY)

def file_offset(data, va):
    with io.BytesIO(data) as stream:
        for segment in ELFFile(stream).iter_segments():
            if (segment['p_type'] == 'PT_LOAD' and segment['p_vaddr'] <= va
                    < segment['p_vaddr'] + segment['p_filesz']):
                return segment['p_offset'] + va - segment['p_vaddr']
    raise AssertionError('VA outside PT_LOAD: ' + hex(va))

def next_pc(data, va, result):
    u = Uc(UC_ARCH_ARM64, UC_MODE_ARM)
    u.mem_map(va & ~0xfff, 0x1000)
    u.mem_write(va, data[file_offset(data, va):file_offset(data, va)+4])
    u.reg_write(UC_ARM64_REG_W0, result)
    u.emu_start(va, va+4, count=1)
    return u.reg_read(UC_ARM64_REG_PC)

def run_click(data, owned):
    """Real ClickBlocker.dtp dispatch/epilogue and dtq with modeled yn/set_enabled."""
    u = Uc(UC_ARCH_ARM64, UC_MODE_ARM)
    start, end = 0x2955a8c, 0x2955ae0
    u.mem_map(start & ~0xfff, 0x1000)
    u.mem_write(start, data[file_offset(data, start):file_offset(data, end)])
    heap, stack, stop = 0x7000000, 0x7100000, 0x7200000
    for address in (heap, stack, stop, 0x288a000, 0x288b000, 0x5659000):
        u.mem_map(address, 0x1000)
    blocker, controller, image = heap + 0x100, heap + 0x200, heap + 0x300
    u.mem_write(blocker + 0x20, struct.pack('<Q', controller))
    u.mem_write(blocker + 0x28, struct.pack('<Q', image))
    sp = stack + 0x800
    u.mem_write(sp, struct.pack('<QQQQ', stop, 0x2121, 0x2020, blocker))
    u.reg_write(UC_ARM64_REG_SP, sp)
    u.reg_write(UC_ARM64_REG_X19, blocker)
    calls = []
    def hook(uc, pc, size, _):
        if pc == 0x288acf4:  # mocked external ownership helper; not modified in output
            uc.reg_write(UC_ARM64_REG_W0, owned)
            uc.reg_write(UC_ARM64_REG_PC, uc.reg_read(UC_ARM64_REG_LR))
        elif pc == 0x288bd00:  # actual unpatched paywall entry
            calls.append(('paywall', uc.reg_read(UC_ARM64_REG_X0)))
            uc.reg_write(UC_ARM64_REG_PC, stop)
        elif pc == 0x5659934:  # external Unity Behaviour.set_enabled
            calls.append(('image_enabled', uc.reg_read(UC_ARM64_REG_X0), uc.reg_read(UC_ARM64_REG_W1)))
            uc.reg_write(UC_ARM64_REG_PC, stop)
    u.hook_add(UC_HOOK_CODE, hook)
    u.emu_start(start, stop, count=100)
    return calls

if __name__ == '__main__':
    data = image(Path(sys.argv[1]))
    for owned in (0, 1):
        actual = run_click(data, owned)
        assert actual == [('image_enabled', 0x7000300, 0)], f'Click route {owned}: {actual}'
        print('PASS ClickBlocker.dtp disables image, not paywall, modeled owned=',owned)
    for va, expected, description in SITES:
        actual = next_pc(data, va, 0)  # unowned, not on rotating free-scene list
        assert actual == expected, f'{description}: got {hex(actual)}, expected {hex(expected)}'
        assert next_pc(data, va, 1) == expected, f'Owned/free path changed at {hex(va)}'
        print('PASS',description)
    print('PASS 4 real ARM64 scene-setup/tap branches (synthetic helper results; no device test)')
