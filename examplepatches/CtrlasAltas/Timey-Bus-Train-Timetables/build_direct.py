"""Direct build for Timey 0.3.1, patcher 2.9.2. Runtime MPE built separately."""
import argparse,pathlib,shutil,subprocess,zipfile,re,os
p=argparse.ArgumentParser();p.add_argument('--gradle-dir',required=True,type=pathlib.Path);p.add_argument('--desktop-jar',required=True,type=pathlib.Path);p.add_argument('--r8-jar',required=True,type=pathlib.Path);p.add_argument('--android-jar',required=True,type=pathlib.Path);p.add_argument('--out',required=True,type=pathlib.Path);a=p.parse_args()
root=pathlib.Path(__file__).resolve().parent;work=root/'direct-build';shutil.rmtree(work,ignore_errors=True);work.mkdir();desktop=a.desktop_jar.resolve();android=a.android_jar.resolve();r8=a.r8_jar.resolve();compiler=['java','-cp',str(a.gradle_dir.resolve()/'lib'/'*'),'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler','-no-stdlib','-no-reflect','-jvm-target','17','-Xlambdas=class']
def build(name,src,cp):
 c=work/(name+'-classes');d=work/(name+'-dex');c.mkdir();d.mkdir();subprocess.run(compiler+['-classpath',str(cp),'-d',str(c)]+[str(f) for f in src],check=True)
 jar=work/(name+'.jar');
 with zipfile.ZipFile(jar,'w',zipfile.ZIP_DEFLATED) as z:
  for f in sorted(c.rglob('*')):
   if f.is_file():z.write(f,f.relative_to(c))
 subprocess.run(['java','-cp',str(r8),'com.android.tools.r8.D8','--min-api','26','--classpath',str(desktop),'--lib',str(android),'--output',str(d),str(jar)],check=True)
 return c,d
rc,rd=build('runtime',list((root/'runtime').glob('*.kt')),os.pathsep.join(map(str,[desktop,android])))
pc,pd=build('patch',list((root/'patches/src/main/kotlin/app/aevryn/timey').glob('*.kt')),desktop)
version=re.search(r'^version\s*=\s*([0-9]+\.[0-9]+\.[0-9]+)\s*$',(root/'gradle.properties').read_text(),re.M).group(1)
manifest=f'Manifest-Version: 1.0\r\nName: Aevryn Timey Patches\r\nVersion: {version}\r\nDescription: Timey 4.4.3 ad removal and OpenFreeMap with custom transit markers\r\nAuthor: Aevryn\r\nLicense: GPL-3.0\r\nPatcher-Version: 2.9.2\r\n\r\n'
with zipfile.ZipFile(a.out,'w',zipfile.ZIP_DEFLATED) as z:
 z.writestr('META-INF/MANIFEST.MF',manifest)
 for f in sorted(pc.rglob('*')):
  if f.is_file():z.write(f,f.relative_to(pc))
 for f in pd.glob('classes*.dex'):z.write(f,f.name)
 z.write(rd/'classes.dex','aevryn-map.mpe')
 for f in (root/'map-assets').iterdir():z.write(f,'map-assets/'+f.name)
print(a.out.resolve())
