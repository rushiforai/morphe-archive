"""Generate feed metadata for the same patch declaration and approved notes."""
from argparse import ArgumentParser
from hashlib import sha256
from datetime import datetime, timezone
from pathlib import Path
import json
p=ArgumentParser(description=__doc__)
p.add_argument('--output',required=True,type=Path)
a=p.parse_args()
a.output.mkdir()
v='2.6.0'
base='2.5.6'
list_path=Path('patches-list.json')
bundle_path=Path('patches-bundle.json')
lm=json.loads(list_path.read_text())
bm=json.loads(bundle_path.read_text())
assert lm['version']==bm['version']==base
assert len(lm['patches'])==1 and lm['patches'][0]['name']=='nicoid Re'
assert any(x['packageName']=='com.sauzask.nicoid' and x['apkFileType']=='APK'
    and any(t['version']=='6.49' for t in x['targets']) for x in lm['patches'][0]['compatiblePackages'])
note_bytes=Path('.github/release-notes/v2.6.0.md').read_bytes()
assert sha256(note_bytes).hexdigest()=='bc88eaa09138d77a24ef1deb8f750a14beecdf82bb4e1bfe86e5d93cdf1dfebc', 'Release notes differ from the approved text'
notes=note_bytes.decode('utf-8').strip()
assert Path('CHANGELOG.md').read_text(encoding='utf-8').startswith(note_bytes.decode('utf-8')+'\n')
assert notes.startswith(f'## v{v} (2026-12-22)\n') and notes.count('* nicoid:')==59
import re
headings=re.findall(r'^## v?(\d+\.\d+\.\d+) \(\d{4}-\d{2}-\d{2}\)$',Path('CHANGELOG.md').read_text(encoding='utf-8'),re.M)
assert headings[:8]==['2.6.0','2.5.6','2.5.5','2.5.4','2.5.3','2.5.2','2.5.1','2.5.0'], headings[:8]
url='https://github.com/chikuwadon/nicoid-re-patches/releases/download/'
assert bm['download_url']==f'{url}v{base}/patches-{base}.mpp'
lm['version']=bm['version']=v
bm['description']=notes
bm['download_url']=f'{url}v{v}/patches-{v}.mpp'
bm['created_at']=datetime.now(timezone.utc).strftime('%Y-%m-%dT%H:%M:%S')
for f,data in ((list_path,lm),(bundle_path,bm)):
    (a.output/f).write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
