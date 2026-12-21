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

contracts=[('Lrwc;', 'l2:Lquh;', 'field'), ('Lvgj;', 't1:I', 'field'), ('Lvgj;', 'n0:Ljava/lang/String;', 'field'), ('Lvgj;', 'K0:Ljava/util/Map;', 'field'), ('Lvgj;', 'N0:Z', 'field'), ('Lvgj;', 'G0:Lquh;', 'field'), ('Lvgj;', 'p1:Z', 'field'), ('Lvgj;', 'i1:Lcmb;', 'field'), ('Lvgj;', 'j1:Lcmb;', 'field'), ('Lvgj;', 'Q0()Lh5j;', 'method'), ('Lvgj;', 'N0()Lxja;', 'method'), ('Lvgj;', 'B1()V', 'method'), ('Lvgj;', 'Y1()V', 'method'), ('Lvgj;', 'w0(Lzd0;)Lzd0;', 'method'), ('Lvgj;', 'd1(Lzd0;Li4k;Z)Lzd0;', 'method'), ('Lx3k;', 'v(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method'), ('Lx3k;', 'B(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method'), ('Lrvc;', 'a(Lrvc;ZZZLjava/lang/String;Ljava/lang/String;ZLjava/lang/String;I)Lrvc;', 'method'), ('Lhaodh/CommentText;', 'U(Lzd0;)Lemd;', 'method'), ('Llr3;', 'L(Lxja;)Z', 'method'), ('Lul4;', 's1(Ljava/lang/Object;)V', 'method'), ('Lgt4;', '<init>(IJJLjava/lang/String;Ljava/lang/String;Ljava/util/Map;)V', 'method'), ('Lr05;', '<init>(Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;Ljava/lang/String;Ljava/lang/String;IJJ)V', 'method'), ('Lusi;', '<init>(ZZLjava/lang/String;Lzd0;Ljava/util/ArrayList;Ljava/util/List;Ljava/util/List;I)V', 'method')]
contracts += [('Lvcj;', '<init>(Lzd0;Lzd0;Ljava/util/List;Ljava/util/List;)V', 'method')]
contracts += [('Lx3k;',n+':Lquh;','field') for n in ['W','S','T','Y','Z','g0']] + [('Ladj;', 'c:Ljava/lang/String;', 'field')]
contracts += [('Li4k;', '<init>(Ljava/lang/String;Ljava/util/ArrayList;)V', 'method'),('Li4k;', 'a:Ljava/lang/String;', 'field'),('Lxs5;', 'N0()Lfd6;', 'method')]
contracts += [('Lm4k;', 'c(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/util/Map;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;', 'method')]
for owner,sig,kind in contracts:assert resolve(owner,sig,kind),(owner,sig,kind)
assert 'const-string p1, "17"' in all['Ljkg;'][1]
assert '.super Ll9i;' in all['Lhaodh/NativeDbCallback;'][1] and '.implements Ld18;' in all['Lhaodh/NativeDbCallback;'][1]
assert 'SavedReader;->shown' in all['Lhaodh/ReaderPreview;'][1]
assert 'NativeAiForeground;->loaded' in all['Lvgj;'][1]
assert '.locals 75' in all['Lwti;'][1]
print('PASS',len(contracts),'reflection ABI contracts plus capability, native SQL callback, saved reader and expanded anchor registers')

assert "invoke-static {v5, v6}, Lhaodh/NativeAiForeground;->stage" in all["Lvgj;"][1]
assert "invoke-static {v6}, Lhaodh/NativeAiForeground;->commit" in all["Lvgj;"][1]
print("PASS foreground stage uses native continuation; commit uses translated result")

assert resolve('Lx3k;', 'W:Lquh;', 'field') and resolve('Lx3k;', 'g0:Lquh;', 'field')
assert resolve('Ladj;', 'c:Ljava/lang/String;', 'field')
assert not resolve('Ladj;', 'c()Ljava/lang/String;', 'method'), 'removed getters must not be accepted through Object'

assert "invoke-static {v2}, Lhaodh/ReaderReady;->keepTitle" in all["Lvgj;"][1]
assert "move-result v37" in all["Lvgj;"][1]

assert resolve("Li4k;", "c()Ljava/lang/String;", "method")
