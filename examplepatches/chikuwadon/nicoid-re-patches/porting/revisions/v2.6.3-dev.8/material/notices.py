"""Keep old notices; emit new scope-specific provenance and official notices.
Input artifacts are never redistributed as binaries."""
import pathlib as P,zipfile as Z,io,sys,json,re,hashlib
mpp,program,out=map(P.Path,sys.argv[1:4]);caches=[P.Path(x)for x in sys.argv[4:]];d=out/'notices'/'META-INF/nicoid-material8';d.mkdir(parents=True,exist_ok=True)
locks=json.loads((program/'inputs.lock.json').read_bytes());plan=json.loads((out/'material-plan.json').read_bytes());m=Z.ZipFile(mpp);(d/'Apache-2.0.txt').write_bytes(m.read('META-INF/nicoid-material-switch/Apache-2.0.txt'))
(d/'OFFICIAL-INPUTS.lock.json').write_text(json.dumps(locks,indent=2)+'\n')
lines=['Nicoid Re Material control isolated R8 refresh, upstream copyright retained.','Material Components 1.14.0 and scoped Material runtime code are built from exact publisher-verified inputs, linked to pre-existing stable resource IDs, shrunk and relocated solely to avoid merging host/Cast dependencies. Existing legacy slider/toggle/helper classes not included in the replacement scope retain their older notices and provenance. New official code provenance below is separated from build-only inputs.','Runtime output classes by source-owner (R8 may inline additional input code):']
for f,r in sorted(plan['familyReports'].items()):
 lines.append(f'  {f}: '+str(r['newClasses'])+' classes')
 for k,v in r['ownerCounts'].items():lines.append('    '+k+' '+str(v))
lines.append('All verified compiler inputs (not a claim each is retained):')
for c in locks:lines.append(f"{c['group']}:{c['module']}:{c['version']} {c['sha256']} {c['artifact']}")
(d/'NOTICE.txt').write_text('\n'.join(lines)+'\n')
ix=[]
for c in locks:
 h=c['sha256'];p=next((r/(h+'.'+c['artifact'].rsplit('.',1)[1]) for r in caches if (r/(h+'.'+c['artifact'].rsplit('.',1)[1])).is_file()),None);assert p and hashlib.sha256(p.read_bytes()).hexdigest()==h
 z=Z.ZipFile(p);js=[('',z)]
 if 'classes.jar'in z.namelist():js.append(('classes.jar/',Z.ZipFile(io.BytesIO(z.read('classes.jar')))))
 for pref,q in js:
  for n in sorted(q.namelist()):
   if n.endswith('/')or not re.search(r'(?i)(?:^|[_.-])(licen[sc]es?|notices?|copying|copyright|third[_-]party[_-]licenses?)(?:$|[_.-])',P.Path(n).name):continue
   b=q.read(n);key=hashlib.sha256(b).hexdigest();f=d/'upstream-texts'/key;f.parent.mkdir(exist_ok=True);f.write_bytes(b)
   ix.append([c['group'],c['module'],c['version'],pref+n,key])
(d/'upstream-notice-index.tsv').write_text('group\tartifact\tversion\tmember\tsha256\n'+''.join('\t'.join(r)+'\n'for r in ix))
print('notice files',len(set(x[-1]for x in ix)),'upstream attributions',len(ix))
