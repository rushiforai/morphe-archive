"""Single reviewed transition from exact dev.11 to the private dev.12 candidate.
All generated ABI jars are compiler-only. The only donor fed to the live DEX
contains reviewed application definitions. No APK, MPP, credentials or Gradle cache ships.
"""
from __future__ import annotations
import io, argparse, copy, hashlib, importlib.util, json, os, shutil, subprocess, sys, tempfile
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED,ZipInfo
from registry import registry, REG
CAST='nicoid/cast-sdk.zip'
OLD_ENTRY='7818cb2eb5908e923908263b6c114585a56deea57be5d14f3e2c146ce0dfcf9f'
NEW_ENTRY='819b81bbd7519c00ec9d5e2c4a3fc01381c6e8b7fe2547ae0cb33d31d9032197'
HERE=Path(__file__).resolve().parent;REV=HERE.parent;ROOT=REV.parents[1]
BASE='010953182d70835ac669013870832b8ef6ed765f3456d806a398425686e0dae4'
VERSION='2.6.5-dev.12';OLD='2.6.5-dev.11'
H='nicoid/helpers.mpe';D='nicoid/method-delta.dex';M='META-INF/MANIFEST.MF'
BAK='com.android.tools.smali.baksmali.Main';SM='com.android.tools.smali.smali.Main'
def need(ok,msg):
    if not ok:raise ValueError(msg)
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def run(*a):subprocess.run([str(x) for x in a],check=True)
def module(k,p):
    spec=importlib.util.spec_from_file_location(k,p);m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);return m
def klass(path,root):return 'L'+path.relative_to(root).as_posix()[:-6]+';'
def census(root):return {klass(p,root):sha(p) for p in root.rglob('*.smali')}
def resolved(cache):
    cfg=json.loads((REV/'v2.6.3-dev.4/inputs.json').read_text())
    keys=[k for k in sorted(cfg) if k.startswith('new/')]
    for k in keys+['deps/ecj.jar','deps/api28.jar','deps/r8.jar']:
        need(sha(cache/k)==cfg[k]['sha256'],'unverified tool '+k)
    return os.pathsep.join(str(cache/k) for k in keys)
def jar_folder(root,path):
    with ZipFile(path,'x',compression=ZIP_DEFLATED) as z:
        for f in sorted(root.rglob('*.class')):
            entry=ZipInfo(f.relative_to(root).as_posix(),(2020,1,1,0,0,0));entry.compress_type=ZIP_DEFLATED
            z.writestr(entry,f.read_bytes())
def dex_set(src,root,work,check,expected,add,cp,cls):
    before=census(root)
    new=work/'after'; plan=work/'plan.tsv';plan.write_text(''.join(k+'\t'+('add' if k in add else 'replace')+'\n' for k in sorted(expected|add)))
    donor=work/'donor.dex';out=work/'output.dex';
    # method-delta is a source of replacement definitions, not a new stock extension.
    dex_api={'035':"23",'037':"24",'038':"26",'039':"28"}[src.read_bytes()[4:7].decode('ascii')]
    run('java','-Xmx512m','-cp',cp,SM,'a','-a',dex_api,'-j','1',check,'-o',donor)
    run('java','-Xmx800m','-cp',str(cls)+os.pathsep+cp,'OverlayDex9',dex_api,src,donor,plan,out)
    run('java','-Xmx600m','-cp',cp,BAK,'d','-a',dex_api,'-j','3',out,'-o',new)
    after=census(new)
    need(src.read_bytes()[:8]==out.read_bytes()[:8] and set(after)-set(before)==add and not (set(before)-set(after)),'DEX format or set drift')
    need({k for k in before if before[k]!=after[k]}==expected,'unreviewed definition changed or intended change missing')
    return out.read_bytes()
def effective_cast(blob,tmp,cp,changes,z,cache,cls):
    """The late Cast migration replaces these stock entrypoints on both Patcher routes."""
    import cast_entry_anchors,cast_pins
    src=tmp/'entry-before.dex';dst=tmp/'entry-after.dex';root=tmp/'entry-donor'
    out=io.BytesIO()
    with ZipFile(io.BytesIO(blob)) as x,ZipFile(out,'w') as new:
        need(x.namelist()==['entrypoints.dex','sdk-1.dex','sdk-2.dex','sdk-3.dex'] and x.testzip() is None,'Cast donor order/integrity')
        new.comment=x.comment
        for i in x.infolist():
            data=x.read(i)
            if i.filename=='entrypoints.dex':
                src.write_bytes(data)
                need(len(data)==14804 and sha(src)==OLD_ENTRY and data[:8]==b'dex\n039\0','unexpected late app input')
                run('java','-Xmx280m','-cp',cp,BAK,'d','-a','28','-j','1',src,'-o',root)
                before=census(root);cast_entry_anchors.apply(root)
                need({t for t,k in census(root).items() if before.get(t)!=k}=={'L'+s+';' for s in cast_entry_anchors.NATIVE} and len(before)==3,'Cast entrypoint ownership')
                run('java','-Xmx280m','-cp',cp,SM,'a','-a','28','-j','1',root,'-o',dst)
                data=dst.read_bytes()
                need(len(data)==15276 and sha(dst)==NEW_ENTRY and data[:8]==b'dex\n039\0','non-reproducible migrated app entrypoints')
            new.writestr(copy.copy(i),data,compresslevel=9)
    changes[CAST]=out.getvalue()
    # Keep the strict content-length/SHA guard in both loaders, now for the reviewed application entrypoint.
    cast_pins.pins(z,changes,15276,NEW_ENTRY,cache,tmp,cp,cls,run)
def assemble(base,cache,work,output,lock):
    need(sha(base)==BASE,'wrong dev.11 input');cp=resolved(cache);cls=work/'tool';cls.mkdir()
    run('java','-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',cls,REV/'v2.6.3-dev.9/OverlayDex9.java')
    raw=work/'raw';raw.mkdir();old={};working={};inbytes={}
    with ZipFile(base) as z:
        need(z.testzip() is None and len(set(z.namelist()))==len(z.namelist()),'bad parent')
        for n,key in [('helper',H),('native',D)]:
            root=raw/n;f=work/(n+'.dex');f.write_bytes(z.read(key));inbytes[n]=f
            api={'035':'23','037':'24','038':'26','039':'28'}[f.read_bytes()[4:7].decode()]
            run('java','-Xmx600m','-cp',cp,BAK,'d','-a',api,'-j','3',f,'-o',root);old[n]=root
            own=work/(n+'-donor');own.mkdir();working[n]=own
            for k in lock[n] if n=='helper' else ():
                rel=k[1:-1]+'.smali';t=own/rel;t.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(root/rel,t)
        from change import apply
        apply(working['helper'])
        # ABI overlay on exact disassembly, not on unrelated historical .java snapshots.
        abi=work/'abi';abi.mkdir()
        for n in ('helper','native'):
            for tree in (old[n],working[n]):
                for d in ('e/e/a','com/sauzask/nicoid'):
                    target=tree/d
                    if target.is_dir():shutil.copytree(target,abi/d,dirs_exist_ok=True)
        stub=work/'compile-only.jar'
        run(sys.executable,'-B',HERE/'compile_abi.py',ROOT/'porting/tools/helper_compile_stubs.py',abi,stub)
        classes=work/'compiled';classes.mkdir()
        paths=sorted((HERE/'java').rglob('*.java'))
        need(paths and all(p.parts[-4:-1]==('e','e','a') for p in paths),'invalid production sources')
        classpath=[stub,cache/'deps/api28.jar'];extra=HERE/'compile-only'
        if extra.is_dir():
            spaths=sorted(extra.rglob('*.java'));out=work/'stubs';out.mkdir()
            run('java','-jar',cache/'deps/ecj.jar','-8','-encoding','UTF-8','-nowarn','-proc:none','-cp',os.pathsep.join(map(str,classpath)),'-d',out,*spaths)
            classpath.insert(0,out)
        run('java','-Xmx640m','-jar',cache/'deps/ecj.jar','-8','-g:none','-encoding','UTF-8','-nowarn','-proc:none','-cp',os.pathsep.join(map(str,classpath)),'-d',classes,*paths)
        appjar=work/'app.jar';jar_folder(classes,appjar)
        d8=work/'d8';d8.mkdir()
        run('java','-Xmx640m','-cp',cache/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','26','--lib',cache/'deps/api28.jar','--lib',Path(shutil.which('java')).resolve().parents[1],'--classpath',stub,'--output',d8,appjar)
        compiled=work/'donor-from-java'
        run('java','-Xmx300m','-cp',cp,BAK,'d','-a','26','-j','1',d8/'classes.dex','-o',compiled)
        from codeql_seed import verify as verify_codeql_seed
        verify_codeql_seed(abi,compiled)
        added=set(census(compiled))
        need(added==set(lock['added']) and added.isdisjoint(census(old['helper'])),'unreviewed compiled DEX inventory: '+str(sorted(added^set(lock['added']))))
        shutil.copytree(compiled,working['helper'],dirs_exist_ok=True)
        changes=registry(z,added,cache,work,cp,cls,run)
        for n,key in [('helper',H),('native',D)]:
            if n!='helper':continue  # original early method-delta is byte-identical; final cast-sdk.zip owns native hooks
            area=work/(n+'-work');area.mkdir()
            changes[key]=dex_set(inbytes[n],old[n],area,working[n],set(lock[n]),added if n=='helper' else set(),cp,cls)
        effective_cast(z.read(CAST),work,cp,changes,z,cache,cls)
        mf=z.read(M);a=('\r\nVersion: '+OLD+'\r\n').encode()
        need(mf.count(a)==1,'wrong manifest');changes[M]=mf.replace(a,('\r\nVersion: '+VERSION+'\r\n').encode())
        with ZipFile(output,'x') as t:
            t.comment=z.comment
            for i in z.infolist():
                t.writestr(copy.copy(i),changes[i.filename] if i.filename in changes else z.read(i),compresslevel=9)
def reproduce(base,cache,out,lock):
    need(out!=base and not out.exists(),'refusing overwrite')
    with tempfile.TemporaryDirectory(dir=out.parent) as temp:
        work=Path(temp);raw=work/'new.mpp';final=work/'packed.mpp'
        assemble(base,cache,work,raw,lock)
        need(sha(raw)==lock['raw'],'raw candidate mismatch')
        # Use the already-generated class/render inputs; never re-disassemble the APK or call production endpoints here.
        h1=work/'raw/helper/e/e/a'; h2=work/'helper-work/after/e/e/a'
        run(sys.executable,'-B',HERE/'tests/check_indicator_routes.py',h1,h2)
        run(sys.executable,'-B',HERE/'qa/test_draw_trace.py',h1,h2)
        run(sys.executable,'-B',HERE/'tests/reg_epoch.py',work/'compiled',cache/'deps/ecj.jar',cache/'deps/api28.jar',work/'compile-only.jar')
        comp=REV/'v2.6.4-dev.19';module('pack265',comp/'reproduce.py').pack(comp,cache,raw,lock['raw'],final,parent=base,parent_sha=BASE,output_sha=lock['mpp'])
        need(sha(final)==lock['mpp'],'packed candidate mismatch')
        with ZipFile(base) as a,ZipFile(final) as b:
            need(a.namelist()==b.namelist() and b.testzip() is None and {i for i in a.namelist() if a.read(i)!=b.read(i)} == set(lock['members']),'unreviewed final member delta')
        os.replace(final,out)
if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for n in ('base','cache','output'):p.add_argument('--'+n,type=Path,required=True)
    a=p.parse_args();a.output.parent.mkdir(parents=True,exist_ok=True)
    reproduce(a.base.resolve(),a.cache.resolve(),a.output.resolve(),json.loads((HERE/'candidate.json').read_text()))
