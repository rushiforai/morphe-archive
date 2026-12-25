"""AndroidX Cast resource closure v2.6.3-dev.7.
No stock APK required for CI: payload contains full compiled resource table.
Link genuine official resource definitions and qualified file variants into isolated
vendor aliases; merge only new entries. Validate existing resources unchanged.
"""
import argparse, collections as C, copy, hashlib, io, json, pathlib as P, re, struct, subprocess as S, sys, zipfile as Z, xml.etree.ElementTree as X
Q=argparse.ArgumentParser()
for arg in ('mpp','apk','catalog','tools','smali','desktop','repo','out'): Q.add_argument(arg,type=P.Path)
Q.add_argument('--cache',nargs='+',type=P.Path,required=True);Q.add_argument('--extra',type=P.Path,required=True);Q.add_argument('--drift',type=P.Path);Q.add_argument('--modules',nargs='+',default=['core','core-ktx','activity','fragment','appcompat','appcompat-resources','drawerlayout','recyclerview','mediarouter','media','navigationevent','customview-poolingcontainer','activity-ktx','emoji2','emoji2-views-helper','lifecycle-process'])
A=Q.parse_args();O=A.out.resolve();O.mkdir(parents=True,exist_ok=True)
def must(c,m):
 if not c:raise ValueError(m)
def sha(b):return hashlib.sha256(b).hexdigest()
def run(*a):S.run(list(map(str,a)),check=True)
apt=A.tools/'aapt2';boot=A.tools/'android36.jar'
must(sha(apt.read_bytes())=='d0c30c343c61bfdc837abd02e195741dba7407bcb61ca34e037bcc1dc26ea06c','aapt2 hash')
must(sha(boot.read_bytes())=='2642c84655ceb87e009f04b279b4c60edcc1a869de80c707322f6c3da3b687fd','platform hash')
must(sha(A.desktop.read_bytes())=='75553a93e8fe8e12032a0e0ce1129191a8acd6e8198362e43dc2611214e5ead0','desktop hash')
PKG='com.sauzask.nicoid.hls';VENDOR='app.nicoid.castvendor.'
for prefix,uri in [('android','http://schemas.android.com/apk/res/android'),('app','http://schemas.android.com/apk/res-auto'),('aapt','http://schemas.android.com/aapt'),('tools','http://schemas.android.com/tools'),('xliff','urn:oasis:names:tc:xliff:document:1.2')]:X.register_namespace(prefix,uri)
def dump(p):
 s=S.check_output([str(apt),'dump','resources',str(p)],text=True);r={}
 for c in re.split(r'(?m)(?=^    resource )',s)[1:]:
  h,c=c.strip().split('\n',1);q=h.split();r[q[2]]=(int(q[1],16),h+'\n'+c.split('\n  type ')[0].rstrip())
 return r
m=Z.ZipFile(A.mpp);payload=m.read('nicoid/resources.zip');oldzip=Z.ZipFile(io.BytesIO(payload));pb=O/'baseline.apk';pb.write_bytes(payload)
apk=pb if A.apk.name=='-' else A.apk;base=Z.ZipFile(apk)
must(oldzip.read('resources.arsc')==base.read('resources.arsc'),'APK/Mpp source table mismatch')
must(oldzip.read('AndroidManifest.xml')==base.read('AndroidManifest.xml'),'APK/Mpp Manifest differs')
table=dump(apk);origin={k:id for k,(id,_) in table.items()};ids=dict(origin);baseline=set(ids)
print('Baseline',len(ids),'resource IDs',flush=True)
rows={r['a']:r for p in (A.catalog,A.extra) for r in json.load(p.open())}
selected=A.modules;donors={};symbols={};modules={};oldmods={};manifests={}
def artifact(r):
 h=r['sha256'];ext=r['artifact'].rsplit('.',1)[1];f=next((p/(h+'.'+ext) for p in A.cache if (p/(h+'.'+ext)).is_file()),None);must(f is not None,'missing '+r['artifact']);b=f.read_bytes();must(sha(b)==h,'donor SHA '+r['artifact']);return Z.ZipFile(io.BytesIO(b))
def canon(e):return (e.tag,tuple(sorted(e.attrib.items())),(e.text or '').strip(),tuple((canon(x),(x.tail or '').strip())for x in e))
def rescanon(row):
 if row[0]=='value':return canon(row[1])
 if row[1].endswith('.xml'):return canon(X.fromstring(row[2]))
 return row[2]
def keyname(e):
 return e.get('type',e.tag)+'/'+e.get('name','')
def choose_attr(a,b,k):
 # Empty references to an existing attr do not redeclare its type.
 def f(e):return bool(e.get('format') or list(e))
 if not f(a):return b
 if not f(b):return a
 if canon(a)==canon(b):return a
 # Android merge allows repeated equivalent attr definitions.
 must(a.get('format')==b.get('format') and {canon(x)for x in a}=={canon(x)for x in b},'conflicting official attr '+k+' '+str(canon(a))+' / '+str(canon(b)))
 return a
def collect(z):
 d={}
 def put(k,q,row):
  prior=d.get((k,q))
  if prior:
   if k.startswith('attr/'):
    d[k,q]=('value',choose_attr(prior[1],row[1],k));return
   must(rescanon(prior)==rescanon(row),'official duplicate '+str((k,q)))
  d[k,q]=row
 for n in sorted(z.namelist()):
  if not n.startswith('res/') or n.endswith('/'):continue
  _,folder,f=n.split('/');ty,_,q=folder.partition('-');b=z.read(n)
  if ty=='values':
   for el in X.fromstring(b):
    if el.tag in ('public','public-group','java-symbol','eat-comment','skip'):continue
    if el.tag=='declare-styleable':
     for at in el.findall('attr'):
      if not at.get('name','').startswith('android:'):put(keyname(at),q,('value',copy.deepcopy(at)))
     continue
    must(el.get('name') and ':' not in el.get('name'),'unsupported value '+str(el.attrib));put(keyname(el),q,('value',el))
  else:
   nm=re.sub(r'(?:\.9)?\.[^.]+$','',f);put(ty+'/'+nm,q,('file',n,b))
 return d
full={};oldfull={}
for mod in selected:
 r=rows[mod];z=artifact(r['candidate']);old=artifact(r['embedded_baseline']) if r.get('embedded_baseline') else None
 must('AndroidManifest.xml' in z.namelist(),'expected runtime AAR '+mod)
 root=X.fromstring(z.read('AndroidManifest.xml'));pkg=root.get('package');symbols[mod]=(pkg,[x.split(maxsplit=3) for x in z.read('R.txt').decode().splitlines()]);manifests[mod]=root
 donors[mod]=[r[x]['sha256'] for x in ('embedded_baseline','candidate') if r.get(x)]
 now=collect(z);prev=collect(old) if old else {}
 modules[mod]=now;oldmods[mod]=prev
 # Ordinary AAR shared attrs/ids are coalesced; conflicting names are not arbitrarily overwritten.
 for k,row in now.items():
  if k in full:
   if k[0].startswith('attr/'):full[k]=('value',choose_attr(full[k][1],row[1],k[0]))
   elif k[0].startswith('id/'):must(not list(row[1]),'non-id declaration '+str(k))
   else:must(rescanon(full[k])==rescanon(row),'cross-module resource collision '+mod+' '+str(k))
  else:full[k]=row
 # Report Manifest deltas separately, ignoring only SDK and tools merger directive.
 ns='{http://schemas.android.com/apk/res/android}';sdk=root.find('uses-sdk');must(sdk is None or int(sdk.get(ns+'minSdkVersion','1'))<=26,'AAR min SDK exceeds Cast lane: '+mod)
 if mod not in ('emoji2','lifecycle-process'):
  def mc(root):
   if root is None:return ()
   return tuple(canon(x) for x in root if x.tag!='uses-sdk')
  prior=X.fromstring(old.read('AndroidManifest.xml')) if old else None
  must(mc(root)==mc(prior) or (mod in ('media','mediarouter') and prior is not None),'Manifest change '+mod+' '+str(mc(root)))
 print(mod,'qualified source entries',len(now), 'R rows',len(symbols[mod][1]),flush=True)
# Include actual declarations for local @+id names in XML.
REF=re.compile(r'(?<![\w])@\+?([A-Za-z_][\w]*)/([\w.]+)(?![\w.:])')
NEWID=re.compile(r'@\+id/([\w.]+)')
for row in list(full.values()):
 s=X.tostring(row[1],encoding='unicode') if row[0]=='value' else row[2].decode() if row[1].endswith('.xml') else ''
 for n in NEWID.findall(s):
  k=('id/'+n,'')
  if k not in full:full[k]=('value',X.Element('item',{'type':'id','name':n}))
# Mark all meaningful new/removed/changed variants for isolation. Global
# attr/id IDs remain shared: Android View lookup and host theme ABI require them.
alias_set=set();semantic={}
for mod,now in modules.items():
 prev=oldmods[mod]
 # media and MR already current, compare current to itself for semantic diff
 if mod in ('media','mediarouter'):prev=now
 changed={k for k in set(now)|set(prev) if k not in now or k not in prev or rescanon(now[k])!=rescanon(prev[k])};semantic[mod]=sorted(k[0]+'@'+k[1] for k in changed)
 for k,q in changed:
  if k in baseline and not k.startswith(('attr/','id/')) and any(x==k for x,_ in now):alias_set.add(k)
# Relocation of a concrete class in XML is required even if bytes are the
# same as a previous upstream AAR. Preserve original stock XML.
def class_rewrite(s):
 return re.sub(r'(?<![\w.])(?:androidx|android\.support)\.[A-Za-z0-9_.]+\b',lambda m:VENDOR+m.group(0),s)
def sat(row):
 if row[0]=='file' and row[1].endswith('.xml'):
  x=X.fromstring(row[2]);return any(e.tag.startswith(('androidx.','android.support.')) or any(k.split('}')[-1] in ('class','name') and v.startswith(('androidx.','android.support.')) for k,v in e.attrib.items())for e in x.iter())
 elif row[0]=='value':
  return any(e.tag=='item' and e.get('name')=='viewInflaterClass' and (e.text or '').strip().startswith('androidx.') for e in row[1].iter())
 return False
for (k,q),r in full.items():
 if k in baseline and not k.startswith(('attr/','id/')) and sat(r):alias_set.add(k)
# Keep previous isolated media/chooser layouts isolated through this revision;
# source variants are regenerated only from exact pinned official AARs.
drift=json.loads(A.drift.read_bytes()) if A.drift else {}
sourcekeys={k for k,q in full}
generated_original={}
for k in sorted(drift):
 if '/$' in k:
  match=re.fullmatch(r'(drawable)/\$(.+)__([0-9]+)',k);must(match and match.group(1)+'/'+match.group(2) in sourcekeys,'unknown generated resource '+k)
  par=match.group(1)+'/'+match.group(2);alias_set.add(par);generated_original[k]=par
 else:
  must(k in sourcekeys and k in baseline and not k.startswith(('id/','attr/')),'unapproved actual drift '+k)
  alias_set.add(k)
for k,q in full:
 if k.startswith('layout/') and ('layout/nicoid_cast6_'+k.split('/')[1]) in baseline:alias_set.add(k)
def parent(el):
 p=el.get('parent')
 if p is None and '.' in el.get('name',''): return el.get('name').rsplit('.',1)[0]
 if p and p.startswith('@style/'):return p[7:]
 if p and not p.startswith(('@','?','android:')):return p
 return None
def refs(row):
 if row[0]=='value':
  x=row[1];v=set(t+'/'+n for t,n in REF.findall(X.tostring(x,encoding='unicode')))
  if x.tag=='style' and parent(x):v.add('style/'+parent(x))
 elif row[1].endswith('.xml'):v=set(t+'/'+n for t,n in REF.findall(X.tostring(X.fromstring(row[2]),encoding='unicode')))
 else:v=set()
 return v
edges={k:set()for k,q in full}
for (k,q),r in full.items():edges[k]|=refs(r)
# Closure: styles and layouts referring to a newer isolated definition
# must use an isolated variant rather than mutate shared original XML/theme.
while True:
 more={k for k,v in edges.items() if k in baseline and not k.startswith(('id/','attr/')) and v&alias_set}-alias_set
 if not more:break
 alias_set|=more
def alias(k):
 ty,nm=k.split('/',1)
 return ty+'/'+(('NicoidCast7.' if ty=='style' else 'nicoid_cast7_')+nm) if k in alias_set else k
mapped={k:alias(k)for k,q in full};adds={mapped[k] for k,q in full if mapped[k] not in baseline}
# AAPT-generated inline animated-vector entries come from a pinned official XML.
# Preserve their linked identity and all generated child definitions.
generated_add={k.replace('$','$nicoid_cast7_') for k,parent in generated_original.items() if parent in alias_set}
adds|=generated_add
# R scalar declarations need source definition; styleables handled from exact
# R.txt and linked app-wide attr IDs below.
allnames={k.replace('.','_') if k.startswith('style/') else k:k for k,q in full}
basejava={k.replace('.','_') if k.startswith('style/') else k:k for k in baseline}
missing=set()
for mod,(pkg,ss) in symbols.items():
 for kind,ty,n,v in ss:
  if ty!='styleable' and ty+'/'+n not in allnames and ty+'/'+n not in basejava:missing.add((mod,ty+'/'+n))
must(not missing,'missing source R declarations '+str(sorted(missing)))
# API guard for startup provider: do not initialize new API24+ libraries in
# legacy normal app process before the Cast lane's existing API26 boundary.
startup='bool/nicoid_cast7_startup_enabled'
must(startup not in baseline and startup not in adds,'guard ID collision')
for q,v in [('', 'false'),('v26','true')]:
 el=X.Element('bool',{'name':startup.split('/')[1]});el.text=v;full[startup,q]=('value',el)
mapped[startup]=startup;adds.add(startup)
used=set(ids.values())
for k in sorted(adds):
 ty=k.split('/')[0]
 occupied=[v for n,v in ids.items() if n.startswith(ty+'/')]
 if occupied:i=max(occupied)+1;must(i&0xffff!=0,'resource type full '+ty)
 else:
  typeid=max((v>>16)&255 for v in used)+1;must(typeid<256,'type ID overflow');i=0x7f000000|(typeid<<16)
 must(i not in used,'new ID conflict');used.add(i);ids[k]=i
print('Aliased',len(alias_set),'new genuine+policy definitions',len(adds),flush=True)
# Only aliases/adds get committed. Existing official definitions are available
# to the linker as exact (non-emitted) dependency definitions. Attributes that
# already exist use original IDs and official source declarations.
res=O/'res';res.mkdir(exist_ok=True);values=C.defaultdict(lambda:X.Element('resources'))
def rewrite_refs(s):
 s=re.sub(r'@id/android:([\w.]+)',r'@android:id/\1',s)
 return REF.sub(lambda m:m.group(0).replace(m.group(1)+'/'+m.group(2),mapped.get(m.group(1)+'/'+m.group(2),m.group(1)+'/'+m.group(2))),s)
theme_bridges={'style/Theme.MediaRouter':'style/AlertDialog.AppCompat','style/Theme.MediaRouter.Light':'style/AlertDialog.AppCompat.Light'}
def edit_xml(x,k,q):
 x=copy.deepcopy(x)
 # Vendor-only bridge: MediaRouteControllerDialog first runs the new
 # AlertDialog.onCreate() and then installs its own MR layout. Do not let
 # that first inflation resolve the host's stock AlertDialogLayout class.
 if k in theme_bridges and q=='':
  must(k in alias_set and theme_bridges[k] in alias_set and not any(a.get('name')=='alertDialogStyle' for a in x),'theme bridge precondition '+k)
  X.SubElement(x,'item',{'name':'alertDialogStyle'}).text='@'+theme_bridges[k]
 if x.tag=='style':
  p=parent(x)
  if p:x.set('parent',mapped.get('style/'+p,'style/'+p)[6:])
  # Explicit empty parent never implies a parent from the alias prefix.
  elif x.get('parent') is None and mapped[k]!=k:x.set('parent','')
 if x.get('name') and k in mapped:x.set('name',mapped[k].split('/',1)[1])
 for e in x.iter():
  if e.tag.startswith(('androidx.','android.support.')):e.tag=VENDOR+e.tag
  for a,v in list(e.attrib.items()):
   if a.split('}')[-1] in ('class','name') and v.startswith(('androidx.','android.support.')):v=VENDOR+v
   e.set(a,rewrite_refs(v))
  if e.text:
   if e.tag=='item' and e.get('name')=='viewInflaterClass' and e.text.strip().startswith('androidx.'):e.text=class_rewrite(e.text)
   e.text=rewrite_refs(e.text)
  if e.tail:e.tail=rewrite_refs(e.tail)
 return x
allfiles={};external=set()
for (k,q),r in sorted(full.items()):
 outkey=mapped[k];t,n=outkey.split('/',1)
 if r[0]=='value':
  el=edit_xml(r[1],k,q);values[q].append(el)
  if el.tag=='style':
   for i in el.findall('item'):
    nm=i.get('name','')
    if nm and ':' not in nm:external.add('attr/'+nm)
 elif r[1].endswith('.xml'):
  name=P.Path(r[1]).name;nm= name[len(k.split('/',1)[1]):];path=str(P.Path(r[1]).parent/(n+nm));x=edit_xml(X.fromstring(r[2]),k,q);b=X.tostring(x,encoding='utf-8',xml_declaration=True);allfiles[path]=b
  for e in x.iter():
   for at in e.attrib:
    if at.startswith(('{http://schemas.android.com/apk/res-auto}','{http://schemas.android.com/apk/res/'+PKG+'}')):external.add('attr/'+at.split('}')[-1])
 else:
  name=P.Path(r[1]).name;nm=name[len(k.split('/',1)[1]):];path=str(P.Path(r[1]).parent/(n+nm));allfiles[path]=r[2]
 external|={mapped.get(r,r) for r in refs(r)}
declared={mapped[k] for k,q in full};external-=declared
# Existing theme attribute reference may be ?attr/foo without @attr/foo.
for x in values.values():
 for a in re.findall(r'\?(?:attr/)?([A-Za-z_]\w*)\b',X.tostring(x,encoding='unicode')):
  if 'attr/'+a in baseline:external.add('attr/'+a)
for b in allfiles.values():
 if b.startswith((b'<?xml',b'<')):
  for a in re.findall(r'\?(?:attr/)?([A-Za-z_]\w*)\b',b.decode()):
   if 'attr/'+a in baseline:external.add('attr/'+a)
external-=declared;must(external<=baseline,'unlinked dependency '+str(sorted(external-baseline)))
# Link-only stubs: use correct attr format extracted from baseline; not merged.
for k in sorted(external):
 t,n=k.split('/',1)
 if t=='style':X.SubElement(values[''],'style',{'name':n,'parent':''})
 elif t=='attr':
  # If no official declaration is available, the stable old attr ID is
  # bound with default any; this is a link stub, not an emitted format.
  X.SubElement(values[''],'attr',{'name':n})
 elif t=='id':X.SubElement(values[''],'item',{'type':'id','name':n})
 elif t=='integer':X.SubElement(values[''],'integer',{'name':n}).text='0'
 elif t=='dimen':X.SubElement(values[''],'dimen',{'name':n}).text='1dp'
 elif t=='bool':X.SubElement(values[''],'bool',{'name':n}).text='false'
 elif t=='color':X.SubElement(values[''],'color',{'name':n}).text='#000000'
 elif t=='string':X.SubElement(values[''],'string',{'name':n}).text='link-only'
 elif t=='drawable':X.SubElement(values[''],'item',{'type':'drawable','name':n}).text='@null'
 elif t in ('layout','anim','animator','interpolator','xml'):X.SubElement(values[''],'item',{'type':t,'name':n}).text='@null'
 else:raise ValueError('unsupported external '+k)
for q,x in sorted(values.items()):
 d=res/('values'+('-'+q if q else ''));d.mkdir(exist_ok=True);(d/'donor.xml').write_bytes(X.tostring(x,encoding='utf-8',xml_declaration=True))
for n,b in sorted(allfiles.items()):
 f=O/n;f.parent.mkdir(parents=True,exist_ok=True);f.write_bytes(b)
(O/'stable.txt').write_text(''.join(f'{PKG}:{k} = 0x{i:08x}\n' for k,i in sorted(ids.items())))
(O/'adds.txt').write_text(''.join(f'{PKG}:{k} = 0x{ids[k]:08x}\n' for k in sorted(adds)))
manifest=O/'link-manifest.xml';manifest.write_text(f'<manifest package="{PKG}" xmlns:android="http://schemas.android.com/apk/res/android"><uses-sdk android:minSdkVersion="14" android:targetSdkVersion="36"/><application><provider android:name="app.nicoid.castvendor.androidx.startup.InitializationProvider" android:authorities="{PKG}.nicoid-cast7-startup" android:exported="false" android:enabled="@bool/nicoid_cast7_startup_enabled"><meta-data android:name="app.nicoid.castvendor.androidx.emoji2.text.EmojiCompatInitializer" android:value="androidx.startup"/><meta-data android:name="app.nicoid.castvendor.androidx.lifecycle.ProcessLifecycleInitializer" android:value="androidx.startup"/></provider></application></manifest>')
flat=O/'flat.zip';donor=O/'donor.apk'
run(apt,'compile','--dir',res,'-o',flat);run(apt,'link','-I',boot,'--manifest',manifest,'--stable-ids',O/'stable.txt','--no-auto-version','--no-resource-deduping','-o',donor,flat)
dt=dump(donor)
must(adds<=dt.keys(),'unlinked emitted definitions '+str(adds-dt.keys()));generated=set(dt)-declared-external-generated_add;must(generated<=baseline and all(k.startswith('id/') or k.startswith('drawable/$') for k in generated),'unexpected donor keys '+str(generated-baseline))
for k,(i,_) in dt.items():must(i==ids[k],'linked ID drift '+k)
dz=Z.ZipFile(donor);(O/'donor.arsc').write_bytes(dz.read('resources.arsc'));(O/'base.arsc').write_bytes(base.read('resources.arsc'))
run('java','-m','jdk.compiler/com.sun.tools.javac.Main','-cp',A.desktop,'-d',O,A.repo/'porting/revisions/v2.3.0-release/cast-app-integration/MergeCastResourceTable.java')
merged=O/'merged.arsc';run('java','-cp',str(A.desktop)+':'+str(O),'MergeCastResourceTable',O/'base.arsc',O/'donor.arsc',O/'adds.txt',merged)
# Known ARSCLib global string pool offset correction: verify the exact shape.
b=bytearray(merged.read_bytes());po=struct.unpack_from('<H',b,2)[0];kind,h,n=struct.unpack_from('<HHI',b,po);ns,nt,fl,start,styles=struct.unpack_from('<IIIII',b,po+8);expected=h+4*(ns+nt)
if start!=expected:
 must(kind==1 and h==28 and fl&256 and styles and start+nt*4==expected,'unexpected ARSC pool shape')
 must(all(v==0xffffffff or v<n-styles for v in struct.unpack_from('<'+str(nt)+'I',b,po+start)),'invalid pool offsets')
 struct.pack_into('<I',b,po+20,expected);merged.write_bytes(b)
addedfiles={x for k in adds for x in re.findall(r'\(file\) (res/\S+)',dt[k][1])}
must(not addedfiles&set(base.namelist()),'added XML/path collision')
changes={'resources.arsc':merged.read_bytes(),**{n:dz.read(n) for n in addedfiles}}
# Manifest addition is made below after semantic comparison of original.
(O/'base-manifest.bin').write_bytes(base.read('AndroidManifest.xml'))
from merge_manifest import assemble
changes['AndroidManifest.xml']=assemble(base.read('AndroidManifest.xml'),dz.read('AndroidManifest.xml'))
(O/'merged-manifest.bin').write_bytes(changes['AndroidManifest.xml'])
def pack(original,output):
 with Z.ZipFile(output,'w') as z:
  for f in original.infolist():z.writestr(copy.copy(f),changes.get(f.filename,original.read(f)))
  for n in sorted(addedfiles):
   f=Z.ZipInfo(n,(2026,12,24,0,0,0));f.compress_type=Z.ZIP_DEFLATED;z.writestr(f,changes[n])
test=O/'resource-probe.apk';pack(base,test)
after=dump(test);must(set(after)==set(table)|adds,'resource set mismatch')
for k,v in table.items():must(v==after[k],'changed existing resource '+k)
for k in adds:must(dt[k]==after[k],'donor merge semantics differ '+k)
for k,v in theme_bridges.items():must('@'+mapped[v] in after[mapped[k]][1] and 'alertDialogStyle' in after[mapped[k]][1],'AlertDialog vendor theme bridge missing '+k)
must('() false' in after[startup][1] and '(v26) true' in after[startup][1] and after[startup][1].count('true')==1,'Startup guard qualifier flattened')
with Z.ZipFile(test) as t:
 for n in base.namelist():
  if n not in ('resources.arsc','AndroidManifest.xml'):must(t.read(n)==base.read(n),'old APK member modified '+n)
# Compare actual manifest with provider subtree removed. AAPT2 prints line
# coordinates, not semantically relevant; all attributes and values stay exact.
def md(ap):
 return S.check_output([str(apt),'dump','xmltree','--file','AndroidManifest.xml',str(ap)],text=True)
oldm,newm=md(apk),md(test);(O/'manifest.before.txt').write_text(oldm);(O/'manifest.after.txt').write_text(newm)
lines=newm.splitlines();c=[i for i,l in enumerate(lines) if re.match(r'^\s*E: provider \(line=',l)and 'app.nicoid.castvendor.androidx.startup.InitializationProvider' in '\n'.join(lines[i:i+8])]
must(len(c)==1,'provider manifest subtree missing');i=c[0];indent=len(lines[i])-len(lines[i].lstrip());j=i+1
while j<len(lines) and (len(lines[j])-len(lines[j].lstrip())>indent):j+=1
provider='\n'.join(lines[i:j]);rest='\n'.join(lines[:i]+lines[j:])+'\n'
def norm(s):return re.sub(r' \(line=\d+\)','',s).strip()
must(norm(rest)==norm(oldm),'existing manifest semantic change')
must(provider.count('E: meta-data')==2 and 'app.nicoid.castvendor.androidx.emoji2.text.EmojiCompatInitializer' in provider and 'app.nicoid.castvendor.androidx.lifecycle.ProcessLifecycleInitializer' in provider,'provider shape')
must('exported(0x01010010)=false' in provider and ('@0x%08x'%ids[startup]) in provider,'provider exported/SDK guard')
must('com.sauzask.nicoid.hls.nicoid-cast7-startup' in provider and oldm.count('nicoid-cast7-startup')==0,'provider authority collide')
rz=O/'resources.zip';pack(oldzip,rz)
print('PASS preserved',len(table),'existing resource IDs and all prior values/XML', 'added',len(adds),'resources',len(addedfiles),'files; bounded manifest startup provider only',flush=True)
plan={'verifiedModules':sorted(selected),'donors':donors,'resourceZip':{'file':rz.name,'sha256':sha(rz.read_bytes())},'changedFields':[],'r_smali':{},'manifest':'merged','baselineManifestSha256':sha(base.read('AndroidManifest.xml')),'manifestSha256':sha(changes['AndroidManifest.xml']),'manifestChanges':[{'provider':'app.nicoid.castvendor.androidx.startup.InitializationProvider','authority':PKG+'.nicoid-cast7-startup','exported':False,'enabled':startup,'metadata':['app.nicoid.castvendor.androidx.emoji2.text.EmojiCompatInitializer','app.nicoid.castvendor.androidx.lifecycle.ProcessLifecycleInitializer']}],'additions':[{'name':k,'id':ids[k]}for k in sorted(adds)],'addedFiles':sorted(addedfiles),'baselineResourceEntries':len(table),'aliases':{k:mapped[k]for k in sorted(alias_set)},'officialSourceChanges':semantic,'actualBaselineDrift':drift,'integrationThemeBridges':theme_bridges}
# R-generation is separate to allow quick resource-link debugging.
(O/'resource-plan.json').write_text(json.dumps(plan,indent=2)+'\n')
(O/'symbol-input.json').write_text(json.dumps({'symbols':symbols,'ids':ids,'mapped':mapped},indent=2)+'\n')
