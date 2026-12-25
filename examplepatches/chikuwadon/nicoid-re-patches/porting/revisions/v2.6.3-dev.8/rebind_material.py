"""Validate a reviewed Material island update and update the two existing loaders.
No replacement of stock proof hashes, no relaxation of required-class checks.
"""
import argparse,hashlib,json,struct,subprocess,sys,zipfile
from pathlib import Path as P
HERE=P(__file__).resolve().parent
BASE='6c86b8dee0656030134743b9abd3438dca41f9ba844ba1d8182d087a3625743d'
REPO=HERE.parents[2]
sys.path.insert(0,str(HERE.parent/'v2.3.2-dependency-audit'))
from audit_dependencies import Dex
KEY='app/nicoid/patches/MaterialPilotExtension'
REG='app/nicoid/patches/LegacyOkHttpPrune262'
ASSET='nicoid/material-slider.mpe'
def sha(b):return hashlib.sha256(b).hexdigest()
def must(x,why):
 if not x:raise ValueError(why)
def once(s,a,b):must(s.count(a)==1,'unexpected anchor '+a[:80]);return s.replace(a,b)
def desktop(b,old,new,oldcap,newcap):
 b=bytearray(b);must(b[:4]==bytes.fromhex('cafebabe'),'not class')
 n=struct.unpack_from('>H',b,8)[0];i=1;p=10;nh=nc=0
 while i<n:
  k=b[p];p+=1
  if k==1:
   l=struct.unpack_from('>H',b,p)[0];p+=2
   if b[p:p+l]==old.encode():b[p:p+l]=new.encode();nh+=1
   p+=l
  elif k in (3,4,9,10,11,12,17,18):
   if k==3 and struct.unpack_from('>i',b,p)[0]==oldcap:struct.pack_into('>i',b,p,newcap);nc+=1
   p+=4
  elif k in (5,6):p+=8;i+=1
  elif k in (7,8,16,19,20):p+=2
  elif k==15:p+=3
  else:raise ValueError('class constant '+str(k))
  i+=1
 must((nh,nc)==(1,1),'wrong desktop constants')
 return bytes(b)
def registry(s):
 import re
 cl=s[s.index('.method static constructor <clinit>()V'):s.index('->ADDED221:Ljava/util/Set;')]
 r=re.findall(r'(?m)^\s*const-string(?:/jumbo)? v\d+, "(L[^;]+;)"',cl)
 must(len(r)==1362 and len(set(r))==1362,'wrong old required class registry')
 return r
# Only an already-pinned plan is accepted. Class delta is exact, not prefix-based.
def apply(base,asset,manager,tools,jvm,plan):
 must(sha(base.read_bytes())==BASE,'wrong dev.7 base')
 lock=json.loads(plan.read_text())
 with zipfile.ZipFile(base) as z:
  a=z.read(ASSET);b=asset.read_bytes()
  must(sha(a)==lock['old_sha256'] and sha(b)==lock['new_sha256'],'frozen Material payload mismatch')
  must(len(a)==lock['old_bytes'] and len(b)==lock['new_bytes'] and a[:8]==b[:8],'Material DEX format/size')
  old,new=set(Dex(a).classes),set(Dex(b).classes)
  adds=sorted(new-old);dels=sorted(old-new)
  must(adds==lock['added_types'] and dels==lock['removed_types'],'exact reviewed inventory mismatch')
  must(not (set(dels)&{'Le/e/a/BulkMove211;','Le/e/a/SearchRange;','Le/e/a/SelectionUi191;'}),'existing stock class removed')
  f=manager/(REG+'.smali');s=f.read_text();r=registry(s);rset=set(r)
  must(old-rset=={'Le/e/a/BulkMove211;','Le/e/a/SearchRange;','Le/e/a/SelectionUi191;'},'previous Material registry mismatch')
  must(not(set(adds)&rset) and set(dels)<=rset,'duplicate new class or unregistered removed type')
  # A newly defined class must not collide with existing class providers.
  def all_payload_types():
   import io
   for n in z.namelist():
    if n==ASSET:continue
    if n.endswith(('.mpe','.dex')):yield from Dex(z.read(n)).classes
    elif n.endswith('.zip'):
     with zipfile.ZipFile(io.BytesIO(z.read(n))) as q:
      for e in q.namelist():
       if e.endswith(('.dex','.mpe')):yield from Dex(q.read(e)).classes
  must(not(set(adds)&set(all_payload_types())),'new Material class collides with another payload')
  oldcap=len(a)+1;newcap=len(b)+1
  # Existing source exact cap from dev.5 rebind. May only change its hash/cap.
  g=manager/(KEY+'.smali');sm=g.read_text()
  h1,h2=sha(a),sha(b)
  must(sm.count(h1)==2 and sm.count('const v8, '+hex(oldcap))==1,'wrong Manager Material constants')
  g.write_text(sm.replace(h1,h2).replace('const v8, '+hex(oldcap),'const v8, '+hex(newcap)))
  (jvm/(KEY+'.class')).parent.mkdir(parents=True,exist_ok=True)
  (jvm/(KEY+'.class')).write_bytes(desktop(z.read(KEY+'.class'),h1,h2,oldcap,newcap))
  # Edit only the existing TreeSet before it is wrapped read-only. Preserve old
  # array, renumbering, registers, and every later initializer/policy hash.
  delta=['-'+q for q in dels]+['+'+q for q in adds]
  anchor='    invoke-static {v0}, Ljava/util/Collections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;'
  at=s.index(anchor,s.index('    invoke-direct {v0, v2}, Ljava/util/TreeSet;-><init>(Ljava/util/Collection;)V'))
  end=s.index('->ADDED221:Ljava/util/Set;');must(at<end,'wrong registry build')
  inserted=''.join('    const-string v3, "'+d[1:]+'"\n\n    invoke-virtual {v0, v3}, Ljava/util/TreeSet;->'+('add' if d[0]=='+' else 'remove')+'(Ljava/lang/Object;)Z\n\n' for d in delta)
  f.write_text(s[:at]+inserted+s[at:])
  t=jvm/'registry-compile';t.mkdir(exist_ok=True)
  (t/'registry.before').write_text('\n'.join(r)+'\n')
  (t/'delta').write_text(''.join(x+'\n' for x in delta))
  inc=t/'original.class';inc.write_bytes(z.read(REG+'.class'))
  out=jvm/(REG+'.class')
  exports=['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED','--add-exports','java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED']
  subprocess.run(['java','-jar',str(tools/'deps/ecj.jar'),'-17','-nowarn',*exports,'-d',str(t),str(HERE/'MaterialInventory8.java')],check=True)
  subprocess.run(['java',*exports,'-cp',str(t),'MaterialInventory8',str(inc),str(out),str(t/'registry.before'),str(t/'delta')],check=True)
  print('Manager/desktop Material',len(old),'->',len(new),'types; required registry',len(rset),'->',len(rset)+len(adds)-len(dels),'; payload limit',newcap,flush=True)
if __name__=='__main__':
 p=argparse.ArgumentParser(description=__doc__)
 for n in ('base','asset','manager','tools','jvm','plan'):p.add_argument(n,type=P)
 apply(*[v.resolve() for v in vars(p.parse_args()).values()])
