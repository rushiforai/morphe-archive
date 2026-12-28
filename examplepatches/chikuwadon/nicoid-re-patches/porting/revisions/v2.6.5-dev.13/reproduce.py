"""Private dev.13: exact application-owned overlay of the tested dev.12 MPP.
No MPP, APK, CA, data, or compiler stub is shipped with the source.
"""
from __future__ import annotations
import argparse, copy, hashlib, importlib.util, json, os, re, shutil, subprocess, sys, tempfile
from pathlib import Path
from zipfile import ZipFile
HERE=Path(__file__).resolve().parent; REV=HERE.parent; ROOT=REV.parents[1]
PRE=REV/'v2.6.5-dev.12'; BASE='9d55ec74536bfb014b6c504560fa2485a902c018dc1878281fb61d6315575e8b'
VERSION='2.6.5-dev.13'; OLD='2.6.5-dev.12'
H='nicoid/helpers.mpe'; D='nicoid/method-delta.dex'; T='nicoid/material-slider.mpe'; M='META-INF/MANIFEST.MF'
PARTS={'helper':H,'tls':T}
def module(k,p):
    spec=importlib.util.spec_from_file_location(k,p);m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);return m
# The exact prior recipe remains unchanged and is also replayed when needed.
oldpath=list(sys.path);sys.path.insert(0,str(PRE))
try: prev=module('dev12base',PRE/'reproduce.py')
finally: sys.path[:]=oldpath
need,sha,run,census,resolved,jar_folder,dex_set=prev.need,prev.sha,prev.run,prev.census,prev.resolved,prev.jar_folder,prev.dex_set
BAK=prev.BAK
def api(file):return {'035':'23','037':'24','038':'26','039':'28'}[file.read_bytes()[4:7].decode()]
def compile_donor(cache,work,z,lock):
    cp=resolved(cache); cls=work/'tool';cls.mkdir()
    run('java','-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',cls,REV/'v2.6.3-dev.9/OverlayDex9.java')
    old={};inbytes={};working={}
    for name,key in dict(PARTS,native=D).items():
        f=work/(name+'.dex');f.write_bytes(z.read(key));root=work/'original'/name
        run('java','-Xmx580m','-cp',cp,BAK,'d','-a',api(f),'-j','2',f,'-o',root)
        old[name]=root;inbytes[name]=f
    for name in PARTS:
        own=work/(name+'-donor');own.mkdir();working[name]=own
    # Exact narrow instructions are in the reviewed lane's guard transforms.
    from change import apply
    apply(old,working)
    abi=work/'abi';abi.mkdir()
    # Post-hook ABI, not old Java snapshots; no duplicate names across actual
    # donors may silently replace an arbitrary class.
    for name in ('helper','native','tls'):
        for tree in [old[name]]+([working[name]] if name in working else []):
            for d in ('e/e/a','com/sauzask/nicoid'):
                src=tree/d
                if src.is_dir():shutil.copytree(src,abi/d,dirs_exist_ok=True)
    stub=work/'compile-only.jar';run(sys.executable,'-B',PRE/'compile_abi.py',ROOT/'porting/tools/helper_compile_stubs.py',abi,stub)
    out=work/'compiled';out.mkdir();paths=sorted((HERE/'java/e/e/a').glob('*.java'))
    need([p.stem for p in paths]==sorted(lock['families']),'unexpected Java ownership')
    run('java','-Xmx640m','-jar',cache/'deps/ecj.jar','-8','-g:none','-encoding','UTF-8','-nowarn','-proc:none','-cp',os.pathsep.join(map(str,(stub,cache/'deps/api28.jar'))),'-d',out,*paths)
    app=work/'app.jar';jar_folder(out,app);dx=work/'d8';dx.mkdir()
    # Remove all recompiled source families from the compiler-only D8
    # classpath. D8 otherwise sees their old synthesized lambda types as
    # external collisions and renumbers them, leaving the runtime registry
    # and old definitions with stale names/method bindings.
    d8abi=work/'d8-compile-only.jar'
    with ZipFile(stub) as original,ZipFile(d8abi,'x') as filtered:
        for i in original.infolist():
            n=i.filename
            if n.startswith('e/e/a/') and n.endswith('.class') and n.rsplit('/',1)[-1][:-6].split('$',1)[0] in lock['families']:continue
            filtered.writestr(i,original.read(n))
    run('java','-Xmx640m','-cp',cache/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','26','--lib',cache/'deps/api28.jar','--lib',Path(shutil.which('java')).resolve().parents[1],'--classpath',d8abi,'--output',dx,app)
    compiled=work/'donor-from-java'
    run('java','-Xmx300m','-cp',cp,BAK,'d','-a','28','-j','1',dx/'classes.dex','-o',compiled)
    # No owner outside the reviewed source families; each nested / D8 synthetic
    # class follows the owning source file into its originally active DEX.
    bins={n:census(t) for n,t in old.items()}
    need(sum(map(len,bins.values()))==len(set().union(*[set(p) for p in bins.values()])), 'baseline extension ABI collision')
    def owner(k):
        need(k.startswith('Le/e/a/'),'invalid app donor '+k)
        n=k.rsplit('/',1)[-1].split('$',1)[0].rstrip(';')
        need(n in lock['families'],'unreviewed app donor '+k);return n
    cc=census(compiled)
    for k,h in cc.items():
        place=lock['families'][owner(k)]
        need(all(k not in bins[p] for p in bins if p!=place),'cross-extension class collision '+k)
        rel=k[1:-1]+'.smali';dst=working[place]/rel
        need(not dst.exists(),'source and transform overlap '+k)
        if bins[place].get(k)!=h:
            dst.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(compiled/rel,dst)
    prior_families={k for n in PARTS for k in bins[n] if k.startswith('Le/e/a/') and k.rsplit('/',1)[-1].split('$',1)[0].rstrip(';') in lock['families']}
    need(prior_families<=set(cc),'removed existing mandatory owner(s): '+str(sorted(prior_families-set(cc))))
    return old,inbytes,working,cp,cls,bins,abi,compiled
def plans(bins,working):
    results={}
    for name in PARTS:
        after=census(working[name]); b=bins[name]
        need(all(b.get(k)!=h for k,h in after.items()),'unchanged donor definition in '+name)
        results[name]=dict(replace=sorted(after.keys()&b.keys()),add=sorted(after.keys()-b.keys()))
    return results
def assemble(base,cache,work,output,lock,author=False):
    need(sha(base)==BASE,'wrong dev.12 parent')
    with ZipFile(base) as z:
        need(z.testzip() is None and len(set(z.namelist()))==len(z.namelist()),'invalid parent')
        old,inbytes,working,cp,cls,bins,abi,compiled=compile_donor(cache,work,z,lock)
        plan=plans(bins,working)
        seed=module('seed13',HERE/'codeql_seed.py')
        if author:
            (HERE/'codeql-abi.json').write_text(json.dumps(seed.derive(abi,compiled),ensure_ascii=False,indent=2)+'\n')
            lock['parts']=plan
            lock['added']=sorted(set().union(*(set(p['add']) for p in plan.values())))
        else:
            need(plan==lock['parts'],'donor inventory drift')
            seed.verify(abi,compiled)
        changes={}
        for name,p in plan.items():
            if not p['add'] and not p['replace']:continue
            area=work/(name+'-work');area.mkdir()
            changes[PARTS[name]]=dex_set(inbytes[name],old[name],area,working[name],set(p['replace']),set(p['add']),cp,cls)
        if lock['added']:
            # Avoid Python module cache collision with the old frozen recipe.
            rr=module('registry13',HERE/'registry.py')
            changes.update(rr.registry(z,set(lock['added']),cache,work,cp,cls,run))
        module('material_pins13',HERE/'material_pins.py').pins(z,changes,cache,work,cp,cls,run)
        mf=z.read(M);a=('\r\nVersion: '+OLD+'\r\n').encode()
        need(mf.count(a)==1,'wrong parent manifest');changes[M]=mf.replace(a,('\r\nVersion: '+VERSION+'\r\n').encode())
        if author:lock['members']=sorted(changes)
        need(set(changes)==set(lock['members']),'unreviewed package delta')
        with ZipFile(output,'x') as t:
            t.comment=z.comment
            for i in z.infolist():
                t.writestr(copy.copy(i),changes[i.filename] if i.filename in changes else z.read(i),compresslevel=9)
def verify_delta(base,mpp,lock):
    with ZipFile(base) as a,ZipFile(mpp) as b:
        need(a.namelist()==b.namelist() and b.testzip() is None and {i for i in a.namelist() if a.read(i)!=b.read(i)}==set(lock['members']),'unreviewed final member delta')
def reproduce(base,cache,out,lock):
    need(out!=base and not out.exists(),'refuse overwrite')
    with tempfile.TemporaryDirectory(dir=out.parent) as temp:
        work=Path(temp);raw=work/'new.mpp';final=work/'packed.mpp'
        assemble(base,cache,work,raw,lock)
        need(sha(raw)==lock['raw'],'raw candidate mismatch')
        for suite in ('reg_epoch.py','reg_style.py','reg_retry.py'):
            run(sys.executable,'-B',HERE/'tests'/suite,work/'compiled',cache/'deps/ecj.jar',cache/'deps/api28.jar',work/'compile-only.jar')
        fixture=work/'tls-fixture';fixture.mkdir()
        cp=os.pathsep.join(map(str,(work/'compiled',work/'compile-only.jar',cache/'deps/api28.jar')))
        run('java','-jar',cache/'deps/ecj.jar','-8','-proc:none','-nowarn','-cp',cp,'-d',fixture,*sorted((HERE/'tests/tls').rglob('*.java')))
        run('java','-Xverify:all','-cp',str(fixture)+os.pathsep+cp,'e.e.a.IndependentTls265')
        comp=REV/'v2.6.4-dev.19';module('pack265',comp/'reproduce.py').pack(comp,cache,raw,lock['raw'],final,parent=base,parent_sha=BASE,output_sha=lock['mpp'])
        need(sha(final)==lock['mpp'],'packed candidate mismatch')
        verify_delta(base,final,lock)
        os.replace(final,out)
if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for n in ('base','cache','output'):p.add_argument('--'+n,type=Path,required=True)
    a=p.parse_args();a.output.parent.mkdir(parents=True,exist_ok=True)
    reproduce(a.base.resolve(),a.cache.resolve(),a.output.resolve(),json.loads((HERE/'candidate.json').read_text()))
