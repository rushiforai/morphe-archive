from hashlib import file_digest,sha256
from pathlib import Path
from zipfile import ZipFile
from sys import argv
from concurrent.futures import ThreadPoolExecutor
from urllib.request import urlopen,Request
import json,re
prior,apk,out,results=map(Path,argv[1:5])
doc=json.loads(prior.read_text())
metadata=doc['metadata']
metadata['component']['version']='2.2.1-dev.27'
with apk.open('rb') as stream: apk_hash=file_digest(stream,'sha256').hexdigest()
metadata['properties'] += [{'name':'nicoid:audited_apk_sha256','value':apk_hash},
    {'name':'nicoid:inventory_origin','value':'dev.24 inventory carried forward, GMS properties reconciled against dev.27; recent source changes add no dependencies'}]
with ZipFile(apk) as z:
    marker={}
    for n in z.namelist():
        if re.fullmatch(r'play-services-[\w-]+[.]properties',n):
            for ln in z.read(n).decode().splitlines():
                if ln.startswith('version='):
                    marker[n.removesuffix('.properties')]=ln.split('=',1)[1]
components=doc['components']
for c in components:
    scope=next((p['value'] for p in c.get('properties',[]) if p['name']=='nicoid:audit_scope'),'')
    if c.get('name') in marker and c.get('group')=='com.google.android.gms' and scope=='Android':
        assert c['version']==marker[c['name']]
metadata['properties'].append({'name':'nicoid:installed_gms_markers','value':json.dumps(marker,sort_keys=True)})
doc['version']=27
out.write_text(json.dumps(doc,indent=2)+'\n')
targets=sorted({(c['group'],c['name'],c['version']) for c in components if 'group' in c and c.get('purl','').startswith('pkg:maven/')})
def scan(block):
    data={'queries':[{'package':{'name':f'{g}:{a}','ecosystem':'Maven'},'version':v} for g,a,v in block]}
    with urlopen(Request('https://api.osv.dev/v1/querybatch',json.dumps(data).encode(),{'Content-Type':'application/json'}),timeout=25) as response:
        rows=json.load(response)['results']
    assert len(rows)==len(block)
    return [{'coordinate':':'.join(k),'advisories':[x['id'] for x in r.get('vulns',[])]} for k,r in zip(block,rows)]
with ThreadPoolExecutor(max_workers=4) as pool:
    rows=[item for batch in pool.map(scan,[targets[i:i+30] for i in range(0,len(targets),30)]) for item in batch]
results.write_text(json.dumps(rows,indent=2)+'\n')
print('OSV exact Maven coordinates:',len(rows))
