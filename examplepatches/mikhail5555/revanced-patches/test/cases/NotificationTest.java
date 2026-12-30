import android.content.Context; import android.content.pm.*;
import com.sun.net.httpserver.HttpServer;
import java.lang.reflect.*; import java.net.HttpURLConnection; import java.net.InetSocketAddress; import java.net.URL; import java.util.*;
/** Lets the real, patched registration code talk to a server that, like Google, only accepts the original certificate. */
public class NotificationTest {
 static final String ORIGINAL="E650094B1BCB91997173C1261FD0136AB7592984";
 static class Sig extends Signature { public byte[] toByteArray(){ return "certificate of the patch manager".getBytes(); } }
 static class Pm extends PackageManager { public PackageInfo getPackageInfo(String p,int f){ PackageInfo i=new PackageInfo(); i.packageName=p; i.signatures=new Signature[]{new Sig()}; return i; } }
 static class Ctx extends Context { public String getPackageName(){ return "nl.marktplaats.android"; } public PackageManager getPackageManager(){ return new Pm(); } public Context getApplicationContext(){ return this; } }
 public static void main(String[] a)throws Exception{
  Map<String,String> got=new TreeMap<>(String.CASE_INSENSITIVE_ORDER); HttpServer s=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
  s.createContext("/",x->{ x.getRequestHeaders().forEach((k,v)->got.put(k,v.get(0))); boolean ok=ORIGINAL.equals(got.get("X-Android-Cert"))&&"nl.marktplaats.android".equals(got.get("X-Android-Package")); x.sendResponseHeaders(ok?200:403,-1); x.close(); }); s.start();
  pnc none=(pnc)Proxy.newProxyInstance(NotificationTest.class.getClassLoader(),new Class[]{pnc.class},(p,m,z)->null);
  Field uf=sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); uf.setAccessible(true); sun.misc.Unsafe u=(sun.misc.Unsafe)uf.get(null);
  s16 client=(s16)u.allocateInstance(s16.class); for(Field f:s16.class.getDeclaredFields()) if(!Modifier.isStatic(f.getModifiers())) if(f.getType()==Context.class) u.putObject(client,u.objectFieldOffset(f),new Ctx()); else if(f.getType()==pnc.class) u.putObject(client,u.objectFieldOffset(f),none);
  HttpURLConnection c=client.c(new URL("http://127.0.0.1:"+s.getAddress().getPort()+"/"),"key"); int code=c.getResponseCode();
  System.out.println("sent: package "+got.get("X-Android-Package")+", certificate "+got.get("X-Android-Cert")+", key "+got.get("x-goog-api-key")+"\n"+(code==200?"  pass  registration accepted":"  FAIL  registration refused ("+code+")")); System.exit(code==200?0:1); } }
