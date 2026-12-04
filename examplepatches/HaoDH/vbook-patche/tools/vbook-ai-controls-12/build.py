"""Build unsigned AI12 in a new directory from an 1.3.3 stock decoded tree; no signing/device access."""
from pathlib import Path
import subprocess, shutil, sys, zipfile, hashlib, base64
S=Path(__file__).resolve().parent
base,out,java,android,apktool,stock=map(lambda x:Path(x).resolve(),sys.argv[1:])
def run(*args):subprocess.run([str(x) for x in args],check=True)
assert base.is_dir() and not out.exists(), 'Use a new build output directory'
assert base64.b64encode(hashlib.sha512(stock.read_bytes()).digest()).decode()=='cc+k8SIoZDtcJoJpwDPyira7R2dT7jThV7HEZxAWtSWv4FaLtZcVwHcXojebIKC1EmwOaL5RDugSVU6kdOJ81w==', 'Expected official stock 1.3.3 ARM64 APK'
assert not out.is_relative_to(base) and not base.is_relative_to(out)
out.mkdir(parents=True);decoded=out/'decoded';shutil.copytree(base,decoded)
run(sys.executable,S/'apply.py',decoded)
classes=out/'classes';dex=out/'dex';classes.mkdir();dex.mkdir()
run(java/'javac.exe','-source','8','-target','8','-encoding','UTF-8','-cp',android/'android.jar','-d',classes,*(S/'java/haodh').glob('*.java'))
run(java/'java.exe','-cp',android/'r8.jar','com.android.tools.r8.D8','--min-api','24','--lib',android/'android.jar','--lib',java.parent,'--output',dex,*classes.rglob('*.class'))
with zipfile.ZipFile(stock) as src,zipfile.ZipFile(out/'helpers.apk','w') as dst:
 for name in ['AndroidManifest.xml','resources.arsc']:dst.writestr(name,src.read(name))
 dst.write(dex/'classes.dex','classes.dex')
run(java/'java.exe','-jar',apktool,'d',out/'helpers.apk','--no-res','-o',out/'helpers-decoded')
helpers=decoded/'smali/haodh';helpers.mkdir(parents=True,exist_ok=True)
for family in [p.stem for p in (S/'java/haodh').glob('*.java')]:
 for old in helpers.glob(family+'*.smali'):old.unlink()
 for new in (out/'helpers-decoded/smali/haodh').glob(family+'*.smali'):shutil.copy2(new,helpers/new.name)
for new in (S/'smali/haodh').glob('*.smali'):shutil.copy2(new,helpers/new.name)
run(java/'java.exe','-jar',apktool,'b',decoded,'-o',out/'rebuilt.apk')
with zipfile.ZipFile(stock) as a,zipfile.ZipFile(out/'rebuilt.apk') as b,zipfile.ZipFile(out/'dex-only.apk','w') as c:
 for entry in a.infolist():
  n=entry.filename
  if n=='stamp-cert-sha256' or n.startswith('META-INF/') and (n.endswith(('.RSA','.DSA','.EC','.SF')) or n=='META-INF/MANIFEST.MF'):continue
  c.writestr(entry,b.read(n) if n in ('classes.dex','classes2.dex','classes3.dex') else a.read(n))
crypto=S.parents[1]/'patches/src/main/resources/ai133/crypto-v132-arm64.so'
assert hashlib.sha256(crypto.read_bytes()).hexdigest()=='ba6668868b1900b2d615aa26d3430894c5e555dbf116896c0be899c42e7e78bb'
with zipfile.ZipFile(out/'dex-only.apk') as a,zipfile.ZipFile(out/'unsigned.apk','w') as b:
 for entry in a.infolist():b.writestr(entry,crypto.read_bytes() if entry.filename=='lib/arm64-v8a/libvbcrypto.so' else a.read(entry.filename))
print('Unsigned AI12.5 ready:' ,out/'unsigned.apk')
