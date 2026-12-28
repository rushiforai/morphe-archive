"""Independent actual glyph-geometry sampler, not Android renderer or FPS.
Execute production compiled classes with deterministic Android boundaries. Decode exact
unchanged PlayerPanel310$Glyph Smali constructor into sampled baseline Path operations.
CLI: geometry_motion17.py <compiled-dir> <ecj.jar> <baseline-glyph.smali> <motion_menu.py> [fallback-compiled-dir] [--strict]
Print CSV: role,event,dir,duration,peak,p95avg,activeMillis,jumpStart,jumpEnd,clipFraction,
maxWidth,idleWidth,maxHeight,idleHeight. Distances in 24-unit glyph space, not physical px.
"""
import pathlib,sys,re,struct,tempfile,subprocess,runpy
compiled,ecj,glyph,fixture=(pathlib.Path(x).resolve() for x in sys.argv[1:5])
fallback=[x for x in sys.argv[5:] if not x.startswith("--")]
assert len(fallback)<=1
strict="--strict" in sys.argv[5:]
class_path=str(compiled)+((":"+str(pathlib.Path(fallback[0]).resolve())) if fallback else "")
T=runpy.run_path(str(fixture))['T']
# Model the actual dev16 ExpressiveMotion264 FAST_EFFECT from its implementation:
# role4, critical(0,1,sqrt(3800),0.36*x), with clamped 0/1 endpoints.
# dev17 sets the animator interpolator null (linear). ValueAnimator is a deterministic
# time boundary; this reproduces the interpolation for uniform-cycle timestamps.
T['e.e.a.ExpressiveMotion264']=T['e.e.a.ExpressiveMotion264'].replace('f->f','f->{if(f<=0||f>=1)return f;double t=Math.sqrt(3800)*.36*f;return (float)(1-(1+t)*Math.exp(-t));}')
T['android.animation.ValueAnimator']=T['android.animation.ValueAnimator'].replace('public void setInterpolator(TimeInterpolator t){}','TimeInterpolator interp;public void setInterpolator(TimeInterpolator t){interp=t;}').replace('f=frame;listener.onAnimationUpdate(this);','f=interp==null?frame:interp.getInterpolation(frame);listener.onAnimationUpdate(this);')
sm=glyph.read_text();body=re.search(r'(?ms)^\.method constructor <init>\(Landroid/content/Context;III\)V\n(.*?)^\.end method',sm).group(1)
packed=re.search(r'(?ms)\.packed-switch 0x1\n(.*?)\.end packed-switch',body).group(1).split();assert len(packed)==21
F=lambda b:struct.unpack('!f',struct.pack('!I',int(b,16)&0xffffffff))[0]
args=lambda a:a.split(', ')
arrays={name:[F(x.strip()) for x in re.findall(r'(?m)^\s*(0x[0-9a-f]+)',data)] for name,data in re.findall(r'(?ms)^    (:array_\w+)\n    \.array-data 4\n(.*?)    \.end array-data',body)}
assert len(arrays)>=40

def outputs(label):
  block=body.split('    '+label+'\n',1)[1].split('    return-void',1)[0]
  reg={'p1':8,'p3':6,'p4':5.,'v0':4,'v1':16.,'v9':12.}; out=[]
  for line in block.splitlines():
    line=line.split(' # ',1)[0].strip()
    if not line or line.startswith('.line'):continue
    m=re.fullmatch(r'const(?:/\w+)? ([vp]\d+), (-?0x[\da-f]+)',line)
    if m:
      k,b=m.groups();reg[k]=F(b) if 'high16' in line or int(b,16)>0xffff else int(b,16);continue
    m=re.fullmatch(r'new-array ([vp]\d+), ([vp]\d+), \[F',line)
    if m:reg[m[1]]=[0.]*int(reg[m[2]]);continue
    m=re.fullmatch(r'fill-array-data ([vp]\d+), (:array_\w+)',line)
    if m:assert len(reg[m[1]])==len(arrays[m[2]]);reg[m[1]]=arrays[m[2]];continue
    m=re.fullmatch(r'sget-object ([vp]\d+), .*Path\$Direction;->CW:.*',line)
    if m:reg[m[1]]='CW';continue
    m=re.fullmatch(r'invoke-virtual(/range)? \{([^}]+)\}, (?:Landroid/graphics/Path;|Le/e/a/PlayerPanel310\$Glyph;)->(\w+)\([^)]*\)V',line)
    if m:
      if m[1]:
        a,b=m[2].split(' .. ');regs=[a[0]+str(i) for i in range(int(a[1:]),int(b[1:])+1)]
      else:regs=args(m[2])
      v=[reg[x] for x in regs[1:]];op=m[3]
      if op=='line':
        assert len(v)==1 and len(v[0])%2==0
        nums=v[0];out.append(('moveTo',nums[:2]));out.extend(('lineTo',nums[i:i+2]) for i in range(2,len(nums),2))
      else:
        if v and v[-1]=='CW':v=v[:-1]
        assert op in {'moveTo','lineTo','cubicTo','addArc','addCircle','addRoundRect'},(label,op)
        out.append((op,v))
      continue
    raise AssertionError((label,line))
  return out

# Each menu role draws the real native baseline glyph; composer COMMAND uses actual id21.
allops={i+1:outputs(label) for i,label in enumerate(packed)}
allops[22]=allops[21]

def jfloat(x):return ('%.8gf'%float(x))
# Java only allows decimal/exponent float literal; 0f and 12f are legal.
source='''class PlayerPanel310{static class Glyph extends android.graphics.drawable.Drawable{int id;android.graphics.Paint p=new android.graphics.Paint(1);android.graphics.Path path=new android.graphics.Path();int draws;Glyph(int id){this.id=id; p.setStrokeWidth(1.8f); switch(id){'''
for role,ops in allops.items():source+='case %d: '%role+';'.join('path.'+op+'('+','.join(map(jfloat,v))+')' for op,v in ops)+';break;'
source+='''}}public void draw(android.graphics.Canvas c){draws++;android.graphics.Rect r=getBounds();int save=c.save();c.translate(r.left,r.top);c.scale(r.width()/24f,r.height()/24f);c.drawPath(path,p);c.restoreToCount(save);}}}'''
T['e.e.a.PlayerPanel310']=source
T['android.graphics.Path']='''public class Path{
 public java.util.ArrayList<double[]> pts=new java.util.ArrayList<>();double x,y;boolean last;
 public void moveTo(float a,float b){x=a;y=b;last=true;pts.add(new double[]{x,y});}
 public void lineTo(float a,float b){if(!last){moveTo(a,b);return;}double ox=x,oy=y;int n=Math.max(1,(int)Math.ceil(Math.hypot(a-ox,b-oy)/.36));for(int i=1;i<=n;i++)pts.add(new double[]{ox+(a-ox)*i/n,oy+(b-oy)*i/n});x=a;y=b;}
 public void cubicTo(float a,float b,float c,float d,float e,float f){double ox=x,oy=y;for(int i=1;i<=32;i++){double t=i/32.,u=1-t;pts.add(new double[]{u*u*u*ox+3*u*u*t*a+3*u*t*t*c+t*t*t*e,u*u*u*oy+3*u*u*t*b+3*u*t*t*d+t*t*t*f});}x=e;y=f;last=true;}
 public void addArc(float l,float t,float r,float b,float start,float sweep){int n=Math.max(6,(int)Math.ceil(Math.abs(sweep)/4.5));for(int i=0;i<=n;i++){double a=Math.toRadians(start+sweep*i/n);pts.add(new double[]{(l+r)/2.+(r-l)/2.*Math.cos(a),(t+b)/2.+(b-t)/2.*Math.sin(a)});}last=false;}
 public void addCircle(float a,float b,float r){addArc(a-r,b-r,a+r,b+r,0,360);}
 public void addRoundRect(float l,float t,float r,float b,float rx,float ry){rx=Math.min(rx,(r-l)/2);ry=Math.min(ry,(b-t)/2);moveTo(l+rx,t);lineTo(r-rx,t);addArc(r-2*rx,t,r,t+2*ry,270,90);moveTo(r,t+ry);lineTo(r,b-ry);addArc(r-2*rx,b-2*ry,r,b,0,90);moveTo(r-rx,b);lineTo(l+rx,b);addArc(l,b-2*ry,l+2*rx,b,90,90);moveTo(l,b-ry);lineTo(l,t+ry);addArc(l,t,l+2*rx,t+2*ry,180,90);}
}'''
T['android.graphics.Paint']=T['android.graphics.Paint'].replace('public int alpha=255,color;', 'public float strokeWidth=0;public int alpha=255,color;').replace('setStrokeWidth(float w){}','setStrokeWidth(float w){strokeWidth=w;}')
T['android.graphics.Canvas']='''public class Canvas{
 public java.util.ArrayList<double[]> visible=new java.util.ArrayList<>();public int total,clipped,lines,rects,arcs,circles,paths,transforms,saves,alpha; public float rotation,scale=1; public double strokeOverflow;
 double[] m={1,0,0,0,1,0};double[] cl={-1e9,-1e9,1e9,1e9};java.util.ArrayList<double[]> ms=new java.util.ArrayList<>(),cs=new java.util.ArrayList<>();
 public int save(){ms.add(m.clone());cs.add(cl.clone());return ++saves;}public void restoreToCount(int n){while(saves>=n&&saves>0){m=ms.remove(saves-1);cl=cs.remove(saves-1);saves--;}}
 double[] tr(double x,double y){return new double[]{m[0]*x+m[1]*y+m[2],m[3]*x+m[4]*y+m[5]};}
 void mul(double[] a){m=new double[]{m[0]*a[0]+m[1]*a[3],m[0]*a[1]+m[1]*a[4],m[0]*a[2]+m[1]*a[5]+m[2],m[3]*a[0]+m[4]*a[3],m[3]*a[1]+m[4]*a[4],m[3]*a[2]+m[4]*a[5]+m[5]};}
 public boolean clipRect(int l,int t,int r,int b){double[] p=tr(l,t),q=tr(r,b);cl=new double[]{Math.max(cl[0],Math.min(p[0],q[0])),Math.max(cl[1],Math.min(p[1],q[1])),Math.min(cl[2],Math.max(p[0],q[0])),Math.min(cl[3],Math.max(p[1],q[1]))};return true;}
 public void translate(float x,float y){mul(new double[]{1,0,x,0,1,y});if(x!=0||y!=0)transforms++;}
 public void rotate(float r,float x,float y){translate(x,y);double a=Math.toRadians(r);mul(new double[]{Math.cos(a),-Math.sin(a),0,Math.sin(a),Math.cos(a),0});translate(-x,-y);rotation=r;}
 public void scale(float x,float y){mul(new double[]{x,0,0,0,y,0});}public void scale(float x,float y,float a,float b){translate(a,b);scale(x,y);translate(-a,-b);}
 private void put(Path path,Paint paint){for(double[] p:path.pts){double[] z=tr(p[0],p[1]);if(!Double.isFinite(z[0])||!Double.isFinite(z[1]))throw new AssertionError("nonfinite geometry");total++;double rx=paint.strokeWidth*.5*Math.hypot(m[0],m[1]),ry=paint.strokeWidth*.5*Math.hypot(m[3],m[4]);strokeOverflow=Math.max(strokeOverflow,Math.max(Math.max(cl[0]-z[0]+rx,z[0]+rx-cl[2]),Math.max(cl[1]-z[1]+ry,z[1]+ry-cl[3])));if(z[0]<cl[0]||z[0]>cl[2]||z[1]<cl[1]||z[1]>cl[3])clipped++;else if(paint.alpha>0)visible.add(z);}alpha=paint.alpha;}
 public void drawLine(float a,float b,float c,float d,Paint p){Path x=new Path();x.moveTo(a,b);x.lineTo(c,d);put(x,p);lines++;}
 public void drawCircle(float a,float b,float c,Paint p){Path x=new Path();x.addCircle(a,b,c);put(x,p);circles++;}
 public void drawPath(Path p,Paint a){put(p,a);paths++;}
 public void drawArc(float a,float b,float c,float d,float e,float f,boolean g,Paint p){Path x=new Path();x.addArc(a,b,c,d,e,f);put(x,p);arcs++;}
 public void drawRoundRect(float a,float b,float c,float d,float e,float f,Paint p){Path x=new Path();x.addRoundRect(a,b,c,d,e,f);put(x,p);rects++;}
}'''
# Keep focused actual lifecycle fixture; geometry uses own independent test, so no
# need to compile older case logic assumptions about expected durations.
T.pop('e.e.a.MotionMenuTest',None)
T['e.e.a.GeometryMotion17']='''import android.view.*;import android.app.*;import android.graphics.*;import android.graphics.drawable.*;import android.animation.*;import java.util.*;
public final class GeometryMotion17{
 static final boolean STRICT=Boolean.getBoolean("geometry.strict");
 static Canvas frame(Drawable d){Canvas c=new Canvas();d.draw(c);if(c.saves!=0)throw new AssertionError("unbalanced transform");if(d.getBounds().width()!=24||d.getBounds().height()!=24)throw new AssertionError("changed bounds");if(c.visible.isEmpty())throw new AssertionError("empty geometry");return c;}
 static double[] both(Canvas a,Canvas b){double[] ds=new double[a.visible.size()+b.visible.size()];int n=0;for(Canvas[] k:new Canvas[][]{{a,b},{b,a}})for(double[] p:k[0].visible){double best=Double.POSITIVE_INFINITY;for(double[] q:k[1].visible){double x=p[0]-q[0],y=p[1]-q[1];best=Math.min(best,x*x+y*y);}ds[n++]=Math.sqrt(best);}Arrays.sort(ds);return new double[]{ds[(int)((ds.length-1)*.95)],ds[ds.length-1]};}
 static double extent(Canvas c,int axis){double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;for(double[] a:c.visible){min=Math.min(min,a[axis]);max=Math.max(max,a[axis]);}return max-min;}
 static void line(int role,int event,int dir){Activity host=new Activity();View v=new View(host);Drawable d=IconMotion265.wrap(v,new PlayerPanel310.Glyph(role),role);d.setBounds(0,0,24,24);IconMotion265.baseline(v,role,dir>0?0:1);Canvas idle=frame(d);
   if(event==IconMotion265.STATE)IconMotion265.state(v,role,dir>0?1:0);else IconMotion265.pulse(v,role,event);
   ValueAnimator a=ValueAnimator.last;if(a==null||!a.started)throw new AssertionError("missing animator: "+role+"/"+event);
   Canvas start=frame(d),last=start;double p=0,sum=0,jump0=both(idle,start)[0],jump1=0,active=0,clips=0,maxw=0,maxh=0,stroke=0;
   for(int i=0;i<40;i++){a.tick(i/40f);if(!a.started)throw new AssertionError("early stop");Canvas f=frame(d);double q=both(start,f)[0];p=Math.max(p,q);sum+=q;if(q>=1.)active++;clips=Math.max(clips,(double)f.clipped/Math.max(1,f.total));stroke=Math.max(stroke,f.strokeOverflow);maxw=Math.max(maxw,extent(f,0));maxh=Math.max(maxh,extent(f,1));last=f;}
   if(STRICT&&(clips>0||stroke>1e-5))throw new AssertionError("clipped draw envelope role="+role+" event="+event+" center="+clips+" stroke="+stroke);
   a.tick(1);if(a.started||IconMotion265.motionFrame(v,role)!=1f)throw new AssertionError("not settled");Canvas end=frame(d);jump1=both(last,end)[0];if(role!=22&&both(idle,end)[0]>.0001)throw new AssertionError("wrong idle geometry role "+role+" event "+event);
   System.out.printf(java.util.Locale.ROOT,"%d,%d,%d,%d,%.4f,%.4f,%.2f,%.4f,%.4f,%.5f,%.3f,%.3f,%.3f,%.3f,%.5f%n",role,event,dir,a.duration,p,sum/40.,a.duration*active/40.,jump0,jump1,clips,maxw,extent(idle,0),maxh,extent(idle,1),stroke);
   IconMotion265.stop(v);
 }
 static void reversal(int role){double worst=0;float when=0;int count=0;for(int t=1;t<=19;t++){Activity host=new Activity();View v=new View(host);Drawable d=IconMotion265.wrap(v,new PlayerPanel310.Glyph(role),role);d.setBounds(0,0,24,24);IconMotion265.baseline(v,role,0);IconMotion265.state(v,role,1);ValueAnimator a=ValueAnimator.last;a.tick(t/20f);Canvas before=frame(d);int starts=ValueAnimator.starts;IconMotion265.state(v,role,0);Canvas after=frame(d);if(ValueAnimator.starts!=starts+1)throw new AssertionError("state reverse didn't start");double j=both(before,after)[0];if(j>worst){worst=j;when=t/20f;}ValueAnimator.last.tick(.42f);starts=ValueAnimator.starts;IconMotion265.state(v,role,0);if(starts!=ValueAnimator.starts)throw new AssertionError("duplicate state animation");v.clipped=true;ValueAnimator.last.tick(.6f);if(ValueAnimator.last.started)throw new AssertionError("clipped animated");IconMotion265.state(v,role,1);if(ValueAnimator.last.started)throw new AssertionError("clipped state started");IconMotion265.stop(v);count++;}System.err.printf(Locale.ROOT,"REVERSE role=%d cases=%d maxJumpP95=%.5f at=%.2f%n",role,count,worst,when);if(STRICT&&worst>.05)throw new AssertionError("mid-flight reversal discontinuity "+role+" "+worst);}
 public static void main(String[] args){System.out.println("role,event,dir,duration,peak,p95avg,activeMillis,jumpStart,jumpEnd,clipFraction,maxWidth,idleWidth,maxHeight,idleHeight,strokeOverflow");for(int role:new int[]{1,2,3,4,5,6,7,8,9,10,11,12,14,15,16,17,18,19,20,22}){if(role!=22)line(role,IconMotion265.PRESS,1);if(role==22||role==2||role==4||role==15||role==16||role==17||role==18||role==19||role==20){line(role,IconMotion265.STATE,1);line(role,IconMotion265.STATE,-1);}else line(role,IconMotion265.OPEN,1);if(role==1||role==5||role==6||role==7||role==9||role==11||role==12)line(role,IconMotion265.SUCCESS,1);}for(int role:new int[]{2,4,15,16,17,18,19,20,22})reversal(role);}
}'''
with tempfile.TemporaryDirectory(prefix='geometry-motion17-') as td:
 p=pathlib.Path(td);paths=[]
 for q,s in T.items():
  f=p/'src'/(q.replace('.','/')+'.java');f.parent.mkdir(parents=True,exist_ok=True);f.write_text('package '+q.rsplit('.',1)[0]+';\n'+s);paths.append(f)
 out=p/'classes';out.mkdir()
 subprocess.run(['java','-XX:-UsePerfData','-jar',str(ecj),'-nowarn','-source','1.8','-target','1.8','-classpath',class_path,'-d',str(out),*map(str,paths)],check=True)
 subprocess.run(['java','-XX:-UsePerfData',*(['-Dgeometry.strict=true'] if strict else []),'-classpath',str(out)+':'+class_path,'e.e.a.GeometryMotion17'],check=True)
