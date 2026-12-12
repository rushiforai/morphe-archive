"""List every Android framework API an APK's code references that is newer than a given API level.

usage: python -I apiscan.py <apk> <api-versions.xml> [min_api=29]
Reads the dex method / field / type tables directly (every referenced API is listed there) and looks each up in the
SDK's api-versions.xml (class / method / field "since" levels).
"""
import struct
import sys
import zipfile
import xml.etree.ElementTree as ET
from collections import defaultdict


def uleb(b, i):
    r = s = 0
    while True:
        x = b[i]
        i += 1
        r |= (x & 0x7F) << s
        if x < 0x80:
            return r, i
        s += 7


def strings(b):
    size, off = struct.unpack_from('<II', b, 0x38)
    out = []
    for k in range(size):
        (so,) = struct.unpack_from('<I', b, off + 4 * k)
        _, j = uleb(b, so)
        e = b.index(b'\0', j)
        out.append(b[j:e].decode('utf-8', 'replace'))
    return out


def tables(b):
    s = strings(b)
    tsize, toff = struct.unpack_from('<II', b, 0x40)
    types = [s[struct.unpack_from('<I', b, toff + 4 * k)[0]] for k in range(tsize)]
    psize, poff = struct.unpack_from('<II', b, 0x48)
    protos = []
    for k in range(psize):
        _, ret, params = struct.unpack_from('<III', b, poff + 12 * k)
        args = []
        if params:
            (n,) = struct.unpack_from('<I', b, params)
            args = [types[struct.unpack_from('<H', b, params + 4 + 2 * a)[0]] for a in range(n)]
        protos.append('(' + ''.join(args) + ')' + types[ret])
    fsize, foff = struct.unpack_from('<II', b, 0x50)
    fields = []
    for k in range(fsize):
        c, t, n = struct.unpack_from('<HHI', b, foff + 8 * k)
        fields.append((types[c], s[n], types[t]))
    msize, moff = struct.unpack_from('<II', b, 0x58)
    methods = []
    for k in range(msize):
        c, p, n = struct.unpack_from('<HHI', b, moff + 8 * k)
        methods.append((types[c], s[n], protos[p]))
    # Classes defined in this dex (not framework).
    csize, coff = struct.unpack_from('<II', b, 0x60)
    defined = {types[struct.unpack_from('<I', b, coff + 32 * k)[0]] for k in range(csize)}
    return types, fields, methods, defined


def load_api(path):
    root = ET.parse(path).getroot()
    classes = {}
    for c in root.iter('class'):
        name = 'L' + c.get('name') + ';'
        since = int(float(c.get('since', '1')))
        members = {}
        for m in c:
            if m.tag in ('method', 'field'):
                members[m.get('name')] = int(float(m.get('since', since)))
        supers = [x.get('name') for x in c if x.tag in ('extends', 'implements')]
        classes[name] = (since, members, supers)
    return classes


def member_since(classes, cls, key, seen=None):
    """The member's level in [cls] or the nearest class above it that declares it; None if not found."""
    seen = seen or set()
    if cls in seen or cls not in classes:
        return None
    seen.add(cls)
    since, members, supers = classes[cls]
    if key in members:
        return members[key]
    best = None
    for s in supers:
        v = member_since(classes, 'L' + s + ';', key, seen)
        if v is not None and (best is None or v < best):
            best = v
    return best


def main():
    apk, xml = sys.argv[1], sys.argv[2]
    level = int(sys.argv[3]) if len(sys.argv) > 3 else 29
    classes = load_api(xml)
    found = defaultdict(set)   # api level -> descriptions
    defined_all = set()
    refs_t, refs_f, refs_m = set(), set(), set()
    with zipfile.ZipFile(apk) as z:
        for n in sorted(z.namelist()):
            if not (n.startswith('classes') and n.endswith('.dex')):
                continue
            types, fields, methods, defined = tables(z.read(n))
            defined_all |= defined
            refs_t |= set(types)
            refs_f |= set(fields)
            refs_m |= set(methods)
    for t in refs_t:
        if t in classes and t not in defined_all and classes[t][0] > level:
            found[classes[t][0]].add('class  ' + t)
    for c, name, sig in refs_m:
        if c in defined_all or c not in classes or classes[c][0] > level:
            continue
        v = member_since(classes, c, name + sig)
        if v is not None and v > level:
            found[v].add('method ' + c + '->' + name + sig)
    for c, name, t in refs_f:
        if c in defined_all or c not in classes or classes[c][0] > level:
            continue
        v = member_since(classes, c, name)
        if v is not None and v > level:
            found[v].add('field  ' + c + '->' + name + ':' + t)
    total = 0
    for v in sorted(found):
        print('== API %d (%d)' % (v, len(found[v])))
        for d in sorted(found[v]):
            print('  ' + d)
        total += len(found[v])
    print('total', total)


main()
