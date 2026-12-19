#!/usr/bin/env python3
"""Check packaged extension modules before handing a BuildReady ZIP to APK Builder."""
import re
import sys
import zipfile
import xml.etree.ElementTree as ET
from pathlib import PurePosixPath


def verify(path):
    with zipfile.ZipFile(path) as z:
        names = z.namelist()
        if len(names) != len(set(names)) or z.testzip() is not None:
            raise ValueError('Duplicate entries or corrupt ZIP')
        modules = sorted({str(PurePosixPath(n).parent) for n in names
                          if re.fullmatch(r'extensions/[^/]+/build\.gradle\.kts', n)})
        if not modules:
            raise ValueError('No extension modules found')
        errors = []
        for module in modules:
            manifest = module + '/src/main/AndroidManifest.xml'
            if manifest not in names:
                errors.append('Missing ' + manifest)
                continue
            try:
                if ET.fromstring(z.read(manifest)).tag != 'manifest':
                    raise ValueError('Expected manifest root')
            except (ET.ParseError, ValueError) as exc:
                errors.append(f'{manifest}: {exc}')
                continue
            print('PASS', module)
        if errors:
            raise ValueError('\n'.join(errors))
        print(f'PASS {len(modules)} extension manifests; ZIP integrity OK')

if __name__ == '__main__':
    try:
        verify(sys.argv[1])
    except (ValueError, OSError, zipfile.BadZipFile) as exc:
        sys.exit(str(exc))
