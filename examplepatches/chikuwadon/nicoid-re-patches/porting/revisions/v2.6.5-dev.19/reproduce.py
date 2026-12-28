"""Private dev.19: exact cache completion and quality label overlays of verified dev.18.
Reuse the proven compile/D8 partition engine while preserving historical recipes.
"""
from pathlib import Path
from zipfile import ZipFile
import argparse,copy,importlib.util,json,os,sys,tempfile
HERE=Path(__file__).resolve().parent;REV=HERE.parent;ROOT=REV.parents[1]
PRE=REV/'v2.6.5-dev.13'
BASE='aced46d4b0a54e340253bec97c27ed87d6840956ecde96b19b7770e1ddb83a19'
OLD='2.6.5-dev.18';VERSION='2.6.5-dev.19'
def module(name,p):
    spec=importlib.util.spec_from_file_location(name,p);m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m);return m
oldpath=list(sys.path);sys.path.insert(0,str(PRE))
try:engine=module('dev13_compile_engine',PRE/'reproduce.py')
finally:sys.path[:]=oldpath
engine.HERE=HERE  # compiler inputs only; its PRE remains the reviewed dev.12 ABI utility
# Existing stock-owner methods now need exact delta overlays for true result callbacks.
# No material or Cast SDK donor below is treated as a new application class.
engine.PARTS=dict(engine.PARTS,native=engine.D)
need,sha,run,verify_delta=engine.need,engine.sha,engine.run,engine.verify_delta
def assemble(base,cache,work,output,lock,author=False):
    need(sha(base)==BASE,'wrong dev.18 parent')
    with ZipFile(base) as z:
        need(z.testzip() is None and len(set(z.namelist()))==len(z.namelist()),'invalid parent')
        old,inbytes,working,cp,cls,bins,abi,compiled=engine.compile_donor(cache,work,z,lock)
        plan=engine.plans(bins,working);need(not plan['native']['add'],'new stock/delta types forbidden');seed=module('seed19',HERE/'codeql_seed.py')
        if author:
            (HERE/'codeql-abi.json').write_text(json.dumps(seed.derive(abi,compiled),ensure_ascii=False,indent=2)+'\n')
            lock['parts']=plan;lock['added']=sorted(set().union(*(set(p['add']) for n,p in plan.items() if n!='native')))
        else:
            need(plan==lock['parts'],'unreviewed donor types');seed.verify(abi,compiled)
        changes={}
        for name,p in plan.items():
            if not p['replace'] and not p['add']:continue
            area=work/(name+'-work');area.mkdir()
            changes[engine.PARTS[name]]=engine.dex_set(inbytes[name],old[name],area,working[name],set(p['replace']),set(p['add']),cp,cls)
        if lock['added']:
            rr=module('registry19',HERE/'registry.py')
            changes.update(rr.registry(z,set(lock['added']),cache,work,cp,cls,run))
        if engine.T in changes:
            module('material_pins19',HERE/'material_pins.py').pins(z,changes,cache,work,cp,cls,run,lock,author)
        mf=z.read(engine.M);a=('\r\nVersion: '+OLD+'\r\n').encode()
        need(mf.count(a)==1,'wrong parent manifest')
        changes[engine.M]=mf.replace(a,('\r\nVersion: '+VERSION+'\r\n').encode())
        if author:lock['members']=sorted(changes)
        need(set(changes)==set(lock['members']),'unreviewed package delta')
        with ZipFile(output,'x') as t:
            t.comment=z.comment
            for i in z.infolist():t.writestr(copy.copy(i),changes[i.filename] if i.filename in changes else z.read(i.filename),compresslevel=9)
def reproduce(base,cache,out,lock):
    need(out!=base and not out.exists(),'refuse overwrite')
    with tempfile.TemporaryDirectory(dir=out.parent) as temp:
        work=Path(temp);raw=work/'new.mpp';final=work/'packed.mpp'
        assemble(base,cache,work,raw,lock)
        need(sha(raw)==lock['raw'],'raw candidate mismatch')
        # Run the current source's controller/ABI behavior before the exact archive is sealed.
        run(sys.executable,'-B',HERE/'test_compiled.py',work,cache)
        comp=REV/'v2.6.4-dev.19';module('pack19',comp/'reproduce.py').pack(comp,cache,raw,lock['raw'],final,parent=base,parent_sha=BASE,output_sha=lock['mpp'])
        need(sha(final)==lock['mpp'],'packed candidate mismatch')
        verify_delta(base,final,lock);os.replace(final,out)
if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for n in ('base','cache','output'):p.add_argument('--'+n,type=Path,required=True)
    a=p.parse_args();a.output.parent.mkdir(parents=True,exist_ok=True)
    reproduce(a.base.resolve(),a.cache.resolve(),a.output.resolve(),json.loads((HERE/'candidate.json').read_text()))
