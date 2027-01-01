"""Exact previous feed tests and updated deterministic target/continuation fixtures."""
import hashlib,json,subprocess,sys,tempfile,shutil
from pathlib import Path
HERE=Path(__file__).resolve().parent;REPO=Path(__file__).resolve().parents[4]
old=HERE.parents[1]/'v2.7.1-dev.7/tests'
manifest=json.loads((HERE/'test-manifest.json').read_text())
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
need={'FeedFixture.java','verify_feed.py','verify_feed_host.py','verify_shorts_followup.py'}
assert set(manifest)==need
with tempfile.TemporaryDirectory(dir=Path(sys.argv[2]).parent) as t:
    area=Path(t)
    for name,row in manifest.items():
        src=old/name;dst=area/name;assert sha(src)==row['before']
        if row.get('unchanged'):shutil.copyfile(src,dst)
        else:
            assert row['patch']==name+'.patch'
            subprocess.run(['patch','--batch','--forward','--silent','--fuzz=0','-o',str(dst),str(src),str(HERE/row['patch'])],check=True)
        assert sha(dst)==row['after']
    # Reuse the unchanged prior harness with its source-relative repository
    # location resolved by this wrapper, rather than copy the whole harness.
    host=area/'verify_feed_host.py';s=host.read_text()
    anchor='repo=Path(__file__).resolve().parents[4]'
    assert s.count(anchor)==1
    host.write_text(s.replace(anchor,'repo=Path('+repr(str(REPO))+')'))
    for name in ('verify_feed.py','verify_feed_host.py','verify_shorts_followup.py'):
        subprocess.run([sys.executable,'-B',str(area/name),*sys.argv[1:]],check=True)
