import hashlib,struct,zipfile,sys,pathlib
src=pathlib.Path(sys.argv[1]);dst=pathlib.Path(sys.argv[2]);
with zipfile.ZipFile(src) as z:d=bytearray(z.read('lib/arm64-v8a/libapp.so'))
assert hashlib.sha256(d).hexdigest()=='f3a03d8b769c0f817f4fac4f69bde35ed50927158fdff12ddd831a15072e0f0d'
h=struct.unpack_from('<16sHHIQQQIHHHHHH',d);assert h[5]==64 and h[9]==56 and h[10]==7
p=h[5]+3*h[9];assert struct.unpack_from('<IIQQQQQQ',d,p)==(1,6,0xab0000,0xab0000,0xab0000,0x80,0x80,0x10000)
# Reserve anonymous zero-filled RW storage after the original data. No executable data.
struct.pack_into('<Q',d,p+40,0x20000)
assert len(d)==0xab03a0
dst.write_bytes(d);print('RW p_memsz',hex(0x20000),'table start',hex(0xac0000),'table capacity',2048*24)
