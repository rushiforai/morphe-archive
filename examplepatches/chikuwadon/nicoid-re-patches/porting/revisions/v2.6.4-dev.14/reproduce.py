"""Reproduce the private dev.14 from the exact reviewed dev.13; never publish."""
import argparse, copy, io, importlib.util, json, os, re, shutil, sys, tempfile
from pathlib import Path
from zipfile import ZipFile
from types import SimpleNamespace
from concurrent.futures import ThreadPoolExecutor
from registry314 import build_registry
HERE=Path(__file__).resolve().parent
PREVIOUS=HERE.parent/'v2.6.4-dev.13'
BASE=HERE.parent/'v2.6.4-dev.10'
VERSION='2.6.4-dev.14'
PARENT='b38febaa9dec333c40d988fc9caacbcc33336f86f0112c3673d94d762cda5782'
H='nicoid/helpers.mpe'
M='nicoid/material-slider.mpe'
D='nicoid/method-delta.dex'
X='nicoid/helpers-media3.mpe'
Z='nicoid/cast-sdk.zip!sdk-3.dex'
Z0='nicoid/cast-sdk.zip!entrypoints.dex'
MANIFEST='META-INF/MANIFEST.MF'
DISPLAY='Le/e/a/PatchVersion237;'
DIRS={(H,'replace'):'deltas',(H,'add'):'additions',(M,'replace'):'material-deltas',
      (D,'replace'):'method-deltas',(X,'replace'):'media-deltas',(Z,'replace'):'cast-sdk3-deltas',(Z0,'replace'):'cast-entrypoint-deltas'}
LANES=('loading','auth','creator')
spec=importlib.util.spec_from_file_location('candidate314_engine',BASE/'reproduce.py')
build=importlib.util.module_from_spec(spec)
sys.path.insert(0,str(BASE))
try:spec.loader.exec_module(build)
finally:sys.path.pop(0)
need, sha, run, java, tools=build.need,build.sha,build.run,build.java,build.tools
def overlay_plan():
    plan=json.loads((HERE/'overlays.json').read_text())
    seen=set();files=set()
    for it in plan:
        need(set(it)=={'payload','type','kind','path','sha256','definition_sha256','parent_sha256'},'overlay shape')
        typ=it['type'];p=Path(it['path']);kind=it['kind'];pay=it['payload']
        need(re.fullmatch(r'L(?:[A-Za-z0-9_$]+/)+[A-Za-z0-9_$]+;',typ) and typ!=DISPLAY and typ not in seen,'descriptor scope')
        d=DIRS[pay,kind]; ext='.smali' if kind=='add' else '.json'
        need(p.parts[0] in LANES and p.parts[1]==d and tuple(p.parts[2:])==tuple(Path(typ[1:-1]+ext).parts),'path/type mismatch')
        need(sha(HERE/p)==it['sha256'] and re.fullmatch('[a-f0-9]{64}',it['definition_sha256']),'overlay hash')
        need(it['parent_sha256'] is None if kind=='add' else bool(re.fullmatch('[a-f0-9]{64}',it['parent_sha256'])),'parent hash')
        seen.add(typ);files.add(p)
    real={p.relative_to(HERE) for lane in LANES for folder in DIRS.values() for p in (HERE/lane/folder).rglob('*') if p.is_file() and p.suffix in ('.smali','.json')}
    need(files==real and {it['type'] for it in plan if it['kind']=='add'}=={'Le/e/a/LoadingMotion314;','Le/e/a/UploaderResolve314;'},'unreviewed overlay additions/files')
    return sorted(plan,key=lambda it:it['type'])
def verified_parent(cache):
    cache.mkdir(parents=True,exist_ok=True)
    p=cache/'verified-2.6.4-dev.13.mpp'
    if not p.is_file() or sha(p)!=PARENT:
        with tempfile.TemporaryDirectory(dir=cache) as tmp:
            out=Path(tmp)/'parent.mpp'
            run(sys.executable,'-B',PREVIOUS/'reproduce.py','--cache',cache,'--output',out)
            need(sha(out)==PARENT,'parent reproduction')
            os.replace(out,p)
    return p
def payload(src,items,name,cp,classes,tmp):
    if not items and name!=H:return src.read(name)
    d=tmp/{H:'helper',M:'material',D:'native',X:'media',Z:'cast3',Z0:'castEntry'}[name];d.mkdir()
    old=src.read(name); original=d/'before.dex';original.write_bytes(old)
    tree=d/'tree';types={it['type'] for it in items if it['kind']=='replace'}
    if name==H:types.add(DISPLAY)
    if types:
        java(400,'-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes',','.join(sorted(types)),original,'-o',tree)
        need(tools.inventory(tree)==types,'parent scopes')
    for it in items:
        p=tools.smali_path(tree,it['type'])
        if it['kind']=='replace':
            need(sha(p)==it['parent_sha256'],'parent definition mismatch '+it['type'])
            build.prev.prev.apply_splices(p,HERE/it['path'])
        else:
            need(not p.exists(),'new type exists')
            p.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(HERE/it['path'],p)
        need(sha(p)==it['definition_sha256'],'definition hash mismatch '+it['type'])
    entries=[(it['type'],it['kind']) for it in items]
    if name==H:
        p=tools.smali_path(tree,DISPLAY);s=p.read_text()
        need(s.count('"2.6.4-dev.13"')==1,'version display');p.write_text(s.replace('"2.6.4-dev.13"','"'+VERSION+'"'))
        entries.append((DISPLAY,'replace'))
    need(tools.inventory(tree)=={t for t,_ in entries},'donor scopes')
    donor=d/'donor.dex';after=d/'after.dex';tsv=d/'plan.tsv'
    tsv.write_text(''.join(t+'\t'+mode+'\n' for t,mode in sorted(entries)))
    java(350,'-cp',cp,'com.android.tools.smali.smali.Main','a','-a','28','-j','1',tree,'-o',donor)
    java(600 if name==H else 450,'-cp',str(classes)+os.pathsep+cp,'OverlayDex9','28',original,donor,tsv,after)
    data=after.read_bytes()
    need(data[:8]==old[:8]==b'dex\n039\0','payload DEX format')
    refs=int.from_bytes(data[88:92],'little')
    need(refs<=65536-(8192 if name==H else 0),'DEX reserve')
    need(int.from_bytes(data[96:100],'little')==int.from_bytes(old[96:100],'little')+sum(i['kind']=='add' for i in items),'classes count')
    return data
def assemble(base,cache,tmp,out):
    need(sha(base)==PARENT,'parent digest');plan=overlay_plan()
    pins=json.loads((HERE.parent/'v2.6.3-dev.4/inputs.json').read_text());pins={k:v for k,v in pins.items() if k.startswith('new/') or k=='deps/ecj.jar'}
    with ThreadPoolExecutor(max_workers=4) as pool:list(pool.map(tools.previous.fetch,[(cache/k,v) for k,v in pins.items()]))
    cp=os.pathsep.join(str(cache/k) for k in pins if k.startswith('new/'))
    classes=tmp/'classes';classes.mkdir()
    java(170,'-jar',cache/'deps/ecj.jar','-17','-nowarn','-proc:none','-cp',cp,'-d',classes,HERE.parent/'v2.6.3-dev.9/OverlayDex9.java')
    with ZipFile(base) as src:
        need(src.testzip() is None and len(src.namelist())==len(set(src.namelist()))==140,'parent archive')
        m=src.read(MANIFEST);old=b'\r\nVersion: 2.6.4-dev.13\r\n';need(m.count(old)==1,'manifest version')
        changed={MANIFEST:m.replace(old,b'\r\nVersion: '+VERSION.encode()+b'\r\n')}
        for name in (H,M,D,X):
            data=payload(src,[x for x in plan if x['payload']==name],name,cp,classes,tmp)
            if data!=src.read(name):changed[name]=data
        castitems=[x for x in plan if x['payload'] in (Z,Z0)]
        if castitems:
            need({(x['payload'],x['type']) for x in castitems}=={
                (Z,'Le/e/a/PlayerActions281$OpenPicker;'),
                (Z0,'Lcom/sauzask/nicoid/NicoidChromecastReceiverSelect;')},'Cast app-owned scope')
            with ZipFile(io.BytesIO(src.read('nicoid/cast-sdk.zip'))) as cast:
                names=cast.namelist()
                need(names==['entrypoints.dex','sdk-1.dex','sdk-2.dex','sdk-3.dex'] and cast.testzip() is None,'nested Cast layout')
                parts={}
                for pay,part in ((Z0,'entrypoints.dex'),(Z,'sdk-3.dex')):
                    view=SimpleNamespace(read=lambda name,pp=part:cast.read(pp))
                    parts[part]=payload(view,[x for x in castitems if x['payload']==pay],pay,cp,classes,tmp)
                buf=io.BytesIO()
                with ZipFile(buf,'w') as nested:
                    for info in cast.infolist():nested.writestr(copy.copy(info),parts.get(info.filename,cast.read(info.filename)),compresslevel=9)
                with ZipFile(io.BytesIO(buf.getvalue())) as nested:
                    need(nested.namelist()==names and nested.testzip() is None and all(nested.read(n)==cast.read(n) for n in names if n not in parts),'nested Cast scope')
                changed['nicoid/cast-sdk.zip']=buf.getvalue()
        changed.update(build_registry(src,changed.get(M,src.read(M)),[x['type'] for x in plan if x['kind']=='add'],cache,tmp,cp,classes,java))
        with ZipFile(out,'w') as dest:
            for info in src.infolist():dest.writestr(copy.copy(info),changed.get(info.filename,src.read(info.filename)),compresslevel=9)
        with ZipFile(out) as dest:
            need(dest.namelist()==src.namelist() and dest.testzip() is None and {n for n in src.namelist() if src.read(n)!=dest.read(n)}==set(changed),'archive scope')
def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--cache',required=True,type=Path);p.add_argument('--output',required=True,type=Path);p.add_argument('--base',type=Path)
    a=p.parse_args();cache=a.cache.resolve();out=a.output.resolve();base=a.base.resolve() if a.base else verified_parent(cache)
    need(base!=out,'no overwrite');out.parent.mkdir(parents=True,exist_ok=True)
    with tempfile.TemporaryDirectory(dir=out.parent) as d:
        tmp=Path(d);candidate=tmp/'candidate.mpp';assemble(base,cache,tmp,candidate)
        digest=sha(candidate);need(digest==(HERE/'candidate.sha256').read_text().split()[0],'candidate digest')
        os.replace(candidate,out)
    print('Built',VERSION,digest,out.stat().st_size)
if __name__=='__main__':main()
