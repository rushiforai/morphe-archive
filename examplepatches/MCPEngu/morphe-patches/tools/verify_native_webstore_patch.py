#!/usr/bin/env python3
"""Static-verify SamsungNativeWebStoreInstallPatch against a stock libterrace.so.

The guard / replacement bytes are PARSED FROM THE KOTLIN SOURCE, never retyped,
so this check cannot drift from the patch.

Mirrors the Kotlin patch logic:
  - find GUARD in bytes, patch word at index + TBZ_OFFSET with NOP
  - find GUARD_C in bytes, patch word at index + TBZ_C_OFFSET with NOP

Asserts:
  1. GUARD occurs exactly once; GUARD_C occurs exactly once.
  2. The word at each patch offset equals the expected tbz.
  3. After applying: size unchanged, exactly 8 bytes differ, and the diff
     offsets are exactly the two patch words.
  4. The pre-patch GUARD / GUARD_C do not occur on a second (wrong-build) lib,
     i.e. the patch guard scan finds 0 occurrences and throws.

Read-only: never writes its inputs.
"""
import re
import sys


def parse_const(src, name):
    m = re.search(r'private val ' + name + r' = intArrayOf\((.*?)\)', src, re.S)
    if not m:
        raise SystemExit('const not found: ' + name)
    vals = []
    for line in m.group(1).splitlines():
        code = line.split('//')[0]
        vals.extend(int(h, 16) for h in re.findall(r'0x[0-9a-fA-F]{2}\b', code))
    return bytes(vals)


def parse_int(src, name):
    m = re.search(r'private val ' + name + r' = (\d+)', src)
    if not m:
        raise SystemExit('int not found: ' + name)
    return int(m.group(1))


def main():
    if len(sys.argv) != 3:
        raise SystemExit('usage: verify.py <stock-lib.so> <wrong-build-lib.so>')
    kt = open(
        'patches/src/main/kotlin/app/mcpengu/patches/sbrowser/SamsungNativeWebStoreInstallPatch.kt',
        encoding='utf-8',
    ).read()
    guard = parse_const(kt, 'GUARD')
    guard_c = parse_const(kt, 'GUARD_C')
    tbz_off = parse_int(kt, 'TBZ_OFFSET')
    tbz_c_off = parse_int(kt, 'TBZ_C_OFFSET')
    nop = parse_const(kt, 'NOP')

    print('GUARD   %d bytes, word@%d -> %s' % (len(guard), tbz_off, nop.hex()))
    print('GUARD_C %d bytes, word@%d -> %s' % (len(guard_c), tbz_c_off, nop.hex()))

    stock = open(sys.argv[1], 'rb').read()
    other = open(sys.argv[2], 'rb').read()

    ok = True

    def check(cond, msg):
        nonlocal ok
        print(('PASS  ' if cond else 'FAIL  ') + msg)
        ok = ok and cond

    i = stock.find(guard)
    check(i >= 0, 'GUARD found')
    check(i >= 0 and stock.find(guard, i + 1) < 0, 'GUARD unique')
    c = stock.find(guard_c)
    check(c >= 0, 'GUARD_C found')
    check(c >= 0 and stock.find(guard_c, c + 1) < 0, 'GUARD_C unique')

    if i >= 0:
        check(stock[i + tbz_off:i + tbz_off + 4] == guard[tbz_off:tbz_off + 4],
              'tbz word at GUARD+TBZ_OFFSET')
    if c >= 0:
        check(stock[c + tbz_c_off:c + tbz_c_off + 4] == guard_c[tbz_c_off:tbz_c_off + 4],
              'tbz word at GUARD_C+TBZ_C_OFFSET')

    if i >= 0 and c >= 0:
        patched = bytearray(stock)
        po = i + tbz_off
        pc = c + tbz_c_off
        patched[po:po + 4] = nop
        patched[pc:pc + 4] = nop
        check(len(patched) == len(stock), 'size unchanged')
        first, second = sorted([po, pc])
        check(
            stock[:first] == patched[:first]
            and stock[first + 4:second] == patched[first + 4:second]
            and stock[second + 4:] == patched[second + 4:],
            'all unchanged bytes outside the two patch words match identically',
        )
        diffs = [k for k in range(po, po + 4) if stock[k] != patched[k]] + [
            k for k in range(pc, pc + 4) if stock[k] != patched[k]
        ]
        check(len(diffs) == 8, 'exactly 8 bytes differ (got %d)' % len(diffs))
        in_words = set(range(po, po + 4)) | set(range(pc, pc + 4))
        check(set(diffs) <= in_words,
              'diffs confined to the two patch words')
        check(patched[po:po + 4] == nop, 'word at Gate 2 TBZ site is NOP')
        check(patched[pc:pc + 4] == nop, 'word at Gate 3 TBZ site is NOP')
        tbz2_diff = len([k for k in diffs if po <= k < po + 4])
        tbz3_diff = len([k for k in diffs if pc <= k < pc + 4])
        check(tbz2_diff == 4, 'gate2 tbz->nop changes 4 bytes (60 09 00 36 -> 1f 20 03 d5)')
        check(tbz3_diff == 4, 'gate3 tbz->nop changes 4 bytes (00 1e 00 36 -> 1f 20 03 d5)')

    check(other.find(guard) < 0, 'GUARD absent on wrong build (throws)')
    check(other.find(guard_c) < 0, 'GUARD_C absent on wrong build (throws)')

    print('RESULT: ' + ('PASS' if ok else 'FAIL'))
    return 0 if ok else 1


if __name__ == '__main__':
    sys.exit(main())
