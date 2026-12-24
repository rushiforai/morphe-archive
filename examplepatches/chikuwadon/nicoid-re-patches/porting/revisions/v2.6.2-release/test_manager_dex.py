"""Verify the actual candidate and prove that a valid 039 root is rejected."""
from pathlib import Path
from zipfile import ZipFile
import hashlib,sys,tempfile
sys.path.insert(0,str(Path(__file__).resolve().parents[3]/'.github/scripts'))
from verify_android_mpp import validate_mpp
path=Path(sys.argv[1])
validate_mpp(path,'2.6.2')
with tempfile.TemporaryDirectory() as tmp, ZipFile(path) as src:
    bad=Path(tmp)/'bad.mpp'
    with ZipFile(bad,'w') as out:
        for item in src.infolist():
            data=src.read(item)
            if item.filename=='classes.dex':
                data=b'dex\n039\0'+data[8:]
            out.writestr(item,data)
    try:
        validate_mpp(bad,'2.6.2')
    except ValueError as exc:
        assert 'Android 8 requires root DEX 038' in str(exc),exc
    else:
        raise AssertionError('039 accepted')
print('PASS: candidate 038 accepted, otherwise identical 039 rejected')
