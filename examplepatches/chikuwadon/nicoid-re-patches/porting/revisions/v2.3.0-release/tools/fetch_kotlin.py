from concurrent.futures import ThreadPoolExecutor
from hashlib import sha256
import json
from pathlib import Path
import sys
from urllib.request import urlopen
out=Path(sys.argv[1])
out.mkdir(parents=True,exist_ok=True)
def fetch(row):
    dest=out/row['url'].rsplit('/',1)[-1]
    if not dest.is_file():
        with urlopen(row['url'],timeout=45) as stream:
            raw=stream.read()
        if sha256(raw).hexdigest()!=row['sha256']: raise ValueError(dest)
        dest.write_bytes(raw)
    if sha256(dest.read_bytes()).hexdigest()!=row['sha256']: raise ValueError(dest)
with ThreadPoolExecutor(max_workers=4) as pool:
    list(pool.map(fetch,json.loads(Path(__file__).with_name('kotlin-lock.json').read_text())))
