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

contracts=[('Lbuc;', 'l2:Llrh;', 'field'), ('Lwdj;', 't1:I', 'field'), ('Lwdj;', 'n0:Ljava/lang/String;', 'field'), ('Lwdj;', 'K0:Ljava/util/Map;', 'field'), ('Lwdj;', 'N0:Z', 'field'), ('Lwdj;', 'G0:Llrh;', 'field'), ('Lwdj;', 'p1:Z', 'field'), ('Lwdj;', 'i1:Lbkb;', 'field'), ('Lwdj;', 'j1:Lbkb;', 'field'), ('Lwdj;', 'Q0()Lj2j;', 'method'), ('Lwdj;', 'N0()Lpha;', 'method'), ('Lwdj;', 'B1()V', 'method'), ('Lwdj;', 'W1()V', 'method'), ('Lwdj;', 'w0(Lud0;)Lud0;', 'method'), ('Lwdj;', 'd1(Lud0;Lc1k;Z)Lud0;', 'method'), ('Ls0k;', 'v(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method'), ('Ls0k;', 'B(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method'), ('Lbtc;', 'a(Lbtc;ZZZLjava/lang/String;Ljava/lang/String;ZLjava/lang/String;I)Lbtc;', 'method'), ('Lhaodh/CommentText;', 'U(Lud0;)Lwid;', 'method'), ('Lk15;', 'j0(Lpha;)Z', 'method'), ('Lsbe;', 'q(Ljava/lang/Object;)V', 'method'), ('Lns4;', '<init>(IJJLjava/lang/String;Ljava/lang/String;Ljava/util/Map;)V', 'method'), ('Lzz4;', '<init>(Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;IJJ)V', 'method'), ('Lvpi;', '<init>(ZZLjava/lang/String;Lud0;Ljava/util/ArrayList;Ljava/util/List;Ljava/util/List;I)V', 'method')]
contracts += [('Lx9j;', '<init>(Lud0;Lud0;Ljava/util/List;Ljava/util/List;)V', 'method')]
contracts += [('Ls0k;',n+':Llrh;','field') for n in ['W','S','T','Y','Z','g0']] + [('Lcaj;', 'c:Ljava/lang/String;', 'field')]
for owner,sig,kind in contracts:assert resolve(owner,sig,kind),(owner,sig,kind)
assert 'const-string p1, "15"' in all['Ljhg;'][1]
assert '.super Lk6i;' in all['Lhaodh/NativeDbCallback;'][1] and '.implements Lkz7;' in all['Lhaodh/NativeDbCallback;'][1]
assert 'SavedReader;->shown' in all['Lhaodh/ReaderPreview;'][1]
assert 'NativeAiForeground;->loaded' in all['Lwdj;'][1]
assert '.locals 75' in all['Lxqi;'][1]
print('PASS',len(contracts),'reflection ABI contracts plus capability, native SQL callback, saved reader and expanded anchor registers')

assert "invoke-static {v5, v6}, Lhaodh/NativeAiForeground;->stage" in all["Lwdj;"][1]
assert "invoke-static {v6}, Lhaodh/NativeAiForeground;->commit" in all["Lwdj;"][1]
print("PASS foreground stage uses native continuation; commit uses translated result")

assert resolve('Ls0k;', 'W:Llrh;', 'field') and resolve('Ls0k;', 'g0:Llrh;', 'field')
assert resolve('Lcaj;', 'c:Ljava/lang/String;', 'field')
assert not resolve('Lcaj;', 'c()Ljava/lang/String;', 'method'), 'removed getters must not be accepted through Object'

assert "invoke-static {v2}, Lhaodh/ReaderReady;->keepTitle" in all["Lwdj;"][1]
assert "move-result v37" in all["Lwdj;"][1]
