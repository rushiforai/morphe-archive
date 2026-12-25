"""Distinguish actual R8 emitted class ownership, possible inlined source
evidence, and verified but possibly unretained compiler inputs."""
import sys,pathlib as P,json,zipfile as Z,csv,re,collections as C
mpp,program,o=map(P.Path,sys.argv[1:]);plan=json.loads((o/'material-plan.json').read_bytes());lock=json.loads((program/'inputs.lock.json').read_bytes());owners=json.loads((program/'owners.json').read_bytes());maps={}
for fam in plan['familyReports']:
 f=program.parent/fam/'mapping.txt';txt=f.read_text();classes={};active=False;values=C.Counter()
 for l in txt.splitlines():
  m=re.match(r'^([\w.$]+) -> ([\w.$]+):$',l)
  if m:
   active=not m[2].startswith('R8$$REMOVED')
   if active:
    key=m[1].replace('.','/')+'.class';owner=owners.get(key)
    if owner:values[owner]+=1
  elif active and l.startswith('    '):
   # Inlined method source is qualified in the R8 mapping. These are
   # evidence counts, not independent standalone class definitions.
   m=re.search(r'([\w.$]+)\.[\w$<>]+\(',l)
   if m:
    k=m[1].replace('.','/')+'.class';owner=owners.get(k)
    if owner:values[owner]+=1
 maps[fam]=values
old={}
m=Z.ZipFile(mpp)
for l in m.read('META-INF/nicoid-material-switch/OFFICIAL-INPUTS.lock').decode().splitlines():
 if not l or l.startswith('#'):continue
 h,url=l.split();fr=url.split('/maven2/')[-1].split('/');g='.'.join(fr[:-3]);a,v=fr[-3:-1];old[g,a]=(v,h)
def logical(c):
 g,n=c['group'],c['module']
 if (g,n)in old:return g,n
 for tail in ('-android','-jvm'):
  if n.endswith(tail)and (g,n.removesuffix(tail)) in old:return g,n.removesuffix(tail)
 return g,n
with (o/'material-input-status.csv').open('w',encoding='utf-8-sig',newline='')as f:
 wr=csv.writer(f);wr.writerow(['group','coordinate','previous_input_version','selected_runtime_module','selected_version','emitted_family_classes','R8 mapping evidence counts','status_and_scope','sha256'])
 for c in lock:
  key=logical(c);prev=old.get(key,('new transitive',''))[0];owner=':'.join((c['group'],c['module'],c['version']))
  fams={k:r['ownerCounts'].get(owner,0)for k,r in plan['familyReports'].items() if r['ownerCounts'].get(owner,0)}
  ev={k:v[owner]for k,v in maps.items()if v.get(owner,0)}
  msg=('retained source provenance in named regenerated families only' if fams or ev else 'verified compiler input; no standalone emitted owner/mapping evidence')+'; old slider/toggle owner remains pinned'
  wr.writerow([*key,prev,c['module'],c['version'],';'.join(k+':'+str(v)for k,v in fams.items()),';'.join(k+':'+str(v)for k,v in ev.items()),msg,c['sha256']])
print('provenance',len(lock),'locked official source inputs and per-family emitted/mapping evidence')
