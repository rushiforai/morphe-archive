"""Rebuild private dev.17 from the exact dev.16. No release/publication actions."""
import copy, hashlib, importlib.util, io, json, os, re, sys, tempfile
from pathlib import Path
from types import SimpleNamespace
from zipfile import ZipFile
HERE=Path(__file__).resolve().parent
PARENT='4759574630220abcb852c22ad6b46596ec3c063bfda27a1f128074712e551257'
OLD='2.6.4-dev.16'
VERSION='2.6.4-dev.17'
HELPER='nicoid/helpers.mpe'
CAST='nicoid/cast-sdk.zip'
SDK='sdk-1.dex'
NESTED=CAST+'!'+SDK
CAST_TYPE='Lapp/nicoid/castmigration/NicoidCastSession;'
SCOPE={HELPER:{'Le/e/a/'+n+';' for n in ('SessionCookies194','PageCache','PredictiveBack264','VideoTabInlineController248')},NESTED:{CAST_TYPE}}
def engine():
    loc=HERE.parent/'v2.6.4-dev.10'
    spec=importlib.util.spec_from_file_location('engine317',loc/'reproduce.py')
    b=importlib.util.module_from_spec(spec);sys.path.insert(0,str(loc))
    try: spec.loader.exec_module(b)
    finally: sys.path.pop(0)
    b.prev=SimpleNamespace(VERSION=OLD,prev=b.prev.prev)
    b.HERE,b.PARENT,b.VERSION=HERE,PARENT,VERSION
    inner=b.payload
    def plan():
        rows=json.loads((HERE/'overlays.json').read_text())
        expected={(payload,t) for payload,types in SCOPE.items() for t in types}
        b.need(len(rows)==len(expected) and {(x['payload'],x['type']) for x in rows}==expected,'unreviewed descriptor/payload')
        for x in rows:
            name=x['type'][1:-1]; rel='deltas/'+name+'.json'
            b.need(x['kind']=='replace' and x['path']==rel and b.sha(HERE/rel)==x['sha256'],'unreviewed overlay bytes')
            b.need(all(re.fullmatch('[a-f0-9]{64}',x[k]) for k in ('definition_sha256','parent_sha256')),'overlay pins')
        b.need({str(p.relative_to(HERE)) for p in (HERE/'deltas').rglob('*.json')}=={x['path'] for x in rows},'unlisted overlay')
        return sorted(rows,key=lambda it:it['type'])
    def cast_delta(src,material,additions,cache,tmp,cp,classes,java):
        b.need(not additions and material==src.read(b.M),'unexpected registry/material change')
        with ZipFile(io.BytesIO(src.read(CAST))) as before:
            names=before.namelist()
            b.need(names==['entrypoints.dex',SDK,'sdk-2.dex','sdk-3.dex'] and before.testzip() is None,'Cast layout')
            root=tmp/'cast';root.mkdir()
            old=before.read(SDK)
            b.need(hashlib.sha256(old).hexdigest()=='acf651e07a090fc19a1c74e2ce9080918caa878766a5f7859c5b4fd8464f7336','wrong Cast input')
            blob=inner(SimpleNamespace(read=lambda key:old),[x for x in plan() if x['payload']==NESTED],NESTED,cp,classes,root)
            b.need(blob!=old,'Cast no-op')
            buf=io.BytesIO()
            with ZipFile(buf,'w') as out:
                for meta in before.infolist():
                    data=blob if meta.filename==SDK else before.read(meta)
                    out.writestr(copy.copy(meta),data,compresslevel=9)
            data=buf.getvalue()
            with ZipFile(io.BytesIO(data)) as after:
                b.need(after.namelist()==names and after.testzip() is None and [n for n in names if before.read(n)!=after.read(n)]==[SDK],'Cast unexpected changes')
            return {CAST:data}
    def parent(cache):
        out=cache/('verified-'+OLD+'.mpp')
        if out.is_file() and b.sha(out)==PARENT:return out
        cache.mkdir(exist_ok=True,parents=True)
        with tempfile.TemporaryDirectory(dir=cache) as tmp:
            built=Path(tmp)/'parent.mpp'
            b.run(sys.executable,'-B',HERE.parent/('v'+OLD)/'reproduce.py','--cache',cache,'--output',built)
            b.need(b.sha(built)==PARENT,'parent reproduction')
            os.replace(built,out)
        return out
    b.overlay_plan,b.verified_parent,b.build_registry=plan,parent,cast_delta
    return b
if __name__=='__main__':engine().main()
