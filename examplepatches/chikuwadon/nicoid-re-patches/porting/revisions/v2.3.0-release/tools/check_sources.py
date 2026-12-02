from pathlib import Path
import hashlib,json
r=Path(__file__).resolve().parents[1];repo=r.parents[2]
for p in (r/'patch-implementation').rglob('*'):
    if p.is_file():
        q=repo/'patches/src/main'/p.relative_to(r/'patch-implementation')
        if not q.is_file() or p.read_bytes()!=q.read_bytes():raise SystemExit('Host source differs: '+str(q))
print('PASS identical normal/independent host sources')
