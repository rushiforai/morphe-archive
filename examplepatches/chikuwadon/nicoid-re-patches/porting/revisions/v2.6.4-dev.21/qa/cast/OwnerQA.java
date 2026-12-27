import com.google.android.gms.cast.framework.*;
import app.nicoid.castmigration.NicoidCastSession;
import app.nicoid.castmigration.NicoidCastSession$Listener;
public final class OwnerQA {
 static int n;
 static void check(boolean b,String m){n++;if(!b)throw new AssertionError(m);}
 static class Trace implements NicoidCastSession$Listener {
  int ready, messages, ended, errors; public void onError(Exception e){errors++;} public void onEnded(int status){ended++;} public void onSuspended(int status){} public void onMessage(String s){messages++;} public void onReady(String id){ready++;}
 }
 static CastSession newS(String name){CastSession s=new CastSession();s.name=name;return s;}
 public static void main(String[] args)throws Exception{boolean fixed="fixed".equals(args[0]);for(boolean preResume:new boolean[]{false,true})for(boolean readyResume:new boolean[]{false,true})for(boolean missedPreStart:new boolean[]{false,true}){
  CastSession a=newS("A"),b=newS("B"),c=newS("C");SessionManager m=new SessionManager();Trace l=new Trace();NicoidCastSession s=new NicoidCastSession(m,l);m.current=b;s.start(true);
  check(b.add==1&&l.ready==1,"initial");
  if(preResume)s.onSessionResuming(a,"");else s.onSessionStarting(a);
  check(b.rm==0&&b.cb!=null,"stale pre-start detached active B"); if(readyResume)s.onSessionResumed(a,false);else s.onSessionStarted(a,"");
  check(a.add==0&&l.ready==1&&b.rm==0,"stale ready A");
  if(!missedPreStart){if(preResume)s.onSessionResuming(c,"");else s.onSessionStarting(c);}
  check(b.cb!=null,"legitimate not-yet-current C detached B");m.current=c;
  s.disconnect();check(m.disconnect==0,"old owner disconnected current C");
  if(readyResume)s.onSessionResumed(c,false);else s.onSessionStarted(c,"");
  check(c.add==1&&b.rm==1&&l.ready==2,"current C never attached");
  s.onSessionStarted(c,"");s.onSessionResumed(c,true);check(c.add==1&&b.rm==1&&l.ready==2,"duplicate ready");
  s.onSessionEnded(a,0);s.onSessionEnded(b,0);check(c.cb!=null&&l.ended==0,"stale terminal");
  s.disconnect();check(m.disconnect==1,"disconnect current owner");s.close();s.close();check(c.rm==1&&m.stop==1,"close twice");
  s.onSessionStarted(c,"");check(c.add==1&&c.cb==null,"callbacks after close");
 }

 for(boolean midStart:new boolean[]{false,true})for(boolean connected:new boolean[]{false,true})for(boolean absent:new boolean[]{false,true}){
   CastSession b=newS("already attached"),c=newS("new selected route");
   SessionManager m=new SessionManager();Trace l=new Trace();NicoidCastSession s=new NicoidCastSession(m,l);
   m.current=b;s.start(true);check(s.send("initial")&&s.setVolume(.25),"initial operations");
   check(b.sends==1&&b.volumes==1&&.25==b.volume&&"urn:x-cast:com.sauzask.nicoid".equals(b.sentNamespace),"initial actual recipient");
   if(midStart)s.onSessionStarting(c);check(s.send("pre-selection"),"B still manager current");
   b.connected=connected;m.current=absent?null:c;
   boolean sent=s.send("test"), volume=s.setVolume(2.0);
   boolean expected=!fixed&&connected;
   check(sent==expected&&volume==expected,"transient mismatch commands: fixed="+fixed+" connected="+connected);
   check(b.sends==(expected?3:2)&&b.volumes==(expected?2:1),"stale B receipt count");
   check(c.sends==0&&c.volumes==0&&m.disconnect==0,"no redirect/error/disconnect of C");
   m.current=c;s.onSessionStarted(c,"");check(s.send("resume")&&s.setVolume(2.0)&&c.volume==1,"real C receives and clamps normally");
   check(s.setVolume(-.5)&&c.volume==0,"lower clamp");
   boolean bad=false;try{s.setVolume(Double.NaN);}catch(IllegalArgumentException ok){bad=true;}check(bad,"reject nonfinite");
   c.connected=false;check(!s.send("offline")&&!s.setVolume(.5),"disconnected no operation");
   s.close();check(!s.send("closed")&&!s.setVolume(.5),"closed no operation");
 }
 System.out.println("Independent Cast owner changes: "+n+" assertions; stale start/resume, stale ready, replacement while manager old, missed pre-start, duplicate ready, close and late callbacks");}
}
