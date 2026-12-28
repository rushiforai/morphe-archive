"""Private successor to the SHA-pinned Patcher compatibility candidate."""
from __future__ import annotations
import argparse, copy, hashlib, importlib.util, json, os, subprocess, tempfile
from pathlib import Path
from zipfile import ZipFile
from change import change
from test_routing import verify as verify_routing

HERE = Path(__file__).resolve().parent
REV = HERE.parent
VERSION = '2.6.5-dev.3'
PARENT = '1293d551808dcd191c53641955844fdc7a3308261aa85aa619c0ea6d830cafe7'
MANIFEST = 'META-INF/MANIFEST.MF'
HELPER = 'nicoid/helpers.mpe'
OWNED = {'PlayerGestures219', 'PatchVersion237'}
TYPES = {'Le/e/a/'+n+';' for n in OWNED}
BAK = 'com.android.tools.smali.baksmali.Main'
SMALI = 'com.android.tools.smali.smali.Main'

def need(ok, reason):
    if not ok:
        raise ValueError(reason)

def sha(path):
    with path.open('rb') as f:
        return hashlib.file_digest(f, 'sha256').hexdigest()

def run(*args):
    subprocess.run([str(x) for x in args], check=True)

def build_tools(cache):
    pins = json.loads((REV/'v2.6.3-dev.4/inputs.json').read_text())
    selected = sorted(k for k in pins if k.startswith('new/'))
    ecj = cache/'deps/ecj.jar'
    for k in selected+['deps/ecj.jar']:
        need(sha(cache/k)==pins[k]['sha256'], 'unexpected build tool '+k)
    return os.pathsep.join(str(cache/k) for k in selected), ecj

def assemble(base, cache, work, raw):
    need(sha(base)==PARENT, 'incorrect fixed dev.2 MPP')
    cp, ecj = build_tools(cache)
    original, updated, donor = (work/n for n in ('original.dex','modified.dex','donor.dex'))
    with ZipFile(base) as z:
        need(z.testzip() is None and len(z.namelist())==len(set(z.namelist())), 'parent ZIP')
        original.write_bytes(z.read(HELPER))
        sm = work/'donor'
        run('java','-Xmx384m','-cp',cp,BAK,'disassemble','-a','28','--classes',','.join(sorted(TYPES)),original,'-o',sm)
        need({p.relative_to(sm).as_posix() for p in sm.rglob('*.smali')}=={'e/e/a/'+n+'.smali' for n in OWNED}, 'donor scope')
        change(sm/'e/e/a')
        run('java','-Xmx384m','-cp',cp,SMALI,'assemble','-a','28','-j','1','-o',donor,sm)
        cls=work/'tool';cls.mkdir()
        run('java','-jar',ecj,'-17','-nowarn','-proc:none','-cp',cp,'-d',cls,REV/'v2.6.3-dev.9/OverlayDex9.java')
        plan=work/'plan.tsv';plan.write_text(''.join(t+'\treplace\n' for t in sorted(TYPES)))
        run('java','-Xmx1024m','-cp',str(cls)+os.pathsep+cp,'OverlayDex9','28',original,donor,plan,updated)
        need(original.read_bytes()[:8]==updated.read_bytes()[:8]==b'dex\n039\0', 'helper DEX format')
        # Independent round trip: all unmodified class definitions must remain identical.
        old, new = work/'old-smali', work/'new-smali'
        for dex, out in ((original,old),(updated,new)):
            run('java','-Xmx768m','-cp',cp,BAK,'disassemble','-a','28','-j','4',dex,'-o',out)
        oldfiles={p.relative_to(old):sha(p) for p in old.rglob('*.smali')}
        newfiles={p.relative_to(new):sha(p) for p in new.rglob('*.smali')}
        need(oldfiles.keys()==newfiles.keys(),'changed helper inventory')
        need({p.as_posix() for p in oldfiles if oldfiles[p]!=newfiles[p]}=={'e/e/a/'+n+'.smali' for n in OWNED},'unexpected helper class delta')
        verify_routing(old/"e/e/a/PlayerGestures219.smali",new/"e/e/a/PlayerGestures219.smali")
        manifest=z.read(MANIFEST)
        prev=b'\r\nVersion: 2.6.5-dev.2\r\n'
        need(manifest.count(prev)==1,'manifest version anchor')
        changed={MANIFEST:manifest.replace(prev,b'\r\nVersion: 2.6.5-dev.3\r\n'),HELPER:updated.read_bytes()}
        with ZipFile(raw,'w') as out:
            out.comment=z.comment
            for info in z.infolist():
                data=changed[info.filename] if info.filename in changed else z.read(info)
                out.writestr(copy.copy(info),data,compresslevel=9)
        with ZipFile(raw) as out:
            need(out.testzip() is None and out.namelist()==z.namelist(),'candidate ZIP')
            need({n for n in z.namelist() if z.read(n)!=out.read(n)}==set(changed),'unexpected MPP member delta')
    print('Verified',len(oldfiles),'helper classes; exact two-class delta')

def reproduce(base, cache, output):
    need(not output.exists() and output!=base,'refusing overwrite')
    output.parent.mkdir(parents=True,exist_ok=True)
    lock=json.loads((HERE/'candidate.json').read_text())
    with tempfile.TemporaryDirectory(dir=output.parent) as tmp:
        work=Path(tmp);raw=work/'raw.mpp';final=work/'candidate.mpp'
        assemble(base,cache,work,raw)
        need(sha(raw)==lock['raw'],'raw archive digest mismatch')
        folder=REV/'v2.6.4-dev.19'
        spec=importlib.util.spec_from_file_location('pack264',folder/'reproduce.py')
        packer=importlib.util.module_from_spec(spec);spec.loader.exec_module(packer)
        packer.pack(folder,cache,raw,lock['raw'],final,parent=base,parent_sha=PARENT,output_sha=lock['mpp'])
        need(sha(final)==lock['mpp'],'canonical candidate digest mismatch')
        with ZipFile(base) as old, ZipFile(final) as new:
            need(new.testzip() is None and old.namelist()==new.namelist(),'final ZIP inventory')
            need({n for n in old.namelist() if old.read(n)!=new.read(n)}=={MANIFEST,HELPER},'unexpected repacked MPP delta')
        os.replace(final,output)
    print(VERSION, lock['mpp'], output.stat().st_size)

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    for arg in ('base','cache','output'):
        parser.add_argument('--'+arg,type=Path,required=True)
    a=parser.parse_args()
    reproduce(a.base.resolve(),a.cache.resolve(),a.output.resolve())
