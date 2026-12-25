"""Compile selected resource additions/isolated vendor XML variants against actual stable IDs.
Like build_resources.py, only genuine new entries (no compile-only external stubs) are merged.
Requires at least the baseline MediaRouter plan and can combine independent further groups."""
import argparse, copy, pathlib as P, sys, re, zipfile as Z, io, json, subprocess as SP, hashlib, xml.etree.ElementTree as X, collections, struct
p=argparse.ArgumentParser()
for a in ('mpp','apk','cache','extcache','tools','desktop','repo','out'):p.add_argument(a,type=P.Path)
p.add_argument('--modules',nargs='+',required=True)
p.add_argument('--catalog',type=P.Path,default=P.Path(__file__).with_name('resource-lock.json'))
p.add_argument('--smali-tools',type=P.Path,required=True)
a=p.parse_args();mpp,apk,cache,extcache,tools,desktop,repo,out=[getattr(a,n).resolve() for n in ('mpp','apk','cache','extcache','tools','desktop','repo','out')]
out.mkdir(parents=True,exist_ok=True)
def must(x,m):
 if not x:raise ValueError(m)
def sha(b):return hashlib.sha256(b).hexdigest()
def cmd(*v):SP.run(list(map(str,v)),check=True)
apt=tools/'aapt2';boot=tools/'android36.jar';must(sha(apt.read_bytes())=='d0c30c343c61bfdc837abd02e195741dba7407bcb61ca34e037bcc1dc26ea06c','AAPT2 hash');must(sha(boot.read_bytes())=='2642c84655ceb87e009f04b279b4c60edcc1a869de80c707322f6c3da3b687fd','platform hash')
def dump(ap):
 s=SP.check_output([str(apt),'dump','resources',str(ap)],text=True);result={}
 for c in re.split(r'(?m)(?=^    resource )',s)[1:]:
  h,c=c.strip().split('\n',1);r=h.split();result[r[2]]=(int(r[1],16),h+'\n'+c.split('\n  type ')[0].rstrip())
 return result
m=Z.ZipFile(mpp);raw=m.read('nicoid/resources.zip');oldzip=Z.ZipFile(io.BytesIO(raw))
# Build has no need for stock APK. The MPP contains the entire compiled table.
# A local actual APK can be optionally supplied only to extend verification.
p0=out/'payload-baseline.apk';p0.write_bytes(raw)
apk=p0 if apk.name=='-' else apk
base=Z.ZipFile(apk);must(oldzip.read('resources.arsc')==base.read('resources.arsc'),'base table mismatch')
table=dump(apk);ids={n:v[0] for n,v in table.items()};origin=dict(ids)
alias={}
records={r['a']:r for r in json.load(a.catalog.open()) if r.get('candidate')}
res=out/'res';res.mkdir(exist_ok=True);(res/'values').mkdir(exist_ok=True)
mods=set(a.modules);all_res={};add_values=X.Element('resources');refs=set();hashes={};module_symbols={}
with Z.ZipFile(io.BytesIO(m.read('nicoid/cast-sdk.zip'))) as c:
    for n in c.namelist():
        if n.startswith('sdk-'):(out/n).write_bytes(c.read(n))
def load(r,k):
 x=r[k];b=(cache/(x['sha256']+'.'+x['artifact'].rsplit('.',1)[1])).read_bytes();must(sha(b)==x['sha256'],'source SHA');return Z.ZipFile(io.BytesIO(b))
def syms(z):return [line.split(maxsplit=3) for line in z.read('R.txt').decode().splitlines()]
def put(n,b):
 if n in all_res:must(all_res[n]==b,'conflicting '+n)
 all_res[n]=b
def link_aliases(z,mod,files):
 for n in files:
  k=P.Path(n).stem;alias[mod,'layout/'+k]='layout/nicoid_cast6_'+k
 for n in files:
  key=P.Path(n).stem;text=z.read(n).decode()
  for (owner,old),new in alias.items():
   if owner==mod:text=text.replace('@'+old,'@'+new)
  if mod=='mediarouter':
   view='androidx.mediarouter.app.MediaRouteChooserListItemView';must(text.count(view)==2,'chooser root changed')
   text=text.replace(view,'app.nicoid.castvendor.'+view)
  # No source name rewriting except layout references scoped to this module and verified custom view.
  put(str(P.Path(n).parent/('nicoid_cast6_'+key+'.xml')),text.encode())
for mod in sorted(mods-{'core-viewtree'}):
 r=records[mod];z=load(r,'candidate');old=load(r,'embedded_baseline')
 hashes[mod]=[r['embedded_baseline']['sha256'],r['candidate']['sha256']]
 module_symbols[mod]=(X.fromstring(z.read('AndroidManifest.xml')).get('package'),syms(z))
 if mod in {'activity','appcompat-resources','core-ktx','loader','recyclerview','vectordrawable','vectordrawable-animated'}:
  def canon(e):return (e.tag,sorted(e.attrib.items()),(e.text or '').strip(),[canon(x)for x in e])
  def actual(z):
   r={}
   for n in z.namelist():
    if not n.startswith('res/') or n.endswith('/'):continue
    b=z.read(n)
    if n.endswith('.xml'):
     x=X.fromstring(b)
     if n.startswith('res/values') and x.tag=='resources' and not list(x) and not x.attrib and not (x.text or '').strip():continue
     b=canon(x)
    r[n]=b
   return r
  must(actual(z)==actual(old),'official resource bytes/semantics differ '+mod)

 if mod in {'mediarouter','media'}:must(z.read('R.txt')==old.read('R.txt'),'new local R symbols changed '+mod)
 if mod=='mediarouter':link_aliases(z,mod,['res/layout/mr_chooser_list_item.xml'])
 elif mod=='media':link_aliases(z,mod,[n for n in z.namelist() if re.fullmatch('res/layout/[^/]+[.]xml',n)])
 elif mod in ('drawerlayout','fragment','core','recyclerview','activity','appcompat-resources','loader','vectordrawable','vectordrawable-animated','core-ktx'):
  norm={n.replace('.','_') if n.startswith('style/') else n for n in origin}
  missing={kind+'/'+name for _,kind,name,_ in syms(z) if kind!='styleable' and kind+'/'+name not in norm}
  # Complete the genuine exact upstream additions; never synthesize values.
  for n in z.namelist():
   if not n.startswith('res/') or n.endswith('/'):continue
   if n.startswith('res/values'):
    for el in X.fromstring(z.read(n)).iter():
     k=el.get('type',el.tag);nm=el.get('name')
     if not nm:continue
     key=k+'/'+nm.replace('.','_') if k=='style' else k+'/'+nm
     if key in missing:
      # Re-declarations inside a styleable have no value. The official formatted definition is selected.
      if k=='attr' and not (el.get('format') or list(el)):continue
      add_values.append(copy.deepcopy(el));missing.remove(key)
   else:
    k=P.Path(n).parent.name.partition('-')[0]+'/'+P.Path(n).stem
    if k in missing:put(n,z.read(n));missing.remove(k)
  must(not missing,'unresolved official definitions '+mod+' '+str(missing))
 else:raise ValueError('unsupported module '+mod)
if 'core-viewtree' in mods:
 h='dc1b678d58ebcf2bfa1587be68ff826694ce3d221251b9ef30d4d4b36297e6de';b=(extcache/(h+'.aar')).read_bytes();must(sha(b)==h,'extra input hash')
 z=Z.ZipFile(io.BytesIO(b));module_symbols['core-viewtree']=('androidx.core.viewtree',syms(z));must('id/view_tree_disjoint_parent' in origin,'viewtree linked resource');hashes['core-viewtree']=[h]
# True additions, each from one exact official definition or complete alias file.
adds=set()
for n in all_res:
 key=P.Path(n).parent.name.partition('-')[0]+'/'+P.Path(n).stem;must(key not in origin,'overwrites existing resource '+key);adds.add(key)
for el in add_values:
 key=el.get('type',el.tag)+'/'+el.get('name');must(key not in ids,'duplicate resource '+key);adds.add(key)
for key in sorted(adds):
 ty=key.partition('/')[0];rid=max(i for n,i in ids.items() if n.startswith(ty+'/'))+1
 must(rid not in ids.values() and rid&0xffff!=0,'type id overflow');ids[key]=rid
# Link-only external stub defs bind old resource ID; they deliberately never enter final table/files.
for n,b in all_res.items():
 if n.endswith('.xml'):
  refs.update(k+'/'+nm for k,nm in re.findall(r'@[+]?([\w]+)/([\w.]+)',b.decode()))
for el in add_values:
 refs.update(k+'/'+nm for k,nm in re.findall(r'@[+]?([\w]+)/([\w.]+)',X.tostring(el,encoding='unicode')))
refs-=adds
must(refs<=origin.keys(),'external missing '+str(refs-origin.keys()))
for k in sorted(refs):
 ty,nm=k.split('/',1)
 if ty=='layout':put('res/layout/'+nm+'.xml',b'<View xmlns:android="http://schemas.android.com/apk/res/android" android:layout_width="1dp" android:layout_height="1dp"/>')
 else:
  el=X.SubElement(add_values,ty,{'name':nm})
  if ty=='dimen':el.text='1dp'
  elif ty=='style':el.set('parent','')
  elif ty=='id':pass
  elif ty=='color':el.text='#000000'
  else:raise ValueError('unsupported external '+k)
for n,b in all_res.items():
 f=out/n;f.parent.mkdir(exist_ok=True,parents=True);f.write_bytes(b)
(res/'values'/'generated.xml').write_bytes(X.tostring(add_values,encoding='utf-8',xml_declaration=True))
pkg='com.sauzask.nicoid.hls'
(out/'stable.txt').write_text(''.join(f'{pkg}:{n} = 0x{i:08x}\n' for n,i in sorted(ids.items())))
(out/'add.txt').write_text(''.join(f'{pkg}:{n} = 0x{ids[n]:08x}\n' for n in sorted(adds)))
manifest=out/'manifest.xml';manifest.write_text(f'<manifest package="{pkg}" xmlns:android="http://schemas.android.com/apk/res/android"><uses-sdk android:minSdkVersion="26" android:targetSdkVersion="36"/><application/></manifest>')
donor=out/'donor.apk';flat=out/'res.zip'
# Code-only modules may have identical actual resource values; no resource changes needed.
plan={'verifiedModules':sorted(mods),'changedFields':[],'r_smali':{},'additions':[{'name':k,'id':ids[k]}for k in sorted(adds)],'manifest':'unchanged','donors':hashes}
if adds:
 cmd(apt,'compile','--dir',res,'-o',flat);cmd(apt,'link','-I',boot,'--manifest',manifest,'--stable-ids',out/'stable.txt','--no-auto-version','--no-resource-deduping','-o',donor,flat)
 dt=dump(donor);must(set(dt)==adds|refs,'unplanned symbols '+str(set(dt)-(adds|refs)))
 for k,(i,_) in dt.items():must(i==ids[k],'wrong linked id '+k)
 dz=Z.ZipFile(donor);(out/'donor.arsc').write_bytes(dz.read('resources.arsc'));(out/'base.arsc').write_bytes(base.read('resources.arsc'))
 cmd('java','-m','jdk.compiler/com.sun.tools.javac.Main','-cp',desktop,'-d',out,repo/'porting/revisions/v2.3.0-release/cast-app-integration/MergeCastResourceTable.java')
 merged=out/'merged.arsc';cmd('java','-cp',str(desktop)+':'+str(out),'MergeCastResourceTable',out/'base.arsc',out/'donor.arsc',out/'add.txt',merged)
 b=bytearray(merged.read_bytes());po=struct.unpack_from('<H',b,2)[0];kind,h,n=struct.unpack_from('<HHI',b,po);ns,nt,flags,start,styles=struct.unpack_from('<IIIII',b,po+8);expected=h+4*(ns+nt)
 if start!=expected:
  must(kind==1 and h==28 and flags&256 and styles and start+nt*4==expected,'unexpected pool shape');must(all(v==0xffffffff or v<n-styles for v in struct.unpack_from('<'+str(nt)+'I',b,po+start)),'invalid offsets')
  struct.pack_into('<I',b,po+20,expected);merged.write_bytes(b)
 # Identify linked donor file paths by entry definitions (no link-only stubs).
 addedfiles={x for k in adds for x in re.findall(r'\(file\) (res/\S+)',dt[k][1])}
 changes={'resources.arsc':merged.read_bytes(),**{n:dz.read(n) for n in addedfiles}}
 must(not (addedfiles & set(base.namelist())),'overwrites original files')
 probe=out/'resource-probe.apk'
 with Z.ZipFile(probe,'w') as z:
  for f in base.infolist():z.writestr(copy.copy(f),changes.get(f.filename,base.read(f)))
  for n in sorted(addedfiles):z.writestr(n,changes[n])
 after=dump(probe);must(set(after)==set(table)|adds,'resource set changed')
 for k,v in table.items():must(v==after[k],'old resource modified '+k)
 for k in adds:must(dt[k]==after[k],'compiled resource differs '+k)
 with Z.ZipFile(probe) as z:
  for n in base.namelist():
   if n!='resources.arsc':must(z.read(n)==base.read(n),'old file changed '+n)
 rz=out/'resources.zip'
 with Z.ZipFile(rz,'w') as z:
  for f in oldzip.infolist():z.writestr(copy.copy(f),changes.get(f.filename,oldzip.read(f)))
  for n in sorted(addedfiles):
   info=Z.ZipInfo(n,(2026,12,24,0,0,0));info.compress_type=Z.ZIP_DEFLATED;z.writestr(info,changes[n])
 plan['resourceZip']={'file':rz.name,'sha256':sha(rz.read_bytes())};plan['addedFiles']=sorted(addedfiles)
 print('PASS preserved',len(table),'prior resources; linked exact',len(adds),'new definitions and',len(addedfiles),'files',flush=True)
# R class regeneration from current official R.txt + actual stable ID table.
# Keep historical nonlocal fields (old AAR R.txt had transitive resource declarations).
dtools=out/'dex-tools.marker'
sys.path.insert(0,str(repo/'porting/revisions/v2.3.2-dependency-audit'));from audit_dependencies import Dex
oldowners={}
for f in out.glob('sdk-*.dex'):
 for n,c in Dex(f.read_bytes()).classes.items():oldowners[n]=f
rid_by_java={n.replace('.','_') if n.startswith('style/') else n:i for n,i in ids.items()}
smali_cp=str(a.smali_tools.resolve()/'*')
for mod,(package,rows) in sorted(module_symbols.items()):
 fields=collections.defaultdict(dict);arrays={}
 prefix='Lapp/nicoid/castvendor/'+package.replace('.','/')+'/R$'
 for kind,ty,name,v in rows:
  if ty!='styleable':
   raw=ty+'/'+name;key=alias.get((mod,raw),raw);must(key in rid_by_java,'R symbol missing '+key);fields[ty][name]=rid_by_java[key]
  elif kind=='int[]':
   arrays[name]=[int(x,0) for x in re.findall(r'0x[0-9a-f]+',v)]
 # AAPT2 orders styleable arrays by final resource ID. Their index fields
 # must be regenerated together, not copied from AAR placeholders.
 for name,ar in arrays.items():
  indices={}
  for kind,ty,f,v in rows:
   if kind!='int' or ty!='styleable' or not f.startswith(name+'_'):continue
   # Longest matching array prefix.
   if max((k for k in arrays if f.startswith(k+'_')),key=len)!=name:continue
   i=int(v,0);must(i<len(ar) and i not in indices,'styleable index overflow');local=f[len(name)+1:]
   rid=ar[i]
   if rid==0:rid=ids['attr/'+local]
   indices[i]=(f,rid)
  must(len(indices)==len(ar),'incomplete styleable '+name)
  ordered=sorted(indices.values(),key=lambda x:x[1])
  arrays[name]=[rid for f,rid in ordered]
  for i,(f,_) in enumerate(ordered):fields['styleable'][f]=i
 for typ,vals in sorted(fields.items()):
  owner=prefix+typ+';';fn=P.Path(owner[1:-1]+'.smali');f=out/'r'/fn;f.parent.mkdir(parents=True,exist_ok=True)
  fr=oldowners.get(owner)
  if fr:
   cmd('java','-cp',smali_cp,'com.android.tools.smali.baksmali.Main','d','-a','28','--classes',owner,fr,'-o',out/'old-r')
   old=(out/'old-r'/fn).read_text()
  else:old=f'.class public final {owner}\n.super Ljava/lang/Object;\n'
  newfields=[]
  for k,v in sorted(vals.items()):
   match=re.search(r'(?m)^(\.field [^\n]*\b'+re.escape(k)+r':I\s*=\s*)(0x[0-9a-fA-F]+|\d+)$',old)
   if match:
    old=old[:match.start(2)]+hex(v)+old[match.end(2):]
   else:
    must(' '+k+':I' not in old,'unsupported original nonconstant R '+k);newfields.append(f'.field public static final {k}:I = 0x{v:x}')
  if typ=='styleable':
   # Existing constructor initializes legacy arrays. Overwrite the selected
   # official arrays at end, preserving unrelated legacy/transitive arrays.
   ins=[];data=[]
   for i,(name,ar) in enumerate(sorted(arrays.items())):
    if not re.search(r'(?m)^\.field [^\n]*\b'+re.escape(name)+r':\[I$',old):newfields.append(f'.field public static final {name}:[I')
    ins.extend([f'    const v0, 0x{len(ar):x}','    new-array v0, v0, [I'])
    if ar:ins.append(f'    fill-array-data v0, :linkedR{i}')
    ins.append(f'    sput-object v0, {owner}->{name}:[I')
    if ar:data.extend([f'    :linkedR{i}','    .array-data 4',*[f'        0x{val:x}' for val in ar],'    .end array-data'])
   pos=old.find('.method static constructor <clinit>()V')
   if pos<0:old+='\n.method static constructor <clinit>()V\n    .registers 1\n'+ '\n'.join(ins)+'\n    return-void\n'+'\n'.join(data)+'\n.end method\n'
   else:
    end=old.index('.end method',pos);body=old[pos:end];must(body.count('    return-void')==1,'old array init multi exit')
    if re.search(r'\.registers 0\b',body):body=body.replace('.registers 0','.registers 1')
    body=body.replace('    return-void','\n'.join(ins)+'\n    return-void')+'\n'+'\n'.join(data)+'\n'
    old=old[:pos]+body+old[end:]
  pos=old.find('.method ')
  if pos<0:pos=len(old)
  old=old[:pos]+'\n'+'\n'.join(newfields)+'\n'+old[pos:]
  f.write_text(old);plan['r_smali'][owner]={'file':str(f.relative_to(out)),'sha256':sha(f.read_bytes())}
(out/'resource-plan.json').write_text(json.dumps(plan,indent=2)+'\n')
# Eliminate bytecode churn for modules whose scalar symbols and declared
# styleable entries already agree with existing linked R. For aliases retain
# only precise, validated existing R scalar field edits.
for owner,row in list(plan['r_smali'].items()):
 f=out/row['file'];old=out/'old-r'/f.relative_to(out/'r')
 if not old.exists():continue
 def scalar(s):return dict(re.findall(r'(?m)^\.field [^\n]* ([^: ]+):I\s*=\s*(\S+)$',s))
 aa,bb=scalar(old.read_text()),scalar(f.read_text())
 if owner.endswith('/R$styleable;'):
  # Never change linked styleables for the known identical-resource groups.
  module=next((n for n,(q,_) in module_symbols.items() if owner.startswith('Lapp/nicoid/castvendor/'+q.replace('.','/')+'/R$')),None)
  if module in {'mediarouter','appcompat-resources','recyclerview'}:
   must(aa.keys()==bb.keys() and all(int(aa[k],0)==int(bb[k],0) for k in aa),'styleable indexes differ '+owner)
   del plan['r_smali'][owner]
  continue
 if aa.keys()==bb.keys():
  for n in aa:
   if int(aa[n],0)!=int(bb[n],0):plan['changedFields'].append({'owner':owner,'field':n,'oldId':int(aa[n],0),'newId':int(bb[n],0)})
  del plan['r_smali'][owner]
(out/'resource-plan.json').write_text(json.dumps(plan,indent=2)+'\n')
print('PASS reviewed linked R classes',len(plan['r_smali']),'scalar changes',len(plan['changedFields']),'for',sorted(mods))
