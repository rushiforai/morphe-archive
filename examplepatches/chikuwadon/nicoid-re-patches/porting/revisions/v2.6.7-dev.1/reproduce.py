"""Build this candidate directly from the authenticated public v2.6.6 input.
Each independent feature declares complete class ownership. ABI projections
are compile-only; the overlay includes only reviewed actual code definitions.
"""
from pathlib import Path
import argparse
import concurrent.futures
import copy
import hashlib
import importlib.util
import io
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
from zipfile import ZipFile

HERE=Path(__file__).resolve().parent
REV=HERE.parent
ROOT=REV.parents[1]
BASE='e16c11e0c0f24728af828e295d265ae5c584ddf6afe7d4ab9606f0035b9d2063'
OLD='2.6.6'
VERSION='2.6.7-dev.1'
FEATURES=('comment','tls','series','menu')
KEYS={'helper':'nicoid/helpers.mpe','native':'nicoid/method-delta.dex','material':'nicoid/material-slider.mpe'}
M='META-INF/MANIFEST.MF'
REG='app/nicoid/patches/LegacyOkHttpPrune262'
BAK='com.android.tools.smali.baksmali.Main'
SM='com.android.tools.smali.smali.Main'

def module(name,path):
    spec=importlib.util.spec_from_file_location(name,path)
    m=importlib.util.module_from_spec(spec)
    sys.path.insert(0,str(path.parent))
    try: spec.loader.exec_module(m)
    finally: sys.path.pop(0)
    return m

engine=module('dex267',REV/'v2.6.5-dev.12/reproduce.py')
need,sha,run,census=engine.need,engine.sha,engine.run,engine.census

def ensure(cache,full=True):
    need(cache.resolve()==cache,'unsafe cache')
    pins=json.loads((REV/'v2.6.3-dev.4/inputs.json').read_text())
    names=sorted(k for k in pins if k.startswith('new/'))
    keys=names+['deps/ecj.jar','deps/api28.jar']+(['deps/r8.jar'] if full else [])
    def fetch(k):
        out=cache/k
        need(out.resolve()==out,'symlink in tool cache')
        out.parent.mkdir(parents=True,exist_ok=True)
        if not out.exists():
            with tempfile.TemporaryDirectory(dir=out.parent) as tmp:
                file=Path(tmp)/'download'
                run('curl','--disable','-fsSL','--proto','=https','--proto-redir','=https',
                    '--retry','2','--max-time','180','-o',file,pins[k]['url'])
                need(sha(file)==pins[k]['sha256'],'incorrect download '+k)
                os.replace(file,out)
        need(out.is_file() and sha(out)==pins[k]['sha256'],'unverified tool '+k)
    with concurrent.futures.ThreadPoolExecutor(4) as pool:list(pool.map(fetch,keys))
    return os.pathsep.join(str(cache/k) for k in names)

def unique(pairs):
    out=dict(pairs);need(len(out)==len(pairs),'duplicate owner JSON key');return out

def class_types(data):
    def u32(n):
        need(0<=n<=len(data)-4,'invalid DEX word');return int.from_bytes(data[n:n+4],'little')
    need(len(data)>=112 and data.startswith(b'dex\n') and u32(32)==len(data),'invalid DEX')
    def table(header,width):
        count,offset=u32(header),u32(header+4)
        need(count>0 and 112<=offset<=len(data)-count*width,'invalid DEX table')
        return count,offset
    ns,strings=table(56,4);nt,types=table(64,4);nc,classes=table(96,32)
    result=set()
    for i in range(nc):
        t=u32(classes+32*i);need(t<nt,'invalid class type')
        index=u32(types+4*t);need(index<ns,'invalid string id')
        p=u32(strings+4*index);need(112<=p<len(data),'invalid string location')
        for _ in range(5):
            need(p<len(data),'invalid string length')
            x=data[p];p+=1
            if x<128:break
        else:raise ValueError('invalid class string length')
        end=data.find(b'\0',p);need(end>=p,'unterminated descriptor')
        name=data[p:end].decode('ascii')
        need(name.startswith('L') and name.endswith(';') and name not in result,'invalid/duplicate definition')
        result.add(name)
    return result

def bundle_definitions(z,depth=0):
    need(depth<=4 and len(z.namelist())==len(set(z.namelist())),'invalid nested archive')
    for n in z.namelist():
        if not n.endswith(('.dex','.mpe','.zip','.jar','.apk')):continue
        data=z.read(n)
        if data.startswith(b'dex\n'):
            for typ in class_types(data):yield typ
        elif data.startswith(b'PK'):
            with ZipFile(io.BytesIO(data)) as nested:yield from bundle_definitions(nested,depth+1)

def plan():
    result={}
    seen=set()
    for feat in FEATURES:
        folder=HERE/feat
        mapping=json.loads((folder/'ownership.json').read_text(),object_pairs_hook=unique)
        need(set(mapping)<=set(KEYS),'unknown owner payload '+feat)
        result[feat]={}
        for key,mode in mapping.items():
            need(set(mode)=={'replace','add'},'invalid owner contract '+feat)
            result[feat][key]={}
            for op,items in mode.items():
                need(isinstance(items,list) and len(items)==len(set(items)),'duplicate owner declaration')
                for item in items:
                    need(isinstance(item,str) and re.fullmatch(r'L[A-Za-z0-9_$/]+;',item) and
                         item.startswith(('Le/e/a/','Lcom/sauzask/nicoid/')) and item not in seen,
                         'invalid or competing owner '+str(item))
                    seen.add(item)
                result[feat][key][op]=set(items)
    version='Le/e/a/PatchVersion237;'
    need(version not in seen,'feature owns reserved version')
    return result

def inputs(base,work,cp,keys):
    need(sha(base)==BASE,'wrong public parent')
    roots={}
    with ZipFile(base) as z:
        need(len(z.infolist())==154 and len(set(z.namelist()))==154 and z.testzip() is None,'parent archive')
        for key in sorted(keys):
            dex=work/(key+'.dex')
            blob=z.read(KEYS[key]);dex.write_bytes(blob)
            root=work/('before-'+key)
            api={'035':'23','037':'24','038':'26','039':'28'}[blob[4:7].decode()]
            run('java','-Xmx600m','-cp',cp,BAK,'d','-a',api,'-j','3',dex,'-o',root)
            roots[key]=(root,dex)
    return roots

def source_files(directory='java'):
    files=sorted(p for feat in FEATURES for p in (HERE/feat/directory).rglob('*.java'))
    need(all(p.resolve()==p and p.is_file() for p in files),'unsafe source path')
    return files

def make_abi(roots,work):
    # Preserve all owners from each DEX and reject conflicting definitions.
    abi=work/'abi';abi.mkdir();seen=set()
    for key in KEYS:
        if key not in roots:continue
        root=roots[key][0]
        for f in sorted(root.rglob('*.smali')):
            # OEM/SDK not needed for the app-owned compiler boundary.
            rel=f.relative_to(root)
            if rel.parts[:3] not in (('e','e','a'),('com','sauzask','nicoid')):continue
            dest=abi/rel
            if rel in seen:
                need(dest.read_bytes()==f.read_bytes(),'conflicting ABI ownership '+str(rel))
                continue
            seen.add(rel)
            dest.parent.mkdir(parents=True,exist_ok=True)
            os.link(f,dest)
    stub=work/'compiler-only.jar'
    run(sys.executable,'-B',REV/'v2.6.5-dev.12/compile_abi.py',ROOT/'porting/tools/helper_compile_stubs.py',abi,stub)
    return stub

def compile_sources(roots,work,cache,*,javac=None):
    paths=source_files()
    if not paths:return None,None
    stub=make_abi(roots,work)
    cp=[stub,cache/'deps/api28.jar']
    def compile_to(out,paths,classpath):
        command=[javac,'-source','8','-target','8'] if javac else ['java','-Xmx640m','-jar',cache/'deps/ecj.jar','-8','-nowarn']
        out.mkdir()
        run(*command,'-g:none','-encoding','UTF-8','-proc:none','-cp',os.pathsep.join(map(str,classpath)),'-d',out,*paths)
    supplements=source_files('compile-only')
    if supplements:
        out=work/'compile-supplemental'
        compile_to(out,supplements,cp)
        cp.insert(0,out)
    out=work/'compiled'
    compile_to(out,paths,cp)
    return out,stub

def raw(cache,base,work,out):
    cp=ensure(cache)
    plans=plan()
    declared_add=set().union(*(m['add'] for scopes in plans.values() for m in scopes.values()))
    with ZipFile(base) as original:
        need(declared_add.isdisjoint(bundle_definitions(original)),'new class conflicts with another baseline payload')
    # Use the complete three actual app owner ABIs when compiling Java.
    keys={k for f in plans.values() for k in f if f[k]['add'] or f[k]['replace']}|{'helper'}
    roots=inputs(base,work,cp,set(KEYS) if source_files() else sorted(keys))
    tool=work/'tool';tool.mkdir()
    run('java','-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',tool,
        REV/'v2.6.3-dev.9/OverlayDex9.java')
    donors={}
    wanted={k:{'replace':set(),'add':set()} for k in keys}
    all_before={k:census(r) for k,(r,d) in roots.items()}
    for k in keys:
        donor=work/('donor-'+k);donor.mkdir()
        donors[k]=donor
    declarations={}
    for feat,p in plans.items():
        declarations[feat]={k:donors[k] for k in p if k in donors}
        for k,scope in p.items():
            if k not in keys:continue
            before=all_before[k]
            need(scope['replace']<=set(before) and scope['add'].isdisjoint(before),'feature baseline class mismatch '+feat)
            for op,items in scope.items():wanted[k][op].update(items)
            for typ in scope['replace']:
                path=Path(typ[1:-1]+'.smali')
                dest=donors[k]/path;dest.parent.mkdir(parents=True,exist_ok=True)
                shutil.copyfile(roots[k][0]/path,dest)
        change=HERE/feat/'change.py'
        if change.exists():
            snapshot={k:census(d) for k,d in donors.items()}
            module('change267_'+feat,change).apply(declarations[feat])
            for k,d in donors.items():
                after=census(d)
                delta={typ for typ in set(after)|set(snapshot[k]) if after.get(typ)!=snapshot[k].get(typ)}
                scope=p.get(k,{'add':set(),'replace':set()})
                need(delta<=scope['add']|scope['replace'],'unowned source change '+feat)
    compiled,stub=compile_sources(roots,work,cache)
    if compiled:
        jar=work/'real-source.jar';engine.jar_folder(compiled,jar);d8=work/'d8';d8.mkdir()
        extras=['--classpath',work/'compile-supplemental'] if source_files('compile-only') else []
        run('java','-Xmx640m','-cp',cache/'deps/r8.jar','com.android.tools.r8.D8','--release',
            '--min-api','26','--lib',cache/'deps/api28.jar','--lib',
            Path(shutil.which('java')).resolve().parents[1],'--classpath',stub,*extras,'--output',d8,jar)
        decoded=work/'compiled-smali'
        run('java','-Xmx300m','-cp',cp,BAK,'d','-a','26','-j','1',d8/'classes.dex','-o',decoded)
        for p in decoded.rglob('*.smali'):
            t=engine.klass(p,decoded)
            owner=[k for k in wanted if t in wanted[k]['replace']|wanted[k]['add']]
            need(len(owner)==1,'unreviewed compiled class '+t)
            target=donors[owner[0]]/p.relative_to(decoded)
            if target.exists():
                old=all_before[owner[0]].get(t)
                need(old is not None and sha(target)==old,'Java/smali ownership collision '+t)
            target.parent.mkdir(parents=True,exist_ok=True)
            shutil.copyfile(p,target)
    version=Path('e/e/a/PatchVersion237.smali')
    code=(roots['helper'][0]/version).read_text()
    need(code.count('"'+OLD+'"')==1,'version literal')
    target=donors['helper']/version
    target.parent.mkdir(parents=True,exist_ok=True)
    target.write_text(code.replace('"'+OLD+'"','"'+VERSION+'"'))
    wanted['helper']['replace'].add('Le/e/a/PatchVersion237;')
    changes={}
    additions=set()
    for k in sorted(keys):
        scope=wanted[k];donor=donors[k];before=all_before[k]
        actual=census(donor)
        need(set(actual)==scope['replace']|scope['add'],'unexpected donor inventory '+k)
        need(all(actual[t]!=before[t] for t in scope['replace']),'unchanged declared owner '+k)
        area=work/('overlay-'+k);area.mkdir()
        changes[KEYS[k]]=engine.dex_set(roots[k][1],roots[k][0],area,donor,
                scope['replace'],scope['add'],cp,tool)
        # DEX method reference headroom and original bytes outside exact named classes.
        data=changes[KEYS[k]]
        need(int.from_bytes(data[88:92],'little')<=65536-8192,'method capacity '+k)
        additions.update(scope['add'])
        print(k,'replace',len(scope['replace']),'add',len(scope['add']))
    need(additions==declared_add,'missing declared added classes')
    with ZipFile(base) as z:
        if additions:changes.update(update_registry(z,additions,cache,work,cp,tool))
        if KEYS['material'] in changes:
            pin=module('payload267',HERE/'payload_pins.py').reviewed_material()
            changes.setdefault('classes.dex',z.read('classes.dex'))
            pin.pins(z,changes,cache,work,cp,tool,run)
        mf=z.read(M);old=b'\r\nVersion: 2.6.6\r\n'
        need(mf.count(old)==1,'version manifest')
        changes[M]=mf.replace(old,('\r\nVersion: '+VERSION+'\r\n').encode())
        need(set(changes)<=set(z.namelist()),'new unknown archive entry')
        with ZipFile(out,'x') as f:
            f.comment=z.comment
            for i in z.infolist():
                f.writestr(copy.copy(i),changes[i.filename] if i.filename in changes else z.read(i),compresslevel=9)
        with ZipFile(out) as f:
            from collections import Counter
            counts=Counter(t for t in bundle_definitions(f) if t in additions)
            need(set(counts)==additions and all(n==1 for n in counts.values()),'added class has duplicate or missing payload owner')
            need(set(changes)=={i for i in z.namelist() if f.read(i)!=z.read(i)},'unexpected raw changes')
    return changes.keys()
def update_registry(z,add,cache,work,cp,tool):
    # Both host paths' mandatory definitions grow by exactly the reviewed classes.
    return module('registry267',HERE/'registry_current.py').edit(z,add,cache,work,cp,tool,run)

def build(base,cache,output,initial=False):
    need(not output.exists() and output.resolve()==output,'refuse existing destination')
    with tempfile.TemporaryDirectory(dir=output.parent) as t:
        work=Path(t);source=work/'raw.mpp'
        raw(cache,base,work,source)
        digest=sha(source)
        lock=json.loads((HERE/'candidate.json').read_text()) if not initial else {}
        need(initial or digest==lock['raw'],'raw hash differs from reviewed candidate')
        pack=module('pack267',REV/'v2.6.4-dev.19/reproduce.py')
        # Reuse compressed blocks from the exact public parent. Initial digest is
        # established by the reference path, then normal builds must match it.
        if initial:pack.pack(REV/'v2.6.4-dev.19',cache,source,digest,output)
        else:pack.pack(REV/'v2.6.4-dev.19',cache,source,digest,output,
                parent=base,parent_sha=BASE,output_sha=lock['mpp'])
        print('raw',digest,'mpp',sha(output),output.stat().st_size)
        if not initial:need(sha(output)==lock['mpp'],'MPP digest differs from reviewed candidate')

if __name__=='__main__':
    p=argparse.ArgumentParser()
    for arg in ('base','cache','output'):p.add_argument('--'+arg,type=Path,required=True)
    p.add_argument('--initialize',action='store_true',help='local reference hash establishment only')
    a=p.parse_args();build(a.base.resolve(),a.cache.resolve(),a.output.absolute(),a.initialize)
