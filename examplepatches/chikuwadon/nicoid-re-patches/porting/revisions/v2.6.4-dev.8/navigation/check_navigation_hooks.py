"""Compare baksmali trees of pinned parent and assembled candidate; paths are roots with e/e/a/."""
from pathlib import Path
import argparse,re
p=argparse.ArgumentParser(description=__doc__)
for n in ('baseline','candidate'):p.add_argument(n,type=Path)
a=p.parse_args()
D='Le/e/a/NavigationEntrance264;->'
page='LocalPlaylists$Page'
allow={'TabMotion241':{'enterBrowse243':1,'enterSettings242':1},'TabRecovery244':{'undo':1},
 'SelectionD4':{'catalogMount':2,'detailMount':2},'BulkSelection':{'install':2},
 page:{f'lambda${i}$e-e-a-LocalPlaylists$Page':1 for i in [14,16,17,38]},'LocalPlaylists':{'back':2}}
def parsed(path):
 raw=path.read_text()
 return {m.group(1):m.group(2) for m in re.finditer(r'^\.method ([^\n]+)\n(.*?)^\.end method',raw,re.M|re.S)}
def flat(m):
 x=[]
 for line in m.splitlines():
  t=line.strip()
  if not t or t.startswith(('.line ','.local ','.end local ','.restart local ','#')):continue
  t=t.replace('const-string/jumbo','const-string')
  x.append(t)
 # baksmali chooses the spelling of labels from code offsets; canonicalize by encounter order.
 names={}
 return re.sub(r':(cond|goto|try_start|try_end|catch|catchall|array|pswitch|sswitch|pswitch_data|sswitch_data)_[0-9a-f]+\b',lambda m: names.setdefault(m.group(),':l'+str(len(names))), '\n'.join(x))
same=0;sites=0;changed=0
for cls,methods in allow.items():
 path=Path('e/e/a')/(cls+'.smali');old=parsed(a.baseline/path);new=parsed(a.candidate/path)
 assert old.keys()==new.keys(),cls
 for sig,m in new.items():
  name=sig[:sig.index('(')].split()[-1]; count=m.count(D)
  assert count==methods.get(name,0),(cls,name,count)
  if not count:
   assert flat(old[sig])==flat(m),(cls,name)
   same+=1
  else:
   changed+=1;sites+=count
   if name.startswith('lambda$') or (cls=='LocalPlaylists' and name=='back'):
    assert ('->render()V' in m or '->returnCatalog(' in m) and m.find(D)>min(x for x in [m.find('->render()V'),m.find('->returnCatalog(')] if x>=0)
   if name=='undo':assert m.index('->setOnClickListener')<m.index(D)<m.index('->postDelayed')
   if name.startswith('enter'):assert m.index('->settingsDuration242')<m.index(D)
print(f'{sites} production call sites in {changed} methods; {same} other replacement-class methods normalized identical')
