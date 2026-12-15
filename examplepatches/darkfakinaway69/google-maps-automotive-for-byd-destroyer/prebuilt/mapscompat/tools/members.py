"""Members of Android 11/12 (API 30-32) that Maps references, for the shim generator.

usage: python -I members.py <apk> <api-versions.xml> <apiscan.py> <missing-classes.txt> > members.tsv
Lines: M|F <owner> <name> <descriptor> <since> <missing:0/1> <how: virtual|static|direct|super|interface|sget|iget|...>
       C <class> <since> <super> <interfaces...>   (missing classes only)
"""
import sys, struct, zipfile
from collections import defaultdict
src = open(sys.argv[3]).read().replace('\nmain()\n', '\n'); ns = {}; exec(compile(src, 'a', 'exec'), ns)
classes = ns['load_api'](sys.argv[2])
missing = set('L' + l.strip().replace('.', '/') + ';' for l in open(sys.argv[4]) if l.strip())
uleb = ns['uleb']

def code_refs(b, methods, fields):
    """(opcode name, kind, index) for every method/field reference instruction in the dex."""
    out = defaultdict(set)   # ('m', idx) -> {how}
    csize, coff = struct.unpack_from('<II', b, 0x60)
    for k in range(csize):
        cdata = struct.unpack_from('<I', b, coff + 32 * k + 24)[0]
        if not cdata: continue
        i = cdata
        sf, i = uleb(b, i); inf, i = uleb(b, i); dm, i = uleb(b, i); vm, i = uleb(b, i)
        for _ in range(sf + inf): _, i = uleb(b, i); _, i = uleb(b, i)
        for _ in range(dm + vm):
            _, i = uleb(b, i); _, i = uleb(b, i); co, i = uleb(b, i)
            if not co: continue
            n = struct.unpack_from('<I', b, co + 12)[0]; p = co + 16; e = p + 2 * n
            while p < e:
                op = b[p]
                if op == 0x00 and b[p+1] in (1, 2, 3):   # payloads
                    ident = b[p+1]
                    if ident == 1: sz = struct.unpack_from('<H', b, p+2)[0]; p += (4 + sz * 2) * 2
                    elif ident == 2: sz = struct.unpack_from('<H', b, p+2)[0]; p += (2 + sz * 4) * 2
                    else:
                        w, sz = struct.unpack_from('<HI', b, p+2); p += (4 + (sz * w + 1) // 2) * 2
                    continue
                L = FMT[op]
                if 0x6e <= op <= 0x72 or 0x74 <= op <= 0x78:
                    idx = struct.unpack_from('<H', b, p+2)[0]
                    out[('m', idx)].add(INV[op])
                elif 0x52 <= op <= 0x6d:
                    idx = struct.unpack_from('<H', b, p+2)[0]
                    out[('f', idx)].add(FOP[op])
                p += L * 2
    return out

# instruction lengths in code units, by opcode
FMT = [1]*256
for o in [0x02,0x05,0x08,0x13,0x15,0x16,0x19,0x1a,0x1c,0x1f,0x20,0x22,0x23,0x29,0x2d,0x2e,0x2f,0x30,0x31,0x32,0x33,0x34,0x35,0x36,0x37,0x38,0x39,0x3a,0x3b,0x3c,0x3d] + list(range(0x44,0x6e)) + list(range(0x90,0xb0)) + list(range(0xd0,0xe3)) + [0xfe,0xff]:
    FMT[o] = 2
for o in [0x03,0x06,0x09,0x14,0x17,0x1b,0x24,0x25,0x26,0x2a,0x2b,0x2c] + list(range(0x6e,0x73)) + list(range(0x74,0x79)) + [0xfc,0xfd]:
    FMT[o] = 3
FMT[0x18] = 5; FMT[0xfa] = 4; FMT[0xfb] = 4
for o in list(range(0x3e,0x44)) + [0x73] + list(range(0x79,0x7b)) + list(range(0xe3,0xfa)): FMT[o] = 1
INV = {0x6e:'virtual',0x6f:'super',0x70:'direct',0x71:'static',0x72:'interface',0x74:'virtual',0x75:'super',0x76:'direct',0x77:'static',0x78:'interface'}
FOP = {o: ('iget' if o < 0x59 else 'iput' if o < 0x60 else 'sget' if o < 0x67 else 'sput') for o in range(0x52, 0x6e)}

supers = {}          # app class -> superclass
refs = defaultdict(set)
with zipfile.ZipFile(sys.argv[1]) as z:
    for n in sorted(z.namelist()):
        if not (n.startswith('classes') and n.endswith('.dex')): continue
        b = z.read(n)
        types, fields, methods, defined = ns['tables'](b)
        csize, coff = struct.unpack_from('<II', b, 0x60)
        for k in range(csize):
            c, _, sup = struct.unpack_from('<III', b, coff + 32 * k)
            supers[types[c]] = types[sup] if sup != 0xFFFFFFFF else None
        for (kind, idx), hows in code_refs(b, methods, fields).items():
            if kind == 'm':
                o, nm, sig = methods[idx]; refs[('M', o, nm, sig)] |= hows
            else:
                o, nm, t = fields[idx]; refs[('F', o, nm, t)] |= hows

def framework_owner(o):
    seen = 0
    while o in supers and seen < 50:
        o = supers[o]; seen += 1
        if o is None: return None
    return o

out = []
for (k, o, nm, d), hows in refs.items():
    f = o if o not in supers else framework_owner(o)
    if f is None or f not in classes: continue
    if o != f:
        # A member reached through a Maps class: only framework members count, not the class's own.
        if nm == '<init>' or ns['member_since'](classes, f, nm + d if k == 'M' else nm) is None: continue
    if f in missing:
        since = classes[f][0]
        out.append((k, f, nm, d, since, 1, ','.join(sorted(hows)), o))
        continue
    key = nm + d if k == 'M' else nm
    v = ns['member_since'](classes, f, key)
    if v is not None and 29 < v <= 32:
        out.append((k, f, nm, d, v, 0, ','.join(sorted(hows)), o))
for r in sorted(set(out)):
    print(' '.join(map(str, r)))
for c in sorted(missing):
    if c in classes:
        since, members, sups = classes[c]
        print('C', c, since, ' '.join('L' + s + ';' for s in sups))
