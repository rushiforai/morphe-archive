package nicoid.network238;
import java.net.*;import java.io.*;import java.util.*;
public class ReadOnlyConnection239 {
 public static int status=200,created,codes,disconnects;public static Runnable beforeResponse,afterOpen;public static String payload="{\"meta\":{\"status\":200}}";public static Fake last;
 public static URLConnection openApi(URL url,String method,String body){created++;last=new Fake(url);if(afterOpen!=null)afterOpen.run();return last;}
 public static void reset(){status=200;created=codes=disconnects=0;beforeResponse=afterOpen=null;payload="{\"meta\":{\"status\":200}}";last=null;}
 public static class Fake extends HttpURLConnection {
  public final Map<String,String> headers=new HashMap<>();public final ByteArrayOutputStream output=new ByteArrayOutputStream();public boolean disconnected;
  public Fake(URL u){super(u);}
  public void connect(){connected=true;}public boolean usingProxy(){return false;}
  public void disconnect(){disconnected=true;disconnects++;}
  public void setRequestProperty(String k,String v){headers.put(k,v);}
  public int getResponseCode()throws IOException{codes++;if(beforeResponse!=null)beforeResponse.run();return status;}
  public InputStream getInputStream(){return new ByteArrayInputStream(payload.getBytes(java.nio.charset.StandardCharsets.UTF_8));}
  public OutputStream getOutputStream(){return output;}
 }
}
