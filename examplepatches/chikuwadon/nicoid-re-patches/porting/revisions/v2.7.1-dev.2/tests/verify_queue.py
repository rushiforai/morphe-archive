from pathlib import Path
import json,sys,subprocess
ROOT=Path(__file__).resolve().parents[4]
HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(ROOT/'porting/tests'))
from current_runtime_regression import test_inputs,CACHE_MANIFEST
parent,candidate,cache,*_=map(Path,sys.argv[1:])
projector=test_inputs(cache,json.loads(CACHE_MANIFEST.read_text()))
subprocess.run([sys.executable,'-B',str(HERE/'queue_probe.py'),str(parent),str(candidate),str(projector),str(cache/'deps/ecj.jar'),str(ROOT)],check=True)
