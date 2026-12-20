"""Binary Android string-pool rewriting (AXML + resources.arsc). GPL-3.0."""
import struct

def _read_len(data, p, utf8):
    if utf8:
        b = data[p]
        return (((b & 0x7F) << 8) | data[p + 1], 2) if (b & 0x80) else (b, 1)
    w = struct.unpack_from('<H', data, p)[0]
    return (((w & 0x7FFF) << 16) | struct.unpack_from('<H', data, p + 2)[0], 4) if (w & 0x8000) else (w, 2)

def _write_len(out, value, utf8):
    if utf8: out += bytes([(value >> 8) | 0x80, value & 0xFF]) if value > 0x7F else bytes([value])
    elif value > 0x7FFF: out += struct.pack('<HH', (value >> 16) | 0x8000, value & 0xFFFF)
    else: out += struct.pack('<H', value)

class StringPool:
    """Parsed ResStringPool chunk starting at `off` in `data`."""
    def __init__(self, data, off):
        self._orig, self.off = data, off
        type_, self.header_size, self.size = struct.unpack_from('<HHI', data, off)
        if type_ != 0x0001: raise ValueError('not a string pool at %d (type=%04x)' % (off, type_))
        self.string_count, self.style_count, self.flags, self.strings_start, self.styles_start = struct.unpack_from('<IIIII', data, off + 8)
        self.is_utf8 = bool(self.flags & 0x100)
        offsets = struct.unpack_from('<%dI' % self.string_count, data, off + self.header_size)
        sty_off = off + self.header_size + 4 * self.string_count
        self.style_offsets = bytes(data[sty_off:sty_off + 4 * self.style_count])
        base, self.strings = off + self.strings_start, []
        for o in offsets:
            p = base + o
            if self.is_utf8:
                _, n1 = _read_len(data, p, True); blen, n2 = _read_len(data, p + n1, True)
                self.strings.append(data[p + n1 + n2:p + n1 + n2 + blen].decode('utf-8'))
            else:
                clen, n = _read_len(data, p, False); self.strings.append(data[p + n:p + n + clen * 2].decode('utf-16-le'))

    def rebuild(self, replacements):
        """Return new chunk bytes with replacements {index: new_value} applied."""
        data, offsets = bytearray(), []
        for i, s in enumerate(self.strings):
            value = replacements.get(i, s)
            u16_units = len(value.encode('utf-16-le')) // 2
            offsets.append(len(data))
            if self.is_utf8:
                raw = value.encode('utf-8')
                _write_len(data, u16_units, True); _write_len(data, len(raw), True); data += raw + b'\x00'
            else:
                _write_len(data, u16_units, False); data += value.encode('utf-16-le') + b'\x00\x00'
        if len(data) % 4: data += b'\x00' * (4 - len(data) % 4)
        styles = bytes(self._orig[self.off + self.styles_start:self.off + self.size]) if (self.style_count and self.styles_start) else b''
        strings_start = 28 + 4 * (self.string_count + self.style_count)
        styles_start = strings_start + len(data) if styles else 0
        return (struct.pack('<HHI', 0x0001, 28, strings_start + len(data) + len(styles))
                + struct.pack('<IIIII', self.string_count, self.style_count, self.flags, strings_start, styles_start)
                + struct.pack('<%dI' % self.string_count, *offsets) + self.style_offsets + data + styles)

    def parse_offsets(self, data):
        self._orig = data; return self

def rewrite_axml(data, rules):
    """Apply exact-value rules to an AXML file. Returns (new_bytes, applied_map)."""
    pool = StringPool(data, 8).parse_offsets(data)
    replacements = {i: rules[s] for i, s in enumerate(pool.strings) if s in rules}
    applied = {pool.strings[i]: v for i, v in replacements.items()}
    if not replacements: return data, applied
    new_pool, tail = pool.rebuild(replacements), data[8 + pool.size:]
    return struct.pack('<HHI', 0x0003, 8, 8 + len(new_pool) + len(tail)) + new_pool + tail, applied

def rewrite_arsc(data, old_package, new_package):
    """Rewrite ResTable_package name field(s) in resources.arsc. Returns (new_bytes, count)."""
    out, changed, (_, hsize, _) = bytearray(data), 0, struct.unpack_from('<HHI', data, 0)
    pos = hsize + StringPool(data, hsize).size
    while pos < len(data):
        if pos + 8 > len(data): raise ValueError('truncated arsc chunk header at %d' % pos)
        t, _hs, sz = struct.unpack_from('<HHI', data, pos)
        if sz < 8 or pos + sz > len(data): raise ValueError('invalid arsc chunk size %d at %d' % (sz, pos))
        if t == 0x0200:
            if sz < 268: raise ValueError('truncated ResTable_package chunk at %d' % pos)
            if data[pos + 12:pos + 268].decode('utf-16-le').rstrip('\x00') == old_package:
                if len(new_package) > 127: raise ValueError('new package name exceeds arsc name slot')
                out[pos + 12:pos + 268] = new_package.encode('utf-16-le').ljust(256, b'\x00'); changed += 1
        pos += sz
    return bytes(out), changed
