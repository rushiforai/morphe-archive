"""Reproduce the accepted source checkpoint and apply only reviewed new owners.

A public stable MPP is the only binary input. No private preceding MPP is
fetched, cached, or required. The exact intermediate raw digest protects the
accepted source checkpoint; the final output alone is reference-compressed.
"""
from pathlib import Path
from zipfile import ZipFile
import argparse
import copy
import importlib.util
import json
import os
import shutil
import subprocess
import sys
import tempfile
import time

HERE=Path(__file__).resolve().parent
REV=HERE.parent
ROOT=REV.parents[1]
PREV=REV/'v2.6.7-dev.1'
VERSION='2.6.7-dev.2'
OLD='2.6.7-dev.1'
BASE='e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063'
PREV_RAW='7b26951cd43520a5e3b02950127e5868842675fd6735a3619634d6ba6f49e145'
PREV_MPP='9b8d708429ae87dd4d43778995b367ad0e76e8f803328042bdd14e11c18f25dd'
FEATURES=('comment','tls')
def module(name,path):
    spec=importlib.util.spec_from_file_location(name,path)
    mod=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(path.parent))
    try:spec.loader.exec_module(mod)
    finally:sys.path.pop(0)
    return mod

prior=module('prior267',PREV/'reproduce.py')
need,sha,run,census=prior.need,prior.sha,prior.run,prior.census
ensure,KEYS,BAK,SM=prior.ensure,prior.KEYS,prior.BAK,prior.SM
M,REG=prior.M,prior.REG

def plan():
    import re
    result={};seen=set()
    for feat in FEATURES:
        f=HERE/feat/'ownership.json'
        mapping=json.loads(f.read_text(),object_pairs_hook=prior.unique)
        need(set(mapping)<=set(KEYS),'unknown feature payload')
        result[feat]={}
        for key,mode in mapping.items():
            need(set(mode)=={'replace','add'},'invalid owner contract')
            result[feat][key]={}
            for op,items in mode.items():
                need(isinstance(items,list) and len(items)==len(set(items)),'duplicate declaration')
                for typ in items:
                    need(isinstance(typ,str) and re.fullmatch(r'L[A-Za-z0-9_$/]+;',typ) and
                         typ.startswith(('Le/e/a/','Lcom/sauzask/nicoid/')) and typ not in seen and
                         typ!='Le/e/a/PatchVersion237;','duplicate/reserved/invalid owner '+str(typ))
                    seen.add(typ)
                result[feat][key][op]=set(items)
    return result

def source_files(directory='java'):
    paths=sorted(p for name in FEATURES for p in (HERE/name/directory).rglob('*.java'))
    need(all(p.resolve()==p and p.is_file() for p in paths),'unsafe new source path')
    return paths

def compile_sources(work,cache,abi,*,javac=None,prior_classes=None):
    files=source_files()
    if not files:return None,None
    cp=[abi,cache/'deps/api28.jar']
    if prior_classes is not None:
        # Only the preceding actual source classes (never a private precompiled
        # payload) precede its public owner ABI when source-only tracing.
        need(prior_classes.is_dir(),'missing preceding Java trace');cp.insert(0,prior_classes)
    def compile(out,src,classpath):
        out.mkdir()
        cmd=[javac,'-source','8','-target','8'] if javac else ['java','-Xmx640m','-jar',cache/'deps/ecj.jar','-8','-nowarn']
        run(*cmd,'-g:none','-encoding','UTF-8','-proc:none','-cp',os.pathsep.join(map(str,classpath)),'-d',out,*src)
    extra=source_files('compile-only');ext=None
    if extra:
        ext=work/'supplemental';compile(ext,extra,cp);cp.insert(0,ext)
    out=work/'compiled';compile(out,files,cp)
    return out,ext

def staged_parent(base,cache,work):
    need(sha(base)==BASE,'incorrect public parent')
    out=work/'previous.raw.mpp'
    roots={}
    # All three app DEX payloads in the accepted revision were already
    # assembled, decoded, and exact-owner checked by its raw builder.
    # Retain only those verified outputs and the build-only Overlay tool in
    # this invocation; avoid repeating the exact same DEX extraction/compiler.
    with tempfile.TemporaryDirectory(dir=work) as t:
        stage=Path(t)
        prior.raw(cache,base,stage,out)
        need(sha(out)==PREV_RAW,'previous accepted source checkpoint mismatch')
        with ZipFile(out) as z:
            for key in KEYS:
                area=stage/('overlay-'+key)
                dex=area/'output.dex';after=area/'after'
                need(dex.is_file() and after.is_dir() and dex.read_bytes()==z.read(KEYS[key]),
                     'previous verified decode differs from staged checkpoint')
                target=work/('checkpoint-'+key);target.mkdir()
                os.replace(dex,target/'input.dex')
                os.replace(after,target/'after')
                roots[key]=(target/'after',target/'input.dex')
            oldtool=stage/'tool';tool=work/'overlay-tool'
            need((oldtool/'OverlayDex9.class').is_file(),'missing checked overlay tool')
            os.replace(oldtool,tool)
    print('Reused three verified preceding DEX decodes and one same-source OverlayDex9 compilation')
    return out,roots,tool

def delta(base,cache,work,out,roots,tool):
    need(sha(base)==PREV_RAW,'not the reconstructed previous source checkpoint')
    cp=ensure(cache);plans=plan()
    add={typ for scopes in plans.values() for info in scopes.values() for typ in info['add']}
    need(not add,'this candidate has no newly reviewed app types')
    keys={k for f in plans.values() for k,v in f.items() if v['replace'] or v['add']}|{'helper'}
    wanted={k:{'replace':set(),'add':set()} for k in keys}
    with ZipFile(base) as z:
        need(add.isdisjoint(prior.bundle_definitions(z)),'added type already exists in an input payload')
        need(set(roots)==set(KEYS) and all(dex.read_bytes()==z.read(KEYS[k]) for k,(_,dex) in roots.items()),'previous decode ownership')
        before={k:census(v[0]) for k,v in roots.items()}
        donors={}
        for key in keys:
            donors[key]=work/('donor-'+key);donors[key].mkdir()
        for feat,p in plans.items():
            for key,scope in p.items():
                if not scope['replace'] and not scope['add']:continue
                need(scope['replace']<=set(before[key]) and scope['add'].isdisjoint(before[key]),'old owner scope mismatch')
                for op,items in scope.items():wanted[key][op].update(items)
                for typ in scope['replace']:
                    rel=Path(typ[1:-1]+'.smali');dst=donors[key]/rel;dst.parent.mkdir(parents=True,exist_ok=True)
                    shutil.copyfile(roots[key][0]/rel,dst)
            change=HERE/feat/'change.py'
            if change.exists():
                snapshot={k:census(path) for k,path in donors.items()}
                module('change2672_'+feat,change).apply({k:donors[k] for k in p if k in donors})
                for k,path in donors.items():
                    after=census(path);changed={t for t in set(after)|set(snapshot[k]) if after.get(t)!=snapshot[k].get(t)}
                    scope=p.get(k,{'replace':set(),'add':set()})
                    need(changed<=scope['replace']|scope['add'],'unowned changed type')
        if source_files():
            abi=prior.make_abi(roots,work)
            compiled,ext=compile_sources(work,cache,abi)
            jar=work/'real-source.jar';prior.engine.jar_folder(compiled,jar)
            d8=work/'d8';d8.mkdir()
            supplement=['--classpath',ext] if ext else []
            run('java','-Xmx640m','-cp',cache/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','26',
                '--lib',cache/'deps/api28.jar','--lib',Path(shutil.which('java')).resolve().parents[1],
                '--classpath',abi,*supplement,'--output',d8,jar)
            decoded=work/'compiled-smali'
            run('java','-Xmx300m','-cp',cp,BAK,'d','-a','26','-j','1',d8/'classes.dex','-o',decoded)
            for path in decoded.rglob('*.smali'):
                typ=prior.engine.klass(path,decoded)
                owner=[k for k,v in wanted.items() if typ in v['replace']|v['add']]
                need(len(owner)==1,'compiled class outside exact declared ownership '+typ)
                dst=donors[owner[0]]/path.relative_to(decoded)
                if dst.exists():need(sha(dst)==before[owner[0]].get(typ),'duplicate Java/smali change '+typ)
                dst.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(path,dst)
        rel=Path('e/e/a/PatchVersion237.smali')
        old=(roots['helper'][0]/rel).read_text();need(old.count('"'+OLD+'"')==1,'old version literal drift')
        target=donors['helper']/rel;target.parent.mkdir(parents=True,exist_ok=True)
        target.write_text(old.replace('"'+OLD+'"','"'+VERSION+'"'))
        wanted['helper']['replace'].add('Le/e/a/PatchVersion237;')
        need((tool/'OverlayDex9.class').is_file(),'missing current overlay tool')
        changes={}
        for key in sorted(keys):
            scope=wanted[key];donor=donors[key];actual=census(donor)
            need(set(actual)==scope['replace']|scope['add'],'exact donor inventory mismatch '+key)
            need(all(actual[t]!=before[key][t] for t in scope['replace']),'unchanged declared owner '+key)
            area=work/('overlay-'+key);area.mkdir()
            data=prior.engine.dex_set(roots[key][1],roots[key][0],area,donor,scope['replace'],scope['add'],cp,tool)
            need(int.from_bytes(data[88:92],'little')<=65536-8192,'method-capacity margin '+key)
            changes[KEYS[key]]=data
            print(key,'replace',len(scope['replace']),'add',len(scope['add']))
        need(not (HERE/'tls/resource-ownership.json').exists(),'unapproved resource mutation')
        # Strictly verify both embedded Material loaders even when no Material
        # bytes change; a reviewed digest lock is mandatory for any update.
        module('material2672',HERE/'material/pins.py').pin_material(z,changes,cache,work,cp,tool,run)
        mf=z.read(M);needle=('\r\nVersion: '+OLD+'\r\n').encode()
        need(mf.count(needle)==1,'manifest old version mismatch')
        changes[M]=mf.replace(needle,('\r\nVersion: '+VERSION+'\r\n').encode())
        need(set(changes)<=set(z.namelist()),'unknown archive entry')
        # Changed-map entries must really change; verification-only modules cannot
        # accidentally expand the declared archive delta.
        with ZipFile(out,'x') as f:
            f.comment=z.comment
            for i in z.infolist():f.writestr(copy.copy(i),changes[i.filename] if i.filename in changes else z.read(i),compresslevel=9)
        with ZipFile(out) as f:
            from collections import Counter
            counts=Counter(t for t in prior.bundle_definitions(f) if t in add)
            need(set(counts)==add and all(n==1 for n in counts.values()),'missing or duplicate new type')
            need(set(changes)=={n for n in z.namelist() if f.read(n)!=z.read(n)},'unowned or ineffective archive change')
    return sorted(changes)

def build(base,cache,out,initial=False):
    need(out.resolve()==out and not out.exists(),'refuse existing candidate')
    with tempfile.TemporaryDirectory(dir=out.parent) as t:
        work=Path(t);started=time.monotonic();checkpoint,roots,tool=staged_parent(base,cache,work);raw=work/'current.raw.mpp'
        previous_end=time.monotonic();print(f'CHECKPOINT {previous_end-started:.3f}s',flush=True)
        with tempfile.TemporaryDirectory(dir=work) as area:
            changed=delta(checkpoint,cache,Path(area),raw,roots,tool)
        delta_end=time.monotonic();print(f'CURRENT DELTA {delta_end-previous_end:.3f}s',flush=True)
        rawpin=sha(raw);pinfile=HERE/'candidate.json'
        lock={} if initial else json.loads(pinfile.read_text())
        need(initial or rawpin==lock['raw'],'unreviewed raw output')
        repack=module('pack2672',REV/'v2.6.4-dev.19/reproduce.py')
        if initial:repack.pack(REV/'v2.6.4-dev.19',cache,raw,rawpin,out)
        else:repack.pack(REV/'v2.6.4-dev.19',cache,raw,rawpin,out,
                          parent=base,parent_sha=BASE,output_sha=lock['mpp'])
        pack_end=time.monotonic();print(f'FINAL COMPRESSION {pack_end-delta_end:.3f}s',flush=True)
        need(initial or (sha(out)==lock['mpp'] and changed==lock['changed_members']),'candidate output/ownership drift')
        with ZipFile(raw) as a,ZipFile(out) as b:
            need(a.namelist()==b.namelist() and all(a.read(n)==b.read(n) for n in a.namelist()),
                 'final encoding changed member payload')
        print('raw',rawpin,'mpp',sha(out),out.stat().st_size,'changed',json.dumps(changed))
        candidate_sha=sha(out)
        # Current-only tests need the actual reconstructed previous member
        # bytes. Run once here, against final packed output, then retain
        # previous product regressions in the canonical verifier.
        run(sys.executable,'-B',HERE/'comment/verify.py',checkpoint,out,cache)
        verify=HERE/'tls/verify.py'
        if verify.exists():run(sys.executable,'-B',verify,checkpoint,out,cache)
        need(sha(out)==candidate_sha and sha(checkpoint)==PREV_RAW,'regression mutated candidate or checkpoint')
        print(f'CURRENT REGRESSION {time.monotonic()-pack_end:.3f}s',flush=True)

if __name__=='__main__':
    p=argparse.ArgumentParser()
    for n in ('base','cache','output'):p.add_argument('--'+n,type=Path,required=True)
    p.add_argument('--initialize',action='store_true',help='local digest establishment only')
    a=p.parse_args();build(a.base.resolve(),a.cache.resolve(),a.output.absolute(),a.initialize)
