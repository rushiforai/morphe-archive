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

contracts=[('Lbnd;', 'q2:Lw0j;', 'field'), ('Lwqk;', 'y1:I', 'field'), ('Lwqk;', 'o0:Ljava/lang/String;', 'field'), ('Lwqk;', 'L0:Ljava/util/Map;', 'field'), ('Lwqk;', 'O0:Z', 'field'), ('Lwqk;', 'H0:Lw0j;', 'field'), ('Lwqk;', 'u1:Z', 'field'), ('Lwqk;', 'k1:Lbac;', 'field'), ('Lwqk;', 'l1:Lbac;', 'field'), ('Lwqk;', 'S0()Luek;', 'method'), ('Lwqk;', 'P0()Lf5b;', 'method'), ('Lwqk;', 'F1()V', 'method'), ('Lwqk;', 'e2()V', 'method'), ('Lwqk;', 'y0(Lgf0;)Lgf0;', 'method'), ('Lwqk;', 'g1(Lgf0;Lcfl;Z)Lgf0;', 'method'), ('Lrel;', 'u(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method'), ('Lrel;', 'C(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method'), ('Lbmd;', 'a(Lbmd;ZZZLjava/lang/String;Ljava/lang/String;ZLjava/lang/String;I)Lbmd;', 'method'), ('Lhaodh/CommentText;', 'U(Lgf0;)Ldne;', 'method'), ('Ltx3;', 'k0(Lf5b;)Z', 'method'), ('Laoh;', 'b0(Ljava/lang/Object;)V', 'method'), ('Lk05;', '<init>(IJJLjava/lang/String;Ljava/lang/String;Ljava/util/Map;)V', 'method'), ('Lx75;', '<init>(Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;IJJ)V', 'method'), ('Ld1k;', '<init>(ZZLjava/lang/String;Lgf0;Ljava/util/ArrayList;Ljava/util/List;Ljava/util/List;I)V', 'method')]
contracts += [('Lqmk;', '<init>(Lgf0;Lgf0;Ljava/util/List;Ljava/util/List;)V', 'method')]
contracts += [('Lrel;',n+':Lw0j;','field') for n in ['X','T','U','Z','a0','h0']] + [('Lvmk;', 'c:Ljava/lang/String;', 'field')]
contracts += [('Lcfl;', '<init>(Ljava/lang/String;Ljava/util/ArrayList;)V', 'method'),('Lcfl;', 'a:Ljava/lang/String;', 'field'),('Lg26;', 'N0()Lkn6;', 'method')]
contracts += [('Lgfl;', 'c(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method')]
for owner,sig,kind in contracts:assert resolve(owner,sig,kind),(owner,sig,kind)
assert 'const-string p1, "18"' in all['Lumh;'][1]
assert '.super Ligj;' in all['Lhaodh/NativeDbCallback;'][1] and '.implements Lcg8;' in all['Lhaodh/NativeDbCallback;'][1]
assert 'SavedReader;->shown' in all['Lhaodh/ReaderPreview;'][1]
assert 'NativeAiForeground;->loaded' in all['Lwqk;'][1]
assert '.locals 75' in all['Lj2k;'][1]
print('PASS',len(contracts),'reflection ABI contracts plus capability, native SQL callback, saved reader and expanded anchor registers')

assert "invoke-static {v2, v6}, Lhaodh/NativeAiForeground;->stage" in all["Lwqk;"][1]
assert "invoke-static {v6}, Lhaodh/NativeAiForeground;->commit" in all["Lwqk;"][1]
print("PASS foreground stage uses native continuation; commit uses translated result")

assert resolve('Lrel;', 'X:Lw0j;', 'field') and resolve('Lrel;', 'h0:Lw0j;', 'field')
assert resolve('Lvmk;', 'c:Ljava/lang/String;', 'field')
assert not resolve('Lvmk;', 'c()Ljava/lang/String;', 'method'), 'removed getters must not be accepted through Object'

assert "invoke-static {v1}, Lhaodh/ReaderReady;->keepTitle" in all["Lwqk;"][1]
assert "move-result v37" in all["Lwqk;"][1]

assert resolve("Lcfl;", "c()Ljava/lang/String;", "method")
