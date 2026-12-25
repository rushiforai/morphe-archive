package e.e.a;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import javax.net.ssl.*;
import org.apache.http.client.CookieStore;
import org.apache.http.cookie.Cookie;
import org.apache.http.cookie.ClientCookie;

/** Per-owner relay capability. Cast keeps the receiver's established LAN port/protocol. */
public final class LegacyRelay9 {
    private LegacyRelay9() {}
    private static final String LOCAL="127.0.0.1";
    private static final int CAST_PORT=52862;
    private static final Map<Object,State> states=new WeakHashMap<>();
    private static final Map<BufferedReader,long[]> headerLimits=new WeakHashMap<>();
    private static final class State {
        CookieStore cookies;
        final String nonce=UUID.randomUUID().toString();
        String upstream;
        int port;
        boolean cast;
        Socket accepted, upstreamSocket;
    }
    private static State state(Object owner) {
        State s=states.get(owner);
        if(s==null){s=new State();states.put(owner,s);}
        return s;
    }
    public static synchronized void rememberCookies(Object owner,CookieStore cookies) {
        state(owner).cookies=cookies;
    }
    public static ServerSocket listen(boolean cast) throws IOException {
        ServerSocket server=new ServerSocket();
        try {
            server.setReuseAddress(true);
            server.bind(new InetSocketAddress(cast?null:InetAddress.getByName(LOCAL),cast?CAST_PORT:0),16);
            return server;
        } catch(IOException|RuntimeException e){try{server.close();}catch(IOException ignored){}throw e;}
    }
    /** URL is created only from the original player callback, not from incoming HTTP. */
    public static synchronized String localUrl(Object owner,ServerSocket listener,String resolved) {
        State s=states.get(owner);
        if(s==null)return "http://"+LOCAL+":0/relay/stopped";
        s.cast=false;
        s.upstream=validRemote(resolved)?resolved:null;
        s.port=listener!=null&&!listener.isClosed()?listener.getLocalPort():0;
        return "http://"+LOCAL+":"+s.port+"/relay/"+s.nonce+"/media.mp4";
    }
    public static String localUrlFor(Object owner,String resolved){
        if(owner==null)return "http://"+LOCAL+":0/relay/stopped";
        try{return localUrl(owner,(ServerSocket)owner.getClass().getField("m").get(owner),resolved);}
        catch(ReflectiveOperationException|RuntimeException e){return "http://"+LOCAL+":0/relay/stopped";}
    }
    /** User-clicked browser destinations are HTTP(S), not arbitrary intent schemes. */
    public static boolean browserLink(String url){
        try{
            URI u=new URI(url);String scheme=u.getScheme();
            return ("https".equalsIgnoreCase(scheme)||"http".equalsIgnoreCase(scheme))&&u.getHost()!=null&&u.getRawUserInfo()==null;
        }catch(URISyntaxException|RuntimeException e){return false;}
    }
    /** Preserve the legacy Cast raw URL only for the actual resolved route; HLS uses CastRelay's own tokens. */
    public static synchronized void castUrl(Object owner,String base,String stream) {
        State s=states.get(owner);
        if(s==null)return;
        s.cast=true;s.port=CAST_PORT;
        String original=stream;
        if(base!=null&&stream!=null&&stream.startsWith(base))original=stream.substring(base.length());
        s.upstream=validRemote(original)?original:null;
    }
    public static void rememberCastCallback(Object callback){
        try{
            Object sender=callback.getClass().getField("a").get(callback);
            Object owner=sender.getClass().getField("n").get(sender);
            String base=(String)sender.getClass().getField("i").get(sender);
            String stream=(String)sender.getClass().getField("j").get(sender);
            if(owner!=null)castUrl(owner,base,stream);
        }catch(ReflectiveOperationException|RuntimeException ignored){/* Fail closed on legacy raw Cast only. */}
    }
    static void closeQuiet(Socket socket){if(socket!=null)try{socket.close();}catch(IOException ignored){}}
    public static synchronized void closePeer(Object owner,Socket socket){
        State s=states.get(owner);if(s!=null&&s.accepted==socket)s.accepted=null;
        closeQuiet(socket);
    }
    public static synchronized void closeUpstream(Object owner){
        State s=states.get(owner);if(s!=null){closeQuiet(s.upstreamSocket);s.upstreamSocket=null;}
    }
    public static synchronized boolean isStopped(Object owner){return !states.containsKey(owner);}
    public static synchronized void forget(Object owner){
        State s=states.remove(owner);if(s!=null){closeQuiet(s.accepted);closeQuiet(s.upstreamSocket);}
    }
    public static boolean legacyPeer(Object owner,Socket socket){
        State s; synchronized(LegacyRelay9.class){s=states.get(owner);}
        if(s==null){closeQuiet(socket);return false;}
        InetAddress selected=null;
        if(s.cast)try{
            Object sender=owner.getClass().getField("n").get(owner);
            Object device=sender.getClass().getField("d").get(sender);
            selected=(InetAddress)device.getClass().getMethod("getInetAddress").invoke(device);
        }catch(ReflectiveOperationException|RuntimeException e){closeQuiet(socket);return false;}
        if(!peer(socket,s.cast,selected))return false;
        synchronized(LegacyRelay9.class){
            if(states.get(owner)!=s){closeQuiet(socket);return false;}
            s.accepted=socket;return true;
        }
    }
    public static synchronized String unwrapLocalHls(String url) {
        // Old persisted fixed-port wrappers remain supported by the caller's original code.
        if(url==null)return null;
        for(State s:states.values())if(!s.cast&&s.port>0&&s.upstream!=null&&url.equals("http://"+LOCAL+":"+s.port+"/relay/"+s.nonce+"/media.mp4")){
            try {URI uri=new URI(s.upstream);String path=uri.getPath();if("https".equalsIgnoreCase(uri.getScheme())&&path!=null&&path.toLowerCase(Locale.ROOT).endsWith(".m3u8"))return s.upstream;}
            catch(URISyntaxException ignored){}
        }
        return url;
    }
    public static boolean peer(Socket socket,boolean cast,InetAddress selected) {
        if(socket==null)return false;
        try {
            InetAddress remote=socket.getInetAddress();
            boolean permitted=remote!=null&&(remote.isLoopbackAddress()&&!cast||cast&&selected!=null&&remote.equals(selected));
            if(!permitted){socket.close();return false;}
            socket.setSoTimeout(15000);return true;
        } catch(IOException|RuntimeException e){try{socket.close();}catch(IOException ignored){}return false;}
    }
    /** The existing handler strips one leading slash before calling us. */
    public static synchronized String resolve(Object owner,String target,String method) {
        State s=states.get(owner);
        if(s==null||(!"GET".equals(method)&&!"HEAD".equals(method))||target==null)return "";
        if(s.cast){
            if("comment.json".equals(target))return target;
            return s.upstream!=null&&s.upstream.equals(target)?s.upstream:"";
        }
        return target.equals("relay/"+s.nonce+"/media.mp4")&&s.upstream!=null?s.upstream:"";
    }
    public static synchronized boolean authorized(Object owner,String url){
        State s=states.get(owner);return s!=null&&s.upstream!=null&&s.upstream.equals(url);
    }
    static URI remote(String value) throws IOException {
        if(value==null||value.length()>16384)throw new IOException("Invalid relay URI");
        for(int i=0;i<value.length();i++){char c=value.charAt(i);if(c<=32||c==127)throw new IOException("Unsafe relay URI");}
        try{
            URI u=new URI(value);String scheme=u.getScheme(),host=u.getHost();
            if(!("http".equalsIgnoreCase(scheme)||"https".equalsIgnoreCase(scheme))||host==null||u.getRawUserInfo()!=null||u.getRawFragment()!=null)
                throw new IOException("Unsupported relay URI");
            int port=u.getPort();if(port==0||port>65535)throw new IOException("Invalid relay port");
            String h=host.toLowerCase(Locale.ROOT);
            if(h.indexOf('.')<0||h.endsWith(".")||h.equals("localhost")||h.endsWith(".localhost")||h.endsWith(".local")||h.endsWith(".internal")||h.matches("[0-9.]+"))
                throw new IOException("Non-public relay host");
            // Raw java.net.Socket does not enforce Android Network Security Config.
            // Preserve exactly the installed app's legacy cleartext upstream domains;
            // loopback is a downstream listener, not an authorized remote origin.
            if("http".equalsIgnoreCase(scheme)&&!legacyCleartext(h))throw new IOException("Non-approved relay cleartext host");
            return u;
        } catch(URISyntaxException e){throw new IOException("Invalid relay URI",e);}
    }
    static boolean legacyCleartext(String host){
        for(String domain:new String[]{"nicovideo.jp","nico.ms","dmc.nico","dnimg.jp","smilevideo.jp","nimg.jp","sauzask.com"})
            if(host.equals(domain)||host.endsWith("."+domain))return true;
        return false;
    }
    static boolean validRemote(String u){try{remote(u);return true;}catch(IOException e){return false;}}
    static boolean publicAddress(InetAddress a){
        if(a.isAnyLocalAddress()||a.isLoopbackAddress()||a.isLinkLocalAddress()||a.isSiteLocalAddress()||a.isMulticastAddress())return false;
        byte[] b=a.getAddress();
        if(b.length==16&&(b[0]&254)==252)return false;
        if(b.length==4){int x=b[0]&255,y=b[1]&255;if(x==0||x==100&&y>=64&&y<=127||x>=224)return false;}
        return true;
    }
    /** Use the platform default trust store and mandatory TLS endpoint identification; no fallback. */
    public static Socket openSocket(Object owner,String value) throws IOException {
        if(!authorized(owner,value))throw new IOException("Unauthorized relay request");
        Socket socket=connect(value);
        synchronized(LegacyRelay9.class){
            State s=states.get(owner);
            if(s==null||!value.equals(s.upstream)){closeQuiet(socket);throw new IOException("Relay stopped");}
            closeQuiet(s.upstreamSocket);s.upstreamSocket=socket;return socket;
        }
    }
    private static Socket connect(String value) throws IOException {
        URI u=remote(value);String host=u.getHost();boolean tls="https".equalsIgnoreCase(u.getScheme());
        int port=u.getPort()<0?(tls?443:80):u.getPort();
        IOException failure=new IOException("No public relay endpoint");
        for(InetAddress address:InetAddress.getAllByName(host)){
            if(!publicAddress(address))continue;
            Socket transport=new Socket();
            try{
                transport.connect(new InetSocketAddress(address,port),15000);transport.setSoTimeout(20000);
                if(!tls)return transport;
                return upgradeTls(transport,host,port,(SSLSocketFactory)SSLSocketFactory.getDefault());
            }catch(IOException e){failure=e;try{transport.close();}catch(IOException ignored){}}
        }
        throw failure;
    }
    static SSLSocket upgradeTls(Socket transport,String host,int port,SSLSocketFactory factory)throws IOException{
        SSLSocket ssl=null;
        try {
            ssl=(SSLSocket)factory.createSocket(transport,host,port,true);
            SSLParameters params=ssl.getSSLParameters();
            params.setEndpointIdentificationAlgorithm("HTTPS");
            ssl.setSSLParameters(params);ssl.setSoTimeout(20000);
            ssl.startHandshake();return ssl;
        }catch(IOException|RuntimeException e){try{if(ssl!=null)ssl.close();else transport.close();}catch(IOException ignored){}throw e;}
    }
    /** Scope original structured CookieStore to the approved URI, never flatten/forward arbitrary credentials. */
    public static String cookie(Object owner,String value) {
        CookieStore store;
        synchronized(LegacyRelay9.class){State s=states.get(owner);store=s==null||!Objects.equals(s.upstream,value)?null:s.cookies;}
        if(store==null)return "";
        try{
            URI u=remote(value);if(!"https".equalsIgnoreCase(u.getScheme())||(u.getPort()!=-1&&u.getPort()!=443))return "";
            String host=u.getHost().toLowerCase(Locale.ROOT),path=u.getRawPath();
            if(path==null||path.isEmpty())path="/";
            StringBuilder out=new StringBuilder();
            Date now=new Date();
            for(Cookie c:store.getCookies()){
                if(c==null||c.isExpired(now)||c.getDomain()==null||c.getName()==null||c.getValue()==null)continue;
                String d=c.getDomain().toLowerCase(Locale.ROOT);boolean sub=d.startsWith(".")||(c instanceof ClientCookie&&((ClientCookie)c).containsAttribute("domain"));
                if(d.startsWith("."))d=d.substring(1);
                if(d.indexOf('.')<0||!(host.equals(d)||sub&&host.endsWith("."+d)))continue;
                String n=c.getName(),v=c.getValue(),cp=c.getPath();
                if(cp==null||!cp.startsWith("/"))cp="/";
                if(!path.equals(cp)&&!(path.startsWith(cp)&&(cp.endsWith("/")||path.length()>cp.length()&&path.charAt(cp.length())=='/')))continue;
                if(!n.matches("[!#$%&'*+.^_`|~0-9A-Za-z-]+")||!v.matches("[\\x21-\\x7e]*")||v.indexOf(';')>=0||v.indexOf(',')>=0)continue;
                if(n.startsWith("user_session")&&!(host.equals("nicovideo.jp")||host.endsWith(".nicovideo.jp")))continue;
                if(n.equals("domand_bid")&&!(host.equals("domand.nicovideo.jp")||host.endsWith(".domand.nicovideo.jp")))continue;
                if(out.length()+n.length()+v.length()+3>16384)break;
                if(out.length()!=0)out.append("; ");
                out.append(n).append('=').append(v);
            }
            return out.toString();
        }catch(IOException|RuntimeException e){return "";}
    }
    public static void downloadCookie(Object request,Object owner,String url)throws IOException {
        if(!authorized(owner,url))throw new IOException("Unauthorized relay download");
        String value=cookie(owner,url);
        if(!value.isEmpty()){
            // Existing audited OkHttp DOWNLOAD route disables redirects. Apache fallback
            // must not replay the manually scoped Cookie to another origin.
            try{
                Object params=request.getClass().getMethod("getParams").invoke(request);
                params.getClass().getMethod("setBooleanParameter",String.class,boolean.class).invoke(params,"http.protocol.handle-redirects",false);
                request.getClass().getMethod("setHeader",String.class,String.class).invoke(request,"Cookie",value);
            }catch(ReflectiveOperationException|RuntimeException e){throw new IOException("Cannot scope relay download",e);}
        }
    }
    /** Legacy raw relay forwards media-read headers only (never client auth/host/cookie). */
    public static String forwardHeaders(String headers) {
        if(headers==null)return "";
        Set<String> seen=new HashSet<>();StringBuilder out=new StringBuilder();
        for(String line:headers.split("\\r?\\n")){
            int c=line.indexOf(':');if(c<=0)continue;
            String name=line.substring(0,c).toLowerCase(Locale.ROOT),value=line.substring(c+1).trim();
            if(!name.equals("range")&&!name.equals("user-agent")&&!name.equals("accept")&&!name.equals("accept-encoding")&&!name.equals("icy-metadata"))continue;
            if(!seen.add(name)||value.length()>4096||!value.matches("[\\x20-\\x7e]*"))continue;
            if(name.equals("range")&&!value.matches("bytes=(?:[0-9]+-[0-9]*|-[0-9]+)"))continue;
            out.append(name).append(": ").append(value).append("\r\n");
        }
        return out.toString();
    }
    public static String readLine(BufferedReader in)throws IOException {
        StringBuilder text=new StringBuilder();int c,lineBytes=0;long[] state;
        synchronized(headerLimits){state=headerLimits.get(in);if(state==null){
            state=new long[]{0,System.nanoTime()+15000000000L};headerLimits.put(in,state);
        }}
        try{
            while((c=in.read())!=-1){
                if(++lineBytes>8192||++state[0]>32768||System.nanoTime()-state[1]>=0)throw new IOException("Oversized or stale relay headers");
                if(c=='\n')break;
                if(c!='\r')text.append((char)c);
            }
            if(c<0||text.length()==0)synchronized(headerLimits){headerLimits.remove(in);}
            return c==-1&&text.length()==0?null:text.toString();
        }catch(IOException e){synchronized(headerLimits){headerLimits.remove(in);}throw e;}
    }
}
