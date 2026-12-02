from pathlib import Path
import re,json,difflib,os,hashlib
base=Path('../dev25'); final=base/'final-verify/disasm'; stock=Path('stock-smali'); src=Path('src'); old='Le/d/b/b/e/n/r/b;'; new='Le/e/a/LegacyShared226;'; old_rel=old[1:-1]+'.smali'; shared=next(final.rglob(old_rel)); text=shared.read_text(); methods={m.splitlines()[0].split()[-1]:m for m in re.findall(r'(?ms)^\.method .*?^\.end method',text)}
ref=re.compile(re.escape(old)+r'->([^\s,]+)'); targets=set(); owners={}; diffs=[]
def write(p,s,prior=''):
 p.parent.mkdir(parents=True,exist_ok=True); tmp=p.with_suffix(p.suffix+'.tmp'); tmp.write_text(s);os.replace(tmp,p);diffs.extend(difflib.unified_diff(prior.splitlines(True),s.splitlines(True),'a/'+str(p),'b/'+str(p)))
for p in sorted(final.rglob('*.smali')):
 t=p.read_text(); owner=re.search(r'^\.class\s+.*?(L[^;]+;)',t,re.M)
 if not owner or owner.group(1).startswith(('Le/d/b/b/','Lcom/google/android/gms/')):continue
 owner=owner.group(1); sigs=set(ref.findall(t))
 if sigs:targets.update(sigs);owners[owner]=(p,sigs,len(ref.findall(t)))
assert len(owners)==32 and len(targets)==26
closure=set(targets)
while True:
 extended=closure|{x for sig in closure for x in ref.findall(methods[sig])}
 if extended==closure:break
 closure=extended
assert len(closure)==28,closure
for sig in closure:
 m=methods[sig];assert ' static ' in m.splitlines()[0] and ' public ' in m.splitlines()[0],sig
 assert not re.search(r'L(?:e/d/b/b|com/google/android/gms)/[^;]+;',m.replace(old,new)),sig
 assert all(x in closure for x in ref.findall(m)),sig
 assert not re.search(r'(?m)^\s*[is](?:get|put).*'+re.escape(old),m),sig
newclass='.class public final '+new+'\n.super Ljava/lang/Object;\n.source "LegacyShared226.java"\n\n'+ '\n\n'.join(methods[s].replace(old,new) for s in sorted(closure))+'\n'
write(src/'helpers'/ (new[1:-1]+'.smali'),newclass)
rows=[]
for owner,(p,sigs,count) in owners.items():
 rel=owner[1:-1]+'.smali'; dst=src/'helpers'/rel if (src/'helpers'/rel).exists() else src/'method-delta'/rel
 original=dst.read_text() if dst.exists() else (stock/rel).read_text()
 final_methods={m.splitlines()[0].split()[-1]:m for m in re.findall(r'(?ms)^\.method .*?^\.end method',p.read_text()) if ref.search(m)}
 n=[0]
 def replace(m):
  body=m.group(0); sig=body.splitlines()[0].split()[-1]
  if sig not in final_methods:return body
  assert ref.findall(body)==ref.findall(final_methods[sig]),(owner,sig)
  def line_replace(line):
   assert re.match(r'^\s*invoke-static(?:/range)?\s',line),(owner,line)
   n[0]+=1;return line.replace(old,new)
  return ''.join(line_replace(line) if ref.search(line) else line for line in body.splitlines(keepends=True))
 updated=re.sub(r'(?ms)^\.method .*?^\.end method',replace,original)
 assert n[0]==count,(owner,n,count)
 write(dst,updated,original if dst.exists() else '')
 rows.append({'owner':owner,'calls':count,'methods':sorted(sigs),'source':str(dst)})
for rel,ct in [('e/e/a/ModernShorts.smali',2),('e/e/a/PatchVersion237.smali',1)]:
 p=src/'helpers'/rel;s=p.read_text();assert s.count('2.2.1-dev.25')==ct;write(p,s.replace('2.2.1-dev.25','2.2.1-dev.26'),s)
p=Path('patch-implementation/java/app/nicoid/patches/LegacyOkHttpPrune262.java');s=p.read_text();needle='  "Le/e/a/AmbientGlyph221;",';assert s.count(needle)==1;write(p,s.replace(needle,needle+'\n  "'+new+'",'),s)
Path('source.diff').write_text(''.join(diffs));Path('migration.json').write_text(json.dumps({'from':old,'to':new,'methods':sorted(closure),'owners':rows,'call_sites':sum(r['calls'] for r in rows),'helper_count':len(list((src/'helpers').rglob('*.smali'))),'delta_count':len(list((src/'method-delta').rglob('*.smali')))},indent=2)+'\n');print('owners',len(rows),'methods',len(closure),'calls',sum(r['calls'] for r in rows));print('helper',len(list((src/'helpers').rglob('*.smali'))),'delta',len(list((src/'method-delta').rglob('*.smali'))))
