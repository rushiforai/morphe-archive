"""Exact source-only ABI projection for this revision, reusing dev.12 logic (shared across current revisions)."""
import importlib.util,json
from pathlib import Path
HERE=Path(__file__).resolve().parent;SEED=HERE/'codeql-abi.json'
spec=importlib.util.spec_from_file_location('dev12_seed',HERE.parent/'v2.6.5-dev.12/codeql_seed.py')
prev=importlib.util.module_from_spec(spec);spec.loader.exec_module(prev)
derive=prev.derive;stage=prev.stage
def verify(abi,donor):
    expected=json.loads(SEED.read_text());actual=derive(abi,donor)
    if actual!=expected:raise ValueError('CodeQL signature projection does not match effective compiled donor ABI')
    print('PASS current CodeQL ABI seed',len(expected),'owners,',sum(len(x) for x in expected.values()),'signature declarations')
