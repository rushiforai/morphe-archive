package e.e.a;
import java.io.*;
import java.lang.reflect.Method;
import java.net.*;
import java.util.*;
public final class CachePressure17 {
 static final long TTL=30_000_000_000L,S=1_000_000_000L;static int checks,reads;
 static final byte[] M="<meta name=\"server-response\" content=\"x\">".getBytes(java.nio.charset.StandardCharsets.UTF_8);
 static void ok(boolean v,String m){checks++;if(!v)throw new AssertionError(m);}
 static class C extends HttpURLConnection {
   byte[] body;
   C(String id,byte[] bytes)throws Exception{super(new URL("https://example.invalid/"+id));body=bytes;}
   public void connect(){}public boolean usingProxy(){return false;}public void disconnect(){}
   public InputStream getInputStream(){reads++;return new ByteArrayInputStream(body);}
 }
 static String key(C c)throws Exception{Method m=PageCache.class.getDeclaredMethod("key",HttpURLConnection.class);m.setAccessible(true);return(String)m.invoke(null,c);}
 static byte[] read(C c)throws Exception{try(InputStream in=PageCache.input(c)){return in.readAllBytes();}}
 static void pressure(boolean next,boolean disk,boolean byBytes)throws Exception{
  PageCache.refresh(); long g=PageCache.epoch251(),n=System.nanoTime(),o=n-TTL-S,l=n-10*S;int k=byBytes?3:11;
  C original=new C("still-live",M), incoming=new C("incoming",M);
  byte[] oldBytes=new byte[byBytes?2<<20:12],liveBytes=new byte[byBytes?2<<20:M.length];System.arraycopy(M,0,liveBytes,0,M.length);
  for(int i=0;i<k;i++) PageCache.save("old"+i,oldBytes,o,g);
  PageCache.save(key(original),liveBytes,l,g);
  for(int i=0;i<k;i++)ok(PageCache.lookup("old"+i,o+1)==oldBytes,"fixture lru ordering");
  TabMotion241.fixtureAge=disk?20*S:0;
  try {ok(Arrays.equals(M,read(incoming)),"incoming bytes");}finally{TabMotion241.fixtureAge=0;}
  reads=0; byte[] result=read(original);ok(reads==(next?0:1),"old live reloads="+reads+" expected "+next);
  ok(Arrays.equals(result,next?liveBytes:M),"independent original identity");
  ok(PageCache.lookup(key(incoming),n+(disk?12:31)*S)==null,"disk TTL not renewed");
  System.out.println((byBytes?"byte":"count")+"/"+(disk?"disk":"fresh")+" live page source calls="+reads);
 }
 static void edges(boolean next)throws Exception{
  final long n=100_000_000_000L;
  for(int ext=0;ext<2;ext++){
   PageCache.refresh();long g=PageCache.epoch251();byte[] d={1};
   PageCache.save("early",d,n,g);for(int i=0;i<11;i++)PageCache.save("live"+i,d,n+TTL-10,g);
   PageCache.lookup("early",n+TTL-2); PageCache.save("new",d,n+TTL-1+ext,g);
   ok((PageCache.lookup("live0",n+TTL-1+ext)!=null)==(next&&ext==1),"TTL-1/exact threshold");
   ok((PageCache.lookup("early",n+TTL-1+ext)!=null)==(ext==0),"expiry threshold identity");
  }
  for(int extra:new int[]{0,1}){
   PageCache.refresh(); byte[] big=new byte[(2<<20)+extra];System.arraycopy(M,0,big,big.length-M.length,M.length);C c=new C("cap"+extra,big);
   reads=0;ok(Arrays.equals(big,read(c))&&Arrays.equals(big,read(c)),"oversize data bytes unchanged");
   ok(reads==(extra==0?1:2),"cacheability at 2MiB + "+extra);
  }
 }
 public static void main(String[] a)throws Exception{CookieHandler.setDefault(null);boolean next=a[0].equals("next");for(boolean b:new boolean[]{false,true})for(boolean d:new boolean[]{false,true})pressure(next,d,b);edges(next);System.out.println("CachePressure17 "+checks+" regression conditions");}
}
