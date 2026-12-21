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

contracts=[('Lysc;', 'l2:Luph;', 'field'), ('Lybj;', 't1:I', 'field'), ('Lybj;', 'n0:Ljava/lang/String;', 'field'), ('Lybj;', 'K0:Ljava/util/Map;', 'field'), ('Lybj;', 'N0:Z', 'field'), ('Lybj;', 'G0:Luph;', 'field'), ('Lybj;', 'p1:Z', 'field'), ('Lybj;', 'i1:Lmjb;', 'field'), ('Lybj;', 'j1:Lmjb;', 'field'), ('Lybj;', 'Q0()Lq0j;', 'method'), ('Lybj;', 'N0()Lbha;', 'method'), ('Lybj;', 'B1()V', 'method'), ('Lybj;', 'W1()V', 'method'), ('Lybj;', 'w0(Lud0;)Lud0;', 'method'), ('Lybj;', 'd1(Lud0;Ldzj;Z)Lud0;', 'method'), ('Ltyj;', 'v(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method'), ('Ltyj;', 'B(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method'), ('Lyrc;', 'a(Lyrc;ZZZLjava/lang/String;Ljava/lang/String;ZLjava/lang/String;I)Lyrc;', 'method'), ('Lhaodh/CommentText;', 'U(Lud0;)Lihd;', 'method'), ('Lc15;', 'j0(Lbha;)Z', 'method'), ('Lbae;', 'q(Ljava/lang/Object;)V', 'method'), ('Lfs4;', '<init>(IJJLjava/lang/String;Ljava/lang/String;Ljava/util/Map;)V', 'method'), ('Lrz4;', '<init>(Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;IJJ)V', 'method'), ('Lcoi;', '<init>(ZZLjava/lang/String;Lud0;Ljava/util/ArrayList;Ljava/util/List;Ljava/util/List;I)V', 'method')]
contracts += [('La8j;', '<init>(Lud0;Lud0;Ljava/util/List;Ljava/util/List;)V', 'method')]
contracts += [('Ltyj;',n+':Luph;','field') for n in ['W','S','T','Y','Z','g0']] + [('Lf8j;', 'c:Ljava/lang/String;', 'field')]
for owner,sig,kind in contracts:assert resolve(owner,sig,kind),(owner,sig,kind)
assert 'const-string p1, "14"' in all['Lsfg;'][1]
assert '.super Lt4i;' in all['Lhaodh/NativeDbCallback;'][1] and '.implements Lcz7;' in all['Lhaodh/NativeDbCallback;'][1]
assert 'SavedReader;->shown' in all['Lhaodh/ReaderPreview;'][1]
assert 'NativeAiForeground;->loaded' in all['Lybj;'][1]
assert '.locals 75' in all['Lfpi;'][1]
print('PASS',len(contracts),'reflection ABI contracts plus capability, native SQL callback, saved reader and expanded anchor registers')

assert "invoke-static {v5, v6}, Lhaodh/NativeAiForeground;->stage" in all["Lybj;"][1]
assert "invoke-static {v6}, Lhaodh/NativeAiForeground;->commit" in all["Lybj;"][1]
print("PASS foreground stage uses native continuation; commit uses translated result")

assert resolve('Ltyj;', 'W:Luph;', 'field') and resolve('Ltyj;', 'g0:Luph;', 'field')
assert resolve('Lf8j;', 'c:Ljava/lang/String;', 'field')
assert not resolve('Lf8j;', 'c()Ljava/lang/String;', 'method'), 'removed getters must not be accepted through Object'

assert "invoke-static {v2}, Lhaodh/ReaderReady;->keepTitle" in all["Lybj;"][1]
assert "move-result v37" in all["Lybj;"][1]
