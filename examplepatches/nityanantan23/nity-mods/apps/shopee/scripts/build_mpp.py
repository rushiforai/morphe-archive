#!/usr/bin/env python3
"""Compile the Shopee in-app runner and all selectable patches; no original APK required."""
import argparse,hashlib,json,os,shutil,subprocess,urllib.request,zipfile
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
DESKTOP_SHA='21f8c7a3f92a809d1d0f1927e6cd132eb3c0b5cc044341f55a3892ae90254628'
GSON_SHA='96d3dd843dc2911de01cdabcd50064cb9e860353102a0a78c96fd833d396fc7d'
def download(url,path,sha):
 path.parent.mkdir(parents=True,exist_ok=True)
 if not path.exists():urllib.request.urlretrieve(url,path)
 if hashlib.sha256(path.read_bytes()).hexdigest()!=sha:raise ValueError('Unexpected checksum: '+path.name)
 return path.resolve()
def main():
 p=argparse.ArgumentParser();p.add_argument('--desktop-jar',type=Path);p.add_argument('--kotlin-lib-dir',type=Path);p.add_argument('--version',default='0.4.0-beta.2');a=p.parse_args()
 build=ROOT/'.local/build';build.mkdir(parents=True,exist_ok=True)
 desktop=download('https://github.com/MorpheApp/morphe-desktop/releases/download/v2.6.3/morphe-desktop-2.6.3-all.jar',a.desktop_jar or ROOT/'.local/morphe-desktop-2.6.3-all.jar',DESKTOP_SHA)
 gson=download('https://repo.maven.apache.org/maven2/com/google/code/gson/gson/2.15.0/gson-2.15.0.jar',ROOT/'.local/gson.jar',GSON_SHA)
 java=Path(os.environ['JAVA_HOME'])/'bin/java' if os.environ.get('JAVA_HOME') else Path(shutil.which('java'))
 sdk=Path(os.environ.get('ANDROID_HOME',os.environ.get('ANDROID_SDK_ROOT',str(Path.home()/'Library/Android/sdk'))));android=sdk/'platforms/android-36/android.jar';d8=sdk/'build-tools/37.0.0/d8'
 compiler=a.kotlin_lib_dir
 if not compiler:
  matches=list((Path.home()/'.gradle/wrapper/dists/gradle-9.9.3-bin').glob('*/gradle-9.9.3/lib'))
  if not matches:
   subprocess.run(['bash',str(ROOT.parent/'belanje/gradlew'),'--version'],cwd=ROOT.parent/'belanje',check=True)
   matches=list((Path.home()/'.gradle/wrapper/dists/gradle-9.9.3-bin').glob('*/gradle-9.9.3/lib'))
  compiler=matches[0]
 def run(args,**kw):subprocess.run([str(x) for x in args],check=True,**kw)
 def jar(path,classes):
  with zipfile.ZipFile(path,'w',zipfile.ZIP_DEFLATED) as z:
   for f in sorted(classes.rglob('*.class')):z.write(f,f.relative_to(classes))
 classes=build/'classes';native=build/'native';metadata=build/'metadata'
 for target in [classes,native,metadata]:shutil.rmtree(target,ignore_errors=True);target.mkdir()
 kotlin=[java,'--enable-native-access=ALL-UNNAMED','-cp',str(compiler/'*'),'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler','-no-stdlib','-no-reflect','-jvm-target','17']
 sources=[f for f in (ROOT/'patches/src/main/kotlin/app').rglob('*.kt')]
 run(kotlin+['-classpath',desktop,'-d',classes,*sources]);jar(build/'patches.jar',classes)
 run([d8,'--min-api','26','--lib',android,'--classpath',desktop,'--output',build/'dex.zip',build/'patches.jar'])
 run([java.with_name('javac'),'-source','8','-target','8','-encoding','UTF-8','-classpath',android,'-d',native,*(ROOT/'extensions/companion/src/main/java').rglob('*.java')]);jar(build/'companion.jar',native)
 run([d8,'--min-api','24','--lib',android,'--output',build/'companion.zip',build/'companion.jar'])
 out=ROOT/'build'/f'shopee-{a.version}.mpp';out.parent.mkdir(exist_ok=True)
 manifest=f'Manifest-Version: 1.0\r\nName: Nity Mods Shopee in-app runner\r\nVersion: {a.version}\r\nDescription: Native-view check-in and named Farm controls\r\nAuthor: Nity Mods\r\nLicense: AGPL-3.0-or-later\r\nPatcher-Version: 2.8.2\r\n\r\n'
 with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED) as z:
  z.writestr('META-INF/MANIFEST.MF',manifest)
  for f in sorted(classes.rglob('*')):
   if f.is_file():z.write(f,f.relative_to(classes))
  resources=ROOT/'patches/src/main/resources'
  for f in sorted(resources.rglob('*')):
   if f.is_file():z.write(f,f.relative_to(resources))
  with zipfile.ZipFile(build/'companion.zip') as d:z.writestr('extensions/companion.mpe',d.read('classes.dex'))
  with zipfile.ZipFile(build/'dex.zip') as d:
   for name in d.namelist():z.writestr(name,d.read(name))
 run([java,'-jar',desktop,'list-patches','--patches',out])
 cp=os.pathsep.join([str(desktop),str(gson)])
 run(kotlin+['-classpath',cp,'-d',metadata,ROOT/'patches/src/main/kotlin/util/PatchListGenerator.kt'])
 run([java,'-cp',os.pathsep.join([str(metadata),cp]),'util.PatchListGeneratorKt',out],cwd=ROOT/'patches')
 print('MPP SHA-256:',hashlib.sha256(out.read_bytes()).hexdigest())
if __name__=='__main__':main()
