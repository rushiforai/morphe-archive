"""Reproduce a private UI/performance candidate from the exact dev.6 MPP."""
from __future__ import annotations
import argparse, copy, hashlib, importlib.util, json, os, shutil, subprocess, tempfile, re
from pathlib import Path
from zipfile import ZipFile
from change import change, OWNED
from test_changes import verify

HERE=Path(__file__).resolve().parent
REV=HERE.parent
VERSION='2.6.5-dev.7'
PARENT='2359d0e09d9cc0980f3e7fe2754d0fe6c9eeaa34d1b30dfb93dd3f4836aac661'
HELPER='nicoid/helpers.mpe'
MANIFEST='META-INF/MANIFEST.MF'
ROOT='classes.dex'
JVM='app/nicoid/patches/MaterialPilotExtension.class'
ROOT_SMALI='app/nicoid/patches/MaterialPilotExtension.smali'
ROOT_TYPE='Lapp/nicoid/patches/MaterialPilotExtension;'
MATERIAL='nicoid/material-slider.mpe'
MATERIAL_STABLE='nicoid/material-stable.mpe'
MATERIAL_PINS={MATERIAL:(321004,'ad78254263f33512cffb3e4e3ef56a6a6a21231b0340996d9ba971a0caae27d5'),MATERIAL_STABLE:(603600,'26339d4a040e49b547708d63956ffdbdac09889c1c6beda4e1dd345c8d028766')}
MATERIAL_SHA='b5b5c174bcbeb61ef2c40421523515fe862cf5944fc91996da0cf77eefd4d93a'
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
    for k in selected+['deps/ecj.jar','deps/r8.jar','deps/api28.jar']:
        need(sha(cache/k)==pins[k]['sha256'],'unexpected tool '+k)
    return os.pathsep.join(str(cache/k) for k in selected),cache/'deps/ecj.jar'

def census(root):
    return {p.relative_to(root).as_posix():sha(p) for p in root.rglob('*.smali')}

def validate(base,out):
    with ZipFile(base) as a, ZipFile(out) as b:
        names=a.namelist();names.insert(names.index(MATERIAL)+1,MATERIAL_STABLE)
        need(b.testzip() is None and b.namelist()==names,'MPP member inventory/CRC')
        need({n for n in a.namelist() if a.read(n)!=b.read(n)}=={HELPER,MANIFEST,ROOT,JVM,MATERIAL},'unexpected MPP payload delta')
        for member,(size,digest) in MATERIAL_PINS.items():
            raw=b.read(member)
            need(len(raw)==size and hashlib.sha256(raw).hexdigest()==digest and raw[:8]==b'dex\n039\0','Material partition pin/DEX')
        need(b'\r\nVersion: 2.6.5-dev.7\r\n' in b.read(MANIFEST),'version')
        need(b.read(HELPER)[:8]==a.read(HELPER)[:8]==b'dex\n039\0','helper format')
        need(b.read('classes.dex')[:8]==b'dex\n038\0','root format')

def material_gate(z,base,cache,work,cp,ecj,cls):
    # Split only by the exact audited class inventory, retaining every
    # definition. The stable partition is the actual unchanged extension
    # class set observed on Desktop 2.9.1; not a version capability gate.
    data=z.read(MATERIAL)
    need(len(data)==902384 and hashlib.sha256(data).hexdigest()==MATERIAL_SHA,'unexpected Material input')
    orig=work/'material-original.dex';orig.write_bytes(data)
    stable,mutable=work/'material-stable.dex',work/'material-mutable.dex'
    run('java','-jar',ecj,'-17','-nowarn','-proc:none','-cp',cp,'-d',cls,HERE/'PartitionMaterial.java')
    run('java','-Xmx768m','-cp',str(cls)+os.pathsep+cp,'PartitionMaterial',orig,HERE/'material-stable-mask.hex',stable,mutable)
    parts={MATERIAL:mutable,MATERIAL_STABLE:stable}
    for member,f in parts.items():
        size,digest=MATERIAL_PINS[member]
        need(f.stat().st_size==size and sha(f)==digest,'Material output bytes')
    union={};source=None
    for dex,out in ((orig,work/'material-before'),(stable,work/'material-stable'),(mutable,work/'material-mutable')):
        run('java','-Xmx384m','-cp',cp,BAK,'disassemble','-a','28','-j','2',dex,'-o',out)
        defs=census(out)
        if dex==orig:source=defs
        else:
            need(not(set(defs)&set(union)),'Material partition duplicate')
            union.update(defs)
    need(len(source)==659 and union==source,'Material partition altered definitions')
    # Compile the verified Supplier implementation against the pinned public
    # host. Preserve helper-stable registration via the existing reviewed
    # transformer; D8 consumes the resulting JVM class, not a parallel rewrite.
    host=cache/'deps/morphe.jar'
    host_pin=next(x['sha256'] for x in json.loads((REV/'v2.6.3-dev.6/resource/tools-lock.json').read_text()) if x['name']=='morphe-desktop')
    need(sha(host)==host_pin,'unexpected Patcher public ABI test host')
    root=work/'root.dex';root.write_bytes(z.read(ROOT))
    old,new=work/'root-old',work/'root-new'
    run('java','-Xmx384m','-cp',cp,BAK,'disassemble','-a','26','-j','2',root,'-o',old)
    need(not any('MaterialPilotExtension;-><init>(' in p.read_text() for p in old.rglob('*.smali') if p.relative_to(old).as_posix()!=ROOT_SMALI),'constructor called externally')
    donor_cls=work/'gate-java';donor_cls.mkdir()
    run('java','-jar',ecj,'-8','-g:none','-nowarn','-proc:none','-cp',host,'-d',donor_cls,HERE/'MaterialPilotExtension.java')
    final_cls=work/'gate-final'/JVM;final_cls.parent.mkdir(parents=True)
    run('java','--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED',REV/'v2.6.5-dev.4/AddExtension.java',donor_cls/JVM,final_cls)
    parentjar=work/'parent.jar';shutil.copyfile(base,parentjar)
    dexdir=work/'gate-d8';dexdir.mkdir()
    run('java','-Xmx768m','-cp',cache/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','26','--thread-count','1','--lib',cache/'deps/api28.jar','--classpath',host,'--classpath',parentjar,'--output',dexdir,final_cls)
    donor_sm=work/'root-java-donor'
    rd=dexdir/'classes.dex';rn=work/'root-out.dex'
    run('java','-Xmx384m','-cp',cp,BAK,'disassemble','-a','26','-j','1',rd,'-o',donor_sm)
    need(set(census(donor_sm))=={ROOT_SMALI},'unexpected gate donor classes')
    plan=work/'root-plan.tsv';plan.write_text(ROOT_TYPE+'\treplace\n')
    run('java','-Xmx768m','-cp',str(cls)+os.pathsep+cp,'OverlayDex9','26',root,rd,plan,rn)
    run('java','-Xmx384m','-cp',cp,BAK,'disassemble','-a','26','-j','2',rn,'-o',new)
    a,b=census(old),census(new)
    need(len(a)==43 and a.keys()==b.keys() and {n for n in a if a[n]!=b[n]}=={ROOT_SMALI},'root census')
    after=(new/ROOT_SMALI).read_text()
    need('Ljava/io/ByteArrayOutputStream;' not in after and all(digest in after for size,digest in MATERIAL_PINS.values()),'gate bounds/hash')
    need(after.count('->extendWith(Ljava/util/function/Supplier;)')==3 and 'nicoid/helpers-stable.mpe' in after,'three public extension registrations')
    need('->digest([B)[B' in after and 'Ljava/io/ByteArrayInputStream;-><init>([B)V' in after,'gate verifies same bytes')
    run('java','-cp',host,HERE/'TestMaterial.java',base,final_cls,mutable,stable)
    return {ROOT:rn.read_bytes(),JVM:final_cls.read_bytes(),**{member:f.read_bytes() for member,f in parts.items()}}

def assemble(base,cache,work,raw):
    need(sha(base)==PARENT,'wrong dev.6 input')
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
        verify(new/'e/e/a')
        m=z.read(MANIFEST);v=b'\r\nVersion: 2.6.5-dev.6\r\n'
        need(m.count(v)==1,'version anchor')
        changes={HELPER:updated.read_bytes(),MANIFEST:m.replace(v,b'\r\nVersion: 2.6.5-dev.7\r\n')}
        changes.update(material_gate(z,base,cache,work,cp,ecj,cls))
        with ZipFile(raw,'w') as out:
            out.comment=z.comment
            for info in z.infolist():
                out.writestr(copy.copy(info),changes[info.filename] if info.filename in changes else z.read(info),compresslevel=9)
                if info.filename==MATERIAL:
                    extra=copy.copy(info);extra.filename=MATERIAL_STABLE;extra.orig_filename=MATERIAL_STABLE
                    out.writestr(extra,changes[MATERIAL_STABLE],compresslevel=9)
    validate(base,raw)
    print('PASS: all 3814 mutable definitions verified, exactly two reviewed changes; 3104 stable definitions byte-identical')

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
