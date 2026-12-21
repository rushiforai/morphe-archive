"""Offline compatibility routing and native-fallback integration checks; no provider calls."""
from pathlib import Path
import hashlib,subprocess,sys,re
s=Path(__file__).resolve().parents[1];root=Path(sys.argv[1]);java=Path(sys.argv[2]);out=Path(sys.argv[3]);out.mkdir(parents=True,exist_ok=True)
cl=next(root.glob('smali*/com/reader/crypto/SourceCryptoNative.smali')).read_text()
assert 'const-string v0, "script"' in cl and 'const-string v0, "vbcrypto_compat"' in cl
for v in ('v1','v2'):assert 'public final native '+v+'Decrypt(Ljava/lang/String;Ljava/lang/String;[B)[B' in cl
code=next(root.glob('smali*/mt0.smali')).read_text();code=next(m for m in re.findall(r'\.method .*?\.end method',code,re.S) if m.splitlines()[0].endswith(' f0(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;'))
assert code.count('SourceCryptoNative;->decrypt([B)[B')==2
for v in ('v1','v2'):assert code.count('SourceCryptoCompat;->'+v+'(')==1
assert 'source payload failed to decrypt' in code and 'source payload failed integrity check' in code
reader=next(root.glob('smali*/wqk.smali')).read_text()
assert 'invoke-static {v2, v6}, Lhaodh/NativeAiForeground;->stage' in reader
assert 'move-result-object v6\n    check-cast v6, Lcfl;' in reader
assert 'invoke-static {v6}, Lhaodh/NativeAiForeground;->commit' in reader
assert 'invoke-static {p0, p1, v8}, Lhaodh/ReaderPreview;->publish' in reader
startup=next(root.glob('smali*/vpk.smali')).read_text()
assert 'invoke-static {v13, v14, v4, v11, v12}, Lhaodh/ReaderCold;->arm' in startup
assert 'invoke-static {v7, v2}, Lhaodh/ReaderViewport;->restore' in startup
assert hashlib.sha256((s.parents[1]/'patches/src/main/resources/ai139/crypto-v132-arm64.so').read_bytes()).hexdigest()=='ba6668868b1900b2d615aa26d3430894c5e555dbf116896c0be899c42e7e78bb'
stub=out/'SourceCryptoNative.java';stub.write_text('''package com.reader.crypto;
public class SourceCryptoNative {
 public byte[] v1Decrypt(String n,String k,byte[] p){return read(1,n,k,p);}
 public byte[] v2Decrypt(String n,String k,byte[] p){return read(2,n,k,p);}
 private byte[] read(int v,String n,String k,byte[] p){if(k.equals("throw"))throw new IllegalStateException();return n.equals("name")&&k.equals("key")&&p.length==1&&p[0]==7?new byte[]{(byte)v}:null;}
}''')
test=out/'CryptoRoutingTest.java';test.write_text('''import haodh.SourceCryptoCompat;
public class CryptoRoutingTest {
 public static void main(String[] a){byte[] p={7};check(SourceCryptoCompat.v1("name","key",p)[0]==1);check(SourceCryptoCompat.v2("name","key",p)[0]==2);check(p[0]==7);
 check(SourceCryptoCompat.v1(null,"key",p)==null);check(SourceCryptoCompat.v2("name",null,p)==null);check(SourceCryptoCompat.v1("name","key",null)==null);
 check(SourceCryptoCompat.v1("wrong","key",p)==null);check(SourceCryptoCompat.v2("name","wrong",p)==null);check(SourceCryptoCompat.v2("name","key",new byte[]{8})==null);check(SourceCryptoCompat.v1("name","throw",p)==null);
 System.out.println("PASS 10 compatibility reflection/null/error routing checks; native integrity failures and reader result variables retained");}
 static void check(boolean b){if(!b)throw new AssertionError();}
}''')
subprocess.run([str(java/'javac.exe'),'-d',str(out),str(s/'java/haodh/SourceCryptoCompat.java'),str(stub),str(test)],check=True)
subprocess.run([str(java/'java.exe'),'-cp',str(out),'CryptoRoutingTest'],check=True)
