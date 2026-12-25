"""Compare candidate AAPT2 donor against actual previous table, classify any
unaliased semantic discrepancies. Paths/PNG compression alone are not changes."""
import collections as C,io,re,subprocess as S,zipfile as Z,json,sys,struct,pathlib as P
from PIL import Image
a,old,new,out=sys.argv[1:];z0,z1=Z.ZipFile(old),Z.ZipFile(new)
def dump(ap):
 r={}
 for c in re.split(r'(?m)(?=^    resource )',S.check_output([a,'dump','resources',ap],text=True))[1:]:
  h,c=c.strip().split('\n',1);r[h.split()[2]]=c.split('\n  type ')[0].strip()
 return r
o,n=dump(old),dump(new)
fp=re.compile(r'\(file\) (res/\S+) type=(\w+)')
def norm(s):return fp.sub(lambda m:'(file) type='+m[2],s)
def xt(ap,f):
 return re.sub(r' \(line=\d+\)','',S.check_output([a,'dump','xmltree','--file',f,ap],text=True)).strip()
def pngdata(b):
 f=Image.open(io.BytesIO(b)).convert('RGBA');return f.size,f.tobytes()
def chunks(b):
 if not b.startswith(b'\x89PNG\r\n\x1a\n'):return {}
 i=8;r={}
 while i+12<=len(b):
  l=struct.unpack_from('>I',b,i)[0];t=b[i+4:i+8];v=b[i+8:i+8+l];i+=12+l
  if t.startswith(b'np'):r[t]=v
 return r
result={};same=0;path_only=0;checked=C.Counter()
for k in sorted(o.keys()&n.keys()):
 if k.startswith(('attr/','id/')):continue
 r0,r1=o[k],n[k]
 if norm(r0)!=norm(r1):result[k]='configured value/qualifier/type differs';continue
 oldfiles=fp.findall(r0);newfiles=fp.findall(r1)
 if not oldfiles:continue
 for (f0,t0),(f1,t1) in zip(oldfiles,newfiles):
  b0,b1=z0.read(f0),z1.read(f1)
  if b0==b1:checked['identical file bytes']+=1;continue
  checked['normalized file compare']+=1
  if t0=='XML':same=xt(old,f0)==xt(new,f1)
  elif t0=='PNG':
   try:same=pngdata(b0)==pngdata(b1) and chunks(b0)==chunks(b1)
   except Exception:same=False
  else:same=False
  if not same:
   result[k]='compiled file content differs '+t0;break
print('actual drift',len(result),C.Counter(k.split('/')[0]for k in result),checked)
print('generated drift',[k for k in result if '/$' in k]);P.Path(out).write_text(json.dumps(result,indent=2)+'\n')
