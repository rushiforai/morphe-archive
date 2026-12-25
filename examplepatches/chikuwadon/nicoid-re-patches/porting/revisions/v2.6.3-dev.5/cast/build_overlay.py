"""Incremental Cast vendor repackage. Operates only on the checked component locks, never APK originals."""
import argparse,collections,csv,hashlib,io,json,pathlib as P,re,shutil,subprocess,sys,tempfile,zipfile as Z
def must(x,m):
 if not x:raise ValueError(m)
def sha(b):return hashlib.sha256(b).hexdigest()
def write_zip(old,changed,removed,added):
 out=io.BytesIO()
 with Z.ZipFile(out,'w') as z:
  for e in old.infolist():
   if e.filename not in removed:z.writestr(e,changed.get(e.filename,old.read(e)))
  for n,b in sorted(added.items()):
   i=Z.ZipInfo(n,(2026,12,24,0,0,0));i.compress_type=Z.ZIP_DEFLATED;z.writestr(i,b)
 return out.getvalue()
def artifact(c,z):
 b=(z/(c['sha256']+'.'+c['artifact'].rsplit('.',1)[1])).read_bytes();must(sha(b)==c['sha256'],'input digest '+c['artifact'])
 ar=Z.ZipFile(io.BytesIO(b));inner=ar.read('classes.jar') if 'classes.jar' in ar.namelist() else b;jar=Z.ZipFile(io.BytesIO(inner))
 return ar,inner,jar
def dex_name(s):
 return ('Lapp/nicoid/castvendor/' if s.startswith(('androidx/','android/support/','kotlin/','kotlinx/')) else 'L')+s+';'
def roundtrip(mpp,repo,tools,lock,cache,out,apk):
 sys.path.insert(0,str(repo/'porting/revisions/v2.3.2-dependency-audit'));from audit_dependencies import Dex
 sys.path.insert(0,str(repo/'porting/revisions/v2.3.0-release/tools'));from cast_optimize232 import dex_inventory
 def run(*args):subprocess.run(list(map(str,args)),check=True)
 cp=':'.join(str(x) for x in sorted((tools/'new').glob('*.jar')))
 def sm(which,*cmd):run('java','-Xmx550m','-cp',cp,'com.android.tools.smali.'+which+'.Main',*cmd)
 with Z.ZipFile(mpp) as m, Z.ZipFile(io.BytesIO(m.read('nicoid/cast-sdk.zip'))) as c,tempfile.TemporaryDirectory(dir=out.parent) as td:
  t=P.Path(td); owner={}; olddex={}
  for i in range(1,4):
   data=c.read(f'sdk-{i}.dex');(t/f'sdk-{i}.dex').write_bytes(data);ds=dex_inventory(data)['names']
   must(not ds&owner.keys(),'duplicate Cast baseline');owner.update(dict.fromkeys(ds,i))
  # Verify actual runtime, not a POM tree. Resolve only members referenced by the donor.
  hierarchy={}
  for n in c.namelist():hierarchy.update(Dex(c.read(n)).classes)
  for n in m.namelist():
   if n.startswith('nicoid/') and n.endswith('.mpe'):hierarchy.update(Dex(m.read(n)).classes)
  if apk:
   with Z.ZipFile(apk) as app:
    for n in app.namelist():
     if re.fullmatch(r'classes\d*\.dex',n):hierarchy.update(Dex(app.read(n)).classes)
  old_h=hierarchy.copy();idx='META-INF/nicoid-cast/'; notice=m.read(idx+'NOTICE.txt').decode();ledger=m.read(idx+'pom-licenses.tsv').decode();ni=m.read(idx+'notice-file-index.tsv').decode();adds={};rem=set()
  tree=t/'classes';tree.mkdir();plan={}; changed=[];summary=[]
  for row in json.loads(lock.read_bytes()):
   g,a,ov,nv=row['g'],row['a'],row['old'],row['latest'];oa,oj,os=artifact(row['embedded_baseline'],cache);na,nj,ns=artifact(row['candidate'],cache)
   dexes=lambda f:{dex_name(n[:-6]) for n in f.namelist() if n.endswith('.class') and n!='module-info.class' and not n.startswith('META-INF/')}
   oset=dexes(os); nset=dexes(ns);missing_old=oset-owner.keys();must(missing_old==set(row.get('permitted_restored_original_types',[])) and not missing_old&hierarchy.keys(),a+': prior ownership/collision changed')
   must(oset<=nset,a+': removed original classes');must(not (nset-oset)&hierarchy.keys(),a+': addition collides')
   def critical(z):
    import xml.etree.ElementTree as X
    out={}
    for n in z.namelist():
     if not n.startswith(('res/','assets/','jni/','libs/')) or n.endswith('/'):continue
     b=z.read(n)
     if re.fullmatch(r'res/values(?:-[^/]+)?/[^/]+\.xml',n):
      x=X.fromstring(b)
      if x.tag=='resources' and not list(x) and not x.attrib and not (x.text or '').strip():continue
     out[n]=b
    return out
   must(critical(oa)==critical(na),a+': resources/native changed')
   if 'R.txt' in na.namelist():must(not na.read('R.txt').strip() or oa.read('R.txt')==na.read('R.txt'),a+': R changed')
   if 'AndroidManifest.xml' in na.namelist():
    import xml.etree.ElementTree as X
    def manifest(z):
     root=X.fromstring(z.read('AndroidManifest.xml'));ns='{http://schemas.android.com/apk/res/android}'
     sdk=root.find('uses-sdk')
     if sdk is not None:
      must(int(sdk.attrib.get(ns+'minSdkVersion','1'))<=24,'minSdk > Cast 24');root.remove(sdk)
     def canonical(x):return (x.tag,sorted(x.attrib.items()),[canonical(k) for k in x])
     return canonical(root)
    must(manifest(oa)==manifest(na),a+': Manifest component/permission changed')
   work=t/a;work.mkdir();(work/'classes.jar').write_bytes(nj)
   if 'supplement' in row:
    # The prior Cast optimizer discarded DocumentsContractCompat. Restore only the
    # four declared types from the already locked/credited Core runtime, no stock class.
    su=row['supplement'];_,_,classes=artifact(su,cache)
    keep={p for p in classes.namelist() if re.fullmatch(r'androidx/core/provider/DocumentsContractCompat(?:\$[A-Za-z0-9]+)?\.class',p)}
    must(len(keep)==4,'core document closure count');sn={dex_name(n[:-6]) for n in keep}
    must(not sn&hierarchy.keys(),'supplement collision')
    with Z.ZipFile(work/'classes.jar','w',compression=Z.ZIP_DEFLATED) as j:
     for p in ns.namelist():j.writestr(p,ns.read(p))
     for p in sorted(keep):j.writestr(p,classes.read(p))
    nset|=sn
   run('java','-Xmx512m','-cp',tools/'deps/r8.jar','com.android.tools.r8.D8','--release','--min-api','24','--lib',P.Path(shutil.which('java')).resolve().parent.parent,'--lib',tools/'deps/api28.jar','--output',work,work/'classes.jar')
   sm('baksmali','d','-a','28',work/'classes.dex','-o',work/'smali')
   # All actual JVM descriptor forms, including annotation descriptors and array element types.
   # Also relocate exact class-name strings; never rewrite arbitrary user text.
   target=set()
   for f in sorted((work/'smali').rglob('*.smali')):
    s=f.read_text();s=re.sub(r'L(androidx/|android/support/|kotlin/|kotlinx/)',r'Lapp/nicoid/castvendor/\1',s)
    s=re.sub(r'"((?:androidx|kotlinx?|android\.support)\.[A-Za-z0-9_.$]+)"',r'"app.nicoid.castvendor.\1"',s)
    name=re.search(r'(?m)^\.class (?:[^\n]* )?(L[^;\s]+;)$',s)[1];must(name not in plan,a+': duplicate donor')
    suffix=re.fullmatch(r'(.+?)(?:\$\$ExternalSynthetic[^;]+|\$[0-9]+|-IA);',name); synthetic=re.search(r'(?m)^\.class [^\n]*\bsynthetic\b',s)
    must(name in nset or (synthetic and suffix and suffix[1]+';' in nset),a+': unexpected synthesized type '+name)
    target.add(name)
    # Preserve existing shards; choose original enclosing member / anchor for truly new names.
    k=name
    while k not in owner and '$' in k:k=k.rsplit('$',1)[0]+';'
    dest=owner.get(k,owner[sorted(oset&owner.keys())[0]]);plan[name]=dest
    o=tree/(name[1:-1]+'.smali');o.parent.mkdir(parents=True,exist_ok=True);o.write_text(s)
   must(nset<=target,a+': missing donor classes')
   # Replace only this component in the existing attribution index; retain other owners.
   oc=f'{g}:{a}:{ov}';nc=f'{g}:{a}:{nv}';must(oc+'\t' in ledger and oc+'\t' in notice,a+': stale coordinate')
   ledger=ledger.replace(oc+'\t',nc+'\t')
   lines=ni.splitlines();keep=[]
   for line in lines:
    if line.startswith(oc+'\t'):
     rem.add(idx+line.split('\t')[1])
    else:keep.append(line)
   prefix=f'{g}_{a}_{nv}_'+row['candidate']['artifact'].rsplit('/',1)[-1];ct=0
   for z,mid in [(na,'')]+([(ns,'classes.jar/')] if 'classes.jar' in na.namelist() else []):
    for n in z.namelist():
     if not n.endswith('/') and re.search(r'(?i)(?:^|[_.-])(licen[sc]es?|notices?|copying|copyright|third[_-]party[_-]licenses?)(?:$|[_.-])',n.rsplit('/',1)[-1]):
      data=z.read(n);path=prefix+'/'+mid+n;adds[idx+path]=data;keep.append(nc+'\t'+path+'\t'+sha(data));ct+=1
   ni=keep[0]+'\n'+'\n'.join(sorted(keep[1:]))+'\n';notice=re.sub(re.escape(oc)+r'\t\d+ embedded files',nc+'\t'+str(ct)+' embedded files',notice)
   changed+=sorted(target);summary.append([a,len(oset),len(nset),len(target),ct])
  # Fix a verified mixed-version ABI edge: vector 1.1 accesses two now-private core fields.
  # Use the existing public API rather than making private SDK data globally visible.
  view='Lapp/nicoid/castvendor/androidx/vectordrawable/graphics/drawable/VectorDrawableCompat$VPath;'
  node='Lapp/nicoid/castvendor/androidx/core/graphics/PathParser$PathDataNode;'
  vdx=owner[view];ndx=owner[node];r=old_h[node]
  for field,get in [('mType:C','getType()C'),('mParams:[F','getParams()[F')]:
   must(r['fields'][field][0]&2 and r['methods'][get][0]&1,'wrong PathDataNode ABI')
  sm('baksmali','d','-a','28','--classes',view,t/f'sdk-{vdx}.dex','-o',t/'vector')
  path=P.Path(view[1:-1]+'.smali');text=(t/'vector'/path).read_text()
  before,sep,body=text.partition('.method public nodesToString(');must(sep,'VPath diagnostic method');b,end,after=body.partition('.end method');must(end,'method end')
  for old,new in [('iget-char v2, v2, '+node+'->mType:C','invoke-virtual {v2}, '+node+'->getType()C\n\n    move-result v2'),('iget-object v2, v2, '+node+'->mParams:[F','invoke-virtual {v2}, '+node+'->getParams()[F\n\n    move-result-object v2')]:
   must(b.count(old)==1,'VPath illegal access absent/changed');b=b.replace(old,new)
  (tree/path).parent.mkdir(parents=True,exist_ok=True);(tree/path).write_text(before+sep+b+end+after);plan[view]=vdx
  sm('smali','a','-a','28','-j','2',tree,'-o',t/'donor.dex')
  d=Dex((t/'donor.dex').read_bytes());hierarchy.update(d.classes)
  # Non-private ABI compatibility (original Dex may include generated accessors).
  mismatches=[]
  for name,new in d.classes.items():
   orig=old_h.get(name)
   if not orig:continue
   must(orig['parent']==new['parent'] and set(orig['interfaces'])<=set(new['interfaces']),'hierarchy '+name)
   for table in ('methods','fields'):
    for sig,v in orig[table].items():
     if v[0]&2 or sig.startswith('<clinit>'):continue
     nv=new[table].get(sig)
     if not(nv is not None and (v[0]&8)==(nv[0]&8) and (not(v[0]&1) or nv[0]&1)):mismatches.append('nonprivate ABI '+name+'->'+sig)
  def linked(cls,sig,tab,seen):
   if cls in seen:return False
   seen.add(cls);r=hierarchy.get(cls)
   if not r:return cls.startswith(('Landroid/','Ljava/','Ljavax/','Ldalvik/')) and not cls.startswith('Ljavax/inject/')
   return sig in r[tab] or any(linked(t,sig,tab,seen) for t in [r['parent']]+r['interfaces'] if t)
  missing=[]
  for name,sig in d.methods:
   if not name.startswith(('Ljava/','Landroid/','Ldalvik/','Lsun/','Ljdk/','[')) and not linked(name,sig,'methods',set()):missing.append(name+'->'+sig)
  for name,sig in d.fields:
   if not name.startswith(('Ljava/','Landroid/','Ldalvik/','Lsun/','Ljdk/','[')) and not linked(name,sig,'fields',set()):missing.append(name+'->'+sig)
  mismatches+=['unlinked '+x for x in missing]
  # SDK/object ancestors must not mask missing library members. Resolve with platform treated as opaque only for known inherited Object methods.
  # Inspect real platform ancestors rather than guessing that any Object superclass provides a missing member.
  starts=set()
  for cl0 in hierarchy.values():
   for v in [cl0['parent']]+cl0['interfaces']:
    if v and v.startswith(('Landroid/','Ljava/','Ljavax/')):starts.add(v[1:-1])
  platform={}
  opts=['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED']; (t/'boot-names').write_text('\n'.join(sorted(starts)))
  run('java','-jar',tools/'deps/ecj.jar','-17','-nowarn',*opts,'-d',t,P.Path(__file__).with_name('PlatformABI.java'))
  for line in subprocess.check_output(['java','-XX:-UsePerfData',*opts,'-cp',str(t),'PlatformABI',str(tools/'deps/api28.jar'),str(t/'boot-names')],text=True).splitlines():
   n,k,x=line.split('\t',2);cl=platform.setdefault('L'+n+';',{'methods':set(),'fields':set(),'interfaces':[],'parent':None})
   if k=='super':cl['parent']='L'+x+';'
   elif k=='intf':cl['interfaces'].append('L'+x+';')
   else:cl[k].add(x)
  def exact(cls,sig,tab,seen):
   if cls in seen:return False
   seen.add(cls);r=hierarchy.get(cls) or platform.get(cls)
   if not r:
    # Api24 platform declarations. Require their actual ancestor in the owner hierarchy.
    return tab=='methods' and ((cls=='Ljava/util/concurrent/Future;' and sig in {'cancel(Z)Z','isDone()Z','isCancelled()Z'}) or (cls=='Landroid/content/BroadcastReceiver;' and sig=='setResultCode(I)V') or (cls=='Landroid/os/AsyncTask;' and sig in {'execute([Ljava/lang/Object;)Landroid/os/AsyncTask;','cancel(Z)Z'}) or (cls=='Ljava/io/OutputStream;' and sig=='close()V') or (cls=='Ljava/lang/Enum;' and sig=='ordinal()I'))
   return sig in r[tab] or any(exact(t,sig,tab,seen) for t in [r['parent']]+r['interfaces'] if t)
  missed=[(c,s) for c,s in d.methods if c in hierarchy and not exact(c,s,'methods',set()) and s not in {'toString()Ljava/lang/String;','getClass()Ljava/lang/Class;','equals(Ljava/lang/Object;)Z','hashCode()I','clone()Ljava/lang/Object;','notifyAll()V','wait()V','notify()V'}]
  mismatches+=['unresolved method '+c+'->'+s for c,s in missed]
  missed=[(c,s) for c,s in d.fields if c in hierarchy and not exact(c,s,'fields',set())];mismatches+=['unresolved field '+c+'->'+s for c,s in missed]
  # Narrow exception for proven package-private signature changes wholly owned by a migrated component.
  allowed={m for r in json.loads(lock.read_bytes()) for m in r.get('checked_internal_changes',[])}; actual=set(x.removeprefix('nonprivate ABI ') for x in mismatches if x.startswith('nonprivate ABI '))
  must(actual==allowed and all(x.startswith('nonprivate ABI ') for x in mismatches),'candidate ABI/link failure: '+str(mismatches))
  if allowed:
   (t/'old-signatures').write_text('\n'.join(sorted(allowed))+'\n')
   run('java','-jar',tools/'deps/ecj.jar','-17','-nowarn','-cp',cp,'-d',t,P.Path(__file__).with_name('CallerAudit.java'))
   edges=subprocess.check_output(['java','-XX:-UsePerfData','-Xmx400m','-cp',str(t)+':'+cp,'CallerAudit',str(mpp),str(t/'old-signatures')],text=True).splitlines()[1:]
   for line in edges:
    what,target,caller=line.split('\t');must(what=='direct' and caller.split('->')[0] in d.classes,'non-closed old signature or reflective literal: '+line)
   print('Checked',len(allowed),'changed internal signatures,',len(edges),'direct call edges all within replacement closure; no name literals')

  (t/'plan.tsv').write_text(''.join(k+'\t'+str(v)+'\n' for k,v in sorted(plan.items())))
  run('java','-jar',tools/'deps/ecj.jar','-17','-nowarn','-cp',cp,'-d',t,P.Path(__file__).with_name('ShardOverlay.java'))
  run('java','-Xmx550m','-cp',str(t)+':'+cp,'ShardOverlay',t)
  deltas={f'sdk-{i}.dex':(t/f'new-{i}.dex').read_bytes() for i in range(1,4) if (t/f'new-{i}.dex').exists()};sdk=write_zip(c,deltas,set(),{})
  # Preserve outer 038, root classfile, manifest, all non-Cast resources and other callbacks byte-for-byte.
  data=write_zip(m,{'nicoid/cast-sdk.zip':sdk,idx+'pom-licenses.tsv':ledger.encode(),idx+'notice-file-index.tsv':ni.encode(),idx+'NOTICE.txt':notice.encode()},rem,adds)
  out.write_bytes(data)
  print(json.dumps(dict(updates=summary,donorTypes=len(d.classes),methodRefs=len(d.methods),fieldRefs=len(d.fields),castZipSha256=sha(sdk),sha256=sha(data)),indent=2))
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('mpp',type=P.Path);p.add_argument('repo',type=P.Path);p.add_argument('tools',type=P.Path);p.add_argument('lock',type=P.Path);p.add_argument('cache',type=P.Path);p.add_argument('out',type=P.Path);p.add_argument('base_apk',type=P.Path,nargs='?',default=None);x=p.parse_args();roundtrip(*vars(x).values())
