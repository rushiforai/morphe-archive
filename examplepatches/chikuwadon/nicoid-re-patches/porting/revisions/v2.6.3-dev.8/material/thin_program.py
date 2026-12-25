"""Conservative constant-pool class reachability pretrim before R8. Include
every reference from whole reachable classfiles, not just selected methods.
No runtime APK/classes are program inputs."""
import sys,zipfile as Z,struct as S,re,collections as C,pathlib as P
d=P.Path(sys.argv[1]);fam=sys.argv[2]
roots={
'linear':['com/google/android/material/progressindicator/LinearProgressIndicator','com/google/android/material/progressindicator/BaseProgressIndicator'],
'progress':['com/google/android/material/progressindicator/CircularProgressIndicator','com/google/android/material/progressindicator/BaseProgressIndicator'],
'switch':['com/google/android/material/materialswitch/MaterialSwitch','androidx/appcompat/widget/SwitchCompat'],
'checkbox':['com/google/android/material/checkbox/MaterialCheckBox'],
'probe-pure':['androidx/core/graphics/ColorUtils','androidx/collection/internal/ContainerHelpersKt']}[fam]
def strings(b):
 # Extract all constant pool UTF8 strings. Descriptor/signature/class names
 # and exact reflective class strings all contribute conservatively.
 n=S.unpack_from('>H',b,8)[0];pos=10;i=1;out=[]
 while i<n:
  t=b[pos];pos+=1
  if t==1:
   s=S.unpack_from('>H',b,pos)[0];pos+=2;out.append(b[pos:pos+s].decode('utf8','replace'));pos+=s
  elif t in (3,4):pos+=4
  elif t in (5,6):pos+=8;i+=1
  elif t in (7,8,16,19,20):pos+=2
  elif t in (9,10,11,12,17,18):pos+=4
  elif t==15:pos+=3
  else:raise ValueError(('unknown cp tag',t,pos))
  i+=1
 return out
ar={}
for f in [d/'program.jar',d/'linked-r.jar']:
 with Z.ZipFile(f)as z:
  for n in z.namelist():
   if n.endswith('.class'):ar[n[:-6]]=z.read(n)
q=C.deque(roots);seen=set()
while q:
 n=q.popleft()
 if n in seen:continue
 assert n in ar,n;seen.add(n);r=set()
 for s in strings(ar[n]):
  if s in ar:r.add(s)
  if s.replace('.','/') in ar:r.add(s.replace('.','/'))
  for v in re.findall(r'L([A-Za-z0-9_/$]+)(?=[;<])',s):
   if v in ar:r.add(v)
  # Inner classes may be referenced by signatures with generic nesting.
  for v in re.findall(r'[A-Za-z0-9_$]+(?:/[A-Za-z0-9_$]+)+',s):
   if v in ar:r.add(v)
 q.extend(sorted(r-seen))
o=d.parent/fam;o.mkdir(exist_ok=True);out=o/'thin.jar'
with Z.ZipFile(out,'w',Z.ZIP_DEFLATED)as z:
 for n in sorted(seen):
  ent=Z.ZipInfo(n+'.class',(2026,12,24,0,0,0));ent.compress_type=Z.ZIP_DEFLATED;z.writestr(ent,ar[n])
(o/'thin-classes.txt').write_text('\n'.join(sorted(seen))+'\n');print(fam,len(seen),'conservative classes of',len(ar),out.stat().st_size)
