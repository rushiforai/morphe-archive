"""Compare the dev.7 candidate with the actual byte-pinned dev.6 container."""
import argparse,hashlib,io,re,struct,sys,zipfile,zlib
from pathlib import Path
HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parents[2]/'.github/scripts'))
from verify_android_mpp import validate_mpp
def must(x,m):
 if not x:raise ValueError(m)
def inspect(data,n):
 must(data[:4]==b'dex\n' and data[7]==0 and len(data)>=112,n+' not DEX')
 must(int.from_bytes(data[32:36],'little')==len(data),n+' file size')
 must(int.from_bytes(data[8:12],'little')==(zlib.adler32(data[12:])&0xffffffff),n+' adler32')
 must(data[12:32]==hashlib.sha1(data[32:]).digest(),n+' SHA1')
 for off in (64,80,88):must(int.from_bytes(data[off:off+4],'little')<=65536,n+' ID overflow')
def walk(z,root=''):
 count=0
 for n in z.namelist():
  if n.endswith(('.mpe','.dex')):
   b=z.read(n);inspect(b,root+n);count+=1
  elif n.endswith('.zip'):
   with zipfile.ZipFile(io.BytesIO(z.read(n))) as w:count+=walk(w,root+n+'!')
 return count
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('dev6',type=Path);p.add_argument('candidate',type=Path);a=p.parse_args()
 must(hashlib.sha256(a.dev6.read_bytes()).hexdigest()=='ed2380daca25a5e2bafd15de7d39e25764bfdfafbe5753ab1ca950b1431d2e45','wrong comparison MPP')
 validate_mpp(a.candidate,'2.6.3-dev.7')
 with zipfile.ZipFile(a.dev6) as old,zipfile.ZipFile(a.candidate) as new:
  must(len(set(new.namelist()))==len(new.namelist()) and not new.testzip(),'ZIP integrity')
  names=set(old.namelist());out=set(new.namelist())
  allowed={'META-INF/MANIFEST.MF','nicoid/helpers.mpe','nicoid/cast-sdk.zip','nicoid/resources.zip'}
  changes=(names^out)|{n for n in names&out if old.read(n)!=new.read(n)}
  must(all(n in allowed or n.startswith('META-INF/nicoid-cast/') for n in changes),'scope '+str(sorted(changes-allowed)))
  must(new.read('classes.dex')[:8]==b'dex\n038\0','Manager outer DEX format')
  must(new.read('META-INF/MANIFEST.MF')==old.read('META-INF/MANIFEST.MF').replace(b'Version: 2.6.3-dev.6\r\n',b'Version: 2.6.3-dev.7\r\n'),'unexpected manifest field')
  must(hashlib.sha256(new.read('nicoid/resources.zip')).hexdigest()=='71f57a3a77d5c8f449931f9109c79e0dbf37e59952654b49781b22712f5b0c83','resource plan exact payload mismatch')
  h=new.read('nicoid/helpers.mpe');must(int.from_bytes(h[88:92],'little')<=65536-8192,'helper DEX method headroom')
  print('PASS dev.7 candidate: ',walk(new),'DEX; ',len(changes),'authorized archive member changes; helper free IDs',65536-int.from_bytes(h[88:92],'little'))
if __name__=='__main__':main()
