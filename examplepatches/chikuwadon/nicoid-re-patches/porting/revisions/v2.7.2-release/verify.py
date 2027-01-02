"""Run accepted real-MPP regressions against the stable promotion."""
from pathlib import Path
import importlib.util,sys
HERE=Path(__file__).resolve().parent
P=HERE.parents[1]/'canonical/2.7.2-dev.1/verify.py'
if __name__=='__main__':
    spec=importlib.util.spec_from_file_location('approved272_verify',P)
    obj=importlib.util.module_from_spec(spec);spec.loader.exec_module(obj)
    obj.main(*map(Path,sys.argv[1:]),verification_lock=HERE/'verification-lock.json',version='2.7.2')
