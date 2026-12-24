"""Builds small TrueType fonts for the tests: every character given is the same box, as wide as asked for."""
import struct


def cmap(codes, form):
    """A character map of format 0, 4, 6 or 12 that maps every code to glyph 1."""
    if form == 0:
        return struct.pack('>HHH', 0, 262, 0) + bytes(1 if code in codes else 0 for code in range(256))
    if form == 4:
        ends = sorted(codes) + [0xffff]
        size = 2 * len(ends)
        deltas = [(1 - code) & 0xffff for code in ends[:-1]] + [1]
        power = 1 << (len(ends).bit_length() - 1)
        body = struct.pack('>HHHH', size, 2 * power, power.bit_length() - 1, size - 2 * power) + b''.join(struct.pack('>H', code) for code in ends) + b'\0\0'
        body += b''.join(struct.pack('>H', code) for code in ends) + b''.join(struct.pack('>H', d) for d in deltas)
        body += bytes(size)
        return struct.pack('>HHH', 4, 6 + len(body), 0) + body
    if form == 6:
        first, last = min(codes), max(codes)
        glyphs = b''.join(struct.pack('>H', 1 if code in codes else 0) for code in range(first, last + 1))
        return struct.pack('>HHHHH', 6, 10 + len(glyphs), 0, first, last - first + 1) + glyphs
    groups = b''.join(struct.pack('>III', code, code, 1) for code in sorted(codes))
    return struct.pack('>HHIII', 12, 0, 16 + len(groups), 0, len(codes)) + groups


def font(text, advance=3000, form=4, padding=0, weights=None):
    """A font (1000 units to the em) whose only characters are those of text. padding adds bytes nothing reads;
    weights, a lowest and a highest one, makes it a variable font that has a width axis too."""
    codes = {ord(char) for char in text}
    platform = (3, 10) if form == 12 else (3, 1) if form == 4 else (1, 0)
    box = struct.pack('>hhhhhHH', 1, 0, 0, 800, 700, 3, 0) + bytes([1] * 4)
    box += struct.pack('>hhhh', 0, 800, 0, -800) + struct.pack('>hhhh', 0, 0, 700, 0)
    box += bytes(-len(box) % 4)
    name = 'Tiny'.encode('utf-16-be')
    names = b''.join(struct.pack('>HHHHHH', 3, 1, 0x409, i, len(name), 0) for i in (1, 2, 4, 6))
    tables = {
        b'OS/2': struct.pack('>HhHHH', 4, advance, 400, 5, 0) + struct.pack('>10h', *[100] * 10) + struct.pack('>h', 0)
        + bytes(10) + bytes(16) + b'LURK' + struct.pack('>HHH', 0x40, min(min(codes), 0xffff), min(max(codes), 0xffff))
        + struct.pack('>hhhHH', 800, -200, 0, 800, 200) + bytes(8) + struct.pack('>hhHHH', 500, 700, 0, 32, 1),
        b'cmap': struct.pack('>HHHHI', 0, 1, *platform, 12) + cmap(codes, form),
        b'glyf': box,
        b'head': struct.pack('>IIIIHHqqhhhhHHhhh', 0x10000, 0x10000, 0, 0x5f0f3cf5, 3, 1000, 0, 0, 0, 0, 800, 700, 0, 8,
                             2, 1, 0),
        b'hhea': struct.pack('>IhhhHhhhhhh', 0x10000, 800, -200, 0, advance, 0, 0, 800, 1, 0, 0) + bytes(8)
        + struct.pack('>hH', 0, 2),
        b'hmtx': struct.pack('>HhHh', 500, 0, advance, 0),
        b'loca': struct.pack('>III', 0, 0, len(box)),
        b'maxp': struct.pack('>IHHHHHHHHHHHHHH', 0x10000, 2, 4, 1, 0, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0),
        b'name': struct.pack('>HHH', 0, 4, 6 + len(names)) + names + name,
        b'post': struct.pack('>IIhhIIIII', 0x30000, 0, 0, 0, 0, 0, 0, 0, 0),
    }
    if padding:
        tables[b'zzzz'] = bytes(padding)
    if weights:
        axes = [(b'wdth', 75, 100, 125), (b'wght', weights[0], 400, weights[1])]
        tables[b'fvar'] = struct.pack('>HHHHHHHH', 1, 0, 16, 2, len(axes), 20, 0, 12) + b''.join(
            tag + struct.pack('>iiiHH', *(value << 16 for value in values), 0, 1) for tag, *values in axes)
    count = len(tables)
    power = 1 << (count.bit_length() - 1)
    head = struct.pack('>IHHHH', 0x10000, count, 16 * power, power.bit_length() - 1, 16 * (count - power))
    at, records, body = 12 + 16 * count, b'', b''
    for tag, data in sorted(tables.items()):
        padded = data + bytes(-len(data) % 4)
        total = sum(struct.unpack('>%dI' % (len(padded) // 4), padded)) & 0xffffffff
        records += tag + struct.pack('>III', total, at + len(body), len(data))
        body += padded
    return head + records + body
