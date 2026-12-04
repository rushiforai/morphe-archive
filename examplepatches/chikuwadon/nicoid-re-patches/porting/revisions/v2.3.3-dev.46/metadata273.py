"""Pinned, same-size host edits: absent version metadata must reach the ABI check.
No class, reference, register, instruction-offset, stack-map or handler changes.
"""
from hashlib import sha256, sha1
from struct import pack_into
from zlib import adler32

JVM_IN = '3a620143f5f18c1b5defcfa93a2f16fac4b80df0648b9703166782440874be8c'
DEX_IN = '18a44059ed27d09745e1a2bad3423493b8eff7e2f405b9dfb50844238a474d07'
JVM_OUT = '4a0151ae41558016c571e7e65ce06e5e2345c367db46fe533acf175271ec5dac'
DEX_OUT = 'd0e16ad8fbd2d18757aad25f641f37eb0134cda8dba90be0b64be507a425c754'
# JVM run(Object), bytecode 143..164: non-null branch to load, missing log,
# close if non-null, return. Redirect missing-only branch at 156 to 212.
JVM_AT = 312968
JVM_OLD = bytes.fromhex('1908c70014130338b8031f1908c600081908b60188b1')
JVM_NEW = bytes.fromhex('1908c700140000000000001908c600381908b60188b1')
JVM_JOIN = bytes.fromhex('190713033db603413a061906b80344')
# DEX run(Object), code_item 0x60f78; instruction 0x6e..0x79.
# v14 is null on this path; branch 0x73 -> 0x82 (Properties.getProperty).
DEX_AT = 0x61064
DEX_OLD = bytes.fromhex('1a00ca0771108f000000380ef7056e1087010e002900f205')
DEX_NEW = bytes.fromhex('00000000000000000000380e0f006e1087010e002900f205')
DEX_JOIN = bytes.fromhex('1a0e13086e202d02ed000c0d7110b4000d00')

def require(ok, message):
    if not ok: raise ValueError(message)

def digest(data): return sha256(data).hexdigest()

def replace(data, expected_hash, at, old, new):
    require(digest(data)==expected_hash,'Unreviewed host executable')
    require(len(old)==len(new) and data[at:at+len(old)]==old and data.count(old)==1,'Unexpected exact instruction region')
    out=data[:at]+new+data[at+len(old):]
    require(len(out)==len(data) and out[:at]==data[:at] and out[at+len(old):]==data[at+len(old):],'Unrelated bytes changed')
    return out

def jvm(data):
    require(data[JVM_AT+69:JVM_AT+69+len(JVM_JOIN)]==JVM_JOIN,'JVM ABI join changed')
    require(156+int.from_bytes(JVM_NEW[14:16],'big',signed=True)==212,'JVM branch target')
    out=replace(data,JVM_IN,JVM_AT,JVM_OLD,JVM_NEW)
    require(digest(out)==JVM_OUT,'JVM output hash')
    return out

def dex(data):
    require(data[12:32]==sha1(data[32:]).digest() and int.from_bytes(data[8:12],'little')==adler32(data[12:]),'Invalid original DEX checksums')
    require(data[DEX_AT+40:DEX_AT+40+len(DEX_JOIN)]==DEX_JOIN,'DEX ABI join changed')
    require(0x73+int.from_bytes(DEX_NEW[12:14],'little',signed=True)==0x82,'DEX branch target')
    out=bytearray(replace(data,DEX_IN,DEX_AT,DEX_OLD,DEX_NEW))
    out[12:32]=sha1(out[32:]).digest()
    pack_into('<I',out,8,adler32(out[12:]))
    require(digest(out)==DEX_OUT,'DEX output hash')
    return bytes(out)

def test(j,d):
    a,b=jvm(j),dex(d)
    for fn,raw in ((jvm,j),(dex,d)):
        for bad in (raw[:-1],raw[:-1]+bytes([raw[-1]^1]),fn(raw)):
            try:fn(bad)
            except ValueError:pass
            else:raise AssertionError('Unreviewed or already-patched host accepted')
    require(a[JVM_AT:JVM_AT+len(JVM_NEW)]==JVM_NEW and b[DEX_AT:DEX_AT+len(DEX_NEW)]==DEX_NEW,'Missing metadata branch not emitted')
    print('PASS pinned JVM/DEX metadata branch and 6 negative controls',digest(a),digest(b))
    return a,b
