import struct, glob, os

def uleb(b, o):
    r = 0; s = 0
    while True:
        x = b[o]; o += 1
        r |= (x & 0x7f) << s
        if not x & 0x80: break
        s += 7
    return r, o

def _fmt_len(op):
    if op == 0x00: return 1
    if 0x01 <= op <= 0x09: return [1,2,3,1,2,3,1,2,3][op-1]
    if 0x0a <= op <= 0x11: return 1
    if op == 0x12: return 1
    if op in (0x13, 0x15, 0x16, 0x19): return 2
    if op in (0x14, 0x17): return 3
    if op == 0x18: return 5
    if op in (0x1a, 0x1c): return 2
    if op == 0x1b: return 3
    if op in (0x1d, 0x1e): return 1
    if op in (0x1f, 0x20, 0x22, 0x23): return 2
    if op == 0x21: return 1
    if op in (0x24, 0x25, 0x26): return 3
    if op in (0x27, 0x28): return 1
    if op == 0x29: return 2
    if op in (0x2a, 0x2b, 0x2c): return 3
    if 0x2d <= op <= 0x43:
        return 2 if op <= 0x3d else 1
    if 0x44 <= op <= 0x6d: return 2
    if 0x6e <= op <= 0x72: return 3
    if op == 0x73: return 1
    if 0x74 <= op <= 0x78: return 3
    if op in (0x79, 0x7a): return 1
    if 0x7b <= op <= 0x8f: return 1
    if 0x90 <= op <= 0xaf: return 2
    if 0xb0 <= op <= 0xcf: return 1
    if 0xd0 <= op <= 0xe2: return 2
    if 0xe3 <= op <= 0xf9: return 1
    if op in (0xfa, 0xfb): return 4
    if op in (0xfc, 0xfd): return 3
    if op in (0xfe, 0xff): return 2
    return 1
LEN = [_fmt_len(i) for i in range(256)]

class Method:
    __slots__ = ("dex", "cls", "name", "ret", "params", "flags", "code_off", "midx")
    def sig(self):
        return f"{self.cls}->{self.name}({''.join(self.params)}){self.ret}"

class Dex:
    def __init__(self, path):
        self.path = path
        b = self.b = open(path, "rb").read()
        (self.n_str, self.o_str, self.n_type, self.o_type, self.n_proto, self.o_proto,
         self.n_field, self.o_field, self.n_meth, self.o_meth, self.n_cls, self.o_cls) = struct.unpack_from("<12I", b, 56)
        self._strs = {}
        self.types = [self.string(struct.unpack_from("<I", b, self.o_type + 4*i)[0]) for i in range(self.n_type)]
        self.protos = []
        for i in range(self.n_proto):
            sh, rt, po = struct.unpack_from("<3I", b, self.o_proto + 12*i)
            params = []
            if po:
                n = struct.unpack_from("<I", b, po)[0]
                params = [self.types[x] for x in struct.unpack_from(f"<{n}H", b, po+4)]
            self.protos.append((self.types[rt], params))
        self.classes = {}  # name -> list of Method
        self.class_super = {}
        self._parse_classes()

    def string(self, i):
        s = self._strs.get(i)
        if s is None:
            off = struct.unpack_from("<I", self.b, self.o_str + 4*i)[0]
            _, o = uleb(self.b, off)
            e = self.b.index(b"\0", o)
            s = self.b[o:e].decode("utf-8", "replace")
            self._strs[i] = s
        return s

    def method_ref(self, idx):
        c, p, n = struct.unpack_from("<HHI", self.b, self.o_meth + 8*idx)
        rt, params = self.protos[p]
        return self.types[c], self.string(n), params, rt

    def field_ref(self, idx):
        c, t, n = struct.unpack_from("<HHI", self.b, self.o_field + 8*idx)
        return self.types[c], self.string(n), self.types[t]

    def _parse_classes(self):
        b = self.b
        for i in range(self.n_cls):
            ci, af, sup, itf, sf, ann, cdo, sv = struct.unpack_from("<8I", b, self.o_cls + 32*i)
            cname = self.types[ci]
            self.class_super[cname] = self.types[sup] if sup != 0xffffffff else None
            ms = []
            self.classes[cname] = ms
            if not cdo: continue
            o = cdo
            sfs, o = uleb(b, o); ifs, o = uleb(b, o); dms, o = uleb(b, o); vms, o = uleb(b, o)
            for _ in range(sfs + ifs):
                _, o = uleb(b, o); _, o = uleb(b, o)
            for cnt in (dms, vms):
                idx = 0
                for _ in range(cnt):
                    d, o = uleb(b, o); fl, o = uleb(b, o); co, o = uleb(b, o)
                    idx += d
                    m = Method()
                    m.dex = self; m.midx = idx
                    _, m.name, m.params, m.ret = self.method_ref(idx)
                    m.cls = cname; m.flags = fl; m.code_off = co
                    ms.append(m)

    def insns(self, m):
        """yield (offset_units, opcode, unit_tuple)"""
        if not m.code_off: return
        b = self.b
        n = struct.unpack_from("<I", b, m.code_off + 12)[0]
        units = struct.unpack_from(f"<{n}H", b, m.code_off + 16)
        pc = 0
        while pc < n:
            u = units[pc]; op = u & 0xff
            if op == 0 and u != 0:
                if u == 0x0100: l = units[pc+1]*2 + 4
                elif u == 0x0200: l = units[pc+1]*4 + 2
                elif u == 0x0300:
                    w = units[pc+1]; sz = units[pc+2] | (units[pc+3] << 16)
                    l = (sz*w + 1)//2 + 4
                else: l = 1
            else:
                l = LEN[op]
            yield pc, op, units[pc:pc+l]
            pc += l

    def refs(self, m):
        """return (strings, invokes[], fields[]) for a method"""
        strs, inv, fld = [], [], []
        for pc, op, u in self.insns(m):
            if op == 0x1a: strs.append(self.string(u[1]))
            elif op == 0x1b: strs.append(self.string(u[1] | (u[2] << 16)))
            elif 0x6e <= op <= 0x72 or 0x74 <= op <= 0x78: inv.append(self.method_ref(u[1]))
            elif 0x52 <= op <= 0x6d: fld.append((op, self.field_ref(u[1])))
        return strs, inv, fld

def load_all(d):
    return [Dex(p) for p in sorted(glob.glob(os.path.join(d, "classes*.dex")))]
