"""Remove one AD_ID declaration from the verified Beta 1910506306 feature.

The feature alone is not a Morphe application target. This helper produces an
unsigned intermediate. Align and sign the complete test set with one test key.
No resource IDs, code, other manifest declarations or resources are rewritten.
"""
import argparse
import hashlib
import struct
import zipfile
from pathlib import Path

SOURCE = '2e0e5be8298a2ad0a012b85a5dee553669b6b09e6126bfdbb1ca9d2b70c21978'
TARGET = 'com.google.android.gms.permission.AD_ID'
NS = 'http://schemas.android.com/apk/res/android'


def declarations(data):
    # This fixed input uses a UTF-16 string pool and simple name-only permissions.
    pos = 8
    pool = []
    while pos < len(data):
        kind, header, size = struct.unpack_from('<HHI', data, pos)
        if size < 8 or pos + size > len(data):
            raise ValueError('Invalid XML chunk')
        if kind == 1:
            count, _, flags, start = struct.unpack_from('<4I', data, pos + 8)
            if flags & 256:
                raise ValueError('Expected UTF-16 pool')
            for index in range(count):
                off, = struct.unpack_from('<I', data, pos + header + 4 * index)
                p = pos + start + off
                length, = struct.unpack_from('<H', data, p)
                pool.append(data[p+2:p+2+2*length].decode('utf-16le'))
        elif kind == 0x102:
            _, tag, attr, stride, count = struct.unpack_from('<IIHHH', data, pos + header)
            if pool[tag] == 'uses-permission':
                ns, name, _, _, _, typ, value = struct.unpack_from('<IIIHBBI', data, pos+header+attr)
                end = pos + size
                end_kind, _, length = struct.unpack_from('<HHI', data, end)
                end_tag, = struct.unpack_from('<I', data, end+20)
                if (count, stride, pool[ns], pool[name], typ, end_kind, end_tag) != (
                        1, 20, NS, 'name', 3, 0x103, tag):
                    raise ValueError('Unexpected permission structure')
                yield pool[value], pos, end + length
        pos += size


def patch(source, output):
    if hashlib.sha256(source.read_bytes()).hexdigest() != SOURCE:
        raise ValueError('Expected original signed 1910506306 split_pangle_ads.apk')
    with zipfile.ZipFile(source) as z:
        original = z.read('AndroidManifest.xml')
        before = list(declarations(original))
        [(start, stop)] = [(a, b) for name, a, b in before if name == TARGET]
        updated = bytearray(original[:start] + original[stop:])
        struct.pack_into('<I', updated, 4, len(updated))
        expected = [n for n, _, _ in before if n != TARGET]
        if [n for n, _, _ in declarations(updated)] != expected:
            raise ValueError('Unexpected permission delta')
        with zipfile.ZipFile(output, 'x') as out:
            for item in z.infolist():
                out.writestr(item.filename, updated if item.filename == 'AndroidManifest.xml'
                             else z.read(item), compress_type=item.compress_type)
        with zipfile.ZipFile(output) as after:
            if z.namelist() != after.namelist() or any(
                    after.read(n) != (updated if n == 'AndroidManifest.xml' else z.read(n))
                    for n in z.namelist()):
                raise ValueError('Unexpected archive difference')
        print('Pangle AD_ID removed. Retained permissions:', expected)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('stock', type=Path)
    parser.add_argument('output', type=Path)
    args = parser.parse_args()
    patch(args.stock, args.output)
