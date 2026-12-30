"""Verify the exact banner-only Hermes change between the original and the patched file.
Usage: python verify_hermes.py ORIGINAL.xapk PATCHED.apk
"""
import hashlib,sys,zipfile,io
original,patched=sys.argv[1:]
asset='assets/index.android.bundle'
with zipfile.ZipFile(original) as x:
    with zipfile.ZipFile(io.BytesIO(x.read('com.ntacticsoftware.rigapublictransport.apk'))) as base:
        a=base.read(asset)
with zipfile.ZipFile(patched) as z:
    assert z.testzip() is None
    b=z.read(asset)
start=0x88f45e
assert hashlib.sha256(a).hexdigest()=='49f2214c12c3544526d1ea885390dc42dc548c4c1f02f857f65a07ac2841e2c3'
assert len(a)==len(b)==12795208
assert a[start:start+6].hex()=='341900400905'
assert b[start:start+6].hex()=='940076009400'
assert a[:start]==b[:start]
assert a[start+6:-20]==b[start+6:-20]
assert b[-20:]==hashlib.sha1(b[:-20]).digest()
print('PASS: exact six-byte AdBanner prefix replacement, valid SHA-1 footer, unchanged remaining bytes.')
