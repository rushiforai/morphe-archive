from pathlib import Path
import re,json,sys
S=Path(__file__).resolve().parent;root=Path(sys.argv[1]);out=Path(sys.argv[2]) if len(sys.argv)>2 else root.parent;all={}

for p in root.glob('smali*/**/*.smali'):
 t=p.read_text(encoding='utf-8-sig');m=re.search(r'(?m)^\.class [^\n]* (L[^;]+;)',t)
 if m:all[m[1]]=(p,t)
def resolve(owner,sig,kind,seen=None):
 if owner not in all:return owner.startswith(('Ljava/','Landroid/','Lkotlin/','Lorg/','Lcom/'))
 seen=set() if seen is None else seen
 if owner in seen:return False
 seen.add(owner);t=all[owner][1]
 if kind=='method':
  if any(h.split()[-1]==sig for h in re.findall(r'(?m)^\.method [^\n]*',t)):return True
  if sig.startswith('<init>'):return False
 else:
  if any(h.split(' =')[0].split()[-1]==sig for h in re.findall(r'(?m)^\.field [^\n]*',t)):return True
 return any(resolve(k,sig,kind,seen) for k in re.findall(r'(?m)^\.(?:super|implements) (L[^;]+;)',t))
plans=json.loads((S/'native-patches.json').read_text());files={str((root/p['path']).resolve()) for p in plans};fail=[];checked=0
for owner,(p,t) in all.items():
 if not owner.startswith('Lhaodh/') and str(p.resolve()) not in files:continue
 for line in t.splitlines():
  if not line.strip().startswith(('invoke-','iget','iput','sget','sput')):continue
  m=re.search(r'(L[\w/$]+;)->([^\s,]+)',line)
  if not m:continue
  own,sig=m.groups();kind='method' if '(' in sig else 'field'
  if own not in all:continue
  checked+=1
  if not resolve(own,sig,kind):fail.append((p.name,line.strip()))
print('Checked',checked,'native/AI member references; unresolved',len(fail));print('\n'.join(map(str,fail[:30])))
(out/'link-report.json').write_text(json.dumps({'checked':checked,'unresolved':fail},indent=2));assert not fail

contracts=[('Lkic;','m2:Ly5h;','field'),('Liri;','u1:I','field'),('Liri;','o0:Ljava/lang/String;','field'),('Liri;','L0:Ljava/util/Map;','field'),('Liri;','O0:Z','field'),('Liri;','H0:Ly5h;','field'),('Liri;','q1:Z','field'),('Liri;','j1:Lq9b;','field'),('Liri;','k1:Lq9b;','field'),('Liri;','O0()Lhgi;','method'),('Liri;','L0()Lv7a;','method'),('Liri;','z1()V','method'),('Liri;','U1()V','method'),('Liri;','v0(Lid0;)Lid0;','method'),('Liri;','b1(Lid0;Ltdj;Z)Lid0;','method'),('Ljdj;','v(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;','method'),('Ljdj;','B(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;','method'),('Lmhc;','a(Lmhc;ZZZLjava/lang/String;Ljava/lang/String;ZLjava/lang/String;I)Lmhc;','method'),('Ljk2;','U(Lid0;)Lr6d;','method'),('Leh2;','K(Lv7a;)Z','method'),('Lq67;','t0(Ljava/lang/Object;)V','method'),('Lum4;','<init>(IJJLjava/lang/String;Ljava/lang/String;Ljava/util/Map;)V','method'),('Liu4;','<init>(Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;IJJ)V','method'),('Ly3i;','<init>(ZZLjava/lang/String;Lid0;Ljava/util/ArrayList;Ljava/util/List;Ljava/util/List;I)V','method')]
for owner,sig,kind in contracts:assert resolve(owner,sig,kind),(owner,sig,kind)
assert 'const-string p1, "11"' in all['Lb1g;'][1]
assert '.super Ltkh;' in all['Lhaodh/NativeDbCallback;'][1] and '.implements Lwr7;' in all['Lhaodh/NativeDbCallback;'][1]
assert 'SavedReader;->shown' in all['Lhaodh/ReaderPreview;'][1]
assert 'NativeAiForeground;->loaded' in all['Liri;'][1]
assert '.locals 74' in all['Lb5i;'][1]
print('PASS',len(contracts),'reflection ABI contracts plus capability, native SQL callback, saved reader and expanded anchor registers')
