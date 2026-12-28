"""Private successor to the SHA-pinned Patcher compatibility candidate."""
from __future__ import annotations
import argparse, copy, hashlib, importlib.util, json, os, subprocess, tempfile
from pathlib import Path
from zipfile import ZipFile
from change import change, root_change
from test_changes import verify as verify_changes

HERE = Path(__file__).resolve().parent
REV = HERE.parent
VERSION = '2.6.5-dev.4'
PARENT = 'c73a6fcf6dc28be57860aee99e0fc48881ec89d68997b752acc264d12e92ef47'
MANIFEST = 'META-INF/MANIFEST.MF'
HELPER = 'nicoid/helpers.mpe'
STABLE = 'nicoid/helpers-stable.mpe'
ROOT = 'classes.dex'
JVM = 'app/nicoid/patches/MaterialPilotExtension.class'
ROOT_TYPE = 'Lapp/nicoid/patches/MaterialPilotExtension;'
OWNED = {'SettingsDisplay216$Listener', 'PageGlass257', 'InfoSplitGlass265', 'PatchVersion237'}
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
    need(sha(base)==PARENT, 'incorrect fixed dev.3 MPP')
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
        run('java','-jar',ecj,'-17','-nowarn','-proc:none','-cp',cp,'-d',cls,REV/'v2.6.3-dev.9/OverlayDex9.java',HERE/'Partition.java')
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
        verify_changes(new/"e/e/a")
        stable, mutable = work/'stable.dex', work/'mutable.dex'
        run('java','-Xmx768m','-cp',str(cls)+os.pathsep+cp,'Partition',updated,HERE/'stable-mask.hex',stable,mutable)
        union={}
        for dex, out in ((stable,work/'stable-smali'),(mutable,work/'mutable-smali')):
            run('java','-Xmx768m','-cp',cp,BAK,'disassemble','-a','28','-j','4',dex,'-o',out)
            defs={p.relative_to(out):sha(p) for p in out.rglob('*.smali')}
            need(not (union.keys() & defs.keys()),'partition duplicate')
            union.update(defs)
        need(union==newfiles,'partition changed class definition')
        # Same public extension registration in both desktop and Manager forms.
        root, rootnew, rootdonor = (work/n for n in ('root.dex','root-new.dex','root-donor.dex'))
        root.write_bytes(z.read(ROOT))
        smroot=work/'root-donor'
        run('java','-Xmx384m','-cp',cp,BAK,'disassemble','-a','26','--classes',ROOT_TYPE,root,'-o',smroot)
        root_change(smroot/'app/nicoid/patches/MaterialPilotExtension.smali')
        run('java','-Xmx384m','-cp',cp,SMALI,'assemble','-a','26','-j','1','-o',rootdonor,smroot)
        planroot=work/'root-plan.tsv';planroot.write_text(ROOT_TYPE+'\treplace\n')
        run('java','-Xmx768m','-cp',str(cls)+os.pathsep+cp,'OverlayDex9','26',root,rootdonor,planroot,rootnew)
        need(root.read_bytes()[:8]==rootnew.read_bytes()[:8]==b'dex\n038\0','root DEX format')
        origroot, newroot = work/'old-root-smali',work/'new-root-smali'
        for dex,out in ((root,origroot),(rootnew,newroot)):
            run('java','-Xmx384m','-cp',cp,BAK,'disassemble','-a','26','-j','2',dex,'-o',out)
        a={p.relative_to(origroot):sha(p) for p in origroot.rglob('*.smali')}
        b={p.relative_to(newroot):sha(p) for p in newroot.rglob('*.smali')}
        need(a.keys()==b.keys() and {str(k) for k in a if a[k]!=b[k]}=={'app/nicoid/patches/MaterialPilotExtension.smali'},'root definition delta')
        jold,jnew=work/'original.class',work/'modified.class'
        jold.write_bytes(z.read(JVM))
        run('java','--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED',HERE/'AddExtension.java',jold,jnew)
        manifest=z.read(MANIFEST)
        prev=b'\r\nVersion: 2.6.5-dev.3\r\n'
        need(manifest.count(prev)==1,'manifest version anchor')
        changed={MANIFEST:manifest.replace(prev,b'\r\nVersion: 2.6.5-dev.4\r\n'),HELPER:mutable.read_bytes(),ROOT:rootnew.read_bytes(),JVM:jnew.read_bytes()}
        need(STABLE not in z.namelist(),'unexpected stable extension')
        with ZipFile(raw,'w') as out:
            out.comment=z.comment
            for info in z.infolist():
                data=changed[info.filename] if info.filename in changed else z.read(info)
                out.writestr(copy.copy(info),data,compresslevel=9)
                if info.filename==HELPER:
                    stableinfo=copy.copy(info); stableinfo.filename=STABLE; stableinfo.orig_filename=STABLE
                    out.writestr(stableinfo,stable.read_bytes(),compresslevel=9)
        validate_archive(base,raw)
    print('Verified',len(oldfiles),'helper classes; partition preserves full definitions; four reviewed runtime class changes')

def validate_archive(base,out):
    with ZipFile(base) as old, ZipFile(out) as new:
        names=old.namelist(); names.insert(names.index(HELPER)+1,STABLE)
        need(new.testzip() is None and new.namelist()==names,'candidate ZIP inventory')
        need({n for n in old.namelist() if old.read(n)!=new.read(n)}=={MANIFEST,HELPER,ROOT,JVM},'unexpected MPP member delta')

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
        validate_archive(base,final)
        os.replace(final,output)
    print(VERSION, lock['mpp'], output.stat().st_size)

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    for arg in ('base','cache','output'):
        parser.add_argument('--'+arg,type=Path,required=True)
    a=parser.parse_args()
    reproduce(a.base.resolve(),a.cache.resolve(),a.output.resolve())
