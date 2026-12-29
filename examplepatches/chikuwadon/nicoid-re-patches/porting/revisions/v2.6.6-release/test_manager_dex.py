"""Verify the actual stable candidate and reject otherwise identical 039 root."""
from pathlib import Path
from zipfile import ZipFile
import sys,tempfile
sys.path.insert(0,str(Path(__file__).resolve().parents[3]/'.github/scripts'))
from verify_android_mpp import validate_mpp
path=Path(sys.argv[1]);candidate=validate_mpp(path,'2.6.6')
assert candidate['class_defs']==43 and candidate['test_class_audit_dex_count']==11
with tempfile.TemporaryDirectory() as temp,ZipFile(path) as src:
    bad=Path(temp)/'bad.mpp'
    with ZipFile(bad,'w') as out:
        for item in src.infolist():
            data=src.read(item)
            if item.filename=='classes.dex':data=b'dex\n039\0'+data[8:]
            out.writestr(item,data)
    try:validate_mpp(bad,'2.6.6')
    except ValueError as exc:assert 'Android 8 requires root DEX 038' in str(exc),exc
    else:raise AssertionError('039 accepted')
print('PASS: candidate 038 accepted; otherwise identical root 039 rejected')
