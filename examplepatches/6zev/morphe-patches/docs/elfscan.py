"""Structure-based discovery of an ELF's constructors and its mutex-destroy calls.

Nothing here is tied to a version: the constructor table, the PLT stub and the call sites are all
read from the file itself, so a new build of the app is patched without new offsets.
"""
import struct

PT_LOAD, PT_DYNAMIC = 1, 2
DT_NULL, DT_PLTRELSZ, DT_STRTAB, DT_SYMTAB = 0, 2, 5, 6
DT_REL, DT_RELSZ, DT_RELENT = 17, 18, 19
DT_RELA, DT_RELASZ, DT_RELAENT = 7, 8, 9
DT_JMPREL, DT_INIT_ARRAY, DT_INIT_ARRAYSZ = 23, 25, 27


class Elf:
    def __init__(self, data):
        self.d = data
        self.is64 = data[4] == 2
        self.sections = self._phdrs()

    # ------------------------------------------------------------------ headers
    def _phdrs(self):
        d = self.d
        if self.is64:
            off, size, count = struct.unpack_from('<Q', d, 0x20)[0], struct.unpack_from('<H', d, 0x36)[0], struct.unpack_from('<H', d, 0x38)[0]
        else:
            off, size, count = struct.unpack_from('<I', d, 0x1C)[0], struct.unpack_from('<H', d, 0x2A)[0], struct.unpack_from('<H', d, 0x2C)[0]
        out = []
        for i in range(count):
            o = off + i * size
            if self.is64:
                t, _, o2, va, _, fs = struct.unpack_from('<IIQQQQ', d, o)
            else:
                t, o2, va, _, fs = struct.unpack_from('<IIIII', d, o)
            out.append(dict(type=t, offset=o2, vaddr=va, size=fs))
        return out

    def off_of(self, vaddr):
        for s in self.sections:
            if s['type'] == PT_LOAD and s['vaddr'] <= vaddr < s['vaddr'] + s['size']:
                return s['offset'] + (vaddr - s['vaddr'])
        raise ValueError(f"vaddr 0x{vaddr:x} not inside a LOAD")

    def dynamic(self):
        seg = next(s for s in self.sections if s['type'] == PT_DYNAMIC)
        out, o, end = {}, seg['offset'], seg['offset'] + seg['size']
        step = 16 if self.is64 else 8
        while o < end:
            if self.is64:
                tag, val = struct.unpack_from('<QQ', self.d, o)
            else:
                tag, val = struct.unpack_from('<II', self.d, o)
            if tag == DT_NULL:
                break
            out.setdefault(tag, val)
            o += step
        return out

    # ------------------------------------------------------------------ tables
    def relocations(self, dyn):
        """(offset_of_slot, addend_or_None, symbol_name) for every relocation we can name."""
        out = []
        if DT_REL in dyn:
            base, size, ent = dyn[DT_REL], dyn.get(DT_RELSZ, 0), dyn.get(DT_RELENT, 8)
            for o in range(self.off_of(base), self.off_of(base) + size, ent):
                r_off, r_info = struct.unpack_from('<II', self.d, o)
                out.append((r_off, None, r_info >> 8))
        if DT_RELA in dyn:
            base, size, ent = dyn[DT_RELA], dyn.get(DT_RELASZ, 0), dyn.get(DT_RELAENT, 24 if self.is64 else 12)
            for o in range(self.off_of(base), self.off_of(base) + size, ent):
                if self.is64:
                    r_off, r_info, add = struct.unpack_from('<QQq', self.d, o)
                else:
                    r_off, r_info, add = struct.unpack_from('<IIi', self.d, o)
                out.append((r_off, add, r_info >> 8 if self.is64 else r_info >> 8))
        return out

    def symbol_name(self, dyn, index):
        strtab = self.off_of(dyn[DT_STRTAB])
        symtab = self.off_of(dyn[DT_SYMTAB])
        ent = 24 if self.is64 else 16
        st_name = struct.unpack_from('<I', self.d, symtab + index * ent)[0]
        end = self.d.index(b'\0', strtab + st_name)
        return self.d[strtab + st_name:end].decode('ascii', 'replace')

    def init_array(self, dyn):
        if DT_INIT_ARRAY not in dyn:
            return []
        base, size = dyn[DT_INIT_ARRAY], dyn.get(DT_INIT_ARRAYSZ, 0)
        step = 8 if self.is64 else 4
        fmt = '<Q' if self.is64 else '<I'
        off = self.off_of(base)
        return [(off + i, struct.unpack_from(fmt, self.d, off + i)[0])
                for i in range(0, size, step)]

    # ------------------------------------------------------------------ PLT / symbols
    def plt_stubs(self, dyn):
        """{got_address: plt_stub_address} decoded from the stub bodies themselves."""
        out = {}
        plt = None
        for s in self.sections:
            pass
        # PLT lives in .plt; find it by walking every LOAD for the classic stub shape
        for seg in self.sections:
            if seg['type'] != PT_LOAD:
                continue
            start = seg['offset']
            end = start + seg['size'] - 12
            for o in range(start, end, 4):
                if self.is64:
                    continue
                w1, w2, w3 = struct.unpack_from('<III', self.d, o)
                if (w1 & 0xFFFFF000) == 0xE28FC000 and (w2 & 0xFFFFF000) == 0xE28CC000 \
                        and (w3 & 0xFFFFF000) == 0xE5BCF000:
                    def ror(v, r):
                        r %= 32
                        return ((v >> r) | (v << (32 - r))) & 0xFFFFFFFF if r else v
                    i1, i2 = w1 & 0xFFF, w2 & 0xFFF
                    v1 = ror(i1 & 0xFF, ((i1 >> 8) & 0xF) * 2)
                    v2 = ror(i2 & 0xFF, ((i2 >> 8) & 0xF) * 2)
                    got = (o + 8 + v1 + v2 + (w3 & 0xFFF)) & 0xFFFFFFFF
                    plt = self.vaddr_of(o)
                    out[got] = plt
        return out

    def vaddr_of(self, offset):
        for s in self.sections:
            if s['type'] == PT_LOAD and s['offset'] <= offset < s['offset'] + s['size']:
                return s['vaddr'] + (offset - s['offset'])
        raise ValueError(f"offset 0x{offset:x} not inside a LOAD")

    def plt_of(self, dyn, name):
        """PLT stub address of one imported function, found through its jump-slot relocation."""
        jmprel = dyn.get(DT_JMPREL)
        if jmprel is None:
            return None
        size = dyn.get(DT_PLTRELSZ, 0)
        # ELF64 uses Rela for .rela.plt (24 bytes), ELF32 uses Rel (8 bytes)
        ent = 24 if self.is64 else 8
        base = self.off_of(jmprel)
        stubs = self.plt_stubs(dyn)
        for o in range(base, base + size, ent):
            if self.is64:
                r_off, r_info = struct.unpack_from('<QQ', self.d, o)
                index = r_info >> 32
            else:
                r_off, r_info = struct.unpack_from('<II', self.d, o)
                index = r_info >> 8
            if self.symbol_name(dyn, index) == name:
                return stubs.get(r_off)
        return None

    # ------------------------------------------------------------------ call scanning
    def calls_to(self, func_addr, target, limit=0x800):
        """Offsets of the ARM/Thumb `bl`/`blx` instructions inside one function that reach target."""
        hits = []
        start = self.off_of(func_addr)
        heard = 0
        o = start
        while heard < limit:
            if self.is64:
                w = struct.unpack_from('<I', self.d, o)[0]
                if (w & 0xFC000000) == 0x94000000:      # bl
                    off = w & 0x03FFFFFF
                    if off & 0x02000000:
                        off -= 0x04000000
                    if (self.vaddr_of(o) + 4 + off * 4) == target:
                        hits.append(o)
            else:
                w = struct.unpack_from('<I', self.d, o)[0]
                if (w & 0xFF000000) == 0xEB000000:      # ARM bl
                    off = w & 0x00FFFFFF
                    if off & 0x00800000:
                        off -= 0x01000000
                    if (self.vaddr_of(o) + 8 + off * 4) == target:
                        hits.append(o)
                else:
                    hw1, hw2 = struct.unpack_from('<HH', self.d, o)
                    if 0xF000 <= hw1 <= 0xF7FF and (hw2 & 0xD000) in (0xD000, 0xC000):
                        s = (hw1 >> 10) & 1
                        j1 = (hw2 >> 13) & 1
                        j2 = (hw2 >> 11) & 1
                        i1 = (~(j1 ^ s)) & 1
                        i2 = (~(j2 ^ s)) & 1
                        imm = (s << 24) | (i1 << 23) | (i2 << 22) | ((hw1 & 0x3FF) << 12) | ((hw2 & 0x7FF) << 1)
                        if s:
                            imm -= 1 << 25
                        pc = (self.vaddr_of(o) + 4) & ~3
                        if ((pc + imm) & 0xFFFFFFFF) == target:
                            hits.append(o)
            o += 4
            heard += 4
        return hits

    # ------------------------------------------------------------------ symbol lookup
    def symbol_value(self, dyn, name):
        if DT_SYMTAB not in dyn:
            return None
        symtab = self.off_of(dyn[DT_SYMTAB])
        strtab = self.off_of(dyn[DT_STRTAB])
        str_end = strtab + 0x4000
        ent = 24 if self.is64 else 16
        o = symtab
        guard = 0
        while o + ent <= strtab and guard < 20000:
            guard += 1
            st_name = struct.unpack_from('<I', self.d, o)[0]
            if 0 < st_name < 0x2000 and strtab + st_name < str_end:
                zero = self.d.find(b'\0', strtab + st_name, str_end)
                if zero > 0:
                    text = self.d[strtab + st_name:zero].decode('ascii', 'replace')
                    if text == name:
                        value = struct.unpack_from('<Q' if self.is64 else '<I', self.d, o + (8 if self.is64 else 4))[0]
                        if value:
                            return value
            o += ent
        return None

    def text_bounds(self):
        lo, hi = None, None
        for s in self.sections:
            if s['type'] == PT_LOAD and s['size'] > 0x1000:
                if lo is None or s['vaddr'] < lo:
                    lo = s['vaddr']
                if hi is None or s['vaddr'] + s['size'] > hi:
                    hi = s['vaddr'] + s['size']
        return lo, hi
