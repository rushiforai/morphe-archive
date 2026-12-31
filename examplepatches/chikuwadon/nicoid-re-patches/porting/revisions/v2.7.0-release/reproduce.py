"""One pass from authenticated public 2.6.7; no intermediate candidate."""
from pathlib import Path
from zipfile import ZipFile, ZipInfo
from collections import Counter
import argparse,copy,hashlib,json,os,shutil,sys,tempfile,time

RELEASE=Path(__file__).resolve().parent
HERE=RELEASE.parent/'v2.6.8-dev.15'
REV=HERE.parent
ROOT=REV.parents[1]
sys.path.insert(0,str(REV/'v2.6.7-dev.1'))
import importlib.util
def module(name,path):
    spec=importlib.util.spec_from_file_location(name,path);m=importlib.util.module_from_spec(spec)
    spec.loader.exec_module(m);return m
prior=module('prior267',REV/'v2.6.7-dev.1/reproduce.py')
need,sha,run,census=prior.need,prior.sha,prior.run,prior.census
BASE='8820177e66efe47005b78d8608646360c12386774b1dfd444fe4769b6517347f'
BYTES=11504347
VERSION='2.7.0'
KEYS,BAK,SM,M=prior.KEYS,prior.BAK,prior.SM,prior.M
DEPS={
 're2j.jar':('https://repo.maven.apache.org/maven2/com/google/re2j/re2j/1.9/re2j-1.9.jar','9ec75b9e5997f2bcd2b522fa2be7e646bbc840265f0685fdc804d47773cac681'),
 'jspecify.jar':('https://repo.maven.apache.org/maven2/org/jspecify/jspecify/1.0.1/jspecify-1.0.1.jar','070d75f261fe4c5b8202508366715f7f2d4660f88c8ef7e6d3575e48c9683b66')}
def ensure(cache,full=True):
    cp=prior.ensure(cache,full)
    for name,(url,pin) in DEPS.items():
        f=cache/'deps'/name;need(f.resolve()==f,'dependency symlink')
        if not f.exists():
            with tempfile.TemporaryDirectory(dir=f.parent) as t:
                dst=Path(t)/'dep';run('curl','--disable','-fsSL','--proto','=https','--proto-redir','=https','--retry','2','--max-time','90','-o',dst,url)
                need(sha(dst)==pin,'dependency integrity');os.replace(dst,f)
        need(sha(f)==pin,'dependency hash '+name)
    return cp
def inputs(base,work,cp):
    need(base.stat().st_size==BYTES and sha(base)==BASE,'wrong public parent')
    roots={}
    with ZipFile(base) as z:
        need(len(z.namelist())==154 and len(set(z.namelist()))==154 and z.testzip() is None,'invalid parent archive')
        for key,member in sorted(KEYS.items()):
            dex=work/(key+'.dex');dex.write_bytes(z.read(member));root=work/('before-'+key)
            api={'035':'23','037':'24','038':'26','039':'28'}[dex.read_bytes()[4:7].decode()]
            run('java','-Xmx600m','-cp',cp,BAK,'d','-a',api,'-j','3',dex,'-o',root);roots[key]=(root,dex)
    return roots
def compile_sources(roots,work,cache,*,javac=None,trace_abi=()):
    abi=prior.make_abi(roots,work);out=work/'compiled';sup=work/'compile-supplemental'
    def compile_to(dst,paths,classpath):
        dst.mkdir()
        prefix=[javac,'-source','8','-target','8'] if javac else ['java','-Xmx640m','-jar',cache/'deps/ecj.jar','-8','-nowarn']
        run(*prefix,'-g:none','-encoding','UTF-8','-proc:none','-cp',os.pathsep.join(map(str,classpath)),'-d',dst,*paths)
    compile_to(sup,sorted((REV/'v2.6.7-dev.1/menu/compile-only').rglob('*.java')),[abi,cache/'deps/api28.jar'])
    compile_to(out,sorted((HERE/'java').rglob('*.java')),[sup,abi,*trace_abi,cache/'deps/api28.jar',cache/'deps/re2j.jar',cache/'deps/jspecify.jar'])
    return out,abi,sup
def patches():
    result={}
    for typ,row in json.loads((HERE/'text/owners.json').read_text()).items():
        result[('helper',typ)]=(HERE/'text'/(typ[1:-1].split('/')[-1]+'.patch'),row)
    for name,row in json.loads((HERE/'hooks/owners.json').read_text()).items():
        group,rel=name.split('/',1);key={'helpers.mpe.smali':'helper','method-delta.dex.smali':'native'}[group];typ='L'+rel+';'
        need((key,typ) not in result,'duplicate owner')
        result[(key,typ)]=(HERE/'hooks'/(name+'.patch'),row)
    return result
def apply(src,delta,dst,row):
    need(sha(src)==row['before'],'owner parent mismatch '+str(src));dst.parent.mkdir(parents=True,exist_ok=True)
    run('patch','--batch','--forward','--fuzz=0','--silent','--output',dst,src,delta)
    need(sha(dst)==row['expected'],'owner patch mismatch '+str(dst))
def raw(base,cache,work,out,initial=False):
    cp=ensure(cache);roots=inputs(base,work,cp)
    tool=work/'tool';tool.mkdir()
    run('java','-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',tool,REV/'v2.6.3-dev.9/OverlayDex9.java')
    donor={k:work/('donor-'+k) for k in ('helper','native')}
    for k in donor:donor[k].mkdir()
    rows=patches()
    for (key,typ),(delta,row) in rows.items():
        rel=typ[1:-1]+'.smali';apply(roots[key][0]/rel,delta,donor[key]/rel,row)
    ver='e/e/a/PatchVersion237.smali';old=(roots['helper'][0]/ver).read_text()
    need(old.count('"2.6.7"')==1,'version anchor');(donor['helper']/ver).write_text(old.replace('"2.6.7"','"'+VERSION+'"'))
    compiled,abi,sup=compile_sources(roots,work,cache)
    jar=work/'real-source.jar';prior.engine.jar_folder(compiled,jar);d8=work/'d8';d8.mkdir()
    run('java','-Xmx640m','-cp',cache/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','26','--lib',cache/'deps/api28.jar','--lib',Path(shutil.which('java')).resolve().parents[1],
        '--classpath',abi,'--classpath',sup,'--classpath',cache/'deps/jspecify.jar','--output',d8,jar,cache/'deps/re2j.jar')
    decoded=work/'java-smali';run('java','-Xmx300m','-cp',cp,BAK,'d','-a','26','-j','1',d8/'classes.dex','-o',decoded)
    additions=census(decoded);need(additions and all(t.startswith(('Le/e/a/','Lcom/google/re2j/','Lorg/jspecify/annotations/')) for t in additions),'foreign production owner')
    with ZipFile(base) as z:need(set(additions).isdisjoint(prior.bundle_definitions(z)),'new class collision')
    for f in decoded.rglob('*.smali'):
        p=donor['helper']/f.relative_to(decoded);need(not p.exists(),'source owner overlap');p.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(f,p)
    expected={}
    changes={}
    for key in donor:
        repl={t for k,t in rows if key==k};add=set(additions) if key=='helper' else set()
        if key=='helper':repl.add('Le/e/a/PatchVersion237;')
        area=work/('overlay-'+key);area.mkdir()
        changes[KEYS[key]]=prior.engine.dex_set(roots[key][1],roots[key][0],area,donor[key],repl,add,cp,tool)
        data=changes[KEYS[key]];need(int.from_bytes(data[88:92],'little')<=65536-8192,'method capacity '+key)
        after=census(area/'after');expected[key]={t:after[t] for t in sorted(repl|add)}
        for (k,t),(_,row) in rows.items():
            if k==key and 'assembled' in row:need(after[t]==row['assembled'],'text owner final mismatch '+t)
        print(key,'replace',len(repl),'add',len(add),'bytes',len(data),flush=True)
    locks=RELEASE/'final-owners.json'
    if initial:print('OWNER_DIGESTS',json.dumps(expected,sort_keys=True),flush=True)
    else:need(expected==json.loads(locks.read_text()),'reviewed final owner mismatch')
    with ZipFile(base) as z:
        changes['nicoid/resources.zip']=module('live_manifest',HERE/'live_manifest.py').edit(z.read('nicoid/resources.zip'))
        changes.update(module('registry268',HERE/'registry_current.py').edit(z,set(additions),cache,work,cp,tool,run))
        mf=z.read(M);needle=b'\r\nVersion: 2.6.7\r\n';need(mf.count(needle)==1,'manifest version')
        changes[M]=mf.replace(needle,('\r\nVersion: '+VERSION+'\r\n').encode())
        notices={'nicoid/licenses/local-ng268/'+p.name:p.read_bytes() for p in sorted((HERE/'licenses').glob('*.txt'))}
        need(len(notices)==2 and not set(notices)&set(z.namelist()),'license assets')
        with ZipFile(out,'x') as dst:
            dst.comment=z.comment
            for i in z.infolist():dst.writestr(copy.copy(i),changes.get(i.filename,z.read(i)),compresslevel=9)
            for n,b in notices.items():
                i=ZipInfo(n,(2020,1,1,0,0,0));i.compress_type=8;dst.writestr(i,b,compresslevel=9)
        with ZipFile(out) as f:
            actual={n for n in z.namelist() if f.read(n)!=z.read(n)}
            need(actual==set(changes) and set(f.namelist())-set(z.namelist())==set(notices),'archive scope drift')
            c=Counter(t for t in prior.bundle_definitions(f) if t in additions)
            need(set(c)==set(additions) and all(x==1 for x in c.values()),'added owner count')
    return sorted(set(changes)|set(notices))
def build(base,cache,out,initial=False):
    need(out.resolve()==out and not out.exists() and not out.is_relative_to(cache),'unsafe output')
    with tempfile.TemporaryDirectory(dir=out.parent) as t:
        work=Path(t);source=work/'current.raw.mpp';begin=time.monotonic()
        changed=raw(base,cache,work,source,initial);digest=sha(source)
        print('RAW',digest,'seconds',time.monotonic()-begin,flush=True)
        contract={} if initial else json.loads((RELEASE/'candidate.json').read_text())
        need(initial or (digest==contract['raw'] and changed==contract['changed_members']),'raw candidate mismatch')
        pack=module('pack268',REV/'v2.6.4-dev.19/reproduce.py')
        if initial:pack.pack(REV/'v2.6.4-dev.19',cache,source,digest,out)
        else:pack.pack(REV/'v2.6.4-dev.19',cache,source,digest,out,parent=base,parent_sha=BASE,output_sha=contract['mpp'])
        need(initial or sha(out)==contract['mpp'],'candidate digest')
        with ZipFile(source) as a,ZipFile(out) as b:need(a.namelist()==b.namelist() and all(a.read(n)==b.read(n) for n in a.namelist()),'compression integrity')
        print('CANDIDATE',sha(out),out.stat().st_size,'members',json.dumps(changed),'seconds',time.monotonic()-begin,flush=True)
if __name__=='__main__':
    p=argparse.ArgumentParser()
    for arg in ('base','cache','output'):p.add_argument('--'+arg,type=Path,required=True)
    p.add_argument('--initialize',action='store_true')
    a=p.parse_args();build(a.base.resolve(),a.cache.resolve(),a.output.absolute(),a.initialize)
