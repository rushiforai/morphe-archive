package e.e.a;
import android.content.Intent;import android.widget.FrameLayout;import android.preference.PreferenceManager;import android.graphics.Rect;import com.sauzask.nicoid.*;import com.devbrackets.android.exomedia.listener.OnPreparedListener;
public class MiniProbe {
 static int n;static void check(boolean v){n++;if(!v)throw new AssertionError("case "+n);}
 static void run(NicoidPopupViewService s)throws Exception{((OnPreparedListener)Class.forName("com.sauzask.nicoid.NicoidPopupViewService$c").getConstructors()[0].newInstance(s)).onPrepared();}
 static Intent intent(String url,boolean state){Intent i=new Intent();i.m.put("url",url);i.m.put("isBackgroundPlay",true);i.m.put(MiniPolicy263.EXTRA,state);return i;}
 static VideoMiniPlayer$Placement fresh()throws Exception{java.lang.reflect.Constructor<?> c=Class.forName("e.e.a.VideoMiniPlayer$Placement").getDeclaredConstructors()[0];for(java.lang.reflect.Constructor<?> x:c.getDeclaringClass().getDeclaredConstructors())if(x.getParameterCount()==0)c=x;c.setAccessible(true);return (VideoMiniPlayer$Placement)c.newInstance();}
 public static void main(String[] args)throws Exception {
  NicoidPopupViewService s=new NicoidPopupViewService();
  for(String id:new String[]{"sm9","https://www.nicovideo.jp/watch/sm9?from=1","https://www.nicovideo.jp/shorts/sm9"}){
   s.e.starts=0;s.e.playing=false;Intent i=intent(id,true);MiniPolicy263.record(i,s.e);MiniPolicy263.enter(s,i);run(s);
   check(s.e.starts==0);s.c.run.run();check(s.e.starts==0&&s.e.position==12345);
   s.e.start();check(s.e.starts==1&&s.e.playing);s.e.playing=false;
   MiniPolicy263.enter(s,intent("sm9",true));run(s);check(s.e.playing);
   s.e.playing=false;s.c.run.run();check(!s.e.playing);
   Intent plain=new Intent();plain.m.put("url","sm9");MiniPolicy263.enter(s,plain);run(s);check(s.e.playing);
   NicoidPopupViewService other=new NicoidPopupViewService();MiniPolicy263.enter(s,i);run(other);check(other.e.playing);
  }
  // Exercise actual Media3VideoPlayer.mayContinue263 bytecode for IDLE/BUFFERING/READY/ENDED and focus.
  java.lang.reflect.Field uf=Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");uf.setAccessible(true);Object unsafe=uf.get(null);
  Media3VideoPlayer engine=(Media3VideoPlayer)unsafe.getClass().getMethod("allocateInstance",Class.class).invoke(unsafe,Media3VideoPlayer.class);
  java.lang.reflect.Field pf=engine.getClass().getDeclaredField("player");pf.setAccessible(true);int[] state={1,0};boolean[] req={false};
  androidx.media3.exoplayer.ExoPlayer exo=new androidx.media3.exoplayer.ExoPlayer(){public int getPlaybackState(){return state[0];}public int getPlaybackSuppressionReason(){return state[1];}public boolean getPlayWhenReady(){return req[0];}};
  pf.set(engine,exo);Dev139.testEngine=engine;
  for(int st=1;st<=4;st++)for(int sup=0;sup<=1;sup++)for(boolean play:new boolean[]{false,true}){
     state[0]=st;state[1]=sup;req[0]=play;boolean expect=(st==2||st==3)&&sup==0&&play;
     Object token=new Object();check(MiniPolicy263.capture(token,s.e)==expect);
     check(MiniPolicy263.commit(token,s.e)==expect);
     req[0]=false;check(!MiniPolicy263.commit(token,s.e));
  }
  Dev139.testEngine=null;
  FrameLayout parent=new FrameLayout(),p=new FrameLayout();p.par=parent;VideoMiniPlayer$Placement g=fresh();
  MiniGeometry263.restore(p,g);check(g.widthDp==196&&Float.isNaN(g.x));
  Rect r=MiniGeometry263.geometry(p,g,0.5625f,0,0,0,0);check(r.left==192&&r.top==522);
  MiniGeometry263.geometry(p,g,.5625f,235,34,91,2);MiniGeometry263.flush();VideoMiniPlayer$Placement g2=fresh();MiniGeometry263.restore(p,g2);check(g2.widthDp==235);
  Rect restored=MiniGeometry263.geometry(p,g2,.5625f,0,0,0,0);check(restored.left==34&&restored.top==91);
  PreferenceManager.P.m.put(MiniGeometry263.KEY,false);VideoMiniPlayer$Placement off=fresh();MiniGeometry263.restore(p,off);check(off.widthDp==196&&Float.isNaN(off.x));MiniGeometry263.geometry(p,off,.5625f,299,10,10,2);MiniGeometry263.restore(p,off);check(off.widthDp==299);MiniGeometry263.flush();
  PreferenceManager.P.m.put(MiniGeometry263.KEY,true);MiniGeometry263.restore(p,off);check(off.widthDp==235&&off.x==g2.x);
  for(int sdk:new int[]{19,22,23,28})for(int width:new int[]{150,430,732,1240})for(int height:new int[]{72,250,905})for(float ratio:new float[]{.5625f,1.778f,Float.NaN}){
    android.os.Build.VERSION.SDK_INT=sdk;parent.w=width;parent.h=height;parent.visible.set(0,0,width,height);parent.pl=5;parent.pr=5;parent.in.in=new int[]{9,7,10,13};
    Rect z=MiniGeometry263.geometry(p,g2,ratio,0,0,0,0);check(z!=null&&z.left>=5&&z.top>=0&&z.right<=width-5&&z.bottom<=height);
    if(sdk>=23)check(z.left>=9&&z.top>=7&&z.right<=width-10&&z.bottom<=height-13);
    check(g2.widthDp==235);
  }
  parent.w=400;parent.h=80;parent.visible.set(0,0,400,80);parent.in.in=new int[]{0,0,0,0};VideoMiniPlayer$Placement narrow=fresh();MiniGeometry263.geometry(p,narrow,1f,500,33,0,2);MiniGeometry263.flush();
  VideoMiniPlayer$Placement after=fresh();MiniGeometry263.restore(p,after);check(after.widthDp==80&&!Float.isNaN(after.x)&&!Float.isNaN(after.y));
  parent.visible.set(800,900,1200,998);check(MiniGeometry263.geometry(p,g2,1f,0,0,0,0)==null);parent.visible.set(0,0,400,80);parent.in.in=new int[]{410,0,0,0};check(MiniGeometry263.geometry(p,g2,1f,0,0,0,0)==null);
  PreferenceManager.P.m.put(MiniGeometry263.W,"wrong");VideoMiniPlayer$Placement bad=fresh();MiniGeometry263.restore(p,bad);check(bad.widthDp==196&&Float.isNaN(bad.x));
  java.util.Map<String,String> types=new java.util.HashMap<>();MiniGeometry263.register(types);check(types.size()==4&&"boolean".equals(types.get(MiniGeometry263.KEY)));
  System.out.println("NEW: actual DEX prepared and retry with paused/explicit start/playing/source change; persisted geometry, switches and window/SDK cases: "+n+" assertions.");
 }
}
