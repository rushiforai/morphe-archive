"""Verify selected actual final owners and both inherited/current TLS contracts."""
from pathlib import Path
import importlib.util
import sys
ROOT=Path(__file__).resolve().parents[3]
current=ROOT/'porting/revisions/v2.6.7-dev.4'
sys.path.insert(0,str(current))
spec=importlib.util.spec_from_file_location('successor2674',current/'reproduce.py')
successor=importlib.util.module_from_spec(spec);spec.loader.exec_module(successor)
sys.path.insert(0,str(ROOT/'porting/revisions/v2.6.7-dev.3'))
spec=importlib.util.spec_from_file_location('verify_accepted2673',ROOT/'porting/canonical/2.6.7-dev.3/verify.py')
verify=importlib.util.module_from_spec(spec);spec.loader.exec_module(verify)
def main(base,cache,candidate):
    verify.main(base,cache,candidate,expected_version=successor.VERSION,
                contract=successor.lock(),reviewed=successor.reviewed(),tls_dir=current/'tls')
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
