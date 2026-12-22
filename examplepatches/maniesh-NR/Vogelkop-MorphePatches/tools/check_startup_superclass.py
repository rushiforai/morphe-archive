#!/usr/bin/env python3
"""Validate the bundled Application superclass and, optionally, one patched APK."""
import struct
import sys
import zipfile
from pathlib import Path

HOOK = 'Lapp/template/extension/extension/SignatureHookApp;'
APP = 'Lcom/opera/android/OperaApplication;'


def classes(data):
    if not data.startswith(b'dex\n'):
        raise ValueError('expected DEX')
    word = lambda offset: struct.unpack_from('<I', data, offset)[0]
    def descriptor(index):
        if index == 0xffffffff:
            return None
        pos = word(word(60) + 4 * word(word(68) + 4 * index))
        while data[pos] & 128:
            pos += 1
        return data[pos + 1:data.index(b'\0', pos + 1)].decode('ascii', 'replace')
    for base in range(word(100), word(100) + word(96) * 32, 32):
        name = descriptor(word(base))
        if name in (HOOK, APP):
            yield name, word(base + 4), descriptor(word(base + 8))


def verify(entries, apk=False):
    hooks = [(flags, parent) for name, flags, parent in entries if name == HOOK]
    if len(hooks) != 1:
        raise ValueError('expected exactly one SignatureHookApp')
    flags, parent = hooks[0]
    if not flags & 1 or flags & (0x10 | 0x200) or parent != 'Landroid/app/Application;':
        raise ValueError(f'SignatureHookApp must be a public, non-final Application subclass, got {flags:#x} {parent}')
    if apk and [parent for name, _, parent in entries if name == APP] != [HOOK]:
        raise ValueError('OperaApplication does not extend SignatureHookApp')


if __name__ == '__main__':
    root = Path(__file__).resolve().parents[1]
    if len(sys.argv) == 1:
        data = (root / 'extensions/extension.mpe').read_bytes()
        if data != (root / 'patches/src/main/resources/extensions/extension.mpe').read_bytes():
            raise ValueError('extension copies differ')
        verify(list(classes(data)))
    else:
        for path in sys.argv[1:]:
            if zipfile.is_zipfile(path):
                with zipfile.ZipFile(path) as z:
                    verify([entry for n in z.namelist() if n.startswith('classes') and n.endswith('.dex')
                            for entry in classes(z.read(n))], True)
            else:
                verify(list(classes(Path(path).read_bytes())))
    print('PASS Application inheritance')
