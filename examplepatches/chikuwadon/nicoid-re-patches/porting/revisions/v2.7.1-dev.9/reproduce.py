"""Raise initial Shorts warm-up target to 100, at most five sequential followups."""
import argparse,json,shutil,sys,tempfile,importlib.util
from pathlib import Path
from zipfile import ZipFile
HERE=Path(__file__).resolve().parent;REV=HERE.parent;ROOT=REV.parents[1]
PREV=REV/'v2.7.1-dev.8';DEV7=REV/'v2.7.1-dev.7';VERSION='2.7.1-dev.9'
def module(name,path):
    spec=importlib.util.spec_from_file_location(name,path);m=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(path.parent))
    try:spec.loader.exec_module(m)
    finally:sys.path.pop(0)
    return m
base8=module('source278',PREV/'reproduce.py');base7=base8.base7;base6=base8.base6;base4=base8.base4
need,sha,run,census=base8.need,base8.sha,base8.run,base8.census
BASE,BYTES,OLD,KEYS,M,BAK,SM=base8.BASE,base8.BYTES,base8.OLD,base8.KEYS,base8.M,base8.BAK,base8.SM
prior,prev,base2,DEV2,DEV3,DEV4,DEV5,DEV6=base8.prior,base8.prev,base8.base2,base8.DEV2,base8.DEV3,base8.DEV4,base8.DEV5,base8.DEV6
inputs=base8.inputs;_previous_plan=base8.plan;_previous_overlays=base8.overlays
def reviewed():
    p=json.loads((HERE/'revision-plan.json').read_text())
    need(p['effective_changed']==['Le/e/a/ModernShorts;'] and not p['helper_add'] and not p['helper_remove'] and not p['source_sha256'],'unexpected source/type scope')
    need(len(p['patches'])==1 and p['patches'][0]['member']=='helper' and p['patches'][0]['owner']=='Le/e/a/ModernShorts;','unexpected patch')
    return p
def plan():
    p,old=_previous_plan();new=reviewed();p['java_replaced']=sorted(set(p['java_replaced'])|set(new['effective_changed']));return p,old
def apply_initial(roots,trees,work,cp):
    area=work/'initial-prefetch';area.mkdir();row=reviewed()['patches'][0];owner=row['owner']
    base6.canonicalize_overlap(roots,trees,area,{owner:[row]},cp)
    dst=trees['helper']/(owner[1:-1]+'.smali');need(dst.exists() and sha(dst)==row['before'],'previous effective owner drift')
    edited=area/'owner.smali';base4.apply_patch(dst,HERE/row['path'],edited);need(sha(edited)==row['after'],'prefetch output pin')
    a,b=base4.methods(dst.read_text()),base4.methods(edited.read_text());need(a.keys()==b.keys(),'prefetch method inventory')
    delta={k for k in a if a[k]!=b[k]};need(delta==set(row['methods']),'unreviewed method edits')
    for name,old,new in [('fillInitialHome','const/16 v0, 0x3c','const/16 v0, 0x64'),('lambda$9','const/4 p4, 0x3','const/4 p4, 0x5')]:
        method=next(k for k in delta if ' '+name+'(' in k)
        need(a[method].count(old)==1 and a[method].replace(old,new)==b[method],'unreviewed threshold edit')
    shutil.copyfile(edited,dst);return {owner}
_active_cache=None
def overlays(roots,trees,work,p):
    need(_active_cache is not None,'missing compiler cache')
    return _previous_overlays(roots,trees,work,p)|apply_initial(roots,trees,work,prior.ensure(_active_cache,full=False))
base4.VERSION=VERSION;base4.plan=plan;base4.shorts_overlays=overlays
def validate_revision(owners,members):
    accepted=json.loads((PREV/'candidate.json').read_text())
    need(members==accepted['members'] and owners.keys()==accepted['owners'].keys(),'unrelated payload')
    for key,old in accepted['owners'].items():
        new=owners[key];need(old.keys()==new.keys(),'unexpected owner/type inventory')
        changed={n for n in old if old[n]!=new[n]};want={prev.VER,'Le/e/a/ModernShorts;'} if key=='helper' else set()
        need(changed==want,'unreviewed effective owner change '+key+' '+str(sorted(changed^want)))
def raw(parent,cache,work,out):
    global _active_cache
    _active_cache=cache;base7._active_cache=cache;base6._active_cache=cache
    try:
        owners,members=base4.raw(parent,cache,work,out);validate_revision(owners,members);return owners,members
    finally:_active_cache=None;base7._active_cache=None;base6._active_cache=None
def verify_members(parent,candidate,expected):return base4.verify_members(parent,candidate,expected)
def build(parent,cache,out,initial=False):
    need(out.resolve()==out and not out.exists() and not out.is_relative_to(cache),'unsafe output')
    with tempfile.TemporaryDirectory(dir=out.parent) as d:
        area=Path(d);source=area/'current.raw.mpp';owners,members=raw(parent,cache,area,source);digest=sha(source)
        lock={} if initial else json.loads((HERE/'candidate.json').read_text())
        need(initial or (lock['owners']==owners and lock['members']==members and lock['raw']==digest),'unreviewed source')
        pack=module('pack279',REV/'v2.6.4-dev.19/reproduce.py')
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
