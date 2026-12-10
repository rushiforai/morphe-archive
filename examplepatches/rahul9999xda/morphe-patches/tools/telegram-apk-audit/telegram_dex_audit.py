#!/usr/bin/env python3
"""Inspect clean Telegram APK DEX and audit repository fingerprints. No patched APK needed."""
import argparse,hashlib,re,struct,sys,zipfile
from pathlib import Path
W=[1]*256
for x in (2,5,8,0x13,0x15,0x16,0x19,0x1a,0x1c,0x1f,0x20,0x22,0x23,0x29):W[x]=2
for x in (3,6,9,0x14,0x17,0x1b,0x24,0x25,0x26,0x2a,0x2b,0x2c,*range(0x6e,0x73),*range(0x74,0x79),0xfc,0xfd):W[x]=3
W[0x18]=5;W[0xfa]=W[0xfb]=4;W[0xfe]=W[0xff]=2
for a,b in ((0x2d,0x3e),(0x44,0x6e),(0x90,0xb0),(0xd0,0xe3)):
 for x in range(a,b):W[x]=2
for a,b in ((0x24,0x27),(0x2b,0x2d),(0x6e,0x73),(0x74,0x79)):
 for x in range(a,b):W[x]=3
for x in (0x02,0x05,0x08,0x13,0x15,0x16,0x19,0x1a,0x1c,0x1f,0x20,0x22,0x23,0x29):W[x]=2
class Dex:
 def __init__(self,b,label):
  self.b=b;self.label=label
  if b[:4]!=b'dex\n':raise ValueError('Invalid DEX '+label)
  def u32(p):return struct.unpack_from('<I',b,p)[0]
  def ul(p):
   v=s=0
   while 1:
    x=b[p];p+=1;v|=(x&127)<<s
    if x<128:return v,p
    s+=7
  self.u32=u32;self.ul=ul;self.str=[]
  for i in range(u32(0x38)):
   p=u32(u32(0x3c)+4*i);_,p=ul(p);e=b.index(b'\0',p);self.str.append(b[p:e].decode('utf8','replace'))
  self.typ=[self.str[u32(u32(0x44)+4*i)] for i in range(u32(0x40))]
  self.proto=[]
  for i in range(u32(0x48)):
   _,r,po=struct.unpack_from('<III',b,u32(0x4c)+12*i);ps=[]
   if po:
    n=u32(po);ps=[self.typ[struct.unpack_from('<H',b,po+4+2*j)[0]] for j in range(n)]
   self.proto.append((self.typ[r],ps))
  self.mid=[]
  for i in range(u32(0x58)):
   c,p,n=struct.unpack_from('<HHI',b,u32(0x5c)+8*i);r,ps=self.proto[p];self.mid.append((self.typ[c],self.str[n],r,ps))
  self.methods=[]
  for i in range(u32(0x60)):
   ci,_,_,_,_,_,cd,_=struct.unpack_from('<IIIIIIII',b,u32(0x64)+32*i)
   if not cd:continue
   p=cd;sf,p=ul(p);inf,p=ul(p);direct,p=ul(p);virt,p=ul(p)
   for count in (sf,inf):
    for _ in range(count):_,p=ul(p);_,p=ul(p)
   for count in (direct,virt):
    ix=0
    for _ in range(count):
     delta,p=ul(p);flags,p=ul(p);co,p=ul(p);ix+=delta
     code=None
     if co:
      regs,ins,outs,tries=struct.unpack_from('<HHHH',b,co);n=u32(co+12);units=list(struct.unpack_from('<'+'H'*n,b,co+16)) if n else []
      code={'registers':regs,'ins':ins,'outs':outs,'tries':tries,'units':units}
     self.methods.append((self.mid[ix],flags,code))
 def instructions(self,c):
  u=c['units'];i=0
  while i<len(u):
   x=u[i];op=x&255;w=W[op]
   if op==0 and x in (0x100,0x200,0x300):w=4+2*u[i+1] if x==0x100 else (2+4*u[i+1] if x==0x200 else 4+(u[i+1]+1)//2)
   if i+w>len(u):raise ValueError(f'Malformed opcode {op:02x} at {i}')
   yield i,op,w;i+=w
 def invokes(self,c):
  u=c['units']
  for i,op,w in self.instructions(c):
   if 0x6e<=op<=0x72 or 0x74<=op<=0x78 or op in (0xfa,0xfb,0xfc,0xfd):
    idx=u[i+1]
    if idx>=len(self.mid):continue
    x=u[i];count=((x>>8)&15) if op<0x74 or op in (0xfa,0xfb) else (x>>8)
    if op<0x74 or op in (0xfa,0xfb):
     rg=u[i+2];regs=[rg&15,(rg>>4)&15,(rg>>8)&15,(rg>>12)&15,(x>>8)&15][:count]
    else:regs=list(range(u[i+2],u[i+2]+count))
    yield i,op,self.mid[idx],regs
def parse_method(s):
 o,t=s.split('->',1);n,r=t.split('(',1);p,ret=r.split(')',1);ps=[];i=0
 while i<len(p):
  st=i
  while i<len(p) and p[i]=='[':i+=1
  if i<len(p) and p[i]=='L':i=p.index(';',i)+1
  else:i+=1
  ps.append(p[st:i])
 return o,n,ret,ps
def load(path):
 p=Path(path)
 if p.suffix.lower()=='.dex':return [Dex(p.read_bytes(),str(p))]
 out=[]
 with zipfile.ZipFile(p) as z:
  ns=[n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',Path(n).name)]
  ns.sort(key=lambda n:0 if Path(n).name=='classes.dex' else int(Path(n).stem[7:] or 1))
  out=[Dex(z.read(n),p.name+':'+n) for n in ns]
 if not out:raise ValueError('No classes*.dex in input')
 return out
def source(root):
 fs=list(Path(root).rglob('*.kt'))+list(Path(root).rglob('*.java'));decl={};dups={}
 for f in fs:
  try:s=f.read_text(encoding='utf8')
  except Exception:continue
  for n in re.findall(r'\b(?:val|var)\s+([A-Za-z_]\w*Fingerprint)\s*[:=]',s):decl.setdefault(n,[]).append(str(f))
 dups={n:p for n,p in decl.items() if len(p)>1}
 print(f'Source files={len(fs)} fingerprint declarations={len(decl)}')
 if dups:
  print('DUPLICATES:')
  for n,p in sorted(dups.items()):print(n,'=>','; '.join(p))
 else:print('No duplicate fingerprint variable declarations.')
 for f in fs:
  if not f.name.endswith('Patch.kt'):continue
  s=f.read_text(encoding='utf8');imports=set(re.findall(r'import\s+[\w.]+\.([A-Za-z_]\w*Fingerprint)',s))
  names=set(re.findall(r'\b([A-Za-z_]\w*Fingerprint)\b',s))
  missing=sorted(n for n in names if n not in decl and n not in imports)
  if missing:print('REVIEW references in',f,':',', '.join(missing))
 return 1 if dups else 0
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--apk');p.add_argument('--source-root');p.add_argument('--method');p.add_argument('--class',dest='klass');p.add_argument('--search');p.add_argument('--fingerprint',action='store_true');a=p.parse_args()
 if not a.apk and not a.source_root:p.error('Use --apk and/or --source-root')
 rc=source(a.source_root) if a.source_root else 0
 if a.apk:
  ds=load(a.apk);print('DEX files:',len(ds),'SHA256:',hashlib.sha256(Path(a.apk).read_bytes()).hexdigest());ms=[m for d in ds for m in d.methods]
  if a.method:
   target=parse_method(a.method);hits=[(d,m) for d in ds for m in d.methods if m[0]==target];print('Exact method matches:',len(hits))
   for d,m in hits:
    mid,flags,c=m;print('DEX:',d.label,'flags:',hex(flags))
    if c:
     print('registers=',c['registers'],'ins=',c['ins'],'outs=',c['outs'],'tries=',c['tries'],'code_units=',len(c['units']))
     for off,op,ref,regs in d.invokes(c):print(f' @{off}: {ref[0]}->{ref[1]}({",".join(ref[3])}){ref[2]} regs={regs}')
   if a.fingerprint:
    o,n,r,ps=target;q=lambda x:'"'+x.replace('\\','\\\\').replace('"','\\"').replace('$','\\$')+'"'
    print('val CandidateFingerprint = Fingerprint(');print('    definingClass = '+q(o)+', name = '+q(n)+', returnType = '+q(r)+',');print('    parameters = listOf('+', '.join(q(x) for x in ps)+'),');print(')')
   if len(hits)!=1:rc=1
  elif a.klass:
   for m in ms:
    if m[0][0]==a.klass:print(f'{m[0][0]}->{m[0][1]}({",".join(m[0][3])}){m[0][2]} flags={hex(m[1])}')
  elif a.search:
   for m in ms:
    s=f'{m[0][0]}->{m[0][1]}({",".join(m[0][3])}){m[0][2]}'
    if a.search.lower() in s.lower():print(s)
  else:print('Select --method, --class or --search to inspect clean DEX.')
 return rc
if __name__=='__main__':sys.exit(main())
