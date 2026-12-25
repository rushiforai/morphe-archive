package e.e.a;
import android.os.*;
import android.media.MediaPlayer;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.common.*;
import com.devbrackets.android.exomedia.core.ListenerMux;
import com.devbrackets.android.exomedia.core.api.VideoViewApi;
import com.devbrackets.android.exomedia.core.video.exo.*;
import com.devbrackets.android.exomedia.ui.widget.VideoView;
import java.lang.reflect.*;
/** Actual DEX projection (decoder/Android API boundaries only doubled). */
public class ClockProbe {
 static final sun.misc.Unsafe U=unsafe();
 static sun.misc.Unsafe unsafe(){try{Field f=sun.misc.Unsafe.class.getDeclaredField("theUnsafe");f.setAccessible(true);return (sun.misc.Unsafe)f.get(null);}catch(Exception e){throw new RuntimeException(e);}}
 static <T>T fresh(Class<T> c)throws Exception{return c.cast(U.allocateInstance(c));}
 static void put(Object o,String n,Object v)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);f.set(o,v);}
 static int checks,bugs;
 static boolean old;
 static void check(boolean v,String m){checks++;if(!v)throw new AssertionError(m);}
 static void expect(boolean v,String m){checks++;if(!v){if(!old)throw new AssertionError(m);bugs++;System.out.println("OLD FAIL "+m);}}
 static class Fake implements ExoPlayer {
  long pos=1000; float speed=1; int state=3,suppress=0; boolean intent=true,released=false;
  void thread(){if(Looper.myLooper()!=Looper.getMainLooper())throw new AssertionError("ExoPlayer off application Looper");}
  public boolean getPlayWhenReady(){thread();return intent;}
  public boolean isPlaying(){thread();return intent&&state==3&&suppress==0&&!released;}
  public long getCurrentPosition(){thread();return pos;}
  public long getDuration(){thread();return 60000;}
  public int getBufferedPercentage(){thread();return 80;}
  public PlaybackParameters getPlaybackParameters(){thread();return new PlaybackParameters(speed);}
  public Looper getApplicationLooper(){return Looper.getMainLooper();}
  public void pause(){thread();intent=false;}
  public void removeListener(Player.Listener l){}
  public void release(){released=true;intent=false;}
 }
 static class Rig {
  Fake fake=new Fake(); Media3VideoPlayer engine; n0 source; VideoView view; u texture; t surface;
  Rig(boolean surfaceMode)throws Exception{
   engine=fresh(Media3VideoPlayer.class);put(engine,"player",fake);put(engine,"listeners",new ListenerMux());put(engine,"main",new Handler());
   ExoVideoDelegate delegate=fresh(ExoVideoDelegate.class);delegate.media3Player=engine;
   VideoViewApi wrapper;
   if(surfaceMode){ExoSurfaceVideoView s=fresh(ExoSurfaceVideoView.class);s.delegate=delegate;wrapper=s;}
   else {ExoTextureVideoView s=fresh(ExoTextureVideoView.class);s.delegate=delegate;wrapper=s;}
   view=fresh(VideoView.class);view.videoViewImpl=wrapper;
   source=fresh(n0.class);source.a=view;
   texture=new u();texture.D=source;surface=new t();surface.E=source;
  }
  Object renderer(boolean mode){return mode?surface:texture;}
  void sample(){engine.getCurrentPosition();}
 }
 static void clock(boolean surface)throws Exception{
  for(float rate:new float[]{0.25f,1,1.5f,2,3})for(int state=1;state<=4;state++)for(int sup:new int[]{0,1,2})for(boolean intent:new boolean[]{false,true}){
   Rig r=new Rig(surface);r.fake.speed=rate;r.fake.state=state;r.fake.suppress=sup;r.fake.intent=intent; Object renderer=r.renderer(surface);
   boolean act=state==3&&sup==0&&intent;
   CommentClock$Sample a=CommentClock.capture(renderer,1000);
   check(a.position==1000,"initial "+a.position);
   check(r.source.c()==intent&&r.view.isPlaying()==intent&&r.engine.isPlaying()==intent,"transport preserved");
   CommentClock$Sample b=CommentClock.capture(renderer,1060);
   String name="surface="+surface+" rate="+rate+" state="+state+" suppression="+sup+" PWR="+intent;
   expect(b.playing==act,name+" actual flag");
   if(!act)expect(b.position==1000,name+" freeze="+b.position); else check(b.position>1000,name+" interpolate");
   expect(CommentClock.playing(renderer)==act,name+" playing API");
   SystemClock.now=1120;
   int pos=CommentClock.position(renderer);
   if(!act)expect(pos==1000,name+" position API "+pos);
   r.sample();
   Looper.worker=true;
   try{expect(CommentClock.playing(renderer)==act,name+" worker");
   check(r.engine.isPlaying()==intent,"worker transport");}finally{Looper.worker=false;}
  }
 }
 static void transitions()throws Exception{
  Rig r=new Rig(false); Object renderer=r.texture;
  r.fake.pos=7000; check(CommentClock.capture(renderer,1000).position==7000,"seek start");
  check(CommentClock.capture(renderer,1040).position>7000,"advance");
  r.fake.state=2;
  CommentClock$Sample s=CommentClock.capture(renderer,1060);expect(!s.playing&&s.position==7000,"buffer transition freezes");
  r.fake.state=3; r.fake.pos=7200;
  check(CommentClock.capture(renderer,1090).playing,"resume");
  r.fake.pos=2000;check(CommentClock.capture(renderer,1120).position==2000,"back seek resets");
  r.fake.pos=45000;check(CommentClock.capture(renderer,1150).position==45000,"forward seek resets");
  r.fake.speed=2;check(CommentClock.capture(renderer,1180).position==45000,"rate change resets");
  r.sample();r.engine.pauseForHandoff();
  Looper.worker=true;try{expect(!CommentClock.playing(renderer),"handoff pause worker clears before callback");}finally{Looper.worker=false;}
  r.fake.intent=true;r.sample();r.engine.release();
  Looper.worker=true;try{check(!CommentClock.playing(renderer),"release worker false");}finally{Looper.worker=false;}
 }
 static void fallback()throws Exception{
  n0 source=fresh(n0.class);source.b=new MediaPlayer();u renderer=new u();renderer.D=source;
  source.b.running=true;source.b.position=600;
  check(CommentClock.capture(renderer,1000).playing,"native start");check(CommentClock.capture(renderer,1040).position>600,"native interpolation unchanged");
  source.b.running=false;check(!CommentClock.playing(renderer)&&CommentClock.capture(renderer,1060).position==600,"native pause");
  renderer.D=null;check(!CommentClock.playing(renderer),"missing provider");
  Rig r=new Rig(false);r.view.videoViewImpl=new VideoViewApi(){public boolean isPlaying(){return true;}public long getCurrentPosition(){return 123;}public float getPlaybackSpeed(){return 1;}};
  check(CommentClock.playing(r.texture)&&CommentClock.capture(r.texture,1000).position==123,"other backend fallback");
 }
 public static void main(String[]a)throws Exception{
  old=a[0].equals("old");clock(false);clock(true);transitions();fallback();
  if(old&&bugs==0)throw new AssertionError("old should fail");
  System.out.println(a[0]+" checks="+checks+" old regressions="+bugs);
 }
}
