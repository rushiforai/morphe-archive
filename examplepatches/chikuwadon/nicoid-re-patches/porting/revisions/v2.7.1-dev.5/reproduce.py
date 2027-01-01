"""Tune shared icon motion on the reviewed cumulative Shorts build."""
import argparse,copy,json,shutil,sys,tempfile
from pathlib import Path
from zipfile import ZipFile
HERE=Path(__file__).resolve().parent;REV=HERE.parent;ROOT=REV.parents[1]
PREV=REV/'v2.7.1-dev.4';VERSION='2.7.1-dev.5'
import importlib.util
def module(name,path):
    spec=importlib.util.spec_from_file_location(name,path);m=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(path.parent))
    try:spec.loader.exec_module(m)
    finally:sys.path.pop(0)
    return m
base4=module('source274',PREV/'reproduce.py')
need,sha,run,census=base4.need,base4.sha,base4.run,base4.census
BASE,BYTES,OLD,KEYS,M,BAK=base4.BASE,base4.BYTES,base4.OLD,base4.KEYS,base4.M,base4.BAK
prior,prev,base2,DEV2,DEV3=base4.prior,base4.prev,base4.base2,base4.DEV2,base4.DEV3
inputs=base4.inputs
_original_plan=base4.plan
_original_prepare=base4.prepare_sources
def motion_plan():
    p=json.loads((HERE/'motion-plan.json').read_text())
    allowed={'Le/e/a/IconMotion265;','Le/e/a/IconMotion265$Track;','Le/e/a/ControlChrome270;','Le/e/a/ControlChrome270$Glyph;'}
    changed=set(p['changed'])
    need(changed and changed<=allowed,'unreviewed motion owner')
    need(p['metadata_only']['owner']=='Le/e/a/IconMotion265$Track$1;','unknown metadata-only owner')
    actual={f.name:sha(f) for f in (HERE/'java/e/e/a').glob('*.java')}
    need(actual==p['source_sha256'] and set(actual)<={'IconMotion265.java','ControlChrome270.java'},'unreviewed motion source')
    return p
def plan():
    p,old=_original_plan()
    extra=motion_plan()
    p['java_replaced']=sorted(set(p['java_replaced'])|set(extra['changed'])|{extra['metadata_only']['owner']})
    return p,old
def prepare_sources(work):
    view=_original_prepare(work);motion_plan()
    for f in sorted((HERE/'java/e/e/a').glob('*.java')):
        dst=view/'java/e/e/a'/f.name
        need(dst.is_file(),'new class/source forbidden')
        shutil.copyfile(f,dst)
    return view
# Reuse the reviewed cumulative owner merge. Only the final version, approved
# existing Java owner scope and selected sources differ; no intermediate MPP.
base4.VERSION=VERSION;base4.plan=plan;base4.prepare_sources=prepare_sources
def validate_motion(owners,members,work):
    accepted=json.loads((PREV/'candidate.json').read_text());p=motion_plan()
    allowed=set(p['changed'])|{prev.VER};metadata=p['metadata_only'];typ=metadata['owner']
    need(members==accepted['members'],'unrelated payload scope')
    need(owners.keys()==accepted['owners'].keys(),'unrelated DEX payload')
    for key,old in accepted['owners'].items():
        new=owners[key]
        extra={typ} if key=='helper' else set()
        need(not old.keys()-new.keys() and new.keys()-old.keys()==extra,'motion owner inventory drift')
        changed={n for n in old if new[n]!=old[n]}
        want=allowed if key=='helper' else set()
        need(changed==want,'unreviewed effective motion change '+key+' '+str(sorted(changed)))
    # D8 records the exact overloaded enclosing method of the unchanged
    # animation listener. The whole class remains identical except this
    # metadata string. This is not a new type or another listener.
    rel=typ[1:-1]+'.smali';a=work/'before-helper'/rel;b=work/'overlay-helper/after'/rel
    prior=a.read_text();anchor='value = Le/e/a/IconMotion265$Track;->start(II)V'
    need(owners['helper'][typ]=={'before':metadata['before'],'after':metadata['after']} and
         sha(a)==metadata['before'] and sha(b)==metadata['after'] and prior.count(anchor)==1 and
         prior.replace(anchor,'value = Le/e/a/IconMotion265$Track;->start(IIZ)V')==b.read_text(),
         'anonymous listener metadata/body diverged')
def raw(parent,cache,work,out):
    owners,members=base4.raw(parent,cache,work,out)
    validate_motion(owners,members,work)
    return owners,members
def verify_members(parent,candidate,expected):return base4.verify_members(parent,candidate,expected)
def build(parent,cache,out,initial=False):
    need(out.resolve()==out and not out.exists() and not out.is_relative_to(cache),'unsafe output')
    with tempfile.TemporaryDirectory(dir=out.parent) as d:
        area=Path(d);source=area/'current.raw.mpp'
        owners,members=raw(parent,cache,area,source);digest=sha(source)
        lock={} if initial else json.loads((HERE/'candidate.json').read_text())
        need(initial or (lock['owners']==owners and lock['members']==members and lock['raw']==digest),'unreviewed source')
        pack=module('pack265',REV/'v2.6.4-dev.19/reproduce.py')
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
