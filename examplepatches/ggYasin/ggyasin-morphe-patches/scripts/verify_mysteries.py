#!/usr/bin/env python3
"""Mysteries 2.92 ARM64 native/output verifier; not an Android gameplay test.

Requires Unicorn 2.1.4. The real gate instructions run with explicit helper
stubs for runtime metadata initialization and preexisting ownership providers.
Those controlled results are test inputs, not observations of a real account.
"""
import argparse
import hashlib
import io
import itertools
import json
from pathlib import Path
import struct
import zipfile

from unicorn import Uc, UC_ARCH_ARM64, UC_MODE_ARM, UC_HOOK_CODE
from unicorn.arm64_const import (
    UC_ARM64_REG_PC, UC_ARM64_REG_SP, UC_ARM64_REG_LR,
    UC_ARM64_REG_X0, UC_ARM64_REG_W0, UC_ARM64_REG_X19, UC_ARM64_REG_X20,
    UC_ARM64_REG_W1,
)

LIBRARY = 'lib/arm64-v8a/libil2cpp.so'
SIZE = 48_701_064
SHA256 = 'a0d1d312dd17b222bc407500e3dc893c94fb0ecc0dab1dd64c5b550fcb382fc2'
OFFSET, ADDRESS = 0x1393278, 0x1397278
ORIGINAL, PATCHED = bytes.fromhex('60000036'), bytes.fromhex('1f2003d5')
START, END, FILE_START = 0x1397240, 0x13972E4, 0x1393240
WORLDS = (0, 1, 2, 3, 4, 5, 6, 7, 8, 11)  # excludes FullVersion/None sentinels


def digest(data):
    return hashlib.sha256(data).hexdigest()


def original_library(path):
    if path.suffix == '.so':
        data = path.read_bytes()
    else:
        data = None
        with zipfile.ZipFile(path) as archive:
            if LIBRARY in archive.namelist():
                data = archive.read(LIBRARY)
            else:
                for name in archive.namelist():
                    if name.endswith('.apk'):
                        with zipfile.ZipFile(io.BytesIO(archive.read(name))) as split:
                            if LIBRARY in split.namelist():
                                assert data is None, 'Ambiguous native inputs'
                                data = split.read(LIBRARY)
        assert data is not None, 'Missing ARM64 split'
    assert len(data) == SIZE and digest(data) == SHA256, 'Unknown original native image'
    return data


def run_gate(library, pack, app_owned, product_owned, cold):
    """Real method body; external runtime/provider calls modeled explicitly."""
    u = Uc(UC_ARCH_ARM64, UC_MODE_ARM)
    pages = set()
    def map_at(address, size):
        for page in range(address & ~0xFFF, (address + size + 0xFFF) & ~0xFFF, 0x1000):
            if page not in pages:
                u.mem_map(page, 0x1000)
                pages.add(page)
    def word(address, value):
        u.mem_write(address, struct.pack('<Q', value))
    map_at(START, END - START)
    u.mem_write(START, library[FILE_START:FILE_START + END - START])
    HEAP, STACK, STOP, PROVIDER_CALL = 0x5000000, 0x6000000, 0x7000000, 0x7100000
    for address, size in ((0x2B57000, 0x1000), (0x2E7D000, 0x1000),
                          (HEAP, 0x10000), (STACK, 0x10000), (STOP, 4)):
        map_at(address, size)
    handle = HEAP
    klass, statics, provider, provider_type = (HEAP + n * 0x100 for n in (1, 2, 3, 4))
    word(0x2B57D90, handle)
    word(handle, klass)
    word(klass + 0xB8, statics)
    u.mem_write(klass + 0xE4, struct.pack('<I', int(not cold)))
    word(statics + 0x38, provider)
    word(provider, provider_type)
    word(provider_type + 0x2D8, PROVIDER_CALL)
    word(provider_type + 0x2E0, HEAP + 0x500)
    u.mem_write(0x2E7D84E, bytes([int(not cold)]))
    calls = []
    helpers = {0x12509AC: 'metadata-init', 0x1250B28: 'class-init',
               0x13A0E60: 'app-owned', 0x139D970: 'pack-product-id',
               PROVIDER_CALL: 'product-owned', 0x1250C54: 'throw-null'}
    for pc in helpers:
        map_at(pc, 4)
    def hook(uc, pc, size, _):
        if pc not in helpers:
            return
        calls.append(helpers[pc])
        if pc == 0x1250C54:
            raise AssertionError('Unexpected null-throw path')
        if pc == 0x13A0E60:
            uc.reg_write(UC_ARM64_REG_W0, int(app_owned))
        elif pc == PROVIDER_CALL:
            uc.reg_write(UC_ARM64_REG_W0, int(product_owned))
        elif pc == 0x139D970:
            uc.reg_write(UC_ARM64_REG_X0, HEAP + 0x600)
        elif pc == 0x1250B28:
            u.mem_write(klass + 0xE4, struct.pack('<I', 1))
        uc.reg_write(UC_ARM64_REG_PC, uc.reg_read(UC_ARM64_REG_LR))
    u.hook_add(UC_HOOK_CODE, hook)
    sp = STACK + 0x8000
    saved = {UC_ARM64_REG_X19: 0x1919, UC_ARM64_REG_X20: 0x2020}
    for reg, value in saved.items():
        u.reg_write(reg, value)
    u.reg_write(UC_ARM64_REG_SP, sp)
    u.reg_write(UC_ARM64_REG_LR, STOP)
    u.reg_write(UC_ARM64_REG_W0, pack)
    u.emu_start(START, STOP, count=150)
    assert u.reg_read(UC_ARM64_REG_PC) == STOP, 'Method did not return'
    assert u.reg_read(UC_ARM64_REG_SP) == sp, 'Stack not restored'
    assert u.reg_read(UC_ARM64_REG_LR) == STOP, 'LR not restored'
    assert all(u.reg_read(reg) == value for reg, value in saved.items()), 'Callee registers not restored'
    return {'pack':pack, 'app_owned':app_owned, 'product_owned':product_owned,
            'cold':cold, 'state':u.reg_read(UC_ARM64_REG_W0), 'calls':calls}


def verify_world_gate(library):
    rows = [run_gate(library, *args) for args in itertools.product(WORLDS, (False, True), (False, True), (False, True))]
    closed = [row for row in rows if row['state'] != 0]
    assert not closed, f'{len(closed)}/{len(rows)} world-gate cases remain Closed; first={closed[0]}'
    assert all('product-owned' not in row['calls'] for row in rows), 'Closed-world provider path remains reachable'
    print(f'PASS {len(rows)} real ARM64 method cases: all ten world IDs return Opened=0; SP/LR/x19/x20 preserved')
    return rows


def verify_consumers(library):
    """Real consumer snippets; Unity SetActive is observed, not run on a device."""
    for state in (0, 1):
        u = Uc(UC_ARCH_ARM64, UC_MODE_ARM)
        start, end = 0x1397218, 0x1397240
        u.mem_map(start & ~0xFFF, 0x1000)
        u.mem_write(start, library[start-0x4000:end-0x4000])
        heap, stack, stop, active = 0x5000000, 0x6000000, 0x7000000, 0x26154FC
        for address in (heap, stack, stop, active & ~0xFFF):
            u.mem_map(address, 0x1000)
        locker = heap + 0x100
        u.mem_write(heap + 0x68, struct.pack('<Q', locker))
        u.mem_write(stack, struct.pack('<QQQQ', stop, 0x2121, 0x2020, 0x1919))
        calls = []
        def hook(uc, pc, size, _):
            if pc == active:
                calls.append((uc.reg_read(UC_ARM64_REG_X0), uc.reg_read(UC_ARM64_REG_W1)))
                uc.reg_write(UC_ARM64_REG_PC, uc.reg_read(UC_ARM64_REG_LR))
        u.hook_add(UC_HOOK_CODE, hook)
        u.reg_write(UC_ARM64_REG_X19, heap)
        u.reg_write(UC_ARM64_REG_SP, stack)
        u.reg_write(UC_ARM64_REG_W0, state)
        u.emu_start(start, stop, count=30)
        assert calls == [(locker, int(state != 0))], 'Menu locker consumer changed'
        print(f'PASS actual menu-lock consumer state={state}: SetActive(locker,{int(state != 0)})')
        for va, opened, closed, label in (
            (0x13B0F68, 0x13B0FAC, 0x13B0F6C, 'gallery play versus offer'),
            (0x139ECD0, 0x139ECD4, 0x139EC38, 'opened-world list inclusion'),
        ):
            u = Uc(UC_ARCH_ARM64, UC_MODE_ARM)
            u.mem_map(va & ~0xFFF, 0x1000)
            u.mem_write(va, library[va-0x4000:va-0x4000+4])
            u.reg_write(UC_ARM64_REG_W0, state)
            u.emu_start(va, va+4, count=1)
            assert u.reg_read(UC_ARM64_REG_PC) == (opened if state == 0 else closed)
            print(f'PASS actual {label} consumer state={state}')


def verify_payloads(baseline, output):
    def keep(name):
        upper = name.upper()
        return (not name.endswith('/') and name != 'stamp-cert-sha256'
                and upper != 'META-INF/MANIFEST.MF'
                and not (upper.startswith('META-INF/') and upper.endswith(('.SF','.RSA','.DSA','.EC'))))
    with zipfile.ZipFile(baseline) as before, zipfile.ZipFile(output) as after:
        assert len(after.namelist()) == len(set(after.namelist())), 'Duplicate ZIP entries'
        a, b = {n for n in before.namelist() if keep(n)}, {n for n in after.namelist() if keep(n)}
        assert a == b, f'Changed archive inventory: {a ^ b}'
        changed = {n for n in a if before.read(n) != after.read(n)}
        assert changed == {LIBRARY}, f'Unrelated payloads modified: {changed}'
        print(f'PASS all {len(a)-1} other merged payloads unchanged (DEX, assets, manifest/resources, other native libraries)')


def verify(original, output, baseline=None):
    stock = original_library(original)
    with zipfile.ZipFile(output) as archive:
        data = archive.read(LIBRARY)
    expected = bytearray(stock)
    assert stock[OFFSET:OFFSET+4] == ORIGINAL
    expected[OFFSET:OFFSET+4] = PATCHED
    assert data == expected, 'Native output must contain exactly the audited world-gate edit'
    print('PASS native output is exactly one four-byte instruction edit')
    rows = verify_world_gate(data)
    verify_consumers(data)
    if baseline:
        verify_payloads(baseline, output)
    print('PATCHED NATIVE SHA-256', digest(data))
    print('Isolated ARM64 tests with explicit helper stubs; actual Android/Unity gameplay untested')
    return {'native_sha256':digest(data), 'native_cases':len(rows), 'consumer_cases':6, 'device_tested':False}


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('original', type=Path)
    parser.add_argument('patched', nargs='?', type=Path)
    parser.add_argument('--baseline', type=Path)
    parser.add_argument('--test-library', type=Path, help='Failing-first gate test against raw native image')
    parser.add_argument('--report', type=Path)
    args = parser.parse_args()
    if args.test_library:
        result = {'native_cases':len(verify_world_gate(args.test_library.read_bytes()))}
    else:
        assert args.patched is not None, 'Provide patched APK or --test-library'
        result = verify(args.original, args.patched, args.baseline)
    if args.report:
        args.report.write_text(json.dumps(result, indent=2)+'\n')
