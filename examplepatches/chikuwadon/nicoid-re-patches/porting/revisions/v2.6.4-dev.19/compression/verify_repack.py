"""Independent ZIP parity gate: inspect exact raw header bytes after removing
only the specified fields. For both outer ZIP and nested Cast, compare all member
hashes, CRC, order, file metadata, flags, extras and comments. Verify applied APK
when supplied. Test malformed and duplicate archives fail closed."""
import argparse,hashlib,io,struct,zipfile,pathlib,sys
from collections import Counter
L=struct.Struct('<4s5H3L2H')
C=struct.Struct('<4s6H3L5H2L')
def sha(b):return hashlib.sha256(b).hexdigest()
def require(x,s):
 if not x:raise AssertionError(s)
def readzip(data):
 z=zipfile.ZipFile(io.BytesIO(data))
 require(z.testzip() is None,'bad CRC')
 out=[];c=z.start_dir
 for i in z.infolist():
  h=L.unpack_from(data,i.header_offset);he=i.header_offset+L.size+h[-2]+h[-1]
  v=C.unpack_from(data,c);ce=c+C.size+v[10]+v[11]+v[12]
  out.append((i,z.read(i),data[i.header_offset:he],data[c:ce]))
  c=ce
 return z,out
def normalized_local(h):return h[:14]+h[26:]
def normalized_central(h):return h[:16]+h[28:42]+h[46:]
def compare(a,b,label,allow_cast=False):
 z0,x=readzip(a);z1,y=readzip(b)
 require(z0.namelist()==z1.namelist() and z0.comment==z1.comment,'inventory')
 total=0;licenses=0;nested=None
 for (i,v,h,c),(j,w,H,C) in zip(x,y):
  require(normalized_local(h)==normalized_local(H) and normalized_central(c)==normalized_central(C),
          'non-size raw ZIP metadata changed: '+i.filename)
  if allow_cast and i.filename=='nicoid/cast-sdk.zip':
   nested=compare(v,w,label+'!cast-sdk.zip')
  else:
   require(sha(v)==sha(w) and i.CRC==j.CRC and i.file_size==j.file_size,'payload '+i.filename)
  if ('license' in i.filename.lower() or 'notice' in i.filename.lower() or 'third_party' in i.filename.lower()):
   licenses+=1
  total+=1
 print(label,total,'exact header/contents entries; legal',licenses,'size',len(a),'->',len(b))
 return total
def verify_apk(a,b):
 z0=zipfile.ZipFile(a);z1=zipfile.ZipFile(b)
 require(z0.testzip() is None and z1.testzip() is None,'APK CRC')
 require(set(z0.namelist())==set(z1.namelist()),'APK names')
 ds=[n for n in z0.namelist() if sha(z0.read(n))!=sha(z1.read(n))]
 require(not ds,'APK changed member(s): '+str(ds[:6]))
 print('APK exact uncompressed member SHA parity',len(z0.namelist()),'DEX',sum(n.endswith('.dex') for n in z0.namelist()))
 print('APK whole-file SHA',sha(pathlib.Path(a).read_bytes()),sha(pathlib.Path(b).read_bytes()))
def negatives():
 import repack_zopfli as r,warnings
 def mk(entries):
  b=io.BytesIO()
  with warnings.catch_warnings(),zipfile.ZipFile(b,'w',compression=zipfile.ZIP_DEFLATED) as z:
   warnings.simplefilter('ignore')
   for n,v in entries:z.writestr(n,v)
  return b.getvalue()
 original=mk([('one',b'a'*8000),('two',b'b'*8000)])
 good,_=r.repackage(original);compare(original,good,'synthetic')
 invalid=[
 ('path traversal',mk([('../outside',b'x')])),
 ('duplicate',mk([('duplicate',b'x'),('duplicate',b'y')])),
 ('bad local CRC',original[:14]+bytes((original[14]^1,))+original[15:]),
 ('truncated',original[:-1]),
 ('prepend',b'prefix'+original),
 ('local flag mutation',original[:6]+b'\x01\x00'+original[8:]),
 ]
 for name,data in invalid:
  try:r.repackage(data)
  except (ValueError,zipfile.BadZipFile,zlib.error,struct.error):continue
  except NameError:raise
  raise AssertionError('accepted '+name)
 print('negative cases',len(invalid),'PASS')
if __name__=='__main__':
 import zlib
 p=argparse.ArgumentParser();p.add_argument('base');p.add_argument('candidate');p.add_argument('--apk',nargs=2)
 a=p.parse_args()
 compare(pathlib.Path(a.base).read_bytes(),pathlib.Path(a.candidate).read_bytes(),'MPP',True)
 if a.apk:verify_apk(*a.apk)
 negatives()
