"""Independent old/new compiled R-symbol comparison against actual DEX values, not class names alone."""
import json,sys,re,pathlib as P
source,raw,out=map(P.Path,sys.argv[1:]);j=json.loads(source.read_bytes());ids=j['ids'];mapped=j['mapped'];symbols=j['symbols'];java={k.replace('.','_') if k.startswith('style/') else k:v for k,v in ids.items()};source_java={k.replace('.','_') if k.startswith('style/') else k:v for k,v in mapped.items()};actual={}
for l in raw.read_text().splitlines():
 a=l.split('\t');assert len(a)==4,repr(l);actual[tuple(a[:3])]=a[3]
def unsigned(n):return f'{n&0xffffffff:08x}'
checked=[];fail=[]
for mod,(pkg,rows) in sorted(symbols.items()):
 pre='Lapp/nicoid/castvendor/'+pkg.replace('.','/')+'/R$';arrays={};indices={}
 def check(k,w):
  got=actual.get(k);checked.append((mod,*k,w,got));
  if got!=w:fail.append((mod,*k,w,got))
 for kind,ty,n,v in rows:
  if ty!='styleable':
   q=ty+'/'+n;key=source_java.get(q,q);key=key.replace('.','_') if ty=='style' else key;check((pre+ty+';','I',n),unsigned(java[key]))
  elif kind=='int[]':arrays[n]=[int(x,0) for x in re.findall(r'0x[0-9a-fA-F]+',v)];indices[n]=[]
 for kind,ty,n,v in rows:
  if ty!='styleable' or kind!='int':continue
  k=max((s for s in arrays if n.startswith(s+'_')),key=len);i=int(v,0);rid=arrays[k][i];rid=ids['attr/'+n[len(k)+1:]] if not rid or rid>>24==0x7f else rid;indices[k].append((rid,n))
 for k,r in arrays.items():
  sortedids=sorted(indices[k]);expect=','.join(unsigned(i) for i,_ in sortedids);check((pre+'styleable;','A',k),expect)
  for i,(_,n) in enumerate(sortedids):check((pre+'styleable;','I',n),unsigned(i))
out.write_text(json.dumps({'checks':len(checked),'failures':len(fail),'details':fail},indent=2)+'\n');print('R symbol checks',len(checked),'failures',len(fail));print(*fail[:30],sep='\n');assert not fail
