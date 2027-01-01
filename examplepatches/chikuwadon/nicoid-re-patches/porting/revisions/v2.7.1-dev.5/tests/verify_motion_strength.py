"""Replay the complete accepted Java2D actual-owner test plus stronger-motion
assertions; source-pinned additive patch avoids duplicating the old suite."""
from pathlib import Path
import hashlib,json,sys,tempfile,subprocess
ROOT=Path(__file__).resolve().parents[4];HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(ROOT/'porting/tests'))
from current_runtime_regression import test_inputs,CACHE_MANIFEST
parent,candidate,cache,*_=map(Path,sys.argv[1:])
projector=test_inputs(cache,json.loads(CACHE_MANIFEST.read_text()))
old=HERE.parents[1]/'v2.7.1-dev.2/tests/motion'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
with tempfile.TemporaryDirectory(dir=candidate.parent) as t:
    area=Path(t);a=area/'baseline';b=area/'candidate';check=area/'check.py'
    assert sha(old/'check.py')=='f0ca4d16eb3b4d62a1a69a90d36cf2b2b23334256879a9bf3422cca98de42425'
    subprocess.run(['patch','--batch','--forward','--silent','--fuzz=0','-o',str(check),str(old/'check.py'),str(HERE/'motion-strength.patch')],check=True)
    assert sha(check)=='9bd29ead37825b82d649db07d57817afebbe62cb848cc2220e08c7f96b57ea4a'
    for f,path in ((parent,a),(candidate,b)):
        subprocess.run([sys.executable,'-B',str(old/'project.py'),str(projector),str(f),str(path)],check=True)
    subprocess.run([sys.executable,'-B',str(check),str(ROOT),str(a),str(b),str(cache/'deps/ecj.jar'),str(cache/'deps/api28.jar'),str(area/'frames')],check=True)
