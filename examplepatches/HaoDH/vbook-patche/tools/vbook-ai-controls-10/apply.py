"""Apply the exact hash-checked native delta to an isolated AI Controls7 decoded tree."""
from pathlib import Path
import hashlib,json,sys
root=Path(sys.argv[1]).resolve();plans=json.loads(Path(__file__).with_name('native-patches.json').read_text(encoding='utf-8'));writes=[]
for plan in plans:
    p=(root/plan['path']).resolve();assert p.is_relative_to(root)
    text=p.read_text(encoding='utf-8') if p.exists() else ''
    assert hashlib.sha256(text.encode()).hexdigest()==plan['baseSha256'],plan['path']
    lines=text.splitlines(keepends=True)
    for change in reversed(plan['edits']):
        assert lines[change['start']:change['end']]==change['old']
        lines[change['start']:change['end']]=change['new']
    writes.append((p,''.join(lines)))
for p,text in writes:p.parent.mkdir(parents=True,exist_ok=True);p.write_text(text,encoding='utf-8')
print('Applied native delta; merge compiled Java helpers plus smali/haodh, then rebuild DEX and preserve original APK resources')
