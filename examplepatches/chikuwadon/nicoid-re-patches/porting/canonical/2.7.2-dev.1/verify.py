"""Verify the approved candidate and replay all accepted actual-MPP regressions."""
import importlib.util,json,sys,tempfile
from pathlib import Path
from zipfile import ZipFile
ROOT=Path(__file__).resolve().parents[3]
REV=ROOT/'porting/revisions'
OWNER=REV/'v2.7.2-dev.1'
DEV=REV/'v2.7.1-dev.10'
sys.path.insert(0,str(ROOT/'porting/patcher-compat/ci'))
from current_build import fetch,digest,need
sys.path.insert(0,str(ROOT/'porting/tests'))
from current_runtime_regression import test_inputs,CACHE_MANIFEST

def load(name,path):
    spec=importlib.util.spec_from_file_location(name,path)
    obj=importlib.util.module_from_spec(spec);spec.loader.exec_module(obj);return obj

def main(parent,cache,candidate,*,verification_lock=None,version="2.7.2-dev.1"):
    lock=json.loads((verification_lock or OWNER/'verification-lock.json').read_text())
    need(digest(candidate)==lock['sha256'],'unapproved private candidate')
    with ZipFile(parent) as a,ZipFile(candidate) as b:
        need(a.namelist()==b.namelist() and b.testzip() is None,'archive inventory')
        need({n for n in a.namelist() if a.read(n)!=b.read(n)}=={'META-INF/MANIFEST.MF','nicoid/helpers.mpe'},'unreviewed change')
    stable=json.loads((REV/'v2.7.1-release/candidate.json').read_text())
    need(digest(parent)==stable['mpp'],'wrong public parent')
    # The previous full regression lock is immutable. Extend its accepted
    # owner hashes only for the two reviewed owners, in a temporary lock.
    for owner,row in lock['owners'].items():
        old=stable['owners']['helper'].get(owner)
        need(old is None or old['after']==row['before'],'prior owner mismatch')
        stable['owners']['helper'][owner]={'before':old['before'] if old else row['before'],'after':row['after']}
    stable['mpp']=lock['sha256']
    previous=load('approved2710',DEV/'reproduce.py')
    previous.base4.VERSION=version
    sys.modules['reproduce']=previous
    verifier=load('previous_verify',ROOT/'porting/canonical/2.7.1-dev.10/verify.py')
    grandparent=fetch(cache,lock['regression_parent'])
    with tempfile.TemporaryDirectory(dir=candidate.parent) as t:
        path=Path(t)/'regression-lock.json'
        path.write_text(json.dumps(stable))
        verifier.main(grandparent,cache,candidate,lock_path=path)
    projector=test_inputs(cache,json.loads(CACHE_MANIFEST.read_text()))
    previous.run(sys.executable,'-B',OWNER/'tests/run.py',candidate,projector,cache)
    previous.run(sys.executable,'-B',ROOT/'porting/source-ownership/test_owner.py')
    print('PASS device-approved backup import and inherited full regression scopes')
if __name__=='__main__':main(*map(Path,sys.argv[1:]))
