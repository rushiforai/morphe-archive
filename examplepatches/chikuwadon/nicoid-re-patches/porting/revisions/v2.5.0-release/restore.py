"""Reconstitute and verify the exact approved release bytes. Does not publish."""
from argparse import ArgumentParser
from copy import copy
from hashlib import sha256
from pathlib import Path
from subprocess import run
from tempfile import TemporaryDirectory
from zipfile import ZipFile, ZIP_DEFLATED, ZIP_STORED

HERE=Path(__file__).resolve().parent
PINS=(
 '96f89107d39b5e6079e0d9f2770ce312acfb8499a1e4c076f96a0fe229a2360f',
 '2a888f3526f4acb866c269f0dd3dc3407aedded7119a5cfc8e8e7f2ef87afa34',
 '194132c2122f49a20ab6ab2220e8b3669e3ff20f1b30af5fd76a55a8a46996fa',
 'e544e2ed35798a01443e390738681bcf5e20ae15ccef50bd9881b3e4ac7e132d',
 'e5626378a0bc642f9579a0c3dde413ccb72f2d9918bda5f78f82125ecf2e97a8',
)
def pin(path,n):
    if sha256(path.read_bytes()).hexdigest()!=PINS[n]:
        raise SystemExit(f'SHA-256 mismatch in stage {n}: {path.name}')
def pack(src,dst,kind):
    with ZipFile(src) as a,ZipFile(dst,'x',compression=kind,compresslevel=9) as b:
        if len(a.namelist())!=len(set(a.namelist())) or a.testzip() is not None:
            raise SystemExit('Invalid source archive')
        for member in a.infolist():
            b.writestr(copy(member),a.read(member.filename),compress_type=kind,compresslevel=9)
def main():
    p=ArgumentParser(description=__doc__)
    p.add_argument('previous',type=Path)
    p.add_argument('out',type=Path)
    a=p.parse_args()
    if a.out.exists() or a.out.is_symlink():raise SystemExit('Refusing to overwrite staged MPP')
    pin(a.previous,0)
    with TemporaryDirectory() as temp:
        d=Path(temp)
        base=d/'baseline.mpp'; delta=d/'payload.zst'; unpacked=d/'stored.mpp'; packed=d/'release.mpp'
        pack(a.previous,base,ZIP_STORED)
        pin(base,1)
        parts=[HERE/f'payload.zst.part{i:02d}' for i in range(8)]
        if set(HERE.glob('payload.zst.part*'))!=set(parts):raise SystemExit('Wrong payload parts')
        delta.write_bytes(b''.join(x.read_bytes() for x in parts))
        pin(delta,2)
        run(['zstd','-q','-d',f'--patch-from={base}',str(delta),'-o',str(unpacked)],check=True)
        pin(unpacked,3)
        pack(unpacked,packed,ZIP_DEFLATED)
        pin(packed,4)
        with a.out.open('xb') as f:f.write(packed.read_bytes())
        print(f'PASS v2.5.0 approved MPP {PINS[4]}')
if __name__=='__main__':main()
