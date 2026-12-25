package e.e.a;
import java.io.*;
import java.net.*;
import java.lang.reflect.*;
import java.security.*;
import java.util.*;
import javax.net.ssl.*;
import org.apache.http.client.CookieStore;
import org.apache.http.cookie.Cookie;
import org.apache.http.cookie.ClientCookie;

public final class RelayGateTest {
 static int checks;
 static void ck(boolean c,String m){checks++;if(!c)throw new AssertionError(m);}
 static Cookie cookie(String name,String value,String domain,String path,boolean domainAttr,boolean expired){
  return (Cookie)java.lang.reflect.Proxy.newProxyInstance(RelayGateTest.class.getClassLoader(),new Class[]{Cookie.class,ClientCookie.class},(p,m,a)->{
   switch(m.getName()){case "getName":return name;case "getValue":return value;case "getDomain":return domain;case "getPath":return path;
    case "containsAttribute":return domainAttr&&"domain".equals(a[0]);case "isExpired":return expired;case "isSecure":return true;case "getVersion":return 0;
    default: return null;}
  });
 }
 static CookieStore store(Cookie... cs){
  return (CookieStore)java.lang.reflect.Proxy.newProxyInstance(RelayGateTest.class.getClassLoader(),new Class[]{CookieStore.class},(p,m,a)->m.getName().equals("getCookies")?Arrays.asList(cs):null);
 }
 public static class Param {boolean noRedirect;public Param setBooleanParameter(String k,boolean v){noRedirect=k.equals("http.protocol.handle-redirects")&&!v;return this;}}
 public static class Request {Param p=new Param();String header;public Param getParams(){return p;}public void setHeader(String n,String v){if(n.equals("Cookie"))header=v;}}
 static String path(String url)throws Exception{return new URI(url).getRawPath().substring(1);}
 static SSLContext ssl(String keyFile,boolean server)throws Exception{
  KeyStore k=KeyStore.getInstance("PKCS12");try(InputStream in=new FileInputStream(keyFile)){k.load(in,"testpass".toCharArray());}
  SSLContext ctx=SSLContext.getInstance("TLS");
  if(server){KeyManagerFactory km=KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());km.init(k,"testpass".toCharArray());ctx.init(km.getKeyManagers(),null,null);}
  else {TrustManagerFactory tm=TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());tm.init(k);ctx.init(null,tm.getTrustManagers(),null);}
  return ctx;
 }
 static void tls(String cert,String host,boolean expected)throws Exception{
  SSLContext srv=ssl(cert,true), cli=ssl(cert,false);
  try(SSLServerSocket listener=(SSLServerSocket)srv.getServerSocketFactory().createServerSocket(0,4,InetAddress.getByName("127.0.0.1"))){
   Thread t=new Thread(()->{try(SSLSocket in=(SSLSocket)listener.accept()){in.setSoTimeout(3000);in.startHandshake();in.getOutputStream().write(7);}catch(IOException ignored){}});
   t.start();boolean passed=false;
   try(Socket plain=new Socket("127.0.0.1",listener.getLocalPort());SSLSocket upgraded=LegacyRelay9.upgradeTls(plain,host,listener.getLocalPort(),cli.getSocketFactory())){passed=upgraded.getInputStream().read()==7;}
   catch(SSLException e){passed=false;}
   t.join(4000);ck(!t.isAlive(),"TLS worker closed");ck(passed==expected,"TLS hostname "+host);
  }
 }
 public static void main(String[] args)throws Exception{
  // Negative control is the exact old constructor shape in the real o2.run().
  try(ServerSocket old=new ServerSocket(0)){ck(old.getInetAddress().isAnyLocalAddress(),"old wildcard");}
  Object one=new Object(),two=new Object(),cast=new Object();
  Cookie session=cookie("user_session","synthetic",".nicovideo.jp","/",true,false),
         media=cookie("media","ok","smile.nicovideo.jp","/smile",false,false),
         expired=cookie("old","no",".nicovideo.jp","/",true,true),
         bad=cookie("bad","x\r\nInjected: yes",".nicovideo.jp","/",true,false),
         domand=cookie("domand_bid","other",".nicovideo.jp","/",true,false);
  LegacyRelay9.rememberCookies(one,store(session,media,expired,bad,domand));
  LegacyRelay9.rememberCookies(two,store(session));LegacyRelay9.rememberCookies(cast,store(session));
  String upstream="https://smile.nicovideo.jp/smile/video.mp4?token=synthetic",
         other="https://else.example.org/video.mp4";
  try(ServerSocket l1=LegacyRelay9.listen(false);ServerSocket l2=LegacyRelay9.listen(false);ServerSocket lc=LegacyRelay9.listen(true)){
   ck(l1.getInetAddress().isLoopbackAddress()&&l2.getInetAddress().isLoopbackAddress(),"new loopback");
   ck(l1.getLocalPort()!=l2.getLocalPort()&&l1.getLocalPort()!=52862&&l2.getLocalPort()!=52862,"concurrent local ports");
   ck(lc.getInetAddress().isAnyLocalAddress()&&lc.getLocalPort()==52862,"Cast exact fixed LAN endpoint");
   String a=LegacyRelay9.localUrl(one,l1,upstream),b=LegacyRelay9.localUrl(two,l2,other);
   ck(!a.contains("synthetic")&&new URI(a).getPort()==l1.getLocalPort(),"opaque route no signed URL");
   ck(LegacyRelay9.resolve(one,path(a),"GET").equals(upstream),"bound stream");
   ck(LegacyRelay9.resolve(one,path(a),"HEAD").equals(upstream),"HEAD");
   ck(LegacyRelay9.resolve(one,path(a),"POST").isEmpty(),"no POST");
   ck(LegacyRelay9.resolve(one,path(b),"GET").isEmpty(),"cross-owner token");
   ck(LegacyRelay9.resolve(one,upstream,"GET").isEmpty(),"no arbitrary raw URL");
   ck(LegacyRelay9.resolve(one,path(a)+"?x=1","GET").isEmpty(),"wrong raw query");
   ck(LegacyRelay9.resolve(one,"comment.json","GET").isEmpty(),"no local comment exposure");
   ck(LegacyRelay9.cookie(one,upstream).equals("user_session=synthetic; media=ok"),"cookie domain/path/expiry/header safe");
   ck(LegacyRelay9.cookie(one,other).isEmpty(),"no foreign destination cookie");
   ck(LegacyRelay9.cookie(two,other).isEmpty(),"domain scoped");
   Request request=new Request();LegacyRelay9.downloadCookie(request,one,upstream);
   ck(request.p.noRedirect&&request.header.equals("user_session=synthetic; media=ok"),"Apache fallback redirect off before manual cookie");
   try{LegacyRelay9.downloadCookie(new Request(),one,other);throw new AssertionError("wrong download accepted");}catch(IOException expected){checks++;}
   LegacyRelay9.castUrl(cast,"http://192.0.2.1:52862/","http://192.0.2.1:52862/"+upstream);
   ck(LegacyRelay9.resolve(cast,upstream,"GET").equals(upstream),"legacy Cast exact URL kept");
   ck(LegacyRelay9.resolve(cast,other,"GET").isEmpty(),"legacy Cast arbitrary host denied");
   ck(LegacyRelay9.resolve(cast,"comment.json","GET").equals("comment.json"),"legacy Cast comment protocol retained");
   try(Socket out=new Socket("127.0.0.1",l1.getLocalPort());Socket in=l1.accept()){ck(LegacyRelay9.peer(in,false,null),"actual local peer");}
   try(Socket out=new Socket("127.0.0.1",lc.getLocalPort());Socket in=lc.accept()){ck(LegacyRelay9.peer(in,true,InetAddress.getByName("127.0.0.1")),"selected matching actual fixture peer");}
   try(Socket out=new Socket("127.0.0.1",lc.getLocalPort());Socket in=lc.accept()){ck(!LegacyRelay9.peer(in,true,InetAddress.getByName("127.0.0.2"))&&in.isClosed(),"wrong peer closed");}
   LegacyRelay9.localUrl(one,l1,"http://smile.nicovideo.jp/smile/video.mp4");
   ck(LegacyRelay9.cookie(one,"http://smile.nicovideo.jp/smile/video.mp4").isEmpty(),"HTTP credential withheld");
   LegacyRelay9.localUrl(one,l1,"https://smile.nicovideo.jp/smile/index.m3u8");
   String hls=LegacyRelay9.localUrl(one,l1,"https://smile.nicovideo.jp/smile/index.m3u8");
   ck(LegacyRelay9.unwrapLocalHls(hls).endsWith("index.m3u8"),"authorized HLS unwrap");
   ck(LegacyRelay9.unwrapLocalHls(b).equals(b),"non-HLS token stays local");
   LegacyRelay9.forget(one);ck(LegacyRelay9.isStopped(one)&&!LegacyRelay9.isStopped(two)&&!LegacyRelay9.isStopped(cast),"per-owner stop");
   ck(LegacyRelay9.resolve(one,path(a),"GET").isEmpty(),"expired capability");
   ck(LegacyRelay9.resolve(two,path(b),"GET").equals(other),"other owner untouched");
   ck(LegacyRelay9.localUrl(one,l1,upstream).contains(":0/relay/stopped"),"stale callback cannot resurrect");
   LegacyRelay9.forget(two);LegacyRelay9.forget(cast);
  }
  for(String x:new String[]{"file:///test","content://example/test","intent://example/#Intent;end","javascript:alert(1)","https://user:pw@example.org/","https://localhost/","http://127.0.0.1/","https://example.org/#fragment","https://example.org/\r\n"})ck(!LegacyRelay9.validRemote(x),"reject "+x);
  ck(LegacyRelay9.validRemote("http://smile.nicovideo.jp/smile/a.mp4")&&!LegacyRelay9.validRemote("http://other.example.org/video.mp4"),"only legacy cleartext config domains");
  ck(LegacyRelay9.validRemote("https://other.example.org:8443/a%20b?x=%0D%0A"),"raw encoded path remains encoded");
  ck(!LegacyRelay9.publicAddress(InetAddress.getByName("10.10.0.1"))&&!LegacyRelay9.publicAddress(InetAddress.getByName("100.64.0.1"))&&!LegacyRelay9.publicAddress(InetAddress.getByName("fc00::1")),"private resolved addresses");
  ck(LegacyRelay9.publicAddress(InetAddress.getByName("203.0.113.1")),"public-shaped address fixture");
  String f=LegacyRelay9.forwardHeaders("Host: evil\r\ncookie: secret\r\nAuthorization: a\r\nRange: bytes=123-\r\nrange: bytes=0-\r\nUser-Agent: Player\r\nTransfer-Encoding: chunked");
  ck(f.equals("range: bytes=123-\r\nuser-agent: Player\r\n"),"forward allowlist and exact existing media range");
  try{LegacyRelay9.readLine(new BufferedReader(new StringReader(new String(new char[8193]).replace('\0','x'))));throw new AssertionError("oversized accepted");}catch(IOException expected){checks++;}
  try{LegacyRelay9.readLine(new BufferedReader(new StringReader(new String(new char[8193]).replace('\0','\r'))));throw new AssertionError("raw CR bytes unbounded");}catch(IOException expected){checks++;}
  try{String line=new String(new char[8190]).replace('\0','a')+"\n";BufferedReader many=new BufferedReader(new StringReader(line+line+line+line+line));for(int i=0;i<5;i++)LegacyRelay9.readLine(many);throw new AssertionError("total header bytes unbounded");}catch(IOException expected){checks++;}
  ck("GET /x HTTP/1.1".equals(LegacyRelay9.readLine(new BufferedReader(new StringReader("GET /x HTTP/1.1\r\n")))),"bounded line");
  for(String x:new String[]{"https://www.nicovideo.jp/user/123","https://commons.nicovideo.jp/works/nc1","http://example.org/a"})ck(LegacyRelay9.browserLink(x),"valid ordinary link");
  for(String x:new String[]{"intent://foo","content://foo","file:///test","data:text/plain,a","javascript:alert(1)","https://user@foo.org/"})ck(!LegacyRelay9.browserLink(x),"unsafe implicit intent rejected");
  tls(args[0],"localhost",true);tls(args[0],"different.example",false);
  System.out.println("LegacyRelay9 host gate PASS "+checks+" checks; localhost synthetic sockets/cert only, no Internet/credentials/device");
 }
}
