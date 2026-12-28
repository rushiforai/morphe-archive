"""Rebuild the exact dev.11 intermediate from dev.9 using the two historical recipes once.

Their class-owner sets are disjoint. Preserve both original validators, compare the complete
output census, then require the original dev.11 raw AND canonical pins. Never treat this as a
substitute for a separate full historical replay when a historical input has changed.
"""
from contextlib import contextmanager
import copy, hashlib, importlib, importlib.util, json, os, shutil, sys, tempfile
from pathlib import Path
from zipfile import ZipFile

REV=Path(__file__).resolve().parents[2]/'revisions'

# This digest is of eight archived *recipe text files*, solely a CI optimization
# guard. No Android app or installed Patcher/compiler is validated by this digest.
FROZEN='43513421ba9baf1f3677946ed4cde6ff03883338e2e1d51a5d7f09d3e2d873fb'
def eligible(revisions=REV):
    h=hashlib.sha256()
    try:
        for n in (10,11):
            for k in ('change.py','reproduce.py','test_changes.py','candidate.json'):
                b=(revisions/('v2.6.5-dev.'+str(n))/k).read_bytes()
                h.update(len(b).to_bytes(4,'big'));h.update(b)
    except OSError:return False
    return __debug__ and h.hexdigest()==FROZEN

@contextmanager
def stage(n):
    # Historical recipes use unqualified module names: scope the module namespace
    # so dev.10 and dev.11 run their own original change and verification functions.
    paths=sys.path[:]; modules={k:sys.modules.pop(k,None) for k in ('change','test_changes','reproduce')}
    sys.path.insert(0,str(REV/('v2.6.5-dev.'+str(n))))
    try: yield importlib.import_module('reproduce')
    finally:
        sys.path[:]=paths
        for k,v in modules.items():
            sys.modules.pop(k,None)
            if v is not None:sys.modules[k]=v

def compact(base,cache,output):
    if not eligible():raise ValueError('historical recipe changed: use sequential replay')
    with stage(10) as x,stage(11) as y:
        need=y.need
        need(not output.exists() and output!=base,'refusing overwrite')
        need(x.sha(base)==x.PARENT,'expected canonical dev.9')
        need(not x.TYPES & y.TYPES,'non-independent stage owners')
        need(y.PARENT==json.loads((x.HERE/'candidate.json').read_text())['mpp'],'previous recipe linkage')
        lock=json.loads((y.HERE/'candidate.json').read_text());cp,ecj=y.tools(cache)
        with tempfile.TemporaryDirectory(dir=output.parent) as d, ZipFile(base) as z:
            t=Path(d);old=t/'old';new=t/'new';sm=t/'donor';orig=t/'old.dex';donor=t/'donor.dex';updated=t/'out.dex'
            need(z.testzip() is None and len(z.namelist())==len(set(z.namelist())),'invalid dev.9')
            orig.write_bytes(z.read(y.HELPER))
            y.run('java','-Xmx768m','-cp',cp,y.BAK,'disassemble','-a','28','-j','4',orig,'-o',old)
            expected={'e/e/a/'+n+'.smali' for n in x.OWNED+y.OWNED}
            for k in sorted(expected):
                target=sm/k;target.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(old/k,target)
            for module in (x,y):module.change(sm/'e/e/a')
            y.run('java','-Xmx384m','-cp',cp,y.SMALI,'assemble','-a','28','-j','1','-o',donor,sm)
            cls=t/'tool';cls.mkdir()
            y.run('java','-jar',ecj,'-17','-nowarn','-proc:none','-cp',cp,'-d',cls,REV/'v2.6.3-dev.9/OverlayDex9.java')
            plan=t/'plan.tsv';plan.write_text(''.join(n+'\treplace\n' for n in sorted(x.TYPES|y.TYPES)))
            y.run('java','-Xmx1024m','-cp',str(cls)+os.pathsep+cp,'OverlayDex9','28',orig,donor,plan,updated)
            y.run('java','-Xmx768m','-cp',cp,y.BAK,'disassemble','-a','28','-j','4',updated,'-o',new)
            a,b=y.census(old),y.census(new);need(len(a)==3814 and a.keys()==b.keys(),'helper inventory')
            need({n for n in a if a[n]!=b[n]}==expected,'unexpected helper changes')
            for module in (x,y):module.verify(new/'e/e/a',old/'e/e/a')
            m=z.read(y.MANIFEST);needle=b'\r\nVersion: 2.6.5-dev.9\r\n'
            need(m.count(needle)==1,'unexpected manifest')
            changes={y.HELPER:updated.read_bytes(),y.MANIFEST:m.replace(needle,b'\r\nVersion: 2.6.5-dev.11\r\n')}
            raw=t/'raw.mpp';result=t/'final.mpp'
            with ZipFile(raw,'w') as dest:
                dest.comment=z.comment
                for i in z.infolist():
                    n=i.filename;dest.writestr(copy.copy(i),changes[n] if n in changes else z.read(i),compresslevel=9)
            y.validate(base,raw);need(y.sha(raw)==lock['raw'],'dev.11 raw byte proof failed')
            folder=REV/'v2.6.4-dev.19'
            sp=importlib.util.spec_from_file_location('compress264',folder/'reproduce.py')
            pack=importlib.util.module_from_spec(sp);sp.loader.exec_module(pack)
            pack.pack(folder,cache,raw,lock['raw'],result,parent=base,parent_sha=x.PARENT,output_sha=lock['mpp'])
            y.validate(base,result);need(y.sha(result)==lock['mpp'],'dev.11 canonical byte proof failed')
            os.replace(result,output)
        print('dev.9 -> dev.11: exact archived data and both original changed-class verification functions passed')

if __name__=='__main__':
    if sys.argv[1:]==['--eligible']:sys.exit(0 if eligible() else 1)
    compact(*(Path(n).resolve() for n in sys.argv[1:]))
