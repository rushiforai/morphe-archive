"""Extend the verified isolated runtime clone with read-only menu/variant capture."""
import hashlib, pathlib, re, struct, sys, zipfile
source,dest,blob=map(pathlib.Path,sys.argv[1:4])
capture=blob.read_bytes()
assert hashlib.sha256(capture).hexdigest()=="7a54ad04616eafd859445e75550e31af9ab20e74cfba3273d16cea4f4111c4b7"
with zipfile.ZipFile(source) as z,zipfile.ZipFile(dest,"w") as out:
    for e in z.infolist():
        if re.fullmatch(r"META-INF/(?:MANIFEST\.MF|[^/]+\.(?:SF|RSA|DSA|EC)|SIG-[^/]+)",e.filename,re.IGNORECASE):continue
        d=z.read(e)
        if e.filename=="lib/arm64-v8a/libapp.so":
            assert hashlib.sha256(d).hexdigest()=="8b30391b265c54ddad5f9ec628f699489ce937d9164e60e81fadea089ff4c706"
            d=bytearray(d)
            rx=64+2*56
            assert struct.unpack_from("<QQ",d,rx+32)==(0x687400,0x687400)
            assert not any(d[0xaa7400:0xaa7800]) and len(capture)<=0x400
            d[0xaa7400:0xaa7400+len(capture)]=capture
            for site,target,original in ((0x873880,0xaa7400,"01b040b8"),(0x873958,0xaa7420,"01b040b8"),(0x873af4,0xaa7440,"810080d2")):
                assert d[site:site+4].hex()==original
                struct.pack_into("<I",d,site,0x14000000|(((target-site)//4)&0x3ffffff))
            struct.pack_into("<QQ",d,rx+32,0x687800,0x687800)
            d=bytes(d)
            print("capture ELF sha256",hashlib.sha256(d).hexdigest())
        out.writestr(e,d)
print("test-only capture clone prepared")
