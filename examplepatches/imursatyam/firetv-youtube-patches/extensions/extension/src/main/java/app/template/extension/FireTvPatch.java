package app.template.extension;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.io.*;
import java.net.*;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.*;
import java.util.zip.GZIPInputStream;
import javax.net.ssl.*;

@SuppressWarnings("unused")
public class FireTvPatch {
    private static final int PORT = 18899;
    private static final String HOST = "www.youtube.com";
    private static boolean started;
    private static Context app;
    private static SSLContext tls;
    private static final Set<String> shown = new HashSet<>();

    public static synchronized String[] onArgs(Context ctx, String[] args) {
        if (!started) {
            app = ctx.getApplicationContext();
            try {
                tls = makeTls();
                ServerSocket ss = new ServerSocket(PORT, 50, InetAddress.getByName("127.0.0.1"));
                new Thread(() -> listen(ss)).start();
                started = true;
            } catch (Exception e) {
                toast("fail", "Filter failed: " + e);
                return args;
            }
        }
        String[] out = Arrays.copyOf(args, args.length + 1);
        out[args.length] = "--proxy=127.0.0.1:" + PORT;
        return out;
    }

    private static byte[] asset(String name) throws IOException {
        try (InputStream in = app.getAssets().open("ftab/" + name)) {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            copy(in, o, Long.MAX_VALUE);
            return o.toByteArray();
        }
    }

    private static SSLContext makeTls() throws Exception {
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        Certificate leaf = cf.generateCertificate(new ByteArrayInputStream(asset("leaf.der")));
        Certificate ca = cf.generateCertificate(new ByteArrayInputStream(asset("ca.der")));
        PrivateKey key = KeyFactory.getInstance("RSA")
            .generatePrivate(new PKCS8EncodedKeySpec(asset("key.der")));
        KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
        ks.load(null, null);
        ks.setKeyEntry("leaf", key, new char[0], new Certificate[]{leaf, ca});
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(ks, new char[0]);
        SSLContext c = SSLContext.getInstance("TLS");
        c.init(kmf.getKeyManagers(), null, null);
        return c;
    }

    private static void toast(String id, String s) {
        if (!id.equals("fail") && !id.equals("tls")) return;
        synchronized (shown) {
            if (!shown.add(id)) return;
        }
        new Handler(Looper.getMainLooper()).post(
            () -> Toast.makeText(app, s, Toast.LENGTH_LONG).show());
    }

    private static void listen(ServerSocket ss) {
        while (true) {
            try {
                Socket c = ss.accept();
                new Thread(() -> handle(c)).start();
            } catch (Exception e) {
                return;
            }
        }
    }

    private static void handle(Socket client) {
        try (Socket c = client) {
            String head = readHead(c.getInputStream());
            if (head == null) return;
            String[] first = head.split("\r\n")[0].split(" ");
            if (!first[0].equals("CONNECT")) return;
            String[] hp = first[1].split(":");
            int port = Integer.parseInt(hp[1]);
            c.getOutputStream().write("HTTP/1.1 200 Connection established\r\n\r\n".getBytes("US-ASCII"));
            if (hp[0].contains("youtubei")) toast(hp[0], "OTHER HOST " + hp[0]);
            if (hp[0].equals(HOST) && port == 443) {
                filter(c);
            } else {
                try (Socket s = new Socket(hp[0], port)) {
                    Thread up = new Thread(() -> pipe(c, s));
                    up.start();
                    pipe(s, c);
                    up.join();
                }
            }
        } catch (Exception ignored) {
        }
    }

    private static void filter(Socket raw) throws Exception {
        SSLSocket down = (SSLSocket) tls.getSocketFactory().createSocket(raw, HOST, 443, true);
        down.setUseClientMode(false);
        InputStream ci;
        OutputStream co;
        String req;
        try {
            down.startHandshake();
            ci = new BufferedInputStream(down.getInputStream());
            co = down.getOutputStream();
            req = readHead(ci);
        } catch (IOException e) {
            toast("tls", "TLS FAIL: " + e.getMessage());
            throw e;
        }
        if (req == null) {
            toast("empty", "TLS closed by app");
            return;
        }
        try (SSLSocket up = (SSLSocket) SSLSocketFactory.getDefault().createSocket(HOST, 443)) {
            up.startHandshake();
            // raw SSL sockets do not check the host name by themselves
            if (!HttpsURLConnection.getDefaultHostnameVerifier().verify(HOST, up.getSession()))
                throw new IOException("wrong server certificate");
            InputStream si = new BufferedInputStream(up.getInputStream());
            OutputStream so = up.getOutputStream();
            while (req != null) {
                toast("mitm", "MITM OK");
                String[] line = req.split("\r\n")[0].split(" ");
                String path = line[1];
                if (path.startsWith("/ft_")) {
                    toast(path, path.equals("/ft_js") ? "SCRIPT RUNNING" : "SCRIPT CUT ADS");
                    co.write("HTTP/1.1 204 No Content\r\n\r\n".getBytes("ISO-8859-1"));
                    co.flush();
                    req = readHead(ci);
                    continue;
                }
                StringBuilder r = new StringBuilder();
                for (String h : req.split("\r\n")) {
                    if (!h.toLowerCase(Locale.US).matches("(accept-encoding|if-none-match|if-modified-since):.*")) r.append(h).append("\r\n");
                }
                r.append("Accept-Encoding: identity\r\n\r\n");
                so.write(r.toString().getBytes("ISO-8859-1"));
                if (chunked(req)) copyChunked(ci, so, true);
                else if (length(req) > 0) copy(ci, so, length(req));
                so.flush();

                String res = readHead(si);
                while (res != null && res.startsWith("HTTP/1.1 1")) res = readHead(si);
                if (res == null) return;
                int code = Integer.parseInt(res.split(" ")[1].trim());
                boolean noBody = line[0].equals("HEAD") || code == 204 || code == 304;
                String name = path.split("\\?")[0];
                boolean target = name.startsWith("/youtubei/v1/") || name.startsWith("/tv");
                if (name.contains("player") || name.contains("watch")) toast("seen" + name, "SEEN " + name);
                if (target && !noBody) {
                    ByteArrayOutputStream b = new ByteArrayOutputStream();
                    if (chunked(res)) copyChunked(si, b, false);
                    else if (length(res) >= 0) copy(si, b, length(res));
                    else copy(si, b, Long.MAX_VALUE);
                    byte[] body = strip(res, b.toByteArray(), name);
                    StringBuilder h = new StringBuilder();
                    for (String x : res.split("\r\n")) {
                        String l = x.toLowerCase(Locale.US);
                        if (!l.startsWith("content-length:") && !l.startsWith("content-encoding:")
                            && !l.startsWith("transfer-encoding:")) h.append(x).append("\r\n");
                    }
                    h.append("Content-Length: ").append(body.length).append("\r\n\r\n");
                    co.write(h.toString().getBytes("ISO-8859-1"));
                    co.write(body);
                } else {
                    co.write((res + "\r\n\r\n").getBytes("ISO-8859-1"));
                    if (!noBody) {
                        if (chunked(res)) copyChunked(si, co, true);
                        else if (length(res) >= 0) copy(si, co, length(res));
                        else {
                            copy(si, co, Long.MAX_VALUE);
                            return;
                        }
                    }
                }
                co.flush();
                if (res.toLowerCase(Locale.US).contains("\r\nconnection: close")) return;
                req = readHead(ci);
            }
        }
    }

    private static final String JS = "(function(){if(window.__ft)return;window.__ft=1;var told=0;function ping(n){try{var x=new XMLHttpRequest();x.open('GET','/ft_'+n);x.send();}catch(e){}}var keys=['adPlacements','adSlots','playerAds','adBreakHeartbeatParams'];function walk(o,d){if(!o||typeof o!=='object'||d>25)return;var i,k;if(Array.isArray(o)){for(i=o.length-1;i>=0;i--){if(o[i]&&o[i].adSlotRenderer)o.splice(i,1);else walk(o[i],d+1);}return;}for(i=0;i<keys.length;i++){if(o[keys[i]]!==undefined){delete o[keys[i]];if(!told){told=1;ping('cut');}}}for(k in o){walk(o[k],d+1);}}var p=JSON.parse;JSON.parse=function(){var r=p.apply(this,arguments);try{walk(r,0);}catch(e){}return r;};if(window.Response&&Response.prototype.json){var j=Response.prototype.json;Response.prototype.json=function(){return j.apply(this,arguments).then(function(r){try{walk(r,0);}catch(e){}return r;});};}ping('js');})();";

    private static String inject(String head, String name, String html) {
        if (!name.startsWith("/tv") || !head.toLowerCase(Locale.US).contains("text/html")) return html;
        int at = html.indexOf("<head");
        if (at >= 0) at = html.indexOf('>', at);
        if (at < 0) {
            toast("nohead", "NO HEAD IN PAGE");
            return html;
        }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("nonce=.([A-Za-z0-9+/_=-]+)").matcher(html);
        String nonce = m.find() ? " nonce='" + m.group(1) + "'" : "";
        toast("added", "SCRIPT ADDED");
        return html.substring(0, at + 1) + "<script" + nonce + ">" + JS + "</script>" + html.substring(at + 1);
    }

    private static byte[] strip(String head, byte[] body, String name) throws IOException {
        if (head.toLowerCase(Locale.US).contains("content-encoding: gzip")) {
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            copy(new GZIPInputStream(new ByteArrayInputStream(body)), o, Long.MAX_VALUE);
            body = o.toByteArray();
        } else if (head.toLowerCase(Locale.US).contains("content-encoding:")) {
            toast("enc", "Unknown encoding, not filtered");
            return body;
        }
        String s = new String(body, "ISO-8859-1");
        String n = s.replace("\"adPlacements\"", "\"xxPlacements\"")
            .replace("\"adSlots\"", "\"xxSlots\"")
            .replace("\"playerAds\"", "\"xxayerAds\"");
        if (!n.equals(s)) toast("ads" + name, "REMOVED " + name);
        return inject(head, name, n).getBytes("ISO-8859-1");
    }

    // header block without the final blank line, or null if the stream ended
    private static String readHead(InputStream in) throws IOException {
        StringBuilder h = new StringBuilder();
        int b;
        while ((b = in.read()) != -1) {
            h.append((char) b);
            int n = h.length();
            if (b == '\n' && n >= 4 && h.substring(n - 4).equals("\r\n\r\n")) return h.substring(0, n - 4);
            if (n > 65536) break;
        }
        return null;
    }

    private static long length(String head) {
        for (String h : head.split("\r\n")) {
            if (h.toLowerCase(Locale.US).startsWith("content-length:")) return Long.parseLong(h.substring(15).trim());
        }
        return -1;
    }

    private static boolean chunked(String head) {
        for (String h : head.split("\r\n")) {
            String l = h.toLowerCase(Locale.US);
            if (l.startsWith("transfer-encoding:") && l.contains("chunked")) return true;
        }
        return false;
    }

    private static void copy(InputStream in, OutputStream out, long len) throws IOException {
        byte[] buf = new byte[16384];
        while (len > 0) {
            int n = in.read(buf, 0, (int) Math.min(len, buf.length));
            if (n == -1) return;
            out.write(buf, 0, n);
            out.flush();
            len -= n;
        }
    }

    private static String readLine(InputStream in) throws IOException {
        StringBuilder s = new StringBuilder();
        int b;
        while ((b = in.read()) != '\n') {
            if (b == -1) throw new EOFException();
            if (b != '\r') s.append((char) b);
        }
        return s.toString();
    }

    private static void copyChunked(InputStream in, OutputStream out, boolean keepFraming) throws IOException {
        while (true) {
            String size = readLine(in);
            long n = Long.parseLong(size.split(";")[0].trim(), 16);
            if (keepFraming) out.write((size + "\r\n").getBytes("ISO-8859-1"));
            if (n == 0) break;
            copy(in, out, n);
            readLine(in);
            if (keepFraming) {
                out.write("\r\n".getBytes("ISO-8859-1"));
                out.flush();
            }
        }
        String t;
        do {
            t = readLine(in);
            if (keepFraming) out.write((t + "\r\n").getBytes("ISO-8859-1"));
        } while (!t.isEmpty());
        out.flush();
    }

    private static void pipe(Socket from, Socket to) {
        try {
            copy(from.getInputStream(), to.getOutputStream(), Long.MAX_VALUE);
            to.shutdownOutput();
        } catch (Exception ignored) {
        }
    }
}
