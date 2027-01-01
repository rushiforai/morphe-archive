"""Generate, never publish, Morphe feed metadata after validating approved notes."""
import argparse,hashlib,json,re
from datetime import datetime,timezone
from pathlib import Path
from zoneinfo import ZoneInfo
p=argparse.ArgumentParser(description=__doc__)
p.add_argument('--output',required=True,type=Path);p.add_argument('--dry',action='store_true');a=p.parse_args()
release=Path('porting/revisions/v2.7.1-release');notes_path=Path('.github/release-notes/v2.7.1.md')
def require(ok,reason):
    if not ok:raise ValueError(reason)
contract=json.loads((release/'notes-contract.json').read_text())
require(contract.keys()=={'date','sha256','lines','publication_authorized'},'invalid release notes contract')
require(contract['publication_authorized'] is True or a.dry,'unapproved notes')
require(re.fullmatch(r'[0-9]{4}-[0-9]{2}-[0-9]{2}',contract['date']),'invalid required date')
require(a.dry or datetime.now(ZoneInfo('Asia/Tokyo')).date().isoformat()==contract['date'],'approval date changed')
notes=notes_path.read_bytes()
require(hashlib.sha256(notes).hexdigest()==contract['sha256'],'notes hash mismatch')
text=notes.decode('utf-8')
require(text.startswith('## v2.7.1 ('+contract['date']+')\n') and text.count('- **nicoid:**')==contract['lines'],'notes version/date/items mismatch')
require(Path('CHANGELOG.md').read_bytes().startswith(notes+b'\n'),'CHANGELOG differs from approved notes')
base='2.7.0';v='2.7.1';url='https://github.com/chikuwadon/nicoid-re-patches/releases/download/'
lm,bm=[json.loads(Path(f).read_text()) for f in ('patches-list.json','patches-bundle.json')]
require(lm['version']==bm['version']==base and bm['download_url']==url+f'v{base}/patches-{base}.mpp','wrong prior feed')
require(len(lm['patches'])==1 and lm['patches'][0]['name']=='nicoid Re','patch count/name mismatch')
require(any(x['packageName']=='com.sauzask.nicoid' and x['apkFileType']=='APK' and
            any(t['version']=='6.49' for t in x['targets']) for x in lm['patches'][0]['compatiblePackages']),'wrong APK target')
lm['version']=bm['version']=v;bm['description']=text.strip();bm['download_url']=url+f'v{v}/patches-{v}.mpp'
bm['created_at']=datetime.now(timezone.utc).strftime('%Y-%m-%dT%H:%M:%S')
a.output.mkdir()
for f,obj in (('patches-list.json',lm),('patches-bundle.json',bm)):
    (a.output/f).write_text(json.dumps(obj,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
