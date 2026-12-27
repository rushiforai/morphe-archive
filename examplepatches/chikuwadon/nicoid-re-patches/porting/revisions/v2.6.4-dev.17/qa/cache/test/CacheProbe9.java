package e.e.a;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class CacheProbe9 {
 static final long TTL=30_000_000_000L;
 static int checks;
 static void ok(boolean fact,String m){checks++;if(!fact)throw new AssertionError(m);}
 static byte[] bytes(int i,int size){byte[] d=new byte[size];d[0]=(byte)i;return d;}
 static byte[] body(String id){return ("<meta name=\"server-response\" content=\""+id+"\">").getBytes(StandardCharsets.UTF_8);}
 static void mem(int max){
  PageCache.refresh();long t=11_000_000_000L,g=PageCache.epoch251();
  for(int i=0;i<max;i++){PageCache.save("tab"+i,bytes(i+1,101),t+i,g);}
  ok(PageCache.lookup("tab0",t+max)[0]==1,"oldest survives through capacity"); // bump 0
  PageCache.save("tab"+max,bytes(max+1,101),t+max,g);
  ok(PageCache.lookup("tab1",t+max)==null,"access-order eviction");
  for(int i=2;i<=max;i++)ok(PageCache.lookup("tab"+i,t+max)[0]==i+1,"resident "+i);
  ok(PageCache.lookup("tab0",t+TTL-1)!=null&&PageCache.lookup("tab0",t+TTL)==null,"TTL exact edge");
  PageCache.refresh();PageCache.save("old",bytes(1,4),t,g);
  ok(PageCache.lookup("old",t)==null,"old generation never reinserted");
  g=PageCache.epoch251();
  PageCache.save("big",bytes(1,2*1024*1024+1),t,g);
  ok(PageCache.lookup("big",t)==null,"per-page cap");
  for(int i=0;i<5;i++)PageCache.save("large"+i,bytes(i+1,2*1024*1024),t,g);
  ok(PageCache.lookup("large0",t)==null,"byte ceiling independent of count");
  for(int i=1;i<5;i++)ok(PageCache.lookup("large"+i,t)!=null,"byte ceiling exact");
  PageCache.save("large1",bytes(7,1),t,g);PageCache.save("small",bytes(8,17),t,g);
  ok(PageCache.lookup("large2",t)!=null&&PageCache.lookup("small",t)!=null,"replacement returns budget");
 }
 static final AtomicInteger fetches=new AtomicInteger();
 static final class Fake extends HttpURLConnection {
   final byte[] result;final boolean fail;final CountDownLatch started,release;
   Fake(String key,String id,boolean failure,CountDownLatch s,CountDownLatch r)throws Exception{
      super(new URL("https://example.invalid/"+key));result=body(id);fail=failure;started=s;release=r;
   }
   Fake(String key,String id)throws Exception{this(key,id,false,null,null);}
   public void connect(){}public boolean usingProxy(){return false;}public void disconnect(){}
   @Override public InputStream getInputStream() throws IOException {
      fetches.incrementAndGet();
      if(started!=null)started.countDown();
      if(release!=null)try{if(!release.await(3,TimeUnit.SECONDS))throw new IOException("test release timeout");}catch(InterruptedException ex){Thread.currentThread().interrupt();throw new InterruptedIOException();}
      if(fail)throw new IOException("synthetic");
      return new ByteArrayInputStream(result);
   }
 }
 static String read(Fake f)throws IOException{return new String(PageCache.input(f).readAllBytes(),StandardCharsets.UTF_8);}
 static void input(int max)throws Exception{
  CookieHandler old=CookieHandler.getDefault();CookieHandler.setDefault(null);
  try{
   PageCache.refresh();fetches.set(0);
   for(int pass=0;pass<2;pass++)for(int i=0;i<12;i++)ok(read(new Fake("tab"+i,"v"+i)).contains("v"+i+"\""),"12 routes identity");
   int warm=fetches.get();ok(warm==(max>=12?12:24),"warm 12 cycle fetch count "+warm);
   System.out.println("12 pages x2 passes: synthetic HTTP source invocations="+warm+"; request count, not network timing");
   PageCache.refresh();fetches.set(0);
   Fake a=new Fake("route","cookie-a");a.setRequestProperty("Cookie","test-a");
   Fake b=new Fake("route","cookie-b");b.setRequestProperty("Cookie","test-b");
   ok(read(a).contains("cookie-a")&&read(b).contains("cookie-b"),"header isolation");
   a=new Fake("route","unused");a.setRequestProperty("Cookie","test-a");
   ok(read(a).contains("cookie-a")&&fetches.get()==2,"same-key authentication context");
   PageCache.refresh();ok(read(new Fake("route","fresh")).contains("fresh"),"manual update");
   // Producer begins before refresh; after refresh old result must not poison cache.
   CountDownLatch start=new CountDownLatch(1),release=new CountDownLatch(1);
   ExecutorService ex=Executors.newSingleThreadExecutor();
   try{
    Future<String> stale=ex.submit(()->read(new Fake("race","obsolete",false,start,release)));
    ok(start.await(2,TimeUnit.SECONDS),"flight started");
    PageCache.refresh();ok(read(new Fake("race","latest")).contains("latest"),"post-invalidate fetch");
    release.countDown();ok(stale.get(3,TimeUnit.SECONDS).contains("obsolete"),"original request result only");
    ok(read(new Fake("race","unexpected")).contains("latest"),"old generation cannot overwrite");
   }finally{release.countDown();ex.shutdownNow();}
   try{read(new Fake("error","bad",true,null,null));throw new AssertionError("error suppressed");}catch(IOException expected){}
   ok(read(new Fake("error","recovered")).contains("recovered"),"failed request not cached");
   CookieHandler.setDefault(new CookieManager());int before=fetches.get();
   ok(read(new Fake("route","new-cookie1")).contains("new-cookie1")&&read(new Fake("route","new-cookie2")).contains("new-cookie2")&&fetches.get()==before+2,"cookie-handler bypass");
  }finally{CookieHandler.setDefault(old);}
 }
 public static void main(String[] args)throws Exception{int max=Integer.parseInt(args[0]);mem(max);input(max);System.out.println("Independent actual-DEX PageCache checks="+checks+" memory LRU="+max);}
}
