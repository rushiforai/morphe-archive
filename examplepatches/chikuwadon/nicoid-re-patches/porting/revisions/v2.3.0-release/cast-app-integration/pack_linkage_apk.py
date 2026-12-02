"""Build a local unsigned APK for Cast linkage and resource validation."""
from argparse import ArgumentParser
from pathlib import Path
import re
from struct import pack, pack_into, unpack_from
from zipfile import ZIP_DEFLATED, ZipFile

DEX = re.compile(r'^classes(?:[2-9]|[1-9]\d+)?\.dex$')
SIGNATURE = re.compile(r'^META-INF/(?:MANIFEST\.MF|[^/]+\.(?:SF|RSA|DSA|EC))$', re.I)
LAYOUT = 'res/layout/cast_expanded_controller_activity.xml'
PROPERTY = re.compile(r'^(?:play-services-|transport-|firebase-encoders)[^/]*\.properties$')


def read_length(data, offset):
    first = data[offset]
    if first & 0x80:
        return ((first & 0x7f) << 8) | data[offset + 1], offset + 2
    return first, offset + 1


def length(num):
    if num >= 0x8000:
        raise ValueError('AXML string length exceeds the short form')
    return bytes((0x80 | num >> 8, num & 0xff)) if num >= 0x80 else bytes((num,))


def relocate_toolbar(raw):
    old = b'androidx.appcompat.widget.Toolbar'
    new = b'app.nicoid.castvendor.' + old
    xml, top, total, tag, header, pool_size = unpack_from('<HHIHHI', raw)
    count, styles, flags, start, style_start = unpack_from('<IIIII', raw, 16)
    if (xml, top, total, tag, header, styles, flags, style_start) != (3, 8, len(raw), 1, 28, 0, 0x100, 0):
        raise ValueError('Unexpected Cast expanded-controller AXML encoding')
    if start != header + 4 * count:
        raise ValueError('Malformed AXML string offsets')
    data = bytearray()
    offsets = []
    changes = 0
    for relative in unpack_from(f'<{count}I', raw, top + header):
        cursor = top + start + relative
        units, cursor = read_length(raw, cursor)
        byte_count, cursor = read_length(raw, cursor)
        string = raw[cursor:cursor + byte_count]
        if raw[cursor + byte_count] != 0 or cursor + byte_count >= top + pool_size:
            raise ValueError('Invalid AXML string bound')
        if string == old:
            string = new
            units = len(new)
            changes += 1
        offsets.append(len(data))
        data.extend(length(units) + length(len(string)) + string + b'\x00')
    if changes != 1:
        raise ValueError(f'Expected one framework toolbar class, found {changes}')
    data.extend(bytes(-len(data) % 4))
    pool = bytearray(raw[top:top + header])
    pack_into('<I', pool, 4, start + len(data))
    result = bytearray(raw[:top]) + pool + pack(f'<{count}I', *offsets) + data + raw[top + pool_size:]
    pack_into('<I', result, 4, len(result))
    return result


def pack_apk(base, donor, dex_dir, manifest, output):
    dex_files = {path.name: path for path in dex_dir.glob('*.dex')}
    expected = {'classes.dex', *(f'classes{i}.dex' for i in range(2, len(dex_files) + 1))}
    if dex_files.keys() != expected:
        raise ValueError('DEX files must be contiguous, beginning at classes.dex')
    with ZipFile(base) as original, ZipFile(donor) as sdk:
        properties = {name: sdk.read(name) for name in sdk.namelist() if PROPERTY.fullmatch(name)}
        if not all(f'play-services-{name}.properties' in properties
                   for name in ('base', 'basement', 'cast', 'cast-framework', 'flags', 'tasks')):
            raise ValueError('Missing SDK version provenance properties')
        with ZipFile(output, 'x') as target:
            for item in original.infolist():
                name = item.filename
                if DEX.fullmatch(name) or SIGNATURE.fullmatch(name) or PROPERTY.fullmatch(name):
                    continue
                contents = original.read(item)
                if name == 'AndroidManifest.xml':
                    contents = manifest.read_bytes()
                elif name == LAYOUT:
                    contents = relocate_toolbar(contents)
                target.writestr(item, contents)
            for name, content in sorted(properties.items()):
                target.writestr(name, content, ZIP_DEFLATED)
            for name, path in sorted(dex_files.items()):
                target.write(path, name, ZIP_DEFLATED)


if __name__ == '__main__':
    parser = ArgumentParser(description=__doc__)
    for option in ('base', 'donor', 'dex_dir', 'manifest', 'output'):
        parser.add_argument(option, type=Path)
    args = parser.parse_args()
    pack_apk(args.base, args.donor, args.dex_dir, args.manifest, args.output)
