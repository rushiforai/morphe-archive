#!/usr/bin/env python3
"""Credential-free independent APK partition check; reports exact movement and ref headroom.
Old/new tested against identical stock. Does not implicitly accept class relocation or code differences."""
from pathlib import Path
import importlib.util,sys,zipfile,hashlib,re,json
here=Path(__file__).resolve().parent
root=Path(sys.argv[3])
def load(path):
 s=importlib.util.spec_from_file_location(path.stem,path)
 m=importlib.util.module_from_spec(s);s.loader.exec_module(m);return m
q=load(root/'porting/revisions/v2.6.4-dev.6/qa/verify.py')
def inventory(a):
 cls={}; stats={}; resources={}
 with zipfile.ZipFile(a) as z:
  q.need(z.testzip() is None,'archive CRC')
  q.need(len(z.namelist())==len(set(z.namelist())),'duplicate ZIP path')
  for n in z.namelist():
   data=z.read(n)
   if not re.fullmatch(r'classes(?:[2-9]|[1-9][0-9]+)?\.dex',n):
    resources[n]=hashlib.sha256(data).hexdigest();continue
   types,st=q.dex_stats(data,b'dex\n035\0')
   q.need(not cls.keys()&types,'duplicate DEX type')
   cls.update(dict.fromkeys(types,n))
   stats[n]=dict(st,bytes=len(data),method_free=65536-st['methods'],field_free=65536-st['fields'],type_free=65535-st['types'],proto_free=65535-st['protos'])
  q.need(set(stats)=={f'classes{i if i>1 else ""}.dex' for i in range(1,len(stats)+1)},'non-contiguous multidex')
 return cls,stats,resources
old,new=map(Path,sys.argv[1:3])
a,am,ar=inventory(old);b,bm,br=inventory(new)
q.need(not a.keys()-b.keys(),'removed applied types')
moves=[(t,a[t],b[t]) for t in sorted(a) if a[t]!=b[t]]
for m in (am,bm):
 for name,st in sorted(m.items()):
  print(name,'types',st['classes'],'methods',st['methods'],'method free',st['method_free'],'field free',st['field_free'],'type free',st['type_free'],'proto free',st['proto_free'])
changed_resource=sorted(t for t in ar.keys()|br.keys() if ar.get(t)!=br.get(t))
print('resources changed',len(changed_resource),'added classes',len(b)-len(a),'relocated types',len(moves))
out={'baseline':{'sha256':q.file_sha(old),'size':old.stat().st_size,'dex':am},'candidate':{'sha256':q.file_sha(new),'size':new.stat().st_size,'dex':bm},'new_classes':sorted(b.keys()-a.keys()),'relocations':[{'type':t,'from':x,'to':y} for t,x,y in moves],'changed_non_dex':changed_resource}
(here/'partition.json').write_text(json.dumps(out,sort_keys=True,indent=2))
# Class content parity via independent DexParity still required; distribution alone proves no semantics.
if min(s['method_free'] for s in bm.values())<128:
 print('WARNING: least DEX method headroom below 128; verify target allocation and report as explicit risk even if build passed.')
