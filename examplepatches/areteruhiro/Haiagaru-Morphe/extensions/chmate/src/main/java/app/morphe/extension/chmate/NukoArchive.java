package app.morphe.extension.chmate;

import java.net.URI;
import java.net.URLEncoder;
import java.io.ByteArrayOutputStream;
import java.nio.charset.Charset;

/** Nuko search forms use Windows-31J for both query values and HTML. */
final class NukoArchive {
    private static final java.util.concurrent.ExecutorService IO=java.util.concurrent.Executors.newSingleThreadExecutor();
    static void resolve(android.app.Activity activity,String address,java.util.function.Consumer<String> done){
        IO.execute(()->{String result=null;
            try{URI source=URI.create(address);if(!accepts(address)||!source.getPath().startsWith("/r/-/"))throw new IllegalArgumentException();
                String[] parts=source.getPath().split("/");
                java.net.HttpURLConnection c=(java.net.HttpURLConnection)new java.net.URL("https://n2ch.net/r/-/"+parts[3]+"/"+parts[4]+"/?redirect=t_2ch&guid=ON").openConnection();
                try{c.setConnectTimeout(8000);c.setReadTimeout(8000);c.setInstanceFollowRedirects(false);
                    // Nuko returns an empty 200 for Android's default Dalvik UA,
                    // whereas its browser route supplies the official-thread redirect.
                    c.setRequestProperty("User-Agent","Mozilla/5.0 Haiagaru");
                    c.setRequestProperty("Accept","text/html,application/xhtml+xml");
                    int status=c.getResponseCode();if(status<300||status>=400)throw new java.io.IOException();
                    result = originalThread(address, c.getHeaderField("Location"));
                }finally{c.disconnect();}
            }catch(Exception ignored){}
            String resolved=result;activity.runOnUiThread(()->{if(!activity.isFinishing()&&!activity.isDestroyed()){
                if(resolved!=null)done.accept(resolved);else android.widget.Toast.makeText(activity,"元スレのURLを取得できませんでした",android.widget.Toast.LENGTH_SHORT).show();
            }});
        });
    }
    static String originalThread(String address, String location) {
        try {
            if (!accepts(address) || location == null) return null;
            String[] source = URI.create(address).getPath().split("/");
            URI target = URI.create(location);
            String host = target.getHost();
            String path = target.getPath();
            if (source.length < 5 || host == null || path == null || target.getPort() != -1
                    || target.getRawUserInfo() != null || !("https".equalsIgnoreCase(target.getScheme())
                    || "http".equalsIgnoreCase(target.getScheme()))) return null;
            if (("next2ch.net".equalsIgnoreCase(host) || "www.next2ch.net".equalsIgnoreCase(host))
                    && source[3].startsWith("next2ch_")
                    && path.equals("/test/read.cgi/" + source[3] + "/" + source[4] + "/")) {
                return "https://next2ch.net/" + source[3].substring("next2ch_".length()) + "/" + source[4];
            }
            if (!HissiLinkRouting.isThreadUrl(location)) return null;
            String[] parts = path.split("/");
            int threadIndex = 4;
            if ("boards".equals(parts[1])) threadIndex = 3;
            else if ("jbbs.shitaraba.net".equalsIgnoreCase(host) || "test".equals(parts[2])) threadIndex = 5;
            if (parts[threadIndex].equals(source[4])) return location;
        } catch (RuntimeException ignored) { }
        return null;
    }

    static String query(String word, int page, boolean exact, boolean archive, boolean external) {
        String text = word == null ? "" : word;
        if (!Charset.forName("Windows-31J").newEncoder().canEncode(text))
            throw new IllegalArgumentException("ぬこで検索できない文字が含まれています");
        try {
            return "https://n2ch.net/q/-/?q=" + URLEncoder.encode(text, "Windows-31J")
                    + "&qs=" + URLEncoder.encode(exact ? "完全一致" : "記号索", "Windows-31J")
                    + (archive ? "&kako=1" : "") + (external ? "&ex=1" : "")
                    + (page > 1 ? "&p=" + (page - 1) : "") + "&guid=ON";
        } catch (java.io.UnsupportedEncodingException impossible) {
            throw new AssertionError(impossible);
        }
    }

    static boolean accepts(String url){
        try{URI u=URI.create(url);return "https".equalsIgnoreCase(u.getScheme())&&"n2ch.net".equalsIgnoreCase(u.getHost())
                &&u.getPort()==-1&&u.getUserInfo()==null&&u.getPath().matches("/(?:q/-/|r/-/[A-Za-z0-9_]+/[0-9]{9,12}/(?:[0-9l-]*)?)");}
        catch(RuntimeException invalid){return false;}
    }
    static String keyword(String url){ return parameter(url,"q"); }
    static String parameter(String url, String key) {
        try {
            String query = URI.create(url).getRawQuery();
            if (query == null) return "";
            String prefix = key + "=";
            for (String part : query.split("&")) {
                if (part.startsWith(prefix)) return decodeFormValue(part.substring(prefix.length()));
            }
        } catch (IllegalArgumentException ignored) { }
        return "";
    }

    private static String decodeFormValue(String value) {
        Charset charset = Charset.forName("Windows-31J");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream(value.length());
        // Nuko mixes escaped lead bytes with literal ASCII trail bytes (%83e).
        // Assemble the complete byte sequence before decoding it.
        for (int offset = 0; offset < value.length();) {
            char c = value.charAt(offset++);
            if (c == '%') {
                bytes.write(Integer.parseInt(value.substring(offset, offset + 2), 16));
                offset += 2;
            } else if (c < 128) {
                bytes.write(c == '+' ? ' ' : c);
            } else {
                int end = offset - 1 + Character.charCount(value.codePointAt(offset - 1));
                byte[] literal = value.substring(offset - 1, end).getBytes(charset);
                bytes.write(literal, 0, literal.length);
                offset = end;
            }
        }
        return new String(bytes.toByteArray(), charset);
    }

    private NukoArchive(){}
}
