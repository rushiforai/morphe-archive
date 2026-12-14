#!/usr/bin/env python3
"""Verify the exact RC artifact; never substitute a source rebuild."""
from pathlib import Path
from zipfile import ZipFile
from hashlib import sha256
from argparse import ArgumentParser
p=ArgumentParser(description=__doc__)
p.add_argument('mpp',type=Path)
p.add_argument('--patched-apk',type=Path,action='append',default=[])
a=p.parse_args()
pins={
 'mpp':'d655b5e31f9966269190bfa7cd23d74d6958bc5850d7b1668eed5cec0ec23c60',
 'apk':'3d42c9c8da5c3374a9477fb52062aa4aa12ac92f751f774178174c23fcfcc59a',
}
for f,k in [(a.mpp,'mpp')]+[(x,'apk') for x in a.patched_apk]:
    actual=sha256(f.read_bytes()).hexdigest()
    if actual!=pins[k]:raise SystemExit(f'Wrong {k}: {actual}')
    with ZipFile(f) as z:
        if z.testzip() is not None:raise SystemExit('Invalid ZIP')
        if k=='mpp' and b'\r\nVersion: 2.5.0-rc.1\r\n' not in z.read('META-INF/MANIFEST.MF'):
            raise SystemExit('Wrong candidate version')
    print(f'PASS {k} {actual}')
