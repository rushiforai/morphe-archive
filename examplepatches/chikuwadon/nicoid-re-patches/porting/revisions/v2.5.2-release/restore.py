"""Rebuild the exact v2.5.2 MPP from the approved source overlay and v2.5.1."""
from argparse import ArgumentParser
import json
from copy import copy
from hashlib import sha256
from pathlib import Path
from subprocess import run
from tempfile import TemporaryDirectory
from zipfile import ZipFile

HERE = Path(__file__).resolve().parent
BASE = 'aafc310383421e8114fa2c5d94c21ca962558ec86f163ea863613d65076e7020'
TARGET = '8ed0e2a936d4af5c49b9ded6db9eb1c27f396f6fb65f51b4a94a84064b8fb611'
def pin(p, expected):
    if sha256(p.read_bytes()).hexdigest() != expected:
        raise SystemExit('Unexpected SHA-256: ' + p.name)

def seal_layout(payload, raw):
    # Keep the verified MPP byte-for-byte when replaying the disassembled overlay.
    # The round trip can normalize section references/format bookkeeping.
    # Refuse to use any correction on an unrecognized preimage.
    layout=json.loads((HERE/'dex-byte-layout.json').read_text())[payload]
    assert sha256(raw).hexdigest() == layout['before'], payload
    out=bytearray(raw)
    end=0
    for pos,previous,target in layout['runs']:
        a,b=bytes.fromhex(previous),bytes.fromhex(target)
        assert end<=pos and len(a)==len(b) and out[pos:pos+len(a)]==a
        out[pos:pos+len(a)]=b
        end=pos+len(a)
    assert sha256(out).hexdigest() == layout['after'], payload
    return bytes(out)

def main():
    p = ArgumentParser(description=__doc__)
    p.add_argument('previous', type=Path)
    p.add_argument('out', type=Path)
    p.add_argument('--tools', required=True, type=Path)
    a = p.parse_args()
    pin(a.previous, BASE)
    with TemporaryDirectory() as directory, ZipFile(a.previous) as src:
        w=Path(directory)
        cp=str(a.tools.absolute() / '*')
        updated={}
        for payload, edit in (('nicoid/helpers.mpe','helpers'), ('nicoid/method-delta.dex','delta')):
            dex=w/(edit+'.dex')
            dex.write_bytes(src.read(payload))
            stage=w/edit
            run(['java','-Xmx2g','-cp',cp,'org.jf.baksmali.Main','d',str(dex),'-j','1','-o',str(stage)],check=True)
            run(['patch','-p1','--fuzz=0','--batch','--forward','-i',str(HERE/(edit+'.patch'))],cwd=stage,check=True)
            rebuilt=w/(edit+'-new.dex')
            run(['java','-Xmx2g','-cp',cp,'org.jf.smali.Main','a','-a','28','-j','1','-o',str(rebuilt),str(stage)],check=True)
            updated[payload]=seal_layout(payload,rebuilt.read_bytes())
        mf=src.read('META-INF/MANIFEST.MF')
        assert mf.count(b'Version: 2.5.1\r\n') == 1
        updated['META-INF/MANIFEST.MF']=mf.replace(b'Version: 2.5.1\r\n', b'Version: 2.5.2\r\n')
        bundle=w/'release.mpp'
        with ZipFile(bundle,'w') as out:
            for member in src.infolist():
                out.writestr(copy(member),updated[member.filename] if member.filename in updated else src.read(member.filename),compresslevel=6)
        pin(bundle,TARGET)
        with a.out.open('xb') as out:
            out.write(bundle.read_bytes())
        print('PASS v2.5.2 exact approved MPP '+TARGET)
if __name__=='__main__':
    main()
