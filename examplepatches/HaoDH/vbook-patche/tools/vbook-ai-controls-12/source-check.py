from pathlib import Path
import re,json,sys
S=Path(__file__).resolve().parent;root=Path(sys.argv[1]);out=Path(sys.argv[2]) if len(sys.argv)>2 else root.parent;all={}

for p in root.glob('smali*/**/*.smali'):
 t=p.read_text(encoding='utf-8-sig');m=re.search(r'(?m)^\.class [^\n]* (L[^;]+;)',t)
 if m:all[m[1]]=(p,t)
def resolve(owner,sig,kind,seen=None):
 if owner == 'Ljava/lang/Object;':return kind == 'method' and sig.split('(')[0] in ['<init>','getClass','equals','hashCode','toString','clone','finalize','wait','notify','notifyAll']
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

contracts=[('Lymc;', 'l2:Lveh;', 'field'), ('Lq1j;', 't1:I', 'field'), ('Lq1j;', 'n0:Ljava/lang/String;', 'field'), ('Lq1j;', 'K0:Ljava/util/Map;', 'field'), ('Lq1j;', 'N0:Z', 'field'), ('Lq1j;', 'G0:Lveh;', 'field'), ('Lq1j;', 'p1:Z', 'field'), ('Lq1j;', 'i1:Lbdb;', 'field'), ('Lq1j;', 'j1:Lbdb;', 'field'), ('Lq1j;', 'Q0()Lhqi;', 'method'), ('Lq1j;', 'N0()Lfba;', 'method'), ('Lq1j;', 'B1()V', 'method'), ('Lq1j;', 'W1()V', 'method'), ('Lq1j;', 'v0(Ltd0;)Ltd0;', 'method'), ('Lq1j;', 'd1(Ltd0;Lapj;Z)Ltd0;', 'method'), ('Lqoj;', 'v(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method'), ('Lqoj;', 'B(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method'), ('Lylc;', 'a(Lylc;ZZZLjava/lang/String;Ljava/lang/String;ZLjava/lang/String;I)Lylc;', 'method'), ('Lhaodh/CommentText;', 'U(Ltd0;)Lkbd;', 'method'), ('Lbk3;', 'I(Lfba;)Z', 'method'), ('Lrub;', 'z(Ljava/lang/Object;)V', 'method'), ('Lpo4;', '<init>(IJJLjava/lang/String;Ljava/lang/String;Ljava/util/Map;)V', 'method'), ('Law4;', '<init>(Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;IJJ)V', 'method'), ('Lldi;', '<init>(ZZLjava/lang/String;Ltd0;Ljava/util/ArrayList;Ljava/util/List;Ljava/util/List;I)V', 'method')]
contracts += [('Loxi;', '<init>(Ltd0;Ltd0;Lmia;Ljava/util/List;)V', 'method')]
contracts += [('Lqoj;',n+':Lveh;','field') for n in ['W','S','T','Y','Z','g0']] + [('Lsxi;','c:Ljava/lang/String;','field')]
for owner,sig,kind in contracts:assert resolve(owner,sig,kind),(owner,sig,kind)
assert 'const-string p1, "12"' in all['Lh7g;'][1]
assert '.super Lsth;' in all['Lhaodh/NativeDbCallback;'][1] and '.implements Lgu7;' in all['Lhaodh/NativeDbCallback;'][1]
assert 'SavedReader;->shown' in all['Lhaodh/ReaderPreview;'][1]
assert 'NativeAiForeground;->loaded' in all['Lq1j;'][1]
assert '.locals 74' in all['Ltei;'][1]
print('PASS',len(contracts),'reflection ABI contracts plus capability, native SQL callback, saved reader and expanded anchor registers')

assert "invoke-static {v2, v9}, Lhaodh/NativeAiForeground;->stage" in all["Lq1j;"][1]
assert "invoke-static {v9}, Lhaodh/NativeAiForeground;->commit" in all["Lq1j;"][1]
print("PASS foreground stage uses native continuation; commit uses translated result")

assert resolve('Lqoj;','W:Lveh;','field') and resolve('Lqoj;','g0:Lveh;','field')
assert resolve('Lsxi;','c:Ljava/lang/String;','field')
assert not resolve('Lsxi;','c()Ljava/lang/String;','method'), 'removed getters must not be accepted through Object'
