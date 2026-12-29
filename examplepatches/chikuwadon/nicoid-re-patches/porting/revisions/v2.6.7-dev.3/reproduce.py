"""One-pass cumulative source build from the verified public 2.6.6 parent.

The reviewed cumulative text deltas contain only the final owners. Java
production sources are compiled once and overlay donors are assembled once per
payload. No previous private candidate is materialized in ordinary CI.
"""
from pathlib import Path
from zipfile import ZipFile, ZIP_STORED
from collections import Counter
import argparse
import copy
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import time
import importlib.util

HERE=Path(__file__).resolve().parent
REV=HERE.parent
ROOT=REV.parents[1]
PREV=REV/'v2.6.7-dev.2'
FIRST=REV/'v2.6.7-dev.1'
VERSION='2.6.7-dev.3'
BASE='e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063'
APPROVED='36064ea892be53325199eddbde4d0bbd07e93f8f4c72d303279c4c68f73e2aaf'
def module(name,path):
    spec=importlib.util.spec_from_file_location(name,path)
    mod=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(path.parent))
    try:spec.loader.exec_module(mod)
    finally:sys.path.pop(0)
    return mod

prior=module('prior267',FIRST/'reproduce.py')
need,sha,run,census=prior.need,prior.sha,prior.run,prior.census
ensure,KEYS,BAK,SM,inputs=prior.ensure,prior.KEYS,prior.BAK,prior.SM,prior.inputs
M,REG=prior.M,prior.REG
TAG='Le/e/a/PatchVersion237;'
SOURCES=(PREV/'comment',FIRST/'tls',FIRST/'menu')

def digest(data):
    return hashlib.sha256(data).hexdigest()

def lock():
    o=json.loads((HERE/'cumulative/owners.json').read_text(),object_pairs_hook=prior.unique)
    need(set(o)=={'schema','public_parent','approved_predecessor','owners','immutable_members'} and
         type(o['schema']) is int and o['schema']==1 and o['public_parent']==BASE and
         o['approved_predecessor']==APPROVED,'wrong reviewed cumulative parent')
    valid=lambda s:isinstance(s,str) and re.fullmatch('[0-9a-f]{64}',s)
    need(set(o['owners'])==set(KEYS) and o['immutable_members'] and
         all(isinstance(k,str) and valid(v) for k,v in o['immutable_members'].items()),'bad owner/member lock')
    seen=set()
    for key,rows in o['owners'].items():
        need(rows,'empty owner group')
        for typ,row in rows.items():
            need(re.fullmatch(r'L(?:e/e/a|com/sauzask/nicoid)/[A-Za-z0-9_$/]+;',typ) and
                 typ not in seen and set(row)=={'op','before','approved','expected','kind'} and
                 row['op'] in ('replace','add') and row['kind'] in ('java','patch') and
                 valid(row['expected']) and valid(row['approved']) and
                 (valid(row['before']) if row['op']=='replace' else row['before'] is None) and
                 (row['approved']==row['expected'] if typ!=TAG else row['approved']!=row['expected']) and
                 (row['kind']=='java' or row['op']=='replace'),'unreviewed cumulative owner '+typ)
            seen.add(typ)
    need(TAG in o['owners']['helper'],'missing version owner')
    return o

def source_files(directory='java'):
    paths=sorted(p for name in SOURCES for p in (name/directory).rglob('*.java'))
    need(all(p.resolve()==p and p.is_file() for p in paths),'unsafe source path')
    return paths

def compile_sources(roots,work,cache,*,javac=None):
    stub=prior.make_abi(roots,work)
    cp=[stub,cache/'deps/api28.jar']
    def compile_to(out,files,classpath):
        out.mkdir()
        command=[javac,'-source','8','-target','8'] if javac else ['java','-Xmx640m','-jar',cache/'deps/ecj.jar','-8','-nowarn']
        run(*command,'-g:none','-encoding','UTF-8','-proc:none','-cp',os.pathsep.join(map(str,classpath)),'-d',out,*files)
    extra=source_files('compile-only')
    if extra:
        out=work/'compile-supplemental';compile_to(out,extra,cp);cp.insert(0,out)
    out=work/'compiled';compile_to(out,source_files(),cp)
    return out,stub

def apply_patch(src,delta,dest,row):
    need(src.is_file() and src.resolve()==src and sha(src)==row['before'],'public owner digest mismatch')
    need(delta.is_file() and delta.resolve()==delta and dest.resolve()==dest and not dest.exists(),'bad reviewed text delta')
    # A fixed single source/destination; no paths from the patch are applied.
    # The exact public and final hashes prevent fuzzy/offset or extra changes.
    dest.parent.mkdir(parents=True,exist_ok=True)
    run('patch','--batch','--forward','--fuzz=0','--silent','--output',dest,src,delta)
    need(sha(dest)==row['expected'],'reviewed cumulative text digest mismatch')

def verify_owners(base,roots,reviewed):
    with ZipFile(base) as z:
        additions={t for s in reviewed['owners'].values() for t,r in s.items() if r['op']=='add'}
        need(additions.isdisjoint(prior.bundle_definitions(z)),'new class overlaps a baseline payload')
    for key,owners in reviewed['owners'].items():
        b=census(roots[key][0])
        for t,row in owners.items():
            need(b.get(t)==row['before'],'public owner mismatch '+t)

def raw(base,cache,work,out,reviewed,*,version=VERSION,display_patch=None,tls_change=None):
    # The accepted dev recipe keeps its original defaults and exact bytes.
    # A reviewed same-family successor supplies its independently locked
    # display patch and resource owner at the original assembly stage.
    family=VERSION.split('-')[0]
    if version==VERSION:
        need(display_patch is None and tls_change is None,'unexpected accepted development override')
    elif version==family:
        need(tls_change==REV/'v2.6.7-dev.4'/'tls/change.py' and tls_change.resolve()==tls_change and tls_change.is_file() and display_patch==REV/('v'+version+'-release')/'display.patch' and
             display_patch.resolve()==display_patch and display_patch.is_file(),
             'unreviewed stable display promotion')
    else:
        match=re.fullmatch(re.escape(family)+r'-dev\.([1-9][0-9]*)',version)
        target=REV/('v'+version)
        need(match is not None and int(match.group(1))>int(VERSION.split('.')[-1]) and
             display_patch==target/'display.patch' and display_patch.resolve()==display_patch and display_patch.is_file() and
             tls_change==target/'tls/change.py' and tls_change.resolve()==tls_change and tls_change.is_file(),
             'unreviewed same-family successor source')
    cp=ensure(cache)
    initial=time.monotonic()
    roots=inputs(base,work,cp,tuple(KEYS));verify_owners(base,roots,reviewed)
    tool=work/'tool';tool.mkdir()
    run('java','-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',tool,
        REV/'v2.6.3-dev.9/OverlayDex9.java')
    donors={}
    for key,owners in reviewed['owners'].items():
        donor=donors[key]=work/('donor-'+key);donor.mkdir()
        for typ,row in owners.items():
            if row['kind']=='patch':
                rel=Path(typ[1:-1]+'.smali')
                delta=display_patch if typ==TAG and display_patch is not None else HERE/'cumulative'/key/rel.with_suffix('.patch')
                apply_patch(roots[key][0]/rel,delta,donor/rel,row)
    compiled,abi=compile_sources(roots,work,cache)
    jar=work/'real-source.jar';prior.engine.jar_folder(compiled,jar);d8=work/'d8';d8.mkdir()
    extras=['--classpath',work/'compile-supplemental'] if source_files('compile-only') else []
    run('java','-Xmx640m','-cp',cache/'deps/r8.jar','com.android.tools.r8.D8','--release',
        '--min-api','26','--lib',cache/'deps/api28.jar','--lib',Path(shutil.which('java')).resolve().parents[1],
        '--classpath',abi,*extras,'--output',d8,jar)
    decoded=work/'compiled-smali'
    run('java','-Xmx300m','-cp',cp,BAK,'d','-a','26','-j','1',d8/'classes.dex','-o',decoded)
    module('trace_abi2673',HERE/'trace_abi.py').verify_seed(work/'abi',decoded)
    javaowners={t:key for key,o in reviewed['owners'].items() for t,row in o.items() if row['kind']=='java'}
    need(set(census(decoded))==set(javaowners),'unexpected production Java definitions')
    for path in decoded.rglob('*.smali'):
        t=prior.engine.klass(path,decoded);q=donors[javaowners[t]]/path.relative_to(decoded)
        need(not q.exists(),'duplicate Java/text definition')
        q.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(path,q)
    print(f'CUMULATIVE SOURCE PREP {time.monotonic()-initial:.3f}s',flush=True)
    start=time.monotonic()
    changes={}
    additions=set()
    for key,o in sorted(reviewed['owners'].items()):
        repl={t for t,row in o.items() if row['op']=='replace'}
        add={t for t,row in o.items() if row['op']=='add'}
        donor=donors[key];area=work/('overlay-'+key);area.mkdir()
        need(set(census(donor))==repl|add,'unexpected final donor inventory')
        data=prior.engine.dex_set(roots[key][1],roots[key][0],area,donor,repl,add,cp,tool)
        after=census(area/'after')
        for typ,row in o.items():need(after[typ]==row['expected'],'approved cumulative definition differs '+typ)
        need(int.from_bytes(data[88:92],'little')<=65536-8192,'method-capacity margin '+key)
        changes[KEYS[key]]=data;additions.update(add)
        print(key,'replace',len(repl),'add',len(add))
    # No intermediate candidate or version-specific full DEX is materialized.
    with ZipFile(base) as z:
        changes.update(prior.update_registry(z,additions,cache,work,cp,tool))
        pins=module('material2673',PREV/'material/pins.py')
        pins.pin_material(z,changes,cache,work,cp,tool,run,
                          lock_path=PREV/'material/transition-dev1.json')
        tls=module('tls2673',tls_change if tls_change is not None else HERE/'tls/change.py')
        changes.update(tls.apply(z,changes,cache,work,run))
        mf=z.read(M);needle=b'\r\nVersion: 2.6.6\r\n'
        need(mf.count(needle)==1,'manifest version')
        changes[M]=mf.replace(needle,('\r\nVersion: '+version+'\r\n').encode())
        # Per-member hashes approved independently from dev2 release bytes.
        # The only members not identical to that accepted bundle are the
        # version manifest and its helper owner (all classes checked above).
        unchanged=reviewed['immutable_members']
        need(set(unchanged)==set(z.namelist())-{M,KEYS['helper']},'invalid member census')
        for n,want in unchanged.items():
            if n==tls.MEMBER:
                need(digest(z.read(n))==want==tls.OLD and digest(changes[n])==tls.NEW,
                     'reviewed TLS resource scope differs')
            else:need(digest(changes.get(n,z.read(n)))==want,'approved member differs '+n)
        with ZipFile(out,'x') as f:
            f.comment=z.comment
            for i in z.infolist():
                f.writestr(copy.copy(i),changes[i.filename] if i.filename in changes else z.read(i),compresslevel=9)
        with ZipFile(out) as f:
            counts=Counter(t for t in prior.bundle_definitions(f) if t in additions)
            need(set(counts)==additions and all(n==1 for n in counts.values()),'missing/duplicate new owner')
            need(set(changes)=={n for n in z.namelist() if f.read(n)!=z.read(n)},'unowned or ineffective archive change')
    print(f'CUMULATIVE DEX AND RAW {time.monotonic()-start:.3f}s',flush=True)
    return sorted(changes)

def build(base,cache,out,initial=False):
    need(out.resolve()==out and not out.exists() and not out.is_relative_to(cache),'unsafe destination')
    reviewed=lock()
    with tempfile.TemporaryDirectory(dir=out.parent) as t:
        work=Path(t);source=work/'current.raw.mpp';begin=time.monotonic()
        changed=raw(base,cache,work,source,reviewed)
        ended=time.monotonic();print(f'ONE PASS RAW {ended-begin:.3f}s',flush=True)
        rawpin=sha(source);pinfile=HERE/'candidate.json'
        contract={} if initial else json.loads(pinfile.read_text(),object_pairs_hook=prior.unique)
        need(initial or rawpin==contract['raw'],'unexpected reviewed raw bytes')
        repack=module('pack2673',REV/'v2.6.4-dev.19/reproduce.py')
        if initial:repack.pack(REV/'v2.6.4-dev.19',cache,source,rawpin,out)
        else:repack.pack(REV/'v2.6.4-dev.19',cache,source,rawpin,out,parent=base,parent_sha=BASE,output_sha=contract['mpp'])
        need(initial or (sha(out)==contract['mpp'] and changed==contract['changed_members']),'candidate identity/scope mismatch')
        with ZipFile(source) as a,ZipFile(out) as b:
            need(a.namelist()==b.namelist() and all(a.read(n)==b.read(n) for n in a.namelist()),'final encoding changed member')
        print(f'FINAL COMPRESSION {time.monotonic()-ended:.3f}s',flush=True)
        print('raw',rawpin,'mpp',sha(out),out.stat().st_size,'changed',json.dumps(changed))

if __name__=='__main__':
    p=argparse.ArgumentParser()
    for n in ('base','cache','output'):p.add_argument('--'+n,type=Path,required=True)
    p.add_argument('--initialize',action='store_true',help='local digest establishment only')
    a=p.parse_args();build(a.base.resolve(),a.cache.resolve(),a.output.absolute(),a.initialize)
