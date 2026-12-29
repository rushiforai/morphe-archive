"""Stable candidate uses the same actual current regressions and owner checks."""
from pathlib import Path
import importlib.util
import sys
ROOT=Path(__file__).resolve().parents[3]
release=ROOT/'porting/revisions/v2.6.7-release'
sys.path.insert(0,str(release))
spec=importlib.util.spec_from_file_location('stable267',release/'reproduce.py')
stable=importlib.util.module_from_spec(spec);spec.loader.exec_module(stable)
# The accepted verifier imports its own reproduction module by name.
sys.path.insert(0,str(ROOT/'porting/revisions/v2.6.7-dev.3'))
spec=importlib.util.spec_from_file_location('verify_current267',ROOT/'porting/canonical/2.6.7-dev.3/verify.py')
verify=importlib.util.module_from_spec(spec);spec.loader.exec_module(verify)
def main(base,cache,candidate):
    c=stable.lock()
    verify.main(base,cache,candidate,expected_version=stable.VERSION,contract=c,reviewed=stable.reviewed(),tls_dir=ROOT/'porting/revisions/v2.6.7-dev.4/tls')
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
