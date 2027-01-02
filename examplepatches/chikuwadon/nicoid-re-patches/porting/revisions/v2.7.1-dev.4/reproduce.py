"""Cumulative Shorts UI redesign from the public stable; isolated owner merge."""
import argparse,copy,hashlib,importlib.util,json,os,re,shutil,sys,tempfile
from pathlib import Path
from collections import Counter,defaultdict
from zipfile import ZipFile
HERE=Path(__file__).resolve().parent;REV=HERE.parent;ROOT=REV.parents[1]
DEV3=REV/'v2.7.1-dev.3';DEV2=REV/'v2.7.1-dev.2';VERSION='2.7.1-dev.4'
def module(name,path):
    spec=importlib.util.spec_from_file_location(name,path);obj=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(path.parent))
    try:spec.loader.exec_module(obj)
    finally:sys.path.pop(0)
    return obj
base3=module('source273',DEV3/'reproduce.py');base2=base3.prior272
prior,prev=base3.prior,base3.prev
BASE,BYTES,OLD,KEYS,M,BAK,SM=base3.BASE,base3.BYTES,base3.OLD,base3.KEYS,base3.M,base3.BAK,base3.SM
need,sha,run,census=base3.need,base3.sha,base3.run,base3.census
inputs=base3.inputs
def plan():
    d=json.loads((HERE/'shorts-plan.json').read_text())
    old=base3.plan()
    need(set(d['helper_add']).isdisjoint(old['helper_add']),'competing new helper')
    need(all(n.startswith(('Le/e/a/ShortsCard274','Le/e/a/ShortsChrome274')) for n in d['helper_add']),'unknown helper owner')
    need(set(d['java_replaced'])<={'Le/e/a/ControlChrome270;','Le/e/a/ControlChrome270$Glyph;'},'unreviewed existing Java replacement')
    return d,old
def prepare_sources(work):
    view=base3.prepare_sources(work)
    for directory in ('java','compile-only'):
        for f in sorted((HERE/directory).rglob('*.java')):
            rel=f.relative_to(HERE/directory);dst=view/directory/rel
            need(not dst.exists() or (directory=='java' and rel.as_posix()=='e/e/a/ControlChrome270.java'),'competing Java source '+str(rel))
            dst.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(f,dst)
    return view
def apply_patch(src,patch,dest):
    need(patch.is_file(),'missing reviewed patch')
    run('patch','--batch','--forward','--silent','--fuzz=0','-o',dest,src,patch)
def methods(s):
    chunks=re.findall(r'(?ms)^\.method [^\n]+\n.*?^\.end method\n?',s)
    return {x.splitlines()[0]:x for x in chunks}
def shorts_overlays(roots,trees,work,p):
    grouped=defaultdict(list)
    for row in p['patches']:
        key,owner=row['member'],row['owner']
        need(key=='helper' and owner.startswith('Le/e/a/'),'Shorts app-owned helper only')
        grouped[(key,owner)].append(row)
    used=set()
    for (key,owner),rows in sorted(grouped.items()):
        rel=owner[1:-1]+'.smali'
        origin=roots[key][0]/rel;dest=trees[key]/rel
        need(origin.is_file() and not dest.exists(),'competing inherited Shorts owner')
        text=origin.read_text();om=methods(text);merged=text;seen=set()
        for index,row in enumerate(rows):
            need(sha(origin)==row['before'],'Shorts patch input '+owner)
            patch=(HERE/row['path']).resolve();need(patch.is_relative_to(HERE),'patch escaped')
            edited=work/('shorts-'+str(len(used))+'-'+str(index)+'.smali')
            apply_patch(origin,patch,edited)
            need(sha(edited)==row['after'],'Shorts patch output '+owner)
            body=edited.read_text();nm=methods(body)
            if len(rows)==1:
                merged=body;continue
            # Multiple independent method patches may target a single owner.
            # Merge only disjoint method bodies with identical original class header.
            need(om.keys()==nm.keys(),'multipart owner method declarations differ')
            regex=r'(?ms)^\.method [^\n]+\n.*?^\.end method\n?'
            need(re.sub(regex,'',text)==re.sub(regex,'',body),'multipart owner fields differ')
            delta={k for k in om if om[k]!=nm[k]}
            need(delta and not delta&seen and delta==set(row['methods']),'competing Shorts method ownership')
            seen|=delta
            for k in delta:
                need(merged.count(om[k])==1,'original method anchor')
                merged=merged.replace(om[k],nm[k])
        dest.parent.mkdir(parents=True,exist_ok=True);dest.write_text(merged);used.add(owner)
    return used
def abi_roots(roots,trees,work):
    # App-owned ABI shares exact inherited smali; only actual changed method
    # declarations are overlaid so new Java helpers can target new factories.
    root=work/'compile-abi-roots';root.mkdir();result={}
    for key,(src,dex) in roots.items():
        dest=root/key;shutil.copytree(src,dest,copy_function=os.link)
        for f in trees[key].rglob('*.smali'):
            out=dest/f.relative_to(trees[key]);out.parent.mkdir(parents=True,exist_ok=True)
            if out.exists():out.unlink()
            shutil.copyfile(f,out)
        result[key]=(dest,dex)
    return result
def normalize_synthetics(decoded,base):
    ids=census(decoded);aliases={}
    for dest in ('Le/e/a/IconMotion265$0;','Le/e/a/ControlChrome270$Tip$0;'):
        prefix=dest[:-2]
        matches=[]
        for current in ids:
            if not re.fullmatch(re.escape(prefix)+r'[0-9]+;',current):continue
            f=decoded/(current[1:-1]+'.smali')
            normalized=f.read_text().replace(current,dest)
            if hashlib.sha256(normalized.encode()).hexdigest()==base['helper'][dest]:matches.append(current)
        need(len(matches)==1,'could not identify identical inherited synthetic '+dest)
        current=matches[0]
        if current!=dest:need(dest not in ids,'synthetic target collision');aliases[current]=dest
    for f in sorted(decoded.rglob('*.smali')):
        old=f.read_text();new=old
        for a,b in aliases.items():new=new.replace(a,b)
        if new!=old:f.write_text(new)
    for a,b in aliases.items():
        src=decoded/(a[1:-1]+'.smali');dst=decoded/(b[1:-1]+'.smali');src.rename(dst)
        need(sha(dst)==base['helper'][b],'synthetic body drift')
def raw(parent,cache,work,out,*,source_ownership=None):
    cp=prior.ensure(cache);roots=inputs(parent,work,cp)
    base={k:census(v[0]) for k,v in roots.items()}
    trees={k:work/('donor-'+k) for k in roots}
    for v in trees.values():v.mkdir()
    tool=work/'tool';tool.mkdir()
    run('java','-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',tool,REV/'v2.6.3-dev.9/OverlayDex9.java')
    p,native_plan=plan();view=prepare_sources(work);base2.HERE=view
    sw=work/'comment-owner';sw.mkdir()
    if source_ownership is None:
        compiled,abi=base2.compile_search(cache,sw)
    else:
        compiled,abi=source_ownership.compile_search(base2,cache,sw,source_view=view)
    decoded=base2.decode(cache,sw,cp,compiled,abi)
    if source_ownership is not None:
        source_ownership.verify_generated(decoded,roots)
    need(set(census(decoded))=={prev.OWNER,prev.NESTED},'approved search owner family')
    base2.add_source_tree(decoded,trees,base,set(),{})
    need(sha(decoded/(prev.NESTED[1:-1]+'.smali'))==base['helper'][prev.NESTED],'approved nested ABI')
    for owner,old,new in [(prev.UI,'CommentSearch268;->ranges(', 'CommentSearch268;->commentRanges('),(prev.VER,'"'+OLD+'"','"'+VERSION+'"')]:
        rel=owner[1:-1]+'.smali';s=(roots['helper'][0]/rel).read_text();need(s.count(old)==1,'approved call/version anchor')
        dest=trees['helper']/rel;dest.parent.mkdir(parents=True,exist_ok=True);dest.write_text(s.replace(old,new))
    inherited=json.loads((DEV2/'changes.json').read_text());seen=set()
    for row in inherited['patches']:
        key,owner,path,before=row['member'],row['owner'],row['path'],row['before']
        need(key in trees and owner in base[key] and owner not in seen,'inherited patch scope')
        seen.add(owner);rel=owner[1:-1]+'.smali';dest=trees[key]/rel;src=dest if dest.exists() else roots[key][0]/rel
        need(sha(src)==before,'inherited patch input')
        patch=(DEV2/path).resolve();need(patch.is_relative_to(DEV2),'inherited patch path')
        temp=work/('patch-'+str(len(seen))+'.smali');apply_patch(src,patch,temp)
        need(not row.get('after') or sha(temp)==row['after'],'inherited patch output')
        dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(temp,dest)
    shortcuts=shorts_overlays(roots,trees,work,p)
    cw=work/'new-java';cw.mkdir()
    compiled,abi,sup=base2.compile_sources(abi_roots(roots,trees,work),cache,cw)
    decoded=base2.decode(cache,cw,cp,compiled,abi,(sup,));normalize_synthetics(decoded,base)
    expected_add=set(native_plan['helper_add'])|set(p['helper_add']);added=set()
    base2.add_source_tree(decoded,trees,base,added,{a:'helper' for a in expected_add})
    need(added==expected_add,'extension owner mismatch')
    native_added=base3.native_donor(trees['native'],work,native_plan)
    if source_ownership is not None:
        source_ownership.verify_donors(trees)
    changes={};pins={};oldlock=json.loads((DEV3/'candidate.json').read_text())
    allowed=shortcuts|set(p['java_replaced'])|{prev.VER}
    for k,t in trees.items():
        a=set(census(t))
        if not a:continue
        repl=a&set(base[k]);extra=a-repl
        need(extra==(added if k=='helper' else native_added if k=='native' else set()),'type scope '+k)
        area=work/('overlay-'+k);area.mkdir()
        changes[KEYS[k]]=prior.engine.dex_set(roots[k][1],roots[k][0],area,t,repl,extra,cp,tool)
        b=changes[KEYS[k]];need(int.from_bytes(b[88:92],'little')<=65536-8192,'method capacity '+k)
        result=census(area/'after');pins[k]={o:{'before':base[k].get(o),'after':result[o]} for o in sorted(a)}
        for o,item in oldlock['owners'].get(k,{}).items():
            if o not in allowed:need(pins[k].get(o)==item,'inherited effective owner drift '+o)
    if source_ownership is not None:
        source_ownership.verify_final(work)
    with ZipFile(parent) as src:
        reg=module('mandatory274',DEV3/'registry_current.py');changes.update(reg.edit_registry(src,added,cache,work,cp,tool,run))
        base2.material_pins().pin_material(src,changes,cache,work,cp,tool,run,DEV2/'material-lock.json')
        mf=src.read(M);needle=('\r\nVersion: '+OLD+'\r\n').encode();need(mf.count(needle)==1,'manifest version')
        changes[M]=mf.replace(needle,('\r\nVersion: '+VERSION+'\r\n').encode())
        with ZipFile(out,'x') as dst:
            dst.comment=src.comment
            for i in src.infolist():dst.writestr(copy.copy(i),changes.get(i.filename,src.read(i)),compresslevel=9)
    return pins,sorted(changes)
def verify_members(parent,candidate,expected):
    p,native=plan()
    with ZipFile(parent) as a,ZipFile(candidate) as b:
        need(a.namelist()==b.namelist() and b.testzip() is None,'archive shape')
        need({n for n in a.namelist() if a.read(n)!=b.read(n)}==set(expected),'archive scope')
        need(b.read(M)==a.read(M).replace(('\r\nVersion: '+OLD+'\r\n').encode(),('\r\nVersion: '+VERSION+'\r\n').encode()),'manifest version only')
        ca=Counter(prior.bundle_definitions(a));cb=Counter(prior.bundle_definitions(b))
        new=set(native['helper_add'])|set(p['helper_add'])|{n['owner'] for n in native['owners']}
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
    p=argparse.ArgumentParser();p.add_argument('parent',type=Path);p.add_argument('cache',type=Path);p.add_argument('out',type=Path);p.add_argument('--initial',action='store_true');a=p.parse_args()
    build(a.parent,a.cache,a.out,a.initial)
