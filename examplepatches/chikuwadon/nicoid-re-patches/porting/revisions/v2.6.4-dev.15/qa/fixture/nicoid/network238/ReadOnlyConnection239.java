package nicoid.network238;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Local scripted transport; no real connection. */
public class ReadOnlyConnection239 {
    public static final List<Fake> exchanges = new ArrayList<>();
    public static String redirect, payload;
    public static long length;
    public static Runnable beforeEof;
    public static int reads;
    public static void reset() { exchanges.clear(); redirect=null; payload="x".repeat(17000); length=17000; beforeEof=null; reads=0; }
    public static URLConnection openApi(URL url,String method,String body) {
        var c = new Fake(url, exchanges.isEmpty() ? redirect : null); exchanges.add(c);return c;
    }
    public static final class Fake extends HttpURLConnection {
        final String location; public boolean disconnected,streamClosed;
        public Fake(URL url,String location) { super(url);this.location=location; }
        public void connect() { connected=true; }
        public boolean usingProxy() { return false; }
        public void disconnect() { disconnected=true; }
        public void setRequestProperty(String key,String value) {}
        public int getResponseCode() { return location==null?200:302; }
        public String getHeaderField(String key) { return "Location".equals(key)?location:null; }
        public long getContentLengthLong() { return length; }
        public InputStream getInputStream() { return new ByteArrayInputStream(payload.getBytes(StandardCharsets.UTF_8)) {
            @Override public synchronized int read(byte[] b,int o,int n) {
                ++reads;int result=super.read(b,o,n);
                if (result==-1 && beforeEof!=null) { var hook=beforeEof;beforeEof=null;hook.run(); }
                return result;
            }
            @Override public void close() { streamClosed=true; }
        }; }
    }
}
