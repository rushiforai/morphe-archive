"""Run actual reference-class, wide-flow, host and DEX checks on the stable bytes."""
from pathlib import Path
import json
import subprocess
import sys
import tempfile
ROOT=Path(__file__).resolve().parents[3]
REV=ROOT/'porting/revisions'
owner=(Path(__file__).resolve().parent/'source-owner.txt').read_text().strip()
sys.path.insert(0,str(REV/('v'+owner)))
import verify_aggregate as audit

def main(base,cache,out):
    subprocess.run([sys.executable,'-B',Path(__file__).with_name('test_staged_entries.py')],check=True)
    c=json.loads((ROOT/'porting/current-build.json').read_text())
    # Reuse the dev verifier's independently reconstructed CacheHls reference,
    # changing ONLY the expected displayed release literal and expected output pin.
    with tempfile.TemporaryDirectory() as tmp:
        work=Path(tmp)
        (work/'candidate.json').write_text(json.dumps({'mpp':c['sha256']}))
        audit.HERE=work
        audit.VERSION=c['version']
        audit.verify(base,out,cache,work)
    subprocess.run([sys.executable,'-B',REV/('v'+c['version']+'-release')/'test_manager_dex.py',out],check=True)

if __name__=='__main__': main(*map(Path,sys.argv[1:]))
