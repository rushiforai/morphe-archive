"""Build a test-only clone APK; never use on the owner app or release artifact."""
import hashlib, pathlib, re, struct, sys, zipfile

source, dest = map(pathlib.Path, sys.argv[1:3])
# Linked from image_ng_aot_seqlock_probe.S at 0xaa7000, with table=0xac0000,
# probe=0xaa7100, continuation=0x737870. No Dart calls or heap writes.
WRAPPER = bytes.fromhex(
    "000420371f2003d5d17f0c10303240911022009109fe5f882905001109fe0a88aaffff352efedf88ae0200348e020037220640b921220091a00b40f923008052240080522f000094a0010035bf3903d529fedf883f010e6b21010054303240911032009109fe5f882905001109fe0a88aaffff35c0c2009102000014c0820091ef031daafb41f217")
text = (pathlib.Path(__file__).parent / "verify_image_ng_aot_probe.py").read_text(encoding="utf-8")
probe = bytes.fromhex(re.search(r'PROBE = bytes.fromhex\(\s*"([a-f0-9]+)"', text).group(1))
with zipfile.ZipFile(source) as z, zipfile.ZipFile(dest, "w") as out:
    for entry in z.infolist():
        if re.fullmatch(r"META-INF/(?:MANIFEST\.MF|[^/]+\.(?:SF|RSA|DSA|EC)|SIG-[^/]+)", entry.filename, re.IGNORECASE):
            continue
        data = z.read(entry)
        if entry.filename == "lib/arm64-v8a/libapp.so":
            assert hashlib.sha256(data).hexdigest() == "dd542fe3af5f266096e07f823da3880d3a6e7c771aa80afe6324137e63c5041a"
            d = bytearray(data)
            assert len(d) == 0xab03a0
            assert d[0x73786c:0x737878].hex() == "ef031daafd79c1a8c0035fd6"
            h = struct.unpack_from("<16sHHIQQQIHHHHHH", d)
            assert h[5] == 64 and h[9] == 56 and h[10] == 7
            rx, rw = h[5]+2*h[9], h[5]+3*h[9]
            p = struct.unpack_from("<IIQQQQQQ", d, rx)
            assert p[:5] == (1,5,0x420000,0x420000,0x420000)
            assert p[5] == p[6] and p[7] == 0x10000
            assert struct.unpack_from("<IIQQQQQQ",d,rw) == (1,6,0xab0000,0xab0000,0xab0000,0x80,0x80,0x10000)
            assert not any(d[0xaa7000:0xaa7400])
            assert len(WRAPPER) <= 0x100 and len(probe) <= 0x300
            d[0xaa7000:0xaa7000+len(WRAPPER)] = WRAPPER
            d[0xaa7100:0xaa7100+len(probe)] = probe
            struct.pack_into("<QQ",d,rx+32,0x687400,0x687400)
            struct.pack_into("<Q",d,rw+40,0x20000)
            struct.pack_into("<I",d,0x73786c,0x14000000|(((0xaa7000-0x73786c)//4)&0x3ffffff))
            data = bytes(d)
            print("test ELF sha256",hashlib.sha256(data).hexdigest())
        out.writestr(entry, data)
print("test-only unsigned clone prepared")
