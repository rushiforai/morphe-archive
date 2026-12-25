"""Regenerate the exact linked R scalar/styleable ABI; retain legacy fields."""
import pathlib as P,zipfile as Z,io,json,hashlib,re,collections as C,sys,subprocess as S,os
mpp,repo,tools,out=map(P.Path,sys.argv[1:]);j=json.loads((out/'symbol-input.json').read_bytes());symbols=j['symbols'];ids=j['ids'];mapped=j['mapped'];plan=json.loads((out/'resource-plan.json').read_bytes())
def need(c,m):
 if not c:raise ValueError(m)
def sha(b):return hashlib.sha256(b).hexdigest()
sys.path.insert(0,str(repo/'porting/revisions/v2.3.2-dependency-audit'));from audit_dependencies import Dex
owners={};sdk=Z.ZipFile(io.BytesIO(Z.ZipFile(mpp).read('nicoid/cast-sdk.zip')))
for f in sdk.namelist():
 if not re.fullmatch(r'sdk-\d+.dex',f):continue
 b=sdk.read(f);p=out/f;p.write_bytes(b)
 for n in Dex(b).classes:owners[n]=p
def javakeys(values):
 out={}
 for n,v in values.items():
  k=n.replace('.','_') if n.startswith('style/') else n
  need(k not in out or out[k]==v,'R Java resource spelling collision '+k);out[k]=v
 return out
java=javakeys(ids)
source_java=javakeys(mapped)
cp=':'.join(map(str,sorted(tools.glob('*.jar'))))
for mod,(pkg,rows) in sorted(symbols.items()):
 fields=C.defaultdict(dict);arrays={};indices={}
 pre='Lapp/nicoid/castvendor/'+pkg.replace('.','/')+'/R$'
 for kind,ty,n,v in rows:
  if ty!='styleable':
   q=ty+'/'+n;key=source_java.get(q,q);key=key.replace('.','_') if ty=='style' else key
   need(key in java,'unknown R '+mod+' '+key);fields[ty][n]=java[key]
  elif kind=='int[]':
   arrays[n]=[int(v,0)for v in re.findall(r'0x[0-9a-fA-F]+',v)];indices[n]={}
 # R.txt arrays carry 0 placeholders for local attrs. Resolve using symbolic
 # index fields, not source order or placeholder value.
 for kind,ty,n,v in rows:
  if ty!='styleable' or kind!='int':continue
  matches=[k for k in arrays if n.startswith(k+'_')];need(matches,'orphan styleable '+n);k=max(matches,key=len);i=int(v,0);a=arrays[k];need(0<=i<len(a) and i not in indices[k],'bad styleable index '+mod+' '+n)
  rid=a[i];local=n[len(k)+1:]
  if rid==0 or rid>>24==0x7f:rid=ids['attr/'+local]
  else:need(rid>>24==1,'unknown framework attr '+hex(rid))
  indices[k][i]=(n,rid)
 for k,a in arrays.items():
  need(len(indices[k])==len(a),'styleable incomplete '+k);ordered=sorted(indices[k].values(),key=lambda t:t[1]);need(len(set(r for n,r in ordered))==len(ordered),'duplicate attr in '+k)
  arrays[k]=[r for n,r in ordered]
  for i,(n,r) in enumerate(ordered):fields['styleable'][n]=i
 if arrays:fields.setdefault('styleable',{})
 for typ,vals in sorted(fields.items()):
  owner=pre+typ+';';fn=P.Path(owner[1:-1]+'.smali');oldfile=out/'old-r'/fn;dest=out/'r'/fn;dest.parent.mkdir(parents=True,exist_ok=True);prior=owners.get(owner)
  if prior:
   S.run(['java','-XX:ActiveProcessorCount=2','-Xmx350m','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','--classes',owner,str(prior),'-o',str(out/'old-r')],check=True)
   old=oldfile.read_text()
  else:old=f'.class public final {owner}\n.super Ljava/lang/Object;\n'
  s=old;newfields=[]
  def setfield(k,v):
   global s
   p=re.search(r'(?m)^(\.field [^\n]*\b'+re.escape(k)+r':I\s*=\s*)(0x[0-9a-fA-F]+|\d+)$',s)
   if p:
    if int(p[2],0)!=v:s=s[:p.start(2)]+hex(v)+s[p.end(2):]
   else:
    need(' '+k+':I' not in s,'unsupported R field '+k);newfields.append(f'.field public static final {k}:I = 0x{v:x}')
  # Legacy old AAR transitive IDs retain binary members; alias their scalar
  # values too when their actual resource is now isolated.
  if typ!='styleable':
   for k,v in re.findall(r'(?m)^\.field [^\n]* ([^: ]+):I\s*=\s*(\S+)$',old):
    q=typ+'/'+k;key=source_java.get(q)
    if key:
     key=key.replace('.','_') if typ=='style' else key
     if key!=q:vals.setdefault(k,java[key])
  for k,v in sorted(vals.items()):setfield(k,v)
  if typ=='styleable':
   ins=[];data=[]
   for i,(n,ar) in enumerate(sorted(arrays.items())):
    if not re.search(r'(?m)^\.field [^\n]*\b'+re.escape(n)+r':\[I$',s):newfields.append(f'.field public static final {n}:[I')
    ins += [f'    const v0, 0x{len(ar):x}','    new-array v0, v0, [I']
    if ar:ins.append(f'    fill-array-data v0, :cast7_array_{i}')
    ins.append(f'    sput-object v0, {owner}->{n}:[I')
    if ar:data += [f'    :cast7_array_{i}','    .array-data 4',*[f'        0x{v:x}' for v in ar],'    .end array-data']
   cl=list(re.finditer(r'(?m)^\.method [^\n]*<clinit>\(\)V$',s));need(len(cl)<=1,'duplicate old class init '+owner);pos=cl[0].start() if cl else -1
   if pos<0:s+='\n.method static constructor <clinit>()V\n    .registers 1\n'+'\n'.join(ins)+'\n    return-void\n'+'\n'.join(data)+'\n.end method\n'
   else:
    end=s.index('.end method',pos);body=s[pos:end];need(body.count('    return-void')==1,'unsupported existing R init '+owner)
    body=body.replace('.registers 0','.registers 1').replace('    return-void','\n'.join(ins)+'\n    return-void')+'\n'+'\n'.join(data)+'\n'
    s=s[:pos]+body+s[end:]
  if newfields:
   pos=s.find('.method ');pos=len(s)if pos<0 else pos;s=s[:pos]+'\n'+'\n'.join(newfields)+'\n'+s[pos:]
  if typ=='styleable':need(len(re.findall(r'(?m)^\.method [^\n]*<clinit>\(\)V$',s))==1,'generated duplicate class init '+owner)
  if s==old:continue
  dest.write_text(s);plan['r_smali'][owner]={'file':str(dest.relative_to(out)),'sha256':sha(dest.read_bytes())}
  # Verify all emitted field values, not merely non-zero.
  got={k:int(v,0)for k,v in re.findall(r'(?m)^\.field [^\n]* ([^: ]+):I\s*=\s*(\S+)$',s)}
  need(all(got[k]==v for k,v in vals.items()),'R field value mismatch '+owner)
  if typ=='styleable':
   for n,ar in arrays.items():need(f'{owner}->{n}:[I' in s and len(ar)==len(indices[n]),'array init missing '+n)
print('R regenerated classes',len(plan['r_smali']),flush=True)
S.run(['java','-XX:ActiveProcessorCount=2','-Xmx350m','-cp',cp,'com.android.tools.smali.smali.Main','a','-a','28','-j','2',str(out/'r'),'-o',str(out/'linked-r.dex')],check=True)
actual=Dex((out/'linked-r.dex').read_bytes()).classes
need(set(actual)==set(plan['r_smali']),'R assembly ownership mismatch')
(out/'resource-plan.json').write_text(json.dumps(plan,indent=2)+'\n')
print('PASS assembled R ABI',len(actual),'classes',flush=True)
