"""Verify all added compiled XML references in the actual resource payload.
Optionally check relocated class names against actual MPP DEX descriptors."""
import argparse, pathlib as P,json,zipfile as Z,io,re,subprocess as S,sys,collections as C
from merge_manifest import parse,U16,U32,NO
p=argparse.ArgumentParser()
p.add_argument('plan',type=P.Path);p.add_argument('apk',type=P.Path);p.add_argument('mpp',type=P.Path);p.add_argument('repo',type=P.Path);p.add_argument('aapt2',type=P.Path)
a=p.parse_args();plan=json.loads(a.plan.read_bytes());z=Z.ZipFile(a.apk)
d=S.check_output([str(a.aapt2),'dump','resources',str(a.apk)],text=True)
ids={int(r,16):k for r,k in re.findall(r'(?m)^    resource (0x[0-9a-f]+) (\S+)',d)}
refs=C.Counter();classes=set();count=0;forbidden=set()
for n in plan['addedFiles']:
 if not n.endswith('.xml'):continue
 count+=1;b=z.read(n);ss,raw,flag,ri,nodes=parse(b)
 for ty,node in nodes:
  if ty!=0x102:continue
  tag=ss[U32(node,20)]
  if tag.startswith('app.nicoid.castvendor.'):classes.add(tag)
  if tag.startswith(('androidx.','android.support.')):forbidden.add((n,tag))
  off=16+U16(node,24);sz=U16(node,26);num=U16(node,28)
  for i in range(num):
   at=off+i*sz;name=ss[U32(node,at+4)];datatype=node[at+15];v=U32(node,at+16)
   if datatype in (1,2,7,8) and v>>24==0x7f:
    assert v in ids,(n,name,hex(v));refs[ids[v]]+=1
   if datatype==3 and v!=NO and name in ('class','name'):
    val=ss[v]
    if val.startswith('app.nicoid.castvendor.'):classes.add(val)
    if val.startswith(('androidx.','android.support.')):forbidden.add((n,val))
assert not forbidden,forbidden
# Binary resource table references are validated for all entries added.
added={x['name'] for x in plan['additions']}
for c in re.split(r'(?m)(?=^    resource )',d)[1:]:
 first,body=c.split('\n',1);k=first.split()[2]
 if k not in added:continue
 body=body.split('\n  type ')[0]
 for t,n in re.findall(r'[@?]([\w]+)/([\w.$]+)',body):
  assert t+'/'+n in ids.values(),(k,t+'/'+n)
 for i in re.findall(r'[@?]0x(7f[0-9a-f]{6})',body):
  assert int(i,16) in ids,(k,i)
sys.path.insert(0,str(a.repo/'porting/revisions/v2.3.2-dependency-audit'));from audit_dependencies import Dex
m=Z.ZipFile(a.mpp);cast=Z.ZipFile(io.BytesIO(m.read('nicoid/cast-sdk.zip')))
descs=set()
for n in cast.namelist():
 if re.fullmatch(r'sdk-\d+.dex',n):descs|=Dex(cast.read(n)).classes.keys()
missing=[c for c in classes if 'L'+c.replace('.','/')+';' not in descs]
assert not missing,missing
print('PASS',count,'added binary XML,',sum(refs.values()),'actual local references,',len(classes),'relocated class targets present:',sorted(classes), 'all added ARSC references resolved')
