"""Merge independently reviewed Shorts list and playback corrections directly
from the stable public MPP, with all previous cumulative owners retained."""
import argparse,json,shutil,sys,tempfile,importlib.util,re
from collections import defaultdict
from pathlib import Path
from zipfile import ZipFile
HERE=Path(__file__).resolve().parent;REV=HERE.parent;ROOT=REV.parents[1]
PREV=REV/'v2.7.1-dev.5';DEV4=REV/'v2.7.1-dev.4';VERSION='2.7.1-dev.6'
def module(name,path):
    spec=importlib.util.spec_from_file_location(name,path);m=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(path.parent))
    try:spec.loader.exec_module(m)
    finally:sys.path.pop(0)
    return m
base5=module('source275',PREV/'reproduce.py');base4=base5.base4
need,sha,run,census=base4.need,base4.sha,base4.run,base4.census
BASE,BYTES,OLD,KEYS,M,BAK,SM=base4.BASE,base4.BYTES,base4.OLD,base4.KEYS,base4.M,base4.BAK,base4.SM
prior,prev,base2,DEV2,DEV3=base4.prior,base4.prev,base4.base2,base4.DEV2,base4.DEV3
inputs=base4.inputs;abi_roots=base4.abi_roots
_previous_plan=base5.plan;_previous_sources=base5.prepare_sources;_previous_overlays=base4.shorts_overlays
def reviewed():
    p=json.loads((HERE/'revision-plan.json').read_text())
    previous,_=_previous_plan()
    add,remove,change=map(set,(p['helper_add'],p['helper_remove'],p['effective_changed']))
    need(add.isdisjoint(previous['helper_add']) and remove<=set(previous['helper_add']),'new/remove extension owner collision')
    need(all(x.startswith('Le/e/a/Shorts') for x in add|remove),'Shorts extension only')
    need(all(x.startswith('Le/e/a/') for x in change),'helper owned only')
    need(add|remove<=change,'extension owner absent from scope')
    actual={f.relative_to(HERE/'java').as_posix():sha(f) for f in (HERE/'java').rglob('*.java')}
    need(actual==p['source_sha256'] and all(f.startswith('e/e/a/') for f in actual),'unreviewed Java source')
    for row in p['patches']:
        need(row['member']=='helper' and row['owner'] in change,'unreviewed patch owner')
    return p

def plan():
    p,old=_previous_plan();new=reviewed()
    p['helper_add']=sorted((set(p['helper_add'])|set(new['helper_add']))-set(new['helper_remove']))
    p['java_replaced']=sorted(set(p['java_replaced'])|set(new['effective_changed']))
    return p,old
def prepare_sources(work):
    view=_previous_sources(work);reviewed()
    for f in sorted((HERE/'java').rglob('*.java')):
        dst=view/'java'/f.relative_to(HERE/'java');dst.parent.mkdir(parents=True,exist_ok=True)
        shutil.copyfile(f,dst)
    return view

def canonicalize_overlap(roots,trees,work,rows,cp):
    # Earlier approved patches were authored against public source. New
    # corrections use effective installed DEX. Canonicalize only overlapping
    # existing owners once, not whole DEX or an intermediate MPP.
    area=work/'previous-short-owners';area.mkdir();source=area/'input';source.mkdir()
    expected={}
    for owner,items in sorted(rows.items()):
        rel=owner[1:-1]+'.smali';p=trees['helper']/rel
        pins={row['before'] for row in items};need(len(pins)==1,'inconsistent previous source '+owner)
        want=pins.pop()
        if not p.exists():need(sha(roots['helper'][0]/rel)==want,'public source drift '+owner);continue
        if sha(p)==want:continue
        dst=source/rel;dst.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(p,dst);expected[rel]=want
    if not expected:return
    dex=area/'owners.dex';after=area/'effective'
    run('java','-Xmx260m','-cp',cp,SM,'a','-a','26','-j','1',source,'-o',dex)
    run('java','-Xmx260m','-cp',cp,BAK,'d','-a','26','-j','1',dex,'-o',after)
    need(set(census(after))=={'L'+n[:-6]+';' for n in expected},'canonical subset owner mismatch')
    for rel,want in expected.items():
        p=after/rel;need(sha(p)==want,'prior effective code mismatch '+rel)
        shutil.copyfile(p,trees['helper']/rel)

def apply_revision(roots,trees,work,cp):
    grouped=defaultdict(list);p=reviewed()
    for row in p['patches']:grouped[row['owner']].append(row)
    canonicalize_overlap(roots,trees,work,grouped,cp)
    used=set()
    for owner,rows in sorted(grouped.items()):
        rel=owner[1:-1]+'.smali';dst=trees['helper']/rel
        src=dst if dst.exists() else roots['helper'][0]/rel
        text=src.read_text();original=base4.methods(text);seen=set();merged=text
        for i,row in enumerate(rows):
            need(sha(src)==row['before'],'revision input pin '+owner)
            patch=(HERE/row['path']).resolve();need(patch.is_relative_to(HERE) and patch.is_file(),'unsafe revision patch')
            edit=work/('revised-'+str(len(used))+'-'+str(i)+'.smali')
            base4.apply_patch(src,patch,edit);need(sha(edit)==row['after'],'revision output pin '+owner)
            body=edit.read_text()
            if len(rows)==1:merged=body;continue
            current=base4.methods(body);regex=r'(?ms)^\.method [^\n]+\n.*?^\.end method\n?'
            need(original.keys()==current.keys(),'simultaneous class structure edit '+owner)
            need(re.sub(regex,'',text)==re.sub(regex,'',body),'simultaneous field/metadata edit '+owner)
            delta={k for k in original if original[k]!=current[k]}
            need(delta and delta==set(row['methods']) and not delta&seen,'competing method changes '+owner)
            seen|=delta
            for k in delta:
                need(merged.count(original[k])==1,'original method anchor '+k)
                merged=merged.replace(original[k],current[k])
        dst.parent.mkdir(parents=True,exist_ok=True);dst.write_text(merged);used.add(owner)
        if sha(dst)==sha(roots['helper'][0]/rel):dst.unlink()
    return used
_active_cache=None
def overlays(roots,trees,work,p):
    need(_active_cache is not None,'missing reviewed compiler cache')
    old=_previous_overlays(roots,trees,work,p)
    return old|apply_revision(roots,trees,work,prior.ensure(_active_cache,full=False))
# Same cumulative build and registration/payload integrity; apply new
# method-disjoint edits to final source owners and recompile the Java helpers.
base4.VERSION=VERSION;base4.plan=plan;base4.prepare_sources=prepare_sources;base4.shorts_overlays=overlays
def validate_revision(owners,members):
    accepted=json.loads((PREV/'candidate.json').read_text());p=reviewed()
    need(members==accepted['members'],'unreviewed payload scope')
    need(owners.keys()==accepted['owners'].keys(),'unreviewed DEX payload')
    for key,old in accepted['owners'].items():
        new=owners[key];changes=set()
        for owner in old.keys()|new.keys():
            a,b=old.get(owner),new.get(owner)
            left=a['after'] if a else b['before'];right=b['after'] if b else a['before']
            if left!=right:changes.add(owner)
        want=(set(p['effective_changed'])|{prev.VER}) if key=='helper' else set()
        need(changes==want,'unreviewed effective owner change '+key+' '+str(sorted(changes^want)))
        if key=='helper':
            additions={n for n in new.keys()-old.keys() if new[n]['before'] is None}
            removals={n for n in old.keys()-new.keys() if old[n]['before'] is None}
            need(additions==set(p['helper_add']) and removals==set(p['helper_remove']),'extension type scope mismatch')
def raw(parent,cache,work,out):
    global _active_cache;_active_cache=cache
    try:
        owners,members=base4.raw(parent,cache,work,out)
        validate_revision(owners,members)
        return owners,members
    finally:_active_cache=None
def verify_members(parent,candidate,expected):return base4.verify_members(parent,candidate,expected)
def build(parent,cache,out,initial=False):
    need(out.resolve()==out and not out.exists() and not out.is_relative_to(cache),'unsafe output')
    with tempfile.TemporaryDirectory(dir=out.parent) as d:
        area=Path(d);source=area/'current.raw.mpp'
        owners,members=raw(parent,cache,area,source);digest=sha(source)
        lock={} if initial else json.loads((HERE/'candidate.json').read_text())
        need(initial or (lock['owners']==owners and lock['members']==members and lock['raw']==digest),'unreviewed source')
        pack=module('pack276',REV/'v2.6.4-dev.19/reproduce.py')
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
