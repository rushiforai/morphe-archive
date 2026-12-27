#!/usr/bin/env python3
"""Internal ABI review for added call and field edges in all changed APK definitions.
APK-only: Android/JDK/platform inheritance is reported separately, not claimed verified."""
import sys,zipfile,re,json
from pathlib import Path
from collections import Counter
sys.path.insert(0,sys.argv[3])
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify import dalvik
old,new=map(Path,sys.argv[1:3]);lock=json.loads(Path(sys.argv[4]).read_text())
scope={x[1:-1] for x in set(lock['apk_scope']['changed'])|set(lock['apk_scope']['added'])}
def inventory(path):
 classes={}
 with zipfile.ZipFile(path) as z:
  for name in z.namelist():
   if not re.fullmatch(r'classes\d*\.dex',name):continue
   d=DexFile(z.read(name))
   for c in d.classes:
    n=decode(c.name)
    assert n not in classes,n
    classes[n]=c
 return classes
def edges(classes):
 out=set()
 for n in scope:
  if n not in classes:continue
  c=classes[n];c.parseData()
  for m in c.data.methods:
   if not m.code:continue
   src=decode(m.id.name)+decode(m.id.desc)
   for i in m.code.bytecode:
    if i.type in dalvik.INVOKE_TYPES:
     ref=c.dex.method_id(i.args[0]);kind='method';static=(i.type==dalvik.InvokeStatic)
    elif i.type in (dalvik.InstanceGet,dalvik.InstancePut,dalvik.StaticGet,dalvik.StaticPut):
     static=i.type in (dalvik.StaticGet,dalvik.StaticPut);ref=c.dex.field_id(i.args[1 if static else 2]);kind='field'
    else:continue
    out.add((n,src,kind,static,decode(ref.cname),decode(ref.name),decode(ref.desc)))
 return out
a,b=inventory(old),inventory(new);newedges=edges(b)-edges(a)
stats=Counter();review=[]
def find(t,k,m,d,seen=None):
 seen=seen or set()
 if t in seen:return (None,None,False)
 seen.add(t)
 if t not in b:return (None,None,True)
 c=b[t];c.parseData();external=False
 for x in (c.data.methods if k=='method' else c.data.fields):
  if decode(x.id.name)==m and decode(x.id.desc)==d:return (t,x.access,False)
 if m=='<init>':return (None,None,False)
 parents=[*map(decode,c.interfaces),*([decode(c.super)] if c.super else [])]
 for p in parents:
  found,access,ext=find(p,k,m,d,seen);external|=ext
  if found:return found,access,external
 return (None,None,external)
def pkg(n):return n.rsplit('/',1)[0] if '/' in n else ''
def is_subtype(child,parent):
 pending=[child];seen=set()
 while pending:
  t=pending.pop()
  if t==parent:return True
  if t in seen or t not in b:continue
  seen.add(t);c=b[t]
  pending+=list(map(decode,c.interfaces))+([decode(c.super)] if c.super else [])
 return False
for edge in sorted(newedges):
 src,m,k,static,owner,name,desc=edge
 if owner not in b:
  stats['external direct']+=1;review.append((*edge,'EXTERNAL_DIRECT'));continue
 if not b[owner].access&1 and pkg(owner)!=pkg(src):
  stats['class package mismatch']+=1;review.append((*edge,'CLASS_PACKAGE_MISMATCH'));continue
 found,access,ext=find(owner,k,name,desc)
 if not found:
  stats['external ancestor/unresolved' if ext else 'missing internal']+=1
  review.append((*edge,'EXTERNAL_ANCESTOR' if ext else 'MISSING_INTERNAL'));continue
 if bool(access&8)!=static:
  stats['static mismatch']+=1;review.append((*edge,'STATIC_MISMATCH'));continue
 if access&2 and found!=src:
  stats['private cross-class']+=1;review.append((*edge,'PRIVATE_CROSS_CLASS'));continue
 if not access&(1|2|4) and pkg(found)!=pkg(src):
  stats['package mismatch']+=1;review.append((*edge,'PACKAGE_MISMATCH'));continue
 if access&4 and pkg(found)!=pkg(src) and not is_subtype(src,found):
  stats['protected mismatch']+=1;review.append((*edge,'PROTECTED_MISMATCH'));continue
 stats['resolved internal']+=1
out=Path(sys.argv[5]);out.write_text('\n'.join('\t'.join(map(str,x)) for x in review)+'\n')
print('added call/field ABI edges',len(newedges),dict(stats))
assert not any(stats[k] for k in ('missing internal','static mismatch','private cross-class','package mismatch','class package mismatch','protected mismatch')),'unexpected internal linkage'
