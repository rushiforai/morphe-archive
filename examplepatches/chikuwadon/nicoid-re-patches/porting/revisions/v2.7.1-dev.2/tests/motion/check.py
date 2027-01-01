"""Test real compiled glyph & clock bytecode, against historical baseline and shared Android boundary.
Frames use Java2D, not physical-device rasterization or evidence of device FPS.
Usage: check.py <repository> <baseline-classes> <candidate-classes> <ECJ> <api-jar> <output>
"""
import runpy,sys,subprocess as sp
from pathlib import Path
repo,base,now,ecj,android,out=[Path(x).resolve() for x in sys.argv[1:]]
T=runpy.run_path(str(repo/'porting/revisions/v2.6.5-dev.17/tests/motion_menu.py'))['T']
del T['e.e.a.MotionMenuTest']
def extend(k,s):T[k]=T[k].rstrip()[:-1]+s+'}'
extend('android.view.View','public Object getTag(){return tag;} public Object tag; public boolean isPressed(){return false;} public android.graphics.drawable.Drawable getForeground(){return foreground;} public void setForegroundGravity(int g){} public interface OnLongClickListener{boolean onLongClick(View v);}')
extend('android.widget.ImageView','public android.graphics.drawable.Drawable art; public android.graphics.drawable.Drawable getDrawable(){return art;} public void setImageDrawable(android.graphics.drawable.Drawable d){if(art!=null)art.setCallback(null);art=d;}')
extend('android.widget.TextView','public android.graphics.drawable.Drawable[] compound=new android.graphics.drawable.Drawable[4]; public android.graphics.drawable.Drawable[] getCompoundDrawablesRelative(){return compound.clone();}public void setCompoundDrawablesRelative(android.graphics.drawable.Drawable a,android.graphics.drawable.Drawable b,android.graphics.drawable.Drawable c,android.graphics.drawable.Drawable d){if(compound[0]!=null)compound[0].setCallback(null);compound=new android.graphics.drawable.Drawable[]{a,b,c,d};}public void setText(CharSequence t){text=t;}')
T['android.widget.Button']='public class Button extends TextView{public Button(android.content.Context c){super(c);} public void setGravity(int g){}public void setMinimumWidth(int n){}public void setMinWidth(int n){}public void setMinHeight(int n){}public void setMinimumHeight(int n){}}'
T['android.widget.ImageButton']='public class ImageButton extends ImageView{public ImageButton(android.content.Context c){super(c);}}'
T['android.widget.CompoundButton']='public class CompoundButton extends Button{public CompoundButton(android.content.Context c){super(c);}}'
extend('android.animation.ValueAnimator','public static boolean allowed=true;public static boolean areAnimatorsEnabled(){return allowed;}')
extend('android.graphics.drawable.GradientDrawable','public GradientDrawable(){super(0);} public void setShape(int i){}public void setColor(int i){}')
extend('android.graphics.drawable.ColorDrawable','public int getColor(){return color;}')
extend('android.graphics.Color','public static int alpha(int c){return c>>>24;}')
extend('android.graphics.drawable.RippleDrawable','public int getNumberOfLayers(){return 1;}')
T['e.e.a.PanelUi']='class PanelUi{static int ink(android.content.Context c){return 0xff222222;}static int dp(android.content.Context c,int n){return n;}}'
T['e.e.a.PressFeedback']='class PressFeedback{static int neutral(android.content.Context c){return -1;}}'
T['e.e.a.MenuGlyphSegments265']='class MenuGlyphSegments265{static boolean draw(android.graphics.Canvas c,android.graphics.drawable.Drawable b,int r,float f,int d,int e,float a,float x,float y,float z,float m,float n){return false;}}'
T['e.e.a.MenuOutcome265']='class MenuOutcome265{static void commandReattach(android.view.View v){}}'
T['android.graphics.Path']='public class Path{public static int count; public java.awt.geom.Path2D.Float p=new java.awt.geom.Path2D.Float(); public Path(){count++;}public void moveTo(float x,float y){p.moveTo(x,y);}public void lineTo(float x,float y){p.lineTo(x,y);}public void close(){p.closePath();}}'
T['android.graphics.Paint']=T['android.graphics.Paint'].replace('Style{STROKE}','Style{STROKE,FILL}').replace('public void setStyle(Style s){}','public Style st=Style.STROKE;public void setStyle(Style s){st=s;}')
T['android.graphics.Canvas']="""public class Canvas{
 public final java.awt.image.BufferedImage img=new java.awt.image.BufferedImage(96,96,2);
 public java.awt.Graphics2D g=img.createGraphics();java.util.ArrayList<java.awt.Graphics2D> stack=new java.util.ArrayList<>();
 public Canvas(){g.scale(4,4);g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);g.setStroke(new java.awt.BasicStroke(2,1,1));g.setColor(java.awt.Color.WHITE);}
 public int save(){stack.add(g);g=(java.awt.Graphics2D)g.create();return stack.size();}public void restore(){g.dispose();g=stack.remove(stack.size()-1);}public void restoreToCount(int n){while(stack.size()>=n)restore();}
 public boolean clipRect(int l,int t,int r,int b){g.clipRect(l,t,r-l,b-t);return true;} public void translate(float x,float y){g.translate(x,y);}public void rotate(float a,float x,float y){g.rotate(Math.toRadians(a),x,y);}
 public void scale(float x,float y){g.scale(x,y);}public void scale(float x,float y,float a,float b){g.translate(a,b);g.scale(x,y);g.translate(-a,-b);}
 void shape(java.awt.Shape s,Paint p){if(p.st==Paint.Style.FILL)g.fill(s);else g.draw(s);}
 public void drawCircle(float x,float y,float r,Paint p){shape(new java.awt.geom.Ellipse2D.Float(x-r,y-r,2*r,2*r),p);}
 public void drawLine(float a,float b,float c,float d,Paint p){g.draw(new java.awt.geom.Line2D.Float(a,b,c,d));}
 public void drawRoundRect(float a,float b,float c,float d,float x,float y,Paint p){shape(new java.awt.geom.RoundRectangle2D.Float(a,b,c-a,d-b,2*x,2*y),p);}
 public void drawPath(Path path,Paint p){shape(path.p,p);} }"""
T['e.e.a.CoreCheck']="""import android.content.*;import android.widget.*;import android.view.*;import android.graphics.*;import android.graphics.drawable.*;import android.animation.*;import java.io.*;import javax.imageio.ImageIO;
public class CoreCheck{
 static void ck(boolean ok){if(!ok)throw new AssertionError();} static void draw(Drawable a,String name)throws Exception{Canvas c=new Canvas();a.draw(c);ImageIO.write(c.img,"png",new File(dir,name+".png"));java.security.MessageDigest md=java.security.MessageDigest.getInstance("SHA-256");for(int pix:c.img.getRGB(0,0,96,96,null,0,96)){md.update((byte)(pix>>>24));md.update((byte)(pix>>>16));md.update((byte)(pix>>>8));md.update((byte)pix);}java.nio.file.Files.write(new File(dir,name+".argb.sha256").toPath(),md.digest());}
 static File dir;public static void main(String[]args)throws Exception{dir=new File(args[0]);dir.mkdirs();Context c=new Context();int i=0,count=Path.count;
 for(String sym:new String[]{"⌕","⋮","sort","down","up","×","✓","−","trash","bookmark","video","▶","+"}){
 Button b=new Button(c);ControlChrome270.iconButton(b,sym);Drawable icon=b.getForeground();ck(icon!=null);Drawable originalBg=b.getBackground();int at=Path.count;
 draw(icon,i+"-0");int starts=ValueAnimator.starts;icon.setState(new int[]{16842910,16842919});ck(ValueAnimator.starts==starts+1);icon.setState(new int[]{16842910,16842919});ck(ValueAnimator.starts==starts+1);
 for(float t:new float[]{.18f,.44f,.73f,1}){ValueAnimator.last.tick(t);draw(icon,i+"-"+Math.round(t*100));}ck(originalBg==b.getBackground());System.out.println(i+" drawPathAllocs="+(Path.count-at));i++;
 }if(args.length==1)return;
 ImageButton nativeB=new ImageButton(c);Drawable raw=new Drawable();raw.setBounds(0,0,24,24);nativeB.setImageDrawable(raw);ck(ControlChrome270.nativeIcon(nativeB));Drawable first=nativeB.getDrawable(),bg=nativeB.getBackground();ck(raw.callback==first);ck(ControlChrome270.bindImage(nativeB,34));ck(nativeB.getDrawable()==first&&IconMotion265.boundRole(nativeB)==34);ck(ControlChrome270.nativeIcon(nativeB)&&nativeB.getBackground()==bg);
 IconMotion265.pulse(nativeB,34,0);ValueAnimator.last.tick(.2f);ck(ValueAnimator.last.started);nativeB.setImageDrawable(new Drawable());ck(ControlChrome270.nativeIcon(nativeB));ck(!ValueAnimator.last.started&&IconMotion265.boundRole(nativeB)==33);
 IconMotion265.pulse(nativeB,33,0);ValueAnimator.allowed=false;ValueAnimator.last.tick(.7f);ck(!ValueAnimator.last.started);ValueAnimator.allowed=true;IconMotion265.pulse(nativeB,33,0);nativeB.attach(false);ck(!ValueAnimator.last.started);nativeB.attach(true);
 ImageView special=new ImageView(c);special.setImageDrawable(IconMotion265.wrap(special,new Drawable(),19));ck(!ControlChrome270.bindImage(special,34)&&IconMotion265.boundRole(special)==19);
 TextView text=new TextView(c);Drawable tail=new Drawable(),a=new Drawable();text.setText("label");text.setCompoundDrawablesRelative(a,null,tail,null);ck(ControlChrome270.bindStart(text,34));ck(text.getCompoundDrawablesRelative()[2]==tail&&text.getText().equals("label")&&a.callback==text.getCompoundDrawablesRelative()[0]);
 ck(!ControlChrome270.bindStart(new CompoundButton(c),38));
 Button arrow=new Button(c);ControlChrome270.glyph(arrow,"down");IconMotion265.baseline(arrow,37,0);ControlChrome270.glyph(arrow,"up");IconMotion265.state(arrow,37,1);ValueAnimator.last.tick(.44f);float pivot=IconMotion265.fraction(arrow,37,1);ck(pivot>0&&pivot<1);ControlChrome270.glyph(arrow,"down");IconMotion265.state(arrow,37,0);ck(Math.abs(pivot-IconMotion265.fraction(arrow,37,0))<.001);ValueAnimator.last.tick(1);ck(IconMotion265.fraction(arrow,37,0)==0);
 System.out.println("PASS native idempotence/ownership, duplicate press, compound trailing art, checkbox exclusion, explicit rebind/reset, reduced-motion midrun, detach & disclosure reversal");}}"""
out.mkdir(exist_ok=True,parents=True);files=[]
for k,s in T.items():
 f=out/'src'/(k.replace('.','/')+'.java');f.parent.mkdir(parents=True,exist_ok=True);f.write_text('package '+k.rsplit('.',1)[0]+';\n'+s);files.append(str(f))
dst=out/'classes';dst.mkdir(exist_ok=True)
sp.run(['java','-jar',str(ecj),'-8','-nowarn','-proc:none','-cp',str(now)+':'+str(android),'-d',str(dst),*files],check=True)
for key,cp,extra in [('base',base,[]),('new',now,['checks'])]:
 res=sp.run(['java','-Djava.awt.headless=true','-cp',':'.join(map(str,[dst,cp,android])),'e.e.a.CoreCheck',str(out/key),*extra],check=True,capture_output=True,text=True)
 print(key,res.stdout,sep='\n')
# Compare hashed uncompressed ARGB pixels generated by the identical JVM, not PNG metadata.
changed=0
for i in range(13):
 def pixels(k,t):return (out/k/(str(i)+'-'+str(t)+'.argb.sha256')).read_bytes()
 rest=pixels('base',0);new=pixels('new',0)
 assert rest==new,('rest',i)
 assert new==pixels('new',100),('end',i)
 for t in [18,44,73]:
  assert new!=pixels('new',t),('still',i,t)
  changed+=pixels('base',t)!=pixels('new',t)
assert changed>=36,changed
print('PASS 13 roles: identical resting pixels, identical final pixels; all 39 interior frames move; vs baseline interior frames changed',changed)
