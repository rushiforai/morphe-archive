#!/usr/bin/env python3
"""
cinetools.py - small, dependency-free APK analysis helpers used while building the Cinemana patches.

Usage:  python3 cinetools.py <apk> <command> [args]

Commands
  manifest                         parsed AndroidManifest.xml (activities, orientation, permissions...)
  res-find <substr>                find resources whose NAME contains substr (type, name, value / file path)
  layout <res/path.xml> [--all]    dump a binary layout XML with resource names (id, constraints, sizes)
  classes <prefix>                 list classes whose descriptor starts with prefix (e.g. Lcom/shabakaty/cinemana/player/)
  class <Ldescriptor;>             super class + every method with its prototype and code size
  dis <Ldescriptor;> <method>      disassemble a method (readable subset of Dalvik)
  callers <methodName> [Lclass;]   who calls a method (by name, optionally restricted to a defining class)
  find-method <name>               classes that DEFINE a method with this name
  strings <regex>                  string-pool entries of all dex files that match the regex
  sig                              signing certificate of the APK (SHA-1 / SHA-256), needed for GmsCore spoofing

Notes: names in Cinemana's code are partly obfuscated by R8 (classes like s64, ad3, q10). Resource NAMES are kept,
only file paths are shortened (res/y_.xml). Use res-find / layout to map names to files.
"""
import sys, struct, zipfile, re, hashlib, subprocess, tempfile, os

# ---------------------------------------------------------------- helpers
def uleb(d, p):
    r = 0; s = 0
    while True:
        b = d[p]; p += 1
        r |= (b & 0x7f) << s; s += 7
        if not b & 0x80: break
    return r, p

def ilen(u, k):
    """Length in 16-bit code units of the Dalvik instruction at index k."""
    op = u[k] & 0xff
    if op == 0:
        h = u[k]
        if h == 0x0100: return u[k+1]*2 + 4
        if h == 0x0200: return u[k+1]*4 + 2
        if h == 0x0300:
            w = u[k+1]; sz = u[k+2] | (u[k+3] << 16); return (sz*w + 1)//2 + 4
        return 1
    if op in (0x02, 0x05, 0x08): return 2
    if op in (0x03, 0x06, 0x09): return 3
    if op <= 0x11: return 1
    if op == 0x12: return 1
    if op in (0x13, 0x15, 0x16, 0x19): return 2
    if op in (0x14, 0x17): return 3
    if op == 0x18: return 5
    if op in (0x1a, 0x1c, 0x1f, 0x20, 0x22, 0x23): return 2
    if op == 0x1b: return 3
    if op in (0x1d, 0x1e, 0x21, 0x27, 0x28): return 1
    if op in (0x24, 0x25, 0x26, 0x2a, 0x2b, 0x2c): return 3
    if op == 0x29: return 2
    if 0x2d <= op <= 0x6d: return 2
    if 0x6e <= op <= 0x72 or 0x74 <= op <= 0x78: return 3
    if 0x7b <= op <= 0x8f: return 1
    if 0x90 <= op <= 0xaf: return 2
    if 0xb0 <= op <= 0xcf: return 1
    if 0xd0 <= op <= 0xe2: return 2
    if op in (0xfa, 0xfb): return 4
    if op in (0xfc, 0xfd): return 3
    if op in (0xfe, 0xff): return 2
    return 1

INVOKES = {0x6e: 'virtual', 0x6f: 'super', 0x70: 'direct', 0x71: 'static', 0x72: 'interface',
           0x74: 'virtual/range', 0x75: 'super/range', 0x76: 'direct/range', 0x77: 'static/range', 0x78: 'interface/range'}

# ---------------------------------------------------------------- dex
class Dex:
    def __init__(self, data, name):
        d = self.d = data; self.name = name
        self.strn, self.stro = struct.unpack('<II', d[56:64])
        self.tyn, self.tyo = struct.unpack('<II', d[64:72])
        self.prn, self.pro = struct.unpack('<II', d[72:80])
        self.fn, self.fo = struct.unpack('<II', d[80:88])
        self.mn, self.mo = struct.unpack('<II', d[88:96])
        self.cn, self.co = struct.unpack('<II', d[96:104])
        self._s = {}

    def s(self, i):
        if i in self._s: return self._s[i]
        o = struct.unpack('<I', self.d[self.stro+4*i:self.stro+4*i+4])[0]
        l, p = uleb(self.d, o); e = self.d.index(b'\0', p)
        v = self.d[p:e].decode('utf8', 'replace'); self._s[i] = v; return v

    def t(self, i):
        return self.s(struct.unpack('<I', self.d[self.tyo+4*i:self.tyo+4*i+4])[0])

    def proto(self, pr):
        sh, ret, par = struct.unpack('<III', self.d[self.pro+12*pr:self.pro+12*pr+12])
        ps = []
        if par:
            cnt = struct.unpack('<I', self.d[par:par+4])[0]
            ps = [self.t(struct.unpack('<H', self.d[par+4+2*k:par+6+2*k])[0]) for k in range(cnt)]
        return '(' + ''.join(ps) + ')' + self.t(ret)

    def method(self, i):
        c, pr, n = struct.unpack('<HHI', self.d[self.mo+8*i:self.mo+8*i+8])
        return self.t(c), self.s(n), self.proto(pr)

    def field(self, i):
        c, ty, n = struct.unpack('<HHI', self.d[self.fo+8*i:self.fo+8*i+8])
        return self.t(c), self.s(n), self.t(ty)

    def mref(self, i):
        c, n, p = self.method(i); return '%s.%s%s' % (c.split('/')[-1], n, p)

    def fref(self, i):
        c, n, t = self.field(i); return '%s.%s:%s' % (c.split('/')[-1], n, t)

    def classes(self):
        for ci in range(self.cn):
            cd = struct.unpack('<IIIIIIII', self.d[self.co+32*ci:self.co+32*ci+32])
            yield self.t(cd[0]), (self.t(cd[2]) if cd[2] != 0xFFFFFFFF else None), cd[6]

    def methods(self, only_class=None):
        """yield (class, method_idx, access, regs, ins, units tuple) for every method that has code"""
        d = self.d
        for cname, sup, cdo in self.classes():
            if only_class and cname != only_class: continue
            if not cdo: continue
            p = cdo
            sf, p = uleb(d, p); inf, p = uleb(d, p); dm, p = uleb(d, p); vm, p = uleb(d, p)
            for _ in range(sf + inf):
                _, p = uleb(d, p); _, p = uleb(d, p)
            for cnt in (dm, vm):
                idx = 0
                for _ in range(cnt):
                    dl, p = uleb(d, p); idx += dl
                    acc, p = uleb(d, p); co_, p = uleb(d, p)
                    if not co_: continue
                    regs, ins, outs, tries, dbg, isz = struct.unpack('<HHHHII', d[co_:co_+16])
                    yield cname, idx, acc, regs, ins, struct.unpack('<%dH' % isz, d[co_+16:co_+16+isz*2])

def load_dex(apk):
    z = zipfile.ZipFile(apk)
    names = sorted([n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex', n)],
                   key=lambda n: (len(n), n))
    return [Dex(z.read(n), n) for n in names]

def disasm(dex, cls, mname):
    found = False
    for c, idx, acc, regs, ins, u in dex.methods(cls):
        if dex.method(idx)[1] != mname: continue
        found = True
        print('== %s.%s%s  regs=%d ins=%d units=%d' % (c.split('/')[-1], mname, dex.method(idx)[2], regs, ins, len(u)))
        k = 0
        while k < len(u):
            op = u[k] & 0xff; a = (u[k] >> 8) & 0xf; b = (u[k] >> 12) & 0xf; aa = (u[k] >> 8) & 0xff
            L = ilen(u, k); txt = None
            if op == 0x12: txt = 'const/4 v%d, %d' % (a, b if b < 8 else b - 16)
            elif op == 0x13: txt = 'const/16 v%d, %d' % (aa, struct.unpack('<h', struct.pack('<H', u[k+1]))[0])
            elif op == 0x14: txt = 'const v%d, %d (0x%x)' % (aa, struct.unpack('<i', struct.pack('<I', u[k+1] | (u[k+2] << 16)))[0], u[k+1] | (u[k+2] << 16))
            elif op == 0x15: txt = 'const/high16 v%d, 0x%x0000' % (aa, u[k+1])
            elif op == 0x1a: txt = 'const-string v%d, "%s"' % (aa, dex.s(u[k+1]))
            elif op == 0x1c: txt = 'const-class v%d, %s' % (aa, dex.t(u[k+1]))
            elif op == 0x22: txt = 'new-instance v%d, %s' % (aa, dex.t(u[k+1]))
            elif op in INVOKES: txt = 'invoke-%s %s' % (INVOKES[op], dex.mref(u[k+1]))
            elif 0x52 <= op <= 0x58: txt = 'iget v%d, v%d, %s' % (a, b, dex.fref(u[k+1]))
            elif 0x59 <= op <= 0x5f: txt = 'iput v%d, v%d, %s' % (a, b, dex.fref(u[k+1]))
            elif 0x60 <= op <= 0x66: txt = 'sget v%d, %s' % (aa, dex.fref(u[k+1]))
            elif 0x67 <= op <= 0x6d: txt = 'sput v%d, %s' % (aa, dex.fref(u[k+1]))
            elif op in (0x0a, 0x0b, 0x0c): txt = 'move-result v%d' % aa
            elif op == 0x0e: txt = 'return-void'
            elif op in (0x0f, 0x10, 0x11): txt = 'return v%d' % aa
            print('  %4d: %s' % (k, txt or 'op%02x (%s)' % (op, ' '.join('%04x' % x for x in u[k:k+L]))))
            k += L
    if not found: print('method not found:', cls, mname)

# ---------------------------------------------------------------- binary xml / resources
def _pool(d, off):
    t, hs, sz, sc, stc, fl, so, sto = struct.unpack('<HHIIIIII', d[off:off+28])
    utf8 = fl & 0x100
    offs = struct.unpack('<%dI' % sc, d[off+28:off+28+4*sc]); out = []
    for o in offs:
        p = off + so + o
        if utf8:
            l = d[p]; p += 1 if l < 0x80 else 2
            l = d[p]
            if l & 0x80: l = ((l & 0x7f) << 8) | d[p+1]; p += 2
            else: p += 1
            out.append(d[p:p+l].decode('utf8', 'replace'))
        else:
            l = struct.unpack('<H', d[p:p+2])[0]; p += 2
            out.append(d[p:p+l*2].decode('utf-16le', 'replace'))
    return out, sz

class Arsc:
    def __init__(self, apk):
        d = self.d = zipfile.ZipFile(apk).read('resources.arsc')
        t, hs, sz, pc = struct.unpack('<HHII', d[0:12])
        self.gp, gsz = _pool(d, hs)
        self.res = {}
        p = hs + gsz
        while p < len(d):
            t, hs2, sz2 = struct.unpack('<HHI', d[p:p+8])
            if t == 0x200:
                pid = struct.unpack('<I', d[p+8:p+12])[0]
                tso, ltn, kso, lkn = struct.unpack('<IIII', d[p+268:p+284])
                tp, _ = _pool(d, p+tso); kp, _ = _pool(d, p+kso)
                q = p + hs2; end = p + sz2
                while q < end:
                    qt, qh, qs = struct.unpack('<HHI', d[q:q+8])
                    if qt == 0x201:
                        tid = d[q+8]; cnt = struct.unpack('<I', d[q+12:q+16])[0]; es = struct.unpack('<I', d[q+16:q+20])[0]
                        offs = struct.unpack('<%dI' % cnt, d[q+qh:q+qh+4*cnt])
                        for i, o in enumerate(offs):
                            if o == 0xFFFFFFFF: continue
                            e = q + es + o
                            esz, fl, key = struct.unpack('<HHI', d[e:e+8])
                            if fl & 1: continue
                            vs, _, dt, dat = struct.unpack('<HBBI', d[e+8:e+16])
                            rid = (pid << 24) | (tid << 16) | i
                            self.res.setdefault(rid, []).append((tp[tid-1], kp[key], self.gp[dat] if dt == 3 else dat))
                    q += qs
                p = end
            else:
                p += sz2

    def name(self, rid):
        v = self.res.get(rid)
        return '@%s/%s' % (v[0][0], v[0][1]) if v else '@0x%08x' % rid

_MULT = [0.00390625, 3.0517578125e-05, 1.1920928955078125e-07, 4.656612873077393e-10]
_UNITS = ['px', 'dp', 'sp', 'pt', 'in', 'mm']

def _value(arsc, dt, dat, raw_s):
    if raw_s is not None: return raw_s
    if dt == 1: return arsc.name(dat)
    if dt == 2: return '?attr/0x%x' % dat
    if dt == 4: return '%g' % struct.unpack('<f', struct.pack('<I', dat))[0]
    if dt == 5:
        v = (dat & 0xFFFFFF00) * _MULT[(dat >> 4) & 3]; u = dat & 0xf
        return '%g%s' % (v, _UNITS[u] if u < 6 else '?')
    if dt == 0x10: return str(struct.unpack('<i', struct.pack('<I', dat))[0])
    if dt == 0x11: return '0x%x' % dat
    if dt == 0x12: return 'true' if dat else 'false'
    if 0x1c <= dt <= 0x1f: return '#%08x' % dat
    return '0x%x(t%d)' % (dat, dt)

def dump_xml(apk, path, arsc, show_all=True, only_attrs=None):
    d = zipfile.ZipFile(apk).read(path); off = 8
    sp, sz = _pool(d, off)
    p = off + sz; depth = 0; out = []
    while p < len(d):
        t, hs2, sz2 = struct.unpack('<HHI', d[p:p+8])
        if t == 0x102:
            nm = struct.unpack('<I', d[p+20:p+24])[0]
            ao, _, ac = struct.unpack('<HHH', d[p+24:p+30]); base = p + 16 + ao; a = []
            for i in range(ac):
                x = base + i*20
                ans, an, raw, vs, r8, dt, dat = struct.unpack('<IIIHBBI', d[x:x+20])
                n = sp[an] if an != 0xFFFFFFFF else '?'
                if not show_all and only_attrs and not (n in only_attrs or n.startswith('layout_constraint')): continue
                raw_s = sp[raw] if raw != 0xFFFFFFFF else None
                a.append('%s=%s' % (n, _value(arsc, dt, dat, raw_s)))
            out.append('  '*depth + '<' + sp[nm] + (' ' + ' '.join(a) if a else '') + '>')
            depth += 1
        elif t == 0x103:
            depth -= 1
        p += sz2
    return '\n'.join(out)

# ---------------------------------------------------------------- signing certificate
def signing_cert(apk):
    z = zipfile.ZipFile(apk)
    rsa = [n for n in z.namelist() if n.startswith('META-INF/') and n.endswith(('.RSA', '.DSA', '.EC'))]
    if not rsa:
        print('no v1 signature block (META-INF/*.RSA). Use apksigner/keytool on a device or newer tools.'); return
    with tempfile.NamedTemporaryFile(delete=False) as f:
        f.write(z.read(rsa[0])); tmp = f.name
    try:
        pem = subprocess.run(['openssl', 'pkcs7', '-inform', 'DER', '-in', tmp, '-print_certs'], capture_output=True, text=True).stdout
        for h in ('sha1', 'sha256'):
            r = subprocess.run(['openssl', 'x509', '-noout', '-fingerprint', '-' + h], input=pem, capture_output=True, text=True).stdout.strip()
            print(r)
        print(subprocess.run(['openssl', 'x509', '-noout', '-subject', '-dates'], input=pem, capture_output=True, text=True).stdout.strip())
        print('(for the GmsCore patch use the SHA-1 in lowercase hex without colons)')
    finally:
        os.unlink(tmp)

# ---------------------------------------------------------------- commands
def main():
    if len(sys.argv) < 3:
        print(__doc__); sys.exit(1)
    apk, cmd, args = sys.argv[1], sys.argv[2], sys.argv[3:]

    if cmd == 'manifest':
        arsc = Arsc(apk)
        print(dump_xml(apk, 'AndroidManifest.xml', arsc))
    elif cmd == 'res-find':
        arsc = Arsc(apk); q = args[0].lower()
        for rid, v in sorted(arsc.res.items()):
            for ty, nm, val in v:
                if q in nm.lower():
                    print('0x%08x  %-10s %-40s %s' % (rid, ty, nm, str(val)[:70]))
    elif cmd == 'layout':
        arsc = Arsc(apk)
        print(dump_xml(apk, args[0], arsc, show_all=('--all' in args), only_attrs={
            'id', 'layout_width', 'layout_height', 'layout_gravity', 'gravity', 'orientation', 'src', 'background',
            'layout_marginStart', 'layout_marginEnd', 'layout_marginTop', 'layout_marginBottom', 'visibility', 'style',
            'text', 'contentDescription', 'layout'}))
    elif cmd == 'classes':
        for dx in load_dex(apk):
            for c, sup, _ in dx.classes():
                if c.startswith(args[0]): print('%s  [%s]  extends %s' % (c, dx.name, sup))
    elif cmd == 'class':
        for dx in load_dex(apk):
            for c, sup, cdo in dx.classes():
                if c != args[0]: continue
                print(c, 'extends', sup, '(%s)' % dx.name)
                for cc, idx, acc, regs, ins, u in dx.methods(c):
                    print('  %-28s %s   units=%d' % (dx.method(idx)[1], dx.method(idx)[2], len(u)))
    elif cmd == 'dis':
        for dx in load_dex(apk):
            if any(c == args[0] for c, _, _ in dx.classes()):
                disasm(dx, args[0], args[1])
    elif cmd == 'callers':
        name = args[0]; cls = args[1] if len(args) > 1 else None
        for dx in load_dex(apk):
            ids = {i for i in range(dx.mn) if dx.method(i)[1] == name and (cls is None or dx.method(i)[0] == cls)}
            if not ids: continue
            for c, idx, acc, regs, ins, u in dx.methods():
                k = 0
                while k < len(u):
                    op = u[k] & 0xff
                    if op in INVOKES and u[k+1] in ids:
                        print('%s.%s%s  ->  %s   (unit %d, %s)' % (c.split('/')[-1], dx.method(idx)[1], dx.method(idx)[2], dx.mref(u[k+1]), k, dx.name))
                    k += ilen(u, k)
    elif cmd == 'find-method':
        for dx in load_dex(apk):
            for c, idx, acc, regs, ins, u in dx.methods():
                if dx.method(idx)[1] == args[0]:
                    print('%s.%s%s  (%s)' % (c, args[0], dx.method(idx)[2], dx.name))
    elif cmd == 'strings':
        rx = re.compile(args[0])
        for dx in load_dex(apk):
            for i in range(dx.strn):
                s = dx.s(i)
                if rx.search(s): print('[%s] %s' % (dx.name, s[:200]))
    elif cmd == 'sig':
        signing_cert(apk)
    else:
        print('unknown command', cmd); print(__doc__)

if __name__ == '__main__':
    main()
