"""Current cumulative recipe: reuse reviewed dev.2 code and overlay targeted app-bar owners."""
import argparse,copy,importlib.util,json,os,re,shutil,sys,tempfile
from pathlib import Path
from zipfile import ZipFile
from collections import Counter
HERE=Path(__file__).resolve().parent;REV=HERE.parent;ROOT=REV.parents[1]
PREV=REV/'v2.7.1-dev.2';VERSION='2.7.1-dev.3'
def module(name,path):
    spec=importlib.util.spec_from_file_location(name,path);m=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(path.parent))
    try:spec.loader.exec_module(m)
    finally:sys.path.pop(0)
    return m
prior272=module('base272',PREV/'reproduce.py')
prior,prev=prior272.prior,prior272.prev
BASE,BYTES,OLD,KEYS,M,BAK,SM=prior272.BASE,prior272.BYTES,prior272.OLD,prior272.KEYS,prior272.M,prior272.BAK,prior272.SM
need,sha,run,census=prior272.need,prior272.sha,prior272.run,prior272.census
inputs=prior272.inputs
def plan():
    d=json.loads((HERE/'native-plan.json').read_text())
    need(d['stock_sha256']=='17fc6b46228af184437ade7e6f5573915bc655b86996307ff3270fdf35279cce','stock baseline')
    need(set(d['helper_add'])=={'Le/e/a/AppBarMotion273;'},'helper extension inventory')
    return d
def native_donor(tree,work,d):
    out=set()
    for row in d['owners']:
        typ=row['owner'];need(typ.startswith('Landroidx/appcompat/') and typ not in out,'new donor owner')
        rel=typ[1:-1]+'.smali';base=HERE/'native'/rel
        need(base.is_file() and sha(base)==row['original'],'unverified original native owner')
        patch=(HERE/row['patch']).resolve();need(patch.is_relative_to(HERE) and patch.is_file(),'unsafe native patch')
        changed=work/('native-'+str(len(out))+'.smali')
        run('patch','--batch','--forward','--silent','--fuzz=0','-o',changed,base,patch)
        need(sha(changed)==row['text_after'],'native patch result')
        old,new=base.read_text(),changed.read_text()
        # All fields, hierarchy, access flags, annotations and the declarations
        # of unmodified methods are preserved. The native method patcher copies
        # all supplied fields; retain them, but supply only the reviewed methods.
        regex=r'(?ms)^\.method [^\n]+\n.*?^\.end method\n?'
        def methods(s):
            chunks=re.findall(regex,s)
            return {b.splitlines()[0]:b for b in chunks}
        a,b=methods(old),methods(new)
        need(a.keys()==b.keys() and re.sub(regex,'',old)==re.sub(regex,'',new),'native ABI/fields changed')
        changed_signatures={k for k in a if a[k]!=b[k]}
        need(changed_signatures==set(row['methods']),'native method scope '+typ)
        # Supply the complete original field declarations, but only changed
        # method bodies. Other native methods remain in the verified stock.
        donor=new
        pos=0
        for sig in b:
            if sig not in changed_signatures:donor=donor.replace(b[sig],'',1)
        dest=tree/rel;dest.parent.mkdir(parents=True,exist_ok=True)
        need(not dest.exists(),'duplicate native source')
        dest.write_text(donor,encoding='utf-8');out.add(typ)
    return out
def prepare_sources(work):
    view=work/'source-view';view.mkdir()
    # Exact committed source, not the prior private MPP. New file ownership is
    # disjoint; historical revision directories remain immutable.
    for sub in ('java','compile-only','patches'):
        src=PREV/sub
        if src.is_dir():shutil.copytree(src,view/sub)
    for f in sorted((HERE/'java').rglob('*.java')):
        dest=view/'java'/f.relative_to(HERE/'java')
        need(not dest.exists(),'competing Java owner');dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(f,dest)
    return view
def raw(parent,cache,work,out):
    cp=prior.ensure(cache);roots=inputs(parent,work,cp)
    base={k:census(v[0]) for k,v in roots.items()}
    trees={k:work/('donor-'+k) for k in roots}
    for v in trees.values():v.mkdir()
    tool=work/'tool';tool.mkdir()
    run('java','-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',tool,REV/'v2.6.3-dev.9/OverlayDex9.java')
    p=plan();view=prepare_sources(work)
    # Compile the approved punctuation-fast-path comment search once.
    prior272.HERE=view
    sw=work/'comment-owner';sw.mkdir()
    compiled,abi=prior272.compile_search(cache,sw)
    decoded=prior272.decode(cache,sw,cp,compiled,abi)
    need(set(census(decoded))=={prev.OWNER,prev.NESTED},'approved search owner family')
    prior272.add_source_tree(decoded,trees,base,set(),{})
    need(sha(decoded/(prev.NESTED[1:-1]+'.smali'))==base['helper'][prev.NESTED],'approved nested ABI')
    for owner,old,new in [(prev.UI,'CommentSearch268;->ranges(', 'CommentSearch268;->commentRanges('),(prev.VER,'"'+OLD+'"','"'+VERSION+'"')]:
        rel=owner[1:-1]+'.smali';s=(roots['helper'][0]/rel).read_text()
        need(s.count(old)==1,'approved call/version anchor')
        dest=trees['helper']/rel;dest.parent.mkdir(parents=True,exist_ok=True);dest.write_text(s.replace(old,new))
    prior_plan=json.loads((PREV/'changes.json').read_text());seen=set()
    for row in prior_plan['patches']:
        key,owner,path,before=row['member'],row['owner'],row['path'],row['before']
        need(key in trees and owner in base[key] and owner not in seen,'inherited patch scope')
        seen.add(owner);rel=owner[1:-1]+'.smali';dest=trees[key]/rel
        source=dest if dest.exists() else roots[key][0]/rel
        need(sha(source)==before,'inherited patch input')
        patch=(PREV/path).resolve();need(patch.is_relative_to(PREV) and patch.is_file(),'inherited patch path')
        temp=work/('patch-'+str(len(seen))+'.smali')
        run('patch','--batch','--forward','--silent','--fuzz=0','-o',temp,source,patch)
        need(not row.get('after') or sha(temp)==row['after'],'inherited patch output')
        dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(temp,dest)
    cw=work/'new-java';cw.mkdir()
    compiled,abi,sup=prior272.compile_sources(roots,cache,cw)
    decoded=prior272.decode(cache,cw,cp,compiled,abi,(sup,))
    aliases={'Le/e/a/IconMotion265$2;':'Le/e/a/IconMotion265$0;',
             'Le/e/a/ControlChrome270$Tip$1;':'Le/e/a/ControlChrome270$Tip$0;'}
    ids=census(decoded)
    need(set(aliases)<=set(ids) and not set(aliases.values())&set(ids),'inherited synthetic numbering')
    for f in sorted(decoded.rglob('*.smali')):
        old=f.read_text();new=old
        for a,b in aliases.items():new=new.replace(a,b)
        if new!=old:f.write_text(new)
    for a,b in aliases.items():
        source=decoded/(a[1:-1]+'.smali');dest=decoded/(b[1:-1]+'.smali');source.rename(dest)
        need(sha(dest)==base['helper'][b],'synthetic body drift')
    added=set();prior272.add_source_tree(decoded,trees,base,added,{a:'helper' for a in p['helper_add']})
    need(added==set(p['helper_add']),'extension owner mismatch')
    native_added=native_donor(trees['native'],work,p)
    need(not native_added&set(base['native']),'native donor already present')
    changes={};pins={};oldlock=json.loads((PREV/'candidate.json').read_text())
    for k,t in trees.items():
        a=set(census(t))
        if not a:continue
        repl=a&set(base[k]);extra=a-repl
        need(extra==(added if k=='helper' else native_added if k=='native' else set()),'type scope '+k)
        area=work/('overlay-'+k);area.mkdir()
        changes[KEYS[k]]=prior.engine.dex_set(roots[k][1],roots[k][0],area,t,repl,extra,cp,tool)
        b=changes[KEYS[k]];need(int.from_bytes(b[88:92],'little')<=65536-8192,'method capacity '+k)
        result=census(area/'after')
        pins[k]={o:{'before':base[k].get(o),'after':result[o]} for o in sorted(a)}
        # Existing previously reviewed implementation must not drift.
        for o,item in oldlock['owners'].get(k,{}).items():
            if o==prev.VER:continue
            need(pins[k].get(o)==item,'inherited effective owner drift '+o)
    with ZipFile(parent) as src:
        # Register only new helper definitions in both loaders, never native
        # donors (these are already present in the supported original APK).
        reg=module('mandatory273',HERE/'registry_current.py')
        changes.update(reg.edit_registry(src,added,cache,work,cp,tool,run))
        prior272.material_pins().pin_material(src,changes,cache,work,cp,tool,run,PREV/'material-lock.json')
        mf=src.read(M);needle=('\r\nVersion: '+OLD+'\r\n').encode()
        need(mf.count(needle)==1,'manifest version')
        changes[M]=mf.replace(needle,('\r\nVersion: '+VERSION+'\r\n').encode())
        with ZipFile(out,'x') as dst:
            dst.comment=src.comment
            for i in src.infolist():dst.writestr(copy.copy(i),changes.get(i.filename,src.read(i)),compresslevel=9)
    return pins,sorted(changes)
def verify_members(parent,candidate,expected):
    p=plan()
    with ZipFile(parent) as a,ZipFile(candidate) as b:
        need(a.namelist()==b.namelist() and b.testzip() is None,'archive shape')
        need({n for n in a.namelist() if a.read(n)!=b.read(n)}==set(expected),'archive scope')
        need(b.read(M)==a.read(M).replace(('\r\nVersion: '+OLD+'\r\n').encode(),('\r\nVersion: '+VERSION+'\r\n').encode()),'manifest version only')
        ca=Counter(prior.bundle_definitions(a));cb=Counter(prior.bundle_definitions(b))
        new=set(p['helper_add'])|{n['owner'] for n in p['owners']}
        need(not ca-cb and set(cb-ca)==new and all(cb[n]==1 for n in new),'donor/runtime inventory')
def build(parent,cache,out,initial=False):
    need(out.resolve()==out and not out.exists() and not out.is_relative_to(cache),'unsafe output')
    with tempfile.TemporaryDirectory(dir=out.parent) as d:
        area=Path(d);source=area/'current.raw.mpp';owners,members=raw(parent,cache,area,source);digest=sha(source)
        lock={} if initial else json.loads((HERE/'candidate.json').read_text())
        need(initial or (lock['owners']==owners and lock['members']==members and lock['raw']==digest),'unreviewed source')
        pack=module('pack264',REV/'v2.6.4-dev.19/reproduce.py')
        if initial:pack.pack(REV/'v2.6.4-dev.19',cache,source,digest,out)
        else:pack.pack(REV/'v2.6.4-dev.19',cache,source,digest,out,parent=parent,parent_sha=BASE,output_sha=lock['mpp'])
        verify_members(parent,out,members)
        with ZipFile(source) as a,ZipFile(out) as b:need(a.namelist()==b.namelist() and all(a.read(n)==b.read(n) for n in a.namelist()),'compression drift')
        result=dict(owners=owners,members=members,raw=digest,mpp=sha(out))
        need(initial or result==lock,'candidate lock mismatch')
        print('CANDIDATE',json.dumps(result,sort_keys=True),flush=True)
        if initial:(HERE/'candidate.json').write_text(json.dumps(result,sort_keys=True,indent=2)+'\n')
if __name__=='__main__':
    ap=argparse.ArgumentParser();ap.add_argument('parent',type=Path);ap.add_argument('cache',type=Path);ap.add_argument('out',type=Path);ap.add_argument('--initial',action='store_true');a=ap.parse_args()
    build(a.parent,a.cache,a.out,a.initial)
