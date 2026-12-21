#!/usr/bin/env python3
"""Build a formal 2.5.5 MPP from the exact official v2.5.4 and exact review overlays."""
from argparse import ArgumentParser
from copy import copy
from hashlib import sha256
from io import BytesIO
from pathlib import Path
from subprocess import run
from tempfile import TemporaryDirectory
from zipfile import ZipFile

HERE=Path(__file__).resolve().parent
EXPECTED={'helpers': ['e/e/a/CommentNg255$1.smali', 'e/e/a/CommentNg255$2.smali', 'e/e/a/CommentNg255$Batch.smali', 'e/e/a/CommentNg255$Rules.smali', 'e/e/a/CommentNg255.smali', 'e/e/a/CommentUi.smali', 'e/e/a/FilterUi110$Page.smali', 'e/e/a/ModernShorts.smali', 'e/e/a/NicoliveData$Chat.smali', 'e/e/a/NicoliveData.smali', 'e/e/a/NicoliveNg.smali', 'e/e/a/PatchVersion237.smali', 'e/e/a/PlayerButtonTabs221.smali', 'e/e/a/UiDialogs.smali'], 'delta': ['e/e/a/g0.smali']}
CAST_AUDIT={'app/nicoid/patches/LegacyOkHttpPrune262.class': '30cf4731729cac5c491d5c5dd54c85631bd77a3c101f11b0ea5e98650721f7b9', 'classes.dex': 'b6369ea0c4493ffbe214118f097418e584f201255e6f8058ff2ac4b4b05d31e6'}
TARGET='5fc3770191cb39c9bd80e9753b17a0ca8bae1b47423a4426b9cd2d3b4b782ee0'
import difflib
import re
import shutil

OLD, NEW = '2.5.4','2.5.5'
BASE = '63949dabf8815d9def5f92cc3efff9dc0d9ae86c9e31d4a97dff15b1308bfa52'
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
    if file.name=='LiveSettings.smali':
        # A widened string-pool opcode may insert one pad after the terminal
        # return of this unchanged method to align its fill-array-data payload.
        code,count=re.subn(rb'(\n    return-void\n)\n    nop\n(\n    :array_0\n    \.array-data 4)',rb'\1\2',code)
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
    p.set_defaults(overlay=[HERE/'overlay'])
    p.add_argument('--ready',type=Path,help='keep independently disassembled final DEXs (new directory)')
    a=p.parse_args()
    require(not a.out.exists() and not a.out.is_symlink(),'output exists')
    require(sha(a.baseline.read_bytes())==BASE,'not the exact official v2.5.4 MPP')
    require(not a.ready or not a.ready.exists(),'ready directory exists')
    for overlay in a.overlay:
        require(overlay.is_dir(),f'missing overlay: {overlay}')
        for p in sorted(overlay.rglob('*.smali')):
            require(not p.is_symlink() and p.relative_to(overlay).parts[0] in LAYERS,f'bad overlay path: {p}')
    cp=str(a.tools.resolve()/'*')
    def java(tool,*args):
        run(['java','-Xmx2g','-cp',cp,'org.jf.'+tool+'.Main',*map(str,args)],check=True)
    with TemporaryDirectory(prefix='dev55-',dir=a.out.resolve().parent) as tmp, ZipFile(a.baseline) as base:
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
                added=set()
                for overlay in a.overlay:
                    for rel,f in files(overlay/key).items():
                        require(rel not in tracked,f'duplicate {key}/{rel}')
                        require(str(rel).startswith(PREFIXES),f'out of audited app scope {key}/{rel}')
                        if rel not in baseline:
                            require(key=='helpers' and str(rel) in EXPECTED['helpers'] and rel.name.startswith('CommentNg255'),f'unexpected added class: {key}/{rel}')
                            added.add(rel)
                        shutil.copyfile(f,src/rel)
                        tracked.add(rel)
                require({str(p) for p in tracked}==set(EXPECTED.get(key,[])),f'unexpected owner in {key}: {tracked}')
                if key=='helpers':
                    for rel,n in (('e/e/a/PatchVersion237.smali',1),('e/e/a/ModernShorts.smali',2)):
                        f=src/rel
                        require(f.read_bytes().count(NEW.encode())==n,f'wrong formal version anchors: {rel}')
                if not tracked:
                    paths[key]=(raw,src)
                    print(f'{key}: {len(baseline)} classes, reused exact official v2.5.4 bytes',flush=True)
                    continue
                dex=work/(key+'.dex')
                out=work/(key+'-normalized')
                java('smali','a','-a',api,'-j','1','-o',dex,src)
                payload=dex.read_bytes()
                require(payload[:8]==data[:8],f'DEX version changed: {key}')
                java('baksmali','d',dex,'-j','1','--sequential-labels','-o',out)
                after={rel:mode(f) for rel,f in files(out).items()}
                require(set(baseline)|added==set(after),f'changed audited descriptor inventory: {key}')
                changed=added|{rel for rel in baseline if baseline[rel]!=after[rel]}
                for rel in sorted(changed-tracked)[:2]:
                    print(''.join(list(difflib.unified_diff(baseline[rel].decode().splitlines(True),
                        after[rel].decode().splitlines(True),str(rel)+' 2.5.4',str(rel)+' 2.5.5-dev.1'))[:40]),flush=True)
                require(changed==tracked,f'{key} changed-class mismatch: {changed ^ tracked}')
                print(f'{key}: {len(baseline)} original classes retained; {len(added)} reviewed additions; {len(changed-added)} reviewed edits',flush=True)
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
            with ZipFile(HERE/'cast-audit.zip') as audit:
                require(audit.testzip() is None and set(audit.namelist())==set(CAST_AUDIT),'unexpected Cast audit members')
                for n,want in CAST_AUDIT.items():
                    payload=audit.read(n)
                    require(sha(payload)==want,'unexpected reviewed Cast audit class: '+n)
                    changes[n]=payload
            result=zip_replace(base,changes)
            require(sha(result)==TARGET,'formal MPP differs from the approved v2.5.5 bytes')
        with a.out.open('xb') as f: f.write(result)
        if a.ready:
            a.ready.mkdir()
            for key,(dex,tree) in paths.items():
                shutil.move(dex,a.ready/(key+'.dex'))
                shutil.move(tree,a.ready/key)
    print(sha(result),len(result),a.out.name,flush=True)

if __name__=='__main__':
    main()
