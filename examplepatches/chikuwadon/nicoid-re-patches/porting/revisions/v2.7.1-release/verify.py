"""Apply the complete accepted verification suite to the actual stable bytes."""
from reproduce import approved,HERE,DEV,VERSION,TYPE,validate,need
from pathlib import Path
import importlib.util,json,sys

def main(parent,cache,candidate):
    path=HERE/'candidate.json';lock=json.loads(path.read_text())
    validate(lock['owners'],lock['members'])
    # Resolve the exact prior verification module and source owner. The optional
    # lock path alters expected stable hashes only, not the prior test scopes.
    sys.path.insert(0,str(DEV))
    sys.modules['reproduce']=approved
    spec=importlib.util.spec_from_file_location('approved_verify2710',approved.ROOT/'porting/canonical/2.7.1-dev.10/verify.py')
    verifier=importlib.util.module_from_spec(spec);spec.loader.exec_module(verifier)
    approved.base4.VERSION=VERSION
    verifier.main(parent,cache,candidate,lock_path=path)
