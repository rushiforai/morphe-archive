"""Reproduce private dev.20 from exact dev.19; no releases or remote writes."""
import importlib.util,json,os,re,sys,tempfile
from pathlib import Path
from types import SimpleNamespace
from registry320 import build_registry
HERE=Path(__file__).resolve().parent
BASE=HERE.parent/'v2.6.4-dev.10'
PREVIOUS=HERE.parent/'v2.6.4-dev.19'
VERSION='2.6.4-dev.20'
OLD='2.6.4-dev.19'
PARENT='2576648095b3849f4e97b74fedd5b6b2b23dc8bd95ac06e5d1e2c16c4e9aaffa'
H='nicoid/helpers.mpe'
D='nicoid/method-delta.dex'
SCOPE={(H,'Le/e/a/VideoTabInlineController248;','replace'),(H,'Le/e/a/CommentListExtras$Follow;','replace'),(H,'Le/e/a/SharedThumbnail319;','add'),(D,'Lcom/sauzask/nicoid/NicoidVideoInfoFragment;','replace'),(D,'Lcom/sauzask/nicoid/NicoidVideoInfoFragment$k;','add')}
def engine(pack=True):
    spec=importlib.util.spec_from_file_location('candidate320',BASE/'reproduce.py')
    b=importlib.util.module_from_spec(spec);sys.path.insert(0,str(BASE))
    try:spec.loader.exec_module(b)
    finally:sys.path.pop(0)
    b.need(b.VERSION=='2.6.4-dev.10','wrong engine')
    b.prev=SimpleNamespace(VERSION=OLD,prev=b.prev.prev);b.HERE=HERE;b.VERSION=VERSION;b.PARENT=PARENT
    original=b.payload
    def plan():
        rows=json.loads((HERE/'overlays.json').read_text())
        b.need(len(rows)==len(SCOPE) and {(it['payload'],it['type'],it['kind']) for it in rows}==SCOPE,'unreviewed scope')
        for it in rows:
            n=it['type'][1:-1];ext='.json' if it['kind']=='replace' else '.smali';rel='overlays/'+n+ext
            b.need(it['path']==rel and b.sha(HERE/rel)==it['sha256'],'overlay bytes')
            b.need(re.fullmatch('[a-f0-9]{64}',it['definition_sha256']) and (bool(re.fullmatch('[a-f0-9]{64}',it['parent_sha256'])) if it['kind']=='replace' else it['parent_sha256'] is None),'overlay pins')
        b.need({str(p.relative_to(HERE)) for p in (HERE/'overlays').rglob('*') if p.is_file()}=={it['path'] for it in rows},'unlisted overlays')
        return sorted(rows,key=lambda it:it['type'])
    # Shared assemble will handle helper and version. Native delta lives in its own
    # independent directory so it cannot overwrite material's staging.
    def registry(src,material,additions,cache,tmp,cp,classes,java):
        native=tmp/'native';native.mkdir()
        data=original(src,[i for i in plan() if i['payload']==D],D,cp,classes,native)
        b.need(data!=src.read(D),'missing native edit')
        # The new type in method-delta is an already existing stock native type,
        # not a helper type. Only extension addition is registered in both runtimes.
        added=[i['type'] for i in plan() if i['kind']=='add' and i['payload']==H]
        b.need(set(additions)=={i['type'] for i in plan() if i['kind']=='add'},'inventory mismatch')
        r=build_registry(src,material,added,cache,tmp,cp,classes,java);r[D]=data;return r
    b.overlay_plan=plan;b.build_registry=registry
    original_assemble=b.assemble
    prevspec=importlib.util.spec_from_file_location('compression319',PREVIOUS/'reproduce.py')
    prevmod=importlib.util.module_from_spec(prevspec);prevspec.loader.exec_module(prevmod)
    if pack:
        def assemble(base,cache,tmp,out):
            raw=tmp/'pre-compression.mpp';original_assemble(base,cache,tmp,raw)
            pin=(HERE/'uncompressed-source.sha256').read_text().split()[0]
            b.need(b.sha(raw)==pin,'unexpected uncompressed intermediate')
            prevmod.pack(PREVIOUS,cache,raw,pin,out,parent=base,parent_sha=PARENT,
                         output_sha=(HERE/'candidate.sha256').read_text().split()[0])
        b.assemble=assemble
    def verified_parent(cache):
        p=cache/'verified-2.6.4-dev.19.mpp';cache.mkdir(parents=True,exist_ok=True)
        if not p.is_file() or b.sha(p)!=PARENT:
            with tempfile.TemporaryDirectory(dir=cache) as tmp:
                o=Path(tmp)/'base.mpp'
                # Retain the independent historical recipe for audit/reproduction.
                script=PREVIOUS/'reproduce.py' if os.environ.get('NICOID_REFERENCE_CUMULATIVE')=='1' else HERE.parent.parent/'integrated-v264/reproduce.py'
                b.run(sys.executable,'-B',script,'--cache',cache,'--output',o)
                b.need(b.sha(o)==PARENT,'parent reproduction');os.replace(o,p)
        return p
    b.verified_parent=verified_parent
    return b
if __name__=='__main__':engine().main()
