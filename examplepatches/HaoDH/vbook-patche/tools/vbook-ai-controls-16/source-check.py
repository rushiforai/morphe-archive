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

contracts=[('Lnyc;', 'l2:Lhvh;', 'field'), ('Lkij;', 't1:I', 'field'), ('Lkij;', 'n0:Ljava/lang/String;', 'field'), ('Lkij;', 'K0:Ljava/util/Map;', 'field'), ('Lkij;', 'N0:Z', 'field'), ('Lkij;', 'G0:Lhvh;', 'field'), ('Lkij;', 'p1:Z', 'field'), ('Lkij;', 'i1:Lbnb;', 'field'), ('Lkij;', 'j1:Lbnb;', 'field'), ('Lkij;', 'R0()Lw6j;', 'method'), ('Lkij;', 'O0()Lska;', 'method'), ('Lkij;', 'C1()V', 'method'), ('Lkij;', 'Z1()V', 'method'), ('Lkij;', 'w0(Lee0;)Lee0;', 'method'), ('Lkij;', 'e1(Lee0;Ly5k;Z)Lee0;', 'method'), ('Ln5k;', 'v(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method'), ('Ln5k;', 'B(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method'), ('Llxc;', 'a(Llxc;ZZZLjava/lang/String;Ljava/lang/String;ZLjava/lang/String;I)Llxc;', 'method'), ('Lhaodh/CommentText;', 'U(Lee0;)Lnnd;', 'method'), ('Lxi4;', 'Z(Lska;)Z', 'method'), ('La8c;', 'B(Ljava/lang/Object;)V', 'method'), ('Lst4;', '<init>(IJJLjava/lang/String;Ljava/lang/String;Ljava/util/Map;)V', 'method'), ('Le15;', '<init>(Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;IJJ)V', 'method'), ('Luti;', '<init>(ZZLjava/lang/String;Lee0;Ljava/util/ArrayList;Ljava/util/List;Ljava/util/List;I)V', 'method')]
contracts += [('Lkej;', '<init>(Lee0;Lee0;Lcsa;Ljava/util/List;)V', 'method')]
contracts += [('Ln5k;',n+':Lhvh;','field') for n in ['W','S','T','Y','Z','g0']] + [('Loej;', 'c:Ljava/lang/String;', 'field')]
contracts += [('Ly5k;', '<init>(Ljava/lang/String;Ljava/util/ArrayList;)V', 'method'),('Ly5k;', 'a:Ljava/lang/String;', 'field'),('Llt5;', 'N0()Lid6;', 'method')]
contracts += [('Lc6k;', 'c(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method')]
for owner,sig,kind in contracts:assert resolve(owner,sig,kind),(owner,sig,kind)
assert 'const-string p1, "16"' in all['Lllg;'][1]
assert '.super Leai;' in all['Lhaodh/NativeDbCallback;'][1] and '.implements Lf18;' in all['Lhaodh/NativeDbCallback;'][1]
assert 'SavedReader;->shown' in all['Lhaodh/ReaderPreview;'][1]
assert 'NativeAiForeground;->loaded' in all['Lkij;'][1]
assert '.locals 75' in all['Lfvi;'][1]
print('PASS',len(contracts),'reflection ABI contracts plus capability, native SQL callback, saved reader and expanded anchor registers')

assert "invoke-static {v7, v8}, Lhaodh/NativeAiForeground;->stage" in all["Lkij;"][1]
assert "invoke-static {v8}, Lhaodh/NativeAiForeground;->commit" in all["Lkij;"][1]
print("PASS foreground stage uses native continuation; commit uses translated result")

assert resolve('Ln5k;', 'W:Lhvh;', 'field') and resolve('Ln5k;', 'g0:Lhvh;', 'field')
assert resolve('Loej;', 'c:Ljava/lang/String;', 'field')
assert not resolve('Loej;', 'c()Ljava/lang/String;', 'method'), 'removed getters must not be accepted through Object'

assert "invoke-static {v2}, Lhaodh/ReaderReady;->keepTitle" in all["Lkij;"][1]
assert "move-result v40" in all["Lkij;"][1]

assert not resolve("Ly5k;", "c()Ljava/lang/String;", "method")
