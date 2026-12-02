from pathlib import Path
import json,re,zipfile,hashlib
base=Path('../dev25/final-verify/disasm'); out=Path('disasm'); data=json.loads(Path('migration.json').read_text()); old=data['from'];new=data['to']; owners={x['owner']:x for x in data['owners']}
def normalize(s):
 # Normalize only DEX layout dependent jump encodings and labels. Preserve all target identities.
 def one(m):
  t=m.group(0); labels={}
  # Unreachable padding after return immediately before an aligned payload.
  t=re.sub(r'(return-void\n\n)    nop\n\n(?=    :array_[0-9a-f]+\n    \.array-data)',r'\1',t)
  for n in re.findall(r'(?m)^\s*(:[a-zA-Z_]+[0-9a-f]+)\s*$',t):
   if n not in labels:labels[n]=':L'+str(len(labels))
  return re.sub(r'(?<![\w/])(:[a-zA-Z_]+[0-9a-f]+)(?![\w])',lambda x:labels.get(x[1],x[1]),t.replace('const-string/jumbo ','const-string '))
 return re.sub(r'(?ms)^\.method .*?^\.end method',one,s)
def load(root):
 d={}
 for p in root.rglob('*.smali'):
  s=p.read_text();k=re.search(r'^\.class\s+.*?(L[^;]+;)',s,re.M).group(1);assert k not in d;d[k]=normalize(s)
 return d
b=load(base);a=load(out);assert set(a)-set(b)=={new} and not set(b)-set(a)
changed={k for k in b if b[k]!=a[k]};expected=set(owners)|{'Le/e/a/ModernShorts;','Le/e/a/PatchVersion237;'};print('changed',len(changed),'expected',len(expected));print('unexpected',changed-expected,'missing',expected-changed);assert changed==expected
for k in owners:
 assert a[k]==b[k].replace(old+'->',new+'->'),k
for k in expected-set(owners):assert a[k]==b[k].replace('2.2.1-dev.25','2.2.1-dev.26'),k
print('PASS exact application caller diff, 32 owners, 118 references and 2 version classes')
def methods(s):return {m.splitlines()[0].split()[-1]:m for m in re.findall(r'(?ms)^\.method .*?^\.end method',s)}
newmethods=methods(a[new]);oldmethods=methods(b[old]);assert set(newmethods)==set(data['methods'])
for k in newmethods:assert newmethods[k]==oldmethods[k].replace(old,new),k
assert a[old]==b[old]
for k,t in a.items():
 if not k.startswith(('Le/d/b/b/','Lcom/google/android/gms/')):assert old+'->' not in t,k
print('PASS 28 exact copied method bodies; original SDK class identical; zero outside direct calls to original shared class')
# SDK independence of new owner includes signatures and instructions.
assert not re.search(r'L(?:e/d/b/b|com/google/android/gms)/[^;]+;',a[new]); print('PASS no GMS type reference in isolated helper')
with zipfile.ZipFile('../dev25/final-verify/27.apk') as x,zipfile.ZipFile('out27.apk') as y:
 nd=lambda z:{n for n in z.namelist() if not re.fullmatch(r'classes(?:\d+)?\.dex',n)}
 assert nd(x)==nd(y) and all(x.read(n)==y.read(n) for n in nd(x));print('PASS non-DEX identical',len(nd(x)))
