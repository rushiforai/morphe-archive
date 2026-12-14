#!/usr/bin/env python3
"""Stage the reviewed v2.5.0-rc.1 source overlay; never publish to GitHub."""
from argparse import ArgumentParser
from base64 import b64decode
from copy import copy
from hashlib import sha256
from pathlib import Path
from subprocess import run
from tempfile import TemporaryDirectory
from zipfile import ZipFile
import json
import os
import re

HERE=Path(__file__).resolve().parent
ARCHIVE=HERE/'overlays.zip'
OLD=b'2.4.8-dev.11'
NEW=b'2.5.0-rc.1'
RPM='nicoid/resources.zip'
MP={'helpers':'nicoid/helpers.mpe','delta':'nicoid/method-delta.dex'}
UNCHANGED={
 'classes.dex':'21ed88b6fa483a5ee7904e51d3c0fa8d33ebb68b11aca8f5f1b5f7a7e6817385',
 'app/nicoid/patches/LegacyOkHttpPrune262.class':'83563487193a00d504b9fc9835ae120ab7bd83eafe5cef8f2a10f2682a6d2c92',
}
def sha(x):return sha256(x).hexdigest()
def treehash(d):
    return sha(''.join(f'{f.relative_to(d).as_posix()}\t{sha(f.read_bytes())}\n'
        for f in sorted(d.rglob('*.smali'),key=lambda x:x.relative_to(d).as_posix())).encode())
def require(ok,msg):
    if not ok: raise ValueError(msg)
def assemble(vm,tree,dst):
    run(vm+['org.jf.smali.Main','a','-a','28','-j','1','-o',str(dst),str(tree)],check=True)
def decode(vm,dex,dst):
    run(vm+['org.jf.baksmali.Main','d','-a','28','-j','2','-o',str(dst),str(dex)],check=True)
def main():
    ap=ArgumentParser(description=__doc__)
    ap.add_argument('--baseline',required=True,type=Path,help='Verified dev.11 MPP or equivalent output of the dev.11 recipe')
    ap.add_argument('--tools',required=True,type=Path,help='Pinned Smali tools used by the dev.11 recipe')
    ap.add_argument('--out',required=True,type=Path,help='New local output file')
    a=ap.parse_args()
    require(not a.out.exists() and not a.out.is_symlink(),'Refusing to overwrite output')
    javapins=json.loads((HERE/'assemble-tools.json').read_text())
    paths=[a.tools/k for k in sorted(javapins)]
    for f in paths:require(sha(f.read_bytes())==javapins[f.name],f'Unexpected tool: {f.name}')
    vm=['java','-XX:-UsePerfData','-Xmx1250m','-cp',os.pathsep.join(map(str,paths))]
    with ZipFile(ARCHIVE) as overlay,ZipFile(a.baseline) as old,TemporaryDirectory() as tmp:
        require(len(set(old.namelist()))==len(old.namelist()) and old.testzip() is None,'Invalid baseline ZIP')
        require(len(set(overlay.namelist()))==len(overlay.namelist()) and overlay.testzip() is None,'Invalid overlay ZIP')
        plan=json.loads(overlay.read('plan.json'))
        for k,v in UNCHANGED.items():require(sha(old.read(k))==v,f'Unexpected input: {k}')
        require(set(plan)==set(MP)|{'resources'},'Unexpected overlay plan')
        work=Path(tmp)
        updated={}
        expected={'plan.json','resource-delta.json'}
        for kind,member in MP.items():
            dex=work/(kind+'.dex')
            tree=work/kind
            dex.write_bytes(old.read(member))
            decode(vm,dex,tree)
            require(treehash(tree)==plan[kind]['before'],f'Wrong {kind} source baseline')
            for name,pair in plan[kind]['changes'].items():
                require(re.fullmatch(r'[A-Za-z0-9_$.\-/]+\.smali',name) and not name.startswith('/') and '..' not in name.split('/'),'Untrusted class path')
                before,after,mode=pair
                f=tree/name
                require((sha(f.read_bytes()) if f.is_file() else None)==before,f'Unexpected class: {name}')
                if after is None: f.unlink();continue
                entry=kind+'/'+name
                expected.add(entry)
                data=overlay.read(entry)
                if mode=='lines':
                    require(before is not None,'Line delta without a base')
                    lines=f.read_bytes().splitlines(keepends=True)
                    parts=[]
                    for op in json.loads(data):
                        if isinstance(op,list):
                            j,k=op
                            require(0<=j<k<=len(lines),'Invalid line range')
                            parts.append(b''.join(lines[j:k]))
                        else:parts.append(b64decode(op,validate=True))
                    data=b''.join(parts)
                else:require(mode=='full','Unknown overlay item mode')
                require(sha(data)==after,f'Invalid overlay bytes: {name}')
                f.parent.mkdir(parents=True,exist_ok=True)
                f.write_bytes(data)
            require(treehash(tree)==plan[kind]['after'],f'Wrong {kind} source result')
            dest=work/(kind+'-out.dex')
            assemble(vm,tree,dest)
            rebuilt=work/(kind+'-roundtrip')
            decode(vm,dest,rebuilt)
            require(treehash(rebuilt)==plan[kind]['after'],f'{kind} assembled output drift')
            updated[member]=dest.read_bytes()
        require(set(overlay.namelist())==expected,'Unexpected archive element')
        rd=json.loads(overlay.read('resource-delta.json'))
        res=old.read(RPM)
        require(sha(res)==rd['before']==plan['resources']['before'],'Resource baseline mismatch')
        segments=[]
        for seg in rd['ops']:
            if isinstance(seg,list):
                offset,size=seg
                require(0<=offset<len(res) and 0<size<=len(res)-offset,'Resource delta range')
                segments.append(res[offset:offset+size])
            else:segments.append(b64decode(seg,validate=True))
        updated[RPM]=b''.join(segments)
        require(sha(updated[RPM])==rd['after']==plan['resources']['after'],'Resource output mismatch')
        manifest=old.read('META-INF/MANIFEST.MF')
        token=b'\r\nVersion: '+OLD+b'\r\n'
        require(manifest.count(token)==1,'Baseline version mismatch')
        updated['META-INF/MANIFEST.MF']=manifest.replace(token,b'\r\nVersion: '+NEW+b'\r\n')
        temp=work/'candidate.mpp'
        with ZipFile(temp,'x',compresslevel=9) as z:
            for i in old.infolist():
                z.writestr(copy(i),updated[i.filename] if i.filename in updated else old.read(i.filename),compresslevel=9)
        with ZipFile(temp) as z:require(z.testzip() is None,'Invalid stage output')
        with a.out.open('xb') as f:f.write(temp.read_bytes())
        print(a.out.name,sha(a.out.read_bytes()))
if __name__=='__main__':main()
