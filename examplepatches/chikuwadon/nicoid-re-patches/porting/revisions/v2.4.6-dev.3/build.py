"""Rebuild both runtime inputs from the verified stable bundle."""
from copy import copy
from hashlib import sha256
from io import BytesIO
from pathlib import Path
from subprocess import run
import sys
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent/'v2.4.6-dev.2'))
import build_login
from build_candidate import build
import frames, livedraw, split, platform246

SDK = 'nicoid/cast-sdk.zip'
TARGET = 'sdk-3.dex'
DIV = 'e/e/a/LandscapeDivider.smali'


def sdk(old, root, java):
    output = BytesIO()
    with ZipFile(BytesIO(old.read(SDK))) as source, ZipFile(output,'w') as dest:
        for item in source.infolist():
            data = source.read(item)
            if item.filename == TARGET:
                dex = root / TARGET
                dex.write_bytes(data)
                def decode(directory):
                    run(java+['org.jf.baksmali.Main','d','-a','28','-j','3','-o',str(directory),str(dex)],check=True)
                    return {p.relative_to(directory).as_posix():sha256(p.read_bytes()).digest()
                            for p in directory.rglob('*.smali')}
                src = root / (TARGET+'.src')
                before = decode(src)
                split.apply(root)
                dex.unlink()
                run(java+['org.jf.smali.Main','a','-a','28','-j','1','-o',str(dex),str(src)], check=True)
                after = decode(root/'sdk-check')
                if before.keys()!=after.keys() or {k for k in before if before[k]!=after[k]}!={DIV}:
                    raise ValueError('Unexpected SDK round trip')
                data = dex.read_bytes()
            dest.writestr(copy(item),data,compresslevel=9)
    with ZipFile(BytesIO(output.getvalue())) as new, ZipFile(BytesIO(old.read(SDK))) as base:
        if new.testzip() or new.namelist()!=base.namelist() or [n for n in new.namelist() if new.read(n)!=base.read(n)]!=[TARGET]:
            raise ValueError('SDK member drift')
    return {SDK:output.getvalue()}


if __name__=='__main__':
    import live, jumbo
    build(*map(Path,sys.argv[1:]),version='2.4.6-dev.3',
          extra=(build_login,frames,livedraw,platform246,live,jumbo), bundle_step=sdk)
