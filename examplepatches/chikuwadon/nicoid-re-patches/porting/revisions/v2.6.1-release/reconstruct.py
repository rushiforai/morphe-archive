"""Reconstruct v2.6.1 from the exact published v2.6.0 MPP and reviewed effective source overlay."""
from pathlib import Path
from zipfile import ZipFile, ZipInfo
import sys, json, hashlib, tempfile, subprocess, shutil
BASE='69438668d5633b4468a18611fc350dbea679ccd4fc4c2e2b8a94824a5085b955'
FINAL='dc93be4ee4562886a41cc256eb482ece869b0099dbae184781d5788555f2adfd'
LAYERS={'helpers':'nicoid/helpers.mpe','method-delta':'nicoid/method-delta.dex','patcher':'classes.dex','material':'nicoid/material-slider.mpe'}
def sha(x):return hashlib.sha256(x).hexdigest()
def require(cond,message):
 if not cond:raise ValueError(message)
base,out,jars,overlay=map(lambda s:Path(s).resolve(),sys.argv[1:5])
require(sha(base.read_bytes())==BASE,'Unexpected published base')
require(not out.exists(),'Output already exists')
def dex(tool,*args):
 subprocess.run(['java','-XX:ActiveProcessorCount=4','-Xmx1400m','-cp',str(jars/'*'),'org.jf.'+tool+'.Main',*map(str,args)],check=True)
with tempfile.TemporaryDirectory() as tmp, ZipFile(base) as a, ZipFile(overlay) as delta:
 w=Path(tmp)
 require(delta.testzip() is None,'Invalid source overlay')
 info=json.loads(delta.read('package.json'))
 dex_members={}
 for k,n in LAYERS.items():
  d=w/k;d.mkdir()
  if n in a.namelist():
   f=w/(k+'.dex');f.write_bytes(a.read(n))
   dex('baksmali','d','--sequential-labels','-j','4','-o',d,f)
  prefix='overlay/'+k+'/'
  for member in delta.namelist():
   if not member.startswith(prefix):continue
   rel=Path(member[len(prefix):])
   require(not rel.is_absolute() and '..' not in rel.parts,'Unsafe overlay path')
   if str(rel)=='removed.json':
    for name in json.loads(delta.read(member)):
     p=Path(name)
     require(not p.is_absolute() and '..' not in p.parts and p.suffix=='.smali','Unsafe deletion')
     (d/p).unlink()
   else:
    require(rel.suffix=='.smali','Unexpected source')
    p=d/rel;p.parent.mkdir(exist_ok=True,parents=True);p.write_bytes(delta.read(member))
  f=w/(k+'-new.dex');dex('smali','a','-a','28','-j','1','-o',f,d)
  dex_members[n]=f.read_bytes()
 with ZipFile(out,'x') as z:
  z.comment=bytes.fromhex(info['comment'])
  for e in info['entries']:
   n=e['name'];kind=e['kind']
   b=dex_members[n] if kind=='assembly' else a.read(n) if kind=='base' else delta.read('members/'+n)
   require(sha(b)==e['sha256'],'Member mismatch '+n)
   attrs=e['attrs'].copy();attrs['date_time']=tuple(attrs['date_time']);attrs['comment']=bytes.fromhex(attrs['comment']);attrs['extra']=bytes.fromhex(attrs['extra'])
   i=ZipInfo(n)
   for key,val in attrs.items():setattr(i,key,val)
   z.writestr(i,b)
 require(sha(out.read_bytes())==FINAL,'Reconstructed MPP digest mismatch')
 print('PASS',FINAL,out)
