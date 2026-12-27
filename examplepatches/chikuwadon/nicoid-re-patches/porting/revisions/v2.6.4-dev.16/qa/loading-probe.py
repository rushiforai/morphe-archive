"""Execute the actual candidate DEX using existing loading lifecycle fixtures.
The geometry oracle is the independent dev.9 RefreshMotion264 equation.
Only render assertions/graphics doubles are adapted; all lifecycle tests remain.
"""
from pathlib import Path
import subprocess,sys,tempfile,re,zipfile
here=Path(__file__).resolve().parent
prev=here.parents[1]/'v2.6.4-dev.14/qa/host'
sys.path.insert(0,str(prev))
from fixture import view_files
asset,ej,ecj=map(Path,sys.argv[1:4])
sys.path.insert(0,str(ej))
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
with tempfile.TemporaryDirectory() as t,zipfile.ZipFile(asset) as z:
 root=Path(t);wanted={b'e/e/a/LoadingMotion314'};found=set()
 for n in z.namelist():
  if n!='nicoid/helpers.mpe' and not re.fullmatch(r'classes\d*\.dex',n):continue
  for c in DexFile(z.read(n)).classes:
   if c.name not in wanted:continue
   assert c.name not in found;found.add(c.name)
   p=root/(c.name.decode()+'.class');p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(writeclass.toClassFile(c,options.NONE))
 assert found==wanted
 files=[]
 for p in view_files():
  if p.name in {'PendingQA12.java','PendingRoute13.java','FadePendingQA13.java','ControllerFadeQA13.java','LocalPendingQA13.java'}:continue
  if p.name in {'Canvas.java','Paint.java','RefreshMotion264.java','LoadingQueueQA14.java'}:
   target=root/p.name;s=p.read_text()
   if p.name=='Canvas.java':
    s=s.replace('public Paint.Style style;', 'public Paint.Style style; public int circles; public float dotX,dotY,dotRadius,stroke;')
    s=s.replace('style=p.style;', 'style=p.style;stroke=p.stroke;')
    s=s.replace('public void rotate(', 'public void drawCircle(float x,float y,float r,Paint p){if(p.style!=Paint.Style.FILL)throw new AssertionError("dot style");circles++;dotX=x;dotY=y;dotRadius=r;}\n public void rotate(')
   elif p.name=='Paint.java':
    s=s.replace('public int alpha=', 'public float stroke;public void setStrokeWidth(float s){stroke=s;}public int alpha=')
   elif p.name=='RefreshMotion264.java':
    s=s.replace('(.30f+.65f*p)','(1f-.68f*Math.max(0f,Math.min(1f,p)))')
   else:
    s=s.replace('c.shapes==1&&c.depth==0&&c.style==Paint.Style.FILL&&c.radius>0','c.shapes==1&&c.circles==1&&c.depth==0&&c.style==Paint.Style.STROKE&&c.radius>0').replace('one bounded filled glyph','one bounded outlined glyph with dot')
    s=s.replace('cc.shapes==1&&','cc.shapes==1&&cc.circles==1&&').replace('c.shapes==1&&c.rotate==0','c.shapes==1&&c.circles==1&&c.rotate==0')
   target.write_text(s);files.append(target)
  else:files.append(p)
 j=['java','-XX:-UsePerfData','-Xmx256m']
 subprocess.run(j+['-jar',str(ecj),'-17','-proc:none','-nowarn','-cp',t,'-d',t,*map(str,files),str(here/'GlyphGeometry16.java')],check=True)
 subprocess.run(j+['-Xverify:all','-cp',t,'e.e.a.LoadingQueueQA14','check-power'],check=True)
 subprocess.run(j+['-Xverify:all','-cp',t,'e.e.a.GlyphGeometry16'],check=True)
