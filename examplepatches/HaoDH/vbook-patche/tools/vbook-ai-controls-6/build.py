"""Build unsigned AI6 in a new directory from an AI5 decoded tree; no signing/device access."""
from pathlib import Path
import subprocess, shutil, sys, zipfile
S=Path(__file__).resolve().parent
base,out,java,android,apktool,stock=map(lambda x:Path(x).resolve(),sys.argv[1:])
def run(*args):subprocess.run([str(x) for x in args],check=True)
assert base.is_dir() and not out.exists(), 'Use a new build output directory'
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
helpers=decoded/'smali/haodh'
for family in ['NativeAiQueue','QueueUi','ReaderAnchor','ReaderCold']:
 for old in helpers.glob(family+'*.smali'):old.unlink()
 for new in (out/'helpers-decoded/smali/haodh').glob(family+'*.smali'):shutil.copy2(new,helpers/new.name)
for new in (S/'smali/haodh').glob('*.smali'):shutil.copy2(new,helpers/new.name)
run(java/'java.exe','-jar',apktool,'b',decoded,'-o',out/'rebuilt.apk')
run(sys.executable,S.parent/'vbook-reader-preview/artifact.py','repack',stock,out/'rebuilt.apk',out/'unsigned.apk')
print('Unsigned AI6 ready:',out/'unsigned.apk')
