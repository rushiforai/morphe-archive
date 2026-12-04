from pathlib import Path
import hashlib,zipfile,sys
old,new=map(Path,sys.argv[1:]);name='lib/arm64-v8a/libvbcrypto.so'
with zipfile.ZipFile(old) as a,zipfile.ZipFile(new) as b:
 assert set(a.namelist())==set(b.namelist())
 changed=[n for n in a.namelist() if a.read(n)!=b.read(n)]
 assert changed==[name],changed
 payload=b.read(name)
 assert hashlib.sha256(payload).hexdigest()=='ba6668868b1900b2d615aa26d3430894c5e555dbf116896c0be899c42e7e78bb'
 for method in ['v1Encrypt','v1Decrypt','v2Encrypt','v2Decrypt']:
  symbol=('Java_com_reader_crypto_SourceCryptoNative_'+method).encode()
  assert symbol in a.read(name) and symbol in payload,method
 assert b'HaoDHExploreScript' not in b.read('classes.dex')
 assert b'ExploreDiag' not in b.read('classes.dex')
 print('PASS: only verified crypto library changed from AI12.1; all four JNI entry points present; no diagnostic code')
