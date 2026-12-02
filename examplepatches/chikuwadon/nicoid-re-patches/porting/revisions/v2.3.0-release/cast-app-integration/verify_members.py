#!/usr/bin/env python3
"""Independent whole-APK static inventory and conservative member-resolution screen.
Does not substitute for ART verifier or resolve dynamic/reflection/external framework behavior.
"""
import argparse, collections, hashlib, io, json, re, struct, zipfile, zlib
from pathlib import Path
p=argparse.ArgumentParser();p.add_argument('apk',type=Path);p.add_argument('smali',type=Path);p.add_argument('out',type=Path);a=p.parse_args();sha=lambda b:hashlib.sha256(b).hexdigest()
classes={};types=set();dex_count=0;methods=set();fields=set();dextotal=0
with zipfile.ZipFile(a.apk) as z:
 assert z.testzip() is None and len(z.namelist())==len(set(z.namelist()))
 for n in z.namelist():
  assert not n.startswith('/') and '..' not in n.split('/') and '\\' not in n,n
  if not re.fullmatch(r'classes(?:[0-9]+)?\.dex',n):continue
  b=z.read(n);assert (a.smali/n).read_bytes()==b,'smali audit input differs'
  u=lambda off:struct.unpack_from('<I',b,off)[0];assert u(32)==len(b) and u(8)==zlib.adler32(b[12:]) and b[12:32]==hashlib.sha1(b[32:]).digest();dex_count+=1;dextotal+=len(b)
  ns,so,nt,to=u(56),u(60),u(64),u(68)
  def string(i):
   off=u(so+4*i)
   while b[off]&128:off+=1
   off+=1;return b[off:b.index(0,off)].decode('utf-8',errors='surrogateescape')
  ts=[string(u(to+4*i)) for i in range(nt)];types.update(ts);nc,co=u(96),u(100)
  for i in range(nc):
   t=ts[u(co+32*i)];assert t not in classes,t;classes[t]=n
 print('DEX count',dex_count,'classes',len(classes),'unique type IDs',len(types),'DEX bytes',dextotal)
 entries=set(z.namelist()); assert all(n not in entries for n in ['assets/nend_button_cancel.png','assets/nend_information_icon.png','play-services-ads-base.properties','play-services-ads-identifier.properties','play-services-ads-lite.properties','play-services-ads.properties','play-services-gass.properties']);print('PASS seven obsolete root assets absent')
# Parse definitions and actual instruction operands. Do not treat string literals as references.
info={};refs=[];nmethods=nfields=0
for f in a.smali.rglob('*.smali'):
 if not f.is_file():continue
 s=f.read_text(errors='surrogateescape');owner=None;sup=None;interfaces=[];ms=set();fs=set();cur='';
 for line in s.splitlines():
  line=line.strip()
  if line.startswith('.class '):owner=line.split()[-1]
  elif line.startswith('.super '):sup=line.split()[-1]
  elif line.startswith('.implements '):interfaces.append(line.split()[-1])
  elif line.startswith('.method '):cur=line.split()[-1];ms.add(cur)
  elif line.startswith('.field '):fs.add(line.split(' = ',1)[0].split()[-1])
  elif line.startswith('.end method'):cur=''
  elif cur and line.startswith(('invoke-','iget','iput','sget','sput')):
   for m in re.finditer(r'(L[^\s,;]+;)->([^\s,]+)',line.split(' #',1)[0]):
    target,member=m.groups();kind='method' if '(' in member else 'field';refs.append((owner,cur,target,member,kind,line.split()[0]))
 assert owner in classes and owner not in info,(owner,f);info[owner]=(sup,interfaces,ms,fs);nmethods+=len(ms);nfields+=len(fs)
assert set(info)==set(classes); print('PASS all disassembled class definitions exact',len(info),'methods',nmethods,'fields',nfields,'instruction member refs',len(refs))
# A missing member with an external ancestor is indeterminate rather than a linkage failure.
def resolve(owner,member,kind,opcode):
 if owner not in info:return 'external_owner'
 todo=[owner];seen=set();external=False
 while todo:
  t=todo.pop()
  if not t or t in seen:continue
  seen.add(t)
  if t not in info:
   if t!='Ljava/lang/Object;':external=True
   else:
    # Object's public methods are inherited, not necessarily defined locally.
    if kind=='method' and member in {'equals(Ljava/lang/Object;)Z','hashCode()I','toString()Ljava/lang/String;','getClass()Ljava/lang/Class;','clone()Ljava/lang/Object;','finalize()V','wait()V','wait(J)V','wait(JI)V','notify()V','notifyAll()V'}:return 'external_ancestor'
   continue
  sup,interfaces,ms,fs=info[t]
  if member in (ms if kind=='method' else fs):return 'resolved'
  if kind=='method' and member.startswith('<init>('):break
  todo.extend([sup,*interfaces])
 return 'external_ancestor' if external else 'unresolved_internal'
counts=collections.Counter();unresolved=[]
for r in refs:
 k=resolve(*r[2:]);counts[k]+=1
 if k=='unresolved_internal':unresolved.append(r)
print('Member screening counts',dict(counts));print('Unresolved internal unique targets',len({(r[2],r[3]) for r in unresolved}))
for r in unresolved[:35]:print('REVIEW',*r)
a.out.write_text(json.dumps({'classes':len(classes),'dex_count':dex_count,'types':len(types),'methods':nmethods,'fields':nfields,'instruction_refs':len(refs),'member_counts':dict(counts),'unresolved_internal':unresolved},ensure_ascii=True,indent=2)+'\n')

raise SystemExit(int(bool(unresolved)))
