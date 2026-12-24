#!/usr/bin/env python3
"""Read v31 metadata method RIDs through ELF64 codegen tables (no target execution).

Handles ordinary RELA and Android APS2 packed RELA. No old-build addresses are
used to locate a module or method. CLI inputs are EXTRACTED original files.
"""
import argparse
import json
from pathlib import Path
import struct


def decode_aps2(blob):
    """Yield (r_offset, r_info, r_addend), matching bionic's packed iterator."""
    if blob[:4] != b'APS2':
        raise ValueError('Not an Android APS2 stream')
    position = 4

    def signed_leb():
        nonlocal position
        value = shift = 0
        while True:
            if position >= len(blob) or shift >= 70:
                raise ValueError('Truncated or oversized SLEB128')
            byte = blob[position]
            position += 1
            value |= (byte & 127) << shift
            shift += 7
            if not byte & 128:
                return value - (1 << shift) if byte & 64 else value

    count, address = signed_leb(), signed_leb()
    if count < 0:
        raise ValueError('Negative relocation count')
    done = addend = 0
    while done < count:
        size, flags = signed_leb(), signed_leb()
        if not 0 < size <= count - done or flags & ~15:
            raise ValueError('Invalid packed relocation group')
        delta = signed_leb() if flags & 2 else None
        info = signed_leb() if flags & 1 else None
        if flags & 8 and flags & 4:
            addend += signed_leb()  # Once per GROUP, not per relocation.
        elif not flags & 8:
            addend = 0
        for _ in range(size):
            address += delta if delta is not None else signed_leb()
            current_info = info if info is not None else signed_leb()
            if flags & 8 and not flags & 4:
                addend += signed_leb()
            yield address, current_info, addend
        done += size
    if position != len(blob):
        raise ValueError('Trailing packed relocation data')


class Elf64:
    def __init__(self, data):
        self.data = data
        if data[:6] != b'\x7fELF\x02\x01' or struct.unpack_from('<H', data, 18)[0] != 183:
            raise ValueError('Expected little-endian ELF64 AArch64')
        phoff = struct.unpack_from('<Q', data, 32)[0]
        pe, pn = struct.unpack_from('<HH', data, 54)
        self.segments = [struct.unpack_from('<IIQQQQQQ', data, phoff + i * pe)
                         for i in range(pn)]
        shoff = struct.unpack_from('<Q', data, 40)[0]
        se, sn = struct.unpack_from('<HH', data, 58)
        self.sections = [struct.unpack_from('<IIQQQQIIQQ', data, shoff + i * se)
                         for i in range(sn)]
        self.relocations = {}
        self.relocation_count = 0
        for section in self.sections:
            if section[1] == 4:
                if section[9] != 24:
                    raise ValueError('Unexpected RELA entry size')
                entries = (struct.unpack_from('<QQq', data, offset)
                           for offset in range(section[4], section[4] + section[5], 24))
            elif section[1] == 0x60000002:
                entries = decode_aps2(data[section[4]:section[4] + section[5]])
            else:
                continue
            for address, info, addend in entries:
                self.relocation_count += 1
                if info & 0xffffffff == 1027:
                    self.relocations[address] = addend

    def offset(self, address):
        for typ, _, off, va, _, size, _, _ in self.segments:
            if typ == 1 and va <= address < va + size:
                return off + address - va
        raise ValueError(f'No file-backed segment for VA {address:#x}')

    def address(self, offset):
        for typ, _, off, va, _, size, _, _ in self.segments:
            if typ == 1 and off <= offset < off + size:
                return va + offset - off
        raise ValueError(f'No segment for file offset {offset:#x}')

    def pointer(self, address):
        if address in self.relocations:
            return self.relocations[address]
        return struct.unpack_from('<Q', self.data, self.offset(address))[0]


def map_methods(metadata, library, image_name='Assembly-CSharp.dll'):
    """Resolve one metadata image; returns module identity and all its method RIDs."""
    if struct.unpack_from('<II', metadata) != (0xfab11baf, 31):
        raise ValueError('Only audited IL2CPP metadata v31 is supported')
    names = ('stringLiteral stringLiteralData string events properties methods '
             'parameterDefaultValues fieldDefaultValues fieldAndParameterDefaultValueData '
             'fieldMarshaledSizes parameters fields genericParameters genericParameterConstraints '
             'genericContainers nestedTypes interfaces vtableMethods interfaceOffsets '
             'typeDefinitions images assemblies').split()
    header = {name: struct.unpack_from('<II', metadata, 8 + i * 8) for i, name in enumerate(names)}

    def records(name, fmt, size):
        off, length = header[name]
        if length % size or off + length > len(metadata):
            raise ValueError('Invalid metadata section ' + name)
        return [struct.unpack_from(fmt, metadata, o) for o in range(off, off + length, size)]

    def string(index):
        off, length = header['string']
        if not 0 <= index < length:
            raise ValueError('Invalid metadata string index')
        start = off + index
        return metadata[start:metadata.index(b'\0', start, off + length)].decode()

    types = records('typeDefinitions', '<16i8H2I', 88)
    methods = records('methods', '<7i4H', 36)
    images = records('images', '<10i', 40)
    image, = [i for i in images if string(i[0]) == image_name]
    nested = [r[0] for r in records('nestedTypes', '<i', 4)]
    parents = {child: i for i, t in enumerate(types) if t[12] >= 0
               for child in nested[t[12]:t[12] + t[20]]}

    def type_name(index):
        t = types[index]
        if index in parents:
            return type_name(parents[index]) + '/' + string(t[0])
        namespace = string(t[1])
        return (namespace + '.' if namespace else '') + string(t[0])

    selected = [m for m in methods if image[2] <= m[1] < image[2] + image[3]]
    count = max(m[6] & 0xffffff for m in selected)
    elf = Elf64(library)
    name_addresses = set()
    start = 0
    needle = image_name.encode() + b'\0'
    while True:
        start = library.find(needle, start)
        if start < 0:
            break
        name_addresses.add(elf.address(start))
        start += 1
    modules = []
    for loc, addend in elf.relocations.items():
        if addend not in name_addresses:
            continue
        actual = struct.unpack_from('<Q', library, elf.offset(loc) + 8)[0]
        if actual == count:
            table = elf.pointer(loc + 16)
            elf.offset(table + (count - 1) * 8)  # Reject unbacked/false module matches.
            modules.append((loc, table))
    if len(modules) != 1:
        raise ValueError(f'Expected exactly one {image_name} codegen module, got {modules}')
    module, table = modules[0]
    rows = []
    for method in selected:
        token = method[6] & 0xffffffff
        address = elf.pointer(table + ((token & 0xffffff) - 1) * 8)
        rows.append(dict(type=type_name(method[1]), method=string(method[0]),
                         token=f'0x{token:08x}', va=address,
                         offset=elf.offset(address) if address else None))
    return dict(image=image_name, module=module, method_count=count, method_pointers=table,
                relative_relocations=len(elf.relocations), relocations=elf.relocation_count,
                methods=rows)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--metadata', required=True)
    parser.add_argument('--library', required=True)
    parser.add_argument('--image', default='Assembly-CSharp.dll')
    parser.add_argument('--output', required=True)
    args = parser.parse_args()
    result = map_methods(Path(args.metadata).read_bytes(), Path(args.library).read_bytes(), args.image)
    Path(args.output).write_text(json.dumps(result, indent=2) + '\n')
    print(json.dumps({key: value for key, value in result.items() if key != 'methods'}))
    print('MAPPED', len(result['methods']), 'method tokens')


if __name__ == '__main__':
    main()
