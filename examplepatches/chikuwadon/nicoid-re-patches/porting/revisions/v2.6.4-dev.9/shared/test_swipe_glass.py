"""Independent actual SelectionSurface263 DEX projection using retained Android doubles and the actual Blur bytecode extracted from the common PageGlass257.
Usage: python run.py SUBJECT_APK_OR_MPP FIXTURE_DIR ENJARIFY_ROOT ECJ_JAR MODE
No proprietary APK/MPP is included."""
from pathlib import Path
import shutil,subprocess,sys,zipfile,tempfile,re,hashlib
subject,fixture,enjarify,ecj=map(lambda s:Path(s).resolve(),sys.argv[1:5])
mode=sys.argv[5];bench='benchmark' in sys.argv[6:]
if mode not in ('baseline','candidate'):raise ValueError(mode)
sys.path.insert(0,str(enjarify))
from enjarify.parsedex import DexFile
from enjarify.mutf8 import decode
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
here=Path(__file__).resolve().parent
prior=here.parents[1]/'v2.6.4-dev.5/qa/host'
with tempfile.TemporaryDirectory() as t:
 root=Path(t);classes=root/'cls';shutil.copytree(fixture/'cls',classes)
 if zipfile.is_zipfile(subject):
  with zipfile.ZipFile(subject) as z:
   files=['nicoid/helpers.mpe'] if 'nicoid/helpers.mpe' in z.namelist() else [n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)]
   blobs=[z.read(n) for n in files]
 else:blobs=[subject.read_bytes()]
 hits=[c for b in blobs for c in DexFile(b).classes if decode(c.name)=='e/e/a/SelectionSurface263']
 if len(hits)!=1:raise ValueError('expected unique actual type')
 (classes/'e/e/a/SelectionSurface263.class').write_bytes(writeclass.toClassFile(hits[0],options.NONE))
 # Preserve the existing actual Blur class & platform pass; extend only the drawSource double
 # with a known source payload and last-source marker, to identify stale snapshots.
 platform=(fixture/'src/e/e/a/Platform.java').read_text()
 a='static int captures,flip;';b='captures++;Bitmap b=c.im;'
 if platform.count(a)!=1 or platform.count(b)!=1:raise ValueError('fixture mismatch')
 platform=platform.replace(a,'static int captures,flip,solid;static boolean solidEnabled;static View lastSource;').replace(b,b+'lastSource=v;if(solidEnabled){java.util.Arrays.fill(b.pix,solid);return;}')
 (root/'Platform.java').write_text(platform)
 view=(fixture/'src/android/view/View.java').read_text();anchor='public int getScrollX(){return 0;}public int getScrollY(){return 0;}'
 if view.count(anchor)!=1:raise ValueError('view fixture shape')
 (root/'View.java').write_text(view.replace(anchor,'public int sx,sy;public float alpha=1f;public float getAlpha(){return alpha;}public int getScrollX(){return sx;}public int getScrollY(){return sy;}'))
 canvas=(fixture/'src/android/graphics/Canvas.java').read_text().replace('public class Canvas{','public class Canvas{public static boolean copyPixels=true;').replace('sampled=b.pix.clone();','if(copyPixels)sampled=b.pix.clone();')
 (root/'Canvas.java').write_text(canvas)
 band=(fixture/'src/e/e/a/BandProbe.java').read_text()
 if mode in ('candidate','baseline'):
  # Preserve every original guard and pixel test, explicitly change just the obsolete 140ms expectation.
  old='ok(PageGlass257.captures==1,"rate limit");android.os.SystemClock.now+=150;PageGlass257.flip=1;b.draw(out);ok(PageGlass257.captures==2,"scroll recapture");'
  new='ok(PageGlass257.captures==2,"immediate fresh sample");android.os.SystemClock.now+=150;PageGlass257.flip=1;s.onScrollChanged();b.draw(out);ok(PageGlass257.captures==3,"second dirty frame recaptures");'
  if band.count(old)!=1:raise ValueError('BandProbe shape')
  band=band.replace(old,new)
 (root/'BandProbe.java').write_text(band)
 (root/'FrameLayout.java').write_text('package android.widget; public class FrameLayout extends android.view.ViewGroup {}')
 bitmap=(fixture/'src/android/graphics/Bitmap.java').read_text()
 (root/'Bitmap.java').write_text(bitmap.replace('public class Bitmap{','public class Bitmap{public static int allocations;').replace('Bitmap b=new Bitmap();','allocations++;Bitmap b=new Bitmap();'))
 java=['java','-XX:-UsePerfData']
 subprocess.run(java+['-jar',str(ecj),'-17','-nowarn','-proc:none','-cp',str(classes),'-d',str(classes),str(root/'Platform.java'),str(root/'View.java'),str(root/'Canvas.java'),str(root/'BandProbe.java'),str(prior/'GlassFrameIndependent.java'),str(prior/'GlassFrameBenchmark.java'),str(root/'FrameLayout.java'),str(root/'Bitmap.java'),str(here/'SwipeGlassProbe.java')],check=True)
 subprocess.run(java+['-Xverify:all','-cp',str(classes),'e.e.a.BandProbe'],check=True)
 subprocess.run(java+['-Xverify:all','-cp',str(classes),'e.e.a.GlassFrameIndependent','candidate'],check=True)
 subprocess.run(java+['-Xverify:all','-cp',str(classes),'e.e.a.SwipeGlassProbe',mode],check=True)
 if bench:subprocess.run(java+['-XX:ActiveProcessorCount=1','-Xmx512m','-Xverify:all','-cp',str(classes),'e.e.a.GlassFrameBenchmark'],check=True)
 print('Tested asset SHA-256:',hashlib.sha256(subject.read_bytes()).hexdigest())
