#!/usr/bin/env python3
"""Inventory declared Back hooks in a complete APK, without changing it.

Run on both the original and the patched APK before widening manifest opt-in.
This is a conservative triage report, not proof that a screen is safe to opt in.
"""
import argparse
import hashlib
import json
import re
import struct
import unittest
from pathlib import Path
from zipfile import ZipFile

HOOKS = {'onBackPressed', 'onKeyDown', 'onKeyUp', 'onKeyLongPress',
         'onKeyMultiple', 'dispatchKeyEvent', 'dispatchKeyEventPreIme',
         'onKeyPreIme', 'onBackInvoked', 'handleOnBackPressed',
         'handleOnBackStarted', 'handleOnBackProgressed', 'handleOnBackCancelled',
         'onBackStarted', 'onBackProgressed', 'onBackCancelled',
         'registerOnBackInvokedCallback', 'unregisterOnBackInvokedCallback',
         'getOnBackInvokedDispatcher', 'getOnBackPressedDispatcher'}
NO_INDEX = 0xffffffff


def require(ok, message):
    if not ok:
        raise ValueError(message)


class Dex:
    def __init__(self, data):
        self.data = data
        require(len(data) >= 112 and re.fullmatch(rb'dex\n03[5-9]\x00|dex\n040\x00', data[:8]), 'Unsupported DEX')
        require(self.u32(32) == len(data) and self.u32(36) == 112 and self.u32(40) == 0x12345678, 'Invalid DEX header')
        self.ns, self.so = self.table(56, 4)
        self.nt, self.to = self.table(64, 4)
        self.np, self.po = self.table(72, 12)
        self.nm, self.mo = self.table(88, 8)
        self.nc, self.co = self.table(96, 32)

    def u32(self, p):
        return struct.unpack_from('<I', self.data, p)[0]

    def table(self, p, width):
        n, off = struct.unpack_from('<II', self.data, p)
        require((n == 0 and off == 0) or (n > 0 and 112 <= off and off+n*width <= len(self.data)), 'Invalid table')
        return n, off

    def uleb(self, p):
        value = 0
        for i in range(5):
            require(0 <= p < len(self.data), 'Truncated ULEB128')
            b = self.data[p]; p += 1
            require(i != 4 or b <= 15, 'ULEB128 overflow')
            value |= (b & 127) << (7*i)
            if b < 128:
                return value, p
        raise ValueError('Invalid ULEB128')

    def string(self, i):
        require(0 <= i < self.ns, 'Invalid string index')
        off = self.u32(self.so+4*i)
        require(112 <= off < len(self.data), 'Invalid string offset')
        _, p = self.uleb(off)
        end = self.data.find(b'\0', p)
        require(end >= p, 'Unterminated string')
        # Match the ASCII hook names exactly; preserve non-ASCII names for review.
        return self.data[p:end].decode('utf-8', errors='backslashreplace')

    def typ(self, i):
        require(0 <= i < self.nt, 'Invalid type index')
        return self.string(self.u32(self.to+4*i))

    def method(self, i):
        require(0 <= i < self.nm, 'Invalid method index')
        owner, proto, name = struct.unpack_from('<HHI', self.data, self.mo+8*i)
        require(proto < self.np, 'Invalid proto index')
        _, ret, params = struct.unpack_from('<III', self.data, self.po+12*proto)
        args = []
        if params:
            require(112 <= params <= len(self.data)-4, 'Invalid parameters')
            n = self.u32(params)
            require(params+4+2*n <= len(self.data), 'Truncated parameters')
            args = [self.typ(struct.unpack_from('<H', self.data, params+4+2*j)[0]) for j in range(n)]
        return self.typ(owner), self.string(name), '('+''.join(args)+')'+self.typ(ret)

    def classes(self):
        for i in range(self.nc):
            cls, _, sup, _, _, _, off, _ = struct.unpack_from('<8I', self.data, self.co+32*i)
            owner = self.typ(cls)
            hooks = []
            if off:
                require(112 <= off < len(self.data), 'Invalid class data')
                counts = []
                for _ in range(4):
                    n, off = self.uleb(off); counts.append(n)
                require(sum(counts) <= len(self.data)-off, 'Invalid member counts')
                for n in counts[:2]:
                    for _ in range(n):
                        _, off = self.uleb(off); _, off = self.uleb(off)
                for n in counts[2:]:
                    index = 0
                    for j in range(n):
                        delta, off = self.uleb(off)
                        require(j == 0 or delta > 0, 'Duplicate encoded method')
                        index += delta
                        flags, off = self.uleb(off); code, off = self.uleb(off)
                        m_owner, name, sig = self.method(index)
                        require(m_owner == owner, 'Mismatched method owner')
                        if name in HOOKS:
                            hooks.append({'name': name, 'signature': sig, 'flags': flags, 'has_code': bool(code)})
            yield owner, {'super': None if sup == NO_INDEX else self.typ(sup), 'hooks': hooks}


def report(classes):
    def chain(owner):
        seen = set()
        while owner in classes:
            require(owner not in seen, 'Superclass cycle')
            seen.add(owner)
            yield owner
            owner = classes[owner]['super']
    screens = {}
    for owner in sorted(classes):
        if not owner.startswith('Lcom/sauzask/nicoid/'):
            continue
        lineage = list(chain(owner))
        external = classes[lineage[-1]]['super']
        hooks = {c: classes[c]['hooks'] for c in lineage if classes[c]['hooks']}
        if hooks or 'Activity' in owner or (external and 'Activity' in external):
            screens[owner] = {'lineage': lineage, 'external_super': external, 'declared_or_inherited_hooks': hooks}
    return {'class_count': len(classes), 'app_candidates': screens,
            'all_hook_owners': {c: v['hooks'] for c, v in sorted(classes.items()) if v['hooks']},
            'limitations': ['No manifest/activity eligibility inference', 'No instruction-level call graph or runtime proof', 'External superclass implementations not inspected']}


def audit(path):
    classes = {}
    with ZipFile(path) as z:
        names = z.namelist()
        require(len(names) == len(set(names)), 'Duplicate archive entries')
        dexes = sorted(n for n in names if re.fullmatch(r'classes(?:[2-9]|[1-9][0-9]+)?\.dex', n))
        require('classes.dex' in dexes, 'APK missing primary DEX')
        for name in dexes:
            for owner, entry in Dex(z.read(name)).classes():
                require(owner not in classes, 'Duplicate class: '+owner)
                classes[owner] = entry
    with path.open('rb') as f:
        digest = hashlib.file_digest(f, 'sha256').hexdigest()
    return dict(report(classes), apk_sha256=digest, dex_files=dexes)


class Tests(unittest.TestCase):
    def test_inherited(self):
        base = 'Lx/Base;'; activity = 'Lcom/sauzask/nicoid/Screen;'
        hook = {'name': 'onBackPressed', 'signature': '()V'}
        result = report({base: {'super': 'Landroid/app/Activity;', 'hooks': [hook]}, activity: {'super': base, 'hooks': []}})
        self.assertEqual(result['app_candidates'][activity]['declared_or_inherited_hooks'], {base: [hook]})
    def test_invalid(self):
        with self.assertRaises(ValueError): Dex(b'')
        d = Dex.__new__(Dex); d.data = b'\x80'*5
        with self.assertRaises(ValueError): d.uleb(0)
    def test_cycle(self):
        c = 'Lcom/sauzask/nicoid/Activity;'
        with self.assertRaises(ValueError): report({c: {'super': c, 'hooks': []}})


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('apk', nargs='?', type=Path)
    parser.add_argument('--self-test', action='store_true')
    args = parser.parse_args()
    if args.self_test:
        unittest.main(argv=['audit_predictive_back.py'])
    elif args.apk:
        print(json.dumps(audit(args.apk), indent=2, ensure_ascii=True))
    else:
        parser.error('Supply a complete APK or --self-test')
