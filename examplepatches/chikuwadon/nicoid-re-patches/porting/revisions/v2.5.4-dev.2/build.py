#!/usr/bin/env python3
"""Reconstruct the exact reviewed v2.5.4-dev.2 MPP from v2.5.4-dev.1 and the incremental source delta."""
from argparse import ArgumentParser
from copy import copy
from hashlib import sha256
from io import BytesIO
from pathlib import Path
from subprocess import run
from tempfile import TemporaryDirectory
from zipfile import ZipFile
import difflib
import re
import shutil

OLD, NEW = '2.5.4-dev.1','2.5.4-dev.2'
BASE = 'c3db89f575924a82ae8f1ee1417436b11e810c1de27fa237e2eca8811675e0af'
TARGET = '9da99b86dc2e53cf705b64ffe645eb703f46d3c1b3164b30d0b11609932cd488'
HERE = Path(__file__).resolve().parent
HELPERS, DELTA, SDK, MANIFEST = ('nicoid/helpers.mpe','nicoid/method-delta.dex',
                               'nicoid/cast-sdk.zip','META-INF/MANIFEST.MF')
SDK_DEX = 'sdk-3.dex'
LAYERS = ('helpers','delta','sdk3')
PREFIXES = ('e/e/a/','com/sauzask/nicoid/','com/devbrackets/android/exomedia/')

def sha(data): return sha256(data).hexdigest()

def files(root):
    return {p.relative_to(root):p for p in sorted(root.rglob('*.smali'))}

def mode(file):
    # DEX widening changes only the width of the string-pool operand, not the
    # instruction semantics. Sequential labels neutralize resulting offsets.
    code=re.sub(rb'(?m)^(    const-string)/jumbo ', rb'\1 ', file.read_bytes())
    if file.name=='PlaylistSort219.smali':
        # ART fill-array-data payloads are four-byte-aligned. A widened string
        # opcode can add/remove this one bare pad after the terminal return.
        # Leave all declared labels, actual ops, and payload contents checked.
        code,count=re.subn(rb'(\n    return-void\n)\n    nop\n(\n    :array_[0-9a-f]+\n    \.array-data )', rb'\1\2', code)
        assert count <= 1
    if file.name=='SettingsDisplay216.smali':
        # Likewise ignore the single verified no-op preceding an aligned
        # sparse switch table after a terminal return. Labels/table stay audited.
        code,count=re.subn(rb'(\n    return-object p0\n)\n    nop\n(\n    :sswitch_data_0\n    \.sparse-switch)',rb'\1\2',code)
        assert count <= 1
    return code

def require(check,message):
    if not check: raise ValueError(message)

def zip_replace(source, changed):
    result=BytesIO()
    with ZipFile(result,'w') as z:
        for member in source.infolist():
            name=member.filename
            z.writestr(copy(member),changed.get(name,source.read(name)),compresslevel=6)
    data=result.getvalue()
    with ZipFile(BytesIO(data)) as z:
        require(z.testzip() is None and z.namelist()==source.namelist(),'ZIP inventory or CRC mismatch')
        actual={n for n in z.namelist() if z.read(n)!=source.read(n)}
        require(actual==set(changed), f'unexpected ZIP content changes: {actual ^ set(changed)}')
    return data

def main():
    p=ArgumentParser(description=__doc__)
    p.add_argument('baseline',type=Path)
    p.add_argument('out',type=Path)
    p.add_argument('--tools',required=True,type=Path)
    p.add_argument('--ready',type=Path,help='keep independently disassembled final DEXs (new directory)')
    a=p.parse_args()
    patches=HERE/'patches'
    require(not a.out.exists() and not a.out.is_symlink(),'output exists')
    require(sha(a.baseline.read_bytes())==BASE,'not the exact v2.5.4-dev.1 MPP')
    require(not a.ready or not a.ready.exists(),'ready directory exists')
    require(patches.is_dir(),'missing incremental source patches')
    by_layer={key:sorted((patches/key).rglob('*.patch')) for key in LAYERS}
    require(sorted(patches.rglob('*.patch'))==sorted(p for ps in by_layer.values() for p in ps),
            'source patch outside known layer')
    cp=str(a.tools.resolve()/'*')
    def java(tool,*args):
        run(['java','-Xmx2g','-cp',cp,'org.jf.'+tool+'.Main',*map(str,args)],check=True)
    with TemporaryDirectory(prefix='dev-2.5.4-dev.2-',dir=a.out.resolve().parent) as tmp, ZipFile(a.baseline) as base:
        work=Path(tmp)
        with ZipFile(BytesIO(base.read(SDK))) as nested:
            original={'helpers':base.read(HELPERS),'delta':base.read(DELTA),'sdk3':nested.read(SDK_DEX)}
            update={}
            paths={}
            for key,data in original.items():
                src=work/(key+'-source')
                raw=work/(key+'-source.dex')
                raw.write_bytes(data)
                require(data[:4]==b'dex\n',f'{key} invalid DEX')
                api={b'035':23,b'037':25,b'038':26,b'039':28}.get(data[4:7])
                require(api is not None,f'{key} unexpected API')
                java('baksmali','d',raw,'-j','1','--sequential-labels','-o',src)
                baseline={rel:mode(f) for rel,f in files(src).items()}
                tracked=set()
                for patch in by_layer[key]:
                    rel=patch.relative_to(patches/key).with_suffix('.smali')
                    require(not patch.is_symlink() and rel not in tracked,f'bad/duplicate {key}/{rel}')
                    require(str(rel).startswith(PREFIXES),f'out of audited app scope {key}/{rel}')
                    require(rel in baseline,f'new class would affect fixed inventory: {key}/{rel}')
                    run(['patch','--fuzz=0','--batch','--forward',str(src/rel),str(patch)],check=True)
                    tracked.add(rel)
                if key=='helpers':
                    for rel,n in (('e/e/a/PatchVersion237.smali',1),('e/e/a/ModernShorts.smali',2)):
                        rel=Path(rel); f=src/rel; text=f.read_bytes()
                        require(rel not in tracked and text.count(OLD.encode())==n,f'bad version anchors: {rel}')
                        f.write_bytes(text.replace(OLD.encode(),NEW.encode()))
                        tracked.add(rel)
                if not tracked:
                    paths[key]=(raw,src)
                    print(f'{key}: {len(baseline)} classes, reused exact v2.5.4-dev.1 bytes',flush=True)
                    continue
                dex=work/(key+'.dex')
                out=work/(key+'-normalized')
                java('smali','a','-a',api,'-j','1','-o',dex,src)
                payload=dex.read_bytes()
                require(payload[:8]==data[:8],f'DEX version changed: {key}')
                java('baksmali','d',dex,'-j','1','--sequential-labels','-o',out)
                after={rel:mode(f) for rel,f in files(out).items()}
                require(baseline.keys()==after.keys(),f'changed audited descriptor inventory: {key}')
                changed={rel for rel in baseline if baseline[rel]!=after[rel]}
                for rel in sorted(changed-tracked)[:2]:
                    print(''.join(list(difflib.unified_diff(baseline[rel].decode().splitlines(True),
                        after[rel].decode().splitlines(True),str(rel)+' v2.5.4-dev.1',str(rel)+' v2.5.4-dev.2'))[:40]),flush=True)
                require(changed==tracked,f'{key} changed-class mismatch: {changed ^ tracked}')
                print(f'{key}: {len(baseline)} classes retained; {len(changed)} reviewed edits',flush=True)
                for rel in sorted(changed): print(' ',rel,flush=True)
                update[key]=payload
                paths[key]=(dex,out)
            changes={name:update[key] for key,name in [('helpers',HELPERS),('delta',DELTA)] if key in update}
            if 'sdk3' in update:
                changes[SDK]=zip_replace(nested,{SDK_DEX:update['sdk3']})
            mf=base.read(MANIFEST)
            old=('Version: '+OLD+'\r\n').encode()
            require(mf.count(old)==1,'wrong manifest version')
            changes[MANIFEST]=mf.replace(old,('Version: '+NEW+'\r\n').encode(),1)
            result=zip_replace(base,changes)
        require(sha(result)==TARGET,'not the exact reviewed v2.5.4-dev.2 MPP')
        with a.out.open('xb') as f: f.write(result)
        if a.ready:
            a.ready.mkdir()
            for key,(dex,tree) in paths.items():
                shutil.move(dex,a.ready/(key+'.dex'))
                shutil.move(tree,a.ready/key)
    print(sha(result),len(result),a.out.name,flush=True)

if __name__=='__main__':
    main()
