package e.e.a;
import android.content.Context;
import java.lang.management.ManagementFactory;
import java.util.Arrays;

/** Host-only applied-DEX comparison. Dummy preferences/cookies, no network or credentials. */
public class SessionObservationQA {
 static class CountingPrefs extends SessionRuntimeQA14.Prefs {
  int reads,flags;
  public synchronized String getString(String k,String d){if(k.equals("save_cookie"))reads++;return super.getString(k,d);}
  public synchronized boolean getBoolean(String k,boolean d){if(k.equals("nologin"))flags++;return super.getBoolean(k,d);}
 }
 static void eq(boolean b){if(!b)throw new AssertionError();}
 static void stable(Context c,String a,int n){for(int i=0;i<n;i++)eq(SessionCookies194.cookie(c,null).equals(a));}
 public static void main(String[]args){
  int exp=Integer.parseInt(args[0]);CountingPrefs p=new CountingPrefs();
  String a="user_session="+"a".repeat(128)+"; ", b="user_session="+"b".repeat(128)+"; ";
  Context c=new Context(p); p.set("nologin",false); p.set("save_cookie",a);
  eq(SessionCookies194.cookie(c,null).equals(a)); int builds=v0.restores;
  p.flags=p.reads=0; stable(c,a,100);
  int flags=p.flags,reads=p.reads,warmRestores=v0.restores-builds;
  if(exp>0)eq(flags==100*exp); if(args.length>1)eq(reads==100*Integer.parseInt(args[1]));
  eq(v0.restores==builds && v0.legacyCalls==0);
  // Calling read314 directly must still observe current credentials/settings.
  long oldEpoch=SessionCookies194.generation314(c);
  p.set("save_cookie", b);eq(SessionCookies194.read314().equals(b));
  long newEpoch=SessionCookies194.generation314(c);eq(oldEpoch!=newEpoch);
  SessionCookies194.status314(oldEpoch,401);eq(SessionCookies194.cookie(c,null).equals(b));
  p.set("save_cookie",null);eq(SessionCookies194.cookie(c,null).isEmpty());
  p.set("save_cookie",a);eq(SessionCookies194.cookie(c,null).equals(a));
  long same=SessionCookies194.generation314(c);
  p.set("save_cookie",new String(a));eq(SessionCookies194.cookie(c,null).equals(a));
  eq(same==SessionCookies194.generation314(c));
  p.set("nologin",null);eq(SessionCookies194.cookie(c,null).isEmpty());
  p.set("nologin",false);eq(SessionCookies194.cookie(c,null).equals(a));
  p.set("save_cookie", new String(a));eq(SessionCookies194.cookie(c,null).equals(a));
  SessionCookies194.status314(SessionCookies194.generation314(c),403);eq(SessionCookies194.read314().equals(a));
  SessionCookies194.status314(SessionCookies194.generation314(c),401);eq(SessionCookies194.read314().isEmpty());
  SessionCookies194.saveExplicit314(c,b);eq(SessionCookies194.cookie(c,null).equals(b));
  p.set("nologin",true);eq(SessionCookies194.cookie(c,null).isEmpty());
  p.set("nologin",false);eq(SessionCookies194.read314().equals(b));
  CountingPrefs p2=new CountingPrefs();p2.set("nologin",false);p2.set("save_cookie",new String(b));
  Context c2=new Context(p2);long ga=SessionCookies194.generation314(c);
  eq(SessionCookies194.cookie(c2,null).equals(b));eq(p2.flags>=1);
  eq(SessionCookies194.generation314(c2)!=ga);
  p2.set("save_cookie",a);eq(SessionCookies194.cookie(c2,null).equals(a));
  p2.set("nologin",true);eq(SessionCookies194.read314().isEmpty());
  eq(SessionCookies194.cookie(c,null).equals(b));
  ((nicoid.network238.SessionStore258)v0.b).expire();
  eq(SessionCookies194.cookie(c,null).isEmpty());
  SessionCookies194.saveExplicit314(c,b);
  stable(c,b,10000);
  com.sun.management.ThreadMXBean mx=(com.sun.management.ThreadMXBean)ManagementFactory.getThreadMXBean();
  int n=5000;long id=Thread.currentThread().getId(); long[] cpu=new long[7],mem=new long[7];
  for(int j=0;j<7;j++){long t=mx.getCurrentThreadCpuTime(),m=mx.getThreadAllocatedBytes(id);stable(c,b,n);cpu[j]=(mx.getCurrentThreadCpuTime()-t)/n;mem[j]=(mx.getThreadAllocatedBytes(id)-m)/n;}
  Arrays.sort(cpu);Arrays.sort(mem);
  System.out.println("cookie calls=100; nologinReads="+flags+" savedCookieReads="+reads+" warmRestores="+warmRestores+" legacyLogins="+v0.legacyCalls+"; perCallHostCPUmedianNs="+cpu[3]+" allocBytesMedian="+mem[3]);
 }
}
