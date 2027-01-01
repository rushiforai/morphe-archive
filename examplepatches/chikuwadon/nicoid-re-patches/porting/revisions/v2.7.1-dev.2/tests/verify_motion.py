from pathlib import Path
import json,sys,tempfile,subprocess
ROOT=Path(__file__).resolve().parents[4]
HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(ROOT/'porting/tests'))
from current_runtime_regression import test_inputs,CACHE_MANIFEST
parent,candidate,cache,*_=map(Path,sys.argv[1:])
projector=test_inputs(cache,json.loads(CACHE_MANIFEST.read_text()))
with tempfile.TemporaryDirectory(dir=candidate.parent) as t:
    area=Path(t);a=area/'baseline';b=area/'candidate'
    for f,path in ((parent,a),(candidate,b)):
        subprocess.run([sys.executable,'-B',str(HERE/'motion/project.py'),str(projector),str(f),str(path)],check=True)
    subprocess.run([sys.executable,'-B',str(HERE/'motion/check.py'),str(ROOT),str(a),str(b),str(cache/'deps/ecj.jar'),str(cache/'deps/api28.jar'),str(area/'frames')],check=True)
