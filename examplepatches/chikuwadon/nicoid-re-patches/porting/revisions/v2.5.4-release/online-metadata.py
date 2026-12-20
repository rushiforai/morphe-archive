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
v='2.5.4'
base='2.5.3'
list_path=Path('patches-list.json')
bundle_path=Path('patches-bundle.json')
lm=json.loads(list_path.read_text())
bm=json.loads(bundle_path.read_text())
assert lm['version']==bm['version']==base
assert len(lm['patches'])==1 and lm['patches'][0]['name']=='nicoid Re'
assert any(x['packageName']=='com.sauzask.nicoid' and x['apkFileType']=='APK'
    and any(t['version']=='6.49' for t in x['targets']) for x in lm['patches'][0]['compatiblePackages'])
note_bytes=Path('.github/release-notes/v2.5.4.md').read_bytes()
assert sha256(note_bytes).hexdigest()=='bd8cc68790d0cb614cb5123de605040cf7ae2750b0382db2760f6ab2841b7320', 'Release notes differ from the approved text'
notes=note_bytes.decode('utf-8').strip()
assert Path('CHANGELOG.md').read_text(encoding='utf-8').startswith(note_bytes.decode('utf-8')+'\n')
assert notes.startswith('## v'+v+'\n') and notes.count('* nicoid:')==14
url='https://github.com/chikuwadon/nicoid-re-patches/releases/download/'
assert bm['download_url']==f'{url}v{base}/patches-{base}.mpp'
lm['version']=bm['version']=v
bm['description']=notes
bm['download_url']=f'{url}v{v}/patches-{v}.mpp'
bm['created_at']=datetime.now(timezone.utc).strftime('%Y-%m-%dT%H:%M:%S')
for f,data in ((list_path,lm),(bundle_path,bm)):
    (a.output/f).write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
