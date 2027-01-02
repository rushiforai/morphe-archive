"""Cumulative reviewed development changes, generated directly from public v2.7.0."""
import argparse,copy,importlib.util,json,os,shutil,sys,tempfile
from pathlib import Path
from zipfile import ZipFile
HERE=Path(__file__).resolve().parent
REV=HERE.parent
ROOT=REV.parents[1]
def module(name,path):
    spec=importlib.util.spec_from_file_location(name,path); obj=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(path.parent))
    try:spec.loader.exec_module(obj)
    finally:sys.path.pop(0)
    return obj
prev=module('comment271',REV/'v2.7.1-dev.1/reproduce.py')
prior=prev.prior;need=prior.need;sha=prior.sha;run=prior.run;census=prior.census
BASE,BYTES=prev.BASE,prev.BYTES
OLD,VERSION='2.7.0','2.7.1-dev.2'
KEYS,M,BAK,SM=prior.KEYS,prior.M,prior.BAK,prior.SM
def inputs(parent,work,cp):
    need(parent.stat().st_size==BYTES and sha(parent)==BASE,'wrong public parent')
    out={}
    with ZipFile(parent) as f:
        need(f.testzip() is None and len(f.namelist())==len(set(f.namelist())),'invalid parent')
        for key,n in sorted(KEYS.items()):
            dex=work/(key+'.dex');dex.write_bytes(f.read(n));tree=work/('before-'+key)
            api={'035':'23','037':'24','038':'26','039':'28'}[dex.read_bytes()[4:7].decode()]
            run('java','-Xmx600m','-cp',cp,BAK,'d','-a',api,'-j','3',dex,'-o',tree)
            out[key]=(tree,dex)
    return out
def local_sources(folder):return sorted((HERE/folder).rglob('*.java'))
def compile_sources(roots,cache,work,javac=None):
    files=[p for p in local_sources('java') if p.name!='CommentSearch268.java']
    if not files:return None,None,None
    abi=prior.make_abi(roots,work)
    compiled=work/'compiled';compiled.mkdir();sup=work/'compile-only';sup.mkdir()
    prefix=[javac,'-source','8','-target','8'] if javac else ['java','-jar',cache/'deps/ecj.jar','-8','-nowarn']
    base=[abi,cache/'deps/api28.jar']
    supplemental=local_sources('compile-only')
    if supplemental:run(*prefix,'-g:none','-encoding','UTF-8','-proc:none','-cp',os.pathsep.join(map(str,base)),'-d',sup,*supplemental)
    run(*prefix,'-g:none','-encoding','UTF-8','-proc:none','-cp',os.pathsep.join(map(str,[sup,*base])),'-d',compiled,*files)
    return compiled,abi,sup
def decode(cache,work,cp,compiled,abi,extra=()):
    jar=work/'real-source.jar';prior.engine.jar_folder(compiled,jar)
    d8=work/'d8';d8.mkdir()
    extra=tuple(x for x in extra if x is not None)
    run('java','-Xmx640m','-cp',cache/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','26','--lib',cache/'deps/api28.jar','--lib',Path(shutil.which('java')).resolve().parents[1],'--classpath',abi,*[x for p in extra for x in ('--classpath',p)],'--output',d8,jar)
    decoded=work/'decoded';run('java','-Xmx300m','-cp',cp,BAK,'d','-a','26','-j','1',d8/'classes.dex','-o',decoded)
    return decoded
def put(source,dest):
    need(not dest.exists(),'competing definition '+str(dest))
    dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(source,dest)
def add_source_tree(root,trees,baseline,added,policy):
    for f in sorted(root.rglob('*.smali')):
        rel=f.relative_to(root);owner='L'+rel.as_posix()[:-6]+';'
        # Define class ownership explicitly; synthetic types share owner family.
        key=next((k for k in baseline if owner in baseline[k]),None)
        if key is None:
            key=policy.get(owner)
            need(key=='helper' and owner.startswith('Le/e/a/'),'undeclared or unregistered new type '+owner)
            added.add(owner)
        if owner in baseline[key] and sha(f)==baseline[key][owner]:continue
        put(f,trees[key]/rel)
def compile_search(cache,sw,javac=None,*,source=None,stub=None):
    if source is None:
        source=HERE/'java/e/e/a/CommentSearch268.java'
        if not source.is_file():
            return prev.compile_sources(cache,sw,javac=javac)
    stub=stub if stub is not None else prev.HERE/'compile-only/e/e/a/FeedLocalSearch259.java'
    abi=sw/'abi';abi.mkdir();compiled=sw/'compiled';compiled.mkdir()
    prefix=[javac,'-source','8','-target','8'] if javac else ['java','-jar',cache/'deps/ecj.jar','-8','-nowarn']
    prefix+=['-g:none','-encoding','UTF-8','-proc:none']
    run(*prefix,'-d',abi,stub)
    run(*prefix,'-cp',os.pathsep.join(map(str,[abi,cache/'deps/api28.jar'])),'-d',compiled,source)
    return compiled,abi
def raw(parent,cache,work,out):
    cp=prior.ensure(cache);roots=inputs(parent,work,cp)
    base={key:census(root) for key,(root,_) in roots.items()}
    trees={key:work/('donor-'+key) for key in roots}
    for t in trees.values():t.mkdir()
    tool=work/'tool';tool.mkdir()
    run('java','-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',tool,REV/'v2.6.3-dev.9/OverlayDex9.java')
    # Reuse the approved dev.1 source, without an intermediate private MPP.
    sw=work/'comment-owner';sw.mkdir()
    compiled,abi=compile_search(cache,sw)
    decoded=decode(cache,sw,cp,compiled,abi)
    need(set(census(decoded))=={prev.OWNER,prev.NESTED},'approved comment owner family drift')
    add_source_tree(decoded,trees,base,set(),{})
    need(sha(decoded/(prev.NESTED[1:-1]+'.smali'))==base['helper'][prev.NESTED],'approved nested ABI drift')
    for owner,old,new in [(prev.UI,'CommentSearch268;->ranges(', 'CommentSearch268;->commentRanges('),(prev.VER,'"'+OLD+'"','"'+VERSION+'"')]:
        rel=owner[1:-1]+'.smali';s=(roots['helper'][0]/rel).read_text()
        need(s.count(old)==1,'approved call/version anchor')
        p=trees['helper']/rel;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(s.replace(old,new))
    # Text transformations are limited to a reviewed declaration of owners.
    # They may edit the existing approved comment UI transformation.
    plan=json.loads((HERE/'changes.json').read_text())
    seen=set()
    for row in plan['patches']:
        key,owner,path,before=row['member'],row['owner'],row['path'],row['before']
        need(key in trees and owner.startswith(('Le/e/a/','Lcom/sauzask/nicoid/')) and owner in base[key] and owner not in seen,'invalid patch owner')
        seen.add(owner);rel=owner[1:-1]+'.smali';existing=trees[key]/rel
        source=existing if existing.exists() else roots[key][0]/rel
        need(sha(source)==before,'patch input digest '+owner)
        patch=(HERE/path).resolve();need(patch.is_relative_to(HERE) and patch.is_file(),'patch path')
        temp=work/('patch-'+str(len(seen))+'.smali')
        run('patch','--batch','--forward','--silent','--fuzz=0','-o',temp,source,patch)
        need(not row.get('after') or sha(temp)==row['after'],'patch text output digest '+owner)
        existing.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(temp,existing)
    cw=work/'new-java';cw.mkdir()
    compiled,abi,sup=compile_sources(roots,cache,cw)
    added=set()
    if compiled:
        decoded=decode(cache,cw,cp,compiled,abi,(sup,))
        # D8 numbers lambda synthetics globally within a compilation.
        # The combined source pass only moved their names; map them back to
        # existing owners and require byte-identical lambda and Tip bodies.
        aliases={'Le/e/a/IconMotion265$2;':'Le/e/a/IconMotion265$0;',
                 'Le/e/a/ControlChrome270$Tip$1;':'Le/e/a/ControlChrome270$Tip$0;'}
        compiled_types=census(decoded)
        need(set(aliases)<=set(compiled_types) and not set(aliases.values())&set(compiled_types),'synthetic numbering drift')
        for f in sorted(decoded.rglob('*.smali')):
            content=f.read_text();new=content
            for old,dest in aliases.items():new=new.replace(old,dest)
            if new!=content:f.write_text(new)
        for old,dest in aliases.items():
            source=decoded/(old[1:-1]+'.smali');target=decoded/(dest[1:-1]+'.smali')
            source.rename(target)
            need(sha(target)==base['helper'][dest],'renumbered synthetic body drift '+dest)
        for unchanged in ['Le/e/a/ControlChrome270$Tip;','Le/e/a/IconMotion265$1;','Le/e/a/IconMotion265$Track$1;']:
            need(sha(decoded/(unchanged[1:-1]+'.smali'))==base['helper'][unchanged],'unchanged inner owner drift '+unchanged)
        add_source_tree(decoded,trees,base,added,plan['additions'])
    need(not added and not plan['additions'],'this revision must preserve type registration')
    changes={};pins={}
    for k,t in trees.items():
        after=census(t);actual=set(after)
        if not actual:continue
        repl=actual&set(base[k]);extra=actual-repl
        # An unchanged result is not a replacement. Every replacement must
        # have a real definition difference, and no unrelated owner can drift.
        area=work/('overlay-'+k);area.mkdir()
        changes[KEYS[k]]=prior.engine.dex_set(roots[k][1],roots[k][0],area,t,repl,extra,cp,tool)
        b=changes[KEYS[k]];need(int.from_bytes(b[88:92],'little')<=65536-8192,'method capacity '+k)
        result=census(area/'after')
        pins[k]={o:{'before':base[k].get(o),'after':result[o]} for o in sorted(actual)}
        print(k,'replace',len(repl),'add',len(extra),'bytes',len(b),flush=True)
    with ZipFile(parent) as src:
        # The material donor has a different byte length/hash. Both loader
        # implementations must authenticate the independently reviewed exact
        # new pair, with the stable payload and all other code unchanged.
        material_pins().pin_material(src,changes,cache,work,cp,tool,run,HERE/'material-lock.json')
        mf=src.read(M);needle=('\r\nVersion: '+OLD+'\r\n').encode()
        need(mf.count(needle)==1,'manifest version anchor')
        changes[M]=mf.replace(needle,('\r\nVersion: '+VERSION+'\r\n').encode())
        with ZipFile(out,'x') as dst:
            dst.comment=src.comment
            for i in src.infolist():dst.writestr(copy.copy(i),changes.get(i.filename,src.read(i)),compresslevel=9)
    return pins,sorted(changes)
def material_pins():
    return module('strict_material_pins272',REV/'v2.6.7-dev.2/material/pins.py')
def verify_members(parent,candidate,expected):
    with ZipFile(parent) as a,ZipFile(candidate) as b:
        need(a.namelist()==b.namelist() and b.testzip() is None,'archive shape')
        need({n for n in a.namelist() if a.read(n)!=b.read(n)}==set(expected),'archive owner scope')
        need(b.read(M)==a.read(M).replace(('\r\nVersion: '+OLD+'\r\n').encode(),('\r\nVersion: '+VERSION+'\r\n').encode()),'manifest version only')
        from collections import Counter
        ca=Counter(prior.bundle_definitions(a));cb=Counter(prior.bundle_definitions(b));new=set(json.loads((HERE/'changes.json').read_text())['additions'])
        need(not ca-cb and set((cb-ca))==new and all(cb[n]==1 for n in new),'runtime owner registry drift')
def build(parent,cache,out,initial=False):
    need(out.resolve()==out and not out.exists() and not out.is_relative_to(cache),'unsafe output')
    with tempfile.TemporaryDirectory(dir=out.parent) as t:
        area=Path(t);source=area/'current.raw.mpp'
        owners,members=raw(parent,cache,area,source);digest=sha(source)
        lock={} if initial else json.loads((HERE/'candidate.json').read_text())
        need(initial or (lock['owners']==owners and lock['members']==members and lock['raw']==digest),'unreviewed canonical output')
        pack=module('pack264',REV/'v2.6.4-dev.19/reproduce.py')
        if initial:pack.pack(REV/'v2.6.4-dev.19',cache,source,digest,out)
        else:pack.pack(REV/'v2.6.4-dev.19',cache,source,digest,out,parent=parent,parent_sha=BASE,output_sha=lock['mpp'])
        verify_members(parent,out,members)
        with ZipFile(source) as a,ZipFile(out) as b:need(a.namelist()==b.namelist() and all(a.read(n)==b.read(n) for n in a.namelist()),'compression drift')
        result={'owners':owners,'members':members,'raw':digest,'mpp':sha(out)}
        need(initial or lock==result,'canonical output mismatch')
        print('CANDIDATE',json.dumps(result,sort_keys=True),flush=True)
        if initial:(HERE/'candidate.json').write_text(json.dumps(result,sort_keys=True,indent=2)+'\n')
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('parent',type=Path);p.add_argument('cache',type=Path);p.add_argument('out',type=Path);p.add_argument('--initial',action='store_true')
    a=p.parse_args();build(a.parent,a.cache,a.out,a.initial)
