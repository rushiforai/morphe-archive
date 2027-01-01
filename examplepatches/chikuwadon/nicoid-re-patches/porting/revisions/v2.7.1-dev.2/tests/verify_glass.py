from pathlib import Path
import json,sys
ROOT=Path(__file__).resolve().parents[4]
sys.path.insert(0,str(ROOT/'porting/tests'))
from current_runtime_regression import test_inputs,CACHE_MANIFEST
from glass_probe import run_glass
parent,candidate,cache,*_=map(Path,sys.argv[1:])
projector=test_inputs(cache,json.loads(CACHE_MANIFEST.read_text()))
run_glass(parent,candidate,projector,cache/'deps/ecj.jar')
