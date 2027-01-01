package e.e.a;
import android.view.*;import android.os.*;import android.app.Activity;import android.preference.PreferenceManager;
import java.lang.reflect.*;import java.util.*;
public class Harness{
 static boolean fix;static int checks;static long nowNs=500000000000L;
 static void eq(boolean b,String s){checks++;if(!b)throw new AssertionError(s);}
 static class CastChormecastSenderService extends Activity{}
 static long period(TextureView v)throws Exception{Field f=CommentFrames.class.getDeclaredField("ACTIVE");f.setAccessible(true);Object x=((Map)f.get(null)).get(v);Field p=CommentFrames.class.getDeclaredField("periodNs");p.setAccessible(true);return p.getLong(x);}
 static void start(TextureView v,int[] draws)throws Exception{CommentFrames.start(v,()->draws[0]++,CommentMotion.fps(v));Handler.drain();}
 static void variants(Activity act)throws Exception{
  int grids=0,bursts=0;double maxErr=0;long[] samples={0,0,0};
  for(double hz:new double[]{59.94,60,90,119.88,120,144,165,240})for(int rate:new int[]{25,30,60,90,120,0}){
   TextureView v=new TextureView(act);v.display.rate=(float)hz;PreferenceManager.value=""+rate;List<Long> issued=new ArrayList<>();final long[] stamp={0};CommentFrames.start(v,()->issued.add(stamp[0]),CommentMotion.fps(v));Handler.drain();
   int count=(int)Math.round(hz*4);for(int i=0;i<count;i++){stamp[0]=nowNs+Math.round(i*1e9/hz);Choreographer.tick(stamp[0]);}
   double amt=Math.abs(issued.size()-Math.min(hz,rate==0?hz:rate)*4);eq(amt<=2,"4s cadence");maxErr=Math.max(maxErr,amt);
   List<Long> delta=new ArrayList<>();for(int i=1;i<issued.size();i++){long z=issued.get(i)-issued.get(i-1);eq(z>0,"distinct eligible vsync");delta.add(z);}Collections.sort(delta);
   if(hz==90 && rate==60){for(int i=0;i<3;i++)samples[i]=delta.get((int)Math.ceil((i==0?.5:i==1?.95:.99)*delta.size())-1);}
   v.display.rate=60;for(int i=0;i<240;i++){if(i%17==0||i%57>=48)continue;long t=nowNs+4_000_000_000L+Math.round(i*1e9/60);stamp[0]=t;int prior=issued.size();Choreographer.tick(t);eq(issued.size()-prior<=1 && Choreographer.pending()==1,"VRR interrupted: do not replay backlog");bursts++;}
   CommentFrames.stop(v);nowNs+=9_000_000_000L;grids++;
  }
  TextureView v=new TextureView(act);PreferenceManager.value="25";int[] n={0};start(v,n);Choreographer.tick(nowNs);int q=n[0];Choreographer.tick(nowNs+39_499_999);eq(q==n[0],"outside 500us early tolerance");Choreographer.tick(nowNs+39_500_000);eq(q+1==n[0],"at 500us tolerance");
  Choreographer.tick(nowNs+18_000_000_000_000L);eq(q+2==n[0],"long gap no burst");CommentFrames.stop(v);nowNs+=18_001_000_000_000L;
  System.out.println("Actual scheduler "+grids+" cadence grids; max four-second difference="+maxErr+" callbacks; 90Hz/60 p50,p95,p99(ns)="+Arrays.toString(samples)+"; missed-VSync and 60Hz switch, one callback max, n="+bursts);
 }
 static void beat(View v,boolean active){CommentRate221.pulse(v,SystemClock.now,active);}
 static void drain(boolean reverse){if(reverse)Handler.reverse();Handler.drain();}
 public static void main(String[] argv)throws Exception{fix=Boolean.parseBoolean(argv[0]);Activity act=new Activity();TextureView a=new TextureView(act);a.display.rate=120;
 Method init=CommentStyle.class.getDeclaredMethod("initialize",android.content.Context.class);init.setAccessible(true);init.invoke(null,act);init.invoke(null,act);eq(PreferenceManager.listeners.size()==1,"one existing style listener");
 // Actual compiled scheduler, Android preference notifications only, deterministic Choreographer callbacks
 int[] drawn={0};PreferenceManager.value="25";start(a,drawn);
 List<Long> seq=new ArrayList<>();for(String s:new String[]{"25","120","60","0","60","60"}){PreferenceManager.change(s);Handler.drain();long expected=s.equals("0")?0:1000000000L/Integer.parseInt(s);long actual=period(a);seq.add(actual);eq(actual==(fix?expected:40000000L),"same texture "+s+" period "+actual);int before=drawn[0];for(int j=0;j<240;j++){nowNs+=8333333L;Choreographer.tick(nowNs);eq(Choreographer.pending()==1,"one callback");}int count=drawn[0]-before;eq(Math.abs(count-(fix?2*(expected==0?120:Integer.parseInt(s)):50))<=1,"draw count "+s+"="+count);}
 System.out.println("same TextureView period(ns): "+seq);
 Choreographer.FrameCallback prior=Choreographer.first();CommentFrames.stop(a);eq(Choreographer.pending()==0 && PreferenceManager.listeners.size()==1,"stop");
 start(a,drawn);eq(period(a)==16666666,"recreate");int before=drawn[0];prior.doFrame(nowNs+1);eq(before==drawn[0] && Choreographer.pending()==1,"stale callback");CommentFrames.stop(a);
 int rates=0;for(double hz:new double[]{59.94,60,90,119.88,120,144,165,240})for(int rate:new int[]{25,30,60,90,120,0}){TextureView v=new TextureView(act);v.display.rate=(float)hz;PreferenceManager.value=""+rate;int[] nn={0};start(v,nn);for(int i=0;i<(int)Math.round(hz*8);i++){Choreographer.tick(nowNs+Math.round(i*1e9/hz));}double exp=(rate==0?hz:Math.min(hz,rate))*8;eq(Math.abs(nn[0]-exp)<=2,"actual callback counts "+hz+" "+rate+" "+nn[0]+" exp "+exp);CommentFrames.stop(v);nowNs+=9_000_000_000L;rates++;}
 // Real CommentRate221/request + Surface and window owner paths, not a stubbed CommentDisplay
 for(int api:new int[]{26,27,28,29,30,31,32,33,34,35,36,37}){Build.VERSION.SDK_INT=api;TextureView p=new TextureView(act),q=new TextureView(act);WindowManager.LayoutParams attrs=act.w.getAttributes();attrs.preferredDisplayModeId=0;attrs.preferredRefreshRate=0;SystemClock.now+=3000;
 CommentDisplay.request(p,120);beat(p,true);CommentDisplay.request(p,25);CommentDisplay.request(p,90);drain(true);eq(attrs.preferredDisplayModeId==90,"latest intent "+api);if(api>=30)eq(p.t.hint==90 && p.t.releases==1,"Surface "+api);
 SystemClock.now+=3000;CommentDisplay.request(q,120);beat(q,true);p.attached=false;drain(true);eq(attrs.preferredDisplayModeId==120,"old owner release "+api);
 attrs.preferredDisplayModeId=11;attrs.preferredRefreshRate=72;q.attached=false;SystemClock.now+=3000;drain(false);eq(attrs.preferredDisplayModeId==11 && attrs.preferredRefreshRate==72,"external changed field retained");}
 System.out.println("48 fixed/unlimited x Hz; 12 API branch simulations, ownership and release checks");
 // Foreign-owned Window preferences. Record actual behavior rather than treating it as user cause.
 Build.VERSION.SDK_INT=37;act.w.getAttributes().preferredDisplayModeId=3;act.w.getAttributes().preferredRefreshRate=48;TextureView ext=new TextureView(act);SystemClock.now+=3000;CommentDisplay.request(ext,60);beat(ext,true);drain(false);
 System.out.println("Foreign 3/48 + request60 -> Window="+act.w.getAttributes().preferredDisplayModeId+"/"+act.w.getAttributes().preferredRefreshRate);
 eq((fix?3:0)==act.w.getAttributes().preferredDisplayModeId && (fix?48f:0f)==act.w.getAttributes().preferredRefreshRate,"respect foreign preexisting default");
 {Activity b=new Activity();TextureView x=new TextureView(b);x.display.rate=120;SystemClock.now+=3000;CommentDisplay.request(x,120);beat(x,true);drain(false);eq(x.t.hint==120,"first surface");int writes=b.w.writes;android.graphics.SurfaceTexture old=x.t;x.t=new android.graphics.SurfaceTexture();CommentDisplay.request(x,120);SystemClock.now+=2100;beat(x,true);drain(false);eq(x.t.hint==(fix?120:-1),"same view + new Texture old/new="+x.t.hint);eq(b.w.writes==writes,"no duplicate window acquisition");System.out.println("New Surface on same View, same requested 120: "+x.t.hint);}
 {Activity b=new Activity();b.w.getAttributes().preferredDisplayModeId=7;b.w.getAttributes().preferredRefreshRate=72;TextureView x=new TextureView(b);SystemClock.now+=3000;CommentDisplay.request(x,120);beat(x,true);drain(false);if(fix)eq(b.w.getAttributes().preferredDisplayModeId==7 && b.w.getAttributes().preferredRefreshRate==72 && x.t.hint==120,"foreign window retained on high target");}
 {Activity b=new Activity();TextureView x=new TextureView(b);SystemClock.now+=3000;CommentDisplay.request(x,90);CommentDisplay.request(x,25);CommentDisplay.request(x,90);beat(x,true);drain(true);eq(x.t.hint==90,"A-B-A");x.visible=false;SystemClock.now+=3000;drain(false);eq(b.w.getAttributes().preferredDisplayModeId==0,"hidden release");}
 {Activity b=new Activity();TextureView x=new TextureView(b);x.display.modes=new Display.Mode[]{new Display.Mode(60)};SystemClock.now+=3000;CommentDisplay.request(x,120);beat(x,true);drain(false);eq(b.w.getAttributes().preferredDisplayModeId==0 && x.t.hint==120,"no matching mode no forced mode");x.t.throwing=true;int released=x.t.releases;CommentDisplay.request(x,25);SystemClock.now+=2010;beat(x,true);drain(false);eq(x.t.releases>released,"temporary Surface released even if platform throws");x.t=null;CommentDisplay.request(x,90);SystemClock.now+=2010;beat(x,true);drain(false);eq(b.w.getAttributes().preferredDisplayModeId==0,"surface invalid no crash or foreign write");}
 {TextureView x=new TextureView(new CastChormecastSenderService()), y=new TextureView(new Activity());PreferenceManager.cast=true;PreferenceManager.value="120";start(x,new int[1]);start(y,new int[1]);eq(period(x)==33333333 && period(y)==8333333,"simultaneous Cast and local");PreferenceManager.cast=false;for(android.content.SharedPreferences.OnSharedPreferenceChangeListener l:PreferenceManager.listeners)l.onSharedPreferenceChanged(PreferenceManager.prefs,"comment_cast_min");eq(period(x)==(fix?8333333:33333333) && period(y)==8333333,"change Cast cap live");PreferenceManager.change("0");eq(period(x)==(fix?0:33333333) && period(y)==(fix?0:8333333),"simultaneous unrestricted");CommentFrames.stop(x);CommentFrames.stop(y);PreferenceManager.cast=true;}
 String[] vals={null,"","junk","-1","00","15","999","25","30","60","90","120","0"};
 int[] expected={60,60,60,1,1,15,120,25,30,60,90,120,0};for(int i=0;i<vals.length;i++){String s=vals[i];PreferenceManager.value=s;eq(CommentMotion.fps(a)==expected[i] && CommentMotion.surfaceFps(a)==expected[i],"effective saved FPS "+s);System.out.print(String.valueOf(s)+":"+CommentMotion.fps(a)+" ");}PreferenceManager.value=Integer.valueOf(90);System.out.println("typed int:"+CommentMotion.fps(a));
 {TextureView x=new TextureView(new CastChormecastSenderService());PreferenceManager.cast=true;for(Object val:new Object[]{"junk",Integer.valueOf(90),"",null,"25","30","60","90","120","0","-1","00","15","999"}){PreferenceManager.value=val;int boot=CommentMotion.fps(x),hot=CommentMotion.surfaceFps(x);boolean bad=val instanceof Integer||"junk".equals(val)||"".equals(val);eq(boot==(bad&&!fix?60:hot),"consistent malformed Cast handling "+val);eq(hot<=30,"Cast low-load preserved");}}
 int ctorCases=0;
 for(Class<?> cls:new Class<?>[]{e.e.a.t.class,e.e.a.u.class})for(Object val:new Object[]{null,"25","30","60","90","120","0","-1","00","15","999","junk","",Integer.valueOf(60)}){
  PreferenceManager.value=val;int expectedCtor=(val==null?60:val instanceof Integer?60:("junk".equals(val)||"".equals(val))?60:Integer.parseInt((String)val));
  boolean malformed="junk".equals(val)||"".equals(val)||val instanceof Integer;
  try{Object obj=cls.getConstructor(android.content.Context.class,Float.class,v.class).newInstance(act,Float.valueOf(1),null);
   int raw=cls.getField("a").getInt(obj);int co=CommentMotion.configuredFps(PreferenceManager.prefs);eq((!malformed||fix)&&raw==(fix?co:expectedCtor),"native constructor "+cls+" value="+val+" actual="+raw);}
  catch(InvocationTargetException ex){Throwable cause=ex.getCause();if(fix||!malformed||!(cause instanceof NumberFormatException||cause instanceof ClassCastException))throw ex;}
  ctorCases++;
 }
 System.out.println("Actual native constructors: 2 x 14 (+ non-FPS initialization); corrupted type/text "+(fix?"fallback preserved without writes":"pre-fix throws observed")+", n="+ctorCases);
 variants(act);
 System.out.println("PASS checks="+checks+" actual DEX instructions, controlled Android boundaries; no device FPS/energy claim");}
}
