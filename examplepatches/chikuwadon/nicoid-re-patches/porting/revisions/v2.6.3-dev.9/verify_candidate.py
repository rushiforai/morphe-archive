"""Check the exact final-audit archive scope, pinned inputs, DEX formats and inventories."""
import hashlib,io,sys,zipfile,zlib
from pathlib import Path as P
HERE=P(__file__).resolve().parent
sys.path.insert(0,str(HERE.parents[2]/'.github/scripts'))
from verify_android_mpp import validate_mpp
sys.path.insert(0,str(HERE.parent/'v2.3.2-dependency-audit'))
from audit_dependencies import Dex
from build import BASE,HELP,DELTA,CAST,C_SHARD,REG,NEW,helper,D_ADDED
def must(x,m):
 if not x:raise ValueError(m)
def sha(b):return hashlib.sha256(b).hexdigest()
def inspect(b,n):
 must(b[:4]==b'dex\n' and b[7]==0 and len(b)>=112,n+' not DEX')
 must(int.from_bytes(b[32:36],'little')==len(b),n+' file size')
 must(int.from_bytes(b[8:12],'little')==(zlib.adler32(b[12:])&0xffffffff),n+' Adler32')
 must(b[12:32]==hashlib.sha1(b[32:]).digest(),n+' SHA1')
 for off in (64,80,88):must(int.from_bytes(b[off:off+4],'little')<=65536,n+' DEX ID overflow')
 return set(Dex(b).classes)
def run(base,out):
 must(sha(base.read_bytes())==BASE,'comparison baseline')
 validate_mpp(out,'2.6.3-dev.9')
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as b:
  must(a.namelist()==b.namelist() and len(set(b.namelist()))==len(b.namelist()) and b.testzip() is None,'archive integrity')
  mods={'classes.dex',HELP,DELTA,CAST,REG+'.class','META-INF/MANIFEST.MF'}
  must({n for n in b.namelist() if a.read(n)!=b.read(n)}==mods,'scope mismatch')
  must(b.read('META-INF/MANIFEST.MF')==a.read('META-INF/MANIFEST.MF').replace(b'Version: 2.6.3-dev.8\r\n',b'Version: 2.6.3-dev.9\r\n'),'manifest version only')
  seen={};duplicate=set();old_duplicate=set();old_seen={}
  def walk(z,old,prefix=''):
   count=0
   for n in z.namelist():
    if n.endswith(('.dex','.mpe')):
     bb=old.read(n);nb=z.read(n);old_types=inspect(bb,'old '+prefix+n);new_types=inspect(nb,prefix+n)
     must(bb[:8]==nb[:8],'DEX format drift '+prefix+n)
     addition={helper(s) for s in NEW} if n==HELP else (set(D_ADDED) if n==DELTA else set())
     must(new_types==old_types|addition,'type inventory '+prefix+n)
     for ty in old_types:
      if ty in old_seen:old_duplicate.add((ty,old_seen[ty],prefix+n))
      else:old_seen[ty]=prefix+n
     for ty in new_types:
      if ty in seen:duplicate.add((ty,seen[ty],prefix+n))
      else:seen[ty]=prefix+n
     count+=1
    if n.endswith('.zip'):
     with zipfile.ZipFile(io.BytesIO(z.read(n))) as c,zipfile.ZipFile(io.BytesIO(old.read(n))) as d:
      must(c.namelist()==d.namelist(),'inner ZIP layout')
      changes={m for m in c.namelist() if c.read(m)!=d.read(m)}
      must(changes==({C_SHARD} if n==CAST else set()),'inner member changes '+n)
      count+=walk(c,d,prefix+n+'!')
   return count
  count=walk(b,a)
  must(count==9 and duplicate==old_duplicate,'payload overlap drift')
  must(b.read('classes.dex')[:8]==b'dex\n038\0','Morphe outer DEX format')
  h=b.read(HELP);must(int.from_bytes(h[88:92],'little')<=65536-8192,'helper reserve')
  print('PASS final audit: 9 DEX; outer038; exact 6 ZIP members; helper inventory +2, stock delta owner +1 (existing APK type); pre-existing overlap only; helper method reserve',65536-int.from_bytes(h[88:92],'little'))
if __name__=='__main__':run(*map(P,sys.argv[1:]))
