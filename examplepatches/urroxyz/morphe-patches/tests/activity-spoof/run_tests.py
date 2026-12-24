#!/usr/bin/env python3
"""Host tests for the receiver's codec and hooks. --sdk also checks them against Google's own classes."""
from pathlib import Path
import io,os,subprocess,sys,urllib.request,zipfile
here=Path(__file__).resolve().parent;root=here.parents[1];out=root/'build/activity-tests';classes=out/'classes';classes.mkdir(parents=True,exist_ok=True)
source=root/'extensions/activity-spoof/src/main/java/xyz/urro/activityspoof'
production=[source/n for n in ('Codec.java','ApiHooks.java','Trace.java')]
def javac(classpath,*files):subprocess.run(['javac','-nowarn','-cp',classpath,'-d',str(classes),*map(str,files)],check=True)
def java(classpath,name):subprocess.run(['java','-cp',classpath,'xyz.urro.activityspoof.'+name],check=True,timeout=60)
javac(str(classes),*sorted((here/'stubs').rglob('*.java')),*production,here/'CodecTest.java')
java(str(classes),'CodecTest')

if '--sdk' in sys.argv:
 jars=[]
 for name,version in (('location','21.4.0'),('basement','18.9.0'),('base','18.9.0'),('tasks','18.4.0')):
  artifact=f'play-services-{name}';jar=out/f'{artifact}-{version}.jar';jars.append(jar)
  if not jar.exists():
   aar=urllib.request.urlopen(f'https://dl.google.com/dl/android/maven2/com/google/android/gms/{artifact}/{version}/{artifact}-{version}.aar',timeout=60).read()
   jar.write_bytes(zipfile.ZipFile(io.BytesIO(aar)).read('classes.jar'))
 # The stubs come first; android.jar only supplies types that Google's classes mention.
 sdk=os.environ.get('ANDROID_HOME') or os.environ.get('ANDROID_SDK_ROOT') or sys.exit('--sdk needs ANDROID_HOME')
 android=sorted(Path(sdk).glob('platforms/android-*/android.jar'))
 if not android:sys.exit('--sdk needs an installed Android platform')
 classpath=':'.join(map(str,[classes,*jars,android[-1]]))
 javac(classpath,here/'FiltersTest.java')
 java(classpath,'FiltersTest')
