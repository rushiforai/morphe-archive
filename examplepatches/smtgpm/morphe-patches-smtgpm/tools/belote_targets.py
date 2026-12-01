#!/usr/bin/env python3
"""Resolve the Belote.com patch targets (patches/src/main/resources/belote/targets.txt).

This is the reference implementation of what the patches do at patch time
(patches/.../belote/shared/il2cpp). It reads an original Belote.com build (an .apkm
bundle, or base.apk + split_config.arm64_v8a.apk) and resolves every target by name:
method addresses, field offsets, hook sites and instruction edits.

Usage:
  python3 tools/belote_targets.py GAME.apkm              # report, exit code 1 if anything fails
  python3 tools/belote_targets.py base.apk split.apk     # same, from the two APKs
  python3 tools/belote_targets.py GAME.apkm --list       # print every resolved address/edit

Copyright 2026 smtgpm. https://github.com/smtgpm/morphe-patches-smtgpm
"""
import difflib
import fnmatch
import io
import math
import pathlib
import re
import struct
import sys
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]
TARGETS = ROOT / 'patches/src/main/resources/belote/targets.txt'
LIB = 'lib/arm64-v8a/libil2cpp.so'
META = 'assets/bin/Data/Managed/Metadata/global-metadata.dat'


class TargetError(Exception):
    pass


# --------------------------------------------------------------------------- input
def load_game(paths):
    """Return (libil2cpp bytes, global-metadata bytes) from an .apkm or APK files."""
    files = {}

    def scan(z):
        for name in z.namelist():
            if name in (LIB, META):
                files[name] = z.read(name)
            elif name.endswith('.apk'):
                scan(zipfile.ZipFile(io.BytesIO(z.read(name))))

    for p in paths:
        scan(zipfile.ZipFile(p))
    missing = [n for n in (LIB, META) if n not in files]
    if missing:
        raise TargetError(f'not found in the input: {", ".join(missing)} (need the arm64-v8a split)')
    return files[LIB], files[META]


# --------------------------------------------------------------------------- ELF
class Elf:
    def __init__(self, data):
        self.d = d = data
        if d[:4] != b'\x7fELF' or d[4] != 2:
            raise TargetError('libil2cpp.so is not a 64-bit ELF')
        phoff, = struct.unpack_from('<Q', d, 0x20)
        pes, pn = struct.unpack_from('<HH', d, 0x36)
        self.loads, dyn = [], {}
        for i in range(pn):
            pt, pf, off, va, _, fsz, msz, _ = struct.unpack_from('<IIQQQQQQ', d, phoff + i * pes)
            if pt == 1:
                self.loads.append((va, off, fsz, pf))
            elif pt == 2:
                for j in range(off, off + fsz, 16):
                    tag, val = struct.unpack_from('<qQ', d, j)
                    if tag == 0:
                        break
                    dyn[tag] = val
        self.rel = {}
        rela, relasz = self.v2o(dyn[7]), dyn[8]
        for j in range(rela, rela + relasz, 24):
            o, info, add = struct.unpack_from('<QQq', d, j)
            if info & 0xffffffff == 1027:  # R_AARCH64_RELATIVE
                self.rel[o] = add
        # dynamic symbols
        self.dynsym = {}
        symtab, strtab = self.v2o(dyn[6]), self.v2o(dyn[5])
        strsz = dyn[10]
        i = symtab
        while i + 24 <= strtab or i < symtab + 24 * 200000:
            st_name, st_info, _, st_shndx, st_value, _ = struct.unpack_from('<IBBHQQ', d, i)
            if st_name >= strsz:
                break
            if st_value:
                end = d.index(b'\0', strtab + st_name)
                self.dynsym[d[strtab + st_name:end].decode(errors='replace')] = st_value
            i += 24
            if i >= strtab:
                break
        self.text = next(((va, va + fsz) for va, off, fsz, pf in self.loads if pf & 1), None)

    def v2o(self, v):
        for va, off, fsz, _ in self.loads:
            if va <= v < va + fsz:
                return v - va + off
        return None

    def o2v(self, o):
        for va, off, fsz, _ in self.loads:
            if off <= o < off + fsz:
                return o - off + va
        return None

    def q(self, v):
        o = self.v2o(v)
        return struct.unpack_from('<Q', self.d, o)[0] if o is not None else 0

    def ptr(self, v):
        return self.rel[v] if v in self.rel else self.q(v)

    def word(self, v):
        return struct.unpack_from('<I', self.d, self.v2o(v))[0]

    def f32(self, v):
        o = self.v2o(v)
        return struct.unpack_from('<f', self.d, o)[0] if o is not None else None


# --------------------------------------------------------------------------- metadata
class Metadata:
    SECTIONS = ['stringLiteral', 'stringLiteralData', 'string', 'events', 'properties', 'methods',
                'parameterDefaultValues', 'fieldDefaultValues', 'fieldAndParameterDefaultValueData',
                'fieldMarshaledSizes', 'parameters', 'fields', 'genericParameters',
                'genericParameterConstraints', 'genericContainers', 'nestedTypes', 'interfaces',
                'vtableMethods', 'interfaceOffsets', 'typeDefinitions', 'images', 'assemblies']
    TYPE_SIZE, METHOD_SIZE, FIELD_SIZE, IMAGE_SIZE = 88, 36, 12, 40

    def __init__(self, data):
        self.d = d = data
        sanity, self.version = struct.unpack_from('<II', d, 0)
        if sanity != 0xFAB11BAF:
            raise TargetError('global-metadata.dat is not plain IL2CPP metadata (encrypted?)')
        if self.version not in (29, 31):
            raise TargetError(f'IL2CPP metadata version {self.version} is not supported (29/31 are)')
        self.h = {n: struct.unpack_from('<ii', d, 8 + i * 8) for i, n in enumerate(self.SECTIONS)}
        tdo, tds = self.h['typeDefinitions']
        self.types = []
        for t in range(tds // self.TYPE_SIZE):
            f = struct.unpack_from('<16i8HII', d, tdo + t * self.TYPE_SIZE)
            self.types.append(dict(idx=t, name=self.s(f[0]), ns=self.s(f[1]), field_start=f[8],
                                   method_start=f[9], nested_start=f[12], method_count=f[16],
                                   field_count=f[18], nested_count=f[20]))
        for t in self.types:
            t['full'] = (t['ns'] + '.' if t['ns'] else '') + t['name']
        nested_idx = {n['idx'] for t in self.types for n in self.nested(t)}

        def name_nested(outer):  # nested names: Outer/Inner, from the outermost type inwards
            for n in self.nested(outer):
                n['full'] = outer['full'] + '/' + n['name']
                name_nested(n)

        for t in self.types:
            if t['idx'] not in nested_idx:
                name_nested(t)
        io_, is_ = self.h['images']
        self.images = []
        for i in range(is_ // self.IMAGE_SIZE):
            v = struct.unpack_from('<iiiIiIiIiI', d, io_ + i * self.IMAGE_SIZE)
            self.images.append((self.s(v[0]), v[2], v[3]))

    def s(self, idx):
        o = self.h['string'][0] + idx
        return self.d[o:self.d.index(b'\0', o)].decode('utf8', 'replace')

    def nested(self, t):
        base = self.h['nestedTypes'][0]
        return [self.types[struct.unpack_from('<i', self.d, base + 4 * i)[0]]
                for i in range(t['nested_start'], t['nested_start'] + t['nested_count'])]

    def methods(self, t):
        for m in range(t['method_start'], t['method_start'] + t['method_count']):
            o = self.h['methods'][0] + m * self.METHOD_SIZE
            name, _, _, _, _, _, token, _, _, _, argc = struct.unpack_from('<iiiiiiIHHHH', self.d, o)
            yield dict(name=self.s(name), token=token, argc=argc)

    def fields(self, t):
        for f in range(t['field_start'], t['field_start'] + t['field_count']):
            name, _, _ = struct.unpack_from('<iiI', self.d, self.h['fields'][0] + f * self.FIELD_SIZE)
            yield self.s(name)

    def image_of(self, t):
        for name, start, count in self.images:
            if start <= t['idx'] < start + count:
                return name


# --------------------------------------------------------------------------- IL2CPP
class Il2Cpp:
    def __init__(self, lib, meta):
        self.elf, self.meta = Elf(lib), Metadata(meta)
        self.modules = {}  # image name -> (count, methodPointers VA)
        by_addend = {}
        wanted = {}
        for name, _, _ in self.meta.images:
            pos = self.elf.d.find(b'\0' + name.encode() + b'\0')
            if pos >= 0:
                wanted[self.elf.o2v(pos + 1)] = name
        for o, a in self.elf.rel.items():
            if a in wanted:
                by_addend.setdefault(a, []).append(o)
        for va, name in wanted.items():
            for o in by_addend.get(va, []):
                count = self.elf.q(o + 8)
                if 0 < count < 300000 and (o + 16) in self.elf.rel:
                    self.modules[name] = (count, self.elf.rel[o + 16])
                    break
        self.field_offsets = self._find_field_offsets()
        starts = set()
        for count, arr in self.modules.values():
            for i in range(count):
                p = self.elf.ptr(arr + 8 * i)
                if p:
                    starts.add(p)
        self.method_starts = sorted(starts)

    def _find_field_offsets(self):
        n = len(self.meta.types)
        pat, d = struct.pack('<Q', n), self.elf.d
        i = d.find(pat)
        while i >= 0:
            va = self.elf.o2v(i)
            if i % 8 == 0 and d[i + 16:i + 24] == pat and va and (va + 8) in self.elf.rel:
                return self.elf.rel[va + 8]
            i = d.find(pat, i + 1)
        raise TargetError('IL2CPP metadata registration (field offsets) not found')

    # ---- lookups
    def type(self, pattern):
        hits = [t for t in self.meta.types if fnmatch.fnmatchcase(t.get('full', ''), pattern)]
        if len(hits) != 1:
            if hits:
                hint = 'matches: ' + ', '.join(t['full'] for t in hits[:6])
            else:
                names = [t.get('full', '') for t in self.meta.types]
                close_ = difflib.get_close_matches(pattern.replace('*', ''), names, n=5, cutoff=0.6)
                hint = 'closest classes: ' + (', '.join(close_) if close_ else 'none')
            raise TargetError(f'class {pattern}: {len(hits)} matches. {hint}')
        return hits[0]

    def method(self, cls, name, argc, overload=None):
        t = self.type(cls)
        hits = [m for m in self.meta.methods(t) if fnmatch.fnmatchcase(m['name'], name) and m['argc'] == argc]
        if overload is not None:
            if overload > len(hits):
                raise TargetError(f'{cls}::{name}({argc}) overload #{overload}: only {len(hits)}')
            hits = [hits[overload - 1]]
        if len(hits) != 1:
            methods = list(self.meta.methods(t))
            names = sorted({m['name'] for m in methods})
            similar = difflib.get_close_matches(name.replace('*', ''), names, n=6, cutoff=0.5)
            listed = [f"{m['name']}({m['argc']})" for m in methods if m['name'] in similar or
                      fnmatch.fnmatchcase(m['name'], name)]
            raise TargetError(f'{cls}::{name}({argc}): {len(hits)} matches. '
                              f'candidates in the class: {", ".join(listed[:10]) or "none"}')
        image = self.meta.image_of(t)
        if image not in self.modules:
            raise TargetError(f'{cls}: code module {image} not found')
        count, arr = self.modules[image]
        rid = hits[0]['token'] & 0xffffff
        va = self.elf.ptr(arr + 8 * (rid - 1)) if rid <= count else 0
        if not va:
            raise TargetError(f'{cls}::{name}({argc}): no compiled code')
        return va

    def method_end(self, va):
        import bisect
        i = bisect.bisect_right(self.method_starts, va)
        return self.method_starts[i] if i < len(self.method_starts) else va + 0x4000

    def field(self, cls, name):
        t = self.type(cls)
        names = list(self.meta.fields(t))
        if name not in names:
            similar = difflib.get_close_matches(name, names, n=6, cutoff=0.4)
            raise TargetError(f'{cls}.{name}: field not found. closest fields: {", ".join(similar) or "none"}')
        table = self.elf.ptr(self.field_offsets + 8 * t['idx'])
        off = struct.unpack_from('<i', self.elf.d, self.elf.v2o(table + 4 * names.index(name)))[0]
        if off <= 0:
            raise TargetError(f'{cls}.{name}: no instance offset (static or generic?)')
        return off

    def export(self, name):
        if name not in self.elf.dynsym:
            raise TargetError(f'export {name} not found')
        return self.elf.dynsym[name]

    def code(self, va):
        end = self.method_end(va)
        return [(a, self.elf.word(a)) for a in range(va, end, 4)]


# --------------------------------------------------------------------------- ARM64 helpers
def sx(v, bits):
    return v - (1 << bits) if v & (1 << (bits - 1)) else v


def dec_adrp(w, pc):
    if w & 0x9f000000 != 0x90000000:
        return None
    imm = sx(((w >> 5) & 0x7ffff) << 2 | (w >> 29) & 3, 21)
    return w & 31, (pc & ~0xfff) + (imm << 12)


def dec_ldr_s_imm(w):  # LDR St, [Xn, #imm]
    if w & 0xffc00000 != 0xbd400000:
        return None
    return w & 31, (w >> 5) & 31, ((w >> 10) & 0xfff) * 4


def dec_ldr_x_imm(w):  # LDR Xt, [Xn, #imm]
    if w & 0xffc00000 != 0xf9400000:
        return None
    return w & 31, (w >> 5) & 31, ((w >> 10) & 0xfff) * 8


def dec_ldrb_imm(w):  # LDRB Wt, [Xn, #imm]
    if w & 0xffc00000 != 0x39400000:
        return None
    return w & 31, (w >> 5) & 31, (w >> 10) & 0xfff


def fmov_imm8_value(imm8):
    a, b, cdefgh = imm8 >> 7, (imm8 >> 6) & 1, imm8 & 0x3f
    bits = (a << 31) | ((0x1f if b else 0x20) << 25) | (cdefgh << 19)
    return struct.unpack('<f', struct.pack('<I', bits))[0]


def dec_fmov_s_imm(w):  # FMOV St, #imm
    if w & 0xffe01fe0 != 0x1e201000:
        return None
    return w & 31, fmov_imm8_value((w >> 13) & 0xff)


def enc_fmov_s(reg, value):
    if value == 0:
        return 0x1e2703e0 | reg  # fmov sN, wzr
    for imm8 in range(256):
        if fmov_imm8_value(imm8) == value:
            return 0x1e201000 | (imm8 << 13) | reg
    raise TargetError(f'{value} cannot be encoded as fmov immediate')


def dec_branch(w, pc):  # B / BL
    if w & 0x7c000000 == 0x14000000:
        return ('bl' if w & 0x80000000 else 'b'), pc + sx(w & 0x3ffffff, 26) * 4
    return None


def dec_cond_branch(w, pc):  # CBZ/CBNZ/TBZ/TBNZ
    if w & 0x7e000000 == 0x34000000:  # cbz/cbnz
        return pc + sx((w >> 5) & 0x7ffff, 19) * 4
    if w & 0x7e000000 == 0x36000000:  # tbz/tbnz
        return pc + sx((w >> 5) & 0x3fff, 14) * 4
    return None


def enc_b(pc, target):
    off = (target - pc) // 4
    if not -(1 << 25) <= off < (1 << 25):
        raise TargetError('branch out of range')
    return 0x14000000 | (off & 0x3ffffff)


def pc_relative(w):
    """True for instructions that cannot be moved to a trampoline as-is."""
    return (w & 0x1f000000 == 0x10000000 or      # adr/adrp
            w & 0x7c000000 == 0x14000000 or      # b/bl
            w & 0x7e000000 in (0x34000000, 0x36000000) or  # cbz/cbnz/tbz/tbnz
            w & 0xff000010 == 0x54000000 or      # b.cond
            w & 0x3b000000 == 0x18000000)        # ldr literal


def float_loads(il, va):
    """(address, reg, value) for every float literal loaded by the method at va."""
    code, out, pages = il.code(va), [], {}
    for a, w in code:
        p = dec_adrp(w, a)
        if p:
            pages[p[0]] = p[1]
            continue
        f = dec_fmov_s_imm(w)
        if f:
            out.append((a, f[0], f[1]))
            continue
        ld = dec_ldr_s_imm(w)
        if ld and ld[1] in pages:
            target = pages[ld[1]] + ld[2]
            v = il.elf.f32(target)
            ro = any(va_ <= target < va_ + sz and not pf & 2 for va_, _, sz, pf in il.elf.loads)
            if v is not None and ro:
                out.append((a, ld[0], v))
    return out


# --------------------------------------------------------------------------- targets
def parse_targets(path=TARGETS):
    items = []
    for n, line in enumerate(path.read_text().splitlines(), 1):
        line = line.split('#', 1)[0].strip() if not line.lstrip().startswith('#') else ''
        if line:
            items.append((n, line.split()))
    return items


def close(a, b):
    return math.isclose(a, b, rel_tol=1e-5, abs_tol=1e-6)


def resolve(il, items):
    """Return (resolved, edits, errors). resolved: id -> (kind, value); edits: group -> [(va, old, new)]."""
    resolved, edits, errors = {}, {}, []
    for n, f in items:
        kind = f[0]
        try:
            if kind == 'method':
                resolved[f[1]] = ('method', il.method(f[2], f[3], int(f[4]), int(f[5]) if len(f) > 5 else None))
            elif kind == 'export':
                resolved[f[1]] = ('method', il.export(f[2]))
            elif kind == 'flag':
                va = il.method(f[2], f[3], int(f[4]))
                code, pages, flag = il.code(va)[:24], {}, None
                for a, w in code:
                    p = dec_adrp(w, a)
                    if p:
                        pages[p[0]] = p[1]
                    b = dec_ldrb_imm(w)
                    if b and b[1] in pages:
                        flag = pages[b[1]] + b[2]
                        break
                if flag is None:
                    raise TargetError(f'{f[2]}::{f[3]}: lazy-init flag not found')
                resolved[f[1]] = ('data', flag)
            elif kind == 'field':
                resolved[f[1]] = ('field', il.field(f[2], f[3]))
            elif kind == 'const':
                value = int(f[2], 0)
                va = il.method(f[3], f[4], int(f[5]))
                if not any((x := dec_ldr_x_imm(w)) and x[2] == value for _, w in il.code(va)):
                    raise TargetError(f'{f[3]}::{f[4]} no longer reads offset {f[2]} ({f[1]})')
                resolved[f[1]] = ('field', value)
            elif kind == 'hook':
                va = il.method(f[2], f[3], int(f[4]), int(f[5]) if len(f) > 5 else None)
                first = il.elf.word(va)
                if pc_relative(first):
                    raise TargetError(f'hook {f[1]}: first instruction 0x{first:08x} is PC-relative')
                resolved[f[1]] = ('hook', va)
            elif kind == 'cave':
                va = il.method(f[2], f[3], int(f[4]))
                resolved[f[1]] = ('cave', va, il.method_end(va) - va)
            elif kind == 'entry':
                va = il.method(f[2], f[3], int(f[4]))
                for i, word in enumerate(f[5:]):
                    edits.setdefault(f[1], []).append((va + 4 * i, il.elf.word(va + 4 * i), int(word, 0)))
            elif kind == 'float':
                va = il.method(f[2], f[3], int(f[4]))
                reg, old, new, which, count = int(f[5]), float(f[6]), float(f[7]), f[8], int(f[9])
                hits = [(a, r, v) for a, r, v in float_loads(il, va) if r == reg and close(v, old)]
                if len(hits) != count:
                    loads = ', '.join(f's{r}={v:g}' for _, r, v in float_loads(il, va))
                    raise TargetError(f'{f[2]}: {len(hits)} loads of {old} into s{reg}, expected {count}. '
                                      f'float loads in this method, in order: {loads or "none"}')
                chosen = hits if which == 'all' else [hits[int(which) - 1]]
                for a, _, _ in chosen:
                    edits.setdefault(f[1], []).append((a, il.elf.word(a), enc_fmov_s(reg, new)))
            elif kind == 'movzf':
                va = il.method(f[2], f[3], int(f[4]))
                old = struct.unpack('<I', struct.pack('<f', float(f[5])))[0]
                new = struct.unpack('<I', struct.pack('<f', float(f[6])))[0]
                if old & 0xffff or new & 0xffff:
                    raise TargetError('movzf needs floats with a zero low half')
                hits = [(a, w) for a, w in il.code(va)
                        if w & 0xffe00000 == 0x52a00000 and (w >> 5) & 0xffff == old >> 16]
                if len(hits) != 1:
                    raise TargetError(f'{f[2]}::{f[3]}: {len(hits)} movz of {f[5]}')
                a, w = hits[0]
                edits.setdefault(f[1], []).append((a, w, (w & ~(0xffff << 5)) | ((new >> 16) << 5)))
            elif kind == 'takebranch':
                va = il.method(f[2], f[3], int(f[4]))
                callee = il.method(f[5], f[6], int(f[7]))
                code = il.code(va)
                calls = [i for i, (a, w) in enumerate(code)
                         if (b := dec_branch(w, a)) and b[0] == 'bl' and b[1] == callee]
                if len(calls) != 1:
                    raise TargetError(f'{f[2]}::{f[3]}: {len(calls)} calls to {f[6]}')
                a, w = code[calls[0] + 1]
                target = dec_cond_branch(w, a)
                if target is None:
                    raise TargetError(f'{f[2]}::{f[3]}: no conditional branch after {f[6]}')
                edits.setdefault(f[1], []).append((a, w, enc_b(a, target)))
            else:
                raise TargetError(f'unknown kind {kind}')
        except TargetError as e:
            errors.append(f'line {n}: {e}')
    return resolved, edits, errors


def main(argv):
    args = [a for a in argv if not a.startswith('--')]
    if not args:
        print(__doc__)
        return 2
    try:
        il = Il2Cpp(*load_game(args))
    except TargetError as e:
        print(f'ERROR: {e}')
        return 1
    resolved, edits, errors = resolve(il, parse_targets())
    if '--list' in argv:
        for k, v in resolved.items():
            print(f'{v[0]:7} {k:36} ' + ' '.join(hex(x) for x in v[1:]))
        for g, es in edits.items():
            for a, o, n in es:
                print(f'edit    {g:36} 0x{a:x} 0x{o:08x} -> 0x{n:08x}')
    print(f'metadata v{il.meta.version}, {len(il.meta.types)} types; '
          f'{len(resolved)} targets resolved, {sum(len(e) for e in edits.values())} instruction edits')
    for e in errors:
        print('FAILED ' + e)
    print('ALL OK' if not errors else f'{len(errors)} target(s) failed: see docs/UPDATING.md')
    return 1 if errors else 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
