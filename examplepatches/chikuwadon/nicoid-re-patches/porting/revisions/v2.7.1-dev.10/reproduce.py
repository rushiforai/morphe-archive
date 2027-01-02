"""Extend shared glyph-only motion on verified interactive controls, without new types."""
import argparse,json,shutil,sys,tempfile,importlib.util
from pathlib import Path
from zipfile import ZipFile
HERE=Path(__file__).resolve().parent;REV=HERE.parent;ROOT=REV.parents[1]
PREV=REV/'v2.7.1-dev.9';DEV8=REV/'v2.7.1-dev.8';DEV7=REV/'v2.7.1-dev.7';DEV6=REV/'v2.7.1-dev.6';VERSION='2.7.1-dev.10'
def module(name,path):
    spec=importlib.util.spec_from_file_location(name,path);m=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(path.parent))
    try:spec.loader.exec_module(m)
    finally:sys.path.pop(0)
    return m
base9=module('source279',PREV/'reproduce.py');base7=base9.base7;base6=base7.base6;base4=base7.base4
need,sha,run,census=base7.need,base7.sha,base7.run,base7.census
BASE,BYTES,OLD,KEYS,M,BAK,SM=base7.BASE,base7.BYTES,base7.OLD,base7.KEYS,base7.M,base7.BAK,base7.SM
prior,prev,base2,DEV2,DEV3,DEV4,DEV5=base7.prior,base7.prev,base7.base2,base7.DEV2,base7.DEV3,base7.DEV4,base7.DEV5
inputs=base7.inputs;_previous_plan=base9.plan;_previous_overlays=base9.overlays
_SCOPE={'helper':{'Le/e/a/CatalogReorder98;','Le/e/a/SelectionD4;','Le/e/a/SelectionD4$Header;','Le/e/a/PlaylistCatalogD2;'},
        'material':{'Le/e/a/MyPageLayout298;'},'native':{'Le/e/a/v0;'}}
def reviewed():
    p=json.loads((HERE/'revision-plan.json').read_text())
    need(not p['helper_add'] and not p['helper_remove'] and not p['source_sha256'],'motion must not add classes')
    pairs={(k,n) for k,os in _SCOPE.items() for n in os}
    need(len(p['patches'])==len(pairs) and {(r['member'],r['owner']) for r in p['patches']}==pairs and
         set(p['effective_changed'])=={n for k,n in pairs},'unexpected motion scope')
    return p
def plan():
    p,old=_previous_plan();new=reviewed()
    p['java_replaced']=sorted(set(p['java_replaced'])|set(new['effective_changed']))
    return p,old
def apply_motion(roots,trees,work):
    used=set()
    for row in reviewed()['patches']:
        key,owner=row['member'],row['owner'];rel=owner[1:-1]+'.smali';dst=trees[key]/rel
        # These previously untouched owners are authored against the actual
        # public and dev effective byte-identical DEX; reject any surprise edit.
        src=roots[key][0]/rel;need(not dst.exists() and sha(src)==row['before'],'motion owner drift '+owner)
        patch=(HERE/row['path']).resolve();need(patch.is_relative_to(HERE) and patch.is_file(),'unsafe motion patch')
        edited=work/('motion-'+str(len(used))+'.smali');base4.apply_patch(src,patch,edited)
        need(sha(edited)==row['after'],'motion output hash '+owner)
        a,b=base4.methods(src.read_text()),base4.methods(edited.read_text())
        delta={k for k in a.keys()|b.keys() if a.get(k)!=b.get(k)}
        need(delta==set(row['methods']),'unreviewed method edits '+owner)
        dst.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(edited,dst);used.add(owner)
    return used
def overlays(roots,trees,work,p):
    return _previous_overlays(roots,trees,work,p)|apply_motion(roots,trees,work)
base4.VERSION=VERSION;base4.plan=plan;base4.shorts_overlays=overlays
def validate_revision(owners,members):
    accepted=json.loads((PREV/'candidate.json').read_text());p=reviewed()
    need(members==accepted['members'] and owners.keys()==accepted['owners'].keys(),'unreviewed payload scope')
    for key,old in accepted['owners'].items():
        new=owners[key];changes=set()
        for owner in old.keys()|new.keys():
            a,b=old.get(owner),new.get(owner)
            left=a['after'] if a else b['before'];right=b['after'] if b else a['before']
            if left!=right:changes.add(owner)
        want={row['owner'] for row in p['patches'] if row['member']==key}
        if key=='helper':want.add(prev.VER)
        need(changes==want,'unreviewed effective owner change '+key+' '+str(sorted(changes^want)))
        need(not any(new[n]['before'] is None for n in new.keys()-old.keys()),'unexpected added type')
        need(not any(old[n]['before'] is None for n in old.keys()-new.keys()),'unexpected removed type')
# The cumulative engine passes its historical lock explicitly. Redirect only that
# known reference; the full stable/JVM/Manager checks and fail-closed pins remain.
_original_pins=base2.material_pins
def current_pins():
    pins=_original_pins()
    original=pins.pin_material
    def pin_material(z,changes,cache,work,cp,tool,runner,lock_path):
        need(lock_path==DEV2/'material-lock.json','unexpected Material lock caller')
        return original(z,changes,cache,work,cp,tool,runner,HERE/'material-lock.json')
    pins.pin_material=pin_material
    return pins
base2.material_pins=current_pins
def raw(parent,cache,work,out,*,source_ownership=None):
    base9._active_cache=cache;base7._active_cache=cache;base6._active_cache=cache
    try:
        owners,members=base4.raw(parent,cache,work,out,source_ownership=source_ownership);validate_revision(owners,members);return owners,members
    finally:base9._active_cache=None;base7._active_cache=None;base6._active_cache=None
def verify_members(parent,candidate,expected):return base4.verify_members(parent,candidate,expected)
def build(parent,cache,out,initial=False):
    need(out.resolve()==out and not out.exists() and not out.is_relative_to(cache),'unsafe output')
    with tempfile.TemporaryDirectory(dir=out.parent) as d:
        area=Path(d);source=area/'current.raw.mpp';owners,members=raw(parent,cache,area,source);digest=sha(source)
        lock={} if initial else json.loads((HERE/'candidate.json').read_text())
        need(initial or (lock['owners']==owners and lock['members']==members and lock['raw']==digest),'unreviewed source')
        pack=module('pack2710',REV/'v2.6.4-dev.19/reproduce.py')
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
