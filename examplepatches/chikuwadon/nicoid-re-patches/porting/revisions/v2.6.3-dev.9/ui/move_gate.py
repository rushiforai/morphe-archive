#!/usr/bin/env python3
"""Execute actual local move lambda, transaction, data validation and helper methods.
Arguments: base helpers.dex or APK; trial overlay.dex or APK; enjarify source; host tools; output.
Runtime dependency = JSON implementation from pre-existing test inputs.
"""
from pathlib import Path
from zipfile import ZipFile
import sys,subprocess as sp,re
old,new,enjar,jars,work=map(lambda x:Path(x).resolve(),sys.argv[1:])
sys.path.insert(0,str(enjar))
from enjarify import parsedex
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
targets={'LocalPlaylistData':None,'LocalPlaylists$Page':{'lambda$36'},'PlaylistStorage':None,'PlaylistStorage$Edit':None,'LocalPlaylists$Edit':None,'PlaylistStorage$Persistence':None,'PlaylistLength263':{'identity','donors','missing','put'},'PlaylistDates262':{'canonical'},'PlaylistSummary262':{'seconds','time'},'HistoryRules':{'id','videoIdAt'},'RowDates194':None}
def scan(f):
 if f.suffix=='.dex':yield f.read_bytes();return
 with ZipFile(f) as z:
  for n in z.namelist():
   if re.fullmatch(r'classes\d*\.dex',n) or n=='nicoid/helpers.mpe':yield z.read(n)
def find(f,by):
 for b in scan(f):
  dex=parsedex.DexFile(b)
  for c in dex.classes:
   name=decode(c.name)
   if name.startswith('e/e/a/') and name[6:] in targets:by[name[6:]]=c
base={};find(old,base)
assert set(base)==set(targets),set(targets)-set(base)
work.mkdir(parents=True,exist_ok=True)
for stage,f in [('old',old),('new',new)]:
 by={}
 find(old,by)
 if stage=='new':find(f,by)
 dest=work/stage;dest.mkdir(exist_ok=True)
 for n,c in by.items():
  keep=targets[n]
  if keep is not None:
   c.parseData()
   c.data.methods=[m for m in c.data.methods if decode(m.id.name) in keep]
   c.data.fields=[]
   assert set(decode(m.id.name) for m in c.data.methods)==keep,(n,keep)
  out=dest/('e/e/a/'+n+'.class');out.parent.mkdir(parents=True,exist_ok=True);out.write_bytes(writeclass.toClassFile(c,options.NONE))
 cp=':'.join(map(str,[dest,jars/'android-json.jar',jars/'android.jar']))
 sp.run(['java','-Xmx180m','-jar',str(jars/'ecj.jar'),'-1.8','-nowarn','-cp',cp,'-d',str(dest),str(Path(__file__).with_name('MoveGate.java'))],check=True)
 got=sp.run(['java','-Xmx160m','-Xverify:all','-cp',cp,'e.e.a.MoveGate'],capture_output=True,text=True)
 (dest/'gate.log').write_text(got.stdout+got.stderr)
 print(stage,got.returncode,got.stdout+got.stderr)
 if stage=='old':assert got.returncode==1 and 'FAIL unique donor survives length' in got.stdout and 'ASSERTIONS' in got.stdout
 else:assert got.returncode==0 and 'FAILED 0' in got.stdout
