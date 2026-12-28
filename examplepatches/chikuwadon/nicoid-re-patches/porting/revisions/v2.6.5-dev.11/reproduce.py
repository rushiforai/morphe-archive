"""Reproduce a private UI/performance candidate from the exact dev.10 MPP."""
from __future__ import annotations
import argparse, copy, hashlib, importlib.util, json, os, shutil, subprocess, tempfile
from pathlib import Path
from zipfile import ZipFile
from change import change, OWNED
from test_changes import verify

HERE=Path(__file__).resolve().parent
REV=HERE.parent
VERSION='2.6.5-dev.11'
PARENT='737c2118d616327f94638e9d4c936de37791e60e33ce2bcec608aaa06f54443b'
HELPER='nicoid/helpers.mpe'
MANIFEST='META-INF/MANIFEST.MF'
TYPES={'Le/e/a/'+n+';' for n in OWNED}
BAK='com.android.tools.smali.baksmali.Main'
SMALI='com.android.tools.smali.smali.Main'

def need(ok,msg):
    if not ok:raise ValueError(msg)

def sha(p):
    with p.open('rb') as f:return hashlib.file_digest(f,'sha256').hexdigest()

def run(*args):subprocess.run([str(x) for x in args],check=True)

def tools(cache):
    pins=json.loads((REV/'v2.6.3-dev.4/inputs.json').read_text())
    selected=sorted(k for k in pins if k.startswith('new/'))
    for k in selected+['deps/ecj.jar']:
        need(sha(cache/k)==pins[k]['sha256'],'unexpected tool '+k)
    return os.pathsep.join(str(cache/k) for k in selected),cache/'deps/ecj.jar'

def census(root):
    return {p.relative_to(root).as_posix():sha(p) for p in root.rglob('*.smali')}

def validate(base,out):
    with ZipFile(base) as a, ZipFile(out) as b:
        need(b.testzip() is None and a.namelist()==b.namelist(),'MPP member inventory/CRC')
        need({n for n in a.namelist() if a.read(n)!=b.read(n)}=={HELPER,MANIFEST},'unexpected MPP payload delta')
        need(b'\r\nVersion: 2.6.5-dev.11\r\n' in b.read(MANIFEST),'version')
        need(b.read(HELPER)[:8]==a.read(HELPER)[:8]==b'dex\n039\0','helper format')
        need(b.read('classes.dex')[:8]==b'dex\n038\0','root format')

def assemble(base,cache,work,raw):
    need(sha(base)==PARENT,'wrong dev.10 input')
    cp,ecj=tools(cache)
    original,donor,updated=(work/n for n in ('old.dex','donor.dex','new.dex'))
    sm=work/'donor';old,new=work/'old-smali',work/'new-smali'
    with ZipFile(base) as z:
        need(z.testzip() is None and len(z.namelist())==len(set(z.namelist())),'parent archive')
        original.write_bytes(z.read(HELPER))
        # One full parent disassembly supplies both the donor and the independent
        # before/after census. Avoid a redundant filtered DEX parse.
        run('java','-Xmx768m','-cp',cp,BAK,'disassemble','-a','28','-j','4',original,'-o',old)
        expected={'e/e/a/'+n+'.smali' for n in OWNED}
        for n in sorted(expected):
            target=sm/n;target.parent.mkdir(parents=True,exist_ok=True)
            shutil.copyfile(old/n,target)
        need(set(census(sm))==expected,'donor inventory')
        change(sm/'e/e/a')
        run('java','-Xmx384m','-cp',cp,SMALI,'assemble','-a','28','-j','1','-o',donor,sm)
        cls=work/'tool';cls.mkdir()
        run('java','-jar',ecj,'-17','-nowarn','-proc:none','-cp',cp,'-d',cls,REV/'v2.6.3-dev.9/OverlayDex9.java')
        plan=work/'plan.tsv';plan.write_text(''.join(t+'\treplace\n' for t in sorted(TYPES)))
        run('java','-Xmx1024m','-cp',str(cls)+os.pathsep+cp,'OverlayDex9','28',original,donor,plan,updated)
        run('java','-Xmx768m','-cp',cp,BAK,'disassemble','-a','28','-j','4',updated,'-o',new)
        a,b=census(old),census(new)
        need(len(a)==3814 and a.keys()==b.keys(),'helper inventory')
        need({n for n in a if a[n]!=b[n]}==expected,'unexpected helper delta')
        verify(new/'e/e/a',old/'e/e/a')
        m=z.read(MANIFEST);v=b'\r\nVersion: 2.6.5-dev.10\r\n'
        need(m.count(v)==1,'version anchor')
        changes={HELPER:updated.read_bytes(),MANIFEST:m.replace(v,b'\r\nVersion: 2.6.5-dev.11\r\n')}
        with ZipFile(raw,'w') as out:
            out.comment=z.comment
            for info in z.infolist():
                out.writestr(copy.copy(info),changes[info.filename] if info.filename in changes else z.read(info),compresslevel=9)
    validate(base,raw)
    print('PASS: all 3814 mutable definitions verified, exactly four reviewed changes; 3104 stable definitions byte-identical')

def reproduce(base,cache,output):
    need(not output.exists() and output!=base,'refusing overwrite')
    output.parent.mkdir(parents=True,exist_ok=True)
    lock=json.loads((HERE/'candidate.json').read_text())
    with tempfile.TemporaryDirectory(dir=output.parent) as temp:
        work=Path(temp);raw=work/'raw.mpp';final=work/'final.mpp'
        assemble(base,cache,work,raw)
        need(sha(raw)==lock['raw'],'raw candidate digest')
        folder=REV/'v2.6.4-dev.19'
        spec=importlib.util.spec_from_file_location('pack264',folder/'reproduce.py')
        packer=importlib.util.module_from_spec(spec);spec.loader.exec_module(packer)
        packer.pack(folder,cache,raw,lock['raw'],final,parent=base,parent_sha=PARENT,output_sha=lock['mpp'])
        validate(base,final);need(sha(final)==lock['mpp'],'canonical candidate digest')
        os.replace(final,output)
    print(VERSION,sha(output),output.stat().st_size)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for arg in ('base','cache','output'):p.add_argument('--'+arg,type=Path,required=True)
    a=p.parse_args();reproduce(a.base.resolve(),a.cache.resolve(),a.output.resolve())
