"""Build a Cast binary closure against a verified previous MPP. Candidate probe emits an overlay for independent full-link testing; only the lock's reviewed binary closures may enter a reproducible build."""
import argparse, collections, hashlib, io, json, pathlib as P, re, shutil, subprocess, sys, tempfile, zipfile as Z, xml.etree.ElementTree as X
VENDOR='Lapp/nicoid/castvendor/'
def must(x,msg):
 if not x:raise ValueError(msg)
def sha(b):return hashlib.sha256(b).hexdigest()
def zwrite(old,changed,removed,added):
 out=io.BytesIO()
 with Z.ZipFile(out,'w') as z:
  for e in old.infolist():
   if e.filename not in removed:z.writestr(e,changed.get(e.filename,old.read(e)))
  for n,b in sorted(added.items()):
   i=Z.ZipInfo(n,(2026,12,24,0,0,0));i.compress_type=Z.ZIP_DEFLATED;z.writestr(i,b)
 return out.getvalue()
def dexname(n):return (VENDOR if n.startswith(('androidx/','android/support/','kotlin/','kotlinx/')) else 'L')+n+';'
def artifact(c,cache):
 p=next((d/(c['sha256']+'.'+c['artifact'].rsplit('.',1)[1]) for d in cache if (d/(c['sha256']+'.'+c['artifact'].rsplit('.',1)[1])).exists()),None);must(p is not None,'Missing locked input '+c['artifact']);b=p.read_bytes();must(sha(b)==c['sha256'],'digest '+c['artifact']);z=Z.ZipFile(io.BytesIO(b));j=Z.ZipFile(io.BytesIO(z.read('classes.jar'))) if 'classes.jar' in z.namelist() else z
 return z,j
def classset(j):return {dexname(n[:-6]) for n in j.namelist() if n.endswith('.class') and n!='module-info.class' and not n.startswith('META-INF/')}
def critical(z):
 out={}
 if z is None:return out
 for n in z.namelist():
  if n.endswith('/') or not n.startswith(('res/','assets/','jni/','libs/')):continue
  b=z.read(n)
  if re.fullmatch(r'res/values(?:-[^/]+)?/[^/]+\.xml',n):
   def canonical(x):return (x.tag,sorted(x.attrib.items()),(x.text or '').strip(),[canonical(k) for k in x],(x.tail or '').strip())
   x=X.fromstring(b)
   if x.tag=='resources' and not list(x) and not x.attrib and not (x.text or '').strip():continue
   b=repr(canonical(x)).encode()
  out[n]=sha(b)
 return out
def manifest(z):
 if z is None or 'AndroidManifest.xml' not in z.namelist():return None
 root=X.fromstring(z.read('AndroidManifest.xml'));ns='{http://schemas.android.com/apk/res/android}';sdk=root.find('uses-sdk')
 root.attrib.pop(ns+"versionName",None);root.attrib.pop(ns+"versionCode",None)
 if sdk is not None:
  must(int(sdk.attrib.get(ns+'minSdkVersion','1'))<=26,'minSdk > API26');root.remove(sdk)
 def canonical(x):return (x.tag,sorted(x.attrib.items()),(x.text or '').strip(),[canonical(k) for k in x])
 return canonical(root)
def rtable(z):return z.read('R.txt').decode().splitlines() if z and 'R.txt' in z.namelist() else []
def notice_files(c,z,j):
 prefix=f"{c['g']}_{c['a']}_{c['latest']}_"+c['candidate']['artifact'].rsplit('/',1)[-1];out={}
 for q,mid in [(z,'')]+([(j,'classes.jar/')] if z is not j else []):
  for n in q.namelist():
   if not n.endswith('/') and re.search(r'(?i)(?:^|[_.-])(licen[sc]es?|notices?|copying|copyright|third[_-]party[_-]licenses?)(?:$|[_.-])',n.rsplit('/',1)[-1]):out[prefix+'/'+mid+n]=q.read(n)
 return out
def compile_donor(rows,cache,tools,t,cp,run,owner,plans,preflight_no_resources=False):
 allnew=set();oldclasses=set();actual={};edited_r=[]
 source=t/'sources.jar';out=t/'d8';out.mkdir()
 with Z.ZipFile(source,'w',compression=Z.ZIP_DEFLATED) as f:
  for r in rows:
   oz,oj=artifact(r['embedded_baseline'],cache) if r.get('embedded_baseline') else (None,None);nz,nj=artifact(r['candidate'],cache);a=r['a'];o=classset(oj) if oj else set();n=classset(nj);omitted=set(r.get('omit_unused_types',[]))
   # Only preserve historically absent optional official classes when exact whole-family closure evidence permits.
   must(omitted<=n and not omitted&owner.keys(),a+': omitted type was present in original or absent in donor')
   n-=omitted
   must(not allnew&n,a+': duplicate donor classes');allnew|=n;oldclasses|=o
   # AAR resources are compared semantically, R class declarations remain owned by the previous verified overlay.
   if preflight_no_resources:
    # Probe ONLY: keep old resources to discover the true missing R/caller closure.
    # Never eligible for a reproducible candidate or APK apply.
    pass
   elif not r.get('resource_plan'):
    must(critical(oz)==critical(nz),a+': resources/assets/native changed')
    must(rtable(oz)==rtable(nz),a+': R table changed')
    om,nm=manifest(oz),manifest(nz)
    if om is None and nm is not None:must(not nm[3] and len(dict(nm[1]))<=1,a+': new manifest components')
    elif om is not None and nm is None:must(not om[3] and len(dict(om[1]))<=1,a+': removed manifest')
    else:must(om==nm,a+': manifest component/permission changed')
   else:
    plan=r['resource_plan'];must(plan in plans and a in plans[plan][1]['verifiedModules'],a+': unreviewed resource change');rr=plans[plan][1];dig=[c['sha256'] for c in [r.get('embedded_baseline'),r['candidate']] if c];allowed=rr.get('donors',{}).get(a,rr.get('donorAarSHA256',[]));must(set(dig)<=set(allowed),a+': resource plan donor SHA mismatch');must(rr.get('manifest') in ('unchanged','merged'),a+': unreviewed manifest plan');edited_r.append(plan)
   for e in nj.infolist():
    if not e.filename.endswith('.class') or e.filename=='module-info.class' or e.filename.startswith('META-INF/') or dexname(e.filename[:-6]) in omitted:continue
    f.writestr(e.filename,nj.read(e))
   if r.get('supplement'):
    su=r['supplement'];sz,sj=artifact(su,cache);names=set(r.get('supplement_types',[]));must(names and names<=classset(sj) and not names&allnew and not names&owner.keys(),a+': supplement missing/collision')
    for entry in sj.namelist():
     if entry.endswith('.class') and dexname(entry[:-6]) in names:f.writestr(entry,sj.read(entry))
    n|=names;allnew|=names
   actual[a]=(o,n,nz,nj)
 run('java','-XX:ActiveProcessorCount=2','-Xmx650m','-cp',tools/'deps/r8.jar','com.android.tools.r8.D8','--release','--thread-count','2','--min-api','26','--lib',P.Path(shutil.which('java')).resolve().parent.parent,'--lib',tools/'deps/api28.jar','--output',out,source)
 def sm(which,*args):run('java','-XX:ActiveProcessorCount=2','-Xmx500m','-cp',cp,'com.android.tools.smali.'+which+'.Main',*args)
 for x in sorted(out.glob('classes*.dex')):sm('baksmali','d','-a','28',x,'-o',t/'smali')
 for f in (t/'smali').rglob('*.smali'):
  s=f.read_text();s=re.sub(r'L(androidx/|android/support/|kotlin/|kotlinx/)',VENDOR+r'\1',s);s=re.sub(r'"((?:androidx|kotlinx?|android\.support)\.[A-Za-z0-9_.$]+)"',r'"app.nicoid.castvendor.\1"',s)
  name=re.search(r'(?m)^\.class (?:[^\n]* )?(L[^;\s]+;)$',s)[1];new=t/'tree'/(name[1:-1]+'.smali');new.parent.mkdir(parents=True,exist_ok=True);must(not new.exists(),'duplicate compiled donor '+name);new.write_text(s)
 # Resource lane's R stubs are explicit, content-locked input, not invented IDs.
 for p in sorted(set(edited_r)):
  path,r=plans[p]
  for n,v in r.get('r_smali',{}).items():
   b=path.parent.joinpath(v['file']).read_bytes();must(sha(b)==v['sha256'],'R smali SHA '+n);must(re.match(r'^Lapp/nicoid/castvendor/androidx/[^;]+/R(?:\$[^;]+)?;$',n),'unexpected R class '+n);dest=t/'tree'/(n[1:-1]+'.smali');must(not dest.exists(),'duplicate R '+n);dest.parent.mkdir(parents=True,exist_ok=True);dest.write_bytes(b);allnew.add(n)
  changed=collections.defaultdict(list)
  for x in r.get('changedFields',[]):changed[x['owner']].append(x)
  for n,fields in sorted(changed.items()):
   must(n in owner and re.fullmatch(r'Lapp/nicoid/castvendor/androidx/[^;]+/R\$[^;]+;',n),'existing R owner '+n)
   must(n not in allnew,'R already in donor '+n);dest=t/'tree'/(n[1:-1]+'.smali');sm('baksmali','d','-a','28','--classes',n,t/f'sdk-{owner[n]}.dex','-o',t/'original-r')
   old=(t/'original-r'/(n[1:-1]+'.smali')).read_text()
   for x in fields:
    f=x['field'].removesuffix(':I');pattern=r'(?m)^(\.field [^\n]*\b'+re.escape(f)+r':I\s*=\s*)(0x[0-9a-fA-F]+|\d+)$';m=re.search(pattern,old);must(m and int(m[2],0)==int(str(x['oldId']),0),'R old value mismatch '+n+'->'+f);old=old[:m.start(2)]+hex(int(str(x['newId']),0))+old[m.end(2):]
   dest.parent.mkdir(parents=True,exist_ok=True);dest.write_text(old);allnew.add(n)
 sm('smali','a','-a','28','-j','2',t/'tree','-o',t/'donor.dex')
 return allnew,oldclasses,actual

def apply(mpp,repo,tools,lock,cache,out,apk,probe,preflight_no_resources):
 if preflight_no_resources:must(probe and out.name.endswith('.probe.mpp'),'resource-incomplete probe is not a candidate')
 sys.path.insert(0,str(repo/'porting/revisions/v2.3.2-dependency-audit'));from audit_dependencies import Dex
 cp=':'.join(str(x) for x in sorted((tools/'new').glob('*.jar')));rows=json.loads(lock.read_bytes());idx='META-INF/nicoid-cast/';plans={}
 for r in rows:
  if 'resource_plan' in r:
   p=(lock.parent/r['resource_plan']).resolve();b=p.read_bytes();must(sha(b)==r.get('resource_plan_sha256'),'resource plan SHA mismatch');plans[r['resource_plan']]=(p,json.loads(b))
 def run(*args):subprocess.run(list(map(str,args)),check=True)
 with Z.ZipFile(mpp) as m,Z.ZipFile(io.BytesIO(m.read('nicoid/cast-sdk.zip'))) as c,tempfile.TemporaryDirectory(dir=out.parent) as td:
  t=P.Path(td);owner={};before={}
  if not probe:must(sha(m.read('nicoid/cast-sdk.zip'))==rows[0].get('input_cast_sha256'),'unexpected baseline Cast payload SHA')
  for i in range(1,4):
   n=f'sdk-{i}.dex';b=c.read(n);(t/n).write_bytes(b);d=Dex(b);must(not d.classes.keys()&owner.keys(),'Cast duplicate');owner.update(dict.fromkeys(d.classes,i));before.update(d.classes)
  assert len(owner)==len(before)
  ledger_before=m.read(idx+'pom-licenses.tsv').decode()
  for r in rows:
   if r.get('supplement'):
    su=r['supplement'];must(f"{su['group']}:{su['module']}:{su['version']}\t" in ledger_before,'supplement not already credited same-version owner')
  allnew,oldclasses,actual=compile_donor(rows,cache,tools,t,cp,run,owner,plans,preflight_no_resources);d=Dex((t/'donor.dex').read_bytes());after=d.classes;names=set(after);missing=allnew-names;must(not missing,'Donor class stripped '+str(sorted(missing)))
  def base(n,allowed):
   # Recognize generated compiler classes only under a known source owner.
   for rg in (r'(.+?)\$\$ExternalSynthetic[^;]*;',r'(.+?)\$\$Lambda\$[^;]*;',r'(.+?)\$[0-9]+;',r'(.+?)\$-CC;',r'(.+?)-IA;',r'(.+?)-CC;',r'(.+?)-\$\$Lambda[^;]*;'):
    m=re.fullmatch(rg,n)
    if m and m[1]+';' in allowed:return m[1]+';'
   return None
  orphan=names-allnew;must(all(base(n,allnew) for n in orphan),'Unowned D8 generated class '+str(sorted(n for n in orphan if not base(n,allnew))))
  replaceable=(oldclasses&owner.keys())|{n for n in owner if base(n,oldclasses)}
  retained={n for r in rows for n in r.get("preserved_d8_helpers",[])};must(all(n in replaceable and n not in names and "$$ExternalSyntheticBackport" in n for n in retained),"Invalid shared compiler backport preservation");replaceable-=retained
  # R classes are separately reviewed; never replace unrelated SDK owners.
  replaceable|={n for n in names if re.fullmatch(r'Lapp/nicoid/castvendor/androidx/[^;]+/R(?:\$[^;]+)?;',n) and n in owner}
  collision=(names&owner.keys())-replaceable;must(not collision,'Donor class collides with unselected owner '+str(sorted(collision)))
  delete=replaceable-names;restored=(oldclasses-owner.keys())&names
  check={'removed_types':sorted(delete),'restored_types':sorted(restored),'donor_types':len(names),'old_ownership':len(replaceable),'component_count':len(rows)}
  if not probe:
   approved=rows[0].get('reviewed') or {};must(approved==check,'unreviewed binary closure: '+str(check))
  # All removals are reviewed by separate actual linkage gate, not raw class-count assumptions.
  plan={}
  for a,(o,n,z,j) in actual.items():
   anchors=sorted(o&owner.keys());dest=owner[anchors[0]] if anchors else 2
   for name in sorted(names):
    if name not in n and base(name,n) is None:continue
    k=name
    while k not in owner and '$' in k:k=k.rsplit('$',1)[0]+';'
    plan[name]=owner.get(k,dest)
  for n in names-plan.keys():plan[n]=owner.get(n,2) # explicit R stubs
  (t/'plan.tsv').write_text(''.join(k+'\t'+str(v)+'\n' for k,v in sorted(plan.items())));(t/'delete.tsv').write_text(''.join(n+'\n' for n in sorted(delete)))
  # No contribution may collide with other MPP classes (or stock when an applied baseline is present).
  for n in m.namelist():
   if n.startswith('nicoid/') and n.endswith('.mpe'):
    must(not names&Dex(m.read(n)).classes.keys(),'Collision with '+n)
  if apk:
   for e in Z.ZipFile(apk).infolist():
    if re.fullmatch(r'classes\d*\.dex',e.filename):
     aa=Z.ZipFile(apk);must(not (names-owner.keys())&Dex(aa.read(e.filename)).classes.keys(),'stock or helper donor collision')
  run('java','-jar',tools/'deps/ecj.jar','-17','-nowarn','-cp',cp,'-d',t,P.Path(__file__).with_name('ShardOverlay.java'))
  run('java','-XX:ActiveProcessorCount=2','-XX:+UseSerialGC','-Xmx410m','-cp',str(t)+':'+cp,'ShardOverlay',t)
  deltas={f'sdk-{i}.dex':(t/f'new-{i}.dex').read_bytes() for i in range(1,4) if (t/f'new-{i}.dex').exists()};sdk=zwrite(c,deltas,set(),{})
  if not probe:must(sha(sdk)==rows[0].get('output_cast_sha256'),'candidate Cast payload SHA mismatch')
  notice=m.read(idx+'NOTICE.txt').decode();ledger=m.read(idx+'pom-licenses.tsv').decode();ni=m.read(idx+'notice-file-index.tsv').decode();rem=set();adds={};lines=ni.splitlines()
  for r in rows:
   g,a,v,nv=r['g'],r['a'],r['old'],r['latest'];nz,nj=actual[a][2:];oc=f'{g}:{a}:{v}';nc=f'{g}:{a}:{nv}';fs=notice_files(r,nz,nj)
   if v is not None:
    must(oc+'\t' in ledger and oc+'\t' in notice,a+': stale coordinate');ledger=ledger.replace(oc+'\t',nc+'\t');notice=re.sub(re.escape(oc)+r'\t\d+ embedded files',nc+'\t'+str(len(fs))+' embedded files',notice)
    for l in lines:
     if l.startswith(oc+'\t'):rem.add(idx+l.split('\t')[1])
    lines=[l for l in lines if not l.startswith(oc+'\t')]
   else:
    must(bool(r.get('license')),a+': new artifact requires provenance license');ledger+=nc+'\t'+r['license']+'\n';notice+=nc+'\t'+str(len(fs))+' embedded files\n'
   for p,b in fs.items():adds[idx+p]=b;lines.append(nc+'\t'+p+'\t'+sha(b))
  ni=lines[0]+'\n'+'\n'.join(sorted(lines[1:]))+'\n'
  changes={'nicoid/cast-sdk.zip':sdk,idx+'NOTICE.txt':notice.encode(),idx+'notice-file-index.tsv':ni.encode(),idx+'pom-licenses.tsv':ledger.encode()}
  for path,plan in plans.values():
   if plan.get('resourceZip'):
    z=plan['resourceZip'];b=(path.parent/z['file']).read_bytes();must(sha(b)==z['sha256'],'resource ZIP SHA mismatch');must('nicoid/resources.zip' not in changes,'resource plans must share one combined full resource ZIP');origres=Z.ZipFile(io.BytesIO(m.read('nicoid/resources.zip')));newres=Z.ZipFile(io.BytesIO(b));oldman=origres.read('AndroidManifest.xml');newman=newres.read('AndroidManifest.xml')
    if plan.get('manifest')=='merged':
     must(plan.get('manifestChanges') and sha(oldman)==plan.get('baselineManifestSha256') and sha(newman)==plan.get('manifestSha256'),'Manifest delta lacks audited baseline/new hash')
    else:must(oldman==newman,'unexpected Manifest modification')
    changes['nicoid/resources.zip']=b
  data=zwrite(m,changes,rem,adds);out.write_bytes(data)
  summary=dict(check,castZipSha256=sha(sdk),sha256=sha(data),methodRefs=len(d.methods),fieldRefs=len(d.fields));out.with_suffix('.inventory.json').write_text(json.dumps(summary,indent=2)+'\n');print(json.dumps({k:v if not isinstance(v,list) else len(v) for k,v in summary.items()}))
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('mpp',type=P.Path);p.add_argument('repo',type=P.Path);p.add_argument('tools',type=P.Path);p.add_argument('lock',type=P.Path);p.add_argument('cache',type=P.Path,nargs='+');p.add_argument('--out',type=P.Path,required=True);p.add_argument('--apk',type=P.Path);p.add_argument('--probe',action='store_true');p.add_argument('--preflight-no-resources',action='store_true');args=p.parse_args();apply(*vars(args).values())
