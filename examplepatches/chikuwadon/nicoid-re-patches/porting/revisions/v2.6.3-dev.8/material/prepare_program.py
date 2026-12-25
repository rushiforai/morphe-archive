import pathlib as P,zipfile as Z,io,sys,hashlib,json,re,collections as C,subprocess as S
import argparse
q=argparse.ArgumentParser()
q.add_argument('mpp',type=P.Path);q.add_argument('aapt2',type=P.Path);q.add_argument('out',type=P.Path);q.add_argument('--lock',type=P.Path,required=True);q.add_argument('--cache',nargs='+',type=P.Path,required=True);A0=q.parse_args()
M=A0.mpp;A=A0.aapt2;OUT=A0.out;OUT.mkdir(parents=True,exist_ok=True)
caches=A0.cache
locked=json.loads(A0.lock.read_bytes());sel={(c['group'],c['module']):c for c in locked};assert len(sel)==len(locked) and all('sha256' in c for c in locked)
# Explicit latest artifacts and genuine source byte checks.
def af(c):
 h=c['sha256'];f=next((p/(h+'.'+c['artifact'].rsplit('.',1)[1]) for p in caches if (p/(h+'.'+c['artifact'].rsplit('.',1)[1])).is_file()),None);assert f and f.stat().st_size==c['bytes'] and hashlib.sha256(f.read_bytes()).hexdigest()==h,(c,f);return f
symbols=C.defaultdict(list);classes={};owner={};locks=[]
for c in sorted(sel.values(),key=lambda c:(c['group'],c['module'],c['version'])):
 if c['sha256'] in {x['sha256']for x in locks}:continue
 f=af(c);locks.append(c);z=Z.ZipFile(f)
 if 'AndroidManifest.xml' in z.namelist() and 'R.txt'in z.namelist():
  pm=re.search(rb'\bpackage=[\"\']([\w.]+)[\"\']',z.read('AndroidManifest.xml'));assert pm
  pkg=pm[1].decode();symbols[pkg]+=z.read('R.txt').decode().splitlines()
 j=Z.ZipFile(io.BytesIO(z.read('classes.jar'))) if 'classes.jar'in z.namelist() else z
 for n in j.namelist():
  if not n.endswith('.class')or n.startswith('META-INF/')or n=='module-info.class':continue
  b=j.read(n)
  if n in classes:assert classes[n]==b,(n,owner[n],c['module']);continue
  classes[n]=b;owner[n]=c['group']+':'+c['module']+':'+c['version']
(OUT/'inputs.lock.json').write_text(json.dumps(locks,indent=2)+'\n');(OUT/'owners.json').write_text(json.dumps(owner,sort_keys=True)+'\n')
with Z.ZipFile(OUT/'program.jar','w',Z.ZIP_DEFLATED) as z:
 for n,b in sorted(classes.items()):
  ent=Z.ZipInfo(n,(2026,12,24,0,0,0));ent.compress_type=Z.ZIP_DEFLATED;z.writestr(ent,b)
# Real linked ARSC IDs, including existing Material resource subset.
T=Z.ZipFile(M);payload=T.read('nicoid/resources.zip');(OUT/'resources.apk').write_bytes(payload)
txt=S.check_output([str(A),'dump','resources',str(OUT/'resources.apk')],text=True);ids={}
for m in re.finditer(r'(?m)^    resource (0x[0-9a-f]+) ([^/\s]+)/([^\s]+)',txt):
 h,t,n=m.groups();k=t+'/'+(n.replace('.','_') if t=='style' else n);v=int(h,16);assert k not in ids or ids[k]==v;ids[k]=v
(OUT/'linked-ids.json').write_text(json.dumps(ids,sort_keys=True)+'\n')
missing={};rc=OUT/'r-src'
for pkg,s in sorted(symbols.items()):
 vals=C.defaultdict(dict);arrays={};indices={};rows2=[x.split(maxsplit=3) for x in s if x];m=[]
 for kind,ty,n,v in rows2:
  vals.setdefault(ty,{})
  if ty=='styleable':
   if kind=='int[]':arrays[n]=[int(x,0) for x in re.findall(r'0x[0-9a-f]+',v)];indices[n]={}
  else:
   k=ty+'/'+n
   if k not in ids:m.append(k);continue
   if n in vals[ty]:assert vals[ty][n]==ids[k]
   vals[ty][n]=ids[k]
 for kind,ty,n,v in rows2:
  if ty!='styleable' or kind!='int':continue
  group=max((x for x in arrays if n.startswith(x+'_')),key=len);i=int(v,0);rid=arrays[group][i];name=n[len(group)+1:];loc=rid>>24!=1
  if loc:
   rid=ids.get('attr/'+name)
   if rid is None:m.append('styleable/'+group+' attr/'+name)
  prior=indices[group].get(n);assert prior is None or prior==rid
  indices[group][n]=rid
 for n,v in arrays.items():
  a=indices[n];assert len(a)==len(v),(pkg,n,len(a),len(v))
  if None in a.values():arrays[n]=None;continue
  q=sorted(set(a.values()));assert len(q)==len(a),(pkg,n,a)
  arrays[n]=q
  for k,id in a.items():vals['styleable'][k]=q.index(id)
 f=rc/P.Path(pkg.replace('.','/'))/'R.java';f.parent.mkdir(parents=True,exist_ok=True)
 p=['package '+pkg+';','public final class R {']
 for ty,v in sorted(vals.items()):
  p.append('public static final class '+ty+' {')
  for n,i in sorted(v.items()):p.append(f'public static int {n}=0x{i:08x};')
  if ty=='styleable':
   for a,vv in sorted(arrays.items()):
    if vv is not None:p.append('public static int[] '+a+'={'+','.join('0x%08x'%i for i in vv)+'};')
  p.append('}')
 p.append('}');f.write_text('\n'.join(p)+'\n');missing[pkg]=sorted(set(m))
(OUT/'missing-r.json').write_text(json.dumps(missing,indent=2)+'\n')
print('verified',len(locks),'official inputs;',len(classes),'classes;',len(ids),'linked resource IDs;',sum(len(v)for v in missing.values()),'unmapped R names (omitted, no invented IDs)')
