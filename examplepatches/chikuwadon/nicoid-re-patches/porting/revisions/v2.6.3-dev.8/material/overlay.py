"""Replace complete independently optimized Material namespaces only.
Preserve other Material/helper classes and original DEX version."""
import pathlib as P,zipfile as Z,json,hashlib,re,sys,subprocess as S,struct,collections as C,shutil
mpp=P.Path(sys.argv[1]);tools=P.Path(sys.argv[2]);root=P.Path(sys.argv[3]);out=P.Path(sys.argv[4]);fams=sys.argv[5:];out.mkdir(parents=True,exist_ok=True)
def need(x,msg):
 if not x:raise ValueError(msg)
def sha(x):return hashlib.sha256(x).hexdigest()
def sm(which,*args):S.run(['java','-XX:ActiveProcessorCount=2','-XX:+UseSerialGC','-Xmx410m','-cp',str(tools/'new'/'*'),'com.android.tools.smali.'+which+'.Main',*map(str,args)],check=True)
old=Z.ZipFile(mpp).read('nicoid/material-slider.mpe');(out/'old.dex').write_bytes(old)
need(old[:8] in (b'dex\n038\x00',b'dex\n039\x00'),'unexpected input dex magic')
api=28 if old[:8]==b'dex\n039\x00' else 26
base=out/'base';sm('baksmali','d','-a',api,'--sequential-labels','-j','1',out/'old.dex','-o',base)
ctype=re.compile(r'(?m)^\.class(?: [^ \n]+)*? (L[^;\s]+;)$');typeref=re.compile(r'L[A-Za-z0-9_$/.$\-]+;')
def tree(p):
 r={}
 for f in p.rglob('*.smali'):
  s=f.read_text();m=ctype.search(s);need(m and m[1] not in r,'invalid definition '+str(f));r[m[1]]=s
 return r
before=tree(base);after=dict(before);report={}
ids=json.loads((root/'program/linked-ids.json').read_bytes());idset=set(ids.values());owners=json.loads((root/'program/owners.json').read_bytes())
def rid_refs(smali):
 # Literal resource IDs whose package/type bytes correspond to real app
 # resource types; Float.MAX_VALUE etc. must not be treated as IDs.
 r=set()
 for s in smali.values():
  for h in re.findall(r'(?<![\w])0x7f[0-9a-f]{6}\b',s):
   i=int(h,16)
   if (i>>16)&255 in {(v>>16)&255 for v in idset}:r.add(i)
 return r
puretypes={'Lnicoid/re/materialprobe/isolated/androidx/core/graphics/ColorUtils;','Lnicoid/re/materialprobe/isolated/androidx/collection/internal/ContainerHelpersKt;'}
for fam in fams:
 p='Lnicoid/re/material'+('probe' if fam=='probe-pure' else fam)+'/isolated/';a={n:v for n,v in before.items()if (n in puretypes if fam=='probe-pure' else n.startswith(p))}
 need(a,'no baseline family '+fam)
 u=tree(root/fam/'unrelocated');ren={n:p+n[1:] for n in u};fq={n[1:-1].replace('/','.'):v[1:-1].replace('/','.') for n,v in ren.items()}
 trans=C.Counter();b={}
 for n,s in sorted(u.items()):
  for v in typeref.findall(s):
   if v.startswith(('Landroidx/','Landroid/support/','Lkotlin/','Lkotlinx/','Lcom/google/android/material/','Lorg/jetbrains/')):
    need(v in ren,'unclosed relocated reference '+v+' in '+n)
  # Relocate the whole emitted program closure; standard Android/JDK
  # and external framework classes remain exactly unmodified.
  ss=typeref.sub(lambda m:ren.get(m[0],m[0]),s)
  ss=re.sub(r'(?m)(\bconst-string(?:/jumbo)?\s+[^,]+,\s+")([\w.$]+)(")',lambda m:m[1]+fq.get(m[2],m[2])+m[3],ss)
  need(ctype.search(ss)[1]==ren[n],'relocation definition mismatch '+n)
  b[ren[n]]=ss
  suffix=n[1:-1]+'.class';o=owners.get(suffix)
  if o:trans[o]+=1
  elif '/R$' in n or n.endswith('/R;'):trans['linked-R']+=1
  else:
   # R8 synthetic classes tied to a proven emitted source owner.
   baseclass=n[1:-1]
   while '$' in baseclass and baseclass+'.class' not in owners:baseclass=baseclass.rsplit('$',1)[0]
   o=owners.get(baseclass+'.class');need(o,'unowned R8 type '+n);trans[o]+=1
 if fam=='probe-pure':need(set(a)==set(b)==puretypes,'pure closure gained a non-reviewed type')
 refs=rid_refs(b);missing=refs-idset;need(not missing,'linked resource IDs absent '+fam+' '+str([hex(v)for v in sorted(missing)]))
 oldrefs=rid_refs(a)
 for n in a:after.pop(n)
 need(not after.keys()&b.keys(),'new family ownership collision '+fam);after.update(b)
 report[fam]={'oldClasses':len(a),'newClasses':len(b),'addedTypes':sorted(b.keys()-a.keys()),'removedTypes':sorted(a.keys()-b.keys()),'literalResourceIDs':len(refs),'newLiteralResourceIDs':[hex(v)for v in sorted(refs-oldrefs)],'ownerCounts':dict(sorted(trans.items()))}
 print('family',fam,len(a),'->',len(b),'new refs',[hex(v)for v in sorted(refs-oldrefs)],'owners',dict(trans),flush=True)
# Fail if any other source text changes before assembling.
selected=lambda n:any((n in puretypes if f=='probe-pure' else n.startswith('Lnicoid/re/material'+f+'/isolated/'))for f in fams)
need(all(before[n]==after[n] for n in before if not selected(n)),'unrelated smali changed')
merged=out/'merged'
for n,s in sorted(after.items()):
 f=merged/(n[1:-1]+'.smali');f.parent.mkdir(parents=True,exist_ok=True);f.write_text(s)
dex=out/'material-slider.mpe';sm('smali','a','-a',api,'-j','1',merged,'-o',dex)
v=dex.read_bytes();need(v[:8]==old[:8],'changed DEX version')
# Compare real roundtrip disassembly of all unrelated classes, not only
# original source tree: sequential labels normalize global method addresses.
rr=out/'roundtrip';sm('baksmali','d','-a',api,'--sequential-labels','-j','1',dex,'-o',rr);rt=tree(rr)
need(set(rt)==set(after),'DEX ownership mismatch')
for n in before:
 if not selected(n):need(before[n]==rt[n],'unrelated actual DEX class changed '+n)
stats={'baselineMpeSha256':sha(old),'candidateMpeSha256':sha(v),'oldBytes':len(old),'newBytes':len(v),'oldClassCount':len(before),'newClassCount':len(rt),'unrelatedSame':sum(not selected(n) for n in before),'familyReports':report,'addedTypes':sorted(rt.keys()-before.keys()),'removedTypes':sorted(before.keys()-rt.keys())}
(out/'material-plan.json').write_text(json.dumps(stats,indent=2)+'\n');print('PASS all unrelated actual classes',stats['unrelatedSame'],'DEX 0x'+v[4:7].decode(),'classes',len(before),'->',len(rt),'bytes',len(old),'->',len(v),stats['candidateMpeSha256'],flush=True)
