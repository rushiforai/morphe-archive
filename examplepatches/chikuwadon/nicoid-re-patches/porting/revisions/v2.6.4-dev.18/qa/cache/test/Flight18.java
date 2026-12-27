package e.e.a;
import java.io.*;import java.net.*;import java.util.*;import java.util.concurrent.*;import java.util.concurrent.atomic.*;
public class Flight18 {
 static int k=0;static void check(boolean b,String s){if(!b)throw new AssertionError(s);k++;}
 static final byte[] good="<meta name=\"server-response\" content=\"x\">".getBytes(java.nio.charset.StandardCharsets.UTF_8);
 static class Source extends HttpURLConnection {
 final int mode;final CountDownLatch worker,release,waiter;final byte[] body;final AtomicInteger opens=new AtomicInteger(),closes=new AtomicInteger(),disconnects=new AtomicInteger();
 Source(String key,int m,byte[] b,CountDownLatch w,CountDownLatch r,CountDownLatch a)throws Exception{super(new URL("https://example.invalid/"+key));mode=m;body=b;worker=w;release=r;waiter=a;}
 public void connect(){}public boolean usingProxy(){return false;}public void disconnect(){disconnects.incrementAndGet();}
 @Override public int getConnectTimeout(){if(waiter!=null)waiter.countDown();return 1200;}
 public InputStream getInputStream()throws IOException{
  opens.incrementAndGet();if(worker!=null)worker.countDown();if(release!=null)try{if(!release.await(4,TimeUnit.SECONDS))throw new IOException("fixture deadline");}catch(InterruptedException ex){throw new InterruptedIOException();}
  if(mode==1)throw new IOException("synthetic IO");if(mode==2)throw new IllegalStateException("synthetic runtime");
  return new ByteArrayInputStream(body){@Override public void close() throws IOException{closes.incrementAndGet();super.close();}};
 }
 }
 static String result(Source s){try(InputStream in=PageCache.input(s)){byte[] data=in.readAllBytes();return data.length==good.length&&Arrays.equals(data,good)?"ok":"n="+data.length;}catch(Exception e){return e.getClass().getName();}}
 static void concurrency(int mode)throws Exception{
 PageCache.refresh();var pool=Executors.newFixedThreadPool(4);CountDownLatch w=new CountDownLatch(1),r=new CountDownLatch(1),ready=new CountDownLatch(3);
 try{Source source=new Source("race"+mode,mode,good,w,r,null);Future<String> primary=pool.submit(()->result(source));check(w.await(3,TimeUnit.SECONDS),"producer");
 List<Future<String>> waiters=new ArrayList<>();Source[] ss=new Source[3];for(int i=0;i<3;i++){ss[i]=new Source("race"+mode,0,good,null,null,ready);final Source q=ss[i];waiters.add(pool.submit(()->result(q)));}
 check(ready.await(3,TimeUnit.SECONDS),"3 entered await");r.countDown();
 String leader=primary.get(4,TimeUnit.SECONDS);check(leader.equals(mode==0?"ok":mode==1?"java.io.IOException":"java.lang.IllegalStateException"),"primary exception "+leader);
 for(int i=0;i<3;i++){String follower=waiters.get(i).get(4,TimeUnit.SECONDS);check(follower.equals(mode==0?"ok":"java.io.IOException"),"waiter "+follower);check(ss[i].opens.get()==0,"coalesced GET");}
 check(source.opens.get()==1&&source.disconnects.get()==1&&source.closes.get()==(mode==0?1:0),"source closure");
 Source retry=new Source("race"+mode,0,good,null,null,null);check(result(retry).equals("ok")&&retry.opens.get()==(mode==0?0:1),"retry and cached success");
 }finally{r.countDown();pool.shutdownNow();}}
 static void cap()throws Exception{for(int extra:new int[]{0,1}){PageCache.refresh();Source a=new Source("limit",0,new byte[(8<<20)+extra],null,null,null);String s=result(a);check(s.equals(extra==0?"n="+(8<<20):"java.io.IOException"),"8MiB cap "+s);check(a.closes.get()==1&&a.disconnects.get()==1,"closed at cap");}}
 public static void main(String[] a)throws Exception{CookieHandler.setDefault(null);for(int i=0;i<3;i++)concurrency(i);cap();System.out.println(k+" flight/read-boundary assertions, one producer+three waiters, success/IO/runtime errors, retry, exact 8MiB/+1; HTTP boundary fixtures");}
}
